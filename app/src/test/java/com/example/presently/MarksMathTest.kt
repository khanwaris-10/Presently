package com.example.presently

import com.example.presently.data.model.MarksMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MarksMathTest {

    @Test
    fun percentageCalculatesAccuratelyAndClamps() {
        assertEquals(75f, MarksMath.percentage(75.0, 100.0), 0.001f)
        assertEquals(92.5f, MarksMath.percentage(18.5, 20.0), 0.001f)
        assertEquals(0f, MarksMath.percentage(10.0, 0.0), 0.001f)
    }

    @Test
    fun formatScoreTrimsTrailingZeros() {
        assertEquals("18", MarksMath.formatScore(18.0))
        assertEquals("18.5", MarksMath.formatScore(18.5))
        assertEquals("18.75", MarksMath.formatScore(18.75))
        assertEquals("18.5 / 20", MarksMath.formatScorePair(18.5, 20.0))
    }

    @Test
    fun validationCatchesInvalidMarks() {
        assertNull(MarksMath.validateMarkInput(1L, "Midterm 1", "42.5", "50", ""))
        assertNotNull(MarksMath.validateMarkInput(0L, "Quiz", "8", "10", ""))
        assertNotNull(MarksMath.validateMarkInput(1L, "   ", "8", "10", ""))
        assertNotNull(MarksMath.validateMarkInput(1L, "Quiz", "-1", "10", ""))
        assertNotNull(MarksMath.validateMarkInput(1L, "Quiz", "11", "10", ""))
        assertNotNull(MarksMath.validateMarkInput(1L, "Quiz", "5", "0", ""))
        assertNotNull(MarksMath.validateMarkInput(1L, "Quiz", "abc", "10", ""))
    }
}
