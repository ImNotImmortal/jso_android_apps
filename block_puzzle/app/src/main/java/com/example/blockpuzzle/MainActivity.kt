package com.example.blockpuzzle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.blockpuzzle.ui.BlockPuzzleGameScreen
import com.example.blockpuzzle.ui.MainMenuScreen
import com.example.blockpuzzle.ui.theme.BlockPuzzleTheme
import com.example.blockpuzzle.viewmodel.GameViewModel

enum class Screen {
    MAIN_MENU,
    GAME
}

class MainActivity : ComponentActivity() {

    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BlockPuzzleTheme {
                val state by gameViewModel.uiState.collectAsState()
                var currentScreen by remember { mutableStateOf(Screen.MAIN_MENU) }

                when (currentScreen) {
                    Screen.MAIN_MENU -> {
                        MainMenuScreen(
                            hasSavedGame = state.hasSavedGame,
                            highScore = state.highScore,
                            onContinueClick = {
                                currentScreen = Screen.GAME
                            },
                            onNewGameClick = {
                                gameViewModel.restartGame()
                                currentScreen = Screen.GAME
                            },
                            onExitClick = {
                                finish()
                            }
                        )
                    }
                    Screen.GAME -> {
                        BlockPuzzleGameScreen(
                            gameViewModel = gameViewModel,
                            onBackToMenu = {
                                currentScreen = Screen.MAIN_MENU
                            }
                        )
                    }
                }
            }
        }
    }
}
