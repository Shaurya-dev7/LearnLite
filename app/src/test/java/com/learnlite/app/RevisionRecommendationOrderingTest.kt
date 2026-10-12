package com.learnlite.app

import com.learnlite.app.domain.model.RevisionRecommendation
import com.learnlite.app.domain.model.RevisionType
import com.learnlite.app.domain.model.RevisionUrgency
import org.junit.Assert.assertEquals
import org.junit.Test

class RevisionRecommendationOrderingTest {

    @Test
    fun testWeakTopicsHaveHighUrgencyOverGeneralReview() {
        val weakTopicRec = RevisionRecommendation(
            id = "rec-1",
            topic = "Mathematics",
            title = "Targeted Practice: Mathematics",
            type = RevisionType.PRACTICE_QUIZ,
            urgency = RevisionUrgency.HIGH,
            reason = "Accuracy < 50%",
            actionPayload = "Mathematics"
        )

        val consolidationRec = RevisionRecommendation(
            id = "rec-2",
            topic = "Science",
            title = "Reinforce Mastery: Science",
            type = RevisionType.PRACTICE_QUIZ,
            urgency = RevisionUrgency.LOW,
            reason = "Accuracy >= 50%",
            actionPayload = "Science"
        )

        val list = listOf(consolidationRec, weakTopicRec)
        val sorted = list.sortedBy { it.urgency.ordinal } // HIGH (0), MEDIUM (1), LOW (2)

        assertEquals("rec-1", sorted.first().id)
        assertEquals(RevisionUrgency.HIGH, sorted.first().urgency)
    }
}
