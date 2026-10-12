package com.learnlite.app.domain.repository

import com.learnlite.app.domain.model.TutorMessage
import kotlinx.coroutines.flow.Flow

interface TutorRepository {
    fun getConversationHistory(): Flow<List<TutorMessage>>
    suspend fun sendMessage(messageContent: String, language: String): Result<TutorMessage>
    suspend fun clearHistory()
}
