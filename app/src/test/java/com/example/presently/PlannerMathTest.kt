package com.example.presently

import com.example.presently.data.model.PlannerMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

class PlannerMathTest {
    private val zone = ZoneId.of("UTC")

    @Test
    fun reminderDaysBeforeSchedulesAtNineAm() {
        val now = ZonedDateTime.of(2026, 12, 26, 10, 0, 0, 0, zone)
        val trigger = PlannerMath.computeReminderTriggerMillis(
            dateStr = "2026-12-30",
            timeMinute = 14 * 60,
            reminderDaysBefore = 1,
            now = now
        )
        assertNotNull(trigger)
        val actual = ZonedDateTime.ofInstant(Instant.ofEpochMilli(trigger!!), zone)
        assertEquals(ZonedDateTime.of(2026, 12, 29, 9, 0, 0, 0, zone), actual)
    }

    @Test
    fun reminderSameDaySchedulesTwoHoursBefore() {
        val now = ZonedDateTime.of(2026, 12, 26, 8, 0, 0, 0, zone)
        val trigger = PlannerMath.computeReminderTriggerMillis(
            dateStr = "2026-12-26",
            timeMinute = 14 * 60,
            reminderDaysBefore = 0,
            now = now
        )
        assertNotNull(trigger)
        val actual = ZonedDateTime.ofInstant(Instant.ofEpochMilli(trigger!!), zone)
        assertEquals(ZonedDateTime.of(2026, 12, 26, 12, 0, 0, 0, zone), actual)
    }

    @Test
    fun pastReminderReturnsNull() {
        val now = ZonedDateTime.of(2026, 12, 29, 10, 0, 0, 0, zone)
        val trigger = PlannerMath.computeReminderTriggerMillis(
            dateStr = "2026-12-30",
            timeMinute = 14 * 60,
            reminderDaysBefore = 1,
            now = now
        )
        assertNull(trigger)
    }

    @Test
    fun countdownFormattingCoversFutureAndPast() {
        val now = ZonedDateTime.of(2026, 12, 26, 10, 0, 0, 0, zone)
        assertEquals("Today · 4h", PlannerMath.formatCountdown("2026-12-26", 14 * 60, now))
        assertEquals("Tomorrow", PlannerMath.formatCountdown("2026-12-27", 9 * 60, now))
        assertEquals("4 days left", PlannerMath.formatCountdown("2026-12-30", 9 * 60, now))
        assertTrue(PlannerMath.isEventPast("2026-12-25", 9 * 60, now))
    }

    @Test
    fun validationRejectsEmptyTitleAndInvalidTime() {
        assertNull(PlannerMath.validateExamInput("Midterm", 540, "Hall A", "", 1))
        assertNotNull(PlannerMath.validateExamInput("   ", 540, "", "", 1))
        assertNotNull(PlannerMath.validateExamInput("Midterm", 1500, "", "", 1))
        assertNull(PlannerMath.validateAssignmentInput("Lab Report", 1080, "", 2))
        assertNotNull(PlannerMath.validateAssignmentInput("", 1080, "", 2))
    }
}
