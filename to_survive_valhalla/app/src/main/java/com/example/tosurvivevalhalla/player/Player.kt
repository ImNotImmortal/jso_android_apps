package com.example.tosurvivevalhalla.player

import kotlin.math.sqrt

/**
 * Trieda reprezentujúca hlavného hrdinu (vikingského bojovníka).
 * Obsahuje životy (HP), skúsenosti (XP), úroveň (Level), rýchlosť a pozíciu.
 */
class Player(
    var x: Float = 0f,
    var y: Float = 0f
) {
    var maxHp: Float = 100f
    var hp: Float = 100f
    val isDead: Boolean get() = hp <= 0f

    // Skúsenosti a úroveň hráča
    var xp: Int = 0
    var level: Int = 1
    var xpToNextLevel: Int = 5

    var maxSpeed: Float = 520f
    var currentVelX: Float = 0f
    var currentVelY: Float = 0f

    var radius: Float = 40f

    var isFacingRight: Boolean = true
    var isMoving: Boolean = false

    fun takeDamage(amount: Float) {
        if (isDead) return
        hp = (hp - amount).coerceAtLeast(0f)
    }

    fun addXp(amount: Int) {
        xp += amount
        while (xp >= xpToNextLevel) {
            xp -= xpToNextLevel
            level += 1
            xpToNextLevel += 5 // Zvýšenie požiadavky na XP pre ďalšiu úroveň
        }
    }

    fun reset() {
        hp = maxHp
        xp = 0
        level = 1
        xpToNextLevel = 5
        currentVelX = 0f
        currentVelY = 0f
        isFacingRight = true
        isMoving = false
    }

    fun update(deltaTime: Float, inputX: Float, inputY: Float, screenWidth: Int, screenHeight: Int) {
        val inputMagnitude = sqrt(inputX * inputX + inputY * inputY)

        if (inputMagnitude > 0.05f) {
            isMoving = true

            val targetVelX = inputX * maxSpeed
            val targetVelY = inputY * maxSpeed

            val accel = 60f
            val factor = (accel * deltaTime).coerceAtMost(1f)
            currentVelX += (targetVelX - currentVelX) * factor
            currentVelY += (targetVelY - currentVelY) * factor

            if (inputX > 0.05f) {
                isFacingRight = true
            } else if (inputX < -0.05f) {
                isFacingRight = false
            }
        } else {
            isMoving = false

            val decel = 60f
            val factor = (decel * deltaTime).coerceAtMost(1f)
            currentVelX += (0f - currentVelX) * factor
            currentVelY += (0f - currentVelY) * factor

            if (sqrt(currentVelX * currentVelX + currentVelY * currentVelY) < 5f) {
                currentVelX = 0f
                currentVelY = 0f
            }
        }

        x += currentVelX * deltaTime
        y += currentVelY * deltaTime

        val margin = radius + 20f
        if (screenWidth > 0 && screenHeight > 0) {
            if (x < margin) {
                x = margin
                currentVelX = 0f
            }
            if (x > screenWidth - margin) {
                x = screenWidth - margin
                currentVelX = 0f
            }
            if (y < margin + 180f) {
                y = margin + 180f
                currentVelY = 0f
            }
            if (y > screenHeight - margin) {
                y = screenHeight - margin
                currentVelY = 0f
            }
        }
    }
}
