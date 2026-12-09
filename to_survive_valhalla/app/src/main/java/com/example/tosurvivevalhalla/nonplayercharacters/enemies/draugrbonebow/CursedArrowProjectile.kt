package com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow

import com.example.tosurvivevalhalla.player.Player
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Prekliaty kostený šíp vystrelený nepriateľom [DraugrBonebow] alebo bossom `DreadHuntsmanBoss`.
 *
 * - Letí v priamej línii smerom, ktorým mieril lukostrelec v momente výstrelu.
 * - Pri zásahu hrdinu udelí [damage] HP (predvolene `3.0 HP`). Ak [piercesPlayer] je `false`,
 *   po zásahu zanikne; ak je `true`, preletí cez hrdinu a pokračuje ďalej (bez opakovaného zásahu).
 * - Ak je [maxRange] konečné číslo, po jeho preletení sa bezpečne deaktivuje; pri
 *   `Float.POSITIVE_INFINITY` letí šíp do nekonečna.
 * - Ak je [leavesBurningTrail] nastavené na `true`, zanecháva za sebou horiacu zem ([CursedArrowFireTrail]).
 */
class CursedArrowProjectile(
    var x: Float,
    var y: Float,
    dirX: Float,
    dirY: Float,
    val speed: Float = DEFAULT_SPEED,
    val damage: Float = DEFAULT_DAMAGE,
    val radius: Float = DEFAULT_RADIUS,
    val maxRange: Float = DEFAULT_MAX_RANGE,
    val isBossProjectile: Boolean = false,
    val piercesPlayer: Boolean = false,
    val leavesBurningTrail: Boolean = false,
) {
    companion object {
        const val DEFAULT_SPEED: Float = 440f
        const val DEFAULT_DAMAGE: Float = 3.0f
        const val DEFAULT_RADIUS: Float = 12f
        const val DEFAULT_MAX_RANGE: Float = 950f
    }

    val dirX: Float
    val dirY: Float
    val angleRad: Float
    val angleDeg: Float

    var traveledDistance: Float = 0f
        private set
    var hasHitPlayer: Boolean = false
        private set
    var isActive: Boolean = true

    init {
        val len = sqrt(dirX * dirX + dirY * dirY)
        if (len > 0.0001f) {
            this.dirX = dirX / len
            this.dirY = dirY / len
        } else {
            this.dirX = 1f
            this.dirY = 0f
        }
        angleRad = atan2(this.dirY, this.dirX)
        angleDeg = (angleRad * 180.0 / PI).toFloat()
    }

    /**
     * Posunie projektil v smere letu a overí priebežnú kolíziu úsečky letu s kruhom hrdinu.
     */
    fun update(deltaTime: Float, player: Player) {
        if (!isActive || deltaTime <= 0f) return

        val prevX = x
        val prevY = y
        val step = speed * deltaTime
        x += dirX * step
        y += dirY * step
        traveledDistance += step

        if (!player.isDead && !hasHitPlayer) {
            val hitRadius = player.radius + radius
            if (distanceSqPointToSegment(player.x, player.y, prevX, prevY, x, y) <= hitRadius * hitRadius) {
                player.takeDamage(damage)
                hasHitPlayer = true
                if (!piercesPlayer) {
                    isActive = false
                    return
                }
            }
        }

        if (maxRange.isFinite() && traveledDistance >= maxRange) {
            isActive = false
        }
    }

    private fun distanceSqPointToSegment(
        px: Float,
        py: Float,
        ax: Float,
        ay: Float,
        bx: Float,
        by: Float
    ): Float {
        val abx = bx - ax
        val aby = by - ay
        val abLenSq = abx * abx + aby * aby
        if (abLenSq <= 0.0001f) {
            val dx = px - ax
            val dy = py - ay
            return dx * dx + dy * dy
        }
        val t = (((px - ax) * abx + (py - ay) * aby) / abLenSq).coerceIn(0f, 1f)
        val closestX = ax + t * abx
        val closestY = ay + t * aby
        val dx = px - closestX
        val dy = py - closestY
        return dx * dx + dy * dy
    }
}
