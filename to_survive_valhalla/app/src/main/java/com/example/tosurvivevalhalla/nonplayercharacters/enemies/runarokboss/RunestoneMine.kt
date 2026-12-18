package com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import com.example.tosurvivevalhalla.player.Player
import kotlin.math.roundToInt

/**
 * Položený svietiaci kamenný runový znak zo schopnosti bossa **Runarok** — **Runová mína**.
 *
 * - Po položení na zem zostáva uložená a odpočítava časovač [fuseDurationSeconds] (`10.0 s`).
 * - Vybuchne **okamžite pri stúpení hráča** na kamenný znak (vzdialenosť `<= triggerRadius + player.radius`)
 *   **alebo** automaticky po uplynutí `10.0 s`.
 * - Výbuch zasiahne oblasť s polomerom [explosionRadius] (`100 px`) a udelí [damage] (`6.0 HP`)
 *   **hráčovi aj všetkým živým nepriateľom** v dosahu explózie.
 * - Po výbuchu zostane mína krátko aktívna ([explosionVisualDurationSeconds]) pre efekt runovej explózie.
 */
class RunestoneMine(
    val x: Float,
    val y: Float,
    val fuseDurationSeconds: Float = DEFAULT_FUSE_DURATION_SECONDS,
    val triggerRadius: Float = DEFAULT_TRIGGER_RADIUS,
    val explosionRadius: Float = DEFAULT_EXPLOSION_RADIUS,
    val damage: Float = DEFAULT_DAMAGE,
    val explosionVisualDurationSeconds: Float = DEFAULT_EXPLOSION_VISUAL_SECONDS,
) {
    companion object {
        const val DEFAULT_FUSE_DURATION_SECONDS: Float = 10.0f
        const val DEFAULT_TRIGGER_RADIUS: Float = 40f
        const val DEFAULT_EXPLOSION_RADIUS: Float = 100f
        const val DEFAULT_DAMAGE: Float = 6.0f
        const val DEFAULT_EXPLOSION_VISUAL_SECONDS: Float = 0.45f
    }

    var elapsedSeconds: Float = 0f
        private set
    var hasExploded: Boolean = false
        private set
    var triggeredByPlayerStep: Boolean = false
        private set
    var explosionElapsedSeconds: Float = 0f
        private set
    var isActive: Boolean = true

    /**
     * Priebeh odpočtu rozbušky pred automatickým výbuchom (`0f..1f`).
     */
    val fuseProgress: Float
        get() = if (fuseDurationSeconds <= 0f) {
            1f
        } else {
            (elapsedSeconds / fuseDurationSeconds).coerceIn(0f, 1f)
        }

    /**
     * Priebeh doznievania vizuálneho efektu explózie (`0f..1f`).
     */
    val explosionProgress: Float
        get() = if (!hasExploded || explosionVisualDurationSeconds <= 0f) {
            0f
        } else {
            (explosionElapsedSeconds / explosionVisualDurationSeconds).coerceIn(0f, 1f)
        }

    fun update(
        deltaTime: Float,
        player: Player,
        enemies: List<Enemy> = emptyList(),
        onEnemyHit: ((Float, Float, Int, Boolean) -> Unit)? = null,
    ) {
        if (!isActive || deltaTime <= 0f) return

        if (!hasExploded) {
            elapsedSeconds += deltaTime

            val steppedOnMine = !player.isDead && isWithinRadius(player.x, player.y, player.radius, triggerRadius)
            if (steppedOnMine || elapsedSeconds >= fuseDurationSeconds) {
                hasExploded = true
                triggeredByPlayerStep = steppedOnMine
                explosionElapsedSeconds = if (steppedOnMine) {
                    0f
                } else {
                    (elapsedSeconds - fuseDurationSeconds).coerceAtLeast(0f)
                }
                applyExplosionDamage(player, enemies, onEnemyHit)
                if (explosionElapsedSeconds >= explosionVisualDurationSeconds) {
                    isActive = false
                }
            }
        } else {
            explosionElapsedSeconds += deltaTime
            if (explosionElapsedSeconds >= explosionVisualDurationSeconds) {
                isActive = false
            }
        }
    }

    private fun isWithinRadius(targetX: Float, targetY: Float, targetRadius: Float, checkRadius: Float): Boolean {
        val dx = targetX - x
        val dy = targetY - y
        val hitDist = checkRadius + targetRadius
        return (dx * dx) + (dy * dy) <= hitDist * hitDist
    }

    private fun applyExplosionDamage(
        player: Player,
        enemies: List<Enemy>,
        onEnemyHit: ((Float, Float, Int, Boolean) -> Unit)?,
    ) {
        if (!player.isDead && isWithinRadius(player.x, player.y, player.radius, explosionRadius)) {
            player.takeDamage(damage)
        }

        val enemyDamage = damage.roundToInt().coerceAtLeast(1)
        for (i in 0 until enemies.size) {
            val enemy = enemies[i]
            if (!enemy.isAlive) continue
            if (isWithinRadius(enemy.x, enemy.y, enemy.radius, explosionRadius)) {
                enemy.takeDamage(enemyDamage)
                onEnemyHit?.invoke(enemy.x, enemy.y, enemyDamage, false)
            }
        }
    }
}
