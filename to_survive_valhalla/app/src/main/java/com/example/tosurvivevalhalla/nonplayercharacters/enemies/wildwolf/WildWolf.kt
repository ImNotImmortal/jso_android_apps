package com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyBaseConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeConfig

/**
 * Nepriateľ - Wild wolf (Divoký vlk).
 * Rýchly lovec so základným HP 3, rýchlosťou 210, základným útokom 2 a 10% šancou na kritický útok.
 */
class WildWolf(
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
    }

    companion object {
        /**
         * Základná definícia vlastností nepriateľa Wild wolf.
         */
        val BASE_CONFIG = EnemyBaseConfig(
            typeId = "wild_wolf",
            name = "Wild wolf",
            baseHp = 3,
            baseSpeed = 210f,
            baseDamagePerSecond = 2.0f,
            baseCritChance = 0.10f,
            baseRadius = 36f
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
