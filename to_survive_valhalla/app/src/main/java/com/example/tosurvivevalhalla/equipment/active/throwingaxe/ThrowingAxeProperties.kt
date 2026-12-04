package com.example.tosurvivevalhalla.equipment.active.throwingaxe

/**
 * Definícia základných vlastností a štatistík zbrane Vrhacia Sekera (Throwing Axe).
 */
class ThrowingAxeProperties {

    var totalUpgrades: Int = 0
    val level: Int get() = totalUpgrades + 1

    var shotsPerSecond: Float = 0.33333334f
    var damage: Int = 2
    var axeCount: Int = 1
    var maxFlyDistance: Float = 450f
    var flySpeed: Float = 500f
    var critChance: Float = 0f
    var burstCount: Int = 1

    fun reset() {
        totalUpgrades = 0
        shotsPerSecond = 0.33333334f
        damage = 2
        axeCount = 1
        maxFlyDistance = 450f
        flySpeed = 500f
        critChance = 0f
        burstCount = 1
    }
}
