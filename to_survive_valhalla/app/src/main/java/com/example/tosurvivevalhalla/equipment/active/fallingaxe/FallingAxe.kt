package com.example.tosurvivevalhalla.equipment.active.fallingaxe

import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.equipment.active.ActiveEquipment
import kotlin.math.atan2
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Logika a fungovanie zbrane Padajúca Sekera (Falling Axe).
 * Vyhodí ťažkú popravčiu sekeru krátochvíľu nad hrdinu. Sekera vplyvom gravitácie začne padať smerom dole.
 * Ak zasiahne nepriateľa, udelí poškodenie a IHNEĎ ZMIZNE. Ak nikoho nezasiahne, padne dole mimo obrazovku a zmizne.
 */
class FallingAxe : ActiveEquipment {

    override val id: String = "falling_axe"
    override val name: String = "Padajúca Sekera"
    override var isUnlocked: Boolean = false

    // Vlastnosti a parametre padajúcej sekery
    val properties = FallingAxeProperties()

    // Zoznam aktívnych padajúcich sekier vo vzduchu
    val projectiles: MutableList<FallingAxeProjectile> = mutableListOf()

    // Akcia spustená pri úspešnom zásahu nepriateľa pre číslo poškodenia
    var onEnemyHit: ((Float, Float, Int, Boolean) -> Unit)? = null

    // Časovač pre meranie pauzy medzi vrhmi (2.5 sekundy v základe)
    private var fireTimer: Float = 2.5f

    // Stavové premenné pre sériu vrhov v jednom cykle (burst)
    private var remainingBurstShots: Int = 0
    private var burstTimer: Float = 0f

    // Smer, ktorým sa hrdina naposledy pozeral/pohyboval (výchozí doprava: 1, 0)
    var lastFacingDirX: Float = 1f
    var lastFacingDirY: Float = 0f

    // --- Delegované vlastnosti z FallingAxeProperties ---
    override var totalUpgrades: Int
        get() = properties.totalUpgrades
        set(value) { properties.totalUpgrades = value }

    override val level: Int get() = properties.level

    var shotsPerSecond: Float
        get() = properties.shotsPerSecond
        set(value) { properties.shotsPerSecond = value }

    var damage: Int
        get() = properties.damage
        set(value) { properties.damage = value }

    var axeCount: Int
        get() = properties.axeCount
        set(value) { properties.axeCount = value }

    var critChance: Float
        get() = properties.critChance
        set(value) { properties.critChance = value }

    var burstCount: Int
        get() = properties.burstCount
        set(value) { properties.burstCount = value }

    var pierceCount: Int
        get() = properties.pierceCount
        set(value) { properties.pierceCount = value }

    // Cooldown v sekundách (2.5s v základe)
    val fireCooldown: Float get() = 1f / shotsPerSecond

    // Zostávajúci čas cooldownu a pomerné percento pre UI ukazovateľ
    override val remainingCooldown: Float get() = (fireCooldown - fireTimer).coerceAtLeast(0f)
    override val cooldownFraction: Float get() = if (fireCooldown > 0f) (remainingCooldown / fireCooldown).coerceIn(0f, 1f) else 0f

    /**
     * Okamžite vynuluje cooldown padajúcej sekery pri vylepšení, takže zbraň vystrelí ihneď.
     */
    fun resetCooldown() {
        fireTimer = fireCooldown
        remainingBurstShots = 0
        burstTimer = 0f
    }

    /**
     * Aktualizuje stav padajúcej sekery: meria cooldown 2.5s, vyhodí sekery nahor,
     * posúva ich gravitačný pád a kontroluje zásah nepriateľa.
     */
    override fun update(
        deltaTime: Float,
        playerX: Float,
        playerY: Float,
        enemies: List<WalkingTree>,
        screenWidth: Int,
        screenHeight: Int
    ) {
        // 1. Časovač automatického vyhodenia sekery (1 útok za 2.5 sekundy)
        fireTimer += deltaTime
        if (fireTimer >= fireCooldown) {
            fireTimer = 0f
            remainingBurstShots = burstCount
            burstTimer = 0.12f // Prvá dávka odpálená ihneď
        }

        // 1b. Spracovanie série vrhov (burst)
        if (remainingBurstShots > 0) {
            burstTimer += deltaTime
            if (burstTimer >= 0.12f) {
                burstTimer = 0f
                remainingBurstShots -= 1

                val aliveEnemies = enemies.filter { it.isAlive }
                launchFallingAxes(playerX, playerY, aliveEnemies)
            }
        }

        // 2. Pohyb padajúcich sekier a detekcia ZÁSAHU (zmizne pri prvom zásahu!)
        val iterator = projectiles.iterator()
        while (iterator.hasNext()) {
            val axe = iterator.next()
            if (!axe.isActive) {
                iterator.remove()
                continue
            }

            axe.update(deltaTime, playerY)

            // Kontrola kolízie s nepriateľmi (podporuje penetráciu cez pierceCount nepriateľov)
            for (enemy in enemies) {
                if (!enemy.isAlive) continue
                if (axe.hitEnemies.contains(enemy)) continue

                val dx = enemy.x - axe.x
                val dy = enemy.y - axe.y
                val distSq = dx * dx + dy * dy
                val hitDist = enemy.radius + axe.radius

                if (distSq <= hitDist * hitDist) {
                    axe.hitEnemies.add(enemy)
                    val isCrit = axe.isCrit
                    val finalDamage = if (isCrit) axe.damage * 2 else axe.damage
                    enemy.takeDamage(finalDamage)
                    onEnemyHit?.invoke(enemy.x, enemy.y, finalDamage, isCrit)

                    // Ak sekera vyčerpala svoj limit penetrácie, zmizne!
                    if (axe.hitEnemies.size > axe.pierceCount) {
                        axe.isActive = false
                        break
                    }
                }
            }

            if (!axe.isActive) {
                iterator.remove()
            }
        }
    }

    /**
     * Vyhodí požadovaný počet padajúcich sekier krátko nad hrdinu.
     */
    private fun launchFallingAxes(playerX: Float, playerY: Float, aliveEnemies: List<WalkingTree>) {
        val sortedTargets = aliveEnemies.sortedBy { enemy ->
            val dx = enemy.x - playerX
            val dy = enemy.y - playerY
            dx * dx + dy * dy
        }

        val primaryTarget = sortedTargets.firstOrNull()

        var dirX = lastFacingDirX
        if (primaryTarget != null) {
            val dx = primaryTarget.x - playerX
            val len = Math.abs(dx)
            if (len > 10f) {
                dirX = if (dx > 0) 1f else -1f
            }
        }

        for (i in 0 until axeCount) {
            val spreadOffset = (i - (axeCount - 1) / 2f) * 110f
            val velX = dirX * 120f + spreadOffset
            val velY = -480f - (Random.nextFloat() * 60f) // Vymrštenie nahor
            val isCrit = critChance > 0f && Random.nextFloat() < critChance

            projectiles.add(
                FallingAxeProjectile(
                    x = playerX,
                    y = playerY - 35f,
                    velX = velX,
                    velY = velY,
                    damage = damage,
                    isCrit = isCrit,
                    pierceCount = pierceCount
                )
            )
        }
    }

    /**
     * Reštartuje zbraň pri novej hre.
     */
    override fun reset() {
        isUnlocked = false
        projectiles.clear()
        fireTimer = 2.5f
        remainingBurstShots = 0
        burstTimer = 0f
        lastFacingDirX = 1f
        lastFacingDirY = 0f
        properties.reset()
    }
}
