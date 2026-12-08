package com.example.tosurvivevalhalla.levels.level1

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.alphawildwolfboss.AlphaWildWolfBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.aurochs.TundraAurochs
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.jotunnaurochsboss.JotunnAurochsBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.WalkingTreeBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf.WildWolf
import com.example.tosurvivevalhalla.levels.GameLevel
import com.example.tosurvivevalhalla.levels.LevelBiome
import com.example.tosurvivevalhalla.levels.LevelEnemyModifiers
import com.example.tosurvivevalhalla.levels.LevelObjective
import com.example.tosurvivevalhalla.levels.LevelSpawnRule
import com.example.tosurvivevalhalla.upgrades.UpgradeType

/**
 * **Level 1** — Prvý plnohodnotný 6-minútový level s postupným striedaním fáz a 3 bossmi:
 *
 * 1. `0:00` — Začínajú **Walking Tree** (max 50).
 * 2. `1:15` — Pridávajú sa **Wild Wolf** v menšom počte (max 6) popri stromoch (max 40).
 * 3. **Boss 1 (`Skorgmör`):** v `1:50` ALEBO po zabití `150` ks *Walking Tree*.
 *    Po jeho smrti sa **Walking Tree** prestanú spawnovať a **Wild Wolf** bežia naplno (max 15).
 * 4. `3:00` — Pridávajú sa **Tundrový zubor** v menšom počte (max 5) popri vlkoch (max 14).
 * 5. **Boss 2 (`Alfa Wild Wolf`):** v `3:40` ALEBO po zabití `100` ks *Wild Wolf* (najskôr `5 s` po smrti Boss 1).
 *    Po jeho smrti sa **Wild Wolf** prestanú spawnovať a **Tundrový zubor** beží naplno (max 50).
 * 6. **Boss 3 (`Jotunn Aurochs`):** v `4:50` ALEBO po zabití `80` ks *Tundrového zubra* (najskôr `5 s` po smrti Boss 2).
 *    Po jeho smrti prichádza finálna vlna všetkých 3 základných nepriateľov s prispôsobenými limitmi (`20 / 10 / 8`).
 * 7. `6:00` (`360 s`) — Všetko spawnovanie sa zastaví. Po dozabíjaní zvyšných nepriateľov nastáva **Victory**.
 */
object Level1 : GameLevel {
    const val WOLF_OVERLAP_START_SECONDS: Float = 75f        // 1:15
    const val BOSS_1_FALLBACK_TIME_SECONDS: Float = 110f     // 1:50
    const val BOSS_1_REQUIRED_KILLS: Int = 150

    const val AUROCHS_OVERLAP_START_SECONDS: Float = 180f     // 3:00
    const val BOSS_2_FALLBACK_TIME_SECONDS: Float = 220f     // 3:40
    const val BOSS_2_REQUIRED_KILLS: Int = 100

    const val BOSS_3_FALLBACK_TIME_SECONDS: Float = 290f     // 4:50
    const val BOSS_3_REQUIRED_KILLS: Int = 80

    const val SPAWN_STOP_TIME_SECONDS: Float = 360f          // 6:00
    const val BOSS_DEATH_COOLDOWN_SECONDS: Float = 5.0f

    const val FINAL_MAX_WALKING_TREES: Int = 20
    const val FINAL_MAX_WILD_WOLVES: Int = 10
    const val FINAL_MAX_TUNDRA_AUROCHS: Int = 8

    override val id: String = "level_1"
    override val name: String = "Level 1"
    override val description: String =
        "6-minútová výprava: lesné stromy, vlčia svorka, tundrové zubre, 3 bossovia a záverečné vyčistenie."

    override val biome: LevelBiome = LevelBiome.SCANDINAVIAN_MEADOW_FOREST
    override val objective: LevelObjective = LevelObjective.SurviveAndClear(SPAWN_STOP_TIME_SECONDS)
    override val enemyModifiers: LevelEnemyModifiers = LevelEnemyModifiers()
    override val startingWeapons: List<UpgradeType> = listOf(UpgradeType.BOW_UPGRADE)

    override val supportsTestSettings: Boolean = false
    override val useManualSpawnFilter: Boolean = false
    override val allowMultipleBossesSimultaneously: Boolean = false
    override val bossCooldownAfterDeathSeconds: Float = BOSS_DEATH_COOLDOWN_SECONDS

    override val spawnRules: List<LevelSpawnRule> = listOf(
        // --- FÁZA 1 (0:00 – 1:15): Lesný nábeh (len Walking Tree) ---
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = WalkingTree.BASE_CONFIG,
                startTimeSeconds = 0f,
                endTimeSeconds = WOLF_OVERLAP_START_SECONDS,
                spawnIntervalSeconds = 1.0f,
                warmupDurationSeconds = 15f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 4,
                maxActiveCount = 50
            ),
            stopAfterDefeatedTypeId = WalkingTreeBoss.BASE_CONFIG.typeId
        ),

        // --- FÁZA 2 (1:15 – smrť Skorgmöra): Walking Tree + menší počet Wild Wolf ---
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = WalkingTree.BASE_CONFIG,
                startTimeSeconds = WOLF_OVERLAP_START_SECONDS,
                endTimeSeconds = SPAWN_STOP_TIME_SECONDS,
                spawnIntervalSeconds = 0.8f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 4,
                targetSpawnQuantity = 4,
                maxActiveCount = 40
            ),
            stopAfterDefeatedTypeId = WalkingTreeBoss.BASE_CONFIG.typeId
        ),
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = WildWolf.BASE_CONFIG,
                startTimeSeconds = WOLF_OVERLAP_START_SECONDS,
                endTimeSeconds = SPAWN_STOP_TIME_SECONDS,
                spawnIntervalSeconds = 2.2f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 2,
                maxActiveCount = 6
            ),
            stopAfterDefeatedTypeId = WalkingTreeBoss.BASE_CONFIG.typeId
        ),

        // --- BOSS 1: Skorgmör (1:50 ALEBO 150 zabití Walking Tree) ---
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = WalkingTreeBoss.BASE_CONFIG,
                startTimeSeconds = 0f,
                endTimeSeconds = SPAWN_STOP_TIME_SECONDS,
                spawnIntervalSeconds = 0f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 1,
                targetSpawnQuantity = 1,
                maxTotalSpawns = 1,
                maxActiveCount = 1,
                requiredKillsTypeId = WalkingTree.BASE_CONFIG.typeId,
                requiredKillsCount = BOSS_1_REQUIRED_KILLS
            ),
            orStartAtTimeSeconds = BOSS_1_FALLBACK_TIME_SECONDS
        ),

        // --- FÁZA 3 (Po smrti Skorgmöra – 3:00): Walking Tree STOP, plní Wild Wolf ---
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = WildWolf.BASE_CONFIG,
                startTimeSeconds = 0f,
                endTimeSeconds = AUROCHS_OVERLAP_START_SECONDS,
                spawnIntervalSeconds = 0.9f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 3,
                targetSpawnQuantity = 3,
                maxActiveCount = 15
            ),
            startAfterDefeatedTypeId = WalkingTreeBoss.BASE_CONFIG.typeId,
            stopAfterDefeatedTypeId = AlphaWildWolfBoss.BASE_CONFIG.typeId
        ),

        // --- FÁZA 4 (3:00 po smrti Skorgmöra – smrť Alfa Wild Wolf): Wild Wolf + malý počet Tundra Aurochs ---
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = WildWolf.BASE_CONFIG,
                startTimeSeconds = AUROCHS_OVERLAP_START_SECONDS,
                endTimeSeconds = SPAWN_STOP_TIME_SECONDS,
                spawnIntervalSeconds = 1.0f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 3,
                targetSpawnQuantity = 3,
                maxActiveCount = 14
            ),
            startAfterDefeatedTypeId = WalkingTreeBoss.BASE_CONFIG.typeId,
            stopAfterDefeatedTypeId = AlphaWildWolfBoss.BASE_CONFIG.typeId
        ),
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = TundraAurochs.BASE_CONFIG,
                startTimeSeconds = AUROCHS_OVERLAP_START_SECONDS,
                endTimeSeconds = SPAWN_STOP_TIME_SECONDS,
                spawnIntervalSeconds = 2.5f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 2,
                maxActiveCount = 5
            ),
            startAfterDefeatedTypeId = WalkingTreeBoss.BASE_CONFIG.typeId,
            stopAfterDefeatedTypeId = AlphaWildWolfBoss.BASE_CONFIG.typeId
        ),

        // --- BOSS 2: Alfa Wild Wolf (3:40 ALEBO 100 zabití Wild Wolf, min. 5 s po smrti Skorgmöra) ---
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = AlphaWildWolfBoss.BASE_CONFIG,
                startTimeSeconds = 0f,
                endTimeSeconds = SPAWN_STOP_TIME_SECONDS,
                spawnIntervalSeconds = 0f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 1,
                targetSpawnQuantity = 1,
                maxTotalSpawns = 1,
                maxActiveCount = 1,
                requiredKillsTypeId = WildWolf.BASE_CONFIG.typeId,
                requiredKillsCount = BOSS_2_REQUIRED_KILLS
            ),
            startAfterDefeatedTypeId = WalkingTreeBoss.BASE_CONFIG.typeId,
            orStartAtTimeSeconds = BOSS_2_FALLBACK_TIME_SECONDS,
            delayAfterDefeatedSeconds = BOSS_DEATH_COOLDOWN_SECONDS
        ),

        // --- FÁZA 5 (Po smrti Alfa Wild Wolf – smrť Jotunn Aurochs): Wild Wolf STOP, plní Tundra Aurochs ---
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = TundraAurochs.BASE_CONFIG,
                startTimeSeconds = 0f,
                endTimeSeconds = SPAWN_STOP_TIME_SECONDS,
                spawnIntervalSeconds = 1.1f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 3,
                targetSpawnQuantity = 3,
                maxActiveCount = 50
            ),
            startAfterDefeatedTypeId = AlphaWildWolfBoss.BASE_CONFIG.typeId,
            stopAfterDefeatedTypeId = JotunnAurochsBoss.BASE_CONFIG.typeId
        ),

        // --- BOSS 3: Jotunn Aurochs (4:50 ALEBO 80 zabití Tundra Aurochs, min. 5 s po smrti Alfy) ---
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = JotunnAurochsBoss.BASE_CONFIG,
                startTimeSeconds = 0f,
                endTimeSeconds = SPAWN_STOP_TIME_SECONDS,
                spawnIntervalSeconds = 0f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 1,
                targetSpawnQuantity = 1,
                maxTotalSpawns = 1,
                maxActiveCount = 1,
                requiredKillsTypeId = TundraAurochs.BASE_CONFIG.typeId,
                requiredKillsCount = BOSS_3_REQUIRED_KILLS
            ),
            startAfterDefeatedTypeId = AlphaWildWolfBoss.BASE_CONFIG.typeId,
            orStartAtTimeSeconds = BOSS_3_FALLBACK_TIME_SECONDS,
            delayAfterDefeatedSeconds = BOSS_DEATH_COOLDOWN_SECONDS
        ),

        // --- FÁZA 6 (Po smrti Jotunn Aurochs – 6:00): Finálna vlna všetkých 3 základných nepriateľov ---
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = WalkingTree.BASE_CONFIG,
                startTimeSeconds = 0f,
                endTimeSeconds = SPAWN_STOP_TIME_SECONDS,
                spawnIntervalSeconds = 0.9f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 3,
                targetSpawnQuantity = 3,
                maxActiveCount = FINAL_MAX_WALKING_TREES
            ),
            startAfterDefeatedTypeId = JotunnAurochsBoss.BASE_CONFIG.typeId
        ),
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = WildWolf.BASE_CONFIG,
                startTimeSeconds = 0f,
                endTimeSeconds = SPAWN_STOP_TIME_SECONDS,
                spawnIntervalSeconds = 1.3f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 2,
                maxActiveCount = FINAL_MAX_WILD_WOLVES
            ),
            startAfterDefeatedTypeId = JotunnAurochsBoss.BASE_CONFIG.typeId
        ),
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = TundraAurochs.BASE_CONFIG,
                startTimeSeconds = 0f,
                endTimeSeconds = SPAWN_STOP_TIME_SECONDS,
                spawnIntervalSeconds = 1.8f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 2,
                maxActiveCount = FINAL_MAX_TUNDRA_AUROCHS
            ),
            startAfterDefeatedTypeId = JotunnAurochsBoss.BASE_CONFIG.typeId
        )
    )
}
