package com.learnlite.app.domain.model

sealed interface ContentProcessingState {
    object Idle : ContentProcessingState
    object Loading : ContentProcessingState
    data class Success<T>(val data: T) : ContentProcessingState
    data class Error(val message: String) : ContentProcessingState
}

data class LectureSummary(
    val id: String,
    val sourceTitle: String,
    val summaryText: String,
    val keyTakeaways: List<String>,
    val importantTerms: Map<String, String>,
    val language: String,
    val timestamp: Long
)

data class GeneratedNotes(
    val id: String,
    val title: String,
    val overview: String,
    val keyConcepts: List<String>,
    val definitions: Map<String, String>,
    val revisionChecklist: List<String>,
    val sourceReference: String,
    val language: String,
    val timestamp: Long
)

data class QuizQuestion(
    val id: String,
    val text: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String
)

data class Quiz(
    val id: String,
    val title: String,
    val topic: String = "General",
    val language: String,
    val difficulty: String,
    val questions: List<QuizQuestion>
)

data class QuizAttempt(
    val id: String,
    val quizId: String,
    val topic: String = "General",
    val quizTitle: String = "Quiz",
    val selectedAnswers: Map<String, Int> = emptyMap(), // QuestionId -> Selected Option Index
    val score: Int,
    val totalQuestions: Int,
    val timestamp: Long
)

data class ScannedQuestion(
    val id: String,
    val imagePath: String,
    val subject: String,
    val timestamp: Long
)

data class SolvedQuestion(
    val id: String,
    val questionText: String,
    val stepByStepSolution: List<String>,
    val simplifiedExplanation: String,
    val language: String,
    val imagePath: String?,
    val timestamp: Long
)
