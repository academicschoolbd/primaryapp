package com.primaryschool.nbgps.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_scores")
data class QuizScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packTitle: String,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val playedAt: Long
)
