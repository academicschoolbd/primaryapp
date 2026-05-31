package com.primaryschool.nbgps.data.model

/**
 * A single subject mark line on a marksheet.
 */
data class SubjectMark(
    val subject: String,
    val fullMarks: Int,
    val obtained: Int,
    val grade: String
)

/**
 * Result / marksheet for a given exam term.
 *
 * Renamed from "Result.kt" -> [ExamResult] to avoid collision with
 * kotlin.Result.
 */
data class ExamResult(
    val studentId: String,
    val studentName: String,
    val rollNumber: String,
    val className: String,
    val examName: String,
    val year: Int,
    val marks: List<SubjectMark>,
    val totalObtained: Int,
    val totalFull: Int,
    val gpa: Double,
    val overallGrade: String,
    val position: Int? = null
)
