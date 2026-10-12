package com.learnlite.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey val id: String,
    val topic: String,
    val question: String,
    val answer: String,
    val language: String,
    val sourceLessonId: String?,
    val lastReviewedTimestamp: Long,
    val reviewCount: Int,
    val intervalDays: Int,
    val nextReviewTimestamp: Long,
    val difficultyLevel: String // "EASY", "NORMAL", "HARD"
)
