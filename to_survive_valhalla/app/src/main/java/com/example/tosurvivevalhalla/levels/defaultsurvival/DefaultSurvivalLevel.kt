package com.example.tosurvivevalhalla.levels.defaultsurvival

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
        LevelSpawnRule(WalkingTree.Config),
        LevelSpawnRule(WildWolf.Config),
        LevelSpawnRule(TundraAurochs.Config),
        LevelSpawnRule(WalkingTreeBoss.Config),
        LevelSpawnRule(AlphaWildWolfBoss.Config),
        LevelSpawnRule(JotunnAurochsBoss.Config)
    )
}
