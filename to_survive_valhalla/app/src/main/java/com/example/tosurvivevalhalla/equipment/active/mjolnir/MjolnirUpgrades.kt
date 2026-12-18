package com.example.tosurvivevalhalla.equipment.active.mjolnir

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import com.example.tosurvivevalhalla.upgrades.WeaponAttributeSpec
import com.example.tosurvivevalhalla.upgrades.WeaponUpgradeBundleBuilder
import kotlin.random.Random

/**
 * Definícia vylepšení pre zbraň Kladivo Mjolnir (Mjolnir) — max 7 upgradov, 3 zlepšenia na kartu.
 */
object MjolnirUpgrades {

    fun createBundledUpgrade(
        gameState: GameState,
        excludedSignatures: Set<String> = emptySet(),
        random: Random = Random.Default,
    ): UpgradeOption {
        val mjolnir = gameState.mjolnir
        val nonDamageSpecs = listOf(
            WeaponAttributeSpec(
                attributeId = "speed",
                remainingPicks = Int.MAX_VALUE,
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_SPEED, 25) },
                applyEffect = { state -> state.mjolnir.shotsPerSecond *= 1.25f },
            ),
            WeaponAttributeSpec(
                attributeId = "distance",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingMultiplicativeSteps(mjolnir.maxFlyDistance, 1400f, 1.25f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_DISTANCE) },
                applyEffect = { state -> state.mjolnir.maxFlyDistance *= 1.25f },
            ),
            WeaponAttributeSpec(
                attributeId = "count",
                remainingPicks = (5 - mjolnir.hammerCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_HAMMERS) },
                applyEffect = { state -> state.mjolnir.hammerCount = (state.mjolnir.hammerCount + 1).coerceAtMost(5) },
            ),
            WeaponAttributeSpec(
                attributeId = "crit",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingAdditiveSteps(mjolnir.critChance, 0.60f, 0.15f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_CRIT) },
                applyEffect = { state -> state.mjolnir.critChance = (state.mjolnir.critChance + 0.15f).coerceAtMost(0.60f) },
            ),
            WeaponAttributeSpec(
                attributeId = "burst",
                remainingPicks = (4 - mjolnir.burstCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_BURST) },
                applyEffect = { state -> state.mjolnir.burstCount = (state.mjolnir.burstCount + 1).coerceAtMost(4) },
            ),
        )

        return WeaponUpgradeBundleBuilder.buildBundleOption(
            weaponKey = "mjolnir",
            weaponType = UpgradeType.MJOLNIR_UPGRADE,
            badgeKey = StringKey.MJOLNIR_BADGE,
            currentTotalUpgrades = mjolnir.totalUpgrades,
            applyDamage = { state, bonus -> state.mjolnir.damage += bonus },
            finalizeUpgrade = { state ->
                state.mjolnir.totalUpgrades += 1
                state.mjolnir.resetCooldown()
            },
            nonDamageSpecs = nonDamageSpecs,
            excludedSignatures = excludedSignatures,
            random = random,
        )
    }

    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        if (gameState.mjolnir.totalUpgrades >= WeaponUpgradeBundleBuilder.MAX_WEAPON_UPGRADES) {
            return emptyList()
        }
        return listOf(createBundledUpgrade(gameState))
    }
}
