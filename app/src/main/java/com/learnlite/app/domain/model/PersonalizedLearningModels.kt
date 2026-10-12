package com.learnlite.app.domain.model

enum class WeaknessLevel {
    INSUFFICIENT_DATA, // < 5 questions attempted
    NEEDS_PRACTICE,    // < 50% accuracy
    IMPROVING,         // 50% to < 75% accuracy
    STRONG             // >= 75% accuracy
}

enum class WeaknessActionType {
    PRACTICE_QUIZ,
    READ_LESSON
}

data class TopicAccuracy(
    val topic: String,
    val questionsAttempted: Int,
    val correctAnswers: Int,
    val incorrectAnswers: Int,
    val accuracyPercentage: Float,
    val status: WeaknessLevel,
    val lastPracticeDate: Long?,
    val lessonCompleted: Boolean,
    val improvementDelta: Float? = null // difference between recent half and older half
)

data class WeaknessRecommendation(
    val id: String,
    val topic: String,
    val title: String,
    val reason: String,
    val actionType: WeaknessActionType,
    val targetId: String? = null
)

data class WeaknessAnalysisReport(
    val totalQuizzesAttempted: Int,
    val totalQuestionsAttempted: Int,
    val overallAccuracyPercentage: Float,
    val strongTopics: List<TopicAccuracy>,
    val improvingTopics: List<TopicAccuracy>,
    val weakTopics: List<TopicAccuracy>,
    val insufficientDataTopics: List<TopicAccuracy>,
    val recentQuizzes: List<QuizAttempt>,
    val recommendedActions: List<WeaknessRecommendation>
)

enum class FlashcardRating {
    AGAIN,
    DIFFICULT,
    KNOWN
}

data class Flashcard(
    val id: String,
    val topic: String,
    val question: String,
    val answer: String,
    val language: String,
    val sourceLessonId: String? = null,
    val lastReviewedTimestamp: Long = 0L,
    val reviewCount: Int = 0,
    val intervalDays: Int = 1,
    val nextReviewTimestamp: Long = 0L,
    val difficultyLevel: String = "NORMAL"
)

enum class RevisionType {
    FLASHCARD,
    PRACTICE_QUIZ,
    UNFINISHED_LESSON
}

enum class RevisionUrgency {
    HIGH,
    MEDIUM,
    LOW
}

data class RevisionRecommendation(
    val id: String,
    val topic: String,
    val title: String,
    val type: RevisionType,
    val urgency: RevisionUrgency,
    val reason: String,
    val actionPayload: String
)

data class RevisionActivity(
    val id: String,
    val activityType: String,
    val topic: String,
    val title: String,
    val timestamp: Long,
    val scoreOrSummary: String? = null
)

data class RevisionProgress(
    val dailyGoalActivities: Int = 5,
    val completedActivitiesCount: Int,
    val progressPercentage: Float,
    val completedToday: List<RevisionActivity>
)

enum class SessionPriority {
    HIGH,
    MEDIUM,
    LOW
}

data class StudySession(
    val id: String,
    val subject: String,
    val topic: String,
    val plannedDate: String, // "YYYY-MM-DD"
    val startTime: String,   // "09:00 AM", "Morning", etc.
    val durationMinutes: Int,
    val priority: SessionPriority,
    val isCompleted: Boolean,
    val completedTimestamp: Long? = null,
    val linkedLessonId: String? = null,
    val linkedQuizId: String? = null
)

data class StudyPlanGeneratorParams(
    val subjects: List<String>,
    val targetDates: List<String>,
    val dailyAvailableMinutes: Int,
    val preferredPeriod: String = "Morning"
)

data class DayStudyPlan(
    val date: String,
    val dayName: String,
    val sessions: List<StudySession>,
    val totalMinutes: Int,
    val completedMinutes: Int
)

data class ActivityEvent(
    val id: String,
    val type: String, // "LESSON_COMPLETED", "QUIZ_ATTEMPTED", "FLASHCARD_REVIEWED", "STUDY_SESSION_COMPLETED"
    val title: String,
    val description: String,
    val timestamp: Long
)

data class SubjectProgress(
    val subject: String,
    val completedLessons: Int,
    val totalLessons: Int,
    val averageAccuracy: Float?
)

data class LearningProgressSummary(
    val completedLessonsCount: Int,
    val inProgressLessonsCount: Int,
    val totalLessonsCount: Int,
    val totalQuizAttempts: Int,
    val averageQuizAccuracy: Float?, // null if no quiz attempts
    val revisionActivitiesCompleted: Int,
    val totalStudyTimeMinutes: Int, // derived ONLY from completed study sessions
    val subjectProgress: List<SubjectProgress>,
    val recentActivities: List<ActivityEvent>,
    val weeklyActivityMap: Map<String, Int>
)
