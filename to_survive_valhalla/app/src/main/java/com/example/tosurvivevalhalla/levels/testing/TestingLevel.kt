package com.example.tosurvivevalhalla.levels.testing

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.alphawildwolfboss.AlphaWildWolfBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.aurochs.TundraAurochs
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.DraugrBonebow
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrraider.DraugrRaider
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadhuntsmanboss.DreadHuntsmanBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadjarlboss.DreadJarlBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.jotunnaurochsboss.JotunnAurochsBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.RunarokBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runestoneconstruct.RunestoneConstruct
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
 * Testovací level (sandbox) pre vývoj a testovanie nepriateľov, bossov a útokov.
 *
 * - Štartuje bez automatického spawnovania nepriateľov.
 * - V menu Pauzy sprístupňuje modal TEST SETTINGS, kde možno jednotlivo zapínať/vypínať
 *   každého nepriateľa, bossa aj všetky aktívne útoky/kúzla.
 * - Bossovia v tomto leveli obchádzajú podmienku počtu zabití, aby sa dali okamžite otestovať.
 */
object TestingLevel : GameLevel {
    override val id: String = "testing_level"
    override val name: String = "Test Level"
    override val description: String = "Testovací level s vlastným výberom nepriateľov, bossov a útokov."

    override val biome: LevelBiome = LevelBiome.SCANDINAVIAN_MEADOW_FOREST
    override val objective: LevelObjective = LevelObjective.Endless
    override val enemyModifiers: LevelEnemyModifiers = LevelEnemyModifiers()
    override val startingWeapons: List<UpgradeType> = listOf(UpgradeType.BOW_UPGRADE)

    override val supportsTestSettings: Boolean = true
    override val useManualSpawnFilter: Boolean = true
    override val allowMultipleBossesSimultaneously: Boolean = true
    override val bossCooldownAfterDeathSeconds: Float = 0f

    override val spawnRules: List<LevelSpawnRule> = listOf(
        // 1. riadok: bežní nepriatelia
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = WalkingTree.BASE_CONFIG,
                spawnIntervalSeconds = 0.5f,
                warmupDurationSeconds = 20f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 5,
                maxActiveCount = 35
            ),
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = WildWolf.BASE_CONFIG,
                spawnIntervalSeconds = 0.5f,
                warmupDurationSeconds = 20f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 5,
                maxActiveCount = 15
            ),
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = TundraAurochs.BASE_CONFIG,
                spawnIntervalSeconds = 0.5f,
                warmupDurationSeconds = 20f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 5,
                maxActiveCount = 15
            ),
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = DraugrRaider.BASE_CONFIG,
                spawnIntervalSeconds = 0.5f,
                warmupDurationSeconds = 20f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 5,
                maxActiveCount = 15
            ),
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = DraugrBonebow.BASE_CONFIG,
                spawnIntervalSeconds = 0.5f,
                warmupDurationSeconds = 20f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 5,
                maxActiveCount = 15
            ),
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = RunestoneConstruct.BASE_CONFIG,
                spawnIntervalSeconds = 0.5f,
                warmupDurationSeconds = 20f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 5,
                maxActiveCount = 15
            ),
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        // 2. riadok: bossovia (okamžitý spawn po zapnutí bez potreby 100 zabití)
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = WalkingTreeBoss.BASE_CONFIG,
                spawnIntervalSeconds = 0f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 1,
                targetSpawnQuantity = 1,
                maxActiveCount = 1,
                maxTotalSpawns = 1
            ),
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = AlphaWildWolfBoss.BASE_CONFIG,
                spawnIntervalSeconds = 0f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 1,
                targetSpawnQuantity = 1,
                maxActiveCount = 1,
                maxTotalSpawns = 1
            ),
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = JotunnAurochsBoss.BASE_CONFIG,
                spawnIntervalSeconds = 0f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 1,
                targetSpawnQuantity = 1,
                maxActiveCount = 1,
                maxTotalSpawns = 1
            ),
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = DreadJarlBoss.BASE_CONFIG,
                spawnIntervalSeconds = 0f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 1,
                targetSpawnQuantity = 1,
                maxActiveCount = 1,
                maxTotalSpawns = 1
            ),
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = DreadHuntsmanBoss.BASE_CONFIG,
                spawnIntervalSeconds = 0f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 1,
                targetSpawnQuantity = 1,
                maxActiveCount = 1,
                maxTotalSpawns = 1
            ),
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        LevelSpawnRule(
            enemyConfig = EnemyTypeConfig(
                baseConfig = RunarokBoss.BASE_CONFIG,
                spawnIntervalSeconds = 0f,
                warmupDurationSeconds = 0f,
                warmupSpawnQuantity = 1,
                targetSpawnQuantity = 1,
                maxActiveCount = 1,
                maxTotalSpawns = 1
            ),
            enabledByDefault = false,
            bypassKillRequirement = true
        )
    )

    val TEST_ENEMY_TYPE_IDS: List<String> = spawnRules.map { it.enemyConfig.typeId }

    val TEST_WEAPON_TYPES: List<UpgradeType> = listOf(
        UpgradeType.BOW_UPGRADE,
        UpgradeType.THROWING_AXE_UPGRADE,
        UpgradeType.SWORD_UPGRADE,
        UpgradeType.FLAME_SPHERES_UPGRADE,
        UpgradeType.MJOLNIR_UPGRADE,
        UpgradeType.FALLING_AXE_UPGRADE,
        UpgradeType.FIREBALL_UPGRADE,
        UpgradeType.CHAIN_LIGHTNING_UPGRADE,
        UpgradeType.THUNDERSTRIKE_UPGRADE
    )
}
