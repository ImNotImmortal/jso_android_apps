package com.example.tetris_game.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.tetris_game.model.BOARD_HEIGHT
import com.example.tetris_game.model.BOARD_WIDTH
import com.example.tetris_game.model.TetrisGameState
import com.example.tetris_game.model.TetrominoType

@Composable
fun TetrisBoardView(
    gameState: TetrisGameState,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onRotate: () -> Unit,
    onSoftDrop: () -> Unit,
    onHardDrop: () -> Unit,
    modifier: Modifier = Modifier
) {
    var accumulatedDragX by remember { mutableFloatStateOf(0f) }
    var accumulatedDragY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .aspectRatio(BOARD_WIDTH.toFloat() / BOARD_HEIGHT.toFloat())
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0F0F1A))
            .border(2.dp, Color(0xFF33334E), RoundedCornerShape(8.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onRotate() },
                    onDoubleTap = { onHardDrop() }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        accumulatedDragX = 0f
                        accumulatedDragY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        accumulatedDragX += dragAmount.x
                        accumulatedDragY += dragAmount.y

                        val cellWidth = size.width / BOARD_WIDTH.toFloat()
                        val cellHeight = size.height / BOARD_HEIGHT.toFloat()

                        if (Math.abs(accumulatedDragX) >= cellWidth * 0.8f) {
                            if (accumulatedDragX > 0) {
                                onMoveRight()
                            } else {
                                onMoveLeft()
                            }
                            accumulatedDragX = 0f
                        }

                        if (accumulatedDragY >= cellHeight * 1.2f) {
                            onSoftDrop()
                            accumulatedDragY = 0f
                        }
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellWidth = size.width / BOARD_WIDTH
            val cellHeight = size.height / BOARD_HEIGHT

            // Grid background lines
            val gridColor = Color(0xFF1D1D2F)
            for (col in 1 until BOARD_WIDTH) {
                drawLine(
                    color = gridColor,
                    start = Offset(col * cellWidth, 0f),
                    end = Offset(col * cellWidth, size.height),
                    strokeWidth = 1f
                )
            }
            for (row in 1 until BOARD_HEIGHT) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, row * cellHeight),
                    end = Offset(size.width, row * cellHeight),
                    strokeWidth = 1f
                )
            }

            // Render locked board cells
            for (row in 0 until BOARD_HEIGHT) {
                for (col in 0 until BOARD_WIDTH) {
                    val pieceType = gameState.board[row][col]
                    if (pieceType != null) {
                        drawBlockCell(
                            col = col,
                            row = row,
                            cellWidth = cellWidth,
                            cellHeight = cellHeight,
                            color = pieceType.color,
                            lightColor = pieceType.lightColor,
                            darkColor = pieceType.darkColor,
                            alpha = 1.0f
                        )
                    }
                }
            }

            // Render Ghost Piece (Shadow of current piece)
            val piece = gameState.currentPiece
            if (piece != null && !gameState.isGameOver && !gameState.isPaused) {
                val ghostPositions = piece.getBlockPositions(offsetY = gameState.ghostY)
                ghostPositions.forEach { (gx, gy) ->
                    if (gy in 0 until BOARD_HEIGHT && gx in 0 until BOARD_WIDTH) {
                        val left = gx * cellWidth
                        val top = gy * cellHeight
                        drawRect(
                            color = piece.type.color.copy(alpha = 0.15f),
                            topLeft = Offset(left, top),
                            size = Size(cellWidth, cellHeight)
                        )
                        drawRect(
                            color = piece.type.color.copy(alpha = 0.5f),
                            topLeft = Offset(left, top),
                            size = Size(cellWidth, cellHeight),
                            style = Stroke(width = 2f)
                        )
                    }
                }

                // Render Active Piece
                val activePositions = piece.getBlockPositions()
                activePositions.forEach { (ax, ay) ->
                    if (ay in 0 until BOARD_HEIGHT && ax in 0 until BOARD_WIDTH) {
                        drawBlockCell(
                            col = ax,
                            row = ay,
                            cellWidth = cellWidth,
                            cellHeight = cellHeight,
                            color = piece.type.color,
                            lightColor = piece.type.lightColor,
                            darkColor = piece.type.darkColor,
                            alpha = 1.0f
                        )
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBlockCell(
    col: Int,
    row: Int,
    cellWidth: Float,
    cellHeight: Float,
    color: Color,
    lightColor: Color,
    darkColor: Color,
    alpha: Float
) {
    val left = col * cellWidth
    val top = row * cellHeight

    // Main fill
    drawRect(
        color = color.copy(alpha = alpha),
        topLeft = Offset(left, top),
        size = Size(cellWidth, cellHeight)
    )

    // Bevel top & left highlight
    val highlightPath = Path().apply {
        moveTo(left, top + cellHeight)
        lineTo(left, top)
        lineTo(left + cellWidth, top)
        lineTo(left + cellWidth - cellWidth * 0.18f, top + cellHeight * 0.18f)
        lineTo(left + cellWidth * 0.18f, top + cellHeight * 0.18f)
        lineTo(left + cellWidth * 0.18f, top + cellHeight - cellHeight * 0.18f)
        close()
    }
    drawPath(highlightPath, color = lightColor.copy(alpha = 0.65f * alpha))

    // Bevel bottom & right shadow
    val shadowPath = Path().apply {
        moveTo(left + cellWidth, top)
        lineTo(left + cellWidth, top + cellHeight)
        lineTo(left, top + cellHeight)
        lineTo(left + cellWidth * 0.18f, top + cellHeight - cellHeight * 0.18f)
        lineTo(left + cellWidth - cellWidth * 0.18f, top + cellHeight - cellHeight * 0.18f)
        lineTo(left + cellWidth - cellWidth * 0.18f, top + cellHeight * 0.18f)
        close()
    }
    drawPath(shadowPath, color = darkColor.copy(alpha = 0.65f * alpha))

    // Inner block outline grid
    drawRect(
        color = Color.Black.copy(alpha = 0.3f),
        topLeft = Offset(left, top),
        size = Size(cellWidth, cellHeight),
        style = Stroke(width = 1.5f)
    )
}
