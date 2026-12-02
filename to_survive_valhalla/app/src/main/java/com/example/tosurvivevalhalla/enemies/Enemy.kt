package com.example.tosurvivevalhalla.enemies

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Nepriateľ - Walking Tree (Chodiaci strom / mŕtvy pník).
 * V základe má 2 životy a po smrti dropuje skúsenostnú guličku s 1 XP.
 */
class Enemy(
    var x: Float = 0f,
    var y: Float = 0f,
    var hp: Int = 2,
    var maxHp: Int = 2,
    private val onDied: (Float, Float) -> Unit = { _, _ -> }
) {
    var speed: Float = 140f // Rýchlosť chôdze nepriateľa
    var radius: Float = 36f  // Kolízny polomer
    var isAlive: Boolean = true

    fun update(deltaTime: Float, targetX: Float, targetY: Float, playerRadius: Float = 40f) {
        if (!isAlive) return

        val dx = targetX - x
        val dy = targetY - y
        val distance = sqrt(dx * dx + dy * dy)
        val minDistance = playerRadius + radius

        if (distance > minDistance) {
            val angle = atan2(dy, dx)
            x += cos(angle) * speed * deltaTime
            y += sin(angle) * speed * deltaTime
        } else if (distance > 0f) {
            // Udržiavanie pozície okolo hrdinu (nebude stáť v/za modelom hrdinu)
            val overlap = minDistance - distance
            val angle = atan2(dy, dx)
            x -= cos(angle) * overlap
            y -= sin(angle) * overlap
        }
    }

    fun takeDamage(amount: Int) {
        if (!isAlive) return
        hp -= amount
        if (hp <= 0) {
            hp = 0
            isAlive = false
            onDied(x, y)
        }
    }
}
