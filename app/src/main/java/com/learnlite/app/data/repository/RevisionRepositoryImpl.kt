package com.learnlite.app.data.repository

import com.learnlite.app.data.local.dao.FlashcardDao
import com.learnlite.app.data.local.dao.LessonDao
import com.learnlite.app.data.local.dao.RevisionActivityDao
import com.learnlite.app.data.local.entity.FlashcardEntity
import com.learnlite.app.data.local.entity.RevisionActivityEntity
import com.learnlite.app.domain.model.Flashcard
import com.learnlite.app.domain.model.FlashcardRating
import com.learnlite.app.domain.model.RevisionActivity
import com.learnlite.app.domain.model.RevisionProgress
import com.learnlite.app.domain.model.RevisionRecommendation
import com.learnlite.app.domain.model.RevisionType
import com.learnlite.app.domain.model.RevisionUrgency
import com.learnlite.app.domain.model.WeaknessLevel
import com.learnlite.app.domain.repository.RevisionRepository
import com.learnlite.app.domain.repository.WeaknessAnalysisRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.UUID
import javax.inject.Inject

class RevisionRepositoryImpl @Inject constructor(
    private val flashcardDao: FlashcardDao,
    private val revisionActivityDao: RevisionActivityDao,
    private val lessonDao: LessonDao,
    private val weaknessAnalysisRepository: WeaknessAnalysisRepository
) : RevisionRepository {

    override fun getRevisionRecommendations(): Flow<List<RevisionRecommendation>> {
        val now = System.currentTimeMillis()
        return combine(
            weaknessAnalysisRepository.getWeaknessReport(),
            flashcardDao.getDueFlashcards(now),
            lessonDao.getAllLessons()
        ) { weaknessReport, dueCards, lessons ->
            val list = mutableListOf<RevisionRecommendation>()

            // 1. Weak topics (Urgency HIGH)
            weaknessReport.weakTopics.forEach { weak ->
                list.add(
                    RevisionRecommendation(
                        id = "rev-weak-${weak.topic}",
                        topic = weak.topic,
                        title = "Practice Weak Topic: ${weak.topic}",
                        type = RevisionType.PRACTICE_QUIZ,
                        urgency = RevisionUrgency.HIGH,
                        reason = "Accuracy is currently ${String.format("%.1f", weak.accuracyPercentage)}%. A quick quiz will reinforce concept gaps.",
                        actionPayload = weak.topic
                    )
                )
            }

            // 2. Due Flashcards (Urgency HIGH / MEDIUM)
            if (dueCards.isNotEmpty()) {
                list.add(
                    RevisionRecommendation(
                        id = "rev-flashcards-due",
                        topic = "Flashcards",
                        title = "${dueCards.size} Flashcard${if (dueCards.size > 1) "s" else ""} Ready for Review",
                        type = RevisionType.FLASHCARD,
                        urgency = if (dueCards.size >= 5) RevisionUrgency.HIGH else RevisionUrgency.MEDIUM,
                        reason = "Spaced repetition intervals indicate these concepts need memory refreshment today.",
                        actionPayload = dueCards.size.toString()
                    )
                )
            }

            // 3. Unfinished lessons (Urgency MEDIUM)
            val unfinished = lessons.filter { !it.isCompleted }
            unfinished.take(2).forEach { lesson ->
                list.add(
                    RevisionRecommendation(
                        id = "rev-lesson-${lesson.id}",
                        topic = lesson.title,
                        title = "Complete Lesson: ${lesson.title}",
                        type = RevisionType.UNFINISHED_LESSON,
                        urgency = RevisionUrgency.MEDIUM,
                        reason = "Lesson is ${lesson.durationMinutes} minutes. Finishing it completes foundational concepts.",
                        actionPayload = lesson.id
                    )
                )
            }

            // 4. Improving topics (Urgency LOW)
            weaknessReport.improvingTopics.take(1).forEach { imp ->
                list.add(
                    RevisionRecommendation(
                        id = "rev-imp-${imp.topic}",
                        topic = imp.topic,
                        title = "Reinforce Mastery: ${imp.topic}",
                        type = RevisionType.PRACTICE_QUIZ,
                        urgency = RevisionUrgency.LOW,
                        reason = "Steady progress (${String.format("%.1f", imp.accuracyPercentage)}%). One more practice run will lock it into Strong.",
                        actionPayload = imp.topic
                    )
                )
            }

            // Fallback recommendation if empty
            if (list.isEmpty()) {
                list.add(
                    RevisionRecommendation(
                        id = "rev-default-1",
                        topic = "Daily Warmup",
                        title = "Explore Practice Quizzes & Flashcards",
                        type = RevisionType.PRACTICE_QUIZ,
                        urgency = RevisionUrgency.MEDIUM,
                        reason = "Keep your study momentum going with a quick 5-minute review session.",
                        actionPayload = "General"
                    )
                )
            }

            list
        }
    }

    override fun getDueFlashcards(): Flow<List<Flashcard>> {
        val now = System.currentTimeMillis()
        return flashcardDao.getDueFlashcards(now).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getAllFlashcards(): Flow<List<Flashcard>> {
        return flashcardDao.getAllFlashcards().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun rateFlashcard(flashcardId: String, rating: FlashcardRating) {
        val entity = flashcardDao.getFlashcardById(flashcardId) ?: return
        val now = System.currentTimeMillis()
        val oneDayMillis = 86_400_000L

        val (newIntervalDays, diffLevel) = when (rating) {
            FlashcardRating.AGAIN -> Pair(1, "HARD")
            FlashcardRating.DIFFICULT -> {
                val nextInterval = if (entity.intervalDays <= 1) 2 else entity.intervalDays + 1
                Pair(nextInterval, "NORMAL")
            }
            FlashcardRating.KNOWN -> {
                val nextInterval = if (entity.intervalDays <= 1) 3 else entity.intervalDays * 2
                Pair(nextInterval, "EASY")
            }
        }

        val updatedEntity = entity.copy(
            lastReviewedTimestamp = now,
            reviewCount = entity.reviewCount + 1,
            intervalDays = newIntervalDays,
            nextReviewTimestamp = now + (newIntervalDays * oneDayMillis),
            difficultyLevel = diffLevel
        )
        flashcardDao.updateFlashcard(updatedEntity)

        // Record revision activity
        val activity = RevisionActivityEntity(
            id = UUID.randomUUID().toString(),
            activityType = "FLASHCARD",
            topic = entity.topic,
            title = "Flashcard: ${entity.question.take(30)}...",
            timestamp = now,
            scoreOrSummary = "Rated $rating (Next review in $newIntervalDays day${if (newIntervalDays > 1) "s" else ""})"
        )
        revisionActivityDao.insertActivity(activity)
    }

    override suspend fun saveFlashcard(flashcard: Flashcard) {
        val entity = FlashcardEntity(
            id = flashcard.id,
            topic = flashcard.topic,
            question = flashcard.question,
            answer = flashcard.answer,
            language = flashcard.language,
            sourceLessonId = flashcard.sourceLessonId,
            lastReviewedTimestamp = flashcard.lastReviewedTimestamp,
            reviewCount = flashcard.reviewCount,
            intervalDays = flashcard.intervalDays,
            nextReviewTimestamp = flashcard.nextReviewTimestamp,
            difficultyLevel = flashcard.difficultyLevel
        )
        flashcardDao.insertFlashcard(entity)
    }

    override fun getDailyRevisionProgress(): Flow<RevisionProgress> {
        val startOfDay = getStartOfDayTimestamp()
        return revisionActivityDao.getActivitiesSince(startOfDay).map { activities ->
            val count = activities.size
            val goal = 5
            val percentage = (count.toFloat() / goal.toFloat()).coerceAtMost(1f) * 100f
            RevisionProgress(
                dailyGoalActivities = goal,
                completedActivitiesCount = count,
                progressPercentage = percentage,
                completedToday = activities.map {
                    RevisionActivity(
                        id = it.id,
                        activityType = it.activityType,
                        topic = it.topic,
                        title = it.title,
                        timestamp = it.timestamp,
                        scoreOrSummary = it.scoreOrSummary
                    )
                }
            )
        }
    }

    override suspend fun recordRevisionActivity(activity: RevisionActivity) {
        val entity = RevisionActivityEntity(
            id = activity.id,
            activityType = activity.activityType,
            topic = activity.topic,
            title = activity.title,
            timestamp = activity.timestamp,
            scoreOrSummary = activity.scoreOrSummary
        )
        revisionActivityDao.insertActivity(entity)
    }

    private fun getStartOfDayTimestamp(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun FlashcardEntity.toDomain() = Flashcard(
        id = id,
        topic = topic,
        question = question,
        answer = answer,
        language = language,
        sourceLessonId = sourceLessonId,
        lastReviewedTimestamp = lastReviewedTimestamp,
        reviewCount = reviewCount,
        intervalDays = intervalDays,
        nextReviewTimestamp = nextReviewTimestamp,
        difficultyLevel = difficultyLevel
    )
}
