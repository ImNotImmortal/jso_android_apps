package com.example.tosurvivevalhalla.enemies.aurochs

import com.example.tosurvivevalhalla.enemies.Enemy
import com.example.tosurvivevalhalla.enemies.EnemyTypeConfig

/**
 * Bežný nepriateľ — **Tundrový zubor** (*Tundra Aurochs*).
 * - Základné HP: `20` (škáluje sa aditívne podľa levelu a času od štartu).
 * - Základná rýchlosť: `180 px/s`, každých `5.0 s` sa na `2.0 s` zrýchli na `220 px/s`.
 * - Regenerácia životov: `0.5 HP` každú sekundu (počas boja, nepresiahne `maxHp`).
 * - Kontaktné poškodenie: `2.0 HP` každú sekundu (`attackCooldownDuration = 1.0 s`).
 * - Maximálny okamžitý počet na mape naraz: `15`.
 */
class TundraAurochs(
    x: Float = 0f,
    y: Float = 0f,
    hp: Int = Config.baseHp,
    maxHp: Int = hp,
    onDied: (Float, Float) -> Unit = { _, _ -> }
) : Enemy(
    typeId = Config.typeId,
    x = x,
    y = y,
    hp = hp,
    maxHp = maxHp,
    onDied = onDied
) {
    // Parametre zrýchľovacieho útoku (každých 5 s na 2 s zrýchli zo 180 na 220 px/s)
    var sprintCooldownSeconds: Float = SPRINT_COOLDOWN_SECONDS
    var sprintDurationSeconds: Float = SPRINT_DURATION_SECONDS
    var sprintSpeedBonus: Float = SPRINT_SPEED_BONUS
    var sprintCooldownTimer: Float = SPRINT_COOLDOWN_SECONDS
    var sprintRemainingSeconds: Float = 0f
    private var appliedSprintSpeedBonus: Float = 0f

    val isSprinting: Boolean
        get() = sprintRemainingSeconds > 0f

    // Parametre regenerácie životov (0.5 HP každú sekundu)
    var hpRegenPerSecond: Float = HP_REGEN_PER_SECOND
    private var hpRegenAccumulator: Float = 0f

    // Krátky vizuálny efekt pri doplnení HP regeneráciou
    var regenPulseTimer: Float = 0f

    init {
        name = Config.name
        speed = Config.speed
        radius = Config.radius
        attackDamage = Config.damagePerSecond
        critChance = Config.critChance
        attackCooldownDuration = ATTACK_COOLDOWN_SECONDS
    }

    override fun update(deltaTime: Float, targetX: Float, targetY: Float, playerRadius: Float) {
        if (!isAlive) return

        updateSprintBoost(deltaTime)
        updateHealthRegeneration(deltaTime)

        super.update(deltaTime, targetX, targetY, playerRadius)
    }

    /**
     * Každých [sprintCooldownSeconds] (5 s) aktivuje na [sprintDurationSeconds] (2 s)
     * zrýchlenie o +40 px/s (zo 180 na 220 px/s).
     */
    private fun updateSprintBoost(deltaTime: Float) {
        if (sprintRemainingSeconds > 0f) {
            sprintRemainingSeconds = (sprintRemainingSeconds - deltaTime).coerceAtLeast(0f)
            if (sprintRemainingSeconds <= 0f) {
                endSprint()
            }
        } else {
            sprintCooldownTimer = (sprintCooldownTimer - deltaTime).coerceAtLeast(0f)
            if (sprintCooldownTimer <= 0f && sprintDurationSeconds > 0f) {
                startSprint()
            }
        }
    }

    private fun startSprint() {
        appliedSprintSpeedBonus = sprintSpeedBonus
        speed += appliedSprintSpeedBonus
        sprintRemainingSeconds = sprintDurationSeconds
    }

    private fun endSprint() {
        speed -= appliedSprintSpeedBonus
        appliedSprintSpeedBonus = 0f
        sprintRemainingSeconds = 0f
        sprintCooldownTimer = sprintCooldownSeconds
    }

    /**
     * Priebežne regeneruje životy rýchlosťou [hpRegenPerSecond] (predvolene 0.5 HP/s -> +1 HP každé 2 s).
     */
    private fun updateHealthRegeneration(deltaTime: Float) {
        if (regenPulseTimer > 0f) {
            regenPulseTimer = (regenPulseTimer - deltaTime).coerceAtLeast(0f)
        }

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

    override fun takeDamage(amount: Int) {
        super.takeDamage(amount)
        if (!isAlive) {
            if (appliedSprintSpeedBonus != 0f) {
                speed -= appliedSprintSpeedBonus
                appliedSprintSpeedBonus = 0f
            }
            sprintRemainingSeconds = 0f
            hpRegenAccumulator = 0f
        }
    }

    companion object {
        const val BASE_SPEED: Float = 180f
        const val SPRINT_SPEED: Float = 220f
        const val SPRINT_SPEED_BONUS: Float = SPRINT_SPEED - BASE_SPEED
        const val SPRINT_COOLDOWN_SECONDS: Float = 5.0f
        const val SPRINT_DURATION_SECONDS: Float = 2.0f
        const val HP_REGEN_PER_SECOND: Float = 0.5f
        const val ATTACK_COOLDOWN_SECONDS: Float = 1.0f
        const val REGEN_PULSE_DURATION_SECONDS: Float = 0.55f

        /**
         * Konfigurácia škálovania a spawn pravidiel pre Tundrového zubra.
         */
        val Config = EnemyTypeConfig(
            typeId = "tundra_aurochs",
            name = "Tundrový zubor",
            baseHp = 20,
            startTimeSeconds = 0f,
            spawnIntervalSeconds = 0.5f,
            warmupDurationSeconds = 20f,
            warmupSpawnQuantity = 2,
            targetSpawnQuantity = 5,
            endTimeSeconds = null,
            endPlayerLevel = null,
            maxTotalSpawns = null,
            maxActiveCount = 15,
            speed = BASE_SPEED,
            damagePerSecond = 2.0f,
            critChance = 0f,
            radius = 44f
        )
    }
}
