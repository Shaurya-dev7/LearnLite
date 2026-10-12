package com.learnlite.app.core.di

import android.content.Context
import androidx.room.Room
import com.learnlite.app.data.local.LearnLiteDatabase
import com.learnlite.app.data.local.dao.CourseDao
import com.learnlite.app.data.local.dao.FlashcardDao
import com.learnlite.app.data.local.dao.LessonDao
import com.learnlite.app.data.local.dao.QuizAttemptDao
import com.learnlite.app.data.local.dao.RevisionActivityDao
import com.learnlite.app.data.local.dao.StudySessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideLearnLiteDatabase(@ApplicationContext context: Context): LearnLiteDatabase {
        return Room.databaseBuilder(
            context,
            LearnLiteDatabase::class.java,
            "learnlite_db"
        )
        .addMigrations(LearnLiteDatabase.MIGRATION_1_2)
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideCourseDao(database: LearnLiteDatabase): CourseDao {
        return database.courseDao
    }

    @Provides
    fun provideLessonDao(database: LearnLiteDatabase): LessonDao {
        return database.lessonDao
    }

    @Provides
    fun provideQuizAttemptDao(database: LearnLiteDatabase): QuizAttemptDao {
        return database.quizAttemptDao
    }

    @Provides
    fun provideFlashcardDao(database: LearnLiteDatabase): FlashcardDao {
        return database.flashcardDao
    }

    @Provides
    fun provideStudySessionDao(database: LearnLiteDatabase): StudySessionDao {
        return database.studySessionDao
    }

    @Provides
    fun provideRevisionActivityDao(database: LearnLiteDatabase): RevisionActivityDao {
        return database.revisionActivityDao
    }
}
