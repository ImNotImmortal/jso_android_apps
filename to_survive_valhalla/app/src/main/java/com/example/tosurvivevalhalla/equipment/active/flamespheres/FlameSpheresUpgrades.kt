package com.example.tosurvivevalhalla.equipment.active.flamespheres

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import com.example.tosurvivevalhalla.upgrades.WeaponAttributeSpec
import com.example.tosurvivevalhalla.upgrades.WeaponUpgradeBundleBuilder
import kotlin.random.Random

/**
 * Definícia vylepšení pre zbraň Plamenné Sféry (Flame Spheres) — max 7 upgradov, 3 zlepšenia na kartu.
 */
object FlameSpheresUpgrades {

    fun createBundledUpgrade(
        gameState: GameState,
        excludedSignatures: Set<String> = emptySet(),
        random: Random = Random.Default,
    ): UpgradeOption {
        val flameSpheres = gameState.flameSpheres
        val nonDamageSpecs = listOf(
            WeaponAttributeSpec(
                attributeId = "duration",
                remainingPicks = Int.MAX_VALUE,
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_DURATION) },
                applyEffect = { state -> state.flameSpheres.duration += 1.5f },
            ),
            WeaponAttributeSpec(
                attributeId = "speed",
                remainingPicks = Int.MAX_VALUE,
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_SPEED, 25) },
                applyEffect = { state -> state.flameSpheres.shotsPerSecond *= 1.25f },
            ),
            WeaponAttributeSpec(
                attributeId = "count",
                remainingPicks = (6 - flameSpheres.sphereCount).coerceAtLeast(0),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_SPHERES) },
                applyEffect = { state -> state.flameSpheres.sphereCount = (state.flameSpheres.sphereCount + 1).coerceAtMost(6) },
            ),
            WeaponAttributeSpec(
                attributeId = "radius",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingMultiplicativeSteps(flameSpheres.orbitRadius, 380f, 1.25f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_REACH) },
                applyEffect = { state -> state.flameSpheres.orbitRadius *= 1.25f },
            ),
            WeaponAttributeSpec(
                attributeId = "rotation",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingMultiplicativeSteps(flameSpheres.orbitRotationSpeed, 600f, 1.25f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_ROTATION) },
                applyEffect = { state -> state.flameSpheres.orbitRotationSpeed *= 1.25f },
            ),
            WeaponAttributeSpec(
                attributeId = "crit",
                remainingPicks = WeaponUpgradeBundleBuilder.remainingAdditiveSteps(flameSpheres.critChance, 0.60f, 0.15f),
                labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_CRIT) },
                applyEffect = { state -> state.flameSpheres.critChance = (state.flameSpheres.critChance + 0.15f).coerceAtMost(0.60f) },
            ),
        )

        return WeaponUpgradeBundleBuilder.buildBundleOption(
            weaponKey = "flame_spheres",
            weaponType = UpgradeType.FLAME_SPHERES_UPGRADE,
            badgeKey = StringKey.FLAME_SPHERES_BADGE,
            currentTotalUpgrades = flameSpheres.totalUpgrades,
            applyDamage = { state, bonus -> state.flameSpheres.damage += bonus },
            finalizeUpgrade = { state ->
                state.flameSpheres.totalUpgrades += 1
                state.flameSpheres.resetCooldown()
            },
            nonDamageSpecs = nonDamageSpecs,
            excludedSignatures = excludedSignatures,
            random = random,
        )
    }

    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        if (gameState.flameSpheres.totalUpgrades >= WeaponUpgradeBundleBuilder.MAX_WEAPON_UPGRADES) {
            return emptyList()
        }
        return listOf(createBundledUpgrade(gameState))
    }
}
