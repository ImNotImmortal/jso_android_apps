package com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss

import com.example.tosurvivevalhalla.player.Player
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Expandujúci prstenec runovej energie zo schopnosti bossa **Runarok** — **Seizmický kruh**.
 *
 * - Boss udrie oboma kamennými päsťami do zeme a vypustí kruhový prstenec, ktorého polomer
 *   sa plynulo rozširuje zo [startRadius] (`80 px`) na [endRadius] (`360 px`).
 * - Ak prstenec prejde cez hrdinu (kolízia so šírkou prstenca [ringHalfWidth] + polomer hrdinu),
 *   udelí jednorazovo [damage] (`5.0 HP`).
 */
class SeismicRingWave(
    val x: Float,
    val y: Float,
    val startRadius: Float = DEFAULT_START_RADIUS,
    val endRadius: Float = DEFAULT_END_RADIUS,
    val durationSeconds: Float = DEFAULT_DURATION_SECONDS,
    val ringHalfWidth: Float = DEFAULT_RING_HALF_WIDTH,
    val damage: Float = DEFAULT_DAMAGE,
) {
    companion object {
        const val DEFAULT_START_RADIUS: Float = 80f
        const val DEFAULT_END_RADIUS: Float = 360f
        const val DEFAULT_DURATION_SECONDS: Float = 1.15f
        const val DEFAULT_RING_HALF_WIDTH: Float = 22f
        const val DEFAULT_DAMAGE: Float = 5.0f
    }

    var elapsedSeconds: Float = 0f
        private set
    var currentRadius: Float = startRadius
        private set
    var hasHitPlayer: Boolean = false
        private set
    var isActive: Boolean = true

    /**
     * Priebeh šírenia vlny (`0f..1f`).
     */
    val progress: Float
        get() = if (durationSeconds <= 0f) {
            1f
        } else {
            (elapsedSeconds / durationSeconds).coerceIn(0f, 1f)
        }

    fun update(deltaTime: Float, player: Player) {
        if (!isActive || deltaTime <= 0f) return

        val prevRadius = currentRadius
        elapsedSeconds += deltaTime
        val p = progress
        currentRadius = startRadius + (endRadius - startRadius) * p

        if (!hasHitPlayer && !player.isDead) {
            val dx = player.x - x
            val dy = player.y - y
            val dist = sqrt((dx * dx) + (dy * dy))
            val margin = ringHalfWidth + player.radius
            val minSweep = minOf(prevRadius, currentRadius) - margin
            val maxSweep = maxOf(prevRadius, currentRadius) + margin
            if (dist in minSweep..maxSweep || abs(dist - currentRadius) <= margin) {
                hasHitPlayer = true
                player.takeDamage(damage)
            }
        }

        if (elapsedSeconds >= durationSeconds) {
            isActive = false
        }
    }
}
