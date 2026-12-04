package com.example.tosurvivevalhalla.equipment.active.sword

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType

/**
 * Definícia všetkých možných vylepšení vlastností pre zbraň Meč (Sword).
 */
object SwordUpgrades {

    /**
     * Vytvorí zoznam dostupných vylepšení vlastností meča podľa aktuálneho stavu zbrane.
     */
    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        val sword = gameState.sword
        val pool = mutableListOf<UpgradeOption>()
        val nextLevelNumber = sword.totalUpgrades + 1

        // 1. Zvýšenie poškodenia meča (+1 HP)
        pool.add(
            UpgradeOption(
                id = "sword_attr_damage",
                titleKey = StringKey.SWORD_DAMAGE_TITLE,
                descriptionKey = StringKey.SWORD_DAMAGE_DESC,
                levelBadgeKey = StringKey.SWORD_BADGE,
                type = UpgradeType.SWORD_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(sword.damage),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.sword.damage += 1
                    state.sword.totalUpgrades += 1
                    state.sword.resetCooldown()
                }
            )
        )

        // 2. Rýchlejšie sekanie (kratší cooldown)
        pool.add(
            UpgradeOption(
                id = "sword_attr_speed",
                titleKey = StringKey.SWORD_SPEED_TITLE,
                descriptionKey = StringKey.SWORD_SPEED_DESC,
                levelBadgeKey = StringKey.SWORD_BADGE,
                type = UpgradeType.SWORD_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(sword.shotsPerSecond),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.sword.shotsPerSecond *= 1.20f
                    state.sword.totalUpgrades += 1
                    state.sword.resetCooldown()
                }
            )
        )

        // 3. Väčší dosah/rádius seknutia (+25%)
        if (sword.slashRadius < 450f) {
            pool.add(
                UpgradeOption(
                    id = "sword_attr_radius",
                    titleKey = StringKey.SWORD_RADIUS_TITLE,
                    descriptionKey = StringKey.SWORD_RADIUS_DESC,
                    levelBadgeKey = StringKey.SWORD_BADGE,
                    type = UpgradeType.SWORD_UPGRADE,
                    targetLevel = nextLevelNumber,
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.sword.slashRadius *= 1.25f
                        state.sword.totalUpgrades += 1
                        state.sword.resetCooldown()
                    }
                )
            )
        }

        // 4. Širší uhol výseku (+20 stupňov, max 270 deg)
        if (sword.slashArcAngle < 270f) {
            pool.add(
                UpgradeOption(
                    id = "sword_attr_arc",
                    titleKey = StringKey.SWORD_ARC_TITLE,
                    descriptionKey = StringKey.SWORD_ARC_DESC,
                    levelBadgeKey = StringKey.SWORD_BADGE,
                    type = UpgradeType.SWORD_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(sword.slashArcAngle.toInt()),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.sword.slashArcAngle = (state.sword.slashArcAngle + 20f).coerceAtMost(270f)
                        state.sword.totalUpgrades += 1
                        state.sword.resetCooldown()
                    }
                )
            )
        }

        // 5. Viac seknutí naraz (max 4 smery)
        if (sword.swordCount < 4) {
            pool.add(
                UpgradeOption(
                    id = "sword_attr_count",
                    titleKey = StringKey.SWORD_COUNT_TITLE,
                    descriptionKey = StringKey.SWORD_COUNT_DESC,
                    levelBadgeKey = StringKey.SWORD_BADGE,
                    type = UpgradeType.SWORD_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(sword.swordCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.sword.swordCount += 1
                        state.sword.totalUpgrades += 1
                        state.sword.resetCooldown()
                    }
                )
            )
        }

        // 6. Kritický zásah (max 60%)
        if (sword.critChance < 0.60f) {
            pool.add(
                UpgradeOption(
                    id = "sword_attr_crit",
                    titleKey = StringKey.SWORD_CRIT_TITLE,
                    descriptionKey = StringKey.SWORD_CRIT_DESC,
                    levelBadgeKey = StringKey.SWORD_BADGE,
                    type = UpgradeType.SWORD_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf((sword.critChance * 100).toInt()),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.sword.critChance = (state.sword.critChance + 0.15f).coerceAtMost(0.60f)
                        state.sword.totalUpgrades += 1
                        state.sword.resetCooldown()
                    }
                )
            )
        }

        // 7. Séria seknutí (Burst Count, max 4 seknutia za sebou)
        if (sword.burstCount < 4) {
            pool.add(
                UpgradeOption(
                    id = "sword_attr_burst",
                    titleKey = StringKey.SWORD_BURST_TITLE,
                    descriptionKey = StringKey.SWORD_BURST_DESC,
                    levelBadgeKey = StringKey.SWORD_BADGE,
                    type = UpgradeType.SWORD_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(sword.burstCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.sword.burstCount += 1
                        state.sword.totalUpgrades += 1
                        state.sword.resetCooldown()
                    }
                )
            )
        }

        return pool
    }
}
