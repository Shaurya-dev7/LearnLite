package com.learnlite.app.domain.model

enum class MessageRole {
    USER, ASSISTANT, ERROR, SYSTEM
}

data class TutorMessage(
    val id: String,
    val role: MessageRole,
    val content: String,
    val timestamp: Long,
    val isReadAloudSupported: Boolean = false
)
