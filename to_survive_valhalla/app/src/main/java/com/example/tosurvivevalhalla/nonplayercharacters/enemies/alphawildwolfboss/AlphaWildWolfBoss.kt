package com.example.tosurvivevalhalla.nonplayercharacters.enemies.alphawildwolfboss

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyBaseConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf.WildWolf
import com.example.tosurvivevalhalla.player.Player
import kotlin.math.sqrt

enum class AlphaWolfChargeState {
    IDLE,
    TELEGRAPHING,
    CHARGING,
    RECOVERING
}

class AlphaWildWolfBoss(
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
    var chargeState: AlphaWolfChargeState = AlphaWolfChargeState.IDLE
    var chargeCooldownSeconds: Float = CHARGE_COOLDOWN_SECONDS
    var chargeCooldownTimer: Float = CHARGE_INITIAL_DELAY_SECONDS
    var chargeTelegraphDurationSeconds: Float = CHARGE_TELEGRAPH_DURATION_SECONDS
    var chargeRecoveryDurationSeconds: Float = CHARGE_RECOVERY_DURATION_SECONDS
    var chargeSpeed: Float = CHARGE_SPEED
    var chargeDamage: Float = CHARGE_DAMAGE
    var chargeOvershootDistance: Float = CHARGE_OVERSHOOT_DISTANCE
    var chargeMinDistance: Float = CHARGE_MIN_DISTANCE
    var chargeMaxDistance: Float = CHARGE_MAX_DISTANCE
    var chargeMaxTriggerRange: Float = CHARGE_MAX_TRIGGER_RANGE

    var chargeDirX: Float = 1f
    var chargeDirY: Float = 0f
    var chargeStartX: Float = x
    var chargeStartY: Float = y
    var prevChargeX: Float = x
    var prevChargeY: Float = y
    var chargeTargetDistance: Float = 0f
    var chargeTraveledDistance: Float = 0f
    var telegraphElapsedSeconds: Float = 0f
    var recoverElapsedSeconds: Float = 0f
    var hasHitPlayerDuringCharge: Boolean = false

    var nextHowlHpThreshold: Float = 1f - HOWL_HP_THRESHOLD_STEP
    var howlBuffDurationSeconds: Float = HOWL_BUFF_DURATION_SECONDS
    var howlSpeedBonus: Float = HOWL_SPEED_BONUS
    var howlDamageBonus: Float = HOWL_DAMAGE_BONUS
    var howlCritBonus: Float = HOWL_CRIT_BONUS
    var howlAnimDurationSeconds: Float = HOWL_ANIM_DURATION_SECONDS
    var isHowlingAnimationActive: Boolean = false
    var howlAnimElapsedSeconds: Float = 0f

    var summonWolfCount: Int = SUMMON_WOLF_COUNT
    var summonSpawnRadius: Float = SUMMON_SPAWN_RADIUS
    var summonAnimDurationSeconds: Float = SUMMON_ANIM_DURATION_SECONDS
    var nextSummonThresholdIndex: Int = 0
    var isSummonAnimationActive: Boolean = false
    var summonAnimElapsedSeconds: Float = 0f

    val isTelegraphingCharge: Boolean
        get() = chargeState == AlphaWolfChargeState.TELEGRAPHING

    val isCharging: Boolean
        get() = chargeState == AlphaWolfChargeState.CHARGING

    val telegraphProgress: Float
        get() = if (!isTelegraphingCharge || chargeTelegraphDurationSeconds <= 0f) {
            0f
        } else {
            (telegraphElapsedSeconds / chargeTelegraphDurationSeconds).coerceIn(0f, 1f)
        }

    val howlAnimProgress: Float
        get() = if (!isHowlingAnimationActive || howlAnimDurationSeconds <= 0f) {
            0f
        } else {
            (howlAnimElapsedSeconds / howlAnimDurationSeconds).coerceIn(0f, 1f)
        }

    val summonAnimProgress: Float
        get() = if (!isSummonAnimationActive || summonAnimDurationSeconds <= 0f) {
            0f
        } else {
            (summonAnimElapsedSeconds / summonAnimDurationSeconds).coerceAtLeast(0f).coerceAtMost(1f)
        }

    init {
        name = BASE_CONFIG.name
        speed = BASE_CONFIG.baseSpeed
        radius = BASE_CONFIG.baseRadius
        attackDamage = BASE_CONFIG.baseDamagePerSecond
        critChance = BASE_CONFIG.baseCritChance
        isBoss = true
    }

    override fun performAttack(player: Player) {
        if (chargeState == AlphaWolfChargeState.TELEGRAPHING || chargeState == AlphaWolfChargeState.CHARGING) {
            return
        }
        super.performAttack(player)
    }

    override fun update(deltaTime: Float, targetX: Float, targetY: Float, playerRadius: Float) {
        if (!isAlive) return

        when (chargeState) {
            AlphaWolfChargeState.TELEGRAPHING -> {
                updateHowlBuff(deltaTime)
                if (attackCooldownTimer > 0f) {
                    attackCooldownTimer = (attackCooldownTimer - deltaTime).coerceAtLeast(0f)
                }
                isMoving = false
                isFacingRight = chargeDirX >= 0f
                animTime += deltaTime * 6.0f
            }

            AlphaWolfChargeState.CHARGING -> {
                updateHowlBuff(deltaTime)
                if (attackCooldownTimer > 0f) {
                    attackCooldownTimer = (attackCooldownTimer - deltaTime).coerceAtLeast(0f)
                }
                prevChargeX = x
                prevChargeY = y
                val remaining = (chargeTargetDistance - chargeTraveledDistance).coerceAtLeast(0f)
                val step = minOf(chargeSpeed * deltaTime, remaining)
                x += chargeDirX * step
                y += chargeDirY * step
                chargeTraveledDistance += step
                isMoving = true
                isFacingRight = chargeDirX >= 0f
                animTime += deltaTime * (chargeSpeed / 18.0f)
            }

            AlphaWolfChargeState.RECOVERING -> {
                updateHowlBuff(deltaTime)
                if (attackCooldownTimer > 0f) {
                    attackCooldownTimer = (attackCooldownTimer - deltaTime).coerceAtLeast(0f)
                }
                isMoving = false
                animTime += deltaTime * 3.0f
            }

            AlphaWolfChargeState.IDLE -> {
                super.update(deltaTime, targetX, targetY, playerRadius)
            }
        }
    }

    fun updateChargeAttack(deltaTime: Float, player: Player) {
        if (!isAlive || player.isDead) {
            chargeState = AlphaWolfChargeState.IDLE
            telegraphElapsedSeconds = 0f
            recoverElapsedSeconds = 0f
            return
        }

        when (chargeState) {
            AlphaWolfChargeState.IDLE -> {
                chargeCooldownTimer -= deltaTime
                if (chargeCooldownTimer > 0f) return

                val dx = player.x - x
                val dy = player.y - y
                val dist = sqrt(dx * dx + dy * dy)
                if (dist > chargeMaxTriggerRange) {
                    chargeCooldownTimer = 0f
                    return
                }

                if (dist > 1f) {
                    chargeDirX = dx / dist
                    chargeDirY = dy / dist
                } else {
                    chargeDirX = if (isFacingRight) 1f else -1f
                    chargeDirY = 0f
                }

                chargeStartX = x
                chargeStartY = y
                prevChargeX = x
                prevChargeY = y
                chargeTargetDistance = (dist + chargeOvershootDistance)
                    .coerceIn(chargeMinDistance, chargeMaxDistance)
                chargeTraveledDistance = 0f
                telegraphElapsedSeconds = 0f
                hasHitPlayerDuringCharge = false
                isFacingRight = chargeDirX >= 0f
                isMoving = false
                chargeState = AlphaWolfChargeState.TELEGRAPHING
            }

            AlphaWolfChargeState.TELEGRAPHING -> {
                telegraphElapsedSeconds += deltaTime
                if (telegraphElapsedSeconds >= chargeTelegraphDurationSeconds) {
                    chargeStartX = x
                    chargeStartY = y
                    prevChargeX = x
                    prevChargeY = y
                    chargeTraveledDistance = 0f
                    hasHitPlayerDuringCharge = false
                    isMoving = true
                    isFacingRight = chargeDirX >= 0f
                    chargeState = AlphaWolfChargeState.CHARGING
                }
            }

            AlphaWolfChargeState.CHARGING -> {
                val hitDist = radius + player.radius
                if (!hasHitPlayerDuringCharge &&
                    distanceSqPointToSegment(player.x, player.y, prevChargeX, prevChargeY, x, y) <= hitDist * hitDist
                ) {
                    hasHitPlayerDuringCharge = true
                    player.takeDamage(chargeDamage)
                    attackCooldownTimer = attackCooldownDuration
                    chargeState = AlphaWolfChargeState.IDLE
                    chargeCooldownTimer = chargeCooldownSeconds
                    return
                }

                if (chargeTraveledDistance >= chargeTargetDistance - 0.5f) {
                    chargeState = AlphaWolfChargeState.RECOVERING
                    recoverElapsedSeconds = 0f
                    isMoving = false
                }
            }

            AlphaWolfChargeState.RECOVERING -> {
                recoverElapsedSeconds += deltaTime
                if (recoverElapsedSeconds >= chargeRecoveryDurationSeconds) {
                    chargeState = AlphaWolfChargeState.IDLE
                    chargeCooldownTimer = chargeCooldownSeconds
                }
            }
        }
    }

    fun updateHowlAttack(deltaTime: Float, allEnemies: List<Enemy>) {
        if (!isAlive) {
            isHowlingAnimationActive = false
            howlAnimElapsedSeconds = 0f
            return
        }

        if (isHowlingAnimationActive) {
            howlAnimElapsedSeconds += deltaTime
            if (howlAnimElapsedSeconds >= howlAnimDurationSeconds) {
                isHowlingAnimationActive = false
                howlAnimElapsedSeconds = 0f
            }
        }

        if (maxHp <= 0 || nextHowlHpThreshold <= 0.01f) return

        val hpRatio = hp.toFloat() / maxHp.toFloat()
        if (hpRatio <= nextHowlHpThreshold + 0.0001f) {
            while (nextHowlHpThreshold > 0.01f && hpRatio <= nextHowlHpThreshold + 0.0001f) {
                nextHowlHpThreshold = (nextHowlHpThreshold - HOWL_HP_THRESHOLD_STEP).coerceAtLeast(0f)
            }

            isHowlingAnimationActive = true
            howlAnimElapsedSeconds = 0f

            applyHowlBuff(
                durationSeconds = howlBuffDurationSeconds,
                speedBonus = howlSpeedBonus,
                damageBonus = howlDamageBonus,
                critChanceBonus = howlCritBonus
            )

            for (other in allEnemies) {
                if (other !== this && other.isAlive && (other is WildWolf || other is AlphaWildWolfBoss)) {
                    other.applyHowlBuff(
                        durationSeconds = howlBuffDurationSeconds,
                        speedBonus = howlSpeedBonus,
                        damageBonus = howlDamageBonus,
                        critChanceBonus = howlCritBonus
                    )
                }
            }
        }
    }

    fun updateSummonWolvesAttack(
        deltaTime: Float,
        onSummonWolves: (count: Int) -> Unit
    ) {
        if (!isAlive) {
            isSummonAnimationActive = false
            summonAnimElapsedSeconds = 0f
            return
        }

        if (isSummonAnimationActive) {
            summonAnimElapsedSeconds += deltaTime
            if (summonAnimElapsedSeconds >= summonAnimDurationSeconds) {
                isSummonAnimationActive = false
                summonAnimElapsedSeconds = 0f
            }
        }

        if (maxHp <= 0 || nextSummonThresholdIndex >= SUMMON_HP_THRESHOLDS.size) return

        val hpRatio = hp.toFloat() / maxHp.toFloat()
        var totalToSummon = 0
        while (
            nextSummonThresholdIndex < SUMMON_HP_THRESHOLDS.size &&
            hpRatio <= SUMMON_HP_THRESHOLDS[nextSummonThresholdIndex] + 0.0001f
        ) {
            nextSummonThresholdIndex++
            totalToSummon += summonWolfCount
        }

        if (totalToSummon > 0) {
            isSummonAnimationActive = true
            summonAnimElapsedSeconds = 0f
            onSummonWolves(totalToSummon)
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
        val closestX = ax + abx * t
        val closestY = ay + aby * t
        val dx = px - closestX
        val dy = py - closestY
        return dx * dx + dy * dy
    }

    companion object {
        const val SIZE_MULTIPLIER: Float = 2.0f
        const val HP_MULTIPLIER_OF_WILD_WOLF: Int = 15
        const val REQUIRED_WILD_WOLF_KILLS: Int = 100
        const val BOSS_SPEED: Float = 260f
        const val BOSS_CRIT_CHANCE: Float = 0.40f
        const val BOSS_NAME: String = "Alfa Wild Wolf"

        const val CHARGE_INITIAL_DELAY_SECONDS: Float = 2.5f
        const val CHARGE_COOLDOWN_SECONDS: Float = 5.0f
        const val CHARGE_TELEGRAPH_DURATION_SECONDS: Float = 0.8f
        const val CHARGE_RECOVERY_DURATION_SECONDS: Float = 0.35f
        const val CHARGE_SPEED: Float = 780f
        const val CHARGE_DAMAGE: Float = 10.0f
        const val CHARGE_OVERSHOOT_DISTANCE: Float = 400f
        const val CHARGE_MIN_DISTANCE: Float = 480f
        const val CHARGE_MAX_DISTANCE: Float = 1350f
        const val CHARGE_MAX_TRIGGER_RANGE: Float = 1150f

        const val HOWL_HP_THRESHOLD_STEP: Float = 0.25f
        const val HOWL_BUFF_DURATION_SECONDS: Float = 10.0f
        const val HOWL_ANIM_DURATION_SECONDS: Float = 1.4f
        const val HOWL_SPEED_BONUS: Float = 10.0f
        const val HOWL_DAMAGE_BONUS: Float = 5.0f
        const val HOWL_CRIT_BONUS: Float = 0.30f

        const val SUMMON_WOLF_COUNT: Int = 6
        const val SUMMON_SPAWN_RADIUS: Float = 165f
        const val SUMMON_ANIM_DURATION_SECONDS: Float = 0.9f
        val SUMMON_HP_THRESHOLDS: FloatArray = floatArrayOf(0.70f, 0.45f)

        /**
         * Základná definícia vlastností bossa Alfa Wild Wolf.
         */
        val BASE_CONFIG = EnemyBaseConfig(
            typeId = "alpha_wild_wolf_boss",
            name = BOSS_NAME,
            isBoss = true,
            baseHp = WildWolf.BASE_CONFIG.baseHp * HP_MULTIPLIER_OF_WILD_WOLF,
            baseSpeed = BOSS_SPEED,
            baseDamagePerSecond = WildWolf.BASE_CONFIG.baseDamagePerSecond,
            baseCritChance = BOSS_CRIT_CHANCE,
            baseRadius = WildWolf.BASE_CONFIG.baseRadius * SIZE_MULTIPLIER,
            hpScaleSourceTypeId = WildWolf.BASE_CONFIG.typeId,
            hpScaleMultiplier = HP_MULTIPLIER_OF_WILD_WOLF
        )

        val Config = EnemyTypeConfig(
            baseConfig = BASE_CONFIG,
            spawnIntervalSeconds = 0f,
            warmupDurationSeconds = 0f,
            warmupSpawnQuantity = 1,
            targetSpawnQuantity = 1,
            maxTotalSpawns = 1,
            maxActiveCount = 1,
            requiredKillsTypeId = WildWolf.BASE_CONFIG.typeId,
            requiredKillsCount = REQUIRED_WILD_WOLF_KILLS
        )
    }
}
