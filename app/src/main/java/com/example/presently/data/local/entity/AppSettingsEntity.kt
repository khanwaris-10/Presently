package com.example.presently.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey
    val id: Int = SINGLETON_ID,
    val targetAttendancePercent: Int = 75,
    val morningNotificationEnabled: Boolean = true,
    /** Minutes since midnight (default 7:30 AM = 450). */
    val morningNotificationMinute: Int = 450,
    val classNotificationEnabled: Boolean = true
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
