package com.example.tosurvivevalhalla

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import com.example.tosurvivevalhalla.game.GameView

/**
 * Hlavná Activity pre aplikáciu To Survive Valhalla.
 * Inicializuje herné prostredie Custom GameView a riadi životný cyklus hry.
 */
class MainActivity : ComponentActivity() {

    private lateinit var gameView: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Povolíme celoobrazovkový (edge-to-edge) režim pre herný zážitok
        enableEdgeToEdge()

        // Vytvoríme herné View
        gameView = GameView(this)
        gameView.gameEngine.onExitApp = {
            finish()
        }
        setContentView(gameView)
    }

    override fun onPause() {
        super.onPause()
        gameView.pause()
    }

    override fun onResume() {
        super.onResume()
        gameView.resume()
    }
}
