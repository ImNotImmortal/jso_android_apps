package com.example.tetris_game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.tetris_game.ui.TetrisScreen
import com.example.tetris_game.ui.theme.Tetris_gameTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Tetris_gameTheme {
                TetrisScreen(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
