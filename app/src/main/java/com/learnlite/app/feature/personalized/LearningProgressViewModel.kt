package com.learnlite.app.feature.personalized

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.LearningProgressSummary
import com.learnlite.app.domain.repository.LearningProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class LearningProgressUiState(
    val isLoading: Boolean = true,
    val summary: LearningProgressSummary? = null
)

@HiltViewModel
class LearningProgressViewModel @Inject constructor(
    repository: LearningProgressRepository
) : ViewModel() {

    val uiState: StateFlow<LearningProgressUiState> = repository.getLearningProgressSummary()
        .map { summary ->
            LearningProgressUiState(
                isLoading = false,
                summary = summary
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LearningProgressUiState(isLoading = true)
        )
}
