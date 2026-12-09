package com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadhuntsmanboss

import com.example.tosurvivevalhalla.player.Player

/**
 * Zóna dopadu 3. schopnosti bossa **Dread Huntsman** — **Dážď kostných šípov**.
 *
 * - Boss vystrelí salvu do vzduchu a na zemi pri hráčovi vyznačí výstražný kruh ([radius] = `110 px`).
 * - Po uplynutí [warningDurationSeconds] (`1.0 s`) dopadne do kruhu salva kostných šípov a ak sa
 *   hrdina v momente dopadu nachádza v kruhu, utrpí [damage] (`6.0 HP`).
 * - Po dopade zostane zóna ešte krátko aktívna ([impactVisualDurationSeconds]) pre vizuál zapichnutých šípov.
 */
class BoneArrowRainZone(
    val x: Float,
    val y: Float,
    val radius: Float = DEFAULT_RADIUS,
    val warningDurationSeconds: Float = DEFAULT_WARNING_SECONDS,
    val damage: Float = DEFAULT_DAMAGE,
    val impactVisualDurationSeconds: Float = DEFAULT_IMPACT_VISUAL_SECONDS,
) {
    companion object {
        const val DEFAULT_RADIUS: Float = 110f
        const val DEFAULT_WARNING_SECONDS: Float = 1.0f
        const val DEFAULT_DAMAGE: Float = 6.0f
        const val DEFAULT_IMPACT_VISUAL_SECONDS: Float = 0.50f
    }

    var elapsedSeconds: Float = 0f
        private set
    var hasImpacted: Boolean = false
        private set
    var impactElapsedSeconds: Float = 0f
        private set
    var isActive: Boolean = true

    /**
     * Priebeh varovania pred dopadom (`0f..1f`).
     */
    val warningProgress: Float
        get() = if (warningDurationSeconds <= 0f) {
            1f
        } else {
            (elapsedSeconds / warningDurationSeconds).coerceIn(0f, 1f)
        }

    /**
     * Priebeh doznievania po dopade (`0f..1f`).
     */
    val impactProgress: Float
        get() = if (!hasImpacted || impactVisualDurationSeconds <= 0f) {
            0f
        } else {
            (impactElapsedSeconds / impactVisualDurationSeconds).coerceIn(0f, 1f)
        }

    fun update(deltaTime: Float, player: Player) {
        if (!isActive || deltaTime <= 0f) return

        if (!hasImpacted) {
            elapsedSeconds += deltaTime
            if (elapsedSeconds >= warningDurationSeconds) {
                hasImpacted = true
                impactElapsedSeconds = (elapsedSeconds - warningDurationSeconds).coerceAtLeast(0f)
                applyImpactDamage(player)
                if (impactElapsedSeconds >= impactVisualDurationSeconds) {
                    isActive = false
                }
            }
        } else {
            impactElapsedSeconds += deltaTime
            if (impactElapsedSeconds >= impactVisualDurationSeconds) {
                isActive = false
            }
        }
    }

    private fun applyImpactDamage(player: Player) {
        if (player.isDead) return
        val dx = player.x - x
        val dy = player.y - y
        val hitDist = radius + player.radius
        if ((dx * dx) + (dy * dy) <= hitDist * hitDist) {
            player.takeDamage(damage)
        }
    }
}
