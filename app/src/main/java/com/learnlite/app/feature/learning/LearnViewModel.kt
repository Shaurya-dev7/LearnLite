package com.learnlite.app.feature.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.Course
import com.learnlite.app.domain.repository.LanguageRepository
import com.learnlite.app.domain.repository.LearnRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LearnViewModel @Inject constructor(
    private val learnRepository: LearnRepository,
    languageRepository: LanguageRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            learnRepository.initializeDemoData()
        }
    }

    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<LearnUiState> = combine(
        languageRepository.currentLanguage.flatMapLatest { lang ->
            learnRepository.getCoursesByLanguage(lang)
        },
        searchQuery
    ) { courses, query ->
        val filtered = if (query.isBlank()) courses else courses.filter {
            it.title.contains(query, ignoreCase = true) || it.subject.contains(query, ignoreCase = true)
        }
        LearnUiState.Success(filtered)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LearnUiState.Loading
    )

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
    }
}

sealed interface LearnUiState {
    object Loading : LearnUiState
    data class Success(val courses: List<Course>) : LearnUiState
    data class Error(val message: String) : LearnUiState
}
