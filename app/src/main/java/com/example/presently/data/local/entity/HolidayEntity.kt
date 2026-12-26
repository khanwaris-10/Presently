package com.example.presently.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "holidays")
data class HolidayEntity(
    /** ISO-8601 date string, e.g. 2026-12-26. */
    @PrimaryKey
    val date: String,
    val title: String = "Holiday"
)
