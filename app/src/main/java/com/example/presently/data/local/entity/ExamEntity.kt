package com.example.presently.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exams",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["subjectId"]),
        Index(value = ["date", "timeMinute"])
    ]
)
data class ExamEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectId: Long? = null,
    val title: String,
    /** ISO-8601 date string, e.g. 2026-12-30. */
    val date: String,
    /** Minutes since midnight (0..1439). Default 9:00 AM. */
    val timeMinute: Int = 9 * 60,
    val room: String = "",
    val notes: String = "",
    val reminderEnabled: Boolean = true,
    /** 0 = same day (2h before), 1 = 1 day before (9 AM), 3, 7, etc. */
    val reminderDaysBefore: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)
