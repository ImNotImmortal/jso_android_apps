package com.example.tosurvivevalhalla.upgrades

import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey

enum class UpgradeType {
    BOW_UPGRADE,
    THROWING_AXE_UPGRADE,
    SWORD_UPGRADE,
    FLAME_SPHERES_UPGRADE,
    MJOLNIR_UPGRADE,
    FALLING_AXE_UPGRADE,
    FIREBALL_UPGRADE,
    CHAIN_LIGHTNING_UPGRADE,
    THUNDERSTRIKE_UPGRADE,
    HEAL_FALLBACK
}

/**
 * Reprezentuje možnosť vylepšenia (kartičku v modálnom okne pri postupe na novú úroveň).
 * Názvy, popisy a odznaky sú dynamicky prekladané podľa aktuálne zvoleného jazyka.
 */
class UpgradeOption(
    val id: String,
    val titleKey: StringKey,
    val descriptionKey: StringKey,
    val levelBadgeKey: StringKey,
    val type: UpgradeType,
    val targetLevel: Int = 1,
    val titleArgs: Array<out Any> = emptyArray(),
    val descArgs: Array<out Any> = emptyArray(),
    val badgeArgs: Array<out Any> = emptyArray(),
    val effects: List<WeaponUpgradeEffect> = emptyList(),
    val bundleSignature: String = id,
    private val customDescriptionProvider: (() -> String)? = null,
    val applyUpgrade: (GameState) -> Unit
) {
    val title: String
        get() = LanguageManager.getString(titleKey, *titleArgs)

    val description: String
        get() = customDescriptionProvider?.invoke()
            ?: LanguageManager.getString(descriptionKey, *descArgs)

    val levelBadge: String
        get() = LanguageManager.getString(levelBadgeKey, *badgeArgs)
}
