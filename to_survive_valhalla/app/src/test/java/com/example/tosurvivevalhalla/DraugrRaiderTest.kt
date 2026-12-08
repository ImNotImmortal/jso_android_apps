package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.levels.testing.TestingLevel
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemySpawner
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrraider.DraugrRaider
import com.example.tosurvivevalhalla.player.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DraugrRaiderTest {

    @Test
    fun draugrRaiderConfigMatchesSpecification() {
        val cfg = DraugrRaider.Config
        assertEquals("draugr_raider", cfg.typeId)
        assertEquals("Draugr Bojovník", cfg.name)
        assertEquals(6, cfg.baseHp)
        assertEquals(175f, cfg.speed, 0.001f)
        assertEquals(38f, cfg.radius, 0.001f)
        assertEquals(2.0f, cfg.damagePerSecond, 0.001f)
        assertEquals(0.10f, cfg.critChance, 0.001f)
        assertEquals(15, cfg.maxActiveCount)
        assertNull(cfg.maxTotalSpawns)
        assertFalse(cfg.isBoss)

        val draugr = DraugrRaider()
        assertEquals(6, draugr.hp)
        assertEquals(6, draugr.maxHp)
        assertEquals(175f, draugr.speed, 0.001f)
        assertEquals(38f, draugr.radius, 0.001f)
        assertEquals(2.0f, draugr.attackDamage, 0.001f)
        assertEquals(0.10f, draugr.critChance, 0.001f)
        assertEquals(1.0f, draugr.attackCooldownDuration, 0.001f)
        assertTrue(draugr.isAlive)
    }

    @Test
    fun movementAdvancesTowardPlayerAtConfiguredSpeedAndUpdatesFacing() {
        val draugr = DraugrRaider(x = 0f, y = 0f)

        draugr.update(deltaTime = 1.0f, targetX = 1000f, targetY = 0f, playerRadius = 40f)
        assertTrue(draugr.isMoving)
        assertTrue(draugr.isFacingRight)
        assertEquals(175f, draugr.x, 0.5f)
        assertEquals(0f, draugr.y, 0.5f)

        draugr.update(deltaTime = 1.0f, targetX = -1000f, targetY = 0f, playerRadius = 40f)
        assertFalse(draugr.isFacingRight)
        assertEquals(0f, draugr.x, 0.5f)
    }

    @Test
    fun meleeAttackDealsBaseOrCriticalDamageWithOneSecondCooldown() {
        val draugr = DraugrRaider()
        val player = Player()

        // Bez critu udelí presne 2 HP a nastaví 1.0 s cooldown
        draugr.critChance = 0f
        draugr.performAttack(player)
        assertEquals(98f, player.hp, 0.001f)
        assertEquals(1.0f, draugr.attackCooldownTimer, 0.001f)

        // Počas cooldownu neútočí
        draugr.performAttack(player)
        assertEquals(98f, player.hp, 0.001f)

        // S 100% critom udelí po 1.0 s presne 4 HP (2x)
        draugr.update(deltaTime = 1.0f, targetX = 0f, targetY = 0f, playerRadius = 40f)
        draugr.critChance = 1.0f
        draugr.performAttack(player)
        assertEquals(94f, player.hp, 0.001f)
    }

    @Test
    fun deathTriggersOnDiedCallbackWithCoordinates() {
        var deadX = Float.NaN
        var deadY = Float.NaN
        val draugr = DraugrRaider(x = 240f, y = -120f) { x, y ->
            deadX = x
            deadY = y
        }

        draugr.takeDamage(5)
        assertTrue(draugr.isAlive)
        assertEquals(1, draugr.hp)

        draugr.takeDamage(1)
        assertFalse(draugr.isAlive)
        assertEquals(0, draugr.hp)
        assertEquals(240f, deadX, 0.001f)
        assertEquals(-120f, deadY, 0.001f)
    }

    @Test
    fun testingLevelWithDraugrRaiderEnabledSpawnsExclusivelyDraugrRaidersUpTo15() {
        val spawner = EnemySpawner(TestingLevel).apply {
            toggleTestEnemySpawn(DraugrRaider.Config.typeId)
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
        assertTrue(spawner.enemies.all { it is DraugrRaider && it.typeId == DraugrRaider.Config.typeId })
        assertTrue(spawner.enemies.all { it.maxHp == 6 })
        assertTrue(spawner.enemies.all { it.speed == 175f })
        assertTrue(spawner.enemies.all { it.radius == 38f })
    }
}
