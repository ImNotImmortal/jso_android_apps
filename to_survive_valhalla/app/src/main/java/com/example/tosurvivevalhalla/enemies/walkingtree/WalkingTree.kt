package com.example.tosurvivevalhalla.enemies.walkingtree

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import com.example.tosurvivevalhalla.enemies.EnemyTypeConfig

/**
 * Nepriateľ - Walking Tree (Chodiaci strom / mŕtvy pník).
 * Definícia základných vlastností a správania konkrétneho nepriateľa.
 */
class WalkingTree(
    // Pozícia nepriateľa vo svete (X a Y súradnice)
    var x: Float = 0f,
    var y: Float = 0f,

    // Aktuálny a maximálny počet životov nepriateľa
    var hp: Int = 2,
    var maxHp: Int = hp,

    // Akcia spustená pri smrti nepriateľa (vypadnutie XP guličky na mieste smrti)
    private val onDied: (Float, Float) -> Unit = { _, _ -> }
) {
    // Rýchlosť chôdze nepriateľa k hrdinovi (140 px/s - hrdina s 520 px/s mu dokáže ľahko uniknúť)
    var speed: Float = 140f

    // Kolízny polomer tela nepriateľa (36 px pre zásah šípom a útok na hráča)
    var radius: Float = 36f

    // Poškodenie, ktoré nepriateľ udeľuje hrdinovi pri dotyku za sekundu (1.0 HP/s)
    var damagePerSecond: Float = 1.0f

    // Udáva, či je nepriateľ stále živý v hernom svete
    var isAlive: Boolean = true

    /**
     * Aktualizuje pohyb nepriateľa smerom k hrdinovi.
     * Ak je už pri hráčovi, udržiava si od neho tesný odstup.
     */
    fun update(deltaTime: Float, targetX: Float, targetY: Float, playerRadius: Float = 40f) {
        if (!isAlive) return

        val dx = targetX - x
        val dy = targetY - y
        val distance = sqrt(dx * dx + dy * dy)
        val minDistance = playerRadius + radius

        if (distance > minDistance) {
            val angle = atan2(dy, dx)
            x += cos(angle) * speed * deltaTime
            y += sin(angle) * speed * deltaTime
        } else if (distance > 0f) {
            val overlap = minDistance - distance
            val angle = atan2(dy, dx)
            x -= cos(angle) * overlap
            y -= sin(angle) * overlap
        }
    }

    /**
     * Udelenie poškodenia nepriateľovi.
     * Pri klesnutí HP na 0 nepriateľ umiera a vyvolá drop XP guličky.
     */
    fun takeDamage(amount: Int) {
        if (!isAlive) return
        hp -= amount
        if (hp <= 0) {
            hp = 0
            isAlive = false
            onDied(x, y)
        }
    }

    companion object {
        /**
         * Konfigurácia škálovania a spawn pravidiel pre WalkingTree.
         * Tento nepriateľ sa spawnuje od samotného začiatku hry (0s).
         */
        val Config = EnemyTypeConfig(
            typeId = "walking_tree",
            name = "Walking Tree",
            baseHp = 2,
            startTimeSeconds = 0f,
            spawnIntervalSeconds = 0.5f,
            warmupDurationSeconds = 20f,
            warmupSpawnQuantity = 2,
            targetSpawnQuantity = 5,
            endTimeSeconds = null,
            endPlayerLevel = null,
            maxTotalSpawns = null,
            speed = 140f,
            damagePerSecond = 1.0f,
            radius = 36f
        )
    }
}

// Typový alias pre spätnú kompatibilitu s existujúcimi rozhraniami
typealias Enemy = WalkingTree
