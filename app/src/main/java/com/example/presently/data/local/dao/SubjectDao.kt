package com.example.presently.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import com.example.presently.data.local.entity.ClassScheduleEntity
import com.example.presently.data.local.entity.SubjectEntity
import kotlinx.coroutines.flow.Flow

data class SubjectWithSchedulesRelation(
    @Embedded val subject: SubjectEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "subjectId"
    )
    val schedules: List<ClassScheduleEntity>
)

@Dao
interface SubjectDao {
    @Transaction
    @Query("SELECT * FROM subjects ORDER BY name COLLATE NOCASE ASC")
    fun observeSubjectsWithSchedules(): Flow<List<SubjectWithSchedulesRelation>>

    @Transaction
    @Query("SELECT * FROM subjects WHERE id = :subjectId LIMIT 1")
    fun observeSubjectWithSchedules(subjectId: Long): Flow<SubjectWithSchedulesRelation?>

    @Transaction
    @Query("SELECT * FROM subjects WHERE id = :subjectId LIMIT 1")
    suspend fun getSubjectWithSchedules(subjectId: Long): SubjectWithSchedulesRelation?

    @Query("SELECT * FROM class_schedules WHERE subjectId = :subjectId ORDER BY dayOfWeek ASC, startMinute ASC")
    suspend fun getSchedulesForSubject(subjectId: Long): List<ClassScheduleEntity>

    @Query("SELECT * FROM class_schedules ORDER BY dayOfWeek ASC, startMinute ASC")
    fun observeAllSchedules(): Flow<List<ClassScheduleEntity>>

    @Query("SELECT * FROM class_schedules WHERE dayOfWeek = :dayOfWeek ORDER BY startMinute ASC")
    fun observeSchedulesForDay(dayOfWeek: Int): Flow<List<ClassScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSubject(subject: SubjectEntity): Long

    @Update
    suspend fun updateSubject(subject: SubjectEntity)

    @Delete
    suspend fun deleteSubject(subject: SubjectEntity)

    @Query("DELETE FROM subjects WHERE id = :subjectId")
    suspend fun deleteSubjectById(subjectId: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSchedules(schedules: List<ClassScheduleEntity>)

    @Update
    suspend fun updateSchedules(schedules: List<ClassScheduleEntity>)

    @Query("DELETE FROM class_schedules WHERE id IN (:scheduleIds)")
    suspend fun deleteSchedulesByIds(scheduleIds: List<Long>)

    /**
     * Saves a subject and reconciles its schedule slots in place so unchanged
     * or edited slots retain their IDs (preserving AttendanceRecord references).
     */
    @Transaction
    suspend fun saveSubjectWithSchedules(
        subject: SubjectEntity,
        schedules: List<ClassScheduleEntity>
    ): Long {
        val subjectId = if (subject.id == 0L) {
            insertSubject(subject)
        } else {
            updateSubject(subject)
            subject.id
        }

        val existing = getSchedulesForSubject(subjectId)
        val existingIds = existing.map { it.id }.toSet()

        val toUpdate = schedules.filter { it.id != 0L && it.id in existingIds }
            .map { it.copy(subjectId = subjectId) }
        val keptIds = toUpdate.map { it.id }.toSet()
        val toDeleteIds = existing.filter { it.id !in keptIds }.map { it.id }
        val toInsert = schedules.filter { it.id == 0L || it.id !in existingIds }
            .map { it.copy(id = 0L, subjectId = subjectId) }

        if (toDeleteIds.isNotEmpty()) {
            deleteSchedulesByIds(toDeleteIds)
        }
        if (toUpdate.isNotEmpty()) {
            updateSchedules(toUpdate)
        }
        if (toInsert.isNotEmpty()) {
            insertSchedules(toInsert)
        }
        return subjectId
    }
}
