package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.levels.testing.TestingLevel
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemySpawner
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runestoneconstruct.RunestoneConstruct
import com.example.tosurvivevalhalla.player.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RunestoneConstructTest {

    @Test
    fun runestoneConstructConfigMatchesSpecification() {
        val cfg = RunestoneConstruct.Config
        assertEquals("runestone_construct", cfg.typeId)
        assertEquals("Runový Golem", cfg.name)
        assertEquals(16, cfg.baseHp)
        assertEquals(95f, cfg.speed, 0.001f)
        assertEquals(50f, cfg.radius, 0.001f)
        assertEquals(5.0f, cfg.damagePerSecond, 0.001f)
        assertEquals(0f, cfg.critChance, 0.001f)
        assertEquals(15, cfg.maxActiveCount)
        assertNull(cfg.maxTotalSpawns)
        assertFalse(cfg.isBoss)

        val golem = RunestoneConstruct()
        assertEquals(16, golem.hp)
        assertEquals(16, golem.maxHp)
        assertEquals(95f, golem.speed, 0.001f)
        assertEquals(50f, golem.radius, 0.001f)
        assertEquals(5.0f, golem.attackDamage, 0.001f)
        assertEquals(0f, golem.critChance, 0.001f)
        assertEquals(1.5f, golem.attackCooldownDuration, 0.001f)
        assertTrue(golem.isAlive)
    }

    @Test
    fun movementAdvancesTowardPlayerAtConfiguredSpeedAndUpdatesFacing() {
        val golem = RunestoneConstruct(x = 0f, y = 0f)

        golem.update(deltaTime = 1.0f, targetX = 1000f, targetY = 0f, playerRadius = 40f)
        assertTrue(golem.isMoving)
        assertTrue(golem.isFacingRight)
        assertEquals(95f, golem.x, 0.5f)
        assertEquals(0f, golem.y, 0.5f)

        golem.update(deltaTime = 1.0f, targetX = -1000f, targetY = 0f, playerRadius = 40f)
        assertFalse(golem.isFacingRight)
        assertEquals(0f, golem.x, 0.5f)
    }

    @Test
    fun heavyStoneFistAttackDealsFiveDamageWithCooldown() {
        val golem = RunestoneConstruct()
        val player = Player()

        golem.performAttack(player)
        assertEquals(95f, player.hp, 0.001f)
        assertEquals(1.5f, golem.attackCooldownTimer, 0.001f)

        // Počas cooldownu neútočí
        golem.update(deltaTime = 1.0f, targetX = 0f, targetY = 0f, playerRadius = 40f)
        golem.performAttack(player)
        assertEquals(95f, player.hp, 0.001f)

        // Po uplynutí celých 1.5 s opäť udrie za 5 HP
        golem.update(deltaTime = 0.55f, targetX = 0f, targetY = 0f, playerRadius = 40f)
        golem.performAttack(player)
        assertEquals(90f, player.hp, 0.001f)
    }

    @Test
    fun deathTriggersOnDiedCallbackWithCoordinates() {
        var deadX = Float.NaN
        var deadY = Float.NaN
        val golem = RunestoneConstruct(x = -320f, y = 180f) { x, y ->
            deadX = x
            deadY = y
        }

        golem.takeDamage(15)
        assertTrue(golem.isAlive)
        assertEquals(1, golem.hp)

        golem.takeDamage(1)
        assertFalse(golem.isAlive)
        assertEquals(0, golem.hp)
        assertEquals(-320f, deadX, 0.001f)
        assertEquals(180f, deadY, 0.001f)
    }

    @Test
    fun testingLevelWithRunestoneConstructEnabledSpawnsExclusivelyRunestoneConstructsUpTo15() {
        val spawner = EnemySpawner(TestingLevel).apply {
            toggleTestEnemySpawn(RunestoneConstruct.Config.typeId)
        }

        for (i in 1..40) {
            spawner.update(
                deltaTime = 0.5f,
                playerX = 0f,
                playerY = 0f,
                playerRadius = 40f,
                screenWidth = 1080,
                screenHeight = 2400,
                survivalTimeSeconds = i * 0.5f,
                playerLevel = 1
            )
        }

        assertEquals(15, spawner.enemies.size)
        assertTrue(spawner.enemies.all { it is RunestoneConstruct && it.typeId == RunestoneConstruct.Config.typeId })
        assertTrue(spawner.enemies.all { it.maxHp == 16 })
        assertTrue(spawner.enemies.all { it.speed == 95f })
        assertTrue(spawner.enemies.all { it.radius == 50f })
    }
}
