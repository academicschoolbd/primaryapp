package com.primaryschool.nbgps.data.model

/**
 * A single multiple-choice question.
 */
data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val answerIndex: Int
)

/**
 * A pack of quiz questions (offline / online).
 */
data class QuizPack(
    val title: String,
    val questions: List<QuizQuestion>
)
