package com.learnlite.app.data.repository

import com.learnlite.app.data.local.dao.LessonDao
import com.learnlite.app.data.local.dao.QuizAttemptDao
import com.learnlite.app.data.local.entity.QuizAttemptEntity
import com.learnlite.app.domain.model.QuizAttempt
import com.learnlite.app.domain.model.TopicAccuracy
import com.learnlite.app.domain.model.WeaknessActionType
import com.learnlite.app.domain.model.WeaknessAnalysisReport
import com.learnlite.app.domain.model.WeaknessLevel
import com.learnlite.app.domain.model.WeaknessRecommendation
import com.learnlite.app.domain.repository.WeaknessAnalysisRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class WeaknessAnalysisRepositoryImpl @Inject constructor(
    private val quizAttemptDao: QuizAttemptDao,
    private val lessonDao: LessonDao
) : WeaknessAnalysisRepository {

    override fun getWeaknessReport(): Flow<WeaknessAnalysisReport> {
        return combine(
            quizAttemptDao.getAllAttempts(),
            lessonDao.getAllLessons()
        ) { attempts, lessons ->
            calculateReport(attempts, lessons.map { it.title to it.isCompleted })
        }
    }

    override fun getTopicAccuracy(topic: String): Flow<TopicAccuracy?> {
        return quizAttemptDao.getAttemptsForTopic(topic).map { attempts ->
            if (attempts.isEmpty()) null
            else {
                val singleTopicGroup = mapOf(topic to attempts)
                calculateTopicAccuracies(singleTopicGroup, emptyList()).firstOrNull()
            }
        }
    }

    override suspend fun recordQuizAttempt(attempt: QuizAttempt) {
        val questionsAttempted = if (attempt.selectedAnswers.isNotEmpty()) attempt.selectedAnswers.size else attempt.totalQuestions
        val correctAnswers = attempt.score
        val incorrectAnswers = (questionsAttempted - correctAnswers).coerceAtLeast(0)

        val entity = QuizAttemptEntity(
            id = attempt.id,
            quizId = attempt.quizId,
            quizTitle = attempt.quizTitle,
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

    private fun calculateReport(
        attempts: List<QuizAttemptEntity>,
        lessons: List<Pair<String, Boolean>>
    ): WeaknessAnalysisReport {
        if (attempts.isEmpty()) {
            return WeaknessAnalysisReport(
                totalQuizzesAttempted = 0,
                totalQuestionsAttempted = 0,
                overallAccuracyPercentage = 0f,
                strongTopics = emptyList(),
                improvingTopics = emptyList(),
                weakTopics = emptyList(),
                insufficientDataTopics = emptyList(),
                recentQuizzes = emptyList(),
                recommendedActions = listOf(
                    WeaknessRecommendation(
                        id = "rec-start-1",
                        topic = "Diagnostic",
                        title = "Take your first quiz",
                        reason = "Complete a quiz to detect your strengths and areas needing focus.",
                        actionType = WeaknessActionType.PRACTICE_QUIZ
                    )
                )
            )
        }

        val totalQuizzes = attempts.size
        var totalQuestions = 0
        var totalCorrect = 0
        attempts.forEach {
            totalQuestions += it.questionsAttempted
            totalCorrect += it.correctAnswers
        }

        val overallAccuracy = if (totalQuestions > 0) {
            (totalCorrect.toFloat() / totalQuestions.toFloat()) * 100f
        } else 0f

        val groupedByTopic = attempts.groupBy { it.topic }
        val topicAccuracies = calculateTopicAccuracies(groupedByTopic, lessons)

        val strong = topicAccuracies.filter { it.status == WeaknessLevel.STRONG }
        val improving = topicAccuracies.filter { it.status == WeaknessLevel.IMPROVING }
        val weak = topicAccuracies.filter { it.status == WeaknessLevel.NEEDS_PRACTICE }
        val insufficient = topicAccuracies.filter { it.status == WeaknessLevel.INSUFFICIENT_DATA }

        val recommendations = mutableListOf<WeaknessRecommendation>()

        // Weak topics: High priority
        weak.forEach { w ->
            recommendations.add(
                WeaknessRecommendation(
                    id = "rec-weak-${w.topic}",
                    topic = w.topic,
                    title = "Targeted Practice: ${w.topic}",
                    reason = "Accuracy is at ${String.format("%.1f", w.accuracyPercentage)}%. Focused revision will help master tricky questions.",
                    actionType = WeaknessActionType.PRACTICE_QUIZ,
                    targetId = w.topic
                )
            )
        }

        // Insufficient data topics: Recommend diagnostic
        insufficient.forEach { ins ->
            recommendations.add(
                WeaknessRecommendation(
                    id = "rec-ins-${ins.topic}",
                    topic = ins.topic,
                    title = "Attempt More Questions: ${ins.topic}",
                    reason = "Only ${ins.questionsAttempted} question(s) attempted so far. Attempt at least 5 for reliable insights.",
                    actionType = WeaknessActionType.PRACTICE_QUIZ,
                    targetId = ins.topic
                )
            )
        }

        // Improving topics: Reinforce
        improving.forEach { imp ->
            recommendations.add(
                WeaknessRecommendation(
                    id = "rec-imp-${imp.topic}",
                    topic = imp.topic,
                    title = "Review Core Lessons: ${imp.topic}",
                    reason = "Good progress at ${String.format("%.1f", imp.accuracyPercentage)}%! Reviewing notes will bring this into the Strong zone.",
                    actionType = WeaknessActionType.READ_LESSON,
                    targetId = imp.topic
                )
            )
        }

        val domainRecentQuizzes = attempts.take(5).map { entity ->
            val parsedAnswers = if (entity.selectedAnswersJson.isBlank()) emptyMap()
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
                selectedAnswers = parsedAnswers,
                score = entity.score,
                totalQuestions = entity.totalQuestions,
                timestamp = entity.timestamp
            )
        }

        return WeaknessAnalysisReport(
            totalQuizzesAttempted = totalQuizzes,
            totalQuestionsAttempted = totalQuestions,
            overallAccuracyPercentage = overallAccuracy,
            strongTopics = strong,
            improvingTopics = improving,
            weakTopics = weak,
            insufficientDataTopics = insufficient,
            recentQuizzes = domainRecentQuizzes,
            recommendedActions = recommendations
        )
    }

    private fun calculateTopicAccuracies(
        groupedByTopic: Map<String, List<QuizAttemptEntity>>,
        lessons: List<Pair<String, Boolean>>
    ): List<TopicAccuracy> {
        return groupedByTopic.map { (topic, list) ->
            val totalQuestionsAttempted = list.sumOf { it.questionsAttempted }
            val totalCorrect = list.sumOf { it.correctAnswers }
            val totalIncorrect = list.sumOf { it.incorrectAnswers }

            val accuracy = if (totalQuestionsAttempted > 0) {
                (totalCorrect.toFloat() / totalQuestionsAttempted.toFloat()) * 100f
            } else 0f

            val status = when {
                totalQuestionsAttempted < 5 -> WeaknessLevel.INSUFFICIENT_DATA
                accuracy < 50f -> WeaknessLevel.NEEDS_PRACTICE
                accuracy < 75f -> WeaknessLevel.IMPROVING
                else -> WeaknessLevel.STRONG
            }

            val lastDate = list.maxOfOrNull { it.timestamp }
            val lessonCompleted = lessons.any { (title, completed) ->
                title.contains(topic, ignoreCase = true) && completed
            }

            // Improvement delta over time if >= 2 attempts exist
            val improvementDelta: Float? = if (list.size >= 2) {
                val sorted = list.sortedBy { it.timestamp }
                val mid = sorted.size / 2
                val older = sorted.take(mid)
                val newer = sorted.drop(mid)

                val olderAttempted = older.sumOf { it.questionsAttempted }
                val olderCorrect = older.sumOf { it.correctAnswers }
                val olderAcc = if (olderAttempted > 0) (olderCorrect.toFloat() / olderAttempted.toFloat()) * 100f else 0f

                val newerAttempted = newer.sumOf { it.questionsAttempted }
                val newerCorrect = newer.sumOf { it.correctAnswers }
                val newerAcc = if (newerAttempted > 0) (newerCorrect.toFloat() / newerAttempted.toFloat()) * 100f else 0f

                newerAcc - olderAcc
            } else null

            TopicAccuracy(
                topic = topic,
                questionsAttempted = totalQuestionsAttempted,
                correctAnswers = totalCorrect,
                incorrectAnswers = totalIncorrect,
                accuracyPercentage = accuracy,
                status = status,
                lastPracticeDate = lastDate,
                lessonCompleted = lessonCompleted,
                improvementDelta = improvementDelta
            )
        }.sortedBy { it.accuracyPercentage }
    }
}
