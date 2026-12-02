package com.example.tosurvivevalhalla.weapons

import com.example.tosurvivevalhalla.enemies.Enemy
import kotlin.math.sqrt

/**
 * Zbraň Luk. Automaticky strieľa (zvýšená kadencia na 1.5 útokov za sekundu)
 * a zameriava najbližšieho nepriateľa (sekundárne s najnižším HP).
 */
class Bow {

    val arrows: MutableList<Arrow> = mutableListOf()

    private var fireTimer: Float = 0f
    var shotsPerSecond: Float = 1f // Kadencia 1 výstrel za sekundu
    val fireCooldown: Float get() = 1f / shotsPerSecond

    fun update(
        deltaTime: Float,
        playerX: Float,
        playerY: Float,
        enemies: List<Enemy>,
        screenWidth: Int,
        screenHeight: Int
    ) {
        // 1. Časovač streľby (1.5 výstrelu za sekundu)
        fireTimer += deltaTime
        if (fireTimer >= fireCooldown) {
            fireTimer = 0f

            val target = findTargetEnemy(playerX, playerY, enemies)
            if (target != null) {
                shootArrowAt(playerX, playerY, target)
            }
        }

        // 2. Aktualizácia letiacich šípov a kolízie
        val iterator = arrows.iterator()
        while (iterator.hasNext()) {
            val arrow = iterator.next()
            if (!arrow.isActive) {
                iterator.remove()
                continue
            }

            arrow.update(deltaTime, screenWidth, screenHeight)

            // Detekcia zásahu nepriateľa
            for (enemy in enemies) {
                if (!enemy.isAlive) continue

                val dx = enemy.x - arrow.x
                val dy = enemy.y - arrow.y
                val distSq = dx * dx + dy * dy
                val hitDist = enemy.radius + arrow.radius

                if (distSq <= hitDist * hitDist) {
                    enemy.takeDamage(arrow.damage)
                    arrow.isActive = false
                    break
                }
            }
        }
    }

    private fun findTargetEnemy(playerX: Float, playerY: Float, enemies: List<Enemy>): Enemy? {
        val aliveEnemies = enemies.filter { it.isAlive }
        if (aliveEnemies.isEmpty()) return null

        return aliveEnemies.minWithOrNull(
            compareBy(
                { (it.x - playerX) * (it.x - playerX) + (it.y - playerY) * (it.y - playerY) },
                { it.hp }
            )
        )
    }

    private fun shootArrowAt(playerX: Float, playerY: Float, target: Enemy) {
        val dx = target.x - playerX
        val dy = target.y - playerY
        val len = sqrt(dx * dx + dy * dy)

        if (len > 0f) {
            val dirX = dx / len
            val dirY = dy / len
            arrows.add(Arrow(playerX, playerY, dirX, dirY))
        }
    }

    fun reset() {
        arrows.clear()
        fireTimer = 0f
    }
}
