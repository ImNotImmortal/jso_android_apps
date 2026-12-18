package com.example.tosurvivevalhalla.equipment.active.throwingaxe

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import com.example.tosurvivevalhalla.upgrades.WeaponAttributeSpec
import com.example.tosurvivevalhalla.upgrades.WeaponUpgradeBundleBuilder
import kotlin.random.Random

/**
 * Definícia vylepšení pre zbraň Vrhacia Sekera (Throwing Axe) — max 7 upgradov, 3 zlepšenia na kartu.
 */
object ThrowingAxeUpgrades {

    fun createBundledUpgrade(
        gameState: GameState,
        excludedSignatures: Set<String> = emptySet(),
        random: Random = Random.Default,
    ): UpgradeOption {
        val throwingAxe = gameState.throwingAxe
        val nonDamageSpecs = listOf(
            WeaponAttributeSpec(
                attributeId = "speed",
                remainingPicks = Int.MAX_VALUE,
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_SPEED, 25) },
                applyEffect = { state -> state.throwingAxe.shotsPerSecond *= 1.25f },
            ),
            WeaponAttributeSpec(
                attributeId = "count",
                remainingPicks = (5 - throwingAxe.axeCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_AXES) },
                applyEffect = { state -> state.throwingAxe.axeCount = (state.throwingAxe.axeCount + 1).coerceAtMost(5) },
            ),
            WeaponAttributeSpec(
                attributeId = "distance",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingMultiplicativeSteps(throwingAxe.maxFlyDistance, 1200f, 1.25f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_DISTANCE) },
                applyEffect = { state -> state.throwingAxe.maxFlyDistance *= 1.25f },
            ),
            WeaponAttributeSpec(
                attributeId = "crit",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingAdditiveSteps(throwingAxe.critChance, 0.60f, 0.15f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_CRIT) },
                applyEffect = { state -> state.throwingAxe.critChance = (state.throwingAxe.critChance + 0.15f).coerceAtMost(0.60f) },
            ),
            WeaponAttributeSpec(
                attributeId = "burst",
                remainingPicks = (4 - throwingAxe.burstCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_BURST) },
                applyEffect = { state -> state.throwingAxe.burstCount = (state.throwingAxe.burstCount + 1).coerceAtMost(4) },
            ),
        )

        return WeaponUpgradeBundleBuilder.buildBundleOption(
            weaponKey = "throwing_axe",
            weaponType = UpgradeType.THROWING_AXE_UPGRADE,
            badgeKey = StringKey.THROWING_AXE_BADGE,
            currentTotalUpgrades = throwingAxe.totalUpgrades,
            applyDamage = { state, bonus -> state.throwingAxe.damage += bonus },
            finalizeUpgrade = { state ->
                state.throwingAxe.totalUpgrades += 1
                state.throwingAxe.resetCooldown()
            },
            nonDamageSpecs = nonDamageSpecs,
            excludedSignatures = excludedSignatures,
            random = random,
        )
    }

    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        if (gameState.throwingAxe.totalUpgrades >= WeaponUpgradeBundleBuilder.MAX_WEAPON_UPGRADES) {
            return emptyList()
        }
        return listOf(createBundledUpgrade(gameState))
    }
}
