package com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyBaseConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runestoneconstruct.RunestoneConstruct
import com.example.tosurvivevalhalla.player.Player
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Aktuálne prebiehajúca schopnosť bossa **Runarok**.
 */
enum class RunarokAttackType {
    NONE,
    ROTATING_RUNE_BEAMS,
    SEISMIC_RING,
    RUNE_MINE,
}

/**
 * Boss nepriateľ — **Runarok** (*Prastarý Runový Titán*), vychádzajúci z bežného [RunestoneConstruct]
 * a vizuálneho návrhu B1 *Ancient Runestone Titan*.
 *
 * Základné vlastnosti:
 * - Veľkosť / polomer: `2×` oproti bežnému [RunestoneConstruct] (`100 px`).
 * - HP: `15×` aktuálne škálované HP [RunestoneConstruct] (`360 HP` na Lvl 1 v `0 s`).
 * - Rýchlosť: `95 px/s` (pri zosielaní špeciálnych útokov sa zastaví na mieste).
 * - 3 špeciálne útoky:
 *   1. **Rotujúce runové lúče:** Zastaví sa na `3.0 s` a vysiela `2` protiľahlé modré energetické
 *      lúče (`dĺžka 340 px`), ktoré sa pomaly otáčajú okolo golema (`3.0 HP / 0.4 s`).
 *   2. **Seizmický kruh:** Udrie päsťami do zeme a vytvorí expandujúci prstenec energie
 *      ([SeismicRingWave], `polomer 80 → 360 px`, `5.0 HP`), ktorý sa šíri von.
 *   3. **Runová mína:** Položí na zem svietiaci kamenný znak ([RunestoneMine]), ktorý zostane uložený
 *      `10.0 s` a vybuchne po uplynutí tohto času alebo pri stúpení hráča (`polomer 100 px`, `6.0 HP`
 *      hráčovi aj nepriateľom v dosahu). Pri poklese HP bossa na `50 %` a menej položí naraz **3 míny**.
 */
class RunarokBoss(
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
    // --- Aktívny stav špeciálnych útokov ---
    var activeAttack: RunarokAttackType = RunarokAttackType.NONE
        private set
    var attackElapsedSeconds: Float = 0f
        private set

    // --- Útok 1: Rotujúce runové lúče (3.0 s zastavenie, 2 protiľahlé lúče 340 px, 3 HP / 0.4 s) ---
    var rotatingBeamsDurationSeconds: Float = ROTATING_BEAMS_DURATION_SECONDS
    var rotatingBeamsCooldownSeconds: Float = ROTATING_BEAMS_COOLDOWN_SECONDS
    var rotatingBeamsCooldownTimer: Float = ROTATING_BEAMS_INITIAL_DELAY_SECONDS
    var rotatingBeamsLength: Float = ROTATING_BEAMS_LENGTH
    var rotatingBeamsHalfWidth: Float = ROTATING_BEAMS_HALF_WIDTH
    var rotatingBeamsAngularSpeedRad: Float = ROTATING_BEAMS_ANGULAR_SPEED_RAD
    var rotatingBeamsDamage: Float = ROTATING_BEAMS_DAMAGE
    var rotatingBeamsTickIntervalSeconds: Float = ROTATING_BEAMS_TICK_INTERVAL_SECONDS
    var rotatingBeamsTriggerRange: Float = ROTATING_BEAMS_TRIGGER_RANGE

    var beamAngleRad: Float = 0f
        private set
    var beamDamageTickTimer: Float = 0f
        private set

    // --- Útok 2: Seizmický kruh (úder päsťami -> expandujúci prstenec 80 -> 360 px, 5 HP) ---
    var seismicSlamWindupSeconds: Float = SEISMIC_SLAM_WINDUP_SECONDS
    var seismicSlamRecoverySeconds: Float = SEISMIC_SLAM_RECOVERY_SECONDS
    var seismicRingCooldownSeconds: Float = SEISMIC_RING_COOLDOWN_SECONDS
    var seismicRingCooldownTimer: Float = SEISMIC_RING_INITIAL_DELAY_SECONDS
    var seismicRingStartRadius: Float = SeismicRingWave.DEFAULT_START_RADIUS
    var seismicRingEndRadius: Float = SeismicRingWave.DEFAULT_END_RADIUS
    var seismicRingDurationSeconds: Float = SeismicRingWave.DEFAULT_DURATION_SECONDS
    var seismicRingHalfWidth: Float = SeismicRingWave.DEFAULT_RING_HALF_WIDTH
    var seismicRingDamage: Float = SeismicRingWave.DEFAULT_DAMAGE
    var seismicRingTriggerRange: Float = SEISMIC_RING_TRIGGER_RANGE

    var seismicWaveSpawned: Boolean = false
        private set

    // --- Útok 3: Runová mína (položený kamenný znak -> uložený 10 s, výbuch po 10 s alebo pri stúpení, 100 px, 6 HP hráčovi aj nepriateľom; <= 50 % HP -> 3 míny) ---
    var runeMineCastSeconds: Float = RUNE_MINE_CAST_SECONDS
    var runeMineCooldownSeconds: Float = RUNE_MINE_COOLDOWN_SECONDS
    var runeMineCooldownTimer: Float = RUNE_MINE_INITIAL_DELAY_SECONDS
    var runeMineFuseSeconds: Float = RunestoneMine.DEFAULT_FUSE_DURATION_SECONDS
    var runeMineTriggerRadius: Float = RunestoneMine.DEFAULT_TRIGGER_RADIUS
    var runeMineExplosionRadius: Float = RunestoneMine.DEFAULT_EXPLOSION_RADIUS
    var runeMineDamage: Float = RunestoneMine.DEFAULT_DAMAGE
    var runeMineTriggerRange: Float = RUNE_MINE_TRIGGER_RANGE
    var runeMinePlacementOffset: Float = RUNE_MINE_PLACEMENT_OFFSET_PX
    var runeMineMaxCastDistance: Float = RUNE_MINE_MAX_CAST_DISTANCE_PX
    var runeMineTripleHpThresholdRatio: Float = RUNE_MINE_TRIPLE_HP_THRESHOLD_RATIO
    var runeMineEnragedCount: Int = RUNE_MINE_ENRAGED_COUNT
    var runeMineSideSpreadOffset: Float = RUNE_MINE_SIDE_SPREAD_OFFSET_PX
    var runeMineSideAngleDeg: Float = RUNE_MINE_SIDE_ANGLE_DEG

    /**
     * Či už životy bossa klesli na `50 %` alebo menej (vtedy Runová mína položí 3 míny namiesto 1).
     */
    val isEnragedMinePhase: Boolean
        get() = maxHp > 0 && hp.toFloat() <= maxHp.toFloat() * runeMineTripleHpThresholdRatio

    /**
     * Aktuálny počet položených mín pri zoslaní schopnosti Runová mína (`1` nad `50 % HP`, `3` pri `<= 50 % HP`).
     */
    val currentRuneMineCount: Int
        get() = if (isEnragedMinePhase) runeMineEnragedCount.coerceAtLeast(1) else 1

    val isChannelingBeams: Boolean
        get() = activeAttack == RunarokAttackType.ROTATING_RUNE_BEAMS

    val isPreparingSeismicRing: Boolean
        get() = activeAttack == RunarokAttackType.SEISMIC_RING && !seismicWaveSpawned

    val isRecoveringSeismicRing: Boolean
        get() = activeAttack == RunarokAttackType.SEISMIC_RING && seismicWaveSpawned

    val isCastingRuneMine: Boolean
        get() = activeAttack == RunarokAttackType.RUNE_MINE

    val seismicWindupProgress: Float
        get() = if (!isPreparingSeismicRing || seismicSlamWindupSeconds <= 0f) {
            0f
        } else {
            (attackElapsedSeconds / seismicSlamWindupSeconds).coerceIn(0f, 1f)
        }

    val seismicRecoveryProgress: Float
        get() = if (!isRecoveringSeismicRing || seismicSlamRecoverySeconds <= 0f) {
            0f
        } else {
            ((attackElapsedSeconds - seismicSlamWindupSeconds) / seismicSlamRecoverySeconds).coerceIn(0f, 1f)
        }

    val beamProgress: Float
        get() = if (!isChannelingBeams || rotatingBeamsDurationSeconds <= 0f) {
            0f
        } else {
            (attackElapsedSeconds / rotatingBeamsDurationSeconds).coerceIn(0f, 1f)
        }

    val runeMineCastProgress: Float
        get() = if (!isCastingRuneMine || runeMineCastSeconds <= 0f) {
            0f
        } else {
            (attackElapsedSeconds / runeMineCastSeconds).coerceIn(0f, 1f)
        }

    init {
        name = BASE_CONFIG.name
        speed = BASE_CONFIG.baseSpeed
        radius = BASE_CONFIG.baseRadius
        attackDamage = BASE_CONFIG.baseDamagePerSecond
        critChance = BASE_CONFIG.baseCritChance
        attackCooldownDuration = BASE_CONFIG.attackCooldownDuration
        isBoss = true
    }

    /**
     * Aktualizuje pohyb bossa k hráčovi. Počas zosielania ktoréhokoľvek zo 3 špeciálnych útokov
     * (vrátane `3.0 s` rotujúcich runových lúčov) zostáva boss zastavený na mieste.
     */
    override fun update(deltaTime: Float, targetX: Float, targetY: Float, playerRadius: Float) {
        if (!isAlive) return

        if (activeAttack != RunarokAttackType.NONE) {
            updateHowlBuff(deltaTime)
            if (attackCooldownTimer > 0f) {
                attackCooldownTimer = (attackCooldownTimer - deltaTime).coerceAtLeast(0f)
            }
            isMoving = false
            animTime += deltaTime * 3.0f

            val dx = targetX - x
            val dy = targetY - y
            if (dx > 1f) {
                isFacingRight = true
            } else if (dx < -1f) {
                isFacingRight = false
            }

            val distance = sqrt((dx * dx) + (dy * dy))
            val minDistance = playerRadius + radius
            if (distance in 0.001f..<minDistance) {
                val overlap = minDistance - distance
                val angle = atan2(dy, dx)
                x -= cos(angle) * overlap
                y -= sin(angle) * overlap
            }
            return
        }

        super.update(deltaTime, targetX, targetY, playerRadius)
    }

    /**
     * Riadi všetky 3 špeciálne útoky bossa **Runarok**:
     * 1. **Rotujúce runové lúče** (`3.0 s`, `2` protiľahlé lúče dĺžky `340 px`, `3.0 HP / 0.4 s`)
     * 2. **Seizmický kruh** (`polomer 80 → 360 px`, `5.0 HP`)
     * 3. **Runová mína** (kamenný znak uložený `10.0 s`, vybuchuje po `10.0 s` alebo pri stúpení hráča, `100 px`, `6.0 HP` hráčovi aj nepriateľom)
     */
    fun updateSpecialAttacks(
        deltaTime: Float,
        player: Player,
        onSpawnSeismicRing: (SeismicRingWave) -> Unit,
        onSpawnRuneMine: (RunestoneMine) -> Unit,
    ) {
        if (!isAlive || player.isDead || deltaTime <= 0f) {
            if (!isAlive) {
                activeAttack = RunarokAttackType.NONE
            }
            return
        }

        if (activeAttack != RunarokAttackType.NONE) {
            when (activeAttack) {
                RunarokAttackType.ROTATING_RUNE_BEAMS -> updateRotatingBeams(deltaTime, player)
                RunarokAttackType.SEISMIC_RING -> updateSeismicRingCast(deltaTime, onSpawnSeismicRing)
                RunarokAttackType.RUNE_MINE -> updateRuneMineCast(deltaTime, player, onSpawnRuneMine)
                RunarokAttackType.NONE -> Unit
            }
            return
        }

        // Odpočet cooldownov všetkých 3 schopností
        if (rotatingBeamsCooldownTimer > 0f) {
            rotatingBeamsCooldownTimer = (rotatingBeamsCooldownTimer - deltaTime).coerceAtLeast(0f)
        }
        if (seismicRingCooldownTimer > 0f) {
            seismicRingCooldownTimer = (seismicRingCooldownTimer - deltaTime).coerceAtLeast(0f)
        }
        if (runeMineCooldownTimer > 0f) {
            runeMineCooldownTimer = (runeMineCooldownTimer - deltaTime).coerceAtLeast(0f)
        }

        val dx = player.x - x
        val dy = player.y - y
        val distance = sqrt((dx * dx) + (dy * dy))

        // Výber ďalšej pripravenej schopnosti podľa dosahu a priority
        when {
            rotatingBeamsCooldownTimer <= 0f && distance <= rotatingBeamsTriggerRange -> {
                startRotatingBeams(dx, dy)
            }
            seismicRingCooldownTimer <= 0f && distance <= seismicRingTriggerRange -> {
                startSeismicRing()
            }
            runeMineCooldownTimer <= 0f && distance <= runeMineTriggerRange -> {
                startRuneMine()
            }
        }
    }

    private fun startRotatingBeams(dx: Float, dy: Float) {
        activeAttack = RunarokAttackType.ROTATING_RUNE_BEAMS
        attackElapsedSeconds = 0f
        isMoving = false
        // Začneme s miernym uhlovým posunom (~45°) od hráča, aby mal hráč férovú šancu reagovať
        beamAngleRad = atan2(dy, dx) + (PI * 0.25).toFloat()
        beamDamageTickTimer = 0f
    }

    private fun updateRotatingBeams(deltaTime: Float, player: Player) {
        attackElapsedSeconds += deltaTime
        beamAngleRad += rotatingBeamsAngularSpeedRad * deltaTime

        if (beamDamageTickTimer > 0f) {
            beamDamageTickTimer = (beamDamageTickTimer - deltaTime).coerceAtLeast(0f)
        }

        if (!player.isDead && beamDamageTickTimer <= 0f && isPlayerHitByRotatingBeams(player)) {
            player.takeDamage(rotatingBeamsDamage)
            beamDamageTickTimer = rotatingBeamsTickIntervalSeconds
        }

        if (attackElapsedSeconds >= rotatingBeamsDurationSeconds) {
            finishAttack(RunarokAttackType.ROTATING_RUNE_BEAMS)
        }
    }

    /**
     * Overí, či sa hráč dotýka niektorého z 2 protiľahlých runových lúčov (`[-L, +L]` od stredu bossa).
     */
    fun isPlayerHitByRotatingBeams(player: Player): Boolean {
        val dirX = cos(beamAngleRad)
        val dirY = sin(beamAngleRad)
        val relX = player.x - x
        val relY = player.y - y

        // Projekcia pozície hráča na os oboch protiľahlých lúčov (úsečka od -length do +length)
        val proj = (relX * dirX + relY * dirY).coerceIn(-rotatingBeamsLength, rotatingBeamsLength)
        val closestX = x + dirX * proj
        val closestY = y + dirY * proj
        val distX = player.x - closestX
        val distY = player.y - closestY
        val hitDist = rotatingBeamsHalfWidth + player.radius
        return (distX * distX) + (distY * distY) <= hitDist * hitDist
    }

    private fun startSeismicRing() {
        activeAttack = RunarokAttackType.SEISMIC_RING
        attackElapsedSeconds = 0f
        seismicWaveSpawned = false
        isMoving = false
    }

    private fun updateSeismicRingCast(
        deltaTime: Float,
        onSpawnSeismicRing: (SeismicRingWave) -> Unit,
    ) {
        attackElapsedSeconds += deltaTime
        if (!seismicWaveSpawned && attackElapsedSeconds >= seismicSlamWindupSeconds) {
            seismicWaveSpawned = true
            onSpawnSeismicRing(
                SeismicRingWave(
                    x = x,
                    y = y,
                    startRadius = seismicRingStartRadius,
                    endRadius = seismicRingEndRadius,
                    durationSeconds = seismicRingDurationSeconds,
                    ringHalfWidth = seismicRingHalfWidth,
                    damage = seismicRingDamage,
                ),
            )
        }
        if (attackElapsedSeconds >= seismicSlamWindupSeconds + seismicSlamRecoverySeconds) {
            finishAttack(RunarokAttackType.SEISMIC_RING)
        }
    }

    private fun startRuneMine() {
        activeAttack = RunarokAttackType.RUNE_MINE
        attackElapsedSeconds = 0f
        isMoving = false
    }

    private fun updateRuneMineCast(
        deltaTime: Float,
        player: Player,
        onSpawnRuneMine: (RunestoneMine) -> Unit,
    ) {
        attackElapsedSeconds += deltaTime
        if (attackElapsedSeconds >= runeMineCastSeconds) {
            spawnRuneMines(player, onSpawnRuneMine)
            finishAttack(RunarokAttackType.RUNE_MINE)
        }
    }

    /**
     * Položí 1 Runovú mínu (nad 50 % HP) alebo 3 Runové míny v trojuholníkovej formácii okolo hráča
     * (pri poklese životov bossa na 50 % a menej).
     */
    private fun spawnRuneMines(
        player: Player,
        onSpawnRuneMine: (RunestoneMine) -> Unit,
    ) {
        val count = currentRuneMineCount
        val baseAngle = computeMineHeadingAngle(player)

        // 1. Hlavná mína v smere pohybu / pred hráčom
        val (primaryX, primaryY) = clampMineToBossRange(
            rawX = player.x + cos(baseAngle) * runeMinePlacementOffset,
            rawY = player.y + sin(baseAngle) * runeMinePlacementOffset,
        )
        onSpawnRuneMine(createMine(primaryX, primaryY))
        if (count <= 1) return

        // 2. a 3. Bočné míny v rozostupe po stranách hráča (bez prekryvu a mimo okamžitý trigger pod nohami)
        val sideAngleRad = (runeMineSideAngleDeg * PI / 180.0).toFloat()
        val sideCount = count - 1
        for (i in 0 until sideCount) {
            val angle = when {
                sideCount == 2 -> if (i == 0) baseAngle - sideAngleRad else baseAngle + sideAngleRad
                else -> baseAngle + (((2.0 * PI) * (i + 1)) / count).toFloat()
            }
            val sideX = player.x + cos(angle) * runeMineSideSpreadOffset
            val sideY = player.y + sin(angle) * runeMineSideSpreadOffset
            onSpawnRuneMine(createMine(sideX, sideY))
        }
    }

    private fun createMine(mineX: Float, mineY: Float): RunestoneMine {
        return RunestoneMine(
            x = mineX,
            y = mineY,
            fuseDurationSeconds = runeMineFuseSeconds,
            triggerRadius = runeMineTriggerRadius,
            explosionRadius = runeMineExplosionRadius,
            damage = runeMineDamage,
        )
    }

    private fun computeMineHeadingAngle(player: Player): Float {
        val velLenSq = (player.currentVelX * player.currentVelX) + (player.currentVelY * player.currentVelY)
        return if (player.isMoving && velLenSq > 0.0001f) {
            atan2(player.currentVelY, player.currentVelX)
        } else {
            val dx = x - player.x
            val dy = y - player.y
            if ((dx * dx) + (dy * dy) > 0.0001f) atan2(dy, dx) else 0f
        }
    }

    private fun clampMineToBossRange(rawX: Float, rawY: Float): Pair<Float, Float> {
        val relX = rawX - x
        val relY = rawY - y
        val relDist = sqrt((relX * relX) + (relY * relY))
        return if (relDist > runeMineMaxCastDistance && relDist > 0.001f) {
            val scale = runeMineMaxCastDistance / relDist
            (x + relX * scale) to (y + relY * scale)
        } else {
            rawX to rawY
        }
    }

    private fun finishAttack(type: RunarokAttackType) {
        activeAttack = RunarokAttackType.NONE
        attackElapsedSeconds = 0f
        seismicWaveSpawned = false

        when (type) {
            RunarokAttackType.ROTATING_RUNE_BEAMS -> {
                rotatingBeamsCooldownTimer = rotatingBeamsCooldownSeconds
                seismicRingCooldownTimer = maxOf(seismicRingCooldownTimer, MIN_GAP_AFTER_ATTACK_SECONDS)
                runeMineCooldownTimer = maxOf(runeMineCooldownTimer, MIN_GAP_AFTER_ATTACK_SECONDS)
            }
            RunarokAttackType.SEISMIC_RING -> {
                seismicRingCooldownTimer = seismicRingCooldownSeconds
                rotatingBeamsCooldownTimer = maxOf(rotatingBeamsCooldownTimer, MIN_GAP_AFTER_ATTACK_SECONDS)
                runeMineCooldownTimer = maxOf(runeMineCooldownTimer, MIN_GAP_AFTER_ATTACK_SECONDS)
            }
            RunarokAttackType.RUNE_MINE -> {
                runeMineCooldownTimer = runeMineCooldownSeconds
                rotatingBeamsCooldownTimer = maxOf(rotatingBeamsCooldownTimer, MIN_GAP_AFTER_ATTACK_SECONDS)
                seismicRingCooldownTimer = maxOf(seismicRingCooldownTimer, MIN_GAP_AFTER_ATTACK_SECONDS)
            }
            RunarokAttackType.NONE -> Unit
        }
    }

    override fun takeDamage(amount: Int) {
        super.takeDamage(amount)
        if (!isAlive) {
            activeAttack = RunarokAttackType.NONE
        }
    }

    companion object {
        const val BOSS_NAME: String = "Runarok"
        const val SIZE_MULTIPLIER: Float = 2.0f
        const val HP_MULTIPLIER_OF_RUNESTONE_CONSTRUCT: Int = 20
        const val REQUIRED_RUNESTONE_CONSTRUCT_KILLS: Int = 100
        const val BASE_SPEED: Float = RunestoneConstruct.BASE_SPEED
        const val BASE_CONTACT_DAMAGE: Float = RunestoneConstruct.BASE_ATTACK_DAMAGE
        const val BASE_CRIT_CHANCE: Float = RunestoneConstruct.BASE_CRIT_CHANCE
        const val ATTACK_COOLDOWN_SECONDS: Float = RunestoneConstruct.ATTACK_COOLDOWN_SECONDS

        const val MIN_GAP_AFTER_ATTACK_SECONDS: Float = 1.1f

        // 1. Rotujúce runové lúče (3.0 s zastavenie, 2 protiľahlé lúče dĺžky 340 px, 3 HP / 0.4 s)
        const val ROTATING_BEAMS_INITIAL_DELAY_SECONDS: Float = 2.4f
        const val ROTATING_BEAMS_COOLDOWN_SECONDS: Float = 8.0f
        const val ROTATING_BEAMS_DURATION_SECONDS: Float = 3.0f
        const val ROTATING_BEAMS_LENGTH: Float = 340f
        const val ROTATING_BEAMS_HALF_WIDTH: Float = 16f
        const val ROTATING_BEAMS_ANGULAR_SPEED_RAD: Float = 1.05f
        const val ROTATING_BEAMS_DAMAGE: Float = 3.0f
        const val ROTATING_BEAMS_TICK_INTERVAL_SECONDS: Float = 0.4f
        const val ROTATING_BEAMS_TRIGGER_RANGE: Float = 440f

        // 2. Seizmický kruh (úder päsťami do zeme -> expandujúci prstenec 80 -> 360 px, 5 HP)
        const val SEISMIC_RING_INITIAL_DELAY_SECONDS: Float = 1.1f
        const val SEISMIC_RING_COOLDOWN_SECONDS: Float = 6.0f
        const val SEISMIC_SLAM_WINDUP_SECONDS: Float = 0.45f
        const val SEISMIC_SLAM_RECOVERY_SECONDS: Float = 0.30f
        const val SEISMIC_RING_TRIGGER_RANGE: Float = 420f

        // 3. Runová mína (kamenný znak na zemi -> uložený 10 s, výbuch po 10 s alebo pri stúpení hráča, 100 px, 6 HP hráčovi aj nepriateľom; <= 50 % HP -> 3 míny)
        const val RUNE_MINE_INITIAL_DELAY_SECONDS: Float = 3.6f
        const val RUNE_MINE_COOLDOWN_SECONDS: Float = 5.2f
        const val RUNE_MINE_CAST_SECONDS: Float = 0.35f
        const val RUNE_MINE_TRIGGER_RANGE: Float = 520f
        const val RUNE_MINE_PLACEMENT_OFFSET_PX: Float = 110f
        const val RUNE_MINE_MAX_CAST_DISTANCE_PX: Float = 380f
        const val RUNE_MINE_TRIPLE_HP_THRESHOLD_RATIO: Float = 0.50f
        const val RUNE_MINE_ENRAGED_COUNT: Int = 3
        const val RUNE_MINE_SIDE_SPREAD_OFFSET_PX: Float = 210f
        const val RUNE_MINE_SIDE_ANGLE_DEG: Float = 115f

        /**
         * Základná definícia vlastností bossa Runarok (Prastarý Runový Titán).
         */
        val BASE_CONFIG = EnemyBaseConfig(
            typeId = "runarok_boss",
            name = BOSS_NAME,
            isBoss = true,
            baseHp = RunestoneConstruct.BASE_CONFIG.baseHp * HP_MULTIPLIER_OF_RUNESTONE_CONSTRUCT,
            baseSpeed = BASE_SPEED,
            baseDamagePerSecond = BASE_CONTACT_DAMAGE,
            baseCritChance = BASE_CRIT_CHANCE,
            baseRadius = RunestoneConstruct.BASE_CONFIG.baseRadius * SIZE_MULTIPLIER,
            attackCooldownDuration = ATTACK_COOLDOWN_SECONDS,
            hpScaleSourceTypeId = RunestoneConstruct.BASE_CONFIG.typeId,
            hpScaleMultiplier = HP_MULTIPLIER_OF_RUNESTONE_CONSTRUCT,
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
            requiredKillsTypeId = RunestoneConstruct.BASE_CONFIG.typeId,
            requiredKillsCount = REQUIRED_RUNESTONE_CONSTRUCT_KILLS,
        )
    }
}
