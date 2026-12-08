package com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadjarlboss

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyBaseConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrraider.DraugrRaider
import com.example.tosurvivevalhalla.player.Player
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Aktuálne prebiehajúci útok bossa **Dread Jarl**.
 */
enum class DreadJarlAttackType {
    NONE,
    BEARDED_AXE_CLEAVE,
    SHIELD_BASH,
    DESPERATE_CLEAVE
}

/**
 * Fázy výpadu pre útok **Náraz štítom (Shield Bash)**.
 */
enum class DreadJarlShieldBashPhase {
    PREPARING,
    LUNGING,
    RECOVERING
}

/**
 * Boss nepriateľ — **Dread Jarl** (vychádzajúci z klasického [DraugrRaider] a vizuálneho modelu *Dread Jarl*).
 *
 * Základné vlastnosti:
 * - Veľkosť / polomer: `2×` oproti bežnému [DraugrRaider] (`76 px`).
 * - HP: `15×` aktuálne škálované HP [DraugrRaider] (`90 HP` na Lvl 1 v `0 s`).
 * - 3 útoky:
 *   1. **Sek bradatou sekerou:** Kontaktný úder s krátkym náprahom (`0.22 s`) a malým oblúkom pred sebou (`2 HP`).
 *   2. **Náraz štítom (Shield Bash):** Krátky výpad dopredu (`140 px`) po `0.4 s` príprave; pri zásahu udelí `4 HP`
 *      a mierne odhodí hrdinu (`110 px`).
 *   3. **Posmrtný zúfalý švih:** Pri poklese pod `25 % HP` vykoná jeden široký `360°` otočkový sek okolo seba
 *      (`6 HP`, polomer `115 px`).
 */
class DreadJarlBoss(
    x: Float = 0f,
    y: Float = 0f,
    hp: Int = BASE_CONFIG.baseHp,
    maxHp: Int = hp,
    onDied: (Float, Float) -> Unit = { _, _ -> },
) : Enemy(
    typeId = BASE_CONFIG.typeId,
    x = x,
    y = y,
    hp = hp,
    maxHp = maxHp,
    onDied = onDied
) {
    // --- Riadenie aktívneho útoku ---
    var activeAttack: DreadJarlAttackType = DreadJarlAttackType.NONE
        private set

    // --- Útok 1: Sek bradatou sekerou (krátky náprah + malý oblúk pred sebou, 2 HP) ---
    var axeWindupDurationSeconds: Float = AXE_CLEAVE_WINDUP_SECONDS
    var axeTotalDurationSeconds: Float = AXE_CLEAVE_TOTAL_DURATION_SECONDS
    var axeArcReach: Float = AXE_CLEAVE_ARC_REACH
    var axeArcHalfAngleRad: Float = AXE_CLEAVE_HALF_ANGLE_RAD
    var axeElapsedSeconds: Float = 0f
    var axeHitFired: Boolean = false
    var axeDirX: Float = 1f
    var axeDirY: Float = 0f
    var axeSlashVisualTimer: Float = 0f

    val isAxeCleaving: Boolean
        get() = activeAttack == DreadJarlAttackType.BEARDED_AXE_CLEAVE

    val axeWindupProgress: Float
        get() = if (!isAxeCleaving || axeWindupDurationSeconds <= 0f) {
            0f
        } else {
            (axeElapsedSeconds / axeWindupDurationSeconds).coerceIn(0f, 1f)
        }

    // --- Útok 2: Náraz štítom (Shield Bash — 0.4 s príprava, 140 px výpad, 4 HP + odhodenie) ---
    var shieldBashPhase: DreadJarlShieldBashPhase = DreadJarlShieldBashPhase.PREPARING
        private set
    var shieldBashCooldownSeconds: Float = SHIELD_BASH_COOLDOWN_SECONDS
    var shieldBashCooldownTimer: Float = SHIELD_BASH_INITIAL_DELAY_SECONDS
    var shieldBashPrepDurationSeconds: Float = SHIELD_BASH_PREP_DURATION_SECONDS
    var shieldBashRecoveryDurationSeconds: Float = SHIELD_BASH_RECOVERY_DURATION_SECONDS
    var shieldBashDistance: Float = SHIELD_BASH_DISTANCE
    var shieldBashSpeed: Float = SHIELD_BASH_SPEED
    var shieldBashDamage: Float = SHIELD_BASH_DAMAGE
    var shieldBashKnockbackDistance: Float = SHIELD_BASH_KNOCKBACK_DISTANCE
    var shieldBashKnockbackDurationSeconds: Float = SHIELD_BASH_KNOCKBACK_DURATION_SECONDS
    var shieldBashTriggerRange: Float = SHIELD_BASH_TRIGGER_RANGE

    var bashDirX: Float = 1f
    var bashDirY: Float = 0f
    var bashStartX: Float = x
    var bashStartY: Float = y
    var prevBashX: Float = x
    var prevBashY: Float = y
    var bashTraveledDistance: Float = 0f
    var bashPhaseElapsedSeconds: Float = 0f
    var hasHitPlayerDuringBash: Boolean = false
    var shieldBashImpactVisualTimer: Float = 0f
    var shieldBashImpactX: Float = x
    var shieldBashImpactY: Float = y

    val isPreparingShieldBash: Boolean
        get() = activeAttack == DreadJarlAttackType.SHIELD_BASH &&
            shieldBashPhase == DreadJarlShieldBashPhase.PREPARING

    val isLungingShieldBash: Boolean
        get() = activeAttack == DreadJarlAttackType.SHIELD_BASH &&
            shieldBashPhase == DreadJarlShieldBashPhase.LUNGING

    val shieldBashPrepProgress: Float
        get() = if (!isPreparingShieldBash || shieldBashPrepDurationSeconds <= 0f) {
            0f
        } else {
            (bashPhaseElapsedSeconds / shieldBashPrepDurationSeconds).coerceIn(0f, 1f)
        }

    // --- Útok 3: Posmrtný zúfalý švih (< 25 % HP -> 360° otočkový sek, 6 HP, polomer 115 px) ---
    var desperateCleaveHpThreshold: Float = DESPERATE_CLEAVE_HP_THRESHOLD
    var desperateCleaveWindupSeconds: Float = DESPERATE_CLEAVE_WINDUP_SECONDS
    var desperateCleaveSpinDurationSeconds: Float = DESPERATE_CLEAVE_SPIN_DURATION_SECONDS
    var desperateCleaveRadius: Float = DESPERATE_CLEAVE_RADIUS
    var desperateCleaveDamage: Float = DESPERATE_CLEAVE_DAMAGE

    var hasTriggeredDesperateCleave: Boolean = false
    var desperateCleavePending: Boolean = false
    var desperateCleaveElapsedSeconds: Float = 0f
    var desperateCleaveHasHitPlayer: Boolean = false
    var desperateCleaveVisualTimer: Float = 0f
    var desperateCleaveOriginX: Float = x
    var desperateCleaveOriginY: Float = y

    val isDesperateCleaving: Boolean
        get() = activeAttack == DreadJarlAttackType.DESPERATE_CLEAVE

    val desperateCleaveWindupProgress: Float
        get() = if (!isDesperateCleaving || desperateCleaveWindupSeconds <= 0f) {
            0f
        } else {
            (desperateCleaveElapsedSeconds / desperateCleaveWindupSeconds).coerceIn(0f, 1f)
        }

    val desperateCleaveSpinProgress: Float
        get() {
            if (!isDesperateCleaving || desperateCleaveElapsedSeconds < desperateCleaveWindupSeconds) return 0f
            if (desperateCleaveSpinDurationSeconds <= 0f) return 1f
            return ((desperateCleaveElapsedSeconds - desperateCleaveWindupSeconds) / desperateCleaveSpinDurationSeconds)
                .coerceIn(0f, 1f)
        }

    init {
        name = BASE_CONFIG.name
        speed = BASE_CONFIG.baseSpeed
        radius = BASE_CONFIG.baseRadius
        attackDamage = BASE_CONFIG.baseDamagePerSecond
        critChance = BASE_CONFIG.baseCritChance
        attackCooldownDuration = ATTACK_COOLDOWN_SECONDS
        isBoss = true
    }

    /**
     * Útok 1: Sek bradatou sekerou — pri kontakte s hrdinom spustí krátky náprah a švih oblúkom pred sebou (2 HP).
     * Počas prebiehajúceho špeciálneho útoku (Náraz štítom / Posmrtný zúfalý švih) bežný kontaktný úder neprebieha.
     */
    override fun performAttack(player: Player) {
        if (!canAttack || activeAttack != DreadJarlAttackType.NONE) return
        startBeardedAxeCleave(player)
    }

    private fun startBeardedAxeCleave(player: Player) {
        val dx = player.x - x
        val dy = player.y - y
        val dist = sqrt(dx * dx + dy * dy)
        if (dist > 0.001f) {
            axeDirX = dx / dist
            axeDirY = dy / dist
        } else {
            axeDirX = if (isFacingRight) 1f else -1f
            axeDirY = 0f
        }
        isFacingRight = axeDirX >= 0f
        activeAttack = DreadJarlAttackType.BEARDED_AXE_CLEAVE
        axeElapsedSeconds = 0f
        axeHitFired = false
        attackCooldownTimer = attackCooldownDuration
    }

    override fun update(deltaTime: Float, targetX: Float, targetY: Float, playerRadius: Float) {
        if (!isAlive) return

        updateVisualEffectTimers(deltaTime)

        when (activeAttack) {
            DreadJarlAttackType.SHIELD_BASH -> {
                updateHowlBuff(deltaTime)
                if (attackCooldownTimer > 0f) {
                    attackCooldownTimer = (attackCooldownTimer - deltaTime).coerceAtLeast(0f)
                }
                when (shieldBashPhase) {
                    DreadJarlShieldBashPhase.PREPARING -> {
                        isMoving = false
                        isFacingRight = bashDirX >= 0f
                        animTime += deltaTime * 5.5f
                    }
                    DreadJarlShieldBashPhase.LUNGING -> {
                        prevBashX = x
                        prevBashY = y
                        val remaining = (shieldBashDistance - bashTraveledDistance).coerceAtLeast(0f)
                        val step = minOf(shieldBashSpeed * deltaTime, remaining)
                        x += bashDirX * step
                        y += bashDirY * step
                        bashTraveledDistance += step
                        isMoving = true
                        isFacingRight = bashDirX >= 0f
                        animTime += deltaTime * (shieldBashSpeed / 20f)
                    }
                    DreadJarlShieldBashPhase.RECOVERING -> {
                        isMoving = false
                        animTime += deltaTime * 3.0f
                    }
                }
            }

            DreadJarlAttackType.DESPERATE_CLEAVE -> {
                updateHowlBuff(deltaTime)
                if (attackCooldownTimer > 0f) {
                    attackCooldownTimer = (attackCooldownTimer - deltaTime).coerceAtLeast(0f)
                }
                isMoving = false
                animTime += deltaTime * 7.0f
            }

            DreadJarlAttackType.BEARDED_AXE_CLEAVE -> {
                updateHowlBuff(deltaTime)
                if (attackCooldownTimer > 0f) {
                    attackCooldownTimer = (attackCooldownTimer - deltaTime).coerceAtLeast(0f)
                }
                isMoving = false
                isFacingRight = axeDirX >= 0f
                animTime += deltaTime * 4.0f
            }

            DreadJarlAttackType.NONE -> {
                super.update(deltaTime, targetX, targetY, playerRadius)
            }
        }
    }

    /**
     * Riadi všetky 3 útoky bossa Dread Jarl:
     * 1. Sek bradatou sekerou (krátky náprah -> oblúkový zásah za 2 HP)
     * 2. Náraz štítom (0.4 s príprava -> 140 px výpad -> 4 HP + odhodenie hrdinu)
     * 3. Posmrtný zúfalý švih (< 25 % HP -> jeden 360° otočkový sek za 6 HP v polomere 115 px)
     */
    fun updateSpecialAttacks(deltaTime: Float, player: Player) {
        if (!isAlive || player.isDead) {
            activeAttack = DreadJarlAttackType.NONE
            desperateCleavePending = false
            return
        }

        // Kontrola jednorazového prahu < 25 % HP pre Posmrtný zúfalý švih
        if (!hasTriggeredDesperateCleave && maxHp > 0) {
            val hpRatio = hp.toFloat() / maxHp.toFloat()
            if (hpRatio < desperateCleaveHpThreshold - THRESHOLD_EPSILON) {
                hasTriggeredDesperateCleave = true
                desperateCleavePending = true
            }
        }

        // Prioritné spustenie Posmrtného zúfalého švihu hneď ako boss neprebieha iným útokom
        if (desperateCleavePending && activeAttack == DreadJarlAttackType.NONE) {
            desperateCleavePending = false
            startDesperateCleave()
        }

        // Odpočet cooldownu a spustenie Nárazu štítom, ak je boss voľný a hrdina v dosahu
        if (activeAttack == DreadJarlAttackType.NONE) {
            if (shieldBashCooldownTimer > 0f) {
                shieldBashCooldownTimer = (shieldBashCooldownTimer - deltaTime).coerceAtLeast(0f)
            }
            if (shieldBashCooldownTimer <= 0f) {
                val dx = player.x - x
                val dy = player.y - y
                if (dx * dx + dy * dy <= shieldBashTriggerRange * shieldBashTriggerRange) {
                    startShieldBash(player)
                }
            }
        }

        when (activeAttack) {
            DreadJarlAttackType.BEARDED_AXE_CLEAVE -> updateBeardedAxeCleave(deltaTime, player)
            DreadJarlAttackType.SHIELD_BASH -> updateShieldBash(deltaTime, player)
            DreadJarlAttackType.DESPERATE_CLEAVE -> updateDesperateCleave(deltaTime, player)
            DreadJarlAttackType.NONE -> Unit
        }
    }

    private fun updateBeardedAxeCleave(deltaTime: Float, player: Player) {
        axeElapsedSeconds += deltaTime

        if (!axeHitFired && axeElapsedSeconds >= axeWindupDurationSeconds) {
            axeHitFired = true
            axeSlashVisualTimer = AXE_SLASH_VISUAL_DURATION_SECONDS

            if (isPlayerInFrontalArc(player, axeDirX, axeDirY, axeArcReach, axeArcHalfAngleRad)) {
                val isCrit = critChance > 0f && Random.nextFloat() < critChance
                val finalDamage = if (isCrit) attackDamage * 2f else attackDamage
                player.takeDamage(finalDamage)
            }
        }

        if (axeElapsedSeconds >= axeTotalDurationSeconds) {
            activeAttack = DreadJarlAttackType.NONE
        }
    }

    private fun startShieldBash(player: Player) {
        val dx = player.x - x
        val dy = player.y - y
        val dist = sqrt(dx * dx + dy * dy)
        if (dist > 0.001f) {
            bashDirX = dx / dist
            bashDirY = dy / dist
        } else {
            bashDirX = if (isFacingRight) 1f else -1f
            bashDirY = 0f
        }
        bashStartX = x
        bashStartY = y
        prevBashX = x
        prevBashY = y
        bashTraveledDistance = 0f
        bashPhaseElapsedSeconds = 0f
        hasHitPlayerDuringBash = false
        isFacingRight = bashDirX >= 0f
        isMoving = false
        shieldBashPhase = DreadJarlShieldBashPhase.PREPARING
        activeAttack = DreadJarlAttackType.SHIELD_BASH
    }

    private fun updateShieldBash(deltaTime: Float, player: Player) {
        when (shieldBashPhase) {
            DreadJarlShieldBashPhase.PREPARING -> {
                bashPhaseElapsedSeconds += deltaTime
                if (bashPhaseElapsedSeconds >= shieldBashPrepDurationSeconds) {
                    bashStartX = x
                    bashStartY = y
                    prevBashX = x
                    prevBashY = y
                    bashTraveledDistance = 0f
                    bashPhaseElapsedSeconds = 0f
                    hasHitPlayerDuringBash = false
                    isMoving = true
                    isFacingRight = bashDirX >= 0f
                    shieldBashPhase = DreadJarlShieldBashPhase.LUNGING
                }
            }

            DreadJarlShieldBashPhase.LUNGING -> {
                val hitDist = radius + player.radius
                if (!hasHitPlayerDuringBash &&
                    distanceSqPointToSegment(player.x, player.y, prevBashX, prevBashY, x, y) <= hitDist * hitDist
                ) {
                    hasHitPlayerDuringBash = true
                    player.takeDamage(shieldBashDamage)
                    player.applyKnockback(
                        dirX = bashDirX,
                        dirY = bashDirY,
                        distance = shieldBashKnockbackDistance,
                        durationSeconds = shieldBashKnockbackDurationSeconds
                    )
                    shieldBashImpactX = (x + player.x) * 0.5f
                    shieldBashImpactY = (y + player.y) * 0.5f
                    shieldBashImpactVisualTimer = SHIELD_BASH_IMPACT_VISUAL_SECONDS

                    attackCooldownTimer = attackCooldownDuration
                    shieldBashCooldownTimer = shieldBashCooldownSeconds
                    activeAttack = DreadJarlAttackType.NONE
                    return
                }

                if (bashTraveledDistance >= shieldBashDistance - 0.5f) {
                    shieldBashPhase = DreadJarlShieldBashPhase.RECOVERING
                    bashPhaseElapsedSeconds = 0f
                    isMoving = false
                }
            }

            DreadJarlShieldBashPhase.RECOVERING -> {
                bashPhaseElapsedSeconds += deltaTime
                if (bashPhaseElapsedSeconds >= shieldBashRecoveryDurationSeconds) {
                    shieldBashCooldownTimer = shieldBashCooldownSeconds
                    activeAttack = DreadJarlAttackType.NONE
                }
            }
        }
    }

    private fun startDesperateCleave() {
        activeAttack = DreadJarlAttackType.DESPERATE_CLEAVE
        desperateCleaveElapsedSeconds = 0f
        desperateCleaveHasHitPlayer = false
        desperateCleaveOriginX = x
        desperateCleaveOriginY = y
        isMoving = false
    }

    private fun updateDesperateCleave(deltaTime: Float, player: Player) {
        desperateCleaveElapsedSeconds += deltaTime
        desperateCleaveOriginX = x
        desperateCleaveOriginY = y

        val totalDuration = desperateCleaveWindupSeconds + desperateCleaveSpinDurationSeconds
        if (desperateCleaveElapsedSeconds >= desperateCleaveWindupSeconds) {
            if (desperateCleaveVisualTimer <= 0f) {
                desperateCleaveVisualTimer = DESPERATE_CLEAVE_VISUAL_DURATION_SECONDS
            }
            if (!desperateCleaveHasHitPlayer && isPlayerInDesperateCleaveRing(player)) {
                desperateCleaveHasHitPlayer = true
                player.takeDamage(desperateCleaveDamage)
                attackCooldownTimer = attackCooldownDuration
            }
        }

        if (desperateCleaveElapsedSeconds >= totalDuration) {
            activeAttack = DreadJarlAttackType.NONE
        }
    }

    private fun isPlayerInFrontalArc(
        player: Player,
        dirX: Float,
        dirY: Float,
        arcReach: Float,
        halfAngleRad: Float
    ): Boolean {
        if (player.isDead) return false
        val dx = player.x - x
        val dy = player.y - y
        val maxDist = arcReach + player.radius
        val distSq = dx * dx + dy * dy
        if (distSq > maxDist * maxDist) return false
        // Pri priamom prekrytí tela zásah platí bez ohľadu na uhol
        if (distSq <= (radius * 0.7f) * (radius * 0.7f)) return true

        val angleToPlayer = atan2(dy, dx)
        val facingAngle = atan2(dirY, dirX)
        var angleDiff = angleToPlayer - facingAngle
        while (angleDiff > PI) angleDiff -= (2.0 * PI).toFloat()
        while (angleDiff < -PI) angleDiff += (2.0 * PI).toFloat()
        return kotlin.math.abs(angleDiff) <= halfAngleRad
    }

    private fun isPlayerInDesperateCleaveRing(player: Player): Boolean {
        if (player.isDead) return false
        val dx = player.x - desperateCleaveOriginX
        val dy = player.y - desperateCleaveOriginY
        val hitDist = desperateCleaveRadius + player.radius
        return dx * dx + dy * dy <= hitDist * hitDist
    }

    private fun updateVisualEffectTimers(deltaTime: Float) {
        if (axeSlashVisualTimer > 0f) {
            axeSlashVisualTimer = (axeSlashVisualTimer - deltaTime).coerceAtLeast(0f)
        }
        if (shieldBashImpactVisualTimer > 0f) {
            shieldBashImpactVisualTimer = (shieldBashImpactVisualTimer - deltaTime).coerceAtLeast(0f)
        }
        if (desperateCleaveVisualTimer > 0f) {
            desperateCleaveVisualTimer = (desperateCleaveVisualTimer - deltaTime).coerceAtLeast(0f)
        }
    }

    override fun takeDamage(amount: Int) {
        super.takeDamage(amount)
        if (!isAlive) {
            activeAttack = DreadJarlAttackType.NONE
            desperateCleavePending = false
        }
    }

    private fun distanceSqPointToSegment(
        px: Float,
        py: Float,
        ax: Float,
        ay: Float,
        bx: Float,
        by: Float
    ): Float {
        val abx = bx - ax
        val aby = by - ay
        val abLenSq = abx * abx + aby * aby
        if (abLenSq <= 0.0001f) {
            val dx = px - ax
            val dy = py - ay
            return dx * dx + dy * dy
        }
        val t = (((px - ax) * abx + (py - ay) * aby) / abLenSq).coerceIn(0f, 1f)
        val closestX = ax + abx * t
        val closestY = ay + aby * t
        val dx = px - closestX
        val dy = py - closestY
        return dx * dx + dy * dy
    }

    companion object {
        const val BOSS_NAME: String = "Dread Jarl"
        const val SIZE_MULTIPLIER: Float = 2.0f
        const val HP_MULTIPLIER_OF_DRAUGR_RAIDER: Int = 15
        const val REQUIRED_DRAUGR_RAIDER_KILLS: Int = 100
        const val BASE_SPEED: Float = DraugrRaider.BASE_SPEED
        const val BASE_CRIT_CHANCE: Float = DraugrRaider.BASE_CRIT_CHANCE
        const val ATTACK_COOLDOWN_SECONDS: Float = 1.0f

        private const val THRESHOLD_EPSILON: Float = 0.0001f

        // 1. Sek bradatou sekerou (2 HP)
        const val AXE_CLEAVE_DAMAGE: Float = 2.0f
        const val AXE_CLEAVE_WINDUP_SECONDS: Float = 0.22f
        const val AXE_CLEAVE_TOTAL_DURATION_SECONDS: Float = 0.44f
        const val AXE_CLEAVE_ARC_REACH: Float = 128f
        const val AXE_CLEAVE_HALF_ANGLE_RAD: Float = 1.134464f // ~65° na každú stranu (130° oblúk)
        const val AXE_SLASH_VISUAL_DURATION_SECONDS: Float = 0.30f

        // 2. Náraz štítom (Shield Bash: 0.4 s príprava, 140 px výpad, 4 HP + odhodenie)
        const val SHIELD_BASH_INITIAL_DELAY_SECONDS: Float = 2.2f
        const val SHIELD_BASH_COOLDOWN_SECONDS: Float = 4.5f
        const val SHIELD_BASH_PREP_DURATION_SECONDS: Float = 0.4f
        const val SHIELD_BASH_RECOVERY_DURATION_SECONDS: Float = 0.20f
        const val SHIELD_BASH_DISTANCE: Float = 140f
        const val SHIELD_BASH_SPEED: Float = 700f
        const val SHIELD_BASH_DAMAGE: Float = 4.0f
        const val SHIELD_BASH_KNOCKBACK_DISTANCE: Float = 110f
        const val SHIELD_BASH_KNOCKBACK_DURATION_SECONDS: Float = 0.18f
        const val SHIELD_BASH_TRIGGER_RANGE: Float = 420f
        const val SHIELD_BASH_IMPACT_VISUAL_SECONDS: Float = 0.32f

        // 3. Posmrtný zúfalý švih (< 25 % HP -> 360° otočkový sek, 6 HP, polomer 115 px)
        const val DESPERATE_CLEAVE_HP_THRESHOLD: Float = 0.25f
        const val DESPERATE_CLEAVE_WINDUP_SECONDS: Float = 0.35f
        const val DESPERATE_CLEAVE_SPIN_DURATION_SECONDS: Float = 0.40f
        const val DESPERATE_CLEAVE_RADIUS: Float = 115f
        const val DESPERATE_CLEAVE_DAMAGE: Float = 6.0f
        const val DESPERATE_CLEAVE_VISUAL_DURATION_SECONDS: Float = 0.55f

        /**
         * Základná definícia vlastností bossa Dread Jarl.
         */
        val BASE_CONFIG = EnemyBaseConfig(
            typeId = "dread_jarl_boss",
            name = BOSS_NAME,
            isBoss = true,
            baseHp = DraugrRaider.BASE_CONFIG.baseHp * HP_MULTIPLIER_OF_DRAUGR_RAIDER,
            baseSpeed = BASE_SPEED,
            baseDamagePerSecond = AXE_CLEAVE_DAMAGE,
            baseCritChance = BASE_CRIT_CHANCE,
            baseRadius = DraugrRaider.BASE_CONFIG.baseRadius * SIZE_MULTIPLIER,
            hpScaleSourceTypeId = DraugrRaider.BASE_CONFIG.typeId,
            hpScaleMultiplier = HP_MULTIPLIER_OF_DRAUGR_RAIDER
        )

        /**
         * Predvolená konfigurácia spawnovania bossa pre survival režim.
         */
        val Config = EnemyTypeConfig(
            baseConfig = BASE_CONFIG,
            spawnIntervalSeconds = 0f,
            warmupDurationSeconds = 0f,
            warmupSpawnQuantity = 1,
            targetSpawnQuantity = 1,
            maxTotalSpawns = 1,
            maxActiveCount = 1,
            requiredKillsTypeId = DraugrRaider.BASE_CONFIG.typeId,
            requiredKillsCount = REQUIRED_DRAUGR_RAIDER_KILLS
        )
    }
}
