package com.example.tosurvivevalhalla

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
import com.example.tosurvivevalhalla.game.GameEngine
import com.example.tosurvivevalhalla.game.GameRenderer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MainMenuBehaviorTest {

    @Test
    fun gameDoesNotRunSpawnOrKillPlayerWhileMainMenuIsOpen() {
        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)

        assertTrue(engine.gameState.isMainMenuOpen)

        // Simulujeme 30 sekúnd na hlavnom menu
        repeat(600) {
            engine.update(0.05f)
        }

        assertEquals(0f, engine.gameState.survivalTimeSeconds, 0.0001f)
        assertTrue(engine.gameState.enemySpawner.enemies.isEmpty())
        assertEquals(engine.gameState.player.maxHp, engine.gameState.player.hp, 0.001f)
        assertFalse(engine.gameState.isGameOver)
    }

    @Test
    fun startingNewGameClosesMainMenuAndStartsSimulation() {
        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)

        // Kliknutie na "Začať novú hru" volá reset()
        engine.gameState.reset()
        assertFalse(engine.gameState.isMainMenuOpen)

        repeat(20) {
            engine.update(0.05f)
        }

        assertTrue(engine.gameState.survivalTimeSeconds >= 0.99f)
        assertTrue(engine.gameState.enemySpawner.enemies.isNotEmpty())
    }

    @Test
    fun startNewGameButtonIsDisabledByDefaultInMainMenu() {
        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)

        assertFalse(engine.isStartNewGameEnabled)
        assertFalse(engine.startNewGame())
        assertTrue(engine.gameState.isMainMenuOpen)

        engine.update(1.0f)
        assertEquals(0f, engine.gameState.survivalTimeSeconds, 0.0001f)
        assertTrue(engine.gameState.enemySpawner.enemies.isEmpty())
    }

    @Test
    fun testGameButtonStartsGameWithoutSpawningAnyEnemies() {
        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)

        engine.startTestGame()
        assertFalse(engine.gameState.isMainMenuOpen)
        assertTrue(engine.gameState.isTestGameMode)
        assertTrue(engine.gameState.enemySpawner.useCustomSpawnFilter)
        assertTrue(engine.gameState.enemySpawner.testEnabledEnemyTypeIds.isEmpty())

        // Simulujeme 30 sekúnd v režime "Test hra" — hra beží, no nespawne sa žiaden nepriateľ
        repeat(600) {
            engine.update(0.05f)
        }

        assertTrue(engine.gameState.survivalTimeSeconds >= 29.9f)
        assertTrue("No enemies should spawn in Test hra mode", engine.gameState.enemySpawner.enemies.isEmpty())
        assertEquals(engine.gameState.player.maxHp, engine.gameState.player.hp, 0.001f)
    }

    @Test
    fun testSettingsContainsAllTwelveEnemiesAndTogglesSpawningIndividually() {
        assertEquals(12, GameRenderer.TEST_SETTINGS_ENEMY_IDS.size)
        assertEquals(
            listOf(
                WalkingTree.Config.typeId,
                WildWolf.Config.typeId,
                TundraAurochs.Config.typeId,
                DraugrRaider.Config.typeId,
                DraugrBonebow.Config.typeId,
                RunestoneConstruct.Config.typeId,
                WalkingTreeBoss.Config.typeId,
                AlphaWildWolfBoss.Config.typeId,
                JotunnAurochsBoss.Config.typeId,
                DreadJarlBoss.Config.typeId,
                DreadHuntsmanBoss.Config.typeId,
                RunarokBoss.Config.typeId
            ),
            GameRenderer.TEST_SETTINGS_ENEMY_IDS
        )

        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)
        engine.startTestGame()

        val spawner = engine.gameState.enemySpawner

        // 1. Zapneme iba Tundrového zubra -> začne sa spawnovať výhradne Tundrový zubor
        assertTrue(spawner.toggleTestEnemySpawn(TundraAurochs.Config.typeId))
        assertTrue(spawner.isTestEnemyEnabled(TundraAurochs.Config.typeId))

        repeat(30) { engine.update(0.05f) }
        assertTrue(spawner.enemies.isNotEmpty())
        assertTrue(spawner.enemies.all { it.typeId == TundraAurochs.Config.typeId })

        // 2. Znova klikneme na Tundrového zubra (vypnutie) -> prestane sa spawnovať
        assertFalse(spawner.toggleTestEnemySpawn(TundraAurochs.Config.typeId))
        assertFalse(spawner.isTestEnemyEnabled(TundraAurochs.Config.typeId))
        spawner.enemies.clear()

        repeat(40) { engine.update(0.05f) }
        assertTrue("Disabled enemy must not spawn", spawner.enemies.isEmpty())

        // 3. Zapneme bossa Jotunn Aurochs -> okamžite sa spawne bez podmienky 100 zabití
        assertTrue(spawner.toggleTestEnemySpawn(JotunnAurochsBoss.Config.typeId))
        engine.update(0.1f)
        assertEquals(1, spawner.enemies.size)
        assertEquals(JotunnAurochsBoss.Config.typeId, spawner.enemies.first().typeId)

        // 4. Zabijeme bossa a cez OFF -> ON ho môžeme v Test Settings vyvolať znova
        spawner.enemies.first().takeDamage(100_000)
        engine.update(0.1f)
        assertTrue(spawner.enemies.isEmpty())

        assertFalse(spawner.toggleTestEnemySpawn(JotunnAurochsBoss.Config.typeId))
        assertTrue(spawner.toggleTestEnemySpawn(JotunnAurochsBoss.Config.typeId))
        engine.update(0.1f)
        assertEquals(1, spawner.enemies.size)
        assertEquals(JotunnAurochsBoss.Config.typeId, spawner.enemies.first().typeId)
    }

    @Test
    fun confirmTestSettingsClosesModalUnpausesAndSpawnsSelectedEnemies() {
        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)
        engine.startTestGame()

        // Otvoríme pauzu a Test Settings
        engine.gameState.togglePause()
        engine.gameState.isTestSettingsOpen = true
        assertTrue(engine.gameState.isPaused)
        assertTrue(engine.gameState.isTestSettingsOpen)

        // Zaklikneme Wild Wolf a stlačíme Potvrdiť
        engine.gameState.enemySpawner.toggleTestEnemySpawn(WildWolf.Config.typeId)
        engine.confirmTestSettings()

        assertFalse(engine.gameState.isTestSettingsOpen)
        assertFalse(engine.gameState.isPaused)

        repeat(20) { engine.update(0.05f) }
        assertTrue(engine.gameState.survivalTimeSeconds >= 0.99f)
        assertTrue(engine.gameState.enemySpawner.enemies.isNotEmpty())
        assertTrue(engine.gameState.enemySpawner.enemies.all { it.typeId == WildWolf.Config.typeId })
    }

    @Test
    fun testSettingsContainsAllNineWeaponsAndTogglesThemIndividually() {
        assertEquals(9, GameRenderer.TEST_SETTINGS_WEAPON_TYPES.size)
        assertEquals(
            listOf(
                com.example.tosurvivevalhalla.upgrades.UpgradeType.BOW_UPGRADE,
                com.example.tosurvivevalhalla.upgrades.UpgradeType.THROWING_AXE_UPGRADE,
                com.example.tosurvivevalhalla.upgrades.UpgradeType.SWORD_UPGRADE,
                com.example.tosurvivevalhalla.upgrades.UpgradeType.FLAME_SPHERES_UPGRADE,
                com.example.tosurvivevalhalla.upgrades.UpgradeType.MJOLNIR_UPGRADE,
                com.example.tosurvivevalhalla.upgrades.UpgradeType.FALLING_AXE_UPGRADE,
                com.example.tosurvivevalhalla.upgrades.UpgradeType.FIREBALL_UPGRADE,
                com.example.tosurvivevalhalla.upgrades.UpgradeType.CHAIN_LIGHTNING_UPGRADE,
                com.example.tosurvivevalhalla.upgrades.UpgradeType.THUNDERSTRIKE_UPGRADE
            ),
            GameRenderer.TEST_SETTINGS_WEAPON_TYPES
        )

        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)
        engine.startTestGame()

        val state = engine.gameState

        // Na začiatku je odomknutý iba Luk
        assertTrue(state.isWeaponEnabled(com.example.tosurvivevalhalla.upgrades.UpgradeType.BOW_UPGRADE))
        assertFalse(state.isWeaponEnabled(com.example.tosurvivevalhalla.upgrades.UpgradeType.FIREBALL_UPGRADE))
        assertFalse(state.isWeaponEnabled(com.example.tosurvivevalhalla.upgrades.UpgradeType.FLAME_SPHERES_UPGRADE))
        assertFalse(state.isWeaponEnabled(com.example.tosurvivevalhalla.upgrades.UpgradeType.THUNDERSTRIKE_UPGRADE))

        // Vypneme Luk -> musí byť zamknutý, odstránený z Action Baru a nevykonávať výstrely
        assertFalse(state.toggleTestWeapon(com.example.tosurvivevalhalla.upgrades.UpgradeType.BOW_UPGRADE))
        assertFalse(state.bow.isUnlocked)
        assertTrue(state.getOrderedUnlockedWeapons().isEmpty())

        // Zapneme Plamenné sféry, Ohnivú guľu a Thunderstrike
        assertTrue(state.toggleTestWeapon(com.example.tosurvivevalhalla.upgrades.UpgradeType.FLAME_SPHERES_UPGRADE))
        assertTrue(state.toggleTestWeapon(com.example.tosurvivevalhalla.upgrades.UpgradeType.FIREBALL_UPGRADE))
        assertTrue(state.toggleTestWeapon(com.example.tosurvivevalhalla.upgrades.UpgradeType.THUNDERSTRIKE_UPGRADE))

        assertTrue(state.flameSpheres.isUnlocked)
        assertTrue(state.flameSpheres.isOrbitActive)
        assertTrue(state.fireball.isUnlocked)
        assertTrue(state.thunderstrike.isUnlocked)
        assertEquals(
            listOf(
                com.example.tosurvivevalhalla.upgrades.UpgradeType.FLAME_SPHERES_UPGRADE,
                com.example.tosurvivevalhalla.upgrades.UpgradeType.FIREBALL_UPGRADE,
                com.example.tosurvivevalhalla.upgrades.UpgradeType.THUNDERSTRIKE_UPGRADE
            ),
            state.getOrderedUnlockedWeapons().map { it.second }
        )

        // Vypnutie Plamenných sfér okamžite deaktivuje aj ich rotujúce sféry na obrazovke
        assertFalse(state.toggleTestWeapon(com.example.tosurvivevalhalla.upgrades.UpgradeType.FLAME_SPHERES_UPGRADE))
        assertFalse(state.flameSpheres.isUnlocked)
        assertFalse(state.flameSpheres.isOrbitActive)
        assertFalse(state.flameSpheres.isVisibleInWorld)

        // Po potvrdení a spustení simulácie strieľajú len vybrané zapnuté kúzla (nie vypnutý Luk)
        engine.update(0.1f)
        assertTrue(state.bow.arrows.isEmpty())
    }

    @Test
    fun confirmingTestSettingsRespawnsDeadBossWithoutTogglingItOffAndDoesNotDuplicateLivingBoss() {
        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)
        engine.startTestGame()

        val spawner = engine.gameState.enemySpawner

        // 1. Zapneme bossa Jotunn Aurochs a potvrdíme Test Settings -> boss sa spawne
        engine.gameState.togglePause()
        engine.gameState.isTestSettingsOpen = true
        assertTrue(spawner.toggleTestEnemySpawn(JotunnAurochsBoss.Config.typeId))
        engine.confirmTestSettings()

        engine.update(0.1f)
        assertEquals(1, spawner.enemies.count { it.isAlive && it.typeId == JotunnAurochsBoss.Config.typeId })

        // 2. Ak boss stále žije a znova potvrdíme Test Settings, nespawne sa duplicitný druhý boss
        engine.gameState.togglePause()
        engine.gameState.isTestSettingsOpen = true
        engine.confirmTestSettings()
        engine.update(0.1f)
        assertEquals(1, spawner.enemies.count { it.isAlive && it.typeId == JotunnAurochsBoss.Config.typeId })

        // 3. Zabijeme bossa a necháme ho v Test Settings zapnutého (ON) bez odkliknutia
        spawner.enemies.first { it.typeId == JotunnAurochsBoss.Config.typeId }.takeDamage(100_000)
        engine.update(0.1f)
        assertTrue(spawner.enemies.none { it.typeId == JotunnAurochsBoss.Config.typeId })
        assertTrue(spawner.isTestEnemyEnabled(JotunnAurochsBoss.Config.typeId))

        // 4. Otvoríme Test Settings a priamo stlačíme Potvrdiť -> boss sa musí spawnúť znova
        engine.gameState.togglePause()
        engine.gameState.isTestSettingsOpen = true
        engine.confirmTestSettings()

        engine.update(0.1f)
        assertEquals(1, spawner.enemies.count { it.isAlive && it.typeId == JotunnAurochsBoss.Config.typeId })
    }
}
