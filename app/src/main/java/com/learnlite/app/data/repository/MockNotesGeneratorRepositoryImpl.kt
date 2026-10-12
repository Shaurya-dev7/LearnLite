package com.learnlite.app.data.repository

import com.learnlite.app.domain.model.GeneratedNotes
import com.learnlite.app.domain.repository.NotesGeneratorRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.UUID
import javax.inject.Inject

class MockNotesGeneratorRepositoryImpl @Inject constructor() : NotesGeneratorRepository {

    private val savedNotes = MutableStateFlow<List<GeneratedNotes>>(emptyList())

    override suspend fun generateNotes(sourceText: String, title: String, language: String): Result<GeneratedNotes> {
        delay(2500)
        
        if (sourceText.isBlank()) {
            return Result.failure(Exception("Source text is required to generate notes."))
        }

        val notes = GeneratedNotes(
            id = UUID.randomUUID().toString(),
            title = if (title.isBlank()) "Generated Notes" else title,
            overview = "These notes were automatically generated from the source material.",
            keyConcepts = listOf("Concept 1: Fundamentals", "Concept 2: Applications", "Concept 3: Future scope"),
            definitions = mapOf(
                "Term X" to "Definition of Term X from the text.",
                "Term Y" to "Definition of Term Y."
            ),
            revisionChecklist = listOf("Review Concept 1", "Memorize definitions", "Attempt practice questions"),
            sourceReference = "Local Demo Input",
            language = language,
            timestamp = System.currentTimeMillis()
        )

        return Result.success(notes)
    }

    override suspend fun saveNotes(notes: GeneratedNotes) {
        val current = savedNotes.value.toMutableList()
        current.add(notes)
        savedNotes.value = current
    }

    override suspend fun updateNotes(notes: GeneratedNotes) {
        val current = savedNotes.value.toMutableList()
        val index = current.indexOfFirst { it.id == notes.id }
        if (index != -1) {
            current[index] = notes
            savedNotes.value = current
        }
    }

    override fun getSavedNotes(): Flow<List<GeneratedNotes>> = savedNotes

    override suspend fun deleteNotes(notesId: String) {
        val current = savedNotes.value.toMutableList()
        current.removeIf { it.id == notesId }
        savedNotes.value = current
    }
}
