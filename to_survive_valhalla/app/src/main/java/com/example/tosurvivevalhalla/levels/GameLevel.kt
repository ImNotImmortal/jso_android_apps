package com.example.tosurvivevalhalla.levels

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeConfig
import com.example.tosurvivevalhalla.upgrades.UpgradeType

/**
 * Typ vizuálneho prostredia (biomu) levelu.
 * Pripravené pre budúce levely s odlišnou mapou a atmosférou.
 */
enum class LevelBiome {
    SCANDINAVIAN_MEADOW_FOREST,
    FROZEN_TUNDRA,
    DARK_WOODS,
    VOLCANIC_WASTES
}

/**
 * Podmienka dokončenia (víťazstva) levelu.
 */
sealed class LevelObjective {
    /** Nekonečný režim bez pevného konca (napr. sandbox / survival). */
    data object Endless : LevelObjective()

    /** Prežiť zadaný počet sekúnd. */
    data class SurviveDuration(val durationSeconds: Float) : LevelObjective()

    /**
     * V čase [spawnStopTimeSeconds] sa zastaví spawnovanie všetkých nepriateľov
     * a hráč vyhrá, len čo dozabíja všetkých zvyšných živých nepriateľov na mape.
     */
    data class SurviveAndClear(val spawnStopTimeSeconds: Float) : LevelObjective()

    /** Poraziť určeného bossa (prípadne zadaný počet kusov). */
    data class DefeatBoss(
        val bossTypeId: String,
        val requiredCount: Int = 1
    ) : LevelObjective()
}

/**
 * Prednastavené modifikátory nepriateľov a škálovania špecifické pre konkrétny level.
 * Umožňujú v každom leveli nastaviť inú obtiažnosť, rýchlosť vĺn aj tempo rastu HP.
 */
data class LevelEnemyModifiers(
    val hpMultiplier: Float = 1.0f,
    val bossHpMultiplier: Float = 1.0f,
    val speedMultiplier: Float = 1.0f,
    val damageMultiplier: Float = 1.0f,
    val critChanceBonus: Float = 0.0f,
    val spawnIntervalMultiplier: Float = 1.0f,
    val scalingIntervalSeconds: Float = 80.0f,
    val scalingTimeBonusPerInterval: Float = 0.50f,
    val scalingLevelFirstStep: Int = 5,
    val scalingLevelSubsequentStep: Int = 3,
    val scalingLevelBonusPerStep: Float = 1.0f
)

/**
 * Pravidlo spawnovania jedného typu nepriateľa alebo bossa v rámci konkrétneho levelu.
 * Umožňuje definovať viacero fáz pre toho istého nepriateľa, hybridné spúšťače (čas ALEBO zabitia)
 * a prechody viazané na porazenie konkrétnych bossov.
 */
data class LevelSpawnRule(
    val enemyConfig: EnemyTypeConfig,
    val enabledByDefault: Boolean = true,
    val bypassKillRequirement: Boolean = false,
    /** Pravidlo sa spustí až po tom, čo bol daný typ (napr. predchádzajúci boss) aspoň 1× porazený. */
    val startAfterDefeatedTypeId: String? = null,
    /** Pravidlo sa trvalo vypne hneď po tom, čo bol daný typ (napr. boss fázy) porazený. */
    val stopAfterDefeatedTypeId: String? = null,
    /**
     * Hybridný spúšťač: ak je nastavený spolu s `requiredKillsTypeId`/`requiredKillsCount`,
     * pravidlo sa odomkne pri splnení počtu zabití ALEBO pri dosiahnutí tohto času (čo nastane skôr).
     */
    val orStartAtTimeSeconds: Float? = null,
    /** Minimálny odstup v sekundách od porazenia [startAfterDefeatedTypeId] pred spustením pravidla. */
    val delayAfterDefeatedSeconds: Float = 0f
)

/**
 * Rozhranie definujúce samostatný herný level.
 * Každý level má vlastný priečinok v balíku `levels/` a definuje si vlastných nepriateľov,
 * bossov, modifikátory, štartovacie zbrane, prostredie a cieľ.
 */
interface GameLevel {
    val id: String
    val name: String
    val description: String

    val biome: LevelBiome
        get() = LevelBiome.SCANDINAVIAN_MEADOW_FOREST

    val objective: LevelObjective
        get() = LevelObjective.Endless

    val enemyModifiers: LevelEnemyModifiers
        get() = LevelEnemyModifiers()

    val spawnRules: List<LevelSpawnRule>

    val startingWeapons: List<UpgradeType>
        get() = listOf(UpgradeType.BOW_UPGRADE)

    /** Určuje, či sa v pauze zobrazuje tlačidlo a modal TEST SETTINGS. */
    val supportsTestSettings: Boolean
        get() = false

    /**
     * Ak je true, spawner spawnuje iba nepriateľov ručne zapnutých používateľom (napr. v TestingLevel).
     * Ak je false, spawnuje všetky pravidlá so zapnutým `enabledByDefault`.
     */
    val useManualSpawnFilter: Boolean
        get() = false

    /**
     * Ak je false, na mape nemôžu byť naraz dvaja bossovia — ďalší boss čaká na smrť predchádzajúceho.
     */
    val allowMultipleBossesSimultaneously: Boolean
        get() = false

    /**
     * Minimálny odstup v sekundách po smrti jedného bossa pred spawnom ďalšieho bossa.
     */
    val bossCooldownAfterDeathSeconds: Float
        get() = 5.0f
}
