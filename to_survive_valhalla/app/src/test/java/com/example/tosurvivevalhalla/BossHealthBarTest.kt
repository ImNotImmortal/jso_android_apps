package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.WalkingTreeBoss
import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.game.TopHudConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BossHealthBarTest {

    @Test
    fun testBossBarLayoutCalculationsForMultipleBosses() {
        val layout1 = TopHudConfig.calculateBossBarLayout(1080f, 0)
        val layout2 = TopHudConfig.calculateBossBarLayout(1080f, 1)

        assertEquals(560f, layout1.width, 0.1f)
        assertEquals(32f, layout1.height, 0.1f)
        assertEquals(285f, layout1.top, 0.1f)

        // Druhý boss sa nachádza nižšie o (height + spacing)
        assertEquals(285f + 32f + 36f, layout2.top, 0.1f)
    }

    @Test
    fun testMultipleActiveBossesDetection() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }

        val boss1 = WalkingTreeBoss(hp = 300, maxHp = 300).apply { name = "Skorgmör I" }
        val boss2 = WalkingTreeBoss(hp = 500, maxHp = 500).apply { name = "Skorgmör II" }

        state.enemySpawner.enemies.add(boss1)
        state.enemySpawner.enemies.add(boss2)

        val activeBosses = state.enemySpawner.enemies.filter { it.isBoss && it.isAlive }
        assertEquals(2, activeBosses.size)
        assertEquals("Skorgmör I", activeBosses[0].name)
        assertEquals("Skorgmör II", activeBosses[1].name)

        // Ked prvý boss umrie, v zozname zostane len druhý boss
        boss1.isAlive = false
        val remainingBosses = state.enemySpawner.enemies.filter { it.isBoss && it.isAlive }
        assertEquals(1, remainingBosses.size)
        assertEquals("Skorgmör II", remainingBosses[0].name)
    }
}
