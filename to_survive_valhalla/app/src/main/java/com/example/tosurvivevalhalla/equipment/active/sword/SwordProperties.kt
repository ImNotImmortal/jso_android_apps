package com.example.tosurvivevalhalla.equipment.active.sword

/**
 * Definícia základných vlastností a štatistík zbrane Meč (Sword).
 * Uchováva aktuálne hodnoty pre poškodenie (základ 2 HP), rýchlosť sekania (1 seknutie každé 2s = 0.5/s),
 * dosah/rádius seknutia (160 px), uhol výseku (120 stupňov), počet seknutí, šancu na kritický úder atď.
 */
class SwordProperties {

    // Počet aplikovaných vylepšení meča (0 až 15 vylepšení max)
    var totalUpgrades: Int = 0

    // Aktuálna úroveň pre zobrazenie (1 + počet aplikovaných vylepšení)
    val level: Int get() = totalUpgrades + 1

    // Rýchlosť sekania (0.5/s = 1 seknutie každé 2 sekundy)
    var shotsPerSecond: Float = 0.5f

    // Základné poškodenie meča pri seknutí (základ 2 HP)
    var damage: Int = 2

    // Rádius/dosah seknutia v pixeloch pred hrdinom (základ 160 px)
    var slashRadius: Float = 160f

    // Uhol výseku seknutia v stupňoch (základ 120 stupňov pred hrdinom)
    var slashArcAngle: Float = 85f

    // Počet smerov/seknutí pri jednom útoku (základ 1)
    var swordCount: Int = 1

    // Šanca na kritický zásah (0.0 až 0.60 = 60% max)
    var critChance: Float = 0f

    // Počet dávok/sérií seknutí v jednom cykle (základ 1)
    var burstCount: Int = 1

    /**
     * Vynuluje vlastnosti meča na výchozie hodnoty pri reštarte hry.
     */
    fun reset() {
        totalUpgrades = 0
        shotsPerSecond = 0.5f
        damage = 2
        slashRadius = 160f
        slashArcAngle = 120f
        swordCount = 1
        critChance = 0f
        burstCount = 1
    }
}
