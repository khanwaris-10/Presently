package com.example.presently.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.presently.data.local.entity.AttendanceRecordEntity
import com.example.presently.data.local.entity.HolidayEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance_records ORDER BY date DESC, startMinute ASC")
    fun observeAllRecords(): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records WHERE date = :date ORDER BY startMinute ASC")
    fun observeRecordsForDate(date: String): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records WHERE subjectId = :subjectId ORDER BY date DESC, startMinute ASC")
    fun observeRecordsForSubject(subjectId: Long): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records WHERE date = :date AND scheduleId = :scheduleId LIMIT 1")
    suspend fun findByDateAndSchedule(date: String, scheduleId: Long): AttendanceRecordEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRecord(record: AttendanceRecordEntity): Long

    @Update
    suspend fun updateRecord(record: AttendanceRecordEntity)

    @Query("DELETE FROM attendance_records WHERE id = :recordId")
    suspend fun deleteRecordById(recordId: Long)

    @Transaction
    suspend fun upsertScheduledRecord(record: AttendanceRecordEntity): Long {
        val scheduleId = record.scheduleId
        val existing = if (scheduleId != null) {
            findByDateAndSchedule(record.date, scheduleId)
        } else {
            null
        }
        return if (existing != null) {
            updateRecord(
                existing.copy(
                    status = record.status,
                    note = record.note,
                    startMinute = record.startMinute,
                    updatedAt = System.currentTimeMillis()
                )
            )
            existing.id
        } else {
            insertRecord(record.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    @Query("SELECT * FROM holidays ORDER BY date ASC")
    fun observeAllHolidays(): Flow<List<HolidayEntity>>

    @Query("SELECT * FROM holidays WHERE date = :date LIMIT 1")
    fun observeHoliday(date: String): Flow<HolidayEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHoliday(holiday: HolidayEntity)

    @Query("DELETE FROM holidays WHERE date = :date")
    suspend fun deleteHoliday(date: String)
}
