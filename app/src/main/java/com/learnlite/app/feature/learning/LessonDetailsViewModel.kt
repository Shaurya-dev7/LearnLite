package com.learnlite.app.feature.learning

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.Lesson
import com.learnlite.app.domain.repository.LearnRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LessonDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val learnRepository: LearnRepository
) : ViewModel() {

    private val lessonId: String = checkNotNull(savedStateHandle["lessonId"])
    
    private val _lesson = MutableStateFlow<Lesson?>(null)
    val lesson: StateFlow<Lesson?> = _lesson

    init {
        loadLesson()
    }

    private fun loadLesson() {
        viewModelScope.launch {
            _lesson.value = learnRepository.getLessonById(lessonId)
        }
    }

    fun toggleBookmark() {
        val currentLesson = _lesson.value ?: return
        viewModelScope.launch {
            learnRepository.toggleBookmark(currentLesson.id, !currentLesson.isBookmarked)
            loadLesson()
        }
    }

    fun toggleComplete() {
        val currentLesson = _lesson.value ?: return
        viewModelScope.launch {
            learnRepository.markLessonComplete(currentLesson.id, !currentLesson.isCompleted)
            loadLesson()
        }
    }
}
