package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.game.GameEngine
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemySpawner
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.RunarokAttackType
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.RunarokBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.RunestoneMine
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.SeismicRingWave
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runestoneconstruct.RunestoneConstruct
import com.example.tosurvivevalhalla.player.Player
import com.example.tosurvivevalhalla.progression.XpOrbType
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class RunarokBossTest {

    @Test
    fun baseConfigMatchesBossScalingAndDoubleSizeOfRunestoneConstruct() {
        val cfg = RunarokBoss.BASE_CONFIG
        assertEquals("runarok_boss", cfg.typeId)
        assertEquals("Runarok", cfg.name)
        assertTrue(cfg.isBoss)
        assertEquals(RunestoneConstruct.BASE_CONFIG.baseHp * 20, cfg.baseHp)
        assertEquals(320, cfg.baseHp)
        assertEquals(RunestoneConstruct.BASE_CONFIG.baseRadius * 2f, cfg.baseRadius, 0.001f)
        assertEquals(100f, cfg.baseRadius, 0.001f)
        assertEquals(RunestoneConstruct.BASE_CONFIG.baseSpeed, cfg.baseSpeed, 0.001f)
        assertEquals(95f, cfg.baseSpeed, 0.001f)
        assertEquals(RunestoneConstruct.BASE_CONFIG.typeId, cfg.hpScaleSourceTypeId)
        assertEquals(20, cfg.hpScaleMultiplier)
        assertEquals(100, RunarokBoss.Config.requiredKillsCount)
        assertEquals(RunestoneConstruct.BASE_CONFIG.typeId, RunarokBoss.Config.requiredKillsTypeId)
    }

    @Test
    fun bossSpawnsAfter100RunestoneConstructKillsWith20xScaledHp() {
        val spawner = EnemySpawner()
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
            val golems = spawner.enemies.filter { it.isAlive && it.typeId == RunestoneConstruct.Config.typeId }
            for (golem in golems) {
                if (killed < 100) {
                    golem.takeDamage(10_000)
                    killed++
                }
            }
        }
        assertEquals(100, spawner.getKilledCount(RunestoneConstruct.Config.typeId))

        // Ďalší update spawne bossa Runarok s 20× aktuálnym škálovaným HP RunestoneConstruct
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

        val expectedGolemHp = spawner.getCurrentScaledHp(RunestoneConstruct.Config.typeId, 80f, 6)
        val boss = spawner.enemies.firstOrNull { it is RunarokBoss } as? RunarokBoss
        assertTrue("Expected RunarokBoss to spawn after 100 RunestoneConstruct kills", boss != null)
        assertEquals(expectedGolemHp * 20, boss!!.maxHp)
    }

    @Test
    fun spell1RotatingRuneBeamsStopsFor3sHitsBothOppositeDirectionsAt340pxAndDeals3HpEvery04s() {
        val player = Player(x = 260f, y = 0f)
        val boss = RunarokBoss(x = 0f, y = 0f).apply {
            rotatingBeamsCooldownTimer = 0f
            seismicRingCooldownTimer = 20f
            runeMineCooldownTimer = 20f
        }
        val waves = mutableListOf<SeismicRingWave>()
        val mines = mutableListOf<RunestoneMine>()

        // Spustenie rotujúcich runových lúčov
        boss.updateSpecialAttacks(0.05f, player, { waves.add(it) }, { mines.add(it) })
        assertEquals(RunarokAttackType.ROTATING_RUNE_BEAMS, boss.activeAttack)
        assertTrue(boss.isChannelingBeams)
        assertEquals(340f, boss.rotatingBeamsLength, 0.001f)
        assertEquals(3.0f, boss.rotatingBeamsDurationSeconds, 0.001f)

        // Počas vysielania lúčov boss stojí na mieste
        val initialX = boss.x
        val initialY = boss.y
        boss.update(0.25f, player.x, player.y, player.radius)
        assertFalse(boss.isMoving)
        assertEquals(initialX, boss.x, 0.001f)
        assertEquals(initialY, boss.y, 0.001f)

        // Overenie oboch protiľahlých lúčov (v smere beamAngleRad aj beamAngleRad + PI) a dosahu 340 px
        val angle = boss.beamAngleRad
        val frontPlayer = Player(x = cos(angle) * 280f, y = sin(angle) * 280f)
        val backPlayer = Player(x = cos(angle + PI.toFloat()) * 280f, y = sin(angle + PI.toFloat()) * 280f)
        val outOfRangePlayer = Player(x = cos(angle) * 430f, y = sin(angle) * 430f)

        assertTrue("Front beam must hit player within 340 px", boss.isPlayerHitByRotatingBeams(frontPlayer))
        assertTrue("Opposite beam must hit player within 340 px", boss.isPlayerHitByRotatingBeams(backPlayer))
        assertFalse("Beam must not hit beyond 340 px + radius", boss.isPlayerHitByRotatingBeams(outOfRangePlayer))

        // Postavíme hráča presne do dráhy lúča (spolu s rotáciou) a overíme tick 3 HP každých 0.4 s
        var expectedAngle = boss.beamAngleRad
        val startHp = player.hp

        // Prvý tick (okamžitý po vstupe do lúča)
        expectedAngle += boss.rotatingBeamsAngularSpeedRad * 0.05f
        player.x = cos(expectedAngle) * 220f
        player.y = sin(expectedAngle) * 220f
        boss.updateSpecialAttacks(0.05f, player, { waves.add(it) }, { mines.add(it) })
        assertEquals(startHp - 3.0f, player.hp, 0.01f)

        // Po 0.20 s (< 0.40 s) nesmie prísť ďalší tick
        expectedAngle += boss.rotatingBeamsAngularSpeedRad * 0.20f
        player.x = cos(expectedAngle) * 220f
        player.y = sin(expectedAngle) * 220f
        boss.updateSpecialAttacks(0.20f, player, { waves.add(it) }, { mines.add(it) })
        assertEquals(startHp - 3.0f, player.hp, 0.01f)

        // Po ďalších 0.25 s (spolu 0.45 s >= 0.40 s) musí prísť druhý tick 3 HP
        expectedAngle += boss.rotatingBeamsAngularSpeedRad * 0.25f
        player.x = cos(expectedAngle) * 220f
        player.y = sin(expectedAngle) * 220f
        boss.updateSpecialAttacks(0.25f, player, { waves.add(it) }, { mines.add(it) })
        assertEquals(startHp - 6.0f, player.hp, 0.01f)

        // Dokončenie 3.0 s trvania (zatiaľ ubehlo 0.55 s) -> vráti sa do NONE
        player.x = 900f
        player.y = 900f
        var elapsed = 0.55f
        while (elapsed < 3.05f && boss.isChannelingBeams) {
            boss.updateSpecialAttacks(0.10f, player, { waves.add(it) }, { mines.add(it) })
            elapsed += 0.10f
        }
        assertEquals(RunarokAttackType.NONE, boss.activeAttack)
        assertFalse(boss.isChannelingBeams)
    }

    @Test
    fun spell2SeismicRingExpands80To360pxAndDeals5HpOnce() {
        val player = Player(x = 220f, y = 0f)
        val boss = RunarokBoss(x = 0f, y = 0f).apply {
            rotatingBeamsCooldownTimer = 20f
            seismicRingCooldownTimer = 0f
            runeMineCooldownTimer = 20f
        }
        val waves = mutableListOf<SeismicRingWave>()
        val mines = mutableListOf<RunestoneMine>()

        // Spustenie prípravy úderu päsťami
        boss.updateSpecialAttacks(0.05f, player, { waves.add(it) }, { mines.add(it) })
        assertEquals(RunarokAttackType.SEISMIC_RING, boss.activeAttack)
        assertTrue(boss.isPreparingSeismicRing)
        assertTrue(waves.isEmpty())

        // Po uplynutí windupu (0.45 s) sa vytvorí SeismicRingWave 80 -> 360 px s 5 HP
        boss.updateSpecialAttacks(0.45f, player, { waves.add(it) }, { mines.add(it) })
        assertEquals(1, waves.size)
        val wave = waves.first()
        assertEquals(80f, wave.startRadius, 0.001f)
        assertEquals(360f, wave.endRadius, 0.001f)
        assertEquals(5.0f, wave.damage, 0.001f)

        // Počas rozširovania vlna prejde cez hráča vo vzdialenosti 220 px a udelí presne 5 HP raz
        repeat(25) {
            wave.update(0.05f, player)
        }
        assertTrue(wave.hasHitPlayer)
        assertFalse(wave.isActive)
        assertEquals(95.0f, player.hp, 0.01f)

        // Hráč mimo maximálneho dosahu 360 px + ringHalfWidth + player.radius nedostane poškodenie
        val farPlayer = Player(x = 520f, y = 0f)
        val wave2 = SeismicRingWave(x = 0f, y = 0f)
        repeat(25) { wave2.update(0.05f, farPlayer) }
        assertFalse(wave2.hasHitPlayer)
        assertEquals(100.0f, farPlayer.hp, 0.01f)
    }

    @Test
    fun spell3RuneMineStaysArmedFor10sAndExplodesDamagingBothPlayerAndEnemies() {
        // 1. Boss vyčaruje Runovú mínu s časovačom 10.0 s
        val boss = RunarokBoss(x = 0f, y = 0f).apply {
            rotatingBeamsCooldownTimer = 20f
            seismicRingCooldownTimer = 20f
            runeMineCooldownTimer = 0f
        }
        val castPlayer = Player(x = 260f, y = 0f)
        val waves = mutableListOf<SeismicRingWave>()
        val mines = mutableListOf<RunestoneMine>()

        boss.updateSpecialAttacks(0.05f, castPlayer, { waves.add(it) }, { mines.add(it) })
        assertEquals(RunarokAttackType.RUNE_MINE, boss.activeAttack)
        assertTrue(boss.isCastingRuneMine)
        boss.updateSpecialAttacks(0.35f, castPlayer, { waves.add(it) }, { mines.add(it) })
        assertEquals(1, mines.size)
        assertEquals(10.0f, mines.first().fuseDurationSeconds, 0.001f)
        assertEquals(100f, mines.first().explosionRadius, 0.001f)
        assertEquals(6.0f, mines.first().damage, 0.001f)

        // 2. Mína zostane uložená celých 10 s (po 9.5 s ešte nevybuchla) a po 10 s zasiahne hráča aj nepriateľov v dosahu
        val timedPlayer = Player(x = 95f, y = 0f)
        val nearbyEnemy = RunestoneConstruct(x = -80f, y = 0f, hp = 24, maxHp = 24)
        val farEnemy = RunestoneConstruct(x = 320f, y = 0f, hp = 24, maxHp = 24)
        val enemyHits = mutableListOf<Int>()
        val timedMine = RunestoneMine(x = 0f, y = 0f)

        timedMine.update(9.50f, timedPlayer, listOf(nearbyEnemy, farEnemy)) { _, _, dmg, _ -> enemyHits.add(dmg) }
        assertFalse("Mine must remain armed before 10 seconds elapse", timedMine.hasExploded)
        assertEquals(100f, timedPlayer.hp, 0.01f)
        assertEquals(24, nearbyEnemy.hp)
        assertEquals(24, farEnemy.hp)

        timedMine.update(0.55f, timedPlayer, listOf(nearbyEnemy, farEnemy)) { _, _, dmg, _ -> enemyHits.add(dmg) }
        assertTrue(timedMine.hasExploded)
        assertFalse(timedMine.triggeredByPlayerStep)
        assertEquals(94.0f, timedPlayer.hp, 0.01f)
        assertEquals(18, nearbyEnemy.hp)
        assertEquals(24, farEnemy.hp)
        assertEquals(listOf(6), enemyHits)

        // Doznievanie vizuálu explózie
        timedMine.update(0.50f, timedPlayer, listOf(nearbyEnemy, farEnemy))
        assertFalse(timedMine.isActive)

        // 3. Skorý výbuch pri stúpení hráča na kamenný znak (pred 10 s) udelí 6 HP hráčovi aj okolitým nepriateľom
        val stepPlayer = Player(x = 20f, y = 0f)
        val stepNearbyEnemy = RunestoneConstruct(x = 0f, y = 90f, hp = 24, maxHp = 24)
        val stepMine = RunestoneMine(x = 0f, y = 0f)
        stepMine.update(0.10f, stepPlayer, listOf(stepNearbyEnemy))
        assertTrue(stepMine.hasExploded)
        assertTrue(stepMine.triggeredByPlayerStep)
        assertEquals(94.0f, stepPlayer.hp, 0.01f)
        assertEquals(18, stepNearbyEnemy.hp)

        // 4. Hráč aj nepriateľ mimo výbuchu (100 px + radius) nedostanú žiadne poškodenie
        val safePlayer = Player(x = 220f, y = 0f)
        val safeEnemy = RunestoneConstruct(x = -260f, y = 0f, hp = 24, maxHp = 24)
        val safeMine = RunestoneMine(x = 0f, y = 0f)
        safeMine.update(10.05f, safePlayer, listOf(safeEnemy))
        assertTrue(safeMine.hasExploded)
        assertEquals(100.0f, safePlayer.hp, 0.01f)
        assertEquals(24, safeEnemy.hp)
    }

    @Test
    fun spell3RuneMineSpawnsThreeDistinctMinesWhenBossHpIsAtOrBelow50Percent() {
        val player = Player(x = 260f, y = 0f)
        val boss = RunarokBoss(x = 0f, y = 0f, hp = 360, maxHp = 360).apply {
            rotatingBeamsCooldownTimer = 30f
            seismicRingCooldownTimer = 30f
            runeMineCooldownTimer = 0f
        }
        val waves = mutableListOf<SeismicRingWave>()
        val mines = mutableListOf<RunestoneMine>()

        // Nad 50 % HP (181 / 360) -> stále iba 1 mína
        boss.takeDamage(179)
        assertEquals(181, boss.hp)
        assertFalse(boss.isEnragedMinePhase)
        assertEquals(1, boss.currentRuneMineCount)

        boss.updateSpecialAttacks(0.05f, player, { waves.add(it) }, { mines.add(it) })
        boss.updateSpecialAttacks(0.35f, player, { waves.add(it) }, { mines.add(it) })
        assertEquals(1, mines.size)

        // Presne na 50 % HP (180 / 360) -> spawne naraz 3 odlišné míny
        mines.clear()
        boss.takeDamage(1)
        assertEquals(180, boss.hp)
        assertTrue(boss.isEnragedMinePhase)
        assertEquals(3, boss.currentRuneMineCount)

        boss.rotatingBeamsCooldownTimer = 30f
        boss.seismicRingCooldownTimer = 30f
        boss.runeMineCooldownTimer = 0f
        boss.updateSpecialAttacks(0.05f, player, { waves.add(it) }, { mines.add(it) })
        boss.updateSpecialAttacks(0.35f, player, { waves.add(it) }, { mines.add(it) })
        assertEquals(3, mines.size)
        assertTrue(mines.all { it.fuseDurationSeconds == 10.0f && it.explosionRadius == 100f && it.damage == 6.0f })

        // Overenie, že všetky 3 míny ležia na odlišných pozíciách bez prekryvu výbuchov (> 200 px medzi sebou)
        for (i in mines.indices) {
            for (j in i + 1 until mines.size) {
                val dx = mines[i].x - mines[j].x
                val dy = mines[i].y - mines[j].y
                val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                assertTrue("Expected triple mines to be well separated, got dist=$dist", dist > 200f)
            }
        }

        // Pod 50 % HP (100 / 360) -> naďalej 3 míny
        mines.clear()
        boss.takeDamage(80)
        assertEquals(100, boss.hp)
        assertTrue(boss.isEnragedMinePhase)
        boss.rotatingBeamsCooldownTimer = 30f
        boss.seismicRingCooldownTimer = 30f
        boss.runeMineCooldownTimer = 0f
        boss.updateSpecialAttacks(0.05f, player, { waves.add(it) }, { mines.add(it) })
        boss.updateSpecialAttacks(0.35f, player, { waves.add(it) }, { mines.add(it) })
        assertEquals(3, mines.size)
    }

    @Test
    fun gameStateIntegrationSpawnsBossUpdatesSpellsDropsRedOrbAndClearsOnReset() {
        val engine = GameEngine()
        engine.setScreenSize(1080, 2400)
        engine.startTestGame()

        val state = engine.gameState
        // Vypneme luk, aby bossa nezabil počas testu
        state.toggleTestWeapon(UpgradeType.BOW_UPGRADE)
        assertTrue(state.enemySpawner.toggleTestEnemySpawn(RunarokBoss.Config.typeId))

        engine.update(0.1f)
        val boss = state.enemySpawner.enemies.firstOrNull { it is RunarokBoss } as? RunarokBoss
        assertTrue("RunarokBoss should spawn in TestingLevel", boss != null)
        boss!!

        // Prisunieme bossa na dosah a necháme ho zoslať Seizmický kruh aj Runovú mínu
        boss.x = state.player.x + 260f
        boss.y = state.player.y
        boss.rotatingBeamsCooldownTimer = 20f
        boss.seismicRingCooldownTimer = 0f
        boss.runeMineCooldownTimer = 20f

        repeat(15) { engine.update(0.05f) }
        assertTrue("Expected SeismicRingWave in GameState", state.seismicRingWaves.isNotEmpty())

        // Dokončíme recovery a vyvoláme Runovú mínu
        repeat(10) { engine.update(0.05f) }
        boss.rotatingBeamsCooldownTimer = 20f
        boss.seismicRingCooldownTimer = 20f
        boss.runeMineCooldownTimer = 0f
        repeat(12) { engine.update(0.05f) }
        assertTrue("Expected RunestoneMine in GameState", state.runestoneMines.isNotEmpty())

        // Zabijeme bossa -> musí vypadnúť červený boss XP orb
        boss.takeDamage(100_000)
        engine.update(0.05f)
        assertTrue(state.xpOrbs.any { it.type == XpOrbType.LEVEL_UP_RED })

        // Reset hry musí vyčistiť všetky seizmické prstence aj runové míny
        state.seismicRingWaves.add(SeismicRingWave(0f, 0f))
        state.runestoneMines.add(RunestoneMine(0f, 0f))
        state.reset()
        assertTrue(state.seismicRingWaves.isEmpty())
        assertTrue(state.runestoneMines.isEmpty())
    }
}
