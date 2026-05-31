package com.primaryschool.nbgps.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.primaryschool.nbgps.data.local.entity.BookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {

    @Query("SELECT * FROM books ORDER BY classLevel, subject")
    fun observeAll(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): BookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(books: List<BookEntity>)

    @Query("UPDATE books SET downloaded = :downloaded, localPath = :localPath WHERE id = :id")
    suspend fun markDownloaded(id: String, downloaded: Boolean, localPath: String?)

    @Query("DELETE FROM books")
    suspend fun clear()
}
