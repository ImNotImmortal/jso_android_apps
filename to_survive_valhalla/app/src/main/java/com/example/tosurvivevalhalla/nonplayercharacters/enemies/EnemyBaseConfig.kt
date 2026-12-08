package com.example.tosurvivevalhalla.nonplayercharacters.enemies

/**
 * Základná definícia vlastností nepriateľa uchovávaná v jeho vlastnom kódovom súbore.
 * Definuje inherentné štatistiky nepriateľa (HP, rýchlosť, poškodenie, polomer),
 * ktoré nie sú viazané na žiadny konkrétny level ani vlnový harmonogram.
 */
data class EnemyBaseConfig(
    val typeId: String,
    val name: String,
    val isBoss: Boolean = false,
    val baseHp: Int,
    val baseSpeed: Float = 140f,
    val baseDamagePerSecond: Float = 1.0f,
    val baseCritChance: Float = 0f,
    val baseRadius: Float = 36f,
    val initialAttackDelay: Float = 0.0f,
    val attackCooldownDuration: Float = 1.0f,

    // Voliteľné odvodenie základného HP z iného typu nepriateľa (napr. Boss = 15x bežný nepriateľ)
    val hpScaleSourceTypeId: String? = null,
    val hpScaleMultiplier: Int = 1
)
