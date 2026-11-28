package com.example.tetris_game.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tetris_game.model.ActivePiece
import com.example.tetris_game.model.BOARD_HEIGHT
import com.example.tetris_game.model.BOARD_WIDTH
import com.example.tetris_game.model.TetrisGameState
import com.example.tetris_game.model.TetrominoType
import com.example.tetris_game.util.AudioEffects
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TetrisViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("tetris_prefs", Context.MODE_PRIVATE)
    private val audioEffects = AudioEffects()

    private val _uiState = MutableStateFlow(TetrisGameState())
    val uiState: StateFlow<TetrisGameState> = _uiState.asStateFlow()

    private var gameLoopJob: Job? = null
    private var bag: MutableList<TetrominoType> = mutableListOf()

    init {
        val savedHighScore = prefs.getInt("high_score", 0)
        _uiState.update { it.copy(highScore = savedHighScore) }
        restartGame()
    }

    fun restartGame() {
        gameLoopJob?.cancel()
        bag.clear()
        val queue = generateUpcomingQueue()
        val firstPiece = queue.removeAt(0)
        val nextPiece = queue.removeAt(0)

        val initialPiece = ActivePiece(type = firstPiece, x = 4, y = 0)
        val emptyBoard = List(BOARD_HEIGHT) { List<TetrominoType?>(BOARD_WIDTH) { null } }
        val initialGhostY = calculateGhostY(initialPiece, emptyBoard)

        _uiState.update {
            TetrisGameState(
                board = emptyBoard,
                currentPiece = initialPiece,
                ghostY = initialGhostY,
                nextPiece = nextPiece,
                upcomingQueue = queue,
                holdPiece = null,
                canHold = true,
                score = 0,
                highScore = it.highScore,
                lines = 0,
                level = 1,
                isGameOver = false,
                isPaused = false,
                isSoundEnabled = it.isSoundEnabled
            )
        }

        startGameLoop()
    }

    private fun startGameLoop() {
        gameLoopJob = viewModelScope.launch {
            while (true) {
                val state = _uiState.value
                val dropInterval = maxOf(80L, 800L - (state.level - 1) * 65L)
                delay(dropInterval)

                val currentState = _uiState.value
                if (!currentState.isGameOver && !currentState.isPaused && currentState.currentPiece != null) {
                    tickGravity()
                }
            }
        }
    }

    private fun tickGravity() {
        val state = _uiState.value
        val piece = state.currentPiece ?: return

        if (isValidPosition(piece, state.board, piece.x, piece.y + 1, piece.rotation)) {
            val movedPiece = piece.copy(y = piece.y + 1)
            _uiState.update {
                it.copy(
                    currentPiece = movedPiece,
                    ghostY = calculateGhostY(movedPiece, it.board)
                )
            }
        } else {
            lockPiece(piece)
        }
    }

    fun moveLeft() {
        val state = _uiState.value
        if (state.isGameOver || state.isPaused) return
        val piece = state.currentPiece ?: return

        if (isValidPosition(piece, state.board, piece.x - 1, piece.y, piece.rotation)) {
            val moved = piece.copy(x = piece.x - 1)
            audioEffects.playMoveSound(state.isSoundEnabled)
            _uiState.update {
                it.copy(
                    currentPiece = moved,
                    ghostY = calculateGhostY(moved, it.board)
                )
            }
        }
    }

    fun moveRight() {
        val state = _uiState.value
        if (state.isGameOver || state.isPaused) return
        val piece = state.currentPiece ?: return

        if (isValidPosition(piece, state.board, piece.x + 1, piece.y, piece.rotation)) {
            val moved = piece.copy(x = piece.x + 1)
            audioEffects.playMoveSound(state.isSoundEnabled)
            _uiState.update {
                it.copy(
                    currentPiece = moved,
                    ghostY = calculateGhostY(moved, it.board)
                )
            }
        }
    }

    fun rotate() {
        val state = _uiState.value
        if (state.isGameOver || state.isPaused) return
        val piece = state.currentPiece ?: return
        val targetRotation = (piece.rotation + 1) % 4

        val kickOffsets = listOf(
            Pair(0, 0), Pair(-1, 0), Pair(1, 0),
            Pair(-2, 0), Pair(2, 0), Pair(0, -1),
            Pair(-1, -1), Pair(1, -1)
        )

        for ((kickX, kickY) in kickOffsets) {
            val newX = piece.x + kickX
            val newY = piece.y + kickY
            if (isValidPosition(piece, state.board, newX, newY, targetRotation)) {
                val rotated = piece.copy(x = newX, y = newY, rotation = targetRotation)
                audioEffects.playRotateSound(state.isSoundEnabled)
                _uiState.update {
                    it.copy(
                        currentPiece = rotated,
                        ghostY = calculateGhostY(rotated, it.board)
                    )
                }
                break
            }
        }
    }

    fun softDrop() {
        val state = _uiState.value
        if (state.isGameOver || state.isPaused) return
        val piece = state.currentPiece ?: return

        if (isValidPosition(piece, state.board, piece.x, piece.y + 1, piece.rotation)) {
            val moved = piece.copy(y = piece.y + 1)
            audioEffects.playMoveSound(state.isSoundEnabled)
            _uiState.update {
                it.copy(
                    currentPiece = moved,
                    score = it.score + 1,
                    ghostY = calculateGhostY(moved, it.board)
                )
            }
        } else {
            lockPiece(piece)
        }
    }

    fun hardDrop() {
        val state = _uiState.value
        if (state.isGameOver || state.isPaused) return
        val piece = state.currentPiece ?: return

        val targetY = calculateGhostY(piece, state.board)
        val dropDistance = targetY - piece.y
        val droppedPiece = piece.copy(y = targetY)

        audioEffects.playDropSound(state.isSoundEnabled)
        _uiState.update {
            it.copy(
                score = it.score + (dropDistance * 2)
            )
        }
        lockPiece(droppedPiece)
    }

    fun holdPiece() {
        val state = _uiState.value
        if (state.isGameOver || state.isPaused || !state.canHold) return
        val current = state.currentPiece ?: return

        val queue = state.upcomingQueue.toMutableList()
        val nextHeld = current.type
        val pieceToSpawn: TetrominoType
        val newNext: TetrominoType

        if (state.holdPiece == null) {
            pieceToSpawn = state.nextPiece
            if (queue.size < 4) {
                queue.addAll(generate7Bag())
            }
            newNext = queue.removeAt(0)
        } else {
            pieceToSpawn = state.holdPiece
            newNext = state.nextPiece
        }

        val newActive = ActivePiece(type = pieceToSpawn, x = 4, y = 0)
        audioEffects.playRotateSound(state.isSoundEnabled)

        _uiState.update {
            it.copy(
                currentPiece = newActive,
                ghostY = calculateGhostY(newActive, it.board),
                holdPiece = nextHeld,
                nextPiece = newNext,
                upcomingQueue = queue,
                canHold = false
            )
        }
    }

    fun togglePause() {
        _uiState.update { it.copy(isPaused = !it.isPaused) }
    }

    fun toggleSound() {
        _uiState.update { it.copy(isSoundEnabled = !it.isSoundEnabled) }
    }

    private fun lockPiece(piece: ActivePiece) {
        val currentState = _uiState.value
        val newBoard = currentState.board.map { it.toMutableList() }.toMutableList()

        for ((bx, by) in piece.getBlockPositions()) {
            if (by in 0 until BOARD_HEIGHT && bx in 0 until BOARD_WIDTH) {
                newBoard[by][bx] = piece.type
            }
        }

        // Check line clears
        val fullRows = mutableListOf<Int>()
        for (y in 0 until BOARD_HEIGHT) {
            if (newBoard[y].all { it != null }) {
                fullRows.add(y)
            }
        }

        var updatedScore = currentState.score
        var updatedLines = currentState.lines
        var updatedLevel = currentState.level

        val finalBoard: List<List<TetrominoType?>>
        if (fullRows.isNotEmpty()) {
            val clearedCount = fullRows.size
            val points = when (clearedCount) {
                1 -> 100 * currentState.level
                2 -> 300 * currentState.level
                3 -> 500 * currentState.level
                4 -> 800 * currentState.level
                else -> 0
            }
            updatedScore += points
            updatedLines += clearedCount
            updatedLevel = (updatedLines / 10) + 1

            if (clearedCount == 4) {
                audioEffects.playTetrisSound(currentState.isSoundEnabled)
            } else {
                audioEffects.playClearSound(currentState.isSoundEnabled)
            }

            val remainingRows = newBoard.filterIndexed { index, _ -> index !in fullRows }
            val newEmptyRows = List(clearedCount) { List<TetrominoType?>(BOARD_WIDTH) { null } }
            finalBoard = newEmptyRows + remainingRows
        } else {
            finalBoard = newBoard.map { it.toList() }
        }

        var newHighScore = currentState.highScore
        if (updatedScore > newHighScore) {
            newHighScore = updatedScore
            prefs.edit().putInt("high_score", newHighScore).apply()
        }

        // Spawn next piece
        val queue = currentState.upcomingQueue.toMutableList()
        if (queue.size < 4) {
            queue.addAll(generate7Bag())
        }
        val spawnPieceType = currentState.nextPiece
        val nextPieceType = queue.removeAt(0)
        val nextActivePiece = ActivePiece(type = spawnPieceType, x = 4, y = 0)

        val isGameOver = !isValidPosition(nextActivePiece, finalBoard)
        if (isGameOver) {
            audioEffects.playGameOverSound(currentState.isSoundEnabled)
        }

        _uiState.update {
            it.copy(
                board = finalBoard,
                currentPiece = if (isGameOver) null else nextActivePiece,
                ghostY = if (isGameOver) 0 else calculateGhostY(nextActivePiece, finalBoard),
                nextPiece = nextPieceType,
                upcomingQueue = queue,
                canHold = true,
                score = updatedScore,
                highScore = newHighScore,
                lines = updatedLines,
                level = updatedLevel,
                isGameOver = isGameOver
            )
        }
    }

    private fun isValidPosition(
        piece: ActivePiece,
        board: List<List<TetrominoType?>>,
        offsetX: Int = piece.x,
        offsetY: Int = piece.y,
        rotationIndex: Int = piece.rotation
    ): Boolean {
        for ((bx, by) in piece.getBlockPositions(offsetX, offsetY, rotationIndex)) {
            if (bx !in 0 until BOARD_WIDTH) return false
            if (by >= BOARD_HEIGHT) return false
            if (by >= 0 && board[by][bx] != null) return false
        }
        return true
    }

    private fun calculateGhostY(piece: ActivePiece, board: List<List<TetrominoType?>>): Int {
        var testY = piece.y
        while (isValidPosition(piece, board, piece.x, testY + 1, piece.rotation)) {
            testY++
        }
        return testY
    }

    private fun generateUpcomingQueue(): MutableList<TetrominoType> {
        val list = mutableListOf<TetrominoType>()
        list.addAll(generate7Bag())
        list.addAll(generate7Bag())
        return list
    }

    private fun generate7Bag(): List<TetrominoType> {
        if (bag.isEmpty()) {
            bag.addAll(TetrominoType.entries.shuffled())
        }
        val result = bag.toList()
        bag.clear()
        return result
    }

    override fun onCleared() {
        super.onCleared()
        audioEffects.release()
    }
}
