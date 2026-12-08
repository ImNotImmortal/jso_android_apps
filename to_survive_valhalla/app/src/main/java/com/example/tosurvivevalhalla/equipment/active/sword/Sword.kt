package com.example.tosurvivevalhalla.equipment.active.sword

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import com.example.tosurvivevalhalla.equipment.active.ActiveEquipment
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Logika a fungovanie zbrane Meč (Sword).
 * Vykonáva seknutie na blízku vzdialenosť pred hrdinom v určenom radiuse a uhle.
 * Seknutie zraní všetkých nepriateľov v trajektórii výseku a zobrazí viditeľnú animáciu seknutia.
 */
class Sword : ActiveEquipment {

    override val id: String = "sword"
    override val name: String = "Meč"
    override var isUnlocked: Boolean = false

    // Vlastnosti a parametre meča
    val properties = SwordProperties()

    // Zoznam aktívnych vizuálnych efektov seknutí pre animáciu
    val slashEffects: MutableList<SwordSlashEffect> = mutableListOf()

    // Akcia spustená pri úspešnom zásahu nepriateľa mečom pre číslo poškodenia
    var onEnemyHit: ((Float, Float, Int, Boolean) -> Unit)? = null

    // Časovač pre meranie pauzy medzi seknutiami (2.0 sekundy v základe)
    private var fireTimer: Float = 0f

    // Stavové premenné pre sériu seknutí v jednom cykle (burst)
    private var remainingBurstShots: Int = 0
    private var burstTimer: Float = 0f

    // Smer, ktorým sa hrdina naposledy pozeral/pohyboval (výchozí doprava: 1, 0)
    var lastFacingDirX: Float = 1f
    var lastFacingDirY: Float = 0f

    // --- Delegované vlastnosti z SwordProperties ---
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

    var slashRadius: Float
        get() = properties.slashRadius
        set(value) { properties.slashRadius = value }

    var slashArcAngle: Float
        get() = properties.slashArcAngle
        set(value) { properties.slashArcAngle = value }

    var swordCount: Int
        get() = properties.swordCount
        set(value) { properties.swordCount = value }

    var critChance: Float
        get() = properties.critChance
        set(value) { properties.critChance = value }

    var burstCount: Int
        get() = properties.burstCount
        set(value) { properties.burstCount = value }

    // Cooldown v sekundách (2.0s v základe)
    val fireCooldown: Float get() = 1f / shotsPerSecond

    // Zostávajúci čas cooldownu a pomerné percento pre UI ukazovateľ
    override val remainingCooldown: Float get() = (fireCooldown - fireTimer).coerceAtLeast(0f)
    override val cooldownFraction: Float get() = if (fireCooldown > 0f) (remainingCooldown / fireCooldown).coerceIn(0f, 1f) else 0f

    /**
     * Okamžite vynuluje cooldown meča pri vylepšení, takže zbraň sekne ihneď.
     */
    fun resetCooldown() {
        fireTimer = fireCooldown
        remainingBurstShots = 0
        burstTimer = 0f
    }

    /**
     * Aktualizuje stav meča: meria cooldown 2 sekundy, vykonáva seknutia na blízko,
     * zraní všetkých nepriateľov v radiuse a aktualizuje animácie seknutí.
     */
    override fun update(
        deltaTime: Float,
        playerX: Float,
        playerY: Float,
        enemies: List<Enemy>,
        screenWidth: Int,
        screenHeight: Int
    ) {
        // 1. Aktualizácia pozície a čistenie dohrajúcich animácií seknutí
        val effectIter = slashEffects.iterator()
        while (effectIter.hasNext()) {
            val effect = effectIter.next()
            effect.x = playerX
            effect.y = playerY
            effect.update(deltaTime)
            if (!effect.isActive) {
                effectIter.remove()
            }
        }

        // 2. Časovač automatického seknutia mečom (1 seknutie každé 2 sekundy)
        fireTimer += deltaTime
        if (fireTimer >= fireCooldown) {
            fireTimer = 0f
            remainingBurstShots = burstCount
            burstTimer = 0.08f // Prvé seknutie odpálené ihneď
        }

        // 2b. Spracovanie série seknutí (burst)
        if (remainingBurstShots > 0) {
            burstTimer += deltaTime
            if (burstTimer >= 0.08f) {
                burstTimer = 0f
                remainingBurstShots -= 1

                val aliveEnemies = enemies.filter { it.isAlive }
                performSlash(playerX, playerY, aliveEnemies)
            }
        }
    }

    /**
     * Vykoná seknutie mečom v určitejšom radiuse pred hrdinom a zasiahne VŠETKÝCH nepriateľov vo výseku.
     */
    private fun performSlash(playerX: Float, playerY: Float, aliveEnemies: List<Enemy>) {
        // Vyhľadanie najbližších nepriateľov v dosahu seknutia
        val sortedTargets = aliveEnemies.filter { enemy ->
            val dx = enemy.x - playerX
            val dy = enemy.y - playerY
            val maxRange = slashRadius + enemy.radius
            (dx * dx + dy * dy) <= (maxRange * maxRange)
        }.sortedBy { enemy ->
            val dx = enemy.x - playerX
            val dy = enemy.y - playerY
            dx * dx + dy * dy
        }

        val primaryTarget = sortedTargets.firstOrNull()

        val baseAngle = if (primaryTarget != null) {
            atan2(primaryTarget.y - playerY, primaryTarget.x - playerX)
        } else {
            atan2(lastFacingDirY, lastFacingDirX)
        }

        for (i in 0 until swordCount) {
            val offsetStep = 0.52f // cca 30 stupňov rozptyl pri viacerých mečoch naraz
            val offsetFactor = if (i % 2 == 1) (i + 1) / 2 else -(i / 2)
            val slashAngle = baseAngle + (offsetFactor * offsetStep)

            // Vytvorenie animácie seknutia mečom s náhodným smerom švihu (zhora nadol alebo zdola nahor)
            slashEffects.add(
                SwordSlashEffect(
                    x = playerX,
                    y = playerY,
                    angle = slashAngle,
                    radius = slashRadius,
                    arcAngle = slashArcAngle,
                    isSwingFromTop = Random.nextBoolean()
                )
            )

            // Zasiahnutie VŠETKÝCH nepriateľov v danom radiuse a uhle seknutia
            val halfArcRad = Math.toRadians((slashArcAngle / 2f).toDouble()).toFloat()

            for (enemy in aliveEnemies) {
                val dx = enemy.x - playerX
                val dy = enemy.y - playerY
                val distSq = dx * dx + dy * dy
                val maxHitDist = slashRadius + enemy.radius

                // 1. Kontrola vzdialenosti
                if (distSq <= maxHitDist * maxHitDist) {
                    // 2. Kontrola uhla výseku
                    val enemyAngle = atan2(dy, dx)
                    val angleDiff = abs(shortAngleDist(enemyAngle, slashAngle))

                    if (angleDiff <= halfArcRad) {
                        val isCrit = critChance > 0f && Random.nextFloat() < critChance
                        val finalDamage = if (isCrit) damage * 2 else damage
                        enemy.takeDamage(finalDamage)
                        onEnemyHit?.invoke(enemy.x, enemy.y, finalDamage, isCrit)
                    }
                }
            }
        }
    }

    /**
     * Vypočíta najkratší uhlový rozdiel medzi dvoma uhlami v radiánoch.
     */
    private fun shortAngleDist(a: Float, b: Float): Float {
        var diff = (b - a + Math.PI.toFloat()) % (2f * Math.PI.toFloat()) - Math.PI.toFloat()
        if (diff < -Math.PI.toFloat()) diff += 2f * Math.PI.toFloat()
        return diff
    }

    /**
     * Reštartuje zbraň pri novej hre.
     */
    override fun reset() {
        isUnlocked = false
        slashEffects.clear()
        fireTimer = 0f
        remainingBurstShots = 0
        burstTimer = 0f
        lastFacingDirX = 1f
        lastFacingDirY = 0f
        properties.reset()
    }
}
