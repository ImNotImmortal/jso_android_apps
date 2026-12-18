package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemySpawner
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.WalkingTreeBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf.WildWolf
import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.progression.XpOrb
import com.example.tosurvivevalhalla.progression.XpOrbType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WalkingTreeBossTest {

    @Test
    fun walkingTreeBossConfigMatchesSpecification() {
        val bossCfg = WalkingTreeBoss.Config
        val treeCfg = WalkingTree.Config

        assertEquals("walking_tree_boss", bossCfg.typeId)
        assertEquals("Skorgmör", bossCfg.name)
        assertTrue(bossCfg.isBoss)
        assertEquals(treeCfg.speed, bossCfg.speed, 0.001f)
        assertEquals(treeCfg.radius * 2.5f, bossCfg.radius, 0.001f)
        assertEquals(1, bossCfg.maxTotalSpawns)
        assertEquals(1, bossCfg.maxActiveCount)
        assertEquals(treeCfg.typeId, bossCfg.requiredKillsTypeId)
        assertEquals(100, bossCfg.requiredKillsCount)
        assertEquals(treeCfg.typeId, bossCfg.hpScaleSourceTypeId)
        assertEquals(30, bossCfg.hpScaleMultiplier)

        val boss = WalkingTreeBoss()
        assertTrue(boss.isBoss)
        assertEquals(treeCfg.speed, boss.speed, 0.001f)
        assertEquals(treeCfg.radius * 2.5f, boss.radius, 0.001f)
    }

    @Test
    fun bossSpawnsOnceExactlyAfter100WalkingTreeKills() {
        val spawner = EnemySpawner()

        // Zabijeme 99 WalkingTree a 25 WildWolf -> boss sa ešte nesmie spawnúť
        killTreesViaSpawner(spawner, count = 99, survivalTime = 10f, playerLevel = 1)
        repeat(25) {
            val wolf = WildWolf()
            spawner.enemies.add(wolf)
            wolf.takeDamage(1000)
        }
        spawner.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 10f, playerLevel = 1)

        assertEquals(99, spawner.getKilledCount(WalkingTree.Config.typeId))
        assertNull(spawner.enemies.firstOrNull { it.isBoss })

        // Zabijeme 100. WalkingTree -> boss sa okamžite spawne
        killTreesViaSpawner(spawner, count = 1, survivalTime = 10f, playerLevel = 1)
        spawner.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 10f, playerLevel = 1)

        val boss = spawner.enemies.firstOrNull { it.typeId == WalkingTreeBoss.Config.typeId }
        assertNotNull("Boss should spawn after 100 WalkingTree kills", boss)
        assertTrue(boss!!.isBoss)
        assertEquals(WalkingTree.Config.speed, boss.speed, 0.001f)
        assertEquals(WalkingTree.Config.radius * 2.5f, boss.radius, 0.001f)

        // Zabijeme bossa a ďalších 120 WalkingTree -> boss sa už druhýkrát v tej istej hre nespawne
        boss.takeDamage(10_000)
        killTreesViaSpawner(spawner, count = 120, survivalTime = 20f, playerLevel = 1)
        spawner.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 20f, playerLevel = 1)

        assertNull("Boss must only spawn once per run", spawner.enemies.firstOrNull { it.isBoss })

        // Po resete sa počítadlo resetuje a po 100 zabitiach sa boss opäť raz spawne
        spawner.reset()
        assertEquals(0, spawner.getKilledCount(WalkingTree.Config.typeId))
        killTreesViaSpawner(spawner, count = 100, survivalTime = 5f, playerLevel = 1)
        spawner.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 5f, playerLevel = 1)
        assertNotNull("Boss should spawn again after reset and 100 kills", spawner.enemies.firstOrNull { it.isBoss })
    }

    @Test
    fun bossHpIsThirtyTimesCurrentScaledWalkingTreeHp() {
        // Scenár A: T = 0s, Level 1 -> WalkingTree aktuálne HP = 3 -> Boss HP = 90
        val spawnerBase = EnemySpawner()
        spawnerBase.update(0.5f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 0f, playerLevel = 1)
        killTreesViaSpawner(spawnerBase, count = 100, survivalTime = 0f, playerLevel = 1)
        spawnerBase.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 0f, playerLevel = 1)

        val baseBoss = spawnerBase.enemies.first { it.isBoss }
        assertEquals(90, baseBoss.hp)
        assertEquals(90, baseBoss.maxHp)

        // Scenár B: WalkingTree odomknutý na Lvl 1, teraz T = 85s (+50%) a Lvl 6 (+100%)
        // WalkingTree aktuálne HP = floor(3 * 2.5) = 7 -> Boss HP = 30 * 7 = 210
        val spawnerScaled = EnemySpawner()
        spawnerScaled.update(0.5f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 0f, playerLevel = 1)
        killTreesViaSpawner(spawnerScaled, count = 100, survivalTime = 85f, playerLevel = 6)
        spawnerScaled.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 85f, playerLevel = 6)

        val scaledBoss = spawnerScaled.enemies.first { it.isBoss }
        assertEquals(210, scaledBoss.hp)
        assertEquals(210, scaledBoss.maxHp)

        // Scenár C: T = 170s (+100%) a Lvl 9 (+200%) -> WalkingTree HP = floor(3 * 4.0) = 12 -> Boss HP = 360
        val spawnerHigh = EnemySpawner()
        spawnerHigh.update(0.5f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 0f, playerLevel = 1)
        killTreesViaSpawner(spawnerHigh, count = 100, survivalTime = 170f, playerLevel = 9)
        spawnerHigh.update(0.1f, 0f, 0f, 40f, 1080, 2400, survivalTimeSeconds = 170f, playerLevel = 9)

        val highBoss = spawnerHigh.enemies.first { it.isBoss }
        assertEquals(360, highBoss.hp)
        assertEquals(360, highBoss.maxHp)
    }

    @Test
    fun killingBossDropsRedOrbThatGrantsOneFullLevelRegardlessOfPlayerLevel() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
        }

        // Nastavíme hráča na vysoký level 15 s čiastočným progresom XP (23 / 75)
        state.player.level = 15
        state.player.xp = 23
        state.player.xpToNextLevel = 75
        state.player.pendingLevelUps = 0

        // Zabezpečíme 100 zabití WalkingTree, aby sa spawnoval Boss
        killTreesViaSpawner(state.enemySpawner, count = 100, survivalTime = 50f, playerLevel = 15)
        state.enemySpawner.update(0.1f, state.player.x, state.player.y, state.player.radius, 1080, 2400, 50f, 15)

        val boss = state.enemySpawner.enemies.firstOrNull { it.isBoss }
        assertNotNull(boss)

        // Vyčistíme predchádzajúce XP orby a zabijeme bossa na pozícii hráča
        state.xpOrbs.clear()
        boss!!.x = state.player.x
        boss.y = state.player.y
        boss.takeDamage(boss.maxHp)

        assertFalse(boss.isAlive)
        assertEquals(1, state.xpOrbs.size)
        val droppedOrb = state.xpOrbs.first()
        assertEquals(XpOrbType.LEVEL_UP_RED, droppedOrb.type)

        // Aktualizácia GameState zoberie červenú guličku -> hráč získa +1 celý level (15 -> 16) a otvorí sa Level Up modal
        state.update(0.016f)

        assertEquals(16, state.player.level)
        assertEquals(23, state.player.xp)
        assertEquals(80, state.player.xpToNextLevel)
        assertEquals(1, state.player.pendingLevelUps)
        assertTrue(state.isLevelUpModalOpen)
        assertTrue(state.xpOrbs.isEmpty())
    }

    @Test
    fun redBossOrbDoesNotDespawnWhenPlayerMovesFarAway() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
            player.x = 0f
            player.y = 0f
            orbDespawnDistance = 2500f
        }

        val farRedOrb = XpOrb(5000f, 0f, type = XpOrbType.LEVEL_UP_RED)
        state.xpOrbs.add(farRedOrb)

        state.update(0.1f)

        assertEquals(1, state.xpOrbs.size)
        assertTrue(state.xpOrbs.contains(farRedOrb))
    }

    @Test
    fun testingLevelWithWalkingTreeBossEnabledSpawnsOnlyWalkingTreeBossImmediately() {
        val spawner = EnemySpawner(com.example.tosurvivevalhalla.levels.testing.TestingLevel).apply {
            toggleTestEnemySpawn(WalkingTreeBoss.Config.typeId)
        }

        // Simulujeme 10 sekúnd hry v testovacom leveli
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
        assertEquals(WalkingTreeBoss.Config.typeId, boss.typeId)
        assertEquals(90, boss.hp)
    }

    @Test
    fun rottingAuraDamagesPlayerTwoHpEveryHalfSecondWithin450Radius() {
        val boss = WalkingTreeBoss(x = 0f, y = 0f)
        assertEquals(450f, boss.rotAuraRadius, 0.001f)
        assertEquals(2.0f, boss.rotAuraDamage, 0.001f)
        assertEquals(0.5f, boss.rotAuraIntervalSeconds, 0.001f)

        val player = com.example.tosurvivevalhalla.player.Player(x = 455f, y = 0f)

        // Mimo dosahu 450 px -> 0 poškodenia aj po 2 sekundách
        repeat(4) {
            boss.updateAuraDamage(0.5f, player)
        }
        assertFalse(boss.isPlayerInRotAura)
        assertEquals(100f, player.hp, 0.001f)

        // Hráč vstúpi do dosahu aury (400 px <= 450 px, ale mimo melee dotyku 130 px)
        player.x = 400f
        boss.updateAuraDamage(0.4f, player)
        assertTrue(boss.isPlayerInRotAura)
        assertEquals(100f, player.hp, 0.001f) // Zatiaľ neuplynulo 0,5 s

        boss.updateAuraDamage(0.1f, player)
        assertEquals(98f, player.hp, 0.001f) // Po 0,5 s -> -2 HP

        // Ďalšia 1,0 s v aure -> ďalšie 2 ticky (-4 HP)
        boss.updateAuraDamage(1.0f, player)
        assertEquals(94f, player.hp, 0.001f)

        // Hráč vybehne z aury -> časovač sa resetuje a neberie ďalšie poškodenie
        player.x = 500f
        boss.updateAuraDamage(0.5f, player)
        assertFalse(boss.isPlayerInRotAura)
        assertEquals(0f, boss.rotAuraTimer, 0.001f)
        assertEquals(94f, player.hp, 0.001f)
    }

    @Test
    fun rottingAuraKillsPlayerInGameStateAndTriggersGameOver() {
        val state = GameState().apply {
            screenWidth = 1080
            screenHeight = 2400
            player.x = 0f
            player.y = 0f
            player.hp = 2f
            player.hpRegenPerSecond = 0f
            bow.isUnlocked = false
        }

        // Boss vo vzdialenosti 400 px (v aure 450 px, ale mimo melee dotyku 130 px)
        val boss = WalkingTreeBoss(x = 400f, y = 0f)
        boss.speed = 0f // Zastavíme pohyb, aby sme testovali čisto poškodenie z aury
        state.enemySpawner.enemies.add(boss)

        state.update(0.5f)

        assertTrue(state.player.isDead)
        assertTrue(state.isGameOver)
    }

    @Test
    fun bossThrowsRottingWoodAheadOfPlayerSoPlayerCanDodge() {
        val boss = WalkingTreeBoss(x = -400f, y = 0f)
        val movingPlayer = com.example.tosurvivevalhalla.player.Player(x = 0f, y = 0f).apply {
            currentVelX = 350f
            currentVelY = 0f
        }

        val thrown = mutableListOf<com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.RottingWoodAttack>()
        boss.woodThrowTimer = 0.0f
        boss.updateRottingWoodThrow(0.1f, movingPlayer) { thrown.add(it) }

        assertEquals(1, thrown.size)
        val attackMoving = thrown.first()
        assertFalse(attackMoving.hasLanded)
        assertEquals(WalkingTreeBoss.WOOD_THROW_LEAD_MOVING_DISTANCE, attackMoving.targetX, 0.01f)
        assertEquals(0f, attackMoving.targetY, 0.01f)
        assertEquals(300f, attackMoving.auraRadius, 0.001f)
        assertEquals(1.5f, attackMoving.flightDurationSeconds, 0.001f)
        assertEquals(10.0f, attackMoving.auraDurationSeconds, 0.001f)
        assertEquals(2.5f, boss.woodThrowCooldownSeconds, 0.001f)

        // Stojaci hráč otočený doľava -> cieľ je pred ním vľavo
        val idlePlayer = com.example.tosurvivevalhalla.player.Player(x = 100f, y = 50f).apply {
            isFacingRight = false
        }
        boss.woodThrowTimer = 0.0f
        boss.updateRottingWoodThrow(0.1f, idlePlayer) { thrown.add(it) }

        assertEquals(2, thrown.size)
        val attackIdle = thrown[1]
        assertEquals(100f - WalkingTreeBoss.WOOD_THROW_LEAD_IDLE_DISTANCE, attackIdle.targetX, 0.01f)
        assertEquals(50f, attackIdle.targetY, 0.01f)
    }

    @Test
    fun rottingWoodLandsCreates300PxRadiusAuraFor10SecondsThenDisappears() {
        val state = GameState().apply {
            // screenWidth = 0 vypne náhodný spawn bežných nepriateľov, aby test izolovane overil poškodenie z aury dreva
            screenWidth = 0
            screenHeight = 0
            player.x = 200f
            player.y = 0f
            bow.isUnlocked = false
        }

        val wood = com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.RottingWoodAttack(
            startX = -200f,
            startY = 0f,
            targetX = 200f,
            targetY = 0f
        )
        state.rottingWoodAttacks.add(wood)

        // Počas letu (1.0s < 1.5s) drevo ešte nedopadlo a neudeľuje poškodenie
        state.update(1.0f)
        assertFalse(wood.hasLanded)
        assertEquals(100f, state.player.hp, 0.001f)

        // Po 1.5s drevo dopadne a aktivuje sa 10-sekundová hnijúca aura (polomer 300 px)
        state.update(0.5f)
        assertTrue(wood.hasLanded)
        assertTrue(wood.isActive)
        assertEquals(10.0f, wood.auraRemainingSeconds, 0.01f)

        // Hráč mimo polomeru 300 px (vzdialenosť 310 px > 300 px) -> 0 poškodenia
        state.player.x = 510f
        state.update(1.0f)
        assertEquals(100f, state.player.hp, 0.001f)
        assertEquals(9.0f, wood.auraRemainingSeconds, 0.01f)

        // Hráč vnútri polomeru 300 px (vzdialenosť 280 px <= 300 px) -> 2 HP každých 0,5 s (za 1.0s = -4 HP)
        state.player.x = 480f
        state.update(1.0f)
        assertEquals(96f, state.player.hp, 0.001f)
        assertEquals(8.0f, wood.auraRemainingSeconds, 0.01f)

        // Po uplynutí zostávajúcich 8 sekúnd (celkovo 10 s po dopade) aura zmizne
        state.player.x = 800f
        state.update(7.5f)
        assertTrue(wood.isActive)
        assertEquals(1, state.rottingWoodAttacks.size)

        state.update(0.5f)
        assertFalse(wood.isActive)
        assertTrue(state.rottingWoodAttacks.isEmpty())
    }

    @Test
    fun bossTriggersTentacleWallAtEvery25PercentHpDropAndCastsBothDirectionsAt25Percent() {
        val state = GameState().apply {
            screenWidth = 0
            screenHeight = 0
            player.x = 300f
            player.y = 200f // napravo dole od bossa
            bow.isUnlocked = false
        }

        val orientations = ArrayDeque(
            listOf(
                com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallOrientation.HORIZONTAL,
                com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallOrientation.VERTICAL
            )
        )
        val boss = WalkingTreeBoss(x = 0f, y = 0f, hp = 100, maxHp = 100).apply {
            woodThrowTimer = 999f
            tentacleOrientationSelector = { orientations.removeFirst() }
        }
        state.enemySpawner.enemies.add(boss)

        // Pri 80 % HP (ešte nekleslo o 25 %) sa útok nesmie spustiť ani po čase
        boss.takeDamage(20)
        state.update(1.0f)
        assertFalse(boss.isCastingTentacleWall)
        assertTrue(state.tentacleWalls.isEmpty())

        assertEquals(1.5f, boss.tentacleCastDurationSeconds, 0.001f)

        // 1. prah: HP klesne na 75 % -> zastaví sa na 1,5 s a vytvorí 1 stenu (HORIZONTÁLNU doprava +1f)
        boss.takeDamage(5) // 75 / 100
        state.update(0.1f)
        assertTrue(boss.isCastingTentacleWall)
        assertEquals(1, boss.activeTentacleCastSpecs.size)
        assertEquals(
            com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallOrientation.HORIZONTAL,
            boss.activeTentacleCastSpecs[0].orientation
        )
        assertEquals(1f, boss.activeTentacleCastSpecs[0].direction, 0.001f)

        val castX = boss.x
        val castY = boss.y
        repeat(13) {
            state.update(0.1f)
            assertEquals(castX, boss.x, 0.001f)
            assertEquals(castY, boss.y, 0.001f)
            assertFalse(boss.isMoving)
        }
        assertTrue(state.tentacleWalls.isEmpty())

        state.update(0.25f) // uplynulo 1.5 s
        assertFalse(boss.isCastingTentacleWall)
        assertEquals(1, state.tentacleWalls.size)
        assertEquals(
            com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallOrientation.HORIZONTAL,
            state.tentacleWalls[0].orientation
        )
        assertEquals(1f, state.tentacleWalls[0].direction, 0.001f)

        // 2. prah: HP klesne na 50 % -> zastaví sa na 1,5 s a vytvorí 1 stenu (VERTIKÁLNU nadol +1f)
        state.player.y = boss.y + 400f
        boss.takeDamage(25) // 50 / 100
        state.update(0.1f)
        assertTrue(boss.isCastingTentacleWall)
        assertEquals(1, boss.activeTentacleCastSpecs.size)
        assertEquals(
            com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallOrientation.VERTICAL,
            boss.activeTentacleCastSpecs[0].orientation
        )
        assertEquals(1f, boss.activeTentacleCastSpecs[0].direction, 0.001f)

        state.update(1.5f)
        assertFalse(boss.isCastingTentacleWall)
        assertEquals(2, state.tentacleWalls.size)
        assertEquals(
            com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallOrientation.VERTICAL,
            state.tentacleWalls[1].orientation
        )
        assertEquals(1f, state.tentacleWalls[1].direction, 0.001f)

        // 3. posledný prah: HP klesne na 25 % -> hráč vľavo hore od bossa -> vykastí HORIZONTÁLNU (-1f) AJ VERTIKÁLNU (-1f) naraz!
        state.player.x = boss.x - 400f
        state.player.y = boss.y - 400f
        boss.takeDamage(25) // 25 / 100
        state.update(0.1f)
        assertTrue(boss.isCastingTentacleWall)
        assertEquals(2, boss.activeTentacleCastSpecs.size)
        assertTrue(
            boss.activeTentacleCastSpecs.any {
                it.orientation == com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallOrientation.HORIZONTAL &&
                    it.direction == -1f
            }
        )
        assertTrue(
            boss.activeTentacleCastSpecs.any {
                it.orientation == com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallOrientation.VERTICAL &&
                    it.direction == -1f
            }
        )

        state.update(1.5f)
        assertFalse(boss.isCastingTentacleWall)
        assertEquals(4, state.tentacleWalls.size)
        val finalTwoWalls = state.tentacleWalls.takeLast(2)
        assertTrue(
            finalTwoWalls.any {
                it.orientation == com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallOrientation.HORIZONTAL &&
                    it.direction == -1f
            }
        )
        assertTrue(
            finalTwoWalls.any {
                it.orientation == com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallOrientation.VERTICAL &&
                    it.direction == -1f
            }
        )

        // Pri ďalšom poškodení nad 0 % (napr. 10 %) sa už ďalší útok nespustí
        boss.takeDamage(15) // 10 / 100
        state.update(0.5f)
        assertFalse(boss.isCastingTentacleWall)
        assertEquals(4, state.tentacleWalls.size)
    }

    @Test
    fun tentacleWallBlocksPlayerInfinitelyHorizontalAndVerticalAllowsBypassAndDealsAuraDamage() {
        val boss = WalkingTreeBoss(x = 0f, y = 0f)
        val horizWall = com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallBarrier(
            ownerBoss = boss,
            originX = 0f,
            originY = 0f,
            orientation = com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallOrientation.HORIZONTAL,
            direction = 1f // nekonečne doprava (x >= 0)
        )
        val minClearance = horizWall.wallHalfThickness + 40f // 32 + 40 = 72 px

        // 1. Horizontálna stena blokuje aj 50 000 px doprava, ale dá sa obísť zľava
        val farPlayer = com.example.tosurvivevalhalla.player.Player(x = 50_000f, y = 120f)
        val prevX = farPlayer.x
        val prevY = farPlayer.y
        farPlayer.y = -50f
        horizWall.resolvePlayerCollision(farPlayer, prevX, prevY)
        assertTrue("Player must be blocked on bottom side of horizontal wall", farPlayer.y >= minClearance - 0.01f)

        val bypassHoriz = com.example.tosurvivevalhalla.player.Player(x = -120f, y = 120f)
        val bhPrevX = bypassHoriz.x
        val bhPrevY = bypassHoriz.y
        bypassHoriz.y = -120f
        horizWall.resolvePlayerCollision(bypassHoriz, bhPrevX, bhPrevY)
        assertEquals(-120f, bypassHoriz.y, 0.001f)

        // 2. Vertikálna stena (nadol, y >= 0) blokuje aj 50 000 px nadol, ale dá sa obísť zhora
        val vertWall = com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallBarrier(
            ownerBoss = boss,
            originX = 0f,
            originY = 0f,
            orientation = com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallOrientation.VERTICAL,
            direction = 1f // nekonečne nadol (y >= 0)
        )
        val farVertPlayer = com.example.tosurvivevalhalla.player.Player(x = 120f, y = 50_000f)
        val fvPrevX = farVertPlayer.x
        val fvPrevY = farVertPlayer.y
        farVertPlayer.x = -50f // pokus o priechod sprava doľava cez x = 0
        vertWall.resolvePlayerCollision(farVertPlayer, fvPrevX, fvPrevY)
        assertTrue("Player must be blocked on right side of vertical wall", farVertPlayer.x >= minClearance - 0.01f)

        val bypassVert = com.example.tosurvivevalhalla.player.Player(x = 120f, y = -120f)
        val bvPrevX = bypassVert.x
        val bvPrevY = bypassVert.y
        bypassVert.x = -120f
        vertWall.resolvePlayerCollision(bypassVert, bvPrevX, bvPrevY)
        assertEquals(-120f, bypassVert.x, 0.001f)

        // 3. Hnijúca aura vertikálneho aj horizontálneho chápadla poškodzuje hráča v dosahu (100 px <= 140 px)
        val auraPlayer = com.example.tosurvivevalhalla.player.Player(x = 100f, y = 12_000f)
        vertWall.update(0.5f, auraPlayer)
        assertTrue(vertWall.isPlayerInsideAura)
        assertEquals(98f, auraPlayer.hp, 0.001f)

        auraPlayer.x = 200f
        vertWall.update(1.0f, auraPlayer)
        assertFalse(vertWall.isPlayerInsideAura)
        assertEquals(98f, auraPlayer.hp, 0.001f)
    }

    @Test
    fun tentacleWallPersistsUntilBossDiesThenDisappears() {
        val state = GameState().apply {
            screenWidth = 0
            screenHeight = 0
            player.x = -500f
            player.y = 500f
            bow.isUnlocked = false
        }

        val boss = WalkingTreeBoss(x = 0f, y = 0f).apply {
            woodThrowTimer = 999f
        }
        state.enemySpawner.enemies.add(boss)

        val wall = com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallBarrier(
            ownerBoss = boss,
            originX = 0f,
            originY = 0f,
            orientation = com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.TentacleWallOrientation.HORIZONTAL,
            direction = 1f
        )
        state.tentacleWalls.add(wall)

        // Kým boss žije, stena pretrváva aj po 30 sekundách
        repeat(30) {
            state.update(1.0f)
        }
        assertTrue(wall.isActive)
        assertEquals(1, state.tentacleWalls.size)

        // Keď boss umrie, stena okamžite zmizne
        boss.takeDamage(boss.maxHp)
        assertFalse(boss.isAlive)
        state.update(0.05f)
        assertFalse(wall.isActive)
        assertTrue(state.tentacleWalls.isEmpty())
    }

    private fun killTreesViaSpawner(
        spawner: EnemySpawner,
        count: Int,
        survivalTime: Float,
        playerLevel: Int
    ) {
        repeat(count) {
            val tree = WalkingTree()
            spawner.enemies.add(tree)
            tree.takeDamage(tree.maxHp)
        }
        // Vyčistíme mŕtve inštancie, aby spawner zaznamenal zabitia bez čakania na ďalší krok
        if (count < 100) {
            spawner.update(0.01f, 0f, 0f, 40f, 1080, 2400, survivalTime, playerLevel)
        }
    }
}
