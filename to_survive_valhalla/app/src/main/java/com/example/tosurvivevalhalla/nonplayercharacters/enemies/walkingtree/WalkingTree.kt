package com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyBaseConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeConfig

/**
 * Nepriateľ - Walking Tree (Chodiaci strom / mŕtvy pník).
 * Definícia základných vlastností a správania konkrétneho nepriateľa.
 */
class WalkingTree(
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
         * Základná definícia vlastností nepriateľa WalkingTree.
         */
        val BASE_CONFIG = EnemyBaseConfig(
            typeId = "walking_tree",
            name = "Walking Tree",
            baseHp = 2,
            baseSpeed = 140f,
            baseDamagePerSecond = 1.0f,
            baseCritChance = 0f,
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
            maxActiveCount = 35
        )
    }
}
