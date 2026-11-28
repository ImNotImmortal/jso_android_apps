package com.example.tetris_game.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tetris_game.model.TetrominoType

@Composable
fun PiecePreviewBox(
    title: String,
    piece: TetrominoType?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0xFF1E1E2C), shape = RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF3F3F56), shape = RoundedCornerShape(12.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = Color(0xFFA0A0C0),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.2f)
                .padding(top = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (piece != null) {
                Canvas(modifier = Modifier.fillMaxWidth(0.85f).aspectRatio(1.2f)) {
                    val blockOffsets = piece.getBlockOffsets(0)
                    val minX = blockOffsets.minOf { it.first }
                    val maxX = blockOffsets.maxOf { it.first }
                    val minY = blockOffsets.minOf { it.second }
                    val maxY = blockOffsets.maxOf { it.second }

                    val cols = maxX - minX + 1
                    val rows = maxY - minY + 1

                    val cellSize = minOf(size.width / 4f, size.height / 4f)
                    val offsetX = (size.width - cols * cellSize) / 2f - (minX * cellSize)
                    val offsetY = (size.height - rows * cellSize) / 2f - (minY * cellSize)

                    blockOffsets.forEach { (bx, by) ->
                        val left = offsetX + bx * cellSize
                        val top = offsetY + by * cellSize

                        // Base cell fill
                        drawRect(
                            color = piece.color,
                            topLeft = Offset(left, top),
                            size = Size(cellSize, cellSize)
                        )

                        // Top & Left highlight
                        val highlightPath = Path().apply {
                            moveTo(left, top + cellSize)
                            lineTo(left, top)
                            lineTo(left + cellSize, top)
                            lineTo(left + cellSize - cellSize * 0.2f, top + cellSize * 0.2f)
                            lineTo(left + cellSize * 0.2f, top + cellSize * 0.2f)
                            lineTo(left + cellSize * 0.2f, top + cellSize - cellSize * 0.2f)
                            close()
                        }
                        drawPath(highlightPath, color = piece.lightColor.copy(alpha = 0.6f))

                        // Bottom & Right shadow
                        val shadowPath = Path().apply {
                            moveTo(left + cellSize, top)
                            lineTo(left + cellSize, top + cellSize)
                            lineTo(left, top + cellSize)
                            lineTo(left + cellSize * 0.2f, top + cellSize - cellSize * 0.2f)
                            lineTo(left + cellSize - cellSize * 0.2f, top + cellSize - cellSize * 0.2f)
                            lineTo(left + cellSize - cellSize * 0.2f, top + cellSize * 0.2f)
                            close()
                        }
                        drawPath(shadowPath, color = piece.darkColor.copy(alpha = 0.6f))

                        // Inner border line
                        drawRect(
                            color = Color.Black.copy(alpha = 0.25f),
                            topLeft = Offset(left, top),
                            size = Size(cellSize, cellSize),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
                        )
                    }
                }
            }
        }
    }
}
