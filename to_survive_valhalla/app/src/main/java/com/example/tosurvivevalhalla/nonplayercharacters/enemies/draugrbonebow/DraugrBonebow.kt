package com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyBaseConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeConfig
import com.example.tosurvivevalhalla.player.Player
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Bežný strelecký nepriateľ — **Draugr Lukostrelec** (*Draugr Bonebow*).
 *
 * Vyziabnutý kostlivý lovec s rohovým lukom (model č. 1 *Classic Draugr Bonebow*):
 * - Základné HP: `4`.
 * - Základná rýchlosť: `155 px/s`.
 * - Kolízny polomer: `34 px`.
 * - Bojový odstup: udržiava si od hrdinu vzdialenosť `380–520 px` (pri priblížení ustupuje,
 *   zo vzdialenosti nad `520 px` sa približuje).
 * - Útok na diaľku (**Prekliaty šíp**): po `0.45 s` natiahnutí tetivy vystrelí viditeľný
 *   jedovato modrý šíp smerom na aktuálnu pozíciu hráča za `3.0 HP`.
 */
class DraugrBonebow(
    x: Float = 0f,
    y: Float = 0f,
    hp: Int = BASE_CONFIG.baseHp,
    maxHp: Int = hp,
    onDied: (Float, Float) -> Unit = { _, _ -> },
) : Enemy(
    typeId = BASE_CONFIG.typeId,
    x = x,
    y = y,
    hp = hp,
    maxHp = maxHp,
    onDied = onDied
) {
    // --- Udržiavanie streleckého odstupu (380 – 520 px) ---
    var minPreferredRange: Float = MIN_PREFERRED_RANGE
    var maxPreferredRange: Float = MAX_PREFERRED_RANGE
    var retreatSpeedMultiplier: Float = RETREAT_SPEED_MULTIPLIER

    // --- Útok na diaľku: Prekliaty šíp (0.45 s natiahnutie tetivy -> výstrel 3 HP) ---
    var shootRange: Float = SHOOT_RANGE
    var shootCooldownDuration: Float = SHOOT_COOLDOWN_SECONDS
    var shootCooldownTimer: Float = INITIAL_SHOOT_DELAY_SECONDS
    var drawDurationSeconds: Float = DRAW_DURATION_SECONDS
    var arrowDamage: Float = CURSED_ARROW_DAMAGE
    var arrowSpeed: Float = CursedArrowProjectile.DEFAULT_SPEED

    var isDrawingBow: Boolean = false
        private set
    var drawElapsedSeconds: Float = 0f
        private set
    var postShotRecoilTimer: Float = 0f
        private set
    var aimDirX: Float = 1f
        private set
    var aimDirY: Float = 0f
        private set

    val drawProgress: Float
        get() = if (!isDrawingBow || drawDurationSeconds <= 0f) {
            0f
        } else {
            (drawElapsedSeconds / drawDurationSeconds).coerceIn(0f, 1f)
        }

    init {
        name = BASE_CONFIG.name
        speed = BASE_CONFIG.baseSpeed
        radius = BASE_CONFIG.baseRadius
        attackDamage = BASE_CONFIG.baseDamagePerSecond
        critChance = BASE_CONFIG.baseCritChance
        attackCooldownDuration = BASE_CONFIG.attackCooldownDuration
    }

    /**
     * Aktualizuje polohu lukostrelca tak, aby si od hráča udržiaval strelecký odstup `380–520 px`.
     * Počas natiahnutia tetivy ([isDrawingBow]) stojí pevne na mieste a mieri na hráča.
     */
    override fun update(deltaTime: Float, targetX: Float, targetY: Float, playerRadius: Float) {
        if (!isAlive) return

        updateHowlBuff(deltaTime)

        if (attackCooldownTimer > 0f) {
            attackCooldownTimer = (attackCooldownTimer - deltaTime).coerceAtLeast(0f)
        }
        if (postShotRecoilTimer > 0f) {
            postShotRecoilTimer = (postShotRecoilTimer - deltaTime).coerceAtLeast(0f)
        }

        val dx = targetX - x
        val dy = targetY - y
        if (dx > 1f) {
            isFacingRight = true
        } else if (dx < -1f) {
            isFacingRight = false
        }

        val distance = sqrt(dx * dx + dy * dy)
        if (distance > 0.001f) {
            aimDirX = dx / distance
            aimDirY = dy / distance
        }

        val minContactDistance = playerRadius + radius

        // Počas natiahnutia tetivy sa lukostrelec zastaví a mieri
        if (isDrawingBow) {
            isMoving = false
            animTime += deltaTime * 2.5f
            if (distance in 0.001f..<minContactDistance) {
                val overlap = minContactDistance - distance
                val angle = atan2(dy, dx)
                x -= cos(angle) * overlap
                y -= sin(angle) * overlap
            }
            return
        }

        when {
            distance > maxPreferredRange -> {
                // Príliš ďaleko -> priblíž sa na dostrel (pod 520 px)
                isMoving = true
                val step = (speed * deltaTime).coerceAtMost(distance - maxPreferredRange)
                x += aimDirX * step
                y += aimDirY * step
                animTime += deltaTime * (speed / 20.5f)
            }
            distance < minPreferredRange -> {
                // Hráč je príliš blízko (< 380 px) -> ustupuj dozadu
                isMoving = true
                val retreatSpeed = speed * retreatSpeedMultiplier
                val step = (retreatSpeed * deltaTime).coerceAtMost(minPreferredRange - distance)
                if (distance > 0.001f) {
                    x -= aimDirX * step
                    y -= aimDirY * step
                } else {
                    x -= step
                }
                animTime += deltaTime * (retreatSpeed / 20.5f)
            }
            else -> {
                // Ideálne strelecké pásmo 380–520 px -> stojí a mieri
                isMoving = false
                animTime += deltaTime * 3.0f
            }
        }
    }

    /**
     * Riadi cyklus streľby **Prekliateho šípu**:
     * 1. Čaká na uplynutie cooldownu a na to, aby bol hráč v dostrele ([shootRange]).
     * 2. Spustí `0.45 s` natiahnutie tetivy ([isDrawingBow]).
     * 3. Po dokončení natiahnutia vystrelí [CursedArrowProjectile] smerom na aktuálnu pozíciu hráča.
     */
    fun updateRangedAttack(
        deltaTime: Float,
        player: Player,
        onFireArrow: (CursedArrowProjectile) -> Unit
    ) {
        if (!isAlive || player.isDead || deltaTime <= 0f) return

        val dx = player.x - x
        val dy = player.y - y
        val distance = sqrt(dx * dx + dy * dy)
        if (distance > 0.001f) {
            aimDirX = dx / distance
            aimDirY = dy / distance
        }

        if (isDrawingBow) {
            drawElapsedSeconds += deltaTime
            if (drawElapsedSeconds >= drawDurationSeconds) {
                isDrawingBow = false
                drawElapsedSeconds = 0f
                shootCooldownTimer = shootCooldownDuration
                postShotRecoilTimer = POST_SHOT_RECOIL_SECONDS

                val spawnOffset = radius * 0.85f
                val arrow = CursedArrowProjectile(
                    x = x + aimDirX * spawnOffset,
                    y = y + aimDirY * spawnOffset,
                    dirX = aimDirX,
                    dirY = aimDirY,
                    speed = arrowSpeed,
                    damage = arrowDamage
                )
                onFireArrow(arrow)
            }
            return
        }

        if (shootCooldownTimer > 0f) {
            shootCooldownTimer = (shootCooldownTimer - deltaTime).coerceAtLeast(0f)
        }

        if (shootCooldownTimer <= 0f && distance <= shootRange) {
            isDrawingBow = true
            drawElapsedSeconds = 0f
        }
    }

    companion object {
        const val BASE_HP: Int = 4
        const val BASE_SPEED: Float = 155f
        const val BASE_RADIUS: Float = 34f
        const val BASE_CONTACT_DAMAGE: Float = 1.0f
        const val BASE_CRIT_CHANCE: Float = 0.0f
        const val ATTACK_COOLDOWN_SECONDS: Float = 1.0f

        const val MIN_PREFERRED_RANGE: Float = 380f
        const val MAX_PREFERRED_RANGE: Float = 520f
        const val RETREAT_SPEED_MULTIPLIER: Float = 0.90f

        const val SHOOT_RANGE: Float = 640f
        const val INITIAL_SHOOT_DELAY_SECONDS: Float = 0.70f
        const val SHOOT_COOLDOWN_SECONDS: Float = 2.10f
        const val DRAW_DURATION_SECONDS: Float = 0.45f
        const val POST_SHOT_RECOIL_SECONDS: Float = 0.22f
        const val CURSED_ARROW_DAMAGE: Float = 3.0f

        /**
         * Základná definícia vlastností nepriateľa Draugr Lukostrelec.
         */
        val BASE_CONFIG = EnemyBaseConfig(
            typeId = "draugr_bonebow",
            name = "Draugr Lukostrelec",
            baseHp = BASE_HP,
            baseSpeed = BASE_SPEED,
            baseDamagePerSecond = BASE_CONTACT_DAMAGE,
            baseCritChance = BASE_CRIT_CHANCE,
            baseRadius = BASE_RADIUS,
            attackCooldownDuration = ATTACK_COOLDOWN_SECONDS
        )

        /**
         * Predvolená konfigurácia spawnovania pre survival režim.
         */
        val Config = EnemyTypeConfig(
            baseConfig = BASE_CONFIG,
            spawnIntervalSeconds = 0.5f,
            warmupDurationSeconds = 20f,
            warmupSpawnQuantity = 2,
            targetSpawnQuantity = 5,
            maxActiveCount = 15
        )
    }
}
