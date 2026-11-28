package com.example.tetris_game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tetris_game.model.ActivePiece
import com.example.tetris_game.model.TetrisGameState
import com.example.tetris_game.model.TetrominoType
import com.example.tetris_game.ui.components.GameOverDialog
import com.example.tetris_game.ui.components.PauseDialog
import com.example.tetris_game.ui.components.PiecePreviewBox
import com.example.tetris_game.ui.components.TetrisBoardView
import com.example.tetris_game.ui.components.TetrisControls
import com.example.tetris_game.ui.theme.Tetris_gameTheme

@Composable
fun TetrisScreen(
    modifier: Modifier = Modifier,
    viewModel: TetrisViewModel = viewModel()
) {
    val gameState by viewModel.uiState.collectAsState()

    TetrisScreenContent(
        gameState = gameState,
        onMoveLeft = { viewModel.moveLeft() },
        onMoveRight = { viewModel.moveRight() },
        onRotate = { viewModel.rotate() },
        onSoftDrop = { viewModel.softDrop() },
        onHardDrop = { viewModel.hardDrop() },
        onHold = { viewModel.holdPiece() },
        onTogglePause = { viewModel.togglePause() },
        onToggleSound = { viewModel.toggleSound() },
        onRestart = { viewModel.restartGame() },
        modifier = modifier
    )
}

@Composable
fun TetrisScreenContent(
    gameState: TetrisGameState,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onRotate: () -> Unit,
    onSoftDrop: () -> Unit,
    onHardDrop: () -> Unit,
    onHold: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleSound: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0B0B14))
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Game Title
                Text(
                    text = "TETRIS",
                    color = Color(0xFF00E5FF),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp
                )

                // High score badge & actions
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E1E2C))
                            .border(1.dp, Color(0xFFFFEA00), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "🏆 ${gameState.highScore}",
                            color = Color(0xFFFFEA00),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Sound Toggle Button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E1E2C))
                            .clickable { onToggleSound() }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (gameState.isSoundEnabled) "🔊" else "🔇",
                            fontSize = 14.sp
                        )
                    }

                    // Pause Button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E1E2C))
                            .clickable { onTogglePause() }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "⏸",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main Playfield Area (Left info, Board, Right info)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Panel: Hold, Score, Lines
                Column(
                    modifier = Modifier.width(85.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PiecePreviewBox(
                        title = "HOLD",
                        piece = gameState.holdPiece,
                        modifier = Modifier.fillMaxWidth()
                    )

                    StatBox(
                        title = "SCORE",
                        value = gameState.score.toString(),
                        accentColor = Color(0xFF00E5FF)
                    )

                    StatBox(
                        title = "LINES",
                        value = gameState.lines.toString(),
                        accentColor = Color(0xFF00E676)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Center Board
                TetrisBoardView(
                    gameState = gameState,
                    onMoveLeft = onMoveLeft,
                    onMoveRight = onMoveRight,
                    onRotate = onRotate,
                    onSoftDrop = onSoftDrop,
                    onHardDrop = onHardDrop,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Right Panel: Next, Level
                Column(
                    modifier = Modifier.width(85.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PiecePreviewBox(
                        title = "NEXT",
                        piece = gameState.nextPiece,
                        modifier = Modifier.fillMaxWidth()
                    )

                    StatBox(
                        title = "LEVEL",
                        value = gameState.level.toString(),
                        accentColor = Color(0xFFFF9100)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Controls Deck
            TetrisControls(
                onMoveLeft = onMoveLeft,
                onMoveRight = onMoveRight,
                onRotate = onRotate,
                onSoftDrop = onSoftDrop,
                onHardDrop = onHardDrop,
                onHold = onHold
            )
        }

        // Dialog Overlays
        if (gameState.isPaused) {
            PauseDialog(
                onResume = onTogglePause,
                onRestart = onRestart
            )
        }

        if (gameState.isGameOver) {
            GameOverDialog(
                score = gameState.score,
                highScore = gameState.highScore,
                lines = gameState.lines,
                onRestart = onRestart
            )
        }
    }
}

@Composable
private fun StatBox(
    title: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF1E1E2C), shape = RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFF3F3F56), shape = RoundedCornerShape(10.dp))
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = Color(0xFFA0A0C0),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Text(
            text = value,
            color = accentColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TetrisScreenPreview() {
    Tetris_gameTheme {
        TetrisScreenContent(
            gameState = TetrisGameState(
                currentPiece = ActivePiece(TetrominoType.T, x = 4, y = 5),
                nextPiece = TetrominoType.I,
                holdPiece = TetrominoType.L,
                score = 1250,
                highScore = 5400,
                lines = 8,
                level = 1
            ),
            onMoveLeft = {},
            onMoveRight = {},
            onRotate = {},
            onSoftDrop = {},
            onHardDrop = {},
            onHold = {},
            onTogglePause = {},
            onToggleSound = {},
            onRestart = {}
        )
    }
}
