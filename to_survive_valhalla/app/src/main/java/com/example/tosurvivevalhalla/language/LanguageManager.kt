package com.example.tosurvivevalhalla.language

import java.util.Locale

enum class GameLanguage {
    SYSTEM,
    SLOVAK,
    CZECH,
    ENGLISH
}

enum class StringKey {
    // HUD
    LEVEL_BADGE,

    // Pause Modal
    PAUSE_TITLE,
    PAUSE_SUBTITLE,
    RESUME_BUTTON,
    SETTINGS_BUTTON,
    RESTART_BUTTON,
    MAIN_MENU_BUTTON,

    // Main Menu Modal
    MAIN_MENU_TITLE,
    START_GAME_BUTTON,
    LEVEL_1_BUTTON,
    TEST_GAME_BUTTON,
    EXIT_GAME_BUTTON,

    // Test Settings Modal
    TEST_SETTINGS_BUTTON,
    TEST_SETTINGS_TITLE,
    TEST_SETTINGS_SUBTITLE,
    TEST_SETTINGS_REGULAR_LABEL,
    TEST_SETTINGS_BOSSES_LABEL,
    TEST_SETTINGS_WEAPONS_LABEL,
    CONFIRM_BUTTON,

    // Test Info Modal
    TEST_INFO_BUTTON,
    TEST_INFO_TITLE,
    TEST_INFO_ENEMIES_LABEL,
    TEST_INFO_BOSSES_LABEL,
    TEST_INFO_WEAPONS_LABEL,

    // Restart & Exit Confirmation Modals
    RESTART_CONFIRM_TITLE,
    RESTART_CONFIRM_SUBTITLE,
    MAIN_MENU_CONFIRM_TITLE,
    MAIN_MENU_CONFIRM_SUBTITLE,
    YES_BUTTON,
    NO_BUTTON,

    // Settings Modal
    SETTINGS_TITLE,
    LANGUAGE_LABEL,
    LANG_SYSTEM,
    LANG_SLOVAK,
    LANG_CZECH,
    LANG_ENGLISH,
    BACK_BUTTON,

    // Game Over & Victory Modals
    GAME_OVER_TITLE,
    SURVIVED_TIME,
    RETRY_BUTTON,
    VICTORY_TITLE,
    VICTORY_SUBTITLE,
    CLEANUP_BANNER,

    // Level Up Modal
    LEVEL_UP_TITLE,
    LEVEL_UP_SUBTITLE,

    // Upgrades
    HEAL_TITLE,
    HEAL_DESC,
    HEAL_BADGE,

    BOW_DAMAGE_TITLE,
    BOW_DAMAGE_DESC,

    BOW_SPEED_TITLE,
    BOW_SPEED_DESC,

    BOW_COUNT_TITLE,
    BOW_COUNT_DESC,

    BOW_PIERCE_TITLE,
    BOW_PIERCE_DESC,

    BOW_ARROW_SPEED_TITLE,
    BOW_ARROW_SPEED_DESC,

    BOW_CRIT_TITLE,
    BOW_CRIT_DESC,

    BOW_BURST_TITLE,
    BOW_BURST_DESC,

    BOW_RICOCHET_TITLE,
    BOW_RICOCHET_DESC,

    BOW_BADGE,

    // Throwing Axe Upgrades
    THROWING_AXE_DAMAGE_TITLE,
    THROWING_AXE_DAMAGE_DESC,

    THROWING_AXE_SPEED_TITLE,
    THROWING_AXE_SPEED_DESC,

    THROWING_AXE_COUNT_TITLE,
    THROWING_AXE_COUNT_DESC,

    THROWING_AXE_DISTANCE_TITLE,
    THROWING_AXE_DISTANCE_DESC,

    THROWING_AXE_CRIT_TITLE,
    THROWING_AXE_CRIT_DESC,

    THROWING_AXE_BURST_TITLE,
    THROWING_AXE_BURST_DESC,

    THROWING_AXE_BADGE,

    // Sword Upgrades
    SWORD_DAMAGE_TITLE,
    SWORD_DAMAGE_DESC,

    SWORD_SPEED_TITLE,
    SWORD_SPEED_DESC,

    SWORD_RADIUS_TITLE,
    SWORD_RADIUS_DESC,

    SWORD_ARC_TITLE,
    SWORD_ARC_DESC,

    SWORD_COUNT_TITLE,
    SWORD_COUNT_DESC,

    SWORD_CRIT_TITLE,
    SWORD_CRIT_DESC,

    SWORD_BURST_TITLE,
    SWORD_BURST_DESC,

    SWORD_BADGE,

    // Flame Spheres Upgrades
    FLAME_SPHERES_DAMAGE_TITLE,
    FLAME_SPHERES_DAMAGE_DESC,

    FLAME_SPHERES_DURATION_TITLE,
    FLAME_SPHERES_DURATION_DESC,

    FLAME_SPHERES_SPEED_TITLE,
    FLAME_SPHERES_SPEED_DESC,

    FLAME_SPHERES_COUNT_TITLE,
    FLAME_SPHERES_COUNT_DESC,

    FLAME_SPHERES_RADIUS_TITLE,
    FLAME_SPHERES_RADIUS_DESC,

    FLAME_SPHERES_ROTATION_TITLE,
    FLAME_SPHERES_ROTATION_DESC,

    FLAME_SPHERES_CRIT_TITLE,
    FLAME_SPHERES_CRIT_DESC,

    FLAME_SPHERES_BADGE,

    // Mjolnir Upgrades
    MJOLNIR_DAMAGE_TITLE,
    MJOLNIR_DAMAGE_DESC,

    MJOLNIR_SPEED_TITLE,
    MJOLNIR_SPEED_DESC,

    MJOLNIR_DISTANCE_TITLE,
    MJOLNIR_DISTANCE_DESC,

    MJOLNIR_COUNT_TITLE,
    MJOLNIR_COUNT_DESC,

    MJOLNIR_FLYSPEED_TITLE,
    MJOLNIR_FLYSPEED_DESC,

    MJOLNIR_CRIT_TITLE,
    MJOLNIR_CRIT_DESC,

    MJOLNIR_BURST_TITLE,
    MJOLNIR_BURST_DESC,

    MJOLNIR_BADGE,

    // Falling Axe Upgrades
    FALLING_AXE_DAMAGE_TITLE,
    FALLING_AXE_DAMAGE_DESC,

    FALLING_AXE_SPEED_TITLE,
    FALLING_AXE_SPEED_DESC,

    FALLING_AXE_COUNT_TITLE,
    FALLING_AXE_COUNT_DESC,

    FALLING_AXE_CRIT_TITLE,
    FALLING_AXE_CRIT_DESC,

    FALLING_AXE_BURST_TITLE,
    FALLING_AXE_BURST_DESC,

    FALLING_AXE_PIERCE_TITLE,
    FALLING_AXE_PIERCE_DESC,

    FALLING_AXE_BADGE,

    // Fireball Upgrades
    FIREBALL_DAMAGE_TITLE,
    FIREBALL_DAMAGE_DESC,

    FIREBALL_SPEED_TITLE,
    FIREBALL_SPEED_DESC,

    FIREBALL_COUNT_TITLE,
    FIREBALL_COUNT_DESC,

    FIREBALL_BURN_TITLE,
    FIREBALL_BURN_DESC,

    FIREBALL_FLYSPEED_TITLE,
    FIREBALL_FLYSPEED_DESC,

    FIREBALL_CRIT_TITLE,
    FIREBALL_CRIT_DESC,

    FIREBALL_BURST_TITLE,
    FIREBALL_BURST_DESC,

    FIREBALL_BADGE,

    // Chain Lightning Upgrades
    CHAIN_LIGHTNING_DAMAGE_TITLE,
    CHAIN_LIGHTNING_DAMAGE_DESC,

    CHAIN_LIGHTNING_SPEED_TITLE,
    CHAIN_LIGHTNING_SPEED_DESC,

    CHAIN_LIGHTNING_COUNT_TITLE,
    CHAIN_LIGHTNING_COUNT_DESC,

    CHAIN_LIGHTNING_DECAY_TITLE,
    CHAIN_LIGHTNING_DECAY_DESC,

    CHAIN_LIGHTNING_RADIUS_TITLE,
    CHAIN_LIGHTNING_RADIUS_DESC,

    CHAIN_LIGHTNING_MULTICAST_TITLE,
    CHAIN_LIGHTNING_MULTICAST_DESC,

    CHAIN_LIGHTNING_CRIT_TITLE,
    CHAIN_LIGHTNING_CRIT_DESC,

    CHAIN_LIGHTNING_BADGE,

    // Thunderstrike Upgrades
    THUNDERSTRIKE_DAMAGE_TITLE,
    THUNDERSTRIKE_DAMAGE_DESC,

    THUNDERSTRIKE_SPEED_TITLE,
    THUNDERSTRIKE_SPEED_DESC,

    THUNDERSTRIKE_COUNT_TITLE,
    THUNDERSTRIKE_COUNT_DESC,

    THUNDERSTRIKE_RADIUS_TITLE,
    THUNDERSTRIKE_RADIUS_DESC,

    THUNDERSTRIKE_CRIT_TITLE,
    THUNDERSTRIKE_CRIT_DESC,

    THUNDERSTRIKE_BURST_TITLE,
    THUNDERSTRIKE_BURST_DESC,

    THUNDERSTRIKE_BADGE,

    // Unlock New Weapon Cards
    NEW_WEAPON_BADGE,

    UNLOCK_THROWING_AXE_TITLE,
    UNLOCK_THROWING_AXE_DESC,

    UNLOCK_SWORD_TITLE,
    UNLOCK_SWORD_DESC,

    UNLOCK_FLAME_SPHERES_TITLE,
    UNLOCK_FLAME_SPHERES_DESC,

    UNLOCK_MJOLNIR_TITLE,
    UNLOCK_MJOLNIR_DESC,

    UNLOCK_FALLING_AXE_TITLE,
    UNLOCK_FALLING_AXE_DESC,

    UNLOCK_FIREBALL_TITLE,
    UNLOCK_FIREBALL_DESC,

    UNLOCK_CHAIN_LIGHTNING_TITLE,
    UNLOCK_CHAIN_LIGHTNING_DESC,

    UNLOCK_THUNDERSTRIKE_TITLE,
    UNLOCK_THUNDERSTRIKE_DESC,

    // Bundled 3-effect Weapon Upgrade Card Labels
    BUNDLE_UPGRADE_TITLE,
    BUNDLE_EFFECT_DAMAGE,
    BUNDLE_EFFECT_SPEED,
    BUNDLE_EFFECT_CRIT,
    BUNDLE_EFFECT_BURST,
    BUNDLE_EFFECT_PIERCE,
    BUNDLE_EFFECT_RICOCHET,
    BUNDLE_EFFECT_ARROWS,
    BUNDLE_EFFECT_AXES,
    BUNDLE_EFFECT_HAMMERS,
    BUNDLE_EFFECT_FIREBALLS,
    BUNDLE_EFFECT_SPHERES,
    BUNDLE_EFFECT_SLASH_DIRS,
    BUNDLE_EFFECT_STRIKES,
    BUNDLE_EFFECT_DISTANCE,
    BUNDLE_EFFECT_REACH,
    BUNDLE_EFFECT_ARC,
    BUNDLE_EFFECT_DURATION,
    BUNDLE_EFFECT_ROTATION,
    BUNDLE_EFFECT_BURN,
    BUNDLE_EFFECT_CHAINS,
    BUNDLE_EFFECT_DECAY,
    BUNDLE_EFFECT_MULTICAST
}

/**
 * Správca lokalizácie a jazykov. Podporuje angličtinu ako základný kódový jazyk,
 * slovencinu, češtinu a systémové nastavenie zariadenia. Zmena jazyka sa uplatní okamžite.
 */
object LanguageManager {

    var currentLanguage: GameLanguage = GameLanguage.SYSTEM

    /**
     * Zistí efektívny vybraný jazyk (ak je nastavený SYSTEM, riadi sa systémovým Jazykom zariadenia).
     */
    val effectiveLanguage: GameLanguage
        get() {
            if (currentLanguage != GameLanguage.SYSTEM) return currentLanguage
            val deviceLang = Locale.getDefault().language
            return when (deviceLang) {
                "sk" -> GameLanguage.SLOVAK
                "cs" -> GameLanguage.CZECH
                else -> GameLanguage.ENGLISH
            }
        }

    /**
     * Vráti preložený textový reťazec pre daný kľúč a zvolený jazyk.
     */
    fun getString(key: StringKey, vararg args: Any): String {
        val rawTemplate = when (effectiveLanguage) {
            GameLanguage.ENGLISH -> getEnglishString(key)
            GameLanguage.SLOVAK -> getSlovakString(key)
            GameLanguage.CZECH -> getCzechString(key)
            GameLanguage.SYSTEM -> getEnglishString(key)
        }

        return if (args.isNotEmpty()) {
            String.format(Locale.US, rawTemplate, *args)
        } else {
            rawTemplate
        }
    }

    private fun getEnglishString(key: StringKey): String {
        return when (key) {
            StringKey.LEVEL_BADGE -> "LVL %d"

            StringKey.MAIN_MENU_TITLE -> "TO SURVIVE VALHALLA"
            StringKey.START_GAME_BUTTON -> "START NEW GAME"
            StringKey.LEVEL_1_BUTTON -> "LEVEL 1"
            StringKey.TEST_GAME_BUTTON -> "TEST GAME"
            StringKey.EXIT_GAME_BUTTON -> "EXIT"

            StringKey.TEST_SETTINGS_BUTTON -> "TEST SETTINGS"
            StringKey.TEST_SETTINGS_TITLE -> "TEST SETTINGS"
            StringKey.TEST_SETTINGS_SUBTITLE -> "Tap enemies and attacks to toggle"
            StringKey.TEST_SETTINGS_REGULAR_LABEL -> "REGULAR ENEMIES"
            StringKey.TEST_SETTINGS_BOSSES_LABEL -> "BOSSES"
            StringKey.TEST_SETTINGS_WEAPONS_LABEL -> "ATTACKS & SPELLS"
            StringKey.CONFIRM_BUTTON -> "CONFIRM"

            StringKey.TEST_INFO_BUTTON -> "TEST INFO"
            StringKey.TEST_INFO_TITLE -> "TEST INFO"
            StringKey.TEST_INFO_ENEMIES_LABEL -> "ENEMIES (HP & DMG)"
            StringKey.TEST_INFO_BOSSES_LABEL -> "BOSSES (HP & DMG)"
            StringKey.TEST_INFO_WEAPONS_LABEL -> "PLAYER ATTACKS (LIVE STATS)"

            StringKey.PAUSE_TITLE -> "PAUSE"
            StringKey.PAUSE_SUBTITLE -> "Game is paused"
            StringKey.RESUME_BUTTON -> "RESUME"
            StringKey.SETTINGS_BUTTON -> "SETTINGS"
            StringKey.RESTART_BUTTON -> "RESTART"
            StringKey.MAIN_MENU_BUTTON -> "MAIN MENU"

            StringKey.RESTART_CONFIRM_TITLE -> "RESTART GAME?"
            StringKey.RESTART_CONFIRM_SUBTITLE -> "Are you sure you want to restart?"
            StringKey.MAIN_MENU_CONFIRM_TITLE -> "EXIT TO MAIN MENU?"
            StringKey.MAIN_MENU_CONFIRM_SUBTITLE -> "Are you sure you want to return to the main menu?"
            StringKey.YES_BUTTON -> "YES"
            StringKey.NO_BUTTON -> "NO"

            StringKey.SETTINGS_TITLE -> "SETTINGS"
            StringKey.LANGUAGE_LABEL -> "Language"
            StringKey.LANG_SYSTEM -> "System Default"
            StringKey.LANG_SLOVAK -> "Slovenčina"
            StringKey.LANG_CZECH -> "Čeština"
            StringKey.LANG_ENGLISH -> "English"
            StringKey.BACK_BUTTON -> "BACK"

            StringKey.GAME_OVER_TITLE -> "YOU FELL IN BATTLE"
            StringKey.SURVIVED_TIME -> "Survived: %s"
            StringKey.RETRY_BUTTON -> "RETRY"
            StringKey.VICTORY_TITLE -> "VICTORY!"
            StringKey.VICTORY_SUBTITLE -> "You defeated all waves!"
            StringKey.CLEANUP_BANNER -> "ELIMINATE REMAINING: %d"

            StringKey.LEVEL_UP_TITLE -> "LEVEL UP!"
            StringKey.LEVEL_UP_SUBTITLE -> "Choose an upgrade:"

            StringKey.HEAL_TITLE -> "Heal"
            StringKey.HEAL_DESC -> "Restores +30 HP (cannot exceed max health)."
            StringKey.HEAL_BADGE -> "HEALTH"

            StringKey.BOW_DAMAGE_TITLE -> "Damage Boost"
            StringKey.BOW_DAMAGE_DESC -> "Increases arrow damage by +1 HP (Current: %d HP)."

            StringKey.BOW_SPEED_TITLE -> "Faster Firing"
            StringKey.BOW_SPEED_DESC -> "Increases firing speed by +20%% (Current: %.1f/s)."

            StringKey.BOW_COUNT_TITLE -> "Multi-Shot"
            StringKey.BOW_COUNT_DESC -> "Fires +1 additional arrow per shot (Current: %d)."

            StringKey.BOW_PIERCE_TITLE -> "Piercing Arrow"
            StringKey.BOW_PIERCE_DESC -> "Arrow passes through +1 additional enemy (Current: %d)."

            StringKey.BOW_ARROW_SPEED_TITLE -> "Heavy Bowstring"
            StringKey.BOW_ARROW_SPEED_DESC -> "Increases arrow flight speed by +25%%."

            StringKey.BOW_CRIT_TITLE -> "Deadly Precision"
            StringKey.BOW_CRIT_DESC -> "Increases critical hit chance by +15%% (Current: %d%%)."

            StringKey.BOW_BURST_TITLE -> "Burst Volley"
            StringKey.BOW_BURST_DESC -> "Fires +1 additional volley in sequence (Current: %d)."

            StringKey.BOW_RICOCHET_TITLE -> "Ricochet Bounce"
            StringKey.BOW_RICOCHET_DESC -> "Arrow ricochets to the nearest enemy on hit (Current: %d)."

            StringKey.BOW_BADGE -> "BOW (%d/7)"

            StringKey.THROWING_AXE_DAMAGE_TITLE -> "Throwing Axe Damage"
            StringKey.THROWING_AXE_DAMAGE_DESC -> "Increases throwing axe damage by +1 HP (Current: %d HP)."

            StringKey.THROWING_AXE_SPEED_TITLE -> "Faster Throw"
            StringKey.THROWING_AXE_SPEED_DESC -> "Increases throwing axe throw rate by +25%% (Current: %.2f/s)."

            StringKey.THROWING_AXE_COUNT_TITLE -> "Multi-Throwing Axe"
            StringKey.THROWING_AXE_COUNT_DESC -> "Throws +1 additional throwing axe per attack (Current: %d)."

            StringKey.THROWING_AXE_DISTANCE_TITLE -> "Longer Flight"
            StringKey.THROWING_AXE_DISTANCE_DESC -> "Increases throwing axe flight distance by +25%%."

            StringKey.THROWING_AXE_CRIT_TITLE -> "Lethal Cleave"
            StringKey.THROWING_AXE_CRIT_DESC -> "Increases critical hit chance by +15%% (Current: %d%%)."

            StringKey.THROWING_AXE_BURST_TITLE -> "Throwing Axe Volley"
            StringKey.THROWING_AXE_BURST_DESC -> "Throws +1 additional throwing axe volley in sequence (Current: %d)."

            StringKey.THROWING_AXE_BADGE -> "THROWING AXE (%d/7)"

            StringKey.SWORD_DAMAGE_TITLE -> "Sword Damage Boost"
            StringKey.SWORD_DAMAGE_DESC -> "Increases sword damage by +1 HP (Current: %d HP)."

            StringKey.SWORD_SPEED_TITLE -> "Faster Slash"
            StringKey.SWORD_SPEED_DESC -> "Increases slash speed by +20%% (Current: %.2f/s)."

            StringKey.SWORD_RADIUS_TITLE -> "Longer Reach"
            StringKey.SWORD_RADIUS_DESC -> "Increases slash reach radius by +25%%."

            StringKey.SWORD_ARC_TITLE -> "Wider Arc"
            StringKey.SWORD_ARC_DESC -> "Widens slash arc angle by +20 degrees (Current: %d deg)."

            StringKey.SWORD_COUNT_TITLE -> "Multi-Slash"
            StringKey.SWORD_COUNT_DESC -> "Slashes in +1 additional direction (Current: %d)."

            StringKey.SWORD_CRIT_TITLE -> "Lethal Slash"
            StringKey.SWORD_CRIT_DESC -> "Increases critical hit chance by +15%% (Current: %d%%)."

            StringKey.SWORD_BURST_TITLE -> "Slash Volley"
            StringKey.SWORD_BURST_DESC -> "Executes +1 additional slash in sequence (Current: %d)."

            StringKey.SWORD_BADGE -> "SWORD (%d/7)"

            StringKey.FLAME_SPHERES_DAMAGE_TITLE -> "Flame Spheres Damage"
            StringKey.FLAME_SPHERES_DAMAGE_DESC -> "Increases flame sphere damage by +1 HP (Current: %d HP)."

            StringKey.FLAME_SPHERES_DURATION_TITLE -> "Longer Orbit"
            StringKey.FLAME_SPHERES_DURATION_DESC -> "Extends flame spheres active orbit duration by +1.5s (Current: %.1fs)."

            StringKey.FLAME_SPHERES_SPEED_TITLE -> "Shorter Cooldown"
            StringKey.FLAME_SPHERES_SPEED_DESC -> "Reduces cooldown pause between flame sphere orbits (Current: %.1fs)."

            StringKey.FLAME_SPHERES_COUNT_TITLE -> "More Spheres"
            StringKey.FLAME_SPHERES_COUNT_DESC -> "Spawns +1 additional flame sphere in orbit (Current: %d)."

            StringKey.FLAME_SPHERES_RADIUS_TITLE -> "Wider Orbit"
            StringKey.FLAME_SPHERES_RADIUS_DESC -> "Increases flame sphere orbit radius by +25%%."

            StringKey.FLAME_SPHERES_ROTATION_TITLE -> "Faster Orbit"
            StringKey.FLAME_SPHERES_ROTATION_DESC -> "Increases flame sphere rotation speed by +25%%."

            StringKey.FLAME_SPHERES_CRIT_TITLE -> "Lethal Flame"
            StringKey.FLAME_SPHERES_CRIT_DESC -> "Increases critical hit chance by +15%% (Current: %d%%)."

            StringKey.FLAME_SPHERES_BADGE -> "FLAME SPHERES (%d/7)"

            StringKey.MJOLNIR_DAMAGE_TITLE -> "Mjolnir Damage Boost"
            StringKey.MJOLNIR_DAMAGE_DESC -> "Increases Mjolnir damage by +1 HP (Current: %d HP)."

            StringKey.MJOLNIR_SPEED_TITLE -> "Faster Hammer Throw"
            StringKey.MJOLNIR_SPEED_DESC -> "Reduces cooldown between hammer throws (Current: %.1fs)."

            StringKey.MJOLNIR_DISTANCE_TITLE -> "Longer Flight"
            StringKey.MJOLNIR_DISTANCE_DESC -> "Increases Mjolnir max flight distance by +25%%."

            StringKey.MJOLNIR_COUNT_TITLE -> "Multi-Mjolnir"
            StringKey.MJOLNIR_COUNT_DESC -> "Throws +1 additional Mjolnir hammer per attack (Current: %d)."

            StringKey.MJOLNIR_FLYSPEED_TITLE -> "Heavy Fly Speed"
            StringKey.MJOLNIR_FLYSPEED_DESC -> "Increases Mjolnir flight speed by +25%%."

            StringKey.MJOLNIR_CRIT_TITLE -> "Thunder Crit"
            StringKey.MJOLNIR_CRIT_DESC -> "Increases critical hit chance by +15%% (Current: %d%%)."

            StringKey.MJOLNIR_BURST_TITLE -> "Hammer Volley"
            StringKey.MJOLNIR_BURST_DESC -> "Throws +1 additional hammer volley in sequence (Current: %d)."

            StringKey.MJOLNIR_BADGE -> "MJOLNIR (%d/7)"

            StringKey.FALLING_AXE_DAMAGE_TITLE -> "Falling Axe Damage"
            StringKey.FALLING_AXE_DAMAGE_DESC -> "Increases falling axe impact damage by +1 HP (Current: %d HP)."

            StringKey.FALLING_AXE_SPEED_TITLE -> "Faster Launch"
            StringKey.FALLING_AXE_SPEED_DESC -> "Reduces cooldown pause between falling axe launches (Current: %.1fs)."

            StringKey.FALLING_AXE_COUNT_TITLE -> "Multi-Falling Axe"
            StringKey.FALLING_AXE_COUNT_DESC -> "Launches +1 additional falling axe in an upward fan (Current: %d)."

            StringKey.FALLING_AXE_CRIT_TITLE -> "Lethal Drop"
            StringKey.FALLING_AXE_CRIT_DESC -> "Increases critical hit chance by +15%% (Current: %d%%)."

            StringKey.FALLING_AXE_BURST_TITLE -> "Axe Drop Volley"
            StringKey.FALLING_AXE_BURST_DESC -> "Launches +1 additional falling axe volley in sequence (Current: %d)."

            StringKey.FALLING_AXE_PIERCE_TITLE -> "Guillotine Penetration"
            StringKey.FALLING_AXE_PIERCE_DESC -> "Axe penetrates through +1 additional enemy on drop (Current: %d)."

            StringKey.FALLING_AXE_BADGE -> "FALLING AXE (%d/7)"

            StringKey.FIREBALL_DAMAGE_TITLE -> "Fireball Impact Damage"
            StringKey.FIREBALL_DAMAGE_DESC -> "Increases fireball impact damage by +1 HP (Current: %d HP)."

            StringKey.FIREBALL_SPEED_TITLE -> "Faster Cast Rate"
            StringKey.FIREBALL_SPEED_DESC -> "Reduces cooldown pause between fireball casts (Current: %.1fs)."

            StringKey.FIREBALL_COUNT_TITLE -> "Multi-Fireball"
            StringKey.FIREBALL_COUNT_DESC -> "Fires +1 additional fireball in a fan (Current: %d)."

            StringKey.FIREBALL_BURN_TITLE -> "Ignite Burn"
            StringKey.FIREBALL_BURN_DESC -> "Ignites enemies for 4s dealing 50%% fireball damage over time."

            StringKey.FIREBALL_FLYSPEED_TITLE -> "Fast Flight"
            StringKey.FIREBALL_FLYSPEED_DESC -> "Increases fireball flight speed by +25%%."

            StringKey.FIREBALL_CRIT_TITLE -> "Firestorm Crit"
            StringKey.FIREBALL_CRIT_DESC -> "Increases critical hit chance by +15%% (Current: %d%%)."

            StringKey.FIREBALL_BURST_TITLE -> "Fireball Volley"
            StringKey.FIREBALL_BURST_DESC -> "Fires +1 additional fireball volley in sequence (Current: %d)."

            StringKey.FIREBALL_BADGE -> "FIREBALL (%d/7)"

            StringKey.CHAIN_LIGHTNING_DAMAGE_TITLE -> "Lightning Damage"
            StringKey.CHAIN_LIGHTNING_DAMAGE_DESC -> "Increases primary lightning damage by +1 HP (Current: %d HP)."

            StringKey.CHAIN_LIGHTNING_SPEED_TITLE -> "Faster Cast Rate"
            StringKey.CHAIN_LIGHTNING_SPEED_DESC -> "Reduces cooldown pause between lightning strikes (Current: %.1fs)."

            StringKey.CHAIN_LIGHTNING_COUNT_TITLE -> "More Chain Jumps"
            StringKey.CHAIN_LIGHTNING_COUNT_DESC -> "Lightning chains to +1 additional nearby enemy (Current: %d)."

            StringKey.CHAIN_LIGHTNING_DECAY_TITLE -> "Lower Damage Decay"
            StringKey.CHAIN_LIGHTNING_DECAY_DESC -> "Reduces damage loss per chain jump (Current loss: %d%%)."

            StringKey.CHAIN_LIGHTNING_RADIUS_TITLE -> "Wider Chain Reach"
            StringKey.CHAIN_LIGHTNING_RADIUS_DESC -> "Increases chain jump radius between enemies by +25%%."

            StringKey.CHAIN_LIGHTNING_MULTICAST_TITLE -> "Lightning Multicast"
            StringKey.CHAIN_LIGHTNING_MULTICAST_DESC -> "Strikes +1 additional initial enemy target (Current: %d)."

            StringKey.CHAIN_LIGHTNING_CRIT_TITLE -> "Thunder Strike Crit"
            StringKey.CHAIN_LIGHTNING_CRIT_DESC -> "Increases critical hit chance by +15%% (Current: %d%%)."

            StringKey.CHAIN_LIGHTNING_BADGE -> "CHAIN LIGHTNING (%d/7)"

            StringKey.THUNDERSTRIKE_DAMAGE_TITLE -> "Sky Wrath"
            StringKey.THUNDERSTRIKE_DAMAGE_DESC -> "Increases sky lightning strike damage by +2 HP (Current: %d HP)."

            StringKey.THUNDERSTRIKE_SPEED_TITLE -> "Faster Storm"
            StringKey.THUNDERSTRIKE_SPEED_DESC -> "Shortens cooldown between sky lightning strikes (Current: %.1fs)."

            StringKey.THUNDERSTRIKE_COUNT_TITLE -> "Extra Sky Bolt"
            StringKey.THUNDERSTRIKE_COUNT_DESC -> "Calls down +1 additional lightning bolt per strike (Current: %d)."

            StringKey.THUNDERSTRIKE_RADIUS_TITLE -> "Thunder Shockwave"
            StringKey.THUNDERSTRIKE_RADIUS_DESC -> "Expands impact shockwave splash radius by +25%%."

            StringKey.THUNDERSTRIKE_CRIT_TITLE -> "Heavenly Precision"
            StringKey.THUNDERSTRIKE_CRIT_DESC -> "Increases critical strike chance (2x damage) by +15%% (Current: %d%%)."

            StringKey.THUNDERSTRIKE_BURST_TITLE -> "Storm Barrage"
            StringKey.THUNDERSTRIKE_BURST_DESC -> "Triggers +1 follow-up lightning volley in succession (Current: %d)."

            StringKey.THUNDERSTRIKE_BADGE -> "THUNDERSTRIKE (%d/7)"

            StringKey.NEW_WEAPON_BADGE -> "NEW WEAPON"

            StringKey.UNLOCK_THROWING_AXE_TITLE -> "Unlock: Throwing Axe"
            StringKey.UNLOCK_THROWING_AXE_DESC -> "Unlocks the Throwing Axe weapon that returns to the hero after flight."

            StringKey.UNLOCK_SWORD_TITLE -> "Unlock: Sword"
            StringKey.UNLOCK_SWORD_DESC -> "Unlocks the Sword weapon for close-range melee AOE slashes in an 85° arc."

            StringKey.UNLOCK_FLAME_SPHERES_TITLE -> "Unlock: Flame Spheres"
            StringKey.UNLOCK_FLAME_SPHERES_DESC -> "Unlocks the Flame Spheres weapon that orbits around the hero."

            StringKey.UNLOCK_MJOLNIR_TITLE -> "Unlock: Mjolnir"
            StringKey.UNLOCK_MJOLNIR_DESC -> "Unlocks Thor's Hammer Mjolnir to pierce through enemies in a line."

            StringKey.UNLOCK_FALLING_AXE_TITLE -> "Unlock: Falling Axe"
            StringKey.UNLOCK_FALLING_AXE_DESC -> "Unlocks the Falling Axe weapon that drops downwards with gravity."

            StringKey.UNLOCK_FIREBALL_TITLE -> "Unlock: Fireball"
            StringKey.UNLOCK_FIREBALL_DESC -> "Unlocks the Fireball spell that travels off-screen and ignites enemies."

            StringKey.UNLOCK_CHAIN_LIGHTNING_TITLE -> "Unlock: Chain Lightning"
            StringKey.UNLOCK_CHAIN_LIGHTNING_DESC -> "Unlocks the Chain Lightning spell that jumps between nearby enemies."

            StringKey.UNLOCK_THUNDERSTRIKE_TITLE -> "Unlock: Thunderstrike"
            StringKey.UNLOCK_THUNDERSTRIKE_DESC -> "Calls down a bolt of lightning from the sky onto a random enemy, favoring high-HP foes."

            StringKey.BUNDLE_UPGRADE_TITLE -> "3× Upgrade"
            StringKey.BUNDLE_EFFECT_DAMAGE -> "Damage +%d HP"
            StringKey.BUNDLE_EFFECT_SPEED -> "Attack Speed +%d%%"
            StringKey.BUNDLE_EFFECT_CRIT -> "Crit Chance +15%%"
            StringKey.BUNDLE_EFFECT_BURST -> "Burst +1 Volley"
            StringKey.BUNDLE_EFFECT_PIERCE -> "Pierce +1 Target"
            StringKey.BUNDLE_EFFECT_RICOCHET -> "Ricochet +1 Bounce"
            StringKey.BUNDLE_EFFECT_ARROWS -> "+1 Arrow"
            StringKey.BUNDLE_EFFECT_AXES -> "+1 Axe"
            StringKey.BUNDLE_EFFECT_HAMMERS -> "+1 Hammer"
            StringKey.BUNDLE_EFFECT_FIREBALLS -> "+1 Fireball"
            StringKey.BUNDLE_EFFECT_SPHERES -> "+1 Flame Sphere"
            StringKey.BUNDLE_EFFECT_SLASH_DIRS -> "+1 Slash Direction"
            StringKey.BUNDLE_EFFECT_STRIKES -> "+1 Sky Bolt"
            StringKey.BUNDLE_EFFECT_DISTANCE -> "Flight Range +25%%"
            StringKey.BUNDLE_EFFECT_REACH -> "Attack Radius +25%%"
            StringKey.BUNDLE_EFFECT_ARC -> "Slash Arc +20°"
            StringKey.BUNDLE_EFFECT_DURATION -> "Duration +1.5s"
            StringKey.BUNDLE_EFFECT_ROTATION -> "Orbit Speed +25%%"
            StringKey.BUNDLE_EFFECT_BURN -> "Ignite Burn (4s)"
            StringKey.BUNDLE_EFFECT_CHAINS -> "+1 Chain Jump"
            StringKey.BUNDLE_EFFECT_DECAY -> "Chain Power +10%%"
            StringKey.BUNDLE_EFFECT_MULTICAST -> "+1 Multicast Bolt"
        }
    }

    private fun getSlovakString(key: StringKey): String {
        return when (key) {
            StringKey.LEVEL_BADGE -> "LVL %d"

            StringKey.MAIN_MENU_TITLE -> "TO SURVIVE VALHALLA"
            StringKey.START_GAME_BUTTON -> "ZAČAŤ NOVÚ HRU"
            StringKey.LEVEL_1_BUTTON -> "LEVEL 1"
            StringKey.TEST_GAME_BUTTON -> "TEST HRA"
            StringKey.EXIT_GAME_BUTTON -> "UKONČIŤ"

            StringKey.TEST_SETTINGS_BUTTON -> "TEST SETTINGS"
            StringKey.TEST_SETTINGS_TITLE -> "TEST SETTINGS"
            StringKey.TEST_SETTINGS_SUBTITLE -> "Kliknutím zapneš alebo vypneš nepriateľov a útoky"
            StringKey.TEST_SETTINGS_REGULAR_LABEL -> "BEŽNÍ NEPRIATELIA"
            StringKey.TEST_SETTINGS_BOSSES_LABEL -> "BOSSOVIA"
            StringKey.TEST_SETTINGS_WEAPONS_LABEL -> "ÚTOKY A KÚZLA"
            StringKey.CONFIRM_BUTTON -> "POTVRDIŤ"

            StringKey.TEST_INFO_BUTTON -> "TEST INFO"
            StringKey.TEST_INFO_TITLE -> "TEST INFO"
            StringKey.TEST_INFO_ENEMIES_LABEL -> "NEPRIATELIA (HP & DMG)"
            StringKey.TEST_INFO_BOSSES_LABEL -> "BOSSOVIA (HP & DMG)"
            StringKey.TEST_INFO_WEAPONS_LABEL -> "ÚTOKY HRÁČA (AKTUÁLNE HODNOTY)"

            StringKey.PAUSE_TITLE -> "PAUZA"
            StringKey.PAUSE_SUBTITLE -> "Hra je pozastavená"
            StringKey.RESUME_BUTTON -> "POKRAČOVAŤ"
            StringKey.SETTINGS_BUTTON -> "NASTAVENIA"
            StringKey.RESTART_BUTTON -> "REŠTART"
            StringKey.MAIN_MENU_BUTTON -> "HLAVNÉ MENU"

            StringKey.RESTART_CONFIRM_TITLE -> "REŠTARTOVAŤ HRU?"
            StringKey.RESTART_CONFIRM_SUBTITLE -> "Naozaj chceš reštartovať hru?"
            StringKey.MAIN_MENU_CONFIRM_TITLE -> "UKONČIŤ DO MENU?"
            StringKey.MAIN_MENU_CONFIRM_SUBTITLE -> "Naozaj sa chceš vrátiť do hlavného menu?"
            StringKey.YES_BUTTON -> "ÁNO"
            StringKey.NO_BUTTON -> "NIE"

            StringKey.SETTINGS_TITLE -> "NASTAVENIA"
            StringKey.LANGUAGE_LABEL -> "Jazyk"
            StringKey.LANG_SYSTEM -> "Podľa systému"
            StringKey.LANG_SLOVAK -> "Slovenčina"
            StringKey.LANG_CZECH -> "Čeština"
            StringKey.LANG_ENGLISH -> "English"
            StringKey.BACK_BUTTON -> "SPÄŤ"

            StringKey.GAME_OVER_TITLE -> "PADOL SI V BOJI"
            StringKey.SURVIVED_TIME -> "Prežil si: %s"
            StringKey.RETRY_BUTTON -> "ZNOVA HRAŤ"
            StringKey.VICTORY_TITLE -> "VÍŤAZSTVO!"
            StringKey.VICTORY_SUBTITLE -> "Porazil si všetky vlny!"
            StringKey.CLEANUP_BANNER -> "DOZABÍJAJ ZVYŠNÝCH: %d"

            StringKey.LEVEL_UP_TITLE -> "NOVÁ ÚROVEŇ!"
            StringKey.LEVEL_UP_SUBTITLE -> "Vyber si jedno z vylepšení:"

            StringKey.HEAL_TITLE -> "Ozdravenie"
            StringKey.HEAL_DESC -> "Doplní +30 HP (nepresiahne maximálne zdravie hrdinu)."
            StringKey.HEAL_BADGE -> "ZDRAVIE"

            StringKey.BOW_DAMAGE_TITLE -> "Zvýšenie poškodenia"
            StringKey.BOW_DAMAGE_DESC -> "Zvýši poškodenie šípu o +1 HP (Aktuálne: %d HP)."

            StringKey.BOW_SPEED_TITLE -> "Rýchlejšia streľba"
            StringKey.BOW_SPEED_DESC -> "Zvýši kadenciu streľby o +20%% (Aktuálne: %.1f/s)."

            StringKey.BOW_COUNT_TITLE -> "Viac šípov naraz"
            StringKey.BOW_COUNT_DESC -> "Pridá +1 šíp pri každom výstrele (Aktuálne: %d)."

            StringKey.BOW_PIERCE_TITLE -> "Prierazný hrot"
            StringKey.BOW_PIERCE_DESC -> "Šíp prejde cez +1 ďalšieho nepriateľa za sebou (Aktuálne: %d)."

            StringKey.BOW_ARROW_SPEED_TITLE -> "Ťažká tetička"
            StringKey.BOW_ARROW_SPEED_DESC -> "Zvýši rýchlosť letu šípov o +25%%."

            StringKey.BOW_CRIT_TITLE -> "Smrtiaca presnosť"
            StringKey.BOW_CRIT_DESC -> "Zvýši šancu na kritický zásah (2x damage) o +15%% (Aktuálne: %d%%)."

            StringKey.BOW_BURST_TITLE -> "Séria výstrelov"
            StringKey.BOW_BURST_DESC -> "Vystrelí +1 ďalšiu dávku šípov tesne za sebou v sérii (Aktuálne: %d)."

            StringKey.BOW_RICOCHET_TITLE -> "Odraz od nepriateľov"
            StringKey.BOW_RICOCHET_DESC -> "Šíp sa po zásahu odrazí a zasiahne ďalšieho najbližšieho nepriateľa (Aktuálne: %d)."

            StringKey.BOW_BADGE -> "LUK (%d/7)"

            StringKey.THROWING_AXE_DAMAGE_TITLE -> "Poškodenie vrhacej sekery"
            StringKey.THROWING_AXE_DAMAGE_DESC -> "Zvýši poškodenie vrhacej sekery o +1 HP (Aktuálne: %d HP)."

            StringKey.THROWING_AXE_SPEED_TITLE -> "Rýchlejší vrh"
            StringKey.THROWING_AXE_SPEED_DESC -> "Zvýši rýchlosť vrhov vrhacej sekery o +25%% (Aktuálne: %.2f/s)."

            StringKey.THROWING_AXE_COUNT_TITLE -> "Viac vrhacích sekier naraz"
            StringKey.THROWING_AXE_COUNT_DESC -> "Pridá +1 vrhaciu sekeru pri každom vrhu (Aktuálne: %d)."

            StringKey.THROWING_AXE_DISTANCE_TITLE -> "Dlhší dolet"
            StringKey.THROWING_AXE_DISTANCE_DESC -> "Zvýši dolet vrhacej sekery pred návratom o +25%%."

            StringKey.THROWING_AXE_CRIT_TITLE -> "Smrtiaci pád"
            StringKey.THROWING_AXE_CRIT_DESC -> "Zvýši šancu na kritický zásah (2x damage) o +15%% (Aktuálne: %d%%)."

            StringKey.THROWING_AXE_BURST_TITLE -> "Séria vrhov"
            StringKey.THROWING_AXE_BURST_DESC -> "Vystrelí +1 ďalšiu sériu vrhacích sekier tesne za sebou (Aktuálne: %d)."

            StringKey.THROWING_AXE_BADGE -> "VRHACIA SEKERA (%d/7)"

            StringKey.SWORD_DAMAGE_TITLE -> "Poškodenie meča"
            StringKey.SWORD_DAMAGE_DESC -> "Zvýši poškodenie meča o +1 HP (Aktuálne: %d HP)."

            StringKey.SWORD_SPEED_TITLE -> "Rýchlejšie sekanie"
            StringKey.SWORD_SPEED_DESC -> "Zvýši kadenciu sekania o +20%% (Aktuálne: %.2f/s)."

            StringKey.SWORD_RADIUS_TITLE -> "Väčší dosah"
            StringKey.SWORD_RADIUS_DESC -> "Zvýši dosah/rádius seknutia o +25%%."

            StringKey.SWORD_ARC_TITLE -> "Širší uhol"
            StringKey.SWORD_ARC_DESC -> "Rozšíri uhol výseku o +20 stupňov (Aktuálne: %d stupňov)."

            StringKey.SWORD_COUNT_TITLE -> "Viac seknutí naraz"
            StringKey.SWORD_COUNT_DESC -> "Pridá +1 seknutie v inom smere (Aktuálne: %d)."

            StringKey.SWORD_CRIT_TITLE -> "Smrtiace seknutie"
            StringKey.SWORD_CRIT_DESC -> "Zvýši šancu na kritický zásah (2x damage) o +15%% (Aktuálne: %d%%)."

            StringKey.SWORD_BURST_TITLE -> "Séria seknutí"
            StringKey.SWORD_BURST_DESC -> "Vykoná +1 ďalšie seknutie tesne za sebou (Aktuálne: %d)."

            StringKey.SWORD_BADGE -> "MEČ (%d/7)"

            StringKey.FLAME_SPHERES_DAMAGE_TITLE -> "Poškodenie sfér"
            StringKey.FLAME_SPHERES_DAMAGE_DESC -> "Zvýši poškodenie plamennej sféry o +1 HP (Aktuálne: %d HP)."

            StringKey.FLAME_SPHERES_DURATION_TITLE -> "Dlhší orbit"
            StringKey.FLAME_SPHERES_DURATION_DESC -> "Predĺži trvanie plamenných sfér v orbite o +1.5s (Aktuálne: %.1fs)."

            StringKey.FLAME_SPHERES_SPEED_TITLE -> "Rýchlejší cooldown"
            StringKey.FLAME_SPHERES_SPEED_DESC -> "Skráti pauzu medzi vyvolaniami plamenného orbitu (Aktuálne: %.1fs)."

            StringKey.FLAME_SPHERES_COUNT_TITLE -> "Viac sfér v orbite"
            StringKey.FLAME_SPHERES_COUNT_DESC -> "Pridá +1 plamennú sféru do orbitu (Aktuálne: %d)."

            StringKey.FLAME_SPHERES_RADIUS_TITLE -> "Väčší polomer orbitu"
            StringKey.FLAME_SPHERES_RADIUS_DESC -> "Zvýši polomer rotácie sfér o +25%%."

            StringKey.FLAME_SPHERES_ROTATION_TITLE -> "Rýchlejšia rotácia"
            StringKey.FLAME_SPHERES_ROTATION_DESC -> "Zvýši rýchlosť točenia sfér okolo hrdinu o +25%%."

            StringKey.FLAME_SPHERES_CRIT_TITLE -> "Smrtiaci plameň"
            StringKey.FLAME_SPHERES_CRIT_DESC -> "Zvýši šancu na kritický zásah (2x damage) o +15%% (Aktuálne: %d%%)."

            StringKey.FLAME_SPHERES_BADGE -> "PLAMENNÉ SFÉRY (%d/7)"

            StringKey.MJOLNIR_DAMAGE_TITLE -> "Poškodenie Mjolniru"
            StringKey.MJOLNIR_DAMAGE_DESC -> "Zvýši poškodenie Mjolniru o +1 HP (Aktuálne: %d HP)."

            StringKey.MJOLNIR_SPEED_TITLE -> "Rýchlejší vrh"
            StringKey.MJOLNIR_SPEED_DESC -> "Skráti pauzu medzi vrhmi kladiva (Aktuálne: %.1fs)."

            StringKey.MJOLNIR_DISTANCE_TITLE -> "Dlhší dolet"
            StringKey.MJOLNIR_DISTANCE_DESC -> "Zvýši maximálny dolet Mjolniru o +25%%."

            StringKey.MJOLNIR_COUNT_TITLE -> "Viac kladív naraz"
            StringKey.MJOLNIR_COUNT_DESC -> "Pridá +1 Mjolnir pri každom vrhu (Aktuálne: %d)."

            StringKey.MJOLNIR_FLYSPEED_TITLE -> "Rýchlejší let"
            StringKey.MJOLNIR_FLYSPEED_DESC -> "Zvýši rýchlosť letu Mjolniru o +25%%."

            StringKey.MJOLNIR_CRIT_TITLE -> "Hromový úder"
            StringKey.MJOLNIR_CRIT_DESC -> "Zvýši šancu na kritický zásah (2x damage) o +15%% (Aktuálne: %d%%)."

            StringKey.MJOLNIR_BURST_TITLE -> "Séria vrhov"
            StringKey.MJOLNIR_BURST_DESC -> "Vystrelí +1 ďalšiu sériu kladív tesne za sebou (Aktuálne: %d)."

            StringKey.MJOLNIR_BADGE -> "MJOLNIR (%d/7)"

            StringKey.FALLING_AXE_DAMAGE_TITLE -> "Poškodenie padajúcej sekery"
            StringKey.FALLING_AXE_DAMAGE_DESC -> "Zvýši poškodenie padajúcej sekery pri dopade o +1 HP (Aktuálne: %d HP)."

            StringKey.FALLING_AXE_SPEED_TITLE -> "Rýchlejší vrh"
            StringKey.FALLING_AXE_SPEED_DESC -> "Skráti pauzu medzi vrhmi padajúcich sekier (Aktuálne: %.1fs)."

            StringKey.FALLING_AXE_COUNT_TITLE -> "Viac sekier naraz"
            StringKey.FALLING_AXE_COUNT_DESC -> "Vyhodí +1 ďalšiu padajúcu sekeru nahor (Aktuálne: %d)."

            StringKey.FALLING_AXE_CRIT_TITLE -> "Smrtiaci dopad"
            StringKey.FALLING_AXE_CRIT_DESC -> "Zvýši šancu na kritický zásah (2x damage) o +15%% (Aktuálne: %d%%)."

            StringKey.FALLING_AXE_BURST_TITLE -> "Séria vrhov"
            StringKey.FALLING_AXE_BURST_DESC -> "Vyhodí +1 ďalšiu sériu sekier tesne za sebou (Aktuálne: %d)."

            StringKey.FALLING_AXE_PIERCE_TITLE -> "Prierazný dopad"
            StringKey.FALLING_AXE_PIERCE_DESC -> "Sekera prejde cez +1 ďalšieho nepriateľa pri páde (Aktuálne: %d)."

            StringKey.FALLING_AXE_BADGE -> "PADAJÚCA SEKERA (%d/7)"

            StringKey.FIREBALL_DAMAGE_TITLE -> "Poškodenie ohnivej gule"
            StringKey.FIREBALL_DAMAGE_DESC -> "Zvýši poškodenie ohnivej gule pri dopade o +1 HP (Aktuálne: %d HP)."

            StringKey.FIREBALL_SPEED_TITLE -> "Rýchlejšie kúzlenie"
            StringKey.FIREBALL_SPEED_DESC -> "Skráti pauzu medzi výstrelmi ohnivých gulí (Aktuálne: %.1fs)."

            StringKey.FIREBALL_COUNT_TITLE -> "Viac ohnivých gulí naraz"
            StringKey.FIREBALL_COUNT_DESC -> "Vystrelí +1 ďalšiu ohnivú guľu vo vejári (Aktuálne: %d)."

            StringKey.FIREBALL_BURN_TITLE -> "Zapálenie nepriateľov"
            StringKey.FIREBALL_BURN_DESC -> "Zapáli zasiahnutejších nepriateľov na 4s (50%% poškodenia postupne)."

            StringKey.FIREBALL_FLYSPEED_TITLE -> "Rýchlejší let"
            StringKey.FIREBALL_FLYSPEED_DESC -> "Zvýši rýchlosť letu ohnivej gule o +25%%."

            StringKey.FIREBALL_CRIT_TITLE -> "Smrtiaci plameň"
            StringKey.FIREBALL_CRIT_DESC -> "Zvýši šancu na kritický zásah (2x damage) o +15%% (Aktuálne: %d%%)."

            StringKey.FIREBALL_BURST_TITLE -> "Séria výstrelov"
            StringKey.FIREBALL_BURST_DESC -> "Vystrelí +1 ďalšiu sériu gulí tesne za sebou (Aktuálne: %d)."

            StringKey.FIREBALL_BADGE -> "OHNIVÁ GUĽA (%d/7)"

            StringKey.CHAIN_LIGHTNING_DAMAGE_TITLE -> "Poškodenie blesku"
            StringKey.CHAIN_LIGHTNING_DAMAGE_DESC -> "Zvýši poškodenie primárneho blesku o +1 HP (Aktuálne: %d HP)."

            StringKey.CHAIN_LIGHTNING_SPEED_TITLE -> "Rýchlejšie kúzlenie"
            StringKey.CHAIN_LIGHTNING_SPEED_DESC -> "Skráti pauzu medzi bleskovými výbojmi (Aktuálne: %.1fs)."

            StringKey.CHAIN_LIGHTNING_COUNT_TITLE -> "Viac preskokov zreťazenia"
            StringKey.CHAIN_LIGHTNING_COUNT_DESC -> "Blesk preskočí na +1 ďalšieho nepriateľa v okolí (Aktuálne: %d)."

            StringKey.CHAIN_LIGHTNING_DECAY_TITLE -> "Menšia redukcia poškodenia"
            StringKey.CHAIN_LIGHTNING_DECAY_DESC -> "Zníži stratu poškodenia pri preskoku blesku (Aktuálna strata: %d%%)."

            StringKey.CHAIN_LIGHTNING_RADIUS_TITLE -> "Širší dosah zreťazenia"
            StringKey.CHAIN_LIGHTNING_RADIUS_DESC -> "Zvýši maximálny dosah preskoku blesku o +25%%."

            StringKey.CHAIN_LIGHTNING_MULTICAST_TITLE -> "Multicast blesku"
            StringKey.CHAIN_LIGHTNING_MULTICAST_DESC -> "Zasiahne +1 ďalší samostatný primárny cieľ (Aktuálne: %d)."

            StringKey.CHAIN_LIGHTNING_CRIT_TITLE -> "Hromový výboj"
            StringKey.CHAIN_LIGHTNING_CRIT_DESC -> "Zvýši šancu na kritický zásah (2x damage) o +15%% (Aktuálne: %d%%)."

            StringKey.CHAIN_LIGHTNING_BADGE -> "REŤAZOVÝ BLESK (%d/7)"

            StringKey.THUNDERSTRIKE_DAMAGE_TITLE -> "Hnev nebies"
            StringKey.THUNDERSTRIKE_DAMAGE_DESC -> "Zvýši poškodenie blesku z oblohy o +2 HP (Aktuálne: %d HP)."

            StringKey.THUNDERSTRIKE_SPEED_TITLE -> "Rýchlejšia búrka"
            StringKey.THUNDERSTRIKE_SPEED_DESC -> "Skráti cooldown medzi údermi blesku z oblohy (Aktuálne: %.1fs)."

            StringKey.THUNDERSTRIKE_COUNT_TITLE -> "Ďalší blesk z neba"
            StringKey.THUNDERSTRIKE_COUNT_DESC -> "Zavolá +1 ďalší blesk z oblohy pri jednom údere (Aktuálne: %d)."

            StringKey.THUNDERSTRIKE_RADIUS_TITLE -> "Hromová rázová vlna"
            StringKey.THUNDERSTRIKE_RADIUS_DESC -> "Rozšíri polomer tlakovej vlny pri dopade blesku o +25%%."

            StringKey.THUNDERSTRIKE_CRIT_TITLE -> "Nebeská presnosť"
            StringKey.THUNDERSTRIKE_CRIT_DESC -> "Zvýši šancu na kritický zásah (2x damage) o +15%% (Aktuálne: %d%%)."

            StringKey.THUNDERSTRIKE_BURST_TITLE -> "Búrková salva"
            StringKey.THUNDERSTRIKE_BURST_DESC -> "Spustí +1 následnú salvu bleskov z oblohy v sérii (Aktuálne: %d)."

            StringKey.THUNDERSTRIKE_BADGE -> "THUNDERSTRIKE (%d/7)"

            StringKey.NEW_WEAPON_BADGE -> "NOVÁ ZBRAŇ"

            StringKey.UNLOCK_THROWING_AXE_TITLE -> "Odomknúť: Vrhacia Sekera"
            StringKey.UNLOCK_THROWING_AXE_DESC -> "Odomkne novú zbraň Vrhacia Sekera, ktorá vrha rotujúcu sekeru s návratom k hrdinovi."

            StringKey.UNLOCK_SWORD_TITLE -> "Odomknúť: Meč"
            StringKey.UNLOCK_SWORD_DESC -> "Odomkne novú zbraň Meč pre plošné sekanie na blízko v 85° výseku."

            StringKey.UNLOCK_FLAME_SPHERES_TITLE -> "Odomknúť: Plamenné Sféry"
            StringKey.UNLOCK_FLAME_SPHERES_DESC -> "Odomkne novú zbraň Plamenné Sféry, ktoré krúžia v orbite okolo hrdinu."

            StringKey.UNLOCK_MJOLNIR_TITLE -> "Odomknúť: Mjolnir"
            StringKey.UNLOCK_MJOLNIR_DESC -> "Odomkne novú zbraň Thorovo Kladivo Mjolnir na prerážanie línie nepriateľov."

            StringKey.UNLOCK_FALLING_AXE_TITLE -> "Odomknúť: Padajúca Sekera"
            StringKey.UNLOCK_FALLING_AXE_DESC -> "Odomkne novú zbraň Padajúca Sekera, ktorá padá gravitáciou dole."

            StringKey.UNLOCK_FIREBALL_TITLE -> "Odomknúť: Ohnivá Guľa"
            StringKey.UNLOCK_FIREBALL_DESC -> "Odomkne kúzlo Ohnivá Guľa letiace cez celú obrazovku s možným zapálením."

            StringKey.UNLOCK_CHAIN_LIGHTNING_TITLE -> "Odomknúť: Reťazový Blesk"
            StringKey.UNLOCK_CHAIN_LIGHTNING_DESC -> "Odomkne kúzlo Reťazový Blesk preskakujúce medzi nepriateľmi v okolí."

            StringKey.UNLOCK_THUNDERSTRIKE_TITLE -> "Odomknúť: Thunderstrike"
            StringKey.UNLOCK_THUNDERSTRIKE_DESC -> "Zavolá blesk priamo z oblohy na náhodného nepriateľa s uprednostnením nepriateľov s vyšším HP."

            StringKey.BUNDLE_UPGRADE_TITLE -> "3× Vylepšenie"
            StringKey.BUNDLE_EFFECT_DAMAGE -> "Poškodenie +%d HP"
            StringKey.BUNDLE_EFFECT_SPEED -> "Rýchlosť útoku +%d%%"
            StringKey.BUNDLE_EFFECT_CRIT -> "Kritický zásah +15%%"
            StringKey.BUNDLE_EFFECT_BURST -> "Séria +1 dávka"
            StringKey.BUNDLE_EFFECT_PIERCE -> "Prieraznosť +1 cieľ"
            StringKey.BUNDLE_EFFECT_RICOCHET -> "Odraz +1 cieľ"
            StringKey.BUNDLE_EFFECT_ARROWS -> "+1 šíp naraz"
            StringKey.BUNDLE_EFFECT_AXES -> "+1 sekera naraz"
            StringKey.BUNDLE_EFFECT_HAMMERS -> "+1 kladivo naraz"
            StringKey.BUNDLE_EFFECT_FIREBALLS -> "+1 ohnivá guľa"
            StringKey.BUNDLE_EFFECT_SPHERES -> "+1 plamenná sféra"
            StringKey.BUNDLE_EFFECT_SLASH_DIRS -> "+1 smer seknutia"
            StringKey.BUNDLE_EFFECT_STRIKES -> "+1 blesk z oblohy"
            StringKey.BUNDLE_EFFECT_DISTANCE -> "Dolet +25%%"
            StringKey.BUNDLE_EFFECT_REACH -> "Dosah útoku +25%%"
            StringKey.BUNDLE_EFFECT_ARC -> "Šírka výseku +20°"
            StringKey.BUNDLE_EFFECT_DURATION -> "Trvanie +1.5 s"
            StringKey.BUNDLE_EFFECT_ROTATION -> "Rýchlosť rotácie +25%%"
            StringKey.BUNDLE_EFFECT_BURN -> "Zapálenie (4 s)"
            StringKey.BUNDLE_EFFECT_CHAINS -> "+1 preskok blesku"
            StringKey.BUNDLE_EFFECT_DECAY -> "Sila preskoku +10%%"
            StringKey.BUNDLE_EFFECT_MULTICAST -> "+1 ďalší blesk"
        }
    }

    private fun getCzechString(key: StringKey): String {
        return when (key) {
            StringKey.LEVEL_BADGE -> "LVL %d"

            StringKey.MAIN_MENU_TITLE -> "TO SURVIVE VALHALLA"
            StringKey.START_GAME_BUTTON -> "ZAČÍT NOVOU HRU"
            StringKey.LEVEL_1_BUTTON -> "LEVEL 1"
            StringKey.TEST_GAME_BUTTON -> "TEST HRA"
            StringKey.EXIT_GAME_BUTTON -> "UKONČIT"

            StringKey.TEST_SETTINGS_BUTTON -> "TEST SETTINGS"
            StringKey.TEST_SETTINGS_TITLE -> "TEST SETTINGS"
            StringKey.TEST_SETTINGS_SUBTITLE -> "Kliknutím zapneš nebo vypneš nepřátele a útoky"
            StringKey.TEST_SETTINGS_REGULAR_LABEL -> "BĚŽNÍ NEPŘÁTELÉ"
            StringKey.TEST_SETTINGS_BOSSES_LABEL -> "BOSSOVÉ"
            StringKey.TEST_SETTINGS_WEAPONS_LABEL -> "ÚTOKY A KOUZLA"
            StringKey.CONFIRM_BUTTON -> "POTVRDIT"

            StringKey.TEST_INFO_BUTTON -> "TEST INFO"
            StringKey.TEST_INFO_TITLE -> "TEST INFO"
            StringKey.TEST_INFO_ENEMIES_LABEL -> "NEPŘÁTELÉ (HP & DMG)"
            StringKey.TEST_INFO_BOSSES_LABEL -> "BOSSOVÉ (HP & DMG)"
            StringKey.TEST_INFO_WEAPONS_LABEL -> "ÚTOKY HRÁČE (AKTUÁLNÍ HODNOTY)"

            StringKey.PAUSE_TITLE -> "PAUZA"
            StringKey.PAUSE_SUBTITLE -> "Hra je pozastavena"
            StringKey.RESUME_BUTTON -> "POKRAČOVAT"
            StringKey.SETTINGS_BUTTON -> "NASTAVENÍ"
            StringKey.RESTART_BUTTON -> "RESTART"
            StringKey.MAIN_MENU_BUTTON -> "HLAVNÍ MENU"

            StringKey.RESTART_CONFIRM_TITLE -> "RESTARTOVAT HRU?"
            StringKey.RESTART_CONFIRM_SUBTITLE -> "Opravdu chceš restartovat hru?"
            StringKey.MAIN_MENU_CONFIRM_TITLE -> "UKONČIT DO MENU?"
            StringKey.MAIN_MENU_CONFIRM_SUBTITLE -> "Opravdu se chceš vrátit do hlavní nabídky?"
            StringKey.YES_BUTTON -> "ANO"
            StringKey.NO_BUTTON -> "NE"

            StringKey.SETTINGS_TITLE -> "NASTAVENÍ"
            StringKey.LANGUAGE_LABEL -> "Jazyk"
            StringKey.LANG_SYSTEM -> "Podle systému"
            StringKey.LANG_SLOVAK -> "Slovenčina"
            StringKey.LANG_CZECH -> "Čeština"
            StringKey.LANG_ENGLISH -> "English"
            StringKey.BACK_BUTTON -> "ZPĚT"

            StringKey.GAME_OVER_TITLE -> "PADL JSI V BOJI"
            StringKey.SURVIVED_TIME -> "Přežil jsi: %s"
            StringKey.RETRY_BUTTON -> "HRÁT ZNOVU"
            StringKey.VICTORY_TITLE -> "VÍTĚZSTVÍ!"
            StringKey.VICTORY_SUBTITLE -> "Porazil jsi všechny vlny!"
            StringKey.CLEANUP_BANNER -> "DOZABÍJEJ ZBÝVAJÍCÍ: %d"

            StringKey.LEVEL_UP_TITLE -> "NOVÁ ÚROVEŇ!"
            StringKey.LEVEL_UP_SUBTITLE -> "Vyber si jedno z vylepšení:"

            StringKey.HEAL_TITLE -> "Ozdravení"
            StringKey.HEAL_DESC -> "Doplní +30 HP (nepřesáhne maximální zdraví hrdiny)."
            StringKey.HEAL_BADGE -> "ZDRAVÍ"

            StringKey.BOW_DAMAGE_TITLE -> "Zvýšení poškození"
            StringKey.BOW_DAMAGE_DESC -> "Zvýší poškození šípu o +1 HP (Aktuálně: %d HP)."

            StringKey.BOW_SPEED_TITLE -> "Rychlejší střelba"
            StringKey.BOW_SPEED_DESC -> "Zvýší kadenci střelby o +20%% (Aktuálně: %.1f/s)."

            StringKey.BOW_COUNT_TITLE -> "Více šípů naráz"
            StringKey.BOW_COUNT_DESC -> "Přidá +1 šíp při každém výstřelu (Aktuálně: %d)."

            StringKey.BOW_PIERCE_TITLE -> "Průrazný hrot"
            StringKey.BOW_PIERCE_DESC -> "Šíp projde skrz +1 dalšího nepřítele za sebou (Aktuálně: %d)."

            StringKey.BOW_ARROW_SPEED_TITLE -> "Těžká tětiva"
            StringKey.BOW_ARROW_SPEED_DESC -> "Zvýší rychlost letu šípů o +25%%."

            StringKey.BOW_CRIT_TITLE -> "Smrtící přesnost"
            StringKey.BOW_CRIT_DESC -> "Zvýší šanci na kritický zásah (2x damage) o +15%% (Aktuálně: %d%%)."

            StringKey.BOW_BURST_TITLE -> "Série výstřelů"
            StringKey.BOW_BURST_DESC -> "Vystřelí +1 další dávku šípů těsně za sebou v sérii (Aktuálně: %d)."

            StringKey.BOW_RICOCHET_TITLE -> "Odraz od nepřátel"
            StringKey.BOW_RICOCHET_DESC -> "Šíp se po zásahu odrazí a zasáhne dalšího nejbližšího nepřítele (Aktuálně: %d)."

            StringKey.BOW_BADGE -> "LUK (%d/7)"

            StringKey.THROWING_AXE_DAMAGE_TITLE -> "Poškození vrhací sekery"
            StringKey.THROWING_AXE_DAMAGE_DESC -> "Zvýší poškození vrhací sekery o +1 HP (Aktuálně: %d HP)."

            StringKey.THROWING_AXE_SPEED_TITLE -> "Rychlejší vrh"
            StringKey.THROWING_AXE_SPEED_DESC -> "Zvýší rychlost vrhů vrhací sekery o +25%% (Aktuálně: %.2f/s)."

            StringKey.THROWING_AXE_COUNT_TITLE -> "Více vrhacích seker naráz"
            StringKey.THROWING_AXE_COUNT_DESC -> "Přidá +1 vrhací sekeru při každém vrhu (Aktuálně: %d)."

            StringKey.THROWING_AXE_DISTANCE_TITLE -> "Delší dolet"
            StringKey.THROWING_AXE_DISTANCE_DESC -> "Zvýší dolet vrhací sekery před návratem o +25%%."

            StringKey.THROWING_AXE_CRIT_TITLE -> "Smrtící pád"
            StringKey.THROWING_AXE_CRIT_DESC -> "Zvýší šanci na kritický zásah (2x damage) o +15%% (Aktuálně: %d%%)."

            StringKey.THROWING_AXE_BURST_TITLE -> "Série vrhů"
            StringKey.THROWING_AXE_BURST_DESC -> "Vystřelí +1 další sérii vrhacích seker těsně za sebou (Aktuálně: %d)."

            StringKey.THROWING_AXE_BADGE -> "VRHACÍ SEKERA (%d/7)"

            StringKey.SWORD_DAMAGE_TITLE -> "Poškození meče"
            StringKey.SWORD_DAMAGE_DESC -> "Zvýší poškození meče o +1 HP (Aktuálně: %d HP)."

            StringKey.SWORD_SPEED_TITLE -> "Rychlejší sekání"
            StringKey.SWORD_SPEED_DESC -> "Zvýší kadenci sekání o +20%% (Aktuálně: %.2f/s)."

            StringKey.SWORD_RADIUS_TITLE -> "Větší dosah"
            StringKey.SWORD_RADIUS_DESC -> "Zvýší dosah/rádius seknutí o +25%%."

            StringKey.SWORD_ARC_TITLE -> "Širší úhel"
            StringKey.SWORD_ARC_DESC -> "Rozšíří úhel výseku o +20 stupňů (Aktuálně: %d stupňů)."

            StringKey.SWORD_COUNT_TITLE -> "Více seknutí naráz"
            StringKey.SWORD_COUNT_DESC -> "Přidá +1 seknutí v jiném směru (Aktuálně: %d)."

            StringKey.SWORD_CRIT_TITLE -> "Smrtící seknutí"
            StringKey.SWORD_CRIT_DESC -> "Zvýší šanci na kritický zásah (2x damage) o +15%% (Aktuálně: %d%%)."

            StringKey.SWORD_BURST_TITLE -> "Série seknutí"
            StringKey.SWORD_BURST_DESC -> "Provede +1 další seknutí těsně za sebou (Aktuálně: %d)."

            StringKey.SWORD_BADGE -> "MEČ (%d/7)"

            StringKey.FLAME_SPHERES_DAMAGE_TITLE -> "Poškození koulí"
            StringKey.FLAME_SPHERES_DAMAGE_DESC -> "Zvýší poškození plamenné koule o +1 HP (Aktuálně: %d HP)."

            StringKey.FLAME_SPHERES_DURATION_TITLE -> "Delší orbit"
            StringKey.FLAME_SPHERES_DURATION_DESC -> "Prodlouží trvání plamenných koulí v orbitu o +1.5s (Aktuálně: %.1fs)."

            StringKey.FLAME_SPHERES_SPEED_TITLE -> "Rychlejší cooldown"
            StringKey.FLAME_SPHERES_SPEED_DESC -> "Zkrátí pauzu mezi vyvoláními plamenného orbitu (Aktuálně: %.1fs)."

            StringKey.FLAME_SPHERES_COUNT_TITLE -> "Více koulí v orbitu"
            StringKey.FLAME_SPHERES_COUNT_DESC -> "Přidá +1 plamennou kouli do orbitu (Aktuálně: %d)."

            StringKey.FLAME_SPHERES_RADIUS_TITLE -> "Větší poloměr orbitu"
            StringKey.FLAME_SPHERES_RADIUS_DESC -> "Zvýší poloměr rotace koulí o +25%%."

            StringKey.FLAME_SPHERES_ROTATION_TITLE -> "Rychlejší rotace"
            StringKey.FLAME_SPHERES_ROTATION_DESC -> "Zvýší rychlost točení koulí kolem hrdiny o +25%%."

            StringKey.FLAME_SPHERES_CRIT_TITLE -> "Smrtící plamen"
            StringKey.FLAME_SPHERES_CRIT_DESC -> "Zvýší šanci na kritický zásah (2x damage) o +15%% (Aktuálně: %d%%)."

            StringKey.FLAME_SPHERES_BADGE -> "PLAMENNÉ KOULE (%d/7)"

            StringKey.MJOLNIR_DAMAGE_TITLE -> "Poškození Mjolniru"
            StringKey.MJOLNIR_DAMAGE_DESC -> "Zvýší poškození Mjolniru o +1 HP (Aktuálně: %d HP)."

            StringKey.MJOLNIR_SPEED_TITLE -> "Rychlejší vrh"
            StringKey.MJOLNIR_SPEED_DESC -> "Zkrátí pauzu mezi vrhy kladiva (Aktuálně: %.1fs)."

            StringKey.MJOLNIR_DISTANCE_TITLE -> "Delší dolet"
            StringKey.MJOLNIR_DISTANCE_DESC -> "Zvýší maximální dolet Mjolniru o +25%%."

            StringKey.MJOLNIR_COUNT_TITLE -> "Více kladiv naráz"
            StringKey.MJOLNIR_COUNT_DESC -> "Přidá +1 Mjolnir při každém vrhu (Aktuálně: %d)."

            StringKey.MJOLNIR_FLYSPEED_TITLE -> "Rychlejší let"
            StringKey.MJOLNIR_FLYSPEED_DESC -> "Zvýší rychlost letu Mjolniru o +25%%."

            StringKey.MJOLNIR_CRIT_TITLE -> "Hromový úder"
            StringKey.MJOLNIR_CRIT_DESC -> "Zvýší šanci na kritický zásah (2x damage) o +15%% (Aktuálně: %d%%)."

            StringKey.MJOLNIR_BURST_TITLE -> "Série vrhů"
            StringKey.MJOLNIR_BURST_DESC -> "Vystřelí +1 další sérii kladiv těsně za sebou (Aktuálně: %d)."

            StringKey.MJOLNIR_BADGE -> "MJOLNIR (%d/7)"

            StringKey.FALLING_AXE_DAMAGE_TITLE -> "Poškození padající sekery"
            StringKey.FALLING_AXE_DAMAGE_DESC -> "Zvýší poškození padající sekery při dopadu o +1 HP (Aktuálně: %d HP)."

            StringKey.FALLING_AXE_SPEED_TITLE -> "Rychlejší vrh"
            StringKey.FALLING_AXE_SPEED_DESC -> "Zkrátí pauzu mezi vrhy padajících seker (Aktuálně: %.1fs)."

            StringKey.FALLING_AXE_COUNT_TITLE -> "Více seker naráz"
            StringKey.FALLING_AXE_COUNT_DESC -> "Vyhodí +1 další padající sekeru nahoru (Aktuálně: %d)."

            StringKey.FALLING_AXE_CRIT_TITLE -> "Smrtící dopad"
            StringKey.FALLING_AXE_CRIT_DESC -> "Zvýší šanci na kritický zásah (2x damage) o +15%% (Aktuálně: %d%%)."

            StringKey.FALLING_AXE_BURST_TITLE -> "Série vrhů"
            StringKey.FALLING_AXE_BURST_DESC -> "Vyhodí +1 další sérii seker těsně za sebou (Aktuálně: %d)."

            StringKey.FALLING_AXE_PIERCE_TITLE -> "Průrazný dopad"
            StringKey.FALLING_AXE_PIERCE_DESC -> "Sekera projde skrz +1 dalšího nepřítele při dopadu (Aktuálně: %d)."

            StringKey.FALLING_AXE_BADGE -> "PADAJÍCÍ SEKERA (%d/7)"

            StringKey.FIREBALL_DAMAGE_TITLE -> "Poškození ohnivé koule"
            StringKey.FIREBALL_DAMAGE_DESC -> "Zvýší poškození ohnivé koule při dopadu o +1 HP (Aktuálně: %d HP)."

            StringKey.FIREBALL_SPEED_TITLE -> "Rychlejší kouzlení"
            StringKey.FIREBALL_SPEED_DESC -> "Zkrátí pauzu mezi výstřely ohnivých koulí (Aktuálně: %.1fs)."

            StringKey.FIREBALL_COUNT_TITLE -> "Více ohnivých koulí naráz"
            StringKey.FIREBALL_COUNT_DESC -> "Vystřelí +1 další ohnivou kouli ve vějíři (Aktuálně: %d)."

            StringKey.FIREBALL_BURN_TITLE -> "Zapálení nepřátel"
            StringKey.FIREBALL_BURN_DESC -> "Zapálí zasažené nepřátele na 4s (50%% poškození postupně)."

            StringKey.FIREBALL_FLYSPEED_TITLE -> "Rychlejší let"
            StringKey.FIREBALL_FLYSPEED_DESC -> "Zvýší rychlost letu ohnivé koule o +25%%."

            StringKey.FIREBALL_CRIT_TITLE -> "Smrtící plamen"
            StringKey.FIREBALL_CRIT_DESC -> "Zvýší šanci na kritický zásah (2x damage) o +15%% (Aktuálně: %d%%)."

            StringKey.FIREBALL_BURST_TITLE -> "Série výstřelů"
            StringKey.FIREBALL_BURST_DESC -> "Vystřelí +1 další sérii koulí těsně za sebou (Aktuálně: %d)."

            StringKey.FIREBALL_BADGE -> "OHNIVÁ KOULE (%d/7)"

            StringKey.CHAIN_LIGHTNING_DAMAGE_TITLE -> "Poškození blesku"
            StringKey.CHAIN_LIGHTNING_DAMAGE_DESC -> "Zvýší poškození primárního blesku o +1 HP (Aktuálně: %d HP)."

            StringKey.CHAIN_LIGHTNING_SPEED_TITLE -> "Rychlejší kouzlení"
            StringKey.CHAIN_LIGHTNING_SPEED_DESC -> "Zkrátí pauzu mezi bleskovými výboji (Aktuálně: %.1fs)."

            StringKey.CHAIN_LIGHTNING_COUNT_TITLE -> "Více přeskoků řetězení"
            StringKey.CHAIN_LIGHTNING_COUNT_DESC -> "Blesk přeskočí na +1 dalšího nepřítele v okolí (Aktuálně: %d)."

            StringKey.CHAIN_LIGHTNING_DECAY_TITLE -> "Menší redukce poškození"
            StringKey.CHAIN_LIGHTNING_DECAY_DESC -> "Sníží ztrátu poškození při přeskoku blesku (Aktuální ztráta: %d%%)."

            StringKey.CHAIN_LIGHTNING_RADIUS_TITLE -> "Širší dosah řetězení"
            StringKey.CHAIN_LIGHTNING_RADIUS_DESC -> "Zvýší maximální dosah přeskoku blesku o +25%%."

            StringKey.CHAIN_LIGHTNING_MULTICAST_TITLE -> "Multicast blesku"
            StringKey.CHAIN_LIGHTNING_MULTICAST_DESC -> "Zasáhne +1 další samostatný primární cíl (Aktuálně: %d)."

            StringKey.CHAIN_LIGHTNING_CRIT_TITLE -> "Hromový výboj"
            StringKey.CHAIN_LIGHTNING_CRIT_DESC -> "Zvýší šanci na kritický zásah (2x damage) o +15%% (Aktuálně: %d%%)."

            StringKey.CHAIN_LIGHTNING_BADGE -> "ŘETĚZOVÝ BLESK (%d/7)"

            StringKey.THUNDERSTRIKE_DAMAGE_TITLE -> "Hněv nebes"
            StringKey.THUNDERSTRIKE_DAMAGE_DESC -> "Zvýší poškození blesku z oblohy o +2 HP (Aktuálně: %d HP)."

            StringKey.THUNDERSTRIKE_SPEED_TITLE -> "Rychlejší bouře"
            StringKey.THUNDERSTRIKE_SPEED_DESC -> "Zkrátí cooldown mezi údery blesku z oblohy (Aktuálně: %.1fs)."

            StringKey.THUNDERSTRIKE_COUNT_TITLE -> "Další blesk z nebe"
            StringKey.THUNDERSTRIKE_COUNT_DESC -> "Přivolá +1 další blesk z oblohy při jednom úderu (Aktuálně: %d)."

            StringKey.THUNDERSTRIKE_RADIUS_TITLE -> "Hromová rázová vlna"
            StringKey.THUNDERSTRIKE_RADIUS_DESC -> "Rozšíří poloměr tlakové vlny při dopadu blesku o +25%%."

            StringKey.THUNDERSTRIKE_CRIT_TITLE -> "Nebeská přesnost"
            StringKey.THUNDERSTRIKE_CRIT_DESC -> "Zvýší šanci na kritický zásah (2x damage) o +15%% (Aktuálně: %d%%)."

            StringKey.THUNDERSTRIKE_BURST_TITLE -> "Bouřková salva"
            StringKey.THUNDERSTRIKE_BURST_DESC -> "Spustí +1 následnou salvu blesků z oblohy v sérii (Aktuálně: %d)."

            StringKey.THUNDERSTRIKE_BADGE -> "THUNDERSTRIKE (%d/7)"

            StringKey.NEW_WEAPON_BADGE -> "NOVÁ ZBRAŇ"

            StringKey.UNLOCK_THROWING_AXE_TITLE -> "Odomknout: Vrhací Sekera"
            StringKey.UNLOCK_THROWING_AXE_DESC -> "Odomkne novou zbraň Vrhací Sekera, která vrhá rotující sekeru s návratem k hrdinovi."

            StringKey.UNLOCK_SWORD_TITLE -> "Odomknout: Meč"
            StringKey.UNLOCK_SWORD_DESC -> "Odomkne novou zbraň Meč pro plošné sekání na blízko v 85° výseku."

            StringKey.UNLOCK_FLAME_SPHERES_TITLE -> "Odomknout: Plamenné Koule"
            StringKey.UNLOCK_FLAME_SPHERES_DESC -> "Odomkne novou zbraň Plamenné Koule, které krouží v orbitu kolem hrdiny."

            StringKey.UNLOCK_MJOLNIR_TITLE -> "Odomknout: Mjolnir"
            StringKey.UNLOCK_MJOLNIR_DESC -> "Odomkne novou zbraň Thorovo Kladivo Mjolnir pro prorážení linie nepřátel."

            StringKey.UNLOCK_FALLING_AXE_TITLE -> "Odomknout: Padající Sekera"
            StringKey.UNLOCK_FALLING_AXE_DESC -> "Odomkne novou zbraň Padající Sekera, která padá gravitací dolů."

            StringKey.UNLOCK_FIREBALL_TITLE -> "Odomknout: Ohnivá Koule"
            StringKey.UNLOCK_FIREBALL_DESC -> "Odomkne kouzlo Ohnivá Koule letící přes celou obrazovku s možným zapálením."

            StringKey.UNLOCK_CHAIN_LIGHTNING_TITLE -> "Odomknout: Řetězový Blesk"
            StringKey.UNLOCK_CHAIN_LIGHTNING_DESC -> "Odomkne kouzlo Řetězový Blesk přesakující mezi nepřáteli v okolí."

            StringKey.UNLOCK_THUNDERSTRIKE_TITLE -> "Odomknout: Thunderstrike"
            StringKey.UNLOCK_THUNDERSTRIKE_DESC -> "Přivolá blesk přímo z oblohy na náhodného nepřítele s upřednostněním nepřátel s vyšším HP."

            StringKey.BUNDLE_UPGRADE_TITLE -> "3× Vylepšení"
            StringKey.BUNDLE_EFFECT_DAMAGE -> "Poškození +%d HP"
            StringKey.BUNDLE_EFFECT_SPEED -> "Rychlost útoku +%d%%"
            StringKey.BUNDLE_EFFECT_CRIT -> "Kritický zásah +15%%"
            StringKey.BUNDLE_EFFECT_BURST -> "Série +1 dávka"
            StringKey.BUNDLE_EFFECT_PIERCE -> "Průraznost +1 cíl"
            StringKey.BUNDLE_EFFECT_RICOCHET -> "Odraz +1 cíl"
            StringKey.BUNDLE_EFFECT_ARROWS -> "+1 šíp najednou"
            StringKey.BUNDLE_EFFECT_AXES -> "+1 sekera najednou"
            StringKey.BUNDLE_EFFECT_HAMMERS -> "+1 kladivo najednou"
            StringKey.BUNDLE_EFFECT_FIREBALLS -> "+1 ohnivá koule"
            StringKey.BUNDLE_EFFECT_SPHERES -> "+1 plamenná koule"
            StringKey.BUNDLE_EFFECT_SLASH_DIRS -> "+1 směr seknutí"
            StringKey.BUNDLE_EFFECT_STRIKES -> "+1 blesk z oblohy"
            StringKey.BUNDLE_EFFECT_DISTANCE -> "Dolet +25%%"
            StringKey.BUNDLE_EFFECT_REACH -> "Dosah útoku +25%%"
            StringKey.BUNDLE_EFFECT_ARC -> "Šířka výseku +20°"
            StringKey.BUNDLE_EFFECT_DURATION -> "Trvání +1.5 s"
            StringKey.BUNDLE_EFFECT_ROTATION -> "Rychlost rotace +25%%"
            StringKey.BUNDLE_EFFECT_BURN -> "Zapálení (4 s)"
            StringKey.BUNDLE_EFFECT_CHAINS -> "+1 přeskok blesku"
            StringKey.BUNDLE_EFFECT_DECAY -> "Síla přeskoku +10%%"
            StringKey.BUNDLE_EFFECT_MULTICAST -> "+1 další blesk"
        }
    }
}
