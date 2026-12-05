package com.example.tosurvivevalhalla.equipment.active.chainlightning

import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.equipment.active.ActiveEquipment
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Logika a fungovanie kúzla Reťazový Blesk (Chain Lightning).
 * Zasiahne primárneho nepriateľa a preskakuje na ďalších v dosahu chainRadius s 30% redukciou poškodenia pri každom preskoku.
 */
class ChainLightning : ActiveEquipment {

    override val id: String = "chain_lightning"
    override val name: String = "Reťazový Blesk"
    override var isUnlocked: Boolean = false

    // Vlastnosti a parametre reťazového blesku
    val properties = ChainLightningProperties()

    // Zoznam aktívnych vizuálnych animácií bleskových výbojov
    val boltEffects: MutableList<ChainLightningBoltEffect> = mutableListOf()

    // Akcia spustená pri úspešnom zásahu nepriateľa pre číslo poškodenia
    var onEnemyHit: ((Float, Float, Int, Boolean) -> Unit)? = null

    // Časovač pre meranie pauzy medzi kúzleniami (3.0 sekundy v základe)
    private var fireTimer: Float = 3.0f

    // Stavové premenné pre sériu kúzlení v jednom cykle (burst)
    private var remainingBurstShots: Int = 0
    private var burstTimer: Float = 0f

    // Smer, ktorým sa hrdina naposledy pozeral/pohyboval (výchozí doprava: 1, 0)
    var lastFacingDirX: Float = 1f
    var lastFacingDirY: Float = 0f

    // --- Delegované vlastnosti z ChainLightningProperties ---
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

    var chainCount: Int
        get() = properties.chainCount
        set(value) { properties.chainCount = value }

    var damageDecayFactor: Float
        get() = properties.damageDecayFactor
        set(value) { properties.damageDecayFactor = value }

    var chainRadius: Float
        get() = properties.chainRadius
        set(value) { properties.chainRadius = value }

    var multicastCount: Int
        get() = properties.multicastCount
        set(value) { properties.multicastCount = value }

    var critChance: Float
        get() = properties.critChance
        set(value) { properties.critChance = value }

    var burstCount: Int
        get() = properties.burstCount
        set(value) { properties.burstCount = value }

    // Cooldown v sekundách (3.0s v základe)
    val fireCooldown: Float get() = 1f / shotsPerSecond
    override val remainingCooldown: Float get() = (fireCooldown - fireTimer).coerceAtLeast(0f)
    override val cooldownFraction: Float get() = if (fireCooldown > 0f) (remainingCooldown / fireCooldown).coerceIn(0f, 1f) else 0f

    /**
     * Okamžite vynuluje cooldown reťazového blesku pri vylepšení, takže zbraň vystrelí ihneď.
     */
    fun resetCooldown() {
        fireTimer = fireCooldown
        remainingBurstShots = 0
        burstTimer = 0f
    }

    /**
     * Aktualizuje stav reťazového blesku: odčítava cooldown, vyvolá bleskový výboj,
     * zreťazí útok na nepriateľov s redukciou poškodenia a aktualizuje animácie.
     */
    override fun update(
        deltaTime: Float,
        playerX: Float,
        playerY: Float,
        enemies: List<WalkingTree>,
        screenWidth: Int,
        screenHeight: Int
    ) {
        // 1. Aktualizácia a čistenie dohrajúcich bleskových animácií
        val effectIter = boltEffects.iterator()
        while (effectIter.hasNext()) {
            val effect = effectIter.next()
            effect.update(deltaTime)
            if (!effect.isActive) {
                effectIter.remove()
            }
        }

        // 2. Časovač automatického kúzlenia blesku (1 výboj každé 3 sekundy)
        fireTimer += deltaTime
        if (fireTimer >= fireCooldown) {
            fireTimer = 0f
            remainingBurstShots = burstCount
            burstTimer = 0.08f // Prvý blesk odpálený ihneď
        }

        // 2b. Spracovanie série bleskov (burst)
        if (remainingBurstShots > 0) {
            burstTimer += deltaTime
            if (burstTimer >= 0.08f) {
                burstTimer = 0f
                remainingBurstShots -= 1

                val aliveEnemies = enemies.filter { it.isAlive }
                castLightning(playerX, playerY, aliveEnemies)
            }
        }
    }

    /**
     * Vykoná reťazový bleskový útok spájajúci hrdinu a reťaz nepriateľov.
     */
    private fun castLightning(playerX: Float, playerY: Float, aliveEnemies: List<WalkingTree>) {
        if (aliveEnemies.isEmpty()) return

        // Vyhľadanie prvotných cieľov podľa multicastCount
        val sortedPrimaryTargets = aliveEnemies.sortedBy { enemy ->
            val dx = enemy.x - playerX
            val dy = enemy.y - playerY
            dx * dx + dy * dy
        }.take(multicastCount)

        for (primaryTarget in sortedPrimaryTargets) {
            val visited = mutableSetOf<WalkingTree>()
            val boltPoints = mutableListOf<Pair<Float, Float>>()
            boltPoints.add(Pair(playerX, playerY))

            var currentEnemy: WalkingTree? = primaryTarget
            var currentDamage = damage.toFloat()

            // Reťazenie preskokov blesku (1 primárny + chainCount preskokov)
            while (currentEnemy != null && visited.size <= chainCount) {
                visited.add(currentEnemy)
                boltPoints.add(Pair(currentEnemy.x, currentEnemy.y))

                val isCrit = critChance > 0f && Random.nextFloat() < critChance
                val finalDmg = if (isCrit) (currentDamage * 2f).toInt() else currentDamage.toInt()
                val realDmg = finalDmg.coerceAtLeast(1)

                currentEnemy.takeDamage(realDmg)
                onEnemyHit?.invoke(currentEnemy.x, currentEnemy.y, realDmg, isCrit)

                // Redukcia poškodenia pre nasledujúci preskok (napr. 30% redukcia = * 0.70f)
                currentDamage *= damageDecayFactor

                // Vyhľadanie najbližšieho nezasiahnutého nepriateľa v dosahu chainRadius
                val lastEnemyX = currentEnemy.x
                val lastEnemyY = currentEnemy.y

                val nextTarget = aliveEnemies.filter { e -> e.isAlive && !visited.contains(e) }
                    .map { e ->
                        val dx = e.x - lastEnemyX
                        val dy = e.y - lastEnemyY
                        val dist = sqrt(dx * dx + dy * dy)
                        Pair(e, dist)
                    }
                    .filter { it.second <= chainRadius }
                    .minByOrNull { it.second }
                    ?.first

                currentEnemy = nextTarget
            }

            if (boltPoints.size > 1) {
                boltEffects.add(ChainLightningBoltEffect(boltPoints))
            }
        }
    }

    /**
     * Reštartuje zbraň pri novej hre.
     */
    override fun reset() {
        isUnlocked = false
        boltEffects.clear()
        fireTimer = 3.0f
        remainingBurstShots = 0
        burstTimer = 0f
        lastFacingDirX = 1f
        lastFacingDirY = 0f
        properties.reset()
    }
}
