package com.learnlite.app.feature.ai_learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.ContentProcessingState
import com.learnlite.app.domain.model.Quiz
import com.learnlite.app.domain.model.QuizAttempt
import com.learnlite.app.domain.repository.LanguageRepository
import com.learnlite.app.domain.repository.QuizGeneratorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class QuizGeneratorUiState(
    val currentLanguage: String = "English",
    val processingState: ContentProcessingState = ContentProcessingState.Idle,
    val currentQuestionIndex: Int = 0,
    val selectedAnswers: Map<String, Int> = emptyMap(),
    val isSubmitted: Boolean = false,
    val score: Int = 0
)

@HiltViewModel
class QuizGeneratorViewModel @Inject constructor(
    private val repository: QuizGeneratorRepository,
    languageRepository: LanguageRepository
) : ViewModel() {

    private val _processingState = MutableStateFlow<ContentProcessingState>(ContentProcessingState.Idle)
    private val _currentQuestionIndex = MutableStateFlow(0)
    private val _selectedAnswers = MutableStateFlow<Map<String, Int>>(emptyMap())
    private val _isSubmitted = MutableStateFlow(false)
    private val _score = MutableStateFlow(0)

    val uiState: StateFlow<QuizGeneratorUiState> = combine(
        languageRepository.currentLanguage,
        _processingState,
        _currentQuestionIndex,
        _selectedAnswers,
        _isSubmitted,
        _score
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        QuizGeneratorUiState(
            currentLanguage = args[0] as String,
            processingState = args[1] as ContentProcessingState,
            currentQuestionIndex = args[2] as Int,
            selectedAnswers = args[3] as Map<String, Int>,
            isSubmitted = args[4] as Boolean,
            score = args[5] as Int
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = QuizGeneratorUiState()
    )

    fun generateQuiz(sourceText: String, questionCount: Int, difficulty: String) {
        if (_processingState.value is ContentProcessingState.Loading) return
        
        viewModelScope.launch {
            _processingState.value = ContentProcessingState.Loading
            _currentQuestionIndex.value = 0
            _selectedAnswers.value = emptyMap()
            _isSubmitted.value = false
            
            val result = repository.generateQuiz(sourceText, questionCount, difficulty, uiState.value.currentLanguage)
            if (result.isSuccess) {
                _processingState.value = ContentProcessingState.Success(result.getOrNull()!!)
            } else {
                _processingState.value = ContentProcessingState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    fun selectAnswer(questionId: String, optionIndex: Int) {
        if (_isSubmitted.value) return
        val current = _selectedAnswers.value.toMutableMap()
        current[questionId] = optionIndex
        _selectedAnswers.value = current
    }
    
    fun nextQuestion() {
        val quiz = (_processingState.value as? ContentProcessingState.Success<*>)?.data as? Quiz ?: return
        if (_currentQuestionIndex.value < quiz.questions.size - 1) {
            _currentQuestionIndex.value++
        }
    }
    
    fun previousQuestion() {
        if (_currentQuestionIndex.value > 0) {
            _currentQuestionIndex.value--
        }
    }

    fun submitQuiz() {
        val quiz = (_processingState.value as? ContentProcessingState.Success<*>)?.data as? Quiz ?: return
        val answers = _selectedAnswers.value
        
        var calculatedScore = 0
        quiz.questions.forEach { q ->
            if (answers[q.id] == q.correctOptionIndex) {
                calculatedScore++
            }
        }
        _score.value = calculatedScore
        _isSubmitted.value = true
        
        // Save Attempt
        viewModelScope.launch {
            repository.saveQuizAttempt(
                QuizAttempt(
                    id = UUID.randomUUID().toString(),
                    quizId = quiz.id,
                    topic = quiz.topic,
                    quizTitle = quiz.title,
                    selectedAnswers = answers,
                    score = calculatedScore,
                    totalQuestions = quiz.questions.size,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun resetState() {
        _processingState.value = ContentProcessingState.Idle
        _currentQuestionIndex.value = 0
        _selectedAnswers.value = emptyMap()
        _isSubmitted.value = false
        _score.value = 0
    }
}
