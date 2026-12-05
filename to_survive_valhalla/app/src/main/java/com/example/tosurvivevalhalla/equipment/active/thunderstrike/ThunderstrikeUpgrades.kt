package com.example.tosurvivevalhalla.equipment.active.thunderstrike

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType

/**
 * Definícia všetkých možných vylepšení vlastností pre útok Thunderstrike (Blesk z oblohy).
 */
object ThunderstrikeUpgrades {

    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        val thunderstrike = gameState.thunderstrike
        val pool = mutableListOf<UpgradeOption>()
        val nextLevelNumber = thunderstrike.totalUpgrades + 1

        // 1. Zvýšenie poškodenia blesku (+2 HP)
        pool.add(
            UpgradeOption(
                id = "thunderstrike_attr_damage",
                titleKey = StringKey.THUNDERSTRIKE_DAMAGE_TITLE,
                descriptionKey = StringKey.THUNDERSTRIKE_DAMAGE_DESC,
                levelBadgeKey = StringKey.THUNDERSTRIKE_BADGE,
                type = UpgradeType.THUNDERSTRIKE_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(thunderstrike.damage),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.thunderstrike.damage += 2
                    state.thunderstrike.totalUpgrades += 1
                    state.thunderstrike.resetCooldown()
                }
            )
        )

        // 2. Rýchlejší cooldown (kratšia pauza medzi údermi z oblohy)
        pool.add(
            UpgradeOption(
                id = "thunderstrike_attr_speed",
                titleKey = StringKey.THUNDERSTRIKE_SPEED_TITLE,
                descriptionKey = StringKey.THUNDERSTRIKE_SPEED_DESC,
                levelBadgeKey = StringKey.THUNDERSTRIKE_BADGE,
                type = UpgradeType.THUNDERSTRIKE_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(thunderstrike.fireCooldown),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.thunderstrike.shotsPerSecond *= 1.25f
                    state.thunderstrike.totalUpgrades += 1
                    state.thunderstrike.resetCooldown()
                }
            )
        )

        // 3. Viac bleskov naraz z oblohy (max 5 bleskov)
        if (thunderstrike.strikeCount < 5) {
            pool.add(
                UpgradeOption(
                    id = "thunderstrike_attr_count",
                    titleKey = StringKey.THUNDERSTRIKE_COUNT_TITLE,
                    descriptionKey = StringKey.THUNDERSTRIKE_COUNT_DESC,
                    levelBadgeKey = StringKey.THUNDERSTRIKE_BADGE,
                    type = UpgradeType.THUNDERSTRIKE_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(thunderstrike.strikeCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.thunderstrike.strikeCount += 1
                        state.thunderstrike.totalUpgrades += 1
                        state.thunderstrike.resetCooldown()
                    }
                )
            )
        }

        // 4. Širšia rázová vlna pri dopade (+25%, max 140 px)
        if (thunderstrike.impactRadius < 140f) {
            pool.add(
                UpgradeOption(
                    id = "thunderstrike_attr_radius",
                    titleKey = StringKey.THUNDERSTRIKE_RADIUS_TITLE,
                    descriptionKey = StringKey.THUNDERSTRIKE_RADIUS_DESC,
                    levelBadgeKey = StringKey.THUNDERSTRIKE_BADGE,
                    type = UpgradeType.THUNDERSTRIKE_UPGRADE,
                    targetLevel = nextLevelNumber,
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.thunderstrike.impactRadius = (state.thunderstrike.impactRadius * 1.25f).coerceAtMost(140f)
                        state.thunderstrike.totalUpgrades += 1
                        state.thunderstrike.resetCooldown()
                    }
                )
            )
        }

        // 5. Kritický zásah (max 60%)
        if (thunderstrike.critChance < 0.60f) {
            pool.add(
                UpgradeOption(
                    id = "thunderstrike_attr_crit",
                    titleKey = StringKey.THUNDERSTRIKE_CRIT_TITLE,
                    descriptionKey = StringKey.THUNDERSTRIKE_CRIT_DESC,
                    levelBadgeKey = StringKey.THUNDERSTRIKE_BADGE,
                    type = UpgradeType.THUNDERSTRIKE_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf((thunderstrike.critChance * 100).toInt()),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.thunderstrike.critChance = (state.thunderstrike.critChance + 0.15f).coerceAtMost(0.60f)
                        state.thunderstrike.totalUpgrades += 1
                        state.thunderstrike.resetCooldown()
                    }
                )
            )
        }

        // 6. Búrková salva (burst — opakované údery v sérii, max 3)
        if (thunderstrike.burstCount < 3) {
            pool.add(
                UpgradeOption(
                    id = "thunderstrike_attr_burst",
                    titleKey = StringKey.THUNDERSTRIKE_BURST_TITLE,
                    descriptionKey = StringKey.THUNDERSTRIKE_BURST_DESC,
                    levelBadgeKey = StringKey.THUNDERSTRIKE_BADGE,
                    type = UpgradeType.THUNDERSTRIKE_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(thunderstrike.burstCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.thunderstrike.burstCount += 1
                        state.thunderstrike.totalUpgrades += 1
                        state.thunderstrike.resetCooldown()
                    }
                )
            )
        }

        return pool
    }
}
