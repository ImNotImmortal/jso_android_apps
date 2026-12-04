package com.example.tosurvivevalhalla.equipment.active.chainlightning

import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Reprezentuje vizuálnu animáciu realistického cikcakovitého elektrického blesku so postupným šírením a vetvením vo svete.
 */
class ChainLightningBoltEffect(
    // Zoznam hlavných uzlov nepriateľov (x, y)
    val points: List<Pair<Float, Float>>,

    // Trvanie animácie blesku (0.50 sekundy)
    var lifetime: Float = 0.50f,
    val maxLifetime: Float = 0.50f
) {
    var isActive: Boolean = true

    // Predgenerované cikcakovité pod-úseky blesku
    val jaggedSegments: List<Pair<Pair<Float, Float>, Pair<Float, Float>>>

    // Predgenerované bočné elektrické vetvy (pár bodov + index rodičovského úseku)
    val branchSegments: List<Triple<Pair<Float, Float>, Pair<Float, Float>, Int>>

    init {
        val segs = mutableListOf<Pair<Pair<Float, Float>, Pair<Float, Float>>>()
        val branches = mutableListOf<Triple<Pair<Float, Float>, Pair<Float, Float>, Int>>()

        for (i in 0 until points.size - 1) {
            val p1 = points[i]
            val p2 = points[i + 1]

            val dx = p2.first - p1.first
            val dy = p2.second - p1.second
            val dist = sqrt(dx * dx + dy * dy)

            if (dist > 1f) {
                val nx = -dy / dist // Kolmý vektor pre cikcakovitý posun
                val ny = dx / dist

                val steps = (dist / 30f).toInt().coerceIn(3, 9)
                var prevPoint = p1

                for (s in 1 until steps) {
                    val frac = s.toFloat() / steps
                    val baseX = p1.first + dx * frac
                    val baseY = p1.second + dy * frac

                    val offset = (Random.nextFloat() - 0.5f) * (dist * 0.20f).coerceAtMost(36f)
                    val currPoint = Pair(baseX + nx * offset, baseY + ny * offset)

                    val segIndex = segs.size
                    segs.add(Pair(prevPoint, currPoint))

                    // Náhodné vytvorenie malej bočnej elektrickej vetvy (fork)
                    if (Random.nextFloat() < 0.40f) {
                        val branchLen = 22f + Random.nextFloat() * 32f
                        val branchDir = if (Random.nextBoolean()) 1f else -1f
                        val branchEnd = Pair(
                            currPoint.first + (nx * branchDir + (Random.nextFloat() - 0.5f)) * branchLen,
                            currPoint.second + (ny * branchDir + (Random.nextFloat() - 0.5f)) * branchLen
                        )
                        branches.add(Triple(currPoint, branchEnd, segIndex))
                    }

                    prevPoint = currPoint
                }

                segs.add(Pair(prevPoint, p2))
            } else {
                segs.add(Pair(p1, p2))
            }
        }

        jaggedSegments = segs
        branchSegments = branches
    }

    /**
     * Odčítava čas animácie bleskového výboja pre plynulé zhasínanie elektrickej stopy.
     */
    fun update(deltaTime: Float) {
        lifetime -= deltaTime
        if (lifetime <= 0f) {
            isActive = false
        }
    }
}
