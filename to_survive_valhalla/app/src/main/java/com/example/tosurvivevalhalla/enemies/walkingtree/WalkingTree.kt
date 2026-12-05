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

    // Poškodenie pri jednom útoku na hrdinu (1.0 HP za útok)
    var attackDamage: Float = 1.0f
    var damagePerSecond: Float get() = attackDamage; set(value) { attackDamage = value }

    // Trvanie pauzy pred prvým útokom po nadviazaní dotyku s hráčom (0.5s)
    var initialAttackDelay: Float = 0.5f

    // Trvanie pauzy (cooldownu) medzi ďalšími opakovanými útokmi monštra v sekundách (1.0s)
    var attackCooldownDuration: Float = 1.0f

    // Odpočet časovača pre útok
    var attackCooldownTimer: Float = 0f

    // Sledovanie, či bol nepriateľ v dotyku s hráčom
    var isTouchingPlayer: Boolean = false

    // Udáva, či je monštro pripravené zaútočiť na hráča
    val canAttack: Boolean get() = isAlive && attackCooldownTimer <= 0f

    // Udáva, či je nepriateľ stále živý v hernom svete
    var isAlive: Boolean = true

    /**
     * Vykoná útok na hrdinu a reštartuje časovač cooldownu pre nasledujúce útoky.
     */
    fun performAttack(player: com.example.tosurvivevalhalla.player.Player) {
        if (!canAttack) return
        player.takeDamage(attackDamage)
        attackCooldownTimer = attackCooldownDuration
    }

    /**
     * Spustené pri nadviazaní dotyku s hráčom. Nastaví časovač prvého útoku na 0.5s.
     */
    fun onStartTouchPlayer() {
        if (!isTouchingPlayer) {
            isTouchingPlayer = true
            attackCooldownTimer = initialAttackDelay
        }
    }

    /**
     * Spustené keď nepriateľ stratí dotyk s hráčom.
     */
    fun onStopTouchPlayer() {
        isTouchingPlayer = false
    }

    /**
     * Aktualizuje pohyb nepriateľa smerom k hrdinovi a odčítava časovač cooldownu útoku.
     * Ak je už pri hráčovi, udržiava si od neho tesný odstup.
     */
    fun update(deltaTime: Float, targetX: Float, targetY: Float, playerRadius: Float = 40f) {
        if (!isAlive) return

        if (attackCooldownTimer > 0f) {
            attackCooldownTimer = (attackCooldownTimer - deltaTime).coerceAtLeast(0f)
        }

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
