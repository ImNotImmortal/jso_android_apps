package com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadhuntsmanboss

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyBaseConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.CursedArrowFireTrail
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.CursedArrowProjectile
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.DraugrBonebow
import com.example.tosurvivevalhalla.player.Player
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Aktuálne prebiehajúci útok bossa **Dread Huntsman**.
 */
enum class DreadHuntsmanAttackType {
    NONE,
    CURSED_ARROW,
    FAN_VOLLEY,
    ARROW_RAIN,
}

/**
 * Boss nepriateľ — **Dread Huntsman** (vychádzajúci z klasického [DraugrBonebow] a vizuálneho
 * modelu B1 *Kostný Lovec / Dread Huntsman*).
 *
 * Základné vlastnosti:
 * - Veľkosť / polomer: `2×` oproti bežnému [DraugrBonebow] (`68 px`).
 * - HP: `15×` aktuálne škálované HP [DraugrBonebow] (`60 HP` na Lvl 1 v `0 s`).
 * - Bojový odstup: udržiava si od hrdinu streleckú vzdialenosť `380–520 px`.
 * - 3 útoky / kúzla:
 *   1. **Prekliaty šíp:** Priamy výstrel rýchleho šípu smerom na aktuálnu pozíciu hráča po `0.45 s`
 *      natiahnutí tetivy (`3.0 HP`). Šíp letí do nekonečna (preletí aj cez hrdinu) a v celej svojej
 *      trajektórii zanecháva na `5.0 s` horiacu zem (`1.0 HP` každých `0.5 s` = `2.0 HP/s`).
 *   2. **Vejárová salva (3 šípy):** Vystrelí 3 šípy v rozptyle `30°` (`-15°`, `0°`, `+15°`) naraz
 *      (`3.0 HP` za šíp).
 *   3. **Dážď kostných šípov:** Vystrelí do vzduchu a vyznačí na zemi **3 kruhy naraz**
 *      (`polomer 110 px`) v okolí hráča; po `1.0 s` dopadne salva šípov (`6.0 HP`).
 */
class DreadHuntsmanBoss(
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
    onDied = onDied,
) {
    // --- Udržiavanie streleckého odstupu (380 – 520 px) ---
    var minPreferredRange: Float = MIN_PREFERRED_RANGE
    var maxPreferredRange: Float = MAX_PREFERRED_RANGE
    var retreatSpeedMultiplier: Float = RETREAT_SPEED_MULTIPLIER
    var shootRange: Float = SHOOT_RANGE

    // --- Aktívny stav útokov ---
    var activeAttack: DreadHuntsmanAttackType = DreadHuntsmanAttackType.NONE
        private set
    var attackElapsedSeconds: Float = 0f
        private set
    var postShotRecoilTimer: Float = 0f
        private set
    var aimDirX: Float = 1f
        private set
    var aimDirY: Float = 0f
        private set

    // --- Útok 1: Prekliaty šíp (0.45 s natiahnutie -> nekonečný šíp za 3 HP + 5 s horiaca zem) ---
    var cursedArrowDrawDurationSeconds: Float = CURSED_ARROW_DRAW_SECONDS
    var cursedArrowCooldownSeconds: Float = CURSED_ARROW_COOLDOWN_SECONDS
    var cursedArrowCooldownTimer: Float = CURSED_ARROW_INITIAL_DELAY_SECONDS
    var cursedArrowSpeed: Float = CURSED_ARROW_SPEED
    var cursedArrowDamage: Float = CURSED_ARROW_DAMAGE
    var cursedArrowFireDamagePerTick: Float = CURSED_ARROW_FIRE_DAMAGE_PER_TICK

    // --- Útok 2: Vejárová salva (3 šípy v rozptyle 30° naraz, 3 HP za šíp) ---
    var fanVolleyDrawDurationSeconds: Float = FAN_VOLLEY_DRAW_SECONDS
    var fanVolleyCooldownSeconds: Float = FAN_VOLLEY_COOLDOWN_SECONDS
    var fanVolleyCooldownTimer: Float = FAN_VOLLEY_INITIAL_DELAY_SECONDS
    var fanVolleySpreadDeg: Float = FAN_VOLLEY_SPREAD_DEG
    var fanVolleyArrowSpeed: Float = FAN_VOLLEY_ARROW_SPEED
    var fanVolleyArrowDamage: Float = FAN_VOLLEY_ARROW_DAMAGE

    // --- Útok 3: Dážď kostných šípov (3 kruhy po 110 px naraz, 1.0 s varovanie -> 6 HP) ---
    var arrowRainCastDurationSeconds: Float = ARROW_RAIN_CAST_SECONDS
    var arrowRainCooldownSeconds: Float = ARROW_RAIN_COOLDOWN_SECONDS
    var arrowRainCooldownTimer: Float = ARROW_RAIN_INITIAL_DELAY_SECONDS
    var arrowRainZoneCount: Int = ARROW_RAIN_ZONE_COUNT
    var arrowRainSideOffset: Float = ARROW_RAIN_SIDE_OFFSET_PX
    var arrowRainSideAngleDeg: Float = ARROW_RAIN_SIDE_ANGLE_DEG
    var arrowRainRadius: Float = BoneArrowRainZone.DEFAULT_RADIUS
    var arrowRainWarningSeconds: Float = BoneArrowRainZone.DEFAULT_WARNING_SECONDS
    var arrowRainDamage: Float = BoneArrowRainZone.DEFAULT_DAMAGE

    val isDrawingSingleArrow: Boolean
        get() = activeAttack == DreadHuntsmanAttackType.CURSED_ARROW

    val isDrawingFanVolley: Boolean
        get() = activeAttack == DreadHuntsmanAttackType.FAN_VOLLEY

    val isCastingArrowRain: Boolean
        get() = activeAttack == DreadHuntsmanAttackType.ARROW_RAIN

    val currentAttackProgress: Float
        get() {
            val duration = when (activeAttack) {
                DreadHuntsmanAttackType.CURSED_ARROW -> cursedArrowDrawDurationSeconds
                DreadHuntsmanAttackType.FAN_VOLLEY -> fanVolleyDrawDurationSeconds
                DreadHuntsmanAttackType.ARROW_RAIN -> arrowRainCastDurationSeconds
                DreadHuntsmanAttackType.NONE -> return 0f
            }
            if (duration <= 0f) return 1f
            return (attackElapsedSeconds / duration).coerceIn(0f, 1f)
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
     * Aktualizuje pohyb bossa v streleckom pásme `380–520 px`.
     * Počas naťahovania tetivy alebo zoslania dažďa šípov stojí boss pevne na mieste.
     */
    override fun update(deltaTime: Float, targetX: Float, targetY: Float, playerRadius: Float) {
        if (!isAlive) return

        updateHowlBuff(deltaTime)

        if (attackCooldownTimer > 0f) {
            attackCooldownTimer = (attackCooldownTimer - deltaTime).coerceAtLeast(0f)
        }
        if (postShotRecoilTimer > 0f) {
            postShotRecoilTimer = (postShotRecoilTimer - deltaTime).coerceAtLeast(0f)
        }

        val dx = targetX - x
        val dy = targetY - y
        if (dx > 1f) {
            isFacingRight = true
        } else if (dx < -1f) {
            isFacingRight = false
        }

        val distance = sqrt((dx * dx) + (dy * dy))
        if (distance > 0.001f) {
            aimDirX = dx / distance
            aimDirY = dy / distance
        }

        val minContactDistance = playerRadius + radius

        // Počas prípravy akéhokoľvek z 3 útokov stojí boss pevne na mieste
        if (activeAttack != DreadHuntsmanAttackType.NONE) {
            isMoving = false
            animTime += deltaTime * 3.0f
            if (distance in 0.001f..<minContactDistance) {
                val overlap = minContactDistance - distance
                val angle = atan2(dy, dx)
                x -= cos(angle) * overlap
                y -= sin(angle) * overlap
            }
            return
        }

        when {
            distance > maxPreferredRange -> {
                isMoving = true
                val step = (speed * deltaTime).coerceAtMost(distance - maxPreferredRange)
                x += aimDirX * step
                y += aimDirY * step
                animTime += deltaTime * (speed / 20.5f)
            }
            distance < minPreferredRange -> {
                isMoving = true
                val retreatSpeed = speed * retreatSpeedMultiplier
                val step = (retreatSpeed * deltaTime).coerceAtMost(minPreferredRange - distance)
                if (distance > 0.001f) {
                    x -= aimDirX * step
                    y -= aimDirY * step
                } else {
                    x -= step
                }
                animTime += deltaTime * (retreatSpeed / 20.5f)
            }
            else -> {
                isMoving = false
                animTime += deltaTime * 3.0f
            }
        }
    }

    /**
     * Riadi všetky 3 útoky bossa **Dread Huntsman**:
     * 1. **Prekliaty šíp** (`0.45 s` natiahnutie -> 1 rýchly šíp za `3 HP`)
     * 2. **Vejárová salva** (`3` šípy v rozptyle `30°` naraz, `3 HP` za šíp)
     * 3. **Dážď kostných šípov** (výstrel do vzduchu -> `110 px` kruh pri hráčovi -> po `1.0 s` dopad za `6 HP`)
     */
    fun updateSpecialAttacks(
        deltaTime: Float,
        player: Player,
        onFireArrow: (CursedArrowProjectile) -> Unit,
        onSpawnRainZone: (BoneArrowRainZone) -> Unit,
    ) {
        if (!isAlive || player.isDead || deltaTime <= 0f) {
            activeAttack = DreadHuntsmanAttackType.NONE
            return
        }

        val dx = player.x - x
        val dy = player.y - y
        val distance = sqrt((dx * dx) + (dy * dy))
        if (distance > 0.001f) {
            aimDirX = dx / distance
            aimDirY = dy / distance
            isFacingRight = aimDirX >= 0f
        }

        // Ak už prebieha niektorý z 3 útokov, pokračujeme v jeho priebehu
        if (activeAttack != DreadHuntsmanAttackType.NONE) {
            attackElapsedSeconds += deltaTime
            when (activeAttack) {
                DreadHuntsmanAttackType.CURSED_ARROW -> {
                    if (attackElapsedSeconds >= cursedArrowDrawDurationSeconds) {
                        fireSingleCursedArrow(onFireArrow)
                        finishAttack(DreadHuntsmanAttackType.CURSED_ARROW)
                    }
                }
                DreadHuntsmanAttackType.FAN_VOLLEY -> {
                    if (attackElapsedSeconds >= fanVolleyDrawDurationSeconds) {
                        fireFanVolley(onFireArrow)
                        finishAttack(DreadHuntsmanAttackType.FAN_VOLLEY)
                    }
                }
                DreadHuntsmanAttackType.ARROW_RAIN -> {
                    if (attackElapsedSeconds >= arrowRainCastDurationSeconds) {
                        spawnBoneArrowRainZones(player, onSpawnRainZone)
                        finishAttack(DreadHuntsmanAttackType.ARROW_RAIN)
                    }
                }
                DreadHuntsmanAttackType.NONE -> Unit
            }
            return
        }

        // Odpočet cooldownov všetkých 3 útokov
        if (cursedArrowCooldownTimer > 0f) {
            cursedArrowCooldownTimer = (cursedArrowCooldownTimer - deltaTime).coerceAtLeast(0f)
        }
        if (fanVolleyCooldownTimer > 0f) {
            fanVolleyCooldownTimer = (fanVolleyCooldownTimer - deltaTime).coerceAtLeast(0f)
        }
        if (arrowRainCooldownTimer > 0f) {
            arrowRainCooldownTimer = (arrowRainCooldownTimer - deltaTime).coerceAtLeast(0f)
        }

        if (distance > shootRange) return

        // Výber ďalšieho pripraveného útoku podľa priority: Dážď -> Vejár -> Prekliaty šíp
        when {
            arrowRainCooldownTimer <= 0f -> startAttack(DreadHuntsmanAttackType.ARROW_RAIN)
            fanVolleyCooldownTimer <= 0f -> startAttack(DreadHuntsmanAttackType.FAN_VOLLEY)
            cursedArrowCooldownTimer <= 0f -> startAttack(DreadHuntsmanAttackType.CURSED_ARROW)
        }
    }

    private fun startAttack(type: DreadHuntsmanAttackType) {
        activeAttack = type
        attackElapsedSeconds = 0f
        isMoving = false
    }

    private fun finishAttack(type: DreadHuntsmanAttackType) {
        activeAttack = DreadHuntsmanAttackType.NONE
        attackElapsedSeconds = 0f
        postShotRecoilTimer = POST_SHOT_RECOIL_SECONDS

        when (type) {
            DreadHuntsmanAttackType.CURSED_ARROW -> {
                cursedArrowCooldownTimer = cursedArrowCooldownSeconds
            }
            DreadHuntsmanAttackType.FAN_VOLLEY -> {
                fanVolleyCooldownTimer = fanVolleyCooldownSeconds
                cursedArrowCooldownTimer = maxOf(cursedArrowCooldownTimer, MIN_GAP_AFTER_SPECIAL_SECONDS)
            }
            DreadHuntsmanAttackType.ARROW_RAIN -> {
                arrowRainCooldownTimer = arrowRainCooldownSeconds
                cursedArrowCooldownTimer = maxOf(cursedArrowCooldownTimer, MIN_GAP_AFTER_SPECIAL_SECONDS)
            }
            DreadHuntsmanAttackType.NONE -> Unit
        }
    }

    private fun fireSingleCursedArrow(onFireArrow: (CursedArrowProjectile) -> Unit) {
        val spawnOffset = radius * 0.80f
        onFireArrow(
            CursedArrowProjectile(
                x = x + aimDirX * spawnOffset,
                y = y + aimDirY * spawnOffset,
                dirX = aimDirX,
                dirY = aimDirY,
                speed = cursedArrowSpeed,
                damage = cursedArrowDamage,
                maxRange = Float.POSITIVE_INFINITY,
                isBossProjectile = true,
                piercesPlayer = true,
                leavesBurningTrail = true,
            ),
        )
    }

    private fun fireFanVolley(onFireArrow: (CursedArrowProjectile) -> Unit) {
        val baseAngle = atan2(aimDirY, aimDirX)
        val halfSpreadRad = ((fanVolleySpreadDeg * 0.5f) * PI / 180.0).toFloat()
        val spawnOffset = radius * 0.80f
        val angles = floatArrayOf(baseAngle - halfSpreadRad, baseAngle, baseAngle + halfSpreadRad)

        for (angle in angles) {
            val dirX = cos(angle)
            val dirY = sin(angle)
            onFireArrow(
                CursedArrowProjectile(
                    x = x + dirX * spawnOffset,
                    y = y + dirY * spawnOffset,
                    dirX = dirX,
                    dirY = dirY,
                    speed = fanVolleyArrowSpeed,
                    damage = fanVolleyArrowDamage,
                    isBossProjectile = true,
                ),
            )
        }
    }

    private fun spawnBoneArrowRainZones(
        player: Player,
        onSpawnRainZone: (BoneArrowRainZone) -> Unit,
    ) {
        val count = arrowRainZoneCount.coerceAtLeast(1)
        // 1. Stredový kruh priamo na aktuálnej pozícii hráča
        onSpawnRainZone(
            BoneArrowRainZone(
                x = player.x,
                y = player.y,
                radius = arrowRainRadius,
                warningDurationSeconds = arrowRainWarningSeconds,
                damage = arrowRainDamage,
            ),
        )
        if (count == 1) return

        // 2. a 3. Bočné kruhy v okolí hráča (uzatvárajú únikové smery, bez prekryvu pre spravodlivý úskok)
        val velLenSq = (player.currentVelX * player.currentVelX) + (player.currentVelY * player.currentVelY)
        val baseAngle = if (player.isMoving && velLenSq > 0.0001f) {
            atan2(player.currentVelY, player.currentVelX)
        } else {
            atan2(aimDirY, aimDirX)
        }
        val sideAngleRad = (arrowRainSideAngleDeg * PI / 180.0).toFloat()

        val sideZones = count - 1
        for (i in 0 until sideZones) {
            val angle = when {
                sideZones == 2 -> if (i == 0) baseAngle - sideAngleRad else baseAngle + sideAngleRad
                else -> baseAngle + (((2.0 * PI) * i) / sideZones).toFloat()
            }
            onSpawnRainZone(
                BoneArrowRainZone(
                    x = player.x + cos(angle) * arrowRainSideOffset,
                    y = player.y + sin(angle) * arrowRainSideOffset,
                    radius = arrowRainRadius,
                    warningDurationSeconds = arrowRainWarningSeconds,
                    damage = arrowRainDamage,
                ),
            )
        }
    }

    override fun takeDamage(amount: Int) {
        super.takeDamage(amount)
        if (!isAlive) {
            activeAttack = DreadHuntsmanAttackType.NONE
        }
    }

    companion object {
        const val BOSS_NAME: String = "Dread Huntsman"
        const val SIZE_MULTIPLIER: Float = 2.0f
        const val HP_MULTIPLIER_OF_DRAUGR_BONEBOW: Int = 15
        const val REQUIRED_DRAUGR_BONEBOW_KILLS: Int = 100
        const val BASE_SPEED: Float = DraugrBonebow.BASE_SPEED
        const val BASE_CONTACT_DAMAGE: Float = 2.0f
        const val BASE_CRIT_CHANCE: Float = DraugrBonebow.BASE_CRIT_CHANCE
        const val ATTACK_COOLDOWN_SECONDS: Float = 1.0f

        const val MIN_PREFERRED_RANGE: Float = DraugrBonebow.MIN_PREFERRED_RANGE
        const val MAX_PREFERRED_RANGE: Float = DraugrBonebow.MAX_PREFERRED_RANGE
        const val RETREAT_SPEED_MULTIPLIER: Float = DraugrBonebow.RETREAT_SPEED_MULTIPLIER
        const val SHOOT_RANGE: Float = 720f

        const val POST_SHOT_RECOIL_SECONDS: Float = 0.24f
        const val MIN_GAP_AFTER_SPECIAL_SECONDS: Float = 0.85f

        // 1. Prekliaty šíp (0.45 s natiahnutie -> nekonečný prierazný šíp 3 HP + 5 s horiaca zem 2 HP/s)
        const val CURSED_ARROW_INITIAL_DELAY_SECONDS: Float = 0.80f
        const val CURSED_ARROW_COOLDOWN_SECONDS: Float = 1.90f
        const val CURSED_ARROW_DRAW_SECONDS: Float = 0.45f
        const val CURSED_ARROW_SPEED: Float = 500f
        const val CURSED_ARROW_DAMAGE: Float = 3.0f
        const val CURSED_ARROW_FIRE_DURATION_SECONDS: Float = CursedArrowFireTrail.DEFAULT_BURN_DURATION_SECONDS
        const val CURSED_ARROW_FIRE_HALF_WIDTH: Float = CursedArrowFireTrail.DEFAULT_TRAIL_HALF_WIDTH
        const val CURSED_ARROW_FIRE_DAMAGE_PER_TICK: Float = CursedArrowFireTrail.DEFAULT_DAMAGE_PER_TICK
        const val CURSED_ARROW_FIRE_TICK_INTERVAL_SECONDS: Float = CursedArrowFireTrail.DEFAULT_DAMAGE_INTERVAL_SECONDS

        // 2. Vejárová salva (3 šípy v rozptyle 30° naraz, 3 HP za šíp)
        const val FAN_VOLLEY_INITIAL_DELAY_SECONDS: Float = 2.60f
        const val FAN_VOLLEY_COOLDOWN_SECONDS: Float = 4.40f
        const val FAN_VOLLEY_DRAW_SECONDS: Float = 0.55f
        const val FAN_VOLLEY_SPREAD_DEG: Float = 30f
        const val FAN_VOLLEY_ARROW_SPEED: Float = 460f
        const val FAN_VOLLEY_ARROW_DAMAGE: Float = 3.0f

        // 3. Dážď kostných šípov (3 kruhy po 110 px naraz, 1.0 s varovanie -> 6 HP)
        const val ARROW_RAIN_INITIAL_DELAY_SECONDS: Float = 4.50f
        const val ARROW_RAIN_COOLDOWN_SECONDS: Float = 6.50f
        const val ARROW_RAIN_CAST_SECONDS: Float = 0.40f
        const val ARROW_RAIN_ZONE_COUNT: Int = 3
        const val ARROW_RAIN_SIDE_OFFSET_PX: Float = 305f
        const val ARROW_RAIN_SIDE_ANGLE_DEG: Float = 65f

        /**
         * Základná definícia vlastností bossa Dread Huntsman.
         */
        val BASE_CONFIG = EnemyBaseConfig(
            typeId = "dread_huntsman_boss",
            name = BOSS_NAME,
            isBoss = true,
            baseHp = DraugrBonebow.BASE_CONFIG.baseHp * HP_MULTIPLIER_OF_DRAUGR_BONEBOW,
            baseSpeed = BASE_SPEED,
            baseDamagePerSecond = BASE_CONTACT_DAMAGE,
            baseCritChance = BASE_CRIT_CHANCE,
            baseRadius = DraugrBonebow.BASE_CONFIG.baseRadius * SIZE_MULTIPLIER,
            hpScaleSourceTypeId = DraugrBonebow.BASE_CONFIG.typeId,
            hpScaleMultiplier = HP_MULTIPLIER_OF_DRAUGR_BONEBOW,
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
            requiredKillsTypeId = DraugrBonebow.BASE_CONFIG.typeId,
            requiredKillsCount = REQUIRED_DRAUGR_BONEBOW_KILLS,
        )
    }
}
