package com.example.presently.ui.screens.planner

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.presently.data.local.entity.AssignmentEntity
import com.example.presently.data.local.entity.ExamEntity
import com.example.presently.data.model.AssignmentItem
import com.example.presently.data.model.ExamItem
import com.example.presently.data.model.PlannerMath
import com.example.presently.data.model.SubjectSummary
import com.example.presently.data.model.TimeFormat
import com.example.presently.ui.components.AuroraDatePickerDialog
import com.example.presently.ui.components.GlassCard
import com.example.presently.ui.screens.insights.SubjectFilterChip
import com.example.presently.ui.theme.AuroraAmber
import com.example.presently.ui.theme.AuroraBackgroundDeep
import com.example.presently.ui.theme.AuroraLavender
import com.example.presently.ui.theme.AuroraRose
import com.example.presently.ui.theme.AuroraSurface
import com.example.presently.ui.theme.AuroraSurfaceElevated
import com.example.presently.ui.theme.AuroraTealAccent
import com.example.presently.ui.theme.AuroraVioletGlow
import com.example.presently.ui.theme.GlassBorderSubtle
import com.example.presently.ui.theme.TextMuted
import com.example.presently.ui.theme.TextPrimary
import com.example.presently.ui.theme.TextSecondary
import com.example.presently.ui.theme.subjectColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun PlannerScreen(
    uiState: PlannerUiState,
    onSelectTab: (PlannerTab) -> Unit,
    onSelectExamFilter: (ExamFilter) -> Unit,
    onSelectAssignmentFilter: (AssignmentFilter) -> Unit,
    onAddExam: () -> Unit,
    onEditExam: (ExamEntity) -> Unit,
    onDismissExamEditor: () -> Unit,
    onUpdateExamEditor: ((ExamEditorState) -> ExamEditorState) -> Unit,
    onSaveExam: () -> Unit,
    onDeleteExam: (ExamEntity) -> Unit,
    onAddAssignment: () -> Unit,
    onEditAssignment: (AssignmentEntity) -> Unit,
    onToggleAssignmentCompleted: (AssignmentEntity) -> Unit,
    onDismissAssignmentEditor: () -> Unit,
    onUpdateAssignmentEditor: ((AssignmentEditorState) -> AssignmentEditorState) -> Unit,
    onSaveAssignment: () -> Unit,
    onDeleteAssignment: (AssignmentEntity) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header + Add button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp)
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (uiState.selectedTab == PlannerTab.EXAMS) "Exams" else "Assignments",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = if (uiState.selectedTab == PlannerTab.EXAMS) {
                        val n = uiState.upcomingExamCount
                        if (n == 0) "No upcoming exams" else "$n upcoming ${if (n == 1) "exam" else "exams"}"
                    } else {
                        val n = uiState.pendingCount
                        if (n == 0) "All caught up" else "$n pending ${if (n == 1) "task" else "tasks"}"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(AuroraTealAccent)
                    .clickable(
                        onClick = if (uiState.selectedTab == PlannerTab.EXAMS) onAddExam else onAddAssignment
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add",
                    tint = AuroraBackgroundDeep,
                    modifier = Modifier.size(18.dp)
                )
                Text("Add", style = MaterialTheme.typography.labelLarge, color = AuroraBackgroundDeep)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Segmented toggle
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
                    PlannerSegment(
                        label = "Exams",
                        selected = uiState.selectedTab == PlannerTab.EXAMS,
                        onClick = { onSelectTab(PlannerTab.EXAMS) },
                        modifier = Modifier.weight(1f)
                    )
                    PlannerSegment(
                        label = "Assignments",
                        selected = uiState.selectedTab == PlannerTab.ASSIGNMENTS,
                        onClick = { onSelectTab(PlannerTab.ASSIGNMENTS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AnimatedContent(
            targetState = uiState.selectedTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "planner_tab",
            modifier = Modifier
                .weight(1f)
                .clipToBounds()
        ) { tab ->
            when (tab) {
                PlannerTab.EXAMS -> ExamsListContent(
                    uiState = uiState,
                    onSelectFilter = onSelectExamFilter,
                    onAddExam = onAddExam,
                    onEditExam = onEditExam,
                    onDeleteExam = onDeleteExam
                )

                PlannerTab.ASSIGNMENTS -> AssignmentsListContent(
                    uiState = uiState,
                    onSelectFilter = onSelectAssignmentFilter,
                    onAddAssignment = onAddAssignment,
                    onEditAssignment = onEditAssignment,
                    onToggleCompleted = onToggleAssignmentCompleted,
                    onDeleteAssignment = onDeleteAssignment
                )
            }
        }
    }

    // Exam Editor Dialog
    uiState.examEditor?.let { editor ->
        ExamEditorDialog(
            editor = editor,
            subjects = uiState.subjects,
            onDismiss = onDismissExamEditor,
            onUpdate = onUpdateExamEditor,
            onSave = onSaveExam
        )
    }

    // Assignment Editor Dialog
    uiState.assignmentEditor?.let { editor ->
        AssignmentEditorDialog(
            editor = editor,
            subjects = uiState.subjects,
            onDismiss = onDismissAssignmentEditor,
            onUpdate = onUpdateAssignmentEditor,
            onSave = onSaveAssignment
        )
    }

    // Delete Confirmation Dialog
    uiState.pendingDelete?.let { pending ->
        val title = when (pending) {
            is PendingPlannerDelete.Exam -> "Delete \"${pending.exam.title}\"?"
            is PendingPlannerDelete.Assignment -> "Delete \"${pending.assignment.title}\"?"
        }
        val body = when (pending) {
            is PendingPlannerDelete.Exam -> "This exam and its reminder will be removed."
            is PendingPlannerDelete.Assignment -> "This assignment and its reminder will be removed."
        }
        AlertDialog(
            onDismissRequest = onDismissDelete,
            containerColor = AuroraSurface,
            title = { Text(title, color = TextPrimary) },
            text = { Text(body, color = TextSecondary) },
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
private fun PlannerSegment(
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

@Composable
private fun ExamsListContent(
    uiState: PlannerUiState,
    onSelectFilter: (ExamFilter) -> Unit,
    onAddExam: () -> Unit,
    onEditExam: (ExamEntity) -> Unit,
    onDeleteExam: (ExamEntity) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Next Exam Hero Countdown
            uiState.nextExam?.let { next ->
                item(key = "next_exam_hero") {
                    NextExamHeroCard(item = next, onClick = { onEditExam(next.exam) })
                }
            }

            // Filter chips
            item(key = "exam_filters") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterPill("Upcoming (${uiState.upcomingExamCount})", uiState.examFilter == ExamFilter.UPCOMING) {
                        onSelectFilter(ExamFilter.UPCOMING)
                    }
                    FilterPill("Past (${uiState.pastExamCount})", uiState.examFilter == ExamFilter.PAST) {
                        onSelectFilter(ExamFilter.PAST)
                    }
                    FilterPill("All (${uiState.allExams.size})", uiState.examFilter == ExamFilter.ALL) {
                        onSelectFilter(ExamFilter.ALL)
                    }
                }
            }

            if (uiState.filteredExams.isEmpty()) {
                item(key = "exams_empty") {
                    EmptyPlannerCard(
                        icon = Icons.Rounded.Timer,
                        title = when (uiState.examFilter) {
                            ExamFilter.PAST -> "No past exams"
                            else -> "No exams scheduled"
                        },
                        subtitle = "Add upcoming exams to see live countdowns and get reminder alerts ahead of time.",
                        buttonLabel = "Add Exam",
                        onClick = onAddExam
                    )
                }
            } else {
                items(items = uiState.filteredExams, key = { "exam_${it.exam.id}" }) { item ->
                    ExamCard(
                        item = item,
                        onEdit = { onEditExam(item.exam) },
                        onDelete = { onDeleteExam(item.exam) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NextExamHeroCard(item: ExamItem, onClick: () -> Unit) {
    val (bigNumber, unitLabel) = PlannerMath.formatShortCountdown(item.exam.date, item.exam.timeMinute)
    val accent = when {
        item.daysRemaining <= 1L -> AuroraRose
        item.daysRemaining <= 7L -> AuroraAmber
        else -> AuroraTealAccent
    }
    val dateFormatted = remember(item.exam.date) {
        runCatching {
            LocalDate.parse(item.exam.date)
                .format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
        }.getOrDefault(item.exam.date)
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        contentPadding = PaddingValues(20.dp),
        borderHighlight = accent.copy(alpha = 0.7f),
        onClick = onClick
    ) {
        val fontScale = LocalDensity.current.fontScale
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val stack = maxWidth < 300.dp || fontScale >= 1.3f

            val badge: @Composable (Modifier) -> Unit = { mod ->
                Column(
                    modifier = mod
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(accent.copy(alpha = 0.24f), accent.copy(alpha = 0.10f))
                            )
                        )
                        .border(BorderStroke(0.9.dp, accent.copy(alpha = 0.45f)), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = bigNumber,
                        style = MaterialTheme.typography.displayMedium,
                        color = accent,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = unitLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextSecondary,
                        maxLines = 1
                    )
                }
            }

            val info: @Composable (Modifier, Alignment.Horizontal) -> Unit = { mod, align ->
                Column(
                    modifier = mod,
                    horizontalAlignment = align,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "NEXT EXAM",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                    Text(
                        text = item.exam.title,
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = if (stack) TextAlign.Center else TextAlign.Start
                    )
                    item.subjectName?.let { subj ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(item.subjectColorHex?.let { subjectColor(it) } ?: AuroraLavender)
                            )
                            Text(subj, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    Text(
                        text = buildString {
                            append("$dateFormatted · ${TimeFormat.formatMinutes(item.exam.timeMinute)}")
                            if (item.exam.room.isNotBlank()) append(" · ${item.exam.room}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        textAlign = if (stack) TextAlign.Center else TextAlign.Start
                    )
                }
            }

            if (stack) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    badge(Modifier.fillMaxWidth())
                    info(Modifier.fillMaxWidth(), Alignment.CenterHorizontally)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    badge(Modifier.widthIn(min = 92.dp))
                    info(Modifier.weight(1f), Alignment.Start)
                }
            }
        }
    }
}

@Composable
private fun ExamCard(
    item: ExamItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val color = item.subjectColorHex?.let { subjectColor(it) } ?: AuroraLavender
    val badgeColor = when {
        item.isPast -> TextMuted
        item.daysRemaining <= 1L -> AuroraRose
        item.daysRemaining <= 7L -> AuroraAmber
        else -> AuroraTealAccent
    }
    val dateFormatted = remember(item.exam.date) {
        runCatching {
            LocalDate.parse(item.exam.date)
                .format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault()))
        }.getOrDefault(item.exam.date)
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(15.dp),
        onClick = onEdit
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (item.isPast) TextMuted.copy(alpha = 0.45f) else color)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.exam.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (item.isPast) TextSecondary else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!item.subjectName.isNullOrBlank()) {
                        Text(item.subjectName, style = MaterialTheme.typography.labelSmall, color = color)
                    }
                    Text(
                        text = "$dateFormatted · ${TimeFormat.formatMinutes(item.exam.timeMinute)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeColor.copy(alpha = 0.14f))
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = item.countdownLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = badgeColor
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (item.exam.room.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = TextMuted, modifier = Modifier.size(13.dp))
                            Text(item.exam.room, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (item.exam.reminderEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                            contentDescription = null,
                            tint = if (item.exam.reminderEnabled && !item.isPast) AuroraTealAccent else TextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (item.exam.reminderEnabled) {
                                PlannerMath.reminderOptionShort(item.exam.reminderDaysBefore)
                            } else {
                                "Reminder off"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit exam", tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete exam", tint = AuroraRose.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AssignmentsListContent(
    uiState: PlannerUiState,
    onSelectFilter: (AssignmentFilter) -> Unit,
    onAddAssignment: () -> Unit,
    onEditAssignment: (AssignmentEntity) -> Unit,
    onToggleCompleted: (AssignmentEntity) -> Unit,
    onDeleteAssignment: (AssignmentEntity) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Summary Card
            item(key = "assignments_summary") {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SummaryCounter("Pending", uiState.pendingCount, AuroraTealAccent)
                        SummaryCounter("Overdue", uiState.overdueCount, if (uiState.overdueCount > 0) AuroraRose else TextMuted)
                        SummaryCounter("Done", uiState.completedCount, AuroraLavender)
                    }
                }
            }

            // Filter chips
            item(key = "assignment_filters") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterPill("Pending (${uiState.pendingCount})", uiState.assignmentFilter == AssignmentFilter.PENDING) {
                        onSelectFilter(AssignmentFilter.PENDING)
                    }
                    FilterPill("Overdue (${uiState.overdueCount})", uiState.assignmentFilter == AssignmentFilter.OVERDUE) {
                        onSelectFilter(AssignmentFilter.OVERDUE)
                    }
                    FilterPill("Done (${uiState.completedCount})", uiState.assignmentFilter == AssignmentFilter.COMPLETED) {
                        onSelectFilter(AssignmentFilter.COMPLETED)
                    }
                    FilterPill("All (${uiState.allAssignments.size})", uiState.assignmentFilter == AssignmentFilter.ALL) {
                        onSelectFilter(AssignmentFilter.ALL)
                    }
                }
            }

            if (uiState.filteredAssignments.isEmpty()) {
                item(key = "assignments_empty") {
                    EmptyPlannerCard(
                        icon = Icons.AutoMirrored.Rounded.Assignment,
                        title = when (uiState.assignmentFilter) {
                            AssignmentFilter.OVERDUE -> "No overdue assignments"
                            AssignmentFilter.COMPLETED -> "Nothing completed yet"
                            else -> "No pending assignments"
                        },
                        subtitle = "Track homework and project deadlines with automatic reminders before they're due.",
                        buttonLabel = "Add Assignment",
                        onClick = onAddAssignment
                    )
                }
            } else {
                items(items = uiState.filteredAssignments, key = { "asgn_${it.assignment.id}" }) { item ->
                    AssignmentCard(
                        item = item,
                        onToggleCompleted = { onToggleCompleted(item.assignment) },
                        onEdit = { onEditAssignment(item.assignment) },
                        onDelete = { onDeleteAssignment(item.assignment) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryCounter(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = color
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun AssignmentCard(
    item: AssignmentItem,
    onToggleCompleted: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val a = item.assignment
    val subjectTint = item.subjectColorHex?.let { subjectColor(it) } ?: AuroraLavender
    val statusColor = when {
        a.isCompleted -> AuroraTealAccent
        item.isOverdue -> AuroraRose
        item.daysRemaining <= 1L -> AuroraAmber
        else -> AuroraLavender
    }
    val dateFormatted = remember(a.dueDate) {
        runCatching {
            LocalDate.parse(a.dueDate)
                .format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
        }.getOrDefault(a.dueDate)
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(14.dp),
        borderHighlight = if (item.isOverdue) AuroraRose.copy(alpha = 0.55f) else null,
        onClick = onEdit
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Checkbox
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (a.isCompleted) AuroraTealAccent else Color.Transparent)
                    .border(
                        BorderStroke(1.5.dp, if (a.isCompleted) AuroraTealAccent else TextSecondary),
                        CircleShape
                    )
                    .clickable(onClick = onToggleCompleted),
                contentAlignment = Alignment.Center
            ) {
                if (a.isCompleted) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Mark incomplete",
                        tint = AuroraBackgroundDeep,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = a.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (a.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (a.isCompleted) TextMuted else TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!item.subjectName.isNullOrBlank()) {
                        Text(item.subjectName, style = MaterialTheme.typography.labelSmall, color = subjectTint)
                    }
                    Text(
                        text = "$dateFormatted · ${TimeFormat.formatMinutes(a.dueTimeMinute)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (a.notes.isNotBlank()) {
                    Text(
                        text = a.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusColor.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = item.countdownLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = statusColor
                        )
                    }
                    if (!a.isCompleted) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (a.reminderEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                contentDescription = null,
                                tint = if (a.reminderEnabled) AuroraTealAccent else TextMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (a.reminderEnabled) PlannerMath.reminderOptionShort(a.reminderDaysBefore) else "Off",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete assignment",
                    tint = AuroraRose.copy(alpha = 0.85f),
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) AuroraTealAccent.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f))
            .border(
                BorderStroke(0.8.dp, if (selected) AuroraTealAccent else GlassBorderSubtle),
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) AuroraTealAccent else TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun EmptyPlannerCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    buttonLabel: String,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AuroraVioletGlow.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = AuroraLavender, modifier = Modifier.size(26.dp))
            }
            Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(2.dp))
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraTealAccent,
                    contentColor = AuroraBackgroundDeep
                )
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(buttonLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ExamEditorDialog(
    editor: ExamEditorState,
    subjects: List<SubjectSummary>,
    onDismiss: () -> Unit,
    onUpdate: ((ExamEditorState) -> ExamEditorState) -> Unit,
    onSave: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val dateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault())
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AuroraTealAccent.copy(alpha = 0.7f),
        unfocusedBorderColor = GlassBorderSubtle,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = AuroraTealAccent,
        unfocusedLabelColor = TextMuted,
        cursorColor = AuroraTealAccent
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AuroraSurface,
        title = {
            Text(if (editor.isEditing) "Edit Exam" else "New Exam", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Optional subject picker
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SubjectFilterChip(
                        label = "General",
                        dotColor = AuroraLavender,
                        selected = editor.subjectId == null,
                        onClick = { onUpdate { it.copy(subjectId = null) } }
                    )
                    subjects.forEach { s ->
                        SubjectFilterChip(
                            label = s.subject.name,
                            dotColor = subjectColor(s.subject.colorHex),
                            selected = editor.subjectId == s.subject.id,
                            onClick = { onUpdate { it.copy(subjectId = s.subject.id) } }
                        )
                    }
                }

                OutlinedTextField(
                    value = editor.title,
                    onValueChange = { v -> if (v.length <= 80) onUpdate { it.copy(title = v) } },
                    label = { Text("Exam title *") },
                    placeholder = { Text("e.g. Final Exam", color = TextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PickerRowButton(
                        label = "Date",
                        value = editor.date.format(dateFormatter),
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1.2f)
                    )
                    PickerRowButton(
                        label = "Time",
                        value = TimeFormat.formatMinutes(editor.timeMinute),
                        onClick = { showTimePicker = true },
                        modifier = Modifier.weight(0.8f)
                    )
                }

                OutlinedTextField(
                    value = editor.room,
                    onValueChange = { v -> if (v.length <= 50) onUpdate { it.copy(room = v) } },
                    label = { Text("Room / Hall (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = editor.notes,
                    onValueChange = { v -> if (v.length <= 250) onUpdate { it.copy(notes = v) } },
                    label = { Text("Syllabus / notes (optional)") },
                    maxLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Reminder", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Switch(
                        checked = editor.reminderEnabled,
                        onCheckedChange = { enabled -> onUpdate { it.copy(reminderEnabled = enabled) } },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AuroraBackgroundDeep,
                            checkedTrackColor = AuroraTealAccent
                        )
                    )
                }

                if (editor.reminderEnabled) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PlannerMath.EXAM_REMINDER_OPTIONS.forEach { days ->
                            FilterPill(
                                label = PlannerMath.reminderOptionShort(days),
                                selected = editor.reminderDaysBefore == days,
                                onClick = { onUpdate { it.copy(reminderDaysBefore = days) } }
                            )
                        }
                    }
                    Text(
                        text = if (editor.reminderDaysBefore == 0) {
                            "Notifies 2 hours before the exam."
                        } else {
                            "Notifies at 9:00 AM, ${PlannerMath.reminderOptionLabel(editor.reminderDaysBefore)}."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                editor.errorMessage?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = AuroraRose)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = !editor.isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraTealAccent,
                    contentColor = AuroraBackgroundDeep
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )

    if (showDatePicker) {
        AuroraDatePickerDialog(
            initialDate = editor.date,
            disallowPastDates = !editor.isEditing,
            onDismiss = { showDatePicker = false },
            onSelect = { picked ->
                onUpdate { it.copy(date = picked) }
                showDatePicker = false
            }
        )
    }
    if (showTimePicker) {
        PlannerTimePickerDialog(
            title = "Exam Time",
            initialMinute = editor.timeMinute,
            onDismiss = { showTimePicker = false },
            onSelect = { minutes ->
                onUpdate { it.copy(timeMinute = minutes) }
                showTimePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AssignmentEditorDialog(
    editor: AssignmentEditorState,
    subjects: List<SubjectSummary>,
    onDismiss: () -> Unit,
    onUpdate: ((AssignmentEditorState) -> AssignmentEditorState) -> Unit,
    onSave: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val dateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault())
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AuroraTealAccent.copy(alpha = 0.7f),
        unfocusedBorderColor = GlassBorderSubtle,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = AuroraTealAccent,
        unfocusedLabelColor = TextMuted,
        cursorColor = AuroraTealAccent
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AuroraSurface,
        title = {
            Text(
                if (editor.isEditing) "Edit Assignment" else "New Assignment",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SubjectFilterChip(
                        label = "General",
                        dotColor = AuroraLavender,
                        selected = editor.subjectId == null,
                        onClick = { onUpdate { it.copy(subjectId = null) } }
                    )
                    subjects.forEach { s ->
                        SubjectFilterChip(
                            label = s.subject.name,
                            dotColor = subjectColor(s.subject.colorHex),
                            selected = editor.subjectId == s.subject.id,
                            onClick = { onUpdate { it.copy(subjectId = s.subject.id) } }
                        )
                    }
                }

                OutlinedTextField(
                    value = editor.title,
                    onValueChange = { v -> if (v.length <= 80) onUpdate { it.copy(title = v) } },
                    label = { Text("Assignment title *") },
                    placeholder = { Text("e.g. Lab Report 3", color = TextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PickerRowButton(
                        label = "Due date",
                        value = editor.dueDate.format(dateFormatter),
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1.2f)
                    )
                    PickerRowButton(
                        label = "Due time",
                        value = TimeFormat.formatMinutes(editor.dueTimeMinute),
                        onClick = { showTimePicker = true },
                        modifier = Modifier.weight(0.8f)
                    )
                }

                OutlinedTextField(
                    value = editor.notes,
                    onValueChange = { v -> if (v.length <= 250) onUpdate { it.copy(notes = v) } },
                    label = { Text("Details (optional)") },
                    maxLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Reminder", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Switch(
                        checked = editor.reminderEnabled,
                        onCheckedChange = { enabled -> onUpdate { it.copy(reminderEnabled = enabled) } },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AuroraBackgroundDeep,
                            checkedTrackColor = AuroraTealAccent
                        )
                    )
                }

                if (editor.reminderEnabled) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PlannerMath.ASSIGNMENT_REMINDER_OPTIONS.forEach { days ->
                            FilterPill(
                                label = PlannerMath.reminderOptionShort(days),
                                selected = editor.reminderDaysBefore == days,
                                onClick = { onUpdate { it.copy(reminderDaysBefore = days) } }
                            )
                        }
                    }
                    Text(
                        text = if (editor.reminderDaysBefore == 0) {
                            "Notifies 2 hours before the deadline."
                        } else {
                            "Notifies at 9:00 AM, ${PlannerMath.reminderOptionLabel(editor.reminderDaysBefore)}."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                editor.errorMessage?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = AuroraRose)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = !editor.isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraTealAccent,
                    contentColor = AuroraBackgroundDeep
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )

    if (showDatePicker) {
        AuroraDatePickerDialog(
            initialDate = editor.dueDate,
            disallowPastDates = !editor.isEditing,
            onDismiss = { showDatePicker = false },
            onSelect = { picked ->
                onUpdate { it.copy(dueDate = picked) }
                showDatePicker = false
            }
        )
    }
    if (showTimePicker) {
        PlannerTimePickerDialog(
            title = "Due Time",
            initialMinute = editor.dueTimeMinute,
            onDismiss = { showTimePicker = false },
            onSelect = { minutes ->
                onUpdate { it.copy(dueTimeMinute = minutes) }
                showTimePicker = false
            }
        )
    }
}

@Composable
private fun PickerRowButton(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(BorderStroke(0.8.dp, GlassBorderSubtle), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = AuroraTealAccent, modifier = Modifier.size(13.dp))
            Text(value, style = MaterialTheme.typography.labelMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlannerTimePickerDialog(
    title: String,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = (initialMinute / 60).coerceIn(0, 23),
        initialMinute = (initialMinute % 60).coerceIn(0, 59),
        is24Hour = false
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AuroraSurface,
        title = { Text(title, color = TextPrimary) },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(
                    state = state,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = AuroraSurfaceElevated,
                        selectorColor = AuroraTealAccent,
                        clockDialSelectedContentColor = AuroraBackgroundDeep,
                        clockDialUnselectedContentColor = TextPrimary,
                        timeSelectorSelectedContainerColor = AuroraTealAccent.copy(alpha = 0.22f),
                        timeSelectorSelectedContentColor = AuroraTealAccent,
                        timeSelectorUnselectedContainerColor = AuroraSurfaceElevated,
                        timeSelectorUnselectedContentColor = TextPrimary,
                        periodSelectorSelectedContainerColor = AuroraLavender.copy(alpha = 0.28f),
                        periodSelectorSelectedContentColor = TextPrimary,
                        periodSelectorUnselectedContentColor = TextSecondary
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSelect(state.hour * 60 + state.minute) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraTealAccent,
                    contentColor = AuroraBackgroundDeep
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Set", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
