package com.example.tosurvivevalhalla.equipment.active.mjolnir

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType

/**
 * Definícia všetkých možných vylepšení vlastností pre zbraň Kladivo Mjolnir (Mjolnir).
 */
object MjolnirUpgrades {

    /**
     * Vytvorí zoznam dostupných vylepšení vlastností Mjolniru podľa aktuálneho stavu zbrane.
     */
    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        val mjolnir = gameState.mjolnir
        val pool = mutableListOf<UpgradeOption>()
        val nextLevelNumber = mjolnir.totalUpgrades + 1

        // 1. Zvýšenie poškodenia Mjolniru (+1 HP)
        pool.add(
            UpgradeOption(
                id = "mjolnir_attr_damage",
                titleKey = StringKey.MJOLNIR_DAMAGE_TITLE,
                descriptionKey = StringKey.MJOLNIR_DAMAGE_DESC,
                levelBadgeKey = StringKey.MJOLNIR_BADGE,
                type = UpgradeType.MJOLNIR_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(mjolnir.damage),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.mjolnir.damage += 1
                    state.mjolnir.totalUpgrades += 1
                    state.mjolnir.resetCooldown()
                }
            )
        )

        // 2. Rýchlejší vrh (kratší cooldown)
        pool.add(
            UpgradeOption(
                id = "mjolnir_attr_speed",
                titleKey = StringKey.MJOLNIR_SPEED_TITLE,
                descriptionKey = StringKey.MJOLNIR_SPEED_DESC,
                levelBadgeKey = StringKey.MJOLNIR_BADGE,
                type = UpgradeType.MJOLNIR_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(mjolnir.fireCooldown),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.mjolnir.shotsPerSecond *= 1.25f
                    state.mjolnir.totalUpgrades += 1
                    state.mjolnir.resetCooldown()
                }
            )
        )

        // 3. Dlhší dolet kladiva (+25%, max 1400 px)
        if (mjolnir.maxFlyDistance < 1400f) {
            pool.add(
                UpgradeOption(
                    id = "mjolnir_attr_distance",
                    titleKey = StringKey.MJOLNIR_DISTANCE_TITLE,
                    descriptionKey = StringKey.MJOLNIR_DISTANCE_DESC,
                    levelBadgeKey = StringKey.MJOLNIR_BADGE,
                    type = UpgradeType.MJOLNIR_UPGRADE,
                    targetLevel = nextLevelNumber,
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.mjolnir.maxFlyDistance *= 1.25f
                        state.mjolnir.totalUpgrades += 1
                        state.mjolnir.resetCooldown()
                    }
                )
            )
        }

        // 4. Viac kladív naraz (max 5 kladív)
        if (mjolnir.hammerCount < 5) {
            pool.add(
                UpgradeOption(
                    id = "mjolnir_attr_count",
                    titleKey = StringKey.MJOLNIR_COUNT_TITLE,
                    descriptionKey = StringKey.MJOLNIR_COUNT_DESC,
                    levelBadgeKey = StringKey.MJOLNIR_BADGE,
                    type = UpgradeType.MJOLNIR_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(mjolnir.hammerCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.mjolnir.hammerCount += 1
                        state.mjolnir.totalUpgrades += 1
                        state.mjolnir.resetCooldown()
                    }
                )
            )
        }

        // 5. Rýchlejší let kladiva (+25%)
        if (mjolnir.flySpeed < 1500f) {
            pool.add(
                UpgradeOption(
                    id = "mjolnir_attr_flyspeed",
                    titleKey = StringKey.MJOLNIR_FLYSPEED_TITLE,
                    descriptionKey = StringKey.MJOLNIR_FLYSPEED_DESC,
                    levelBadgeKey = StringKey.MJOLNIR_BADGE,
                    type = UpgradeType.MJOLNIR_UPGRADE,
                    targetLevel = nextLevelNumber,
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.mjolnir.flySpeed *= 1.25f
                        state.mjolnir.totalUpgrades += 1
                        state.mjolnir.resetCooldown()
                    }
                )
            )
        }

        // 6. Kritický zásah (max 60%)
        if (mjolnir.critChance < 0.60f) {
            pool.add(
                UpgradeOption(
                    id = "mjolnir_attr_crit",
                    titleKey = StringKey.MJOLNIR_CRIT_TITLE,
                    descriptionKey = StringKey.MJOLNIR_CRIT_DESC,
                    levelBadgeKey = StringKey.MJOLNIR_BADGE,
                    type = UpgradeType.MJOLNIR_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf((mjolnir.critChance * 100).toInt()),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.mjolnir.critChance = (state.mjolnir.critChance + 0.15f).coerceAtMost(0.60f)
                        state.mjolnir.totalUpgrades += 1
                        state.mjolnir.resetCooldown()
                    }
                )
            )
        }

        // 7. Séria vrhov (Burst Count, max 4 dávky za sebou)
        if (mjolnir.burstCount < 4) {
            pool.add(
                UpgradeOption(
                    id = "mjolnir_attr_burst",
                    titleKey = StringKey.MJOLNIR_BURST_TITLE,
                    descriptionKey = StringKey.MJOLNIR_BURST_DESC,
                    levelBadgeKey = StringKey.MJOLNIR_BADGE,
                    type = UpgradeType.MJOLNIR_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(mjolnir.burstCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.mjolnir.burstCount += 1
                        state.mjolnir.totalUpgrades += 1
                        state.mjolnir.resetCooldown()
                    }
                )
            )
        }

        return pool
    }
}
