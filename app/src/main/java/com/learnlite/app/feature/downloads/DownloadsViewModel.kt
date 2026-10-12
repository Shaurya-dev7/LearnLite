package com.learnlite.app.feature.downloads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlite.app.domain.model.Lesson
import com.learnlite.app.domain.repository.LearnRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadsViewModel @Inject constructor(
    private val learnRepository: LearnRepository
) : ViewModel() {

    val downloadedLessons: StateFlow<List<Lesson>> = learnRepository.getDownloadedLessons()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun removeDownloadedLesson(lessonId: String) {
        // In a real implementation, this would also delete the file from the filesystem.
        // For now, we'll just mock updating the DB state.
        viewModelScope.launch {
            // learnRepository.removeDownload(lessonId) 
        }
    }
}
