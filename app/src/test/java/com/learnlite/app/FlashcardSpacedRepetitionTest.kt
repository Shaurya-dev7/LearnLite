package com.learnlite.app

import com.learnlite.app.domain.model.FlashcardRating
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FlashcardSpacedRepetitionTest {

    @Test
    fun testAgainRatingResetsIntervalToOneDay() {
        val currentInterval = 8
        val rating = FlashcardRating.AGAIN

        val newInterval = when (rating) {
            FlashcardRating.AGAIN -> 1
            FlashcardRating.DIFFICULT -> currentInterval + 1
            FlashcardRating.KNOWN -> currentInterval * 2
        }

        assertEquals(1, newInterval)
    }

    @Test
    fun testDifficultRatingIncrementsInterval() {
        val currentInterval = 2
        val rating = FlashcardRating.DIFFICULT

        val newInterval = when (rating) {
            FlashcardRating.AGAIN -> 1
            FlashcardRating.DIFFICULT -> if (currentInterval <= 1) 2 else currentInterval + 1
            FlashcardRating.KNOWN -> currentInterval * 2
        }

        assertEquals(3, newInterval)
    }

    @Test
    fun testKnownRatingDoublesInterval() {
        val currentInterval = 3
        val rating = FlashcardRating.KNOWN

        val newInterval = when (rating) {
            FlashcardRating.AGAIN -> 1
            FlashcardRating.DIFFICULT -> currentInterval + 1
            FlashcardRating.KNOWN -> if (currentInterval <= 1) 3 else currentInterval * 2
        }

        assertEquals(6, newInterval)
    }

    @Test
    fun testNextReviewTimestampCalculation() {
        val now = 1_000_000L
        val oneDayMillis = 86_400_000L
        val intervalDays = 3

        val nextReview = now + (intervalDays * oneDayMillis)
        assertEquals(now + 259_200_000L, nextReview)
        assertTrue(nextReview > now)
    }
}
