package com.example.tosurvivevalhalla.game

import android.view.MotionEvent
import com.example.tosurvivevalhalla.game.input.GameInputHandler
import com.example.tosurvivevalhalla.levels.GameLevel
import com.example.tosurvivevalhalla.levels.LevelRegistry

/**
 * Herná logika. Riadi spúšťanie levelov, aktualizáciu stavu hry a dotykové vstupy.
 */
class GameEngine {
    val gameState = GameState(
        isMainMenuOpen = true,
        initialLevel = LevelRegistry.defaultLevel
    )

    private val inputHandler = GameInputHandler(this)

    // Callback na ukončenie aplikácie (zavolá Activity.finish)
    var onExitApp: (() -> Unit)? = null

    // Tlačidlo "Začať novú hru" je v hlavnom menu ponechané, ale znefunkčnené
    var isStartNewGameEnabled: Boolean = false

    fun startLevel(level: GameLevel) {
        gameState.loadLevel(level)
    }

    fun startNewGame(): Boolean {
        if (!isStartNewGameEnabled) return false
        startLevel(LevelRegistry.defaultLevel)
        return true
    }

    fun startLevel1() {
        startLevel(LevelRegistry.level1)
    }

    fun startTestGame() {
        startLevel(LevelRegistry.testingLevel)
    }

    fun confirmTestSettings() {
        gameState.enemySpawner.refreshEnabledTestBossSpawns()
        gameState.isTestSettingsOpen = false
        gameState.isPaused = false
    }

    fun update(deltaTime: Float) {
        if (gameState.isMainMenuOpen) return
        gameState.update(deltaTime)
    }

    fun handleTouchEvent(event: MotionEvent): Boolean {
        return inputHandler.handleTouchEvent(event)
    }

    fun pause() {
        if (!gameState.isMainMenuOpen && !gameState.isGameOver && !gameState.isLevelCompleted) {
            gameState.isPaused = true
        }
    }

    fun resume() {
        // Pri minimalizácii a návrate ostáva hra pauznutá a zobrazuje sa modal na pokračovanie
    }

    fun setScreenSize(width: Int, height: Int) {
        gameState.screenWidth = width
        gameState.screenHeight = height
    }
}
