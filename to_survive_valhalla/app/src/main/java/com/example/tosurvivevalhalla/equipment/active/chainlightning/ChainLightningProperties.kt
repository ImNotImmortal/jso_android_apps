package com.example.tosurvivevalhalla.equipment.active.chainlightning

/**
 * Definícia základných vlastností a štatistík zbrane Reťazový Blesk (Chain Lightning).
 * Uchováva hodnoty pre základné poškodenie (5 HP), cooldown (3.0s = 0.333/s), počet zreťazení (2 preskoky = 3 ciele celkovo),
 * redukciu poškodenia preskokom (30% redukcia = 0.70f násobok), dosah preskoku (350 px) a multicast.
 */
class ChainLightningProperties {

    // Počet aplikovaných vylepšení reťazového blesku (0 až 15 vylepšení max)
    var totalUpgrades: Int = 0

    // Aktuálna úroveň pre zobrazenie (1 + počet aplikovaných vylepšení)
    val level: Int get() = totalUpgrades + 1

    // Kadencia kúzlenia v sekundách (0.333/s = 1 výboj každé 3.0 sekundy)
    var shotsPerSecond: Float = 0.33333334f

    // Základné poškodenie primárneho cieľa (základ 5 HP)
    var damage: Int = 5

    // Počet dodatočných zreťazení/preskokov na ďalších nepriateľov (základ 2 preskoky = 3 ciele)
    var chainCount: Int = 2

    // Násobok poškodenia pri každom preskoku (0.70f = redukcia poškodenia o 30% pri každom preskoku)
    var damageDecayFactor: Float = 0.70f

    // Maximálny dosah preskoku blesku medzi nepriateľmi (základ 350 px)
    var chainRadius: Float = 350f

    // Počet samostatných prvotných bleskov kúzlených naraz (multicast, základ 1)
    var multicastCount: Int = 1

    // Šanca na kritický zásah (0.0 až 0.60 = 60% max)
    var critChance: Float = 0f

    // Počet dávok v sérii za sebou (základ 1)
    var burstCount: Int = 1

    /**
     * Vynuluje vlastnosti reťazového blesku na výchozie hodnoty pri reštarte hry.
     */
    fun reset() {
        totalUpgrades = 0
        shotsPerSecond = 0.33333334f
        damage = 5
        chainCount = 2
        damageDecayFactor = 0.70f
        chainRadius = 350f
        multicastCount = 1
        critChance = 0f
        burstCount = 1
    }
}
