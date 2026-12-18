package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemySpawner
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.aurochs.TundraAurochs
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.DraugrBonebow
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrraider.DraugrRaider
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runestoneconstruct.RunestoneConstruct
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf.WildWolf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EnemySpawnerMaxSpawnsTest {

    @Test
    fun enemyConfigsHaveExpectedMaxActiveCountsAndUnlimitedTotalSpawns() {
        assertEquals(35, WalkingTree.Config.maxActiveCount)
        assertNull(WalkingTree.Config.maxTotalSpawns)

        assertEquals(15, WildWolf.Config.maxActiveCount)
        assertNull(WildWolf.Config.maxTotalSpawns)

        assertEquals(15, TundraAurochs.Config.maxActiveCount)
        assertNull(TundraAurochs.Config.maxTotalSpawns)

        assertEquals(15, DraugrRaider.Config.maxActiveCount)
        assertNull(DraugrRaider.Config.maxTotalSpawns)

        assertEquals(15, DraugrBonebow.Config.maxActiveCount)
        assertNull(DraugrBonebow.Config.maxTotalSpawns)

        assertEquals(15, RunestoneConstruct.Config.maxActiveCount)
        assertNull(RunestoneConstruct.Config.maxTotalSpawns)
    }

    @Test
    fun spawnerLimitsActiveMonstersPerEnemyTypeSimultaneously() {
        val spawner = EnemySpawner()

        // Simulujeme 80 vĺn spawnov
        for (i in 1..80) {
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

        // Okamžitý počet živých nepriateľov je limitovaný per-type (35 WalkingTree + 15 WildWolf + 15 TundraAurochs + 15 DraugrRaider + 15 DraugrBonebow + 15 RunestoneConstruct = 110)
        assertEquals(35, spawner.enemies.count { it.isAlive && it.typeId == WalkingTree.Config.typeId })
        assertEquals(15, spawner.enemies.count { it.isAlive && it.typeId == WildWolf.Config.typeId })
        assertEquals(15, spawner.enemies.count { it.isAlive && it.typeId == TundraAurochs.Config.typeId })
        assertEquals(15, spawner.enemies.count { it.isAlive && it.typeId == DraugrRaider.Config.typeId })
        assertEquals(15, spawner.enemies.count { it.isAlive && it.typeId == DraugrBonebow.Config.typeId })
        assertEquals(15, spawner.enemies.count { it.isAlive && it.typeId == RunestoneConstruct.Config.typeId })
        assertEquals(110, spawner.enemies.count { it.isAlive })

        // Zničíme 5 z každého bežného typu
        spawner.enemies.filter { it.typeId == WalkingTree.Config.typeId }.take(5).forEach { it.takeDamage(100) }
        spawner.enemies.filter { it.typeId == WildWolf.Config.typeId }.take(5).forEach { it.takeDamage(100) }
        spawner.enemies.filter { it.typeId == TundraAurochs.Config.typeId }.take(5).forEach { it.takeDamage(100) }
        spawner.enemies.filter { it.typeId == DraugrRaider.Config.typeId }.take(5).forEach { it.takeDamage(100) }
        spawner.enemies.filter { it.typeId == DraugrBonebow.Config.typeId }.take(5).forEach { it.takeDamage(100) }
        spawner.enemies.filter { it.typeId == RunestoneConstruct.Config.typeId }.take(5).forEach { it.takeDamage(100) }

        assertEquals(30, spawner.enemies.count { it.isAlive && it.typeId == WalkingTree.Config.typeId })
        assertEquals(10, spawner.enemies.count { it.isAlive && it.typeId == WildWolf.Config.typeId })
        assertEquals(10, spawner.enemies.count { it.isAlive && it.typeId == TundraAurochs.Config.typeId })
        assertEquals(10, spawner.enemies.count { it.isAlive && it.typeId == DraugrRaider.Config.typeId })
        assertEquals(10, spawner.enemies.count { it.isAlive && it.typeId == DraugrBonebow.Config.typeId })
        assertEquals(10, spawner.enemies.count { it.isAlive && it.typeId == RunestoneConstruct.Config.typeId })

        // Pri ďalšom spawne sa doplnia chýbajúce monštrá späť do ich limitov (35, 15, 15, 15, 15 a 15)
        spawner.update(
            deltaTime = 0.5f,
            playerX = 0f,
            playerY = 0f,
            playerRadius = 40f,
            screenWidth = 1080,
            screenHeight = 2400,
            survivalTimeSeconds = 81 * 0.5f,
            playerLevel = 1
        )
        assertEquals(35, spawner.enemies.count { it.isAlive && it.typeId == WalkingTree.Config.typeId })
        assertEquals(15, spawner.enemies.count { it.isAlive && it.typeId == WildWolf.Config.typeId })
        assertEquals(15, spawner.enemies.count { it.isAlive && it.typeId == TundraAurochs.Config.typeId })
        assertEquals(15, spawner.enemies.count { it.isAlive && it.typeId == DraugrRaider.Config.typeId })
        assertEquals(15, spawner.enemies.count { it.isAlive && it.typeId == DraugrBonebow.Config.typeId })
        assertEquals(15, spawner.enemies.count { it.isAlive && it.typeId == RunestoneConstruct.Config.typeId })
        assertEquals(110, spawner.enemies.count { it.isAlive })

        // Po resete sa zoznam a počítadlá resetujú
        spawner.reset()
        assertEquals(0, spawner.enemies.size)
    }
}
