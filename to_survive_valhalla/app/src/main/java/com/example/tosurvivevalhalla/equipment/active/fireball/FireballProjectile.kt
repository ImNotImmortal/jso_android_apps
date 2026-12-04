package com.example.tosurvivevalhalla.equipment.active.fireball

/**
 * Projektil ohnivej gule. Letí stanoveným smerom cez celú obrazovku, presekne a zraní
 * všetkých nepriateľov v ceste a zmizne až pri odletení mimo obrazovku.
 */
class FireballProjectile(
    // Aktuálna pozícia vo svete
    var x: Float,
    var y: Float,

    // Normalizovaný smerový vektor letu
    var dirX: Float,
    var dirY: Float,

    // Rýchlosť letu (800 px/s)
    var speed: Float = 800f,

    // Základné poškodenie (2 HP)
    var damage: Int = 2,

    // Udáva, či je aktívne zapálenie (Burn DoT)
    val isBurnEnabled: Boolean = false,

    // Trvanie zapálenia v sekundách (4.0s)
    val burnDuration: Float = 4.0f,

    // Udáva, či ide o kritický zásah
    val isCrit: Boolean = false
) {
    // Polomer zásahovej plochy ohnivej gule (28 px)
    var radius: Float = 28f

    // Nahromadená vzdialenosť preletená v priestore
    var distanceTraveled: Float = 0f

    // Udáva, či je ohnivá guľa aktívna vo svete
    var isActive: Boolean = true

    // Zoznam nezasiahnutých nepriateľov v trajektórii
    val hitEnemies: MutableSet<Any> = mutableSetOf()

    /**
     * Posúva ohnivú guľu dopredu a deaktivuje ju až pri odletení mimo viditeľnú obrazovku.
     */
    fun update(
        deltaTime: Float,
        viewLeft: Float,
        viewRight: Float,
        viewTop: Float,
        viewBottom: Float
    ) {
        if (!isActive) return

        val step = speed * deltaTime
        x += dirX * step
        y += dirY * step
        distanceTraveled += step

        // Ohnivá guľa letí cez celú obrazovku a zmizne až pri odletení mimo obrazovku
        val margin = 350f
        if (x < viewLeft - margin || x > viewRight + margin ||
            y < viewTop - margin || y > viewBottom + margin
        ) {
            isActive = false
        }
    }
}
