package com.example.tosurvivevalhalla.equipment.active.throwingaxe

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType

/**
 * Definícia všetkých možných vylepšení vlastností pre zbraň Vrhacia Sekera (Throwing Axe).
 */
object ThrowingAxeUpgrades {

    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        val throwingAxe = gameState.throwingAxe
        val pool = mutableListOf<UpgradeOption>()
        val nextLevelNumber = throwingAxe.totalUpgrades + 1

        // 1. Zvýšenie poškodenia sekery (+1 HP)
        pool.add(
            UpgradeOption(
                id = "throwing_axe_attr_damage",
                titleKey = StringKey.THROWING_AXE_DAMAGE_TITLE,
                descriptionKey = StringKey.THROWING_AXE_DAMAGE_DESC,
                levelBadgeKey = StringKey.THROWING_AXE_BADGE,
                type = UpgradeType.THROWING_AXE_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(throwingAxe.damage),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.throwingAxe.damage += 1
                    state.throwingAxe.totalUpgrades += 1
                    state.throwingAxe.resetCooldown()
                }
            )
        )

        // 2. Rýchlejší vrh (kratší cooldown)
        pool.add(
            UpgradeOption(
                id = "throwing_axe_attr_speed",
                titleKey = StringKey.THROWING_AXE_SPEED_TITLE,
                descriptionKey = StringKey.THROWING_AXE_SPEED_DESC,
                levelBadgeKey = StringKey.THROWING_AXE_BADGE,
                type = UpgradeType.THROWING_AXE_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(throwingAxe.shotsPerSecond),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.throwingAxe.shotsPerSecond *= 1.25f
                    state.throwingAxe.totalUpgrades += 1
                    state.throwingAxe.resetCooldown()
                }
            )
        )

        // 3. Viac sekier naraz (max 5 sekier)
        if (throwingAxe.axeCount < 5) {
            pool.add(
                UpgradeOption(
                    id = "throwing_axe_attr_count",
                    titleKey = StringKey.THROWING_AXE_COUNT_TITLE,
                    descriptionKey = StringKey.THROWING_AXE_COUNT_DESC,
                    levelBadgeKey = StringKey.THROWING_AXE_BADGE,
                    type = UpgradeType.THROWING_AXE_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(throwingAxe.axeCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.throwingAxe.axeCount += 1
                        state.throwingAxe.totalUpgrades += 1
                        state.throwingAxe.resetCooldown()
                    }
                )
            )
        }

        // 4. Dlhší dolet sekery pred návratom (max 1200 px)
        if (throwingAxe.maxFlyDistance < 1200f) {
            pool.add(
                UpgradeOption(
                    id = "throwing_axe_attr_distance",
                    titleKey = StringKey.THROWING_AXE_DISTANCE_TITLE,
                    descriptionKey = StringKey.THROWING_AXE_DISTANCE_DESC,
                    levelBadgeKey = StringKey.THROWING_AXE_BADGE,
                    type = UpgradeType.THROWING_AXE_UPGRADE,
                    targetLevel = nextLevelNumber,
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.throwingAxe.maxFlyDistance *= 1.25f
                        state.throwingAxe.totalUpgrades += 1
                        state.throwingAxe.resetCooldown()
                    }
                )
            )
        }

        // 5. Kritický zásah (max 60%)
        if (throwingAxe.critChance < 0.60f) {
            pool.add(
                UpgradeOption(
                    id = "throwing_axe_attr_crit",
                    titleKey = StringKey.THROWING_AXE_CRIT_TITLE,
                    descriptionKey = StringKey.THROWING_AXE_CRIT_DESC,
                    levelBadgeKey = StringKey.THROWING_AXE_BADGE,
                    type = UpgradeType.THROWING_AXE_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf((throwingAxe.critChance * 100).toInt()),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.throwingAxe.critChance = (state.throwingAxe.critChance + 0.15f).coerceAtMost(0.60f)
                        state.throwingAxe.totalUpgrades += 1
                        state.throwingAxe.resetCooldown()
                    }
                )
            )
        }

        // 6. Séria vrhov (Burst Count, max 4 dávky za sebou)
        if (throwingAxe.burstCount < 4) {
            pool.add(
                UpgradeOption(
                    id = "throwing_axe_attr_burst",
                    titleKey = StringKey.THROWING_AXE_BURST_TITLE,
                    descriptionKey = StringKey.THROWING_AXE_BURST_DESC,
                    levelBadgeKey = StringKey.THROWING_AXE_BADGE,
                    type = UpgradeType.THROWING_AXE_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(throwingAxe.burstCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.throwingAxe.burstCount += 1
                        state.throwingAxe.totalUpgrades += 1
                        state.throwingAxe.resetCooldown()
                    }
                )
            )
        }

        return pool
    }
}
