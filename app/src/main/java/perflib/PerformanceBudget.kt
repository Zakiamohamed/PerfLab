package com.example.perfomance.perflib

data class BudgetResult(
    val metric: String,
    val value: Double,
    val limit: Double,
    val passed: Boolean
)

class PerformanceBudget(
    val minFps: Int = 50,
    val maxDroppedFrames: Int = 60,
    val maxHeapPercent: Int = 80,
    val maxMethodMs: Double = 300.0,
    val maxLatencyMs: Long = 300
) {
    fun checkFps(fps: Int) =
        BudgetResult("FPS", fps.toDouble(), minFps.toDouble(), fps >= minFps)

    fun checkDroppedFrames(dropped: Int) =
        BudgetResult("Dropped frames", dropped.toDouble(), maxDroppedFrames.toDouble(), dropped <= maxDroppedFrames)

    fun checkHeap(usedMb: Long, maxMb: Long): BudgetResult {
        val percent = if (maxMb > 0) usedMb * 100.0 / maxMb else 0.0
        return BudgetResult("Heap %", percent, maxHeapPercent.toDouble(), percent <= maxHeapPercent)
    }

    fun checkMethod(record: MethodRecord) =
        BudgetResult(record.name, record.durationMs, maxMethodMs, record.durationMs <= maxMethodMs)

    fun checkLatency(ms: Long) =
        BudgetResult("Latency", ms.toDouble(), maxLatencyMs.toDouble(), ms <= maxLatencyMs)
}