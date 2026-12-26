package com.example.presently.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.presently.data.local.PresentlyDatabase
import com.example.presently.data.local.entity.AppSettingsEntity
import com.example.presently.data.local.entity.AssignmentEntity
import com.example.presently.data.local.entity.ClassScheduleEntity
import com.example.presently.data.local.entity.ExamEntity
import com.example.presently.data.model.PlannerMath
import kotlinx.coroutines.flow.first
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters

object AlarmConstants {
    const val ACTION_CLASS_ALARM = "com.example.presently.ACTION_CLASS_ALARM"
    const val ACTION_MORNING_ALARM = "com.example.presently.ACTION_MORNING_ALARM"
    const val ACTION_EXAM_ALARM = "com.example.presently.ACTION_EXAM_ALARM"
    const val ACTION_ASSIGNMENT_ALARM = "com.example.presently.ACTION_ASSIGNMENT_ALARM"
    const val ACTION_MARK_ATTENDANCE = "com.example.presently.ACTION_MARK_ATTENDANCE"

    const val EXTRA_SUBJECT_ID = "extra_subject_id"
    const val EXTRA_SCHEDULE_ID = "extra_schedule_id"
    const val EXTRA_EXAM_ID = "extra_exam_id"
    const val EXTRA_ASSIGNMENT_ID = "extra_assignment_id"
    const val EXTRA_SUBJECT_NAME = "extra_subject_name"
    const val EXTRA_DATE = "extra_date"
    const val EXTRA_START_MINUTE = "extra_start_minute"
    const val EXTRA_STATUS = "extra_status"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    const val EXTRA_IS_TEST = "extra_is_test"

    const val RC_MORNING_DIGEST = 900_000_001
    const val NOTIFICATION_ID_MORNING = 1001
    const val NOTIFICATION_ID_TEST = 1999

    fun classAlarmRequestCode(scheduleId: Long): Int {
        return ((scheduleId % 50_000_000L).toInt() * 10) + 10_000
    }

    fun examAlarmRequestCode(examId: Long): Int {
        return 600_000_000 + ((examId % 50_000_000L).toInt() * 2)
    }

    fun assignmentAlarmRequestCode(assignmentId: Long): Int {
        return 750_000_000 + ((assignmentId % 50_000_000L).toInt() * 2)
    }

    fun classNotificationId(scheduleId: Long, dateStr: String): Int {
        return ((scheduleId.hashCode() * 31) + dateStr.hashCode()) and 0x7FFFFFFF
    }

    fun examNotificationId(examId: Long): Int {
        return 1_100_000 + (examId.hashCode() and 0x000FFFFF)
    }

    fun assignmentNotificationId(assignmentId: Long): Int {
        return 2_400_000 + (assignmentId.hashCode() and 0x000FFFFF)
    }
}

class AlarmScheduler(
    private val context: Context,
    private val database: PresentlyDatabase
) {
    private val appContext = context.applicationContext
    private val alarmManager: AlarmManager? =
        appContext.getSystemService(AlarmManager::class.java)
    private val prefs =
        appContext.getSharedPreferences("presently_alarm_state", Context.MODE_PRIVATE)

    suspend fun rescheduleAll() {
        val manager = alarmManager ?: return
        NotificationChannels.createChannels(appContext)

        // Cancel previously registered class alarms cleanly (handles deletions too).
        val oldIds = prefs.getStringSet(KEY_SCHEDULED_IDS, emptySet()).orEmpty()
        oldIds.forEach { raw ->
            raw.toLongOrNull()?.let { scheduleId ->
                cancelClassAlarm(manager, scheduleId)
            }
        }
        val oldExamIds = prefs.getStringSet(KEY_SCHEDULED_EXAM_IDS, emptySet()).orEmpty()
        oldExamIds.forEach { raw ->
            raw.toLongOrNull()?.let { examId ->
                cancelExamAlarm(manager, examId)
            }
        }
        val oldAssignmentIds = prefs.getStringSet(KEY_SCHEDULED_ASSIGNMENT_IDS, emptySet()).orEmpty()
        oldAssignmentIds.forEach { raw ->
            raw.toLongOrNull()?.let { assignmentId ->
                cancelAssignmentAlarm(manager, assignmentId)
            }
        }
        cancelMorningAlarm(manager)

        val settings = database.settingsDao().getSettings() ?: AppSettingsEntity()
        val now = ZonedDateTime.now()
        val newScheduledIds = mutableSetOf<String>()
        val newExamIds = mutableSetOf<String>()
        val newAssignmentIds = mutableSetOf<String>()

        if (settings.classNotificationEnabled) {
            val schedules = database.subjectDao().observeAllSchedules().first()
            schedules.forEach { slot ->
                val triggerMillis = nextClassTriggerMillis(slot, now)
                scheduleClassAlarm(manager, slot, triggerMillis)
                newScheduledIds += slot.id.toString()
            }
        }

        if (settings.morningNotificationEnabled) {
            val morningTriggerMillis = nextMorningTriggerMillis(settings.morningNotificationMinute, now)
            scheduleMorningAlarm(manager, morningTriggerMillis)
        }

        // Schedule exam reminders
        val exams = database.examDao().getExamsWithReminders()
        exams.forEach { exam ->
            val triggerMillis = PlannerMath.computeReminderTriggerMillis(
                dateStr = exam.date,
                timeMinute = exam.timeMinute,
                reminderDaysBefore = exam.reminderDaysBefore,
                now = now
            )
            if (triggerMillis != null) {
                scheduleExamAlarm(manager, exam, triggerMillis)
                newExamIds += exam.id.toString()
            }
        }

        // Schedule active assignment deadline reminders
        val assignments = database.assignmentDao().getActiveAssignmentsWithReminders()
        assignments.forEach { assignment ->
            val triggerMillis = PlannerMath.computeReminderTriggerMillis(
                dateStr = assignment.dueDate,
                timeMinute = assignment.dueTimeMinute,
                reminderDaysBefore = assignment.reminderDaysBefore,
                now = now
            )
            if (triggerMillis != null) {
                scheduleAssignmentAlarm(manager, assignment, triggerMillis)
                newAssignmentIds += assignment.id.toString()
            }
        }

        prefs.edit()
            .putStringSet(KEY_SCHEDULED_IDS, newScheduledIds)
            .putStringSet(KEY_SCHEDULED_EXAM_IDS, newExamIds)
            .putStringSet(KEY_SCHEDULED_ASSIGNMENT_IDS, newAssignmentIds)
            .apply()
    }

    private fun scheduleClassAlarm(
        manager: AlarmManager,
        schedule: ClassScheduleEntity,
        triggerAtMillis: Long
    ) {
        val intent = Intent(appContext, AlarmReceiver::class.java).apply {
            action = AlarmConstants.ACTION_CLASS_ALARM
            putExtra(AlarmConstants.EXTRA_SCHEDULE_ID, schedule.id)
            putExtra(AlarmConstants.EXTRA_SUBJECT_ID, schedule.subjectId)
            putExtra(AlarmConstants.EXTRA_START_MINUTE, schedule.startMinute)
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            AlarmConstants.classAlarmRequestCode(schedule.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleSafely(manager, triggerAtMillis, pi, "class_${schedule.id}")
    }

    private fun cancelClassAlarm(manager: AlarmManager, scheduleId: Long) {
        val intent = Intent(appContext, AlarmReceiver::class.java).apply {
            action = AlarmConstants.ACTION_CLASS_ALARM
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            AlarmConstants.classAlarmRequestCode(scheduleId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            manager.cancel(pi)
            pi.cancel()
        }
    }

    private fun scheduleMorningAlarm(manager: AlarmManager, triggerAtMillis: Long) {
        val intent = Intent(appContext, AlarmReceiver::class.java).apply {
            action = AlarmConstants.ACTION_MORNING_ALARM
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            AlarmConstants.RC_MORNING_DIGEST,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleSafely(manager, triggerAtMillis, pi, "morning_digest")
    }

    private fun scheduleExamAlarm(
        manager: AlarmManager,
        exam: ExamEntity,
        triggerAtMillis: Long
    ) {
        val intent = Intent(appContext, AlarmReceiver::class.java).apply {
            action = AlarmConstants.ACTION_EXAM_ALARM
            putExtra(AlarmConstants.EXTRA_EXAM_ID, exam.id)
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            AlarmConstants.examAlarmRequestCode(exam.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleSafely(manager, triggerAtMillis, pi, "exam_${exam.id}")
    }

    private fun cancelExamAlarm(manager: AlarmManager, examId: Long) {
        val intent = Intent(appContext, AlarmReceiver::class.java).apply {
            action = AlarmConstants.ACTION_EXAM_ALARM
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            AlarmConstants.examAlarmRequestCode(examId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            manager.cancel(pi)
            pi.cancel()
        }
    }

    private fun scheduleAssignmentAlarm(
        manager: AlarmManager,
        assignment: AssignmentEntity,
        triggerAtMillis: Long
    ) {
        val intent = Intent(appContext, AlarmReceiver::class.java).apply {
            action = AlarmConstants.ACTION_ASSIGNMENT_ALARM
            putExtra(AlarmConstants.EXTRA_ASSIGNMENT_ID, assignment.id)
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            AlarmConstants.assignmentAlarmRequestCode(assignment.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleSafely(manager, triggerAtMillis, pi, "assignment_${assignment.id}")
    }

    private fun cancelAssignmentAlarm(manager: AlarmManager, assignmentId: Long) {
        val intent = Intent(appContext, AlarmReceiver::class.java).apply {
            action = AlarmConstants.ACTION_ASSIGNMENT_ALARM
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            AlarmConstants.assignmentAlarmRequestCode(assignmentId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            manager.cancel(pi)
            pi.cancel()
        }
    }

    private fun cancelMorningAlarm(manager: AlarmManager) {
        val intent = Intent(appContext, AlarmReceiver::class.java).apply {
            action = AlarmConstants.ACTION_MORNING_ALARM
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            AlarmConstants.RC_MORNING_DIGEST,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            manager.cancel(pi)
            pi.cancel()
        }
    }

    private fun scheduleSafely(
        manager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent,
        tag: String
    ) {
        val canExact = ReliabilityHelper.canScheduleExactAlarms(appContext)
        try {
            if (canExact) {
                manager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                manager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (se: SecurityException) {
            Log.w(TAG, "Exact alarm denied for $tag; falling back to inexact.", se)
            manager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    companion object {
        private const val TAG = "AlarmScheduler"
        private const val KEY_SCHEDULED_IDS = "scheduled_class_ids"
        private const val KEY_SCHEDULED_EXAM_IDS = "scheduled_exam_ids"
        private const val KEY_SCHEDULED_ASSIGNMENT_IDS = "scheduled_assignment_ids"

        fun nextClassTriggerMillis(
            schedule: ClassScheduleEntity,
            now: ZonedDateTime = ZonedDateTime.now()
        ): Long {
            val targetDay = DayOfWeek.of(schedule.dayOfWeek.coerceIn(1, 7))
            val targetTime = LocalTime.of(
                (schedule.startMinute / 60).coerceIn(0, 23),
                (schedule.startMinute % 60).coerceIn(0, 59)
            )
            var candidateDate: LocalDate = now.toLocalDate()
                .with(TemporalAdjusters.nextOrSame(targetDay))
            var candidate = ZonedDateTime.of(candidateDate, targetTime, now.zone)
            // Keep a small 10s buffer so an alarm that just fired always schedules next week.
            if (!candidate.isAfter(now.plusSeconds(10))) {
                candidateDate = candidateDate.plusWeeks(1)
                candidate = ZonedDateTime.of(candidateDate, targetTime, now.zone)
            }
            return candidate.toInstant().toEpochMilli()
        }

        fun nextMorningTriggerMillis(
            minuteOfDay: Int,
            now: ZonedDateTime = ZonedDateTime.now()
        ): Long {
            val targetTime = LocalTime.of(
                (minuteOfDay / 60).coerceIn(0, 23),
                (minuteOfDay % 60).coerceIn(0, 59)
            )
            var candidateDate = now.toLocalDate()
            var candidate = ZonedDateTime.of(candidateDate, targetTime, now.zone)
            if (!candidate.isAfter(now.plusSeconds(10))) {
                candidateDate = candidateDate.plusDays(1)
                candidate = ZonedDateTime.of(candidateDate, targetTime, now.zone)
            }
            return candidate.toInstant().toEpochMilli()
        }
    }
}
