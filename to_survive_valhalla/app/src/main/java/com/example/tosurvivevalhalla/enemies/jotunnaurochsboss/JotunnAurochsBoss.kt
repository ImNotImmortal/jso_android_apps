package com.example.tosurvivevalhalla.enemies.jotunnaurochsboss

import com.example.tosurvivevalhalla.enemies.Enemy
import com.example.tosurvivevalhalla.enemies.EnemyTypeConfig
import com.example.tosurvivevalhalla.enemies.aurochs.TundraAurochs
import com.example.tosurvivevalhalla.player.Player
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Aktívny špeciálny útok bossa [JotunnAurochsBoss].
 */
enum class JotunnAurochsAttackType {
    NONE,
    AUROCHS_CHARGE,
    CRUSHING_STOMP,
    FRONT_HOOF_SLAM
}

/**
 * Podfáza rozbehového útoku ([JotunnAurochsAttackType.AUROCHS_CHARGE]).
 */
enum class JotunnAurochsChargePhase {
    TELEGRAPHING,
    CHARGING,
    RECOVERING
}

/**
 * Boss nepriateľ **Jotunn Aurochs** (vizuálny model *Kráľ Tundry*).
 * - Spawne sa 1× za hru po zabití 100 ks bežných nepriateľov typu [TundraAurochs].
 * - Má 2× väčšie rozmery aj kolízny polomer (`88 px`) ako bežný [TundraAurochs].
 * - Má 10-násobok aktuálnych škálovaných životov (HP) bežného [TundraAurochs] v momente svojho spawnu.
 * - Kontaktné poškodenie: `5.0 HP` každú `1.0 s`.
 * - Regenerácia životov: `0.5 HP` každú sekundu (`+1 HP` každé `2.0 s`, nepresiahne `maxHp`).
 * - **Útok 1 — Aurochs Charge (`75 %`, `50 %`, `25 %` HP):**
 *   Rozbehne sa na hráča po krátkom zamierení so šípkou; ak hráča naberie, udelí mu `10 HP` poškodenia,
 *   spomalí hráča o `50 px/s` na `3.0 s` a obnoví sebe `5 %` zo svojho maximálneho HP.
 * - **Útok 2 — Drtivý dupot (`90 %`, `60 %`, `40 %` HP):**
 *   Zastaví sa na `1.0 s`, zadupe všetkými nohami a vytvorí 2 po sebe idúce kruhové vlny
 *   (polomer `130 px` a `200 px`, každá po `5 HP`), následne pokračuje v naháňaní hráča.
 * - **Útok 3 — Zemný otras prednými nohami (`95 %`, `50 %`, `20 %` HP):**
 *   Vzopne sa a zadupe prednými nohami, čím udelí poškodenie `10 HP` okolo seba v polomere `500 px`.
 * - Nesie príznak `isBoss = true` a po smrti dropne červenú XP guličku (+1 celý level).
 */
class JotunnAurochsBoss(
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
    // --- Regenerácia životov (0.5 HP/s) ---
    var hpRegenPerSecond: Float = HP_REGEN_PER_SECOND
    private var hpRegenAccumulator: Float = 0f
    var regenPulseTimer: Float = 0f
    var chargeHealPulseTimer: Float = 0f

    // --- Fronta a stav špeciálnych útokov ---
    var activeAttack: JotunnAurochsAttackType = JotunnAurochsAttackType.NONE
        private set
    private val pendingAttacks = ArrayDeque<JotunnAurochsAttackType>()

    var nextChargeThresholdIndex: Int = 0
    var nextStompThresholdIndex: Int = 0
    var nextFrontSlamThresholdIndex: Int = 0

    // --- Útok 1: Aurochs Charge (75 %, 50 %, 25 % HP) ---
    var chargePhase: JotunnAurochsChargePhase = JotunnAurochsChargePhase.TELEGRAPHING
        private set
    var chargeTelegraphDurationSeconds: Float = CHARGE_TELEGRAPH_DURATION_SECONDS
    var chargeRecoveryDurationSeconds: Float = CHARGE_RECOVERY_DURATION_SECONDS
    var chargeSpeed: Float = CHARGE_SPEED
    var chargeDamage: Float = CHARGE_DAMAGE
    var chargeSlowDurationSeconds: Float = CHARGE_SLOW_DURATION_SECONDS
    var chargeSlowSpeedReduction: Float = CHARGE_SLOW_SPEED_REDUCTION
    var chargeHitHealFraction: Float = CHARGE_HIT_HEAL_FRACTION
    var chargeOvershootDistance: Float = CHARGE_OVERSHOOT_DISTANCE
    var chargeMinDistance: Float = CHARGE_MIN_DISTANCE
    var chargeMaxDistance: Float = CHARGE_MAX_DISTANCE

    var chargeDirX: Float = 1f
    var chargeDirY: Float = 0f
    var chargeStartX: Float = x
    var chargeStartY: Float = y
    var prevChargeX: Float = x
    var prevChargeY: Float = y
    var chargeTargetDistance: Float = 0f
    var chargeTraveledDistance: Float = 0f
    var chargePhaseElapsedSeconds: Float = 0f
    var hasHitPlayerDuringCharge: Boolean = false

    val isTelegraphingCharge: Boolean
        get() = activeAttack == JotunnAurochsAttackType.AUROCHS_CHARGE &&
            chargePhase == JotunnAurochsChargePhase.TELEGRAPHING

    val isCharging: Boolean
        get() = activeAttack == JotunnAurochsAttackType.AUROCHS_CHARGE &&
            chargePhase == JotunnAurochsChargePhase.CHARGING

    val chargeTelegraphProgress: Float
        get() = if (!isTelegraphingCharge || chargeTelegraphDurationSeconds <= 0f) {
            0f
        } else {
            (chargePhaseElapsedSeconds / chargeTelegraphDurationSeconds).coerceIn(0f, 1f)
        }

    // --- Útok 2: Drtivý dupot (90 %, 60 %, 40 % HP; zastaví sa na 1 s, vlny 130 px a 200 px za 5 HP) ---
    var stompPauseDurationSeconds: Float = STOMP_PAUSE_DURATION_SECONDS
    var stompWave1TriggerTimeSeconds: Float = STOMP_WAVE1_TRIGGER_TIME_SECONDS
    var stompWave2TriggerTimeSeconds: Float = STOMP_WAVE2_TRIGGER_TIME_SECONDS
    var stompWave1Radius: Float = STOMP_WAVE1_RADIUS
    var stompWave2Radius: Float = STOMP_WAVE2_RADIUS
    var stompWaveDamage: Float = STOMP_WAVE_DAMAGE
    var stompElapsedSeconds: Float = 0f
    var stompWave1Fired: Boolean = false
    var stompWave2Fired: Boolean = false

    // Doznievajúce vizuálne časovače kruhových vĺn dupotu (nulová alokácia)
    var stompWave1VisualTimer: Float = 0f
    var stompWave2VisualTimer: Float = 0f
    var stompOriginX: Float = x
    var stompOriginY: Float = y

    val isCrushingStomping: Boolean
        get() = activeAttack == JotunnAurochsAttackType.CRUSHING_STOMP

    val stompProgress: Float
        get() = if (!isCrushingStomping || stompPauseDurationSeconds <= 0f) {
            0f
        } else {
            (stompElapsedSeconds / stompPauseDurationSeconds).coerceIn(0f, 1f)
        }

    // --- Útok 3: Zemný otras prednými nohami (95 %, 50 %, 20 % HP; polomer 500 px, 10 HP) ---
    var frontSlamWindupSeconds: Float = FRONT_SLAM_WINDUP_SECONDS
    var frontSlamTotalDurationSeconds: Float = FRONT_SLAM_TOTAL_DURATION_SECONDS
    var frontSlamRadius: Float = FRONT_SLAM_RADIUS
    var frontSlamDamage: Float = FRONT_SLAM_DAMAGE
    var frontSlamElapsedSeconds: Float = 0f
    var frontSlamImpactFired: Boolean = false

    // Doznievajúci vizuálny časovač 500 px otrasu
    var frontSlamWaveVisualTimer: Float = 0f
    var frontSlamOriginX: Float = x
    var frontSlamOriginY: Float = y

    val isFrontHoofSlamming: Boolean
        get() = activeAttack == JotunnAurochsAttackType.FRONT_HOOF_SLAM

    val frontSlamWindupProgress: Float
        get() = if (!isFrontHoofSlamming || frontSlamWindupSeconds <= 0f) {
            0f
        } else {
            (frontSlamElapsedSeconds / frontSlamWindupSeconds).coerceIn(0f, 1f)
        }

    init {
        name = Config.name
        speed = Config.speed
        radius = Config.radius
        attackDamage = Config.damagePerSecond
        critChance = Config.critChance
        attackCooldownDuration = ATTACK_COOLDOWN_SECONDS
        isBoss = true
    }

    /**
     * Počas prípravy a samotného rozbehu Aurochs Charge nepotláčame iba bežný pohyb,
     * ale aj kontaktný útok za 5 HP, aby hráč pri nabratí dostal presne 10 HP bez zdvojenia.
     */
    override fun performAttack(player: Player) {
        if (isTelegraphingCharge || isCharging) {
            return
        }
        super.performAttack(player)
    }

    override fun update(deltaTime: Float, targetX: Float, targetY: Float, playerRadius: Float) {
        if (!isAlive) return

        updateHealthRegeneration(deltaTime)
        updateVisualEffectTimers(deltaTime)

        when (activeAttack) {
            JotunnAurochsAttackType.AUROCHS_CHARGE -> {
                updateHowlBuff(deltaTime)
                if (attackCooldownTimer > 0f) {
                    attackCooldownTimer = (attackCooldownTimer - deltaTime).coerceAtLeast(0f)
                }
                when (chargePhase) {
                    JotunnAurochsChargePhase.TELEGRAPHING -> {
                        isMoving = false
                        isFacingRight = chargeDirX >= 0f
                        animTime += deltaTime * 6.5f
                    }
                    JotunnAurochsChargePhase.CHARGING -> {
                        prevChargeX = x
                        prevChargeY = y
                        val remaining = (chargeTargetDistance - chargeTraveledDistance).coerceAtLeast(0f)
                        val step = minOf(chargeSpeed * deltaTime, remaining)
                        x += chargeDirX * step
                        y += chargeDirY * step
                        chargeTraveledDistance += step
                        isMoving = true
                        isFacingRight = chargeDirX >= 0f
                        animTime += deltaTime * (chargeSpeed / 22.0f)
                    }
                    JotunnAurochsChargePhase.RECOVERING -> {
                        isMoving = false
                        animTime += deltaTime * 3.0f
                    }
                }
            }

            JotunnAurochsAttackType.CRUSHING_STOMP,
            JotunnAurochsAttackType.FRONT_HOOF_SLAM -> {
                // Počas Drtivého dupotu (1 s) aj úderu prednými nohami boss stojí na mieste
                updateHowlBuff(deltaTime)
                if (attackCooldownTimer > 0f) {
                    attackCooldownTimer = (attackCooldownTimer - deltaTime).coerceAtLeast(0f)
                }
                isMoving = false
                animTime += deltaTime * 5.0f
            }

            JotunnAurochsAttackType.NONE -> {
                super.update(deltaTime, targetX, targetY, playerRadius)
            }
        }
    }

    /**
     * Riadi všetky 3 HP-prahové špeciálne útoky bossa a ich frontu (vrátane súbehu na 50 % HP).
     */
    fun updateSpecialAttacks(deltaTime: Float, player: Player) {
        if (!isAlive || player.isDead) {
            activeAttack = JotunnAurochsAttackType.NONE
            pendingAttacks.clear()
            return
        }

        // 1. Overíme prahy HP pre všetky 3 útoky a zaradíme novospustené útoky do fronty
        enqueueTriggeredThresholdAttacks()

        // 2. Ak neprebieha žiadny útok, spustíme ďalší z fronty
        if (activeAttack == JotunnAurochsAttackType.NONE && pendingAttacks.isNotEmpty()) {
            startAttack(pendingAttacks.removeFirst(), player)
        }

        // 3. Aktualizujeme práve prebiehajúci útok
        when (activeAttack) {
            JotunnAurochsAttackType.AUROCHS_CHARGE -> updateAurochsCharge(deltaTime, player)
            JotunnAurochsAttackType.CRUSHING_STOMP -> updateCrushingStomp(deltaTime, player)
            JotunnAurochsAttackType.FRONT_HOOF_SLAM -> updateFrontHoofSlam(deltaTime, player)
            JotunnAurochsAttackType.NONE -> Unit
        }
    }

    private fun enqueueTriggeredThresholdAttacks() {
        if (maxHp <= 0) return
        val hpRatio = hp.toFloat() / maxHp.toFloat()

        while (
            nextChargeThresholdIndex < CHARGE_HP_THRESHOLDS.size &&
            hpRatio <= CHARGE_HP_THRESHOLDS[nextChargeThresholdIndex] + THRESHOLD_EPSILON
        ) {
            nextChargeThresholdIndex++
            pendingAttacks.addLast(JotunnAurochsAttackType.AUROCHS_CHARGE)
        }

        while (
            nextStompThresholdIndex < STOMP_HP_THRESHOLDS.size &&
            hpRatio <= STOMP_HP_THRESHOLDS[nextStompThresholdIndex] + THRESHOLD_EPSILON
        ) {
            nextStompThresholdIndex++
            pendingAttacks.addLast(JotunnAurochsAttackType.CRUSHING_STOMP)
        }

        while (
            nextFrontSlamThresholdIndex < FRONT_SLAM_HP_THRESHOLDS.size &&
            hpRatio <= FRONT_SLAM_HP_THRESHOLDS[nextFrontSlamThresholdIndex] + THRESHOLD_EPSILON
        ) {
            nextFrontSlamThresholdIndex++
            pendingAttacks.addLast(JotunnAurochsAttackType.FRONT_HOOF_SLAM)
        }
    }

    private fun startAttack(type: JotunnAurochsAttackType, player: Player) {
        activeAttack = type
        when (type) {
            JotunnAurochsAttackType.AUROCHS_CHARGE -> {
                val dx = player.x - x
                val dy = player.y - y
                val dist = sqrt(dx * dx + dy * dy)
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
                chargePhaseElapsedSeconds = 0f
                hasHitPlayerDuringCharge = false
                isFacingRight = chargeDirX >= 0f
                isMoving = false
                chargePhase = JotunnAurochsChargePhase.TELEGRAPHING
            }

            JotunnAurochsAttackType.CRUSHING_STOMP -> {
                stompElapsedSeconds = 0f
                stompWave1Fired = false
                stompWave2Fired = false
                stompOriginX = x
                stompOriginY = y
                isMoving = false
            }

            JotunnAurochsAttackType.FRONT_HOOF_SLAM -> {
                frontSlamElapsedSeconds = 0f
                frontSlamImpactFired = false
                frontSlamOriginX = x
                frontSlamOriginY = y
                isMoving = false
            }

            JotunnAurochsAttackType.NONE -> Unit
        }
    }

    private fun updateAurochsCharge(deltaTime: Float, player: Player) {
        when (chargePhase) {
            JotunnAurochsChargePhase.TELEGRAPHING -> {
                chargePhaseElapsedSeconds += deltaTime
                if (chargePhaseElapsedSeconds >= chargeTelegraphDurationSeconds) {
                    chargeStartX = x
                    chargeStartY = y
                    prevChargeX = x
                    prevChargeY = y
                    chargeTraveledDistance = 0f
                    chargePhaseElapsedSeconds = 0f
                    hasHitPlayerDuringCharge = false
                    isMoving = true
                    isFacingRight = chargeDirX >= 0f
                    chargePhase = JotunnAurochsChargePhase.CHARGING
                }
            }

            JotunnAurochsChargePhase.CHARGING -> {
                val hitDist = radius + player.radius
                if (!hasHitPlayerDuringCharge &&
                    distanceSqPointToSegment(player.x, player.y, prevChargeX, prevChargeY, x, y) <= hitDist * hitDist
                ) {
                    hasHitPlayerDuringCharge = true
                    player.takeDamage(chargeDamage)
                    player.applySlow(chargeSlowDurationSeconds, chargeSlowSpeedReduction)

                    // Obnova 5 % z maximálneho HP bossa pri nabratí hráča
                    val healAmount = (maxHp * chargeHitHealFraction).roundToInt().coerceAtLeast(1)
                    hp = (hp + healAmount).coerceAtMost(maxHp)
                    chargeHealPulseTimer = CHARGE_HEAL_PULSE_DURATION_SECONDS
                    regenPulseTimer = REGEN_PULSE_DURATION_SECONDS

                    attackCooldownTimer = attackCooldownDuration
                    activeAttack = JotunnAurochsAttackType.NONE
                    return
                }

                if (chargeTraveledDistance >= chargeTargetDistance - 0.5f) {
                    chargePhase = JotunnAurochsChargePhase.RECOVERING
                    chargePhaseElapsedSeconds = 0f
                    isMoving = false
                }
            }

            JotunnAurochsChargePhase.RECOVERING -> {
                chargePhaseElapsedSeconds += deltaTime
                if (chargePhaseElapsedSeconds >= chargeRecoveryDurationSeconds) {
                    activeAttack = JotunnAurochsAttackType.NONE
                }
            }
        }
    }

    private fun updateCrushingStomp(deltaTime: Float, player: Player) {
        stompElapsedSeconds += deltaTime
        stompOriginX = x
        stompOriginY = y

        // 1. kruhová vlna (polomer 130 px, 5 HP)
        if (!stompWave1Fired && stompElapsedSeconds >= stompWave1TriggerTimeSeconds) {
            stompWave1Fired = true
            stompWave1VisualTimer = STOMP_WAVE_VISUAL_DURATION_SECONDS
            applyCircularDamage(player, stompOriginX, stompOriginY, stompWave1Radius, stompWaveDamage)
        }

        // 2. kruhová vlna (polomer 200 px, 5 HP)
        if (!stompWave2Fired && stompElapsedSeconds >= stompWave2TriggerTimeSeconds) {
            stompWave2Fired = true
            stompWave2VisualTimer = STOMP_WAVE_VISUAL_DURATION_SECONDS
            applyCircularDamage(player, stompOriginX, stompOriginY, stompWave2Radius, stompWaveDamage)
        }

        // Po 1.0 s pauzy pokračuje boss v naháňaní hráča
        if (stompElapsedSeconds >= stompPauseDurationSeconds) {
            activeAttack = JotunnAurochsAttackType.NONE
        }
    }

    private fun updateFrontHoofSlam(deltaTime: Float, player: Player) {
        frontSlamElapsedSeconds += deltaTime
        frontSlamOriginX = x
        frontSlamOriginY = y

        // Úder prednými nohami (polomer 500 px, 10 HP)
        if (!frontSlamImpactFired && frontSlamElapsedSeconds >= frontSlamWindupSeconds) {
            frontSlamImpactFired = true
            frontSlamWaveVisualTimer = FRONT_SLAM_WAVE_VISUAL_DURATION_SECONDS
            applyCircularDamage(player, frontSlamOriginX, frontSlamOriginY, frontSlamRadius, frontSlamDamage)
        }

        if (frontSlamElapsedSeconds >= frontSlamTotalDurationSeconds) {
            activeAttack = JotunnAurochsAttackType.NONE
        }
    }

    private fun applyCircularDamage(
        player: Player,
        centerX: Float,
        centerY: Float,
        damageRadius: Float,
        damage: Float
    ) {
        if (player.isDead) return
        val dx = player.x - centerX
        val dy = player.y - centerY
        if (dx * dx + dy * dy <= damageRadius * damageRadius) {
            player.takeDamage(damage)
        }
    }

    /**
     * Priebežne regeneruje životy rýchlosťou [hpRegenPerSecond] (predvolene 0.5 HP/s -> +1 HP každé 2 s).
     */
    private fun updateHealthRegeneration(deltaTime: Float) {
        if (hpRegenPerSecond <= 0f || hp >= maxHp) {
            hpRegenAccumulator = 0f
            return
        }

        hpRegenAccumulator += hpRegenPerSecond * deltaTime
        if (hpRegenAccumulator >= 1.0f) {
            val healed = hpRegenAccumulator.toInt()
            hp = (hp + healed).coerceAtMost(maxHp)
            hpRegenAccumulator -= healed
            regenPulseTimer = REGEN_PULSE_DURATION_SECONDS
            if (hp >= maxHp) {
                hpRegenAccumulator = 0f
            }
        }
    }

    private fun updateVisualEffectTimers(deltaTime: Float) {
        if (regenPulseTimer > 0f) {
            regenPulseTimer = (regenPulseTimer - deltaTime).coerceAtLeast(0f)
        }
        if (chargeHealPulseTimer > 0f) {
            chargeHealPulseTimer = (chargeHealPulseTimer - deltaTime).coerceAtLeast(0f)
        }
        if (stompWave1VisualTimer > 0f) {
            stompWave1VisualTimer = (stompWave1VisualTimer - deltaTime).coerceAtLeast(0f)
        }
        if (stompWave2VisualTimer > 0f) {
            stompWave2VisualTimer = (stompWave2VisualTimer - deltaTime).coerceAtLeast(0f)
        }
        if (frontSlamWaveVisualTimer > 0f) {
            frontSlamWaveVisualTimer = (frontSlamWaveVisualTimer - deltaTime).coerceAtLeast(0f)
        }
    }

    override fun takeDamage(amount: Int) {
        super.takeDamage(amount)
        if (!isAlive) {
            activeAttack = JotunnAurochsAttackType.NONE
            pendingAttacks.clear()
            hpRegenAccumulator = 0f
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
        const val BOSS_NAME: String = "Jotunn Aurochs"
        const val SIZE_MULTIPLIER: Float = 2.0f
        const val HP_MULTIPLIER_OF_TUNDRA_AUROCHS: Int = 10
        const val REQUIRED_TUNDRA_AUROCHS_KILLS: Int = 100
        const val BASE_SPEED: Float = TundraAurochs.BASE_SPEED
        const val BASE_DAMAGE_PER_SECOND: Float = 5.0f
        const val ATTACK_COOLDOWN_SECONDS: Float = 1.0f
        const val HP_REGEN_PER_SECOND: Float = 0.5f

        private const val THRESHOLD_EPSILON: Float = 0.0001f

        // Útok 1: Aurochs Charge (75 %, 50 %, 25 % HP)
        val CHARGE_HP_THRESHOLDS: FloatArray = floatArrayOf(0.75f, 0.50f, 0.25f)
        const val CHARGE_TELEGRAPH_DURATION_SECONDS: Float = 0.75f
        const val CHARGE_RECOVERY_DURATION_SECONDS: Float = 0.35f
        const val CHARGE_SPEED: Float = 760f
        const val CHARGE_DAMAGE: Float = 10.0f
        const val CHARGE_SLOW_DURATION_SECONDS: Float = 3.0f
        const val CHARGE_SLOW_SPEED_REDUCTION: Float = 50.0f
        const val CHARGE_HIT_HEAL_FRACTION: Float = 0.05f
        const val CHARGE_OVERSHOOT_DISTANCE: Float = 360f
        const val CHARGE_MIN_DISTANCE: Float = 480f
        const val CHARGE_MAX_DISTANCE: Float = 1300f

        // Útok 2: Drtivý dupot (90 %, 60 %, 40 % HP)
        val STOMP_HP_THRESHOLDS: FloatArray = floatArrayOf(0.90f, 0.60f, 0.40f)
        const val STOMP_PAUSE_DURATION_SECONDS: Float = 1.0f
        const val STOMP_WAVE1_TRIGGER_TIME_SECONDS: Float = 0.45f
        const val STOMP_WAVE2_TRIGGER_TIME_SECONDS: Float = 0.80f
        const val STOMP_WAVE1_RADIUS: Float = 130f
        const val STOMP_WAVE2_RADIUS: Float = 200f
        const val STOMP_WAVE_DAMAGE: Float = 5.0f
        const val STOMP_WAVE_VISUAL_DURATION_SECONDS: Float = 0.45f

        // Útok 3: Zemný otras prednými nohami (95 %, 50 %, 20 % HP)
        val FRONT_SLAM_HP_THRESHOLDS: FloatArray = floatArrayOf(0.95f, 0.50f, 0.20f)
        const val FRONT_SLAM_WINDUP_SECONDS: Float = 0.75f
        const val FRONT_SLAM_TOTAL_DURATION_SECONDS: Float = 1.0f
        const val FRONT_SLAM_RADIUS: Float = 500f
        const val FRONT_SLAM_DAMAGE: Float = 10.0f
        const val FRONT_SLAM_WAVE_VISUAL_DURATION_SECONDS: Float = 0.55f

        // Trvanie vizuálnych efektov liečenia
        const val REGEN_PULSE_DURATION_SECONDS: Float = 0.55f
        const val CHARGE_HEAL_PULSE_DURATION_SECONDS: Float = 0.85f

        /**
         * Konfigurácia a spawn pravidlá pre bossa Jotunn Aurochs.
         */
        val Config = EnemyTypeConfig(
            typeId = "jotunn_aurochs_boss",
            name = BOSS_NAME,
            baseHp = TundraAurochs.Config.baseHp * HP_MULTIPLIER_OF_TUNDRA_AUROCHS,
            startTimeSeconds = 0f,
            spawnIntervalSeconds = 0f,
            warmupDurationSeconds = 0f,
            warmupSpawnQuantity = 1,
            targetSpawnQuantity = 1,
            endTimeSeconds = null,
            endPlayerLevel = null,
            maxTotalSpawns = 1,
            maxActiveCount = 1,
            requiredKillsTypeId = TundraAurochs.Config.typeId,
            requiredKillsCount = REQUIRED_TUNDRA_AUROCHS_KILLS,
            hpScaleSourceTypeId = TundraAurochs.Config.typeId,
            hpScaleMultiplier = HP_MULTIPLIER_OF_TUNDRA_AUROCHS,
            isBoss = true,
            speed = BASE_SPEED,
            damagePerSecond = BASE_DAMAGE_PER_SECOND,
            critChance = 0f,
            radius = TundraAurochs.Config.radius * SIZE_MULTIPLIER
        )
    }
}
