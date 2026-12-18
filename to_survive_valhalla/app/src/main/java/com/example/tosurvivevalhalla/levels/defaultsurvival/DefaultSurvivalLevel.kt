package com.example.tosurvivevalhalla.levels.defaultsurvival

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
 * Predvolený nekonečný survival level obsahujúci základné pravidlá spawnovania
 * všetkých bežných nepriateľov a bossov.
 */
object DefaultSurvivalLevel : GameLevel {
    override val id: String = "default_survival"
    override val name: String = "Valhalla Survival"
    override val description: String = "Základný survival level so všetkými dostupnými nepriateľmi a bossmi."

    override val biome: LevelBiome = LevelBiome.SCANDINAVIAN_MEADOW_FOREST
    override val objective: LevelObjective = LevelObjective.Endless
    override val enemyModifiers: LevelEnemyModifiers = LevelEnemyModifiers()
    override val startingWeapons: List<UpgradeType> = listOf(UpgradeType.BOW_UPGRADE)

    override val supportsTestSettings: Boolean = false
    override val useManualSpawnFilter: Boolean = false

    override val spawnRules: List<LevelSpawnRule> = listOf(
        LevelSpawnRule(
            EnemyTypeConfig(
                baseConfig = WalkingTree.BASE_CONFIG,
                spawnIntervalSeconds = 0.5f,
                warmupDurationSeconds = 20f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 5,
                maxActiveCount = 35
            )
        ),
        LevelSpawnRule(
            EnemyTypeConfig(
                baseConfig = WildWolf.BASE_CONFIG,
                spawnIntervalSeconds = 0.5f,
                warmupDurationSeconds = 20f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 5,
                maxActiveCount = 15
            )
        ),
        LevelSpawnRule(
            EnemyTypeConfig(
                baseConfig = TundraAurochs.BASE_CONFIG,
                spawnIntervalSeconds = 0.5f,
                warmupDurationSeconds = 20f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 5,
                maxActiveCount = 15
            )
        ),
        LevelSpawnRule(
            EnemyTypeConfig(
                baseConfig = DraugrRaider.BASE_CONFIG,
                spawnIntervalSeconds = 0.5f,
                warmupDurationSeconds = 20f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 5,
                maxActiveCount = 15
            )
        ),
        LevelSpawnRule(
            EnemyTypeConfig(
                baseConfig = DraugrBonebow.BASE_CONFIG,
                spawnIntervalSeconds = 0.5f,
                warmupDurationSeconds = 20f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 5,
                maxActiveCount = 15
            )
        ),
        LevelSpawnRule(
            EnemyTypeConfig(
                baseConfig = RunestoneConstruct.BASE_CONFIG,
                spawnIntervalSeconds = 0.5f,
                warmupDurationSeconds = 20f,
                warmupSpawnQuantity = 2,
                targetSpawnQuantity = 5,
                maxActiveCount = 15
            )
        ),
        LevelSpawnRule(
            EnemyTypeConfig(
                baseConfig = WalkingTreeBoss.BASE_CONFIG,
                spawnIntervalSeconds = 0f,
                warmupSpawnQuantity = 1,
                targetSpawnQuantity = 1,
                maxTotalSpawns = 1,
                maxActiveCount = 1,
                requiredKillsTypeId = WalkingTree.BASE_CONFIG.typeId,
                requiredKillsCount = 100
            )
        ),
        LevelSpawnRule(
            EnemyTypeConfig(
                baseConfig = AlphaWildWolfBoss.BASE_CONFIG,
                spawnIntervalSeconds = 0f,
                warmupSpawnQuantity = 1,
                targetSpawnQuantity = 1,
                maxTotalSpawns = 1,
                maxActiveCount = 1,
                requiredKillsTypeId = WildWolf.BASE_CONFIG.typeId,
                requiredKillsCount = 100
            )
        ),
        LevelSpawnRule(
            EnemyTypeConfig(
                baseConfig = JotunnAurochsBoss.BASE_CONFIG,
                spawnIntervalSeconds = 0f,
                warmupSpawnQuantity = 1,
                targetSpawnQuantity = 1,
                maxTotalSpawns = 1,
                maxActiveCount = 1,
                requiredKillsTypeId = TundraAurochs.BASE_CONFIG.typeId,
                requiredKillsCount = 100
            )
        ),
        LevelSpawnRule(
            EnemyTypeConfig(
                baseConfig = DreadJarlBoss.BASE_CONFIG,
                spawnIntervalSeconds = 0f,
                warmupSpawnQuantity = 1,
                targetSpawnQuantity = 1,
                maxTotalSpawns = 1,
                maxActiveCount = 1,
                requiredKillsTypeId = DraugrRaider.BASE_CONFIG.typeId,
                requiredKillsCount = 100
            )
        ),
        LevelSpawnRule(
            EnemyTypeConfig(
                baseConfig = DreadHuntsmanBoss.BASE_CONFIG,
                spawnIntervalSeconds = 0f,
                warmupSpawnQuantity = 1,
                targetSpawnQuantity = 1,
                maxTotalSpawns = 1,
                maxActiveCount = 1,
                requiredKillsTypeId = DraugrBonebow.BASE_CONFIG.typeId,
                requiredKillsCount = 100
            )
        ),
        LevelSpawnRule(
            EnemyTypeConfig(
                baseConfig = RunarokBoss.BASE_CONFIG,
                spawnIntervalSeconds = 0f,
                warmupSpawnQuantity = 1,
                targetSpawnQuantity = 1,
                maxTotalSpawns = 1,
                maxActiveCount = 1,
                requiredKillsTypeId = RunestoneConstruct.BASE_CONFIG.typeId,
                requiredKillsCount = 100
            )
        )
    )
}
