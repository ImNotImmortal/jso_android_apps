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

/**
 * Správca vylepšení. Generuje dostupné možnosti vylepšenia pre hráčov pri postupe na novú úroveň (Level Up).
 * Na začiatku má hráč len Luk. Pri Level Up sa mu ponúkajú vylepšenia odomknutých zbraní ALEBO odomknutie NVEJ zbrane.
 */
object UpgradeManager {

    fun generateOptions(gameState: GameState): List<UpgradeOption> {
        val unlockedUpgrades = mutableListOf<UpgradeOption>()
        val lockedUnlocks = mutableListOf<UpgradeOption>()

        // 1. Nazbierame vylepšenia pre už ODOMKNUTÉ zbrane (ak nemajú 15 vylepšení)
        if (gameState.bow.isUnlocked && gameState.bow.totalUpgrades < 15) {
            unlockedUpgrades.addAll(BowUpgrades.getAvailableUpgrades(gameState))
        }
        if (gameState.throwingAxe.isUnlocked && gameState.throwingAxe.totalUpgrades < 15) {
            unlockedUpgrades.addAll(ThrowingAxeUpgrades.getAvailableUpgrades(gameState))
        }
        if (gameState.sword.isUnlocked && gameState.sword.totalUpgrades < 15) {
            unlockedUpgrades.addAll(SwordUpgrades.getAvailableUpgrades(gameState))
        }
        if (gameState.flameSpheres.isUnlocked && gameState.flameSpheres.totalUpgrades < 15) {
            unlockedUpgrades.addAll(FlameSpheresUpgrades.getAvailableUpgrades(gameState))
        }
        if (gameState.mjolnir.isUnlocked && gameState.mjolnir.totalUpgrades < 15) {
            unlockedUpgrades.addAll(MjolnirUpgrades.getAvailableUpgrades(gameState))
        }
        if (gameState.fallingAxe.isUnlocked && gameState.fallingAxe.totalUpgrades < 15) {
            unlockedUpgrades.addAll(FallingAxeUpgrades.getAvailableUpgrades(gameState))
        }
        if (gameState.fireball.isUnlocked && gameState.fireball.totalUpgrades < 15) {
            unlockedUpgrades.addAll(FireballUpgrades.getAvailableUpgrades(gameState))
        }
        if (gameState.chainLightning.isUnlocked && gameState.chainLightning.totalUpgrades < 15) {
            unlockedUpgrades.addAll(ChainLightningUpgrades.getAvailableUpgrades(gameState))
        }
        if (gameState.thunderstrike.isUnlocked && gameState.thunderstrike.totalUpgrades < 15) {
            unlockedUpgrades.addAll(ThunderstrikeUpgrades.getAvailableUpgrades(gameState))
        }

        // 2. Nazbierame ponuky ODOMKNUTIA pre zatiaľ NEODOMKNUTÉ zbrane,
        // len pokiaľ hráč ešte nedosiahol limit 8 aktívnych slotov (hráč si musí vybrať build)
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

        unlockedUpgrades.shuffle()
        lockedUnlocks.shuffle()

        val selected = mutableListOf<UpgradeOption>()

        // 3. Uprednostníme 2 sloty pre ponuku odomknutia nových zbraní (ak existujú neodomknuté zbrane)
        val newWeaponCountNeeded = minOf(2, lockedUnlocks.size)
        for (i in 0 until newWeaponCountNeeded) {
            selected.add(lockedUnlocks.removeAt(0))
        }

        // 4. Vždy 1 slot ponúka vylepšenie už existujúcej odomknutej zbrane (ak existuje)
        if (unlockedUpgrades.isNotEmpty()) {
            selected.add(unlockedUpgrades.removeAt(0))
        }

        // 5. Doplnenie do 3 slotov, ak zostali voľné mesta (napr. menej ako 2 neodomknuté zbrane)
        val remainingPool = (unlockedUpgrades + lockedUnlocks).toMutableList().apply { shuffle() }
        val healOption = createHealOption()

        while (selected.size < 3) {
            if (remainingPool.isNotEmpty()) {
                selected.add(remainingPool.removeAt(0))
            } else {
                selected.add(healOption)
            }
        }

        // 6. Finálne premiešanie, aby nová zbraň nebola vždy na rovnakej pozícii kartičky
        selected.shuffle()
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
