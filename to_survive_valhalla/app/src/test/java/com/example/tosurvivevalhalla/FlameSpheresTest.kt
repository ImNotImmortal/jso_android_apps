package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.upgrades.UpgradeManager
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FlameSpheresTest {

    @Test
    fun baseFlameSpheresStartsAtZeroUpgradesWithCorrectInitialStats() {
        val state = GameState()
        val flameSpheres = state.flameSpheres

        assertEquals("flame_spheres", flameSpheres.id)
        assertEquals(0, flameSpheres.totalUpgrades)
        assertEquals(1, flameSpheres.level)
        assertEquals(1, flameSpheres.damage)
        assertEquals(5.0f, flameSpheres.duration, 0.01f) // Trvanie 5.0s
        assertEquals(0.10f, flameSpheres.shotsPerSecond, 0.01f)
        assertEquals(10.0f, flameSpheres.fireCooldown, 0.05f) // Cooldown 10.0s
        assertEquals(2, flameSpheres.sphereCount)
        assertEquals(120f, flameSpheres.orbitRadius, 0.01f)
    }

    @Test
    fun flameSpheresOrbitRunsForFiveSecondsDurationThenCooldownForTenSeconds() {
        val state = GameState()
        state.flameSpheres.isUnlocked = true

        // 1. V prvom kroku sa orbit vyvolá a stane sa aktívnym
        state.update(0.1f)
        assertTrue("Flame spheres orbit should be active at game start", state.flameSpheres.isOrbitActive)
        assertEquals(2, state.flameSpheres.getSpherePositions(state.player.x, state.player.y).size)

        // 2. Po 4.8 sekundách je orbit stále aktívny (4.9s celkovo)
        state.update(4.8f)
        assertTrue("Orbit should still be active before 5.0s duration expires", state.flameSpheres.isOrbitActive)

        // 3. Po dosiahnutí 5.0 sekúnd sa aktívny orbit skončí a spustí sa 1.0s fáza plynulého miznutia
        state.update(0.2f)
        assertFalse("Orbit active duration ends after 5.0s", state.flameSpheres.isOrbitActive)
        assertTrue("Vanishing phase is active for 1.0s after duration ends", state.flameSpheres.isVanishing)

        // 4. Po uplynutí 1.0s fázy miznutia sféry úplne zmiznú
        state.update(1.0f)
        assertFalse("Vanishing phase finishes after 1.0s", state.flameSpheres.isVanishing)
        assertTrue("No sphere positions when vanishing completes", state.flameSpheres.getSpherePositions(state.player.x, state.player.y).isEmpty())

        // 5. Počas zvyšku cooldownu zostáva neaktívny
        state.update(8.5f)
        assertFalse("Orbit should remain in cooldown during pause", state.flameSpheres.isOrbitActive)

        // 6. Po uplynutí cooldownu sa orbit vyvolá znova
        state.update(0.8f)
        assertTrue("Orbit should activate again after cooldown completes", state.flameSpheres.isOrbitActive)
    }

    @Test
    fun flameSpheresDamagesEnemiesInOrbitOnTouch() {
        val state = GameState()
        state.flameSpheres.isUnlocked = true

        // Nepriateľ v dosahu orbitu (120 px napravo od hrdinu)
        val enemyInOrbit = WalkingTree(120f, 0f, hp = 10)
        state.enemySpawner.enemies.add(enemyInOrbit)

        // Odsimulujeme krátky časový krok, aby sféra zranila nepriateľa
        repeat(5) { state.update(0.1f) }

        assertTrue("Enemy touching flame sphere in orbit should take damage", enemyInOrbit.hp < 10)
    }

    @Test
    fun flameSpheresUpgradesCanBeGeneratedAndApplied() {
        val state = GameState()
        state.flameSpheres.isUnlocked = true

        val options = UpgradeManager.generateOptions(state)
        assertTrue("Options should be generated", options.size == 3)

        val option = options.firstOrNull { it.type == UpgradeType.FLAME_SPHERES_UPGRADE }
        if (option != null) {
            option.applyUpgrade(state)
            assertEquals(1, state.flameSpheres.totalUpgrades)
        }
    }
}
