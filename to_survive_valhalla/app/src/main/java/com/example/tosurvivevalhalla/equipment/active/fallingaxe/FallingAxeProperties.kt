package com.example.tosurvivevalhalla.equipment.active.fallingaxe

/**
 * Definícia základných vlastností a štatistík zbrane Padajúca Sekera (Falling Axe).
 * Uchováva aktuálne hodnoty pre poškodenie (základ 3 HP), cooldown (základ 2.5s = 0.40/s),
 * počet sekier, rýchlosť vymrštenia a šancu na kritický úder.
 */
class FallingAxeProperties {

    // Počet aplikovaných vylepšení padajúcej sekery (0 až 15 vylepšení max)
    var totalUpgrades: Int = 0

    // Aktuálna úroveň pre zobrazenie (1 + počet aplikovaných vylepšení)
    val level: Int get() = totalUpgrades + 1

    // Kadencia vrhov padajúcej sekery (0.40/s = 1 vrh každé 2.5 sekundy)
    var shotsPerSecond: Float = 0.40f

    // Poškodenie pri dopade/zásahu (základ 3 HP)
    var damage: Int = 3

    // Počet sekier vymrštených pri jednom útoku (základ 1)
    var axeCount: Int = 1

    // Šanca na kritický zásah (0.0 až 0.60 = 60% max)
    var critChance: Float = 0f

    // Počet dávok/sérií vrhov v jednom cykle (základ 1)
    var burstCount: Int = 1

    // Počet nepriateľov, cez ktorých sekera prejde pri páde (penetrácia/prieraznosť)
    var pierceCount: Int = 0

    /**
     * Vynuluje vlastnosti padajúcej sekery na výchozie hodnoty pri reštarte hry.
     */
    fun reset() {
        totalUpgrades = 0
        shotsPerSecond = 0.40f
        damage = 3
        axeCount = 1
        critChance = 0f
        burstCount = 1
        pierceCount = 0
    }
}
