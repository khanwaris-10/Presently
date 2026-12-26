package com.example.presently.ui.screens.insights

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.presently.data.local.entity.AttendanceStatus
import com.example.presently.data.model.AttendanceMath
import com.example.presently.data.model.TimeFormat
import com.example.presently.ui.components.GlassCard
import com.example.presently.ui.theme.AuroraAmber
import com.example.presently.ui.theme.AuroraBackgroundDeep
import com.example.presently.ui.theme.AuroraLavender
import com.example.presently.ui.theme.AuroraRose
import com.example.presently.ui.theme.AuroraTealAccent
import com.example.presently.ui.theme.GlassBorderSubtle
import com.example.presently.ui.theme.TextMuted
import com.example.presently.ui.theme.TextPrimary
import com.example.presently.ui.theme.TextSecondary
import com.example.presently.ui.theme.subjectColor
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarTabContent(
    uiState: InsightsUiState,
    onSelectSubject: (Long?) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onMarkEntry: (CalendarDayEntry, AttendanceStatus) -> Unit,
    onClearEntry: (CalendarDayEntry) -> Unit,
    onToggleHoliday: () -> Unit
) {
    val today = LocalDate.now()
    val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
    val dayFormatter = DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault())

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Filter strip: Overall + subjects
            item(key = "filter_strip") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SubjectFilterChip(
                        label = "Overall",
                        dotColor = AuroraTealAccent,
                        selected = uiState.calendarSubjectId == null,
                        onClick = { onSelectSubject(null) }
                    )
                    uiState.subjects.forEach { summary ->
                        SubjectFilterChip(
                            label = summary.subject.name,
                            dotColor = subjectColor(summary.subject.colorHex),
                            selected = uiState.calendarSubjectId == summary.subject.id,
                            onClick = { onSelectSubject(summary.subject.id) }
                        )
                    }
                }
            }

            // Monthly Calendar Card
            item(key = "calendar_card") {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Month Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = onPrevMonth, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronLeft,
                                    contentDescription = "Previous month",
                                    tint = TextPrimary
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = uiState.currentMonth.format(monthFormatter),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                if (uiState.currentMonth != YearMonth.from(today)) {
                                    Text(
                                        text = "Jump to today",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AuroraTealAccent,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(onClick = onJumpToday)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            IconButton(onClick = onNextMonth, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "Next month",
                                    tint = TextPrimary
                                )
                            }
                        }

                        // Weekday headers (Mon–Sun)
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("M", "T", "W", "T", "F", "S", "S").forEach { label ->
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextMuted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Calendar weeks grid
                        val firstOfMonth = uiState.currentMonth.atDay(1)
                        val leadingEmpty = firstOfMonth.dayOfWeek.value - 1
                        val daysInMonth = uiState.currentMonth.lengthOfMonth()
                        val totalCells = ((leadingEmpty + daysInMonth + 6) / 7) * 7

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (weekStart in 0 until totalCells step 7) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (offset in 0 until 7) {
                                        val cellIndex = weekStart + offset
                                        val dayNumber = cellIndex - leadingEmpty + 1
                                        if (dayNumber !in 1..daysInMonth) {
                                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                        } else {
                                            val date = uiState.currentMonth.atDay(dayNumber)
                                            val cellInfo = uiState.dayCells[date]
                                            CalendarDayCell(
                                                dayNumber = dayNumber,
                                                info = cellInfo,
                                                isSelected = date == uiState.selectedDate,
                                                isToday = date == today,
                                                onClick = { onSelectDate(date) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Legend
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LegendDot("Present", AuroraTealAccent)
                            LegendDot("Absent", AuroraRose)
                            LegendDot("Cancelled", AuroraAmber)
                            LegendDot("Holiday", AuroraLavender)
                        }
                    }
                }
            }

            // Monthly Summary Row
            item(key = "month_summary") {
                val stats = uiState.monthStats
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column {
                            Text("This Month", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text(
                                text = AttendanceMath.formatPercent(stats.percentage),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = when {
                                    stats.percentage == null -> TextPrimary
                                    stats.isLow -> AuroraAmber
                                    else -> AuroraTealAccent
                                }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            MonthStatPill(stats.attended.toString(), "P", AuroraTealAccent)
                            MonthStatPill(stats.absent.toString(), "A", AuroraRose)
                            MonthStatPill(stats.cancelled.toString(), "C", AuroraAmber)
                            MonthStatPill(uiState.monthHolidayCount.toString(), "H", AuroraLavender)
                        }
                    }
                }
            }

            // Selected Day Header + Holiday Toggle
            item(key = "selected_day_header") {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column {
                        Text(
                            text = uiState.selectedDate.format(dayFormatter),
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (uiState.selectedDate == today) {
                            Text("Today", style = MaterialTheme.typography.labelSmall, color = AuroraTealAccent)
                        }
                    }

                    val isHoliday = uiState.selectedDayHoliday != null
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isHoliday) AuroraLavender.copy(alpha = 0.22f)
                                else Color.White.copy(alpha = 0.06f)
                            )
                            .border(
                                0.8.dp,
                                if (isHoliday) AuroraLavender else GlassBorderSubtle,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable(onClick = onToggleHoliday)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BeachAccess,
                            contentDescription = null,
                            tint = if (isHoliday) AuroraLavender else TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isHoliday) "Holiday · Undo" else "Mark Holiday",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isHoliday) AuroraLavender else TextSecondary
                        )
                    }
                }
            }

            // Day entries
            if (uiState.selectedDayHoliday != null) {
                item(key = "holiday_notice") {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderHighlight = AuroraLavender.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = "${uiState.selectedDayHoliday.title} — classes on this day don't count towards attendance.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            } else if (uiState.selectedDayEntries.isEmpty()) {
                item(key = "no_entries") {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No scheduled classes or records on this date.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(items = uiState.selectedDayEntries, key = { it.key }) { entry ->
                    CalendarDayEntryCard(
                        entry = entry,
                        onMark = { status -> onMarkEntry(entry, status) },
                        onClear = { onClearEntry(entry) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    dayNumber: Int,
    info: DayCellInfo?,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isSelected -> AuroraTealAccent.copy(alpha = 0.24f)
        info?.isHoliday == true -> AuroraLavender.copy(alpha = 0.16f)
        isToday -> Color.White.copy(alpha = 0.08f)
        else -> Color.Transparent
    }
    val borderColor = when {
        isSelected -> AuroraTealAccent
        isToday -> AuroraTealAccent.copy(alpha = 0.45f)
        info?.isHoliday == true -> AuroraLavender.copy(alpha = 0.5f)
        else -> Color.Transparent
    }

    Column(
        modifier = modifier
            .aspectRatio(1f)
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(
                width = if (borderColor != Color.Transparent) 1.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = dayNumber.toString(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isSelected) AuroraTealAccent else TextPrimary,
            maxLines = 1,
            softWrap = false
        )
        Spacer(modifier = Modifier.height(3.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.height(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (info?.isHoliday == true) {
                StatusDot(AuroraLavender)
            } else if (info != null) {
                if (info.hasPresent) StatusDot(AuroraTealAccent)
                if (info.hasAbsent) StatusDot(AuroraRose)
                if (info.hasCancelled) StatusDot(AuroraAmber)
            }
        }
    }
}

@Composable
private fun StatusDot(color: Color) {
    Box(
        modifier = Modifier
            .size(5.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun MonthStatPill(value: String, shortLabel: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = color
        )
        Text(text = shortLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun CalendarDayEntryCard(
    entry: CalendarDayEntry,
    onMark: (AttendanceStatus) -> Unit,
    onClear: () -> Unit
) {
    val accent = subjectColor(entry.subject.colorHex)
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(32.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(accent)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.subject.name,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val timeText = if (entry.endMinute != null) {
                        TimeFormat.formatRange(entry.startMinute, entry.endMinute)
                    } else {
                        TimeFormat.formatMinutes(entry.startMinute) + " (past record)"
                    }
                    Text(
                        text = if (entry.room.isNotBlank()) "$timeText · ${entry.room}" else timeText,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (entry.status != null) {
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onClear)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EntryStatusButton(
                    label = "Present",
                    icon = Icons.Rounded.Check,
                    selected = entry.status == AttendanceStatus.PRESENT,
                    color = AuroraTealAccent,
                    onClick = { onMark(AttendanceStatus.PRESENT) },
                    modifier = Modifier.weight(1f)
                )
                EntryStatusButton(
                    label = "Absent",
                    icon = Icons.Rounded.Close,
                    selected = entry.status == AttendanceStatus.ABSENT,
                    color = AuroraRose,
                    onClick = { onMark(AttendanceStatus.ABSENT) },
                    modifier = Modifier.weight(1f)
                )
                EntryStatusButton(
                    label = "Cancel",
                    icon = Icons.Rounded.Block,
                    selected = entry.status == AttendanceStatus.CANCELLED,
                    color = AuroraAmber,
                    onClick = { onMark(AttendanceStatus.CANCELLED) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun EntryStatusButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) color else Color.White.copy(alpha = 0.06f))
            .border(
                BorderStroke(0.8.dp, if (selected) color else Color.White.copy(alpha = 0.14f)),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) AuroraBackgroundDeep else color,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) AuroraBackgroundDeep else TextPrimary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun SubjectFilterChip(
    label: String,
    dotColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) dotColor.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f))
            .border(
                BorderStroke(0.9.dp, if (selected) dotColor else GlassBorderSubtle),
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) TextPrimary else TextSecondary,
            maxLines = 1
        )
    }
}
