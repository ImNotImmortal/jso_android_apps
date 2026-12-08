package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemySpawner
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.equipment.active.bow.Arrow
import com.example.tosurvivevalhalla.game.GameState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class InfiniteWorldTest {

    @Test
    fun playerCanMoveBeyondScreenBoundsInAnyDirection() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }

        // Pohyb ďaleko doprava a nadol (za pôvodnú šírku a výšku obrazovky)
        state.joystick.moveX = 1f
        state.joystick.moveY = 1f
        repeat(400) {
            state.player.update(0.05f, state.joystick.moveX, state.joystick.moveY)
        }
        assertTrue("Player X should exceed screenWidth", state.player.x > 5000f)
        assertTrue("Player Y should exceed screenHeight", state.player.y > 5000f)

        // Pohyb ďaleko do záporných súradníc
        state.player.reset()
        repeat(400) {
            state.player.update(0.05f, -1f, -1f)
        }
        assertTrue("Player X should reach large negative values", state.player.x < -5000f)
        assertTrue("Player Y should reach large negative values", state.player.y < -5000f)
    }

    @Test
    fun cameraCentersOnPlayerPosition() {
        val state = GameState().apply {
            screenWidth = 1000
            screenHeight = 2000
            player.x = 3500f
            player.y = -4200f
        }

        assertEquals(3000f, state.cameraX, 0.01f)
        assertEquals(-5200f, state.cameraY, 0.01f)
    }

    @Test
    fun enemySpawnerSpawnsNearMovedPlayerAndRelocatesFarEnemies() {
        val spawner = EnemySpawner()
        val playerX = 10_000f
        val playerY = -8_000f
        val screenW = 1080
        val screenH = 2400

        // Pridáme nepriateľa veľmi ďaleko pri (0, 0)
        val farEnemy = WalkingTree(x = 0f, y = 0f)
        spawner.enemies.add(farEnemy)

        // Vyvoláme spawn aj aktualizáciu
        spawner.update(1.1f, playerX, playerY, 40f, screenW, screenH)

        assertTrue("A new enemy should have spawned", spawner.enemies.size >= 2)
        for (enemy in spawner.enemies) {
            val dx = abs(enemy.x - playerX)
            val dy = abs(enemy.y - playerY)
            assertTrue(
                "Enemy should be near player's viewport (dx=$dx, dy=$dy)",
                dx <= screenW / 2f + 200f && dy <= screenH / 2f + 200f
            )
        }
    }

    @Test
    fun arrowLivesNearFarPlayerAndDespawnsOutsidePlayerViewport() {
        val playerX = 20_000f
        val playerY = -15_000f
        val screenW = 1080
        val screenH = 2400

        val arrow = Arrow(x = playerX, y = playerY, dirX = 1f, dirY = 0f)

        // Po krátkom lete ostáva šíp aktívny aj ďaleko od (0, 0)
        arrow.update(0.1f, playerX, playerY, screenW, screenH)
        assertTrue("Arrow should remain active inside player's viewport", arrow.isActive)

        // Po dlhšom lete mimo výhľad hráča šíp zmizne
        arrow.update(2.0f, playerX, playerY, screenW, screenH)
        assertFalse("Arrow should despawn after leaving player's viewport", arrow.isActive)
    }

    @Test
    fun farXpOrbsDespawnAndAccumulateInCounter() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
            player.x = 0f
            player.y = 0f
            orbDespawnDistance = 2500f
        }

        val nearOrb = com.example.tosurvivevalhalla.progression.XpOrb(500f, 500f)
        val farOrb1 = com.example.tosurvivevalhalla.progression.XpOrb(3000f, 0f)
        val farOrb2 = com.example.tosurvivevalhalla.progression.XpOrb(-2000f, -2000f) // sqrt(2000^2 + 2000^2) = ~2828 > 2500

        state.xpOrbs.add(nearOrb)
        state.xpOrbs.add(farOrb1)
        state.xpOrbs.add(farOrb2)

        state.update(0.1f)

        assertEquals("Far XP Orbs should be despawned, leaving only near orb", 1, state.xpOrbs.size)
        assertTrue("Near orb should remain in active list", state.xpOrbs.contains(nearOrb))
        assertEquals("Cleaned up XP should be accumulated in counter", 2, state.accumulatedDespawnedXp)

        // Overenie resetu
        state.reset()
        assertEquals("Accumulated despawned XP counter should reset", 0, state.accumulatedDespawnedXp)
    }
}
