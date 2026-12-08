package com.example.tosurvivevalhalla.nonplayercharacters.enemies.aurochs

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyBaseConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeConfig

/**
 * Bežný nepriateľ — **Tundrový zubor** (*Tundra Aurochs*).
 * - Základné HP: `5`.
 * - Základná rýchlosť: `180 px/s`, každých `5.0 s` sa na `2.0 s` zrýchli na `220 px/s`.
 * - Regenerácia životov: `0.5 HP` každú sekundu.
 * - Kontaktné poškodenie: `2.0 HP` každú sekundu.
 */
class TundraAurochs(
    x: Float = 0f,
    y: Float = 0f,
    hp: Int = BASE_CONFIG.baseHp,
    maxHp: Int = hp,
    onDied: (Float, Float) -> Unit = { _, _ -> }
) : Enemy(
    typeId = BASE_CONFIG.typeId,
    x = x,
    y = y,
    hp = hp,
    maxHp = maxHp,
    onDied = onDied
) {
    var sprintCooldownSeconds: Float = SPRINT_COOLDOWN_SECONDS
    var sprintDurationSeconds: Float = SPRINT_DURATION_SECONDS
    var sprintSpeedBonus: Float = SPRINT_SPEED_BONUS
    var sprintCooldownTimer: Float = SPRINT_COOLDOWN_SECONDS
    var sprintRemainingSeconds: Float = 0f
    private var appliedSprintSpeedBonus: Float = 0f

    val isSprinting: Boolean
        get() = sprintRemainingSeconds > 0f

    var hpRegenPerSecond: Float = HP_REGEN_PER_SECOND
    private var hpRegenAccumulator: Float = 0f

    var regenPulseTimer: Float = 0f

    init {
        name = BASE_CONFIG.name
        speed = BASE_CONFIG.baseSpeed
        radius = BASE_CONFIG.baseRadius
        attackDamage = BASE_CONFIG.baseDamagePerSecond
        critChance = BASE_CONFIG.baseCritChance
        attackCooldownDuration = ATTACK_COOLDOWN_SECONDS
    }

    override fun update(deltaTime: Float, targetX: Float, targetY: Float, playerRadius: Float) {
        if (!isAlive) return

        updateSprintBoost(deltaTime)
        updateHealthRegeneration(deltaTime)

        super.update(deltaTime, targetX, targetY, playerRadius)
    }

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
         * Základná definícia vlastností Tundrového zubra.
         */
        val BASE_CONFIG = EnemyBaseConfig(
            typeId = "tundra_aurochs",
            name = "Tundrový zubor",
            baseHp = 5,
            baseSpeed = BASE_SPEED,
            baseDamagePerSecond = 2.0f,
            baseCritChance = 0f,
            baseRadius = 44f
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
