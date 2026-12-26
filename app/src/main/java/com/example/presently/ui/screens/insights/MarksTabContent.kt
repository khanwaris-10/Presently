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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.presently.data.local.entity.TestMarkEntity
import com.example.presently.data.model.AttendanceMath
import com.example.presently.data.model.MarksMath
import com.example.presently.data.model.SubjectMarksSummary
import com.example.presently.data.model.SubjectSummary
import com.example.presently.ui.components.AuroraDatePickerDialog
import com.example.presently.ui.components.GlassCard
import com.example.presently.ui.theme.AuroraAmber
import com.example.presently.ui.theme.AuroraBackgroundDeep
import com.example.presently.ui.theme.AuroraRose
import com.example.presently.ui.theme.AuroraSurface
import com.example.presently.ui.theme.AuroraTealAccent
import com.example.presently.ui.theme.GlassBorderSubtle
import com.example.presently.ui.theme.TextMuted
import com.example.presently.ui.theme.TextPrimary
import com.example.presently.ui.theme.TextSecondary
import com.example.presently.ui.theme.subjectColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MarksTabContent(
    uiState: InsightsUiState,
    onSelectSubjectFilter: (Long?) -> Unit,
    onAddMark: (Long?) -> Unit,
    onEditMark: (TestMarkEntity) -> Unit,
    onDismissEditor: () -> Unit,
    onUpdateEditor: ((MarkEditorState) -> MarkEditorState) -> Unit,
    onSaveMark: () -> Unit,
    onRequestDeleteMark: (TestMarkEntity) -> Unit,
    onDismissDeleteMark: () -> Unit,
    onConfirmDeleteMark: () -> Unit
) {
    val visibleSummaries = uiState.marksSubjectFilterId?.let { id ->
        uiState.subjectMarksSummaries.filter { it.subjectId == id }
    } ?: uiState.subjectMarksSummaries

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Overall Marks Summary Card
            item(key = "marks_summary") {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp),
                    borderHighlight = if (uiState.overallMarksCount > 0) AuroraTealAccent.copy(alpha = 0.55f) else null
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (uiState.marksSubjectFilterId == null) "Overall Score" else "Subject Score",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Text(
                                text = AttendanceMath.formatPercent(uiState.overallMarksPercent),
                                style = MaterialTheme.typography.displayMedium,
                                color = AuroraTealAccent
                            )
                            Text(
                                text = if (uiState.overallMarksCount == 0) {
                                    "No tests recorded yet"
                                } else {
                                    "${MarksMath.formatScorePair(uiState.overallMarksObtained, uiState.overallMarksMax)} · ${uiState.overallMarksCount} ${if (uiState.overallMarksCount == 1) "test" else "tests"}"
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (uiState.subjects.isNotEmpty()) {
                            Button(
                                onClick = { onAddMark(uiState.marksSubjectFilterId) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AuroraTealAccent,
                                    contentColor = AuroraBackgroundDeep
                                )
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Mark", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                            }
                        }
                    }
                }
            }

            if (uiState.subjects.isEmpty()) {
                item(key = "no_subjects") {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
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
                                    .background(AuroraTealAccent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Assessment,
                                    contentDescription = null,
                                    tint = AuroraTealAccent,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Text(
                                text = "No subjects yet",
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Add your subjects in the Subjects tab first, then record test scores and percentages here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                // Subject filter strip
                item(key = "marks_filter") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SubjectFilterChip(
                            label = "All",
                            dotColor = AuroraTealAccent,
                            selected = uiState.marksSubjectFilterId == null,
                            onClick = { onSelectSubjectFilter(null) }
                        )
                        uiState.subjects.forEach { summary ->
                            SubjectFilterChip(
                                label = summary.subject.name,
                                dotColor = subjectColor(summary.subject.colorHex),
                                selected = uiState.marksSubjectFilterId == summary.subject.id,
                                onClick = { onSelectSubjectFilter(summary.subject.id) }
                            )
                        }
                    }
                }

                items(items = visibleSummaries, key = { "marks_${it.subjectId}" }) { summary ->
                    SubjectMarksCard(
                        summary = summary,
                        onAddForSubject = { onAddMark(summary.subjectId) },
                        onEditMark = onEditMark,
                        onDeleteMark = onRequestDeleteMark
                    )
                }
            }
        }
    }

    // Add / Edit Test Mark Dialog
    uiState.markEditor?.let { editor ->
        MarkEditorDialog(
            editor = editor,
            subjects = uiState.subjects,
            onDismiss = onDismissEditor,
            onUpdate = onUpdateEditor,
            onSave = onSaveMark
        )
    }

    // Delete Confirmation
    uiState.pendingDeleteMark?.let { mark ->
        AlertDialog(
            onDismissRequest = onDismissDeleteMark,
            containerColor = AuroraSurface,
            title = { Text("Delete \"${mark.title}\"?", color = TextPrimary) },
            text = {
                Text(
                    "Score ${MarksMath.formatScorePair(mark.obtainedMarks, mark.maxMarks)} will be removed.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmDeleteMark,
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
                TextButton(onClick = onDismissDeleteMark) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SubjectMarksCard(
    summary: SubjectMarksSummary,
    onAddForSubject: () -> Unit,
    onEditMark: (TestMarkEntity) -> Unit,
    onDeleteMark: (TestMarkEntity) -> Unit
) {
    val accent = subjectColor(summary.colorHex)
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(16.dp)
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
                        .height(34.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(accent)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.subjectName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (summary.marks.isEmpty()) {
                            "No marks yet"
                        } else {
                            "Total ${MarksMath.formatScorePair(summary.totalObtained, summary.totalMax)}"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                summary.overallPercentage?.let { pct ->
                    Text(
                        text = AttendanceMath.formatPercent(pct),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (pct < 40f) AuroraAmber else accent
                    )
                }
                IconButton(onClick = onAddForSubject, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add test mark", tint = AuroraTealAccent)
                }
            }

            if (summary.marks.isNotEmpty()) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                summary.marks.forEach { mark ->
                    val pct = MarksMath.percentage(mark.obtainedMarks, mark.maxMarks)
                    val displayDate = remember(mark.date) {
                        runCatching {
                            LocalDate.parse(mark.date)
                                .format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault()))
                        }.getOrDefault(mark.date)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onEditMark(mark) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mark.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (mark.notes.isNotBlank()) "$displayDate · ${mark.notes}" else displayDate,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = MarksMath.formatScorePair(mark.obtainedMarks, mark.maxMarks),
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = AttendanceMath.formatPercent(pct),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (pct < 40f) AuroraAmber else AuroraTealAccent
                            )
                        }
                        IconButton(onClick = { onEditMark(mark) }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit mark", tint = TextMuted, modifier = Modifier.size(16.dp))
                        }
                        IconButton(onClick = { onDeleteMark(mark) }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete mark", tint = AuroraRose.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MarkEditorDialog(
    editor: MarkEditorState,
    subjects: List<SubjectSummary>,
    onDismiss: () -> Unit,
    onUpdate: ((MarkEditorState) -> MarkEditorState) -> Unit,
    onSave: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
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
                text = if (editor.isEditing) "Edit Test Mark" else "Add Test Mark",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Subject selector chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subjects.forEach { summary ->
                        SubjectFilterChip(
                            label = summary.subject.name,
                            dotColor = subjectColor(summary.subject.colorHex),
                            selected = editor.subjectId == summary.subject.id,
                            onClick = { onUpdate { it.copy(subjectId = summary.subject.id) } }
                        )
                    }
                }

                OutlinedTextField(
                    value = editor.title,
                    onValueChange = { value -> if (value.length <= 60) onUpdate { it.copy(title = value) } },
                    label = { Text("Test name *") },
                    placeholder = { Text("e.g. Midterm 1", color = TextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = editor.obtainedText,
                        onValueChange = { v -> onUpdate { it.copy(obtainedText = v) } },
                        label = { Text("Obtained *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = editor.maxText,
                        onValueChange = { v -> onUpdate { it.copy(maxText = v) } },
                        label = { Text("Maximum *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }

                editor.livePreviewPercent?.let { pct ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Percentage", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = AttendanceMath.formatPercent(pct),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (pct < 40f) AuroraAmber else AuroraTealAccent
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(BorderStroke(0.8.dp, GlassBorderSubtle), RoundedCornerShape(14.dp))
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(editor.date.format(dateFormatter), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text("Date", style = MaterialTheme.typography.labelMedium, color = AuroraTealAccent)
                }

                OutlinedTextField(
                    value = editor.notes,
                    onValueChange = { value -> if (value.length <= 200) onUpdate { it.copy(notes = value) } },
                    label = { Text("Notes (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                editor.errorMessage?.let { err ->
                    Text(text = err, style = MaterialTheme.typography.bodySmall, color = AuroraRose)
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
            disallowPastDates = false,
            onDismiss = { showDatePicker = false },
            onSelect = { picked ->
                onUpdate { it.copy(date = picked) }
                showDatePicker = false
            }
        )
    }
}
