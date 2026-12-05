package com.example.tosurvivevalhalla.equipment.active.mjolnir

import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.equipment.active.ActiveEquipment
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Logika a fungovanie zbrane Kladivo Mjolnir (Mjolnir).
 * Vrhá Mjolnir na najakútnejšieho nepriateľa. Kladivo letí stanoveným smerom do vzdialenosti 600 px,
 * rotuje okolo svojej pohybujúcej sa osi, zraňuje všetkých nepriateľov v ceste a pri dosiahnutí max vzdialenosti zmizne.
 */
class Mjolnir : ActiveEquipment {

    override val id: String = "mjolnir"
    override val name: String = "Mjolnir"
    override var isUnlocked: Boolean = false

    // Vlastnosti a parametre Mjolniru
    val properties = MjolnirProperties()

    // Zoznam aktívnych vrhnutých Mjolnir kladív vo vzduchu
    val projectiles: MutableList<MjolnirProjectile> = mutableListOf()

    // Akcia spustená pri úspešnom zásahu nepriateľa pre číslo poškodenia
    var onEnemyHit: ((Float, Float, Int, Boolean) -> Unit)? = null

    // Časovač pre meranie pauzy medzi vrhmi (4.0 sekundy v základe)
    private var fireTimer: Float = 0f

    // Stavové premenné pre sériu vrhov v jednom cykle (burst)
    private var remainingBurstShots: Int = 0
    private var burstTimer: Float = 0f

    // Smer, ktorým sa hrdina naposledy pozeral/pohyboval (výchozí doprava: 1, 0)
    var lastFacingDirX: Float = 1f
    var lastFacingDirY: Float = 0f

    // --- Delegované vlastnosti z MjolnirProperties ---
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

    var hammerCount: Int
        get() = properties.hammerCount
        set(value) { properties.hammerCount = value }

    var maxFlyDistance: Float
        get() = properties.maxFlyDistance
        set(value) { properties.maxFlyDistance = value }

    var flySpeed: Float
        get() = properties.flySpeed
        set(value) { properties.flySpeed = value }

    var critChance: Float
        get() = properties.critChance
        set(value) { properties.critChance = value }

    var burstCount: Int
        get() = properties.burstCount
        set(value) { properties.burstCount = value }

    // Cooldown v sekundách (4.0s v základe)
    val fireCooldown: Float get() = 1f / shotsPerSecond

    // Zostávajúci čas cooldownu a pomerné percento pre UI ukazovateľ
    override val remainingCooldown: Float get() = (fireCooldown - fireTimer).coerceAtLeast(0f)
    override val cooldownFraction: Float get() = if (fireCooldown > 0f) (remainingCooldown / fireCooldown).coerceIn(0f, 1f) else 0f

    /**
     * Okamžite vynuluje cooldown Mjolniru pri vylepšení, takže zbraň vystrelí ihneď.
     */
    fun resetCooldown() {
        fireTimer = fireCooldown
        remainingBurstShots = 0
        burstTimer = 0f
    }

    /**
     * Aktualizuje stav Mjolniru: meria cooldown 4 sekundy, vrhá kladivá k cieľu,
     * posúva rotujúce kladivá a vyhodnocuje zranenia všetkých nepriateľov v trajektórii.
     */
    override fun update(
        deltaTime: Float,
        playerX: Float,
        playerY: Float,
        enemies: List<WalkingTree>,
        screenWidth: Int,
        screenHeight: Int
    ) {
        // 1. Časovač automatického vrhu Mjolniru (1 vrh za 4 sekundy)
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
                throwHammers(playerX, playerY, aliveEnemies)
            }
        }

        // 2. Pohyb vrhnutých Mjolnir kladív a detekcia zranenia nepriateľov
        val iterator = projectiles.iterator()
        while (iterator.hasNext()) {
            val hammer = iterator.next()
            if (!hammer.isActive) {
                iterator.remove()
                continue
            }

            hammer.update(deltaTime)

            // Mjolnir zraňuje VŠETKÝCH nepriateľov v trajektórii letu
            for (enemy in enemies) {
                if (!enemy.isAlive) continue
                if (hammer.hitEnemies.contains(enemy)) continue

                val dx = enemy.x - hammer.x
                val dy = enemy.y - hammer.y
                val distSq = dx * dx + dy * dy
                val hitDist = enemy.radius + hammer.radius

                if (distSq <= hitDist * hitDist) {
                    hammer.hitEnemies.add(enemy)
                    val isCrit = hammer.isCrit
                    val finalDamage = if (isCrit) hammer.damage * 2 else hammer.damage
                    enemy.takeDamage(finalDamage)
                    onEnemyHit?.invoke(enemy.x, enemy.y, finalDamage, isCrit)
                }
            }
        }
    }

    /**
     * Vrhne požadovaný počet kladív Mjolnir k najbližšiemu nepriateľovi alebo v smere pohľadu.
     */
    private fun throwHammers(playerX: Float, playerY: Float, aliveEnemies: List<WalkingTree>) {
        val sortedTargets = aliveEnemies.sortedBy { enemy ->
            val dx = enemy.x - playerX
            val dy = enemy.y - playerY
            dx * dx + dy * dy
        }

        val hasTarget = sortedTargets.isNotEmpty()
        val primaryTarget = if (hasTarget) sortedTargets.first() else null

        val baseAngle = if (primaryTarget != null) {
            atan2(primaryTarget.y - playerY, primaryTarget.x - playerX)
        } else {
            atan2(lastFacingDirY, lastFacingDirX)
        }

        for (i in 0 until hammerCount) {
            val offsetStep = 0.32f // cca 18 stupňov
            val offsetFactor = if (i % 2 == 1) (i + 1) / 2 else -(i / 2)
            val angle = baseAngle + (offsetFactor * offsetStep)

            val dirX = cos(angle)
            val dirY = sin(angle)

            val isCrit = critChance > 0f && Random.nextFloat() < critChance

            projectiles.add(
                MjolnirProjectile(
                    x = playerX,
                    y = playerY,
                    dirX = dirX,
                    dirY = dirY,
                    speed = flySpeed,
                    damage = damage,
                    maxFlyDistance = maxFlyDistance,
                    isCrit = isCrit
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
        fireTimer = 0f
        remainingBurstShots = 0
        burstTimer = 0f
        lastFacingDirX = 1f
        lastFacingDirY = 0f
        properties.reset()
    }
}
