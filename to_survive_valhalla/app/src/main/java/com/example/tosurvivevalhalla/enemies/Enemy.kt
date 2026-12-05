package com.example.tosurvivevalhalla.enemies

import com.example.tosurvivevalhalla.player.Player
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Spoločná základná trieda pre všetkých nepriateľov v hre.
 */
open class Enemy(
    val typeId: String,

    // Pozícia nepriateľa vo svete (X a Y súradnice)
    var x: Float = 0f,
    var y: Float = 0f,

    // Aktuálny a maximálny počet životov nepriateľa
    var hp: Int = 2,
    var maxHp: Int = hp,

    // Akcia spustená pri smrti nepriateľa (vypadnutie XP guličky na mieste smrti)
    private val onDied: (Float, Float) -> Unit = { _, _ -> }
) {
    // Rýchlosť chôdze nepriateľa k hrdinovi
    var speed: Float = 140f

    // Kolízny polomer tela nepriateľa
    var radius: Float = 36f

    // Poškodenie pri jednom útoku na hrdinu
    var attackDamage: Float = 1.0f
    var damagePerSecond: Float
        get() = attackDamage
        set(value) { attackDamage = value }

    // Šanca na kritický útok (napr. 0.10f = 10% šanca na 2x poškodenie)
    var critChance: Float = 0f

    // Trvanie pauzy pred prvým útokom po nadviazaní dotyku s hráčom (0.0s = okamžitý útok)
    var initialAttackDelay: Float = 0.0f

    // Trvanie pauzy (cooldownu) medzi ďalšími opakovanými útokmi monštra v sekundách (1.0s)
    var attackCooldownDuration: Float = 1.0f

    // Odpočet časovača pre útok
    var attackCooldownTimer: Float = 0f

    // Sledovanie, či bol nepriateľ v dotyku s hráčom
    var isTouchingPlayer: Boolean = false

    // Smer otočenia nepriateľa pre vykreslenie spritu (predvolene doprava)
    var isFacingRight: Boolean = true

    // Časovač fázy animácie pohybu (náhodný štart aby svorka nebežala synchronizovane)
    var animTime: Float = Random.nextFloat() * 6.2831855f

    // Udáva, či sa nepriateľ aktuálne pohybuje k hráčovi
    var isMoving: Boolean = false

    // Udáva, či je monštro pripravené zaútočiť na hráča
    val canAttack: Boolean get() = isAlive && attackCooldownTimer <= 0f

    // Udáva, či je nepriateľ stále živý v hernom svete
    var isAlive: Boolean = true

    /**
     * Vykoná útok na hrdinu a reštartuje časovač cooldownu pre nasledujúce útoky.
     * Ak má nepriateľ nastavenú critChance, má šancu na kritický zásah (2x poškodenie).
     */
    open fun performAttack(player: Player) {
        if (!canAttack) return
        val isCrit = critChance > 0f && Random.nextFloat() < critChance
        val finalDamage = if (isCrit) attackDamage * 2f else attackDamage
        player.takeDamage(finalDamage)
        attackCooldownTimer = attackCooldownDuration
    }

    /**
     * Spustené pri nadviazaní dotyku s hráčom.
     */
    fun onStartTouchPlayer() {
        if (!isTouchingPlayer) {
            isTouchingPlayer = true
            if (attackCooldownTimer < initialAttackDelay) {
                attackCooldownTimer = initialAttackDelay
            }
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
    open fun update(deltaTime: Float, targetX: Float, targetY: Float, playerRadius: Float = 40f) {
        if (!isAlive) return

        if (attackCooldownTimer > 0f) {
            attackCooldownTimer = (attackCooldownTimer - deltaTime).coerceAtLeast(0f)
        }

        val dx = targetX - x
        val dy = targetY - y
        if (dx > 1f) {
            isFacingRight = true
        } else if (dx < -1f) {
            isFacingRight = false
        }

        val distance = sqrt(dx * dx + dy * dy)
        val minDistance = playerRadius + radius

        if (distance > minDistance) {
            isMoving = true
            val angle = atan2(dy, dx)
            x += cos(angle) * speed * deltaTime
            y += sin(angle) * speed * deltaTime
            animTime += deltaTime * (speed / 20.5f)
        } else {
            isMoving = false
            animTime += deltaTime * 3.0f
            if (distance > 0f) {
                val overlap = minDistance - distance
                val angle = atan2(dy, dx)
                x -= cos(angle) * overlap
                y -= sin(angle) * overlap
            }
        }
    }

    /**
     * Udelenie poškodenia nepriateľovi.
     * Pri klesnutí HP na 0 nepriateľ umiera a vyvolá drop XP guličky.
     */
    open fun takeDamage(amount: Int) {
        if (!isAlive) return
        hp -= amount
        if (hp <= 0) {
            hp = 0
            isAlive = false
            onDied(x, y)
        }
    }
}
