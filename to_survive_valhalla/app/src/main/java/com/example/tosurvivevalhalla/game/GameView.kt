package com.example.tosurvivevalhalla.game

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

/**
 * Vlastné View pre hernú obrazovku. Spája herný cyklus, engine, dotykové ovládanie a vykresľovač.
 */
class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    val gameEngine = GameEngine()
    private val gameRenderer = GameRenderer()

    private val gameLoop = GameLoop { deltaTime ->
        gameEngine.update(deltaTime)
        invalidate() // Vyžiada opätovné vykreslenie Custom View
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val handled = gameEngine.handleTouchEvent(event)
        if (handled) {
            performClick()
            invalidate()
        }
        return handled || super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0) {
            gameEngine.setScreenSize(w, h)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        gameRenderer.render(canvas, gameEngine.gameState)
    }

    fun pause() {
        gameEngine.pause()
        gameLoop.stop()
    }

    fun resume() {
        gameEngine.resume()
        gameLoop.start()
    }
}
