package com.learnlite.app.feature.voice_assistant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.VoiceState
import com.learnlite.app.domain.repository.LanguageRepository
import com.learnlite.app.domain.repository.VoiceAssistantRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VoiceAssistantUiState(
    val voiceState: VoiceState = VoiceState.IDLE,
    val currentLanguage: String = "English",
    val transcript: List<String> = emptyList()
)

@HiltViewModel
class VoiceAssistantViewModel @Inject constructor(
    private val voiceRepository: VoiceAssistantRepository,
    languageRepository: LanguageRepository
) : ViewModel() {

    val uiState: StateFlow<VoiceAssistantUiState> = combine(
        voiceRepository.voiceState,
        languageRepository.currentLanguage,
        voiceRepository.transcript
    ) { state, language, transcript ->
        VoiceAssistantUiState(
            voiceState = state,
            currentLanguage = language,
            transcript = transcript
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VoiceAssistantUiState()
    )

    private var activeJob: Job? = null

    fun toggleConversation() {
        val currentState = uiState.value.voiceState
        if (currentState == VoiceState.IDLE) {
            activeJob = viewModelScope.launch {
                voiceRepository.startListening(uiState.value.currentLanguage)
            }
        } else {
            activeJob?.cancel()
            viewModelScope.launch {
                voiceRepository.stopConversation()
            }
        }
    }

    fun sendTextFallback(text: String) {
        if (text.isBlank() || uiState.value.voiceState != VoiceState.IDLE) return
        
        activeJob = viewModelScope.launch {
            voiceRepository.sendTextFallback(text, uiState.value.currentLanguage)
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        activeJob?.cancel()
        // Run synchronously or in NonCancellable if cleanup is required
    }
}
