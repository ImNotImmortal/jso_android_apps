package com.example.tosurvivevalhalla.progression

/**
 * Gulička skúseností (XP Orb), ktorá vypadne na zemi po zničení nepriateľa.
 * Pri priblížení hrdinu sa k nemu magneticky priťahuje a po zozbieraní mu pridá XP body.
 */
class XpOrb(
    // Pozícia guličky vo svete (X a Y súradnice)
    var x: Float,
    var y: Float,

    // Hodnota skúseností, ktoré hrdina získa pri zozbieraní (1 XP)
    var xpValue: Int = 1
) {
    // Veľkosť zberného okruhu guličky pre dotyk s hrdinom (14 px)
    var radius: Float = 14f

    // Udáva, či je gulička aktívna na zemi (po zozbieraní alebo vzdialenostnom vyčistení stmavne/zmizne)
    var isActive: Boolean = true
}
