package com.example.tosurvivevalhalla.equipment.active.thunderstrike

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import com.example.tosurvivevalhalla.equipment.active.ActiveEquipment
import kotlin.math.abs
import kotlin.random.Random

/**
 * Logika a fungovanie útoku Thunderstrike (Blesk z oblohy).
 * Nevychádza z hráča – z oblohy udrie blesk priamo na náhodného nepriateľa,
 * pričom váženou náhodou výrazne uprednostňuje nepriateľov s vyšším HP.
 */
class Thunderstrike : ActiveEquipment {

    override val id: String = "thunderstrike"
    override val name: String = "Thunderstrike"
    override var isUnlocked: Boolean = false

    // Vlastnosti a parametre útoku Thunderstrike
    val properties = ThunderstrikeProperties()

    // Zoznam aktívnych vizuálnych efektov úderov blesku z oblohy
    val strikeEffects: MutableList<ThunderstrikeEffect> = mutableListOf()

    // Akcia spustená pri úspešnom zásahu nepriateľa (pre vyskakujúce čísla poškodenia)
    var onEnemyHit: ((Float, Float, Int, Boolean) -> Unit)? = null

    // Časovač cooldownu medzi zoslaniami (3.0s v základe)
    private var fireTimer: Float = 3.0f

    // Stavové premenné pre sériu úderov (burst)
    private var remainingBurstShots: Int = 0
    private var burstTimer: Float = 0f

    // --- Delegované vlastnosti z ThunderstrikeProperties ---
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

    var strikeCount: Int
        get() = properties.strikeCount
        set(value) { properties.strikeCount = value }

    var impactRadius: Float
        get() = properties.impactRadius
        set(value) { properties.impactRadius = value }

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
     * Okamžite vynuluje cooldown pri odomknutí alebo vylepšení, aby blesk udrel ihneď.
     */
    fun resetCooldown() {
        fireTimer = fireCooldown
        remainingBurstShots = 0
        burstTimer = 0f
    }

    /**
     * Aktualizuje animácie bleskov, časovač cooldownu a vyvoláva údery z oblohy.
     */
    override fun update(
        deltaTime: Float,
        playerX: Float,
        playerY: Float,
        enemies: List<Enemy>,
        screenWidth: Int,
        screenHeight: Int
    ) {
        // 1. Aktualizácia a čistenie dohrávajúcich efektov úderov blesku
        val effectIter = strikeEffects.iterator()
        while (effectIter.hasNext()) {
            val effect = effectIter.next()
            effect.update(deltaTime)
            if (!effect.isActive) {
                effectIter.remove()
            }
        }

        // 2. Časovač automatického zoslania Thunderstrike
        fireTimer += deltaTime
        if (fireTimer >= fireCooldown) {
            fireTimer = 0f
            remainingBurstShots = burstCount
            burstTimer = 0.12f // Prvá salva udrie ihneď
        }

        // 2b. Spracovanie burst sálv
        if (remainingBurstShots > 0) {
            burstTimer += deltaTime
            if (burstTimer >= 0.12f) {
                burstTimer = 0f
                remainingBurstShots -= 1

                castThunderstrike(playerX, playerY, enemies, screenWidth, screenHeight)
            }
        }
    }

    /**
     * Vyberie náhodného nepriateľa s váženou pravdepodobnosťou úmernou druhej mocnine jeho HP (hp²),
     * takže nepriatelia s vyšším HP majú výrazne vyššiu šancu na zásah, pričom výber ostáva náhodný.
     */
    internal fun selectWeightedRandomTarget(candidates: List<Enemy>, random: Random = Random): Enemy? {
        if (candidates.isEmpty()) return null
        if (candidates.size == 1) return candidates[0]

        var totalWeight = 0.0
        for (enemy in candidates) {
            val hpVal = enemy.hp.coerceAtLeast(1).toDouble()
            totalWeight += hpVal * hpVal
        }

        var roll = random.nextDouble() * totalWeight
        for (enemy in candidates) {
            val hpVal = enemy.hp.coerceAtLeast(1).toDouble()
            roll -= hpVal * hpVal
            if (roll <= 0.0) {
                return enemy
            }
        }
        return candidates.last()
    }

    /**
     * Zoslanie bleskov z oblohy na cieľových nepriateľov.
     */
    private fun castThunderstrike(
        playerX: Float,
        playerY: Float,
        enemies: List<Enemy>,
        screenWidth: Int,
        screenHeight: Int
    ) {
        val aliveEnemies = enemies.filter { it.isAlive }
        if (aliveEnemies.isEmpty()) return

        // Uprednostníme nepriateľov vo viditeľnej oblasti kamery (s malým presahom), aby hráč videl úder z neba;
        // ak na obrazovke nikto nie je, vyberáme zo všetkých živých nepriateľov.
        val halfW = (if (screenWidth > 0) screenWidth / 2f else 540f) + 80f
        val halfH = (if (screenHeight > 0) screenHeight / 2f else 960f) + 80f
        val visibleEnemies = aliveEnemies.filter { enemy ->
            abs(enemy.x - playerX) <= halfW && abs(enemy.y - playerY) <= halfH
        }

        val initialPool = if (visibleEnemies.isNotEmpty()) visibleEnemies else aliveEnemies
        val remainingDistinct = initialPool.toMutableList()

        // Výška oblohy nad cieľom – vždy dostatočne vysoko nad horným okrajom obrazovky
        val skyDropHeight = maxOf(screenHeight.toFloat() * 0.95f, 980f)
        val impactRadiusSq = impactRadius * impactRadius

        var strikesExecuted = 0
        while (strikesExecuted < strikeCount) {
            strikesExecuted++
            val poolToPickFrom = remainingDistinct.filter { it.isAlive }.ifEmpty {
                initialPool.filter { it.isAlive }.ifEmpty {
                    aliveEnemies.filter { it.isAlive }
                }
            }
            if (poolToPickFrom.isEmpty()) break

            val target = selectWeightedRandomTarget(poolToPickFrom) ?: break
            remainingDistinct.remove(target)

            val strikeX = target.x
            val strikeY = target.y
            val skyX = strikeX + (Random.nextFloat() - 0.5f) * 140f
            val skyY = strikeY - skyDropHeight

            val isCrit = critChance > 0f && Random.nextFloat() < critChance
            val primaryDmg = if (isCrit) damage * 2 else damage

            // 1. Priamy zásah cieľového nepriateľa bleskom z oblohy
            target.takeDamage(primaryDmg)
            onEnemyHit?.invoke(strikeX, strikeY, primaryDmg, isCrit)

            // 2. Okolití nepriatelia v dosahu tlakovej vlny (impactRadius) utŕžia 50% splash poškodenie
            if (impactRadius > 0f) {
                val splashDmg = (primaryDmg * 0.5f).toInt().coerceAtLeast(1)
                for (other in aliveEnemies) {
                    if (other === target || !other.isAlive) continue
                    val dx = other.x - strikeX
                    val dy = other.y - strikeY
                    if (dx * dx + dy * dy <= impactRadiusSq) {
                        other.takeDamage(splashDmg)
                        onEnemyHit?.invoke(other.x, other.y, splashDmg, false)
                    }
                }
            }

            strikeEffects.add(
                ThunderstrikeEffect(
                    targetX = strikeX,
                    targetY = strikeY,
                    skyX = skyX,
                    skyY = skyY,
                    impactRadius = impactRadius,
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
        strikeEffects.clear()
        fireTimer = 3.0f
        remainingBurstShots = 0
        burstTimer = 0f
        properties.reset()
    }
}
