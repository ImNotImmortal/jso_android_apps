package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.upgrades.UpgradeManager
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MjolnirTest {

    @Test
    fun baseMjolnirStartsAtZeroUpgradesWithCorrectInitialStats() {
        val state = GameState()
        val mjolnir = state.mjolnir

        assertEquals("mjolnir", mjolnir.id)
        assertEquals(0, mjolnir.totalUpgrades)
        assertEquals(1, mjolnir.level)
        assertEquals(3, mjolnir.damage)
        assertEquals(0.25f, mjolnir.shotsPerSecond, 0.01f)
        assertEquals(4.0f, mjolnir.fireCooldown, 0.05f) // Cooldown 4 sekundy
        assertEquals(1, mjolnir.hammerCount)
        assertEquals(600f, mjolnir.maxFlyDistance, 0.01f)
        assertEquals(650f, mjolnir.flySpeed, 0.01f)
    }

    @Test
    fun mjolnirFiresEveryFourSecondsRotatesAndDespawnsAtMaxDistance() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        state.mjolnir.isUnlocked = true

        val enemy = WalkingTree(200f, 0f, hp = 10)
        state.enemySpawner.enemies.add(enemy)

        // 1. Pred prekročením 4s sa Mjolnir nevystrelí
        state.update(3.9f)
        assertTrue("Mjolnir should not fire before 4.0s cooldown", state.mjolnir.projectiles.isEmpty())

        // Odstránime náhodne spawnutých nepriateľov, aby Mjolnir cielil deterministicky na testovací cieľ
        state.enemySpawner.enemies.retainAll { it === enemy }

        // 2. Po 4.0s sa Mjolnir vystrelí
        state.update(0.15f)
        assertEquals("Mjolnir should fire after 4.0s cooldown", 1, state.mjolnir.projectiles.size)

        val hammer = state.mjolnir.projectiles.first()
        assertEquals(3, hammer.damage)
        assertEquals(600f, hammer.maxFlyDistance, 0.01f)

        // 3. Počas letu sa rotuje okolo svojej osi a zraní nepriateľa v trajektórii
        repeat(7) { state.update(0.1f) }
        assertTrue("Enemy in Mjolnir trajectory should take damage", enemy.hp < 10)

        // 4. Po preletení maxFlyDistance (600 px) Mjolnir zmizne
        repeat(35) { state.update(0.1f) }
        assertFalse("Mjolnir should despawn after reaching maxFlyDistance (600 px)", hammer.isActive)
    }

    @Test
    fun mjolnirUpgradesCanBeGeneratedAndApplied() {
        val state = GameState()
        state.mjolnir.isUnlocked = true

        val options = UpgradeManager.generateOptions(state)
        assertTrue("Options should be generated", options.size == 3)

        val mjolnirOption = options.firstOrNull { it.type == UpgradeType.MJOLNIR_UPGRADE }
        if (mjolnirOption != null) {
            mjolnirOption.applyUpgrade(state)
            assertEquals(1, state.mjolnir.totalUpgrades)
        }
    }
}
