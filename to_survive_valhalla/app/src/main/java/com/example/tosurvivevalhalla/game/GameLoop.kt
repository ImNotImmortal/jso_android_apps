package com.example.tosurvivevalhalla.game

import android.view.Choreographer

/**
 * Herný cyklus riadený pomocou Android Choreographer API.
 * Poskytuje presný Delta Time medzi snímkami.
 */
class GameLoop(private val onTick: (deltaTime: Float) -> Unit) : Choreographer.FrameCallback {
    private var isRunning = false
    private var lastFrameTimeNanos: Long = 0L

    fun start() {
        if (!isRunning) {
            isRunning = true
            lastFrameTimeNanos = 0L
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun stop() {
        if (isRunning) {
            isRunning = false
            Choreographer.getInstance().removeFrameCallback(this)
        }
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!isRunning) return

        if (lastFrameTimeNanos != 0L) {
            val nanoDelta = frameTimeNanos - lastFrameTimeNanos
            var deltaTime = nanoDelta / 1_000_000_000f

            // Ochrana pred veľkým skokom delta time
            if (deltaTime > 0.05f) {
                deltaTime = 0.05f
            }

            onTick(deltaTime)
        }

        lastFrameTimeNanos = frameTimeNanos
        Choreographer.getInstance().postFrameCallback(this)
    }
}
