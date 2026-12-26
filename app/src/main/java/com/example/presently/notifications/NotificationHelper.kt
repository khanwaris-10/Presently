package com.example.presently.notifications

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.presently.MainActivity
import com.example.presently.R
import com.example.presently.data.local.entity.AttendanceStatus
import com.example.presently.data.model.ScheduledClassItem
import com.example.presently.data.model.TimeFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object NotificationHelper {
    private const val COLOR_TEAL = 0xFF5EF2D6.toInt()
    private const val COLOR_VIOLET = 0xFF7C4DFF.toInt()

    private fun openAppPendingIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun actionPendingIntent(
        context: Context,
        notificationId: Int,
        actionOrdinal: Int,
        subjectId: Long,
        scheduleId: Long,
        subjectName: String,
        dateStr: String,
        startMinute: Int,
        status: AttendanceStatus,
        isTest: Boolean = false
    ): PendingIntent {
        val intent = Intent(context, AttendanceActionReceiver::class.java).apply {
            action = AlarmConstants.ACTION_MARK_ATTENDANCE
            putExtra(AlarmConstants.EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(AlarmConstants.EXTRA_SUBJECT_ID, subjectId)
            putExtra(AlarmConstants.EXTRA_SCHEDULE_ID, scheduleId)
            putExtra(AlarmConstants.EXTRA_SUBJECT_NAME, subjectName)
            putExtra(AlarmConstants.EXTRA_DATE, dateStr)
            putExtra(AlarmConstants.EXTRA_START_MINUTE, startMinute)
            putExtra(AlarmConstants.EXTRA_STATUS, status.name)
            putExtra(AlarmConstants.EXTRA_IS_TEST, isTest)
        }
        val rc = ((notificationId * 31) + actionOrdinal) and 0x7FFFFFFF
        return PendingIntent.getBroadcast(
            context,
            rc,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    @SuppressLint("MissingPermission")
    fun showClassNotification(
        context: Context,
        subjectId: Long,
        scheduleId: Long,
        subjectName: String,
        timeRange: String,
        room: String,
        dateStr: String,
        startMinute: Int,
        isTest: Boolean = false
    ) {
        if (!ReliabilityHelper.hasNotificationPermission(context)) return
        NotificationChannels.createChannels(context)

        val notificationId = if (isTest) {
            AlarmConstants.NOTIFICATION_ID_TEST
        } else {
            AlarmConstants.classNotificationId(scheduleId, dateStr)
        }

        val bodyText = buildString {
            append(timeRange)
            if (room.isNotBlank()) {
                append(" · ")
                append(room)
            }
            append(if (isTest) "\nTap a button below to test instant saving." else "\nDid you attend this class?")
        }

        val attendedPi = actionPendingIntent(
            context, notificationId, 1, subjectId, scheduleId, subjectName,
            dateStr, startMinute, AttendanceStatus.PRESENT, isTest
        )
        val absentPi = actionPendingIntent(
            context, notificationId, 2, subjectId, scheduleId, subjectName,
            dateStr, startMinute, AttendanceStatus.ABSENT, isTest
        )
        val cancelledPi = actionPendingIntent(
            context, notificationId, 3, subjectId, scheduleId, subjectName,
            dateStr, startMinute, AttendanceStatus.CANCELLED, isTest
        )

        val notification = NotificationCompat.Builder(context, NotificationChannels.CHANNEL_CLASS_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification_presently)
            .setColor(COLOR_TEAL)
            .setContentTitle(if (isTest) "Test: $subjectName" else subjectName)
            .setContentText(bodyText.replace("\n", " — "))
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context, notificationId))
            .addAction(0, "Attended", attendedPi)
            .addAction(0, "Not attended", absentPi)
            .addAction(0, "Cancelled", cancelledPi)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    @SuppressLint("MissingPermission")
    fun showMorningNotification(
        context: Context,
        date: LocalDate,
        classes: List<ScheduledClassItem>
    ) {
        if (classes.isEmpty()) return
        if (!ReliabilityHelper.hasNotificationPermission(context)) return
        NotificationChannels.createChannels(context)

        val dayLabel = date.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault()))
        val count = classes.size
        val title = "$count ${if (count == 1) "class" else "classes"} today · $dayLabel"

        val lines = classes.map { item ->
            buildString {
                append(TimeFormat.formatMinutes(item.schedule.startMinute))
                append(" · ")
                append(item.subject.name)
                if (item.schedule.room.isNotBlank()) {
                    append(" (")
                    append(item.schedule.room)
                    append(")")
                }
            }
        }

        val inboxStyle = NotificationCompat.InboxStyle().setBigContentTitle(title)
        lines.take(7).forEach { inboxStyle.addLine(it) }
        if (lines.size > 7) {
            inboxStyle.setSummaryText("+${lines.size - 7} more classes")
        }

        val notification = NotificationCompat.Builder(context, NotificationChannels.CHANNEL_MORNING_DIGEST)
            .setSmallIcon(R.drawable.ic_notification_presently)
            .setColor(COLOR_VIOLET)
            .setContentTitle(title)
            .setContentText(lines.firstOrNull().orEmpty())
            .setStyle(inboxStyle)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context, AlarmConstants.NOTIFICATION_ID_MORNING))
            .build()

        NotificationManagerCompat.from(context)
            .notify(AlarmConstants.NOTIFICATION_ID_MORNING, notification)
    }

    @SuppressLint("MissingPermission")
    fun showSavedConfirmation(
        context: Context,
        notificationId: Int,
        title: String,
        message: String
    ) {
        if (!ReliabilityHelper.hasNotificationPermission(context)) return
        NotificationChannels.createChannels(context)

        val notification = NotificationCompat.Builder(context, NotificationChannels.CHANNEL_CLASS_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification_presently)
            .setColor(COLOR_TEAL)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setTimeoutAfter(4_000L)
            .setContentIntent(openAppPendingIntent(context, notificationId))
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    @SuppressLint("MissingPermission")
    fun showExamReminder(
        context: Context,
        examId: Long,
        title: String,
        subjectName: String?,
        countdownText: String,
        timeText: String,
        room: String
    ) {
        if (!ReliabilityHelper.hasNotificationPermission(context)) return
        NotificationChannels.createChannels(context)

        val notificationId = AlarmConstants.examNotificationId(examId)
        val displayTitle = if (!subjectName.isNullOrBlank()) "Exam: $subjectName · $title" else "Exam: $title"
        val body = buildString {
            append(countdownText)
            append(" at ")
            append(timeText)
            if (room.isNotBlank()) {
                append(" · ")
                append(room)
            }
        }

        val notification = NotificationCompat.Builder(context, NotificationChannels.CHANNEL_DEADLINES)
            .setSmallIcon(R.drawable.ic_notification_presently)
            .setColor(COLOR_VIOLET)
            .setContentTitle(displayTitle)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context, notificationId))
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    @SuppressLint("MissingPermission")
    fun showAssignmentReminder(
        context: Context,
        assignmentId: Long,
        title: String,
        subjectName: String?,
        countdownText: String,
        timeText: String
    ) {
        if (!ReliabilityHelper.hasNotificationPermission(context)) return
        NotificationChannels.createChannels(context)

        val notificationId = AlarmConstants.assignmentNotificationId(assignmentId)
        val displayTitle = if (!subjectName.isNullOrBlank()) "Due: $subjectName · $title" else "Due: $title"
        val body = "$countdownText (due $timeText)"

        val notification = NotificationCompat.Builder(context, NotificationChannels.CHANNEL_DEADLINES)
            .setSmallIcon(R.drawable.ic_notification_presently)
            .setColor(0xFFFFC86B.toInt())
            .setContentTitle(displayTitle)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context, notificationId))
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
