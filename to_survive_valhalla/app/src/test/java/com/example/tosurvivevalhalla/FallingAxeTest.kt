package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.upgrades.UpgradeManager
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FallingAxeTest {

    @Test
    fun baseFallingAxeStartsAtZeroUpgradesWithCorrectInitialStats() {
        val state = GameState()
        val fallingAxe = state.fallingAxe

        assertEquals("falling_axe", fallingAxe.id)
        assertEquals(0, fallingAxe.totalUpgrades)
        assertEquals(1, fallingAxe.level)
        assertEquals(3, fallingAxe.damage)
        assertEquals(0.40f, fallingAxe.shotsPerSecond, 0.01f)
        assertEquals(2.5f, fallingAxe.fireCooldown, 0.05f) // Cooldown 2.5 sekundy
        assertEquals(1, fallingAxe.axeCount)
        assertEquals(0, fallingAxe.pierceCount)
    }

    @Test
    fun fallingAxeLaunchesUpwardsFallsAndDespawnsOnEnemyHit() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        state.fallingAxe.isUnlocked = true

        // Nepriateľ umiestnený pred hrdinom v trajektórii
        val enemy = WalkingTree(20f, -180f, hp = 10)
        state.enemySpawner.enemies.add(enemy)

        // 1. Pri prvej aktualizácii sa sekera vyhodí nahor
        state.update(0.1f)
        assertEquals("Falling axe should launch at game start", 1, state.fallingAxe.projectiles.size)

        val axe = state.fallingAxe.projectiles.first()
        assertEquals(3, axe.damage)

        // 2. Počas letu/pádu zasiahne nepriateľa a IHNEĎ ZMIZNE (despawn na hit bez penetrácie)
        repeat(8) { state.update(0.05f) }
        assertTrue("Enemy should take damage from falling axe", enemy.hp < 10)
        assertTrue("Falling axe should despawn on enemy hit", state.fallingAxe.projectiles.isEmpty())
    }

    @Test
    fun fallingAxePenetratesEnemiesWithPierceUpgrade() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        state.fallingAxe.isUnlocked = true

        // Vylepšíme penetráciu (sekera prejde cez +1 dodatočného nepriateľa)
        state.fallingAxe.pierceCount = 1

        val enemy1 = WalkingTree(0f, -180f, hp = 10)
        val enemy2 = WalkingTree(0f, -120f, hp = 10)
        state.enemySpawner.enemies.add(enemy1)
        state.enemySpawner.enemies.add(enemy2)

        state.update(0.1f)
        repeat(12) { state.update(0.05f) }

        assertTrue("First enemy should take damage", enemy1.hp < 10)
        assertTrue("Second enemy should take damage due to penetration", enemy2.hp < 10)
    }

    @Test
    fun fallingAxeDespawnsWhenFallingOffScreen() {
        val state = GameState()
        state.fallingAxe.isUnlocked = true

        // Žiadni nepriatelia v okolí
        state.update(0.1f) // Vyhodí sekeru
        assertEquals(1, state.fallingAxe.projectiles.size)

        // Odsimulujeme dlhší pád (1.8 sekundy), kedy sekera padne hlboko pod hrdinu
        repeat(20) { state.update(0.1f) }
        assertTrue("Falling axe should despawn when falling off-screen", state.fallingAxe.projectiles.isEmpty())
    }

    @Test
    fun fallingAxeUpgradesCanBeGeneratedAndApplied() {
        val state = GameState()
        state.fallingAxe.isUnlocked = true

        val options = UpgradeManager.generateOptions(state)
        assertTrue("Options should be generated", options.size == 3)

        val option = options.firstOrNull { it.type == UpgradeType.FALLING_AXE_UPGRADE }
        if (option != null) {
            option.applyUpgrade(state)
            assertEquals(1, state.fallingAxe.totalUpgrades)
        }
    }
}
