package com.example.tosurvivevalhalla.equipment.active.chainlightning

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import com.example.tosurvivevalhalla.upgrades.WeaponAttributeSpec
import com.example.tosurvivevalhalla.upgrades.WeaponUpgradeBundleBuilder
import kotlin.random.Random

/**
 * Definícia vylepšení pre zbraň Reťazový Blesk (Chain Lightning) — max 7 upgradov, 3 zlepšenia na kartu.
 */
object ChainLightningUpgrades {

    fun createBundledUpgrade(
        gameState: GameState,
        excludedSignatures: Set<String> = emptySet(),
        random: Random = Random.Default,
    ): UpgradeOption {
        val chainLightning = gameState.chainLightning
        val nonDamageSpecs = listOf(
            WeaponAttributeSpec(
                attributeId = "speed",
                remainingPicks = Int.MAX_VALUE,
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_SPEED, 25) },
                applyEffect = { state -> state.chainLightning.shotsPerSecond *= 1.25f },
            ),
            WeaponAttributeSpec(
                attributeId = "count",
                remainingPicks = (6 - chainLightning.chainCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_CHAINS) },
                applyEffect = { state -> state.chainLightning.chainCount = (state.chainLightning.chainCount + 1).coerceAtMost(6) },
            ),
            WeaponAttributeSpec(
                attributeId = "decay",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingAdditiveSteps(chainLightning.damageDecayFactor, 0.95f, 0.10f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_DECAY) },
                applyEffect = { state ->
                    state.chainLightning.damageDecayFactor = (state.chainLightning.damageDecayFactor + 0.10f).coerceAtMost(0.95f)
                },
            ),
            WeaponAttributeSpec(
                attributeId = "radius",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingMultiplicativeSteps(chainLightning.chainRadius, 600f, 1.25f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_REACH) },
                applyEffect = { state -> state.chainLightning.chainRadius *= 1.25f },
            ),
            WeaponAttributeSpec(
                attributeId = "multicast",
                remainingPicks = (4 - chainLightning.multicastCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_MULTICAST) },
                applyEffect = { state -> state.chainLightning.multicastCount = (state.chainLightning.multicastCount + 1).coerceAtMost(4) },
            ),
            WeaponAttributeSpec(
                attributeId = "crit",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingAdditiveSteps(chainLightning.critChance, 0.60f, 0.15f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_CRIT) },
                applyEffect = { state -> state.chainLightning.critChance = (state.chainLightning.critChance + 0.15f).coerceAtMost(0.60f) },
            ),
        )

        return WeaponUpgradeBundleBuilder.buildBundleOption(
            weaponKey = "chain_lightning",
            weaponType = UpgradeType.CHAIN_LIGHTNING_UPGRADE,
            badgeKey = StringKey.CHAIN_LIGHTNING_BADGE,
            currentTotalUpgrades = chainLightning.totalUpgrades,
            applyDamage = { state, bonus -> state.chainLightning.damage += bonus },
            finalizeUpgrade = { state ->
                state.chainLightning.totalUpgrades += 1
                state.chainLightning.resetCooldown()
            },
            nonDamageSpecs = nonDamageSpecs,
            excludedSignatures = excludedSignatures,
            random = random,
        )
    }

    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        if (gameState.chainLightning.totalUpgrades >= WeaponUpgradeBundleBuilder.MAX_WEAPON_UPGRADES) {
            return emptyList()
        }
        return listOf(createBundledUpgrade(gameState))
    }
}
