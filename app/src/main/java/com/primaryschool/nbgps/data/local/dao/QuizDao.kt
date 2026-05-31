package com.primaryschool.nbgps.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.primaryschool.nbgps.data.local.entity.QuizScoreEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {

    @Query("SELECT * FROM quiz_scores ORDER BY playedAt DESC")
    fun observeHistory(): Flow<List<QuizScoreEntity>>

    @Insert
    suspend fun insertScore(score: QuizScoreEntity): Long

    @Query("SELECT MAX(correctAnswers) FROM quiz_scores WHERE packTitle = :packTitle")
    suspend fun bestScoreFor(packTitle: String): Int?
}
