package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.game.GameState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EnemyInstantAttackTest {

    @Test
    fun enemyDelaysFirstAttackByInitialAttackDelayOnFirstContact() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
            player.hpRegenPerSecond = 0f
        }
        assertEquals(100f, state.player.hp, 0.01f)

        val enemy = WalkingTree(x = state.player.x, y = state.player.y)
        assertEquals(0.25f, enemy.initialAttackDelay, 0.001f)
        state.enemySpawner.enemies.add(enemy)

        // Prvý snímok dotyku -> bez okamžitého zásahu (beží 0.25 s initialAttackDelay)
        state.update(0.016f)
        assertTrue(enemy.isTouchingPlayer)
        assertEquals(100f, state.player.hp, 0.01f)
        assertFalse(enemy.canAttack)

        // Po uplynutí 0.25 s sa vykoná prvý útok (100 -> 99 HP)
        state.update(0.25f)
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

        // Prvý dotyk spustí 0.25 s oneskorenie; po 0.25 s prebehne 1. útok (100 -> 99 HP)
        state.update(0.016f)
        assertEquals(100f, state.player.hp, 0.01f)
        state.update(0.25f)
        assertEquals(99f, state.player.hp, 0.01f)

        // Nasledujúcich 0.5 s sa nepriateľ stále dotýka, no je v 1.0 s cooldowne
        state.update(0.50f)
        assertEquals(99f, state.player.hp, 0.01f)

        // Po uplynutí celkovo 1.0 s od prvého útoku sa vykoná 2. útok (99 -> 98 HP)
        state.update(0.50f)
        assertEquals(98f, state.player.hp, 0.01f)
    }
}
