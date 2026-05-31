package com.primaryschool.nbgps.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.primaryschool.nbgps.data.local.dao.BookDao
import com.primaryschool.nbgps.data.local.dao.QuizDao
import com.primaryschool.nbgps.data.local.entity.BookEntity
import com.primaryschool.nbgps.data.local.entity.QuizScoreEntity

/**
 * Local cache + offline state for the app.
 *
 * Bumps the schema version when adding new tables/columns; for production
 * provide proper migrations.
 */
@Database(
    entities = [BookEntity::class, QuizScoreEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SchoolDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun quizDao(): QuizDao

    companion object {
        const val NAME = "nbgps.db"
    }
}
