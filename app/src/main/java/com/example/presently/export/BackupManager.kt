package com.example.presently.export

import androidx.room.withTransaction
import com.example.presently.data.local.PresentlyDatabase
import com.example.presently.data.local.entity.AppSettingsEntity
import com.example.presently.data.local.entity.AssignmentEntity
import com.example.presently.data.local.entity.AttendanceRecordEntity
import com.example.presently.data.local.entity.AttendanceStatus
import com.example.presently.data.local.entity.ClassScheduleEntity
import com.example.presently.data.local.entity.ExamEntity
import com.example.presently.data.local.entity.HolidayEntity
import com.example.presently.data.local.entity.SubjectEntity
import com.example.presently.data.local.entity.TestMarkEntity
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate

data class BackupPayload(
    val exportedAt: String,
    val settings: AppSettingsEntity,
    val subjects: List<SubjectEntity>,
    val schedules: List<ClassScheduleEntity>,
    val attendanceRecords: List<AttendanceRecordEntity>,
    val holidays: List<HolidayEntity>,
    val testMarks: List<TestMarkEntity>,
    val exams: List<ExamEntity>,
    val assignments: List<AssignmentEntity>
) {
    fun summaryText(): String = buildString {
        append("${subjects.size} subject(s), ")
        append("${schedules.size} schedule slot(s), ")
        append("${attendanceRecords.size} attendance record(s), ")
        append("${holidays.size} holiday(s), ")
        append("${testMarks.size} test mark(s), ")
        append("${exams.size} exam(s), ")
        append("${assignments.size} assignment(s)")
    }
}

sealed interface BackupParseResult {
    data class Valid(val payload: BackupPayload) : BackupParseResult
    data class Invalid(val reason: String) : BackupParseResult
}

/**
 * Pure JSON serializer/validator for full app backups.
 * Validates structure, types, enum values, dates, and foreign-key integrity
 * before any database mutation is allowed.
 */
object BackupSerializer {
    const val APP_SIGNATURE = "Presently"
    const val FORMAT_VERSION = 1

    fun encode(payload: BackupPayload): String {
        val root = JSONObject().apply {
            put("app", APP_SIGNATURE)
            put("schemaVersion", FORMAT_VERSION)
            put("exportedAt", payload.exportedAt)

            put("settings", JSONObject().apply {
                put("targetAttendancePercent", payload.settings.targetAttendancePercent)
                put("morningNotificationEnabled", payload.settings.morningNotificationEnabled)
                put("morningNotificationMinute", payload.settings.morningNotificationMinute)
                put("classNotificationEnabled", payload.settings.classNotificationEnabled)
            })

            put("subjects", JSONArray().apply {
                payload.subjects.forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("name", s.name)
                        put("code", s.code)
                        put("colorHex", s.colorHex)
                        put("notes", s.notes)
                        if (s.targetPercent != null) put("targetPercent", s.targetPercent) else put("targetPercent", JSONObject.NULL)
                        put("createdAt", s.createdAt)
                    })
                }
            })

            put("classSchedules", JSONArray().apply {
                payload.schedules.forEach { sc ->
                    put(JSONObject().apply {
                        put("id", sc.id)
                        put("subjectId", sc.subjectId)
                        put("dayOfWeek", sc.dayOfWeek)
                        put("startMinute", sc.startMinute)
                        put("endMinute", sc.endMinute)
                        put("room", sc.room)
                    })
                }
            })

            put("attendanceRecords", JSONArray().apply {
                payload.attendanceRecords.forEach { r ->
                    put(JSONObject().apply {
                        put("id", r.id)
                        put("subjectId", r.subjectId)
                        if (r.scheduleId != null) put("scheduleId", r.scheduleId) else put("scheduleId", JSONObject.NULL)
                        put("date", r.date)
                        put("startMinute", r.startMinute)
                        put("status", r.status.name)
                        put("note", r.note)
                        put("updatedAt", r.updatedAt)
                    })
                }
            })

            put("holidays", JSONArray().apply {
                payload.holidays.forEach { h ->
                    put(JSONObject().apply {
                        put("date", h.date)
                        put("title", h.title)
                    })
                }
            })

            put("testMarks", JSONArray().apply {
                payload.testMarks.forEach { m ->
                    put(JSONObject().apply {
                        put("id", m.id)
                        put("subjectId", m.subjectId)
                        put("title", m.title)
                        put("obtainedMarks", m.obtainedMarks)
                        put("maxMarks", m.maxMarks)
                        put("date", m.date)
                        put("notes", m.notes)
                        put("createdAt", m.createdAt)
                    })
                }
            })

            put("exams", JSONArray().apply {
                payload.exams.forEach { e ->
                    put(JSONObject().apply {
                        put("id", e.id)
                        if (e.subjectId != null) put("subjectId", e.subjectId) else put("subjectId", JSONObject.NULL)
                        put("title", e.title)
                        put("date", e.date)
                        put("timeMinute", e.timeMinute)
                        put("room", e.room)
                        put("notes", e.notes)
                        put("reminderEnabled", e.reminderEnabled)
                        put("reminderDaysBefore", e.reminderDaysBefore)
                        put("createdAt", e.createdAt)
                    })
                }
            })

            put("assignments", JSONArray().apply {
                payload.assignments.forEach { a ->
                    put(JSONObject().apply {
                        put("id", a.id)
                        if (a.subjectId != null) put("subjectId", a.subjectId) else put("subjectId", JSONObject.NULL)
                        put("title", a.title)
                        put("dueDate", a.dueDate)
                        put("dueTimeMinute", a.dueTimeMinute)
                        put("notes", a.notes)
                        put("isCompleted", a.isCompleted)
                        put("reminderEnabled", a.reminderEnabled)
                        put("reminderDaysBefore", a.reminderDaysBefore)
                        put("createdAt", a.createdAt)
                    })
                }
            })
        }
        return root.toString(2)
    }

    fun parseAndValidate(rawJson: String): BackupParseResult {
        if (rawJson.isBlank()) {
            return BackupParseResult.Invalid("The selected file is empty.")
        }
        if (rawJson.length > 20_000_000) {
            return BackupParseResult.Invalid("Backup file is unexpectedly large (> 20 MB).")
        }

        val root = try {
            JSONObject(rawJson)
        } catch (_: Throwable) {
            return BackupParseResult.Invalid("Invalid JSON format. Please choose a Presently backup file.")
        }

        if (root.optString("app") != APP_SIGNATURE) {
            return BackupParseResult.Invalid("This file is not a valid Presently backup.")
        }
        val version = root.optInt("schemaVersion", -1)
        if (version != FORMAT_VERSION) {
            return BackupParseResult.Invalid("Unsupported backup version ($version).")
        }

        return try {
            val exportedAt = root.optString("exportedAt", "Unknown date")

            val settingsObj = root.optJSONObject("settings")
                ?: return BackupParseResult.Invalid("Backup is missing settings.")
            val settings = AppSettingsEntity(
                id = AppSettingsEntity.SINGLETON_ID,
                targetAttendancePercent = settingsObj.getInt("targetAttendancePercent").coerceIn(1, 100),
                morningNotificationEnabled = settingsObj.getBoolean("morningNotificationEnabled"),
                morningNotificationMinute = settingsObj.getInt("morningNotificationMinute").coerceIn(0, 1439),
                classNotificationEnabled = settingsObj.getBoolean("classNotificationEnabled")
            )

            val subjectsArr = root.getJSONArray("subjects")
            val subjects = mutableListOf<SubjectEntity>()
            val subjectIds = mutableSetOf<Long>()
            for (i in 0 until subjectsArr.length()) {
                val o = subjectsArr.getJSONObject(i)
                val id = o.getLong("id")
                val name = o.getString("name").trim()
                require(id > 0L) { "Subject has invalid id." }
                require(name.isNotEmpty()) { "Subject name cannot be empty." }
                require(subjectIds.add(id)) { "Duplicate subject id ($id)." }
                val targetPercent = if (o.isNull("targetPercent")) null else o.getInt("targetPercent")
                require(targetPercent == null || targetPercent in 1..100) { "Invalid subject target %." }
                subjects += SubjectEntity(
                    id = id,
                    name = name,
                    code = o.optString("code", ""),
                    colorHex = o.getLong("colorHex"),
                    notes = o.optString("notes", ""),
                    targetPercent = targetPercent,
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }

            val schedulesArr = root.getJSONArray("classSchedules")
            val schedules = mutableListOf<ClassScheduleEntity>()
            val scheduleIds = mutableSetOf<Long>()
            for (i in 0 until schedulesArr.length()) {
                val o = schedulesArr.getJSONObject(i)
                val id = o.getLong("id")
                val subjectId = o.getLong("subjectId")
                val day = o.getInt("dayOfWeek")
                val start = o.getInt("startMinute")
                val end = o.getInt("endMinute")
                require(id > 0L) { "Schedule slot has invalid id." }
                require(subjectId in subjectIds) { "Schedule references missing subject ($subjectId)." }
                require(day in 1..7) { "Schedule has invalid day of week ($day)." }
                require(start in 0..1439 && end in 1..1440 && end > start) { "Schedule has invalid times." }
                require(scheduleIds.add(id)) { "Duplicate schedule id ($id)." }
                schedules += ClassScheduleEntity(
                    id = id,
                    subjectId = subjectId,
                    dayOfWeek = day,
                    startMinute = start,
                    endMinute = end,
                    room = o.optString("room", "")
                )
            }

            val recordsArr = root.getJSONArray("attendanceRecords")
            val records = mutableListOf<AttendanceRecordEntity>()
            val recordIds = mutableSetOf<Long>()
            val seenDateSchedule = mutableSetOf<Pair<String, Long>>()
            for (i in 0 until recordsArr.length()) {
                val o = recordsArr.getJSONObject(i)
                val id = o.getLong("id")
                val subjectId = o.getLong("subjectId")
                val scheduleId = if (o.isNull("scheduleId")) null else o.getLong("scheduleId").takeIf { it in scheduleIds }
                val date = o.getString("date")
                LocalDate.parse(date) // throws if invalid ISO date
                val status = AttendanceStatus.valueOf(o.getString("status"))
                require(id > 0L) { "Attendance record has invalid id." }
                require(subjectId in subjectIds) { "Attendance record references missing subject ($subjectId)." }
                require(recordIds.add(id)) { "Duplicate attendance record id ($id)." }
                if (scheduleId != null) {
                    require(seenDateSchedule.add(date to scheduleId)) { "Duplicate record for $date / slot $scheduleId." }
                }
                records += AttendanceRecordEntity(
                    id = id,
                    subjectId = subjectId,
                    scheduleId = scheduleId,
                    date = date,
                    startMinute = o.getInt("startMinute").coerceIn(0, 1439),
                    status = status,
                    note = o.optString("note", ""),
                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                )
            }

            val holidaysArr = root.getJSONArray("holidays")
            val holidays = mutableListOf<HolidayEntity>()
            val holidayDates = mutableSetOf<String>()
            for (i in 0 until holidaysArr.length()) {
                val o = holidaysArr.getJSONObject(i)
                val date = o.getString("date")
                LocalDate.parse(date)
                if (holidayDates.add(date)) {
                    holidays += HolidayEntity(date = date, title = o.optString("title", "Holiday"))
                }
            }

            val marksArr = root.getJSONArray("testMarks")
            val marks = mutableListOf<TestMarkEntity>()
            for (i in 0 until marksArr.length()) {
                val o = marksArr.getJSONObject(i)
                val id = o.getLong("id")
                val subjectId = o.getLong("subjectId")
                val obtained = o.getDouble("obtainedMarks")
                val max = o.getDouble("maxMarks")
                val date = o.getString("date")
                LocalDate.parse(date)
                require(id > 0L && subjectId in subjectIds) { "Test mark references missing subject." }
                require(max > 0.0 && obtained >= 0.0 && obtained <= max) { "Test mark has invalid score range." }
                marks += TestMarkEntity(
                    id = id,
                    subjectId = subjectId,
                    title = o.getString("title").trim(),
                    obtainedMarks = obtained,
                    maxMarks = max,
                    date = date,
                    notes = o.optString("notes", ""),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }

            val examsArr = root.optJSONArray("exams") ?: JSONArray()
            val exams = mutableListOf<ExamEntity>()
            for (i in 0 until examsArr.length()) {
                val o = examsArr.getJSONObject(i)
                val id = o.getLong("id")
                val subjectId = if (o.isNull("subjectId")) null else o.getLong("subjectId").takeIf { it in subjectIds }
                val date = o.getString("date")
                LocalDate.parse(date)
                val timeMin = o.getInt("timeMinute")
                require(id > 0L && timeMin in 0..1439) { "Exam has invalid id or time." }
                exams += ExamEntity(
                    id = id,
                    subjectId = subjectId,
                    title = o.getString("title").trim(),
                    date = date,
                    timeMinute = timeMin,
                    room = o.optString("room", ""),
                    notes = o.optString("notes", ""),
                    reminderEnabled = o.optBoolean("reminderEnabled", true),
                    reminderDaysBefore = o.optInt("reminderDaysBefore", 1).coerceIn(0, 30),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }

            val assignmentsArr = root.optJSONArray("assignments") ?: JSONArray()
            val assignments = mutableListOf<AssignmentEntity>()
            for (i in 0 until assignmentsArr.length()) {
                val o = assignmentsArr.getJSONObject(i)
                val id = o.getLong("id")
                val subjectId = if (o.isNull("subjectId")) null else o.getLong("subjectId").takeIf { it in subjectIds }
                val dueDate = o.getString("dueDate")
                LocalDate.parse(dueDate)
                val dueTimeMin = o.getInt("dueTimeMinute")
                require(id > 0L && dueTimeMin in 0..1439) { "Assignment has invalid id or time." }
                assignments += AssignmentEntity(
                    id = id,
                    subjectId = subjectId,
                    title = o.getString("title").trim(),
                    dueDate = dueDate,
                    dueTimeMinute = dueTimeMin,
                    notes = o.optString("notes", ""),
                    isCompleted = o.optBoolean("isCompleted", false),
                    reminderEnabled = o.optBoolean("reminderEnabled", true),
                    reminderDaysBefore = o.optInt("reminderDaysBefore", 1).coerceIn(0, 30),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }

            BackupParseResult.Valid(
                BackupPayload(
                    exportedAt = exportedAt,
                    settings = settings,
                    subjects = subjects,
                    schedules = schedules,
                    attendanceRecords = records,
                    holidays = holidays,
                    testMarks = marks,
                    exams = exams,
                    assignments = assignments
                )
            )
        } catch (t: Throwable) {
            BackupParseResult.Invalid("Backup validation failed: ${t.message ?: "corrupted data"}.")
        }
    }
}

class BackupManager(
    private val database: PresentlyDatabase,
    private val onDataRestored: suspend () -> Unit
) {
    suspend fun exportJson(): String {
        val settings = database.settingsDao().getSettings() ?: AppSettingsEntity()
        val subjectsWithSchedules = database.subjectDao().observeSubjectsWithSchedules().first()
        val subjects = subjectsWithSchedules.map { it.subject }
        val schedules = subjectsWithSchedules.flatMap { it.schedules }
        val records = database.attendanceDao().observeAllRecords().first()
        val holidays = database.attendanceDao().observeAllHolidays().first()
        val marks = database.testMarkDao().observeAllMarks().first()
        val exams = database.examDao().observeAllExams().first()
        val assignments = database.assignmentDao().observeAllAssignments().first()

        val payload = BackupPayload(
            exportedAt = Instant.now().toString(),
            settings = settings,
            subjects = subjects,
            schedules = schedules,
            attendanceRecords = records,
            holidays = holidays,
            testMarks = marks,
            exams = exams,
            assignments = assignments
        )
        return BackupSerializer.encode(payload)
    }

    suspend fun restoreFromPayload(payload: BackupPayload) {
        database.withTransaction {
            val sqlDb = database.openHelper.writableDatabase
            // Clear in FK-safe order
            sqlDb.execSQL("DELETE FROM attendance_records")
            sqlDb.execSQL("DELETE FROM test_marks")
            sqlDb.execSQL("DELETE FROM exams")
            sqlDb.execSQL("DELETE FROM assignments")
            sqlDb.execSQL("DELETE FROM class_schedules")
            sqlDb.execSQL("DELETE FROM holidays")
            sqlDb.execSQL("DELETE FROM subjects")
            sqlDb.execSQL("DELETE FROM app_settings")

            database.settingsDao().upsertSettings(payload.settings)
            payload.subjects.forEach { database.subjectDao().insertSubject(it) }
            if (payload.schedules.isNotEmpty()) {
                database.subjectDao().insertSchedules(payload.schedules)
            }
            payload.attendanceRecords.forEach { database.attendanceDao().insertRecord(it) }
            payload.holidays.forEach { database.attendanceDao().upsertHoliday(it) }
            payload.testMarks.forEach { database.testMarkDao().insertMark(it) }
            payload.exams.forEach { database.examDao().insertExam(it) }
            payload.assignments.forEach { database.assignmentDao().insertAssignment(it) }
        }
        onDataRestored()
    }
}
