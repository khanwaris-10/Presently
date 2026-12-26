package com.example.presently.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.graphics.toColorInt
import com.example.presently.data.model.AttendanceMath
import com.example.presently.data.model.AttendanceStats
import com.example.presently.data.model.SubjectSummary
import java.io.File
import java.io.OutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.ceil

/**
 * Generates a crisp, printable A4 attendance report PDF with overall stats,
 * subject-wise totals/percentages, and automatic multi-page pagination.
 */
object PdfReportGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 40f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN_X * 2f

    private val COLOR_PRIMARY = "#0D0B21".toColorInt()
    private val COLOR_TEAL = "#00A38D".toColorInt()
    private val COLOR_AMBER = "#D97706".toColorInt()
    private val COLOR_ROSE = "#DC2626".toColorInt()
    private val COLOR_TEXT_DARK = "#18182F".toColorInt()
    private val COLOR_TEXT_MUTED = "#646482".toColorInt()
    private val COLOR_ROW_ALT = "#F5F4FB".toColorInt()
    private val COLOR_AMBER_BG = "#FFF8E8".toColorInt()
    private val COLOR_BORDER = "#E0DFEE".toColorInt()
    private val COLOR_HEADER_BG = "#0D0B21".toColorInt()

    fun writeReport(
        outputStream: OutputStream,
        overallStats: AttendanceStats,
        subjects: List<SubjectSummary>,
        holidayCount: Int,
        generatedDate: LocalDate = LocalDate.now()
    ) {
        val document = PdfDocument()
        val dateLabel = generatedDate.format(DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.getDefault()))

        val rowsPerFirstPage = 16
        val rowsPerNextPage = 24
        val totalPages = if (subjects.size <= rowsPerFirstPage) {
            1
        } else {
            1 + ceil((subjects.size - rowsPerFirstPage).toDouble() / rowsPerNextPage).toInt()
        }

        val sortedSubjects = subjects.sortedBy { it.subject.name.lowercase(Locale.getDefault()) }
        var rowIndex = 0

        for (pageNumber in 1..totalPages) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas
            var y = 44f

            if (pageNumber == 1) {
                y = drawTitleBanner(canvas, y, dateLabel, overallStats.targetPercent)
                y = drawSummaryCard(canvas, y + 18f, overallStats, holidayCount)
                y += 22f
            } else {
                val contPaint = paint(12f, COLOR_TEXT_MUTED, bold = true)
                canvas.drawText("Presently — Attendance Report (continued)", MARGIN_X, y, contPaint)
                y += 20f
            }

            y = drawTableHeader(canvas, y)
            val limit = if (pageNumber == 1) rowsPerFirstPage else rowsPerNextPage
            var drawn = 0

            if (sortedSubjects.isEmpty() && pageNumber == 1) {
                val emptyPaint = paint(10.5f, COLOR_TEXT_MUTED)
                canvas.drawText("No subjects have been added yet.", MARGIN_X + 10f, y + 24f, emptyPaint)
            } else {
                while (rowIndex < sortedSubjects.size && drawn < limit) {
                    val summary = sortedSubjects[rowIndex]
                    y = drawSubjectRow(canvas, y, summary, drawn % 2 == 1)
                    rowIndex++
                    drawn++
                }
            }

            drawFooter(canvas, pageNumber, totalPages, dateLabel)
            document.finishPage(page)
        }

        try {
            document.writeTo(outputStream)
        } finally {
            document.close()
        }
    }

    fun writeReportToCache(
        context: Context,
        overallStats: AttendanceStats,
        subjects: List<SubjectSummary>,
        holidayCount: Int
    ): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val fileName = "Presently_Attendance_Report_${LocalDate.now()}.pdf"
        val file = File(reportsDir, fileName)
        file.outputStream().use { stream ->
            writeReport(stream, overallStats, subjects, holidayCount)
        }
        return file
    }

    private fun drawTitleBanner(
        canvas: Canvas,
        startY: Float,
        dateLabel: String,
        targetPercent: Int
    ): Float {
        val height = 74f
        val rect = RectF(MARGIN_X, startY, MARGIN_X + CONTENT_WIDTH, startY + height)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_HEADER_BG }
        canvas.drawRoundRect(rect, 12f, 12f, bgPaint)

        // Small teal accent bar on left
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = "#5EF2D6".toColorInt() }
        canvas.drawRoundRect(
            RectF(MARGIN_X + 14f, startY + 18f, MARGIN_X + 19f, startY + height - 18f),
            3f, 3f, accentPaint
        )

        canvas.drawText(
            "Presently",
            MARGIN_X + 30f,
            startY + 34f,
            paint(20f, Color.WHITE, bold = true)
        )
        canvas.drawText(
            "Student Attendance Report  ·  Target $targetPercent%",
            MARGIN_X + 30f,
            startY + 53f,
            paint(10.5f, "#C7C4E6".toColorInt())
        )

        val datePaint = paint(10f, "#5EF2D6".toColorInt(), bold = true, align = Paint.Align.RIGHT)
        canvas.drawText(dateLabel, MARGIN_X + CONTENT_WIDTH - 16f, startY + 36f, datePaint)

        return startY + height
    }

    private fun drawSummaryCard(
        canvas: Canvas,
        startY: Float,
        stats: AttendanceStats,
        holidayCount: Int
    ): Float {
        val height = 84f
        val rect = RectF(MARGIN_X, startY, MARGIN_X + CONTENT_WIDTH, startY + height)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_ROW_ALT }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(rect, 10f, 10f, bgPaint)
        canvas.drawRoundRect(rect, 10f, 10f, borderPaint)

        val colWidth = CONTENT_WIDTH / 5f
        val pctColor = when {
            stats.total == 0 -> COLOR_TEXT_DARK
            stats.isLow -> COLOR_AMBER
            else -> COLOR_TEAL
        }
        val items = listOf(
            Triple("OVERALL", AttendanceMath.formatPercent(stats.percentage), pctColor),
            Triple("PRESENT", stats.attended.toString(), COLOR_TEAL),
            Triple("ABSENT", stats.absent.toString(), if (stats.absent > 0) COLOR_ROSE else COLOR_TEXT_DARK),
            Triple("CANCELLED", stats.cancelled.toString(), COLOR_TEXT_MUTED),
            Triple("HOLIDAYS", holidayCount.toString(), COLOR_TEXT_MUTED)
        )

        items.forEachIndexed { idx, (label, value, color) ->
            val cx = MARGIN_X + colWidth * idx + colWidth / 2f
            canvas.drawText(value, cx, startY + 38f, paint(19f, color, bold = true, align = Paint.Align.CENTER))
            canvas.drawText(label, cx, startY + 54f, paint(8f, COLOR_TEXT_MUTED, bold = true, align = Paint.Align.CENTER))
        }

        val guidance = when {
            stats.total == 0 -> "No countable classes recorded yet (cancelled classes and holidays are excluded)."
            stats.isLow && stats.mustAttendCount == Int.MAX_VALUE -> "100% target cannot be reached with current absences."
            stats.isLow -> "Below ${stats.targetPercent}% target — attend the next ${stats.mustAttendCount} class(es) to catch up."
            stats.canSkipCount == 0 -> "Right at ${stats.targetPercent}% target — no skips available right now."
            else -> "On track — you can skip up to ${stats.canSkipCount} upcoming class(es) and stay at ${stats.targetPercent}%."
        }
        canvas.drawText(
            guidance,
            MARGIN_X + 14f,
            startY + 73f,
            paint(8.5f, COLOR_TEXT_MUTED)
        )

        return startY + height
    }

    private fun drawTableHeader(canvas: Canvas, startY: Float): Float {
        val rowHeight = 28f
        val rect = RectF(MARGIN_X, startY, MARGIN_X + CONTENT_WIDTH, startY + rowHeight)
        val bgPaint = Paint().apply { color = COLOR_PRIMARY }
        canvas.drawRect(rect, bgPaint)

        val textPaint = paint(8.5f, Color.WHITE, bold = true)
        val rightPaint = paint(8.5f, Color.WHITE, bold = true, align = Paint.Align.RIGHT)

        val yText = startY + 18f
        canvas.drawText("SUBJECT", MARGIN_X + 10f, yText, textPaint)
        canvas.drawText("PRESENT", MARGIN_X + 275f, yText, rightPaint)
        canvas.drawText("ABSENT", MARGIN_X + 328f, yText, rightPaint)
        canvas.drawText("CANCELLED", MARGIN_X + 388f, yText, rightPaint)
        canvas.drawText("TOTAL", MARGIN_X + 432f, yText, rightPaint)
        canvas.drawText("%", MARGIN_X + 478f, yText, rightPaint)
        canvas.drawText("STATUS", MARGIN_X + CONTENT_WIDTH - 10f, yText, rightPaint)

        return startY + rowHeight
    }

    private fun drawSubjectRow(
        canvas: Canvas,
        startY: Float,
        summary: SubjectSummary,
        striped: Boolean
    ): Float {
        val rowHeight = 29f
        val isLow = summary.stats.isLow
        val bgColor = when {
            isLow -> COLOR_AMBER_BG
            striped -> COLOR_ROW_ALT
            else -> Color.WHITE
        }
        canvas.drawRect(MARGIN_X, startY, MARGIN_X + CONTENT_WIDTH, startY + rowHeight, Paint().apply { color = bgColor })
        canvas.drawLine(
            MARGIN_X,
            startY + rowHeight,
            MARGIN_X + CONTENT_WIDTH,
            startY + rowHeight,
            Paint().apply { color = COLOR_BORDER; strokeWidth = 0.7f }
        )

        val yText = startY + 18.5f
        val nameLabel = buildString {
            append(summary.subject.name)
            if (summary.subject.code.isNotBlank()) {
                append(" (${summary.subject.code})")
            }
        }.let { if (it.length > 34) it.take(33) + "…" else it }

        canvas.drawText(nameLabel, MARGIN_X + 10f, yText, paint(9.5f, COLOR_TEXT_DARK, bold = true))
        canvas.drawText(summary.stats.attended.toString(), MARGIN_X + 275f, yText, paint(9.5f, COLOR_TEAL, bold = true, align = Paint.Align.RIGHT))
        canvas.drawText(
            summary.stats.absent.toString(),
            MARGIN_X + 328f,
            yText,
            paint(9.5f, if (summary.stats.absent > 0) COLOR_ROSE else COLOR_TEXT_DARK, align = Paint.Align.RIGHT)
        )
        canvas.drawText(summary.stats.cancelled.toString(), MARGIN_X + 388f, yText, paint(9.5f, COLOR_TEXT_MUTED, align = Paint.Align.RIGHT))
        canvas.drawText(summary.stats.total.toString(), MARGIN_X + 432f, yText, paint(9.5f, COLOR_TEXT_DARK, align = Paint.Align.RIGHT))

        val pctColor = when {
            summary.stats.percentage == null -> COLOR_TEXT_MUTED
            isLow -> COLOR_AMBER
            else -> COLOR_TEAL
        }
        canvas.drawText(
            AttendanceMath.formatPercent(summary.stats.percentage),
            MARGIN_X + 478f,
            yText,
            paint(9.5f, pctColor, bold = true, align = Paint.Align.RIGHT)
        )
        val statusText = when {
            summary.stats.total == 0 -> "No data"
            isLow -> "Low"
            else -> "On track"
        }
        canvas.drawText(
            statusText,
            MARGIN_X + CONTENT_WIDTH - 10f,
            yText,
            paint(8.5f, pctColor, bold = true, align = Paint.Align.RIGHT)
        )

        return startY + rowHeight
    }

    private fun drawFooter(canvas: Canvas, page: Int, totalPages: Int, dateLabel: String) {
        val y = PAGE_HEIGHT - 26f
        canvas.drawText(
            "Generated by Presently · $dateLabel · Cancelled classes & holidays excluded",
            MARGIN_X,
            y,
            paint(8f, COLOR_TEXT_MUTED)
        )
        canvas.drawText(
            "Page $page of $totalPages",
            MARGIN_X + CONTENT_WIDTH,
            y,
            paint(8f, COLOR_TEXT_MUTED, align = Paint.Align.RIGHT)
        )
    }

    private fun paint(
        size: Float,
        color: Int,
        bold: Boolean = false,
        align: Paint.Align = Paint.Align.LEFT
    ): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.textSize = size
        this.color = color
        this.typeface = Typeface.create(Typeface.SANS_SERIF, if (bold) Typeface.BOLD else Typeface.NORMAL)
        this.textAlign = align
    }
}
