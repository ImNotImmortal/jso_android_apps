package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.upgrades.UpgradeManager
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FireballTest {

    @Test
    fun baseFireballStartsAtZeroUpgradesWithCorrectInitialStats() {
        val state = GameState()
        val fireball = state.fireball

        assertEquals("fireball", fireball.id)
        assertEquals(0, fireball.totalUpgrades)
        assertEquals(1, fireball.level)
        assertEquals(2, fireball.damage)
        assertEquals(0.50f, fireball.shotsPerSecond, 0.01f)
        assertEquals(2.0f, fireball.fireCooldown, 0.05f) // Cooldown 2.0 sekundy
        assertEquals(1, fireball.fireballCount)
        assertEquals(800f, fireball.fireballSpeed, 0.01f)
        assertFalse(fireball.isBurnEnabled)
    }

    @Test
    fun fireballFiresEveryTwoSecondsPenetratesEnemiesAndDespawnsOffScreen() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        state.fireball.isUnlocked = true

        val enemy1 = WalkingTree(200f, 0f, hp = 10)
        val enemy2 = WalkingTree(400f, 0f, hp = 10)
        state.enemySpawner.enemies.add(enemy1)
        state.enemySpawner.enemies.add(enemy2)

        // 1. Pri prvej aktualizácii sa vystrelí
        state.update(0.1f)
        assertEquals("Fireball should fire at start", 1, state.fireball.projectiles.size)

        val fireballProj = state.fireball.projectiles.first()
        assertEquals(2, fireballProj.damage)

        // 2. Letí dopredu a presekne OBOCH nepriateľov v ceste
        repeat(5) { state.update(0.1f) }
        assertTrue("First enemy should take damage", enemy1.hp < 10)
        assertTrue("Second enemy should take damage due to penetration", enemy2.hp < 10)

        // 3. Pri odletení z obrazovky zmizne (do 1.2s preletí >890 px)
        repeat(10) { state.update(0.1f) }
        assertTrue("Fireball should despawn when flying off-screen", state.fireball.projectiles.isEmpty())
    }

    @Test
    fun fireballIgnitesEnemiesWhenBurnUpgradeIsApplied() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        state.fireball.isUnlocked = true
        state.fireball.isBurnEnabled = true

        val enemy = WalkingTree(200f, 0f, hp = 10)
        state.enemySpawner.enemies.add(enemy)

        state.update(0.1f) // Vystrelí
        repeat(3) { state.update(0.1f) } // Letí a zraní nepriateľa
        val initialHpAfterImpact = enemy.hp
        assertTrue("Enemy takes initial impact damage", initialHpAfterImpact < 10)

        // Tiknutie zapálenia počas 4s (Burn DoT)
        repeat(25) { state.update(0.2f) }
        assertTrue("Enemy should take additional burn DoT damage over time", enemy.hp < initialHpAfterImpact)
    }

    @Test
    fun fireballUpgradesCanBeGeneratedAndApplied() {
        val state = GameState()
        state.fireball.isUnlocked = true

        val options = UpgradeManager.generateOptions(state)
        assertTrue("Options should be generated", options.size == 3)

        val option = options.firstOrNull { it.type == UpgradeType.FIREBALL_UPGRADE }
        if (option != null) {
            option.applyUpgrade(state)
            assertEquals(1, state.fireball.totalUpgrades)
        }
    }
}
