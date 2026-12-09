package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.game.GameEngine
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.CursedArrowProjectile
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.DraugrBonebow
import com.example.tosurvivevalhalla.player.Player
import com.example.tosurvivevalhalla.progression.XpOrbType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class DraugrBonebowTest {

    @Test
    fun baseConfigAndInstanceHaveExpectedParameters() {
        val cfg = DraugrBonebow.BASE_CONFIG
        assertEquals("draugr_bonebow", cfg.typeId)
        assertEquals("Draugr Lukostrelec", cfg.name)
        assertEquals(4, cfg.baseHp)
        assertEquals(155f, cfg.baseSpeed, 0.001f)
        assertEquals(34f, cfg.baseRadius, 0.001f)
        assertFalse(cfg.isBoss)
        assertEquals(15, DraugrBonebow.Config.maxActiveCount)

        val archer = DraugrBonebow()
        assertEquals(4, archer.hp)
        assertEquals(4, archer.maxHp)
        assertEquals(155f, archer.speed, 0.001f)
        assertEquals(34f, archer.radius, 0.001f)
        assertEquals(380f, archer.minPreferredRange, 0.001f)
        assertEquals(520f, archer.maxPreferredRange, 0.001f)
        assertEquals(0.45f, archer.drawDurationSeconds, 0.001f)
        assertEquals(3.0f, archer.arrowDamage, 0.001f)
    }

    @Test
    fun maintainsPreferredRangedDistanceBetween380And520Px() {
        val playerRadius = 40f

        // 1. Príliš ďaleko (700 px) -> približuje sa smerom k 520 px
        val farArcher = DraugrBonebow(x = 700f, y = 0f)
        farArcher.update(deltaTime = 0.5f, targetX = 0f, targetY = 0f, playerRadius = playerRadius)
        assertTrue(farArcher.isMoving)
        assertFalse(farArcher.isFacingRight)
        assertTrue("Expected archer to approach player", farArcher.x < 700f)
        assertEquals(700f - 155f * 0.5f, farArcher.x, 0.01f)

        // 2. Ideálny odstup (450 px v pásme 380–520 px) -> stojí na mieste
        val sweetSpotArcher = DraugrBonebow(x = 450f, y = 0f)
        sweetSpotArcher.update(deltaTime = 0.5f, targetX = 0f, targetY = 0f, playerRadius = playerRadius)
        assertFalse(sweetSpotArcher.isMoving)
        assertEquals(450f, sweetSpotArcher.x, 0.001f)
        assertEquals(0f, sweetSpotArcher.y, 0.001f)

        // 3. Príliš blízko (200 px < 380 px) -> ustupuje dozadu rýchlosťou 0.90x
        val closeArcher = DraugrBonebow(x = 200f, y = 0f)
        closeArcher.update(deltaTime = 0.5f, targetX = 0f, targetY = 0f, playerRadius = playerRadius)
        assertTrue(closeArcher.isMoving)
        assertTrue("Expected archer to retreat from player", closeArcher.x > 200f)
        assertEquals(200f + 155f * 0.90f * 0.5f, closeArcher.x, 0.01f)
    }

    @Test
    fun cursedArrowDrawsFor045sStandsStillAndDeals3HpOnHit() {
        val player = Player(x = 0f, y = 0f)
        val archer = DraugrBonebow(x = 440f, y = 0f)
        val fired = mutableListOf<CursedArrowProjectile>()

        // Prejde úvodné oneskorenie 0.70 s -> začne naťahovať tetivu
        archer.updateRangedAttack(deltaTime = 0.70f, player = player) { fired.add(it) }
        assertTrue(archer.isDrawingBow)
        assertTrue(fired.isEmpty())

        // Počas naťahovania tetivy sa nepohybuje (aj keby bol mimo optimálneho pásma)
        val posBeforeDraw = archer.x
        archer.update(deltaTime = 0.20f, targetX = 0f, targetY = 0f, playerRadius = player.radius)
        assertFalse(archer.isMoving)
        assertEquals(posBeforeDraw, archer.x, 0.001f)

        // Polovica natiahnutia (0.25 s < 0.45 s) -> šíp ešte nevyletel
        archer.updateRangedAttack(deltaTime = 0.25f, player = player) { fired.add(it) }
        assertTrue(archer.isDrawingBow)
        assertTrue(archer.drawProgress in 0.50f..0.60f)
        assertTrue(fired.isEmpty())

        // Dokončenie natiahnutia (spolu 0.45 s) -> vystrelí Prekliaty šíp smerom na hráča
        archer.updateRangedAttack(deltaTime = 0.20f, player = player) { fired.add(it) }
        assertFalse(archer.isDrawingBow)
        assertTrue(archer.postShotRecoilTimer > 0f)
        assertEquals(1, fired.size)

        val arrow = fired.first()
        assertEquals(3.0f, arrow.damage, 0.001f)
        assertEquals(CursedArrowProjectile.DEFAULT_SPEED, arrow.speed, 0.001f)
        assertTrue("Arrow should aim left toward player", arrow.dirX < -0.99f)
        assertTrue(arrow.isActive)

        // Simulujeme let šípu až po zásah hrdinu
        val hpBefore = player.hp
        repeat(30) {
            arrow.update(deltaTime = 0.05f, player = player)
        }
        assertFalse("Arrow should deactivate after hitting player", arrow.isActive)
        assertEquals(hpBefore - 3.0f, player.hp, 0.001f)
    }

    @Test
    fun playerCanDodgeCursedArrowAndProjectileExpiresAfterMaxRange() {
        val player = Player(x = 0f, y = 0f)
        val arrow = CursedArrowProjectile(
            x = 400f,
            y = 0f,
            dirX = -1f,
            dirY = 0f
        )

        // Hráč uhne bokom mimo dráhu šípu
        player.y = 200f

        repeat(60) {
            arrow.update(deltaTime = 0.05f, player = player)
        }

        assertEquals(player.maxHp, player.hp, 0.001f)
        assertFalse("Arrow should expire after exceeding maxRange", arrow.isActive)
        assertTrue(arrow.traveledDistance >= arrow.maxRange)
    }

    @Test
    fun testingLevelSpawnsDraugrBonebowFiresArrowsDropsXpAndResetsCleanly() {
        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)
        engine.startTestGame()

        val state = engine.gameState
        // Vypneme hráčov luk, aby lukostrelcov nezabil skôr než stihnú vystreliť
        state.toggleTestWeapon(com.example.tosurvivevalhalla.upgrades.UpgradeType.BOW_UPGRADE)

        assertTrue(state.enemySpawner.toggleTestEnemySpawn(DraugrBonebow.Config.typeId))
        engine.confirmTestSettings()

        // Spawne sa Draugr Lukostrelec
        repeat(15) { engine.update(0.05f) }
        val archers = state.enemySpawner.enemies.filterIsInstance<DraugrBonebow>()
        assertTrue(archers.isNotEmpty())
        assertEquals(state.enemySpawner.enemies.size, archers.size)

        // Umiestnime jedného do streleckého dosahu a necháme ho natiahnuť a vystreliť
        val archer = archers.first()
        archer.x = state.player.x + 450f
        archer.y = state.player.y
        archer.shootCooldownTimer = 0.05f

        var observedArrowInFlight = false
        repeat(20) {
            engine.update(0.05f)
            if (state.cursedArrows.isNotEmpty()) {
                observedArrowInFlight = true
            }
        }
        assertTrue("Expected DraugrBonebow to fire at least one CursedArrowProjectile", observedArrowInFlight)
        assertTrue(
            "Archer should keep roughly 380-520 px distance when positioned in range",
            hypot(archer.x - state.player.x, archer.y - state.player.y) >= 350f
        )

        // Zabitie Draugr Lukostrelca musí dropnúť 1 bežný XP orb
        val orbsBefore = state.xpOrbs.size
        archer.takeDamage(100)
        assertFalse(archer.isAlive)
        assertEquals(orbsBefore + 1, state.xpOrbs.size)
        assertEquals(XpOrbType.NORMAL, state.xpOrbs.last().type)

        // Reset vyčistí aj všetky aktívne prekliate šípy
        state.cursedArrows.add(CursedArrowProjectile(100f, 100f, 1f, 0f))
        state.reset()
        assertTrue(state.cursedArrows.isEmpty())
    }
}
