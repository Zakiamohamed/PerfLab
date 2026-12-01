package com.example.perfomance.perflib

import android.os.Trace

data class MethodRecord(val name: String, val durationMs: Double)

class MethodProfiler {
    private val list = mutableListOf<MethodRecord>()

    val records: List<MethodRecord>
        get() = synchronized(list) { list.toList() }

    private fun beginTrace(name: String) {
        try { Trace.beginSection(name.take(127)) } catch (_: Throwable) { }
    }

    private fun endTrace() {
        try { Trace.endSection() } catch (_: Throwable) { }
    }

    fun <T> measure(name: String, block: () -> T): T {
        beginTrace(name)
        val start = System.nanoTime()
        try {
            return block()
        } finally {
            val ms = (System.nanoTime() - start) / 1_000_000.0
            endTrace()
            synchronized(list) { list.add(MethodRecord(name, ms)) }
        }
    }
}