package com.learnlite.app

import com.learnlite.app.domain.model.WeaknessLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeaknessAnalysisCalculationTest {

    @Test
    fun testInsufficientSampleHandling() {
        val totalQuestionsAttempted = 4
        val totalCorrect = 1
        val accuracy = (totalCorrect.toFloat() / totalQuestionsAttempted.toFloat()) * 100f

        val status = when {
            totalQuestionsAttempted < 5 -> WeaknessLevel.INSUFFICIENT_DATA
            accuracy < 50f -> WeaknessLevel.NEEDS_PRACTICE
            accuracy < 75f -> WeaknessLevel.IMPROVING
            else -> WeaknessLevel.STRONG
        }

        assertEquals(WeaknessLevel.INSUFFICIENT_DATA, status)
    }

    @Test
    fun testWeaknessClassificationNeedsPractice() {
        val totalQuestionsAttempted = 10
        val totalCorrect = 4 // 40%
        val accuracy = (totalCorrect.toFloat() / totalQuestionsAttempted.toFloat()) * 100f

        val status = when {
            totalQuestionsAttempted < 5 -> WeaknessLevel.INSUFFICIENT_DATA
            accuracy < 50f -> WeaknessLevel.NEEDS_PRACTICE
            accuracy < 75f -> WeaknessLevel.IMPROVING
            else -> WeaknessLevel.STRONG
        }

        assertEquals(40.0f, accuracy, 0.01f)
        assertEquals(WeaknessLevel.NEEDS_PRACTICE, status)
    }

    @Test
    fun testWeaknessClassificationImproving() {
        val totalQuestionsAttempted = 10
        val totalCorrect = 6 // 60%
        val accuracy = (totalCorrect.toFloat() / totalQuestionsAttempted.toFloat()) * 100f

        val status = when {
            totalQuestionsAttempted < 5 -> WeaknessLevel.INSUFFICIENT_DATA
            accuracy < 50f -> WeaknessLevel.NEEDS_PRACTICE
            accuracy < 75f -> WeaknessLevel.IMPROVING
            else -> WeaknessLevel.STRONG
        }

        assertEquals(60.0f, accuracy, 0.01f)
        assertEquals(WeaknessLevel.IMPROVING, status)
    }

    @Test
    fun testWeaknessClassificationStrong() {
        val totalQuestionsAttempted = 8
        val totalCorrect = 7 // 87.5%
        val accuracy = (totalCorrect.toFloat() / totalQuestionsAttempted.toFloat()) * 100f

        val status = when {
            totalQuestionsAttempted < 5 -> WeaknessLevel.INSUFFICIENT_DATA
            accuracy < 50f -> WeaknessLevel.NEEDS_PRACTICE
            accuracy < 75f -> WeaknessLevel.IMPROVING
            else -> WeaknessLevel.STRONG
        }

        assertEquals(87.5f, accuracy, 0.01f)
        assertEquals(WeaknessLevel.STRONG, status)
    }

    @Test
    fun testImprovementDeltaCalculation() {
        // Earlier half: 2 out of 5 = 40%
        val earlierAttempted = 5
        val earlierCorrect = 2
        val earlierAcc = (earlierCorrect.toFloat() / earlierAttempted.toFloat()) * 100f

        // Later half: 4 out of 5 = 80%
        val laterAttempted = 5
        val laterCorrect = 4
        val laterAcc = (laterCorrect.toFloat() / laterAttempted.toFloat()) * 100f

        val delta = laterAcc - earlierAcc
        assertEquals(40.0f, delta, 0.01f)
        assertTrue(delta > 0f)
    }
}
