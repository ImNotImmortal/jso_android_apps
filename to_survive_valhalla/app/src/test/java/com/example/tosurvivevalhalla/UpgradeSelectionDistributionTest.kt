package com.example.tosurvivevalhalla

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeManager
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class UpgradeSelectionDistributionTest {

    @Test
    fun generateOptionsPrioritizesTwoNewWeaponUnlocksAndOneExistingUpgrade() {
        val state = GameState()
        // Na začiatku je odomknutý iba Luk (Bow) a 8 zbraní je zamknutých
        assertTrue(state.bow.isUnlocked)
        assertEquals(0, state.bow.totalUpgrades)

        val options = UpgradeManager.generateOptions(state, Random(42))
        assertEquals(3, options.size)

        val unlockCount = options.count { it.levelBadgeKey == StringKey.NEW_WEAPON_BADGE }
        val existingUpgrade = options.first { it.levelBadgeKey != StringKey.NEW_WEAPON_BADGE }

        // MUSÍ obsahovať 2× odomknutie novej zbrane a 1× 3-zlepšenú kartu existujúcej zbrane
        assertEquals(2, unlockCount)
        assertEquals(3, existingUpgrade.effects.size)
        assertTrue(existingUpgrade.effects[0].isDamage)
        assertTrue(existingUpgrade.effects[0].damageBonus in 1..3)
        assertFalse(existingUpgrade.effects[2].isDamage)
        assertEquals(3, existingUpgrade.description.lines().size)
    }

    @Test
    fun generateOptionsProvidesThreeBundledUpgradesWhenAllWeaponsAreUnlocked() {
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

        val options = UpgradeManager.generateOptions(state, Random(7))
        assertEquals(3, options.size)
        assertEquals(0, options.count { it.levelBadgeKey == StringKey.NEW_WEAPON_BADGE })
        assertTrue(options.all { it.effects.size == 3 })
    }

    @Test
    fun generateOptionsStopsOfferingNewWeaponsOnceEightSlotsAreFilledAndCapsAtSevenUpgrades() {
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
        val options = UpgradeManager.generateOptions(state, Random(11))
        assertEquals(3, options.size)
        assertEquals(0, options.count { it.levelBadgeKey == StringKey.NEW_WEAPON_BADGE })
        assertTrue(options.none { it.type == UpgradeType.THUNDERSTRIKE_UPGRADE })

        // Keď je všetkých 8 vybraných zbraní na max úrovni (7 upgradov), ponúka sa Heal fallback
        state.bow.totalUpgrades = 7
        state.throwingAxe.totalUpgrades = 7
        state.sword.totalUpgrades = 7
        state.flameSpheres.totalUpgrades = 7
        state.mjolnir.totalUpgrades = 7
        state.fallingAxe.totalUpgrades = 7
        state.fireball.totalUpgrades = 7
        state.chainLightning.totalUpgrades = 7

        val maxedOptions = UpgradeManager.generateOptions(state)
        assertEquals(3, maxedOptions.size)
        assertTrue(maxedOptions.all { it.type == UpgradeType.HEAL_FALLBACK })
    }

    @Test
    fun everyBundledWeaponCardHasFirstDamage1To3OptionalSecondDamageAndNonDamageThird() {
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

        val rng = Random(12345)
        var sawSingleDamageCard = false
        var sawDoubleDamageCard = false
        var sawRepeatedWeaponWithDistinctBundles = false

        repeat(200) {
            val options = UpgradeManager.generateOptions(state, rng)
            assertEquals(3, options.size)

            // Všetky 3 karty musia mať unikátny podpis (aj keď sa rovnaká zbraň objaví viackrát)
            assertEquals(3, options.map { it.bundleSignature }.toSet().size)

            val countsByType = options.groupingBy { it.type }.eachCount()
            // Pri viacerých odomknutých zbraniach sa rovnaká zbraň objaví max 2×
            assertTrue(countsByType.values.all { it <= 2 })
            if (countsByType.values.any { it == 2 }) {
                sawRepeatedWeaponWithDistinctBundles = true
            }

            for (opt in options) {
                assertEquals(3, opt.effects.size)
                // 1. zlepšenie je vždy poškodenie 1..3
                assertTrue(opt.effects[0].isDamage)
                assertTrue(opt.effects[0].damageBonus in 1..3)
                // 2. zlepšenie môže byť čokoľvek (ak poškodenie, tak 1..3)
                if (opt.effects[1].isDamage) {
                    assertTrue(opt.effects[1].damageBonus in 1..3)
                    sawDoubleDamageCard = true
                } else {
                    sawSingleDamageCard = true
                }
                // 3. zlepšenie musí byť vždy iné ako poškodenie (poškodenie max 2×)
                assertFalse("Third effect must never be damage", opt.effects[2].isDamage)
                assertTrue(opt.effects.count { it.isDamage } in 1..2)
                // Jednorazový Burn sa nesmie objaviť 2× na jednej karte
                assertTrue(opt.effects.count { it.attributeId == "burn" } <= 1)
                // Odznak zobrazuje /7
                assertTrue("Expected /7 badge, got: ${opt.levelBadge}", opt.levelBadge.contains("/7)"))
            }
        }

        assertTrue("Expected some cards with 1 damage effect", sawSingleDamageCard)
        assertTrue("Expected some cards with 2 damage effects", sawDoubleDamageCard)
        assertTrue("Expected same weapon to occasionally appear twice with distinct upgrades", sawRepeatedWeaponWithDistinctBundles)
    }

    @Test
    fun singleRemainingUpgradableWeaponGeneratesThreeDistinctBundledCards() {
        val state = GameState()
        // 8 slotov plných, 7 zbraní na max 7/7, iba Luk má 0/7
        state.bow.isUnlocked = true; state.bow.totalUpgrades = 0
        state.throwingAxe.isUnlocked = true; state.throwingAxe.totalUpgrades = 7
        state.sword.isUnlocked = true; state.sword.totalUpgrades = 7
        state.flameSpheres.isUnlocked = true; state.flameSpheres.totalUpgrades = 7
        state.mjolnir.isUnlocked = true; state.mjolnir.totalUpgrades = 7
        state.fallingAxe.isUnlocked = true; state.fallingAxe.totalUpgrades = 7
        state.fireball.isUnlocked = true; state.fireball.totalUpgrades = 7
        state.chainLightning.isUnlocked = true; state.chainLightning.totalUpgrades = 7

        val options = UpgradeManager.generateOptions(state, Random(99))
        assertEquals(3, options.size)
        assertTrue(options.all { it.type == UpgradeType.BOW_UPGRADE })
        assertEquals(3, options.map { it.bundleSignature }.toSet().size)
    }
}
