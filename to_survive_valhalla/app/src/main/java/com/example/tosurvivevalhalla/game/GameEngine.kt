package com.example.tosurvivevalhalla.game

import android.view.MotionEvent

/**
 * Herná logika. Riadi aktualizáciu stavu hry a dotykové vstupy.
 */
class GameEngine {
    val gameState = GameState(isMainMenuOpen = true).apply {
        // Dočasný testovací režim: spawnovať výhradne 1× bossa Alfa Wild Wolf
        enemySpawner.bossOnlyTestMode = false
        enemySpawner.wolfOnlyTestMode = false
        enemySpawner.alphaWolfBossOnlyTestMode = true
    }
    
    // Callback na ukončenie aplikácie (zavolá Activity.finish)
    var onExitApp: (() -> Unit)? = null

    fun update(deltaTime: Float) {
        if (gameState.isMainMenuOpen) return
        gameState.update(deltaTime)
    }

    fun handleTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y

        val screenWidth = if (gameState.screenWidth > 0) gameState.screenWidth.toFloat() else 1080f
        val screenHeight = if (gameState.screenHeight > 0) gameState.screenHeight.toFloat() else 2400f

        // 1. Ovládanie v Hlavnom Menu (Main Menu) – rovnaká priorita ako v GameRenderer
        if (gameState.isMainMenuOpen) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                val startRect = GameRenderer.getMainMenuStartBtnRect(screenWidth, screenHeight)
                if (startRect.contains(x, y)) {
                    gameState.reset()
                    return true
                }
                
                val exitRect = GameRenderer.getMainMenuExitBtnRect(screenWidth, screenHeight)
                if (exitRect.contains(x, y)) {
                    onExitApp?.invoke()
                    return true
                }
            }
            return true
        }

        // 1a. Reštart po prehre (Game Over) - kliknutie na tlačidlo "ZNOVA HRAŤ"
        if (gameState.isGameOver) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                val retryBtnRect = GameRenderer.getGameOverRetryBtnRect(screenWidth, screenHeight)
                if (retryBtnRect.contains(x, y)) {
                    gameState.reset()
                    return true
                }
            }
            return true
        }

        // 1b. Výber vylepšenia v modálnom okne pri Level Up
        if (gameState.isLevelUpModalOpen) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                for (i in gameState.currentUpgradeOptions.indices) {
                    val cardRect = GameRenderer.getLevelUpCardRect(i, screenWidth, screenHeight)
                    if (cardRect.contains(x, y)) {
                        gameState.selectUpgrade(i)
                        return true
                    }
                }
            }
            return true
        }

        // 1c. Ovládanie v okne Nastavení (Settings Modal)
        if (gameState.isSettingsOpen) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                val languages = listOf(
                    com.example.tosurvivevalhalla.language.GameLanguage.SYSTEM,
                    com.example.tosurvivevalhalla.language.GameLanguage.SLOVAK,
                    com.example.tosurvivevalhalla.language.GameLanguage.CZECH,
                    com.example.tosurvivevalhalla.language.GameLanguage.ENGLISH
                )

                for (i in 0..3) {
                    val langRect = GameRenderer.getSettingsLangOptionRect(i, screenWidth, screenHeight)
                    if (langRect.contains(x, y)) {
                        com.example.tosurvivevalhalla.language.LanguageManager.currentLanguage = languages[i]
                        return true
                    }
                }

                val backRect = GameRenderer.getSettingsBackBtnRect(screenWidth, screenHeight)
                if (backRect.contains(x, y)) {
                    gameState.isSettingsOpen = false
                    return true
                }
            }
            return true
        }

        // 1d. Potvrdzovací modal pre Reštart hry (Restart Confirm Modal)
        if (gameState.isRestartConfirmOpen) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                val yesRect = GameRenderer.getRestartConfirmYesBtnRect(screenWidth, screenHeight)
                if (yesRect.contains(x, y)) {
                    gameState.reset()
                    return true
                }

                val noRect = GameRenderer.getRestartConfirmNoBtnRect(screenWidth, screenHeight)
                if (noRect.contains(x, y)) {
                    gameState.isRestartConfirmOpen = false
                    return true
                }
            }
            return true
        }

        // 1e. Potvrdzovací modal pre Ukončenie hry do menu (Main Menu Confirm Modal)
        if (gameState.isMainMenuConfirmOpen) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                val yesRect = GameRenderer.getMainMenuConfirmYesBtnRect(screenWidth, screenHeight)
                if (yesRect.contains(x, y)) {
                    gameState.reset()
                    gameState.isMainMenuOpen = true
                    return true
                }

                val noRect = GameRenderer.getMainMenuConfirmNoBtnRect(screenWidth, screenHeight)
                if (noRect.contains(x, y)) {
                    gameState.isMainMenuConfirmOpen = false
                    return true
                }
            }
            return true
        }

        // 2. Stlačenie tlačidla Pauza v HUD (vpravo hore)
        val hudPauseRect = GameRenderer.getHudPauseBtnRect(screenWidth)
        if (event.actionMasked == MotionEvent.ACTION_DOWN && hudPauseRect.contains(x, y)) {
            gameState.togglePause()
            return true
        }

        // 3. Modálne okno Pauzy (ak je hra pozastavená)
        if (gameState.isPaused) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                // 1. POKRAČOVAŤ (RESUME)
                val resumeRect = GameRenderer.getPauseResumeBtnRect(screenWidth, screenHeight)
                if (resumeRect.contains(x, y)) {
                    gameState.isPaused = false
                    return true
                }

                // 2. REŠTART (RESTART) -> Otvorí potvrdzovací modal na reštart
                val restartRect = GameRenderer.getPauseRestartBtnRect(screenWidth, screenHeight)
                if (restartRect.contains(x, y)) {
                    gameState.isRestartConfirmOpen = true
                    return true
                }

                // 3. UKONČIŤ HRU (EXIT TO MAIN MENU) -> Otvorí potvrdzovací modal na návrat do menu
                val exitRect = GameRenderer.getPauseExitBtnRect(screenWidth, screenHeight)
                if (exitRect.contains(x, y)) {
                    gameState.isMainMenuConfirmOpen = true
                    return true
                }
            }
            return true
        }

        // 4. Bežné ovládanie (Joystick)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                gameState.joystick.onTouchDown(x, y)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                gameState.joystick.onTouchMove(x, y)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_UP -> {
                gameState.joystick.onTouchUp()
                return true
            }
        }
        return false
    }

    fun pause() {
        if (!gameState.isMainMenuOpen && !gameState.isGameOver) {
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
