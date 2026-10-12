package com.learnlite.app.domain.repository

import com.learnlite.app.domain.model.LectureSummary
import kotlinx.coroutines.flow.Flow

interface LectureProcessingRepository {
    suspend fun generateSummary(transcript: String, language: String): Result<LectureSummary>
    suspend fun saveSummary(summary: LectureSummary)
    fun getSavedSummaries(): Flow<List<LectureSummary>>
    suspend fun deleteSummary(summaryId: String)
}

interface NotesGeneratorRepository {
    suspend fun generateNotes(sourceText: String, title: String, language: String): Result<com.learnlite.app.domain.model.GeneratedNotes>
    suspend fun saveNotes(notes: com.learnlite.app.domain.model.GeneratedNotes)
    suspend fun updateNotes(notes: com.learnlite.app.domain.model.GeneratedNotes)
    fun getSavedNotes(): Flow<List<com.learnlite.app.domain.model.GeneratedNotes>>
    suspend fun deleteNotes(notesId: String)
}

interface QuizGeneratorRepository {
    suspend fun generateQuiz(sourceText: String, questionCount: Int, difficulty: String, language: String): Result<com.learnlite.app.domain.model.Quiz>
    suspend fun saveQuizAttempt(attempt: com.learnlite.app.domain.model.QuizAttempt)
    fun getQuizHistory(): Flow<List<com.learnlite.app.domain.model.QuizAttempt>>
}

interface ScanSolveRepository {
    suspend fun solveQuestion(imagePath: String, subject: String, language: String): Result<com.learnlite.app.domain.model.SolvedQuestion>
    suspend fun saveSolution(solution: com.learnlite.app.domain.model.SolvedQuestion)
    fun getSavedSolutions(): Flow<List<com.learnlite.app.domain.model.SolvedQuestion>>
    suspend fun deleteSolution(solutionId: String)
}
