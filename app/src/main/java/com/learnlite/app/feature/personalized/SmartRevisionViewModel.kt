package com.learnlite.app.feature.personalized

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.Flashcard
import com.learnlite.app.domain.model.FlashcardRating
import com.learnlite.app.domain.model.RevisionProgress
import com.learnlite.app.domain.model.RevisionRecommendation
import com.learnlite.app.domain.repository.RevisionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SmartRevisionUiState(
    val recommendations: List<RevisionRecommendation> = emptyList(),
    val flashcardsQueue: List<Flashcard> = emptyList(),
    val currentCardIndex: Int = 0,
    val isCardFlipped: Boolean = false,
    val dailyProgress: RevisionProgress = RevisionProgress(
        dailyGoalActivities = 5,
        completedActivitiesCount = 0,
        progressPercentage = 0f,
        completedToday = emptyList()
    ),
    val isSessionCompleted: Boolean = false,
    val sessionReviewedCount: Int = 0
)

@HiltViewModel
class SmartRevisionViewModel @Inject constructor(
    private val revisionRepository: RevisionRepository
) : ViewModel() {

    private val _currentCardIndex = MutableStateFlow(0)
    private val _isCardFlipped = MutableStateFlow(false)
    private val _isSessionCompleted = MutableStateFlow(false)
    private val _sessionReviewedCount = MutableStateFlow(0)

    val uiState: StateFlow<SmartRevisionUiState> = combine(
        revisionRepository.getRevisionRecommendations(),
        revisionRepository.getDueFlashcards(),
        revisionRepository.getAllFlashcards(),
        revisionRepository.getDailyRevisionProgress(),
        _currentCardIndex,
        _isCardFlipped,
        _isSessionCompleted,
        _sessionReviewedCount
    ) { params ->
        @Suppress("UNCHECKED_CAST")
        val recommendations = params[0] as List<RevisionRecommendation>
        @Suppress("UNCHECKED_CAST")
        val dueCards = params[1] as List<Flashcard>
        @Suppress("UNCHECKED_CAST")
        val allCards = params[2] as List<Flashcard>
        val progress = params[3] as RevisionProgress
        val cardIndex = params[4] as Int
        val isFlipped = params[5] as Boolean
        val sessionDone = params[6] as Boolean
        val reviewedCount = params[7] as Int

        val activeQueue = if (dueCards.isNotEmpty()) dueCards else allCards

        SmartRevisionUiState(
            recommendations = recommendations,
            flashcardsQueue = activeQueue,
            currentCardIndex = cardIndex.coerceAtMost((activeQueue.size - 1).coerceAtLeast(0)),
            isCardFlipped = isFlipped,
            dailyProgress = progress,
            isSessionCompleted = sessionDone,
            sessionReviewedCount = reviewedCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SmartRevisionUiState()
    )

    fun flipCard() {
        _isCardFlipped.value = !_isCardFlipped.value
    }

    fun rateCurrentCard(rating: FlashcardRating) {
        val state = uiState.value
        val queue = state.flashcardsQueue
        if (queue.isEmpty()) return

        val currentCard = queue.getOrNull(state.currentCardIndex) ?: return

        viewModelScope.launch {
            revisionRepository.rateFlashcard(currentCard.id, rating)
            _sessionReviewedCount.value = _sessionReviewedCount.value + 1

            if (state.currentCardIndex >= queue.size - 1) {
                _isSessionCompleted.value = true
                _isCardFlipped.value = false
            } else {
                _currentCardIndex.value = state.currentCardIndex + 1
                _isCardFlipped.value = false
            }
        }
    }

    fun restartFlashcardSession() {
        _currentCardIndex.value = 0
        _isCardFlipped.value = false
        _isSessionCompleted.value = false
        _sessionReviewedCount.value = 0
    }
}
