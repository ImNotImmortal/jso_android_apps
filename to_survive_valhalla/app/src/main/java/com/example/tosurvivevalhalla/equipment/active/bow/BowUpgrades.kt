package com.example.tosurvivevalhalla.equipment.active.bow

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType

/**
 * Definícia všetkých možných vylepšení vlastností pre zbraň Luk (Bow).
 */
object BowUpgrades {

    /**
     * Vytvorí zoznam dostupných vylepšení vlastností luku podľa aktuálneho stavu zbrane.
     */
    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        val bow = gameState.bow
        val pool = mutableListOf<UpgradeOption>()
        val nextLevelNumber = bow.totalUpgrades + 1

        // 1. Zvýšenie poškodenia šípu (+1 HP)
        pool.add(
            UpgradeOption(
                id = "bow_attr_damage",
                titleKey = StringKey.BOW_DAMAGE_TITLE,
                descriptionKey = StringKey.BOW_DAMAGE_DESC,
                levelBadgeKey = StringKey.BOW_BADGE,
                type = UpgradeType.BOW_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(bow.damage),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.bow.damage += 1
                    state.bow.totalUpgrades += 1
                    state.bow.resetCooldown()
                }
            )
        )

        // 2. Kadencia streľby
        pool.add(
            UpgradeOption(
                id = "bow_attr_speed",
                titleKey = StringKey.BOW_SPEED_TITLE,
                descriptionKey = StringKey.BOW_SPEED_DESC,
                levelBadgeKey = StringKey.BOW_BADGE,
                type = UpgradeType.BOW_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(bow.shotsPerSecond),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.bow.shotsPerSecond *= 1.20f
                    state.bow.totalUpgrades += 1
                    state.bow.resetCooldown()
                }
            )
        )

        // 3. Počet šípov naraz (max 5 šípov)
        if (bow.arrowCount < 5) {
            pool.add(
                UpgradeOption(
                    id = "bow_attr_count",
                    titleKey = StringKey.BOW_COUNT_TITLE,
                    descriptionKey = StringKey.BOW_COUNT_DESC,
                    levelBadgeKey = StringKey.BOW_BADGE,
                    type = UpgradeType.BOW_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(bow.arrowCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.bow.arrowCount += 1
                        state.bow.totalUpgrades += 1
                        state.bow.resetCooldown()
                    }
                )
            )
        }

        // 4. Prieraznosť šípov (max 3)
        if (bow.pierceCount < 3) {
            pool.add(
                UpgradeOption(
                    id = "bow_attr_pierce",
                    titleKey = StringKey.BOW_PIERCE_TITLE,
                    descriptionKey = StringKey.BOW_PIERCE_DESC,
                    levelBadgeKey = StringKey.BOW_BADGE,
                    type = UpgradeType.BOW_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(bow.pierceCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.bow.pierceCount += 1
                        state.bow.totalUpgrades += 1
                        state.bow.resetCooldown()
                    }
                )
            )
        }

        // 5. Rýchlosť letu šípu (max 1800 px/s)
        if (bow.arrowSpeed < 1800f) {
            pool.add(
                UpgradeOption(
                    id = "bow_attr_arrow_speed",
                    titleKey = StringKey.BOW_ARROW_SPEED_TITLE,
                    descriptionKey = StringKey.BOW_ARROW_SPEED_DESC,
                    levelBadgeKey = StringKey.BOW_BADGE,
                    type = UpgradeType.BOW_UPGRADE,
                    targetLevel = nextLevelNumber,
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.bow.arrowSpeed *= 1.25f
                        state.bow.totalUpgrades += 1
                        state.bow.resetCooldown()
                    }
                )
            )
        }

        // 6. Kritický zásah (max 60%)
        if (bow.critChance < 0.60f) {
            pool.add(
                UpgradeOption(
                    id = "bow_attr_crit",
                    titleKey = StringKey.BOW_CRIT_TITLE,
                    descriptionKey = StringKey.BOW_CRIT_DESC,
                    levelBadgeKey = StringKey.BOW_BADGE,
                    type = UpgradeType.BOW_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf((bow.critChance * 100).toInt()),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.bow.critChance = (state.bow.critChance + 0.15f).coerceAtMost(0.60f)
                        state.bow.totalUpgrades += 1
                        state.bow.resetCooldown()
                    }
                )
            )
        }

        // 7. Séria výstrelov (Burst Count, max 4 dávky za sebou)
        if (bow.burstCount < 4) {
            pool.add(
                UpgradeOption(
                    id = "bow_attr_burst",
                    titleKey = StringKey.BOW_BURST_TITLE,
                    descriptionKey = StringKey.BOW_BURST_DESC,
                    levelBadgeKey = StringKey.BOW_BADGE,
                    type = UpgradeType.BOW_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(bow.burstCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.bow.burstCount += 1
                        state.bow.totalUpgrades += 1
                        state.bow.resetCooldown()
                    }
                )
            )
        }

        // 8. Odraz od nepriateľov (Ricochet Count, max 4 odrazy)
        if (bow.ricochetCount < 4) {
            pool.add(
                UpgradeOption(
                    id = "bow_attr_ricochet",
                    titleKey = StringKey.BOW_RICOCHET_TITLE,
                    descriptionKey = StringKey.BOW_RICOCHET_DESC,
                    levelBadgeKey = StringKey.BOW_BADGE,
                    type = UpgradeType.BOW_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(bow.ricochetCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.bow.ricochetCount += 1
                        state.bow.totalUpgrades += 1
                        state.bow.resetCooldown()
                    }
                )
            )
        }

        return pool
    }
}
