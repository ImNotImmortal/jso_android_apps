package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemySpawner
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.alphawildwolfboss.AlphaWildWolfBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.aurochs.TundraAurochs
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.jotunnaurochsboss.JotunnAurochsBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.WalkingTreeBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf.WildWolf
import com.example.tosurvivevalhalla.game.GameEngine
import com.example.tosurvivevalhalla.levels.LevelObjective
import com.example.tosurvivevalhalla.levels.LevelRegistry
import com.example.tosurvivevalhalla.levels.level1.Level1
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class Level1Test {

    @Test
    fun level1IsRegisteredAndStartsCleanlyFromEngine() {
        assertSame(Level1, LevelRegistry.level1)
        assertSame(Level1, LevelRegistry.findById("level_1"))
        assertTrue(LevelRegistry.playableLevels.contains(Level1))

        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)
        engine.startLevel1()

        assertSame(Level1, engine.gameState.currentLevel)
        assertFalse(engine.gameState.isMainMenuOpen)
        assertFalse(engine.gameState.isTestGameMode)
        assertFalse(engine.gameState.isLevelCompleted)
        assertEquals(LevelObjective.SurviveAndClear(360f), Level1.objective)
    }

    @Test
    fun phase1SpawnsOnlyWalkingTreesAndPhase2AddsSmallWolfOverlapAt115() {
        val spawner = EnemySpawner(Level1)

        // 0:00 – 1:10 -> výhradne WalkingTree
        for (sec in 1..70) {
            spawner.update(1.0f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = sec.toFloat(), playerLevel = 1)
        }
        assertTrue(spawner.enemies.isNotEmpty())
        assertTrue(spawner.enemies.all { it.typeId == WalkingTree.BASE_CONFIG.typeId })
        assertTrue(spawner.enemies.size <= 50)

        // Od 1:15 (75 s) -> pridajú sa WildWolf v menšom počte (max 6)
        for (sec in 75..95) {
            spawner.update(1.0f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = sec.toFloat(), playerLevel = 1)
        }
        val wolfCount = spawner.enemies.count { it.typeId == WildWolf.BASE_CONFIG.typeId }
        assertTrue("Wolves should start spawning at 1:15", wolfCount > 0)
        assertTrue("Wolf overlap must be capped at 6", wolfCount <= 6)
        assertTrue(spawner.enemies.none { it.typeId == TundraAurochs.BASE_CONFIG.typeId })
    }

    @Test
    fun boss1SpawnsAt150Or150KillsAndStopsTreesWhileBoostingWolvesOnDeath() {
        // Scenár A: 150 zabití WalkingTree ešte pred 1:50 -> Boss 1 príde okamžite
        val spawnerKills = EnemySpawner(Level1)
        repeat(150) {
            val tree = WalkingTree()
            spawnerKills.enemies.add(tree)
            tree.takeDamage(1000)
        }
        spawnerKills.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 50f, playerLevel = 1)
        assertNotNull(spawnerKills.enemies.firstOrNull { it.typeId == WalkingTreeBoss.BASE_CONFIG.typeId })

        // Scenár B: čas 1:50 (110 s) bez 150 zabití -> Boss 1 príde na čas
        val spawnerTime = EnemySpawner(Level1)
        spawnerTime.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 109f, playerLevel = 1)
        assertNull(spawnerTime.enemies.firstOrNull { it.typeId == WalkingTreeBoss.BASE_CONFIG.typeId })

        spawnerTime.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 110f, playerLevel = 1)
        val boss1 = spawnerTime.enemies.firstOrNull { it.typeId == WalkingTreeBoss.BASE_CONFIG.typeId }
        assertNotNull(boss1)

        // Zabijeme Boss 1 a vyčistíme staré stromy -> WalkingTree sa už nespawnujú, WildWolf idú naplno (až do 15)
        boss1!!.takeDamage(100_000)
        spawnerTime.enemies.clear()
        for (i in 1..25) {
            spawnerTime.update(1.0f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 110f + i, playerLevel = 1)
        }
        assertEquals(0, spawnerTime.enemies.count { it.typeId == WalkingTree.BASE_CONFIG.typeId })
        assertEquals(15, spawnerTime.enemies.count { it.typeId == WildWolf.BASE_CONFIG.typeId })
    }

    @Test
    fun twoBossProtectionDelaysNextBossByFiveSecondsAfterPreviousBossDeath() {
        val spawner = EnemySpawner(Level1)

        // Boss 1 sa spawne v 1:50 (110 s) a zostane nažive až do 3:50 (230 s),
        // hoci Boss 2 má časový prah už v 3:40 (220 s)
        spawner.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 110f, playerLevel = 1)
        val boss1 = spawner.enemies.first { it.typeId == WalkingTreeBoss.BASE_CONFIG.typeId }

        spawner.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 225f, playerLevel = 1)
        assertNull(
            "Boss 2 must NOT spawn while Boss 1 is still alive",
            spawner.enemies.firstOrNull { it.typeId == AlphaWildWolfBoss.BASE_CONFIG.typeId }
        )

        // V čase 230 s Boss 1 zomrie
        spawner.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 230f, playerLevel = 1)
        boss1.takeDamage(100_000)

        // 234.5 s (len 4.5 s po smrti Boss 1) -> Boss 2 ešte stále nesmie prísť
        spawner.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 234.5f, playerLevel = 1)
        assertNull(
            "Boss 2 must wait full 5 seconds after Boss 1 death",
            spawner.enemies.firstOrNull { it.typeId == AlphaWildWolfBoss.BASE_CONFIG.typeId }
        )

        // 235.0 s (presne 5.0 s po smrti Boss 1) -> Boss 2 sa spawne!
        spawner.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 235.0f, playerLevel = 1)
        assertNotNull(spawner.enemies.firstOrNull { it.typeId == AlphaWildWolfBoss.BASE_CONFIG.typeId })
    }

    @Test
    fun fullProgressionThroughAllThreeBossesFinalWaveAndCleanupVictoryAt360() {
        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)
        engine.startLevel1()

        val state = engine.gameState
        state.bow.isUnlocked = false // Vypneme automatickú streľbu pre deterministický test
        state.player.maxHp = 100_000f
        state.player.hp = 100_000f
        val spawner = state.enemySpawner

        // 1. Boss 1 v 1:50 (110 s) -> smrť v 115 s
        state.survivalTimeSeconds = 110f
        state.update(0.1f)
        val boss1 = spawner.enemies.first { it.typeId == WalkingTreeBoss.BASE_CONFIG.typeId }
        state.survivalTimeSeconds = 115f
        state.update(0.1f)
        boss1.takeDamage(100_000)

        // 2. Fáza 4 v 3:00 (180 s) -> objavia sa prvé zubre v malom počte (max 5) popri vlkoch
        spawner.enemies.clear()
        state.survivalTimeSeconds = 180f
        repeat(15) { state.update(1.0f) }
        val aurochsOverlapCount = spawner.enemies.count { it.typeId == TundraAurochs.BASE_CONFIG.typeId }
        assertTrue("Aurochs overlap should start at 3:00", aurochsOverlapCount in 1..5)

        // 3. Boss 2 v 3:40 (220 s) -> smrť v 225 s -> vlci prestanú, zubre idú naplno (max 50)
        state.survivalTimeSeconds = 220f
        state.update(0.1f)
        val boss2 = spawner.enemies.first { it.typeId == AlphaWildWolfBoss.BASE_CONFIG.typeId }
        state.survivalTimeSeconds = 225f
        state.update(0.1f)
        boss2.takeDamage(100_000)

        spawner.enemies.clear()
        repeat(35) { state.update(1.0f) }
        assertEquals(0, spawner.enemies.count { it.typeId == WildWolf.BASE_CONFIG.typeId })
        assertEquals(50, spawner.enemies.count { it.typeId == TundraAurochs.BASE_CONFIG.typeId })

        // 4. Boss 3 (Jotunn Aurochs) v 4:50 (290 s) -> smrť v 295 s -> finálna vlna všetkých 3 (max 20 / 10 / 8)
        state.survivalTimeSeconds = 290f
        state.update(0.1f)
        val boss3 = spawner.enemies.first { it.typeId == JotunnAurochsBoss.BASE_CONFIG.typeId }
        state.survivalTimeSeconds = 295f
        state.update(0.1f)
        boss3.takeDamage(100_000)

        spawner.enemies.clear()
        repeat(30) { state.update(1.0f) }
        assertEquals(Level1.FINAL_MAX_WALKING_TREES, spawner.enemies.count { it.typeId == WalkingTree.BASE_CONFIG.typeId })
        assertEquals(Level1.FINAL_MAX_WILD_WOLVES, spawner.enemies.count { it.typeId == WildWolf.BASE_CONFIG.typeId })
        assertEquals(Level1.FINAL_MAX_TUNDRA_AUROCHS, spawner.enemies.count { it.typeId == TundraAurochs.BASE_CONFIG.typeId })

        // 5. 6:00 (360 s) -> spawnovanie sa zastaví, kým ostávajú živí nepriatelia, nie je Victory
        state.survivalTimeSeconds = 360f
        val countAt360 = spawner.enemies.size
        assertTrue(countAt360 > 0)
        state.update(2.0f)
        assertTrue(state.isInCleanUpPhase)
        assertFalse(state.isLevelCompleted)
        assertEquals("No new enemies may spawn after 6:00", countAt360, spawner.enemies.size)

        // 6. Hráč dozabíja všetkých zvyšných nepriateľov -> zobrazí sa Victory obrazovka
        spawner.enemies.toList().forEach { it.takeDamage(100_000) }
        state.update(0.1f)
        assertTrue(spawner.enemies.isEmpty())
        assertTrue(state.isLevelCompleted)
        assertTrue(state.isPaused)
        assertFalse(state.isInCleanUpPhase)
    }
}
