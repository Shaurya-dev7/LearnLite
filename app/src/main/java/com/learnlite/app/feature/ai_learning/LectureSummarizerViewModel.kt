package com.learnlite.app.feature.ai_learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.ContentProcessingState
import com.learnlite.app.domain.model.LectureSummary
import com.learnlite.app.domain.repository.LanguageRepository
import com.learnlite.app.domain.repository.LectureProcessingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LectureSummarizerUiState(
    val currentLanguage: String = "English",
    val processingState: ContentProcessingState = ContentProcessingState.Idle,
    val savedSummaries: List<LectureSummary> = emptyList()
)

@HiltViewModel
class LectureSummarizerViewModel @Inject constructor(
    private val repository: LectureProcessingRepository,
    languageRepository: LanguageRepository
) : ViewModel() {

    private val _processingState = MutableStateFlow<ContentProcessingState>(ContentProcessingState.Idle)
    
    val uiState: StateFlow<LectureSummarizerUiState> = combine(
        languageRepository.currentLanguage,
        _processingState,
        repository.getSavedSummaries()
    ) { lang, state, summaries ->
        LectureSummarizerUiState(lang, state, summaries)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LectureSummarizerUiState()
    )

    fun generateSummary(transcript: String) {
        if (_processingState.value is ContentProcessingState.Loading) return
        
        viewModelScope.launch {
            _processingState.value = ContentProcessingState.Loading
            
            val result = repository.generateSummary(transcript, uiState.value.currentLanguage)
            if (result.isSuccess) {
                _processingState.value = ContentProcessingState.Success(result.getOrNull()!!)
            } else {
                _processingState.value = ContentProcessingState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    fun saveCurrentSummary() {
        val state = _processingState.value
        if (state is ContentProcessingState.Success<*>) {
            val summary = state.data as? LectureSummary ?: return
            viewModelScope.launch {
                repository.saveSummary(summary)
            }
        }
    }
    
    fun resetState() {
        _processingState.value = ContentProcessingState.Idle
    }
}
