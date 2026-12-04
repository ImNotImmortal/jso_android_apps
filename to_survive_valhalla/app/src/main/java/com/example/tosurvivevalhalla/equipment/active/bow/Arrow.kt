package com.example.tosurvivevalhalla.equipment.active.bow

/**
 * Projektil Šíp vystrelený z luku hrdinu.
 * Udržiava fyziku letu, poškodenie, prieraznosť a zoznam zasiahnutých nepriateľov.
 */
class Arrow(
    // Aktuálna pozícia šípu v hernom svete
    var x: Float,
    var y: Float,

    // Normalizovaný smerový vektor letu šípu (smer X a Y)
    var dirX: Float,
    var dirY: Float,

    // Rýchlosť letu šípu v px/s (výchozia 950 px/s)
    var speed: Float = 950f,

    // Poškodenie udelené nepriateľovi pri zásahu (1 až 5 HP)
    var damage: Int = 1,

    // Počet nepriateľov, cez ktorých môže šíp prejsť (piercing) pred zmazaním
    var pierceCount: Int = 0,

    // Počet odrazov od nepriateľov k ďalším cieľom (ricochet)
    var ricochetCount: Int = 0,

    // Udáva, či ide o kritický zásah (udelí dvojnásobné poškodenie)
    var isCrit: Boolean = false
) {
    // Zásahový polomer šípu pre detekciu dotyku s nepriateľom (14 px)
    var radius: Float = 14f

    // Udáva, či je šíp aktívny (ak vyletí mimo kameru alebo vyčerpá prieraznosť, vymaže sa)
    var isActive: Boolean = true

    // Zoznam nepriateľov, ktorých už tento šíp zasiahol (zamedzuje opakovaniu poškodenia pri prelete nepriateľom)
    val hitEnemies: MutableSet<Any> = mutableSetOf()

    /**
     * Posúva šíp v danom smere letu.
     * Ak šíp vyletí mimo okraj výhľadu kamery s rezervou 150 px, automaticky sa deaktivuje (despawn).
     */
    fun update(
        deltaTime: Float,
        playerX: Float,
        playerY: Float,
        screenWidth: Int,
        screenHeight: Int
    ) {
        if (!isActive) return

        // Posun šípu v priestore
        x += dirX * speed * deltaTime
        y += dirY * speed * deltaTime

        // Despawn pri vyletení mimo aktuálny výhľad kamery okolo hráča
        if (screenWidth > 0 && screenHeight > 0) {
            val margin = 150f
            val halfWidth = screenWidth / 2f + margin
            val halfHeight = screenHeight / 2f + margin
            if (x < playerX - halfWidth || x > playerX + halfWidth ||
                y < playerY - halfHeight || y > playerY + halfHeight
            ) {
                isActive = false
            }
        }
    }
}
