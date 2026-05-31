package com.primaryschool.nbgps.data.model

/**
 * NCTB / guide book metadata used by the textbooks module.
 */
data class Book(
    val id: String,
    val title: String,
    val classLevel: String,
    val subject: String,
    val coverUrl: String?,
    val pdfUrl: String,
    val sizeMb: Double = 0.0,
    val downloaded: Boolean = false,
    val localPath: String? = null
)
