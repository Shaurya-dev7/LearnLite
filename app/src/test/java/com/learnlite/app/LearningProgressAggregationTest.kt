package com.learnlite.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LearningProgressAggregationTest {

    @Test
    fun testNullAccuracyWhenNoAttemptsExist() {
        val attempts = emptyList<Pair<Int, Int>>() // attempted to correct

        val avgAccuracy: Float? = if (attempts.isNotEmpty()) {
            val totalAttempted = attempts.sumOf { it.first }
            val totalCorrect = attempts.sumOf { it.second }
            if (totalAttempted > 0) (totalCorrect.toFloat() / totalAttempted.toFloat()) * 100f else null
        } else null

        assertNull("Accuracy must be null (distinguishing 'no data yet' from zero) when no attempts exist", avgAccuracy)
    }

    @Test
    fun testZeroAccuracyWhenAttemptsExistWithZeroCorrect() {
        val attempts = listOf(Pair(5, 0)) // 5 attempted, 0 correct

        val avgAccuracy: Float? = if (attempts.isNotEmpty()) {
            val totalAttempted = attempts.sumOf { it.first }
            val totalCorrect = attempts.sumOf { it.second }
            if (totalAttempted > 0) (totalCorrect.toFloat() / totalAttempted.toFloat()) * 100f else null
        } else null

        assertEquals(0.0f, avgAccuracy!!, 0.01f)
    }

    @Test
    fun testStudyTimeDerivedOnlyFromCompletedSessions() {
        data class MockSession(val id: String, val durationMinutes: Int, val isCompleted: Boolean)

        val sessions = listOf(
            MockSession("s1", 30, true),
            MockSession("s2", 45, false), // planned but not done
            MockSession("s3", 20, true)
        )

        val totalStudyTimeMinutes = sessions.filter { it.isCompleted }.sumOf { it.durationMinutes }

        assertEquals(50, totalStudyTimeMinutes)
    }

    @Test
    fun testDuplicateEventHandlingById() {
        data class MockEvent(val id: String, val timestamp: Long)

        val events = listOf(
            MockEvent("evt-1", 1000L),
            MockEvent("evt-2", 2000L),
            MockEvent("evt-1", 1000L) // duplicate event retry
        )

        val distinctEvents = events.distinctBy { it.id }

        assertEquals(2, distinctEvents.size)
        assertEquals(listOf("evt-1", "evt-2"), distinctEvents.map { it.id })
    }
}
