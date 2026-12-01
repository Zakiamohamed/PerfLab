package com.example.perfomance

import com.example.perfomance.perflib.MethodProfiler
import com.example.perfomance.perflib.MethodRecord
import com.example.perfomance.perflib.NetworkAnalyzer
import com.example.perfomance.perflib.PerformanceBudget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PerformanceBudgetTest {

    private val budget = PerformanceBudget()

    @Test
    fun fps_belowMinimum_fails() {
        assertFalse(budget.checkFps(30).passed)
    }

    @Test
    fun fps_atOrAboveMinimum_passes() {
        assertTrue(budget.checkFps(60).passed)
    }

    @Test
    fun droppedFrames_overLimit_fails() {
        assertFalse(budget.checkDroppedFrames(100).passed)
    }

    @Test
    fun heap_over80Percent_fails() {
        assertFalse(budget.checkHeap(160, 192).passed)
    }

    @Test
    fun heap_under80Percent_passes() {
        assertTrue(budget.checkHeap(10, 192).passed)
    }

    @Test
    fun method_slowRecord_fails() {
        assertFalse(budget.checkMethod(MethodRecord("slow", 500.0)).passed)
    }

    @Test
    fun latency_overLimit_fails() {
        assertFalse(budget.checkLatency(450).passed)
    }

    @Test
    fun networkAnalyzer_startsEmpty() {
        val analyzer = NetworkAnalyzer()
        assertTrue(analyzer.records.isEmpty())
        assertEquals(0L, analyzer.averageLatencyMs())
    }

    // Automated performance test: fails if sorting goes over budget
    @Test
    fun sorting100kNumbers_staysWithinBudget() {
        val profiler = MethodProfiler()
        profiler.measure("sort 100k") { List(100_000) { Random.nextInt() }.sorted() }
        val result = budget.checkMethod(profiler.records.first())
        assertTrue("Took ${result.value} ms", result.passed)
    }
}