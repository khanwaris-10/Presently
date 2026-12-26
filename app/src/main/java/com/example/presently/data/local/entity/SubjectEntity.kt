package com.example.presently.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val code: String = "",
    val colorHex: Long,
    val notes: String = "",
    val targetPercent: Int? = null,
    val createdAt: Long = System.currentTimeMillis()
)
