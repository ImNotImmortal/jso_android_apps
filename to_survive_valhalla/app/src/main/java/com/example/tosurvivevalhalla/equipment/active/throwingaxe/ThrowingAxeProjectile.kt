package com.example.tosurvivevalhalla.equipment.active.throwingaxe

import kotlin.math.sqrt

enum class ThrowingAxeState {
    FORWARD,   // Let dopredu smerom k cieľu
    RETURNING  // Návrat späť k hrdinovi
}

class ThrowingAxeProjectile(
    var x: Float,
    var y: Float,
    var dirX: Float,
    var dirY: Float,
    var speed: Float = 500f,
    var damage: Int = 2,
    val maxFlyDistance: Float = 450f,
    val isCrit: Boolean = false
) {
    var radius: Float = 28f
    var state: ThrowingAxeState = ThrowingAxeState.FORWARD
    private var distanceTraveled: Float = 0f
    var rotationAngle: Float = 0f
    var isActive: Boolean = true
    val hitEnemies: MutableSet<Any> = mutableSetOf()

    fun update(
        deltaTime: Float,
        playerX: Float,
        playerY: Float,
        playerRadius: Float = 40f
    ) {
        if (!isActive) return

        rotationAngle = (rotationAngle + 800f * deltaTime) % 360f

        when (state) {
            ThrowingAxeState.FORWARD -> {
                val step = speed * deltaTime
                x += dirX * step
                y += dirY * step
                distanceTraveled += step

                if (distanceTraveled >= maxFlyDistance) {
                    state = ThrowingAxeState.RETURNING
                    hitEnemies.clear()
                }
            }
            ThrowingAxeState.RETURNING -> {
                val dx = playerX - x
                val dy = playerY - y
                val distToPlayer = sqrt(dx * dx + dy * dy)

                val catchDist = playerRadius + radius
                if (distToPlayer <= catchDist || distToPlayer < 25f) {
                    isActive = false
                } else {
                    val returnSpeed = speed * 1.15f
                    val step = returnSpeed * deltaTime
                    x += (dx / distToPlayer) * step
                    y += (dy / distToPlayer) * step
                }
            }
        }
    }
}
