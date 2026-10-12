package com.learnlite.app.domain.model

enum class ContentType {
    VIDEO, AUDIO, PDF, TEXT, QUIZ, TRANSCRIPT
}

data class Lesson(
    val id: String,
    val courseId: String,
    val title: String,
    val description: String,
    val contentType: ContentType,
    val durationMinutes: Int,
    val isDownloaded: Boolean = false,
    val isCompleted: Boolean = false,
    val isBookmarked: Boolean = false,
    val localUri: String? = null
)
