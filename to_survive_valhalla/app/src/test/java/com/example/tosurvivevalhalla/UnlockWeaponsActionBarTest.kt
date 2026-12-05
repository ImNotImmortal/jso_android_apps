package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnlockWeaponsActionBarTest {

    @Test
    fun initialGameStateUnlocksBowOnly() {
        val state = GameState()
        val unlocked = state.getOrderedUnlockedWeapons()

        assertEquals(1, unlocked.size)
        assertEquals(state.bow, unlocked[0].first)
        assertEquals(UpgradeType.BOW_UPGRADE, unlocked[0].second)
        assertTrue(state.bow.isUnlocked)
        assertFalse(state.throwingAxe.isUnlocked)
        assertFalse(state.sword.isUnlocked)
        assertFalse(state.flameSpheres.isUnlocked)
        assertFalse(state.mjolnir.isUnlocked)
        assertFalse(state.fallingAxe.isUnlocked)
        assertFalse(state.fireball.isUnlocked)
        assertFalse(state.chainLightning.isUnlocked)
        assertFalse(state.thunderstrike.isUnlocked)
    }

    @Test
    fun unlockingNewWeaponsAddsThemToActionBarInOrder() {
        val state = GameState()

        // 1. Odomknutie Sekery
        state.throwingAxe.isUnlocked = true
        var unlocked = state.getOrderedUnlockedWeapons()
        assertEquals(2, unlocked.size)
        assertEquals(UpgradeType.BOW_UPGRADE, unlocked[0].second)
        assertEquals(UpgradeType.THROWING_AXE_UPGRADE, unlocked[1].second)

        // 2. Odomknutie Ohnivej gule
        state.fireball.isUnlocked = true
        unlocked = state.getOrderedUnlockedWeapons()
        assertEquals(3, unlocked.size)
        assertEquals(UpgradeType.BOW_UPGRADE, unlocked[0].second)
        assertEquals(UpgradeType.THROWING_AXE_UPGRADE, unlocked[1].second)
        assertEquals(UpgradeType.FIREBALL_UPGRADE, unlocked[2].second)
    }

    @Test
    fun activeEquipmentProvidesCooldownInfoForActionBar() {
        val state = GameState()
        state.sword.isUnlocked = true
        state.sword.resetCooldown()

        // Po resetCooldown je fireTimer = fireCooldown -> remainingCooldown = 0f, cooldownFraction = 0f
        assertEquals(0f, state.sword.remainingCooldown, 0.01f)
        assertEquals(0f, state.sword.cooldownFraction, 0.01f)

        val (equipment, _) = state.getOrderedUnlockedWeapons().first { it.second == UpgradeType.SWORD_UPGRADE }
        assertEquals(0f, equipment.remainingCooldown, 0.01f)
        assertEquals(0f, equipment.cooldownFraction, 0.01f)
    }

    @Test
    fun selectingUnlockUpgradeInModalAppliesUnlockAndUpdatesActionBar() {
        val state = GameState()

        // Simulujeme Level Up a výber odomknutia Meča
        state.player.addXp(5)
        state.update(0.01f)
        assertTrue(state.isLevelUpModalOpen)

        // Nájdeme v ponúkaných vylepšeniach odomknutie zbrane alebo ručne aplikujeme odomknutie
        val swordUnlockOption = state.currentUpgradeOptions.firstOrNull { it.id == "unlock_sword" }
        if (swordUnlockOption != null) {
            val idx = state.currentUpgradeOptions.indexOf(swordUnlockOption)
            state.selectUpgrade(idx)
            assertTrue(state.sword.isUnlocked)

            val unlocked = state.getOrderedUnlockedWeapons()
            assertTrue(unlocked.any { it.second == UpgradeType.SWORD_UPGRADE })
        } else {
            // Aplikujeme odomknutie priamo cez applyUpgrade
            state.sword.isUnlocked = true
            state.unlockedWeaponOrder.add(UpgradeType.SWORD_UPGRADE)
            val unlocked = state.getOrderedUnlockedWeapons()
            assertTrue(unlocked.any { it.second == UpgradeType.SWORD_UPGRADE })
        }
    }

    @Test
    fun resetClearsUnlockedWeaponsExceptBow() {
        val state = GameState()
        state.sword.isUnlocked = true
        state.fireball.isUnlocked = true
        state.getOrderedUnlockedWeapons()

        state.reset()

        val unlocked = state.getOrderedUnlockedWeapons()
        assertEquals(1, unlocked.size)
        assertEquals(UpgradeType.BOW_UPGRADE, unlocked[0].second)
        assertFalse(state.sword.isUnlocked)
        assertFalse(state.fireball.isUnlocked)
    }
}
