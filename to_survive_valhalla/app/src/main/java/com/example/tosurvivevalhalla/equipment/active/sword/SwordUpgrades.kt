package com.example.tosurvivevalhalla.equipment.active.sword

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import com.example.tosurvivevalhalla.upgrades.WeaponAttributeSpec
import com.example.tosurvivevalhalla.upgrades.WeaponUpgradeBundleBuilder
import kotlin.random.Random

/**
 * Definícia vylepšení pre zbraň Meč (Sword) — max 7 upgradov, 3 zlepšenia na kartu.
 */
object SwordUpgrades {

    fun createBundledUpgrade(
        gameState: GameState,
        excludedSignatures: Set<String> = emptySet(),
        random: Random = Random.Default,
    ): UpgradeOption {
        val sword = gameState.sword
        val nonDamageSpecs = listOf(
            WeaponAttributeSpec(
                attributeId = "speed",
                remainingPicks = Int.MAX_VALUE,
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_SPEED, 20) },
                applyEffect = { state -> state.sword.shotsPerSecond *= 1.20f },
            ),
            WeaponAttributeSpec(
                attributeId = "radius",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingMultiplicativeSteps(sword.slashRadius, 450f, 1.25f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_REACH) },
                applyEffect = { state -> state.sword.slashRadius *= 1.25f },
            ),
            WeaponAttributeSpec(
                attributeId = "arc",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingAdditiveSteps(sword.slashArcAngle, 270f, 20f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_ARC) },
                applyEffect = { state -> state.sword.slashArcAngle = (state.sword.slashArcAngle + 20f).coerceAtMost(270f) },
            ),
            WeaponAttributeSpec(
                attributeId = "count",
                remainingPicks = (4 - sword.swordCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_SLASH_DIRS) },
                applyEffect = { state -> state.sword.swordCount = (state.sword.swordCount + 1).coerceAtMost(4) },
            ),
            WeaponAttributeSpec(
                attributeId = "crit",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingAdditiveSteps(sword.critChance, 0.60f, 0.15f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_CRIT) },
                applyEffect = { state -> state.sword.critChance = (state.sword.critChance + 0.15f).coerceAtMost(0.60f) },
            ),
            WeaponAttributeSpec(
                attributeId = "burst",
                remainingPicks = (4 - sword.burstCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_BURST) },
                applyEffect = { state -> state.sword.burstCount = (state.sword.burstCount + 1).coerceAtMost(4) },
            ),
        )

        return WeaponUpgradeBundleBuilder.buildBundleOption(
            weaponKey = "sword",
            weaponType = UpgradeType.SWORD_UPGRADE,
            badgeKey = StringKey.SWORD_BADGE,
            currentTotalUpgrades = sword.totalUpgrades,
            applyDamage = { state, bonus -> state.sword.damage += bonus },
            finalizeUpgrade = { state ->
                state.sword.totalUpgrades += 1
                state.sword.resetCooldown()
            },
            nonDamageSpecs = nonDamageSpecs,
            excludedSignatures = excludedSignatures,
            random = random,
        )
    }

    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        if (gameState.sword.totalUpgrades >= WeaponUpgradeBundleBuilder.MAX_WEAPON_UPGRADES) {
            return emptyList()
        }
        return listOf(createBundledUpgrade(gameState))
    }
}
