package com.example.tosurvivevalhalla.equipment.active.bow

import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.equipment.active.ActiveEquipment
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Logika a fungovanie zbrane Luk (Bow).
 * Riadi časovač streľby, automatické zameriavanie nepriateľov, vytváranie šípov a detekciu kolízií s nepriateľmi.
 */
class Bow : ActiveEquipment {

    override val id: String = "bow"
    override val name: String = "Luk"
    override var isUnlocked: Boolean = true

    // Základné štatistiky a vlastnosti luku
    val properties = BowProperties()

    // Zoznam všetkých aktívnych šípov, ktoré práve letia svetom
    val arrows: MutableList<Arrow> = mutableListOf()

    // Akcia spustená pri úspešnom zásahu nepriateľa (pre vytvorenie vyskakujúceho čísla poškodenia)
    var onEnemyHit: ((Float, Float, Int, Boolean) -> Unit)? = null

    // Časovač pre meranie pauzy medzi jednotlivými výstrelmi
    private var fireTimer: Float = 0f

    // Stavové premenné pre sériu výstrelov za sebou (burst)
    private var remainingBurstShots: Int = 0
    private var burstTimer: Float = 0f

    // --- Delegované vlastnosti z BowProperties pre jednoduchší prístup ---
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

    var arrowCount: Int
        get() = properties.arrowCount
        set(value) { properties.arrowCount = value }

    var pierceCount: Int
        get() = properties.pierceCount
        set(value) { properties.pierceCount = value }

    var critChance: Float
        get() = properties.critChance
        set(value) { properties.critChance = value }

    var arrowSpeed: Float
        get() = properties.arrowSpeed
        set(value) { properties.arrowSpeed = value }

    var burstCount: Int
        get() = properties.burstCount
        set(value) { properties.burstCount = value }

    var ricochetCount: Int
        get() = properties.ricochetCount
        set(value) { properties.ricochetCount = value }

    var ricochetRadius: Float
        get() = properties.ricochetRadius
        set(value) { properties.ricochetRadius = value }

    // Pauza v sekundách medzi dvoma hlavnými výstrelmi
    val fireCooldown: Float get() = 1f / shotsPerSecond

    // Zostávajúci čas cooldownu a pomerné percento pre UI ukazovateľ
    override val remainingCooldown: Float get() = (fireCooldown - fireTimer).coerceAtLeast(0f)
    override val cooldownFraction: Float get() = if (fireCooldown > 0f) (remainingCooldown / fireCooldown).coerceIn(0f, 1f) else 0f

    /**
     * Okamžite vynuluje cooldown luku pri vylepšení, takže zbraň vystrelí ihneď.
     */
    fun resetCooldown() {
        fireTimer = fireCooldown
        remainingBurstShots = 0
        burstTimer = 0f
    }

    /**
     * Aktualizuje stav luku: odčítava časovač streľby, zameriava nepriateľov,
     * strieľa zbraň v sériách (burst) a kontroluje zásahy, odrazy (ricochet) a prieraznosť.
     */
    override fun update(
        deltaTime: Float,
        playerX: Float,
        playerY: Float,
        enemies: List<WalkingTree>,
        screenWidth: Int,
        screenHeight: Int
    ) {
        // 1. Hlavný časovač automatickej streľby
        fireTimer += deltaTime
        if (fireTimer >= fireCooldown) {
            fireTimer = 0f
            remainingBurstShots = burstCount
            burstTimer = 0.08f // Spustí prvú dávku v sérii ihneď
        }

        // 1b. Spracovanie série výstrelov za sebou (burst)
        if (remainingBurstShots > 0) {
            burstTimer += deltaTime
            if (burstTimer >= 0.08f) { // 0.08s pauza medzi dávkami v sérii
                burstTimer = 0f
                remainingBurstShots -= 1

                val aliveEnemies = enemies.filter { it.isAlive }
                if (aliveEnemies.isNotEmpty()) {
                    shootArrows(playerX, playerY, aliveEnemies)
                }
            }
        }

        // 2. Aktualizácia pohybu letiacich šípov a detekcia zranenia nepriateľov
        val iterator = arrows.iterator()
        while (iterator.hasNext()) {
            val arrow = iterator.next()
            if (!arrow.isActive) {
                iterator.remove()
                continue
            }

            arrow.update(deltaTime, playerX, playerY, screenWidth, screenHeight)

            // Detekcia kolízie šípu s nepriateľmi (s podporou odrazov, prieraznosti a kritických zásahov)
            for (enemy in enemies) {
                if (!enemy.isAlive) continue
                if (arrow.hitEnemies.contains(enemy)) continue

                val dx = enemy.x - arrow.x
                val dy = enemy.y - arrow.y
                val distSq = dx * dx + dy * dy
                val hitDist = enemy.radius + arrow.radius

                // Zásah nepriateľa! Udeliť poškodenie
                if (distSq <= hitDist * hitDist) {
                    arrow.hitEnemies.add(enemy)
                    val finalDamage = if (arrow.isCrit) arrow.damage * 2 else arrow.damage
                    enemy.takeDamage(finalDamage)
                    onEnemyHit?.invoke(enemy.x, enemy.y, finalDamage, arrow.isCrit)

                    // 1. Ak má šíp odraz (ricochet), odrazí sa k najbližšiemu nepriateľovi v rámci ricochetRadius
                    // Rádius sa skaluje podľa rozlíšenia displeja (referencia 1080p), aby bola hra rovnako férová na 720p, 1080p aj 1440p
                    if (arrow.ricochetCount > 0) {
                        val scale = if (screenWidth > 0) (screenWidth / 1080f).coerceAtLeast(0.5f) else 1.0f
                        val effectiveRadius = ricochetRadius * scale
                        val maxRicochetDistSq = effectiveRadius * effectiveRadius

                        val nextTarget = enemies.filter { e ->
                            if (!e.isAlive || arrow.hitEnemies.contains(e)) return@filter false
                            val rdx = e.x - arrow.x
                            val rdy = e.y - arrow.y
                            (rdx * rdx + rdy * rdy) <= maxRicochetDistSq
                        }.minByOrNull { e ->
                            val rdx = e.x - arrow.x
                            val rdy = e.y - arrow.y
                            rdx * rdx + rdy * rdy
                        }

                        if (nextTarget != null) {
                            arrow.ricochetCount -= 1
                            val rdx = nextTarget.x - arrow.x
                            val rdy = nextTarget.y - arrow.y
                            val rlen = sqrt(rdx * rdx + rdy * rdy)
                            if (rlen > 0f) {
                                arrow.dirX = rdx / rlen
                                arrow.dirY = rdy / rlen
                            }
                        } else if (arrow.pierceCount > 0) {
                            arrow.pierceCount -= 1
                        } else {
                            arrow.isActive = false
                            break
                        }
                    } else if (arrow.pierceCount > 0) {
                        arrow.pierceCount -= 1
                    } else {
                        arrow.isActive = false
                        break
                    }
                }
            }
        }
    }

    /**
     * Vystrelí požadovaný počet šípov (arrowCount) na najbližších nepriateľov.
     */
    private fun shootArrows(playerX: Float, playerY: Float, aliveEnemies: List<WalkingTree>) {
        val sortedTargets = aliveEnemies.sortedBy { enemy ->
            val dx = enemy.x - playerX
            val dy = enemy.y - playerY
            dx * dx + dy * dy
        }

        val primaryTarget = sortedTargets.first()
        val baseAngle = atan2(primaryTarget.y - playerY, primaryTarget.x - playerX)

        for (i in 0 until arrowCount) {
            val targetEnemy = if (i < sortedTargets.size) sortedTargets[i] else primaryTarget

            var dirX: Float
            var dirY: Float

            if (i < sortedTargets.size) {
                val dx = targetEnemy.x - playerX
                val dy = targetEnemy.y - playerY
                val len = sqrt(dx * dx + dy * dy)
                if (len > 0f) {
                    dirX = dx / len
                    dirY = dy / len
                } else {
                    dirX = 1f
                    dirY = 0f
                }
            } else {
                val offsetStep = 0.22f // cca 12 stupňov
                val offsetFactor = if (i % 2 == 1) (i + 1) / 2 else -(i / 2)
                val angle = baseAngle + (offsetFactor * offsetStep)
                dirX = cos(angle)
                dirY = sin(angle)
            }

            val isCrit = critChance > 0f && Random.nextFloat() < critChance

            arrows.add(
                Arrow(
                    x = playerX,
                    y = playerY,
                    dirX = dirX,
                    dirY = dirY,
                    speed = arrowSpeed,
                    damage = damage,
                    pierceCount = pierceCount,
                    ricochetCount = ricochetCount,
                    isCrit = isCrit
                )
            )
        }
    }

    /**
     * Reštartuje úroveň a parametre luku na výchozie hodnoty pri novej hre.
     */
    override fun reset() {
        isUnlocked = true
        arrows.clear()
        fireTimer = 0f
        remainingBurstShots = 0
        burstTimer = 0f
        properties.reset()
    }
}
