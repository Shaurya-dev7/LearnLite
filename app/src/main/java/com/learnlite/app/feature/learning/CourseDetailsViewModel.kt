package com.learnlite.app.feature.learning

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.Course
import com.learnlite.app.domain.model.Lesson
import com.learnlite.app.domain.repository.LearnRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CourseDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val learnRepository: LearnRepository
) : ViewModel() {

    private val courseId: String = checkNotNull(savedStateHandle["courseId"])
    
    private val _course = MutableStateFlow<Course?>(null)
    val course: StateFlow<Course?> = _course

    private val _lessons = MutableStateFlow<List<Lesson>>(emptyList())
    val lessons: StateFlow<List<Lesson>> = _lessons

    init {
        viewModelScope.launch {
            _course.value = learnRepository.getCourseById(courseId)
            learnRepository.getLessonsForCourse(courseId).collect {
                _lessons.value = it
            }
        }
    }
}
