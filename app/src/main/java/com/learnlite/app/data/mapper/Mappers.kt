package com.learnlite.app.data.mapper

import com.learnlite.app.data.local.entity.CourseEntity
import com.learnlite.app.data.local.entity.LessonEntity
import com.learnlite.app.domain.model.ContentType
import com.learnlite.app.domain.model.Course
import com.learnlite.app.domain.model.Lesson

fun CourseEntity.toDomainModel(): Course {
    return Course(
        id = this.id,
        title = this.title,
        subject = this.subject,
        educationLevel = this.educationLevel,
        language = this.language,
        lessonCount = this.lessonCount,
        isDownloaded = this.isDownloaded,
        progressPercentage = this.progressPercentage
    )
}

fun Course.toEntity(): CourseEntity {
    return CourseEntity(
        id = this.id,
        title = this.title,
        subject = this.subject,
        educationLevel = this.educationLevel,
        language = this.language,
        lessonCount = this.lessonCount,
        isDownloaded = this.isDownloaded,
        progressPercentage = this.progressPercentage
    )
}

fun LessonEntity.toDomainModel(): Lesson {
    return Lesson(
        id = this.id,
        courseId = this.courseId,
        title = this.title,
        description = this.description,
        contentType = ContentType.valueOf(this.contentType),
        durationMinutes = this.durationMinutes,
        isDownloaded = this.isDownloaded,
        isCompleted = this.isCompleted,
        isBookmarked = this.isBookmarked,
        localUri = this.localUri
    )
}

fun Lesson.toEntity(): LessonEntity {
    return LessonEntity(
        id = this.id,
        courseId = this.courseId,
        title = this.title,
        description = this.description,
        contentType = this.contentType.name,
        durationMinutes = this.durationMinutes,
        isDownloaded = this.isDownloaded,
        isCompleted = this.isCompleted,
        isBookmarked = this.isBookmarked,
        localUri = this.localUri
    )
}
