package com.example.tosurvivevalhalla.equipment.active.fallingaxe

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import com.example.tosurvivevalhalla.upgrades.WeaponAttributeSpec
import com.example.tosurvivevalhalla.upgrades.WeaponUpgradeBundleBuilder
import kotlin.random.Random

/**
 * Definícia vylepšení pre zbraň Padajúca Sekera (Falling Axe) — max 7 upgradov, 3 zlepšenia na kartu.
 */
object FallingAxeUpgrades {

    fun createBundledUpgrade(
        gameState: GameState,
        excludedSignatures: Set<String> = emptySet(),
        random: Random = Random.Default,
    ): UpgradeOption {
        val fallingAxe = gameState.fallingAxe
        val nonDamageSpecs = listOf(
            WeaponAttributeSpec(
                attributeId = "speed",
                remainingPicks = Int.MAX_VALUE,
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_SPEED, 25) },
                applyEffect = { state -> state.fallingAxe.shotsPerSecond *= 1.25f },
            ),
            WeaponAttributeSpec(
                attributeId = "count",
                remainingPicks = (5 - fallingAxe.axeCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_AXES) },
                applyEffect = { state -> state.fallingAxe.axeCount = (state.fallingAxe.axeCount + 1).coerceAtMost(5) },
            ),
            WeaponAttributeSpec(
                attributeId = "pierce",
                remainingPicks = (3 - fallingAxe.pierceCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_PIERCE) },
                applyEffect = { state -> state.fallingAxe.pierceCount = (state.fallingAxe.pierceCount + 1).coerceAtMost(3) },
            ),
            WeaponAttributeSpec(
                attributeId = "crit",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingAdditiveSteps(fallingAxe.critChance, 0.60f, 0.15f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_CRIT) },
                applyEffect = { state -> state.fallingAxe.critChance = (state.fallingAxe.critChance + 0.15f).coerceAtMost(0.60f) },
            ),
            WeaponAttributeSpec(
                attributeId = "burst",
                remainingPicks = (4 - fallingAxe.burstCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_BURST) },
                applyEffect = { state -> state.fallingAxe.burstCount = (state.fallingAxe.burstCount + 1).coerceAtMost(4) },
            ),
        )

        return WeaponUpgradeBundleBuilder.buildBundleOption(
            weaponKey = "falling_axe",
            weaponType = UpgradeType.FALLING_AXE_UPGRADE,
            badgeKey = StringKey.FALLING_AXE_BADGE,
            currentTotalUpgrades = fallingAxe.totalUpgrades,
            applyDamage = { state, bonus -> state.fallingAxe.damage += bonus },
            finalizeUpgrade = { state ->
                state.fallingAxe.totalUpgrades += 1
                state.fallingAxe.resetCooldown()
            },
            nonDamageSpecs = nonDamageSpecs,
            excludedSignatures = excludedSignatures,
            random = random,
        )
    }

    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        if (gameState.fallingAxe.totalUpgrades >= WeaponUpgradeBundleBuilder.MAX_WEAPON_UPGRADES) {
            return emptyList()
        }
        return listOf(createBundledUpgrade(gameState))
    }
}
