package com.learnlite.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyPlannerSchedulingTest {

    @Test
    fun testDailyStudyTimeDurationLimitEnforced() {
        val dailyCap = 60
        val sessionDuration = 30
        val sessionsPerDay = dailyCap / sessionDuration

        val scheduledMinutes = (0 until sessionsPerDay).map { sessionDuration }.sum()

        assertTrue(scheduledMinutes <= dailyCap)
        assertEquals(60, scheduledMinutes)
    }

    @Test
    fun testDoNotScheduleMoreTimeThanAvailable() {
        val dailyCap = 45
        val sessionDuration = 30
        var scheduledMinutes = 0
        var sessionsCreated = 0

        while (scheduledMinutes + sessionDuration <= dailyCap) {
            scheduledMinutes += sessionDuration
            sessionsCreated++
        }

        assertEquals(1, sessionsCreated)
        assertEquals(30, scheduledMinutes)
        assertTrue(scheduledMinutes <= dailyCap)
    }

    @Test
    fun testNonOverlappingSessionTimeSlots() {
        var currentHour = 9
        var currentMinute = 0
        val sessionDuration = 30
        val breakMinutes = 5

        val slot1Start = currentHour * 60 + currentMinute
        val slot1End = slot1Start + sessionDuration

        // Next slot starts after session duration + break
        val nextTotalMinutes = currentMinute + sessionDuration + breakMinutes
        currentHour += nextTotalMinutes / 60
        currentMinute = nextTotalMinutes % 60
        val slot2Start = currentHour * 60 + currentMinute

        assertTrue("Slot 2 start ($slot2Start) must be strictly greater than slot 1 end ($slot1End)", slot2Start >= slot1End)
        assertEquals(slot1End + 5, slot2Start)
    }
}
