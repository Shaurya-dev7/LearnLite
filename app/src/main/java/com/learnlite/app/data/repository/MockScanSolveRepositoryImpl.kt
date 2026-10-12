package com.learnlite.app.data.repository

import com.learnlite.app.domain.model.SolvedQuestion
import com.learnlite.app.domain.repository.ScanSolveRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.UUID
import javax.inject.Inject

class MockScanSolveRepositoryImpl @Inject constructor() : ScanSolveRepository {

    private val savedSolutions = MutableStateFlow<List<SolvedQuestion>>(emptyList())

    override suspend fun solveQuestion(imagePath: String, subject: String, language: String): Result<SolvedQuestion> {
        delay(3000) // Simulate OCR and AI reasoning
        
        if (imagePath.isBlank()) return Result.failure(Exception("Image is required."))

        // Curated example based on subject
        val solution = if (subject.lowercase() == "mathematics") {
            SolvedQuestion(
                id = UUID.randomUUID().toString(),
                questionText = "Solve for x: 2x + 5 = 15",
                stepByStepSolution = listOf(
                    "Step 1: Subtract 5 from both sides (2x = 10)",
                    "Step 2: Divide both sides by 2 (x = 5)"
                ),
                simplifiedExplanation = "To find x, you need to isolate it on one side of the equation.",
                language = language,
                imagePath = imagePath,
                timestamp = System.currentTimeMillis()
            )
        } else {
            SolvedQuestion(
                id = UUID.randomUUID().toString(),
                questionText = "Sample recognized question text from image.",
                stepByStepSolution = listOf(
                    "Step 1: Analyzed the image.",
                    "Step 2: Identified key terms.",
                    "Step 3: Applied standard principles to find the answer."
                ),
                simplifiedExplanation = "This is a demo solution for the provided image.",
                language = language,
                imagePath = imagePath,
                timestamp = System.currentTimeMillis()
            )
        }
        
        return Result.success(solution)
    }

    override suspend fun saveSolution(solution: SolvedQuestion) {
        val current = savedSolutions.value.toMutableList()
        current.add(solution)
        savedSolutions.value = current
    }

    override fun getSavedSolutions(): Flow<List<SolvedQuestion>> = savedSolutions

    override suspend fun deleteSolution(solutionId: String) {
        val current = savedSolutions.value.toMutableList()
        current.removeIf { it.id == solutionId }
        savedSolutions.value = current
    }
}
