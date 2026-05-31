package com.primaryschool.nbgps.data.model

/**
 * Notice / announcement displayed on the home banner and notice list.
 */
data class Notice(
    val id: String,
    val title: String,
    val body: String,
    val publishedAt: Long,
    val imageUrl: String? = null,
    val attachmentUrl: String? = null,
    val pinned: Boolean = false
)
