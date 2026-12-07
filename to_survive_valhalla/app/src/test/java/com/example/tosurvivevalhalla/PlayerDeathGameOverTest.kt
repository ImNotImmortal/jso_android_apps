package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.game.GameState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerDeathGameOverTest {

    @Test
    fun playerIsDeadWhenHpReachesZero() {
        val state = GameState()
        assertEquals(100f, state.player.hp, 0.01f)
        assertFalse(state.player.isDead)

        state.player.takeDamage(100f)
        assertEquals(0f, state.player.hp, 0.01f)
        assertTrue(state.player.isDead)
    }

    @Test
    fun gameStateTriggersGameOverWhenPlayerIsDead() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        assertFalse(state.isGameOver)

        // Hráč dostane smrteľné poškodenie
        state.player.takeDamage(100f)
        assertTrue(state.player.isDead)

        // Pri aktualizácii stavu sa okamžite aktivuje Game Over modal
        state.update(0.01f)
        assertTrue(state.isGameOver)
        assertTrue(state.isPaused)
        assertFalse(state.isLevelUpModalOpen)
    }

    @Test
    fun resetRestoresPlayerHpAndResetsGameOver() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        state.player.takeDamage(100f)
        state.update(0.01f)
        assertTrue(state.isGameOver)

        state.reset()
        assertFalse(state.isGameOver)
        assertFalse(state.isPaused)
        assertEquals(100f, state.player.hp, 0.01f)
        assertFalse(state.player.isDead)
    }

    @Test
    fun playerRegeneratesPointOneHpPerSecondUpToMaxHpAndNotWhenDead() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        assertEquals(0.1f, state.player.hpRegenPerSecond, 0.0001f)

        // Zraníme hráča na 80 HP a simulujeme 10 sekúnd -> +1.0 HP (81.0 HP)
        state.player.takeDamage(20f)
        assertEquals(80f, state.player.hp, 0.001f)

        repeat(20) { state.player.update(0.5f, 0f, 0f) }
        assertEquals(81f, state.player.hp, 0.001f)

        // Pri takmer plnom HP regenerácia nikdy nepresiahne maxHp
        state.player.hp = 99.95f
        state.player.update(1.0f, 0f, 0f)
        assertEquals(100f, state.player.hp, 0.001f)

        // Mŕtvy hráč sa neregeneruje
        state.player.takeDamage(100f)
        assertTrue(state.player.isDead)
        state.player.update(10.0f, 0f, 0f)
        assertEquals(0f, state.player.hp, 0.001f)
        assertTrue(state.player.isDead)

        // Reset obnoví základnú hodnotu hpRegenPerSecond (0.1 HP/s)
        state.player.hpRegenPerSecond = 2.5f
        state.player.reset()
        assertEquals(0.1f, state.player.hpRegenPerSecond, 0.0001f)
    }
}
