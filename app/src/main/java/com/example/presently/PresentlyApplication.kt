package com.example.presently

import android.app.Application
import com.example.presently.data.local.PresentlyDatabase
import com.example.presently.data.repository.PresentlyRepository
import com.example.presently.export.BackupManager
import com.example.presently.notifications.AlarmScheduler
import com.example.presently.notifications.NotificationChannels
import com.example.presently.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    val database: PresentlyDatabase by lazy {
        PresentlyDatabase.create(application)
    }

    val alarmScheduler: AlarmScheduler by lazy {
        AlarmScheduler(application, database)
    }

    val repository: PresentlyRepository by lazy {
        PresentlyRepository(
            subjectDao = database.subjectDao(),
            attendanceDao = database.attendanceDao(),
            settingsDao = database.settingsDao(),
            testMarkDao = database.testMarkDao(),
            examDao = database.examDao(),
            assignmentDao = database.assignmentDao(),
            onScheduleChanged = {
                alarmScheduler.rescheduleAll()
                WidgetUpdater.updateAll(application)
            },
            onAttendanceChanged = {
                WidgetUpdater.updateAll(application)
            }
        )
    }

    val backupManager: BackupManager by lazy {
        BackupManager(
            database = database,
            onDataRestored = {
                alarmScheduler.rescheduleAll()
                WidgetUpdater.updateAll(application)
            }
        )
    }
}

class PresentlyApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationChannels.createChannels(this)
        appScope.launch {
            container.alarmScheduler.rescheduleAll()
        }
    }
}
