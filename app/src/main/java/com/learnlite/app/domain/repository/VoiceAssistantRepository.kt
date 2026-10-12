package com.learnlite.app.domain.repository

import com.learnlite.app.domain.model.VoiceState
import kotlinx.coroutines.flow.Flow

interface VoiceAssistantRepository {
    val voiceState: Flow<VoiceState>
    val transcript: Flow<List<String>> // Simulates conversation back and forth
    
    suspend fun startListening(language: String)
    suspend fun stopConversation()
    suspend fun sendTextFallback(text: String, language: String)
}
