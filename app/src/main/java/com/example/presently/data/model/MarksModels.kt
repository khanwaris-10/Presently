package com.example.presently.data.model

import com.example.presently.data.local.entity.TestMarkEntity
import java.util.Locale
import kotlin.math.floor

data class TestMarkItem(
    val mark: TestMarkEntity,
    val subjectName: String,
    val subjectColorHex: Long
) {
    val percentage: Float
        get() = MarksMath.percentage(mark.obtainedMarks, mark.maxMarks)
}

data class SubjectMarksSummary(
    val subjectId: Long,
    val subjectName: String,
    val subjectCode: String,
    val colorHex: Long,
    val marks: List<TestMarkEntity>
) {
    val totalObtained: Double get() = marks.sumOf { it.obtainedMarks }
    val totalMax: Double get() = marks.sumOf { it.maxMarks }
    val overallPercentage: Float?
        get() = if (totalMax <= 0.0) null else MarksMath.percentage(totalObtained, totalMax)
    val averagePercentage: Float?
        get() = if (marks.isEmpty()) null else marks.map {
            MarksMath.percentage(it.obtainedMarks, it.maxMarks)
        }.average().toFloat()
}

sealed interface SaveMarkResult {
    data class Success(val markId: Long) : SaveMarkResult
    data class ValidationError(val message: String) : SaveMarkResult
}

object MarksMath {
    fun percentage(obtained: Double, max: Double): Float {
        if (max <= 0.0) return 0f
        return ((obtained / max) * 100.0).toFloat().coerceIn(0f, 100f)
    }

    fun formatScore(value: Double): String {
        val rounded = floor(value * 100.0 + 0.5) / 100.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", rounded).trimEnd('0').trimEnd('.')
        }
    }

    fun formatScorePair(obtained: Double, max: Double): String {
        return "${formatScore(obtained)} / ${formatScore(max)}"
    }

    fun validateMarkInput(
        subjectId: Long,
        title: String,
        obtainedText: String,
        maxText: String,
        notes: String
    ): String? {
        if (subjectId <= 0L) return "Please select a subject."
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return "Test title is required."
        if (cleanTitle.length > 60) return "Test title must be 60 characters or fewer."
        val obtained = obtainedText.trim().toDoubleOrNull()
            ?: return "Enter a valid number for obtained marks."
        val max = maxText.trim().toDoubleOrNull()
            ?: return "Enter a valid number for maximum marks."
        if (!obtained.isFinite() || !max.isFinite()) return "Marks must be valid finite numbers."
        if (max <= 0.0) return "Maximum marks must be greater than 0."
        if (obtained < 0.0) return "Obtained marks cannot be negative."
        if (obtained > max) return "Obtained marks cannot exceed maximum marks."
        if (notes.trim().length > 200) return "Notes must be 200 characters or fewer."
        return null
    }
}
