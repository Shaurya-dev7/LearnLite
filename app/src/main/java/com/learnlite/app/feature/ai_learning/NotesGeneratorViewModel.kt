package com.learnlite.app.feature.ai_learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.ContentProcessingState
import com.learnlite.app.domain.model.GeneratedNotes
import com.learnlite.app.domain.repository.LanguageRepository
import com.learnlite.app.domain.repository.NotesGeneratorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotesGeneratorUiState(
    val currentLanguage: String = "English",
    val processingState: ContentProcessingState = ContentProcessingState.Idle,
    val savedNotes: List<GeneratedNotes> = emptyList()
)

@HiltViewModel
class NotesGeneratorViewModel @Inject constructor(
    private val repository: NotesGeneratorRepository,
    languageRepository: LanguageRepository
) : ViewModel() {

    private val _processingState = MutableStateFlow<ContentProcessingState>(ContentProcessingState.Idle)

    val uiState: StateFlow<NotesGeneratorUiState> = combine(
        languageRepository.currentLanguage,
        _processingState,
        repository.getSavedNotes()
    ) { lang, state, notes ->
        NotesGeneratorUiState(lang, state, notes)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NotesGeneratorUiState()
    )

    fun generateNotes(title: String, sourceText: String) {
        if (_processingState.value is ContentProcessingState.Loading) return
        
        viewModelScope.launch {
            _processingState.value = ContentProcessingState.Loading
            
            val result = repository.generateNotes(sourceText, title, uiState.value.currentLanguage)
            if (result.isSuccess) {
                _processingState.value = ContentProcessingState.Success(result.getOrNull()!!)
            } else {
                _processingState.value = ContentProcessingState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    fun saveCurrentNotes() {
        val state = _processingState.value
        if (state is ContentProcessingState.Success<*>) {
            val notes = state.data as? GeneratedNotes ?: return
            viewModelScope.launch {
                repository.saveNotes(notes)
            }
        }
    }
    
    fun resetState() {
        _processingState.value = ContentProcessingState.Idle
    }
}
