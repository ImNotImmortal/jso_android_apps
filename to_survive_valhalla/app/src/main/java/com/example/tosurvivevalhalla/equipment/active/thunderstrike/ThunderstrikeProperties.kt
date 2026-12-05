package com.example.tosurvivevalhalla.equipment.active.thunderstrike

/**
 * Vlastnosti a atribúty kúzla Thunderstrike (Blesk z oblohy).
 * Blesk udiera zhora priamo z neba na náhodného nepriateľa s uprednostnením nepriateľov s vyšším HP.
 */
class ThunderstrikeProperties {
    // Rýchlosť kúzlenia (1 úder každé 3.0 sekundy v základe)
    var shotsPerSecond: Float = 1f / 3.0f

    // Základné poškodenie priameho úderu blesku (silný úder proti nepriateľom s vysokým HP)
    var damage: Int = 5

    // Počet bleskov z oblohy pri jednom zoslaní
    var strikeCount: Int = 1

    // Polomer tlakovej rázovej vlny pri dopade blesku (splash poškodenie okolitým nepriateľom)
    var impactRadius: Float = 60f

    // Šanca na kritický zásah (2x damage, 15% v základe)
    var critChance: Float = 0.15f

    // Počet úderov v sérii po sebe (burst)
    var burstCount: Int = 1

    // Počet nazbieraných vylepšení (max 15)
    var totalUpgrades: Int = 0

    // Úroveň zbrane (Level 1 v základe)
    val level: Int get() = totalUpgrades + 1

    fun reset() {
        shotsPerSecond = 1f / 3.0f
        damage = 5
        strikeCount = 1
        impactRadius = 60f
        critChance = 0.15f
        burstCount = 1
        totalUpgrades = 0
    }
}
