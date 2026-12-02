package com.example.tosurvivevalhalla.game

import android.view.MotionEvent

/**
 * Herná logika. Riadi aktualizáciu stavu hry a dotykové vstupy.
 */
class GameEngine {
    val gameState = GameState()

    fun update(deltaTime: Float) {
        gameState.update(deltaTime)
    }

    fun handleTouchEvent(event: MotionEvent): Boolean {
        // 1. Reštart po prehres (Game Over)
        if (gameState.isGameOver) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                gameState.reset()
            }
            return true
        }

        val x = event.x
        val y = event.y

        // Pozícia vycentrovanej časomiery posunutá nižšie pod kameru/výrez
        val hpBannerWidth = 310f
        val timeBannerWidth = 360f
        val spacing = 12f
        val top = 180f // Posunuté nižšie pod výrez kamery
        val bannerHeight = 130f

        val totalWidth = hpBannerWidth + spacing + timeBannerWidth + spacing + hpBannerWidth
        val startLeft = (gameState.screenWidth - totalWidth) / 2f
        val timeBannerLeft = startLeft + hpBannerWidth + spacing

        // 2. Stlačenie časomiery pre prepnutie pauzy
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            if (x >= timeBannerLeft && x <= timeBannerLeft + timeBannerWidth &&
                y >= top && y <= top + bannerHeight
            ) {
                gameState.togglePause()
                return true
            }
        }

        // 3. Ak je hra v pauze, dotykom kdekoľvek pokračujeme
        if (gameState.isPaused) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                gameState.isPaused = false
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

    fun pause() {
        gameState.isPaused = true
    }

    fun resume() {
        // Pri minimalizácii a návrate ostáva hra pauznutá a zobrazuje sa modal na pokračovanie
    }

    fun setScreenSize(width: Int, height: Int) {
        gameState.screenWidth = width
        gameState.screenHeight = height
        gameState.player.x = width / 2f
        gameState.player.y = height / 2f
    }
}
