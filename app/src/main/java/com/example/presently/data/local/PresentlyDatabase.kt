package com.example.presently.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.presently.data.local.dao.AssignmentDao
import com.example.presently.data.local.dao.AttendanceDao
import com.example.presently.data.local.dao.ExamDao
import com.example.presently.data.local.dao.SettingsDao
import com.example.presently.data.local.dao.SubjectDao
import com.example.presently.data.local.dao.TestMarkDao
import com.example.presently.data.local.entity.AppSettingsEntity
import com.example.presently.data.local.entity.AssignmentEntity
import com.example.presently.data.local.entity.AttendanceRecordEntity
import com.example.presently.data.local.entity.ClassScheduleEntity
import com.example.presently.data.local.entity.ExamEntity
import com.example.presently.data.local.entity.HolidayEntity
import com.example.presently.data.local.entity.SubjectEntity
import com.example.presently.data.local.entity.TestMarkEntity

@Database(
    entities = [
        SubjectEntity::class,
        ClassScheduleEntity::class,
        AttendanceRecordEntity::class,
        HolidayEntity::class,
        AppSettingsEntity::class,
        TestMarkEntity::class,
        ExamEntity::class,
        AssignmentEntity::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class PresentlyDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun settingsDao(): SettingsDao
    abstract fun testMarkDao(): TestMarkDao
    abstract fun examDao(): ExamDao
    abstract fun assignmentDao(): AssignmentDao

    companion object {
        const val DATABASE_NAME = "presently.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `test_marks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `subjectId` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `obtainedMarks` REAL NOT NULL,
                        `maxMarks` REAL NOT NULL,
                        `date` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_test_marks_subjectId` ON `test_marks` (`subjectId`)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `exams` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `subjectId` INTEGER,
                        `title` TEXT NOT NULL,
                        `date` TEXT NOT NULL,
                        `timeMinute` INTEGER NOT NULL,
                        `room` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `reminderEnabled` INTEGER NOT NULL,
                        `reminderDaysBefore` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_exams_subjectId` ON `exams` (`subjectId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_exams_date_timeMinute` ON `exams` (`date`, `timeMinute`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `assignments` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `subjectId` INTEGER,
                        `title` TEXT NOT NULL,
                        `dueDate` TEXT NOT NULL,
                        `dueTimeMinute` INTEGER NOT NULL,
                        `notes` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `reminderEnabled` INTEGER NOT NULL,
                        `reminderDaysBefore` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_assignments_subjectId` ON `assignments` (`subjectId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_assignments_dueDate_dueTimeMinute` ON `assignments` (`dueDate`, `dueTimeMinute`)"
                )
            }
        }

        fun create(context: Context): PresentlyDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                PresentlyDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
        }
    }
}
