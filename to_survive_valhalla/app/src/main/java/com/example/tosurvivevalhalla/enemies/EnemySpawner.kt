package com.example.tosurvivevalhalla.enemies

import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Spawner nepriateľov. Generuje Walking Tree (Chodiace stromy) mimo obrazovku s 2 HP.
 */
class EnemySpawner {

    val enemies: MutableList<Enemy> = mutableListOf()
    var onEnemyDied: ((Float, Float) -> Unit)? = null

    private var spawnTimer: Float = 0f
    var spawnInterval: Float = 1.0f // Interval spawnovania v sekundách

    fun update(
        deltaTime: Float,
        playerX: Float,
        playerY: Float,
        playerRadius: Float,
        screenWidth: Int,
        screenHeight: Int
    ) {
        if (screenWidth <= 0 || screenHeight <= 0) return

        // 1. Spawnovanie nových nepriateľov
        spawnTimer += deltaTime
        if (spawnTimer >= spawnInterval) {
            spawnTimer = 0f
            spawnEnemyOutsideScreen(screenWidth, screenHeight)
        }

        // 2. Pohyb nepriateľov k hráčovi
        val iterator = enemies.iterator()
        while (iterator.hasNext()) {
            val enemy = iterator.next()
            if (enemy.isAlive) {
                enemy.update(deltaTime, playerX, playerY, playerRadius)
            } else {
                iterator.remove()
            }
        }

        // 3. Separácia nepriateľov (zamedzenie prekrývaniu / stackovaniu)
        separateEnemies()
    }

    private fun separateEnemies() {
        val count = enemies.size
        for (i in 0 until count) {
            val a = enemies[i]
            if (!a.isAlive) continue

            for (j in i + 1 until count) {
                val b = enemies[j]
                if (!b.isAlive) continue

                val dx = b.x - a.x
                val dy = b.y - a.y
                val distSq = dx * dx + dy * dy
                val minDist = a.radius + b.radius

                if (distSq < minDist * minDist) {
                    val dist = sqrt(distSq)
                    if (dist > 0f) {
                        val overlap = (minDist - dist) * 0.5f
                        val nx = dx / dist
                        val ny = dy / dist

                        a.x -= nx * overlap
                        a.y -= ny * overlap
                        b.x += nx * overlap
                        b.y += ny * overlap
                    } else {
                        a.x -= 2f
                        b.x += 2f
                    }
                }
            }
        }
    }

    private fun spawnEnemyOutsideScreen(screenWidth: Int, screenHeight: Int) {
        val margin = 100f
        val side = Random.nextInt(4)

        val spawnX: Float
        val spawnY: Float

        when (side) {
            0 -> { // Horný okraj
                spawnX = Random.nextFloat() * screenWidth
                spawnY = -margin
            }
            1 -> { // Dolný okraj
                spawnX = Random.nextFloat() * screenWidth
                spawnY = screenHeight + margin
            }
            2 -> { // Ľavý okraj
                spawnX = -margin
                spawnY = Random.nextFloat() * screenHeight
            }
            else -> { // Pravý okraj
                spawnX = screenWidth + margin
                spawnY = Random.nextFloat() * screenHeight
            }
        }

        // Definícia Walking Tree s 2 HP
        val enemy = Enemy(x = spawnX, y = spawnY, hp = 2, maxHp = 2) { deadX, deadY ->
            onEnemyDied?.invoke(deadX, deadY)
        }
        enemies.add(enemy)
    }

    fun reset() {
        enemies.clear()
        spawnTimer = 0f
    }
}
