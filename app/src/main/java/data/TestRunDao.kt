package com.example.perfomance.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TestRunDao {
    @Insert
    suspend fun insert(run: TestRun)

    @Query("SELECT * FROM test_runs ORDER BY timestamp DESC")
    fun getAll(): Flow<List<TestRun>>

    @Query("DELETE FROM test_runs")
    suspend fun clear()
}