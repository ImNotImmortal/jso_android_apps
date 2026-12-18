package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.upgrades.UpgradeManager
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BowUpgradeTest {

    @Test
    fun baseBowStartsAtZeroUpgradesWithInitialStats() {
        val state = GameState()
        val bow = state.bow

        assertEquals(0, bow.totalUpgrades)
        assertEquals(1, bow.level)
        assertEquals(1.5f, bow.shotsPerSecond, 0.01f)
        assertEquals(2, bow.damage)
        assertEquals(1, bow.arrowCount)
        assertEquals(0, bow.pierceCount)
        assertEquals(0f, bow.critChance, 0.01f)
        assertEquals(1, bow.burstCount)
        assertEquals(0, bow.ricochetCount)
    }

    @Test
    fun playerLevelUpTriggersUpgradeModalWithThreeAttributeOptions() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }

        // Pridanie dostatku XP pre level up
        state.player.addXp(5)
        assertEquals(2, state.player.level)
        assertEquals(1, state.player.pendingLevelUps)

        // Aktualizácia hry otvorí modal a pozastaví hru
        state.update(0.1f)
        assertTrue("Level up modal should be open", state.isLevelUpModalOpen)
        assertTrue("Game should be paused during level up modal", state.isPaused)
        assertEquals(3, state.currentUpgradeOptions.size)

        // Všetky 3 ponuky pre zatiaľ ne-maxované zbrane by mali byť vylepšenia zbraní
        assertTrue(state.currentUpgradeOptions.all { it.type != UpgradeType.HEAL_FALLBACK })
    }

    @Test
    fun selectingAttributeUpgradeIncrementsTotalUpgradesAndResumesGame() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }

        state.player.addXp(5)
        state.update(0.1f)

        assertEquals(0, state.bow.totalUpgrades)

        // Hráč vyberie jedno z ponúknutých vylepšení
        state.selectUpgrade(0)

        assertFalse("Level up modal should close after selection", state.isLevelUpModalOpen)
        assertFalse("Game should resume after selection", state.isPaused)
        val totalUnlocked = listOf(state.bow, state.throwingAxe, state.sword, state.flameSpheres, state.mjolnir, state.fallingAxe, state.fireball, state.chainLightning, state.thunderstrike).count { it.isUnlocked }
        val totalUpgradesSum = state.bow.totalUpgrades + state.throwingAxe.totalUpgrades + state.sword.totalUpgrades + state.flameSpheres.totalUpgrades + state.mjolnir.totalUpgrades + state.fallingAxe.totalUpgrades + state.fireball.totalUpgrades + state.chainLightning.totalUpgrades + state.thunderstrike.totalUpgrades
        assertTrue("Either a weapon was upgraded or a new weapon was unlocked", totalUpgradesSum == 1 || totalUnlocked == 2)
    }

    @Test
    fun applyingSevenUpgradesReachesMaxWeaponUpgrades() {
        val state = GameState()

        // Postupné uplatnenie 7 vylepšení vlastností luku (každé aplikuje 3 zlepšenia naraz)
        repeat(7) {
            val options = com.example.tosurvivevalhalla.equipment.active.bow.BowUpgrades.getAvailableUpgrades(state)
            assertEquals(1, options.size)
            assertEquals(3, options.first().effects.size)
            options.first().applyUpgrade(state)
        }

        assertEquals(7, state.bow.totalUpgrades)
        assertEquals(8, state.bow.level)
        assertTrue(com.example.tosurvivevalhalla.equipment.active.bow.BowUpgrades.getAvailableUpgrades(state).isEmpty())
    }

    @Test
    fun maxedWeaponsWithSevenUpgradesOffersHealOptionAndRestoresHp() {
        val state = GameState()
        state.bow.isUnlocked = true; state.bow.totalUpgrades = 7
        state.throwingAxe.isUnlocked = true; state.throwingAxe.totalUpgrades = 7
        state.sword.isUnlocked = true; state.sword.totalUpgrades = 7
        state.flameSpheres.isUnlocked = true; state.flameSpheres.totalUpgrades = 7
        state.mjolnir.isUnlocked = true; state.mjolnir.totalUpgrades = 7
        state.fallingAxe.isUnlocked = true; state.fallingAxe.totalUpgrades = 7
        state.fireball.isUnlocked = true; state.fireball.totalUpgrades = 7
        state.chainLightning.isUnlocked = true; state.chainLightning.totalUpgrades = 7
        state.thunderstrike.isUnlocked = true; state.thunderstrike.totalUpgrades = 7

        // Hráč má ubraté zdravie
        state.player.hp = 50f
        assertEquals(100f, state.player.maxHp, 0.01f)

        val options = UpgradeManager.generateOptions(state)
        assertEquals(3, options.size)
        assertTrue("All options should be heal fallback when all weapons are maxed out", options.all { it.type == UpgradeType.HEAL_FALLBACK })

        // Aplikujeme ozdravenie (+30 HP)
        options[0].applyUpgrade(state)
        assertEquals(80f, state.player.hp, 0.01f)

        // Aplikujeme ozdravenie opäť - nesmie presiahnuť 100 HP
        options[0].applyUpgrade(state)
        assertEquals(100f, state.player.hp, 0.01f)
    }

    @Test
    fun ricochetAndBurstUpgradesCanBeAppliedAndFired() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }

        state.bow.burstCount = 2
        state.bow.ricochetCount = 1

        // Pridáme dvoch nepriateľov v dosahu
        val enemy1 = com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree(100f, 0f, hp = 2)
        val enemy2 = com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree(200f, 0f, hp = 2)
        state.enemySpawner.enemies.add(enemy1)
        state.enemySpawner.enemies.add(enemy2)

        // Prvý update odpáli prvá dávka v sérii
        state.update(0.7f) // Prekročí fireCooldown
        assertTrue("Arrows should be created for burst firing", state.bow.arrows.isNotEmpty())

        val arrow = state.bow.arrows.first()
        assertEquals(1, arrow.ricochetCount)
    }

    @Test
    fun ricochetDoesNotTargetEnemiesBeyondRicochetRadius() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }

        state.bow.ricochetCount = 1
        state.bow.ricochetRadius = 550f

        // Prvý nepriateľ blízko (100 px), druhý nepriateľ veľmi ďaleko v osi Y (1300 px > 550 px)
        val nearEnemy = com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree(100f, 0f, hp = 100)
        val farEnemy = com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree(0f, 1300f, hp = 100)
        state.enemySpawner.enemies.add(nearEnemy)
        state.enemySpawner.enemies.add(farEnemy)

        // Odsimulujeme 1.5 sekundy v malých časových krokoch (0.05s) pre presnú kolíziu
        repeat(30) { state.update(0.05f) }

        // Šíp zasiahol nearEnemy, no neodrazil sa na farEnemy (pretože 1300 px > 550 px)
        assertTrue("Near enemy took impact damage", nearEnemy.hp < 100)
        assertEquals("Far enemy took no damage because it was beyond ricochet radius", 100, farEnemy.hp)
    }

    @Test
    fun damageNumbersAreGeneratedOnHitWithCritHighlighting() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }

        val enemy = com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree(100f, 0f, hp = 10)
        state.enemySpawner.enemies.add(enemy)

        // Test bežného zásahu (damage = 1, non-crit)
        state.bow.critChance = 0f
        state.bow.damage = 1
        state.update(0.7f) // Výstrel

        // Posun šípu na nepriateľa
        val arrow1 = state.bow.arrows.first()
        arrow1.x = 100f
        arrow1.y = 0f
        state.update(0.01f)

        assertEquals("Normal damage text should be created", 1, state.damageTexts.size)
        val normalText = state.damageTexts.first()
        assertEquals(1, normalText.damageAmount)
        assertFalse("Normal hit should not be critical", normalText.isCrit)

        // Test kritického zásahu (damage = 2 * 2 = 4, crit = 100%)
        state.damageTexts.clear()
        state.bow.critChance = 1.0f
        state.bow.damage = 2
        state.bow.arrows.clear()
        state.update(0.7f) // Výstrel

        val arrow2 = state.bow.arrows.first()
        arrow2.x = 100f
        arrow2.y = 0f
        state.update(0.01f)

        assertEquals("Crit damage text should be created", 1, state.damageTexts.size)
        val critText = state.damageTexts.first()
        assertEquals(4, critText.damageAmount)
        assertTrue("Hit with 100% crit chance should be critical", critText.isCrit)
    }

    @Test
    fun languageSwitchingUpdatesTextsInstantlyAcrossEntireGame() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }

        // Test angličtiny (English ako kódový základ)
        com.example.tosurvivevalhalla.language.LanguageManager.currentLanguage = com.example.tosurvivevalhalla.language.GameLanguage.ENGLISH
        assertEquals("PAUSE", com.example.tosurvivevalhalla.language.LanguageManager.getString(com.example.tosurvivevalhalla.language.StringKey.PAUSE_TITLE))
        assertEquals("SETTINGS", com.example.tosurvivevalhalla.language.LanguageManager.getString(com.example.tosurvivevalhalla.language.StringKey.SETTINGS_BUTTON))

        state.player.addXp(5)
        state.update(0.1f)
        val englishOptionTitle = state.currentUpgradeOptions[0].title
        assertTrue("Upgrade option title should be in English", englishOptionTitle.isNotEmpty())

        // Okamžitá zmena na Slovenčinu
        com.example.tosurvivevalhalla.language.LanguageManager.currentLanguage = com.example.tosurvivevalhalla.language.GameLanguage.SLOVAK
        assertEquals("PAUZA", com.example.tosurvivevalhalla.language.LanguageManager.getString(com.example.tosurvivevalhalla.language.StringKey.PAUSE_TITLE))
        assertEquals("NASTAVENIA", com.example.tosurvivevalhalla.language.LanguageManager.getString(com.example.tosurvivevalhalla.language.StringKey.SETTINGS_BUTTON))

        // Okamžitá zmena na Češtinu
        com.example.tosurvivevalhalla.language.LanguageManager.currentLanguage = com.example.tosurvivevalhalla.language.GameLanguage.CZECH
        assertEquals("PAUZA", com.example.tosurvivevalhalla.language.LanguageManager.getString(com.example.tosurvivevalhalla.language.StringKey.PAUSE_TITLE))
        assertEquals("NASTAVENÍ", com.example.tosurvivevalhalla.language.LanguageManager.getString(com.example.tosurvivevalhalla.language.StringKey.SETTINGS_BUTTON))
    }

    @Test
    fun restartConfirmationModalResetsGameStateOnConfirmation() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }

        // Hráč odohral čas a dostal zranenie
        state.survivalTimeSeconds = 45f
        state.player.hp = 30f
        state.isPaused = true

        // Otvorenie potvrdzujúceho okna pre reštart
        state.isRestartConfirmOpen = true
        assertTrue("Restart confirm dialog should be open", state.isRestartConfirmOpen)

        // Potvrdenie reštartu vyresetuje stav hry
        state.reset()
        assertFalse("Game should not be paused after reset", state.isPaused)
        assertFalse("Restart confirm dialog should close after reset", state.isRestartConfirmOpen)
        assertEquals(100f, state.player.hp, 0.01f)
        assertEquals(0f, state.survivalTimeSeconds, 0.01f)
    }
}
