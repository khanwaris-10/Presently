package com.example.presently.data.model

import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

object TimeFormat {
    fun formatMinutes(minutesSinceMidnight: Int, use24Hour: Boolean = false): String {
        val clamped = minutesSinceMidnight.coerceIn(0, 1440)
        val hour24 = (clamped / 60) % 24
        val minute = clamped % 60
        return if (use24Hour) {
            String.format(Locale.getDefault(), "%02d:%02d", hour24, minute)
        } else {
            val suffix = if (hour24 < 12) "AM" else "PM"
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            String.format(Locale.getDefault(), "%d:%02d %s", hour12, minute, suffix)
        }
    }

    fun formatRange(startMinute: Int, endMinute: Int, use24Hour: Boolean = false): String {
        return "${formatMinutes(startMinute, use24Hour)} – ${formatMinutes(endMinute, use24Hour)}"
    }

    fun formatDuration(startMinute: Int, endMinute: Int): String {
        val duration = (endMinute - startMinute).coerceAtLeast(0)
        val hours = duration / 60
        val mins = duration % 60
        return when {
            hours > 0 && mins > 0 -> "${hours}h ${mins}m"
            hours > 0 -> "${hours}h"
            else -> "${mins}m"
        }
    }

    fun dayShortLabel(isoDayOfWeek: Int): String {
        return DayOfWeek.of(isoDayOfWeek.coerceIn(1, 7))
            .getDisplayName(TextStyle.SHORT, Locale.getDefault())
            .take(3)
    }

    fun daySingleLetter(isoDayOfWeek: Int): String {
        return DayOfWeek.of(isoDayOfWeek.coerceIn(1, 7))
            .getDisplayName(TextStyle.NARROW, Locale.getDefault())
    }

    fun dayFullLabel(isoDayOfWeek: Int): String {
        return DayOfWeek.of(isoDayOfWeek.coerceIn(1, 7))
            .getDisplayName(TextStyle.FULL, Locale.getDefault())
    }
}
