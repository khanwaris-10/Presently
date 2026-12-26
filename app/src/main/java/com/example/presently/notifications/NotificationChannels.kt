package com.example.presently.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationChannels {
    const val CHANNEL_CLASS_REMINDERS = "class_reminders"
    const val CHANNEL_MORNING_DIGEST = "morning_digest"
    const val CHANNEL_DEADLINES = "deadline_reminders"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val classChannel = NotificationChannel(
            CHANNEL_CLASS_REMINDERS,
            "Class Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts at class time with Attended, Not attended, and Cancelled actions."
            enableVibration(true)
        }

        val morningChannel = NotificationChannel(
            CHANNEL_MORNING_DIGEST,
            "Morning Schedule",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily morning summary listing today's classes."
            enableVibration(false)
        }

        val deadlinesChannel = NotificationChannel(
            CHANNEL_DEADLINES,
            "Exams & Assignments",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Countdown alerts for upcoming exams and assignment deadlines."
            enableVibration(true)
        }

        manager.createNotificationChannels(listOf(classChannel, morningChannel, deadlinesChannel))
    }
}
