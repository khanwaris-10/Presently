package com.example.presently.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "assignments",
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
        Index(value = ["dueDate", "dueTimeMinute"])
    ]
)
data class AssignmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectId: Long? = null,
    val title: String,
    /** ISO-8601 date string, e.g. 2026-12-30. */
    val dueDate: String,
    /** Minutes since midnight (0..1439). Default 6:00 PM. */
    val dueTimeMinute: Int = 18 * 60,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val reminderEnabled: Boolean = true,
    /** 0 = same day (2h before), 1 = 1 day before (9 AM), 2, 3, 7, etc. */
    val reminderDaysBefore: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)
