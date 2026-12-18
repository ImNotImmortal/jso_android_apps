package com.example.tosurvivevalhalla.upgrades

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import kotlin.math.ceil
import kotlin.random.Random

/**
 * Jedno čiastkové zlepšenie v rámci 3-zlepšeného balíčka na karte upgradu zbrane.
 */
data class WeaponUpgradeEffect(
    val attributeId: String,
    val isDamage: Boolean,
    val damageBonus: Int = 0,
    val labelProvider: () -> String,
    val applyEffect: (GameState) -> Unit,
) {
    val label: String
        get() = labelProvider()
}

/**
 * Definícia jedného nepoškodzujúceho (non-damage) atribútu zbrane pre generovanie 3-zlepšených kariet.
 */
data class WeaponAttributeSpec(
    val attributeId: String,
    val remainingPicks: Int,
    val labelProvider: () -> String,
    val applyEffect: (GameState) -> Unit,
)

/**
 * Tvorca kariet vylepšenia zbraní so systémom **max 7 upgradov** a **3 zlepšení na jednu kartu**:
 * - **1. zlepšenie (garantované):** vždy poškodenie `+1` až `+3` HP (náhodne).
 * - **2. zlepšenie (náhodné):** ľubovoľné z dostupných zlepšení zbrane **vrátane** poškodenia (`+1` až `+3` HP).
 * - **3. zlepšenie (náhodné bez poškodenia):** vždy iný atribút ako poškodenie (poškodenie môže byť
 *   na jednej karte maximálne 2×).
 */
object WeaponUpgradeBundleBuilder {

    const val MAX_WEAPON_UPGRADES: Int = 7
    const val EFFECTS_PER_CARD: Int = 3
    const val MIN_DAMAGE_ROLL: Int = 1
    const val MAX_DAMAGE_ROLL: Int = 3

    fun remainingAdditiveSteps(current: Float, max: Float, step: Float, epsilon: Float = 0.0001f): Int {
        if (current >= max - epsilon || step <= 0f) return 0
        return ceil(((max - current) / step).toDouble()).toInt().coerceAtLeast(1)
    }

    fun remainingMultiplicativeSteps(current: Float, maxExclusive: Float, factor: Float): Int {
        if (current >= maxExclusive || factor <= 1f) return 0
        var value = current
        var steps = 0
        while (value < maxExclusive && steps < 10) {
            value *= factor
            steps++
        }
        return steps
    }

    /**
     * Vygeneruje jednu kartu upgradu zbrane obsahujúcu presne 3 zlepšenia a garantujúcu odlišnosť
     * od všetkých podpisov v [excludedSignatures].
     */
    fun buildBundleOption(
        weaponKey: String,
        weaponType: UpgradeType,
        badgeKey: StringKey,
        currentTotalUpgrades: Int,
        applyDamage: (GameState, Int) -> Unit,
        finalizeUpgrade: (GameState) -> Unit,
        nonDamageSpecs: List<WeaponAttributeSpec>,
        excludedSignatures: Set<String> = emptySet(),
        random: Random = Random.Default,
    ): UpgradeOption {
        val eligibleNonDamage = nonDamageSpecs.filter { it.remainingPicks > 0 }
        require(eligibleNonDamage.isNotEmpty()) {
            "Weapon '$weaponKey' must provide at least one eligible non-damage upgrade."
        }

        // Skúsime náhodne vyžrebovať unikátnu kombináciu, ktorá sa ešte v aktuálnej ponuke neobjavila
        var chosenEffects: List<WeaponUpgradeEffect>? = null
        var chosenSignature = ""

        repeat(40) {
            val candidate = rollThreeEffects(eligibleNonDamage, applyDamage, random)
            val signature = computeSignature(weaponType, candidate)
            if (signature !in excludedSignatures) {
                chosenEffects = candidate
                chosenSignature = signature
                return@repeat
            }
        }

        // Deterministický fallback pre prípad, že náhodné žrebovanie opakovane narazilo na kolíziu
        val finalEffects = chosenEffects ?: findFirstDistinctFallback(
            weaponType,
            eligibleNonDamage,
            applyDamage,
            excludedSignatures,
        ).also {
            chosenSignature = computeSignature(weaponType, it)
        }
        val nextLevelNumber = currentTotalUpgrades + 1

        return UpgradeOption(
            id = "${weaponKey}_bundle_${nextLevelNumber}_${chosenSignature.hashCode()}",
            titleKey = StringKey.BUNDLE_UPGRADE_TITLE,
            descriptionKey = StringKey.BUNDLE_UPGRADE_TITLE,
            levelBadgeKey = badgeKey,
            type = weaponType,
            targetLevel = nextLevelNumber,
            badgeArgs = arrayOf(nextLevelNumber),
            effects = finalEffects,
            bundleSignature = chosenSignature,
            customDescriptionProvider = {
                finalEffects.joinToString("\n") { "• ${it.label}" }
            },
            applyUpgrade = { state ->
                for (effect in finalEffects) {
                    effect.applyEffect(state)
                }
                finalizeUpgrade(state)
            },
        )
    }

    private fun rollThreeEffects(
        eligibleNonDamage: List<WeaponAttributeSpec>,
        applyDamage: (GameState, Int) -> Unit,
        random: Random,
    ): List<WeaponUpgradeEffect> {
        val remainingById = eligibleNonDamage.associate { it.attributeId to it.remainingPicks }.toMutableMap()

        // 1. slot: vždy poškodenie +1 až +3
        val dmg1 = random.nextInt(MIN_DAMAGE_ROLL, MAX_DAMAGE_ROLL + 1)
        val effect1 = createDamageEffect(dmg1, applyDamage)

        // 2. slot: náhodne zo všetkých dostupných zlepšení (vrátane poškodenia)
        val slot2TotalChoices = eligibleNonDamage.size + 1 // +1 pre poškodenie
        val slot2PickIndex = random.nextInt(slot2TotalChoices)
        val effect2: WeaponUpgradeEffect = if (slot2PickIndex == 0) {
            val dmg2 = random.nextInt(MIN_DAMAGE_ROLL, MAX_DAMAGE_ROLL + 1)
            createDamageEffect(dmg2, applyDamage)
        } else {
            val spec2 = eligibleNonDamage[slot2PickIndex - 1]
            val curRem = remainingById[spec2.attributeId] ?: 1
            if (curRem != Int.MAX_VALUE) {
                remainingById[spec2.attributeId] = (curRem - 1).coerceAtLeast(0)
            }
            spec2.toEffect()
        }

        // 3. slot: vždy iný atribút ako poškodenie (s rešpektovaním limitov po 2. slote)
        val slot3Candidates = eligibleNonDamage.filter { (remainingById[it.attributeId] ?: 0) > 0 }
        val spec3 = if (slot3Candidates.isNotEmpty()) {
            slot3Candidates[random.nextInt(slot3Candidates.size)]
        } else {
            eligibleNonDamage[random.nextInt(eligibleNonDamage.size)]
        }
        val effect3 = spec3.toEffect()

        return listOf(effect1, effect2, effect3)
    }

    private fun findFirstDistinctFallback(
        weaponType: UpgradeType,
        eligibleNonDamage: List<WeaponAttributeSpec>,
        applyDamage: (GameState, Int) -> Unit,
        excludedSignatures: Set<String>,
    ): List<WeaponUpgradeEffect> {
        // Prejdeme kombinácie: (dmg1, dmg2, spec3) aj (dmg1, spec2, spec3)
        for (dmg1 in MIN_DAMAGE_ROLL..MAX_DAMAGE_ROLL) {
            for (spec2 in eligibleNonDamage) {
                for (spec3 in eligibleNonDamage) {
                    if (spec2.attributeId == spec3.attributeId && spec2.remainingPicks < 2) continue
                    val candidate = listOf(
                        createDamageEffect(dmg1, applyDamage),
                        spec2.toEffect(),
                        spec3.toEffect(),
                    )
                    if (computeSignature(weaponType, candidate) !in excludedSignatures) {
                        return candidate
                    }
                }
            }
            for (dmg2 in MIN_DAMAGE_ROLL..MAX_DAMAGE_ROLL) {
                for (spec3 in eligibleNonDamage) {
                    val candidate = listOf(
                        createDamageEffect(dmg1, applyDamage),
                        createDamageEffect(dmg2, applyDamage),
                        spec3.toEffect(),
                    )
                    if (computeSignature(weaponType, candidate) !in excludedSignatures) {
                        return candidate
                    }
                }
            }
        }
        // Absolútny fallback
        val firstSpec = eligibleNonDamage.first()
        return listOf(
            createDamageEffect(MIN_DAMAGE_ROLL, applyDamage),
            createDamageEffect(MIN_DAMAGE_ROLL, applyDamage),
            firstSpec.toEffect(),
        )
    }

    private fun createDamageEffect(
        bonus: Int,
        applyDamage: (GameState, Int) -> Unit,
    ): WeaponUpgradeEffect {
        return WeaponUpgradeEffect(
            attributeId = "damage",
            isDamage = true,
            damageBonus = bonus,
            labelProvider = { LanguageManager.getString(StringKey.BUNDLE_EFFECT_DAMAGE, bonus) },
            applyEffect = { state -> applyDamage(state, bonus) },
        )
    }

    private fun WeaponAttributeSpec.toEffect(): WeaponUpgradeEffect {
        return WeaponUpgradeEffect(
            attributeId = attributeId,
            isDamage = false,
            damageBonus = 0,
            labelProvider = labelProvider,
            applyEffect = applyEffect,
        )
    }

    /**
     * Kanonický podpis 3-zlepšeného balíčka: porovnáva typ zbrane, celkový bonus poškodenia,
     * počet poškodzujúcich slotov a utriedené ostatné atribúty, aby si dve karty rovnakej zbrane
     * nikdy neboli funkčne totožné.
     */
    fun computeSignature(weaponType: UpgradeType, effects: List<WeaponUpgradeEffect>): String {
        val totalDamage = effects.filter { it.isDamage }.sumOf { it.damageBonus }
        val nonDamageIds = effects.filterNot { it.isDamage }.map { it.attributeId }.sorted()
        return "${weaponType.name}|dmg=$totalDamage|attrs=${nonDamageIds.joinToString(",")}"
    }
}
