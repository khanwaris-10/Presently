package com.example.presently.widget

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.presently.MainActivity
import com.example.presently.PresentlyApplication
import com.example.presently.data.local.entity.AppSettingsEntity
import com.example.presently.data.local.entity.AttendanceStatus
import com.example.presently.data.model.AttendanceMath
import com.example.presently.data.model.TimeFormat
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class WidgetClassRow(
    val startMinute: Int,
    val subjectName: String,
    val timeRange: String,
    val room: String,
    val status: AttendanceStatus?,
    val colorArgb: Long
)

private data class WidgetSnapshot(
    val dateLabel: String,
    val overallPercentText: String,
    val isLow: Boolean,
    val isHoliday: Boolean,
    val holidayTitle: String?,
    val classes: List<WidgetClassRow>
)

class TodayClassesWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = loadSnapshot(context.applicationContext)
        provideContent {
            TodayClassesWidgetContent(snapshot)
        }
    }

    private suspend fun loadSnapshot(appContext: Context): WidgetSnapshot {
        val db = (appContext as PresentlyApplication).container.database
        val today = LocalDate.now()
        val todayStr = today.toString()
        val isoDay = today.dayOfWeek.value
        val dateLabel = today.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))

        val settings = db.settingsDao().getSettings() ?: AppSettingsEntity()
        val holidays = db.attendanceDao().observeAllHolidays().first()
        val holidayMap = holidays.associateBy { it.date }
        val todayHoliday = holidayMap[todayStr]

        val allRecords = db.attendanceDao().observeAllRecords().first()
        val validRecords = allRecords.filter { it.date !in holidayMap }
        val attended = validRecords.count { it.status == AttendanceStatus.PRESENT }
        val absent = validRecords.count { it.status == AttendanceStatus.ABSENT }
        val total = attended + absent
        val pct = if (total == 0) null else (attended * 100f) / total
        val isLow = total > 0 && (attended * 100L) < (settings.targetAttendancePercent.toLong() * total)

        val todayRecordBySchedule = allRecords
            .filter { it.date == todayStr && it.scheduleId != null }
            .associateBy { it.scheduleId }

        val subjects = db.subjectDao().observeSubjectsWithSchedules().first()
        val rows = subjects.flatMap { rel ->
            rel.schedules
                .filter { it.dayOfWeek == isoDay }
                .map { slot ->
                    WidgetClassRow(
                        startMinute = slot.startMinute,
                        subjectName = rel.subject.name,
                        timeRange = TimeFormat.formatRange(slot.startMinute, slot.endMinute),
                        room = slot.room,
                        status = todayRecordBySchedule[slot.id]?.status,
                        colorArgb = rel.subject.colorHex
                    )
                }
        }.sortedWith(compareBy({ it.startMinute }, { it.subjectName }))

        return WidgetSnapshot(
            dateLabel = dateLabel,
            overallPercentText = AttendanceMath.formatPercent(pct),
            isLow = isLow,
            isHoliday = todayHoliday != null,
            holidayTitle = todayHoliday?.title,
            classes = rows
        )
    }
}

@Composable
private fun TodayClassesWidgetContent(snapshot: WidgetSnapshot) {
    val bgDark = Color(0xFF0D0B21)
    val cardBg = Color(0xFF1A173B)
    val teal = Color(0xFF5EF2D6)
    val amber = Color(0xFFFFC86B)
    val rose = Color(0xFFFF6B8A)
    val textPrimary = Color(0xFFF5F4FF)
    val textSecondary = Color(0xFFB0ACD0)
    val textMuted = Color(0xFF7D78A3)

    val pctColor = if (snapshot.isLow) amber else teal

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bgDark)
            .cornerRadius(22.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Header row
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "Presently",
                    style = TextStyle(
                        color = ColorProvider(textPrimary),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = snapshot.dateLabel,
                    style = TextStyle(
                        color = ColorProvider(textMuted),
                        fontSize = 11.sp
                    )
                )
            }

            Box(
                modifier = GlanceModifier
                    .background(cardBg)
                    .cornerRadius(12.dp)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = snapshot.overallPercentText,
                    style = TextStyle(
                        color = ColorProvider(pctColor),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        when {
            snapshot.isHoliday -> {
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(cardBg)
                        .cornerRadius(14.dp)
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "HOLIDAY",
                            style = TextStyle(
                                color = ColorProvider(amber),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = GlanceModifier.height(2.dp))
                        Text(
                            text = snapshot.holidayTitle ?: "No classes today",
                            style = TextStyle(
                                color = ColorProvider(textPrimary),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            snapshot.classes.isEmpty() -> {
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(cardBg)
                        .cornerRadius(14.dp)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "No classes scheduled today",
                        style = TextStyle(
                            color = ColorProvider(textSecondary),
                            fontSize = 13.sp
                        ),
                        maxLines = 1
                    )
                }
            }

            else -> {
                val visible = snapshot.classes.take(4)
                visible.forEachIndexed { index, row ->
                    if (index > 0) {
                        Spacer(modifier = GlanceModifier.height(6.dp))
                    }
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .background(cardBg)
                            .cornerRadius(12.dp)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .size(8.dp)
                                .cornerRadius(4.dp)
                                .background(Color((row.colorArgb or 0xFF000000L).toInt()))
                        ) {}
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = row.subjectName,
                                style = TextStyle(
                                    color = ColorProvider(textPrimary),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = if (row.room.isNotBlank()) "${row.timeRange} · ${row.room}" else row.timeRange,
                                style = TextStyle(
                                    color = ColorProvider(textMuted),
                                    fontSize = 10.5.sp
                                ),
                                maxLines = 1
                            )
                        }
                        val (badge, badgeColor) = when (row.status) {
                            AttendanceStatus.PRESENT -> "✓" to teal
                            AttendanceStatus.ABSENT -> "✗" to rose
                            AttendanceStatus.CANCELLED -> "C" to amber
                            null -> "•" to textMuted
                        }
                        Text(
                            text = badge,
                            style = TextStyle(
                                color = ColorProvider(badgeColor),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                if (snapshot.classes.size > visible.size) {
                    Spacer(modifier = GlanceModifier.height(5.dp))
                    Text(
                        text = "+${snapshot.classes.size - visible.size} more classes",
                        style = TextStyle(
                            color = ColorProvider(textMuted),
                            fontSize = 10.5.sp
                        )
                    )
                }
            }
        }
    }
}

object WidgetUpdater {
    private const val TAG = "WidgetUpdater"

    suspend fun updateAll(context: Context) {
        try {
            val manager = GlanceAppWidgetManager(context.applicationContext)
            if (manager.getGlanceIds(TodayClassesWidget::class.java).isNotEmpty()) {
                TodayClassesWidget().updateAll(context.applicationContext)
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to update TodayClassesWidget", t)
        }
    }
}
