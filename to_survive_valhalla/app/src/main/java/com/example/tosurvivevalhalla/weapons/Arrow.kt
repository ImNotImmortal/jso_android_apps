package com.example.tosurvivevalhalla.weapons

/**
 * Projektil Šíp vystrelený z luku.
 */
class Arrow(
    var x: Float,
    var y: Float,
    var dirX: Float,
    var dirY: Float
) {
    var speed: Float = 950f // Rýchlosť letu šípu v px/s
    var damage: Int = 1
    var radius: Float = 14f
    var isActive: Boolean = true

    fun update(deltaTime: Float, screenWidth: Int, screenHeight: Int) {
        if (!isActive) return

        x += dirX * speed * deltaTime
        y += dirY * speed * deltaTime

        // Despawn pri vyletení z obrazovky
        val margin = 100f
        if (x < -margin || x > screenWidth + margin || y < -margin || y > screenHeight + margin) {
            isActive = false
        }
    }
}
