package com.example.tosurvivevalhalla.equipment.active.mjolnir

/**
 * Vrhnuté kladivo Mjolnir, ktoré letí stanoveným smerom na maximálnu vzdialenosť (600 px).
 * Počas letu sa rotuje okolo svojej osi a zraňuje všetkých nepriateľov v trajektórii. Po preletení max vzdialenosti zmizne.
 */
class MjolnirProjectile(
    // Aktuálna pozícia Mjolniru vo svete
    var x: Float,
    var y: Float,

    // Normalizovaný smerový vektor letu dopredu
    var dirX: Float,
    var dirY: Float,

    // Rýchlosť letu (650 px/s)
    var speed: Float = 650f,

    // Poškodenie pri zásahu (základ 3 HP)
    var damage: Int = 3,

    // Maximálna vzdialenosť doletu pred zmiznutím (základ 600 px)
    val maxFlyDistance: Float = 600f,

    // Udáva, či ide o kritický zásah (udelí 2x poškodenie)
    val isCrit: Boolean = false
) {
    // Polomer zásahovej plochy rotujúcej hlavy kladiva (36 px)
    var radius: Float = 36f

    // Nahromadená vzdialenosť preletená v priestore
    var distanceTraveled: Float = 0f

    // Uhlová rotácia kladiva okolo svojej osi (v stupňoch, rotuje 900°/s)
    var rotationAngle: Float = 0f

    // Udáva, či je kladivo aktívne v hernom svete
    var isActive: Boolean = true

    // Zoznam nezasiahnutých nepriateľov v trajektórii letu
    val hitEnemies: MutableSet<Any> = mutableSetOf()

    /**
     * Posúva kladivo dopredu v stanovenom smere, rotuje ho okolo osi a deaktivuje ho po preletení maxFlyDistance (600 px).
     */
    fun update(deltaTime: Float) {
        if (!isActive) return

        // Rýchla plynulá rotácia kladiva okolo vlastnej pohybujúcej sa osi
        rotationAngle = (rotationAngle + 900f * deltaTime) % 360f

        val step = speed * deltaTime
        x += dirX * step
        y += dirY * step
        distanceTraveled += step

        // Ak kladivo preletelo maximálnu vzdialenosť (600 px), zmizne
        if (distanceTraveled >= maxFlyDistance) {
            isActive = false
        }
    }
}
