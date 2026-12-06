package com.example.tosurvivevalhalla.game

import android.graphics.RectF

/**
 * Zafixovaná konfigurácia a layout parametre dolného baru akčných slotov (Bottom Action Bar).
 * Riadi rozloženie 2 riadkov (aktívne zbrane a pasívna výbava) nad spodným okrajom obrazovky.
 */
object BottomBarConfig {
    const val COLS = GameState.MAX_ACTIVE_WEAPONS // 6 slotov
    const val ROWS = 2 // 1. riadok: aktívne zbrane, 2. riadok: pasívna výbava
    const val SLOT_SIZE = 112f
    const val SPACING = 8f
    const val BOTTOM_MARGIN = 120f
    const val SLOT_CORNER_RADIUS = 16f
    const val ICON_PADDING = 12f

    // Farby
    const val COLOR_SLOT_BORDER = "#445566"
    const val COLOR_ACTIVE_SLOT_BORDER = "#FFD700"
    const val COLOR_LEVEL_TEXT = "#FFD700"
    const val COLOR_COOLDOWN_OVERLAY = "#990B111E"
    const val COLOR_COOLDOWN_TEXT = "#E0FFFFFF"

    // Veľkosti písiem
    const val FONT_SIZE_LEVEL_TEXT = 20f
    const val FONT_SIZE_COOLDOWN_TEXT = 34f

    /**
     * Vypočíta rozmery a celkovú pozíciu dolného akčného baru.
     */
    fun calculateLayout(screenWidth: Float, screenHeight: Float): Layout {
        val totalRowWidth = COLS * SLOT_SIZE + (COLS - 1) * SPACING
        val totalHeight = ROWS * SLOT_SIZE + (ROWS - 1) * SPACING
        val startX = (screenWidth - totalRowWidth) / 2f
        val startY = screenHeight - totalHeight - BOTTOM_MARGIN

        return Layout(
            startX = startX,
            startY = startY,
            totalWidth = totalRowWidth,
            totalHeight = totalHeight,
        )
    }

    /**
     * Vypočíta presný obdĺžnik (RectF) pre konkrétny slot na pozícii (row, col).
     */
    fun getSlotRect(row: Int, col: Int, screenWidth: Float, screenHeight: Float): RectF {
        val layout = calculateLayout(screenWidth, screenHeight)
        val left = layout.startX + col * (SLOT_SIZE + SPACING)
        val top = layout.startY + row * (SLOT_SIZE + SPACING)
        return RectF(left, top, left + SLOT_SIZE, top + SLOT_SIZE)
    }

    data class Layout(
        val startX: Float,
        val startY: Float,
        val totalWidth: Float,
        val totalHeight: Float,
    )
}
