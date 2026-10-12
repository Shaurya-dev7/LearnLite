package com.learnlite.app.data.repository

import com.learnlite.app.domain.model.VoiceState
import com.learnlite.app.domain.repository.VoiceAssistantRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

class MockVoiceAssistantRepositoryImpl @Inject constructor() : VoiceAssistantRepository {

    private val _voiceState = MutableStateFlow(VoiceState.IDLE)
    override val voiceState: Flow<VoiceState> = _voiceState

    private val _transcript = MutableStateFlow<List<String>>(
        listOf("[Demo Mode] Ready to listen in your preferred language.")
    )
    override val transcript: Flow<List<String>> = _transcript

    override suspend fun startListening(language: String) {
        _voiceState.value = VoiceState.LISTENING
        appendTranscript("🎤 Listening...")
        
        delay(2000) // Simulate user speaking
        if (_voiceState.value != VoiceState.LISTENING) return // User cancelled
        
        _voiceState.value = VoiceState.PROCESSING
        appendTranscript("⏳ Processing audio...")
        
        delay(1500) // Simulate AI backend
        if (_voiceState.value != VoiceState.PROCESSING) return
        
        _voiceState.value = VoiceState.SPEAKING
        val response = getDemoResponse(language)
        appendTranscript("🤖 $response")
        
        delay(3000) // Simulate speaking duration
        if (_voiceState.value == VoiceState.SPEAKING) {
            _voiceState.value = VoiceState.IDLE
        }
    }

    override suspend fun stopConversation() {
        _voiceState.value = VoiceState.IDLE
        appendTranscript("⏹️ Conversation stopped.")
    }

    override suspend fun sendTextFallback(text: String, language: String) {
        appendTranscript("👤 (Text): $text")
        _voiceState.value = VoiceState.PROCESSING
        
        delay(1000)
        _voiceState.value = VoiceState.SPEAKING
        
        val response = getDemoResponse(language)
        appendTranscript("🤖 $response")
        
        delay(3000)
        if (_voiceState.value == VoiceState.SPEAKING) {
            _voiceState.value = VoiceState.IDLE
        }
    }
    
    private fun appendTranscript(message: String) {
        val current = _transcript.value.toMutableList()
        current.add(message)
        _transcript.value = current
    }

    private fun getDemoResponse(language: String): String {
        return when (language) {
            "Hindi" -> "नमस्ते! मैं आपकी कैसे मदद कर सकता हूँ?"
            "Odia" -> "ନମସ୍କାର! ମୁଁ ଆପଣଙ୍କୁ କିପରି ସାହାଯ୍ୟ କରିପାରିବି?"
            else -> "Hello! I am your AI voice assistant. How can I help you today?"
        }
    }
}
