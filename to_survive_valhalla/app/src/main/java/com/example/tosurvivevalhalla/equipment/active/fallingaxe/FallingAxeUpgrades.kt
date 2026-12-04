package com.example.tosurvivevalhalla.equipment.active.fallingaxe

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType

/**
 * Definícia všetkých možných vylepšení vlastností pre zbraň Padajúca Sekera (Falling Axe).
 */
object FallingAxeUpgrades {

    /**
     * Vytvorí zoznam dostupných vylepšení vlastností padajúcej sekery podľa aktuálneho stavu zbrane.
     */
    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        val fallingAxe = gameState.fallingAxe
        val pool = mutableListOf<UpgradeOption>()
        val nextLevelNumber = fallingAxe.totalUpgrades + 1

        // 1. Zvýšenie poškodenia sekery (+1 HP)
        pool.add(
            UpgradeOption(
                id = "falling_axe_attr_damage",
                titleKey = StringKey.FALLING_AXE_DAMAGE_TITLE,
                descriptionKey = StringKey.FALLING_AXE_DAMAGE_DESC,
                levelBadgeKey = StringKey.FALLING_AXE_BADGE,
                type = UpgradeType.FALLING_AXE_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(fallingAxe.damage),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.fallingAxe.damage += 1
                    state.fallingAxe.totalUpgrades += 1
                    state.fallingAxe.resetCooldown()
                }
            )
        )

        // 2. Rýchlejší vrh (kratší cooldown)
        pool.add(
            UpgradeOption(
                id = "falling_axe_attr_speed",
                titleKey = StringKey.FALLING_AXE_SPEED_TITLE,
                descriptionKey = StringKey.FALLING_AXE_SPEED_DESC,
                levelBadgeKey = StringKey.FALLING_AXE_BADGE,
                type = UpgradeType.FALLING_AXE_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(fallingAxe.fireCooldown),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.fallingAxe.shotsPerSecond *= 1.25f
                    state.fallingAxe.totalUpgrades += 1
                    state.fallingAxe.resetCooldown()
                }
            )
        )

        // 3. Viac sekier naraz (max 5 sekier)
        if (fallingAxe.axeCount < 5) {
            pool.add(
                UpgradeOption(
                    id = "falling_axe_attr_count",
                    titleKey = StringKey.FALLING_AXE_COUNT_TITLE,
                    descriptionKey = StringKey.FALLING_AXE_COUNT_DESC,
                    levelBadgeKey = StringKey.FALLING_AXE_BADGE,
                    type = UpgradeType.FALLING_AXE_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(fallingAxe.axeCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.fallingAxe.axeCount += 1
                        state.fallingAxe.totalUpgrades += 1
                        state.fallingAxe.resetCooldown()
                    }
                )
            )
        }

        // 4. Penetrácia/prieraznosť sekery (max 3 dodatočné penetrácie)
        if (fallingAxe.pierceCount < 3) {
            pool.add(
                UpgradeOption(
                    id = "falling_axe_attr_pierce",
                    titleKey = StringKey.FALLING_AXE_PIERCE_TITLE,
                    descriptionKey = StringKey.FALLING_AXE_PIERCE_DESC,
                    levelBadgeKey = StringKey.FALLING_AXE_BADGE,
                    type = UpgradeType.FALLING_AXE_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(fallingAxe.pierceCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.fallingAxe.pierceCount += 1
                        state.fallingAxe.totalUpgrades += 1
                        state.fallingAxe.resetCooldown()
                    }
                )
            )
        }

        // 5. Kritický zásah (max 60%)
        if (fallingAxe.critChance < 0.60f) {
            pool.add(
                UpgradeOption(
                    id = "falling_axe_attr_crit",
                    titleKey = StringKey.FALLING_AXE_CRIT_TITLE,
                    descriptionKey = StringKey.FALLING_AXE_CRIT_DESC,
                    levelBadgeKey = StringKey.FALLING_AXE_BADGE,
                    type = UpgradeType.FALLING_AXE_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf((fallingAxe.critChance * 100).toInt()),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.fallingAxe.critChance = (state.fallingAxe.critChance + 0.15f).coerceAtMost(0.60f)
                        state.fallingAxe.totalUpgrades += 1
                        state.fallingAxe.resetCooldown()
                    }
                )
            )
        }

        // 6. Séria vrhov (Burst Count, max 4 dávky za sebou)
        if (fallingAxe.burstCount < 4) {
            pool.add(
                UpgradeOption(
                    id = "falling_axe_attr_burst",
                    titleKey = StringKey.FALLING_AXE_BURST_TITLE,
                    descriptionKey = StringKey.FALLING_AXE_BURST_DESC,
                    levelBadgeKey = StringKey.FALLING_AXE_BADGE,
                    type = UpgradeType.FALLING_AXE_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(fallingAxe.burstCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.fallingAxe.burstCount += 1
                        state.fallingAxe.totalUpgrades += 1
                        state.fallingAxe.resetCooldown()
                    }
                )
            )
        }

        return pool
    }
}
