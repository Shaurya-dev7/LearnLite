package com.learnlite.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey val id: String,
    val quizId: String,
    val quizTitle: String,
    val topic: String,
    val score: Int,
    val totalQuestions: Int,
    val questionsAttempted: Int,
    val correctAnswers: Int,
    val incorrectAnswers: Int,
    val timestamp: Long,
    val selectedAnswersJson: String
)