package com.example.presently.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.presently.PresentlyApplication
import com.example.presently.data.local.entity.AppSettingsEntity
import com.example.presently.data.model.PlannerMath
import com.example.presently.data.model.ScheduledClassItem
import com.example.presently.data.model.TimeFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pendingResult = goAsync()
        val app = context.applicationContext as PresentlyApplication
        val container = app.container

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                // Always reschedule the next occurrence first so the chain never breaks.
                container.alarmScheduler.rescheduleAll()

                val db = container.database

                // Exam and assignment reminders fire regardless of holidays.
                if (action == AlarmConstants.ACTION_EXAM_ALARM) {
                    val examId = intent.getLongExtra(AlarmConstants.EXTRA_EXAM_ID, -1L)
                    if (examId <= 0L) return@launch
                    val exam = db.examDao().getExamById(examId) ?: return@launch
                    if (!exam.reminderEnabled) return@launch
                    val subjectName = exam.subjectId?.let {
                        db.subjectDao().getSubjectWithSchedules(it)?.subject?.name
                    }
                    NotificationHelper.showExamReminder(
                        context = context,
                        examId = exam.id,
                        title = exam.title,
                        subjectName = subjectName,
                        countdownText = PlannerMath.formatCountdown(exam.date, exam.timeMinute),
                        timeText = TimeFormat.formatMinutes(exam.timeMinute),
                        room = exam.room
                    )
                    return@launch
                }

                if (action == AlarmConstants.ACTION_ASSIGNMENT_ALARM) {
                    val assignmentId = intent.getLongExtra(AlarmConstants.EXTRA_ASSIGNMENT_ID, -1L)
                    if (assignmentId <= 0L) return@launch
                    val assignment = db.assignmentDao().getAssignmentById(assignmentId) ?: return@launch
                    if (!assignment.reminderEnabled || assignment.isCompleted) return@launch
                    val subjectName = assignment.subjectId?.let {
                        db.subjectDao().getSubjectWithSchedules(it)?.subject?.name
                    }
                    NotificationHelper.showAssignmentReminder(
                        context = context,
                        assignmentId = assignment.id,
                        title = assignment.title,
                        subjectName = subjectName,
                        countdownText = PlannerMath.formatCountdown(assignment.dueDate, assignment.dueTimeMinute),
                        timeText = TimeFormat.formatMinutes(assignment.dueTimeMinute)
                    )
                    return@launch
                }

                val settings = db.settingsDao().getSettings() ?: AppSettingsEntity()
                val today = LocalDate.now()
                val todayStr = today.toString()

                // Skip all reminders on holidays.
                val isHoliday = db.attendanceDao().observeHoliday(todayStr).first() != null
                if (isHoliday) return@launch

                when (action) {
                    AlarmConstants.ACTION_CLASS_ALARM -> {
                        if (!settings.classNotificationEnabled) return@launch
                        val scheduleId = intent.getLongExtra(AlarmConstants.EXTRA_SCHEDULE_ID, -1L)
                        val subjectId = intent.getLongExtra(AlarmConstants.EXTRA_SUBJECT_ID, -1L)
                        if (scheduleId <= 0L || subjectId <= 0L) return@launch

                        // Don't nag if already marked for today.
                        val existing = db.attendanceDao().findByDateAndSchedule(todayStr, scheduleId)
                        if (existing != null) return@launch

                        val relation = db.subjectDao().getSubjectWithSchedules(subjectId) ?: return@launch
                        val schedule = relation.schedules.firstOrNull { it.id == scheduleId } ?: return@launch

                        NotificationHelper.showClassNotification(
                            context = context,
                            subjectId = relation.subject.id,
                            scheduleId = schedule.id,
                            subjectName = relation.subject.name,
                            timeRange = TimeFormat.formatRange(schedule.startMinute, schedule.endMinute),
                            room = schedule.room,
                            dateStr = todayStr,
                            startMinute = schedule.startMinute
                        )
                    }

                    AlarmConstants.ACTION_MORNING_ALARM -> {
                        if (!settings.morningNotificationEnabled) return@launch
                        val isoDay = today.dayOfWeek.value
                        val subjects = db.subjectDao().observeSubjectsWithSchedules().first()
                        val todayClasses = subjects.flatMap { rel ->
                            rel.schedules
                                .filter { it.dayOfWeek == isoDay }
                                .map { slot -> ScheduledClassItem(schedule = slot, subject = rel.subject) }
                        }.sortedWith(compareBy({ it.schedule.startMinute }, { it.subject.name }))

                        // Skip morning notification if there are no classes today.
                        if (todayClasses.isNotEmpty()) {
                            NotificationHelper.showMorningNotification(context, today, todayClasses)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
