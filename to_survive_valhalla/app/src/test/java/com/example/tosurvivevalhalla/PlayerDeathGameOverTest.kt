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
}
