package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemySpawner
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.alphawildwolfboss.AlphaWildWolfBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.alphawildwolfboss.AlphaWolfChargeState
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf.WildWolf
import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.player.Player
import com.example.tosurvivevalhalla.progression.XpOrbType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlphaWildWolfBossTest {

    @Test
    fun alphaWildWolfBossConfigMatchesWildWolfAttributesWithBossHpAndDoubleSize() {
        val bossCfg = AlphaWildWolfBoss.Config
        val wolfCfg = WildWolf.Config

        assertEquals("alpha_wild_wolf_boss", bossCfg.typeId)
        assertEquals(AlphaWildWolfBoss.BOSS_NAME, bossCfg.name)
        assertTrue(bossCfg.isBoss)
        assertEquals(2.0f, AlphaWildWolfBoss.SIZE_MULTIPLIER, 0.001f)
        assertEquals(wolfCfg.radius * 2.0f, bossCfg.radius, 0.001f)
        assertEquals(260f, bossCfg.speed, 0.001f)
        assertEquals(wolfCfg.damagePerSecond, bossCfg.damagePerSecond, 0.001f)
        assertEquals(0.40f, bossCfg.critChance, 0.001f)
        assertEquals(1, bossCfg.maxTotalSpawns)
        assertEquals(1, bossCfg.maxActiveCount)
        assertEquals(wolfCfg.typeId, bossCfg.requiredKillsTypeId)
        assertEquals(100, bossCfg.requiredKillsCount)
        assertEquals(wolfCfg.typeId, bossCfg.hpScaleSourceTypeId)
        assertEquals(30, bossCfg.hpScaleMultiplier)
        assertEquals(wolfCfg.baseHp * 30, bossCfg.baseHp)

        val boss = AlphaWildWolfBoss()
        assertTrue(boss.isBoss)
        assertEquals(AlphaWildWolfBoss.BOSS_NAME, boss.name)
        assertEquals(260f, boss.speed, 0.001f)
        assertEquals(wolfCfg.radius * 2.0f, boss.radius, 0.001f)
        assertEquals(wolfCfg.damagePerSecond, boss.attackDamage, 0.001f)
        assertEquals(0.40f, boss.critChance, 0.001f)
        assertEquals(120, boss.hp)
    }

    @Test
    fun alphaWildWolfBossSpawnsOncePerRunAfter100WildWolfKills() {
        val spawner = EnemySpawner()

        // Zabijeme 99 WildWolf a 25 WalkingTree -> Alfa Wild Wolf sa ešte nesmie spawnúť
        killWolvesViaSpawner(spawner, count = 99, survivalTime = 10f, playerLevel = 1)
        repeat(25) {
            val tree = WalkingTree()
            spawner.enemies.add(tree)
            tree.takeDamage(1000)
        }
        spawner.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 10f, playerLevel = 1)

        assertEquals(99, spawner.getKilledCount(WildWolf.Config.typeId))
        assertNull(spawner.enemies.firstOrNull { it.typeId == AlphaWildWolfBoss.Config.typeId })

        // Zabijeme 100. WildWolf -> Alfa Wild Wolf sa okamžite spawne
        killWolvesViaSpawner(spawner, count = 1, survivalTime = 10f, playerLevel = 1)
        spawner.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 10f, playerLevel = 1)

        val boss = spawner.enemies.firstOrNull { it.typeId == AlphaWildWolfBoss.Config.typeId }
        assertNotNull("AlphaWildWolfBoss should spawn after 100 WildWolf kills", boss)
        assertTrue(boss!!.isBoss)
        assertEquals(260f, boss.speed, 0.001f)
        assertEquals(WildWolf.Config.radius * 2.0f, boss.radius, 0.001f)
        assertEquals(WildWolf.Config.damagePerSecond, boss.attackDamage, 0.001f)
        assertEquals(0.40f, boss.critChance, 0.001f)

        // Po zabití bossa a ďalších 120 WildWolf sa už druhýkrát v tej istej hre nespawne
        boss.takeDamage(10_000)
        killWolvesViaSpawner(spawner, count = 120, survivalTime = 20f, playerLevel = 1)
        spawner.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 20f, playerLevel = 1)

        assertNull(
            "AlphaWildWolfBoss must only spawn once per run",
            spawner.enemies.firstOrNull { it.typeId == AlphaWildWolfBoss.Config.typeId }
        )

        // Po resete sa počítadlo resetuje a po 100 zabitiach sa boss opäť raz spawne
        spawner.reset()
        assertEquals(0, spawner.getKilledCount(WildWolf.Config.typeId))
        killWolvesViaSpawner(spawner, count = 100, survivalTime = 5f, playerLevel = 1)
        spawner.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 5f, playerLevel = 1)
        assertNotNull(
            "AlphaWildWolfBoss should spawn again after reset and 100 wolf kills",
            spawner.enemies.firstOrNull { it.typeId == AlphaWildWolfBoss.Config.typeId }
        )
    }

    @Test
    fun alphaWildWolfBossHpIsThirtyTimesCurrentScaledWildWolfHp() {
        // Scenár A: T = 0s, Level 1 -> WildWolf aktuálne HP = 4 -> Boss HP = 30 * 4 = 120
        val spawnerBase = EnemySpawner()
        spawnerBase.update(0.5f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 0f, playerLevel = 1)
        killWolvesViaSpawner(spawnerBase, count = 100, survivalTime = 0f, playerLevel = 1)
        spawnerBase.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 0f, playerLevel = 1)

        val baseBoss = spawnerBase.enemies.first { it.typeId == AlphaWildWolfBoss.Config.typeId }
        assertEquals(120, baseBoss.hp)
        assertEquals(120, baseBoss.maxHp)

        // Scenár B: WildWolf odomknutý na Lvl 1, teraz T = 85s (+50%) a Lvl 6 (+100%)
        // WildWolf aktuálne HP = floor(4 * 2.5) = 10 -> Boss HP = 30 * 10 = 300
        val spawnerScaled = EnemySpawner()
        spawnerScaled.update(0.5f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 0f, playerLevel = 1)
        killWolvesViaSpawner(spawnerScaled, count = 100, survivalTime = 85f, playerLevel = 6)
        spawnerScaled.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 85f, playerLevel = 6)

        val scaledBoss = spawnerScaled.enemies.first { it.typeId == AlphaWildWolfBoss.Config.typeId }
        assertEquals(300, scaledBoss.hp)
        assertEquals(300, scaledBoss.maxHp)

        // Scenár C: T = 170s (+100%) a Lvl 9 (+200%) -> WildWolf HP = floor(4 * 4.0) = 16 -> Boss HP = 480
        val spawnerHigh = EnemySpawner()
        spawnerHigh.update(0.5f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 0f, playerLevel = 1)
        killWolvesViaSpawner(spawnerHigh, count = 100, survivalTime = 170f, playerLevel = 9)
        spawnerHigh.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 170f, playerLevel = 9)

        val highBoss = spawnerHigh.enemies.first { it.typeId == AlphaWildWolfBoss.Config.typeId }
        assertEquals(480, highBoss.hp)
        assertEquals(480, highBoss.maxHp)
    }

    @Test
    fun alphaWildWolfBossDealsWildWolfDamageAndCrit() {
        val boss = AlphaWildWolfBoss()

        boss.critChance = 1.0f
        val playerCrit = Player()
        boss.performAttack(playerCrit)
        assertEquals(96f, playerCrit.hp, 0.001f)

        boss.critChance = 0.0f
        boss.attackCooldownTimer = 0f
        val playerNormal = Player()
        boss.performAttack(playerNormal)
        assertEquals(98f, playerNormal.hp, 0.001f)
    }

    @Test
    fun killingAlphaWildWolfBossDropsRedLevelUpOrb() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }
        state.player.level = 10
        state.player.xp = 15
        state.player.xpToNextLevel = 50

        killWolvesViaSpawner(state.enemySpawner, count = 100, survivalTime = 30f, playerLevel = 10)
        state.enemySpawner.update(0.1f, state.player.x, state.player.y, state.player.radius, 1080, 2400, 30f, 10)

        val boss = state.enemySpawner.enemies.firstOrNull { it.typeId == AlphaWildWolfBoss.Config.typeId }
        assertNotNull(boss)

        state.xpOrbs.clear()
        boss!!.x = state.player.x
        boss.y = state.player.y
        boss.takeDamage(boss.maxHp)

        assertFalse(boss.isAlive)
        assertEquals(1, state.xpOrbs.size)
        assertEquals(XpOrbType.LEVEL_UP_RED, state.xpOrbs.first().type)

        state.update(0.016f)
        assertEquals(11, state.player.level)
        assertTrue(state.isLevelUpModalOpen)
    }

    @Test
    fun testingLevelWithAlphaWildWolfBossEnabledSpawnsExclusivelyAlphaWildWolfBossImmediately() {
        val spawner = EnemySpawner(com.example.tosurvivevalhalla.levels.testing.TestingLevel).apply {
            toggleTestEnemySpawn(AlphaWildWolfBoss.Config.typeId)
        }

        for (i in 1..20) {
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

        assertEquals(1, spawner.enemies.size)
        val boss = spawner.enemies.first()
        assertTrue(boss.isBoss)
        assertEquals(AlphaWildWolfBoss.Config.typeId, boss.typeId)
        assertEquals(120, boss.hp)
    }

    @Test
    fun chargeAttackShowsTelegraphArrowThenHitsPlayerForExactTenDamage() {
        val boss = AlphaWildWolfBoss(x = 0f, y = 0f).apply {
            chargeCooldownTimer = 0f
        }
        val player = Player(x = 400f, y = 0f)

        // 1. Spustenie útoku -> prepne sa do fázy TELEGRAPHING (zobrazená šípka smerom doprava na hráča)
        boss.updateChargeAttack(0.05f, player)
        assertEquals(AlphaWolfChargeState.TELEGRAPHING, boss.chargeState)
        assertTrue(boss.isTelegraphingCharge)
        assertEquals(1f, boss.chargeDirX, 0.01f)
        assertEquals(0f, boss.chargeDirY, 0.01f)
        assertEquals(400f + AlphaWildWolfBoss.CHARGE_OVERSHOOT_DISTANCE, boss.chargeTargetDistance, 0.1f)

        // Počas prípravy boss stojí na mieste a neuberá hráčovi HP
        boss.update(0.5f, player.x, player.y, player.radius)
        boss.updateChargeAttack(0.5f, player)
        assertEquals(0f, boss.x, 0.01f)
        assertEquals(100f, player.hp, 0.01f)
        assertEquals(AlphaWolfChargeState.TELEGRAPHING, boss.chargeState)

        // 2. Po uplynutí času šípky sa boss rozbehne (CHARGING)
        boss.updateChargeAttack(AlphaWildWolfBoss.CHARGE_TELEGRAPH_DURATION_SECONDS, player)
        assertEquals(AlphaWolfChargeState.CHARGING, boss.chargeState)
        assertTrue(boss.isCharging)

        // 3. Simulujeme kroky rozbehu, kým boss trafí hráča
        var steps = 0
        while (boss.chargeState == AlphaWolfChargeState.CHARGING && steps < 40) {
            boss.update(0.05f, player.x, player.y, player.radius)
            boss.performAttack(player) // bežný melee nesmie zdvojiť poškodenie počas rozbehu
            boss.updateChargeAttack(0.05f, player)
            steps++
        }

        // Hráč dostal presne 10 poškodenia (100 -> 90) a rozbeh sa po zásahu ukončil
        assertEquals(90f, player.hp, 0.01f)
        assertTrue(boss.hasHitPlayerDuringCharge)
        assertEquals(AlphaWolfChargeState.IDLE, boss.chargeState)
        assertTrue(boss.attackCooldownTimer > 0f)
    }

    @Test
    fun chargeAttackOvershootsPastPlayerWhenPlayerDodges() {
        val boss = AlphaWildWolfBoss(x = 0f, y = 0f).apply {
            chargeCooldownTimer = 0f
        }
        val player = Player(x = 400f, y = 0f)

        // 1. Boss zamieri na pozíciu (400, 0) a zobrazí šípku
        boss.updateChargeAttack(0.05f, player)
        assertEquals(AlphaWolfChargeState.TELEGRAPHING, boss.chargeState)
        val expectedOvershootX = 400f + AlphaWildWolfBoss.CHARGE_OVERSHOOT_DISTANCE

        // 2. Hráč počas nápovedy uhne do strany mimo dráhu rozbehu
        player.y = 300f

        // 3. Boss odštartuje rozbeh po pôvodnej osi X a musí prebehnúť za pôvodnú pozíciu hráča (400 + 400 = 800)
        boss.updateChargeAttack(AlphaWildWolfBoss.CHARGE_TELEGRAPH_DURATION_SECONDS, player)
        assertEquals(AlphaWolfChargeState.CHARGING, boss.chargeState)

        var steps = 0
        while (boss.chargeState == AlphaWolfChargeState.CHARGING && steps < 60) {
            boss.update(0.05f, player.x, player.y, player.radius)
            boss.updateChargeAttack(0.05f, player)
            steps++
        }

        // Hráč neutrpel žiadne poškodenie a boss prebehol kus za pôvodnú pozíciu hráča
        assertEquals(100f, player.hp, 0.01f)
        assertFalse(boss.hasHitPlayerDuringCharge)
        assertEquals(expectedOvershootX, boss.x, 1.5f)
        assertEquals(0f, boss.y, 0.5f)
        assertEquals(AlphaWolfChargeState.RECOVERING, boss.chargeState)

        // Po krátkom dobrzdení sa boss vráti do IDLE s nastaveným cooldownom
        boss.updateChargeAttack(AlphaWildWolfBoss.CHARGE_RECOVERY_DURATION_SECONDS + 0.05f, player)
        assertEquals(AlphaWolfChargeState.IDLE, boss.chargeState)
        assertEquals(AlphaWildWolfBoss.CHARGE_COOLDOWN_SECONDS, boss.chargeCooldownTimer, 0.01f)
    }

    @Test
    fun packHowlTriggersEvery25PercentHpLostAndBuffsBossAndWolvesWithoutStopping() {
        val boss = AlphaWildWolfBoss(x = 0f, y = 0f, hp = 100, maxHp = 100).apply {
            chargeCooldownTimer = 99f // izolujeme test zavytia od rozbehu
        }
        val wolf1 = WildWolf(x = 120f, y = 50f)
        val wolf2 = WildWolf(x = -200f, y = 80f)
        val tree = WalkingTree(x = 150f, y = -100f)
        val allEnemies = listOf(boss, wolf1, wolf2, tree)

        // 0. Pri 100 % ani 76 % HP sa zavytie ešte nespustí
        boss.updateHowlAttack(0.1f, allEnemies)
        assertFalse(boss.isHowlingAnimationActive)
        assertFalse(boss.isHowlBuffActive)

        boss.takeDamage(24) // 76 / 100 HP
        boss.updateHowlAttack(0.1f, allEnemies)
        assertFalse(boss.isHowlingAnimationActive)
        assertFalse(boss.isHowlBuffActive)

        // 1. Pokles na 75 % HP -> 1. zavytie
        boss.takeDamage(1) // 75 / 100 HP
        boss.updateHowlAttack(0.05f, allEnemies)
        assertTrue(boss.isHowlingAnimationActive)
        assertTrue(boss.isHowlBuffActive)
        assertTrue(wolf1.isHowlBuffActive)
        assertTrue(wolf2.isHowlBuffActive)
        assertFalse("WalkingTree must not receive wolf howl buff", tree.isHowlBuffActive)
        assertEquals(0.50f, boss.nextHowlHpThreshold, 0.001f)

        // Overenie zvýšených atribútov (+10 speed, +5 damage, +30 % crit)
        assertEquals(270f, boss.speed, 0.001f)
        assertEquals(7.0f, boss.attackDamage, 0.001f)
        assertEquals(0.70f, boss.critChance, 0.001f)

        assertEquals(220f, wolf1.speed, 0.001f)
        assertEquals(7.0f, wolf1.attackDamage, 0.001f)
        assertEquals(0.40f, wolf1.critChance, 0.001f)

        assertEquals(220f, wolf2.speed, 0.001f)
        assertEquals(7.0f, wolf2.attackDamage, 0.001f)
        assertEquals(0.40f, wolf2.critChance, 0.001f)

        // 2. Boss sa pri zavytí NEZASTAVÍ — pokračuje v pohybe k hráčovi zvýšenou rýchlosťou (270 px/s)
        boss.update(0.5f, targetX = 1000f, targetY = 0f, playerRadius = 40f)
        assertTrue(boss.isMoving)
        assertEquals(135f, boss.x, 1.0f)

        // 3. Po uplynutí dĺžky animácie (1.4 s) animácia skončí, ale 10 s buff stále trvá
        boss.updateHowlAttack(AlphaWildWolfBoss.HOWL_ANIM_DURATION_SECONDS, allEnemies)
        assertFalse(boss.isHowlingAnimationActive)
        assertTrue(boss.isHowlBuffActive)

        // 4. Po uplynutí 10 sekúnd sa atribúty bossa aj ostatných vlkov vrátia presne na pôvodné hodnoty
        boss.update(9.6f, targetX = 5000f, targetY = 0f, playerRadius = 40f)
        wolf1.update(10.1f, targetX = 5000f, targetY = 0f, playerRadius = 40f)
        wolf2.update(10.1f, targetX = 5000f, targetY = 0f, playerRadius = 40f)

        assertFalse(boss.isHowlBuffActive)
        assertEquals(260f, boss.speed, 0.001f)
        assertEquals(2.0f, boss.attackDamage, 0.001f)
        assertEquals(0.40f, boss.critChance, 0.001f)

        assertFalse(wolf1.isHowlBuffActive)
        assertEquals(210f, wolf1.speed, 0.001f)
        assertEquals(2.0f, wolf1.attackDamage, 0.001f)
        assertEquals(0.10f, wolf1.critChance, 0.001f)

        // 5. Pokles na 50 % HP -> 2. zavytie
        boss.takeDamage(25) // 50 / 100 HP
        boss.updateHowlAttack(0.05f, allEnemies)
        assertTrue(boss.isHowlingAnimationActive)
        assertTrue(boss.isHowlBuffActive)
        assertTrue(wolf1.isHowlBuffActive)
        assertEquals(0.25f, boss.nextHowlHpThreshold, 0.001f)

        // Dokončíme animáciu a necháme vypršať 2. buff
        boss.updateHowlAttack(AlphaWildWolfBoss.HOWL_ANIM_DURATION_SECONDS, allEnemies)
        boss.update(10.1f, targetX = 5000f, targetY = 0f, playerRadius = 40f)
        assertFalse(boss.isHowlBuffActive)

        // 6. Pokles na 25 % HP -> 3. zavytie
        boss.takeDamage(25) // 25 / 100 HP
        boss.updateHowlAttack(0.05f, allEnemies)
        assertTrue(boss.isHowlingAnimationActive)
        assertTrue(boss.isHowlBuffActive)
        assertEquals(0.0f, boss.nextHowlHpThreshold, 0.001f)

        // 7. Ďalšie poškodenie (1 / 100 HP) už nespustí 4. zavytie
        boss.updateHowlAttack(AlphaWildWolfBoss.HOWL_ANIM_DURATION_SECONDS, allEnemies)
        boss.update(10.1f, targetX = 5000f, targetY = 0f, playerRadius = 40f)
        boss.takeDamage(24) // 1 / 100 HP
        boss.updateHowlAttack(0.05f, allEnemies)
        assertFalse(boss.isHowlingAnimationActive)
        assertFalse(boss.isHowlBuffActive)
    }

    @Test
    fun summonExtraWolvesTriggersAt70And45PercentHpWithCurrentWildWolfStatsOutsideCap() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
            survivalTimeSeconds = 85f // +50 % time scaling
            player.level = 6          // +100 % level scaling (odomknuté na leveli 1)
            player.x = 0f
            player.y = 0f
        }

        // Inicializujeme odomknutie WildWolf na leveli 1 a naplníme bežný limit 15 ks na mape
        state.enemySpawner.update(0.5f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 0f, playerLevel = 1)
        val expectedWolfHp = state.enemySpawner.getCurrentScaledHp(
            WildWolf.Config.typeId,
            survivalTimeSeconds = 85f,
            playerLevel = 6
        )
        assertEquals(10, expectedWolfHp)

        state.enemySpawner.enemies.clear()
        repeat(WildWolf.Config.maxActiveCount!!) { idx ->
            state.enemySpawner.enemies.add(
                WildWolf(x = 600f + idx * 10f, y = 600f, hp = expectedWolfHp, maxHp = expectedWolfHp)
            )
        }
        assertEquals(15, state.enemySpawner.enemies.count { it is WildWolf && it.countsTowardSpawnLimit })

        // Pridáme bossa na 100 HP
        val boss = AlphaWildWolfBoss(x = 300f, y = 200f, hp = 100, maxHp = 100).apply {
            chargeCooldownTimer = 99f
            nextHowlHpThreshold = 0f // izolujeme test 3. útoku od zavytia
        }
        state.enemySpawner.enemies.add(boss)

        // 1. Pri 71 % HP sa extra vlci ešte nespawnujú
        boss.takeDamage(29) // 71 / 100 HP
        state.update(0.016f)
        assertEquals(0, state.enemySpawner.enemies.count { it is WildWolf && !it.countsTowardSpawnLimit })
        assertEquals(0, boss.nextSummonThresholdIndex)

        // 2. Pri 70 % HP sa okolo bossa spawne presne 6 extra vlkov nad rámec 15-kusového limitu
        boss.takeDamage(1) // 70 / 100 HP
        state.update(0.016f)
        val firstWaveSummons = state.enemySpawner.enemies.filter { it is WildWolf && !it.countsTowardSpawnLimit }
        assertEquals(6, firstWaveSummons.size)
        assertEquals(1, boss.nextSummonThresholdIndex)
        assertTrue(boss.isSummonAnimationActive)

        // Overenie, že všetkých 6 extra vlkov má presné aktuálne atribúty WildWolf a leží okolo bossa
        for (wolf in firstWaveSummons) {
            assertEquals(WildWolf.Config.typeId, wolf.typeId)
            assertEquals(expectedWolfHp, wolf.hp)
            assertEquals(expectedWolfHp, wolf.maxHp)
            assertEquals(WildWolf.Config.speed, wolf.speed, 0.001f)
            assertEquals(WildWolf.Config.damagePerSecond, wolf.attackDamage, 0.001f)
            assertEquals(WildWolf.Config.critChance, wolf.critChance, 0.001f)
            assertEquals(WildWolf.Config.radius, wolf.radius, 0.001f)
            assertFalse(wolf.isBoss)
            assertFalse(wolf.countsTowardSpawnLimit)
        }

        // Celkovo je na mape 15 bežných + 6 extra = 21 vlkov
        assertEquals(21, state.enemySpawner.enemies.count { it is WildWolf && it.isAlive })

        // 3. Pri 46 % HP sa druhá vlna ešte nespustí
        boss.takeDamage(24) // 46 / 100 HP
        state.update(0.016f)
        assertEquals(6, state.enemySpawner.enemies.count { it is WildWolf && !it.countsTowardSpawnLimit })

        // 4. Pri 45 % HP sa spawne druhá vlna ďalších 6 extra vlkov (spolu 12 extra vlkov)
        boss.takeDamage(1) // 45 / 100 HP
        state.update(0.016f)
        assertEquals(12, state.enemySpawner.enemies.count { it is WildWolf && !it.countsTowardSpawnLimit })
        assertEquals(2, boss.nextSummonThresholdIndex)

        // 5. Pri ďalšom poklese HP (napr. 20 % a 5 %) sa už žiadni ďalší extra vlci nespawnujú (len 2×)
        boss.takeDamage(25) // 20 / 100 HP
        state.update(0.016f)
        boss.takeDamage(15) // 5 / 100 HP
        state.update(0.016f)
        assertEquals(12, state.enemySpawner.enemies.count { it is WildWolf && !it.countsTowardSpawnLimit })
    }

    @Test
    fun summonedExtraWolvesDoNotBlockNormalWildWolfMaxActiveCap() {
        val spawner = EnemySpawner(com.example.tosurvivevalhalla.levels.testing.TestingLevel).apply {
            toggleTestEnemySpawn(WildWolf.Config.typeId)
        }

        // Najprv spawne boss 6 extra vlkov nad rámec limitu
        val extraWolves = spawner.spawnExtraWolvesAround(
            centerX = 0f,
            centerY = 0f,
            count = AlphaWildWolfBoss.SUMMON_WOLF_COUNT,
            spawnRadius = AlphaWildWolfBoss.SUMMON_SPAWN_RADIUS,
            survivalTimeSeconds = 0f,
            playerLevel = 1
        )
        assertEquals(6, extraWolves.size)
        assertTrue(extraWolves.all { !it.countsTowardSpawnLimit })

        // Bežný spawner musí aj napriek 6 extra vlkom vedieť naspawnovať plných 15 bežných vlkov (spolu 21 živých)
        for (i in 1..20) {
            spawner.update(
                deltaTime = 0.6f,
                playerX = 0f,
                playerY = 0f,
                playerRadius = 40f,
                screenWidth = 1080,
                screenHeight = 2400,
                survivalTimeSeconds = i * 0.6f,
                playerLevel = 1
            )
        }

        val normalCount = spawner.enemies.count { it is WildWolf && it.isAlive && it.countsTowardSpawnLimit }
        val extraCount = spawner.enemies.count { it is WildWolf && it.isAlive && !it.countsTowardSpawnLimit }
        assertEquals(WildWolf.Config.maxActiveCount, normalCount)
        assertEquals(6, extraCount)
        assertEquals(21, normalCount + extraCount)
    }

    private fun killWolvesViaSpawner(
        spawner: EnemySpawner,
        count: Int,
        survivalTime: Float,
        playerLevel: Int
    ) {
        repeat(count) {
            val wolf = WildWolf()
            spawner.enemies.add(wolf)
            wolf.takeDamage(1000)
        }
        spawner.update(0.01f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = survivalTime, playerLevel = playerLevel)
    }
}
