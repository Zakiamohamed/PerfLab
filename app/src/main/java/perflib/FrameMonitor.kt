package com.example.perfomance.perflib

import android.view.Choreographer

class FrameMonitor {
    private var lastNanos = 0L
    var droppedFrames = 0
        private set
    var fps = 0
        private set
    private var frameCount = 0
    private var windowStart = 0L
    private var running = false

    private val callback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (lastNanos != 0L) {
                val deltaMs = (frameTimeNanos - lastNanos) / 1_000_000.0
                if (deltaMs > 16.7 * 1.5) droppedFrames++
            }
            lastNanos = frameTimeNanos
            frameCount++
            if (windowStart == 0L) windowStart = frameTimeNanos
            if (frameTimeNanos - windowStart >= 1_000_000_000L) {
                fps = frameCount
                frameCount = 0
                windowStart = frameTimeNanos
            }
            if (running) Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun start() {
        running = true
        Choreographer.getInstance().postFrameCallback(callback)
    }

    fun stop() {
        running = false
        lastNanos = 0L
    }
}