package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf.WildWolf
import com.example.tosurvivevalhalla.equipment.active.thunderstrike.Thunderstrike
import com.example.tosurvivevalhalla.equipment.active.thunderstrike.ThunderstrikeUpgrades
import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ThunderstrikeTest {

    @Test
    fun thunderstrikeHasExpectedBaseStats() {
        val ts = Thunderstrike()
        assertFalse(ts.isUnlocked)
        assertEquals(3.0f, ts.fireCooldown, 0.05f)
        assertEquals(5, ts.damage)
        assertEquals(1, ts.strikeCount)
        assertEquals(60f, ts.impactRadius, 0.01f)
        assertEquals(0.15f, ts.critChance, 0.001f)
        assertEquals(1, ts.burstCount)
        assertEquals(1, ts.level)
    }

    @Test
    fun thunderstrikeStrikesFromSkyAndDamagesEnemy() {
        val state = GameState()
        state.screenWidth = 1080
        state.screenHeight = 1920
        state.thunderstrike.isUnlocked = true
        state.thunderstrike.critChance = 0f
        state.thunderstrike.resetCooldown()

        val target = WalkingTree(x = 300f, y = 400f, hp = 20)
        state.enemySpawner.enemies.add(target)

        // Spustí okamžitý úder z oblohy (cooldown je vynulovaný)
        state.thunderstrike.update(
            deltaTime = 0.05f,
            playerX = 0f,
            playerY = 0f,
            enemies = state.enemySpawner.enemies,
            screenWidth = state.screenWidth,
            screenHeight = state.screenHeight
        )

        assertEquals(15, target.hp)
        assertEquals(1, state.thunderstrike.strikeEffects.size)

        val effect = state.thunderstrike.strikeEffects.first()
        assertEquals(target.x, effect.targetX, 0.01f)
        assertEquals(target.y, effect.targetY, 0.01f)
        // Blesk musí začínať vysoko na oblohe nad cieľom (nie u hráča!)
        assertTrue("Expected skyY (${effect.skyY}) to be far above targetY (${effect.targetY})", effect.skyY < effect.targetY - 900f)
        assertTrue("Main bolt should start at skyY", effect.mainBoltPoints.first().second == effect.skyY)
        assertTrue("Main bolt should end at targetY", effect.mainBoltPoints.last().second == effect.targetY)
    }

    @Test
    fun thunderstrikePrioritizesHigherHpEnemiesWhileRemainingRandom() {
        val ts = Thunderstrike()
        val lowHpEnemy = WalkingTree(x = 100f, y = 100f, hp = 2)
        val highHpEnemy = WildWolf(x = 200f, y = 200f, hp = 10)
        val candidates = listOf(lowHpEnemy, highHpEnemy)

        val rng = Random(42)
        var highHpPicks = 0
        var lowHpPicks = 0
        val trials = 1000

        repeat(trials) {
            val picked = ts.selectWeightedRandomTarget(candidates, rng)
            assertNotNull(picked)
            if (picked === highHpEnemy) highHpPicks++ else lowHpPicks++
        }

        // Váhy: 10² = 100 vs 2² = 4 -> ~96% pre highHpEnemy, ~4% pre lowHpEnemy
        assertTrue("High-HP enemy should be strongly prioritized (got $highHpPicks/$trials)", highHpPicks > 850)
        assertTrue("Selection must still be random, not 100% deterministic (lowHpPicks=$lowHpPicks)", lowHpPicks > 0)
    }

    @Test
    fun thunderstrikeDealsSplashDamageInImpactRadius() {
        val ts = Thunderstrike()
        ts.isUnlocked = true
        ts.critChance = 0f
        ts.damage = 6
        ts.impactRadius = 80f
        ts.resetCooldown()

        val primary = WalkingTree(x = 200f, y = 200f, hp = 500)
        val nearby = WalkingTree(x = 240f, y = 210f, hp = 1)
        val far = WalkingTree(x = 500f, y = 500f, hp = 1)
        val enemies = listOf(primary, nearby, far)

        // Primárny nepriateľ má 500 HP (váha 250 000 vs 1), nearby v okruhu 80px dostane 50% splash (3 dmg)
        ts.update(0.05f, 200f, 200f, enemies, 1080, 1920)

        assertEquals("Primary enemy should take primary damage", 494, primary.hp)
        assertFalse("Nearby enemy within impactRadius should be killed by splash", nearby.isAlive)
        assertEquals("Far enemy outside impactRadius should be untouched", 1, far.hp)
    }

    @Test
    fun thunderstrikeUpgradesCanBeGeneratedAndApplied() {
        val state = GameState()
        state.thunderstrike.isUnlocked = true

        val options = ThunderstrikeUpgrades.getAvailableUpgrades(state)
        assertEquals(1, options.size)
        val bundle = options.first()
        assertEquals(UpgradeType.THUNDERSTRIKE_UPGRADE, bundle.type)
        assertEquals(3, bundle.effects.size)
        assertTrue(bundle.effects[0].isDamage)
        assertTrue(bundle.effects[0].damageBonus in 1..3)
        assertFalse(bundle.effects[2].isDamage)

        val expectedDmgBonus = bundle.effects.filter { it.isDamage }.sumOf { it.damageBonus }
        val prevDmg = state.thunderstrike.damage
        bundle.applyUpgrade(state)
        assertEquals(prevDmg + expectedDmgBonus, state.thunderstrike.damage)
        assertEquals(1, state.thunderstrike.totalUpgrades)
        assertEquals(2, state.thunderstrike.level)
    }
}
