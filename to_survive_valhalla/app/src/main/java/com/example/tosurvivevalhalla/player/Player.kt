package com.example.tosurvivevalhalla.player

import kotlin.math.sqrt

/**
 * Hlavná postava (Vikingský bojovník) ovládaná hráčom.
 * Udržiava životy (HP), skúsenosti (XP), úroveň (Level), rýchlosť behu a fyzické rozmery pre kolízie.
 */
class Player(
    // Pozícia hrdinu v kvázi nekonečnom svete (vo svetových súradniciach X a Y)
    var x: Float = 0f,
    var y: Float = 0f
) {
    companion object {
        const val BASE_HP_REGEN_PER_SECOND: Float = 0.25f
    }

    // Maximálne zdravie postavy. Ak klesne na 0, hra končí (Game Over).
    var maxHp: Float = 100f

    // Aktuálny stav zdravia postavy (ubúda pri dotyku s nepriateľmi).
    var hp: Float = 100f

    // Základná regenerácia zdravia hráča za sekundu (0.25 HP/s v základe).
    var hpRegenPerSecond: Float = BASE_HP_REGEN_PER_SECOND

    // Udáva, či je hrdina mrtvý (žiadne HP = koniec hry).
    val isDead: Boolean get() = hp <= 0f

    // --- Skúsenosti a Úroveň (Progression) ---
    // Počet nasobraných skúseností na aktuálnej úrovni.
    var xp: Int = 0

    // Aktuálna úroveň (Level) hrdinu. Vyššia úroveň umožňuje získavať vylepšenia.
    var level: Int = 1

    // Koľko XP bodov hrdina potrebuje na dosiahnutie ďalšej úrovne.
    var xpToNextLevel: Int = 5

    // Počet neotvorených okien vylepšení pri rýchlom získaní viacerých úrovní naraz.
    var pendingLevelUps: Int = 0

    // --- Pohyb a Fyzika ---
    // Maximálna rýchlosť behu hrdinu (350 px/s = určuje, ako rýchlo postava prebieha svetom).
    var maxSpeed: Float = 350f

    // Dočasné spomalenie hráča (napr. po nabratí bossom Jotunn Aurochs: -50 px/s na 3 s)
    var slowRemainingSeconds: Float = 0f
    var slowSpeedReduction: Float = 0f

    val isSlowed: Boolean
        get() = slowRemainingSeconds > 0f && slowSpeedReduction > 0f

    val effectiveMaxSpeed: Float
        get() = (maxSpeed - if (isSlowed) slowSpeedReduction else 0f).coerceAtLeast(40f)

    // Aktuálna okamžitá rýchlosť v osi X (zabezpečuje plynulé zrýchlenie a dobeh).
    var currentVelX: Float = 0f

    // Aktuálna okamžitá rýchlosť v osi Y (zabezpečuje plynulé zrýchlenie a dobeh).
    var currentVelY: Float = 0f

    // Dočasné odhodenie hráča (napr. po Náraze štítom bossa Dread Jarl)
    var knockbackVelX: Float = 0f
    var knockbackVelY: Float = 0f
    var knockbackRemainingSeconds: Float = 0f

    val isKnockedBack: Boolean
        get() = knockbackRemainingSeconds > 0f

    // Zásahový polomer postavy (veľkosť tela pre dotyk s nepriateľmi a zber XP guličiek).
    var radius: Float = 40f

    // --- Vzhľad a Animácia ---
    // Smer pohľadu postavy (true = vpravo, false = vľavo) pre správne otočenie spritu.
    var isFacingRight: Boolean = true

    // Udáva, či sa postava aktuálne pohybuje (používa sa na spustenie animácie chôdze).
    var isMoving: Boolean = false

    // Časovač fázy animácie pohybu / dýchania vikingského lukostrelca.
    var animTime: Float = 0f

    /**
     * Udelí hráčovi poškodenie (uberie zo zdravia HP).
     */
    fun takeDamage(amount: Float) {
        if (isDead) return
        hp = (hp - amount).coerceAtLeast(0f)
    }

    /**
     * Aplikuje alebo obnoví dočasné spomalenie pohybu hráča (o [speedReduction] px/s na [durationSeconds] s).
     */
    fun applySlow(durationSeconds: Float, speedReduction: Float) {
        if (isDead || durationSeconds <= 0f || speedReduction <= 0f) return
        if (slowRemainingSeconds <= 0f || speedReduction >= slowSpeedReduction) {
            slowSpeedReduction = speedReduction
        }
        slowRemainingSeconds = maxOf(slowRemainingSeconds, durationSeconds)
    }

    /**
     * Aplikuje krátke plynulé odhodenie hráča v zadanom smere o vzdialenosť [distance] počas [durationSeconds].
     */
    fun applyKnockback(dirX: Float, dirY: Float, distance: Float, durationSeconds: Float = 0.18f) {
        if (isDead || distance <= 0f) return
        val len = sqrt(dirX * dirX + dirY * dirY)
        if (len <= 0.0001f) return
        val nx = dirX / len
        val ny = dirY / len
        if (durationSeconds <= 0f) {
            x += nx * distance
            y += ny * distance
            return
        }
        knockbackVelX = nx * (distance / durationSeconds)
        knockbackVelY = ny * (distance / durationSeconds)
        knockbackRemainingSeconds = durationSeconds
    }

    /**
     * Doplní zdravie hrdinovi o stanovenú hodnotu, nepresiahne maximálne zdravie maxHp.
     */
    fun heal(amount: Float) {
        if (isDead) return
        hp = (hp + amount).coerceAtMost(maxHp)
    }

    /**
     * Pridá hráčovi skúsenosti. Pri dosiahnutí požadovaného množstva zvýši Level
     * a automaticky navýši požiadavku na ďalšiu úroveň o +5 XP a pridá otváranie modalu vylepšení.
     */
    fun addXp(amount: Int) {
        xp += amount
        while (xp >= xpToNextLevel) {
            xp -= xpToNextLevel
            level += 1
            pendingLevelUps += 1 // Pri postupe na novú úroveň otvoríme modal s výberom vylepšení
            xpToNextLevel += 5 // Každá nová úroveň vyžaduje o 5 XP viac
        }
    }

    /**
     * Okamžite zvýši úroveň hrdinu o 1 celý level bez ohľadu na jeho aktuálnu úroveň.
     * Zachová doterajší progres XP v rámci baru a pridá otváranie modalu vylepšení.
     */
    fun addFullLevel() {
        level += 1
        pendingLevelUps += 1
        xpToNextLevel += 5
    }

    /**
     * Reštartuje stav hrdinu na začiatok novej hry (plné HP, level 1, nulové XP a stred sveta).
     */
    fun reset() {
        x = 0f
        y = 0f
        hp = maxHp
        hpRegenPerSecond = BASE_HP_REGEN_PER_SECOND
        xp = 0
        level = 1
        xpToNextLevel = 5
        pendingLevelUps = 0
        slowRemainingSeconds = 0f
        slowSpeedReduction = 0f
        knockbackVelX = 0f
        knockbackVelY = 0f
        knockbackRemainingSeconds = 0f
        currentVelX = 0f
        currentVelY = 0f
        isFacingRight = true
        isMoving = false
        animTime = 0f
    }

    /**
     * Aktualizuje pohyb hrdinu na základe vstupu z joysticku, pasívnu regeneráciu zdravia
     * a dočasné efekty (napr. spomalenie).
     */
    fun update(deltaTime: Float, inputX: Float, inputY: Float) {
        // Plynulá regenerácia zdravia (0.25 HP/s v základe), kým je hrdina nažive
        if (!isDead && hpRegenPerSecond > 0f && hp < maxHp) {
            heal(hpRegenPerSecond * deltaTime)
        }

        if (slowRemainingSeconds > 0f) {
            slowRemainingSeconds = (slowRemainingSeconds - deltaTime).coerceAtLeast(0f)
            if (slowRemainingSeconds <= 0f) {
                slowSpeedReduction = 0f
            }
        }

        val inputMagnitude = sqrt(inputX * inputX + inputY * inputY)

        if (inputMagnitude > 0.05f) {
            isMoving = true

            val currentMaxSpeed = effectiveMaxSpeed
            val targetVelX = inputX * currentMaxSpeed
            val targetVelY = inputY * currentMaxSpeed

            // Zrýchlenie hrdinu smerom k cieľovej rýchlosti joysticku
            val accel = 60f
            val factor = (accel * deltaTime).coerceAtMost(1f)
            currentVelX += (targetVelX - currentVelX) * factor
            currentVelY += (targetVelY - currentVelY) * factor

            // Nastavenie smeru otočenia postavy
            if (inputX > 0.05f) {
                isFacingRight = true
            } else if (inputX < -0.05f) {
                isFacingRight = false
            }
        } else {
            isMoving = false

            // Postupné spomalenie (dobeh) po pustení joysticku
            val decel = 60f
            val factor = (decel * deltaTime).coerceAtMost(1f)
            currentVelX += (0f - currentVelX) * factor
            currentVelY += (0f - currentVelY) * factor

            if (sqrt(currentVelX * currentVelX + currentVelY * currentVelY) < 5f) {
                currentVelX = 0f
                currentVelY = 0f
            }
        }

        // Aktualizácia pozície hrdinu vo svete (+ prípadné odhodenie)
        x += currentVelX * deltaTime
        y += currentVelY * deltaTime

        if (knockbackRemainingSeconds > 0f) {
            val kbStep = minOf(deltaTime, knockbackRemainingSeconds)
            x += knockbackVelX * kbStep
            y += knockbackVelY * kbStep
            knockbackRemainingSeconds = (knockbackRemainingSeconds - deltaTime).coerceAtLeast(0f)
            if (knockbackRemainingSeconds <= 0f) {
                knockbackVelX = 0f
                knockbackVelY = 0f
            }
        }

        // Posun fázy animácie podľa aktuálnej rýchlosti behu (alebo pokojné dýchanie pri státí)
        val currentSpeed = sqrt(currentVelX * currentVelX + currentVelY * currentVelY)
        if (isMoving || currentSpeed > 20f) {
            animTime += deltaTime * (currentSpeed / 34f).coerceAtLeast(3.0f)
        } else {
            animTime += deltaTime * 2.4f
        }
    }
}
