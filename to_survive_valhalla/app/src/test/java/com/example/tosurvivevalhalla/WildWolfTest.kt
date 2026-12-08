package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf.WildWolf
import com.example.tosurvivevalhalla.player.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WildWolfTest {

    @Test
    fun wildWolfConfigMatchesSpecificationAndInheritsWalkingTreeDefaults() {
        val wolfCfg = WildWolf.Config
        val treeCfg = WalkingTree.Config

        assertEquals("wild_wolf", wolfCfg.typeId)
        assertEquals("Wild wolf", wolfCfg.name)
        assertEquals(3, wolfCfg.baseHp)
        assertEquals(210f, wolfCfg.speed, 0.001f)
        assertEquals(2.0f, wolfCfg.damagePerSecond, 0.001f)
        assertEquals(0.10f, wolfCfg.critChance, 0.001f)
        assertEquals(15, wolfCfg.maxActiveCount)

        // Ostatné atribúty zhodné s WalkingTree
        assertEquals(treeCfg.radius, wolfCfg.radius, 0.001f)
        assertEquals(treeCfg.startTimeSeconds, wolfCfg.startTimeSeconds, 0.001f)
        assertEquals(treeCfg.spawnIntervalSeconds, wolfCfg.spawnIntervalSeconds, 0.001f)
        assertEquals(treeCfg.warmupDurationSeconds, wolfCfg.warmupDurationSeconds, 0.001f)
        assertEquals(treeCfg.warmupSpawnQuantity, wolfCfg.warmupSpawnQuantity)
        assertEquals(treeCfg.targetSpawnQuantity, wolfCfg.targetSpawnQuantity)
        assertEquals(treeCfg.endTimeSeconds, wolfCfg.endTimeSeconds)
        assertEquals(treeCfg.endPlayerLevel, wolfCfg.endPlayerLevel)
        assertEquals(treeCfg.maxTotalSpawns, wolfCfg.maxTotalSpawns)
    }

    @Test
    fun wildWolfDealsBaseDamageOrDoubleOnCrit() {
        val wolf = WildWolf()
        assertEquals(3, wolf.hp)
        assertEquals(210f, wolf.speed, 0.001f)
        assertEquals(2.0f, wolf.attackDamage, 0.001f)
        assertEquals(0.10f, wolf.critChance, 0.001f)

        // Pri 100% crit šanci udelí vždy dvojnásobný zásah (4.0)
        wolf.critChance = 1.0f
        val playerCrit = Player()
        wolf.performAttack(playerCrit)
        assertEquals(96f, playerCrit.hp, 0.001f)

        // Pri 0% crit šanci udelí základné poškodenie (2.0)
        wolf.critChance = 0.0f
        wolf.attackCooldownTimer = 0f
        val playerNormal = Player()
        wolf.performAttack(playerNormal)
        assertEquals(98f, playerNormal.hp, 0.001f)

        // Overenie 10% šance na crit na väčšej vzorke
        wolf.critChance = 0.10f
        var crits = 0
        repeat(1000) {
            wolf.attackCooldownTimer = 0f
            val p = Player()
            wolf.performAttack(p)
            val dmg = 100f - p.hp
            assertTrue(dmg == 2.0f || dmg == 4.0f)
            if (dmg == 4.0f) crits++
        }
        assertTrue("Expected roughly ~10% crits out of 1000, got $crits", crits in 50..160)
    }

    @Test
    fun wildWolfAdvancesRunAnimationWhenMovingAndSwitchesToIdleAtMeleeRange() {
        val wolf = WildWolf(x = 0f, y = 0f)
        val initialAnim = wolf.animTime

        // Beh smerom k hráčovi napravo
        wolf.update(deltaTime = 0.2f, targetX = 500f, targetY = 0f, playerRadius = 40f)
        assertTrue(wolf.isMoving)
        assertTrue(wolf.isFacingRight)
        assertTrue(wolf.animTime > initialAnim + 1.5f)

        // Pri kontakte s hráčom sa prepne na pokojnejšiu animáciu dýchania/útoku
        val closeWolf = WildWolf(x = 30f, y = 0f)
        val closeInitial = closeWolf.animTime
        closeWolf.update(deltaTime = 0.2f, targetX = 0f, targetY = 0f, playerRadius = 40f)
        assertTrue(!closeWolf.isMoving)
        assertTrue(!closeWolf.isFacingRight)
        assertTrue(closeWolf.animTime > closeInitial)
    }

    @Test
    fun testingLevelWithWildWolfEnabledSpawnsExclusivelyWildWolfEnemies() {
        val spawner = com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemySpawner(
            com.example.tosurvivevalhalla.levels.testing.TestingLevel
        ).apply {
            toggleTestEnemySpawn(WildWolf.Config.typeId)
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

        assertTrue(spawner.enemies.isNotEmpty())
        assertTrue(spawner.enemies.all { it.typeId == WildWolf.Config.typeId })
    }
}
