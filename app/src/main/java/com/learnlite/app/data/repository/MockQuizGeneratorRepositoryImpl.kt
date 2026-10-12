package com.learnlite.app.data.repository

import com.learnlite.app.data.local.dao.QuizAttemptDao
import com.learnlite.app.data.local.entity.QuizAttemptEntity
import com.learnlite.app.domain.model.Quiz
import com.learnlite.app.domain.model.QuizAttempt
import com.learnlite.app.domain.model.QuizQuestion
import com.learnlite.app.domain.repository.QuizGeneratorRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class MockQuizGeneratorRepositoryImpl @Inject constructor(
    private val quizAttemptDao: QuizAttemptDao
) : QuizGeneratorRepository {

    override suspend fun generateQuiz(sourceText: String, questionCount: Int, difficulty: String, language: String): Result<Quiz> {
        delay(1200)
        
        if (sourceText.isBlank()) return Result.failure(Exception("Source text is required to generate a quiz."))
        
        val actualCount = if (questionCount > 5) 5 else questionCount // Demo limit
        
        val detectedTopic = when {
            sourceText.contains("math", ignoreCase = true) || sourceText.contains("algebra", ignoreCase = true) || sourceText.contains("triangle", ignoreCase = true) -> "Mathematics"
            sourceText.contains("science", ignoreCase = true) || sourceText.contains("photo", ignoreCase = true) || sourceText.contains("plant", ignoreCase = true) -> "Science"
            sourceText.contains("grammar", ignoreCase = true) || sourceText.contains("noun", ignoreCase = true) || sourceText.contains("verb", ignoreCase = true) -> "English Grammar"
            else -> "General Knowledge"
        }

        val questions = List(actualCount) { index ->
            QuizQuestion(
                id = UUID.randomUUID().toString(),
                text = "Question ${index + 1}: Key concept from ${detectedTopic}?",
                options = listOf("Concept A", "Concept B (Key Rule)", "Concept C", "Concept D"),
                correctOptionIndex = 1,
                explanation = "Concept B is the correct foundational principle for this topic."
            )
        }
        
        val quiz = Quiz(
            id = UUID.randomUUID().toString(),
            title = "$detectedTopic Practice Quiz",
            topic = detectedTopic,
            language = language,
            difficulty = difficulty,
            questions = questions
        )
        
        return Result.success(quiz)
    }

    override suspend fun saveQuizAttempt(attempt: QuizAttempt) {
        val questionsAttempted = if (attempt.selectedAnswers.isNotEmpty()) attempt.selectedAnswers.size else attempt.totalQuestions
        val correctAnswers = attempt.score
        val incorrectAnswers = (questionsAttempted - correctAnswers).coerceAtLeast(0)

        val entity = QuizAttemptEntity(
            id = attempt.id,
            quizId = attempt.quizId,
            quizTitle = attempt.quizTitle.ifBlank { "Practice Quiz" },
            topic = attempt.topic.ifBlank { "General" },
            score = attempt.score,
            totalQuestions = attempt.totalQuestions,
            questionsAttempted = questionsAttempted,
            correctAnswers = correctAnswers,
            incorrectAnswers = incorrectAnswers,
            timestamp = attempt.timestamp,
            selectedAnswersJson = attempt.selectedAnswers.entries.joinToString(",") { "${it.key}:${it.value}" }
        )
        quizAttemptDao.insertAttempt(entity)
    }

    override fun getQuizHistory(): Flow<List<QuizAttempt>> {
        return quizAttemptDao.getAllAttempts().map { entities ->
            entities.map { entity ->
                val answers = if (entity.selectedAnswersJson.isBlank()) emptyMap()
                else {
                    entity.selectedAnswersJson.split(",").mapNotNull {
                        val parts = it.split(":")
                        if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 0) else null
                    }.toMap()
                }
                QuizAttempt(
                    id = entity.id,
                    quizId = entity.quizId,
                    topic = entity.topic,
                    quizTitle = entity.quizTitle,
                    selectedAnswers = answers,
                    score = entity.score,
                    totalQuestions = entity.totalQuestions,
                    timestamp = entity.timestamp
                )
            }
        }
    }
}
