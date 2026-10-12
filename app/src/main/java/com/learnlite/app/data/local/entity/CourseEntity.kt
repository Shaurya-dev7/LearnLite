package com.learnlite.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subject: String,
    val educationLevel: String,
    val language: String,
    val lessonCount: Int,
    val isDownloaded: Boolean,
    val progressPercentage: Int
)
