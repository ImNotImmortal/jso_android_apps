package com.example.tosurvivevalhalla.equipment.active.bow

/**
 * Definícia základných vlastností a štatistík zbrane Luk (Bow).
 * Uchováva aktuálne hodnoty pre poškodenie, kadenciu, počet šípov naraz, prieraznosť, rýchlosť šípov a šancu na kritický zásah.
 */
class BowProperties {

    // Počet aplikovaných vylepšení luku (0 až 15 vylepšení max)
    var totalUpgrades: Int = 0

    // Aktuálna úroveň luku pre zobrazenie (1 + počet aplikovaných vylepšení)
    val level: Int get() = totalUpgrades + 1

    // Kadencia streľby v sekundách (výchozia 1.5 výstrelu/s)
    var shotsPerSecond: Float = 1.5f

    // Poškodenie jedného šípu (základ 1 HP)
    var damage: Int = 1

    // Počet šípov vystrelených pri jednom výstrele (základ 1 šíp)
    var arrowCount: Int = 1

    // Počet nepriateľov, cez ktorých šíp prejde (základ 0)
    var pierceCount: Int = 0

    // Šanca na kritický zásah (0.0 až 0.60 = 60% max)
    var critChance: Float = 0f

    // Rýchlosť letu šípu (základ 950 px/s)
    var arrowSpeed: Float = 950f

    // Počet dávok/sérií šípov vystrelených tesne za sebou v jednom cykle (základ 1 dávka)
    var burstCount: Int = 1

    // Počet odrazov šípu od nepriateľov k ďalším cieľom (základ 0 odrazov)
    var ricochetCount: Int = 0

    // Maximálny rádius/vzdialenosť v pixeloch (550 px), do ktorej sa šíp dokáže odraziť na ďalšieho nepriateľa
    var ricochetRadius: Float = 550f

    /**
     * Vynuluje vlastnosti luku na základné výchozie hodnoty pri reštarte hry.
     */
    fun reset() {
        totalUpgrades = 0
        shotsPerSecond = 1.5f
        damage = 1
        arrowCount = 1
        pierceCount = 0
        critChance = 0f
        arrowSpeed = 950f
        burstCount = 1
        ricochetCount = 0
        ricochetRadius = 550f
    }
}
