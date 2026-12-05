package com.example.tosurvivevalhalla.equipment.active.fallingaxe

/**
 * Projektil padajúcej sekery. Vymrští sa krátko nad hrdinu a vplyvom gravitácie začne padať smerom dole.
 * Pri zásahu nepriateľa udelí poškodenie a IHNEĎ ZMIZNE. Ak nikoho nezasiahne, padne mimo obrazovku a zmizne.
 */
class FallingAxeProjectile(
    // Aktuálna pozícia sekery vo svete
    var x: Float,
    var y: Float,

    // Počiatočná rýchlosť v osi X a Y (Y je záporné pre vymrštenie nahor)
    var velX: Float,
    var velY: Float = -480f,

    // Gravitačné zrýchlenie ťahajúce sekeru nadol
    var gravity: Float = 1100f,

    // Poškodenie pri dopade/zásahu (základ 3 HP)
    var damage: Int = 3,

    // Udáva, či ide o kritický zásah
    val isCrit: Boolean = false,

    // Počet dodatočných nepriateľov, cez ktorých sekera prejde pri páde (penetrácia)
    val pierceCount: Int = 0
) {
    // Polomer zásahovej plochy sekery (45 px – zväčšené o ~40% z pôvodných 32 px)
    var radius: Float = 45f

    // Uhlová rotácia sekery pri lete a páde
    var rotationAngle: Float = 0f

    // Udáva, či je sekera aktívna vo svete
    var isActive: Boolean = true

    // Zoznam nezasiahnutých nepriateľov v trajektórii pádu
    val hitEnemies: MutableSet<Any> = mutableSetOf()

    /**
     * Posúva sekeru vplyvom počiatočnej rýchlosti a gravitácie.
     * Ak spadla hlboko pod hrdinu mimo obrazovku, zmizne.
     */
    fun update(deltaTime: Float, playerY: Float) {
        if (!isActive) return

        // Rotácia sekery pri lete
        rotationAngle = (rotationAngle + 650f * deltaTime) % 360f

        // Aplikácia gravitácie a pohyb
        velY += gravity * deltaTime
        x += velX * deltaTime
        y += velY * deltaTime

        // Ak sekera padla viac než 1200 px pod hrdinu (mimo obrazovku), zmizne
        if (y > playerY + 1200f) {
            isActive = false
        }
    }
}
