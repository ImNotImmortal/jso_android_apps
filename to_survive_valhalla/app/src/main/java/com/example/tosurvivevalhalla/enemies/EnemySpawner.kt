package com.example.tosurvivevalhalla.enemies

import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.enemies.wildwolf.WildWolf
import kotlin.math.floor
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Konfigurácia vlastností, času štartu, frekvencie a množstva pre konkrétny typ nepriateľa.
 */
data class EnemyTypeConfig(
    val typeId: String,
    val name: String,
    val baseHp: Int,
    
    // Čas a parametre štartu
    val startTimeSeconds: Float,      // Čas od začiatku hry, kedy sa tento typ začne objavovať
    val spawnIntervalSeconds: Float,  // Frekvencia spawnu novej vlny (v sekundách)
    
    // Náběhová fáza a množstvá
    val warmupDurationSeconds: Float = 0f, // Ako dlho trvá "nábehová" fáza od startTimeSeconds
    val warmupSpawnQuantity: Int = 1,      // Počet kusov vo vlne počas nábehovej fázy
    val targetSpawnQuantity: Int = 1,      // Počet kusov vo vlne PO nábehovej fáze
    
    // Podmienky ukončenia spawnu (nullable)
    val endTimeSeconds: Float? = null,     // Čas hry, kedy sa spawn tohto nepriateľa nadobro vypne
    val endPlayerLevel: Int? = null,       // Úroveň hráča, pri ktorej sa spawn tohto nepriateľa nadobro vypne
    val maxTotalSpawns: Int? = null,       // Maximálny celkový počet spawnutých kusov za celú hru
    val maxActiveCount: Int? = null,       // Maximálny okamžitý počet živých kusov na mape naraz (napr. 35)
    
    // Fyzikálne vlastnosti monštra
    val speed: Float = 140f,
    val damagePerSecond: Float = 1.0f,
    val critChance: Float = 0f,
    val radius: Float = 36f
)

/**
 * Runtime stav pre sledovanie časovačov, limitov a úrovne odomknutia pre konkrétny typ nepriateľa.
 */
class EnemyTypeState(
    val config: EnemyTypeConfig,
    var spawnTimer: Float = 0f,
    var unlockPlayerLevel: Int? = null,
    var totalSpawnedCount: Int = 0,        // Koľko kusov tohto typu sa už celkovo spawnlo
    var isDespawnedPermanently: Boolean = false // Flag, či bol spawn už natrvalo vypnutý (kvôli limitom)
)

/**
 * Generátor a správca nepriateľov (Enemy Spawner).
 * Pravidelne vytvára nových nepriateľov mimo obrazovku, škáluje ich HP podľa ubehnutého času
 * a získaných úrovní hráča od momentu ich štartu, a zabezpečuje ich relokáciu pri odbehnutí hráča.
 */
class EnemySpawner {

    // Zoznam všetkých aktívnych nepriateľov prítomných v hernom svete
    val enemies: MutableList<Enemy> = mutableListOf()

    // Akcia spustená pri smrti nepriateľa (zabezpečí vznik XP guličky na mieste smrti v GameState)
    var onEnemyDied: ((Float, Float) -> Unit)? = null

    // Sledovanie runtime stavov pre rôzne typy nepriateľov, ktorí prichádzajú do hry postupne
    private val enemyTypeStates = mutableListOf<EnemyTypeState>()

    init {
        // Zaregistrujeme jednotlivé typy nepriateľov a ich štartovacie pravidlá
        registerEnemyType(WalkingTree.Config)
        registerEnemyType(WildWolf.Config)
    }

    /**
     * Zaregistruje nový typ nepriateľa do Spawneru.
     * Túto metódu môžete volať pri pridávaní ďalších príšer bez zmeny jadrovej logiky.
     */
    fun registerEnemyType(config: EnemyTypeConfig) {
        enemyTypeStates.add(EnemyTypeState(config))
    }

    /**
     * Hlavný cyklus pre nepriateľov. Vytvára nových nepriateľov podľa ich času štartu a frekvencie,
     * škáluje ich životy (HP), posúva ich k hráčovi a relokuje vzdialených nepriateľov.
     */
    fun update(
        deltaTime: Float,
        playerX: Float,
        playerY: Float,
        playerRadius: Float,
        screenWidth: Int,
        screenHeight: Int,
        survivalTimeSeconds: Float = 0f,
        playerLevel: Int = 1
    ) {
        if (screenWidth <= 0 || screenHeight <= 0) return

        // 1. Spawnovanie nových nepriateľov podľa ich konfigurácií
        for (state in enemyTypeStates) {
            if (state.isDespawnedPermanently) continue

            val config = state.config

            // Kontrola podmienok pre DEFINITÍVNE ukončenie spawnu
            if ((config.endTimeSeconds != null && survivalTimeSeconds >= config.endTimeSeconds) ||
                (config.endPlayerLevel != null && playerLevel >= config.endPlayerLevel) ||
                (config.maxTotalSpawns != null && state.totalSpawnedCount >= config.maxTotalSpawns)
            ) {
                state.isDespawnedPermanently = true
                continue
            }

            // Skontrolujeme, či už nastal čas štartu pre tento typ nepriateľa
            if (survivalTimeSeconds >= config.startTimeSeconds) {
                // Zaznamenáme úroveň hráča v momente odomknutia tohto typu nepriateľa
                if (state.unlockPlayerLevel == null) {
                    state.unlockPlayerLevel = playerLevel
                }

                state.spawnTimer += deltaTime
                if (state.spawnTimer >= config.spawnIntervalSeconds) {
                    state.spawnTimer = 0f

                    val currentActiveCount = enemies.count { it.isAlive && it.typeId == config.typeId }

                    // Zistíme, či sme stále v nábehovej fáze (Warm-up) alebo už v plnej prevádzke
                    val timeSinceStart = survivalTimeSeconds - config.startTimeSeconds
                    val currentSpawnQuantity = if (timeSinceStart < config.warmupDurationSeconds) {
                        config.warmupSpawnQuantity
                    } else {
                        config.targetSpawnQuantity
                    }

                    // Obmedzenie počtu spawnov podľa maxTotalSpawns aj maxActiveCount (okamžitý limit na mape)
                    var allowedSpawnQuantity = currentSpawnQuantity

                    if (config.maxTotalSpawns != null) {
                        val remainingTotal = config.maxTotalSpawns - state.totalSpawnedCount
                        allowedSpawnQuantity = minOf(allowedSpawnQuantity, remainingTotal)
                    }

                    if (config.maxActiveCount != null) {
                        val remainingActiveSlots = config.maxActiveCount - currentActiveCount
                        allowedSpawnQuantity = minOf(allowedSpawnQuantity, remainingActiveSlots)
                    }

                    val actualSpawnQuantity = allowedSpawnQuantity.coerceAtLeast(0)

                    // Výpočet škálovaného HP pre tento typ nepriateľa
                    val scaledHp = calculateScaledHp(config, state, survivalTimeSeconds, playerLevel)

                    // Vygenerujeme požadované množstvo nepriateľov v tejto vlne
                    for (q in 0 until actualSpawnQuantity) {
                        spawnEnemyInstance(config, scaledHp, playerX, playerY, screenWidth, screenHeight)
                        state.totalSpawnedCount++
                    }
                }
            }
        }

        // Vzdialenosť, za ktorou sa príliš vzdialení nepriatelia presunú späť k okraju výhľadu
        val relocateDist = maxOf(screenWidth, screenHeight) * 1.25f + 200f
        val relocateDistSq = relocateDist * relocateDist

        // 2. Pohyb nepriateľov k hráčovi a relokácia vzdialených nepriateľov
        val iterator = enemies.iterator()
        while (iterator.hasNext()) {
            val enemy = iterator.next()
            if (enemy.isAlive) {
                enemy.update(deltaTime, playerX, playerY, playerRadius)

                val dx = enemy.x - playerX
                val dy = enemy.y - playerY
                if (dx * dx + dy * dy > relocateDistSq) {
                    placeOutsideScreen(enemy, playerX, playerY, screenWidth, screenHeight)
                }
            } else {
                iterator.remove()
            }
        }

        // 3. Separácia nepriateľov od seba
        separateEnemies()
    }

    /**
     * Vypočíta škálované HP pre nepriateľa podľa času štartu, pričom sa sčítava 
     * fixné percento z ich ZÁKLADNÉHO HP (Base HP) (Aditívne škálovanie):
     * - +100% z Base HP za prvých 5 získaných úrovní a potom za každé ďalšie 3 úrovne od momentu štartu.
     * - +50% z Base HP za každých odohraných 80 sekúnd OD MOMENTU ŠTARTU tohto nepriateľa.
     * Výsledok sa pri desatinnom čísle vždy zaokrúhľuje nadol.
     */
    fun calculateScaledHp(
        config: EnemyTypeConfig,
        state: EnemyTypeState,
        survivalTimeSeconds: Float,
        playerLevel: Int
    ): Int {
        val unlockLevel = state.unlockPlayerLevel ?: playerLevel

        // 1. Získané úrovne hráča od momentu štartu nepriateľa
        val levelsGained = (playerLevel - unlockLevel).coerceAtLeast(0)

        // Výpočet poctu navýšení (scaling steps) pre úrovne:
        // Prvý bonus je za 5 úrovní, každý ďalší je za každé 3 úrovne
        val levelScalingSteps = if (levelsGained >= 5) {
            1 + ((levelsGained - 5) / 3)
        } else {
            0
        }

        // 2. Uplynutý čas (intervaly 80s) od momentu štartu nepriateľa
        val timeActive = (survivalTimeSeconds - config.startTimeSeconds).coerceAtLeast(0f)
        val intervals80s = floor(timeActive / 80.0f).toInt()

        // Sčítame celkový bonus z Base HP: (100% za scale step úrovní) + (50% za každých 80s)
        val totalBonusMultiplier = 1.0f + (1.0f * levelScalingSteps) + (0.50f * intervals80s)

        // Výsledné škálované HP (zaokrúhlené vždy nadol = floor)
        return floor(config.baseHp * totalBonusMultiplier).toInt().coerceAtLeast(1)
    }

    /**
     * Vytvorí inštanciu nepriateľa so škálovanými HP mimo viditeľnú plochu.
     */
    private fun spawnEnemyInstance(
        config: EnemyTypeConfig,
        scaledHp: Int,
        playerX: Float,
        playerY: Float,
        screenWidth: Int,
        screenHeight: Int
    ) {
        val enemy: Enemy = when (config.typeId) {
            WildWolf.Config.typeId -> WildWolf(hp = scaledHp, maxHp = scaledHp) { deadX, deadY ->
                onEnemyDied?.invoke(deadX, deadY)
            }
            else -> WalkingTree(hp = scaledHp, maxHp = scaledHp) { deadX, deadY ->
                onEnemyDied?.invoke(deadX, deadY)
            }
        }
        enemy.speed = config.speed
        enemy.damagePerSecond = config.damagePerSecond
        enemy.critChance = config.critChance
        enemy.radius = config.radius
        placeOutsideScreen(enemy, playerX, playerY, screenWidth, screenHeight)
        enemies.add(enemy)
    }

    /**
     * Odtláča nepriateľov od seba pri prekrývaní kolíznych okruhov.
     */
    private fun separateEnemies() {
        val count = enemies.size
        for (i in 0 until count) {
            val a = enemies[i]
            if (!a.isAlive) continue

            for (j in i + 1 until count) {
                val b = enemies[j]
                if (!b.isAlive) continue

                val dx = b.x - a.x
                val dy = b.y - a.y
                val distSq = dx * dx + dy * dy
                val minDist = a.radius + b.radius

                if (distSq < minDist * minDist) {
                    val dist = sqrt(distSq)
                    if (dist > 0f) {
                        val overlap = (minDist - dist) * 0.5f
                        val nx = dx / dist
                        val ny = dy / dist

                        a.x -= nx * overlap
                        a.y -= ny * overlap
                        b.x += nx * overlap
                        b.y += ny * overlap
                    } else {
                        a.x -= 2f
                        b.x += 2f
                    }
                }
            }
        }
    }

    /**
     * Umiestni nepriateľa tesne za jeden z 4 okrajov viditeľnej plochy.
     */
    private fun placeOutsideScreen(
        enemy: Enemy,
        playerX: Float,
        playerY: Float,
        screenWidth: Int,
        screenHeight: Int
    ) {
        val margin = 100f
        val left = playerX - screenWidth / 2f
        val right = playerX + screenWidth / 2f
        val top = playerY - screenHeight / 2f
        val bottom = playerY + screenHeight / 2f
        val side = Random.nextInt(4)

        when (side) {
            0 -> {
                enemy.x = left + Random.nextFloat() * screenWidth
                enemy.y = top - margin
            }
            1 -> {
                enemy.x = left + Random.nextFloat() * screenWidth
                enemy.y = bottom + margin
            }
            2 -> {
                enemy.x = left - margin
                enemy.y = top + Random.nextFloat() * screenHeight
            }
            else -> {
                enemy.x = right + margin
                enemy.y = top + Random.nextFloat() * screenHeight
            }
        }
    }

    /**
     * Vyčistí zoznam nepriateľov a resetuje časovače a uroveň odomknutia pri reštarte hry.
     */
    fun reset() {
        enemies.clear()
        for (state in enemyTypeStates) {
            state.spawnTimer = 0f
            state.unlockPlayerLevel = null
            state.totalSpawnedCount = 0
            state.isDespawnedPermanently = false
        }
    }
}
