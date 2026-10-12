package com.learnlite.app.data.repository

import com.learnlite.app.data.local.dao.CourseDao
import com.learnlite.app.data.local.dao.LessonDao
import com.learnlite.app.data.local.dao.QuizAttemptDao
import com.learnlite.app.data.local.dao.RevisionActivityDao
import com.learnlite.app.data.local.dao.StudySessionDao
import com.learnlite.app.domain.model.ActivityEvent
import com.learnlite.app.domain.model.LearningProgressSummary
import com.learnlite.app.domain.model.SubjectProgress
import com.learnlite.app.domain.repository.LearningProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

class LearningProgressRepositoryImpl @Inject constructor(
    private val lessonDao: LessonDao,
    private val courseDao: CourseDao,
    private val quizAttemptDao: QuizAttemptDao,
    private val revisionActivityDao: RevisionActivityDao,
    private val studySessionDao: StudySessionDao
) : LearningProgressRepository {

    override fun getLearningProgressSummary(): Flow<LearningProgressSummary> {
        return combine(
            lessonDao.getAllLessons(),
            courseDao.getAllCourses(),
            quizAttemptDao.getAllAttempts(),
            revisionActivityDao.getAllActivities(),
            studySessionDao.getAllSessions()
        ) { lessons, courses, attempts, activities, sessions ->
            val completedLessons = lessons.count { it.isCompleted }
            val inProgressLessons = lessons.count { !it.isCompleted && (it.isBookmarked || it.isDownloaded) }
            val totalLessons = lessons.size

            val totalQuizzes = attempts.size
            val avgAccuracy: Float? = if (attempts.isNotEmpty()) {
                val totalAttempted = attempts.sumOf { it.questionsAttempted }
                val totalCorrect = attempts.sumOf { it.correctAnswers }
                if (totalAttempted > 0) {
                    (totalCorrect.toFloat() / totalAttempted.toFloat()) * 100f
                } else null
            } else null

            val completedActivitiesCount = activities.size
            val completedSessions = sessions.filter { it.isCompleted }
            val totalStudyTime = completedSessions.sumOf { it.durationMinutes }

            // Subject-wise progress
            val subjects = courses.map { it.subject }.distinct().ifEmpty { listOf("Mathematics", "Science", "English") }
            val courseSubjectMap = courses.associate { it.id to it.subject }

            val subjectProgressList = subjects.map { subj ->
                val subjLessons = lessons.filter { l ->
                    courseSubjectMap[l.courseId].equals(subj, ignoreCase = true)
                }
                val subjAttempts = attempts.filter { a ->
                    a.topic.contains(subj, ignoreCase = true) || subj.contains(a.topic, ignoreCase = true)
                }
                val subjAccuracy: Float? = if (subjAttempts.isNotEmpty()) {
                    val sAttempted = subjAttempts.sumOf { it.questionsAttempted }
                    val sCorrect = subjAttempts.sumOf { it.correctAnswers }
                    if (sAttempted > 0) (sCorrect.toFloat() / sAttempted.toFloat()) * 100f else null
                } else null

                SubjectProgress(
                    subject = subj,
                    completedLessons = subjLessons.count { it.isCompleted },
                    totalLessons = subjLessons.size.coerceAtLeast(1),
                    averageAccuracy = subjAccuracy
                )
            }

            // Recent activity timeline
            val eventList = mutableListOf<ActivityEvent>()

            attempts.forEach { a ->
                eventList.add(
                    ActivityEvent(
                        id = "evt-q-${a.id}",
                        type = "QUIZ_ATTEMPTED",
                        title = "Quiz Attempt: ${a.quizTitle}",
                        description = "Scored ${a.score}/${a.totalQuestions} in ${a.topic}",
                        timestamp = a.timestamp
                    )
                )
            }

            activities.forEach { act ->
                eventList.add(
                    ActivityEvent(
                        id = "evt-act-${act.id}",
                        type = act.activityType,
                        title = act.title,
                        description = act.scoreOrSummary ?: "Completed ${act.topic} revision",
                        timestamp = act.timestamp
                    )
                )
            }

            completedSessions.forEach { sess ->
                eventList.add(
                    ActivityEvent(
                        id = "evt-sess-${sess.id}",
                        type = "STUDY_SESSION_COMPLETED",
                        title = "Study Session: ${sess.topic}",
                        description = "${sess.durationMinutes} minutes dedicated study block",
                        timestamp = sess.completedTimestamp ?: System.currentTimeMillis()
                    )
                )
            }

            val sortedEvents = eventList.sortedByDescending { it.timestamp }.take(10)

            // Weekly activity day map (e.g. "Mon" -> 45 mins)
            val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
            val weeklyMap = mutableMapOf("Mon" to 0, "Tue" to 0, "Wed" to 0, "Thu" to 0, "Fri" to 0, "Sat" to 0, "Sun" to 0)
            completedSessions.forEach { s ->
                val ts = s.completedTimestamp ?: System.currentTimeMillis()
                val dayKey = dayFormat.format(Date(ts))
                if (weeklyMap.containsKey(dayKey)) {
                    weeklyMap[dayKey] = (weeklyMap[dayKey] ?: 0) + s.durationMinutes
                }
            }

            LearningProgressSummary(
                completedLessonsCount = completedLessons,
                inProgressLessonsCount = inProgressLessons,
                totalLessonsCount = totalLessons,
                totalQuizAttempts = totalQuizzes,
                averageQuizAccuracy = avgAccuracy,
                revisionActivitiesCompleted = completedActivitiesCount,
                totalStudyTimeMinutes = totalStudyTime,
                subjectProgress = subjectProgressList,
                recentActivities = sortedEvents,
                weeklyActivityMap = weeklyMap
            )
        }
    }

    override fun getRecentActivities(limit: Int): Flow<List<ActivityEvent>> {
        return getLearningProgressSummary().map { it.recentActivities.take(limit) }
    }
}
