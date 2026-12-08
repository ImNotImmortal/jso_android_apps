package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.upgrades.UpgradeManager
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChainLightningTest {

    @Test
    fun baseChainLightningStartsAtZeroUpgradesWithCorrectInitialStats() {
        val state = GameState()
        val chain = state.chainLightning

        assertEquals("chain_lightning", chain.id)
        assertEquals(0, chain.totalUpgrades)
        assertEquals(1, chain.level)
        assertEquals(5, chain.damage)
        assertEquals(0.33333334f, chain.shotsPerSecond, 0.01f)
        assertEquals(3.0f, chain.fireCooldown, 0.05f) // Cooldown 3.0 sekundy
        assertEquals(2, chain.chainCount) // 2 preskoky = 3 ciele
        assertEquals(0.70f, chain.damageDecayFactor, 0.01f) // 30% redukcia poškodenia
        assertEquals(350f, chain.chainRadius, 0.01f)
        assertEquals(1, chain.multicastCount)
    }

    @Test
    fun chainLightningStrikesPrimaryTargetAndChainsWithDamageDecay() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        state.chainLightning.isUnlocked = true

        // Primárny cieľ pri hrdinovi (100 px v osi X, 250 px v osi Y)
        val enemy1 = WalkingTree(100f, 250f, hp = 10)
        // Druhý cieľ v dosahu zreťazenia od enemy1 (200 px od enemy1)
        val enemy2 = WalkingTree(300f, 250f, hp = 10)
        // Tretí cieľ v dosahu zreťazenia od enemy2 (200 px od enemy2)
        val enemy3 = WalkingTree(500f, 250f, hp = 10)

        state.enemySpawner.enemies.add(enemy1)
        state.enemySpawner.enemies.add(enemy2)
        state.enemySpawner.enemies.add(enemy3)

        // 1. Pri prvej aktualizácii sa blesk vystrelí a prepojí všetky 3 ciele
        state.update(0.1f)
        assertTrue("Visual bolt effect should be created", state.chainLightning.boltEffects.isNotEmpty())

        // 2. Primárny cieľ dostal 5 HP poškodenia (10 -> 5 HP)
        assertEquals(5, enemy1.hp)

        // 3. Druhý cieľ dostal zreťazené poškodenie so 30% redukciou (5 * 0.70 = 3 HP poškodenie -> 10 - 3 = 7 HP)
        assertEquals(7, enemy2.hp)

        // 4. Tretí cieľ dostal zreťazené poškodenie so ďalšou 30% redukciou (3.5 * 0.70 = 2 HP poškodenie -> 10 - 2 = 8 HP)
        assertEquals(8, enemy3.hp)
    }

    @Test
    fun chainLightningUpgradesCanBeGeneratedAndApplied() {
        val state = GameState()
        state.chainLightning.isUnlocked = true

        val options = UpgradeManager.generateOptions(state)
        assertTrue("Options should be generated", options.size == 3)

        val option = options.firstOrNull { it.type == UpgradeType.CHAIN_LIGHTNING_UPGRADE }
        if (option != null) {
            option.applyUpgrade(state)
            assertEquals(1, state.chainLightning.totalUpgrades)
        }
    }
}
