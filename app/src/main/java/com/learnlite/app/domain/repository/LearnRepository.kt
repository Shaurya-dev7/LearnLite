package com.learnlite.app.domain.repository

import com.learnlite.app.domain.model.Course
import com.learnlite.app.domain.model.Lesson
import kotlinx.coroutines.flow.Flow

interface LearnRepository {
    fun getAllCourses(): Flow<List<Course>>
    fun getCoursesByLanguage(language: String): Flow<List<Course>>
    suspend fun getCourseById(id: String): Course?
    
    fun getLessonsForCourse(courseId: String): Flow<List<Lesson>>
    suspend fun getLessonById(id: String): Lesson?
    fun getDownloadedLessons(): Flow<List<Lesson>>
    
    suspend fun markLessonComplete(lessonId: String, isCompleted: Boolean)
    suspend fun toggleBookmark(lessonId: String, isBookmarked: Boolean)
    
    // For demo purposes to populate the DB
    suspend fun initializeDemoData()
}
