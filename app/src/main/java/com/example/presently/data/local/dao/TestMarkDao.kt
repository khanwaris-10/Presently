package com.example.presently.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.presently.data.local.entity.TestMarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TestMarkDao {
    @Query("SELECT * FROM test_marks ORDER BY date DESC, createdAt DESC")
    fun observeAllMarks(): Flow<List<TestMarkEntity>>

    @Query("SELECT * FROM test_marks WHERE subjectId = :subjectId ORDER BY date DESC, createdAt DESC")
    fun observeMarksForSubject(subjectId: Long): Flow<List<TestMarkEntity>>

    @Query("SELECT * FROM test_marks WHERE id = :id LIMIT 1")
    suspend fun getMarkById(id: Long): TestMarkEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMark(mark: TestMarkEntity): Long

    @Update
    suspend fun updateMark(mark: TestMarkEntity)

    @Query("DELETE FROM test_marks WHERE id = :id")
    suspend fun deleteMarkById(id: Long)
}
