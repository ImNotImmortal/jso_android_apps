package com.example.tosurvivevalhalla.equipment.active.fireball

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import com.example.tosurvivevalhalla.upgrades.WeaponAttributeSpec
import com.example.tosurvivevalhalla.upgrades.WeaponUpgradeBundleBuilder
import kotlin.random.Random

/**
 * Definícia vylepšení pre zbraň Ohnivá Guľa (Fireball) — max 7 upgradov, 3 zlepšenia na kartu.
 */
object FireballUpgrades {

    fun createBundledUpgrade(
        gameState: GameState,
        excludedSignatures: Set<String> = emptySet(),
        random: Random = Random.Default,
    ): UpgradeOption {
        val fireball = gameState.fireball
        val nonDamageSpecs = listOf(
            WeaponAttributeSpec(
                attributeId = "speed",
                remainingPicks = Int.MAX_VALUE,
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_SPEED, 25) },
                applyEffect = { state -> state.fireball.shotsPerSecond *= 1.25f },
            ),
            WeaponAttributeSpec(
                attributeId = "count",
                remainingPicks = (5 - fireball.fireballCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_FIREBALLS) },
                applyEffect = { state -> state.fireball.fireballCount = (state.fireball.fireballCount + 1).coerceAtMost(5) },
            ),
            WeaponAttributeSpec(
                attributeId = "burn",
                remainingPicks = if (!fireball.isBurnEnabled) 1 else 0,
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_BURN) },
                applyEffect = { state -> state.fireball.isBurnEnabled = true },
            ),
            WeaponAttributeSpec(
                attributeId = "crit",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingAdditiveSteps(fireball.critChance, 0.60f, 0.15f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_CRIT) },
                applyEffect = { state -> state.fireball.critChance = (state.fireball.critChance + 0.15f).coerceAtMost(0.60f) },
            ),
            WeaponAttributeSpec(
                attributeId = "burst",
                remainingPicks = (4 - fireball.burstCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_BURST) },
                applyEffect = { state -> state.fireball.burstCount = (state.fireball.burstCount + 1).coerceAtMost(4) },
            ),
        )

        return WeaponUpgradeBundleBuilder.buildBundleOption(
            weaponKey = "fireball",
            weaponType = UpgradeType.FIREBALL_UPGRADE,
            badgeKey = StringKey.FIREBALL_BADGE,
            currentTotalUpgrades = fireball.totalUpgrades,
            applyDamage = { state, bonus -> state.fireball.damage += bonus },
            finalizeUpgrade = { state ->
                state.fireball.totalUpgrades += 1
                state.fireball.resetCooldown()
            },
            nonDamageSpecs = nonDamageSpecs,
            excludedSignatures = excludedSignatures,
            random = random,
        )
    }

    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        if (gameState.fireball.totalUpgrades >= WeaponUpgradeBundleBuilder.MAX_WEAPON_UPGRADES) {
            return emptyList()
        }
        return listOf(createBundledUpgrade(gameState))
    }
}
