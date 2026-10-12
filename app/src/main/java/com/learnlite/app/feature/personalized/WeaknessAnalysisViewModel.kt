package com.learnlite.app.feature.personalized

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.WeaknessAnalysisReport
import com.learnlite.app.domain.repository.WeaknessAnalysisRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class WeaknessAnalysisUiState(
    val isLoading: Boolean = true,
    val report: WeaknessAnalysisReport = WeaknessAnalysisReport(
        totalQuizzesAttempted = 0,
        totalQuestionsAttempted = 0,
        overallAccuracyPercentage = 0f,
        strongTopics = emptyList(),
        improvingTopics = emptyList(),
        weakTopics = emptyList(),
        insufficientDataTopics = emptyList(),
        recentQuizzes = emptyList(),
        recommendedActions = emptyList()
    ),
    val selectedFilter: String? = null
)

@HiltViewModel
class WeaknessAnalysisViewModel @Inject constructor(
    private val repository: WeaknessAnalysisRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow<String?>(null)

    val uiState: StateFlow<WeaknessAnalysisUiState> = combine(
        repository.getWeaknessReport(),
        _selectedFilter
    ) { report, filter ->
        WeaknessAnalysisUiState(
            isLoading = false,
            report = report,
            selectedFilter = filter
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WeaknessAnalysisUiState()
    )

    fun setFilter(topic: String?) {
        _selectedFilter.value = if (_selectedFilter.value == topic) null else topic
    }
}
