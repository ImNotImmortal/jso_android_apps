package com.example.tosurvivevalhalla.enemies.walkingtree

import com.example.tosurvivevalhalla.enemies.Enemy
import com.example.tosurvivevalhalla.enemies.EnemyTypeConfig

/**
 * Nepriateľ - Walking Tree (Chodiaci strom / mŕtvy pník).
 * Definícia základných vlastností a správania konkrétneho nepriateľa.
 */
class WalkingTree(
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
    init {
        speed = Config.speed
        radius = Config.radius
        attackDamage = Config.damagePerSecond
        critChance = Config.critChance
    }

    companion object {
        /**
         * Konfigurácia škálovania a spawn pravidiel pre WalkingTree.
         * Tento nepriateľ sa spawnuje od samotného začiatku hry (0s).
         */
        val Config = EnemyTypeConfig(
            typeId = "walking_tree",
            name = "Walking Tree",
            baseHp = 2,
            startTimeSeconds = 0f,
            spawnIntervalSeconds = 0.5f,
            warmupDurationSeconds = 20f,
            warmupSpawnQuantity = 2,
            targetSpawnQuantity = 5,
            endTimeSeconds = null,
            endPlayerLevel = null,
            maxTotalSpawns = null,
            maxActiveCount = 35,
            speed = 140f,
            damagePerSecond = 1.0f,
            critChance = 0f,
            radius = 36f
        )
    }
}
