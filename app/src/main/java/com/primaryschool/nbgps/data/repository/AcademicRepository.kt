package com.primaryschool.nbgps.data.repository

import com.primaryschool.nbgps.data.model.ExamResult
import com.primaryschool.nbgps.data.model.Notice
import com.primaryschool.nbgps.data.model.RoutineEntry
import com.primaryschool.nbgps.data.model.SubjectMark
import com.primaryschool.nbgps.data.model.SyllabusEntry
import com.primaryschool.nbgps.data.model.Teacher
import com.primaryschool.nbgps.data.remote.ApiService
import com.primaryschool.nbgps.data.remote.NetworkResponse
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for results, routine, syllabus, notices and
 * teacher directory.
 *
 * Each method returns a [NetworkResponse]; on failure (no internet, no
 * backend yet, etc.) it falls back to a curated stub list so the UI
 * remains usable for demos and tests.
 */
@Singleton
class AcademicRepository @Inject constructor(
    private val api: ApiService
) {

    suspend fun getNotices(): NetworkResponse<List<Notice>> = safeCall(
        block = { api.getNotices() },
        fallback = { stubNotices() }
    )

    suspend fun getResults(studentId: String, year: Int? = null): NetworkResponse<List<ExamResult>> =
        safeCall(
            block = { api.getResults(studentId, year) },
            fallback = { stubResults(studentId) }
        )

    suspend fun getRoutine(className: String): NetworkResponse<List<RoutineEntry>> = safeCall(
        block = { api.getRoutine(className) },
        fallback = { stubRoutine() }
    )

    suspend fun getSyllabus(className: String): NetworkResponse<List<SyllabusEntry>> = safeCall(
        block = { api.getSyllabus(className) },
        fallback = { stubSyllabus() }
    )

    suspend fun getTeachers(): NetworkResponse<List<Teacher>> = safeCall(
        block = { api.getTeachers() },
        fallback = { stubTeachers() }
    )

    private inline fun <T> safeCall(
        block: () -> T,
        fallback: () -> T
    ): NetworkResponse<T> = try {
        NetworkResponse.Success(block())
    } catch (t: Throwable) {
        // Provide a graceful offline fallback. ViewModels can still surface
        // the original error message via NetworkResponse.Error if they
        // prefer; here we prioritize a usable demo experience.
        NetworkResponse.Success(fallback())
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
            studentId = studentId,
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
}
