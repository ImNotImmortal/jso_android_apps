package com.example.tosurvivevalhalla.equipment.active.thunderstrike

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import com.example.tosurvivevalhalla.upgrades.WeaponAttributeSpec
import com.example.tosurvivevalhalla.upgrades.WeaponUpgradeBundleBuilder
import kotlin.random.Random

/**
 * Definícia vylepšení pre útok Thunderstrike (Blesk z oblohy) — max 7 upgradov, 3 zlepšenia na kartu.
 */
object ThunderstrikeUpgrades {

    fun createBundledUpgrade(
        gameState: GameState,
        excludedSignatures: Set<String> = emptySet(),
        random: Random = Random.Default,
    ): UpgradeOption {
        val thunderstrike = gameState.thunderstrike
        val nonDamageSpecs = listOf(
            WeaponAttributeSpec(
                attributeId = "speed",
                remainingPicks = Int.MAX_VALUE,
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_SPEED, 25) },
                applyEffect = { state -> state.thunderstrike.shotsPerSecond *= 1.25f },
            ),
            WeaponAttributeSpec(
                attributeId = "count",
                remainingPicks = (5 - thunderstrike.strikeCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_STRIKES) },
                applyEffect = { state -> state.thunderstrike.strikeCount = (state.thunderstrike.strikeCount + 1).coerceAtMost(5) },
            ),
            WeaponAttributeSpec(
                attributeId = "radius",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingMultiplicativeSteps(thunderstrike.impactRadius, 140f, 1.25f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_REACH) },
                applyEffect = { state ->
                    state.thunderstrike.impactRadius = (state.thunderstrike.impactRadius * 1.25f).coerceAtMost(140f)
                },
            ),
            WeaponAttributeSpec(
                attributeId = "crit",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingAdditiveSteps(thunderstrike.critChance, 0.60f, 0.15f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_CRIT) },
                applyEffect = { state -> state.thunderstrike.critChance = (state.thunderstrike.critChance + 0.15f).coerceAtMost(0.60f) },
            ),
            WeaponAttributeSpec(
                attributeId = "burst",
                remainingPicks = (3 - thunderstrike.burstCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_BURST) },
                applyEffect = { state -> state.thunderstrike.burstCount = (state.thunderstrike.burstCount + 1).coerceAtMost(3) },
            ),
        )

        return WeaponUpgradeBundleBuilder.buildBundleOption(
            weaponKey = "thunderstrike",
            weaponType = UpgradeType.THUNDERSTRIKE_UPGRADE,
            badgeKey = StringKey.THUNDERSTRIKE_BADGE,
            currentTotalUpgrades = thunderstrike.totalUpgrades,
            applyDamage = { state, bonus -> state.thunderstrike.damage += bonus },
            finalizeUpgrade = { state ->
                state.thunderstrike.totalUpgrades += 1
                state.thunderstrike.resetCooldown()
            },
            nonDamageSpecs = nonDamageSpecs,
            excludedSignatures = excludedSignatures,
            random = random,
        )
    }

    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        if (gameState.thunderstrike.totalUpgrades >= WeaponUpgradeBundleBuilder.MAX_WEAPON_UPGRADES) {
            return emptyList()
        }
        return listOf(createBundledUpgrade(gameState))
    }
}
