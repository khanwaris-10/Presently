package com.example.presently.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "class_schedules",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["subjectId"]),
        Index(value = ["dayOfWeek", "startMinute"])
    ]
)
data class ClassScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectId: Long,
    /** ISO day of week: 1 = Monday .. 7 = Sunday. */
    val dayOfWeek: Int,
    /** Minutes since midnight (0..1439). */
    val startMinute: Int,
    /** Minutes since midnight (1..1440), strictly greater than [startMinute]. */
    val endMinute: Int,
    val room: String = ""
)
