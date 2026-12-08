package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyBaseConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemySpawner
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeState
import org.junit.Assert.assertEquals
import org.junit.Test

class EnemyScalingTest {

    @Test
    fun enemyHpScalesPlusHundredPercentPerTierAndPlusFiftyPercentPer80SecondsSinceUnlock() {
        val spawner = EnemySpawner()
        val config = EnemyTypeConfig(
            baseConfig = EnemyBaseConfig(
                typeId = "test_enemy",
                name = "Test Enemy",
                baseHp = 2
            ),
            startTimeSeconds = 0f,
            spawnIntervalSeconds = 1.5f,
            warmupDurationSeconds = 0f,
            warmupSpawnQuantity = 1,
            targetSpawnQuantity = 1
        )
        val state = EnemyTypeState(config = config, unlockPlayerLevel = 1)

        // 1. Pri T = 0s, Lvl 1 (0 získaných úrovní, 0 intervalov po 80s) -> 2 HP
        val hp1 = spawner.calculateScaledHp(config, state, survivalTimeSeconds = 0f, playerLevel = 1)
        assertEquals(2, hp1)

        // 2. Pri T = 40s, Lvl 4 (+3 úrovne, čo je menej ako 5, takže +0% za level, 0 intervalov 80s) -> 2 HP
        val hp2 = spawner.calculateScaledHp(config, state, survivalTimeSeconds = 40f, playerLevel = 4)
        assertEquals(2, hp2)

        // 3. Pri T = 85s (1 interval po 80s = +50%), Lvl 6 (+5 úrovní = 1x scale step = +100%) -> floor(2 * (1.0 + 1.0 + 0.50)) = floor(2 * 2.5) = 5 HP
        val hp3 = spawner.calculateScaledHp(config, state, survivalTimeSeconds = 85f, playerLevel = 6)
        assertEquals(5, hp3)

        // 4. Pri T = 170s (2 intervaly po 80s = +100%), Lvl 9 (+8 úrovní = 2x scale step (5, 8) = +200%) -> floor(2 * (1.0 + 2.0 + 1.0)) = floor(2 * 4.0) = 8 HP
        val hp4 = spawner.calculateScaledHp(config, state, survivalTimeSeconds = 170f, playerLevel = 9)
        assertEquals(8, hp4)
    }

    @Test
    fun enemyTypeWithLaterStartTimeOnlyCountsLevelsAndTimeAfterUnlock() {
        val spawner = EnemySpawner()
        val config = EnemyTypeConfig(
            baseConfig = EnemyBaseConfig(
                typeId = "late_enemy",
                name = "Late Enemy",
                baseHp = 20
            ),
            startTimeSeconds = 40f, // Začne sa objavovať až v čase 40s
            spawnIntervalSeconds = 2.0f,
            warmupDurationSeconds = 0f,
            warmupSpawnQuantity = 1,
            targetSpawnQuantity = 1
        )

        // V čase 40s bol hráč na úrovni 4
        val state = EnemyTypeState(config = config, unlockPlayerLevel = 4)

        // 1. V čase 40s pri Lvl 4 (0 získaných úrovní od 40s, 0 intervalov po 80s od 40s) -> 20 HP
        val hp1 = spawner.calculateScaledHp(config, state, survivalTimeSeconds = 40f, playerLevel = 4)
        assertEquals(20, hp1)

        // 2. V čase 130s (+90s od štartu = 1 interval 80s = 50%), hráč Lvl 10 (+6 úrovní od 40s = 1x scale step (5) = 100%) -> floor(20 * (1.0 + 1.0 + 0.50)) = floor(20 * 2.5) = 50 HP
        val hp2 = spawner.calculateScaledHp(config, state, survivalTimeSeconds = 130f, playerLevel = 10)
        assertEquals(50, hp2)
    }
}
