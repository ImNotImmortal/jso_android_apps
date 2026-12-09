package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.aurochs.TundraAurochs
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.jotunnaurochsboss.JotunnAurochsBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf.WildWolf
import com.example.tosurvivevalhalla.game.GameEngine
import com.example.tosurvivevalhalla.levels.GameLevel
import com.example.tosurvivevalhalla.levels.LevelBiome
import com.example.tosurvivevalhalla.levels.LevelEnemyModifiers
import com.example.tosurvivevalhalla.levels.LevelObjective
import com.example.tosurvivevalhalla.levels.LevelRegistry
import com.example.tosurvivevalhalla.levels.LevelSpawnRule
import com.example.tosurvivevalhalla.levels.defaultsurvival.DefaultSurvivalLevel
import com.example.tosurvivevalhalla.levels.testing.TestingLevel
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelSystemTest {

    @Test
    fun registryProvidesTestingLevelAndDefaultSurvivalLevel() {
        assertSame(TestingLevel, LevelRegistry.testingLevel)
        assertSame(DefaultSurvivalLevel, LevelRegistry.defaultLevel)
        assertSame(TestingLevel, LevelRegistry.findById(TestingLevel.id))
        assertSame(DefaultSurvivalLevel, LevelRegistry.findById(DefaultSurvivalLevel.id))
        assertTrue(LevelRegistry.playableLevels.contains(DefaultSurvivalLevel))
        assertFalse(LevelRegistry.playableLevels.contains(TestingLevel))
    }

    @Test
    fun testingLevelConfiguresSandboxDefaultsCorrectly() {
        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)
        engine.startTestGame()

        assertSame(TestingLevel, engine.gameState.currentLevel)
        assertTrue(engine.gameState.isTestGameMode)
        assertTrue(engine.gameState.currentLevel.supportsTestSettings)
        assertTrue(engine.gameState.currentLevel.useManualSpawnFilter)
        assertEquals(LevelObjective.Endless, engine.gameState.currentLevel.objective)
        assertEquals(10, TestingLevel.spawnRules.size)
        assertTrue(TestingLevel.spawnRules.all { !it.enabledByDefault && it.bypassKillRequirement })
    }

    @Test
    fun customLevelAppliesEnemyModifiersSpawnRulesAndStartingWeapons() {
        val customLevel = object : GameLevel {
            override val id = "custom_tundra_trial"
            override val name = "Tundra Trial"
            override val description = "Vlastný testovací level s modifikátormi."
            override val biome = LevelBiome.FROZEN_TUNDRA
            override val objective = LevelObjective.SurviveDuration(durationSeconds = 5.0f)
            override val enemyModifiers = LevelEnemyModifiers(
                hpMultiplier = 2.0f,
                bossHpMultiplier = 1.5f,
                speedMultiplier = 1.25f,
                damageMultiplier = 2.0f,
                critChanceBonus = 0.15f,
                spawnIntervalMultiplier = 0.5f
            )
            override val startingWeapons = listOf(UpgradeType.SWORD_UPGRADE, UpgradeType.FIREBALL_UPGRADE)
            override val spawnRules = listOf(
                LevelSpawnRule(
                    enemyConfig = TundraAurochs.Config.copy(
                        startTimeSeconds = 0f,
                        spawnIntervalSeconds = 1.0f,
                        warmupDurationSeconds = 0f,
                        targetSpawnQuantity = 2,
                        maxActiveCount = 4
                    )
                ),
                LevelSpawnRule(
                    enemyConfig = JotunnAurochsBoss.Config.copy(
                        startTimeSeconds = 0f,
                        spawnIntervalSeconds = 1.0f
                    ),
                    bypassKillRequirement = true
                )
            )
        }

        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)
        engine.startLevel(customLevel)

        val state = engine.gameState
        assertSame(customLevel, state.currentLevel)
        assertFalse(state.isTestGameMode)
        assertFalse(state.isLevelCompleted)

        // Štartovacie zbrane levelu: Meč a Ohnivá guľa (Luk je vypnutý)
        assertFalse(state.bow.isUnlocked)
        assertTrue(state.sword.isUnlocked)
        assertTrue(state.fireball.isUnlocked)
        assertEquals(
            listOf(UpgradeType.SWORD_UPGRADE, UpgradeType.FIREBALL_UPGRADE),
            state.getOrderedUnlockedWeapons().map { it.second }
        )

        // Pri spawnIntervalSeconds = 1.0s a spawnIntervalMultiplier = 0.5x sa prvá vlna spawne už po 0.5s
        state.update(0.55f)

        val aurochs = state.enemySpawner.enemies.filterIsInstance<TundraAurochs>()
        val bosses = state.enemySpawner.enemies.filterIsInstance<JotunnAurochsBoss>()
        assertEquals(2, aurochs.size)
        assertEquals(1, bosses.size)

        // Bežný TundraAurochs: baseHp 5 * 2.0x = 10 HP, speed 180 * 1.25 = 225, dmg 2 * 2 = 4, crit 0 + 0.15 = 0.15
        val regular = aurochs.first()
        assertEquals(10, regular.maxHp)
        assertEquals(225f, regular.speed, 0.01f)
        assertEquals(4.0f, regular.damagePerSecond, 0.01f)
        assertEquals(0.15f, regular.critChance, 0.001f)

        // Boss JotunnAurochs: 15× aktuálne HP zubra (10) * bossHpMultiplier (1.5) = 225 HP
        val boss = bosses.first()
        assertEquals(225, boss.maxHp)
        assertEquals(JotunnAurochsBoss.Config.speed * 1.25f, boss.speed, 0.01f)
        assertEquals(JotunnAurochsBoss.Config.damagePerSecond * 2.0f, boss.damagePerSecond, 0.01f)

        // Po uplynutí 5 sekúnd je splnený časový cieľ levelu
        repeat(10) { state.update(0.5f) }
        assertTrue(state.isLevelCompleted)
    }

    @Test
    fun defeatBossObjectiveCompletesLevelWhenTargetBossDies() {
        val bossLevel = object : GameLevel {
            override val id = "boss_hunt_level"
            override val name = "Boss Hunt"
            override val description = "Poraz bossa Jotunn Aurochs."
            override val objective = LevelObjective.DefeatBoss(
                bossTypeId = JotunnAurochsBoss.Config.typeId,
                requiredCount = 1
            )
            override val spawnRules = listOf(
                LevelSpawnRule(
                    enemyConfig = WildWolf.Config.copy(maxActiveCount = 2)
                ),
                LevelSpawnRule(
                    enemyConfig = JotunnAurochsBoss.Config,
                    bypassKillRequirement = true
                )
            )
        }

        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)
        engine.startLevel(bossLevel)

        engine.update(0.1f)
        val boss = engine.gameState.enemySpawner.enemies.first { it is JotunnAurochsBoss }
        assertFalse(engine.gameState.isLevelCompleted)

        boss.takeDamage(100_000)
        engine.update(0.1f)
        assertTrue(engine.gameState.isLevelCompleted)
    }
}
