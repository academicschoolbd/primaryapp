package com.primaryschool.nbgps.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.primaryschool.nbgps.data.model.Book

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val classLevel: String,
    val subject: String,
    val coverUrl: String?,
    val pdfUrl: String,
    val sizeMb: Double,
    val downloaded: Boolean,
    val localPath: String?
) {
    fun toDomain(): Book = Book(
        id = id,
        title = title,
        classLevel = classLevel,
        subject = subject,
        coverUrl = coverUrl,
        pdfUrl = pdfUrl,
        sizeMb = sizeMb,
        downloaded = downloaded,
        localPath = localPath
    )

    companion object {
        fun fromDomain(book: Book): BookEntity = BookEntity(
            id = book.id,
            title = book.title,
            classLevel = book.classLevel,
            subject = book.subject,
            coverUrl = book.coverUrl,
            pdfUrl = book.pdfUrl,
            sizeMb = book.sizeMb,
            downloaded = book.downloaded,
            localPath = book.localPath
        )
    }
}
