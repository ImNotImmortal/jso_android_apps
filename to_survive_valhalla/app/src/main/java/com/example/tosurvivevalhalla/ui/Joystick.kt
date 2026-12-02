package com.example.tosurvivevalhalla.ui

import android.graphics.Canvas
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Virtuálny joystick pre ovládanie pohybu postavy.
 * Sleduje ťah prsta v reálnom čase – pri ťahaní posúva svoj stred,
 * takže zmena smeru ťahu okamžite reaguje v reálnom čase bez ohľadu na prvé miesto dotyku.
 */
class Joystick {

    var centerX: Float = 0f
    var centerY: Float = 0f
    var knobX: Float = 0f
    var knobY: Float = 0f

    val baseRadius: Float = 110f
    private val deadZone: Float = 6f

    var moveX: Float = 0f
    var moveY: Float = 0f
    var isActive: Boolean = false
    var showVisuals: Boolean = false

    fun onTouchDown(x: Float, y: Float) {
        centerX = x
        centerY = y
        knobX = x
        knobY = y
        isActive = true
        moveX = 0f
        moveY = 0f
    }

    fun onTouchMove(x: Float, y: Float) {
        if (!isActive) return

        var dx = x - centerX
        var dy = y - centerY
        var distance = sqrt(dx * dx + dy * dy)

        // Ak prst presiahne polomer, stred sa dynamicky posunie za prstom.
        // Vďaka tomu každá zmena smeru ťahu prsta okamžite reaguje v reálnom čase.
        if (distance > baseRadius) {
            val angle = atan2(dy, dx)
            centerX = x - cos(angle) * baseRadius
            centerY = y - sin(angle) * baseRadius
            dx = x - centerX
            dy = y - centerY
            distance = baseRadius
        }

        if (distance < deadZone) {
            moveX = 0f
            moveY = 0f
            knobX = centerX
            knobY = centerY
            return
        }

        val angle = atan2(dy, dx)
        val rawMagnitude = (distance - deadZone) / (baseRadius - deadZone)
        val magnitude = (0.5f + rawMagnitude * 0.5f).coerceAtMost(1.0f)

        moveX = cos(angle) * magnitude
        moveY = sin(angle) * magnitude

        knobX = x
        knobY = y
    }

    fun onTouchUp() {
        isActive = false
        moveX = 0f
        moveY = 0f
        knobX = centerX
        knobY = centerY
    }

    fun render(canvas: Canvas) {
        if (!showVisuals || !isActive) return
    }
}
