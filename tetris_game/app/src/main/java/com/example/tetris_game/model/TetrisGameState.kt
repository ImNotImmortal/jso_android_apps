package com.example.tetris_game.model

const val BOARD_WIDTH = 10
const val BOARD_HEIGHT = 20

data class TetrisGameState(
    val board: List<List<TetrominoType?>> = List(BOARD_HEIGHT) { List(BOARD_WIDTH) { null } },
    val currentPiece: ActivePiece? = null,
    val ghostY: Int = 0,
    val nextPiece: TetrominoType = TetrominoType.I,
    val upcomingQueue: List<TetrominoType> = emptyList(),
    val holdPiece: TetrominoType? = null,
    val canHold: Boolean = true,
    val score: Int = 0,
    val highScore: Int = 0,
    val lines: Int = 0,
    val level: Int = 1,
    val isGameOver: Boolean = false,
    val isPaused: Boolean = false,
    val isSoundEnabled: Boolean = true,
    val animatingClearedRows: Set<Int> = emptySet()
)
