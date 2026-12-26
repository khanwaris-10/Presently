package com.example.presently.data.model

import kotlin.math.floor

data class AttendanceStats(
    val attended: Int,
    val absent: Int,
    val cancelled: Int,
    val targetPercent: Int
) {
    /** Total countable classes (excludes cancelled and holidays). */
    val total: Int get() = attended + absent

    /** Attendance percentage in 0..100, or null when no countable classes exist yet. */
    val percentage: Float?
        get() = if (total == 0) null else (attended * 100f) / total

    val isLow: Boolean
        get() = total > 0 && (attended * 100L) < (targetPercent.toLong() * total)

    /** Maximum consecutive upcoming classes that can be skipped while staying >= target. */
    val canSkipCount: Int
        get() = AttendanceMath.canSkip(attended, total, targetPercent)

    /** Minimum consecutive upcoming classes that must be attended to reach >= target. */
    val mustAttendCount: Int
        get() = AttendanceMath.mustAttend(attended, total, targetPercent)
}

object AttendanceMath {
    fun canSkip(attended: Int, total: Int, targetPercent: Int): Int {
        if (total <= 0) return 0
        val p = targetPercent.coerceIn(1, 100).toLong()
        val a = attended.coerceAtLeast(0).toLong()
        val t = total.coerceAtLeast(0).toLong()
        val numerator = 100L * a - p * t
        if (numerator < 0L) return 0
        return (numerator / p).toInt()
    }

    fun mustAttend(attended: Int, total: Int, targetPercent: Int): Int {
        if (total <= 0) return 0
        val p = targetPercent.coerceIn(1, 100).toLong()
        val a = attended.coerceAtLeast(0).toLong()
        val t = total.coerceAtLeast(0).toLong()
        val deficit = p * t - 100L * a
        if (deficit <= 0L) return 0
        if (p >= 100L) return Int.MAX_VALUE
        val denom = 100L - p
        return ((deficit + denom - 1L) / denom).toInt()
    }

    fun formatPercent(percentage: Float?): String {
        if (percentage == null) return "—"
        val rounded = floor(percentage * 10f + 0.5f) / 10f
        return if (rounded % 1f == 0f) {
            "${rounded.toInt()}%"
        } else {
            String.format(java.util.Locale.US, "%.1f%%", rounded)
        }
    }
}
