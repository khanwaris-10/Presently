package com.example.presently.ui.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.presently.data.local.entity.AppSettingsEntity
import com.example.presently.data.local.entity.HolidayEntity
import com.example.presently.data.repository.PresentlyRepository
import com.example.presently.export.BackupManager
import com.example.presently.export.BackupParseResult
import com.example.presently.export.BackupPayload
import com.example.presently.export.BackupSerializer
import com.example.presently.export.PdfReportGenerator
import com.example.presently.notifications.ReliabilityHelper
import com.example.presently.notifications.ReliabilityStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.net.Uri
import android.content.Intent
import androidx.core.content.FileProvider
import java.time.LocalDate

data class SettingsUiState(
    val settings: AppSettingsEntity = AppSettingsEntity(),
    val holidays: List<HolidayEntity> = emptyList(),
    val reliability: ReliabilityStatus = ReliabilityStatus(
        notificationsGranted = true,
        exactAlarmsGranted = true,
        batteryOptimizationIgnored = true,
        needsNotificationPermissionPrompt = false,
        needsExactAlarmSetting = false
    ),
    val todayHoliday: HolidayEntity? = null,
    val dataStatusMessage: String? = null,
    val dataStatusIsError: Boolean = false,
    val isBusy: Boolean = false,
    val pendingRestore: BackupPayload? = null
)

class SettingsViewModel(
    private val repository: PresentlyRepository,
    private val backupManager: BackupManager,
    appContext: Context
) : ViewModel() {

    private val context = appContext.applicationContext
    private val reliabilityFlow = MutableStateFlow(ReliabilityHelper.checkStatus(context))
    private val dataMessageFlow = MutableStateFlow<Pair<String?, Boolean>>(null to false)
    private val isBusyFlow = MutableStateFlow(false)
    private val pendingRestoreFlow = MutableStateFlow<BackupPayload?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.settings,
        repository.allHolidays,
        reliabilityFlow,
        dataMessageFlow,
        isBusyFlow,
        pendingRestoreFlow
    ) { values ->
        val settings = values[0] as AppSettingsEntity
        @Suppress("UNCHECKED_CAST")
        val holidays = values[1] as List<HolidayEntity>
        val reliability = values[2] as ReliabilityStatus
        @Suppress("UNCHECKED_CAST")
        val msgPair = values[3] as Pair<String?, Boolean>
        val isBusy = values[4] as Boolean
        val pendingRestore = values[5] as BackupPayload?

        val todayStr = LocalDate.now().toString()
        SettingsUiState(
            settings = settings,
            holidays = holidays.sortedByDescending { it.date },
            reliability = reliability,
            todayHoliday = holidays.firstOrNull { it.date == todayStr },
            dataStatusMessage = msgPair.first,
            dataStatusIsError = msgPair.second,
            isBusy = isBusy,
            pendingRestore = pendingRestore
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(reliability = ReliabilityHelper.checkStatus(context))
    )

    fun refreshReliability() {
        reliabilityFlow.value = ReliabilityHelper.checkStatus(context)
    }

    fun setMorningEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(morningNotificationEnabled = enabled) }
        }
    }

    fun setMorningTime(minuteOfDay: Int) {
        val clamped = minuteOfDay.coerceIn(0, 23 * 60 + 59)
        viewModelScope.launch {
            repository.updateSettings { it.copy(morningNotificationMinute = clamped) }
        }
    }

    fun setClassNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(classNotificationEnabled = enabled) }
        }
    }

    fun addHoliday(date: LocalDate, title: String) {
        viewModelScope.launch {
            repository.addHoliday(date, title)
        }
    }

    fun removeHoliday(dateStr: String) {
        viewModelScope.launch {
            repository.removeHoliday(dateStr)
        }
    }

    fun exportPdfToUri(uri: Uri) {
        viewModelScope.launch {
            isBusyFlow.value = true
            try {
                val stats = repository.overallStats.first()
                val subjects = repository.subjectSummaries.first()
                val holidaysCount = repository.allHolidays.first().size
                withContext(Dispatchers.IO) {
                    val out = context.contentResolver.openOutputStream(uri)
                        ?: throw IllegalStateException("Could not open destination file.")
                    out.use { stream ->
                        PdfReportGenerator.writeReport(stream, stats, subjects, holidaysCount)
                    }
                }
                dataMessageFlow.value = "PDF attendance report saved." to false
            } catch (t: Throwable) {
                dataMessageFlow.value = "Failed to save PDF: ${t.message ?: "unknown error"}." to true
            } finally {
                isBusyFlow.value = false
            }
        }
    }

    fun sharePdfReport(activityContext: Context) {
        viewModelScope.launch {
            isBusyFlow.value = true
            try {
                val stats = repository.overallStats.first()
                val subjects = repository.subjectSummaries.first()
                val holidaysCount = repository.allHolidays.first().size
                val file = withContext(Dispatchers.IO) {
                    PdfReportGenerator.writeReportToCache(context, stats, subjects, holidaysCount)
                }
                val shareUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, shareUri)
                    putExtra(Intent.EXTRA_SUBJECT, "Presently Attendance Report")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(shareIntent, "Share Attendance Report")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                activityContext.startActivity(chooser)
                dataMessageFlow.value = "PDF ready to share." to false
            } catch (t: Throwable) {
                dataMessageFlow.value = "Failed to share PDF: ${t.message ?: "unknown error"}." to true
            } finally {
                isBusyFlow.value = false
            }
        }
    }

    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            isBusyFlow.value = true
            try {
                withContext(Dispatchers.IO) {
                    val json = backupManager.exportJson()
                    val out = context.contentResolver.openOutputStream(uri)
                        ?: throw IllegalStateException("Could not open backup destination.")
                    out.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                }
                dataMessageFlow.value = "Backup saved successfully." to false
            } catch (t: Throwable) {
                dataMessageFlow.value = "Backup failed: ${t.message ?: "unknown error"}." to true
            } finally {
                isBusyFlow.value = false
            }
        }
    }

    fun previewBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            isBusyFlow.value = true
            try {
                val raw = withContext(Dispatchers.IO) {
                    val input = context.contentResolver.openInputStream(uri)
                        ?: throw IllegalStateException("Could not read selected file.")
                    input.use { stream ->
                        stream.bufferedReader(Charsets.UTF_8).readText()
                    }
                }
                when (val result = BackupSerializer.parseAndValidate(raw)) {
                    is BackupParseResult.Valid -> {
                        pendingRestoreFlow.value = result.payload
                    }
                    is BackupParseResult.Invalid -> {
                        dataMessageFlow.value = result.reason to true
                    }
                }
            } catch (t: Throwable) {
                dataMessageFlow.value = "Could not read backup: ${t.message ?: "unknown error"}." to true
            } finally {
                isBusyFlow.value = false
            }
        }
    }

    fun dismissRestoreConfirm() {
        pendingRestoreFlow.value = null
    }

    fun confirmRestore() {
        val payload = pendingRestoreFlow.value ?: return
        pendingRestoreFlow.value = null
        viewModelScope.launch {
            isBusyFlow.value = true
            try {
                withContext(Dispatchers.IO) {
                    backupManager.restoreFromPayload(payload)
                }
                dataMessageFlow.value = "Restored ${payload.summaryText()}." to false
            } catch (t: Throwable) {
                dataMessageFlow.value = "Restore aborted (existing data preserved): ${t.message ?: "unknown error"}." to true
            } finally {
                isBusyFlow.value = false
            }
        }
    }

    companion object {
        fun factory(
            repository: PresentlyRepository,
            backupManager: BackupManager,
            context: Context
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(repository, backupManager, context) as T
            }
        }
    }
}
