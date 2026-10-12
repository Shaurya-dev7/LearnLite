package com.learnlite.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.learnlite.app.domain.model.ContentType

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val courseId: String,
    val title: String,
    val description: String,
    val contentType: String,
    val durationMinutes: Int,
    val isDownloaded: Boolean,
    val isCompleted: Boolean,
    val isBookmarked: Boolean,
    val localUri: String?
)
