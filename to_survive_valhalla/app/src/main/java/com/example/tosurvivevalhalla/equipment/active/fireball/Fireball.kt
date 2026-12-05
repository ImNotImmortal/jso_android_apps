package com.example.tosurvivevalhalla.equipment.active.fireball

import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.equipment.active.ActiveEquipment
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Reprezentuje stav zapálenia nepriateľa (Burn DoT – 50% poškodenia počas 4 sekúnd).
 */
class BurnState(
    var durationRemaining: Float,
    var tickTimer: Float = 0f,
    val totalBurnDmg: Float,
    val isCrit: Boolean = false
)

/**
 * Logika a fungovanie kúzla Ohnivá Guľa (Fireball).
 * Strieľa ohnivé gule na najbližšieho nepriateľa. Ohnivá guľa letí cez celú obrazovku,
 * zraňuje všetkých nepriateľov v ceste a pri vylepšení zapáli nepriateľov na 4 sekundy (50% dmg DoT).
 */
class Fireball : ActiveEquipment {

    override val id: String = "fireball"
    override val name: String = "Ohnivá Guľa"
    override var isUnlocked: Boolean = false

    // Vlastnosti a parametre ohnivej gule
    val properties = FireballProperties()

    // Zoznam aktívnych ohnivých gulí vo vzduchu
    val projectiles: MutableList<FireballProjectile> = mutableListOf()

    // Sledovanie zapálených nepriateľov a ich burn stavu
    val burningEnemies = mutableMapOf<WalkingTree, BurnState>()

    // Akcia spustená pri úspešnom zásahu nepriateľa pre číslo poškodenia
    var onEnemyHit: ((Float, Float, Int, Boolean) -> Unit)? = null

    // Časovač pre meranie pauzy medzi výstrelmi (2.0 sekundy v základe)
    private var fireTimer: Float = 2.0f

    // Stavové premenné pre sériu výstrelov v jednom cykle (burst)
    private var remainingBurstShots: Int = 0
    private var burstTimer: Float = 0f

    // Smer, ktorým sa hrdina naposledy pozeral/pohyboval (výchozí doprava: 1, 0)
    var lastFacingDirX: Float = 1f
    var lastFacingDirY: Float = 0f

    // --- Delegované vlastnosti z FireballProperties ---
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

    var fireballCount: Int
        get() = properties.fireballCount
        set(value) { properties.fireballCount = value }

    var isBurnEnabled: Boolean
        get() = properties.isBurnEnabled
        set(value) { properties.isBurnEnabled = value }

    var burnDuration: Float
        get() = properties.burnDuration
        set(value) { properties.burnDuration = value }

    var fireballSpeed: Float
        get() = properties.fireballSpeed
        set(value) { properties.fireballSpeed = value }

    var critChance: Float
        get() = properties.critChance
        set(value) { properties.critChance = value }

    var burstCount: Int
        get() = properties.burstCount
        set(value) { properties.burstCount = value }

    // Cooldown v sekundách (2.0s v základe)
    val fireCooldown: Float get() = 1f / shotsPerSecond
    override val remainingCooldown: Float get() = (fireCooldown - fireTimer).coerceAtLeast(0f)
    override val cooldownFraction: Float get() = if (fireCooldown > 0f) (remainingCooldown / fireCooldown).coerceIn(0f, 1f) else 0f

    /**
     * Okamžite vynuluje cooldown ohnivej gule pri vylepšení, takže zbraň vystrelí ihneď.
     */
    fun resetCooldown() {
        fireTimer = fireCooldown
        remainingBurstShots = 0
        burstTimer = 0f
    }

    /**
     * Aktualizuje stav ohnivej gule: meria cooldown 2s, strieľa gule,
     * posúva letiace gule cez celú obrazovku, vyhodnocuje zásahy a spracúva zapálenie (Burn DoT).
     */
    override fun update(
        deltaTime: Float,
        playerX: Float,
        playerY: Float,
        enemies: List<WalkingTree>,
        screenWidth: Int,
        screenHeight: Int
    ) {
        // 1. Časovač automatického výstrelu ohnivej gule (1 výstrel za 2 sekundy)
        fireTimer += deltaTime
        if (fireTimer >= fireCooldown) {
            fireTimer = 0f
            remainingBurstShots = burstCount
            burstTimer = 0.08f // Prvá dávka odpálená ihneď
        }

        // 1b. Spracovanie série výstrelov (burst)
        if (remainingBurstShots > 0) {
            burstTimer += deltaTime
            if (burstTimer >= 0.08f) {
                burstTimer = 0f
                remainingBurstShots -= 1

                val aliveEnemies = enemies.filter { it.isAlive }
                shootFireballs(playerX, playerY, aliveEnemies)
            }
        }

        // Výpočet hraníc výrezu kamery pre orezanie off-screen gulí
        val viewLeft = playerX - screenWidth / 2f
        val viewRight = playerX + screenWidth / 2f
        val viewTop = playerY - screenHeight / 2f
        val viewBottom = playerY + screenHeight / 2f

        // 2. Pohyb ohnivých gulí cez celú obrazovku a detekcia penetračného zásahu
        val iterator = projectiles.iterator()
        while (iterator.hasNext()) {
            val fireball = iterator.next()
            if (!fireball.isActive) {
                iterator.remove()
                continue
            }

            fireball.update(deltaTime, viewLeft, viewRight, viewTop, viewBottom)

            // Ohnivá guľa zraňuje VŠETKÝCH nepriateľov v trajektórii
            for (enemy in enemies) {
                if (!enemy.isAlive) continue
                if (fireball.hitEnemies.contains(enemy)) continue

                val dx = enemy.x - fireball.x
                val dy = enemy.y - fireball.y
                val distSq = dx * dx + dy * dy
                val hitDist = enemy.radius + fireball.radius

                if (distSq <= hitDist * hitDist) {
                    fireball.hitEnemies.add(enemy)
                    val isCrit = fireball.isCrit
                    val finalDamage = if (isCrit) fireball.damage * 2 else fireball.damage
                    enemy.takeDamage(finalDamage)
                    onEnemyHit?.invoke(enemy.x, enemy.y, finalDamage, isCrit)

                    // Ak je vylepšené zapálenie (Burn DoT 50% poškodenia počas 4 sekúnd)
                    if (fireball.isBurnEnabled) {
                        val totalBurnDmg = finalDamage * 0.50f
                        burningEnemies[enemy] = BurnState(
                            durationRemaining = fireball.burnDuration,
                            tickTimer = 0f,
                            totalBurnDmg = totalBurnDmg,
                            isCrit = isCrit
                        )
                    }
                }
            }
        }

        // 3. Spracovanie postupného horenia zapálených nepriateľov (Burn DoT – 50% počas 4s)
        val burnIter = burningEnemies.iterator()
        while (burnIter.hasNext()) {
            val entry = burnIter.next()
            val enemy = entry.key
            val burn = entry.value

            if (!enemy.isAlive || burn.durationRemaining <= 0f) {
                burnIter.remove()
                continue
            }

            burn.durationRemaining -= deltaTime
            burn.tickTimer += deltaTime

            // Tiknutie zapálenia každú 1.0 sekundu (4 tiky celkovo)
            if (burn.tickTimer >= 1.0f) {
                burn.tickTimer = 0f
                val tickDmg = (burn.totalBurnDmg / burn.durationRemaining.coerceAtLeast(1f)).toInt().coerceAtLeast(1)
                enemy.takeDamage(tickDmg)
                onEnemyHit?.invoke(enemy.x, enemy.y - 15f, tickDmg, burn.isCrit)
            }
        }
    }

    /**
     * Vystrelí požadovaný počet ohnivých gulí k najbližšiemu nepriateľovi alebo v smere pohľadu.
     */
    private fun shootFireballs(playerX: Float, playerY: Float, aliveEnemies: List<WalkingTree>) {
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

        for (i in 0 until fireballCount) {
            val offsetStep = 0.26f // cca 15 stupňov rozptyl vo vejári
            val offsetFactor = if (i % 2 == 1) (i + 1) / 2 else -(i / 2)
            val angle = baseAngle + (offsetFactor * offsetStep)

            val dirX = cos(angle)
            val dirY = sin(angle)

            val isCrit = critChance > 0f && Random.nextFloat() < critChance

            projectiles.add(
                FireballProjectile(
                    x = playerX,
                    y = playerY,
                    dirX = dirX,
                    dirY = dirY,
                    speed = fireballSpeed,
                    damage = damage,
                    isBurnEnabled = isBurnEnabled,
                    burnDuration = burnDuration,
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
        burningEnemies.clear()
        fireTimer = 2.0f
        remainingBurstShots = 0
        burstTimer = 0f
        lastFacingDirX = 1f
        lastFacingDirY = 0f
        properties.reset()
    }
}
