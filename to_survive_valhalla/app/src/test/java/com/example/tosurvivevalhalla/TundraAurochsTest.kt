package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemySpawner
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.aurochs.TundraAurochs
import com.example.tosurvivevalhalla.player.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TundraAurochsTest {

    @Test
    fun tundraAurochsConfigMatchesSpecification() {
        val cfg = TundraAurochs.Config
        assertEquals("tundra_aurochs", cfg.typeId)
        assertEquals("Tundrový zubor", cfg.name)
        assertEquals(5, cfg.baseHp)
        assertEquals(180f, cfg.speed, 0.001f)
        assertEquals(2.0f, cfg.damagePerSecond, 0.001f)
        assertEquals(15, cfg.maxActiveCount)
        assertFalse(cfg.isBoss)

        val aurochs = TundraAurochs()
        assertEquals(5, aurochs.hp)
        assertEquals(5, aurochs.maxHp)
        assertEquals(180f, aurochs.speed, 0.001f)
        assertEquals(2.0f, aurochs.attackDamage, 0.001f)
        assertEquals(1.0f, aurochs.attackCooldownDuration, 0.001f)
        assertEquals(0.5f, aurochs.hpRegenPerSecond, 0.001f)
        assertFalse(aurochs.isSprinting)
    }

    @Test
    fun sprintBoostSpeedsUpTo220ForTwoSecondsEveryFiveSeconds() {
        val aurochs = TundraAurochs(x = 0f, y = 0f)

        // Prvých 4.5 s ide základnou rýchlosťou 180 px/s
        repeat(9) {
            aurochs.update(deltaTime = 0.5f, targetX = 5000f, targetY = 0f, playerRadius = 40f)
        }
        assertFalse(aurochs.isSprinting)
        assertEquals(180f, aurochs.speed, 0.001f)
        assertEquals(4.5f * 180f, aurochs.x, 0.5f)

        // Na 5.0 s sa aktivuje zrýchlenie na 220 px/s na 2 sekundy
        aurochs.update(deltaTime = 0.5f, targetX = 5000f, targetY = 0f, playerRadius = 40f)
        assertTrue(aurochs.isSprinting)
        assertEquals(220f, aurochs.speed, 0.001f)
        assertEquals(2.0f, aurochs.sprintRemainingSeconds, 0.001f)

        // Počas 1.5 s sprintu má stále rýchlosť 220 px/s
        val xBeforeSprintMove = aurochs.x
        repeat(3) {
            aurochs.update(deltaTime = 0.5f, targetX = 5000f, targetY = 0f, playerRadius = 40f)
        }
        assertTrue(aurochs.isSprinting)
        assertEquals(220f, aurochs.speed, 0.001f)
        assertEquals(xBeforeSprintMove + 1.5f * 220f, aurochs.x, 0.5f)

        // Po uplynutí celých 2.0 s sprintu sa rýchlosť vráti na 180 px/s a cooldown je opäť 5.0 s
        aurochs.update(deltaTime = 0.5f, targetX = 5000f, targetY = 0f, playerRadius = 40f)
        assertFalse(aurochs.isSprinting)
        assertEquals(180f, aurochs.speed, 0.001f)
        assertEquals(5.0f, aurochs.sprintCooldownTimer, 0.001f)

        // Po ďalších 5.0 s sa zrýchlenie opäť aktivuje
        repeat(10) {
            aurochs.update(deltaTime = 0.5f, targetX = 10000f, targetY = 0f, playerRadius = 40f)
        }
        assertTrue(aurochs.isSprinting)
        assertEquals(220f, aurochs.speed, 0.001f)
    }

    @Test
    fun healthRegeneratesAtHalfHpPerSecondWithoutExceedingMaxHpOrReviving() {
        val aurochs = TundraAurochs(x = 0f, y = 0f, hp = 20, maxHp = 20)
        aurochs.takeDamage(5) // 15 / 20 HP
        assertEquals(15, aurochs.hp)

        // Po 1.0 s -> naakumulovaných 0.5 HP (celé HP zatiaľ 15)
        aurochs.update(deltaTime = 1.0f, targetX = 5000f, targetY = 0f, playerRadius = 40f)
        assertEquals(15, aurochs.hp)

        // Po ďalšej 1.0 s (spolu 2.0 s) -> +1 HP (16 / 20 HP)
        aurochs.update(deltaTime = 1.0f, targetX = 5000f, targetY = 0f, playerRadius = 40f)
        assertEquals(16, aurochs.hp)
        assertTrue(aurochs.regenPulseTimer > 0f)

        // Po ďalších 8.0 s -> +4 HP -> doplnené na presné maxHp (20 / 20)
        repeat(8) {
            aurochs.update(deltaTime = 1.0f, targetX = 5000f, targetY = 0f, playerRadius = 40f)
        }
        assertEquals(20, aurochs.hp)

        // Ďalšie tiknutia nesmú prekročiť maxHp
        repeat(4) {
            aurochs.update(deltaTime = 1.0f, targetX = 5000f, targetY = 0f, playerRadius = 40f)
        }
        assertEquals(20, aurochs.hp)

        // Mŕtvy zubor sa nesmie regenerovať ani oživiť
        aurochs.takeDamage(50)
        assertFalse(aurochs.isAlive)
        assertEquals(0, aurochs.hp)
        repeat(10) {
            aurochs.update(deltaTime = 1.0f, targetX = 5000f, targetY = 0f, playerRadius = 40f)
        }
        assertFalse(aurochs.isAlive)
        assertEquals(0, aurochs.hp)
    }

    @Test
    fun meleeAttackDealsTwoDamageEverySecond() {
        val aurochs = TundraAurochs()
        val player = Player()

        aurochs.performAttack(player)
        assertEquals(98f, player.hp, 0.001f)
        assertEquals(1.0f, aurochs.attackCooldownTimer, 0.001f)

        // Počas cooldownu neútočí
        aurochs.performAttack(player)
        assertEquals(98f, player.hp, 0.001f)

        // Po 1 sekunde opäť udelí 2 HP
        aurochs.update(deltaTime = 1.0f, targetX = 0f, targetY = 0f, playerRadius = 40f)
        aurochs.performAttack(player)
        assertEquals(96f, player.hp, 0.001f)
    }

    @Test
    fun testingLevelWithTundraAurochsEnabledSpawnsExclusivelyTundraAurochsUpTo15() {
        val spawner = EnemySpawner(com.example.tosurvivevalhalla.levels.testing.TestingLevel).apply {
            toggleTestEnemySpawn(TundraAurochs.Config.typeId)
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
        assertTrue(spawner.enemies.all { it is TundraAurochs && it.typeId == TundraAurochs.Config.typeId })
        assertTrue(spawner.enemies.all { it.maxHp == 5 })
    }
}
