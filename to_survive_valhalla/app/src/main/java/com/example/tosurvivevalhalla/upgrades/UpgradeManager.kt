package com.example.tosurvivevalhalla.upgrades

import com.example.tosurvivevalhalla.equipment.active.bow.BowUpgrades
import com.example.tosurvivevalhalla.equipment.active.chainlightning.ChainLightningUpgrades
import com.example.tosurvivevalhalla.equipment.active.fallingaxe.FallingAxeUpgrades
import com.example.tosurvivevalhalla.equipment.active.fireball.FireballUpgrades
import com.example.tosurvivevalhalla.equipment.active.flamespheres.FlameSpheresUpgrades
import com.example.tosurvivevalhalla.equipment.active.mjolnir.MjolnirUpgrades
import com.example.tosurvivevalhalla.equipment.active.sword.SwordUpgrades
import com.example.tosurvivevalhalla.equipment.active.throwingaxe.ThrowingAxeUpgrades
import com.example.tosurvivevalhalla.equipment.active.thunderstrike.ThunderstrikeUpgrades
import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.StringKey
import kotlin.random.Random

/**
 * Správca vylepšení. Generuje 3 karty ponuky pri postupe na novú úroveň (Level Up).
 *
 * Pravidlá:
 * - Každý aktívny útok možno v hre vylepšiť maximálne **7×** ([MAX_WEAPON_UPGRADES] = `7`).
 * - Každá karta vylepšenia útoku obsahuje **3 zlepšenia naraz**:
 *   1. vždy poškodenie `+1` až `+3` HP,
 *   2. náhodné zlepšenie zo všetkých dostupných atribútov útoku (vrátane poškodenia `+1` až `+3`),
 *   3. náhodné zlepšenie iné ako poškodenie (poškodenie max 2× na jednej karte).
 * - Ten istý útok sa môže medzi 3 kartičkami objaviť aj viackrát (max 2× pri viacerých útokoch,
 *   až 3× ak je k dispozícii len 1 vylepšiteľný útok), pričom jednotlivé karty sa vždy odlišujú
 *   kombináciou zlepšení.
 */
object UpgradeManager {

    const val MAX_WEAPON_UPGRADES: Int = WeaponUpgradeBundleBuilder.MAX_WEAPON_UPGRADES

    private data class UpgradableWeaponSource(
        val type: UpgradeType,
        val createOption: (GameState, Set<String>, Random) -> UpgradeOption,
    )

    fun generateOptions(gameState: GameState, random: Random = Random.Default): List<UpgradeOption> {
        val upgradableWeapons = mutableListOf<UpgradableWeaponSource>()
        val lockedUnlocks = mutableListOf<UpgradeOption>()

        // 1. Odomknuté zbrane, ktoré ešte nedosiahli limit 7 upgradov
        if (gameState.bow.isUnlocked && gameState.bow.totalUpgrades < MAX_WEAPON_UPGRADES) {
            upgradableWeapons.add(UpgradableWeaponSource(UpgradeType.BOW_UPGRADE, BowUpgrades::createBundledUpgrade))
        }
        if (gameState.throwingAxe.isUnlocked && gameState.throwingAxe.totalUpgrades < MAX_WEAPON_UPGRADES) {
            upgradableWeapons.add(UpgradableWeaponSource(UpgradeType.THROWING_AXE_UPGRADE, ThrowingAxeUpgrades::createBundledUpgrade))
        }
        if (gameState.sword.isUnlocked && gameState.sword.totalUpgrades < MAX_WEAPON_UPGRADES) {
            upgradableWeapons.add(UpgradableWeaponSource(UpgradeType.SWORD_UPGRADE, SwordUpgrades::createBundledUpgrade))
        }
        if (gameState.flameSpheres.isUnlocked && gameState.flameSpheres.totalUpgrades < MAX_WEAPON_UPGRADES) {
            upgradableWeapons.add(UpgradableWeaponSource(UpgradeType.FLAME_SPHERES_UPGRADE, FlameSpheresUpgrades::createBundledUpgrade))
        }
        if (gameState.mjolnir.isUnlocked && gameState.mjolnir.totalUpgrades < MAX_WEAPON_UPGRADES) {
            upgradableWeapons.add(UpgradableWeaponSource(UpgradeType.MJOLNIR_UPGRADE, MjolnirUpgrades::createBundledUpgrade))
        }
        if (gameState.fallingAxe.isUnlocked && gameState.fallingAxe.totalUpgrades < MAX_WEAPON_UPGRADES) {
            upgradableWeapons.add(UpgradableWeaponSource(UpgradeType.FALLING_AXE_UPGRADE, FallingAxeUpgrades::createBundledUpgrade))
        }
        if (gameState.fireball.isUnlocked && gameState.fireball.totalUpgrades < MAX_WEAPON_UPGRADES) {
            upgradableWeapons.add(UpgradableWeaponSource(UpgradeType.FIREBALL_UPGRADE, FireballUpgrades::createBundledUpgrade))
        }
        if (gameState.chainLightning.isUnlocked && gameState.chainLightning.totalUpgrades < MAX_WEAPON_UPGRADES) {
            upgradableWeapons.add(UpgradableWeaponSource(UpgradeType.CHAIN_LIGHTNING_UPGRADE, ChainLightningUpgrades::createBundledUpgrade))
        }
        if (gameState.thunderstrike.isUnlocked && gameState.thunderstrike.totalUpgrades < MAX_WEAPON_UPGRADES) {
            upgradableWeapons.add(UpgradableWeaponSource(UpgradeType.THUNDERSTRIKE_UPGRADE, ThunderstrikeUpgrades::createBundledUpgrade))
        }

        // 2. Ponuky odomknutia nových zbraní (len kým hráč nedosiahol limit 8 aktívnych slotov)
        val hasFreeActiveWeaponSlot = gameState.getOrderedUnlockedWeapons().size < GameState.MAX_ACTIVE_WEAPONS
        if (hasFreeActiveWeaponSlot) {
            if (!gameState.throwingAxe.isUnlocked) {
                lockedUnlocks.add(
                    UpgradeOption(
                        id = "unlock_throwing_axe",
                        titleKey = StringKey.UNLOCK_THROWING_AXE_TITLE,
                        descriptionKey = StringKey.UNLOCK_THROWING_AXE_DESC,
                        levelBadgeKey = StringKey.NEW_WEAPON_BADGE,
                        type = UpgradeType.THROWING_AXE_UPGRADE,
                        targetLevel = 1,
                        applyUpgrade = { state ->
                            state.throwingAxe.isUnlocked = true
                            state.throwingAxe.resetCooldown()
                        }
                    )
                )
            }

            if (!gameState.sword.isUnlocked) {
                lockedUnlocks.add(
                    UpgradeOption(
                        id = "unlock_sword",
                        titleKey = StringKey.UNLOCK_SWORD_TITLE,
                        descriptionKey = StringKey.UNLOCK_SWORD_DESC,
                        levelBadgeKey = StringKey.NEW_WEAPON_BADGE,
                        type = UpgradeType.SWORD_UPGRADE,
                        targetLevel = 1,
                        applyUpgrade = { state ->
                            state.sword.isUnlocked = true
                            state.sword.resetCooldown()
                        }
                    )
                )
            }

            if (!gameState.flameSpheres.isUnlocked) {
                lockedUnlocks.add(
                    UpgradeOption(
                        id = "unlock_flame_spheres",
                        titleKey = StringKey.UNLOCK_FLAME_SPHERES_TITLE,
                        descriptionKey = StringKey.UNLOCK_FLAME_SPHERES_DESC,
                        levelBadgeKey = StringKey.NEW_WEAPON_BADGE,
                        type = UpgradeType.FLAME_SPHERES_UPGRADE,
                        targetLevel = 1,
                        applyUpgrade = { state ->
                            state.flameSpheres.isUnlocked = true
                            state.flameSpheres.resetCooldown()
                        }
                    )
                )
            }

            if (!gameState.mjolnir.isUnlocked) {
                lockedUnlocks.add(
                    UpgradeOption(
                        id = "unlock_mjolnir",
                        titleKey = StringKey.UNLOCK_MJOLNIR_TITLE,
                        descriptionKey = StringKey.UNLOCK_MJOLNIR_DESC,
                        levelBadgeKey = StringKey.NEW_WEAPON_BADGE,
                        type = UpgradeType.MJOLNIR_UPGRADE,
                        targetLevel = 1,
                        applyUpgrade = { state ->
                            state.mjolnir.isUnlocked = true
                            state.mjolnir.resetCooldown()
                        }
                    )
                )
            }

            if (!gameState.fallingAxe.isUnlocked) {
                lockedUnlocks.add(
                    UpgradeOption(
                        id = "unlock_falling_axe",
                        titleKey = StringKey.UNLOCK_FALLING_AXE_TITLE,
                        descriptionKey = StringKey.UNLOCK_FALLING_AXE_DESC,
                        levelBadgeKey = StringKey.NEW_WEAPON_BADGE,
                        type = UpgradeType.FALLING_AXE_UPGRADE,
                        targetLevel = 1,
                        applyUpgrade = { state ->
                            state.fallingAxe.isUnlocked = true
                            state.fallingAxe.resetCooldown()
                        }
                    )
                )
            }

            if (!gameState.fireball.isUnlocked) {
                lockedUnlocks.add(
                    UpgradeOption(
                        id = "unlock_fireball",
                        titleKey = StringKey.UNLOCK_FIREBALL_TITLE,
                        descriptionKey = StringKey.UNLOCK_FIREBALL_DESC,
                        levelBadgeKey = StringKey.NEW_WEAPON_BADGE,
                        type = UpgradeType.FIREBALL_UPGRADE,
                        targetLevel = 1,
                        applyUpgrade = { state ->
                            state.fireball.isUnlocked = true
                            state.fireball.resetCooldown()
                        }
                    )
                )
            }

            if (!gameState.chainLightning.isUnlocked) {
                lockedUnlocks.add(
                    UpgradeOption(
                        id = "unlock_chain_lightning",
                        titleKey = StringKey.UNLOCK_CHAIN_LIGHTNING_TITLE,
                        descriptionKey = StringKey.UNLOCK_CHAIN_LIGHTNING_DESC,
                        levelBadgeKey = StringKey.NEW_WEAPON_BADGE,
                        type = UpgradeType.CHAIN_LIGHTNING_UPGRADE,
                        targetLevel = 1,
                        applyUpgrade = { state ->
                            state.chainLightning.isUnlocked = true
                            state.chainLightning.resetCooldown()
                        }
                    )
                )
            }

            if (!gameState.thunderstrike.isUnlocked) {
                lockedUnlocks.add(
                    UpgradeOption(
                        id = "unlock_thunderstrike",
                        titleKey = StringKey.UNLOCK_THUNDERSTRIKE_TITLE,
                        descriptionKey = StringKey.UNLOCK_THUNDERSTRIKE_DESC,
                        levelBadgeKey = StringKey.NEW_WEAPON_BADGE,
                        type = UpgradeType.THUNDERSTRIKE_UPGRADE,
                        targetLevel = 1,
                        applyUpgrade = { state ->
                            state.thunderstrike.isUnlocked = true
                            state.thunderstrike.resetCooldown()
                        }
                    )
                )
            }
        }

        lockedUnlocks.shuffle(random)

        val selected = mutableListOf<UpgradeOption>()
        val usedSignatures = mutableSetOf<String>()
        val weaponCardCounts = mutableMapOf<UpgradeType, Int>()

        // 3. Uprednostníme až 2 sloty pre odomknutie nových zbraní (ak existujú zamknuté zbrane)
        val newWeaponCountNeeded = minOf(2, lockedUnlocks.size)
        for (i in 0 until newWeaponCountNeeded) {
            selected.add(lockedUnlocks.removeAt(0))
        }

        // 4. Zvyšné sloty doplníme 3-zlepšenými kartami pre odomknuté zbrane
        //    (pri viacerých útokoch sa ten istý útok môže objaviť až 2× s odlišnými zlepšeniami;
        //     ak je len 1 vylepšiteľný útok, až 3× s odlišnými kombináciami)
        val maxCardsPerWeapon = if (upgradableWeapons.size >= 2) 2 else 3
        while (selected.size < 3 && upgradableWeapons.isNotEmpty()) {
            val eligibleSources = upgradableWeapons.filter { (weaponCardCounts[it.type] ?: 0) < maxCardsPerWeapon }
            if (eligibleSources.isEmpty()) break

            val source = eligibleSources[random.nextInt(eligibleSources.size)]
            val option = source.createOption(gameState, usedSignatures, random)
            usedSignatures.add(option.bundleSignature)
            weaponCardCounts[source.type] = (weaponCardCounts[source.type] ?: 0) + 1
            selected.add(option)
        }

        // 5. Ak ešte ostali voľné sloty (napr. všetky odomknuté zbrane už majú max 7 upgradov),
        //    doplníme zvyšné odomknutia alebo záložné liečenie (+30 HP)
        val healOption = createHealOption()
        while (selected.size < 3) {
            if (lockedUnlocks.isNotEmpty()) {
                selected.add(lockedUnlocks.removeAt(0))
            } else {
                selected.add(healOption)
            }
        }

        // 6. Finálne premiešanie poradia 3 kariet
        selected.shuffle(random)
        return selected
    }

    private fun createHealOption(): UpgradeOption {
        return UpgradeOption(
            id = "heal_30",
            titleKey = StringKey.HEAL_TITLE,
            descriptionKey = StringKey.HEAL_DESC,
            levelBadgeKey = StringKey.HEAL_BADGE,
            type = UpgradeType.HEAL_FALLBACK,
            targetLevel = 0,
            applyUpgrade = { state ->
                state.player.heal(30f)
            }
        )
    }
}
