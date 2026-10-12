package com.learnlite.app.data.repository

import com.learnlite.app.data.local.dao.LessonDao
import com.learnlite.app.data.local.dao.RevisionActivityDao
import com.learnlite.app.data.local.dao.StudySessionDao
import com.learnlite.app.data.local.entity.RevisionActivityEntity
import com.learnlite.app.data.local.entity.StudySessionEntity
import com.learnlite.app.domain.model.SessionPriority
import com.learnlite.app.domain.model.StudyPlanGeneratorParams
import com.learnlite.app.domain.model.StudySession
import com.learnlite.app.domain.repository.StudyPlannerRepository
import com.learnlite.app.domain.repository.WeaknessAnalysisRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class StudyPlannerRepositoryImpl @Inject constructor(
    private val studySessionDao: StudySessionDao,
    private val lessonDao: LessonDao,
    private val revisionActivityDao: RevisionActivityDao,
    private val weaknessAnalysisRepository: WeaknessAnalysisRepository
) : StudyPlannerRepository {

    override fun getSessionsForDate(date: String): Flow<List<StudySession>> {
        return studySessionDao.getSessionsForDate(date).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getAllSessions(): Flow<List<StudySession>> {
        return studySessionDao.getAllSessions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveSession(session: StudySession) {
        studySessionDao.insertSession(session.toEntity())
    }

    override suspend fun toggleSessionCompleted(sessionId: String, isCompleted: Boolean) {
        val entity = studySessionDao.getSessionById(sessionId) ?: return
        val now = System.currentTimeMillis()
        val updated = entity.copy(
            isCompleted = isCompleted,
            completedTimestamp = if (isCompleted) now else null
        )
        studySessionDao.updateSession(updated)

        if (isCompleted) {
            // Also log to revision activities
            revisionActivityDao.insertActivity(
                RevisionActivityEntity(
                    id = UUID.randomUUID().toString(),
                    activityType = "STUDY_SESSION",
                    topic = updated.topic,
                    title = "Completed Session: ${updated.topic}",
                    timestamp = now,
                    scoreOrSummary = "${updated.durationMinutes} min study block in ${updated.subject}"
                )
            )
        }
    }

    override suspend fun deleteSession(sessionId: String) {
        studySessionDao.deleteSession(sessionId)
    }

    override suspend fun generateStudyPlan(params: StudyPlanGeneratorParams): List<StudySession> {
        val weaknessReport = weaknessAnalysisRepository.getWeaknessReport().first()
        val allLessons = lessonDao.getAllLessons().first()

        val generatedSessions = mutableListOf<StudySession>()
        val weakTopicNames = weaknessReport.weakTopics.map { it.topic }

        // Determine session duration slot sizes (e.g., 30 mins or 45 mins)
        val dailyCap = params.dailyAvailableMinutes.coerceIn(15, 300)
        val sessionDuration = if (dailyCap >= 60) 30 else dailyCap
        val sessionsPerDay = (dailyCap / sessionDuration).coerceAtLeast(1)

        val baseHour = when (params.preferredPeriod.lowercase()) {
            "morning" -> 9
            "afternoon" -> 14
            "evening" -> 18
            else -> 10
        }

        params.targetDates.forEach { date ->
            var scheduledMinutesToday = 0
            var currentHour = baseHour
            var currentMinute = 0

            for (slotIndex in 0 until sessionsPerDay) {
                if (scheduledMinutesToday + sessionDuration > dailyCap) break

                // Prioritize subjects and topics:
                // 1. Weak topic if exists and matches subject
                // 2. Incomplete lesson
                // 3. Round-robin topic
                val subject = if (params.subjects.isNotEmpty()) {
                    params.subjects[slotIndex % params.subjects.size]
                } else "General Studies"

                val weakTopicForSubject = weakTopicNames.firstOrNull { wt ->
                    wt.contains(subject, ignoreCase = true) || subject.contains(wt, ignoreCase = true)
                }

                val incompleteLesson = allLessons.firstOrNull { l ->
                    !l.isCompleted && (weakTopicForSubject == null || l.title.contains(weakTopicForSubject, ignoreCase = true))
                }

                val topicName = weakTopicForSubject 
                    ?: incompleteLesson?.title 
                    ?: "$subject Concept Review"

                val priority = when {
                    weakTopicForSubject != null -> SessionPriority.HIGH
                    incompleteLesson != null -> SessionPriority.MEDIUM
                    else -> SessionPriority.LOW
                }

                val formattedTime = String.format("%02d:%02d %s", 
                    if (currentHour > 12) currentHour - 12 else if (currentHour == 0) 12 else currentHour,
                    currentMinute,
                    if (currentHour >= 12) "PM" else "AM"
                )

                val session = StudySession(
                    id = UUID.randomUUID().toString(),
                    subject = subject,
                    topic = topicName,
                    plannedDate = date,
                    startTime = formattedTime,
                    durationMinutes = sessionDuration,
                    priority = priority,
                    isCompleted = false,
                    linkedLessonId = incompleteLesson?.id
                )

                generatedSessions.add(session)
                scheduledMinutesToday += sessionDuration

                // Increment slot time by duration + 5 min break to prevent overlap
                val nextTotalMinutes = currentMinute + sessionDuration + 5
                currentHour += nextTotalMinutes / 60
                currentMinute = nextTotalMinutes % 60
            }
        }

        // Persist generated sessions
        studySessionDao.insertSessions(generatedSessions.map { it.toEntity() })

        return generatedSessions
    }

    private fun StudySessionEntity.toDomain() = StudySession(
        id = id,
        subject = subject,
        topic = topic,
        plannedDate = plannedDate,
        startTime = startTime,
        durationMinutes = durationMinutes,
        priority = try { SessionPriority.valueOf(priority) } catch (_: Exception) { SessionPriority.MEDIUM },
        isCompleted = isCompleted,
        completedTimestamp = completedTimestamp,
        linkedLessonId = linkedLessonId,
        linkedQuizId = linkedQuizId
    )

    private fun StudySession.toEntity() = StudySessionEntity(
        id = id,
        subject = subject,
        topic = topic,
        plannedDate = plannedDate,
        startTime = startTime,
        durationMinutes = durationMinutes,
        priority = priority.name,
        isCompleted = isCompleted,
        completedTimestamp = completedTimestamp,
        linkedLessonId = linkedLessonId,
        linkedQuizId = linkedQuizId
    )
}
