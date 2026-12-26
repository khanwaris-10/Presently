package com.example.presently.data.repository

import com.example.presently.data.local.dao.AssignmentDao
import com.example.presently.data.local.dao.AttendanceDao
import com.example.presently.data.local.dao.ExamDao
import com.example.presently.data.local.dao.SettingsDao
import com.example.presently.data.local.dao.SubjectDao
import com.example.presently.data.local.dao.SubjectWithSchedulesRelation
import com.example.presently.data.local.dao.TestMarkDao
import com.example.presently.data.local.entity.AppSettingsEntity
import com.example.presently.data.local.entity.AssignmentEntity
import com.example.presently.data.local.entity.AttendanceRecordEntity
import com.example.presently.data.local.entity.AttendanceStatus
import com.example.presently.data.local.entity.ClassScheduleEntity
import com.example.presently.data.local.entity.ExamEntity
import com.example.presently.data.local.entity.HolidayEntity
import com.example.presently.data.local.entity.SubjectEntity
import com.example.presently.data.local.entity.TestMarkEntity
import com.example.presently.data.model.AttendanceStats
import com.example.presently.data.model.MarksMath
import com.example.presently.data.model.PlannerMath
import com.example.presently.data.model.SaveMarkResult
import com.example.presently.data.model.SavePlannerResult
import com.example.presently.data.model.SaveSubjectResult
import com.example.presently.data.model.ScheduleDraft
import com.example.presently.data.model.ScheduledClassItem
import com.example.presently.data.model.SubjectMarksSummary
import com.example.presently.data.model.SubjectSummary
import com.example.presently.data.model.TimeFormat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class PresentlyRepository(
    private val subjectDao: SubjectDao,
    private val attendanceDao: AttendanceDao,
    private val settingsDao: SettingsDao,
    private val testMarkDao: TestMarkDao,
    private val examDao: ExamDao,
    private val assignmentDao: AssignmentDao,
    private val onScheduleChanged: suspend () -> Unit = {},
    private val onAttendanceChanged: suspend () -> Unit = {}
) {
    val settings: Flow<AppSettingsEntity> = settingsDao.observeSettings()
        .map { it ?: AppSettingsEntity() }

    val subjectsWithSchedules: Flow<List<SubjectWithSchedulesRelation>> =
        subjectDao.observeSubjectsWithSchedules()

    val allRecords: Flow<List<AttendanceRecordEntity>> =
        attendanceDao.observeAllRecords()

    val allHolidays: Flow<List<HolidayEntity>> =
        attendanceDao.observeAllHolidays()

    val allMarks: Flow<List<TestMarkEntity>> =
        testMarkDao.observeAllMarks()

    val allExams: Flow<List<ExamEntity>> =
        examDao.observeAllExams()

    val allAssignments: Flow<List<AssignmentEntity>> =
        assignmentDao.observeAllAssignments()

    val subjectMarksSummaries: Flow<List<SubjectMarksSummary>> = combine(
        subjectsWithSchedules,
        allMarks
    ) { subjects, marks ->
        val marksBySubject = marks.groupBy { it.subjectId }
        subjects.map { rel ->
            SubjectMarksSummary(
                subjectId = rel.subject.id,
                subjectName = rel.subject.name,
                subjectCode = rel.subject.code,
                colorHex = rel.subject.colorHex,
                marks = marksBySubject[rel.subject.id].orEmpty()
                    .sortedWith(compareByDescending<TestMarkEntity> { it.date }.thenByDescending { it.createdAt })
            )
        }
    }

    val subjectSummaries: Flow<List<SubjectSummary>> = combine(
        subjectsWithSchedules,
        allRecords,
        allHolidays,
        settings
    ) { subjects, records, holidays, appSettings ->
        val holidayDates = holidays.map { it.date }.toSet()
        val recordsBySubject = records.groupBy { it.subjectId }
        subjects.map { relation ->
            val subjectRecords = recordsBySubject[relation.subject.id].orEmpty()
                .filter { it.date !in holidayDates }
            val attended = subjectRecords.count { it.status == AttendanceStatus.PRESENT }
            val absent = subjectRecords.count { it.status == AttendanceStatus.ABSENT }
            val cancelled = subjectRecords.count { it.status == AttendanceStatus.CANCELLED }
            val target = relation.subject.targetPercent ?: appSettings.targetAttendancePercent
            SubjectSummary(
                subject = relation.subject,
                schedules = relation.schedules.sortedWith(
                    compareBy({ it.dayOfWeek }, { it.startMinute })
                ),
                stats = AttendanceStats(
                    attended = attended,
                    absent = absent,
                    cancelled = cancelled,
                    targetPercent = target
                )
            )
        }
    }

    val overallStats: Flow<AttendanceStats> = combine(
        allRecords,
        allHolidays,
        settings
    ) { records, holidays, appSettings ->
        val holidayDates = holidays.map { it.date }.toSet()
        val valid = records.filter { it.date !in holidayDates }
        AttendanceStats(
            attended = valid.count { it.status == AttendanceStatus.PRESENT },
            absent = valid.count { it.status == AttendanceStatus.ABSENT },
            cancelled = valid.count { it.status == AttendanceStatus.CANCELLED },
            targetPercent = appSettings.targetAttendancePercent
        )
    }

    fun observeTimetableForWeek(): Flow<Map<Int, List<ScheduledClassItem>>> =
        subjectsWithSchedules.map { subjects ->
            val items = mutableListOf<ScheduledClassItem>()
            subjects.forEach { rel ->
                rel.schedules.forEach { schedule ->
                    items += ScheduledClassItem(
                        schedule = schedule,
                        subject = rel.subject
                    )
                }
            }
            items.groupBy { it.schedule.dayOfWeek }
                .mapValues { (_, list) ->
                    list.sortedWith(compareBy({ it.schedule.startMinute }, { it.subject.name }))
                }
        }

    fun observeClassesForDate(date: LocalDate): Flow<List<ScheduledClassItem>> {
        val dateStr = date.toString()
        val isoDay = date.dayOfWeek.value
        return combine(
            subjectsWithSchedules,
            attendanceDao.observeRecordsForDate(dateStr)
        ) { subjects, records ->
            val recordBySchedule = records.filter { it.scheduleId != null }
                .associateBy { it.scheduleId }
            val items = mutableListOf<ScheduledClassItem>()
            subjects.forEach { rel ->
                rel.schedules
                    .filter { it.dayOfWeek == isoDay }
                    .forEach { schedule ->
                        items += ScheduledClassItem(
                            schedule = schedule,
                            subject = rel.subject,
                            record = recordBySchedule[schedule.id]
                        )
                    }
            }
            items.sortedWith(compareBy({ it.schedule.startMinute }, { it.subject.name }))
        }
    }

    suspend fun getSubjectWithSchedules(subjectId: Long): SubjectWithSchedulesRelation? =
        subjectDao.getSubjectWithSchedules(subjectId)

    suspend fun getSettings(): AppSettingsEntity =
        settingsDao.getSettings() ?: AppSettingsEntity()

    suspend fun updateSettings(transform: (AppSettingsEntity) -> AppSettingsEntity) {
        val current = getSettings()
        val updated = transform(current).copy(id = AppSettingsEntity.SINGLETON_ID)
        settingsDao.upsertSettings(updated)
        onScheduleChanged()
    }

    suspend fun updateDefaultTargetPercent(percent: Int) {
        val clamped = percent.coerceIn(1, 100)
        val current = getSettings()
        settingsDao.upsertSettings(
            current.copy(
                id = AppSettingsEntity.SINGLETON_ID,
                targetAttendancePercent = clamped
            )
        )
        onAttendanceChanged()
    }

    suspend fun addHoliday(date: LocalDate, title: String) {
        val cleanTitle = title.trim().ifEmpty { "Holiday" }.take(60)
        attendanceDao.upsertHoliday(HolidayEntity(date = date.toString(), title = cleanTitle))
        onScheduleChanged()
    }

    suspend fun removeHoliday(dateStr: String) {
        attendanceDao.deleteHoliday(dateStr)
        onScheduleChanged()
    }

    suspend fun saveSubject(
        id: Long,
        name: String,
        code: String,
        colorHex: Long,
        notes: String,
        targetPercent: Int?,
        schedules: List<ScheduleDraft>
    ): SaveSubjectResult {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            return SaveSubjectResult.ValidationError("Subject name is required.")
        }
        if (trimmedName.length > 60) {
            return SaveSubjectResult.ValidationError("Subject name must be 60 characters or fewer.")
        }
        val trimmedCode = code.trim()
        if (trimmedCode.length > 20) {
            return SaveSubjectResult.ValidationError("Subject code must be 20 characters or fewer.")
        }
        val trimmedNotes = notes.trim()
        if (trimmedNotes.length > 200) {
            return SaveSubjectResult.ValidationError("Notes must be 200 characters or fewer.")
        }
        if (targetPercent != null && targetPercent !in 1..100) {
            return SaveSubjectResult.ValidationError("Target attendance must be between 1% and 100%.")
        }

        for (slot in schedules) {
            if (slot.dayOfWeek !in 1..7) {
                return SaveSubjectResult.ValidationError("Invalid day of week selected.")
            }
            if (slot.startMinute !in 0..1439 || slot.endMinute !in 1..1440) {
                return SaveSubjectResult.ValidationError("Please choose valid start and end times.")
            }
            if (slot.endMinute <= slot.startMinute) {
                return SaveSubjectResult.ValidationError(
                    "End time must be after start time on ${TimeFormat.dayFullLabel(slot.dayOfWeek)}."
                )
            }
            if (slot.room.trim().length > 40) {
                return SaveSubjectResult.ValidationError("Room label must be 40 characters or fewer.")
            }
        }

        val groupedByDay = schedules.groupBy { it.dayOfWeek }
        for ((day, daySlots) in groupedByDay) {
            val sorted = daySlots.sortedBy { it.startMinute }
            for (i in 0 until sorted.size - 1) {
                val curr = sorted[i]
                val next = sorted[i + 1]
                if (curr.endMinute > next.startMinute) {
                    return SaveSubjectResult.ValidationError(
                        "Overlapping classes on ${TimeFormat.dayFullLabel(day)} " +
                            "(${TimeFormat.formatRange(curr.startMinute, curr.endMinute)})."
                    )
                }
            }
        }

        val existingCreatedAt = if (id != 0L) {
            subjectDao.getSubjectWithSchedules(id)?.subject?.createdAt ?: System.currentTimeMillis()
        } else {
            System.currentTimeMillis()
        }

        val entity = SubjectEntity(
            id = id,
            name = trimmedName,
            code = trimmedCode,
            colorHex = colorHex,
            notes = trimmedNotes,
            targetPercent = targetPercent,
            createdAt = existingCreatedAt
        )
        val scheduleEntities = schedules.map { draft ->
            ClassScheduleEntity(
                id = draft.id,
                subjectId = id,
                dayOfWeek = draft.dayOfWeek,
                startMinute = draft.startMinute,
                endMinute = draft.endMinute,
                room = draft.room.trim()
            )
        }

        val savedId = subjectDao.saveSubjectWithSchedules(entity, scheduleEntities)
        onScheduleChanged()
        return SaveSubjectResult.Success(savedId)
    }

    suspend fun deleteSubject(subjectId: Long) {
        subjectDao.deleteSubjectById(subjectId)
        onScheduleChanged()
    }

    suspend fun markAttendance(
        subjectId: Long,
        scheduleId: Long,
        date: LocalDate,
        startMinute: Int,
        status: AttendanceStatus,
        note: String = ""
    ) {
        attendanceDao.upsertScheduledRecord(
            AttendanceRecordEntity(
                subjectId = subjectId,
                scheduleId = scheduleId,
                date = date.toString(),
                startMinute = startMinute,
                status = status,
                note = note.trim()
            )
        )
        onAttendanceChanged()
    }

    suspend fun updateExistingRecordStatus(record: AttendanceRecordEntity, status: AttendanceStatus) {
        attendanceDao.updateRecord(
            record.copy(
                status = status,
                updatedAt = System.currentTimeMillis()
            )
        )
        onAttendanceChanged()
    }

    suspend fun clearAttendance(recordId: Long) {
        attendanceDao.deleteRecordById(recordId)
        onAttendanceChanged()
    }

    suspend fun saveTestMark(
        id: Long,
        subjectId: Long,
        title: String,
        obtainedText: String,
        maxText: String,
        date: LocalDate,
        notes: String
    ): SaveMarkResult {
        val error = MarksMath.validateMarkInput(subjectId, title, obtainedText, maxText, notes)
        if (error != null) return SaveMarkResult.ValidationError(error)

        val obtained = obtainedText.trim().toDouble()
        val max = maxText.trim().toDouble()
        val existingCreatedAt = if (id > 0L) {
            testMarkDao.getMarkById(id)?.createdAt ?: System.currentTimeMillis()
        } else {
            System.currentTimeMillis()
        }

        val entity = TestMarkEntity(
            id = id,
            subjectId = subjectId,
            title = title.trim(),
            obtainedMarks = obtained,
            maxMarks = max,
            date = date.toString(),
            notes = notes.trim(),
            createdAt = existingCreatedAt
        )
        val savedId = if (id > 0L) {
            testMarkDao.updateMark(entity)
            id
        } else {
            testMarkDao.insertMark(entity)
        }
        return SaveMarkResult.Success(savedId)
    }

    suspend fun deleteTestMark(markId: Long) {
        testMarkDao.deleteMarkById(markId)
    }

    suspend fun saveExam(
        id: Long,
        subjectId: Long?,
        title: String,
        date: LocalDate,
        timeMinute: Int,
        room: String,
        notes: String,
        reminderEnabled: Boolean,
        reminderDaysBefore: Int
    ): SavePlannerResult {
        val error = PlannerMath.validateExamInput(title, timeMinute, room, notes, reminderDaysBefore)
        if (error != null) return SavePlannerResult.ValidationError(error)

        val existingCreatedAt = if (id > 0L) {
            examDao.getExamById(id)?.createdAt ?: System.currentTimeMillis()
        } else {
            System.currentTimeMillis()
        }
        val entity = ExamEntity(
            id = id,
            subjectId = subjectId,
            title = title.trim(),
            date = date.toString(),
            timeMinute = timeMinute.coerceIn(0, 1439),
            room = room.trim(),
            notes = notes.trim(),
            reminderEnabled = reminderEnabled,
            reminderDaysBefore = reminderDaysBefore,
            createdAt = existingCreatedAt
        )
        val savedId = if (id > 0L) {
            examDao.updateExam(entity)
            id
        } else {
            examDao.insertExam(entity)
        }
        onScheduleChanged()
        return SavePlannerResult.Success(savedId)
    }

    suspend fun deleteExam(examId: Long) {
        examDao.deleteExamById(examId)
        onScheduleChanged()
    }

    suspend fun saveAssignment(
        id: Long,
        subjectId: Long?,
        title: String,
        dueDate: LocalDate,
        dueTimeMinute: Int,
        notes: String,
        isCompleted: Boolean,
        reminderEnabled: Boolean,
        reminderDaysBefore: Int
    ): SavePlannerResult {
        val error = PlannerMath.validateAssignmentInput(title, dueTimeMinute, notes, reminderDaysBefore)
        if (error != null) return SavePlannerResult.ValidationError(error)

        val existingCreatedAt = if (id > 0L) {
            assignmentDao.getAssignmentById(id)?.createdAt ?: System.currentTimeMillis()
        } else {
            System.currentTimeMillis()
        }
        val entity = AssignmentEntity(
            id = id,
            subjectId = subjectId,
            title = title.trim(),
            dueDate = dueDate.toString(),
            dueTimeMinute = dueTimeMinute.coerceIn(0, 1439),
            notes = notes.trim(),
            isCompleted = isCompleted,
            reminderEnabled = reminderEnabled,
            reminderDaysBefore = reminderDaysBefore,
            createdAt = existingCreatedAt
        )
        val savedId = if (id > 0L) {
            assignmentDao.updateAssignment(entity)
            id
        } else {
            assignmentDao.insertAssignment(entity)
        }
        onScheduleChanged()
        return SavePlannerResult.Success(savedId)
    }

    suspend fun setAssignmentCompleted(assignmentId: Long, completed: Boolean) {
        assignmentDao.setAssignmentCompleted(assignmentId, completed)
        onScheduleChanged()
    }

    suspend fun deleteAssignment(assignmentId: Long) {
        assignmentDao.deleteAssignmentById(assignmentId)
        onScheduleChanged()
    }
}
