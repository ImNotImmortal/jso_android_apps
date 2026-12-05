package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeManager
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpgradeSelectionDistributionTest {

    @Test
    fun generateOptionsPrioritizesTwoNewWeaponUnlocksAndOneExistingUpgrade() {
        val state = GameState()
        // Na začiatku je odomknutý iba Luk (Bow) a 7 zbraní je zamknutých
        assertTrue(state.bow.isUnlocked)
        assertEquals(0, state.bow.totalUpgrades)

        val options = UpgradeManager.generateOptions(state)
        assertEquals(3, options.size)

        val unlockCount = options.count { it.levelBadgeKey == StringKey.NEW_WEAPON_BADGE }
        val existingUpgradeCount = options.count { it.levelBadgeKey != StringKey.NEW_WEAPON_BADGE }

        // MÚSI obsahovať 2 x odomknutie novej zbrane a 1 x vylepšenie existujúcej
        assertEquals(2, unlockCount)
        assertEquals(1, existingUpgradeCount)
    }

    @Test
    fun generateOptionsProvidesThreeUpgradesWhenAllWeaponsAreUnlocked() {
        val state = GameState()
        state.bow.isUnlocked = true
        state.throwingAxe.isUnlocked = true
        state.sword.isUnlocked = true
        state.flameSpheres.isUnlocked = true
        state.mjolnir.isUnlocked = true
        state.fallingAxe.isUnlocked = true
        state.fireball.isUnlocked = true
        state.chainLightning.isUnlocked = true
        state.thunderstrike.isUnlocked = true

        val options = UpgradeManager.generateOptions(state)
        assertEquals(3, options.size)

        val unlockCount = options.count { it.levelBadgeKey == StringKey.NEW_WEAPON_BADGE }
        assertEquals(0, unlockCount)
    }

    @Test
    fun generateOptionsStopsOfferingNewWeaponsOnceEightSlotsAreFilled() {
        val state = GameState()
        // Hráč má vybraných 8 aktívnych zbraní, 9. zbraň (Thunderstrike) ostáva zamknutá
        state.bow.isUnlocked = true
        state.throwingAxe.isUnlocked = true
        state.sword.isUnlocked = true
        state.flameSpheres.isUnlocked = true
        state.mjolnir.isUnlocked = true
        state.fallingAxe.isUnlocked = true
        state.fireball.isUnlocked = true
        state.chainLightning.isUnlocked = true

        assertEquals(GameState.MAX_ACTIVE_WEAPONS, state.getOrderedUnlockedWeapons().size)

        // Pri 8 plných slotoch sa už 9. zbraň nesmie ponúkať na odomknutie
        val options = UpgradeManager.generateOptions(state)
        assertEquals(3, options.size)
        assertEquals(0, options.count { it.levelBadgeKey == StringKey.NEW_WEAPON_BADGE })
        assertTrue(options.none { it.type == UpgradeType.THUNDERSTRIKE_UPGRADE })

        // Keď je všetkých 8 vybraných zbraní na max úrovni (15), ponúka sa Heal fallback
        state.bow.totalUpgrades = 15
        state.throwingAxe.totalUpgrades = 15
        state.sword.totalUpgrades = 15
        state.flameSpheres.totalUpgrades = 15
        state.mjolnir.totalUpgrades = 15
        state.fallingAxe.totalUpgrades = 15
        state.fireball.totalUpgrades = 15
        state.chainLightning.totalUpgrades = 15

        val maxedOptions = UpgradeManager.generateOptions(state)
        assertEquals(3, maxedOptions.size)
        assertTrue(maxedOptions.all { it.type == UpgradeType.HEAL_FALLBACK })
    }
}
