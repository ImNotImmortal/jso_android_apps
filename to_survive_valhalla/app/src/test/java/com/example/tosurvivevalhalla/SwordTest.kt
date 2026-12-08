package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.upgrades.UpgradeManager
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SwordTest {

    @Test
    fun baseSwordStartsAtZeroUpgradesWithCorrectInitialStats() {
        val state = GameState()
        val sword = state.sword

        assertEquals("sword", sword.id)
        assertEquals(0, sword.totalUpgrades)
        assertEquals(1, sword.level)
        assertEquals(2, sword.damage)
        assertEquals(0.5f, sword.shotsPerSecond, 0.01f)
        assertEquals(2.0f, sword.fireCooldown, 0.05f) // Cooldown 2 sekundy
        assertEquals(160f, sword.slashRadius, 0.01f)
        assertEquals(85f, sword.slashArcAngle, 0.01f)
        assertEquals(1, sword.swordCount)
    }

    @Test
    fun swordSlashesEveryTwoSecondsAndDamagesAllEnemiesInArc() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        state.sword.isUnlocked = true

        // Nepriateľ vo výseku (100 px pred hrdinom)
        val enemyInArc = WalkingTree(100f, 0f, hp = 10)
        // Nepriateľ za hrdinom (mimo dosahu ostatných zbraní)
        val enemyBehind = WalkingTree(0f, -1000f, hp = 10)

        state.enemySpawner.enemies.add(enemyInArc)
        state.enemySpawner.enemies.add(enemyBehind)

        // Hráč sa pozerá doprava
        state.sword.lastFacingDirX = 1f
        state.sword.lastFacingDirY = 0f

        // 1. Pred prekročením 2s sa neseká
        state.update(1.9f)
        assertTrue("Sword should not slash before 2.0s cooldown", state.sword.slashEffects.isEmpty())

        // 2. Po 2.0s sa vykoná seknutie v radiuse 160 px
        state.update(0.11f) // Prekročí 2.0s
        assertTrue("Visual slash effect should be created", state.sword.slashEffects.isNotEmpty())

        // 3. Nepriateľ vo výseku dostal poškodenie 2 HP (10 -> 8)
        assertTrue("Enemy in arc should take 2 HP damage", enemyInArc.hp < 10)

        // Nepriateľ za chrbtom nedostal poškodenie
        assertEquals("Enemy behind player should NOT take damage", 10, enemyBehind.hp)
    }

    @Test
    fun swordUpgradesCanBeGeneratedAndApplied() {
        val state = GameState()
        state.sword.isUnlocked = true

        val options = UpgradeManager.generateOptions(state)
        assertTrue("Options should be generated", options.size == 3)

        val swordOption = options.firstOrNull { it.type == UpgradeType.SWORD_UPGRADE }
        if (swordOption != null) {
            swordOption.applyUpgrade(state)
            assertEquals(1, state.sword.totalUpgrades)
        }
    }
}
