package com.example.tosurvivevalhalla.levels.testing

import com.example.tosurvivevalhalla.enemies.alphawildwolfboss.AlphaWildWolfBoss
import com.example.tosurvivevalhalla.enemies.aurochs.TundraAurochs
import com.example.tosurvivevalhalla.enemies.jotunnaurochsboss.JotunnAurochsBoss
import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.enemies.walkingtreeboss.WalkingTreeBoss
import com.example.tosurvivevalhalla.enemies.wildwolf.WildWolf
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

    override val spawnRules: List<LevelSpawnRule> = listOf(
        // 1. riadok: bežní nepriatelia
        LevelSpawnRule(
            enemyConfig = WalkingTree.Config,
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        LevelSpawnRule(
            enemyConfig = WildWolf.Config,
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        LevelSpawnRule(
            enemyConfig = TundraAurochs.Config,
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        // 2. riadok: bossovia (okamžitý spawn po zapnutí bez potreby 100 zabití)
        LevelSpawnRule(
            enemyConfig = WalkingTreeBoss.Config,
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        LevelSpawnRule(
            enemyConfig = AlphaWildWolfBoss.Config,
            enabledByDefault = false,
            bypassKillRequirement = true
        ),
        LevelSpawnRule(
            enemyConfig = JotunnAurochsBoss.Config,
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
