package com.learnlite.app.feature.ai_tutor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.TutorMessage
import com.learnlite.app.domain.repository.LanguageRepository
import com.learnlite.app.domain.repository.TutorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TutorUiState(
    val messages: List<TutorMessage> = emptyList(),
    val isTyping: Boolean = false,
    val currentLanguage: String = "English",
    val error: String? = null
)

@HiltViewModel
class TutorViewModel @Inject constructor(
    private val tutorRepository: TutorRepository,
    languageRepository: LanguageRepository
) : ViewModel() {

    private val _isTyping = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TutorUiState> = combine(
        tutorRepository.getConversationHistory(),
        _isTyping,
        languageRepository.currentLanguage,
        _error
    ) { messages, isTyping, language, error ->
        TutorUiState(
            messages = messages,
            isTyping = isTyping,
            currentLanguage = language,
            error = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TutorUiState()
    )

    fun sendMessage(content: String) {
        if (content.isBlank() || _isTyping.value) return

        viewModelScope.launch {
            _isTyping.value = true
            _error.value = null
            
            val language = uiState.value.currentLanguage
            val result = tutorRepository.sendMessage(content, language)
            
            if (result.isFailure) {
                _error.value = result.exceptionOrNull()?.message ?: "An error occurred"
            }
            
            _isTyping.value = false
        }
    }

    fun clearConversation() {
        viewModelScope.launch {
            tutorRepository.clearHistory()
        }
    }
}
