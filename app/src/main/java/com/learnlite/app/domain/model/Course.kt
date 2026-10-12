package com.learnlite.app.domain.model

data class Course(
    val id: String,
    val title: String,
    val subject: String,
    val educationLevel: String,
    val language: String,
    val lessonCount: Int,
    val isDownloaded: Boolean = false,
    val progressPercentage: Int = 0
)
