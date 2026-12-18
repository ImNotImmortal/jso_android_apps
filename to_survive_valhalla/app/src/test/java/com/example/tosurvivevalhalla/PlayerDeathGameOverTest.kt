package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.levels.testing.TestingLevel
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.WalkingTreeBoss
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerDeathGameOverTest {

    @Test
    fun playerIsDeadWhenHpReachesZero() {
        val state = GameState()
        assertEquals(100f, state.player.hp, 0.01f)
        assertFalse(state.player.isDead)

        state.player.takeDamage(100f)
        assertEquals(0f, state.player.hp, 0.01f)
        assertTrue(state.player.isDead)
    }

    @Test
    fun gameStateTriggersGameOverWhenPlayerIsDead() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        assertFalse(state.isGameOver)

        // Hráč dostane smrteľné poškodenie
        state.player.takeDamage(100f)
        assertTrue(state.player.isDead)

        // Pri aktualizácii stavu sa okamžite aktivuje Game Over modal
        state.update(0.01f)
        assertTrue(state.isGameOver)
        assertTrue(state.isPaused)
        assertFalse(state.isLevelUpModalOpen)
    }

    @Test
    fun resetRestoresPlayerHpAndResetsGameOver() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        state.player.takeDamage(100f)
        state.update(0.01f)
        assertTrue(state.isGameOver)

        state.reset()
        assertFalse(state.isGameOver)
        assertFalse(state.isPaused)
        assertEquals(100f, state.player.hp, 0.01f)
        assertFalse(state.player.isDead)
    }

    @Test
    fun playerRegeneratesPointTwoFiveHpPerSecondUpToMaxHpAndNotWhenDead() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        assertEquals(0.25f, state.player.hpRegenPerSecond, 0.0001f)

        // Zraníme hráča na 80 HP a simulujeme 10 sekúnd -> +2.5 HP (82.5 HP)
        state.player.takeDamage(20f)
        assertEquals(80f, state.player.hp, 0.001f)

        repeat(20) { state.player.update(0.5f, 0f, 0f) }
        assertEquals(82.5f, state.player.hp, 0.001f)

        // Pri takmer plnom HP regenerácia nikdy nepresiahne maxHp
        state.player.hp = 99.95f
        state.player.update(1.0f, 0f, 0f)
        assertEquals(100f, state.player.hp, 0.001f)

        // Mŕtvy hráč sa neregeneruje
        state.player.takeDamage(100f)
        assertTrue(state.player.isDead)
        state.player.update(10.0f, 0f, 0f)
        assertEquals(0f, state.player.hp, 0.001f)
        assertTrue(state.player.isDead)

        // Reset obnoví základnú hodnotu hpRegenPerSecond (0.25 HP/s)
        state.player.hpRegenPerSecond = 2.5f
        state.player.reset()
        assertEquals(0.25f, state.player.hpRegenPerSecond, 0.0001f)
    }

    @Test
    fun killingBossHealsPlayerBy25HpWithoutExceedingMaxHp() {
        val state = GameState(initialLevel = TestingLevel).apply {
            screenWidth = 1080
            screenHeight = 2400
            player.hpRegenPerSecond = 0f
        }

        // Bežný nepriateľ pri smrti hráča nelieči
        state.enemySpawner.toggleTestEnemySpawn(WalkingTree.Config.typeId)
        state.update(0.6f)
        val regularEnemy = state.enemySpawner.enemies.first { !it.isBoss }
        state.player.takeDamage(40f)
        assertEquals(60f, state.player.hp, 0.01f)

        regularEnemy.takeDamage(10_000)
        assertEquals(60f, state.player.hp, 0.01f)

        // Zabitie bossa vylieči hráča presne o +25 HP (60 -> 85 HP)
        state.enemySpawner.toggleTestEnemySpawn(WalkingTreeBoss.Config.typeId)
        state.update(0.1f)
        val boss = state.enemySpawner.enemies.first { it.isBoss }
        boss.takeDamage(100_000)
        assertEquals(85f, state.player.hp, 0.01f)

        // Ďalšie zabitie bossa nepresiahne maxHp (85 + 25 -> 100 HP)
        state.enemySpawner.refreshEnabledTestBossSpawns()
        state.update(0.1f)
        val secondBoss = state.enemySpawner.enemies.first { it.isBoss && it.isAlive }
        secondBoss.takeDamage(100_000)
        assertEquals(100f, state.player.hp, 0.01f)
    }
}
