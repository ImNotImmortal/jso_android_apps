package com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import com.example.tosurvivevalhalla.player.Player
import kotlin.math.sqrt

/**
 * Orientácia nekonečnej steny z chápadla bossa.
 */
enum class TentacleWallOrientation {
    HORIZONTAL,
    VERTICAL,
}

/**
 * Nekonečná stena z chápadla/konára vytvorená bossom [WalkingTreeBoss] horizontálne alebo vertikálne.
 *
 * - Začína na pozícii ([originX], [originY]) a tiahne sa nekonečne jedným smerom pozdĺž svojej osi:
 *   - [TentacleWallOrientation.HORIZONTAL]: [direction] > 0f doprava (`x >= originX`), < 0f doľava (`x <= originX`)
 *   - [TentacleWallOrientation.VERTICAL]: [direction] > 0f nadol (`y >= originY`), < 0f nahor (`y <= originY`)
 * - Hráč cez stenu nemôže prejsť (fyzická bariéra), ale môže ju obísť z opačnej strany okolo ([originX], [originY]).
 * - Okolo celého chápadla sa šíri hnijúca aura, ktorá poškodzuje hráča v dosahu [auraHalfWidth].
 * - Bariéra zostáva aktívna dovtedy, kým [ownerBoss] neumrie (`ownerBoss.isAlive == false`).
 */
class TentacleWallBarrier(
    val ownerBoss: Enemy,
    val originX: Float,
    val originY: Float,
    val orientation: TentacleWallOrientation = TentacleWallOrientation.HORIZONTAL,
    direction: Float = 1f,
    val wallHalfThickness: Float = DEFAULT_WALL_HALF_THICKNESS,
    val auraHalfWidth: Float = DEFAULT_AURA_HALF_WIDTH,
    val auraDamage: Float = WalkingTreeBoss.ROT_AURA_DAMAGE,
    val auraIntervalSeconds: Float = WalkingTreeBoss.ROT_AURA_INTERVAL_SECONDS,
) {
    companion object {
        // Fyzická polovičná hrúbka kmeňa chápadla (celková hrúbka 64 px)
        const val DEFAULT_WALL_HALF_THICKNESS: Float = 32f

        // Polovičná šírka hnijúcej aury okolo osi chápadla (siaha výrazne za fyzickú kolíziu)
        const val DEFAULT_AURA_HALF_WIDTH: Float = 140f
    }

    // Normalizovaný smer pozdĺž osi: +1f (doprava/nadol) alebo -1f (doľava/nahor)
    val direction: Float = if (direction >= 0f) 1f else -1f

    var isActive: Boolean = ownerBoss.isAlive
    var elapsedSeconds: Float = 0f
    var damageTimer: Float = 0f
    var isPlayerInsideAura: Boolean = false

    private fun closestXOnRay(px: Float): Float {
        return when (orientation) {
            TentacleWallOrientation.HORIZONTAL -> if (direction > 0f) maxOf(px, originX) else minOf(px, originX)
            TentacleWallOrientation.VERTICAL -> originX
        }
    }

    private fun closestYOnRay(py: Float): Float {
        return when (orientation) {
            TentacleWallOrientation.HORIZONTAL -> originY
            TentacleWallOrientation.VERTICAL -> if (direction > 0f) maxOf(py, originY) else minOf(py, originY)
        }
    }

    /**
     * Zabráni hráčovi prejsť cez stenu chápadla (vrátane ochrany proti pretunelovaniu pri veľkom kroku).
     * Ak hráč narazí kolmo na stenu, môže sa plynulo šmýkať popri nej a obísť ju okolo ([originX], [originY]).
     */
    fun resolvePlayerCollision(player: Player, prevPlayerX: Float, prevPlayerY: Float) {
        if (!isActive || !ownerBoss.isAlive) return

        val minClearance = wallHalfThickness + player.radius

        // 1. Ochrana proti pretunelovaniu cez os bariéry v jednom snímku
        when (orientation) {
            TentacleWallOrientation.HORIZONTAL -> {
                val withinRay = if (direction > 0f) {
                    player.x >= originX - minClearance && prevPlayerX >= originX - minClearance
                } else {
                    player.x <= originX + minClearance && prevPlayerX <= originX + minClearance
                }
                if (withinRay) {
                    if (prevPlayerY <= originY && player.y > originY - minClearance) {
                        player.y = originY - minClearance
                        if (player.currentVelY > 0f) player.currentVelY = 0f
                        return
                    } else if (prevPlayerY >= originY && player.y < originY + minClearance) {
                        player.y = originY + minClearance
                        if (player.currentVelY < 0f) player.currentVelY = 0f
                        return
                    }
                }
            }

            TentacleWallOrientation.VERTICAL -> {
                val withinRay = if (direction > 0f) {
                    player.y >= originY - minClearance && prevPlayerY >= originY - minClearance
                } else {
                    player.y <= originY + minClearance && prevPlayerY <= originY + minClearance
                }
                if (withinRay) {
                    if (prevPlayerX <= originX && player.x > originX - minClearance) {
                        player.x = originX - minClearance
                        if (player.currentVelX > 0f) player.currentVelX = 0f
                        return
                    } else if (prevPlayerX >= originX && player.x < originX + minClearance) {
                        player.x = originX + minClearance
                        if (player.currentVelX < 0f) player.currentVelX = 0f
                        return
                    }
                }
            }
        }

        // 2. Plynulé vytlačenie od najbližšieho bodu polpriamky (vrátane zaobleného začiatku)
        val closestX = closestXOnRay(player.x)
        val closestY = closestYOnRay(player.y)
        val dx = player.x - closestX
        val dy = player.y - closestY
        val distSq = dx * dx + dy * dy

        if (distSq < minClearance * minClearance) {
            val dist = sqrt(distSq)
            if (dist > 0.001f) {
                val nx = dx / dist
                val ny = dy / dist
                val overlap = minClearance - dist
                player.x += nx * overlap
                player.y += ny * overlap
            } else {
                when (orientation) {
                    TentacleWallOrientation.HORIZONTAL -> {
                        val pushSign = if (prevPlayerY < originY) -1f else 1f
                        player.y = originY + pushSign * minClearance
                    }
                    TentacleWallOrientation.VERTICAL -> {
                        val pushSign = if (prevPlayerX < originX) -1f else 1f
                        player.x = originX + pushSign * minClearance
                    }
                }
            }
        }
    }

    /**
     * Aktualizuje stav bariéry: zmaže ju pri smrti bossa a udeľuje poškodenie hnijúcou aurou.
     */
    fun update(deltaTime: Float, player: Player) {
        if (!isActive) return

        if (!ownerBoss.isAlive) {
            isActive = false
            isPlayerInsideAura = false
            damageTimer = 0f
            return
        }

        elapsedSeconds += deltaTime

        if (player.isDead) {
            isPlayerInsideAura = false
            damageTimer = 0f
            return
        }

        val closestX = closestXOnRay(player.x)
        val closestY = closestYOnRay(player.y)
        val dx = player.x - closestX
        val dy = player.y - closestY
        val distSq = dx * dx + dy * dy

        if (distSq <= auraHalfWidth * auraHalfWidth) {
            isPlayerInsideAura = true
            damageTimer += deltaTime
            while (damageTimer >= auraIntervalSeconds && !player.isDead) {
                damageTimer -= auraIntervalSeconds
                player.takeDamage(auraDamage)
            }
        } else {
            isPlayerInsideAura = false
            damageTimer = 0f
        }
    }
}
