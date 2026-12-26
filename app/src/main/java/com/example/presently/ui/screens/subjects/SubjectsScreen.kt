package com.example.presently.ui.screens.subjects

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.presently.data.model.AttendanceMath
import com.example.presently.data.model.ScheduledClassItem
import com.example.presently.data.model.SubjectSummary
import com.example.presently.data.model.TimeFormat
import com.example.presently.ui.components.GlassCard
import com.example.presently.ui.theme.AuroraAmber
import com.example.presently.ui.theme.AuroraBackgroundDeep
import com.example.presently.ui.theme.AuroraLavender
import com.example.presently.ui.theme.AuroraRose
import com.example.presently.ui.theme.AuroraSurface
import com.example.presently.ui.theme.AuroraTealAccent
import com.example.presently.ui.theme.GlassBorderSubtle
import com.example.presently.ui.theme.TextMuted
import com.example.presently.ui.theme.TextPrimary
import com.example.presently.ui.theme.TextSecondary
import com.example.presently.ui.theme.subjectColor

@Composable
fun SubjectsScreen(
    uiState: SubjectsUiState,
    onSelectTab: (SubjectsTab) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectDay: (Int) -> Unit,
    onAddSubject: () -> Unit,
    onEditSubject: (Long) -> Unit,
    onRequestDelete: (SubjectSummary) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        val isWide = maxWidth >= 680.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header + Add Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = if (uiState.selectedTab == SubjectsTab.TIMETABLE && isWide) 1280.dp else 840.dp)
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (uiState.selectedTab == SubjectsTab.SUBJECTS) "Subjects" else "Timetable",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = if (uiState.selectedTab == SubjectsTab.SUBJECTS) {
                            val n = uiState.allSubjects.size
                            if (n == 0) "Manage your courses" else "$n ${if (n == 1) "subject" else "subjects"}"
                        } else {
                            val totalSlots = uiState.weeklyTimetable.values.sumOf { it.size }
                            if (totalSlots == 0) "Your weekly schedule" else "$totalSlots weekly ${if (totalSlots == 1) "class" else "classes"}"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(AuroraTealAccent)
                        .clickable(onClick = onAddSubject)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add subject",
                        tint = AuroraBackgroundDeep,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Add",
                        style = MaterialTheme.typography.labelLarge,
                        color = AuroraBackgroundDeep,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Segmented Toggle: Subjects | Timetable
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
                    .padding(horizontal = 20.dp)
            ) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(4.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        SegmentedOption(
                            label = "Subjects",
                            selected = uiState.selectedTab == SubjectsTab.SUBJECTS,
                            onClick = { onSelectTab(SubjectsTab.SUBJECTS) },
                            modifier = Modifier.weight(1f)
                        )
                        SegmentedOption(
                            label = "Timetable",
                            selected = uiState.selectedTab == SubjectsTab.TIMETABLE,
                            onClick = { onSelectTab(SubjectsTab.TIMETABLE) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(
                targetState = uiState.selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "subjects_tab_content",
                modifier = Modifier
                    .weight(1f)
                    .clipToBounds()
            ) { tab ->
                when (tab) {
                    SubjectsTab.SUBJECTS -> SubjectsListContent(
                        uiState = uiState,
                        onSearchChange = onSearchChange,
                        onAddSubject = onAddSubject,
                        onEditSubject = onEditSubject,
                        onRequestDelete = onRequestDelete
                    )

                    SubjectsTab.TIMETABLE -> {
                        if (isWide) {
                            TabletWeeklyTimetableGrid(
                                timetable = uiState.weeklyTimetable,
                                todayDayOfWeek = uiState.todayDayOfWeek,
                                currentMinute = uiState.currentMinute,
                                onEditSubject = onEditSubject,
                                onAddSubject = onAddSubject
                            )
                        } else {
                            PhoneTimetableContent(
                                timetable = uiState.weeklyTimetable,
                                selectedDay = uiState.selectedDay,
                                todayDayOfWeek = uiState.todayDayOfWeek,
                                currentMinute = uiState.currentMinute,
                                onSelectDay = onSelectDay,
                                onEditSubject = onEditSubject,
                                onAddSubject = onAddSubject
                            )
                        }
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    uiState.pendingDeleteSubject?.let { target ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            containerColor = AuroraSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text("Delete \"${target.subject.name}\"?", style = MaterialTheme.typography.titleLarge)
            },
            text = {
                Text(
                    "This will permanently remove its weekly schedule and attendance history.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmDelete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AuroraRose,
                        contentColor = AuroraBackgroundDeep
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Delete", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDelete) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SegmentedOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) AuroraTealAccent.copy(alpha = 0.2f) else Color.Transparent)
            .border(
                width = if (selected) 0.9.dp else 0.dp,
                color = if (selected) AuroraTealAccent.copy(alpha = 0.45f) else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) AuroraTealAccent else TextSecondary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubjectsListContent(
    uiState: SubjectsUiState,
    onSearchChange: (String) -> Unit,
    onAddSubject: () -> Unit,
    onEditSubject: (Long) -> Unit,
    onRequestDelete: (SubjectSummary) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 4.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.allSubjects.size >= 4 || uiState.searchQuery.isNotEmpty()) {
                item(key = "search") {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Search subjects or codes", color = TextMuted)
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = TextMuted)
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = TextMuted)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AuroraTealAccent.copy(alpha = 0.65f),
                            unfocusedBorderColor = GlassBorderSubtle,
                            focusedContainerColor = Color.White.copy(alpha = 0.06f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.04f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = AuroraTealAccent
                        )
                    )
                }
            }

            if (uiState.allSubjects.isEmpty()) {
                item(key = "empty") {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(24.dp),
                        shape = RoundedCornerShape(26.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(AuroraLavender.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarViewWeek,
                                    contentDescription = null,
                                    tint = AuroraLavender,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Text(
                                text = "Build your subject list",
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Add each subject along with its weekly days and times to populate your timetable automatically.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onAddSubject,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AuroraTealAccent,
                                    contentColor = AuroraBackgroundDeep
                                )
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Subject", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            } else if (uiState.filteredSubjects.isEmpty()) {
                item(key = "no_match") {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No subjects match \"${uiState.searchQuery}\".",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(
                    items = uiState.filteredSubjects,
                    key = { it.subject.id }
                ) { summary ->
                    SubjectDetailCard(
                        summary = summary,
                        onEdit = { onEditSubject(summary.subject.id) },
                        onDelete = { onRequestDelete(summary) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubjectDetailCard(
    summary: SubjectSummary,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val color = subjectColor(summary.subject.colorHex)
    val isLow = summary.stats.isLow
    val groupedTimes = summary.schedules
        .groupBy { it.startMinute to it.endMinute }
        .entries
        .sortedBy { it.key.first }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(16.dp),
        onClick = onEdit
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(38.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(color)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = summary.subject.name,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (summary.subject.code.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(color.copy(alpha = 0.14f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = summary.subject.code,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = color
                                )
                            }
                        }
                    }
                    if (summary.subject.notes.isNotBlank()) {
                        Text(
                            text = summary.subject.notes,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = AttendanceMath.formatPercent(summary.stats.percentage),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = when {
                            summary.stats.percentage == null -> TextMuted
                            isLow -> AuroraAmber
                            else -> AuroraTealAccent
                        }
                    )
                    if (summary.stats.total > 0) {
                        Text(
                            text = "${summary.stats.attended}/${summary.stats.total}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }

            // Weekly class pills grouped by time
            if (groupedTimes.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    groupedTimes.forEach { (timePair, slots) ->
                        val daysText = slots.sortedBy { it.dayOfWeek }
                            .joinToString(", ") { TimeFormat.dayShortLabel(it.dayOfWeek) }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(0.6.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = color,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "$daysText · ${TimeFormat.formatRange(timePair.first, timePair.second)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "No weekly classes added yet — tap to schedule",
                    style = MaterialTheme.typography.bodySmall,
                    color = AuroraAmber.copy(alpha = 0.85f)
                )
            }

            // Footer actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val targetLabel = summary.subject.targetPercent?.let { "Custom target $it%" }
                    ?: "Target ${summary.stats.targetPercent}%"
                Text(
                    text = targetLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit subject",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete subject",
                            tint = AuroraRose.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PhoneTimetableContent(
    timetable: Map<Int, List<ScheduledClassItem>>,
    selectedDay: Int,
    todayDayOfWeek: Int,
    currentMinute: Int,
    onSelectDay: (Int) -> Unit,
    onEditSubject: (Long) -> Unit,
    onAddSubject: () -> Unit
) {
    val dayClasses = timetable[selectedDay].orEmpty()

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Mon–Sun day selector strip
        val fontScale = LocalDensity.current.fontScale
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            val compactDays = maxWidth < 330.dp || fontScale >= 1.25f
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (1..7).forEach { day ->
                    val isSelected = day == selectedDay
                    val isToday = day == todayDayOfWeek
                    val count = timetable[day]?.size ?: 0

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                when {
                                    isSelected -> AuroraTealAccent
                                    isToday -> AuroraTealAccent.copy(alpha = 0.12f)
                                    else -> Color.White.copy(alpha = 0.05f)
                                }
                            )
                            .border(
                                width = 0.8.dp,
                                color = when {
                                    isSelected -> AuroraTealAccent
                                    isToday -> AuroraTealAccent.copy(alpha = 0.45f)
                                    else -> Color.White.copy(alpha = 0.1f)
                                },
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectDay(day) }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (compactDays) TimeFormat.daySingleLetter(day)
                            else TimeFormat.dayShortLabel(day).take(3),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isSelected) AuroraBackgroundDeep else TextPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.height(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(count.coerceAtMost(3)) {
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) AuroraBackgroundDeep.copy(alpha = 0.8f)
                                            else AuroraTealAccent
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "day_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = TimeFormat.dayFullLabel(selectedDay) +
                            if (selectedDay == todayDayOfWeek) " · Today" else "",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${dayClasses.size} ${if (dayClasses.size == 1) "class" else "classes"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                }
            }

            if (dayClasses.isEmpty()) {
                item(key = "day_empty") {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(24.dp),
                        onClick = onAddSubject
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Free day!",
                                style = MaterialTheme.typography.titleLarge,
                                color = AuroraTealAccent
                            )
                            Text(
                                text = "No classes scheduled on ${TimeFormat.dayFullLabel(selectedDay)}.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            } else {
                items(
                    items = dayClasses,
                    key = { "slot_${it.schedule.id}" }
                ) { item ->
                    val isLive = selectedDay == todayDayOfWeek &&
                        currentMinute in item.schedule.startMinute until item.schedule.endMinute
                    TimetableSlotCard(
                        item = item,
                        isLive = isLive,
                        onClick = { onEditSubject(item.subject.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TimetableSlotCard(
    item: ScheduledClassItem,
    isLive: Boolean,
    onClick: () -> Unit
) {
    val color = subjectColor(item.subject.colorHex)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Time rail column
        Column(
            modifier = Modifier.widthIn(min = 68.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = TimeFormat.formatMinutes(item.schedule.startMinute),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (isLive) AuroraTealAccent else TextPrimary,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = TimeFormat.formatMinutes(item.schedule.endMinute),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
                softWrap = false
            )
        }

        // Card
        GlassCard(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(20.dp),
            contentPadding = PaddingValues(14.dp),
            borderHighlight = if (isLive) AuroraTealAccent else color.copy(alpha = 0.45f),
            onClick = onClick
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(44.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(color)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.subject.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isLive) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AuroraTealAccent.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "NOW",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AuroraTealAccent
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = TimeFormat.formatDuration(
                                item.schedule.startMinute,
                                item.schedule.endMinute
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = color
                        )
                        if (item.schedule.room.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = item.schedule.room,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabletWeeklyTimetableGrid(
    timetable: Map<Int, List<ScheduledClassItem>>,
    todayDayOfWeek: Int,
    currentMinute: Int,
    onEditSubject: (Long) -> Unit,
    onAddSubject: () -> Unit
) {
    val allSlots = timetable.values.flatten()
    if (allSlots.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            GlassCard(
                modifier = Modifier.widthIn(max = 520.dp),
                contentPadding = PaddingValues(28.dp),
                onClick = onAddSubject
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("No classes scheduled yet", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Add subjects with weekly class days and times to view your full week grid here.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        return
    }

    val hasWeekend = timetable[6].orEmpty().isNotEmpty() || timetable[7].orEmpty().isNotEmpty()
    val days = if (hasWeekend) (1..7).toList() else (1..5).toList()

    val minHour = (allSlots.minOf { it.schedule.startMinute } / 60).coerceIn(0, 8)
    val maxHour = ((allSlots.maxOf { it.schedule.endMinute } + 59) / 60).coerceIn(minHour + 6, 23)
    val hourHeight = 64.dp
    val totalGridHeight = hourHeight * (maxHour - minHour)

    val verticalScroll = rememberScrollState()
    val horizontalScroll = rememberScrollState()

    GlassCard(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(bottom = 20.dp),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Day header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(horizontalScroll)
            ) {
                Spacer(modifier = Modifier.width(58.dp))
                days.forEach { day ->
                    val isToday = day == todayDayOfWeek
                    Box(
                        modifier = Modifier
                            .width(140.dp)
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isToday) AuroraTealAccent.copy(alpha = 0.18f)
                                else Color.Transparent
                            )
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = TimeFormat.dayShortLabel(day) + if (isToday) " •" else "",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isToday) AuroraTealAccent else TextPrimary
                        )
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            // Scrollable time grid
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(verticalScroll)
                    .horizontalScroll(horizontalScroll)
            ) {
                // Hour labels column
                Box(
                    modifier = Modifier
                        .width(58.dp)
                        .height(totalGridHeight)
                ) {
                    for (hour in minHour until maxHour) {
                        Text(
                            text = TimeFormat.formatMinutes(hour * 60),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            modifier = Modifier
                                .offset(y = hourHeight * (hour - minHour))
                                .padding(top = 4.dp, end = 6.dp)
                                .align(Alignment.TopEnd)
                        )
                    }
                }

                // Day columns
                days.forEach { day ->
                    val isToday = day == todayDayOfWeek
                    Box(
                        modifier = Modifier
                            .width(140.dp)
                            .height(totalGridHeight)
                            .background(
                                if (isToday) AuroraTealAccent.copy(alpha = 0.04f)
                                else Color.Transparent
                            )
                    ) {
                        // Hour gridlines
                        for (hour in minHour until maxHour) {
                            HorizontalDivider(
                                modifier = Modifier.offset(y = hourHeight * (hour - minHour)),
                                color = Color.White.copy(alpha = 0.06f)
                            )
                        }

                        // Current time line
                        if (isToday && currentMinute in (minHour * 60)..(maxHour * 60)) {
                            val offsetMinutes = currentMinute - minHour * 60
                            HorizontalDivider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .offset(y = hourHeight * (offsetMinutes / 60f)),
                                thickness = 2.dp,
                                color = AuroraTealAccent
                            )
                        }

                        // Class blocks
                        timetable[day].orEmpty().forEach { item ->
                            val startOffset = (item.schedule.startMinute - minHour * 60).coerceAtLeast(0)
                            val duration = (item.schedule.endMinute - item.schedule.startMinute).coerceAtLeast(25)
                            val color = subjectColor(item.subject.colorHex)

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp)
                                    .offset(y = hourHeight * (startOffset / 60f))
                                    .height(hourHeight * (duration / 60f) - 3.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(color.copy(alpha = 0.20f))
                                    .border(
                                        BorderStroke(1.dp, color.copy(alpha = 0.55f)),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onEditSubject(item.subject.id) }
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = item.subject.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = TimeFormat.formatRange(
                                        item.schedule.startMinute,
                                        item.schedule.endMinute
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = color,
                                    maxLines = 1
                                )
                                if (item.schedule.room.isNotBlank()) {
                                    Text(
                                        text = item.schedule.room,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
