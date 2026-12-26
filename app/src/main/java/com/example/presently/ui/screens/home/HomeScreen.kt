package com.example.presently.ui.screens.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.presently.data.local.entity.AttendanceStatus
import com.example.presently.data.model.AttendanceMath
import com.example.presently.data.model.AttendanceStats
import com.example.presently.data.model.ScheduledClassItem
import com.example.presently.data.model.SubjectSummary
import com.example.presently.data.model.TimeFormat
import com.example.presently.ui.components.AttendanceRing
import com.example.presently.ui.components.GlassCard
import com.example.presently.ui.theme.AuroraAmber
import com.example.presently.ui.theme.AuroraBackgroundDeep
import com.example.presently.ui.theme.AuroraLavender
import com.example.presently.ui.theme.AuroraRose
import com.example.presently.ui.theme.AuroraTealAccent
import com.example.presently.ui.theme.AuroraTealGlow
import com.example.presently.ui.theme.AuroraVioletGlow
import com.example.presently.ui.theme.TextMuted
import com.example.presently.ui.theme.TextPrimary
import com.example.presently.ui.theme.TextSecondary
import com.example.presently.ui.theme.subjectColor
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onMarkAttendance: (ScheduledClassItem, AttendanceStatus) -> Unit,
    onClearMark: (ScheduledClassItem) -> Unit,
    onRemoveTodayHoliday: () -> Unit,
    onRefreshReliability: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTimetable: () -> Unit,
    onOpenSubjects: () -> Unit,
    onAddSubject: () -> Unit,
    onEditSubject: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        onRefreshReliability()
    }

    val dateFormatter = DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault())

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .clipToBounds(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.today.format(dateFormatter),
                            style = MaterialTheme.typography.labelMedium,
                            color = AuroraTealAccent
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Presently",
                                style = MaterialTheme.typography.displayMedium
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(AuroraTealAccent, AuroraVioletGlow)
                                        )
                                    )
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassCard(
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(12.dp),
                            onClick = onOpenTimetable
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = "Weekly timetable",
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Box {
                            GlassCard(
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(12.dp),
                                onClick = onOpenSettings
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "Settings",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            if (uiState.needsReliabilityAttention) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(AuroraAmber)
                                        .border(1.5.dp, AuroraBackgroundDeep, CircleShape)
                                )
                            }
                        }
                    }
                }
            }

            // Overall Attendance Ring + Bunk Summary Card
            item(key = "overall_card") {
                OverallAttendanceCard(stats = uiState.overallStats)
            }

            // Current / Next Class Card
            item(key = "current_class") {
                when {
                    uiState.isHolidayToday -> HolidayBannerCard(
                        title = uiState.holidayTitle ?: "Holiday",
                        onRemove = onRemoveTodayHoliday
                    )
                    uiState.featuredClass != null -> CurrentClassCard(
                        featured = uiState.featuredClass,
                        onMarkAttended = {
                            onMarkAttendance(uiState.featuredClass.item, AttendanceStatus.PRESENT)
                        },
                        onMarkAbsent = {
                            onMarkAttendance(uiState.featuredClass.item, AttendanceStatus.ABSENT)
                        },
                        onMarkCancelled = {
                            onMarkAttendance(uiState.featuredClass.item, AttendanceStatus.CANCELLED)
                        },
                        onClearMark = { onClearMark(uiState.featuredClass.item) },
                        onEditSubject = { onEditSubject(uiState.featuredClass.item.subject.id) }
                    )
                    uiState.subjects.isEmpty() -> EmptyOnboardingCard(onAddSubject = onAddSubject)
                    else -> NoClassesTodayCard(onOpenTimetable = onOpenTimetable)
                }
            }

            // Today's remaining schedule strip (when > 1 class today)
            if (uiState.todayClasses.size > 1 && !uiState.isHolidayToday) {
                item(key = "today_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's Classes",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "${uiState.todayClasses.size} scheduled",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                    }
                }

                items(
                    items = uiState.todayClasses,
                    key = { "today_${it.schedule.id}" }
                ) { item ->
                    TodayMiniClassRow(
                        item = item,
                        onMarkAttendance = { status -> onMarkAttendance(item, status) }
                    )
                }
            }

            // Subject List Section
            item(key = "subjects_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Subjects",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = if (uiState.subjects.isEmpty()) "Add" else "Manage",
                        style = MaterialTheme.typography.labelLarge,
                        color = AuroraTealAccent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(
                                onClick = if (uiState.subjects.isEmpty()) onAddSubject else onOpenSubjects
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (uiState.subjects.isEmpty()) {
                item(key = "subjects_empty_hint") {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onAddSubject
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AuroraVioletGlow.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = AuroraLavender
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "No subjects yet",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Tap to add your subjects and weekly timetable",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            } else {
                items(
                    items = uiState.subjects,
                    key = { "subj_${it.subject.id}" }
                ) { summary ->
                    SubjectSummaryRow(
                        summary = summary,
                        onClick = { onEditSubject(summary.subject.id) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OverallAttendanceCard(stats: AttendanceStats) {
    val isLow = stats.isLow
    val accent = when {
        stats.total == 0 -> AuroraLavender
        isLow -> AuroraAmber
        else -> AuroraTealAccent
    }
    val fontScale = LocalDensity.current.fontScale

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)),
        shape = RoundedCornerShape(28.dp),
        contentPadding = PaddingValues(20.dp),
        borderHighlight = if (stats.total > 0) accent.copy(alpha = 0.7f) else null
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val stackVertically = maxWidth < 310.dp || fontScale >= 1.25f

            val detailsBlock: @Composable (Modifier, Alignment.Horizontal) -> Unit = { mod, align ->
                Column(
                    modifier = mod,
                    horizontalAlignment = align,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(accent.copy(alpha = 0.16f))
                            .border(0.75.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (isLow) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = AuroraAmber,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = when {
                                stats.total == 0 -> "Ready to track"
                                isLow -> "Below target"
                                else -> "On track"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val headline = when {
                        stats.total == 0 -> "Mark your first class"
                        isLow -> if (stats.mustAttendCount == Int.MAX_VALUE) {
                            "Cannot reach 100%"
                        } else {
                            "Attend next ${stats.mustAttendCount}"
                        }
                        stats.canSkipCount == 0 -> "No skips left"
                        stats.canSkipCount == 1 -> "Can skip 1 class"
                        else -> "Can skip ${stats.canSkipCount} classes"
                    }
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        textAlign = if (stackVertically) TextAlign.Center else TextAlign.Start,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (stackVertically) {
                            Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally)
                        } else {
                            Arrangement.spacedBy(14.dp)
                        },
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MiniStat("Present", stats.attended.toString(), AuroraTealAccent)
                        MiniStat("Absent", stats.absent.toString(), if (stats.absent > 0) AuroraRose else TextMuted)
                        MiniStat("Total", stats.total.toString(), TextPrimary)
                    }

                    if (stats.cancelled > 0) {
                        Text(
                            text = "${stats.cancelled} cancelled (excluded)",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (stackVertically) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AttendanceRing(
                        percentage = stats.percentage,
                        targetPercent = stats.targetPercent,
                        size = 132.dp,
                        strokeWidth = 11.dp
                    )
                    detailsBlock(Modifier.fillMaxWidth(), Alignment.CenterHorizontally)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    AttendanceRing(
                        percentage = stats.percentage,
                        targetPercent = stats.targetPercent,
                        size = 132.dp,
                        strokeWidth = 11.dp
                    )
                    detailsBlock(Modifier.weight(1f), Alignment.Start)
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, color: Color) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CurrentClassCard(
    featured: FeaturedClassState,
    onMarkAttended: () -> Unit,
    onMarkAbsent: () -> Unit,
    onMarkCancelled: () -> Unit,
    onClearMark: () -> Unit,
    onEditSubject: () -> Unit
) {
    val item = featured.item
    val color = subjectColor(item.subject.colorHex)
    val badgeText = when {
        featured.isLiveNow -> "LIVE NOW"
        featured.isUpcoming -> "UP NEXT"
        else -> "TODAY'S CLASS"
    }
    val badgeColor = when {
        featured.isLiveNow -> AuroraTealAccent
        featured.isUpcoming -> AuroraLavender
        else -> TextSecondary
    }
    val fontScale = LocalDensity.current.fontScale

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)),
        shape = RoundedCornerShape(26.dp),
        contentPadding = PaddingValues(18.dp),
        borderHighlight = if (featured.isLiveNow) AuroraTealGlow else color.copy(alpha = 0.45f),
        onClick = onEditSubject
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(badgeColor)
                    )
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeColor
                    )
                }

                item.status?.let { status ->
                    StatusPill(status = status)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(46.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(color)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.subject.name,
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = TimeFormat.formatRange(
                                    item.schedule.startMinute,
                                    item.schedule.endMinute
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        if (item.schedule.room.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = item.schedule.room,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Attended / Not attended buttons
            // Before marking: both are outlined.
            // After marking: only the chosen one is filled (teal/amber) with a check icon & updated label.
            val attendedSelected = item.status == AttendanceStatus.PRESENT
            val absentSelected = item.status == AttendanceStatus.ABSENT

            val attendedBg by animateColorAsState(
                if (attendedSelected) AuroraTealAccent else Color.Transparent,
                tween(200),
                label = "attended_bg"
            )
            val attendedBorder by animateColorAsState(
                if (attendedSelected) AuroraTealAccent else AuroraTealAccent.copy(alpha = 0.55f),
                tween(200),
                label = "attended_border"
            )
            val attendedFg by animateColorAsState(
                if (attendedSelected) AuroraBackgroundDeep else AuroraTealAccent,
                tween(200),
                label = "attended_fg"
            )
            val absentBg by animateColorAsState(
                if (absentSelected) AuroraAmber else Color.Transparent,
                tween(200),
                label = "absent_bg"
            )
            val absentBorder by animateColorAsState(
                if (absentSelected) AuroraAmber else AuroraAmber.copy(alpha = 0.55f),
                tween(200),
                label = "absent_border"
            )
            val absentFg by animateColorAsState(
                if (absentSelected) AuroraBackgroundDeep else TextPrimary,
                tween(200),
                label = "absent_fg"
            )

            val attendedButton: @Composable (Modifier) -> Unit = { btnMod ->
                Row(
                    modifier = btnMod
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(attendedBg)
                        .border(1.1.dp, attendedBorder, RoundedCornerShape(16.dp))
                        .clickable(onClick = onMarkAttended)
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = attendedFg,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (attendedSelected) "Marked attended" else "Attended",
                        style = MaterialTheme.typography.labelLarge,
                        color = attendedFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val absentButton: @Composable (Modifier) -> Unit = { btnMod ->
                Row(
                    modifier = btnMod
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(absentBg)
                        .border(1.1.dp, absentBorder, RoundedCornerShape(16.dp))
                        .clickable(onClick = onMarkAbsent)
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (absentSelected) Icons.Rounded.Check else Icons.Rounded.Close,
                        contentDescription = null,
                        tint = absentFg,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (absentSelected) "Marked absent" else "Not attended",
                        style = MaterialTheme.typography.labelLarge,
                        color = absentFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth < 290.dp || fontScale >= 1.35f) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        attendedButton(Modifier.fillMaxWidth())
                        absentButton(Modifier.fillMaxWidth())
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        attendedButton(Modifier.weight(1f))
                        absentButton(Modifier.weight(1f))
                    }
                }
            }

            // Secondary row: Cancelled + Clear mark
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val cancelledSelected = item.status == AttendanceStatus.CANCELLED
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (cancelledSelected) AuroraAmber else Color.White.copy(alpha = 0.05f)
                        )
                        .border(
                            0.8.dp,
                            if (cancelledSelected) AuroraAmber else Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable(onClick = onMarkCancelled)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = null,
                        tint = if (cancelledSelected) AuroraBackgroundDeep else AuroraAmber,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (cancelledSelected) "Class Cancelled" else "Mark Cancelled",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (cancelledSelected) AuroraBackgroundDeep else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (item.status != null) {
                    Text(
                        text = "Clear mark",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onClearMark)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TodayMiniClassRow(
    item: ScheduledClassItem,
    onMarkAttendance: (AttendanceStatus) -> Unit
) {
    val color = subjectColor(item.subject.colorHex)
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.subject.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(TimeFormat.formatRange(item.schedule.startMinute, item.schedule.endMinute))
                        if (item.schedule.room.isNotBlank()) {
                            append(" · ")
                            append(item.schedule.room)
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QuickStatusChip(
                    selected = item.status == AttendanceStatus.PRESENT,
                    selectedColor = AuroraTealAccent,
                    icon = Icons.Rounded.Check,
                    contentDescription = "Attended",
                    onClick = { onMarkAttendance(AttendanceStatus.PRESENT) }
                )
                QuickStatusChip(
                    selected = item.status == AttendanceStatus.ABSENT,
                    selectedColor = AuroraAmber,
                    icon = if (item.status == AttendanceStatus.ABSENT) Icons.Rounded.Check else Icons.Rounded.Close,
                    contentDescription = if (item.status == AttendanceStatus.ABSENT) "Marked absent" else "Not attended",
                    onClick = { onMarkAttendance(AttendanceStatus.ABSENT) }
                )
                QuickStatusChip(
                    selected = item.status == AttendanceStatus.CANCELLED,
                    selectedColor = AuroraLavender,
                    icon = Icons.Rounded.Block,
                    contentDescription = "Cancelled",
                    onClick = { onMarkAttendance(AttendanceStatus.CANCELLED) }
                )
            }
        }
    }
}

@Composable
private fun QuickStatusChip(
    selected: Boolean,
    selectedColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) selectedColor else Color.White.copy(alpha = 0.08f))
            .border(
                BorderStroke(0.75.dp, if (selected) selectedColor else Color.White.copy(alpha = 0.16f)),
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) AuroraBackgroundDeep else TextSecondary,
            modifier = Modifier.size(15.dp)
        )
    }
}

@Composable
private fun SubjectSummaryRow(
    summary: SubjectSummary,
    onClick: () -> Unit
) {
    val color = subjectColor(summary.subject.colorHex)
    val pct = summary.stats.percentage
    val isLow = summary.stats.isLow
    val pctColor = when {
        pct == null -> TextMuted
        isLow -> AuroraAmber
        else -> AuroraTealAccent
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(15.dp),
        onClick = onClick
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = summary.subject.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (summary.subject.code.isNotBlank()) {
                            Text(
                                text = summary.subject.code,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                    val subtitle = buildString {
                        if (summary.stats.total > 0) {
                            append("${summary.stats.attended}/${summary.stats.total} attended")
                            if (isLow && summary.stats.mustAttendCount < Int.MAX_VALUE) {
                                append(" · attend ${summary.stats.mustAttendCount}")
                            } else if (!isLow && summary.stats.canSkipCount > 0) {
                                append(" · skip ${summary.stats.canSkipCount}")
                            }
                        } else {
                            val count = summary.weeklyClassCount
                            append(
                                if (count == 0) "No classes scheduled"
                                else "$count ${if (count == 1) "class" else "classes"}/week"
                            )
                        }
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isLow) AuroraAmber.copy(alpha = 0.9f) else TextMuted
                    )
                }

                Text(
                    text = AttendanceMath.formatPercent(pct),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = pctColor
                )
            }

            val targetFraction = (pct ?: 0f).coerceIn(0f, 100f) / 100f
            val animatedFraction by animateFloatAsState(
                targetValue = targetFraction,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
                label = "subject_bar_${summary.subject.id}"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color.White.copy(alpha = 0.08f))
            ) {
                if (animatedFraction > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFraction)
                            .height(5.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                Brush.horizontalGradient(
                                    if (isLow) listOf(AuroraAmber, Color(0xFFFF9852))
                                    else listOf(color, AuroraTealAccent)
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusPill(status: AttendanceStatus) {
    val (label, color) = when (status) {
        AttendanceStatus.PRESENT -> "Marked attended" to AuroraTealAccent
        AttendanceStatus.ABSENT -> "Marked absent" to AuroraAmber
        AttendanceStatus.CANCELLED -> "Cancelled" to AuroraLavender
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .border(0.75.dp, color.copy(alpha = 0.4f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color
        )
    }
}

@Composable
private fun EmptyOnboardingCard(onAddSubject: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        contentPadding = PaddingValues(20.dp),
        borderHighlight = AuroraVioletGlow
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Set up your semester",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Add your subjects and weekly class times to unlock your daily schedule, timetable, and attendance ring.",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(
                onClick = onAddSubject,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraTealAccent,
                    contentColor = AuroraBackgroundDeep
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add First Subject", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun NoClassesTodayCard(onOpenTimetable: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(18.dp),
        onClick = onOpenTimetable
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(AuroraTealAccent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EventBusy,
                    contentDescription = null,
                    tint = AuroraTealAccent
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "No classes today",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Enjoy the break — tap to peek at your weekly timetable.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun HolidayBannerCard(
    title: String,
    onRemove: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(18.dp),
        borderHighlight = AuroraAmber
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "HOLIDAY",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = AuroraAmber
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Excluded from attendance and class notifications.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Remove",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = AuroraAmber,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(AuroraAmber.copy(alpha = 0.14f))
                    .clickable(onClick = onRemove)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}
