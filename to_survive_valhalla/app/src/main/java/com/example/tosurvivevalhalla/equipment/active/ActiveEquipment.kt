package com.example.tosurvivevalhalla.equipment.active

import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTree

/**
 * Základné rozhranie pre všetky aktívne útoky a zbrane v hre (napr. Luk, Sekera, Kúzla).
 * Umožňuje jednotnú správu všetkých aktívnych zbraní v budúcnosti.
 */
interface ActiveEquipment {
    val id: String
    val name: String
    var totalUpgrades: Int
    val level: Int get() = totalUpgrades + 1
    var isUnlocked: Boolean

    val remainingCooldown: Float get() = 0f
    val cooldownFraction: Float get() = 0f

    fun update(
        deltaTime: Float,
        playerX: Float,
        playerY: Float,
        enemies: List<WalkingTree>,
        screenWidth: Int,
        screenHeight: Int
    )

    fun reset()
}
