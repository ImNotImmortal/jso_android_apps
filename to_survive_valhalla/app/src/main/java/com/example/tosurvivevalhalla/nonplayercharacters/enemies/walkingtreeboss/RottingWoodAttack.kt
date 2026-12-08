package com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss

import com.example.tosurvivevalhalla.player.Player
import kotlin.math.PI
import kotlin.math.sin

/**
 * Kus hnijúceho dreva vrhnutý bossom [WalkingTreeBoss] pred hráča.
 *
 * 1. Fáza letu ([hasLanded] == false): letí po parabolickom oblúku zo štartovacej pozície bossa
 *    na cieľové miesto pred hráčom, aby mal hráč čas uhnúť sa.
 * 2. Fáza dopadu ([hasLanded] == true): po dopade vytvorí na zemi hnijúcu auru s polomerom 300 px,
 *    ktorá trvá 10 sekúnd, poškodzuje hráča v dosahu a potom zmizne.
 */
class RottingWoodAttack(
    val startX: Float,
    val startY: Float,
    val targetX: Float,
    val targetY: Float,
    val flightDurationSeconds: Float = DEFAULT_FLIGHT_DURATION_SECONDS,
    val auraDurationSeconds: Float = DEFAULT_AURA_DURATION_SECONDS,
    val auraRadius: Float = DEFAULT_AURA_RADIUS,
    val auraDamage: Float = WalkingTreeBoss.ROT_AURA_DAMAGE,
    val auraIntervalSeconds: Float = WalkingTreeBoss.ROT_AURA_INTERVAL_SECONDS,
) {
    companion object {
        const val DEFAULT_FLIGHT_DURATION_SECONDS: Float = 1.5f
        const val DEFAULT_AURA_DURATION_SECONDS: Float = 10.0f

        // Polomer hnijúcej aury z dopadnutého dreva = 300 px
        const val DEFAULT_AURA_RADIUS: Float = 300f
        const val DEFAULT_AURA_DIAMETER: Float = DEFAULT_AURA_RADIUS * 2f
    }

    var isActive: Boolean = true
    var hasLanded: Boolean = false

    // Priebeh letu v rozsahu 0.0 .. 1.0
    var flightElapsedSeconds: Float = 0f
    val flightProgress: Float
        get() = if (flightDurationSeconds <= 0f) 1f else (flightElapsedSeconds / flightDurationSeconds).coerceIn(0f, 1f)

    // Aktuálna pozícia letiaceho kusu dreva vo svete (pri dopade sa rovná targetX, targetY)
    var currentX: Float = startX
    var currentY: Float = startY

    // Vizuálna výška parabolického oblúka nad zemou počas letu
    var arcHeightOffset: Float = 0f

    // Rotácia letiaceho dreva v stupňoch
    var rotationDeg: Float = 0f

    // Čas zostávajúci pre hnijúcu auru po dopade (10 s -> 0 s)
    var auraRemainingSeconds: Float = auraDurationSeconds
    var auraElapsedSeconds: Float = 0f

    // Interný časovač pre poškodzovanie hráča v hnijúcej aure
    var damageTimer: Float = 0f
    var isPlayerInsideAura: Boolean = false

    fun update(deltaTime: Float, player: Player) {
        if (!isActive) return

        if (!hasLanded) {
            flightElapsedSeconds += deltaTime
            val progress = flightProgress
            currentX = startX + (targetX - startX) * progress
            currentY = startY + (targetY - startY) * progress
            arcHeightOffset = sin(progress * PI).toFloat() * 175f
            rotationDeg += deltaTime * 420f

            if (flightElapsedSeconds >= flightDurationSeconds) {
                hasLanded = true
                currentX = targetX
                currentY = targetY
                arcHeightOffset = 0f
                auraRemainingSeconds = auraDurationSeconds
                auraElapsedSeconds = 0f
            }
            return
        }

        // Fáza hnijúcej aury na zemi (trvá presne 10 sekúnd)
        auraElapsedSeconds += deltaTime
        auraRemainingSeconds -= deltaTime

        if (!player.isDead) {
            val dx = player.x - targetX
            val dy = player.y - targetY
            val distSq = dx * dx + dy * dy
            if (distSq <= auraRadius * auraRadius) {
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
        } else {
            isPlayerInsideAura = false
            damageTimer = 0f
        }

        if (auraRemainingSeconds <= 0f) {
            auraRemainingSeconds = 0f
            isPlayerInsideAura = false
            isActive = false
        }
    }
}
