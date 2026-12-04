package com.example.tosurvivevalhalla.game

/**
 * Reprezentuje vyskakujúce číslo poškodenia (Floating Combat Text) nad zasiahnutým nepriateľom.
 * Udržiava pozíciu vo svete, výšku poškodenia, priznak kritického úderu a čas životnosti pre fading efekt.
 */
class DamageText(
    var x: Float,
    var y: Float,
    val damageAmount: Int,
    val isCrit: Boolean = false,
    var lifetime: Float = 0.7f,
    val maxLifetime: Float = 0.7f
) {
    var isActive: Boolean = true

    /**
     * Posúva číslo smerom nahor a znižuje čas životnosti pre postupné priesvitanie (fade out).
     */
    fun update(deltaTime: Float) {
        lifetime -= deltaTime
        if (lifetime <= 0f) {
            isActive = false
        } else {
            // Číslo stúpa smerom nahor
            y -= 110f * deltaTime
        }
    }
}
