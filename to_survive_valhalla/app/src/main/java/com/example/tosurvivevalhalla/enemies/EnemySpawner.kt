package com.example.tosurvivevalhalla.enemies

import com.example.tosurvivevalhalla.enemies.alphawildwolfboss.AlphaWildWolfBoss
import com.example.tosurvivevalhalla.enemies.aurochs.TundraAurochs
import com.example.tosurvivevalhalla.enemies.jotunnaurochsboss.JotunnAurochsBoss
import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.enemies.walkingtreeboss.WalkingTreeBoss
import com.example.tosurvivevalhalla.enemies.wildwolf.WildWolf
import com.example.tosurvivevalhalla.levels.GameLevel
import com.example.tosurvivevalhalla.levels.LevelEnemyModifiers
import com.example.tosurvivevalhalla.levels.LevelSpawnRule
import com.example.tosurvivevalhalla.levels.defaultsurvival.DefaultSurvivalLevel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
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

    // Nábehová fáza a množstvá
    val warmupDurationSeconds: Float = 0f, // Ako dlho trvá "nábehová" fáza od startTimeSeconds
    val warmupSpawnQuantity: Int = 1,      // Počet kusov vo vlne počas nábehovej fázy
    val targetSpawnQuantity: Int = 1,      // Počet kusov vo vlne PO nábehovej fáze

    // Podmienky ukončenia spawnu (nullable)
    val endTimeSeconds: Float? = null,     // Čas hry, kedy sa spawn tohto nepriateľa nadobro vypne
    val endPlayerLevel: Int? = null,       // Úroveň hráča, pri ktorej sa spawn tohto nepriateľa nadobro vypne
    val maxTotalSpawns: Int? = null,       // Maximálny celkový počet spawnutých kusov za celú hru
    val maxActiveCount: Int? = null,       // Maximálny okamžitý počet živých kusov na mape naraz (napr. 35)

    // Podmienky odomknutia počtom zabitých nepriateľov (napr. Boss po zabití 100 ks WalkingTree)
    val requiredKillsTypeId: String? = null,
    val requiredKillsCount: Int? = null,

    // Odvodené škálovanie HP ako násobok aktuálnych škálovaných HP iného typu (napr. 15× WalkingTree)
    val hpScaleSourceTypeId: String? = null,
    val hpScaleMultiplier: Int = 1,

    // Príznak bossa
    val isBoss: Boolean = false,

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
    var totalSpawnedCount: Int = 0,               // Koľko kusov tohto typu sa už celkovo spawnlo
    var isDespawnedPermanently: Boolean = false,  // Flag, či bol spawn už natrvalo vypnutý (kvôli limitom)
    val enabledByDefault: Boolean = true,         // Či je pravidlo v leveli aktívne bez ručného zapnutia
    val bypassKillRequirement: Boolean = false    // Či pravidlo v tomto leveli preskakuje podmienku počtu zabití
)

/**
 * Generátor a správca nepriateľov (Enemy Spawner).
 * Pravidlá spawnovania, bossov a modifikátory štatistík načítava z aktívneho [GameLevel].
 */
class EnemySpawner(
    initialLevel: GameLevel = DefaultSurvivalLevel
) {

    // Zoznam všetkých aktívnych nepriateľov prítomných v hernom svete
    val enemies: MutableList<Enemy> = mutableListOf()

    // Akcia spustená pri smrti nepriateľa (zabezpečí vznik XP guličky na mieste smrti v GameState)
    var onEnemyDied: ((Float, Float) -> Unit)? = null

    // Rozšírená akcia spustená pri smrti nepriateľa s prístupom k celej inštancii (napr. isBoss, typeId)
    var onEnemyKilled: ((Enemy) -> Unit)? = null

    // Aktuálne načítaný level a jeho prednastavené modifikátory nepriateľov
    var currentLevel: GameLevel = initialLevel
        private set

    var enemyModifiers: LevelEnemyModifiers = initialLevel.enemyModifiers
        private set

    // Manuálny filter spawnovania (využíva napr. TestingLevel + TEST SETTINGS)
    var useCustomSpawnFilter: Boolean = initialLevel.useManualSpawnFilter
    val testEnabledEnemyTypeIds: MutableSet<String> = mutableSetOf()

    // Počítadlo zabitých nepriateľov podľa typu (využíva sa napr. na odomknutie Bossov alebo cieľ levelu)
    private val killedCountsByType: MutableMap<String, Int> = mutableMapOf()

    // Sledovanie runtime stavov pre jednotlivé typy nepriateľov definované v aktuálnom leveli
    private val enemyTypeStates = mutableListOf<EnemyTypeState>()

    init {
        loadLevel(initialLevel)
    }

    /**
     * Načíta kompletnú spawnovaciu konfiguráciu a modifikátory zo zadaného [GameLevel].
     */
    fun loadLevel(level: GameLevel) {
        currentLevel = level
        enemyModifiers = level.enemyModifiers
        useCustomSpawnFilter = level.useManualSpawnFilter

        enemies.clear()
        killedCountsByType.clear()
        enemyTypeStates.clear()
        testEnabledEnemyTypeIds.clear()

        for (rule in level.spawnRules) {
            registerSpawnRule(rule)
            if (level.useManualSpawnFilter && rule.enabledByDefault) {
                testEnabledEnemyTypeIds.add(rule.enemyConfig.typeId)
            }
        }
    }

    /**
     * Overí, či je daný typ nepriateľa aktívny pre spawnovanie v Test Settings.
     */
    fun isTestEnemyEnabled(typeId: String): Boolean = testEnabledEnemyTypeIds.contains(typeId)

    /**
     * Prepne spawnovanie zadaného typu nepriateľa v Test Settings (zapne / vypne).
     * Pri opätovnom zapnutí bossa vynuluje jeho spawn limit, aby sa dal znova otestovať.
     */
    fun toggleTestEnemySpawn(typeId: String): Boolean {
        return if (testEnabledEnemyTypeIds.contains(typeId)) {
            testEnabledEnemyTypeIds.remove(typeId)
            false
        } else {
            testEnabledEnemyTypeIds.add(typeId)
            enemyTypeStates.firstOrNull { it.config.typeId == typeId }?.let { state ->
                state.totalSpawnedCount = 0
                state.isDespawnedPermanently = false
                state.spawnTimer = 0f
            }
            true
        }
    }

    /**
     * Po potvrdení TEST SETTINGS umožní znova spawnúť každého zapnutého bossa,
     * ktorý už v hre zomrel (na mape nie je žiadna jeho živá inštancia).
     * Ak boss na bojisku stále žije, nespawne sa duplicitne.
     */
    fun refreshEnabledTestBossSpawns() {
        if (!useCustomSpawnFilter) return
        for (state in enemyTypeStates) {
            val config = state.config
            if (!config.isBoss) continue
            if (!testEnabledEnemyTypeIds.contains(config.typeId)) continue

            val hasLivingBoss = enemies.any { it.isAlive && it.typeId == config.typeId }
            if (!hasLivingBoss) {
                state.totalSpawnedCount = 0
                state.isDespawnedPermanently = false
                state.spawnTimer = 0f
            }
        }
    }

    /**
     * Vráti celkový počet zabitých nepriateľov daného typu v aktuálnej hre.
     */
    fun getKilledCount(typeId: String): Int = killedCountsByType[typeId] ?: 0

    private fun recordKill(typeId: String) {
        killedCountsByType[typeId] = (killedCountsByType[typeId] ?: 0) + 1
    }

    /**
     * Zaregistruje pravidlo spawnovania z definície levelu.
     */
    fun registerSpawnRule(rule: LevelSpawnRule) {
        enemyTypeStates.add(
            EnemyTypeState(
                config = rule.enemyConfig,
                enabledByDefault = rule.enabledByDefault,
                bypassKillRequirement = rule.bypassKillRequirement
            )
        )
    }

    /**
     * Zaregistruje nový typ nepriateľa priamo cez jeho [EnemyTypeConfig].
     */
    fun registerEnemyType(config: EnemyTypeConfig) {
        registerSpawnRule(LevelSpawnRule(enemyConfig = config))
    }

    /**
     * Hlavný cyklus pre nepriateľov. Vytvára nových nepriateľov podľa pravidiel aktívneho levelu,
     * škáluje ich životy (HP), aplikuje modifikátory levelu, posúva ich k hráčovi a relokuje vzdialených.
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

        // 0. Započítame prípadných mŕtvych nepriateľov, ktorí ešte neboli evidovaní (napr. ručne pridaných v testoch)
        for (enemy in enemies) {
            if (!enemy.isAlive && !enemy.killCountedBySpawner) {
                enemy.killCountedBySpawner = true
                recordKill(enemy.typeId)
            }
        }

        // 1. Spawnovanie nových nepriateľov podľa pravidiel aktuálneho levelu
        for (state in enemyTypeStates) {
            if (state.isDespawnedPermanently) continue

            val config = state.config

            if (useCustomSpawnFilter) {
                // V TestingLevel sa spawnuje len to, čo si používateľ zaklikol v TEST SETTINGS
                if (!testEnabledEnemyTypeIds.contains(config.typeId)) continue
            } else if (!state.enabledByDefault) {
                continue
            }

            // Kontrola podmienok pre DEFINITÍVNE ukončenie spawnu
            if ((config.endTimeSeconds != null && survivalTimeSeconds >= config.endTimeSeconds) ||
                (config.endPlayerLevel != null && playerLevel >= config.endPlayerLevel) ||
                (config.maxTotalSpawns != null && state.totalSpawnedCount >= config.maxTotalSpawns)
            ) {
                state.isDespawnedPermanently = true
                continue
            }

            // Kontrola podmienky počtu zabití konkrétneho typu nepriateľa (napr. Boss po 100 zabitiach)
            val bypassKillRequirement = useCustomSpawnFilter || state.bypassKillRequirement
            if (!bypassKillRequirement && config.requiredKillsTypeId != null && config.requiredKillsCount != null) {
                if (getKilledCount(config.requiredKillsTypeId) < config.requiredKillsCount) {
                    continue
                }
            }

            // Skontrolujeme, či už nastal čas štartu pre tento typ nepriateľa
            if (survivalTimeSeconds >= config.startTimeSeconds) {
                // Zaznamenáme úroveň hráča v momente odomknutia tohto typu nepriateľa
                if (state.unlockPlayerLevel == null) {
                    state.unlockPlayerLevel = playerLevel
                }

                val effectiveSpawnInterval = (config.spawnIntervalSeconds * enemyModifiers.spawnIntervalMultiplier)
                    .coerceAtLeast(0.05f)

                state.spawnTimer += deltaTime
                if (state.spawnTimer >= effectiveSpawnInterval) {
                    state.spawnTimer = 0f

                    val currentActiveCount = enemies.count {
                        it.isAlive && it.typeId == config.typeId && it.countsTowardSpawnLimit
                    }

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

                    // Výpočet škálovaného HP s ohľadom na modifikátory aktívneho levelu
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
     * Vypočíta škálované HP pre nepriateľa podľa času štartu, úrovne hráča a modifikátorov aktívneho levelu.
     * Predvolené aditívne škálovanie (pri `LevelEnemyModifiers()`):
     * - +100% z Base HP za prvých 5 získaných úrovní a potom za každé ďalšie 3 úrovne od momentu štartu.
     * - +50% z Base HP za každých odohraných 80 sekúnd od momentu štartu.
     * Výsledok sa násobí level modifikátorom (`hpMultiplier` / `bossHpMultiplier`) a zaokrúhľuje nadol.
     */
    fun calculateScaledHp(
        config: EnemyTypeConfig,
        state: EnemyTypeState,
        survivalTimeSeconds: Float,
        playerLevel: Int
    ): Int {
        // Ak sa HP odvodzuje ako násobok aktuálneho škálovaného HP iného typu (napr. Boss = 15× WalkingTree)
        if (config.hpScaleSourceTypeId != null) {
            val sourceState = enemyTypeStates.firstOrNull { it.config.typeId == config.hpScaleSourceTypeId }
            if (sourceState != null) {
                val sourceCurrentHp = calculateScaledHp(
                    sourceState.config,
                    sourceState,
                    survivalTimeSeconds,
                    playerLevel
                )
                val bossMult = if (config.isBoss) enemyModifiers.bossHpMultiplier else 1.0f
                return floor(sourceCurrentHp * config.hpScaleMultiplier * bossMult).toInt().coerceAtLeast(1)
            }
        }

        val unlockLevel = state.unlockPlayerLevel ?: playerLevel

        // 1. Získané úrovne hráča od momentu štartu nepriateľa
        val levelsGained = (playerLevel - unlockLevel).coerceAtLeast(0)
        val firstStep = enemyModifiers.scalingLevelFirstStep.coerceAtLeast(1)
        val subsequentStep = enemyModifiers.scalingLevelSubsequentStep.coerceAtLeast(1)

        val levelScalingSteps = if (levelsGained >= firstStep) {
            1 + ((levelsGained - firstStep) / subsequentStep)
        } else {
            0
        }

        // 2. Uplynutý čas od momentu štartu nepriateľa
        val timeActive = (survivalTimeSeconds - config.startTimeSeconds).coerceAtLeast(0f)
        val intervals = if (enemyModifiers.scalingIntervalSeconds > 0f) {
            floor(timeActive / enemyModifiers.scalingIntervalSeconds).toInt()
        } else {
            0
        }

        // Sčítame celkový bonus z Base HP + modifikátor levelu
        val totalBonusMultiplier = 1.0f +
            (enemyModifiers.scalingLevelBonusPerStep * levelScalingSteps) +
            (enemyModifiers.scalingTimeBonusPerInterval * intervals)

        val levelHpMult = enemyModifiers.hpMultiplier * if (config.isBoss) enemyModifiers.bossHpMultiplier else 1.0f

        return floor(config.baseHp * totalBonusMultiplier * levelHpMult).toInt().coerceAtLeast(1)
    }

    /**
     * Vytvorí inštanciu nepriateľa so škálovanými HP a aplikovanými modifikátormi levelu mimo viditeľnú plochu.
     */
    private fun spawnEnemyInstance(
        config: EnemyTypeConfig,
        scaledHp: Int,
        playerX: Float,
        playerY: Float,
        screenWidth: Int,
        screenHeight: Int
    ) {
        lateinit var enemy: Enemy
        val handleDeath: (Float, Float) -> Unit = { deadX, deadY ->
            if (!enemy.killCountedBySpawner) {
                enemy.killCountedBySpawner = true
                recordKill(enemy.typeId)
            }
            onEnemyDied?.invoke(deadX, deadY)
            onEnemyKilled?.invoke(enemy)
        }
        enemy = when (config.typeId) {
            WildWolf.Config.typeId -> WildWolf(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            TundraAurochs.Config.typeId -> TundraAurochs(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            AlphaWildWolfBoss.Config.typeId -> AlphaWildWolfBoss(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            JotunnAurochsBoss.Config.typeId -> JotunnAurochsBoss(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            WalkingTreeBoss.Config.typeId -> WalkingTreeBoss(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            else -> WalkingTree(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
        }
        enemy.speed = config.speed * enemyModifiers.speedMultiplier
        enemy.damagePerSecond = config.damagePerSecond * enemyModifiers.damageMultiplier
        enemy.critChance = (config.critChance + enemyModifiers.critChanceBonus).coerceIn(0f, 1f)
        enemy.radius = config.radius
        enemy.isBoss = config.isBoss
        enemy.name = config.name
        placeOutsideScreen(enemy, playerX, playerY, screenWidth, screenHeight)
        enemies.add(enemy)
    }

    /**
     * Vypočíta aktuálne škálované HP pre nepriateľa daného typu (`typeId`) v aktuálnom čase a na danej úrovni hráča.
     */
    fun getCurrentScaledHp(typeId: String, survivalTimeSeconds: Float, playerLevel: Int): Int {
        val state = enemyTypeStates.firstOrNull { it.config.typeId == typeId } ?: return 1
        return calculateScaledHp(state.config, state, survivalTimeSeconds, playerLevel)
    }

    /**
     * Spawne extra vlkov ([WildWolf]) v kruhu okolo zadanej pozície (napr. 3. útok bossa [AlphaWildWolfBoss]).
     * - Majú zhodný model aj aktuálne škálované atribúty (HP, rýchlosť, poškodenie, crit, polomer) ako bežný [WildWolf].
     * - Nepočítajú sa do limitu `maxActiveCount` ani `totalSpawnedCount` (`countsTowardSpawnLimit = false`).
     */
    fun spawnExtraWolvesAround(
        centerX: Float,
        centerY: Float,
        count: Int,
        spawnRadius: Float,
        survivalTimeSeconds: Float,
        playerLevel: Int,
        facingRight: Boolean = true
    ): List<WildWolf> {
        if (count <= 0) return emptyList()
        val existingConfig = enemyTypeStates.firstOrNull { it.config.typeId == WildWolf.Config.typeId }?.config
        val config = existingConfig ?: WildWolf.Config
        val scaledHp = if (existingConfig != null) {
            getCurrentScaledHp(config.typeId, survivalTimeSeconds, playerLevel)
        } else {
            calculateScaledHp(config, EnemyTypeState(config), survivalTimeSeconds, playerLevel)
        }
        val spawned = ArrayList<WildWolf>(count)
        val angleStep = (2.0 * PI) / count
        val startAngle = Random.nextDouble() * 2.0 * PI

        for (i in 0 until count) {
            val angle = startAngle + i * angleStep
            val wx = centerX + (cos(angle) * spawnRadius).toFloat()
            val wy = centerY + (sin(angle) * spawnRadius).toFloat()

            lateinit var wolf: WildWolf
            val handleDeath: (Float, Float) -> Unit = { deadX, deadY ->
                if (!wolf.killCountedBySpawner) {
                    wolf.killCountedBySpawner = true
                    recordKill(wolf.typeId)
                }
                onEnemyDied?.invoke(deadX, deadY)
                onEnemyKilled?.invoke(wolf)
            }
            wolf = WildWolf(
                x = wx,
                y = wy,
                hp = scaledHp,
                maxHp = scaledHp,
                onDied = handleDeath
            )
            wolf.speed = config.speed * enemyModifiers.speedMultiplier
            wolf.damagePerSecond = config.damagePerSecond * enemyModifiers.damageMultiplier
            wolf.critChance = (config.critChance + enemyModifiers.critChanceBonus).coerceIn(0f, 1f)
            wolf.radius = config.radius
            wolf.isBoss = false
            wolf.name = config.name
            wolf.isFacingRight = facingRight
            wolf.countsTowardSpawnLimit = false

            enemies.add(wolf)
            spawned.add(wolf)
        }
        return spawned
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
                        val totalOverlap = minDist - dist
                        val weightA = when {
                            a.isBoss && !b.isBoss -> 0.15f
                            !a.isBoss && b.isBoss -> 0.85f
                            else -> 0.5f
                        }
                        val weightB = 1f - weightA
                        val nx = dx / dist
                        val ny = dy / dist

                        a.x -= nx * totalOverlap * weightA
                        a.y -= ny * totalOverlap * weightA
                        b.x += nx * totalOverlap * weightB
                        b.y += ny * totalOverlap * weightB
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
        val margin = maxOf(100f, enemy.radius + 40f)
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
     * Vyčistí zoznam nepriateľov a resetuje časovače, počítadlá zabití a úroveň odomknutia pri reštarte hry.
     */
    fun reset() {
        enemies.clear()
        killedCountsByType.clear()
        for (state in enemyTypeStates) {
            state.spawnTimer = 0f
            state.unlockPlayerLevel = null
            state.totalSpawnedCount = 0
            state.isDespawnedPermanently = false
        }
    }
}
