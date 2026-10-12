package com.learnlite.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.learnlite.app.data.local.dao.CourseDao
import com.learnlite.app.data.local.dao.FlashcardDao
import com.learnlite.app.data.local.dao.LessonDao
import com.learnlite.app.data.local.dao.QuizAttemptDao
import com.learnlite.app.data.local.dao.RevisionActivityDao
import com.learnlite.app.data.local.dao.StudySessionDao
import com.learnlite.app.data.local.entity.CourseEntity
import com.learnlite.app.data.local.entity.FlashcardEntity
import com.learnlite.app.data.local.entity.LessonEntity
import com.learnlite.app.data.local.entity.QuizAttemptEntity
import com.learnlite.app.data.local.entity.RevisionActivityEntity
import com.learnlite.app.data.local.entity.StudySessionEntity

@Database(
    entities = [
        CourseEntity::class,
        LessonEntity::class,
        QuizAttemptEntity::class,
        FlashcardEntity::class,
        StudySessionEntity::class,
        RevisionActivityEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class LearnLiteDatabase : RoomDatabase() {
    abstract val courseDao: CourseDao
    abstract val lessonDao: LessonDao
    abstract val quizAttemptDao: QuizAttemptDao
    abstract val flashcardDao: FlashcardDao
    abstract val studySessionDao: StudySessionDao
    abstract val revisionActivityDao: RevisionActivityDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS quiz_attempts (
                        id TEXT NOT NULL PRIMARY KEY,
                        quizId TEXT NOT NULL,
                        quizTitle TEXT NOT NULL,
                        topic TEXT NOT NULL,
                        score INTEGER NOT NULL,
                        totalQuestions INTEGER NOT NULL,
                        questionsAttempted INTEGER NOT NULL,
                        correctAnswers INTEGER NOT NULL,
                        incorrectAnswers INTEGER NOT NULL,
                        timestamp INTEGER NOT NULL,
                        selectedAnswersJson TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS flashcards (
                        id TEXT NOT NULL PRIMARY KEY,
                        topic TEXT NOT NULL,
                        question TEXT NOT NULL,
                        answer TEXT NOT NULL,
                        language TEXT NOT NULL,
                        sourceLessonId TEXT,
                        lastReviewedTimestamp INTEGER NOT NULL,
                        reviewCount INTEGER NOT NULL,
                        intervalDays INTEGER NOT NULL,
                        nextReviewTimestamp INTEGER NOT NULL,
                        difficultyLevel TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS study_sessions (
                        id TEXT NOT NULL PRIMARY KEY,
                        subject TEXT NOT NULL,
                        topic TEXT NOT NULL,
                        plannedDate TEXT NOT NULL,
                        startTime TEXT NOT NULL,
                        durationMinutes INTEGER NOT NULL,
                        priority TEXT NOT NULL,
                        isCompleted INTEGER NOT NULL,
                        completedTimestamp INTEGER,
                        linkedLessonId TEXT,
                        linkedQuizId TEXT
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS revision_activities (
                        id TEXT NOT NULL PRIMARY KEY,
                        activityType TEXT NOT NULL,
                        topic TEXT NOT NULL,
                        title TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        scoreOrSummary TEXT
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
