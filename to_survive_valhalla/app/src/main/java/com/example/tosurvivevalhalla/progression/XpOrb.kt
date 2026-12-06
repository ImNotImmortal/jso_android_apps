package com.example.tosurvivevalhalla.progression

/**
 * Typ guličky skúseností (XP Orb).
 * - [NORMAL]: Klasická modrozelená gulička (+1 XP).
 * - [LEVEL_UP_RED]: Červená boss gulička, ktorá hráčovi okamžite pridá 1 celý level bez ohľadu na aktuálnu úroveň.
 */
enum class XpOrbType {
    NORMAL,
    LEVEL_UP_RED
}

/**
 * Gulička skúseností (XP Orb), ktorá vypadne na zemi po zničení nepriateľa.
 * Pri priblížení hrdinu sa k nemu magneticky priťahuje a po zozbieraní mu pridá XP body alebo celý level.
 */
class XpOrb(
    // Pozícia guličky vo svete (X a Y súradnice)
    var x: Float,
    var y: Float,

    // Hodnota skúseností, ktoré hrdina získa pri zozbieraní (1 XP pre klasickú guličku)
    var xpValue: Int = 1,

    // Typ guličky (klasická vs. červená level-up boss gulička)
    val type: XpOrbType = XpOrbType.NORMAL
) {
    // Veľkosť zberného okruhu guličky pre dotyk s hrdinom (14 px klasická, 20 px boss červená)
    var radius: Float = if (type == XpOrbType.LEVEL_UP_RED) 20f else 14f

    // Udáva, či je gulička aktívna na zemi (po zozbieraní alebo vzdialenostnom vyčistení zmizne)
    var isActive: Boolean = true
}
