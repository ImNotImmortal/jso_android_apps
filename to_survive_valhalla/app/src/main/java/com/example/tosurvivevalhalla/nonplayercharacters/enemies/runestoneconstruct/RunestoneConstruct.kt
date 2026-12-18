package com.example.tosurvivevalhalla.nonplayercharacters.enemies.runestoneconstruct

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyBaseConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeConfig

/**
 * Bežný ťažký nepriateľ — **Runový Golem** (*Runestone Construct*).
 *
 * Obrovské zoskupenie vznášajúcich sa kamenných blokov z machovej žuly držaných pokope
 * modrým runovým jadrom, s prasklinami plnými svietiacej modrej energie a vyrytými
 * staroseverskými runami (model č. 1 *Classic Runestone Construct*):
 * - Základné HP: `16`.
 * - Základná rýchlosť: `95 px/s`.
 * - Kolízny polomer: `50 px`.
 * - Kontaktný útok (**Kamenná päsť**): ťažký pomalý úder za `5.0 HP` každých `1.5 s`.
 */
class RunestoneConstruct(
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
    init {
        name = BASE_CONFIG.name
        speed = BASE_CONFIG.baseSpeed
        radius = BASE_CONFIG.baseRadius
        attackDamage = BASE_CONFIG.baseDamagePerSecond
        critChance = BASE_CONFIG.baseCritChance
        attackCooldownDuration = BASE_CONFIG.attackCooldownDuration
    }

    companion object {
        const val BASE_HP: Int = 16
        const val BASE_SPEED: Float = 95f
        const val BASE_RADIUS: Float = 50f
        const val BASE_ATTACK_DAMAGE: Float = 5.0f
        const val BASE_CRIT_CHANCE: Float = 0f
        const val ATTACK_COOLDOWN_SECONDS: Float = 1.5f

        /**
         * Základná definícia vlastností nepriateľa Runový Golem.
         */
        val BASE_CONFIG = EnemyBaseConfig(
            typeId = "runestone_construct",
            name = "Runový Golem",
            baseHp = BASE_HP,
            baseSpeed = BASE_SPEED,
            baseDamagePerSecond = BASE_ATTACK_DAMAGE,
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
