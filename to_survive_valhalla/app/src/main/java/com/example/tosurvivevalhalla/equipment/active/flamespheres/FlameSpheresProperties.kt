package com.example.tosurvivevalhalla.equipment.active.flamespheres

/**
 * Definícia základných vlastností a štatistík zbrane Plamenné Sféry (Flame Spheres).
 */
class FlameSpheresProperties {

    var totalUpgrades: Int = 0
    val level: Int get() = totalUpgrades + 1

    var shotsPerSecond: Float = 0.10f
    var duration: Float = 5.0f
    var damage: Int = 1
    var sphereCount: Int = 2
    var orbitRadius: Float = 120f
    var orbitRotationSpeed: Float = 180f
    var critChance: Float = 0f

    fun reset() {
        totalUpgrades = 0
        shotsPerSecond = 0.10f
        duration = 5.0f
        damage = 1
        sphereCount = 2
        orbitRadius = 120f
        orbitRotationSpeed = 180f
        critChance = 0f
    }
}
