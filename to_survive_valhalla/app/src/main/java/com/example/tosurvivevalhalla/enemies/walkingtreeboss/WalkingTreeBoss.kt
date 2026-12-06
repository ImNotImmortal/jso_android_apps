package com.example.tosurvivevalhalla.enemies.walkingtreeboss

import com.example.tosurvivevalhalla.enemies.Enemy
import com.example.tosurvivevalhalla.enemies.EnemyTypeConfig
import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.player.Player
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Boss nepriateľ **Skorgmör** vychádzajúci z ideológie Walking Tree (hnijúci prastarý strom).
 * - Spawne sa 1× za hru po zabití 100 ks nepriateľov typu WalkingTree.
 * - Má 2,5× väčšie rozmery aj kolízny polomer ako WalkingTree.
 * - Pohybuje sa rovnakou rýchlosťou ako WalkingTree (140 px/s).
 * - Má 15-násobok aktuálnych škálovaných životov (HP) WalkingTree v momente svojho spawnu.
 * - Okolo seba šíri hnijúcu auru s dosahom 450 px, ktorá hráčovi udeľuje 2 HP každých 0,5 s.
 * - Pravidelne hádže kusy hnijúceho dreva pred hráča; po dopade zostane 10 s hnijúca aura (polomer 300 px).
 * - Tretí útok: vždy keď mu HP klesne o 25 % (75 %, 50 %, 25 %), na 1,5 s sa zastaví a vypustí nekonečnú stenu
 *   z chápadla s hnijúcou aurou (pri 75 % a 50 % náhodne horizontálne alebo vertikálne, pri posledných 25 %
 *   vypustí horizontálne aj vertikálne naraz), cez ktorú hráč nemôže prejsť a ktorá zostáva až do smrti bossa.
 * - Nesie príznak `isBoss = true` a po smrti dropne červenú XP guličku (+1 celý level).
 */
data class TentacleCastSpec(
    val orientation: TentacleWallOrientation,
    val direction: Float,
)

class WalkingTreeBoss(
    x: Float = 0f,
    y: Float = 0f,
    hp: Int = Config.baseHp,
    maxHp: Int = hp,
    onDied: (Float, Float) -> Unit = { _, _ -> },
) : Enemy(
    typeId = Config.typeId,
    x = x,
    y = y,
    hp = hp,
    maxHp = maxHp,
    onDied = onDied
) {
    // Parametre hnijúcej aury okolo bossa
    var rotAuraRadius: Float = ROT_AURA_RADIUS
    var rotAuraDamage: Float = ROT_AURA_DAMAGE
    var rotAuraIntervalSeconds: Float = ROT_AURA_INTERVAL_SECONDS
    var rotAuraTimer: Float = 0f
    var isPlayerInRotAura: Boolean = false

    // Parametre útoku vrhania hnijúceho dreva pred hráča
    var woodThrowCooldownSeconds: Float = WOOD_THROW_COOLDOWN_SECONDS
    var woodThrowTimer: Float = WOOD_THROW_INITIAL_DELAY_SECONDS
    var woodThrowMaxRange: Float = WOOD_THROW_MAX_RANGE
    var woodThrowLeadMovingDistance: Float = WOOD_THROW_LEAD_MOVING_DISTANCE
    var woodThrowLeadIdleDistance: Float = WOOD_THROW_LEAD_IDLE_DISTANCE

    // Parametre tretieho útoku: pri 75 % a 50 % HP vypustí náhodne 1 smer (H alebo V),
    // pri poslednom prahu 25 % HP vypustí horizontálne aj vertikálne naraz
    var nextTentacleHpThreshold: Float = 1f - TENTACLE_HP_THRESHOLD_STEP
    var tentacleCastDurationSeconds: Float = TENTACLE_CAST_DURATION_SECONDS
    var isCastingTentacleWall: Boolean = false
    var tentacleCastElapsedSeconds: Float = 0f
    val activeTentacleCastSpecs: MutableList<TentacleCastSpec> = mutableListOf()

    // Výber orientácie steny pre 75 % a 50 % prah (predvolene 50/50 H alebo V; prepísateľné v testoch)
    var tentacleOrientationSelector: () -> TentacleWallOrientation = {
        if (Random.nextBoolean()) TentacleWallOrientation.HORIZONTAL else TentacleWallOrientation.VERTICAL
    }

    val tentacleCastProgress: Float
        get() = if (!isCastingTentacleWall || tentacleCastDurationSeconds <= 0f) {
            0f
        } else {
            (tentacleCastElapsedSeconds / tentacleCastDurationSeconds).coerceIn(0f, 1f)
        }

    init {
        speed = Config.speed
        radius = Config.radius
        attackDamage = Config.damagePerSecond
        critChance = Config.critChance
        isBoss = true
    }

    /**
     * Počas 1,5-sekundového vyvolávania steny z chápadla sa boss zastaví a nepohybuje sa k hráčovi.
     */
    override fun update(deltaTime: Float, targetX: Float, targetY: Float, playerRadius: Float) {
        if (!isAlive) return

        if (isCastingTentacleWall) {
            if (attackCooldownTimer > 0f) {
                attackCooldownTimer = (attackCooldownTimer - deltaTime).coerceAtLeast(0f)
            }
            isMoving = false
            val horizSpec = activeTentacleCastSpecs.firstOrNull { it.orientation == TentacleWallOrientation.HORIZONTAL }
            if (horizSpec != null) {
                isFacingRight = horizSpec.direction >= 0f
            }
            animTime += deltaTime * 5.0f
            return
        }

        super.update(deltaTime, targetX, targetY, playerRadius)
    }

    /**
     * Ak sa hráč nachádza v dosahu hnijúcej aury (450 px), každých 0,5 s mu udelí 2 HP poškodenie.
     */
    override fun updateAuraDamage(deltaTime: Float, player: Player) {
        if (!isAlive || player.isDead) {
            isPlayerInRotAura = false
            rotAuraTimer = 0f
            return
        }

        val dx = player.x - x
        val dy = player.y - y
        val distSq = dx * dx + dy * dy
        val auraDistSq = rotAuraRadius * rotAuraRadius

        if (distSq <= auraDistSq) {
            isPlayerInRotAura = true
            rotAuraTimer += deltaTime
            while (rotAuraTimer >= rotAuraIntervalSeconds && !player.isDead) {
                rotAuraTimer -= rotAuraIntervalSeconds
                player.takeDamage(rotAuraDamage)
            }
        } else {
            isPlayerInRotAura = false
            rotAuraTimer = 0f
        }
    }

    /**
     * Aktualizuje časovač vrhania kusov hnijúceho dreva pred hráča, aby mal hráč možnosť uhnúť sa.
     * Pri pripravenosti útoku zavolá [onThrowWood] s novou inštanciou [RottingWoodAttack].
     */
    fun updateRottingWoodThrow(
        deltaTime: Float,
        player: Player,
        onThrowWood: (RottingWoodAttack) -> Unit,
    ) {
        if (!isAlive || player.isDead || isCastingTentacleWall) return

        woodThrowTimer -= deltaTime
        if (woodThrowTimer > 0f) return

        val dx = player.x - x
        val dy = player.y - y
        if (dx * dx + dy * dy > woodThrowMaxRange * woodThrowMaxRange) {
            woodThrowTimer = 0f
            return
        }

        // Vypočítame cieľ pred hráčom (podľa smeru pohybu alebo pohľadu), aby sa mohol vyhnúť
        val velLen = sqrt(player.currentVelX * player.currentVelX + player.currentVelY * player.currentVelY)
        val targetX: Float
        val targetY: Float
        if (velLen > 20f) {
            val dirX = player.currentVelX / velLen
            val dirY = player.currentVelY / velLen
            targetX = player.x + dirX * woodThrowLeadMovingDistance
            targetY = player.y + dirY * woodThrowLeadMovingDistance
        } else {
            val facingDir = if (player.isFacingRight) 1f else -1f
            targetX = player.x + facingDir * woodThrowLeadIdleDistance
            targetY = player.y
        }

        onThrowWood(
            RottingWoodAttack(
                startX = x,
                startY = y - radius * 0.45f,
                targetX = targetX,
                targetY = targetY
            )
        )
        woodThrowTimer = woodThrowCooldownSeconds
    }

    /**
     * Tretí útok bossa: vždy keď mu HP klesne o 25 % (75 %, 50 %, 25 %), zastaví sa na 1,5 sekundy:
     * - Pri 75 % a 50 % HP vytvorí 1 nekonečnú stenu z chápadla (náhodne horizontálne alebo vertikálne).
     * - Pri poslednom prahu 25 % HP vytvorí horizontálnu AJ vertikálnu nekonečnú stenu naraz.
     */
    fun updateTentacleWallAttack(
        deltaTime: Float,
        player: Player,
        onSpawnTentacleWall: (TentacleWallBarrier) -> Unit,
    ) {
        if (!isAlive || player.isDead) {
            isCastingTentacleWall = false
            tentacleCastElapsedSeconds = 0f
            activeTentacleCastSpecs.clear()
            return
        }

        if (isCastingTentacleWall) {
            tentacleCastElapsedSeconds += deltaTime
            if (tentacleCastElapsedSeconds >= tentacleCastDurationSeconds) {
                val specsToSpawn = activeTentacleCastSpecs.toList()
                isCastingTentacleWall = false
                tentacleCastElapsedSeconds = 0f
                activeTentacleCastSpecs.clear()
                for (spec in specsToSpawn) {
                    onSpawnTentacleWall(
                        TentacleWallBarrier(
                            ownerBoss = this,
                            originX = x,
                            originY = y,
                            orientation = spec.orientation,
                            direction = spec.direction
                        )
                    )
                }
            }
            return
        }

        if (maxHp <= 0 || nextTentacleHpThreshold <= 0.01f) return

        val hpRatio = hp.toFloat() / maxHp.toFloat()
        if (hpRatio <= nextTentacleHpThreshold + 0.0001f) {
            val triggeredThreshold = nextTentacleHpThreshold
            nextTentacleHpThreshold = (nextTentacleHpThreshold - TENTACLE_HP_THRESHOLD_STEP).coerceAtLeast(0f)
            isCastingTentacleWall = true
            tentacleCastElapsedSeconds = 0f
            activeTentacleCastSpecs.clear()

            val dirX = if (player.x >= x) 1f else -1f
            val dirY = if (player.y >= y) 1f else -1f
            val isFinal25PercentThreshold = triggeredThreshold <= TENTACLE_HP_THRESHOLD_STEP + 0.001f

            if (isFinal25PercentThreshold) {
                // Posledný prah (25 % HP) -> vykastí horizontálne AJ vertikálne naraz
                activeTentacleCastSpecs.add(TentacleCastSpec(TentacleWallOrientation.HORIZONTAL, dirX))
                activeTentacleCastSpecs.add(TentacleCastSpec(TentacleWallOrientation.VERTICAL, dirY))
                isFacingRight = dirX >= 0f
            } else {
                // Prvé dva razy (75 % a 50 % HP) -> vždy len jeden náhodný smer
                val orientation = tentacleOrientationSelector()
                val direction = when (orientation) {
                    TentacleWallOrientation.HORIZONTAL -> dirX
                    TentacleWallOrientation.VERTICAL -> dirY
                }
                activeTentacleCastSpecs.add(TentacleCastSpec(orientation, direction))
                if (orientation == TentacleWallOrientation.HORIZONTAL) {
                    isFacingRight = direction >= 0f
                }
            }
            isMoving = false
        }
    }

    companion object {
        const val SIZE_MULTIPLIER: Float = 2.5f
        const val HP_MULTIPLIER_OF_WALKING_TREE: Int = 15
        const val REQUIRED_WALKING_TREE_KILLS: Int = 100

        // Hnijúca aura (dosah 450 px, 2 HP každých 0,5 s)
        const val ROT_AURA_RADIUS: Float = 450f
        const val ROT_AURA_DAMAGE: Float = 2.0f
        const val ROT_AURA_INTERVAL_SECONDS: Float = 0.5f

        // Útok vrhania hnijúceho dreva pred hráča
        const val WOOD_THROW_COOLDOWN_SECONDS: Float = 2.5f
        const val WOOD_THROW_INITIAL_DELAY_SECONDS: Float = 2.0f
        const val WOOD_THROW_MAX_RANGE: Float = 1200f
        const val WOOD_THROW_LEAD_MOVING_DISTANCE: Float = 160f
        const val WOOD_THROW_LEAD_IDLE_DISTANCE: Float = 95f

        // Tretí útok: pri každom poklese HP o 25 % zastavenie na 1,5 s a horizontálna/vertikálna nekonečná stena
        const val TENTACLE_CAST_DURATION_SECONDS: Float = 1.5f
        const val TENTACLE_HP_THRESHOLD_STEP: Float = 0.25f

        const val BOSS_NAME: String = "Skorgmör"

        /**
         * Konfigurácia a spawn pravidlá pre bossa Skorgmör (Walking Tree Boss).
         */
        val Config = EnemyTypeConfig(
            typeId = "walking_tree_boss",
            name = BOSS_NAME,
            baseHp = WalkingTree.Config.baseHp * HP_MULTIPLIER_OF_WALKING_TREE,
            startTimeSeconds = 0f,
            spawnIntervalSeconds = 0f,
            warmupDurationSeconds = 0f,
            warmupSpawnQuantity = 1,
            targetSpawnQuantity = 1,
            endTimeSeconds = null,
            endPlayerLevel = null,
            maxTotalSpawns = 1,
            maxActiveCount = 1,
            requiredKillsTypeId = WalkingTree.Config.typeId,
            requiredKillsCount = REQUIRED_WALKING_TREE_KILLS,
            hpScaleSourceTypeId = WalkingTree.Config.typeId,
            hpScaleMultiplier = HP_MULTIPLIER_OF_WALKING_TREE,
            isBoss = true,
            speed = WalkingTree.Config.speed,
            damagePerSecond = 3.0f,
            critChance = 0f,
            radius = WalkingTree.Config.radius * SIZE_MULTIPLIER
        )
    }
}
