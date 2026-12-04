package com.example.tosurvivevalhalla.equipment.active.fireball

/**
 * Definícia základných vlastností a štatistík zbrane Ohnivá Guľa (Fireball).
 * Uchováva aktuálne hodnoty pre poškodenie (základ 2 HP), cooldown (základ 2.0s = 0.50/s),
 * rýchlosť letu (800 px/s), zapálenie nepriateľa (Burn DoT 50% poškodenia počas 4s) atď.
 */
class FireballProperties {

    // Počet aplikovaných vylepšení ohnivej gule (0 až 15 vylepšení max)
    var totalUpgrades: Int = 0

    // Aktuálna úroveň pre zobrazenie (1 + počet aplikovaných vylepšení)
    val level: Int get() = totalUpgrades + 1

    // Kadencia výstrelov v sekundách (0.50/s = 1 výstrel každé 2.0 sekundy)
    var shotsPerSecond: Float = 0.50f

    // Základné poškodenie ohnivej gule priásahu (základ 2 HP)
    var damage: Int = 2

    // Počet ohnivých gulí vystrelených naraz vo vejári (základ 1)
    var fireballCount: Int = 1

    // Udáva, či je aktívne zapálenie nepriateľa (50% poškodenia počas 4s)
    var isBurnEnabled: Boolean = false

    // Trvanie zapálenia v sekundách (základ 4.0s)
    var burnDuration: Float = 4.0f

    // Rýchlosť letu ohnivej gule (základ 800 px/s)
    var fireballSpeed: Float = 800f

    // Šanca na kritický zásah (0.0 až 0.60 = 60% max)
    var critChance: Float = 0f

    // Počet dávok/sérií výstrelov v jednom cykle (základ 1)
    var burstCount: Int = 1

    /**
     * Vynuluje vlastnosti ohnivej gule na výchozie hodnoty pri reštarte hry.
     */
    fun reset() {
        totalUpgrades = 0
        shotsPerSecond = 0.50f
        damage = 2
        fireballCount = 1
        isBurnEnabled = false
        burnDuration = 4.0f
        fireballSpeed = 800f
        critChance = 0f
        burstCount = 1
    }
}
