package com.example.tosurvivevalhalla.equipment.active.sword

/**
 * Reprezentuje vizuálny efekt a animáciu seknutia mečom.
 * Udržiava pozíciu seknutia, stredový uhol smeru, rádius dosahu, uhol výseku a čas trvania animácie.
 */
class SwordSlashEffect(
    // Pozícia hrdinu v meste seknutia
    var x: Float,
    var y: Float,

    // Stredový uhol smeru seknutia (v radiánoch)
    val angle: Float,

    // Viditeľný rádius dosahu seknutia (v px)
    val radius: Float,

    // Uhol výseku seknutia (v stupňoch, napr. 85°)
    val arcAngle: Float,

    // Smery seknutia: true = seknutie zhora nadol, false = seknutie zdola nahor
    val isSwingFromTop: Boolean = kotlin.random.Random.nextBoolean(),

    // Trvanie animácie seknutia (0.25 sekundy)
    var lifetime: Float = 0.25f,
    val maxLifetime: Float = 0.25f
) {
    var isActive: Boolean = true

    /**
     * Odčítava čas animácie pre plynulé rozširovanie a miznutie (fade out) efektu seknutia.
     */
    fun update(deltaTime: Float) {
        lifetime -= deltaTime
        if (lifetime <= 0f) {
            isActive = false
        }
    }
}
