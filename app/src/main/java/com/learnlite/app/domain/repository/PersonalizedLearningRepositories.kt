package com.learnlite.app.domain.repository

import com.learnlite.app.domain.model.ActivityEvent
import com.learnlite.app.domain.model.Flashcard
import com.learnlite.app.domain.model.FlashcardRating
import com.learnlite.app.domain.model.LearningProgressSummary
import com.learnlite.app.domain.model.QuizAttempt
import com.learnlite.app.domain.model.RevisionActivity
import com.learnlite.app.domain.model.RevisionProgress
import com.learnlite.app.domain.model.RevisionRecommendation
import com.learnlite.app.domain.model.StudyPlanGeneratorParams
import com.learnlite.app.domain.model.StudySession
import com.learnlite.app.domain.model.TopicAccuracy
import com.learnlite.app.domain.model.WeaknessAnalysisReport
import kotlinx.coroutines.flow.Flow

interface WeaknessAnalysisRepository {
    fun getWeaknessReport(): Flow<WeaknessAnalysisReport>
    fun getTopicAccuracy(topic: String): Flow<TopicAccuracy?>
    suspend fun recordQuizAttempt(attempt: QuizAttempt)
}

interface RevisionRepository {
    fun getRevisionRecommendations(): Flow<List<RevisionRecommendation>>
    fun getDueFlashcards(): Flow<List<Flashcard>>
    fun getAllFlashcards(): Flow<List<Flashcard>>
    suspend fun rateFlashcard(flashcardId: String, rating: FlashcardRating)
    suspend fun saveFlashcard(flashcard: Flashcard)
    fun getDailyRevisionProgress(): Flow<RevisionProgress>
    suspend fun recordRevisionActivity(activity: RevisionActivity)
}

interface StudyPlannerRepository {
    fun getSessionsForDate(date: String): Flow<List<StudySession>>
    fun getAllSessions(): Flow<List<StudySession>>
    suspend fun saveSession(session: StudySession)
    suspend fun toggleSessionCompleted(sessionId: String, isCompleted: Boolean)
    suspend fun deleteSession(sessionId: String)
    suspend fun generateStudyPlan(params: StudyPlanGeneratorParams): List<StudySession>
}

interface LearningProgressRepository {
    fun getLearningProgressSummary(): Flow<LearningProgressSummary>
    fun getRecentActivities(limit: Int = 10): Flow<List<ActivityEvent>>
}
