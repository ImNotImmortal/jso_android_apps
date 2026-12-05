package com.example.tosurvivevalhalla.enemies.wildwolf

import com.example.tosurvivevalhalla.enemies.Enemy
import com.example.tosurvivevalhalla.enemies.EnemyTypeConfig

/**
 * Nepriateľ - Wild wolf (Divoký vlk).
 * Rýchly lovec so základným HP 3, rýchlosťou 210, základným útokom 2 a 10% šancou na kritický útok.
 */
class WildWolf(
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
         * Konfigurácia škálovania a spawn pravidiel pre Wild wolf.
         * Maximálny okamžitý počet na mape naraz je 15, ostatné pravidlá sú zhodné s WalkingTree.
         */
        val Config = EnemyTypeConfig(
            typeId = "wild_wolf",
            name = "Wild wolf",
            baseHp = 3,
            startTimeSeconds = 0f,
            spawnIntervalSeconds = 0.5f,
            warmupDurationSeconds = 20f,
            warmupSpawnQuantity = 2,
            targetSpawnQuantity = 5,
            endTimeSeconds = null,
            endPlayerLevel = null,
            maxTotalSpawns = null,
            maxActiveCount = 15,
            speed = 210f,
            damagePerSecond = 2.0f,
            critChance = 0.10f,
            radius = 36f
        )
    }
}
