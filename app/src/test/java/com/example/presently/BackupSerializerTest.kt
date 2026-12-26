package com.example.presently

import com.example.presently.data.local.entity.AppSettingsEntity
import com.example.presently.data.local.entity.AssignmentEntity
import com.example.presently.data.local.entity.AttendanceRecordEntity
import com.example.presently.data.local.entity.AttendanceStatus
import com.example.presently.data.local.entity.ClassScheduleEntity
import com.example.presently.data.local.entity.ExamEntity
import com.example.presently.data.local.entity.HolidayEntity
import com.example.presently.data.local.entity.SubjectEntity
import com.example.presently.data.local.entity.TestMarkEntity
import com.example.presently.export.BackupParseResult
import com.example.presently.export.BackupPayload
import com.example.presently.export.BackupSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupSerializerTest {

    @Test
    fun roundTripEncodeAndValidateSucceeds() {
        val payload = BackupPayload(
            exportedAt = "2026-12-26T12:00:00Z",
            settings = AppSettingsEntity(targetAttendancePercent = 80, morningNotificationMinute = 420),
            subjects = listOf(SubjectEntity(id = 1L, name = "Algorithms", code = "CS301", colorHex = 0xFF5EF2D6L)),
            schedules = listOf(ClassScheduleEntity(id = 10L, subjectId = 1L, dayOfWeek = 1, startMinute = 540, endMinute = 600, room = "A101")),
            attendanceRecords = listOf(AttendanceRecordEntity(id = 100L, subjectId = 1L, scheduleId = 10L, date = "2026-12-21", startMinute = 540, status = AttendanceStatus.PRESENT)),
            holidays = listOf(HolidayEntity(date = "2026-12-25", title = "Winter Break")),
            testMarks = listOf(TestMarkEntity(id = 50L, subjectId = 1L, title = "Quiz 1", obtainedMarks = 18.0, maxMarks = 20.0, date = "2026-12-20")),
            exams = listOf(ExamEntity(id = 70L, subjectId = 1L, title = "Midterm", date = "2027-01-10", timeMinute = 540)),
            assignments = listOf(AssignmentEntity(id = 80L, subjectId = 1L, title = "Problem Set 1", dueDate = "2027-01-05", dueTimeMinute = 1080))
        )

        val json = BackupSerializer.encode(payload)
        val parsed = BackupSerializer.parseAndValidate(json)
        assertTrue(parsed is BackupParseResult.Valid)
        val valid = (parsed as BackupParseResult.Valid).payload
        assertEquals(80, valid.settings.targetAttendancePercent)
        assertEquals(1, valid.subjects.size)
        assertEquals(1, valid.schedules.size)
        assertEquals(1, valid.attendanceRecords.size)
        assertEquals(1, valid.holidays.size)
        assertEquals(1, valid.testMarks.size)
        assertEquals(1, valid.exams.size)
        assertEquals(1, valid.assignments.size)
    }

    @Test
    fun rejectsMalformedJsonAndWrongAppSignature() {
        assertTrue(BackupSerializer.parseAndValidate("") is BackupParseResult.Invalid)
        assertTrue(BackupSerializer.parseAndValidate("not json at all") is BackupParseResult.Invalid)
        assertTrue(
            BackupSerializer.parseAndValidate("""{"app":"OtherApp","schemaVersion":1}""")
                is BackupParseResult.Invalid
        )
        assertTrue(
            BackupSerializer.parseAndValidate("""{"app":"Presently","schemaVersion":99}""")
                is BackupParseResult.Invalid
        )
    }

    @Test
    fun rejectsDanglingSubjectReference() {
        val invalid = """
            {
              "app": "Presently",
              "schemaVersion": 1,
              "exportedAt": "2026-12-26T12:00:00Z",
              "settings": {
                "targetAttendancePercent": 75,
                "morningNotificationEnabled": true,
                "morningNotificationMinute": 450,
                "classNotificationEnabled": true
              },
              "subjects": [],
              "classSchedules": [
                {"id": 1, "subjectId": 999, "dayOfWeek": 1, "startMinute": 540, "endMinute": 600, "room": ""}
              ],
              "attendanceRecords": [],
              "holidays": [],
              "testMarks": []
            }
        """.trimIndent()
        assertTrue(BackupSerializer.parseAndValidate(invalid) is BackupParseResult.Invalid)
    }
}
