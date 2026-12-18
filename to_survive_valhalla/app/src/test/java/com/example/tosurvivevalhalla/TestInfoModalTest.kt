package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.game.GameEngine
import com.example.tosurvivevalhalla.game.ui.MenuLayoutConfig
import com.example.tosurvivevalhalla.game.ui.TestInfoProvider
import com.example.tosurvivevalhalla.language.GameLanguage
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.RunarokBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runestoneconstruct.RunestoneConstruct
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.WalkingTreeBoss
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TestInfoModalTest {

    @Test
    fun pauseModalPlacesTestInfoButtonBetweenTestSettingsAndRestartWithoutOverlap() {
        val btnH = MenuLayoutConfig.PAUSE_BTN_HEIGHT
        assertEquals(112f, btnH, 0.01f)

        // Testovací režim (5 tlačidiel)
        val resumeBottom = MenuLayoutConfig.PAUSE_RESUME_OFFSET_Y + btnH
        val settingsTop = MenuLayoutConfig.PAUSE_TEST_SETTINGS_OFFSET_Y
        val settingsBottom = settingsTop + btnH
        val infoTop = MenuLayoutConfig.PAUSE_TEST_INFO_OFFSET_Y
        val infoBottom = infoTop + btnH
        val restartTop = MenuLayoutConfig.PAUSE_RESTART_TEST_OFFSET_Y
        val restartBottom = restartTop + btnH
        val exitTop = MenuLayoutConfig.PAUSE_EXIT_TEST_OFFSET_Y
        val exitBottom = exitTop + btnH

        assertTrue(resumeBottom < settingsTop)
        assertTrue(settingsBottom < infoTop)
        assertTrue(infoBottom < restartTop)
        assertTrue(restartBottom < exitTop)
        assertTrue(exitBottom < MenuLayoutConfig.PAUSE_CARD_HEIGHT_TEST)

        // Bežný režim (3 tlačidlá)
        val normalRestartTop = MenuLayoutConfig.PAUSE_RESTART_NORMAL_OFFSET_Y
        val normalRestartBottom = normalRestartTop + btnH
        val normalExitTop = MenuLayoutConfig.PAUSE_EXIT_NORMAL_OFFSET_Y
        val normalExitBottom = normalExitTop + btnH

        assertTrue(resumeBottom < normalRestartTop)
        assertTrue(normalRestartBottom < normalExitTop)
        assertTrue(normalExitBottom < MenuLayoutConfig.PAUSE_CARD_HEIGHT_NORMAL)

        val backBottom = MenuLayoutConfig.TEST_INFO_BACK_BTN_OFFSET_Y + MenuLayoutConfig.TEST_INFO_BACK_BTN_HEIGHT
        assertTrue(backBottom < MenuLayoutConfig.TEST_SETTINGS_CARD_HEIGHT)
    }

    @Test
    fun togglePauseAndResetProperlyCloseTestInfoModal() {
        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)
        engine.startTestGame()

        val state = engine.gameState
        assertTrue(state.isTestGameMode)
        assertFalse(state.isTestInfoOpen)

        state.togglePause()
        assertTrue(state.isPaused)

        state.isTestInfoOpen = true
        assertTrue(state.isTestInfoOpen)

        // togglePause najprv zatvorí TEST INFO, pričom hra zostane pauznutá
        state.togglePause()
        assertFalse(state.isTestInfoOpen)
        assertTrue(state.isPaused)

        // reset tiež zatvorí TEST INFO
        state.isTestInfoOpen = true
        state.reset()
        assertFalse(state.isTestInfoOpen)
        assertFalse(state.isPaused)
    }

    @Test
    fun testInfoSnapshotShowsLiveEnemyBossHpDamageAndUpgradedPlayerAttacks() {
        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)
        engine.startTestGame()

        val state = engine.gameState
        state.player.hp = 72.5f
        state.player.level = 6
        state.survivalTimeSeconds = 85f

        // Zaregistrujeme odomknutie nepriateľov na Lvl 1 a zapneme WalkingTree + RunarokBoss
        state.enemySpawner.update(0.5f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 0f, playerLevel = 1)
        state.enemySpawner.toggleTestEnemySpawn(WalkingTree.Config.typeId)
        state.enemySpawner.toggleTestEnemySpawn(RunarokBoss.Config.typeId)

        // Spawne sa RunarokBoss a znížime mu HP, aby sme overili živé HP/MaxHP
        state.enemySpawner.update(0.5f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 85f, playerLevel = 6)
        val liveRunarok = state.enemySpawner.enemies.filterIsInstance<RunarokBoss>().single()
        val runarokMaxHp = liveRunarok.maxHp
        liveRunarok.takeDamage(100)

        // Vylepšíme Luk a odomkneme Ohnivú guľu + zapálenie
        state.bow.properties.damage = 9
        state.bow.properties.arrowCount = 3
        state.bow.properties.totalUpgrades = 3
        state.toggleTestWeapon(UpgradeType.FIREBALL_UPGRADE)
        state.fireball.properties.damage = 7
        state.fireball.properties.isBurnEnabled = true

        val snapshot = TestInfoProvider.buildSnapshot(state)

        // 1. Hráč
        assertEquals(72.5f, snapshot.player.hp, 0.01f)
        assertEquals(100f, snapshot.player.maxHp, 0.01f)
        assertEquals(0.25f, snapshot.player.regenPerSecond, 0.001f)
        assertEquals(6, snapshot.player.level)

        // 2. 6 bežných nepriateľov + 6 bossov so škálovaným a živým HP
        assertEquals(6, snapshot.regularEnemies.size)
        assertEquals(6, snapshot.bossEnemies.size)

        val treeInfo = snapshot.regularEnemies.first { it.typeId == WalkingTree.Config.typeId }
        val expectedTreeHp = state.enemySpawner.getCurrentScaledHp(WalkingTree.Config.typeId, 85f, 6)
        assertEquals(expectedTreeHp, treeInfo.scaledSpawnHp)
        assertTrue(treeInfo.isEnabled)
        assertTrue(treeInfo.hpText.contains(expectedTreeHp.toString()))
        assertTrue(treeInfo.damageText.contains("1"))

        val golemInfo = snapshot.regularEnemies.first { it.typeId == RunestoneConstruct.Config.typeId }
        val expectedGolemHp = state.enemySpawner.getCurrentScaledHp(RunestoneConstruct.Config.typeId, 85f, 6)
        assertEquals(expectedGolemHp, golemInfo.scaledSpawnHp)
        assertEquals(5.0f, golemInfo.contactDamage, 0.01f)

        val runarokInfo = snapshot.bossEnemies.first { it.typeId == RunarokBoss.Config.typeId }
        assertEquals(1, runarokInfo.activeCount)
        assertEquals(runarokMaxHp - 100, runarokInfo.liveCurrentHp)
        assertEquals(runarokMaxHp, runarokInfo.liveMaxHp)
        assertEquals("HP ${runarokMaxHp - 100}/$runarokMaxHp", runarokInfo.hpText)

        val skorgmorInfo = snapshot.bossEnemies.first { it.typeId == WalkingTreeBoss.Config.typeId }
        assertEquals(0, skorgmorInfo.activeCount)
        assertTrue(skorgmorInfo.damageText.contains("Aura:4"))

        // 3. Všetkých 9 útokov hráča s aktuálnymi hodnotami
        assertEquals(9, snapshot.weapons.size)

        val bowInfo = snapshot.weapons.first { it.type == UpgradeType.BOW_UPGRADE }
        assertTrue(bowInfo.isUnlocked)
        assertEquals(9, bowInfo.damage)
        assertEquals(3, bowInfo.totalUpgrades)
        assertEquals(4, bowInfo.level)
        assertTrue(bowInfo.primaryLine.contains("DMG 9"))
        assertTrue(bowInfo.secondaryLine.contains("Šípy:3"))

        val fireballInfo = snapshot.weapons.first { it.type == UpgradeType.FIREBALL_UPGRADE }
        assertTrue(fireballInfo.isUnlocked)
        assertEquals(7, fireballInfo.damage)
        assertTrue(fireballInfo.tertiaryLine.contains("Burn:ON"))

        val swordInfo = snapshot.weapons.first { it.type == UpgradeType.SWORD_UPGRADE }
        assertFalse(swordInfo.isUnlocked)
    }

    @Test
    fun testInfoStringsAreLocalizedForAllLanguages() {
        val prev = LanguageManager.currentLanguage
        try {
            for (lang in listOf(GameLanguage.ENGLISH, GameLanguage.SLOVAK, GameLanguage.CZECH)) {
                LanguageManager.currentLanguage = lang
                assertEquals("TEST INFO", LanguageManager.getString(StringKey.TEST_INFO_BUTTON))
                assertEquals("TEST INFO", LanguageManager.getString(StringKey.TEST_INFO_TITLE))
                assertTrue(LanguageManager.getString(StringKey.TEST_INFO_ENEMIES_LABEL).isNotBlank())
                assertTrue(LanguageManager.getString(StringKey.TEST_INFO_BOSSES_LABEL).isNotBlank())
                assertTrue(LanguageManager.getString(StringKey.TEST_INFO_WEAPONS_LABEL).isNotBlank())
            }
        } finally {
            LanguageManager.currentLanguage = prev
        }
    }
}
