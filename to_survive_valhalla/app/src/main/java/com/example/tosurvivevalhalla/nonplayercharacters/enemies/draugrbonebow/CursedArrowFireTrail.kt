package com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow

import com.example.tosurvivevalhalla.player.Player

/**
 * Horiaca zem zanechaná v trajektórii letiaceho nekonečného prekliateho šípu ([CursedArrowProjectile]).
 *
 * - Každý bod na trase šípu horí presne [burnDurationSeconds] sekúnd (predvolene `5.0 s`)
 *   a následne postupne zhasína od začiatku letu smerom k hrotu šípu.
 * - Kým hráč stojí v aktívnom horiacom páse (polovičná šírka [trailHalfWidth] + `player.radius`),
 *   utrpí pravidelné ohnivé poškodenie [damagePerTick] každých [damageIntervalSeconds] s
 *   (predvolene `1.0 HP` každých `0.5 s` = `2.0 HP/s`).
 * - Pre nekonečne letiaci šíp (`maxRange = +∞`) sa šíp aj jeho ohnivá stopa bezpečne vyčistia
 *   z pamäte až vtedy, keď už za sebou horiaci chvost presiahol [infinitePruneDistance] od hráča
 *   a vzďaľuje sa od neho mimo obrazovky.
 */
class CursedArrowFireTrail(
    val arrow: CursedArrowProjectile,
    val burnDurationSeconds: Float = DEFAULT_BURN_DURATION_SECONDS,
    val trailHalfWidth: Float = DEFAULT_TRAIL_HALF_WIDTH,
    val damagePerTick: Float = DEFAULT_DAMAGE_PER_TICK,
    val damageIntervalSeconds: Float = DEFAULT_DAMAGE_INTERVAL_SECONDS,
    val infinitePruneDistance: Float = DEFAULT_INFINITE_PRUNE_DISTANCE,
) {
    companion object {
        const val DEFAULT_BURN_DURATION_SECONDS: Float = 5.0f
        const val DEFAULT_TRAIL_HALF_WIDTH: Float = 26f
        const val DEFAULT_DAMAGE_PER_TICK: Float = 1.0f
        const val DEFAULT_DAMAGE_INTERVAL_SECONDS: Float = 0.5f
        const val DEFAULT_INFINITE_PRUNE_DISTANCE: Float = 10_000f
    }

    val startX: Float = arrow.x
    val startY: Float = arrow.y
    val dirX: Float = arrow.dirX
    val dirY: Float = arrow.dirY
    val arrowSpeed: Float = arrow.speed

    var elapsedSeconds: Float = 0f
        private set

    /** Vzdialenosť od štartu po čelo horiacej stopy (kopíruje let šípu). */
    var headDistance: Float = arrow.traveledDistance
        private set

    /** Vzdialenosť od štartu po zhasínajúci chvost horiacej stopy (po [burnDurationSeconds] s). */
    var tailDistance: Float = 0f
        private set

    /** True, ak hráč aktuálne stojí v aktívnej horiacej zóne. */
    var isPlayerInFire: Boolean = false
        private set

    var isActive: Boolean = true

    private var damageTimer: Float = 0f

    val tailX: Float
        get() = startX + dirX * tailDistance

    val tailY: Float
        get() = startY + dirY * tailDistance

    val headX: Float
        get() = startX + dirX * headDistance

    val headY: Float
        get() = startY + dirY * headDistance

    val activeLength: Float
        get() = (headDistance - tailDistance).coerceAtLeast(0f)

    /**
     * Overí, či sa bod so zadaným polomerom [entityRadius] dotýka aktívneho horiaceho úseku zeme.
     */
    fun containsPoint(px: Float, py: Float, entityRadius: Float = 0f): Boolean {
        if (!isActive || activeLength <= 0.5f) return false
        val hitRadius = trailHalfWidth + entityRadius
        return distanceSqPointToSegment(px, py, tailX, tailY, headX, headY) <= hitRadius * hitRadius
    }

    /**
     * Posunie čas horenia stopy, posunie zhasínajúci chvost po 5 s a udelí poškodenie hráčovi v ohni.
     */
    fun update(deltaTime: Float, player: Player) {
        if (!isActive || deltaTime <= 0f) return

        elapsedSeconds += deltaTime
        if (arrow.isActive) {
            headDistance = maxOf(headDistance, arrow.traveledDistance)
        }
        val extinguishedDistance = (elapsedSeconds - burnDurationSeconds).coerceAtLeast(0f) * arrowSpeed
        tailDistance = extinguishedDistance.coerceAtMost(headDistance)

        if (!player.isDead && containsPoint(player.x, player.y, player.radius)) {
            isPlayerInFire = true
            if (damageIntervalSeconds > 0f) {
                damageTimer += deltaTime
                while (damageTimer >= damageIntervalSeconds && !player.isDead) {
                    damageTimer -= damageIntervalSeconds
                    player.takeDamage(damagePerTick)
                }
            }
        } else {
            isPlayerInFire = false
            damageTimer = 0f
        }

        // Ak už šíp skončil a celá jeho ohnivá stopa dohorela, zónu deaktivujeme
        if (!arrow.isActive && tailDistance >= headDistance - 0.5f) {
            isPlayerInFire = false
            isActive = false
            return
        }

        // Bezpečnostné vyčistenie nekonečného šípu po tom, čo je celá horiaca stopa ďaleko mimo dosahu a vzďaľuje sa
        if (arrow.maxRange.isInfinite() && elapsedSeconds > burnDurationSeconds) {
            val toTailX = tailX - player.x
            val toTailY = tailY - player.y
            val distSq = toTailX * toTailX + toTailY * toTailY
            val movingAway = (toTailX * dirX + toTailY * dirY) > 0f
            if (movingAway && distSq > infinitePruneDistance * infinitePruneDistance) {
                arrow.isActive = false
                isPlayerInFire = false
                isActive = false
            }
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
