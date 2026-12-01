package com.example.perfomance

import com.example.perfomance.perflib.MethodProfiler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MethodProfilerTest {

    @Test
    fun measure_returnsBlockResult() {
        val profiler = MethodProfiler()
        val result = profiler.measure("add") { 2 + 3 }
        assertEquals(5, result)
    }

    @Test
    fun measure_recordsNameAndDuration() {
        val profiler = MethodProfiler()
        profiler.measure("sleep") { Thread.sleep(50) }
        val record = profiler.records.first()
        assertEquals("sleep", record.name)
        assertTrue(record.durationMs >= 40.0)
    }

    @Test
    fun measure_recordsEvenWhenBlockThrows() {
        val profiler = MethodProfiler()
        try {
            profiler.measure("boom") { throw IllegalStateException("fail") }
        } catch (_: IllegalStateException) {
        }
        assertEquals(1, profiler.records.size)
        assertEquals("boom", profiler.records.first().name)
    }
}