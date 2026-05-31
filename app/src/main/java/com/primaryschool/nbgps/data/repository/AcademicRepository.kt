package com.primaryschool.nbgps.data.repository

import com.primaryschool.nbgps.data.model.ExamResult
import com.primaryschool.nbgps.data.model.Notice
import com.primaryschool.nbgps.data.model.RoutineEntry
import com.primaryschool.nbgps.data.model.Student
import com.primaryschool.nbgps.data.model.SubjectMark
import com.primaryschool.nbgps.data.model.SyllabusEntry
import com.primaryschool.nbgps.data.model.Teacher
import com.primaryschool.nbgps.data.remote.ApiService
import com.primaryschool.nbgps.data.remote.NetworkResponse
import com.primaryschool.nbgps.data.remote.dto.NoticePayload
import com.primaryschool.nbgps.data.remote.dto.ResultPayload
import com.primaryschool.nbgps.data.remote.dto.SubjectMarksBatchPayload
import com.primaryschool.nbgps.data.remote.dto.SubmitNoticeRequest
import com.primaryschool.nbgps.data.remote.dto.SubmitResultRequest
import com.primaryschool.nbgps.data.remote.dto.SubmitSubjectMarksRequest
import com.primaryschool.nbgps.di.NetworkConfig
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for results, routine, syllabus, notices and the
 * teacher directory.
 *
 * If [NetworkConfig.appsScriptUrl] is empty (the Google Sheet backend has
 * not been wired up yet) every read returns the bundled demo data so the
 * UI stays usable during initial setup. Writes (e.g. teacher result
 * entry) require a configured URL and surface a clear error otherwise.
 */
@Singleton
class AcademicRepository @Inject constructor(
    private val api: ApiService,
    private val networkConfig: NetworkConfig
) {

    // -------------------- Reads --------------------

    suspend fun getNotices(): NetworkResponse<List<Notice>> = readWithFallback(
        offlineFallback = { stubNotices() },
        block = { url -> api.getNotices(url) }
    )

    suspend fun getResults(
        studentId: String? = null,
        className: String? = null,
        section: String? = null,
        year: Int? = null
    ): NetworkResponse<List<ExamResult>> = readWithFallback(
        offlineFallback = { stubResults(studentId.orEmpty()) },
        block = { url ->
            api.getResults(
                url = url,
                studentId = studentId,
                className = className,
                section = section,
                year = year
            )
        }
    )

    suspend fun getRoutine(className: String): NetworkResponse<List<RoutineEntry>> =
        readWithFallback(
            offlineFallback = { stubRoutine() },
            block = { url -> api.getRoutine(url, className) }
        )

    suspend fun getSyllabus(className: String): NetworkResponse<List<SyllabusEntry>> =
        readWithFallback(
            offlineFallback = { stubSyllabus() },
            block = { url -> api.getSyllabus(url, className) }
        )

    suspend fun getTeachers(): NetworkResponse<List<Teacher>> = readWithFallback(
        offlineFallback = { stubTeachers() },
        block = { url -> api.getTeachers(url) }
    )

    suspend fun getStudents(
        className: String? = null,
        section: String? = null
    ): NetworkResponse<List<Student>> = readWithFallback(
        offlineFallback = { stubStudents(className, section) },
        block = { url -> api.getStudents(url, className = className, section = section) }
    )

    // -------------------- Writes --------------------

    /**
     * Push a result entry to the Google Sheet via the Apps Script Web App.
     *
     * @param pin teacher PIN supplied by the Teacher Panel; the script
     *            re-validates it server-side before writing.
     */
    suspend fun submitResult(
        pin: String,
        payload: ResultPayload
    ): NetworkResponse<Unit> {
        val url = networkConfig.appsScriptUrl
        if (url.isEmpty()) {
            return NetworkResponse.Error(
                "Backend not configured. Set NBGPS_APPS_SCRIPT_URL in gradle.properties and rebuild."
            )
        }
        return runCatching {
            val res = api.submitResult(url, SubmitResultRequest(pin = pin, payload = payload))
            if (res.ok) NetworkResponse.Success(Unit)
            else NetworkResponse.Error(res.error ?: "Failed to submit result")
        }.getOrElse { t ->
            NetworkResponse.Error(t.message ?: "Network error", t)
        }
    }

    suspend fun submitNotice(
        pin: String,
        payload: NoticePayload
    ): NetworkResponse<Unit> {
        val url = networkConfig.appsScriptUrl
        if (url.isEmpty()) {
            return NetworkResponse.Error(
                "Backend not configured. Set NBGPS_APPS_SCRIPT_URL in gradle.properties and rebuild."
            )
        }
        return runCatching {
            val res = api.submitNotice(url, SubmitNoticeRequest(pin = pin, payload = payload))
            if (res.ok) NetworkResponse.Success(Unit)
            else NetworkResponse.Error(res.error ?: "Failed to submit notice")
        }.getOrElse { t ->
            NetworkResponse.Error(t.message ?: "Network error", t)
        }
    }

    /**
     * Push one subject's marks for many students at once. The script
     * preserves any other subjects already recorded for each student
     * and recomputes their total / GPA / overall grade.
     */
    suspend fun submitSubjectMarksBatch(
        pin: String,
        payload: SubjectMarksBatchPayload
    ): NetworkResponse<Unit> {
        val url = networkConfig.appsScriptUrl
        if (url.isEmpty()) {
            return NetworkResponse.Error(
                "Backend not configured. Set NBGPS_APPS_SCRIPT_URL in gradle.properties and rebuild."
            )
        }
        return runCatching {
            val res = api.submitSubjectMarksBatch(
                url,
                SubmitSubjectMarksRequest(pin = pin, payload = payload)
            )
            if (res.ok) NetworkResponse.Success(Unit)
            else NetworkResponse.Error(res.error ?: "Failed to submit subject marks")
        }.getOrElse { t ->
            NetworkResponse.Error(t.message ?: "Network error", t)
        }
    }

    // -------------------- Helpers --------------------

    private suspend inline fun <T> readWithFallback(
        crossinline offlineFallback: () -> T,
        crossinline block: suspend (String) -> com.primaryschool.nbgps.data.remote.SheetResponse<T>
    ): NetworkResponse<T> {
        val url = networkConfig.appsScriptUrl
        if (url.isEmpty()) return NetworkResponse.Success(offlineFallback())
        return runCatching {
            val res = block(url)
            val payload = res.data
            if (res.ok && payload != null) NetworkResponse.Success(payload)
            else NetworkResponse.Success(offlineFallback())
        }.getOrElse {
            NetworkResponse.Success(offlineFallback())
        }
    }

    // -------------------- Demo data --------------------

    private fun stubNotices(): List<Notice> = listOf(
        Notice(
            id = "n1",
            title = "বার্ষিক পরীক্ষার সময়সূচি প্রকাশ",
            body = "আগামী ২০ ডিসেম্বর থেকে বার্ষিক পরীক্ষা শুরু হবে।",
            publishedAt = System.currentTimeMillis(),
            pinned = true
        ),
        Notice(
            id = "n2",
            title = "শীতকালীন ছুটির ঘোষণা",
            body = "১ জানুয়ারি থেকে ১০ জানুয়ারি পর্যন্ত স্কুল বন্ধ থাকবে।",
            publishedAt = System.currentTimeMillis() - 86_400_000L
        ),
        Notice(
            id = "n3",
            title = "অভিভাবক সমাবেশ",
            body = "আগামী শুক্রবার সকাল ১০টায় অভিভাবক সমাবেশ অনুষ্ঠিত হবে।",
            publishedAt = System.currentTimeMillis() - 2 * 86_400_000L
        )
    )

    private fun stubResults(studentId: String): List<ExamResult> = listOf(
        ExamResult(
            studentId = studentId.ifEmpty { "demo-student" },
            studentName = "Demo Student",
            rollNumber = "01",
            className = "Class 5",
            examName = "Half Yearly",
            year = 2025,
            marks = listOf(
                SubjectMark("Bangla", 100, 85, "A"),
                SubjectMark("English", 100, 78, "A-"),
                SubjectMark("Math", 100, 92, "A+"),
                SubjectMark("Science", 100, 80, "A"),
                SubjectMark("Social", 100, 75, "A-")
            ),
            totalObtained = 410,
            totalFull = 500,
            gpa = 4.5,
            overallGrade = "A",
            position = 3
        )
    )

    private fun stubRoutine(): List<RoutineEntry> = listOf(
        RoutineEntry("r1", "রবিবার", 1, "9:00", "9:40", "বাংলা", "মোছাঃ রহিমা"),
        RoutineEntry("r2", "রবিবার", 2, "9:40", "10:20", "ইংরেজি", "মোঃ করিম"),
        RoutineEntry("r3", "রবিবার", 3, "10:20", "11:00", "গণিত", "মোঃ আলম"),
        RoutineEntry("r4", "সোমবার", 1, "9:00", "9:40", "বিজ্ঞান", "মোছাঃ লায়লা"),
        RoutineEntry("r5", "সোমবার", 2, "9:40", "10:20", "সমাজ", "মোঃ জলিল")
    )

    private fun stubSyllabus(): List<SyllabusEntry> = listOf(
        SyllabusEntry("s1", "বাংলা", "অধ্যায় ১", "বর্ণমালা", null),
        SyllabusEntry("s2", "গণিত", "অধ্যায় ২", "যোগ ও বিয়োগ", null),
        SyllabusEntry("s3", "বিজ্ঞান", "অধ্যায় ১", "আমাদের চারপাশ", null)
    )

    private fun stubTeachers(): List<Teacher> = listOf(
        Teacher("t1", "মোঃ আবুল কালাম", "প্রধান শিক্ষক", "বাংলা", "017XXXXXXXX", null, null),
        Teacher("t2", "মোছাঃ রহিমা বেগম", "সহকারী শিক্ষক", "ইংরেজি", "018XXXXXXXX", null, null),
        Teacher("t3", "মোঃ করিম উদ্দিন", "সহকারী শিক্ষক", "গণিত", "019XXXXXXXX", null, null)
    )

    private fun stubStudents(
        className: String?,
        section: String?
    ): List<Student> {
        val all = listOf(
            Student("S-001", "Tonima Akter", "01", "Class 5", "A",
                "Md. Karim Uddin", "Mrs. Salma Begum", "12 Jan 2014", "B+", null, null),
            Student("S-002", "Rifat Hossain", "02", "Class 5", "A",
                "Md. Mizanur Rahman", "Mrs. Nasrin Akter", "03 Mar 2014", "O+", null, null),
            Student("S-003", "Ayesha Siddiqa", "03", "Class 5", "A",
                "Md. Jahangir Alam", "Mrs. Ruma Khatun", "21 Jul 2014", "A+", null, null),
            Student("S-004", "Sajid Hasan", "04", "Class 4", "A",
                "Md. Lokman Ali", "Mrs. Mahmuda Begum", "11 Sep 2015", "B-", null, null),
            Student("S-005", "Tania Rahman", "05", "Class 4", "B",
                "Md. Hasanur Rahman", "Mrs. Lutfa Akter", "29 Dec 2015", "AB+", null, null)
        )
        return all.filter {
            (className.isNullOrBlank() || it.className == className) &&
                (section.isNullOrBlank() || it.section == section)
        }
    }
}
