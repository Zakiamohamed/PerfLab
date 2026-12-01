package com.example.perfomance.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "test_runs")
data class TestRun(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val fps: Int,
    val droppedFrames: Int,
    val heapMb: Long,
    val heapPercent: Int,
    val slowestMethodMs: Double,
    val avgLatencyMs: Long,
    val violations: Int
)