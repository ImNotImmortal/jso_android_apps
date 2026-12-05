package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.game.GameEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MainMenuBehaviorTest {

    @Test
    fun gameDoesNotRunSpawnOrKillPlayerWhileMainMenuIsOpen() {
        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)

        assertTrue(engine.gameState.isMainMenuOpen)

        // Simulujeme 30 sekúnd na hlavnom menu
        repeat(600) {
            engine.update(0.05f)
        }

        assertEquals(0f, engine.gameState.survivalTimeSeconds, 0.0001f)
        assertTrue(engine.gameState.enemySpawner.enemies.isEmpty())
        assertEquals(engine.gameState.player.maxHp, engine.gameState.player.hp, 0.001f)
        assertFalse(engine.gameState.isGameOver)
    }

    @Test
    fun startingNewGameClosesMainMenuAndStartsSimulation() {
        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)

        // Kliknutie na "Začať novú hru" volá reset()
        engine.gameState.reset()
        assertFalse(engine.gameState.isMainMenuOpen)

        repeat(20) {
            engine.update(0.05f)
        }

        assertTrue(engine.gameState.survivalTimeSeconds >= 0.99f)
        assertTrue(engine.gameState.enemySpawner.enemies.isNotEmpty())
    }
}
