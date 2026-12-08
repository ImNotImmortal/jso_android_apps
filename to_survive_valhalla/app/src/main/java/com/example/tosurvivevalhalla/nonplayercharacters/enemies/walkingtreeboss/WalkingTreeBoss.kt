package com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss

import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyBaseConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.EnemyTypeConfig
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.player.Player
import kotlin.math.sqrt
import kotlin.random.Random

data class TentacleCastSpec(
    val orientation: TentacleWallOrientation,
    val direction: Float,
)

class WalkingTreeBoss(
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
    var rotAuraRadius: Float = ROT_AURA_RADIUS
    var rotAuraDamage: Float = ROT_AURA_DAMAGE
    var rotAuraIntervalSeconds: Float = ROT_AURA_INTERVAL_SECONDS
    var rotAuraTimer: Float = 0f
    var isPlayerInRotAura: Boolean = false

    var woodThrowCooldownSeconds: Float = WOOD_THROW_COOLDOWN_SECONDS
    var woodThrowTimer: Float = WOOD_THROW_INITIAL_DELAY_SECONDS
    var woodThrowMaxRange: Float = WOOD_THROW_MAX_RANGE
    var woodThrowLeadMovingDistance: Float = WOOD_THROW_LEAD_MOVING_DISTANCE
    var woodThrowLeadIdleDistance: Float = WOOD_THROW_LEAD_IDLE_DISTANCE

    var nextTentacleHpThreshold: Float = 1f - TENTACLE_HP_THRESHOLD_STEP
    var tentacleCastDurationSeconds: Float = TENTACLE_CAST_DURATION_SECONDS
    var isCastingTentacleWall: Boolean = false
    var tentacleCastElapsedSeconds: Float = 0f
    val activeTentacleCastSpecs: MutableList<TentacleCastSpec> = mutableListOf()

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
        name = BASE_CONFIG.name
        speed = BASE_CONFIG.baseSpeed
        radius = BASE_CONFIG.baseRadius
        attackDamage = BASE_CONFIG.baseDamagePerSecond
        critChance = BASE_CONFIG.baseCritChance
        isBoss = true
    }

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
                activeTentacleCastSpecs.add(TentacleCastSpec(TentacleWallOrientation.HORIZONTAL, dirX))
                activeTentacleCastSpecs.add(TentacleCastSpec(TentacleWallOrientation.VERTICAL, dirY))
                isFacingRight = dirX >= 0f
            } else {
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

        const val ROT_AURA_RADIUS: Float = 450f
        const val ROT_AURA_DAMAGE: Float = 2.0f
        const val ROT_AURA_INTERVAL_SECONDS: Float = 0.5f

        const val WOOD_THROW_COOLDOWN_SECONDS: Float = 2.5f
        const val WOOD_THROW_INITIAL_DELAY_SECONDS: Float = 2.0f
        const val WOOD_THROW_MAX_RANGE: Float = 1200f
        const val WOOD_THROW_LEAD_MOVING_DISTANCE: Float = 160f
        const val WOOD_THROW_LEAD_IDLE_DISTANCE: Float = 95f

        const val TENTACLE_CAST_DURATION_SECONDS: Float = 1.5f
        const val TENTACLE_HP_THRESHOLD_STEP: Float = 0.25f

        const val BOSS_NAME: String = "Skorgmör"

        /**
         * Základná definícia vlastností bossa Skorgmör (Walking Tree Boss).
         */
        val BASE_CONFIG = EnemyBaseConfig(
            typeId = "walking_tree_boss",
            name = BOSS_NAME,
            isBoss = true,
            baseHp = WalkingTree.BASE_CONFIG.baseHp * HP_MULTIPLIER_OF_WALKING_TREE,
            baseSpeed = WalkingTree.BASE_CONFIG.baseSpeed,
            baseDamagePerSecond = 3.0f,
            baseCritChance = 0f,
            baseRadius = WalkingTree.BASE_CONFIG.baseRadius * SIZE_MULTIPLIER,
            hpScaleSourceTypeId = WalkingTree.BASE_CONFIG.typeId,
            hpScaleMultiplier = HP_MULTIPLIER_OF_WALKING_TREE
        )

        val Config = EnemyTypeConfig(
            baseConfig = BASE_CONFIG,
            spawnIntervalSeconds = 0f,
            warmupDurationSeconds = 0f,
            warmupSpawnQuantity = 1,
            targetSpawnQuantity = 1,
            maxTotalSpawns = 1,
            maxActiveCount = 1,
            requiredKillsTypeId = WalkingTree.BASE_CONFIG.typeId,
            requiredKillsCount = REQUIRED_WALKING_TREE_KILLS
        )
    }
}
