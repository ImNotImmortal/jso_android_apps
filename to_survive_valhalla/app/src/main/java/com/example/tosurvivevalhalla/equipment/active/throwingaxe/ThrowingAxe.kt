package com.example.tosurvivevalhalla.equipment.active.throwingaxe

import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.equipment.active.ActiveEquipment
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Logika a fungovanie zbrane Vrhacia Sekera (Throwing Axe).
 */
class ThrowingAxe : ActiveEquipment {

    override val id: String = "throwing_axe"
    override val name: String = "Vrhacia Sekera"
    override var isUnlocked: Boolean = false

    val properties = ThrowingAxeProperties()
    val projectiles: MutableList<ThrowingAxeProjectile> = mutableListOf()
    var onEnemyHit: ((Float, Float, Int, Boolean) -> Unit)? = null

    private var fireTimer: Float = 0f
    private var remainingBurstShots: Int = 0
    private var burstTimer: Float = 0f

    var lastFacingDirX: Float = 1f
    var lastFacingDirY: Float = 0f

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

    val fireCooldown: Float get() = 1f / shotsPerSecond
    override val remainingCooldown: Float get() = (fireCooldown - fireTimer).coerceAtLeast(0f)
    override val cooldownFraction: Float get() = if (fireCooldown > 0f) (remainingCooldown / fireCooldown).coerceIn(0f, 1f) else 0f

    fun resetCooldown() {
        fireTimer = fireCooldown
        remainingBurstShots = 0
        burstTimer = 0f
    }

    override fun update(
        deltaTime: Float,
        playerX: Float,
        playerY: Float,
        enemies: List<WalkingTree>,
        screenWidth: Int,
        screenHeight: Int
    ) {
        fireTimer += deltaTime
        if (fireTimer >= fireCooldown) {
            fireTimer = 0f
            remainingBurstShots = burstCount
            burstTimer = 0.10f
        }

        if (remainingBurstShots > 0) {
            burstTimer += deltaTime
            if (burstTimer >= 0.10f) {
                burstTimer = 0f
                remainingBurstShots -= 1

                val aliveEnemies = enemies.filter { it.isAlive }
                throwAxes(playerX, playerY, aliveEnemies)
            }
        }

        val iterator = projectiles.iterator()
        while (iterator.hasNext()) {
            val axe = iterator.next()
            if (!axe.isActive) {
                iterator.remove()
                continue
            }

            axe.update(deltaTime, playerX, playerY)

            for (enemy in enemies) {
                if (!enemy.isAlive) continue
                if (axe.hitEnemies.contains(enemy)) continue

                val dx = enemy.x - axe.x
                val dy = enemy.y - axe.y
                val distSq = dx * dx + dy * dy
                val hitDist = enemy.radius + axe.radius

                if (distSq <= hitDist * hitDist) {
                    axe.hitEnemies.add(enemy)
                    val finalDamage = if (axe.isCrit) axe.damage * 2 else axe.damage
                    enemy.takeDamage(finalDamage)
                    onEnemyHit?.invoke(enemy.x, enemy.y, finalDamage, axe.isCrit)
                }
            }
        }
    }

    private fun throwAxes(playerX: Float, playerY: Float, aliveEnemies: List<WalkingTree>) {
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

        for (i in 0 until axeCount) {
            val targetEnemy = if (i < sortedTargets.size) sortedTargets[i] else primaryTarget

            var dirX: Float
            var dirY: Float

            if (targetEnemy != null && i < sortedTargets.size) {
                val dx = targetEnemy.x - playerX
                val dy = targetEnemy.y - playerY
                val len = Math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
                if (len > 0f) {
                    dirX = dx / len
                    dirY = dy / len
                } else {
                    dirX = lastFacingDirX
                    dirY = lastFacingDirY
                }
            } else {
                val offsetStep = 0.28f
                val offsetFactor = if (i % 2 == 1) (i + 1) / 2 else -(i / 2)
                val angle = baseAngle + (offsetFactor * offsetStep)
                dirX = cos(angle)
                dirY = sin(angle)
            }

            val isCrit = critChance > 0f && Random.nextFloat() < critChance

            projectiles.add(
                ThrowingAxeProjectile(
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
