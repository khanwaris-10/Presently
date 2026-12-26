package com.example.presently.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "attendance_records",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ClassScheduleEntity::class,
            parentColumns = ["id"],
            childColumns = ["scheduleId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["subjectId"]),
        Index(value = ["scheduleId"]),
        Index(value = ["date"]),
        Index(value = ["date", "scheduleId"], unique = true)
    ]
)
data class AttendanceRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectId: Long,
    val scheduleId: Long?,
    /** ISO-8601 date string, e.g. 2026-12-26. */
    val date: String,
    val startMinute: Int,
    val status: AttendanceStatus,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
