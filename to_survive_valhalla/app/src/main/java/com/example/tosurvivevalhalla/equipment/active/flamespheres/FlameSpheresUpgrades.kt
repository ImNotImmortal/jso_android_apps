package com.example.tosurvivevalhalla.equipment.active.flamespheres

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeOption
import com.example.tosurvivevalhalla.upgrades.UpgradeType

/**
 * Definícia všetkých možných vylepšení vlastností pre zbraň Plamenné Sféry (Flame Spheres).
 */
object FlameSpheresUpgrades {

    fun getAvailableUpgrades(gameState: GameState): List<UpgradeOption> {
        val flameSpheres = gameState.flameSpheres
        val pool = mutableListOf<UpgradeOption>()
        val nextLevelNumber = flameSpheres.totalUpgrades + 1

        // 1. Zvýšenie poškodenia sfér (+1 HP)
        pool.add(
            UpgradeOption(
                id = "flame_spheres_attr_damage",
                titleKey = StringKey.FLAME_SPHERES_DAMAGE_TITLE,
                descriptionKey = StringKey.FLAME_SPHERES_DAMAGE_DESC,
                levelBadgeKey = StringKey.FLAME_SPHERES_BADGE,
                type = UpgradeType.FLAME_SPHERES_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(flameSpheres.damage),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.flameSpheres.damage += 1
                    state.flameSpheres.totalUpgrades += 1
                    state.flameSpheres.resetCooldown()
                }
            )
        )

        // 2. Dlhšie trvanie aktívneho orbitu (+1.5s)
        pool.add(
            UpgradeOption(
                id = "flame_spheres_attr_duration",
                titleKey = StringKey.FLAME_SPHERES_DURATION_TITLE,
                descriptionKey = StringKey.FLAME_SPHERES_DURATION_DESC,
                levelBadgeKey = StringKey.FLAME_SPHERES_BADGE,
                type = UpgradeType.FLAME_SPHERES_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(flameSpheres.duration),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.flameSpheres.duration += 1.5f
                    state.flameSpheres.totalUpgrades += 1
                    state.flameSpheres.resetCooldown()
                }
            )
        )

        // 3. Rýchlejší cooldown (kratšia pauza)
        pool.add(
            UpgradeOption(
                id = "flame_spheres_attr_speed",
                titleKey = StringKey.FLAME_SPHERES_SPEED_TITLE,
                descriptionKey = StringKey.FLAME_SPHERES_SPEED_DESC,
                levelBadgeKey = StringKey.FLAME_SPHERES_BADGE,
                type = UpgradeType.FLAME_SPHERES_UPGRADE,
                targetLevel = nextLevelNumber,
                descArgs = arrayOf(flameSpheres.fireCooldown),
                badgeArgs = arrayOf(nextLevelNumber),
                applyUpgrade = { state ->
                    state.flameSpheres.shotsPerSecond *= 1.25f
                    state.flameSpheres.totalUpgrades += 1
                    state.flameSpheres.resetCooldown()
                }
            )
        )

        // 4. Viac sfér v orbite (max 6 sfér)
        if (flameSpheres.sphereCount < 6) {
            pool.add(
                UpgradeOption(
                    id = "flame_spheres_attr_count",
                    titleKey = StringKey.FLAME_SPHERES_COUNT_TITLE,
                    descriptionKey = StringKey.FLAME_SPHERES_COUNT_DESC,
                    levelBadgeKey = StringKey.FLAME_SPHERES_BADGE,
                    type = UpgradeType.FLAME_SPHERES_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf(flameSpheres.sphereCount),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.flameSpheres.sphereCount += 1
                        state.flameSpheres.totalUpgrades += 1
                        state.flameSpheres.resetCooldown()
                    }
                )
            )
        }

        // 5. Väčší polomer orbitu (+25%, max 380 px)
        if (flameSpheres.orbitRadius < 380f) {
            pool.add(
                UpgradeOption(
                    id = "flame_spheres_attr_radius",
                    titleKey = StringKey.FLAME_SPHERES_RADIUS_TITLE,
                    descriptionKey = StringKey.FLAME_SPHERES_RADIUS_DESC,
                    levelBadgeKey = StringKey.FLAME_SPHERES_BADGE,
                    type = UpgradeType.FLAME_SPHERES_UPGRADE,
                    targetLevel = nextLevelNumber,
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.flameSpheres.orbitRadius *= 1.25f
                        state.flameSpheres.totalUpgrades += 1
                        state.flameSpheres.resetCooldown()
                    }
                )
            )
        }

        // 6. Rýchlejšia rotácia orbitu (+25%)
        if (flameSpheres.orbitRotationSpeed < 600f) {
            pool.add(
                UpgradeOption(
                    id = "flame_spheres_attr_rotation",
                    titleKey = StringKey.FLAME_SPHERES_ROTATION_TITLE,
                    descriptionKey = StringKey.FLAME_SPHERES_ROTATION_DESC,
                    levelBadgeKey = StringKey.FLAME_SPHERES_BADGE,
                    type = UpgradeType.FLAME_SPHERES_UPGRADE,
                    targetLevel = nextLevelNumber,
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.flameSpheres.orbitRotationSpeed *= 1.25f
                        state.flameSpheres.totalUpgrades += 1
                        state.flameSpheres.resetCooldown()
                    }
                )
            )
        }

        // 7. Kritický zásah (max 60%)
        if (flameSpheres.critChance < 0.60f) {
            pool.add(
                UpgradeOption(
                    id = "flame_spheres_attr_crit",
                    titleKey = StringKey.FLAME_SPHERES_CRIT_TITLE,
                    descriptionKey = StringKey.FLAME_SPHERES_CRIT_DESC,
                    levelBadgeKey = StringKey.FLAME_SPHERES_BADGE,
                    type = UpgradeType.FLAME_SPHERES_UPGRADE,
                    targetLevel = nextLevelNumber,
                    descArgs = arrayOf((flameSpheres.critChance * 100).toInt()),
                    badgeArgs = arrayOf(nextLevelNumber),
                    applyUpgrade = { state ->
                        state.flameSpheres.critChance = (state.flameSpheres.critChance + 0.15f).coerceAtMost(0.60f)
                        state.flameSpheres.totalUpgrades += 1
                        state.flameSpheres.resetCooldown()
                    }
                )
            )
        }

        return pool
    }
}
