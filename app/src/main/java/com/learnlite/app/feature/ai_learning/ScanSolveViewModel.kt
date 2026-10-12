package com.learnlite.app.feature.ai_learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.ContentProcessingState
import com.learnlite.app.domain.model.SolvedQuestion
import com.learnlite.app.domain.repository.LanguageRepository
import com.learnlite.app.domain.repository.ScanSolveRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScanSolveUiState(
    val currentLanguage: String = "English",
    val processingState: ContentProcessingState = ContentProcessingState.Idle,
    val selectedImagePath: String? = null,
    val selectedSubject: String = "Mathematics"
)

@HiltViewModel
class ScanSolveViewModel @Inject constructor(
    private val repository: ScanSolveRepository,
    languageRepository: LanguageRepository
) : ViewModel() {

    private val _processingState = MutableStateFlow<ContentProcessingState>(ContentProcessingState.Idle)
    private val _selectedImagePath = MutableStateFlow<String?>(null)
    private val _selectedSubject = MutableStateFlow("Mathematics")

    val uiState: StateFlow<ScanSolveUiState> = combine(
        languageRepository.currentLanguage,
        _processingState,
        _selectedImagePath,
        _selectedSubject
    ) { lang, state, imagePath, subject ->
        ScanSolveUiState(lang, state, imagePath, subject)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ScanSolveUiState()
    )
    
    val subjects = listOf("Mathematics", "Physics", "Chemistry", "Biology")

    fun selectImage(path: String) {
        _selectedImagePath.value = path
        _processingState.value = ContentProcessingState.Idle
    }

    fun clearImage() {
        _selectedImagePath.value = null
        _processingState.value = ContentProcessingState.Idle
    }

    fun setSubject(subject: String) {
        _selectedSubject.value = subject
    }

    fun solveQuestion() {
        val imagePath = _selectedImagePath.value
        if (imagePath.isNullOrBlank() || _processingState.value is ContentProcessingState.Loading) return
        
        viewModelScope.launch {
            _processingState.value = ContentProcessingState.Loading
            
            val result = repository.solveQuestion(imagePath, _selectedSubject.value, uiState.value.currentLanguage)
            if (result.isSuccess) {
                _processingState.value = ContentProcessingState.Success(result.getOrNull()!!)
            } else {
                _processingState.value = ContentProcessingState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    fun saveCurrentSolution() {
        val state = _processingState.value
        if (state is ContentProcessingState.Success<*>) {
            val solution = state.data as? SolvedQuestion ?: return
            viewModelScope.launch {
                repository.saveSolution(solution)
            }
        }
    }
    
    fun resetState() {
        _processingState.value = ContentProcessingState.Idle
    }
}
