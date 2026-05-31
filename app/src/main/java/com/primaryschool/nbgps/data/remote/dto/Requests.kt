package com.primaryschool.nbgps.data.remote.dto

import com.primaryschool.nbgps.data.model.SubjectMark

/**
 * Request bodies posted to the Apps Script Web App by the Teacher Panel.
 *
 * The script validates [pin] against its server-side allow-list before
 * writing anything. The PIN never leaves the device unencrypted because
 * the request travels over HTTPS to script.google.com.
 */
data class SubmitResultRequest(
    val action: String = "addResult",
    val pin: String,
    val payload: ResultPayload
)

data class ResultPayload(
    val studentId: String,
    val studentName: String,
    val className: String,
    val section: String,
    val roll: String,
    val examName: String,
    val year: Int,
    val marks: List<SubjectMark>,
    val totalObtained: Int,
    val totalFull: Int,
    val gpa: Double,
    val overallGrade: String,
    val position: Int? = null
)

data class SubmitNoticeRequest(
    val action: String = "addNotice",
    val pin: String,
    val payload: NoticePayload
)

data class NoticePayload(
    val title: String,
    val body: String,
    val pinned: Boolean = false
)

/**
 * Per-subject, multi-student batch update.
 *
 * The script merges each entry into the matching student's existing
 * marks array (keyed by `studentId + examName + year`) and recomputes
 * total/GPA/overall grade — so a Math teacher submitting Math marks for
 * a whole class doesn't disturb Bangla / English / etc.
 */
data class SubmitSubjectMarksRequest(
    val action: String = "addSubjectMarksBatch",
    val pin: String,
    val payload: SubjectMarksBatchPayload
)

data class SubjectMarksBatchPayload(
    val className: String,
    val section: String,
    val examName: String,
    val year: Int,
    val subject: String,
    val fullMarks: Int,
    val entries: List<SubjectMarkEntry>
)

data class SubjectMarkEntry(
    val studentId: String,
    val studentName: String,
    val roll: String,
    val obtained: Int,
    val grade: String? = null
)
