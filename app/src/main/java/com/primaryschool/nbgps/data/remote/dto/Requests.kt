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
