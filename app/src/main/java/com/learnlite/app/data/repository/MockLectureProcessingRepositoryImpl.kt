package com.learnlite.app.data.repository

import com.learnlite.app.domain.model.LectureSummary
import com.learnlite.app.domain.repository.LectureProcessingRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.UUID
import javax.inject.Inject

class MockLectureProcessingRepositoryImpl @Inject constructor() : LectureProcessingRepository {

    private val savedSummaries = MutableStateFlow<List<LectureSummary>>(emptyList())

    override suspend fun generateSummary(transcript: String, language: String): Result<LectureSummary> {
        delay(2000) // Simulate processing time
        
        if (transcript.isBlank()) {
            return Result.failure(IllegalArgumentException("Transcript cannot be empty."))
        }

        // Demo logic: Deterministic summary generation based on content
        val summaryText = if (transcript.lowercase().contains("photosynthesis")) {
            "Photosynthesis is the process by which green plants create food from sunlight. This lecture covers the light-dependent and independent reactions."
        } else {
            "This is a generic summary of the provided text. In a real backend, this would use a generative model to extract the true meaning."
        }

        val takeaways = listOf(
            "Main topic introduced in the first section.",
            "Three core principles were explained.",
            "Conclusion emphasizes practical application."
        )

        val terms = mapOf(
            "Concept A" to "The fundamental building block discussed.",
            "Process B" to "The mechanism by which the state changes."
        )

        val demoSummary = LectureSummary(
            id = UUID.randomUUID().toString(),
            sourceTitle = "Generated Summary",
            summaryText = if (language == "Hindi") "यह एक डेमो सारांश है।" else summaryText,
            keyTakeaways = takeaways,
            importantTerms = terms,
            language = language,
            timestamp = System.currentTimeMillis()
        )

        return Result.success(demoSummary)
    }

    override suspend fun saveSummary(summary: LectureSummary) {
        val current = savedSummaries.value.toMutableList()
        current.add(summary)
        savedSummaries.value = current
    }

    override fun getSavedSummaries(): Flow<List<LectureSummary>> = savedSummaries

    override suspend fun deleteSummary(summaryId: String) {
        val current = savedSummaries.value.toMutableList()
        current.removeIf { it.id == summaryId }
        savedSummaries.value = current
    }
}
