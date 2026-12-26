package com.example.presently.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.presently.PresentlyApplication
import com.example.presently.data.local.entity.AttendanceStatus
import com.example.presently.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate

class AttendanceActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AlarmConstants.ACTION_MARK_ATTENDANCE) return

        val notificationId = intent.getIntExtra(AlarmConstants.EXTRA_NOTIFICATION_ID, 0)
        val subjectId = intent.getLongExtra(AlarmConstants.EXTRA_SUBJECT_ID, -1L)
        val scheduleId = intent.getLongExtra(AlarmConstants.EXTRA_SCHEDULE_ID, -1L)
        val subjectName = intent.getStringExtra(AlarmConstants.EXTRA_SUBJECT_NAME).orEmpty()
        val dateStr = intent.getStringExtra(AlarmConstants.EXTRA_DATE) ?: LocalDate.now().toString()
        val startMinute = intent.getIntExtra(AlarmConstants.EXTRA_START_MINUTE, 0)
        val statusRaw = intent.getStringExtra(AlarmConstants.EXTRA_STATUS) ?: return
        val isTest = intent.getBooleanExtra(AlarmConstants.EXTRA_IS_TEST, false)

        val status = runCatching { AttendanceStatus.valueOf(statusRaw) }.getOrNull() ?: return
        val statusLabel = when (status) {
            AttendanceStatus.PRESENT -> "Attended"
            AttendanceStatus.ABSENT -> "Not attended"
            AttendanceStatus.CANCELLED -> "Cancelled"
        }

        if (isTest) {
            NotificationHelper.showSavedConfirmation(
                context = context,
                notificationId = notificationId,
                title = "Test action received",
                message = "\"$statusLabel\" worked — no attendance record was modified."
            )
            return
        }

        if (subjectId <= 0L || scheduleId <= 0L) return

        val pendingResult = goAsync()
        val app = context.applicationContext as PresentlyApplication
        val repository = app.container.repository

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val date = runCatching { LocalDate.parse(dateStr) }.getOrElse { LocalDate.now() }
                repository.markAttendance(
                    subjectId = subjectId,
                    scheduleId = scheduleId,
                    date = date,
                    startMinute = startMinute,
                    status = status
                )
                WidgetUpdater.updateAll(context)
                NotificationHelper.showSavedConfirmation(
                    context = context,
                    notificationId = notificationId,
                    title = "Saved: $subjectName",
                    message = "Marked as $statusLabel for $dateStr."
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
