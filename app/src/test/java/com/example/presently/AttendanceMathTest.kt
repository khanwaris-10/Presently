package com.example.presently

import com.example.presently.data.model.AttendanceMath
import com.example.presently.data.model.AttendanceStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AttendanceMathTest {

    @Test
    fun emptyStatsReturnNullPercentageAndZeroCounts() {
        val stats = AttendanceStats(attended = 0, absent = 0, cancelled = 2, targetPercent = 75)
        assertEquals(0, stats.total)
        assertNull(stats.percentage)
        assertFalse(stats.isLow)
        assertEquals(0, stats.canSkipCount)
        assertEquals(0, stats.mustAttendCount)
    }

    @Test
    fun exactTargetAllowsZeroSkipsAndRequiresZeroClasses() {
        assertEquals(0, AttendanceMath.canSkip(attended = 3, total = 4, targetPercent = 75))
        assertEquals(0, AttendanceMath.mustAttend(attended = 3, total = 4, targetPercent = 75))
    }

    @Test
    fun aboveTargetCalculatesExactSkipCount() {
        // 8/10 = 80%. Skip 0 -> 80%, no skip 1 -> 8/11 = 72.7% < 75%
        assertEquals(0, AttendanceMath.canSkip(attended = 8, total = 10, targetPercent = 75))
        // 9/10 = 90%. Skip 2 -> 9/12 = 75.0%, skip 3 -> 9/13 = 69.2%
        assertEquals(2, AttendanceMath.canSkip(attended = 9, total = 10, targetPercent = 75))
    }

    @Test
    fun belowTargetCalculatesExactMustAttendCount() {
        // 5/10 = 50%. Attend 10 -> 15/20 = 75%
        assertEquals(10, AttendanceMath.mustAttend(attended = 5, total = 10, targetPercent = 75))
        val stats = AttendanceStats(attended = 5, absent = 5, cancelled = 1, targetPercent = 75)
        assertTrue(stats.isLow)
        assertEquals(10, stats.mustAttendCount)
    }

    @Test
    fun hundredPercentTargetHandlesDeficitSafely() {
        assertEquals(0, AttendanceMath.canSkip(attended = 5, total = 5, targetPercent = 100))
        assertEquals(Int.MAX_VALUE, AttendanceMath.mustAttend(attended = 4, total = 5, targetPercent = 100))
    }
}
