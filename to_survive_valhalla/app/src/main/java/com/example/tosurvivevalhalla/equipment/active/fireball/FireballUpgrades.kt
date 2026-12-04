package com.example.tosurvivevalhalla.equipment.active.fireball

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType

/**
 * Definícia všetkých možných vylepšení vlastností pre zbraň Ohnivá Guľa (Fireball).
 */
object FireballUpgrades {

    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        val fireball = gameState.fireball
        val pool = mutableListOf<UpgradeOption>()
        val nextLevelNumber = fireball.totalUpgrades + 1

        // 1. Zvýšenie poškodenia ohnivej gule (+1 HP)
        pool.add(
            UpgradeOption(
                id = "fireball_attr_damage",
                titleKey = StringKey.FIREBALL_DAMAGE_TITLE,
                descriptionKey = StringKey.FIREBALL_DAMAGE_DESC,
                levelBadgeKey = StringKey.FIREBALL_BADGE,
                type = UpgradeType.FIREBALL_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(fireball.damage),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.fireball.damage += 1
                    state.fireball.totalUpgrades += 1
                    state.fireball.resetCooldown()
                }
            )
        )

        // 2. Kadencia výstrelov (kratší cooldown)
        pool.add(
            UpgradeOption(
                id = "fireball_attr_speed",
                titleKey = StringKey.FIREBALL_SPEED_TITLE,
                descriptionKey = StringKey.FIREBALL_SPEED_DESC,
                levelBadgeKey = StringKey.FIREBALL_BADGE,
                type = UpgradeType.FIREBALL_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(fireball.shotsPerSecond),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.fireball.shotsPerSecond *= 1.25f
                    state.fireball.totalUpgrades += 1
                    state.fireball.resetCooldown()
                }
            )
        )

        // 3. Viac ohnivých gulí naraz (max 5 gulí vo vejári)
        if (fireball.fireballCount < 5) {
            pool.add(
                UpgradeOption(
                    id = "fireball_attr_count",
                    titleKey = StringKey.FIREBALL_COUNT_TITLE,
                    descriptionKey = StringKey.FIREBALL_COUNT_DESC,
                    levelBadgeKey = StringKey.FIREBALL_BADGE,
                    type = UpgradeType.FIREBALL_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(fireball.fireballCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.fireball.fireballCount += 1
                        state.fireball.totalUpgrades += 1
                        state.fireball.resetCooldown()
                    }
                )
            )
        }

        // 4. Zapálenie nepriateľov (Burn DoT – 50% poškodenia počas 4 sekúnd)
        if (!fireball.isBurnEnabled) {
            pool.add(
                UpgradeOption(
                    id = "fireball_attr_burn",
                    titleKey = StringKey.FIREBALL_BURN_TITLE,
                    descriptionKey = StringKey.FIREBALL_BURN_DESC,
                    levelBadgeKey = StringKey.FIREBALL_BADGE,
                    type = UpgradeType.FIREBALL_UPGRADE,
                    targetLevel = nextLevelNumber,
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.fireball.isBurnEnabled = true
                        state.fireball.totalUpgrades += 1
                        state.fireball.resetCooldown()
                    }
                )
            )
        }

        // 5. Rýchlejší let ohnivej gule (+25%)
        if (fireball.fireballSpeed < 1800f) {
            pool.add(
                UpgradeOption(
                    id = "fireball_attr_flyspeed",
                    titleKey = StringKey.FIREBALL_FLYSPEED_TITLE,
                    descriptionKey = StringKey.FIREBALL_FLYSPEED_DESC,
                    levelBadgeKey = StringKey.FIREBALL_BADGE,
                    type = UpgradeType.FIREBALL_UPGRADE,
                    targetLevel = nextLevelNumber,
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.fireball.fireballSpeed *= 1.25f
                        state.fireball.totalUpgrades += 1
                        state.fireball.resetCooldown()
                    }
                )
            )
        }

        // 6. Kritický zásah (max 60%)
        if (fireball.critChance < 0.60f) {
            pool.add(
                UpgradeOption(
                    id = "fireball_attr_crit",
                    titleKey = StringKey.FIREBALL_CRIT_TITLE,
                    descriptionKey = StringKey.FIREBALL_CRIT_DESC,
                    levelBadgeKey = StringKey.FIREBALL_BADGE,
                    type = UpgradeType.FIREBALL_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf((fireball.critChance * 100).toInt()),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.fireball.critChance = (state.fireball.critChance + 0.15f).coerceAtMost(0.60f)
                        state.fireball.totalUpgrades += 1
                        state.fireball.resetCooldown()
                    }
                )
            )
        }

        // 7. Séria výstrelov (Burst Count, max 4 dávky za sebou)
        if (fireball.burstCount < 4) {
            pool.add(
                UpgradeOption(
                    id = "fireball_attr_burst",
                    titleKey = StringKey.FIREBALL_BURST_TITLE,
                    descriptionKey = StringKey.FIREBALL_BURST_DESC,
                    levelBadgeKey = StringKey.FIREBALL_BADGE,
                    type = UpgradeType.FIREBALL_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(fireball.burstCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.fireball.burstCount += 1
                        state.fireball.totalUpgrades += 1
                        state.fireball.resetCooldown()
                    }
                )
            )
        }

        return pool
    }
}
