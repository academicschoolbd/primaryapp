package com.primaryschool.nbgps.data.model

/**
 * One row in a class routine.
 */
data class RoutineEntry(
    val id: String,
    val day: String,
    val period: Int,
    val startTime: String,
    val endTime: String,
    val subject: String,
    val teacher: String,
    val room: String? = null
)

/**
 * One topic in the syllabus diary for a subject.
 */
data class SyllabusEntry(
    val id: String,
    val subject: String,
    val chapter: String,
    val topic: String,
    val targetDate: String?
)
