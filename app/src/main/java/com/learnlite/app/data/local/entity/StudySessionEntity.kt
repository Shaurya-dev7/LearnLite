package com.learnlite.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey val id: String,
    val subject: String,
    val topic: String,
    val plannedDate: String, // e.g., "2026-10-12"
    val startTime: String,   // e.g., "09:00 AM" or "Morning"
    val durationMinutes: Int,
    val priority: String,    // "HIGH", "MEDIUM", "LOW"
    val isCompleted: Boolean,
    val completedTimestamp: Long?,
    val linkedLessonId: String?,
    val linkedQuizId: String?
)
