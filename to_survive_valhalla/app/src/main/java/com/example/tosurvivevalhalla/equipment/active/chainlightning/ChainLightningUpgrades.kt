package com.example.tosurvivevalhalla.equipment.active.chainlightning

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType

/**
 * Definícia všetkých možných vylepšení vlastností pre zbraň Reťazový Blesk (Chain Lightning).
 */
object ChainLightningUpgrades {

    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        val chainLightning = gameState.chainLightning
        val pool = mutableListOf<UpgradeOption>()
        val nextLevelNumber = chainLightning.totalUpgrades + 1

        // 1. Zvýšenie poškodenia blesku (+1 HP)
        pool.add(
            UpgradeOption(
                id = "chain_lightning_attr_damage",
                titleKey = StringKey.CHAIN_LIGHTNING_DAMAGE_TITLE,
                descriptionKey = StringKey.CHAIN_LIGHTNING_DAMAGE_DESC,
                levelBadgeKey = StringKey.CHAIN_LIGHTNING_BADGE,
                type = UpgradeType.CHAIN_LIGHTNING_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(chainLightning.damage),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.chainLightning.damage += 1
                    state.chainLightning.totalUpgrades += 1
                    state.chainLightning.resetCooldown()
                }
            )
        )

        // 2. Rýchlejší cooldown (kratšia pauza)
        pool.add(
            UpgradeOption(
                id = "chain_lightning_attr_speed",
                titleKey = StringKey.CHAIN_LIGHTNING_SPEED_TITLE,
                descriptionKey = StringKey.CHAIN_LIGHTNING_SPEED_DESC,
                levelBadgeKey = StringKey.CHAIN_LIGHTNING_BADGE,
                type = UpgradeType.CHAIN_LIGHTNING_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(chainLightning.fireCooldown),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.chainLightning.shotsPerSecond *= 1.25f
                    state.chainLightning.totalUpgrades += 1
                    state.chainLightning.resetCooldown()
                }
            )
        )

        // 3. Viac zreťazení / preskokov (max 6 preskokov)
        if (chainLightning.chainCount < 6) {
            pool.add(
                UpgradeOption(
                    id = "chain_lightning_attr_count",
                    titleKey = StringKey.CHAIN_LIGHTNING_COUNT_TITLE,
                    descriptionKey = StringKey.CHAIN_LIGHTNING_COUNT_DESC,
                    levelBadgeKey = StringKey.CHAIN_LIGHTNING_BADGE,
                    type = UpgradeType.CHAIN_LIGHTNING_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(chainLightning.chainCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.chainLightning.chainCount += 1
                        state.chainLightning.totalUpgrades += 1
                        state.chainLightning.resetCooldown()
                    }
                )
            )
        }

        // 4. Menšia redukcia poškodenia zreťazením (napr. 30% -> 20% -> 10% redukcia)
        if (chainLightning.damageDecayFactor < 0.95f) {
            pool.add(
                UpgradeOption(
                    id = "chain_lightning_attr_decay",
                    titleKey = StringKey.CHAIN_LIGHTNING_DECAY_TITLE,
                    descriptionKey = StringKey.CHAIN_LIGHTNING_DECAY_DESC,
                    levelBadgeKey = StringKey.CHAIN_LIGHTNING_BADGE,
                    type = UpgradeType.CHAIN_LIGHTNING_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(((1.0f - chainLightning.damageDecayFactor) * 100).toInt()),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.chainLightning.damageDecayFactor = (state.chainLightning.damageDecayFactor + 0.10f).coerceAtMost(0.95f)
                        state.chainLightning.totalUpgrades += 1
                        state.chainLightning.resetCooldown()
                    }
                )
            )
        }

        // 5. Širší dosah zreťazenia (+25%, max 600 px)
        if (chainLightning.chainRadius < 600f) {
            pool.add(
                UpgradeOption(
                    id = "chain_lightning_attr_radius",
                    titleKey = StringKey.CHAIN_LIGHTNING_RADIUS_TITLE,
                    descriptionKey = StringKey.CHAIN_LIGHTNING_RADIUS_DESC,
                    levelBadgeKey = StringKey.CHAIN_LIGHTNING_BADGE,
                    type = UpgradeType.CHAIN_LIGHTNING_UPGRADE,
                    targetLevel = nextLevelNumber,
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.chainLightning.chainRadius *= 1.25f
                        state.chainLightning.totalUpgrades += 1
                        state.chainLightning.resetCooldown()
                    }
                )
            )
        }

        // 6. Multicast (Viac samostatných bleskov naraz, max 4 blesky)
        if (chainLightning.multicastCount < 4) {
            pool.add(
                UpgradeOption(
                    id = "chain_lightning_attr_multicast",
                    titleKey = StringKey.CHAIN_LIGHTNING_MULTICAST_TITLE,
                    descriptionKey = StringKey.CHAIN_LIGHTNING_MULTICAST_DESC,
                    levelBadgeKey = StringKey.CHAIN_LIGHTNING_BADGE,
                    type = UpgradeType.CHAIN_LIGHTNING_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(chainLightning.multicastCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.chainLightning.multicastCount += 1
                        state.chainLightning.totalUpgrades += 1
                        state.chainLightning.resetCooldown()
                    }
                )
            )
        }

        // 7. Kritický zásah (max 60%)
        if (chainLightning.critChance < 0.60f) {
            pool.add(
                UpgradeOption(
                    id = "chain_lightning_attr_crit",
                    titleKey = StringKey.CHAIN_LIGHTNING_CRIT_TITLE,
                    descriptionKey = StringKey.CHAIN_LIGHTNING_CRIT_DESC,
                    levelBadgeKey = StringKey.CHAIN_LIGHTNING_BADGE,
                    type = UpgradeType.CHAIN_LIGHTNING_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf((chainLightning.critChance * 100).toInt()),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.chainLightning.critChance = (state.chainLightning.critChance + 0.15f).coerceAtMost(0.60f)
                        state.chainLightning.totalUpgrades += 1
                        state.chainLightning.resetCooldown()
                    }
                )
            )
        }

        return pool
    }
}
