package com.example.tosurvivevalhalla.enemies.alphawildwolfboss

import com.example.tosurvivevalhalla.enemies.Enemy
import com.example.tosurvivevalhalla.enemies.EnemyTypeConfig
import com.example.tosurvivevalhalla.enemies.wildwolf.WildWolf
import com.example.tosurvivevalhalla.player.Player
import kotlin.math.sqrt

/**
 * Stav špeciálneho rozbehového útoku (Charge / Lunge) bossa [AlphaWildWolfBoss].
 */
enum class AlphaWolfChargeState {
    IDLE,
    TELEGRAPHING,
    CHARGING,
    RECOVERING
}

/**
 * Boss nepriateľ **Alfa Wild Wolf** (model Krvavý tesák / Battle-Scarred Alpha).
 * - Spawne sa 1× za hru po zabití 100 ks bežných nepriateľov typu [WildWolf].
 * - Má 2× väčšie rozmery aj kolízny polomer ako [WildWolf].
 * - Preberá kontaktné poškodenie vlka (2 HP/útok) so zvýšenou rýchlosťou 260 px/s a 40 % šancou na crit.
 * - Má 15-násobok aktuálnych škálovaných životov (HP) bežného [WildWolf] v momente svojho spawnu
 *   (obdobne ako [com.example.tosurvivevalhalla.enemies.walkingtreeboss.WalkingTreeBoss]).
 * - Špeciálny útok 1 (Rozbeh / Charge): zastaví sa na 0,8 s a zobrazí šípku smeru behu, potom sa vysokou
 *   rýchlosťou rozbehne smerom na hráča; pri zásahu udelí 10 poškodenia, pri minutí prebehne +400 px za hráča.
 * - Špeciálny útok 2 (Zavytie svorky / Pack Howl): spustí sa vždy po strate každých 25 % HP (75 %, 50 %, 25 %);
 *   boss sa nezastaví, počas pohybu zavije s animáciou a na 10 s zvýši sebe aj všetkým ostatným živým vlkom v hre
 *   rýchlosť o +10, poškodenie o +5 a šancu na crit o +30 %.
 * - Špeciálny útok 3 (Privolanie extra vlkov / Summon Pack): spustí sa 2× (pri 70 % a 45 % HP);
 *   okolo bossa sa spawne 6 extra vlkov ([WildWolf]) s aktuálnymi štatistikami bežného vlka, nad rámec limitu spawnov.
 * - Nesie príznak `isBoss = true` a po smrti dropne červenú XP guličku (+1 celý level).
 */
class AlphaWildWolfBoss(
    x: Float = 0f,
    y: Float = 0f,
    hp: Int = Config.baseHp,
    maxHp: Int = hp,
    onDied: (Float, Float) -> Unit = { _, _ -> },
) : Enemy(
    typeId = Config.typeId,
    x = x,
    y = y,
    hp = hp,
    maxHp = maxHp,
    onDied = onDied
) {
    // Parametre špeciálneho rozbehového útoku (Charge)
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

    // Runtime stav aktívneho zamierenia / rozbehu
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

    // Parametre špeciálneho útoku Zavytie svorky (Pack Howl) — spúšťa sa každých -25 % HP (75 %, 50 %, 25 %) bez zastavenia
    var nextHowlHpThreshold: Float = 1f - HOWL_HP_THRESHOLD_STEP
    var howlBuffDurationSeconds: Float = HOWL_BUFF_DURATION_SECONDS
    var howlSpeedBonus: Float = HOWL_SPEED_BONUS
    var howlDamageBonus: Float = HOWL_DAMAGE_BONUS
    var howlCritBonus: Float = HOWL_CRIT_BONUS
    var howlAnimDurationSeconds: Float = HOWL_ANIM_DURATION_SECONDS
    var isHowlingAnimationActive: Boolean = false
    var howlAnimElapsedSeconds: Float = 0f

    // Parametre a stav tretieho špeciálneho útoku (Privolanie extra vlkov / Summon Pack)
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
        name = Config.name
        speed = Config.speed
        radius = Config.radius
        attackDamage = Config.damagePerSecond
        critChance = Config.critChance
        isBoss = true
    }

    /**
     * Počas prípravy (šípky) a samotného rozbehu nespúšťame bežný kontaktný útok za 2 HP,
     * aby pri zásahu rozbehom hráč dostal presne 10 poškodenia bez zdvojeného zásahu.
     */
    override fun performAttack(player: Player) {
        if (chargeState == AlphaWolfChargeState.TELEGRAPHING || chargeState == AlphaWolfChargeState.CHARGING) {
            return
        }
        super.performAttack(player)
    }

    /**
     * Aktualizuje pohyb bossa podľa aktuálnej fázy rozbehového útoku:
     * - TELEGRAPHING: boss stojí prikrčený v smere šípky a pripravuje sa na skok.
     * - CHARGING: boss beží vysokou rýchlosťou priamo v zamknutom smere až po cieľovú vzdialenosť.
     * - RECOVERING: krátke dobrzdenie po minutí cieľa.
     * - IDLE: klasické prenasledovanie hráča.
     */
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

    /**
     * Riadi logiku špeciálneho rozbehového útoku (odpočet, zamierenie so šípkou, kolízia počas rozbehu
     * s poškodením 10 a prebehnutie za hráča pri minutí).
     */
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
                // Ak netrafí hráča, prebehne ešte kus (chargeOvershootDistance) za jeho zamknutú pozíciu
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

    /**
     * Riadi druhý špeciálny útok (Zavytie svorky / Pack Howl):
     * - Spustí sa vždy pri strate každých 25 % maximálneho HP (pri 75 %, 50 % a 25 % HP).
     * - Boss sa pri zavytí NEZASTAVÍ, pokračuje v bežnom pohybe.
     * - Spustí animáciu zavytia a na 10 s zvýši sebe aj všetkým ostatným živým vlkom v hre:
     *   rýchlosť +10, poškodenie +5, šancu na kritický útok +30 %.
     */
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

            // Aplikujeme buff sebe
            applyHowlBuff(
                durationSeconds = howlBuffDurationSeconds,
                speedBonus = howlSpeedBonus,
                damageBonus = howlDamageBonus,
                critChanceBonus = howlCritBonus
            )

            // Rovnaký buff aplikujeme všetkým ostatným živým vlkom na bojisku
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

    /**
     * Riadi tretí špeciálny útok (Privolanie extra vlkov / Summon Pack):
     * - Spustí sa 2× za súboj: pri poklese HP na 70 % a na 45 %.
     * - Pri každom spustení zavolá [onSummonWolves] s počtom extra vlkov na spawnutie (štandardne 6),
     *   ktorí sa objavia okolo bossa s aktuálnymi štatistikami bežného [WildWolf] nad rámec limitu spawnov.
     */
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

        // Parametre rozbehového útoku (Charge)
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

        // Parametre útoku Zavytie svorky (Pack Howl) — každých -25 % HP (75 %, 50 %, 25 %)
        const val HOWL_HP_THRESHOLD_STEP: Float = 0.25f
        const val HOWL_BUFF_DURATION_SECONDS: Float = 10.0f
        const val HOWL_ANIM_DURATION_SECONDS: Float = 1.4f
        const val HOWL_SPEED_BONUS: Float = 10.0f
        const val HOWL_DAMAGE_BONUS: Float = 5.0f
        const val HOWL_CRIT_BONUS: Float = 0.30f

        // Parametre útoku Privolanie extra vlkov (Summon Pack) — pri 70 % a 45 % HP
        const val SUMMON_WOLF_COUNT: Int = 6
        const val SUMMON_SPAWN_RADIUS: Float = 165f
        const val SUMMON_ANIM_DURATION_SECONDS: Float = 0.9f
        val SUMMON_HP_THRESHOLDS: FloatArray = floatArrayOf(0.70f, 0.45f)

        /**
         * Konfigurácia a spawn pravidlá pre bossa Alfa Wild Wolf.
         */
        val Config = EnemyTypeConfig(
            typeId = "alpha_wild_wolf_boss",
            name = BOSS_NAME,
            baseHp = WildWolf.Config.baseHp * HP_MULTIPLIER_OF_WILD_WOLF,
            startTimeSeconds = 0f,
            spawnIntervalSeconds = 0f,
            warmupDurationSeconds = 0f,
            warmupSpawnQuantity = 1,
            targetSpawnQuantity = 1,
            endTimeSeconds = null,
            endPlayerLevel = null,
            maxTotalSpawns = 1,
            maxActiveCount = 1,
            requiredKillsTypeId = WildWolf.Config.typeId,
            requiredKillsCount = REQUIRED_WILD_WOLF_KILLS,
            hpScaleSourceTypeId = WildWolf.Config.typeId,
            hpScaleMultiplier = HP_MULTIPLIER_OF_WILD_WOLF,
            isBoss = true,
            speed = BOSS_SPEED,
            damagePerSecond = WildWolf.Config.damagePerSecond,
            critChance = BOSS_CRIT_CHANCE,
            radius = WildWolf.Config.radius * SIZE_MULTIPLIER
        )
    }
}
