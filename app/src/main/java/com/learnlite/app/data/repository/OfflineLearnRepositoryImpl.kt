package com.learnlite.app.data.repository

import com.learnlite.app.data.local.dao.CourseDao
import com.learnlite.app.data.local.dao.FlashcardDao
import com.learnlite.app.data.local.dao.LessonDao
import com.learnlite.app.data.local.dao.QuizAttemptDao
import com.learnlite.app.data.local.entity.CourseEntity
import com.learnlite.app.data.local.entity.FlashcardEntity
import com.learnlite.app.data.local.entity.LessonEntity
import com.learnlite.app.data.local.entity.QuizAttemptEntity
import com.learnlite.app.data.mapper.toDomainModel
import com.learnlite.app.domain.model.ContentType
import com.learnlite.app.domain.model.Course
import com.learnlite.app.domain.model.Lesson
import com.learnlite.app.domain.repository.LearnRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class OfflineLearnRepositoryImpl @Inject constructor(
    private val courseDao: CourseDao,
    private val lessonDao: LessonDao,
    private val flashcardDao: FlashcardDao,
    private val quizAttemptDao: QuizAttemptDao
) : LearnRepository {

    override fun getAllCourses(): Flow<List<Course>> {
        return courseDao.getAllCourses().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getCoursesByLanguage(language: String): Flow<List<Course>> {
        return courseDao.getCoursesByLanguage(language).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getCourseById(id: String): Course? {
        return courseDao.getCourseById(id)?.toDomainModel()
    }

    override fun getLessonsForCourse(courseId: String): Flow<List<Lesson>> {
        return lessonDao.getLessonsForCourse(courseId).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getLessonById(id: String): Lesson? {
        return lessonDao.getLessonById(id)?.toDomainModel()
    }

    override fun getDownloadedLessons(): Flow<List<Lesson>> {
        return lessonDao.getDownloadedLessons().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun markLessonComplete(lessonId: String, isCompleted: Boolean) {
        lessonDao.getLessonById(lessonId)?.let { entity ->
            lessonDao.updateLesson(entity.copy(isCompleted = isCompleted))
        }
    }

    override suspend fun toggleBookmark(lessonId: String, isBookmarked: Boolean) {
        lessonDao.getLessonById(lessonId)?.let { entity ->
            lessonDao.updateLesson(entity.copy(isBookmarked = isBookmarked))
        }
    }

    override suspend fun initializeDemoData() {
        val sampleCourses = listOf(
            CourseEntity("c1", "Basic Mathematics", "Mathematics", "Class 10", "English", 5, false, 0),
            CourseEntity("c2", "Science Explorers", "Science", "Class 9", "Hindi", 3, false, 0),
            CourseEntity("c3", "Grammar Essentials", "English", "Class 8", "Odia", 4, false, 0)
        )
        courseDao.insertCourses(sampleCourses)

        val sampleLessons = listOf(
            LessonEntity("l1", "c1", "Algebra Basics", "Introduction to Algebra", ContentType.VIDEO.name, 15, false, false, false, null),
            LessonEntity("l2", "c1", "Geometry Foundations", "Shapes and angles", ContentType.PDF.name, 10, true, true, false, "file://demo/path"),
            LessonEntity("l3", "c2", "Photosynthesis", "How plants make food", ContentType.VIDEO.name, 20, false, false, false, null),
            LessonEntity("l4", "c3", "Nouns and Verbs", "Basic grammar rules", ContentType.TEXT.name, 5, true, false, true, "file://demo/text")
        )
        lessonDao.insertLessons(sampleLessons)

        val sampleFlashcards = listOf(
            FlashcardEntity("fc1", "Mathematics", "What is the Pythagorean theorem formula?", "a² + b² = c² in a right-angled triangle", "English", "l2", 0L, 0, 1, System.currentTimeMillis() - 1000L, "NORMAL"),
            FlashcardEntity("fc2", "Science", "What gas do plants absorb during photosynthesis?", "Carbon Dioxide (CO₂)", "English", "l3", 0L, 0, 1, System.currentTimeMillis() - 1000L, "NORMAL"),
            FlashcardEntity("fc3", "English Grammar", "What is a collective noun?", "A noun referring to a group of individuals (e.g. flock, team)", "English", "l4", 0L, 0, 1, System.currentTimeMillis() + 86400000L, "EASY")
        )
        flashcardDao.insertFlashcards(sampleFlashcards)

        val sampleQuizAttempts = listOf(
            QuizAttemptEntity(
                id = "qa1",
                quizId = "quiz_math_1",
                quizTitle = "Mathematics Diagnostic Quiz",
                topic = "Mathematics",
                score = 2,
                totalQuestions = 5,
                questionsAttempted = 5,
                correctAnswers = 2,
                incorrectAnswers = 3,
                timestamp = System.currentTimeMillis() - 3600000L * 24,
                selectedAnswersJson = "q1:1,q2:0,q3:1,q4:0,q5:0"
            ),
            QuizAttemptEntity(
                id = "qa2",
                quizId = "quiz_sci_1",
                quizTitle = "Plant Biology Quiz",
                topic = "Science",
                score = 4,
                totalQuestions = 5,
                questionsAttempted = 5,
                correctAnswers = 4,
                incorrectAnswers = 1,
                timestamp = System.currentTimeMillis() - 3600000L * 12,
                selectedAnswersJson = "q1:1,q2:1,q3:1,q4:1,q5:0"
            )
        )
        quizAttemptDao.insertAttempts(sampleQuizAttempts)
    }
}
