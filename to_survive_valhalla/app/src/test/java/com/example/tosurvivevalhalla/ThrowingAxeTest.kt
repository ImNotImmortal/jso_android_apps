package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.equipment.active.throwingaxe.ThrowingAxeState
import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.upgrades.UpgradeManager
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThrowingAxeTest {

    @Test
    fun baseThrowingAxeStartsAtZeroUpgradesWithCorrectInitialStats() {
        val state = GameState()
        val throwingAxe = state.throwingAxe

        assertEquals("throwing_axe", throwingAxe.id)
        assertEquals(0, throwingAxe.totalUpgrades)
        assertEquals(1, throwingAxe.level)
        assertEquals(2, throwingAxe.damage)
        assertEquals(0.33333334f, throwingAxe.shotsPerSecond, 0.01f)
        assertEquals(3.0f, throwingAxe.fireCooldown, 0.05f) // Cooldown 3 sekundy
        assertEquals(1, throwingAxe.axeCount)
        assertEquals(450f, throwingAxe.maxFlyDistance, 0.01f)
        assertEquals(0f, throwingAxe.critChance, 0.01f)
    }

    @Test
    fun throwingAxeFiresEveryThreeSecondsAndTraversesTrajectoryAndReturns() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        state.throwingAxe.isUnlocked = true

        val enemy = WalkingTree(200f, 0f, hp = 10)
        state.enemySpawner.enemies.add(enemy)

        // 1. Pred prekročením cooldownu (3.0s) sa sekera nevystrelí
        state.update(2.9f)
        assertTrue("Throwing axe should not fire before 3.0s cooldown", state.throwingAxe.projectiles.isEmpty())

        // Odstránime náhodne spawnutých nepriateľov, aby sekera cielila deterministicky na testovací cieľ
        state.enemySpawner.enemies.retainAll { it === enemy }

        // 2. Po dosiahnutí 3.0s sa sekera vystrelí v malom časovom kroku
        state.update(0.11f)
        assertEquals("Throwing axe should fire after 3.0s cooldown", 1, state.throwingAxe.projectiles.size)

        val axeProj = state.throwingAxe.projectiles.first()
        assertEquals(ThrowingAxeState.FORWARD, axeProj.state)
        assertEquals(2, axeProj.damage)

        // 3. Sekera letí dopredu a zraní nepriateľa v trajektórii
        repeat(3) { state.update(0.1f) }
        assertTrue("Enemy in trajectory should take damage", enemy.hp < 10)

        // 4. Po preletení maxFlyDistance (450px) prejde sekera do stavu RETURNING
        state.update(0.6f)
        assertEquals(ThrowingAxeState.RETURNING, axeProj.state)

        // 5. Sekera sa vráti k hráčovi a deaktivuje sa
        state.player.x = axeProj.x
        state.player.y = axeProj.y
        state.update(0.1f)
        assertFalse("Throwing axe should be caught and deactivated on returning to player", axeProj.isActive)
    }

    @Test
    fun throwingAxeUpgradesCanBeGeneratedAndApplied() {
        val state = GameState()
        state.throwingAxe.isUnlocked = true

        val options = UpgradeManager.generateOptions(state)
        assertTrue("Options should be generated", options.size == 3)

        val axeOption = options.firstOrNull { it.type == UpgradeType.THROWING_AXE_UPGRADE }
        if (axeOption != null) {
            axeOption.applyUpgrade(state)
            assertEquals(1, state.throwingAxe.totalUpgrades)
        }
    }
}
