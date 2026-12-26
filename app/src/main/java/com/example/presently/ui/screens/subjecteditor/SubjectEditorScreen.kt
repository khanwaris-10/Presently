package com.example.presently.ui.screens.subjecteditor

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.presently.data.model.ScheduleDraft
import com.example.presently.data.model.TimeFormat
import com.example.presently.ui.components.GlassCard
import com.example.presently.ui.theme.AuroraBackgroundDeep
import com.example.presently.ui.theme.AuroraLavender
import com.example.presently.ui.theme.AuroraRose
import com.example.presently.ui.theme.AuroraSurface
import com.example.presently.ui.theme.AuroraSurfaceElevated
import com.example.presently.ui.theme.AuroraTealAccent
import com.example.presently.ui.theme.GlassBorderSubtle
import com.example.presently.ui.theme.SubjectPalette
import com.example.presently.ui.theme.TextMuted
import com.example.presently.ui.theme.TextPrimary
import com.example.presently.ui.theme.TextSecondary
import com.example.presently.ui.theme.subjectColor

private enum class ActiveTimePicker { START, END }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SubjectEditorScreen(
    uiState: SubjectEditorUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onCodeChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onColorSelect: (Long) -> Unit,
    onToggleCustomTarget: (Boolean) -> Unit,
    onTargetPercentChange: (String) -> Unit,
    onToggleDraftDay: (Int) -> Unit,
    onDraftStartTimeChange: (Int) -> Unit,
    onDraftEndTimeChange: (Int) -> Unit,
    onDraftRoomChange: (String) -> Unit,
    onAddSlots: () -> Unit,
    onRemoveSlot: (Long) -> Unit,
    onSave: () -> Unit,
    onRequestDelete: () -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(uiState.savedSuccessfully, uiState.deletedSuccessfully) {
        if (uiState.savedSuccessfully || uiState.deletedSuccessfully) {
            onBack()
        }
    }

    var activePicker by remember { mutableStateOf<ActiveTimePicker?>(null) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AuroraTealAccent.copy(alpha = 0.7f),
        unfocusedBorderColor = GlassBorderSubtle,
        focusedContainerColor = Color.White.copy(alpha = 0.05f),
        unfocusedContainerColor = Color.White.copy(alpha = 0.03f),
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = AuroraTealAccent,
        unfocusedLabelColor = TextMuted,
        cursorColor = AuroraTealAccent
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .padding(top = 10.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }

                Text(
                    text = if (uiState.isEditing) "Edit Subject" else "New Subject",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )

                Button(
                    onClick = onSave,
                    enabled = !uiState.isSaving && !uiState.isLoading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AuroraTealAccent,
                        contentColor = AuroraBackgroundDeep
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = AuroraBackgroundDeep,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Save", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AuroraTealAccent)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 8.dp, bottom = 36.dp)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Validation error banner
                    uiState.errorMessage?.let { error ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            tintColor = AuroraRose.copy(alpha = 0.14f),
                            fallbackColor = Color(0xD9381826),
                            borderHighlight = AuroraRose
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = AuroraRose,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = error,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    // Subject Details Card
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("Subject Details", style = MaterialTheme.typography.titleMedium)

                            OutlinedTextField(
                                value = uiState.name,
                                onValueChange = onNameChange,
                                label = { Text("Subject name *") },
                                placeholder = { Text("e.g. Data Structures", color = TextMuted) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = uiState.code,
                                onValueChange = onCodeChange,
                                label = { Text("Course code (optional)") },
                                placeholder = { Text("e.g. CS201", color = TextMuted) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = uiState.notes,
                                onValueChange = onNotesChange,
                                label = { Text("Instructor or notes (optional)") },
                                placeholder = { Text("e.g. Prof. Rao · Lab Wing", color = TextMuted) },
                                maxLines = 2,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Color Picker
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Accent color",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SubjectPalette.forEach { hex ->
                                        val swatch = subjectColor(hex)
                                        val selected = uiState.colorHex == hex
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(swatch)
                                                .border(
                                                    width = if (selected) 2.5.dp else 1.dp,
                                                    color = if (selected) TextPrimary else Color.Transparent,
                                                    shape = CircleShape
                                                )
                                                .clickable { onColorSelect(hex) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Selected color",
                                                    tint = AuroraBackgroundDeep,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Optional custom attendance target
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Custom target %",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "Override the default 75% target for this subject",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Switch(
                                    checked = uiState.useCustomTarget,
                                    onCheckedChange = onToggleCustomTarget,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = AuroraBackgroundDeep,
                                        checkedTrackColor = AuroraTealAccent
                                    )
                                )
                            }

                            if (uiState.useCustomTarget) {
                                OutlinedTextField(
                                    value = uiState.targetPercentText,
                                    onValueChange = onTargetPercentChange,
                                    label = { Text("Target percentage (1–100)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Weekly Class Schedule Builder Card
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)),
                        shape = RoundedCornerShape(24.dp),
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Column {
                                Text("Weekly Class Times", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Pick one or more days to add the same slot quickly.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            // Multi-day selector chips (Mon–Sun)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                (1..7).forEach { day ->
                                    val selected = day in uiState.draftDays
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (selected) AuroraLavender.copy(alpha = 0.28f)
                                                else Color.White.copy(alpha = 0.05f)
                                            )
                                            .border(
                                                BorderStroke(
                                                    width = 0.9.dp,
                                                    color = if (selected) AuroraLavender else GlassBorderSubtle
                                                ),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { onToggleDraftDay(day) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = TimeFormat.daySingleLetter(day),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) TextPrimary else TextMuted
                                        )
                                    }
                                }
                            }

                            // Start & End Time buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TimePickerButton(
                                    label = "Start time",
                                    timeText = TimeFormat.formatMinutes(uiState.draftStartMinute),
                                    onClick = { activePicker = ActiveTimePicker.START },
                                    modifier = Modifier.weight(1f)
                                )
                                TimePickerButton(
                                    label = "End time",
                                    timeText = TimeFormat.formatMinutes(uiState.draftEndMinute),
                                    onClick = { activePicker = ActiveTimePicker.END },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            OutlinedTextField(
                                value = uiState.draftRoom,
                                onValueChange = onDraftRoomChange,
                                label = { Text("Room / Hall (optional)") },
                                placeholder = { Text("e.g. Room 204", color = TextMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            uiState.slotError?.let { slotErr ->
                                Text(
                                    text = slotErr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AuroraRose
                                )
                            }

                            OutlinedButton(
                                onClick = onAddSlots,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AuroraTealAccent.copy(alpha = 0.55f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = AuroraTealAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (uiState.draftDays.size > 1) {
                                        "Add to ${uiState.draftDays.size} days"
                                    } else {
                                        "Add Class Slot"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AuroraTealAccent
                                )
                            }

                            // Added slots list
                            if (uiState.schedules.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Scheduled (${uiState.schedules.size})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                    uiState.schedules.forEach { slot ->
                                        DraftSlotRow(
                                            slot = slot,
                                            accent = subjectColor(uiState.colorHex),
                                            onRemove = { onRemoveSlot(slot.localKey) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Delete Subject button when editing
                    if (uiState.isEditing) {
                        OutlinedButton(
                            onClick = onRequestDelete,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, AuroraRose.copy(alpha = 0.45f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = AuroraRose,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Delete Subject",
                                style = MaterialTheme.typography.labelLarge,
                                color = AuroraRose
                            )
                        }
                    }
                }
            }
        }
    }

    // Material 3 Time Picker Dialog
    activePicker?.let { which ->
        val initialMinutes = if (which == ActiveTimePicker.START) {
            uiState.draftStartMinute
        } else {
            uiState.draftEndMinute.coerceAtMost(23 * 60 + 59)
        }
        val pickerState = rememberTimePickerState(
            initialHour = (initialMinutes / 60).coerceIn(0, 23),
            initialMinute = (initialMinutes % 60).coerceIn(0, 59),
            is24Hour = false
        )

        AlertDialog(
            onDismissRequest = { activePicker = null },
            containerColor = AuroraSurface,
            title = {
                Text(
                    text = if (which == ActiveTimePicker.START) "Start Time" else "End Time",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(
                        state = pickerState,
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
                    onClick = {
                        val totalMinutes = pickerState.hour * 60 + pickerState.minute
                        if (which == ActiveTimePicker.START) {
                            onDraftStartTimeChange(totalMinutes)
                        } else {
                            onDraftEndTimeChange(totalMinutes)
                        }
                        activePicker = null
                    },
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
                TextButton(onClick = { activePicker = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Delete Confirmation Dialog
    if (uiState.showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = onDismissDelete,
            containerColor = AuroraSurface,
            title = { Text("Delete Subject?", color = TextPrimary) },
            text = {
                Text(
                    "All schedules and attendance records for \"${uiState.name}\" will be removed.",
                    color = TextSecondary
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
private fun TimePickerButton(
    label: String,
    timeText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(BorderStroke(0.8.dp, GlassBorderSubtle), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = AuroraTealAccent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = timeText,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun DraftSlotRow(
    slot: ScheduleDraft,
    accent: Color,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(BorderStroke(0.7.dp, accent.copy(alpha = 0.35f)), RoundedCornerShape(14.dp))
            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(accent)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${TimeFormat.dayFullLabel(slot.dayOfWeek)} · ${TimeFormat.formatRange(slot.startMinute, slot.endMinute)}",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
            if (slot.room.isNotBlank()) {
                Text(
                    text = slot.room,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
        IconButton(onClick = onRemove, modifier = Modifier.size(34.dp)) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Remove class slot",
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
