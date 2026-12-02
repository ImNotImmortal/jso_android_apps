package com.example.tosurvivevalhalla.progression

/**
 * Skúsenostná gulička (XP Orb), ktorá vypadne po zničení nepriateľa.
 */
class XpOrb(
    var x: Float,
    var y: Float
) {
    var radius: Float = 14f
    var isActive: Boolean = true
}
