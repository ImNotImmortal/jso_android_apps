package com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrraider

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyBaseConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeConfig

/**
 * Bežný nepriateľ — **Draugr Bojovník** (*Draugr Raider*).
 * Nemŕtvy vikingský nájazdník s prasknutým okrúhlym štítom, zhrdzavenou bradatou sekerou
 * a bledomodrými očami.
 * - Základné HP: `6`.
 * - Základná rýchlosť: `175 px/s`.
 * - Kolízny polomer: `38 px`.
 * - Kontaktné poškodenie: `2.0 HP` za útok s `10 %` šancou na kritický zásah (2× poškodenie).
 */
class DraugrRaider(
    x: Float = 0f,
    y: Float = 0f,
    hp: Int = BASE_CONFIG.baseHp,
    maxHp: Int = hp,
    onDied: (Float, Float) -> Unit = { _, _ -> }
) : Enemy(
    typeId = BASE_CONFIG.typeId,
    x = x,
    y = y,
    hp = hp,
    maxHp = maxHp,
    onDied = onDied
) {
    init {
        name = BASE_CONFIG.name
        speed = BASE_CONFIG.baseSpeed
        radius = BASE_CONFIG.baseRadius
        attackDamage = BASE_CONFIG.baseDamagePerSecond
        critChance = BASE_CONFIG.baseCritChance
        attackCooldownDuration = BASE_CONFIG.attackCooldownDuration
    }

    companion object {
        const val BASE_HP: Int = 6
        const val BASE_SPEED: Float = 175f
        const val BASE_RADIUS: Float = 38f
        const val BASE_ATTACK_DAMAGE: Float = 2.0f
        const val BASE_CRIT_CHANCE: Float = 0.10f
        const val ATTACK_COOLDOWN_SECONDS: Float = 1.0f

        /**
         * Základná definícia vlastností nepriateľa Draugr Bojovník.
         */
        val BASE_CONFIG = EnemyBaseConfig(
            typeId = "draugr_raider",
            name = "Draugr Bojovník",
            baseHp = BASE_HP,
            baseSpeed = BASE_SPEED,
            baseDamagePerSecond = BASE_ATTACK_DAMAGE,
            baseCritChance = BASE_CRIT_CHANCE,
            baseRadius = BASE_RADIUS,
            attackCooldownDuration = ATTACK_COOLDOWN_SECONDS
        )

        /**
         * Predvolená konfigurácia spawnovania pre survival režim.
         */
        val Config = EnemyTypeConfig(
            baseConfig = BASE_CONFIG,
            spawnIntervalSeconds = 0.5f,
            warmupDurationSeconds = 20f,
            warmupSpawnQuantity = 2,
            targetSpawnQuantity = 5,
            maxActiveCount = 15
        )
    }
}
