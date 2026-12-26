package com.example.presently.data.model

import com.example.presently.data.local.entity.AttendanceRecordEntity
import com.example.presently.data.local.entity.AttendanceStatus
import com.example.presently.data.local.entity.ClassScheduleEntity
import com.example.presently.data.local.entity.SubjectEntity

data class SubjectSummary(
    val subject: SubjectEntity,
    val schedules: List<ClassScheduleEntity>,
    val stats: AttendanceStats
) {
    val weeklyClassCount: Int get() = schedules.size
}

data class ScheduledClassItem(
    val schedule: ClassScheduleEntity,
    val subject: SubjectEntity,
    val record: AttendanceRecordEntity? = null
) {
    val status: AttendanceStatus? get() = record?.status
}

data class ScheduleDraft(
    val localKey: Long,
    val id: Long = 0L,
    val dayOfWeek: Int,
    val startMinute: Int,
    val endMinute: Int,
    val room: String = ""
)

sealed interface SaveSubjectResult {
    data class Success(val subjectId: Long) : SaveSubjectResult
    data class ValidationError(val message: String) : SaveSubjectResult
}
