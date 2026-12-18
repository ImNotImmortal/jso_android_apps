package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemySpawner
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.aurochs.TundraAurochs
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.jotunnaurochsboss.JotunnAurochsAttackType
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.jotunnaurochsboss.JotunnAurochsBoss
import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.player.Player
import com.example.tosurvivevalhalla.progression.XpOrbType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JotunnAurochsBossTest {

    @Test
    fun jotunnAurochsBossConfigMatchesSpecification() {
        val bossCfg = JotunnAurochsBoss.Config
        val aurochsCfg = TundraAurochs.Config

        assertEquals("jotunn_aurochs_boss", bossCfg.typeId)
        assertEquals("Jotunn Aurochs", bossCfg.name)
        assertTrue(bossCfg.isBoss)
        assertEquals(aurochsCfg.baseHp * 28, bossCfg.baseHp)
        assertEquals(aurochsCfg.typeId, bossCfg.hpScaleSourceTypeId)
        assertEquals(28, bossCfg.hpScaleMultiplier)
        assertEquals(aurochsCfg.typeId, bossCfg.requiredKillsTypeId)
        assertEquals(100, bossCfg.requiredKillsCount)
        assertEquals(1, bossCfg.maxTotalSpawns)
        assertEquals(1, bossCfg.maxActiveCount)
        assertEquals(5.0f, bossCfg.damagePerSecond, 0.001f)
        assertEquals(aurochsCfg.speed, bossCfg.speed, 0.001f)
        assertEquals(aurochsCfg.radius * 2.0f, bossCfg.radius, 0.001f)

        val boss = JotunnAurochsBoss()
        assertTrue(boss.isBoss)
        assertEquals("Jotunn Aurochs", boss.name)
        assertEquals(5.0f, boss.attackDamage, 0.001f)
        assertEquals(1.0f, boss.attackCooldownDuration, 0.001f)
        assertEquals(0.5f, boss.hpRegenPerSecond, 0.001f)
    }

    @Test
    fun bossHpIsTwentyEightTimesCurrentScaledTundraAurochsHpAndSpawnsAfter100Kills() {
        // Scenár A: T = 0 s, Lvl 1 -> TundraAurochs HP = 7 -> Boss HP = 196
        val spawnerBase = EnemySpawner()
        spawnerBase.update(0.5f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 0f, playerLevel = 1)
        killAurochsViaSpawner(spawnerBase, count = 99)
        spawnerBase.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 0f, playerLevel = 1)
        assertNull(spawnerBase.enemies.firstOrNull { it.typeId == JotunnAurochsBoss.Config.typeId })

        killAurochsViaSpawner(spawnerBase, count = 1)
        spawnerBase.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 0f, playerLevel = 1)

        val baseBoss = spawnerBase.enemies.firstOrNull { it.typeId == JotunnAurochsBoss.Config.typeId }
        assertNotNull(baseBoss)
        assertEquals(196, baseBoss!!.hp)
        assertEquals(196, baseBoss.maxHp)

        // Scenár B: T = 85 s (+50 %) a Lvl 6 (+100 %) -> TundraAurochs HP = floor(7 * 2.5) = 17 -> Boss HP = 476
        val spawnerScaled = EnemySpawner()
        spawnerScaled.update(0.5f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 0f, playerLevel = 1)
        killAurochsViaSpawner(spawnerScaled, count = 100)
        spawnerScaled.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 85f, playerLevel = 6)

        val scaledBoss = spawnerScaled.enemies.first { it.typeId == JotunnAurochsBoss.Config.typeId }
        assertEquals(476, scaledBoss.hp)
        assertEquals(476, scaledBoss.maxHp)
    }

    @Test
    fun meleeDealsFiveEverySecondAndRegeneratesHalfHpPerSecond() {
        val boss = JotunnAurochsBoss(hp = 200, maxHp = 200)
        val player = Player(x = 0f, y = 0f)

        // Kontaktný útok: 5 HP každú 1.0 s
        boss.performAttack(player)
        assertEquals(95.0f, player.hp, 0.001f)

        boss.update(0.5f, 0f, 0f)
        boss.performAttack(player)
        assertEquals(95.0f, player.hp, 0.001f)

        boss.update(0.5f, 0f, 0f)
        boss.performAttack(player)
        assertEquals(90.0f, player.hp, 0.001f)

        // Regenerácia: 0.5 HP/s -> +1 HP každé 2.0 s, nepresiahne maxHp
        boss.takeDamage(5) // 195 / 200
        assertEquals(195, boss.hp)

        boss.update(1.0f, 500f, 0f)
        assertEquals(195, boss.hp)

        boss.update(1.0f, 500f, 0f)
        assertEquals(196, boss.hp)

        boss.update(12.0f, 500f, 0f)
        assertEquals(200, boss.hp)
    }

    @Test
    fun attack1AurochsChargeTriggersAt75_50_25_Deals10SlowsPlayerBy50For3sAndHeals5Percent() {
        val boss = JotunnAurochsBoss(x = 0f, y = 0f, hp = 200, maxHp = 200)
        // Zneškodníme prahy pre útoky 2 a 3, aby sme izolovali čisto Aurochs Charge
        boss.nextStompThresholdIndex = JotunnAurochsBoss.STOMP_HP_THRESHOLDS.size
        boss.nextFrontSlamThresholdIndex = JotunnAurochsBoss.FRONT_SLAM_HP_THRESHOLDS.size

        val player = Player(x = 260f, y = 0f)

        // Na 76 % HP sa Charge ešte nespustí
        boss.takeDamage(48) // 152 / 200 = 76 %
        boss.updateSpecialAttacks(0.05f, player)
        assertEquals(JotunnAurochsAttackType.NONE, boss.activeAttack)

        // Na 75 % HP sa spustí Aurochs Charge
        boss.takeDamage(2) // 150 / 200 = 75 %
        boss.updateSpecialAttacks(0.05f, player)
        assertEquals(JotunnAurochsAttackType.AUROCHS_CHARGE, boss.activeAttack)
        assertTrue(boss.isTelegraphingCharge)

        // Prejdeme 0.75 s prípravou
        repeat(15) {
            boss.update(0.05f, player.x, player.y, player.radius)
            boss.updateSpecialAttacks(0.05f, player)
        }
        assertTrue(boss.isCharging)

        // Počas rozbehu boss nabehne na hráča na x = 260
        repeat(20) {
            if (boss.activeAttack == JotunnAurochsAttackType.AUROCHS_CHARGE) {
                boss.update(0.05f, player.x, player.y, player.radius)
                boss.updateSpecialAttacks(0.05f, player)
            }
        }

        // Hráč dostal presne 10 dmg, je spomalený o 50 px/s na 3.0 s a boss si obnovil 5 % maxHp (+10 HP)
        assertEquals(90.0f, player.hp, 0.001f)
        assertTrue(player.isSlowed)
        assertEquals(300.0f, player.effectiveMaxSpeed, 0.001f)
        assertEquals(3.0f, player.slowRemainingSeconds, 0.05f)
        // 150 + 10 (5 % z 200) = 160 (prípadne +0..1 HP pasívna regenerácia počas ~1 s)
        assertTrue("Boss should heal 5% maxHp (+10 HP) on charge hit, actual=${boss.hp}", boss.hp in 160..161)
        assertEquals(JotunnAurochsAttackType.NONE, boss.activeAttack)

        // Spomalenie trvá 3 sekundy, potom sa rýchlosť vráti na 350 px/s
        player.update(2.0f, 1f, 0f)
        assertTrue(player.isSlowed)
        assertEquals(300.0f, player.effectiveMaxSpeed, 0.001f)
        player.update(1.1f, 1f, 0f)
        assertFalse(player.isSlowed)
        assertEquals(350.0f, player.effectiveMaxSpeed, 0.001f)

        // Opätovný pokles na 75 % nesmie znova spustiť už použitý 75 % prah
        boss.hp = 150
        boss.updateSpecialAttacks(0.05f, player)
        assertEquals(JotunnAurochsAttackType.NONE, boss.activeAttack)

        // Prah 50 % a 25 % spustia Charge znova
        boss.hp = 100
        boss.updateSpecialAttacks(0.05f, player)
        assertEquals(JotunnAurochsAttackType.AUROCHS_CHARGE, boss.activeAttack)

        // Simulujeme dokončenie 50 % Charge mimo hráča
        player.x = 0f
        player.y = 2000f
        repeat(60) {
            boss.update(0.05f, player.x, player.y, player.radius)
            boss.updateSpecialAttacks(0.05f, player)
        }
        assertEquals(JotunnAurochsAttackType.NONE, boss.activeAttack)

        boss.hp = 50 // 25 %
        boss.updateSpecialAttacks(0.05f, player)
        assertEquals(JotunnAurochsAttackType.AUROCHS_CHARGE, boss.activeAttack)
    }

    @Test
    fun attack2CrushingStompPausesOneSecondAndEmitsTwoConsecutiveWaves130And200PxFor5DmgEach() {
        // Test 1: hráč vnútri oboch vĺn (100 px) -> dostane 5 + 5 = 10 dmg, boss stojí 1 s a potom ide ďalej
        val bossNear = JotunnAurochsBoss(x = 0f, y = 0f, hp = 200, maxHp = 200)
        bossNear.nextChargeThresholdIndex = JotunnAurochsBoss.CHARGE_HP_THRESHOLDS.size
        bossNear.nextFrontSlamThresholdIndex = JotunnAurochsBoss.FRONT_SLAM_HP_THRESHOLDS.size
        val playerNear = Player(x = 100f, y = 0f)

        bossNear.hp = 180 // 90 % HP
        bossNear.updateSpecialAttacks(0.05f, playerNear)
        assertEquals(JotunnAurochsAttackType.CRUSHING_STOMP, bossNear.activeAttack)

        val startX = bossNear.x
        // Prvých 0.50 s -> boss stojí, 1. vlna (130 px) už trafila (5 HP), 2. ešte nie
        repeat(9) {
            bossNear.update(0.05f, 500f, 0f)
            bossNear.updateSpecialAttacks(0.05f, playerNear)
        }
        assertEquals(startX, bossNear.x, 0.001f)
        assertEquals(95.0f, playerNear.hp, 0.001f)
        assertTrue(bossNear.stompWave1Fired)
        assertFalse(bossNear.stompWave2Fired)

        // Do konca 1.0 s pauzy -> 2. vlna (200 px) trafí za ďalších 5 HP a potom útok skončí
        repeat(11) {
            bossNear.update(0.05f, 500f, 0f)
            bossNear.updateSpecialAttacks(0.05f, playerNear)
        }
        assertEquals(90.0f, playerNear.hp, 0.001f)
        assertEquals(JotunnAurochsAttackType.NONE, bossNear.activeAttack)

        // Po skončení 1 s pauzy boss opäť naháňa hráča
        bossNear.update(0.2f, 500f, 0f)
        assertTrue("Boss should resume chasing player after 1s stomp", bossNear.x > startX + 20f)

        // Test 2: hráč na 160 px -> mimo 1. vlny (130 px), ale vnútri 2. vlny (200 px) -> dostane presne 5 dmg
        val playerMid = Player(x = 160f, y = 0f)
        bossNear.x = 0f
        bossNear.hp = 120 // 60 % HP
        repeat(22) {
            bossNear.update(0.05f, playerMid.x, playerMid.y)
            bossNear.updateSpecialAttacks(0.05f, playerMid)
        }
        assertEquals(95.0f, playerMid.hp, 0.001f)

        // Test 3: hráč na 240 px -> mimo oboch vĺn (>200 px) -> 0 dmg pri 40 % HP
        val playerFar = Player(x = 240f, y = 0f)
        bossNear.x = 0f
        bossNear.hp = 80 // 40 % HP
        repeat(22) {
            bossNear.update(0.05f, playerFar.x, playerFar.y)
            bossNear.updateSpecialAttacks(0.05f, playerFar)
        }
        assertEquals(100.0f, playerFar.hp, 0.001f)
    }

    @Test
    fun attack3FrontHoofSlamTriggersAt95_50_20_AndDeals10DmgWithin500Px() {
        val boss = JotunnAurochsBoss(x = 0f, y = 0f, hp = 200, maxHp = 200)
        boss.nextChargeThresholdIndex = JotunnAurochsBoss.CHARGE_HP_THRESHOLDS.size
        boss.nextStompThresholdIndex = JotunnAurochsBoss.STOMP_HP_THRESHOLDS.size

        // Hráč na 480 px (v dosahu 500 px) pri 95 % HP -> dostane 10 dmg
        val playerInside = Player(x = 480f, y = 0f)
        boss.hp = 190 // 95 %
        repeat(22) {
            boss.update(0.05f, playerInside.x, playerInside.y)
            boss.updateSpecialAttacks(0.05f, playerInside)
        }
        assertEquals(90.0f, playerInside.hp, 0.001f)
        assertEquals(JotunnAurochsAttackType.NONE, boss.activeAttack)

        // Hráč na 540 px (mimo dosah 500 px) pri 50 % HP -> 0 dmg
        val playerOutside = Player(x = 540f, y = 0f)
        boss.x = 0f
        boss.hp = 100 // 50 %
        repeat(22) {
            boss.update(0.05f, playerOutside.x, playerOutside.y)
            boss.updateSpecialAttacks(0.05f, playerOutside)
        }
        assertEquals(100.0f, playerOutside.hp, 0.001f)

        // Hráč na 300 px pri 20 % HP -> dostane 10 dmg
        val playerClose = Player(x = 300f, y = 0f)
        boss.x = 0f
        boss.hp = 40 // 20 %
        repeat(22) {
            boss.update(0.05f, playerClose.x, playerClose.y)
            boss.updateSpecialAttacks(0.05f, playerClose)
        }
        assertEquals(90.0f, playerClose.hp, 0.001f)
    }

    @Test
    fun overlapping50PercentThresholdQueuesBothChargeAndFrontHoofSlam() {
        val boss = JotunnAurochsBoss(x = 0f, y = 0f, hp = 200, maxHp = 200)
        // Predstierame, že prahy nad 50 % (95 %, 90 %, 75 %, 60 %) už prebehli
        boss.nextChargeThresholdIndex = 1 // ďalší = 50 %
        boss.nextStompThresholdIndex = 2 // ďalší = 40 %
        boss.nextFrontSlamThresholdIndex = 1 // ďalší = 50 %

        val player = Player(x = 220f, y = 0f)
        boss.hp = 100 // presne 50 % HP

        boss.updateSpecialAttacks(0.05f, player)
        assertEquals(JotunnAurochsAttackType.AUROCHS_CHARGE, boss.activeAttack)

        var sawFrontSlamAfterCharge = false
        repeat(80) {
            boss.update(0.05f, player.x, player.y, player.radius)
            boss.updateSpecialAttacks(0.05f, player)
            if (boss.activeAttack == JotunnAurochsAttackType.FRONT_HOOF_SLAM) {
                sawFrontSlamAfterCharge = true
            }
        }

        assertTrue("Front-Hoof Slam should execute right after Aurochs Charge at 50% HP", sawFrontSlamAfterCharge)
        // 10 dmg z Charge + 10 dmg z Front-Hoof Slam (hráč zostal v dosahu 500 px) = 20 dmg
        assertEquals(80.0f, player.hp, 0.001f)
    }

    @Test
    fun testingLevelWithJotunnAurochsBossEnabledSpawnsSingleBossAndDropsRedOrbOnDeath() {
        val state = GameState(initialLevel = com.example.tosurvivevalhalla.levels.testing.TestingLevel).apply {
            screenWidth = 1080
            screenHeight = 2400
            enemySpawner.toggleTestEnemySpawn(JotunnAurochsBoss.Config.typeId)
        }

        state.update(0.1f)
        assertEquals(1, state.enemySpawner.enemies.size)
        val boss = state.enemySpawner.enemies.first()
        assertTrue(boss is JotunnAurochsBoss)
        assertEquals("Jotunn Aurochs", boss.name)

        boss.takeDamage(10_000)
        assertTrue(state.xpOrbs.any { it.type == XpOrbType.LEVEL_UP_RED })
    }

    private fun killAurochsViaSpawner(spawner: EnemySpawner, count: Int) {
        repeat(count) {
            val aurochs = TundraAurochs()
            spawner.enemies.add(aurochs)
            aurochs.takeDamage(10_000)
        }
    }
}
