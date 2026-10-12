package com.learnlite.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "revision_activities")
data class RevisionActivityEntity(
    @PrimaryKey val id: String,
    val activityType: String, // "FLASHCARD", "QUIZ", "LESSON_REVISION"
    val topic: String,
    val title: String,
    val timestamp: Long,
    val scoreOrSummary: String?
)
