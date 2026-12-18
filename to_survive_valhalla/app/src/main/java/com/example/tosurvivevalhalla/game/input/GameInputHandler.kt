package com.example.tosurvivevalhalla.game.input

import android.view.MotionEvent
import com.example.tosurvivevalhalla.game.GameEngine
import com.example.tosurvivevalhalla.game.ui.MenuLayoutConfig
import com.example.tosurvivevalhalla.language.GameLanguage
import com.example.tosurvivevalhalla.language.LanguageManager

/**
 * Spracováva dotykové udalosti (MotionEvent) pre hlavné menu, dialógové/modalové okná a herný joystick.
 */
class GameInputHandler(private val gameEngine: GameEngine) {

    fun handleTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y
        val gameState = gameEngine.gameState

        val screenWidth = if (gameState.screenWidth > 0) gameState.screenWidth.toFloat() else 1080f
        val screenHeight = if (gameState.screenHeight > 0) gameState.screenHeight.toFloat() else 2400f

        // 1. Ovládanie v Hlavnom Menu (Main Menu)
        if (gameState.isMainMenuOpen) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                // 1. Tlačidlo "ZAČAŤ NOVÚ HRU"
                val startRect = MenuLayoutConfig.getMainMenuStartBtnRect(screenWidth, screenHeight)
                if (startRect.contains(x, y)) {
                    gameEngine.startNewGame()
                    return true
                }

                // 2. Tlačidlo "LEVEL 1"
                val level1Rect = MenuLayoutConfig.getMainMenuLevel1BtnRect(screenWidth, screenHeight)
                if (level1Rect.contains(x, y)) {
                    gameEngine.startLevel1()
                    return true
                }

                // 3. Tlačidlo "TEST HRA"
                val testGameRect = MenuLayoutConfig.getMainMenuTestGameBtnRect(screenWidth, screenHeight)
                if (testGameRect.contains(x, y)) {
                    gameEngine.startTestGame()
                    return true
                }

                // 4. Tlačidlo "UKONČIŤ"
                val exitRect = MenuLayoutConfig.getMainMenuExitBtnRect(screenWidth, screenHeight)
                if (exitRect.contains(x, y)) {
                    gameEngine.onExitApp?.invoke()
                    return true
                }
            }
            return true
        }

        // 1a. Víťazstvo v leveli (Victory Modal)
        if (gameState.isLevelCompleted) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                val replayRect = MenuLayoutConfig.getVictoryReplayBtnRect(screenWidth, screenHeight)
                if (replayRect.contains(x, y)) {
                    gameState.loadLevel(gameState.currentLevel)
                    return true
                }

                val menuRect = MenuLayoutConfig.getVictoryMainMenuBtnRect(screenWidth, screenHeight)
                if (menuRect.contains(x, y)) {
                    gameState.reset()
                    gameState.isMainMenuOpen = true
                    return true
                }
            }
            return true
        }

        // 1b. Reštart po prehre (Game Over)
        if (gameState.isGameOver) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                val retryBtnRect = MenuLayoutConfig.getGameOverRetryBtnRect(screenWidth, screenHeight)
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
                    val cardRect = MenuLayoutConfig.getLevelUpCardRect(i, screenWidth, screenHeight)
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
                    GameLanguage.SYSTEM,
                    GameLanguage.SLOVAK,
                    GameLanguage.CZECH,
                    GameLanguage.ENGLISH
                )

                for (i in 0..3) {
                    val langRect = MenuLayoutConfig.getSettingsLangOptionRect(i, screenWidth, screenHeight)
                    if (langRect.contains(x, y)) {
                        LanguageManager.currentLanguage = languages[i]
                        return true
                    }
                }

                val backRect = MenuLayoutConfig.getSettingsBackBtnRect(screenWidth, screenHeight)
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
                val yesRect = MenuLayoutConfig.getRestartConfirmYesBtnRect(screenWidth, screenHeight)
                if (yesRect.contains(x, y)) {
                    gameState.reset()
                    return true
                }

                val noRect = MenuLayoutConfig.getRestartConfirmNoBtnRect(screenWidth, screenHeight)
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
                val yesRect = MenuLayoutConfig.getMainMenuConfirmYesBtnRect(screenWidth, screenHeight)
                if (yesRect.contains(x, y)) {
                    gameState.reset()
                    gameState.isMainMenuOpen = true
                    return true
                }

                val noRect = MenuLayoutConfig.getMainMenuConfirmNoBtnRect(screenWidth, screenHeight)
                if (noRect.contains(x, y)) {
                    gameState.isMainMenuConfirmOpen = false
                    return true
                }
            }
            return true
        }

        // 1f. Ovládanie v okne Test Settings (výber nepriateľov a útokov/kúziel v režime Test hra)
        if (gameState.isTestSettingsOpen) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                for (i in MenuLayoutConfig.TEST_SETTINGS_ENEMY_IDS.indices) {
                    val tileRect = MenuLayoutConfig.getTestSettingsEnemyTileRect(i, screenWidth, screenHeight)
                    if (tileRect.contains(x, y)) {
                        gameState.enemySpawner.toggleTestEnemySpawn(MenuLayoutConfig.TEST_SETTINGS_ENEMY_IDS[i])
                        return true
                    }
                }

                for (i in MenuLayoutConfig.TEST_SETTINGS_WEAPON_TYPES.indices) {
                    val weaponRect = MenuLayoutConfig.getTestSettingsWeaponTileRect(i, screenWidth, screenHeight)
                    if (weaponRect.contains(x, y)) {
                        gameState.toggleTestWeapon(MenuLayoutConfig.TEST_SETTINGS_WEAPON_TYPES[i])
                        return true
                    }
                }

                val confirmRect = MenuLayoutConfig.getTestSettingsConfirmBtnRect(screenWidth, screenHeight)
                if (confirmRect.contains(x, y)) {
                    gameEngine.confirmTestSettings()
                    return true
                }

                val backRect = MenuLayoutConfig.getTestSettingsBackBtnRect(screenWidth, screenHeight)
                if (backRect.contains(x, y)) {
                    gameState.isTestSettingsOpen = false
                    return true
                }
            }
            return true
        }

        // 1g. Ovládanie v okne Test Info (prehľad aktuálnych HP/DMG nepriateľov a útokov hráča)
        if (gameState.isTestInfoOpen) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                val backRect = MenuLayoutConfig.getTestInfoBackBtnRect(screenWidth, screenHeight)
                if (backRect.contains(x, y)) {
                    gameState.isTestInfoOpen = false
                    return true
                }
            }
            return true
        }

        // 2. Stlačenie tlačidla Pauza v HUD (vpravo hore)
        val hudPauseRect = MenuLayoutConfig.getHudPauseBtnRect(screenWidth)
        if (event.actionMasked == MotionEvent.ACTION_DOWN && hudPauseRect.contains(x, y)) {
            gameState.togglePause()
            return true
        }

        // 3. Modálne okno Pauzy (ak je hra pozastavená)
        if (gameState.isPaused) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                val isTestMode = gameState.isTestGameMode

                // 1. POKRAČOVAŤ (RESUME)
                val resumeRect = MenuLayoutConfig.getPauseResumeBtnRect(screenWidth, screenHeight, isTestMode)
                if (resumeRect.contains(x, y)) {
                    gameState.isPaused = false
                    return true
                }

                // 2. TEST SETTINGS a 3. TEST INFO (len v režime Test hra)
                if (isTestMode) {
                    val testSettingsRect = MenuLayoutConfig.getPauseTestSettingsBtnRect(screenWidth, screenHeight)
                    if (testSettingsRect.contains(x, y)) {
                        gameState.isTestSettingsOpen = true
                        return true
                    }

                    val testInfoRect = MenuLayoutConfig.getPauseTestInfoBtnRect(screenWidth, screenHeight)
                    if (testInfoRect.contains(x, y)) {
                        gameState.isTestInfoOpen = true
                        return true
                    }
                }

                // 3. REŠTART (RESTART)
                val restartRect = MenuLayoutConfig.getPauseRestartBtnRect(screenWidth, screenHeight, isTestMode)
                if (restartRect.contains(x, y)) {
                    gameState.isRestartConfirmOpen = true
                    return true
                }

                // 4. UKONČIŤ HRU (EXIT TO MAIN MENU)
                val exitRect = MenuLayoutConfig.getPauseExitBtnRect(screenWidth, screenHeight, isTestMode)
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
}
