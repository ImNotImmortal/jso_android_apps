package com.example.tosurvivevalhalla.equipment.active.bow

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import com.example.tosurvivevalhalla.upgrades.WeaponAttributeSpec
import com.example.tosurvivevalhalla.upgrades.WeaponUpgradeBundleBuilder
import kotlin.random.Random

/**
 * Definícia vylepšení pre zbraň Luk (Bow) — max 7 upgradov, každá karta aplikuje 3 zlepšenia naraz.
 */
object BowUpgrades {

    fun createBundledUpgrade(
        gameState: GameState,
        excludedSignatures: Set<String> = emptySet(),
        random: Random = Random.Default,
    ): UpgradeOption {
        val bow = gameState.bow
        val nonDamageSpecs = listOf(
            WeaponAttributeSpec(
                attributeId = "speed",
                remainingPicks = Int.MAX_VALUE,
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_SPEED, 20) },
                applyEffect = { state -> state.bow.shotsPerSecond *= 1.20f },
            ),
            WeaponAttributeSpec(
                attributeId = "count",
                remainingPicks = (5 - bow.arrowCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_ARROWS) },
                applyEffect = { state -> state.bow.arrowCount = (state.bow.arrowCount + 1).coerceAtMost(5) },
            ),
            WeaponAttributeSpec(
                attributeId = "pierce",
                remainingPicks = (3 - bow.pierceCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_PIERCE) },
                applyEffect = { state -> state.bow.pierceCount = (state.bow.pierceCount + 1).coerceAtMost(3) },
            ),
            WeaponAttributeSpec(
                attributeId = "crit",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingAdditiveSteps(bow.critChance, 0.60f, 0.15f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_CRIT) },
                applyEffect = { state -> state.bow.critChance = (state.bow.critChance + 0.15f).coerceAtMost(0.60f) },
            ),
            WeaponAttributeSpec(
                attributeId = "burst",
                remainingPicks = (4 - bow.burstCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_BURST) },
                applyEffect = { state -> state.bow.burstCount = (state.bow.burstCount + 1).coerceAtMost(4) },
            ),
            WeaponAttributeSpec(
                attributeId = "ricochet",
                remainingPicks = (4 - bow.ricochetCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_RICOCHET) },
                applyEffect = { state -> state.bow.ricochetCount = (state.bow.ricochetCount + 1).coerceAtMost(4) },
            ),
        )

        return WeaponUpgradeBundleBuilder.buildBundleOption(
            weaponKey = "bow",
            weaponType = UpgradeType.BOW_UPGRADE,
            badgeKey = StringKey.BOW_BADGE,
            currentTotalUpgrades = bow.totalUpgrades,
            applyDamage = { state, bonus -> state.bow.damage += bonus },
            finalizeUpgrade = { state ->
                state.bow.totalUpgrades += 1
                state.bow.resetCooldown()
            },
            nonDamageSpecs = nonDamageSpecs,
            excludedSignatures = excludedSignatures,
            random = random,
        )
    }

    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        if (gameState.bow.totalUpgrades >= WeaponUpgradeBundleBuilder.MAX_WEAPON_UPGRADES) {
            return emptyList()
        }
        return listOf(createBundledUpgrade(gameState))
    }
}
