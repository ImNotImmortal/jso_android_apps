package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.game.GameEngine
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemySpawner
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.CursedArrowFireTrail
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.CursedArrowProjectile
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.DraugrBonebow
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadhuntsmanboss.BoneArrowRainZone
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadhuntsmanboss.DreadHuntsmanAttackType
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadhuntsmanboss.DreadHuntsmanBoss
import com.example.tosurvivevalhalla.player.Player
import com.example.tosurvivevalhalla.progression.XpOrbType
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs

class DreadHuntsmanBossTest {

    @Test
    fun baseConfigMatchesBossScalingAndDoubleSizeOfDraugrBonebow() {
        val cfg = DreadHuntsmanBoss.BASE_CONFIG
        assertEquals("dread_huntsman_boss", cfg.typeId)
        assertEquals("Dread Huntsman", cfg.name)
        assertTrue(cfg.isBoss)
        assertEquals(DraugrBonebow.BASE_CONFIG.baseHp * 28, cfg.baseHp)
        assertEquals(140, cfg.baseHp)
        assertEquals(DraugrBonebow.BASE_CONFIG.baseRadius * 2f, cfg.baseRadius, 0.001f)
        assertEquals(68f, cfg.baseRadius, 0.001f)
        assertEquals(DraugrBonebow.BASE_CONFIG.baseSpeed, cfg.baseSpeed, 0.001f)
        assertEquals(DraugrBonebow.BASE_CONFIG.typeId, cfg.hpScaleSourceTypeId)
        assertEquals(28, cfg.hpScaleMultiplier)
        assertEquals(100, DreadHuntsmanBoss.Config.requiredKillsCount)
        assertEquals(DraugrBonebow.BASE_CONFIG.typeId, DreadHuntsmanBoss.Config.requiredKillsTypeId)
    }

    @Test
    fun bossSpawnsAfter100DraugrBonebowKillsWith28xScaledHp() {
        val spawner = EnemySpawner()
        // Na Lvl 6 v 80 s má DraugrBonebow baseHp=5 * (1 + 1.0 + 0.5) = 12 HP -> boss = 28 * 12 = 336 HP
        spawner.update(
            deltaTime = 0.5f,
            playerX = 0f,
            playerY = 0f,
            playerRadius = 40f,
            screenWidth = 1080,
            screenHeight = 2400,
            survivalTimeSeconds = 0f,
            playerLevel = 1,
        )

        var killed = 0
        var guard = 0
        while (killed < 100 && guard < 150) {
            guard++
            spawner.update(
                deltaTime = 0.5f,
                playerX = 0f,
                playerY = 0f,
                playerRadius = 40f,
                screenWidth = 1080,
                screenHeight = 2400,
                survivalTimeSeconds = 80f,
                playerLevel = 6,
            )
            val archers = spawner.enemies.filter { it.isAlive && it.typeId == DraugrBonebow.Config.typeId }
            for (archer in archers) {
                if (killed < 100) {
                    archer.takeDamage(10_000)
                    killed++
                }
            }
        }
        assertEquals(100, spawner.getKilledCount(DraugrBonebow.Config.typeId))

        // Ďalší update spawne bossa Dread Huntsman s 28× aktuálnym škálovaným HP DraugrBonebow
        spawner.update(
            deltaTime = 0.5f,
            playerX = 0f,
            playerY = 0f,
            playerRadius = 40f,
            screenWidth = 1080,
            screenHeight = 2400,
            survivalTimeSeconds = 80f,
            playerLevel = 6,
        )

        val expectedArcherHp = spawner.getCurrentScaledHp(DraugrBonebow.Config.typeId, 80f, 6)
        val boss = spawner.enemies.firstOrNull { it is DreadHuntsmanBoss } as? DreadHuntsmanBoss
        assertTrue("Expected DreadHuntsmanBoss to spawn after 100 DraugrBonebow kills", boss != null)
        assertEquals(expectedArcherHp * 28, boss!!.maxHp)
    }

    @Test
    fun spell1CursedArrowDrawsFor045sAndDeals3Hp() {
        val player = Player(x = 0f, y = 0f)
        val boss = DreadHuntsmanBoss(x = 460f, y = 0f).apply {
            cursedArrowCooldownTimer = 0f
            fanVolleyCooldownTimer = 10f
            arrowRainCooldownTimer = 10f
        }
        val arrows = mutableListOf<CursedArrowProjectile>()
        val zones = mutableListOf<BoneArrowRainZone>()

        // Spustenie prípravy Prekliateho šípu
        boss.updateSpecialAttacks(0.05f, player, { arrows.add(it) }, { zones.add(it) })
        assertEquals(DreadHuntsmanAttackType.CURSED_ARROW, boss.activeAttack)
        assertTrue(boss.isDrawingSingleArrow)
        assertTrue(arrows.isEmpty())

        // Počas naťahovania stojí boss na mieste
        val prevX = boss.x
        boss.update(0.20f, player.x, player.y, player.radius)
        assertFalse(boss.isMoving)
        assertEquals(prevX, boss.x, 0.001f)

        // Pred 0.45 s ešte nevystrelí (0.25 s < 0.45 s)
        boss.updateSpecialAttacks(0.25f, player, { arrows.add(it) }, { zones.add(it) })
        assertTrue(arrows.isEmpty())

        // Po dosiahnutí 0.45 s vystrelí 1 rýchly nekonečný prierazný boss šíp (3 HP + horiaca stopa)
        boss.updateSpecialAttacks(0.20f, player, { arrows.add(it) }, { zones.add(it) })
        assertEquals(DreadHuntsmanAttackType.NONE, boss.activeAttack)
        assertEquals(1, arrows.size)
        assertTrue(zones.isEmpty())

        val arrow = arrows.first()
        assertTrue(arrow.isBossProjectile)
        assertTrue(arrow.piercesPlayer)
        assertTrue(arrow.leavesBurningTrail)
        assertTrue(arrow.maxRange.isInfinite())
        assertEquals(3.0f, arrow.damage, 0.001f)
        assertEquals(DreadHuntsmanBoss.CURSED_ARROW_SPEED, arrow.speed, 0.001f)

        // Zásah udelí 3 HP raz, ale šíp nezanikne a letí ďalej do nekonečna (cez 5000 px)
        val hpBefore = player.hp
        repeat(30) { arrow.update(0.05f, player) }
        assertTrue(arrow.hasHitPlayer)
        assertTrue(arrow.isActive)
        assertEquals(hpBefore - 3.0f, player.hp, 0.001f)

        repeat(200) { arrow.update(0.05f, player) }
        assertTrue("Expected infinite cursed arrow to remain active past 5000 px", arrow.isActive)
        assertTrue(arrow.traveledDistance > 5000f)
        assertEquals(hpBefore - 3.0f, player.hp, 0.001f)
    }

    @Test
    fun spell1CursedArrowLeaves5SecondBurningGroundThatDamagesPlayerStandingInIt() {
        val player = Player(x = 460f, y = 0f)
        val boss = DreadHuntsmanBoss(x = 0f, y = 0f).apply {
            cursedArrowCooldownTimer = 0f
            fanVolleyCooldownTimer = 10f
            arrowRainCooldownTimer = 10f
        }
        val arrows = mutableListOf<CursedArrowProjectile>()

        boss.updateSpecialAttacks(0.05f, player, { arrows.add(it) }, {})
        boss.updateSpecialAttacks(0.45f, player, { arrows.add(it) }, {})
        assertEquals(1, arrows.size)

        val arrow = arrows.first()
        val trail = CursedArrowFireTrail(arrow = arrow)
        assertEquals(5.0f, trail.burnDurationSeconds, 0.001f)
        assertEquals(1.0f, trail.damagePerTick, 0.001f)
        assertEquals(0.5f, trail.damageIntervalSeconds, 0.001f)

        // Presunieme hráča mimo dráhu, nech šíp najprv vytvorí horiacu stopu cez x = 260
        player.x = 0f
        player.y = 400f
        repeat(16) {
            arrow.update(0.05f, player)
            trail.update(0.05f, player)
        }
        assertFalse(trail.isPlayerInFire)
        assertEquals(player.maxHp, player.hp, 0.001f)
        assertTrue(trail.containsPoint(260f, 0f, 0f))

        // Hráč vstúpi na horiacu zem v trajektórii šípu a stojí tam 1.0 s -> utrpí 2× 1.0 HP = 2.0 HP
        player.x = 260f
        player.y = 0f
        val hpBeforeFire = player.hp
        repeat(20) {
            arrow.update(0.05f, player)
            trail.update(0.05f, player)
        }
        assertTrue(trail.isPlayerInFire)
        assertEquals(hpBeforeFire - 2.0f, player.hp, 0.001f)

        // Hráč odíde z ohňa -> prestane dostávať ohnivé poškodenie
        player.y = 400f
        val hpAfterLeaving = player.hp
        repeat(20) {
            arrow.update(0.05f, player)
            trail.update(0.05f, player)
        }
        assertFalse(trail.isPlayerInFire)
        assertEquals(hpAfterLeaving, player.hp, 0.001f)

        // Po uplynutí viac než 5.0 s od zapálenia bodu x = 260 tento bod dohorí,
        // zatiaľ čo čerstvo zapálená zem tesne za hrotom šípu stále horí
        repeat(80) {
            arrow.update(0.05f, player)
            trail.update(0.05f, player)
        }
        assertTrue(trail.isActive)
        assertFalse("Expected fire at x=260 to extinguish after 5 seconds", trail.containsPoint(260f, 0f, 0f))
        assertTrue("Expected freshly ignited ground near arrow to burn", trail.containsPoint(arrow.x - 20f, arrow.y, 0f))
    }

    @Test
    fun spell2FanVolleyFiresThreeArrowsIn30DegreeSpreadFor3HpEach() {
        val player = Player(x = 460f, y = 0f)
        val boss = DreadHuntsmanBoss(x = 0f, y = 0f).apply {
            cursedArrowCooldownTimer = 10f
            fanVolleyCooldownTimer = 0f
            arrowRainCooldownTimer = 10f
        }
        val arrows = mutableListOf<CursedArrowProjectile>()

        // Spustí prípravu Vejárovej salvy
        boss.updateSpecialAttacks(0.05f, player, { arrows.add(it) }, {})
        assertEquals(DreadHuntsmanAttackType.FAN_VOLLEY, boss.activeAttack)
        assertTrue(boss.isDrawingFanVolley)
        assertTrue(arrows.isEmpty())

        // Dokončí natiahnutie (0.55 s) -> vystrelí naraz 3 šípy v 30° rozptyle (-15°, 0°, +15°)
        boss.updateSpecialAttacks(0.55f, player, { arrows.add(it) }, {})
        assertEquals(DreadHuntsmanAttackType.NONE, boss.activeAttack)
        assertEquals(3, arrows.size)

        val sortedAngles = arrows.map { it.angleDeg }.sorted()
        assertEquals(-15f, sortedAngles[0], 0.2f)
        assertEquals(0f, sortedAngles[1], 0.2f)
        assertEquals(15f, sortedAngles[2], 0.2f)
        assertEquals(30f, abs(sortedAngles[2] - sortedAngles[0]), 0.3f)

        for (arrow in arrows) {
            assertTrue(arrow.isBossProjectile)
            assertEquals(3.0f, arrow.damage, 0.001f)
            assertTrue(abs(arrow.angleRad) <= (16.0 * PI / 180.0))
        }
    }

    @Test
    fun spell3BoneArrowRainMarksThree110PxCirclesSimultaneouslyAndDeals6HpAfter1Second() {
        val player = Player(x = 450f, y = 120f)
        val boss = DreadHuntsmanBoss(x = 0f, y = 0f).apply {
            cursedArrowCooldownTimer = 10f
            fanVolleyCooldownTimer = 10f
            arrowRainCooldownTimer = 0f
        }
        val zones = mutableListOf<BoneArrowRainZone>()

        // Spustí zoslanie Dažďa kostných šípov (zdvihnutie luku k oblohe)
        boss.updateSpecialAttacks(0.05f, player, {}, { zones.add(it) })
        assertEquals(DreadHuntsmanAttackType.ARROW_RAIN, boss.activeAttack)
        assertTrue(boss.isCastingArrowRain)
        assertTrue(zones.isEmpty())

        // Po 0.40 s sa vytvoria naraz 3 výstražné kruhy (polomer 110 px, varovanie 1.0 s, 6 HP)
        boss.updateSpecialAttacks(0.40f, player, {}, { zones.add(it) })
        assertEquals(DreadHuntsmanAttackType.NONE, boss.activeAttack)
        assertEquals(3, zones.size)

        // 1. kruh je priamo na pozícii hráča; všetky 3 majú polomer 110 px, varovanie 1.0 s, poškodenie 6 HP
        val centerZone = zones[0]
        assertEquals(player.x, centerZone.x, 0.001f)
        assertEquals(player.y, centerZone.y, 0.001f)
        for (z in zones) {
            assertEquals(110f, z.radius, 0.001f)
            assertEquals(1.0f, z.warningDurationSeconds, 0.001f)
            assertEquals(6.0f, z.damage, 0.001f)
        }

        // Všetky 3 miesta musia byť zreteľne oddelené (bez vzájomného prekrytia kruhov)
        for (i in zones.indices) {
            for (j in i + 1 until zones.size) {
                val dist = kotlin.math.hypot(zones[i].x - zones[j].x, zones[i].y - zones[j].y)
                assertTrue("Expected distinct non-overlapping rain zones, got dist=$dist", dist > 220f)
            }
        }

        // Po 0.90 s ešte nedopadlo -> bez poškodenia
        val hpBefore = player.hp
        zones.forEach { it.update(0.90f, player) }
        assertTrue(zones.none { it.hasImpacted })
        assertEquals(hpBefore, player.hp, 0.001f)

        // Po dovŕšení 1.0 s všetky 3 salvy dopadnú naraz a hráč v stredovom kruhu utrpí presne 6 HP
        zones.forEach { it.update(0.15f, player) }
        assertTrue(zones.all { it.hasImpacted })
        assertEquals(hpBefore - 6.0f, player.hp, 0.001f)

        // Ďalšie ticky už neudeľujú druhé poškodenie a po doznení sa zóny deaktivujú
        zones.forEach { it.update(0.60f, player) }
        assertEquals(hpBefore - 6.0f, player.hp, 0.001f)
        assertTrue(zones.none { it.isActive })

        // Overenie úniku z kruhu: ak hráč odíde mimo 110 px + player.radius, neutrpí poškodenie
        val dodgedPlayer = Player(x = 0f, y = 0f)
        val dodgedZone = BoneArrowRainZone(x = 0f, y = 0f)
        dodgedPlayer.x = 200f // > 110 + 40
        dodgedZone.update(1.05f, dodgedPlayer)
        assertTrue(dodgedZone.hasImpacted)
        assertEquals(dodgedPlayer.maxHp, dodgedPlayer.hp, 0.001f)
    }

    @Test
    fun testingLevelIntegratesDreadHuntsmanBossSpellsRedXpOrbAndReset() {
        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)
        engine.startTestGame()

        val state = engine.gameState
        state.toggleTestWeapon(UpgradeType.BOW_UPGRADE)

        assertTrue(state.enemySpawner.toggleTestEnemySpawn(DreadHuntsmanBoss.Config.typeId))
        engine.confirmTestSettings()

        engine.update(0.1f)
        val boss = state.enemySpawner.enemies.filterIsInstance<DreadHuntsmanBoss>().firstOrNull()
        assertTrue("Expected DreadHuntsmanBoss to spawn in TestingLevel", boss != null)
        boss!!

        // Umiestnime bossa do dostrelu a spustíme Prekliaty šíp (horiaca zem), Dážď kostných šípov aj Vejárovú salvu
        boss.x = state.player.x + 450f
        boss.y = state.player.y
        boss.cursedArrowCooldownTimer = 0.02f
        boss.arrowRainCooldownTimer = 0.70f
        boss.fanVolleyCooldownTimer = 1.60f

        var sawRainZone = false
        var sawArrows = false
        var sawFireTrail = false
        repeat(90) {
            engine.update(0.05f)
            if (state.boneArrowRainZones.isNotEmpty()) sawRainZone = true
            if (state.cursedArrows.isNotEmpty()) sawArrows = true
            if (state.cursedFireTrails.isNotEmpty()) sawFireTrail = true
        }
        assertTrue("Expected boss to spawn BoneArrowRainZone", sawRainZone)
        assertTrue("Expected boss to fire CursedArrowProjectile", sawArrows)
        assertTrue("Expected boss Spell 1 to leave CursedArrowFireTrail", sawFireTrail)

        // Smrť bossa musí dropnúť červený boss XP orb (+1 celý level)
        boss.takeDamage(100_000)
        assertFalse(boss.isAlive)
        assertTrue(state.xpOrbs.any { it.type == XpOrbType.LEVEL_UP_RED })

        // Reset vyčistí šípy, horiace stopy aj zóny dažďa šípov
        state.boneArrowRainZones.add(BoneArrowRainZone(100f, 100f))
        val testArrow = CursedArrowProjectile(100f, 100f, 1f, 0f, maxRange = Float.POSITIVE_INFINITY, piercesPlayer = true, leavesBurningTrail = true)
        state.cursedArrows.add(testArrow)
        state.cursedFireTrails.add(CursedArrowFireTrail(testArrow))
        state.reset()
        assertTrue(state.boneArrowRainZones.isEmpty())
        assertTrue(state.cursedArrows.isEmpty())
        assertTrue(state.cursedFireTrails.isEmpty())
    }
}
