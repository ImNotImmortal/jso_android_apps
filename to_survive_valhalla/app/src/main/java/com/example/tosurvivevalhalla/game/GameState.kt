package com.example.tosurvivevalhalla.game

import com.example.tosurvivevalhalla.enemies.EnemySpawner
import com.example.tosurvivevalhalla.player.Player
import com.example.tosurvivevalhalla.progression.XpOrb
import com.example.tosurvivevalhalla.ui.Joystick
import com.example.tosurvivevalhalla.weapons.Bow
import kotlin.math.sqrt

/**
 * Udržiava stav celej hry - pozíciu hráča, joystick, nepriateľov, zbrane, skúsenosti (XP), HP, pauzu a Game Over.
 */
class GameState {
    var screenWidth: Int = 0
    var screenHeight: Int = 0

    val player = Player()
    val joystick = Joystick()
    val enemySpawner = EnemySpawner().apply {
        onEnemyDied = { deadX, deadY ->
            xpOrbs.add(XpOrb(deadX, deadY))
        }
    }
    val bow = Bow()

    val xpOrbs = mutableListOf<XpOrb>()

    var survivalTimeSeconds: Float = 0f
    var isPaused: Boolean = false
    var isGameOver: Boolean = false

    fun togglePause() {
        if (!isGameOver) {
            isPaused = !isPaused
            if (isPaused) {
                joystick.onTouchUp()
            }
        }
    }

    fun update(deltaTime: Float) {
        if (isPaused || isGameOver) return

        survivalTimeSeconds += deltaTime

        // 1. Aktualizácia pohybu hráča
        player.update(deltaTime, joystick.moveX, joystick.moveY, screenWidth, screenHeight)

        // 2. Aktualizácia nepriateľov a ich útoku na blízko (1 HP/s)
        enemySpawner.update(deltaTime, player.x, player.y, player.radius, screenWidth, screenHeight)

        val playerRadius = player.radius
        for (enemy in enemySpawner.enemies) {
            if (!enemy.isAlive) continue

            val dx = enemy.x - player.x
            val dy = enemy.y - player.y
            val distSq = dx * dx + dy * dy
            val hitDist = enemy.radius + playerRadius

            if (distSq <= hitDist * hitDist) {
                // Nepriateľ udeľuje 1 HP poškodenie za sekundu
                player.takeDamage(1f * deltaTime)
            }
        }

        // 3. Zber skúsenostných guličiek (XP Orbs) s magnetickým priťahovaním k hráčovi
        val orbIter = xpOrbs.iterator()
        while (orbIter.hasNext()) {
            val orb = orbIter.next()
            if (!orb.isActive) {
                orbIter.remove()
                continue
            }

            val dx = player.x - orb.x
            val dy = player.y - orb.y
            val distSq = dx * dx + dy * dy
            val collectDist = player.radius + orb.radius
            val magnetRadius = 350f // Dosah magnetu pre guličky skúseností

            if (distSq <= collectDist * collectDist) {
                player.addXp(1)
                orb.isActive = false
                orbIter.remove()
            } else if (distSq <= magnetRadius * magnetRadius) {
                val dist = sqrt(distSq)
                if (dist > 0f) {
                    val pullSpeed = 650f // Rýchlosť príťahu guličky k hráčovi
                    orb.x += (dx / dist) * pullSpeed * deltaTime
                    orb.y += (dy / dist) * pullSpeed * deltaTime
                }
            }
        }

        // 4. Kontrola konca hry (Prehra)
        if (player.isDead) {
            isGameOver = true
            isPaused = true
            joystick.onTouchUp()
            return
        }

        // 5. Aktualizácia zbraní (Luk)
        bow.update(deltaTime, player.x, player.y, enemySpawner.enemies, screenWidth, screenHeight)
    }

    fun reset() {
        survivalTimeSeconds = 0f
        isPaused = false
        isGameOver = false

        if (screenWidth > 0 && screenHeight > 0) {
            player.x = screenWidth / 2f
            player.y = screenHeight / 2f
        }
        player.reset()
        enemySpawner.reset()
        bow.reset()
        xpOrbs.clear()
        joystick.onTouchUp()
    }
}
