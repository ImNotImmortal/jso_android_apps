package com.example.tetris_game.model

import androidx.compose.ui.graphics.Color

enum class TetrominoType(
    val color: Color,
    val lightColor: Color,
    val darkColor: Color,
    // 4 rotation states. Each state is a list of 4 block offsets (x, y) relative to piece center.
    val rotations: List<List<Pair<Int, Int>>>
) {
    I(
        color = Color(0xFF00E5FF),      // Neon Cyan
        lightColor = Color(0xFF80D8FF),
        darkColor = Color(0xFF00B0FF),
        rotations = listOf(
            listOf(Pair(-1, 0), Pair(0, 0), Pair(1, 0), Pair(2, 0)),
            listOf(Pair(1, -1), Pair(1, 0), Pair(1, 1), Pair(1, 2)),
            listOf(Pair(-1, 1), Pair(0, 1), Pair(1, 1), Pair(2, 1)),
            listOf(Pair(0, -1), Pair(0, 0), Pair(0, 1), Pair(0, 2))
        )
    ),
    J(
        color = Color(0xFF2979FF),      // Neon Blue
        lightColor = Color(0xFF82B1FF),
        darkColor = Color(0xFF1565C0),
        rotations = listOf(
            listOf(Pair(-1, -1), Pair(-1, 0), Pair(0, 0), Pair(1, 0)),
            listOf(Pair(1, -1), Pair(0, -1), Pair(0, 0), Pair(0, 1)),
            listOf(Pair(1, 1), Pair(1, 0), Pair(0, 0), Pair(-1, 0)),
            listOf(Pair(-1, 1), Pair(0, 1), Pair(0, 0), Pair(0, -1))
        )
    ),
    L(
        color = Color(0xFFFF9100),      // Neon Orange
        lightColor = Color(0xFFFFD180),
        darkColor = Color(0xFFE65100),
        rotations = listOf(
            listOf(Pair(1, -1), Pair(-1, 0), Pair(0, 0), Pair(1, 0)),
            listOf(Pair(1, 1), Pair(0, -1), Pair(0, 0), Pair(0, 1)),
            listOf(Pair(-1, 1), Pair(-1, 0), Pair(0, 0), Pair(1, 0)),
            listOf(Pair(-1, -1), Pair(0, -1), Pair(0, 0), Pair(0, 1))
        )
    ),
    O(
        color = Color(0xFFFFEA00),      // Neon Yellow
        lightColor = Color(0xFFFFFF8D),
        darkColor = Color(0xFFF57F17),
        rotations = listOf(
            listOf(Pair(0, 0), Pair(1, 0), Pair(0, 1), Pair(1, 1)),
            listOf(Pair(0, 0), Pair(1, 0), Pair(0, 1), Pair(1, 1)),
            listOf(Pair(0, 0), Pair(1, 0), Pair(0, 1), Pair(1, 1)),
            listOf(Pair(0, 0), Pair(1, 0), Pair(0, 1), Pair(1, 1))
        )
    ),
    S(
        color = Color(0xFF00E676),      // Neon Green
        lightColor = Color(0xFFB9F6CA),
        darkColor = Color(0xFF00C853),
        rotations = listOf(
            listOf(Pair(0, -1), Pair(1, -1), Pair(-1, 0), Pair(0, 0)),
            listOf(Pair(1, 0), Pair(1, 1), Pair(0, -1), Pair(0, 0)),
            listOf(Pair(0, 1), Pair(-1, 1), Pair(1, 0), Pair(0, 0)),
            listOf(Pair(-1, 0), Pair(-1, -1), Pair(0, 1), Pair(0, 0))
        )
    ),
    T(
        color = Color(0xFFD500F9),      // Neon Purple
        lightColor = Color(0xFFEA80FC),
        darkColor = Color(0xFFAA00FF),
        rotations = listOf(
            listOf(Pair(0, -1), Pair(-1, 0), Pair(0, 0), Pair(1, 0)),
            listOf(Pair(1, 0), Pair(0, -1), Pair(0, 0), Pair(0, 1)),
            listOf(Pair(0, 1), Pair(1, 0), Pair(0, 0), Pair(-1, 0)),
            listOf(Pair(-1, 0), Pair(0, 1), Pair(0, 0), Pair(0, -1))
        )
    ),
    Z(
        color = Color(0xFFFF1744),      // Neon Red
        lightColor = Color(0xFFFF8A80),
        darkColor = Color(0xFFD50000),
        rotations = listOf(
            listOf(Pair(-1, -1), Pair(0, -1), Pair(0, 0), Pair(1, 0)),
            listOf(Pair(1, -1), Pair(1, 0), Pair(0, 0), Pair(0, 1)),
            listOf(Pair(1, 1), Pair(0, 1), Pair(0, 0), Pair(-1, 0)),
            listOf(Pair(-1, 1), Pair(-1, 0), Pair(0, 0), Pair(0, -1))
        )
    );

    fun getBlockOffsets(rotationIndex: Int): List<Pair<Int, Int>> {
        val safeIndex = Math.floorMod(rotationIndex, 4)
        return rotations[safeIndex]
    }
}

data class ActivePiece(
    val type: TetrominoType,
    val x: Int = 4,
    val y: Int = 0,
    val rotation: Int = 0
) {
    fun getBlockPositions(
        offsetX: Int = x,
        offsetY: Int = y,
        rotationIndex: Int = rotation
    ): List<Pair<Int, Int>> {
        return type.getBlockOffsets(rotationIndex).map { (dx, dy) ->
            Pair(offsetX + dx, offsetY + dy)
        }
    }
}
