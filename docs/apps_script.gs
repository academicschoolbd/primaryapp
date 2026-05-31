/**
 * NBGPS — Google Apps Script Web App backend.
 *
 * The bound Google Sheet is the database. This script exposes a tiny
 * JSON API consumed by the NBGPS Android app's Retrofit layer (see
 * app/src/main/java/com/primaryschool/nbgps/data/remote/ApiService.kt).
 *
 * Every endpoint replies with the same envelope:
 *   { "ok": true,  "data": ... }
 *   { "ok": false, "error": "..." }
 *
 * --------------------------------------------------------------------
 * SHEET LAYOUT (each tab's first row holds these exact headers):
 *
 *   Config     key | value
 *              ("TEACHER_PIN" stores the PIN the script checks on every
 *               write request)
 *
 *   Students   studentId | studentName | className | section | roll |
 *              fatherName | motherName | dob | bloodGroup |
 *              photoUrl | address
 *              (the canonical student roster — used by the Subject
 *               Entry mode to list students for fast batch entry)
 *
 *   Results    studentId | studentName | className | section | roll |
 *              examName | year | totalObtained | totalFull | gpa |
 *              overallGrade | position | marks
 *              (the `marks` cell holds a JSON array of SubjectMark
 *               objects — the Teacher Panel writes it for you)
 *
 *   Notices    id | title | body | publishedAt | imageUrl |
 *              attachmentUrl | pinned
 *
 *   Routine    id | className | day | period | startTime | endTime |
 *              subject | teacher | room
 *
 *   Syllabus   id | className | subject | chapter | topic | targetDate
 *
 *   Teachers   id | name | designation | subject | phone | email |
 *              photoUrl
 *              (designation containing "প্রধান" or "Head" is rendered
 *               as the Head Teacher hero card in the app)
 *
 *   Books      id | title | classLevel | subject | coverUrl | pdfUrl |
 *              sizeMb
 *
 * --------------------------------------------------------------------
 * DEPLOY:
 *   1.  Open the Sheet → Extensions → Apps Script.
 *   2.  Paste this entire file into Code.gs (replace any existing code).
 *   3.  Run the function `setUpSheets` once. It creates every tab with
 *       the correct headers and seeds a default PIN of "1234".
 *   4.  Deploy → New deployment → "Web app".
 *         • Execute as:  Me
 *         • Who has access:  Anyone (or "Anyone with Google account")
 *   5.  Copy the resulting `/exec` URL into NBGPS_APPS_SCRIPT_URL in
 *       the Android project's gradle.properties, then rebuild the APK.
 *   6.  Change the TEACHER_PIN cell in the Config sheet to a private
 *       value before sharing the APK.
 *
 * UPGRADING from an earlier deployment:
 *   - Paste the new code, then Run → setUpSheets again. It will add the
 *     new Students tab without touching existing data.
 *   - Re-deploy via "Manage deployments → Edit → New version → Deploy"
 *     to keep the same /exec URL.
 * --------------------------------------------------------------------
 */

const SHEETS = {
  CONFIG:   'Config',
  STUDENTS: 'Students',
  RESULTS:  'Results',
  NOTICES:  'Notices',
  ROUTINE:  'Routine',
  SYLLABUS: 'Syllabus',
  TEACHERS: 'Teachers',
  BOOKS:    'Books',
};

const STUDENT_HEADERS = [
  'studentId', 'studentName', 'className', 'section', 'roll',
  'fatherName', 'motherName', 'dob', 'bloodGroup', 'photoUrl', 'address'
];

const RESULT_HEADERS = [
  'studentId', 'studentName', 'className', 'section', 'roll',
  'examName', 'year', 'totalObtained', 'totalFull', 'gpa',
  'overallGrade', 'position', 'marks'
];

const NOTICE_HEADERS = [
  'id', 'title', 'body', 'publishedAt', 'imageUrl', 'attachmentUrl', 'pinned'
];

const ROUTINE_HEADERS = [
  'id', 'className', 'day', 'period', 'startTime', 'endTime',
  'subject', 'teacher', 'room'
];

const SYLLABUS_HEADERS = [
  'id', 'className', 'subject', 'chapter', 'topic', 'targetDate'
];

const TEACHER_HEADERS = [
  'id', 'name', 'designation', 'subject', 'phone', 'email', 'photoUrl'
];

const BOOK_HEADERS = [
  'id', 'title', 'classLevel', 'subject', 'coverUrl', 'pdfUrl', 'sizeMb'
];

// ============================== HTTP ==============================

function doGet(e) {
  return handle_(function () {
    var params = (e && e.parameter) || {};
    var action = String(params.action || '').toLowerCase();
    switch (action) {
      case 'notices':  return readNotices_();
      case 'results':  return readResults_(params);
      case 'routine':  return readRoutine_(params.className);
      case 'syllabus': return readSyllabus_(params.className);
      case 'teachers': return readTeachers_();
      case 'books':    return readBooks_(params.className);
      case 'students': return readStudents_(params.className, params.section);
      default: throw new Error('Unknown GET action: ' + action);
    }
  });
}

function doPost(e) {
  return handle_(function () {
    var raw = (e && e.postData && e.postData.contents) || '{}';
    var body = JSON.parse(raw);
    if (!validatePin_(body.pin)) throw new Error('Invalid PIN');
    switch (body.action) {
      case 'addResult':            addResult_(body.payload);            return null;
      case 'addNotice':            addNotice_(body.payload);            return null;
      case 'addStudent':           addStudent_(body.payload);           return null;
      case 'addSubjectMarksBatch': addSubjectMarksBatch_(body.payload); return null;
      default: throw new Error('Unknown POST action: ' + body.action);
    }
  });
}

function handle_(fn) {
  try {
    var data = fn();
    return reply_({ ok: true, data: data });
  } catch (err) {
    return reply_({ ok: false, error: err && err.message ? err.message : String(err) });
  }
}

function reply_(obj) {
  return ContentService
    .createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}

// ============================== Auth ==============================

function validatePin_(pin) {
  if (!pin) return false;
  var stored = readConfig_('TEACHER_PIN');
  return stored != null && String(stored).trim() === String(pin).trim();
}

function readConfig_(key) {
  var sh = sheet_(SHEETS.CONFIG);
  var data = sh.getDataRange().getValues();
  for (var i = 1; i < data.length; i++) {
    if (String(data[i][0]).trim() === key) return data[i][1];
  }
  return null;
}

// ========================= Sheet helpers =========================

function sheet_(name) {
  var ss = SpreadsheetApp.getActiveSpreadsheet();
  var sh = ss.getSheetByName(name);
  if (!sh) sh = ss.insertSheet(name);
  return sh;
}

function readRows_(name) {
  var sh = sheet_(name);
  var data = sh.getDataRange().getValues();
  if (data.length < 2) return [];
  var headers = data[0].map(function (h) { return String(h).trim(); });
  var rows = [];
  for (var i = 1; i < data.length; i++) {
    var row = {};
    var any = false;
    for (var j = 0; j < headers.length; j++) {
      row[headers[j]] = data[i][j];
      if (data[i][j] !== '' && data[i][j] !== null) any = true;
    }
    if (any) rows.push(row);
  }
  return rows;
}

function appendRow_(name, headers, obj) {
  var sh = sheet_(name);
  if (sh.getLastRow() === 0) sh.appendRow(headers);
  var row = headers.map(function (h) {
    return obj[h] !== undefined && obj[h] !== null ? obj[h] : '';
  });
  sh.appendRow(row);
}

// ============================ Reads ============================

function readNotices_() {
  return readRows_(SHEETS.NOTICES).map(function (r) {
    return {
      id:            String(r.id || ''),
      title:         String(r.title || ''),
      body:          String(r.body || ''),
      publishedAt:   toMillis_(r.publishedAt),
      imageUrl:      r.imageUrl ? String(r.imageUrl) : null,
      attachmentUrl: r.attachmentUrl ? String(r.attachmentUrl) : null,
      pinned:        !!r.pinned
    };
  });
}

function readResults_(params) {
  var p = params || {};
  return readRows_(SHEETS.RESULTS).filter(function (r) {
    if (p.studentId && String(r.studentId) !== p.studentId) return false;
    if (p.className && String(r.className) !== p.className) return false;
    if (p.section   && String(r.section)   !== p.section)   return false;
    if (p.year      && String(r.year)      !== String(p.year)) return false;
    return true;
  }).map(toExamResult_);
}

function toExamResult_(r) {
  var marks = [];
  if (r.marks) {
    try { marks = JSON.parse(r.marks); } catch (_) { marks = []; }
  }
  return {
    studentId:     String(r.studentId || ''),
    studentName:   String(r.studentName || ''),
    rollNumber:    String(r.roll || ''),
    className:     String(r.className || ''),
    examName:      String(r.examName || ''),
    year:          Number(r.year) || 0,
    marks:         marks,
    totalObtained: Number(r.totalObtained) || 0,
    totalFull:     Number(r.totalFull) || 0,
    gpa:           Number(r.gpa) || 0,
    overallGrade:  String(r.overallGrade || ''),
    position:      r.position === '' || r.position == null ? null : Number(r.position)
  };
}

function readRoutine_(className) {
  return readRows_(SHEETS.ROUTINE).filter(function (r) {
    return !className || String(r.className) === className;
  }).map(function (r) {
    return {
      id:        String(r.id || ''),
      day:       String(r.day || ''),
      period:    Number(r.period) || 0,
      startTime: String(r.startTime || ''),
      endTime:   String(r.endTime || ''),
      subject:   String(r.subject || ''),
      teacher:   String(r.teacher || ''),
      room:      r.room ? String(r.room) : null
    };
  });
}

function readSyllabus_(className) {
  return readRows_(SHEETS.SYLLABUS).filter(function (r) {
    return !className || String(r.className) === className;
  }).map(function (r) {
    return {
      id:         String(r.id || ''),
      subject:    String(r.subject || ''),
      chapter:    String(r.chapter || ''),
      topic:      String(r.topic || ''),
      targetDate: r.targetDate ? String(r.targetDate) : null
    };
  });
}

function readTeachers_() {
  return readRows_(SHEETS.TEACHERS).map(function (r) {
    return {
      id:          String(r.id || ''),
      name:        String(r.name || ''),
      designation: String(r.designation || ''),
      subject:     String(r.subject || ''),
      phone:       r.phone ? String(r.phone) : null,
      email:       r.email ? String(r.email) : null,
      photoUrl:    r.photoUrl ? String(r.photoUrl) : null
    };
  });
}

function readBooks_(className) {
  return readRows_(SHEETS.BOOKS).filter(function (r) {
    return !className || String(r.classLevel) === className;
  }).map(function (r) {
    return {
      id:         String(r.id || ''),
      title:      String(r.title || ''),
      classLevel: String(r.classLevel || ''),
      subject:    String(r.subject || ''),
      coverUrl:   r.coverUrl ? String(r.coverUrl) : null,
      pdfUrl:     String(r.pdfUrl || ''),
      sizeMb:     Number(r.sizeMb) || 0,
      downloaded: false,
      localPath:  null
    };
  });
}

function readStudents_(className, section) {
  return readRows_(SHEETS.STUDENTS).filter(function (r) {
    if (className && String(r.className) !== className) return false;
    if (section && String(r.section) !== section) return false;
    return true;
  }).map(function (r) {
    return {
      id:           String(r.studentId || ''),
      name:         String(r.studentName || ''),
      rollNumber:   String(r.roll || ''),
      className:    String(r.className || ''),
      section:      String(r.section || ''),
      fatherName:   String(r.fatherName || ''),
      motherName:   String(r.motherName || ''),
      dateOfBirth:  String(r.dob || ''),
      bloodGroup:   r.bloodGroup ? String(r.bloodGroup) : null,
      photoUrl:     r.photoUrl ? String(r.photoUrl) : null,
      address:      r.address ? String(r.address) : null
    };
  });
}

// ============================ Writes ============================

/**
 * Upsert a result row keyed by (studentId, examName, year). If a matching
 * row exists, every field on it is overwritten; otherwise a new row is
 * appended.
 */
function addResult_(p) {
  if (!p) throw new Error('Missing payload');
  var row = {
    studentId:     String(p.studentId || ''),
    studentName:   String(p.studentName || ''),
    className:     String(p.className || ''),
    section:       String(p.section || ''),
    roll:          String(p.roll || ''),
    examName:      String(p.examName || ''),
    year:          Number(p.year) || new Date().getFullYear(),
    totalObtained: Number(p.totalObtained) || 0,
    totalFull:     Number(p.totalFull) || 0,
    gpa:           Number(p.gpa) || 0,
    overallGrade:  String(p.overallGrade || ''),
    position:      p.position == null ? '' : Number(p.position),
    marks:         JSON.stringify(p.marks || [])
  };

  var sh = sheet_(SHEETS.RESULTS);
  if (sh.getLastRow() === 0) sh.appendRow(RESULT_HEADERS);
  var data = sh.getDataRange().getValues();
  var headers = data[0].map(function (h) { return String(h); });
  var idx = function (h) { return headers.indexOf(h); };

  for (var i = 1; i < data.length; i++) {
    if (
      String(data[i][idx('studentId')]) === row.studentId &&
      String(data[i][idx('examName')])  === row.examName  &&
      String(data[i][idx('year')])      === String(row.year)
    ) {
      RESULT_HEADERS.forEach(function (h) {
        var c = idx(h);
        if (c >= 0) sh.getRange(i + 1, c + 1).setValue(row[h]);
      });
      return;
    }
  }
  appendRow_(SHEETS.RESULTS, RESULT_HEADERS, row);
}

function addNotice_(p) {
  if (!p || !p.title) throw new Error('Missing notice title');
  var row = {
    id:            'n-' + new Date().getTime(),
    title:         String(p.title || ''),
    body:          String(p.body || ''),
    publishedAt:   new Date().getTime(),
    imageUrl:      '',
    attachmentUrl: '',
    pinned:        !!p.pinned
  };
  appendRow_(SHEETS.NOTICES, NOTICE_HEADERS, row);
}

/**
 * Upsert a student in the roster. Keyed on studentId.
 */
function addStudent_(p) {
  if (!p) throw new Error('Missing payload');
  var studentId = String(p.studentId || p.id || '');
  if (!studentId) throw new Error('Missing studentId');

  var row = {
    studentId:   studentId,
    studentName: String(p.studentName || p.name || ''),
    className:   String(p.className || ''),
    section:     String(p.section || ''),
    roll:        String(p.roll || p.rollNumber || ''),
    fatherName:  String(p.fatherName || ''),
    motherName:  String(p.motherName || ''),
    dob:         String(p.dob || p.dateOfBirth || ''),
    bloodGroup:  String(p.bloodGroup || ''),
    photoUrl:    String(p.photoUrl || ''),
    address:     String(p.address || '')
  };

  var sh = sheet_(SHEETS.STUDENTS);
  if (sh.getLastRow() === 0) sh.appendRow(STUDENT_HEADERS);
  var data = sh.getDataRange().getValues();
  var headers = data[0].map(function (h) { return String(h); });
  var idx = function (h) { return headers.indexOf(h); };

  for (var i = 1; i < data.length; i++) {
    if (String(data[i][idx('studentId')]) === studentId) {
      STUDENT_HEADERS.forEach(function (h) {
        var c = idx(h);
        if (c >= 0) sh.getRange(i + 1, c + 1).setValue(row[h]);
      });
      return;
    }
  }
  appendRow_(SHEETS.STUDENTS, STUDENT_HEADERS, row);
}

/**
 * Update the marks of a single subject across many students at once.
 *
 * Use case: the Math teacher submits Math marks for an entire class in
 * one go. For each entry the script:
 *   - finds the existing Result row for (studentId, examName, year)
 *   - updates (or inserts) only the matching subject inside the marks
 *     JSON array — leaving every other subject untouched
 *   - recomputes totalObtained / totalFull / gpa / overallGrade so the
 *     student's marksheet is consistent
 *   - if no row exists yet, creates a fresh one with just this subject
 */
function addSubjectMarksBatch_(p) {
  if (!p) throw new Error('Missing payload');
  var className = String(p.className || '');
  var section   = String(p.section || '');
  var examName  = String(p.examName || '');
  var year      = Number(p.year) || new Date().getFullYear();
  var subject   = String(p.subject || '');
  var fullMarks = Number(p.fullMarks) || 100;
  var entries   = Array.isArray(p.entries) ? p.entries : [];

  if (!className) throw new Error('className required');
  if (!examName)  throw new Error('examName required');
  if (!subject)   throw new Error('subject required');
  if (entries.length === 0) throw new Error('No entries to submit');

  var sh = sheet_(SHEETS.RESULTS);
  if (sh.getLastRow() === 0) sh.appendRow(RESULT_HEADERS);

  var data = sh.getDataRange().getValues();
  var headers = data[0].map(function (h) { return String(h); });
  var idx = function (h) { return headers.indexOf(h); };
  var written = 0;

  entries.forEach(function (e) {
    var studentId = String(e.studentId || '');
    if (!studentId) return;
    var obtained = Number(e.obtained);
    if (isNaN(obtained)) return; // skip blanks

    var rowIdx = -1;
    for (var i = 1; i < data.length; i++) {
      if (
        String(data[i][idx('studentId')]) === studentId &&
        String(data[i][idx('examName')])  === examName  &&
        String(data[i][idx('year')])      === String(year)
      ) {
        rowIdx = i;
        break;
      }
    }

    var marks = [];
    if (rowIdx >= 0) {
      try { marks = JSON.parse(data[rowIdx][idx('marks')] || '[]'); } catch (_) { marks = []; }
    }

    var percent = fullMarks > 0 ? obtained * 100 / fullMarks : 0;
    var subjectMark = {
      subject:   subject,
      fullMarks: fullMarks,
      obtained:  obtained,
      grade:     e.grade ? String(e.grade) : gradeForPercent_(percent)
    };

    var existing = -1;
    for (var k = 0; k < marks.length; k++) {
      if (String(marks[k].subject) === subject) { existing = k; break; }
    }
    if (existing >= 0) marks[existing] = subjectMark;
    else marks.push(subjectMark);

    // Recompute aggregates from the updated marks array.
    var totalObtained = 0;
    var totalFull = 0;
    marks.forEach(function (m) {
      totalObtained += Number(m.obtained) || 0;
      totalFull     += Number(m.fullMarks) || 0;
    });
    var overallPercent = totalFull > 0 ? totalObtained * 100 / totalFull : 0;
    var overallGrade   = gradeForPercent_(overallPercent);
    var gpa            = gpaForGrade_(overallGrade);

    if (rowIdx >= 0) {
      var updates = {
        marks:         JSON.stringify(marks),
        totalObtained: totalObtained,
        totalFull:     totalFull,
        gpa:           gpa,
        overallGrade:  overallGrade,
        // keep className/section/roll/studentName fresh in case student moved
        className:     className,
        section:       section,
        studentName:   String(e.studentName || data[rowIdx][idx('studentName')] || ''),
        roll:          String(e.roll || data[rowIdx][idx('roll')] || '')
      };
      Object.keys(updates).forEach(function (h) {
        var c = idx(h);
        if (c >= 0) sh.getRange(rowIdx + 1, c + 1).setValue(updates[h]);
      });
      // Reflect the in-memory cache too so duplicate studentIds in this
      // batch don't double-add the same subject.
      data[rowIdx][idx('marks')] = updates.marks;
      data[rowIdx][idx('totalObtained')] = totalObtained;
      data[rowIdx][idx('totalFull')] = totalFull;
      data[rowIdx][idx('gpa')] = gpa;
      data[rowIdx][idx('overallGrade')] = overallGrade;
    } else {
      var newRow = {
        studentId:     studentId,
        studentName:   String(e.studentName || ''),
        className:     className,
        section:       section,
        roll:          String(e.roll || ''),
        examName:      examName,
        year:          year,
        totalObtained: totalObtained,
        totalFull:     totalFull,
        gpa:           gpa,
        overallGrade:  overallGrade,
        position:      '',
        marks:         JSON.stringify(marks)
      };
      appendRow_(SHEETS.RESULTS, RESULT_HEADERS, newRow);
      // Mirror in cache so subsequent iterations can find/update the row
      var mirror = RESULT_HEADERS.map(function (h) {
        return newRow[h] !== undefined ? newRow[h] : '';
      });
      data.push(mirror);
    }
    written++;
  });

  return { written: written, total: entries.length };
}

// ============================ Utilities ============================

function toMillis_(v) {
  if (v == null || v === '') return 0;
  if (Object.prototype.toString.call(v) === '[object Date]') return v.getTime();
  if (typeof v === 'number') return v;
  var parsed = Date.parse(v);
  return isNaN(parsed) ? 0 : parsed;
}

function gradeForPercent_(percent) {
  if (percent >= 80) return 'A+';
  if (percent >= 70) return 'A';
  if (percent >= 60) return 'A-';
  if (percent >= 50) return 'B';
  if (percent >= 40) return 'C';
  if (percent >= 33) return 'D';
  return 'F';
}

function gpaForGrade_(grade) {
  switch (grade) {
    case 'A+': return 5.0;
    case 'A':  return 4.0;
    case 'A-': return 3.5;
    case 'B':  return 3.0;
    case 'C':  return 2.0;
    case 'D':  return 1.0;
    default:   return 0.0;
  }
}

// ====================== One-time setup helper ======================

/**
 * Run from the Apps Script editor: Run → setUpSheets.
 * Creates every required tab with the correct header row and seeds the
 * Config sheet with TEACHER_PIN=1234. Safe to re-run; existing data is
 * left alone.
 */
function setUpSheets() {
  function ensure(name, headers) {
    var sh = sheet_(name);
    if (sh.getLastRow() === 0) sh.appendRow(headers);
  }
  ensure(SHEETS.CONFIG,   ['key', 'value']);
  if (readConfig_('TEACHER_PIN') == null) {
    sheet_(SHEETS.CONFIG).appendRow(['TEACHER_PIN', '1234']);
  }
  ensure(SHEETS.STUDENTS, STUDENT_HEADERS);
  ensure(SHEETS.RESULTS,  RESULT_HEADERS);
  ensure(SHEETS.NOTICES,  NOTICE_HEADERS);
  ensure(SHEETS.ROUTINE,  ROUTINE_HEADERS);
  ensure(SHEETS.SYLLABUS, SYLLABUS_HEADERS);
  ensure(SHEETS.TEACHERS, TEACHER_HEADERS);
  ensure(SHEETS.BOOKS,    BOOK_HEADERS);
  SpreadsheetApp.getActive().toast('NBGPS sheets ready');
}
