package com.example.presently

import com.example.presently.data.local.entity.ClassScheduleEntity
import com.example.presently.notifications.AlarmScheduler
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

class AlarmSchedulerTest {
    private val zone = ZoneId.of("UTC")

    @Test
    fun nextMorningTriggerSchedulesSameDayWhenInFuture() {
        val now = ZonedDateTime.of(2026, 12, 26, 6, 0, 0, 0, zone)
        val trigger = AlarmScheduler.nextMorningTriggerMillis(minuteOfDay = 7 * 60 + 30, now = now)
        val actual = ZonedDateTime.ofInstant(Instant.ofEpochMilli(trigger), zone)
        assertEquals(ZonedDateTime.of(2026, 12, 26, 7, 30, 0, 0, zone), actual)
    }

    @Test
    fun nextMorningTriggerSchedulesTomorrowWhenPassed() {
        val now = ZonedDateTime.of(2026, 12, 26, 7, 30, 0, 0, zone)
        val trigger = AlarmScheduler.nextMorningTriggerMillis(minuteOfDay = 7 * 60 + 30, now = now)
        val actual = ZonedDateTime.ofInstant(Instant.ofEpochMilli(trigger), zone)
        assertEquals(ZonedDateTime.of(2026, 12, 27, 7, 30, 0, 0, zone), actual)
    }

    @Test
    fun nextClassTriggerSchedulesNextWeekWhenSameDayJustFired() {
        // 2026-12-28 is a Monday (dayOfWeek = 1)
        val now = ZonedDateTime.of(2026, 12, 28, 9, 0, 0, 0, zone)
        val schedule = ClassScheduleEntity(
            id = 1L,
            subjectId = 1L,
            dayOfWeek = 1,
            startMinute = 9 * 60,
            endMinute = 10 * 60
        )
        val trigger = AlarmScheduler.nextClassTriggerMillis(schedule, now)
        val actual = ZonedDateTime.ofInstant(Instant.ofEpochMilli(trigger), zone)
        assertEquals(ZonedDateTime.of(2027, 1, 4, 9, 0, 0, 0, zone), actual)
    }

    @Test
    fun nextClassTriggerSchedulesLaterSameDay() {
        val now = ZonedDateTime.of(2026, 12, 28, 8, 15, 0, 0, zone)
        val schedule = ClassScheduleEntity(
            id = 2L,
            subjectId = 1L,
            dayOfWeek = 1,
            startMinute = 9 * 60,
            endMinute = 10 * 60
        )
        val trigger = AlarmScheduler.nextClassTriggerMillis(schedule, now)
        val actual = ZonedDateTime.ofInstant(Instant.ofEpochMilli(trigger), zone)
        assertEquals(ZonedDateTime.of(2026, 12, 28, 9, 0, 0, 0, zone), actual)
    }
}
