package com.example.tosurvivevalhalla.equipment.active

/**
 * Rýchly deterministický hash v rozsahu [-1f, 1f] pre realistické kmitanie bleskov a efektov bez alokácií.
 */
internal fun electricHash(seed: Int): Float {
    var x = seed * 747796405 + 289133645
    x = ((x ushr ((x ushr 28) + 4)) xor x) * 277803737
    x = (x ushr 22) xor x
    return ((x and 0xFFFF) / 32767.5f) - 1f
}
