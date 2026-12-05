package com.example.tosurvivevalhalla.equipment.active.flamespheres

import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.equipment.active.ActiveEquipment
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Logika a fungovanie zbrane Plamenné Sféry (Flame Spheres).
 * Vyvolá okruh plamenných sfér, ktoré rotujú okolo hrdinu po dobu trvania (základ 5.0s) a zraňujú nepriateľov.
 * Po skončení trvania sféry počas 1.0s plynule zhasínajú a miznú vo vzduchu.
 */
class FlameSpheres : ActiveEquipment {

    override val id: String = "flame_spheres"
    override val name: String = "Plamenné Sféry"
    override var isUnlocked: Boolean = false

    val properties = FlameSpheresProperties()
    var onEnemyHit: ((Float, Float, Int, Boolean) -> Unit)? = null

    var isOrbitActive: Boolean = false
    var activeTimer: Float = 0f
    private var fireTimer: Float = 10.0f

    // Stav miznutia (1.0s plynulý fade-out po skončení trvania)
    var isVanishing: Boolean = false
    var vanishingTimer: Float = 0f
    val maxVanishingDuration: Float = 1.0f

    var currentAngleDeg: Float = 0f
    private var totalGameTime: Float = 0f
    private val lastHitTimes = mutableMapOf<WalkingTree, Float>()

    override var totalUpgrades: Int
        get() = properties.totalUpgrades
        set(value) { properties.totalUpgrades = value }

    override val level: Int get() = properties.level

    var shotsPerSecond: Float
        get() = properties.shotsPerSecond
        set(value) { properties.shotsPerSecond = value }

    var duration: Float
        get() = properties.duration
        set(value) { properties.duration = value }

    var damage: Int
        get() = properties.damage
        set(value) { properties.damage = value }

    var sphereCount: Int
        get() = properties.sphereCount
        set(value) { properties.sphereCount = value }

    var orbitRadius: Float
        get() = properties.orbitRadius
        set(value) { properties.orbitRadius = value }

    var orbitRotationSpeed: Float
        get() = properties.orbitRotationSpeed
        set(value) { properties.orbitRotationSpeed = value }

    var critChance: Float
        get() = properties.critChance
        set(value) { properties.critChance = value }

    val fireCooldown: Float get() = 1f / shotsPerSecond
    override val remainingCooldown: Float get() = if (isOrbitActive || isVanishing) 0f else (fireCooldown - fireTimer).coerceAtLeast(0f)
    override val cooldownFraction: Float get() = if (!isOrbitActive && !isVanishing && fireCooldown > 0f) (remainingCooldown / fireCooldown).coerceIn(0f, 1f) else 0f

    /**
     * Zistí, či sú sféry viditeľné (buď v aktívnom trvaní alebo počas 1s fázy miznutia).
     */
    val isVisibleInWorld: Boolean get() = isOrbitActive || (isVanishing && vanishingTimer > 0f)

    /**
     * Vráti pomernú priehľadnosť sfér (1.0 pri plnej aktivite, 1.0 ➔ 0.0 počas 1s miznutia).
     */
    fun getSphereAlphaFraction(): Float {
        return when {
            isOrbitActive -> 1.0f
            isVanishing -> (vanishingTimer / maxVanishingDuration).coerceIn(0f, 1f)
            else -> 0f
        }
    }

    fun resetCooldown() {
        isOrbitActive = true
        activeTimer = duration
        isVanishing = false
        vanishingTimer = 0f
        fireTimer = 0f
        lastHitTimes.clear()
    }

    override fun update(
        deltaTime: Float,
        playerX: Float,
        playerY: Float,
        enemies: List<WalkingTree>,
        screenWidth: Int,
        screenHeight: Int
    ) {
        totalGameTime += deltaTime
        currentAngleDeg = (currentAngleDeg + orbitRotationSpeed * deltaTime) % 360f

        // 1. Správa aktívneho trvania (5s) a fázy miznutia (1s)
        if (isOrbitActive) {
            activeTimer -= deltaTime
            if (activeTimer <= 0f) {
                isOrbitActive = false
                isVanishing = true
                vanishingTimer = maxVanishingDuration
                fireTimer = 0f
            }
        } else {
            fireTimer += deltaTime
            if (isVanishing) {
                vanishingTimer -= deltaTime
                if (vanishingTimer <= 0f) {
                    isVanishing = false
                }
            }
            if (fireTimer >= fireCooldown) {
                isOrbitActive = true
                activeTimer = duration
                isVanishing = false
                vanishingTimer = 0f
                fireTimer = 0f
                lastHitTimes.clear()
            }
        }

        // 2. Kolízie plamenných sfér s nepriateľmi (funguje počas plne aktívneho trvania)
        if (isOrbitActive) {
            val angleStep = 360f / sphereCount.coerceAtLeast(1)

            for (i in 0 until sphereCount) {
                val sphereAngleDeg = currentAngleDeg + (i * angleStep)
                val angleRad = Math.toRadians(sphereAngleDeg.toDouble())

                val fx = playerX + cos(angleRad).toFloat() * orbitRadius
                val fy = playerY + sin(angleRad).toFloat() * orbitRadius

                for (enemy in enemies) {
                    if (!enemy.isAlive) continue

                    val dx = enemy.x - fx
                    val dy = enemy.y - fy
                    val distSq = dx * dx + dy * dy
                    val hitDist = enemy.radius + 20f

                    if (distSq <= hitDist * hitDist) {
                        val lastHit = lastHitTimes[enemy] ?: -100f
                        if (totalGameTime - lastHit >= 0.35f) {
                            lastHitTimes[enemy] = totalGameTime
                            val isCrit = critChance > 0f && Random.nextFloat() < critChance
                            val finalDamage = if (isCrit) damage * 2 else damage
                            enemy.takeDamage(finalDamage)
                            onEnemyHit?.invoke(enemy.x, enemy.y, finalDamage, isCrit)
                        }
                    }
                }
            }
        }
    }

    fun getSpherePositions(playerX: Float, playerY: Float): List<Pair<Float, Float>> {
        if (!isVisibleInWorld) return emptyList()

        val list = mutableListOf<Pair<Float, Float>>()
        val angleStep = 360f / sphereCount.coerceAtLeast(1)

        for (i in 0 until sphereCount) {
            val sphereAngleDeg = currentAngleDeg + (i * angleStep)
            val angleRad = Math.toRadians(sphereAngleDeg.toDouble())
            val fx = playerX + cos(angleRad).toFloat() * orbitRadius
            val fy = playerY + sin(angleRad).toFloat() * orbitRadius
            list.add(Pair(fx, fy))
        }

        return list
    }

    override fun reset() {
        isUnlocked = false
        isOrbitActive = false
        activeTimer = 0f
        isVanishing = false
        vanishingTimer = 0f
        fireTimer = 10.0f
        currentAngleDeg = 0f
        totalGameTime = 0f
        lastHitTimes.clear()
        properties.reset()
    }
}
