package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.game.GameState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EnemyInstantAttackTest {

    @Test
    fun enemyAttacksImmediatelyOnFirstContact() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        assertEquals(100f, state.player.hp, 0.01f)

        val enemy = WalkingTree(x = state.player.x, y = state.player.y)
        state.enemySpawner.enemies.add(enemy)

        // Prvý snímok dotyku -> okamžitý útok na 1. snímku (100 -> 99 HP)
        state.update(0.016f)
        assertTrue(enemy.isTouchingPlayer)
        assertEquals(99f, state.player.hp, 0.01f)
        assertFalse(enemy.canAttack)
    }

    @Test
    fun enemySubsequentAttacksOccurEveryOneSecondAfterFirstAttack() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
            player.hpRegenPerSecond = 0f
        }
        val enemy = WalkingTree(x = state.player.x, y = state.player.y)
        state.enemySpawner.enemies.add(enemy)

        // Prvá aktualizácia -> okamžitý 1. útok (100 -> 99 HP)
        state.update(0.016f)
        assertEquals(99f, state.player.hp, 0.01f)

        // Nasledujúcich 0.5s sa nepriateľ stále dotýka, no je v 1.0s cooldowne
        state.update(0.50f)
        assertEquals(99f, state.player.hp, 0.01f)

        // Po uplynutí celkovo 1.0s od prvého útoku sa vykoná 2. útok (99 -> 98 HP)
        state.update(0.50f)
        assertEquals(98f, state.player.hp, 0.01f)
    }
}
