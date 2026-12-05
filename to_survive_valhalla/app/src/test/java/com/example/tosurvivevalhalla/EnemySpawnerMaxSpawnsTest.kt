package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.enemies.EnemySpawner
import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.enemies.wildwolf.WildWolf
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

        // Okamžitý počet živých nepriateľov je limitovaný per-type (35 WalkingTree + 15 WildWolf = 50)
        assertEquals(35, spawner.enemies.count { it.isAlive && it.typeId == WalkingTree.Config.typeId })
        assertEquals(15, spawner.enemies.count { it.isAlive && it.typeId == WildWolf.Config.typeId })
        assertEquals(50, spawner.enemies.count { it.isAlive })

        // Zničíme 5 WalkingTree a 5 WildWolf nepriateľov
        spawner.enemies.filter { it.typeId == WalkingTree.Config.typeId }.take(5).forEach { it.takeDamage(100) }
        spawner.enemies.filter { it.typeId == WildWolf.Config.typeId }.take(5).forEach { it.takeDamage(100) }

        assertEquals(30, spawner.enemies.count { it.isAlive && it.typeId == WalkingTree.Config.typeId })
        assertEquals(10, spawner.enemies.count { it.isAlive && it.typeId == WildWolf.Config.typeId })

        // Pri ďalšom spawne sa doplnia chýbajúce monštrá späť do ich limitov (35 a 15)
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
        assertEquals(50, spawner.enemies.count { it.isAlive })

        // Po resete sa zoznam a počítadlá resetujú
        spawner.reset()
        assertEquals(0, spawner.enemies.size)
    }
}
