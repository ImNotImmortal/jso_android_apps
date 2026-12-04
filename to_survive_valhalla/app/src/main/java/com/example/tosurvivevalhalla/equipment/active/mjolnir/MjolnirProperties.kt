package com.example.tosurvivevalhalla.equipment.active.mjolnir

/**
 * Definícia základných vlastností a štatistík zbrane Kladivo Mjolnir (Mjolnir).
 * Uchováva aktuálne hodnoty pre poškodenie (základ 3 HP), cooldown (základ 4.0s = 0.25/s),
 * dolet (základ 600 px), rýchlosť letu (650 px/s), počet kladív a šancu na kritický úder.
 */
class MjolnirProperties {

    // Počet aplikovaných vylepšení Mjolniru (0 až 15 vylepšení max)
    var totalUpgrades: Int = 0

    // Aktuálna úroveň pre zobrazenie (1 + počet aplikovaných vylepšení)
    val level: Int get() = totalUpgrades + 1

    // Kadencia vrhov Mjolniru (0.25/s = 1 vrh každé 4 sekundy)
    var shotsPerSecond: Float = 0.25f

    // Poškodenie Mjolniru pri zásahu (základ 3 HP)
    var damage: Int = 3

    // Počet kladív vrhnutých pri jednom útoku (základ 1 kladivo)
    var hammerCount: Int = 1

    // Maximálny dolet kladiva pred zmiznutím (základ 600 px)
    var maxFlyDistance: Float = 600f

    // Rýchlosť letu kladiva (základ 650 px/s)
    var flySpeed: Float = 650f

    // Šanca na kritický zásah (0.0 až 0.60 = 60% max)
    var critChance: Float = 0f

    // Počet dávok/sérií vrhov kladiva v jednom cykle (základ 1)
    var burstCount: Int = 1

    /**
     * Vynuluje vlastnosti Mjolniru na výchozie hodnoty pri reštarte hry.
     */
    fun reset() {
        totalUpgrades = 0
        shotsPerSecond = 0.25f
        damage = 3
        hammerCount = 1
        maxFlyDistance = 600f
        flySpeed = 650f
        critChance = 0f
        burstCount = 1
    }
}
