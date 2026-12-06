package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.game.GameState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HudLayoutTest {

    @Test
    fun testPauseButtonToggleState() {
        val state = GameState()
        assertFalse(state.isPaused)

        // Stlačenie pauzového tlačidla pozastaví a znova obnoví hru
        state.togglePause()
        assertTrue(state.isPaused)

        state.togglePause()
        assertFalse(state.isPaused)
    }
}
