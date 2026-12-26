package com.example.presently.ui.screens.settings

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.presently.data.local.entity.HolidayEntity
import com.example.presently.data.model.TimeFormat
import com.example.presently.notifications.ReliabilityHelper
import com.example.presently.ui.components.AuroraDatePickerDialog
import com.example.presently.ui.components.GlassCard
import com.example.presently.ui.theme.AuroraAmber
import com.example.presently.ui.theme.AuroraBackgroundDeep
import com.example.presently.ui.theme.AuroraLavender
import com.example.presently.ui.theme.AuroraRose
import com.example.presently.ui.theme.AuroraSurface
import com.example.presently.ui.theme.AuroraSurfaceElevated
import com.example.presently.ui.theme.AuroraTealAccent
import com.example.presently.ui.theme.GlassBorderSubtle
import com.example.presently.ui.theme.TextMuted
import com.example.presently.ui.theme.TextPrimary
import com.example.presently.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onRefreshReliability: () -> Unit,
    onSetMorningEnabled: (Boolean) -> Unit,
    onSetMorningTime: (Int) -> Unit,
    onSetClassNotificationsEnabled: (Boolean) -> Unit,
    onAddHoliday: (LocalDate, String) -> Unit,
    onRemoveHoliday: (String) -> Unit,
    onExportPdf: (Uri) -> Unit,
    onSharePdf: () -> Unit,
    onExportBackup: (Uri) -> Unit,
    onPreviewRestore: (Uri) -> Unit,
    onDismissRestore: () -> Unit,
    onConfirmRestore: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var showMorningTimePicker by remember { mutableStateOf(false) }
    var showAddHolidayDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedHolidayDate by remember { mutableStateOf(LocalDate.now()) }
    var holidayTitleText by remember { mutableStateOf("") }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onRefreshReliability()
    }

    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) onExportPdf(uri)
    }

    val createBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportBackup(uri)
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onPreviewRestore(uri)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        onRefreshReliability()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(top = 10.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Reports, backup, alerts & app info",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 10.dp, bottom = 36.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Reports & Backup Card (placed first for easy discovery)
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp),
                    borderHighlight = AuroraTealAccent.copy(alpha = 0.4f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AuroraTealAccent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureAsPdf,
                                    contentDescription = null,
                                    tint = AuroraTealAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text("Export PDF Report & Backup", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Subject-wise totals & percentages, plus full JSON backup",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    createPdfLauncher.launch("Presently_Report_${LocalDate.now()}.pdf")
                                },
                                enabled = !uiState.isBusy,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AuroraTealAccent,
                                    contentColor = AuroraBackgroundDeep
                                )
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save PDF", style = MaterialTheme.typography.labelLarge, color = AuroraBackgroundDeep, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = onSharePdf,
                                enabled = !uiState.isBusy,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AuroraTealAccent.copy(alpha = 0.55f))
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, tint = AuroraTealAccent, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share PDF", style = MaterialTheme.typography.labelLarge, color = AuroraTealAccent, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    createBackupLauncher.launch("presently_backup_${LocalDate.now()}.json")
                                },
                                enabled = !uiState.isBusy,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AuroraLavender.copy(alpha = 0.55f))
                            ) {
                                Icon(Icons.Rounded.Upload, contentDescription = null, tint = AuroraLavender, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Back up", style = MaterialTheme.typography.labelLarge, color = AuroraLavender, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = {
                                    openBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                enabled = !uiState.isBusy,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AuroraAmber.copy(alpha = 0.55f))
                            ) {
                                Icon(Icons.Rounded.Restore, contentDescription = null, tint = AuroraAmber, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Restore", style = MaterialTheme.typography.labelLarge, color = AuroraAmber, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        Text(
                            text = "Restore asks for confirmation before overwriting and rejects invalid files without losing your existing data.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )

                        uiState.dataStatusMessage?.let { msg ->
                            val msgColor = if (uiState.dataStatusIsError) AuroraRose else AuroraTealAccent
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(msgColor.copy(alpha = 0.12f))
                                    .border(0.75.dp, msgColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Text(msg, style = MaterialTheme.typography.bodySmall, color = msgColor)
                            }
                        }
                    }
                }

                // Reliability & Permissions Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp),
                    borderHighlight = if (uiState.reliability.allOptimal) AuroraTealAccent.copy(alpha = 0.55f) else AuroraAmber.copy(alpha = 0.65f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Reliability & Permissions", style = MaterialTheme.typography.titleMedium)
                            val optimal = uiState.reliability.allOptimal
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background((if (optimal) AuroraTealAccent else AuroraAmber).copy(alpha = 0.16f))
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (optimal) "All set" else "Action needed",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (optimal) AuroraTealAccent else AuroraAmber,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        PermissionRow(
                            icon = Icons.Rounded.NotificationsActive,
                            title = "Notifications",
                            subtitle = if (uiState.reliability.notificationsGranted) {
                                "Allowed — reminders can appear on time."
                            } else {
                                "Required to show class buttons and morning digests."
                            },
                            granted = uiState.reliability.notificationsGranted,
                            actionLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) "Allow" else "Settings",
                            onAction = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    ReliabilityHelper.openAppNotificationSettings(context)
                                }
                            }
                        )

                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                        PermissionRow(
                            icon = Icons.Rounded.Alarm,
                            title = "Exact Alarms",
                            subtitle = if (uiState.reliability.exactAlarmsGranted) {
                                "Enabled — class alerts fire right on the minute."
                            } else {
                                "Allow Alarms & reminders so Android doesn't delay classes."
                            },
                            granted = uiState.reliability.exactAlarmsGranted,
                            actionLabel = "Enable",
                            onAction = { ReliabilityHelper.openExactAlarmSettings(context) }
                        )

                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                        PermissionRow(
                            icon = Icons.Rounded.BatteryChargingFull,
                            title = "Battery Optimisation",
                            subtitle = if (uiState.reliability.batteryOptimizationIgnored) {
                                "Unrestricted — alarms stay reliable in Doze mode."
                            } else {
                                "Disable battery optimisation so your phone won't suppress class alerts."
                            },
                            granted = uiState.reliability.batteryOptimizationIgnored,
                            actionLabel = "Disable",
                            onAction = { ReliabilityHelper.openBatteryOptimizationSettings(context) }
                        )

                        if (!uiState.reliability.batteryOptimizationIgnored) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "Tip: On Samsung, Xiaomi, OnePlus, Oppo, or Vivo phones, also check App Info → Battery → Unrestricted so alarms fire reliably even when the screen is off.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Text(
                            text = "Alarms automatically reschedule after device reboot, app updates, and date/time or timezone changes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }

                // Class Reminders Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text("Class-Time Reminders", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Shows Attended, Not attended & Cancelled buttons that save without opening the app. Skipped on holidays.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Switch(
                                checked = uiState.settings.classNotificationEnabled,
                                onCheckedChange = onSetClassNotificationsEnabled,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = AuroraBackgroundDeep,
                                    checkedTrackColor = AuroraTealAccent
                                )
                            )
                        }
                    }
                }

                // Morning Schedule Digest Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).padding(end = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AuroraLavender.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WbSunny,
                                        contentDescription = null,
                                        tint = AuroraLavender,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text("Morning Digest", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Lists today's classes. Skipped on holidays & free days.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.settings.morningNotificationEnabled,
                                onCheckedChange = onSetMorningEnabled,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = AuroraBackgroundDeep,
                                    checkedTrackColor = AuroraTealAccent
                                )
                            )
                        }

                        if (uiState.settings.morningNotificationEnabled) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .border(BorderStroke(0.8.dp, GlassBorderSubtle), RoundedCornerShape(14.dp))
                                    .clickable { showMorningTimePicker = true }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = AuroraTealAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text("Digest time", style = MaterialTheme.typography.bodyLarge)
                                }
                                Text(
                                    text = TimeFormat.formatMinutes(uiState.settings.morningNotificationMinute),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AuroraTealAccent
                                )
                            }
                        }
                    }
                }

                // Holidays Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AuroraAmber.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BeachAccess,
                                        contentDescription = null,
                                        tint = AuroraAmber,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text("Holidays", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Excluded from attendance & notifications",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val todayHoliday = uiState.todayHoliday
                            OutlinedButton(
                                onClick = {
                                    if (todayHoliday != null) {
                                        onRemoveHoliday(todayHoliday.date)
                                    } else {
                                        onAddHoliday(LocalDate.now(), "Holiday")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (todayHoliday != null) AuroraRose.copy(alpha = 0.5f) else AuroraAmber.copy(alpha = 0.55f)
                                )
                            ) {
                                Text(
                                    text = if (todayHoliday != null) "Unmark Today" else "Mark Today",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (todayHoliday != null) AuroraRose else AuroraAmber,
                                    maxLines = 1
                                )
                            }

                            Button(
                                onClick = {
                                    selectedHolidayDate = LocalDate.now()
                                    holidayTitleText = ""
                                    showAddHolidayDialog = true
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AuroraTealAccent,
                                    contentColor = AuroraBackgroundDeep
                                )
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Date", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        if (uiState.holidays.isEmpty()) {
                            Text(
                                text = "No holidays added yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        } else {
                            uiState.holidays.forEach { holiday ->
                                HolidayRow(
                                    holiday = holiday,
                                    onDelete = { onRemoveHoliday(holiday.date) }
                                )
                            }
                        }
                    }
                }

                // About Presently entry card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp),
                    onClick = onOpenAbout
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AuroraLavender.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = AuroraLavender,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("About Presently", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Version, developer, contact, privacy & licences",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = TextMuted
                        )
                    }
                }
            }
        }
    }

    // Confirm Restore Overwrite Dialog
    uiState.pendingRestore?.let { payload ->
        AlertDialog(
            onDismissRequest = onDismissRestore,
            containerColor = AuroraSurface,
            title = {
                Text("Restore Backup?", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Restoring this backup will overwrite all current subjects, timetables, attendance records, holidays, marks, exams, and assignments.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        "Backup contains: ${payload.summaryText()}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AuroraTealAccent
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmRestore,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AuroraAmber,
                        contentColor = AuroraBackgroundDeep
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Overwrite & Restore", style = MaterialTheme.typography.labelLarge, color = AuroraBackgroundDeep)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissRestore) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Morning Time Picker Dialog
    if (showMorningTimePicker) {
        val initial = uiState.settings.morningNotificationMinute
        val pickerState = rememberTimePickerState(
            initialHour = (initial / 60).coerceIn(0, 23),
            initialMinute = (initial % 60).coerceIn(0, 59),
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showMorningTimePicker = false },
            containerColor = AuroraSurface,
            title = { Text("Morning Digest Time", color = TextPrimary) },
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
                        onSetMorningTime(pickerState.hour * 60 + pickerState.minute)
                        showMorningTimePicker = false
                    },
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
                TextButton(onClick = { showMorningTimePicker = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Add Holiday Dialog
    if (showAddHolidayDialog) {
        val formatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault())
        AlertDialog(
            onDismissRequest = { showAddHolidayDialog = false },
            containerColor = AuroraSurface,
            title = { Text("Add Holiday", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(BorderStroke(0.8.dp, GlassBorderSubtle), RoundedCornerShape(14.dp))
                            .clickable { showDatePicker = true }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(selectedHolidayDate.format(formatter), color = TextPrimary)
                        Text("Change", color = AuroraTealAccent, style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedTextField(
                        value = holidayTitleText,
                        onValueChange = { if (it.length <= 60) holidayTitleText = it },
                        label = { Text("Holiday name (optional)") },
                        placeholder = { Text("e.g. College Fest", color = TextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AuroraTealAccent.copy(alpha = 0.7f),
                            unfocusedBorderColor = GlassBorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = AuroraTealAccent,
                            unfocusedLabelColor = TextMuted,
                            cursorColor = AuroraTealAccent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddHoliday(selectedHolidayDate, holidayTitleText)
                        showAddHolidayDialog = false
                    },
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
                TextButton(onClick = { showAddHolidayDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Material 3 Date Picker Dialog
    if (showDatePicker) {
        AuroraDatePickerDialog(
            initialDate = selectedHolidayDate,
            disallowPastDates = false,
            onDismiss = { showDatePicker = false },
            onSelect = { picked ->
                selectedHolidayDate = picked
                showDatePicker = false
            }
        )
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background((if (granted) AuroraTealAccent else AuroraAmber).copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = if (granted) AuroraTealAccent else AuroraAmber,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        if (!granted) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(AuroraAmber.copy(alpha = 0.18f))
                    .border(0.8.dp, AuroraAmber.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = AuroraAmber
                )
            }
        }
    }
}

@Composable
private fun HolidayRow(
    holiday: HolidayEntity,
    onDelete: () -> Unit
) {
    val displayDate = remember(holiday.date) {
        runCatching {
            LocalDate.parse(holiday.date)
                .format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault()))
        }.getOrDefault(holiday.date)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(BorderStroke(0.7.dp, AuroraAmber.copy(alpha = 0.3f)), RoundedCornerShape(14.dp))
            .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(holiday.title, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            Text(displayDate, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Remove holiday",
                tint = AuroraRose.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
