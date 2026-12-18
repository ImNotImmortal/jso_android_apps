package com.example.tosurvivevalhalla.nonplayercharacters.enemies

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.alphawildwolfboss.AlphaWildWolfBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.aurochs.TundraAurochs
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.DraugrBonebow
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrraider.DraugrRaider
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadhuntsmanboss.DreadHuntsmanBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadjarlboss.DreadJarlBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.jotunnaurochsboss.JotunnAurochsBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.RunarokBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.RunestoneMine
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.SeismicRingWave
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runestoneconstruct.RunestoneConstruct
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.WalkingTreeBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf.WildWolf
import com.example.tosurvivevalhalla.levels.GameLevel
import com.example.tosurvivevalhalla.levels.LevelEnemyModifiers
import com.example.tosurvivevalhalla.levels.LevelObjective
import com.example.tosurvivevalhalla.levels.LevelSpawnRule
import com.example.tosurvivevalhalla.levels.defaultsurvival.DefaultSurvivalLevel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Konfigurácia vlastností, času štartu, frekvencie a množstva pre konkrétny typ nepriateľa v rámci levelu.
 */
data class EnemyTypeConfig(
    val baseConfig: EnemyBaseConfig,

    // Čas a parametre štartu
    val startTimeSeconds: Float = 0f,
    val spawnIntervalSeconds: Float = 1.0f,

    // Nábehová fáza a množstvá
    val warmupDurationSeconds: Float = 0f,
    val warmupSpawnQuantity: Int = 1,
    val targetSpawnQuantity: Int = 1,

    // Podmienky ukončenia spawnu (nullable)
    val endTimeSeconds: Float? = null,
    val endPlayerLevel: Int? = null,
    val maxTotalSpawns: Int? = null,
    val maxActiveCount: Int? = null,

    // Podmienky odomknutia počtom zabitých nepriateľov
    val requiredKillsTypeId: String? = null,
    val requiredKillsCount: Int? = null,

    // Modifikátory obtiažnosti nepriateľa pre konkrétny level
    val hpMultiplier: Float = 1.0f,
    val speedMultiplier: Float = 1.0f,
    val damageMultiplier: Float = 1.0f
) {
    // Delegované vlastnosti k baseConfig pre priamu dostupnosť
    val typeId: String get() = baseConfig.typeId
    val name: String get() = baseConfig.name
    val isBoss: Boolean get() = baseConfig.isBoss
    val baseHp: Int get() = (baseConfig.baseHp * hpMultiplier).toInt().coerceAtLeast(1)
    val speed: Float get() = baseConfig.baseSpeed * speedMultiplier
    val damagePerSecond: Float get() = baseConfig.baseDamagePerSecond * damageMultiplier
    val critChance: Float get() = baseConfig.baseCritChance
    val radius: Float get() = baseConfig.baseRadius
    val hpScaleSourceTypeId: String? get() = baseConfig.hpScaleSourceTypeId
    val hpScaleMultiplier: Int get() = baseConfig.hpScaleMultiplier
}

/**
 * Runtime stav pre sledovanie časovačov, limitov, fázových podmienok a úrovne odomknutia.
 */
class EnemyTypeState(
    val config: EnemyTypeConfig,
    var spawnTimer: Float = 0f,
    var unlockPlayerLevel: Int? = null,
    var totalSpawnedCount: Int = 0,               // Koľko kusov tohto typu sa už celkovo spawnlo
    var isDespawnedPermanently: Boolean = false,  // Flag, či bol spawn už natrvalo vypnutý (kvôli limitom / fáze)
    val enabledByDefault: Boolean = true,         // Či je pravidlo v leveli aktívne bez ručného zapnutia
    val bypassKillRequirement: Boolean = false,   // Či pravidlo v tomto leveli preskakuje podmienku počtu zabití
    val startAfterDefeatedTypeId: String? = null, // Spustí sa až po porazení tohto typu
    val stopAfterDefeatedTypeId: String? = null,  // Zastaví sa po porazení tohto typu
    val orStartAtTimeSeconds: Float? = null,      // Hybridný spúšťač: čas ALEBO zabitia
    val delayAfterDefeatedSeconds: Float = 0f     // Minimálny odstup od porazenia `startAfterDefeatedTypeId`
)

/**
 * Generátor a správca nepriateľov (Enemy Spawner).
 * Pravidlá spawnovania, bossov, fázových prechodov a modifikátory štatistík načítava z aktívneho [GameLevel].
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

    // Počítadlo zabitých nepriateľov podľa typu (využíva sa na odomknutie Bossov, prechody fáz aj cieľ levelu)
    private val killedCountsByType: MutableMap<String, Int> = mutableMapOf()

    // Čas posledného zabitia daného typu nepriateľa a poslednej smrti ľubovoľného bossa (pre 5 s ochranu bossov)
    private val lastDefeatedTimeByType: MutableMap<String, Float> = mutableMapOf()
    private var lastBossDeathTimeSeconds: Float? = null
    private var lastKnownSurvivalTimeSeconds: Float = 0f

    // Zdieľané počiatočné odomknutie per typeId, aby viac-fázoví nepriatelia v leveli plynule škálovali HP
    private val unlockPlayerLevelByType: MutableMap<String, Int> = mutableMapOf()
    private val firstStartTimeByType: MutableMap<String, Float> = mutableMapOf()

    // Sledovanie runtime stavov pre jednotlivé pravidlá definované v aktuálnom leveli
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
        lastDefeatedTimeByType.clear()
        lastBossDeathTimeSeconds = null
        lastKnownSurvivalTimeSeconds = 0f
        unlockPlayerLevelByType.clear()
        firstStartTimeByType.clear()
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
            enemyTypeStates.filter { it.config.typeId == typeId }.forEach { state ->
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

    private fun recordKill(typeId: String, isBoss: Boolean) {
        killedCountsByType[typeId] = (killedCountsByType[typeId] ?: 0) + 1
        lastDefeatedTimeByType[typeId] = lastKnownSurvivalTimeSeconds
        if (isBoss) {
            lastBossDeathTimeSeconds = lastKnownSurvivalTimeSeconds
        }
    }

    /**
     * Zaregistruje pravidlo spawnovania z definície levelu.
     */
    fun registerSpawnRule(rule: LevelSpawnRule) {
        enemyTypeStates.add(
            EnemyTypeState(
                config = rule.enemyConfig,
                enabledByDefault = rule.enabledByDefault,
                bypassKillRequirement = rule.bypassKillRequirement,
                startAfterDefeatedTypeId = rule.startAfterDefeatedTypeId,
                stopAfterDefeatedTypeId = rule.stopAfterDefeatedTypeId,
                orStartAtTimeSeconds = rule.orStartAtTimeSeconds,
                delayAfterDefeatedSeconds = rule.delayAfterDefeatedSeconds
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
     * riadi prechody fáz a ochranu proti dvom bossom naraz, škáluje HP a relokuje vzdialených nepriateľov.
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

        lastKnownSurvivalTimeSeconds = survivalTimeSeconds

        // 0. Započítame prípadných mŕtvych nepriateľov, ktorí ešte neboli evidovaní (napr. ručne pridaných v testoch)
        for (enemy in enemies) {
            if (!enemy.isAlive && !enemy.killCountedBySpawner) {
                enemy.killCountedBySpawner = true
                recordKill(enemy.typeId, enemy.isBoss)
            }
        }

        // Zistíme, či cieľ levelu už zastavil spawnovanie (napr. Level 1 od 13:00 -> Clean-up fáza)
        val isSpawningStoppedByObjective = (currentLevel.objective as? LevelObjective.SurviveAndClear)
            ?.let { survivalTimeSeconds >= it.spawnStopTimeSeconds } == true

        // 1. Spawnovanie nových nepriateľov podľa pravidiel aktuálneho levelu
        if (!isSpawningStoppedByObjective) {
            for (state in enemyTypeStates) {
                if (state.isDespawnedPermanently) continue

                val config = state.config

                if (useCustomSpawnFilter) {
                    // V TestingLevel sa spawnuje len to, čo si používateľ zaklikol v TEST SETTINGS
                    if (!testEnabledEnemyTypeIds.contains(config.typeId)) continue
                } else if (!state.enabledByDefault) {
                    continue
                }

                // Zastavenie fázy po smrti určeného bossa / nepriateľa
                val stopAfterType = state.stopAfterDefeatedTypeId
                if (stopAfterType != null && getKilledCount(stopAfterType) > 0) {
                    state.isDespawnedPermanently = true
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

                // Čakanie na porazenie predchádzajúceho bossa / nepriateľa + prípadný časový odstup (napr. 5 s)
                val startAfterType = state.startAfterDefeatedTypeId
                if (startAfterType != null) {
                    if (getKilledCount(startAfterType) <= 0) continue
                    val defeatedAt = lastDefeatedTimeByType[startAfterType]
                    if (state.delayAfterDefeatedSeconds > 0f &&
                        defeatedAt != null &&
                        (survivalTimeSeconds - defeatedAt) < state.delayAfterDefeatedSeconds - 0.0001f
                    ) {
                        continue
                    }
                }

                // Ochrana proti dvom bossom naraz + odstup po smrti predchádzajúceho bossa (5 s)
                if (config.isBoss && !currentLevel.allowMultipleBossesSimultaneously) {
                    if (enemies.any { it.isAlive && it.isBoss }) {
                        continue
                    }
                    val lastBossDeath = lastBossDeathTimeSeconds
                    if (lastBossDeath != null &&
                        (survivalTimeSeconds - lastBossDeath) < currentLevel.bossCooldownAfterDeathSeconds - 0.0001f
                    ) {
                        continue
                    }
                }

                // Kontrola podmienky počtu zabití (prípadne hybridne: počet zabití ALEBO čas orStartAtTimeSeconds)
                val bypassKillRequirement = useCustomSpawnFilter || state.bypassKillRequirement
                if (!bypassKillRequirement && config.requiredKillsTypeId != null && config.requiredKillsCount != null) {
                    val killsMet = getKilledCount(config.requiredKillsTypeId) >= config.requiredKillsCount
                    val timeFallbackMet = state.orStartAtTimeSeconds != null &&
                        survivalTimeSeconds >= state.orStartAtTimeSeconds
                    if (!killsMet && !timeFallbackMet) {
                        continue
                    }
                }

                // Skontrolujeme, či už nastal čas štartu pre toto pravidlo
                if (survivalTimeSeconds >= config.startTimeSeconds) {
                    // Zaznamenáme úroveň hráča a prvý čas odomknutia pre daný typeId
                    if (state.unlockPlayerLevel == null) {
                        state.unlockPlayerLevel = unlockPlayerLevelByType.getOrPut(config.typeId) { playerLevel }
                    }
                    firstStartTimeByType.putIfAbsent(config.typeId, survivalTimeSeconds)

                    val effectiveSpawnInterval = if (config.spawnIntervalSeconds <= 0f) {
                        0f
                    } else {
                        (config.spawnIntervalSeconds * enemyModifiers.spawnIntervalMultiplier).coerceAtLeast(0.05f)
                    }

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
     * Vypočíta škálované HP pre nepriateľa podľa prvého času štartu, úrovne hráča a modifikátorov aktívneho levelu.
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

        val unlockLevel = unlockPlayerLevelByType[config.typeId] ?: state.unlockPlayerLevel ?: playerLevel
        val referenceStartTime = firstStartTimeByType[config.typeId] ?: config.startTimeSeconds

        // 1. Získané úrovne hráča od momentu prvého štartu nepriateľa
        val levelsGained = (playerLevel - unlockLevel).coerceAtLeast(0)
        val firstStep = enemyModifiers.scalingLevelFirstStep.coerceAtLeast(1)
        val subsequentStep = enemyModifiers.scalingLevelSubsequentStep.coerceAtLeast(1)

        val levelScalingSteps = if (levelsGained >= firstStep) {
            1 + ((levelsGained - firstStep) / subsequentStep)
        } else {
            0
        }

        // 2. Uplynutý čas od momentu prvého štartu nepriateľa
        val timeActive = (survivalTimeSeconds - referenceStartTime).coerceAtLeast(0f)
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
                recordKill(enemy.typeId, enemy.isBoss)
            }
            onEnemyDied?.invoke(deadX, deadY)
            onEnemyKilled?.invoke(enemy)
        }
        enemy = when (config.typeId) {
            WildWolf.BASE_CONFIG.typeId -> WildWolf(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            TundraAurochs.BASE_CONFIG.typeId -> TundraAurochs(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            DraugrRaider.BASE_CONFIG.typeId -> DraugrRaider(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            DraugrBonebow.BASE_CONFIG.typeId -> DraugrBonebow(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            RunestoneConstruct.BASE_CONFIG.typeId -> RunestoneConstruct(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            AlphaWildWolfBoss.BASE_CONFIG.typeId -> AlphaWildWolfBoss(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            JotunnAurochsBoss.BASE_CONFIG.typeId -> JotunnAurochsBoss(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            DreadJarlBoss.BASE_CONFIG.typeId -> DreadJarlBoss(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            DreadHuntsmanBoss.BASE_CONFIG.typeId -> DreadHuntsmanBoss(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            RunarokBoss.BASE_CONFIG.typeId -> RunarokBoss(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            WalkingTreeBoss.BASE_CONFIG.typeId -> WalkingTreeBoss(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
            else -> WalkingTree(hp = scaledHp, maxHp = scaledHp, onDied = handleDeath)
        }
        enemy.speed = config.speed * enemyModifiers.speedMultiplier
        enemy.damagePerSecond = config.damagePerSecond * enemyModifiers.damageMultiplier
        if (enemy is DraugrBonebow) {
            enemy.arrowDamage = DraugrBonebow.CURSED_ARROW_DAMAGE * config.damageMultiplier * enemyModifiers.damageMultiplier
        }
        if (enemy is DreadHuntsmanBoss) {
            val spellDmgMult = config.damageMultiplier * enemyModifiers.damageMultiplier
            enemy.cursedArrowDamage = DreadHuntsmanBoss.CURSED_ARROW_DAMAGE * spellDmgMult
            enemy.cursedArrowFireDamagePerTick = DreadHuntsmanBoss.CURSED_ARROW_FIRE_DAMAGE_PER_TICK * spellDmgMult
            enemy.fanVolleyArrowDamage = DreadHuntsmanBoss.FAN_VOLLEY_ARROW_DAMAGE * spellDmgMult
            enemy.arrowRainDamage = com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadhuntsmanboss.BoneArrowRainZone.DEFAULT_DAMAGE * spellDmgMult
        }
        if (enemy is RunarokBoss) {
            val spellDmgMult = config.damageMultiplier * enemyModifiers.damageMultiplier
            enemy.rotatingBeamsDamage = RunarokBoss.ROTATING_BEAMS_DAMAGE * spellDmgMult
            enemy.seismicRingDamage = SeismicRingWave.DEFAULT_DAMAGE * spellDmgMult
            enemy.runeMineDamage = RunestoneMine.DEFAULT_DAMAGE * spellDmgMult
        }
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
        val existingConfig = enemyTypeStates.firstOrNull { it.config.typeId == WildWolf.BASE_CONFIG.typeId }?.config
        val config = existingConfig ?: EnemyTypeConfig(baseConfig = WildWolf.BASE_CONFIG)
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
                    recordKill(wolf.typeId, isBoss = false)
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
        lastDefeatedTimeByType.clear()
        lastBossDeathTimeSeconds = null
        lastKnownSurvivalTimeSeconds = 0f
        unlockPlayerLevelByType.clear()
        firstStartTimeByType.clear()
        for (state in enemyTypeStates) {
            state.spawnTimer = 0f
            state.unlockPlayerLevel = null
            state.totalSpawnedCount = 0
            state.isDespawnedPermanently = false
        }
    }
}
