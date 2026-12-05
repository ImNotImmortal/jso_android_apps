package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.game.GameState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EnemyInstantAttackTest {

    @Test
    fun enemyFirstAttackFiresAfterHalfSecondDelayOnCollision() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        assertEquals(100f, state.player.hp, 0.01f)

        val enemy = WalkingTree(x = state.player.x, y = state.player.y)
        state.enemySpawner.enemies.add(enemy)

        // 1. Prvá aktualizácia pri nadviazaní dotyku nastaví časovač prvého útoku na 0.5s
        state.update(0.016f)
        assertTrue(enemy.isTouchingPlayer)
        assertEquals(100f, state.player.hp, 0.01f)

        // 2. Počas prvých 0.4s dotyku sa ešte útok nevykoná
        state.update(0.40f)
        assertEquals(100f, state.player.hp, 0.01f)

        // 3. Po uplynutí celkovo 0.5s dotyku sa vykoná prvý útok (100 -> 99 HP)
        state.update(0.10f)
        assertEquals(99f, state.player.hp, 0.01f)
    }

    @Test
    fun enemySubsequentAttacksOccurEveryOneSecondAfterFirstAttack() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        val enemy = WalkingTree(x = state.player.x, y = state.player.y)
        state.enemySpawner.enemies.add(enemy)

        // Prvý dotyk + 0.5s trvanie -> Prvý útok (100 -> 99 HP)
        state.update(0.016f)
        state.update(0.50f)
        assertEquals(99f, state.player.hp, 0.01f)

        // Nasledujúcich 0.5s sa nepriateľ stále dotýka, no je v 1.0s cooldowne
        state.update(0.50f)
        assertEquals(99f, state.player.hp, 0.01f)

        // Po uplynutí ďalších 0.5s (celkovo 1.0s od prvého útoku) sa vykoná 2. útok (99 -> 98 HP)
        state.update(0.51f)
        assertEquals(98f, state.player.hp, 0.01f)
    }
}
