package com.example.tosurvivevalhalla.game.ui

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.alphawildwolfboss.AlphaWildWolfBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.aurochs.TundraAurochs
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.DraugrBonebow
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrraider.DraugrRaider
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadhuntsmanboss.BoneArrowRainZone
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadhuntsmanboss.DreadHuntsmanBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadjarlboss.DreadJarlBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.jotunnaurochsboss.JotunnAurochsBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.RunarokBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.RunestoneMine
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.SeismicRingWave
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runestoneconstruct.RunestoneConstruct
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.WalkingTreeBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf.WildWolf
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import com.example.tosurvivevalhalla.upgrades.WeaponUpgradeBundleBuilder
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Súhrn aktuálneho stavu hráča pre modal TEST INFO.
 */
data class TestInfoPlayerSummary(
    val hp: Float,
    val maxHp: Float,
    val regenPerSecond: Float,
    val level: Int,
    val survivalTimeSeconds: Float
)

/**
 * Aktuálne štatistiky jedného typu nepriateľa alebo bossa pre modal TEST INFO.
 */
data class TestInfoEnemyEntry(
    val typeId: String,
    val name: String,
    val isBoss: Boolean,
    val isEnabled: Boolean,
    val activeCount: Int,
    val scaledSpawnHp: Int,
    val liveCurrentHp: Int?,
    val liveMaxHp: Int?,
    val contactDamage: Float,
    val hpText: String,
    val damageText: String
)

/**
 * Aktuálne štatistiky jednej aktívnej zbrane / útoku hráča pre modal TEST INFO.
 */
data class TestInfoWeaponEntry(
    val type: UpgradeType,
    val isUnlocked: Boolean,
    val level: Int,
    val totalUpgrades: Int,
    val maxUpgrades: Int,
    val damage: Int,
    val shotsPerSecond: Float,
    val primaryLine: String,
    val secondaryLine: String,
    val tertiaryLine: String
)

/**
 * Kompletný živý snímok hodnôt pre modal TEST INFO.
 */
data class TestInfoSnapshot(
    val player: TestInfoPlayerSummary,
    val regularEnemies: List<TestInfoEnemyEntry>,
    val bossEnemies: List<TestInfoEnemyEntry>,
    val weapons: List<TestInfoWeaponEntry>
)

/**
 * Zostavuje aktuálne (živé) hodnoty zdravia a poškodenia nepriateľov/bossov aj všetkých 9 útokov hráča
 * pre obrazovku TEST INFO v testovacom režime.
 */
object TestInfoProvider {

    fun buildSnapshot(gameState: GameState): TestInfoSnapshot {
        val player = gameState.player
        val playerSummary = TestInfoPlayerSummary(
            hp = player.hp,
            maxHp = player.maxHp,
            regenPerSecond = player.hpRegenPerSecond,
            level = player.level,
            survivalTimeSeconds = gameState.survivalTimeSeconds
        )

        val enemyIds = MenuLayoutConfig.TEST_SETTINGS_ENEMY_IDS
        val regularCount = MenuLayoutConfig.TEST_SETTINGS_REGULAR_ENEMY_COUNT
        val regularEnemies = enemyIds.take(regularCount).map { buildEnemyEntry(gameState, it, isBoss = false) }
        val bossEnemies = enemyIds.drop(regularCount).map { buildEnemyEntry(gameState, it, isBoss = true) }

        val weapons = MenuLayoutConfig.TEST_SETTINGS_WEAPON_TYPES.map { buildWeaponEntry(gameState, it) }

        return TestInfoSnapshot(
            player = playerSummary,
            regularEnemies = regularEnemies,
            bossEnemies = bossEnemies,
            weapons = weapons
        )
    }

    private fun buildEnemyEntry(gameState: GameState, typeId: String, isBoss: Boolean): TestInfoEnemyEntry {
        val spawner = gameState.enemySpawner
        val dmgMult = spawner.enemyModifiers.damageMultiplier
        val scaledHp = spawner.getCurrentScaledHp(
            typeId = typeId,
            survivalTimeSeconds = gameState.survivalTimeSeconds,
            playerLevel = gameState.player.level
        )
        val livingInstances = spawner.enemies.filter { it.isAlive && it.typeId == typeId }
        val activeCount = livingInstances.size
        val liveBossOrEnemy = livingInstances.firstOrNull()
        val liveCurrentHp = liveBossOrEnemy?.hp
        val liveMaxHp = liveBossOrEnemy?.maxHp
        val isEnabled = spawner.isTestEnemyEnabled(typeId)

        val hpText = if (isBoss && liveCurrentHp != null && liveMaxHp != null) {
            "HP $liveCurrentHp/$liveMaxHp"
        } else {
            "HP $scaledHp"
        }

        val (contactDmg, damageText) = buildEnemyDamageInfo(typeId, liveBossOrEnemy?.attackDamage, dmgMult)

        return TestInfoEnemyEntry(
            typeId = typeId,
            name = getDisplayName(typeId),
            isBoss = isBoss,
            isEnabled = isEnabled,
            activeCount = activeCount,
            scaledSpawnHp = scaledHp,
            liveCurrentHp = liveCurrentHp,
            liveMaxHp = liveMaxHp,
            contactDamage = contactDmg,
            hpText = hpText,
            damageText = damageText
        )
    }

    private fun buildEnemyDamageInfo(
        typeId: String,
        liveContactDamage: Float?,
        dmgMult: Float
    ): Pair<Float, String> {
        return when (typeId) {
            WalkingTree.Config.typeId -> {
                val dmg = liveContactDamage ?: (WalkingTree.BASE_CONFIG.baseDamagePerSecond * dmgMult)
                dmg to "DMG ${fmt(dmg)}/s"
            }
            WildWolf.Config.typeId -> {
                val dmg = liveContactDamage ?: (WildWolf.BASE_CONFIG.baseDamagePerSecond * dmgMult)
                dmg to "DMG ${fmt(dmg)}/s (10%c)"
            }
            TundraAurochs.Config.typeId -> {
                val dmg = liveContactDamage ?: (TundraAurochs.BASE_CONFIG.baseDamagePerSecond * dmgMult)
                dmg to "DMG ${fmt(dmg)}/s (+0.5r)"
            }
            DraugrRaider.Config.typeId -> {
                val dmg = liveContactDamage ?: (DraugrRaider.BASE_CONFIG.baseDamagePerSecond * dmgMult)
                dmg to "DMG ${fmt(dmg)}/s (10%c)"
            }
            DraugrBonebow.Config.typeId -> {
                val contact = liveContactDamage ?: (DraugrBonebow.BASE_CONTACT_DAMAGE * dmgMult)
                val arrow = DraugrBonebow.CURSED_ARROW_DAMAGE * dmgMult
                contact to "K:${fmt(contact)} | Šíp:${fmt(arrow)}"
            }
            RunestoneConstruct.Config.typeId -> {
                val dmg = liveContactDamage ?: (RunestoneConstruct.BASE_ATTACK_DAMAGE * dmgMult)
                dmg to "DMG ${fmt(dmg)}/1.5s"
            }
            WalkingTreeBoss.Config.typeId -> {
                val contact = liveContactDamage ?: (WalkingTreeBoss.BASE_CONFIG.baseDamagePerSecond * dmgMult)
                val aura = WalkingTreeBoss.ROT_AURA_DAMAGE / WalkingTreeBoss.ROT_AURA_INTERVAL_SECONDS
                contact to "K:${fmt(contact)} | Aura:${fmt(aura)}/s"
            }
            AlphaWildWolfBoss.Config.typeId -> {
                val contact = liveContactDamage ?: (AlphaWildWolfBoss.BASE_CONFIG.baseDamagePerSecond * dmgMult)
                val charge = AlphaWildWolfBoss.CHARGE_DAMAGE
                contact to "K:${fmt(contact)}(40%c) | Ch:${fmt(charge)}"
            }
            JotunnAurochsBoss.Config.typeId -> {
                val contact = liveContactDamage ?: (JotunnAurochsBoss.BASE_DAMAGE_PER_SECOND * dmgMult)
                val charge = JotunnAurochsBoss.CHARGE_DAMAGE
                val stomp = JotunnAurochsBoss.STOMP_WAVE_DAMAGE
                val slam = JotunnAurochsBoss.FRONT_SLAM_DAMAGE
                contact to "K:${fmt(contact)} | Ch:${fmt(charge)} | St:${fmt(stomp)} | Sl:${fmt(slam)}"
            }
            DreadJarlBoss.Config.typeId -> {
                val cleave = liveContactDamage ?: (DreadJarlBoss.AXE_CLEAVE_DAMAGE * dmgMult)
                val bash = DreadJarlBoss.SHIELD_BASH_DAMAGE
                val spin = DreadJarlBoss.DESPERATE_CLEAVE_DAMAGE
                cleave to "S:${fmt(cleave)} | Bash:${fmt(bash)} | 360:${fmt(spin)}"
            }
            DreadHuntsmanBoss.Config.typeId -> {
                val arrow = DreadHuntsmanBoss.CURSED_ARROW_DAMAGE * dmgMult
                val fireDps = (DreadHuntsmanBoss.CURSED_ARROW_FIRE_DAMAGE_PER_TICK * dmgMult) /
                    DreadHuntsmanBoss.CURSED_ARROW_FIRE_TICK_INTERVAL_SECONDS
                val rain = BoneArrowRainZone.DEFAULT_DAMAGE * dmgMult
                val contact = liveContactDamage ?: (DreadHuntsmanBoss.BASE_CONTACT_DAMAGE * dmgMult)
                contact to "Š:${fmt(arrow)}+${fmt(fireDps)}/s | Dážď:${fmt(rain)}"
            }
            RunarokBoss.Config.typeId -> {
                val contact = liveContactDamage ?: (RunarokBoss.BASE_CONTACT_DAMAGE * dmgMult)
                val beam = RunarokBoss.ROTATING_BEAMS_DAMAGE * dmgMult
                val ring = SeismicRingWave.DEFAULT_DAMAGE * dmgMult
                val mine = RunestoneMine.DEFAULT_DAMAGE * dmgMult
                contact to "L:${fmt(beam)}/0.4s | R:${fmt(ring)} | M:${fmt(mine)}"
            }
            else -> 0f to "-"
        }
    }

    private fun buildWeaponEntry(gameState: GameState, type: UpgradeType): TestInfoWeaponEntry {
        val maxUp = WeaponUpgradeBundleBuilder.MAX_WEAPON_UPGRADES
        return when (type) {
            UpgradeType.BOW_UPGRADE -> {
                val w = gameState.bow
                val p = w.properties
                TestInfoWeaponEntry(
                    type = type,
                    isUnlocked = w.isUnlocked,
                    level = p.level,
                    totalUpgrades = p.totalUpgrades,
                    maxUpgrades = maxUp,
                    damage = p.damage,
                    shotsPerSecond = p.shotsPerSecond,
                    primaryLine = "DMG ${p.damage}  |  ${fmtRate(p.shotsPerSecond)}",
                    secondaryLine = "Šípy:${p.arrowCount}  Burst:${p.burstCount}  P:${p.pierceCount}",
                    tertiaryLine = "Odraz:${p.ricochetCount}  Crit:${pct(p.critChance)}"
                )
            }
            UpgradeType.THROWING_AXE_UPGRADE -> {
                val w = gameState.throwingAxe
                val p = w.properties
                TestInfoWeaponEntry(
                    type = type,
                    isUnlocked = w.isUnlocked,
                    level = p.level,
                    totalUpgrades = p.totalUpgrades,
                    maxUpgrades = maxUp,
                    damage = p.damage,
                    shotsPerSecond = p.shotsPerSecond,
                    primaryLine = "DMG ${p.damage}  |  ${fmtRate(p.shotsPerSecond)}",
                    secondaryLine = "Sekery:${p.axeCount}  Burst:${p.burstCount}",
                    tertiaryLine = "Dosah:${p.maxFlyDistance.roundToInt()}  Crit:${pct(p.critChance)}"
                )
            }
            UpgradeType.SWORD_UPGRADE -> {
                val w = gameState.sword
                val p = w.properties
                TestInfoWeaponEntry(
                    type = type,
                    isUnlocked = w.isUnlocked,
                    level = p.level,
                    totalUpgrades = p.totalUpgrades,
                    maxUpgrades = maxUp,
                    damage = p.damage,
                    shotsPerSecond = p.shotsPerSecond,
                    primaryLine = "DMG ${p.damage}  |  ${fmtRate(p.shotsPerSecond)}",
                    secondaryLine = "Smery:${p.swordCount}  Burst:${p.burstCount}",
                    tertiaryLine = "R:${p.slashRadius.roundToInt()}  ${p.slashArcAngle.roundToInt()}°  C:${pct(p.critChance)}"
                )
            }
            UpgradeType.FLAME_SPHERES_UPGRADE -> {
                val w = gameState.flameSpheres
                val p = w.properties
                TestInfoWeaponEntry(
                    type = type,
                    isUnlocked = w.isUnlocked,
                    level = p.level,
                    totalUpgrades = p.totalUpgrades,
                    maxUpgrades = maxUp,
                    damage = p.damage,
                    shotsPerSecond = p.shotsPerSecond,
                    primaryLine = "DMG ${p.damage}  |  CD ${fmtCd(p.shotsPerSecond)}",
                    secondaryLine = "Sféry:${p.sphereCount}  Trv:${fmt(p.duration)}s",
                    tertiaryLine = "R:${p.orbitRadius.roundToInt()}  Crit:${pct(p.critChance)}"
                )
            }
            UpgradeType.MJOLNIR_UPGRADE -> {
                val w = gameState.mjolnir
                val p = w.properties
                TestInfoWeaponEntry(
                    type = type,
                    isUnlocked = w.isUnlocked,
                    level = p.level,
                    totalUpgrades = p.totalUpgrades,
                    maxUpgrades = maxUp,
                    damage = p.damage,
                    shotsPerSecond = p.shotsPerSecond,
                    primaryLine = "DMG ${p.damage}  |  ${fmtRate(p.shotsPerSecond)}",
                    secondaryLine = "Kladivá:${p.hammerCount}  Burst:${p.burstCount}",
                    tertiaryLine = "Dosah:${p.maxFlyDistance.roundToInt()}  Crit:${pct(p.critChance)}"
                )
            }
            UpgradeType.FALLING_AXE_UPGRADE -> {
                val w = gameState.fallingAxe
                val p = w.properties
                TestInfoWeaponEntry(
                    type = type,
                    isUnlocked = w.isUnlocked,
                    level = p.level,
                    totalUpgrades = p.totalUpgrades,
                    maxUpgrades = maxUp,
                    damage = p.damage,
                    shotsPerSecond = p.shotsPerSecond,
                    primaryLine = "DMG ${p.damage}  |  ${fmtRate(p.shotsPerSecond)}",
                    secondaryLine = "Sekery:${p.axeCount}  Burst:${p.burstCount}",
                    tertiaryLine = "Prieraz:${p.pierceCount}  Crit:${pct(p.critChance)}"
                )
            }
            UpgradeType.FIREBALL_UPGRADE -> {
                val w = gameState.fireball
                val p = w.properties
                val burnLabel = if (p.isBurnEnabled) "ON" else "OFF"
                TestInfoWeaponEntry(
                    type = type,
                    isUnlocked = w.isUnlocked,
                    level = p.level,
                    totalUpgrades = p.totalUpgrades,
                    maxUpgrades = maxUp,
                    damage = p.damage,
                    shotsPerSecond = p.shotsPerSecond,
                    primaryLine = "DMG ${p.damage}  |  ${fmtRate(p.shotsPerSecond)}",
                    secondaryLine = "Gule:${p.fireballCount}  Burst:${p.burstCount}",
                    tertiaryLine = "Burn:$burnLabel  Crit:${pct(p.critChance)}"
                )
            }
            UpgradeType.CHAIN_LIGHTNING_UPGRADE -> {
                val w = gameState.chainLightning
                val p = w.properties
                TestInfoWeaponEntry(
                    type = type,
                    isUnlocked = w.isUnlocked,
                    level = p.level,
                    totalUpgrades = p.totalUpgrades,
                    maxUpgrades = maxUp,
                    damage = p.damage,
                    shotsPerSecond = p.shotsPerSecond,
                    primaryLine = "DMG ${p.damage}  |  ${fmtRate(p.shotsPerSecond)}",
                    secondaryLine = "Skok:${p.chainCount}  M:${p.multicastCount}  B:${p.burstCount}",
                    tertiaryLine = "Decay:${pct(p.damageDecayFactor)}  Crit:${pct(p.critChance)}"
                )
            }
            UpgradeType.THUNDERSTRIKE_UPGRADE -> {
                val w = gameState.thunderstrike
                val p = w.properties
                TestInfoWeaponEntry(
                    type = type,
                    isUnlocked = w.isUnlocked,
                    level = p.level,
                    totalUpgrades = p.totalUpgrades,
                    maxUpgrades = maxUp,
                    damage = p.damage,
                    shotsPerSecond = p.shotsPerSecond,
                    primaryLine = "DMG ${p.damage}  |  ${fmtRate(p.shotsPerSecond)}",
                    secondaryLine = "Blesky:${p.strikeCount}  Burst:${p.burstCount}",
                    tertiaryLine = "Splash:${p.impactRadius.roundToInt()}  Crit:${pct(p.critChance)}"
                )
            }
            UpgradeType.HEAL_FALLBACK -> TestInfoWeaponEntry(
                type = type,
                isUnlocked = false,
                level = 1,
                totalUpgrades = 0,
                maxUpgrades = maxUp,
                damage = 0,
                shotsPerSecond = 0f,
                primaryLine = "-",
                secondaryLine = "",
                tertiaryLine = ""
            )
        }
    }

    private fun getDisplayName(typeId: String): String {
        return when (typeId) {
            WalkingTree.Config.typeId -> "Walking Tree"
            WildWolf.Config.typeId -> "Wild Wolf"
            TundraAurochs.Config.typeId -> "Tundrový zubor"
            DraugrRaider.Config.typeId -> "Draugr Bojovník"
            DraugrBonebow.Config.typeId -> "Draugr Bonebow"
            RunestoneConstruct.Config.typeId -> "Runový Golem"
            WalkingTreeBoss.Config.typeId -> WalkingTreeBoss.BOSS_NAME
            AlphaWildWolfBoss.Config.typeId -> AlphaWildWolfBoss.BOSS_NAME
            JotunnAurochsBoss.Config.typeId -> JotunnAurochsBoss.BOSS_NAME
            DreadJarlBoss.Config.typeId -> DreadJarlBoss.BOSS_NAME
            DreadHuntsmanBoss.Config.typeId -> DreadHuntsmanBoss.BOSS_NAME
            RunarokBoss.Config.typeId -> RunarokBoss.BOSS_NAME
            else -> typeId
        }
    }

    private fun fmt(value: Float): String {
        val roundedInt = value.roundToInt()
        return if (kotlin.math.abs(value - roundedInt) < 0.05f) {
            roundedInt.toString()
        } else {
            String.format(Locale.US, "%.1f", value)
        }
    }

    private fun fmtRate(shotsPerSecond: Float): String {
        return if (shotsPerSecond >= 0.995f) {
            String.format(Locale.US, "%.2f/s", shotsPerSecond)
        } else if (shotsPerSecond > 0.001f) {
            "CD ${fmt(1f / shotsPerSecond)}s"
        } else {
            "-"
        }
    }

    private fun fmtCd(shotsPerSecond: Float): String {
        return if (shotsPerSecond > 0.001f) "${fmt(1f / shotsPerSecond)}s" else "-"
    }

    private fun pct(fraction: Float): String = "${(fraction * 100f).roundToInt()}%"
}
