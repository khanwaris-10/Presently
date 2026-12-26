package com.example.presently.data.model

import com.example.presently.data.local.entity.AssignmentEntity
import com.example.presently.data.local.entity.ExamEntity
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

data class ExamItem(
    val exam: ExamEntity,
    val subjectName: String?,
    val subjectColorHex: Long?,
    val daysRemaining: Long,
    val isPast: Boolean,
    val countdownLabel: String
)

data class AssignmentItem(
    val assignment: AssignmentEntity,
    val subjectName: String?,
    val subjectColorHex: Long?,
    val daysRemaining: Long,
    val isOverdue: Boolean,
    val countdownLabel: String
)

sealed interface SavePlannerResult {
    data class Success(val id: Long) : SavePlannerResult
    data class ValidationError(val message: String) : SavePlannerResult
}

object PlannerMath {
    val EXAM_REMINDER_OPTIONS = listOf(0, 1, 3, 7)
    val ASSIGNMENT_REMINDER_OPTIONS = listOf(0, 1, 2, 3, 7)

    fun reminderOptionLabel(daysBefore: Int): String = when (daysBefore) {
        0 -> "Same day"
        1 -> "1 day before"
        else -> "$daysBefore days before"
    }

    fun reminderOptionShort(daysBefore: Int): String = when (daysBefore) {
        0 -> "Same day"
        1 -> "1d before"
        else -> "${daysBefore}d before"
    }

    fun daysUntil(dateStr: String, today: LocalDate = LocalDate.now()): Long {
        val target = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return 0L
        return ChronoUnit.DAYS.between(today, target)
    }

    fun isEventPast(
        dateStr: String,
        timeMinute: Int,
        now: ZonedDateTime = ZonedDateTime.now()
    ): Boolean {
        val eventZdt = toEventZonedDateTime(dateStr, timeMinute, now.zone) ?: return false
        return eventZdt.isBefore(now)
    }

    fun formatCountdown(
        dateStr: String,
        timeMinute: Int,
        now: ZonedDateTime = ZonedDateTime.now(),
        pastLabel: String = "Passed"
    ): String {
        val eventZdt = toEventZonedDateTime(dateStr, timeMinute, now.zone) ?: return dateStr
        if (eventZdt.isBefore(now)) {
            val daysAgo = ChronoUnit.DAYS.between(eventZdt.toLocalDate(), now.toLocalDate())
            return when {
                daysAgo <= 0L -> pastLabel
                daysAgo == 1L -> "Yesterday"
                else -> "$daysAgo days ago"
            }
        }
        val dayDiff = ChronoUnit.DAYS.between(now.toLocalDate(), eventZdt.toLocalDate())
        return when {
            dayDiff == 0L -> {
                val mins = Duration.between(now, eventZdt).toMinutes().coerceAtLeast(1)
                val h = mins / 60
                val m = mins % 60
                when {
                    h > 0 && m > 0 -> "Today · ${h}h ${m}m"
                    h > 0 -> "Today · ${h}h"
                    else -> "Today · ${m}m"
                }
            }
            dayDiff == 1L -> "Tomorrow"
            else -> "$dayDiff days left"
        }
    }

    fun formatShortCountdown(
        dateStr: String,
        timeMinute: Int,
        now: ZonedDateTime = ZonedDateTime.now()
    ): Pair<String, String> {
        val eventZdt = toEventZonedDateTime(dateStr, timeMinute, now.zone) ?: return "—" to ""
        if (eventZdt.isBefore(now)) return "Done" to "passed"
        val dayDiff = ChronoUnit.DAYS.between(now.toLocalDate(), eventZdt.toLocalDate())
        return when {
            dayDiff == 0L -> {
                val mins = Duration.between(now, eventZdt).toMinutes().coerceAtLeast(1)
                val h = mins / 60
                if (h >= 1) "${h}h" to "left today" else "${mins}m" to "left today"
            }
            dayDiff == 1L -> "1" to "day left"
            else -> "$dayDiff" to "days left"
        }
    }

    /**
     * Computes when a reminder alarm should trigger for an exam or assignment.
     * - [reminderDaysBefore] == 0: 2 hours before event time on the same day.
     * - [reminderDaysBefore] > 0: 9:00 AM local time, [reminderDaysBefore] days earlier.
     * Returns null if the reminder time has already passed (with a 10s safety buffer).
     */
    fun computeReminderTriggerMillis(
        dateStr: String,
        timeMinute: Int,
        reminderDaysBefore: Int,
        now: ZonedDateTime = ZonedDateTime.now()
    ): Long? {
        val eventZdt = toEventZonedDateTime(dateStr, timeMinute, now.zone) ?: return null
        if (!eventZdt.isAfter(now)) return null

        val reminderZdt = if (reminderDaysBefore <= 0) {
            eventZdt.minusHours(2).let { twoHoursBefore ->
                if (twoHoursBefore.toLocalDate() != eventZdt.toLocalDate()) {
                    // Event is very early (e.g. 1:00 AM) — stay on event date at 12:00 AM or earlier.
                    ZonedDateTime.of(eventZdt.toLocalDate(), LocalTime.MIDNIGHT, now.zone)
                } else {
                    twoHoursBefore
                }
            }
        } else {
            ZonedDateTime.of(
                eventZdt.toLocalDate().minusDays(reminderDaysBefore.toLong()),
                LocalTime.of(9, 0),
                now.zone
            )
        }

        return if (reminderZdt.isAfter(now.plusSeconds(10))) {
            reminderZdt.toInstant().toEpochMilli()
        } else {
            null
        }
    }

    fun toEventZonedDateTime(
        dateStr: String,
        timeMinute: Int,
        zone: ZoneId = ZoneId.systemDefault()
    ): ZonedDateTime? {
        val date = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return null
        val clamped = timeMinute.coerceIn(0, 23 * 60 + 59)
        val time = LocalTime.of(clamped / 60, clamped % 60)
        return ZonedDateTime.of(date, time, zone)
    }

    fun validateExamInput(
        title: String,
        timeMinute: Int,
        room: String,
        notes: String,
        reminderDaysBefore: Int
    ): String? {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return "Exam title is required."
        if (cleanTitle.length > 80) return "Exam title must be 80 characters or fewer."
        if (timeMinute !in 0..1439) return "Choose a valid exam time."
        if (room.trim().length > 50) return "Room / hall must be 50 characters or fewer."
        if (notes.trim().length > 250) return "Notes must be 250 characters or fewer."
        if (reminderDaysBefore !in 0..30) return "Reminder lead time must be between 0 and 30 days."
        return null
    }

    fun validateAssignmentInput(
        title: String,
        timeMinute: Int,
        notes: String,
        reminderDaysBefore: Int
    ): String? {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return "Assignment title is required."
        if (cleanTitle.length > 80) return "Assignment title must be 80 characters or fewer."
        if (timeMinute !in 0..1439) return "Choose a valid due time."
        if (notes.trim().length > 250) return "Notes must be 250 characters or fewer."
        if (reminderDaysBefore !in 0..30) return "Reminder lead time must be between 0 and 30 days."
        return null
    }
}
