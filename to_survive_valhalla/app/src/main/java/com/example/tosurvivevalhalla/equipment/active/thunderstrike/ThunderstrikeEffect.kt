package com.example.tosurvivevalhalla.equipment.active.thunderstrike

import kotlin.math.PI
import kotlin.random.Random

/**
 * Vizuálny efekt blesku Thunderstrike udierajúceho vertikálne z oblohy priamo na cieľového nepriateľa.
 * Obsahuje prepočítanú zubatú vertikálnu dráhu z neba (skyX, skyY) po dopad (targetX, targetY),
 * bočné rozvetvenia a informáciu pre vykreslenie tlakovej vlny na zemi.
 */
class ThunderstrikeEffect(
    val targetX: Float,
    val targetY: Float,
    val skyX: Float,
    val skyY: Float,
    val impactRadius: Float,
    val isCrit: Boolean = false,
    val maxLifetime: Float = 0.45f
) {
    var lifetime: Float = maxLifetime
    var isActive: Boolean = true

    // Zlomené body hlavného kmeňa blesku z oblohy na zem
    val mainBoltPoints: List<Pair<Float, Float>>

    // Sekundárne vnútorné vlákno ovíjajúce hlavný stĺp blesku
    val secondaryBoltPoints: List<Pair<Float, Float>>

    // Bočné výboje smerujúce šikmo nadol: (bod1, bod2, index kroku)
    val branchSegments: List<Triple<Pair<Float, Float>, Pair<Float, Float>, Int>>

    // Prízemné elektrické iskry vystreľujúce radiálne z bodu dopadu: (uhol, dĺžka)
    val groundSparks: List<Pair<Float, Float>>

    init {
        val steps = 14
        val mainPts = mutableListOf<Pair<Float, Float>>()
        val secPts = mutableListOf<Pair<Float, Float>>()
        val branches = mutableListOf<Triple<Pair<Float, Float>, Pair<Float, Float>, Int>>()

        mainPts.add(Pair(skyX, skyY))
        secPts.add(Pair(skyX + (Random.nextFloat() - 0.5f) * 18f, skyY))

        val totalDx = targetX - skyX
        val totalDy = targetY - skyY

        for (step in 1 until steps) {
            val t = step.toFloat() / steps
            val baseX = skyX + totalDx * t
            val baseY = skyY + totalDy * t

            // Väčšie rozkmity v hornej a strednej časti, presnejšie smerovanie pri dopade
            val taper = 1f - (t * 0.45f)
            val jitterX = (Random.nextFloat() - 0.5f) * 74f * taper
            val jitterY = (Random.nextFloat() - 0.5f) * 18f

            val mx = baseX + jitterX
            val my = baseY + jitterY
            mainPts.add(Pair(mx, my))

            // Druhé jemné elektrické vlákno okolo hlavného blesku
            val sx = baseX + (Random.nextFloat() - 0.5f) * 44f * taper
            val sy = baseY + (Random.nextFloat() - 0.5f) * 14f
            secPts.add(Pair(sx, sy))

            // Bočné vetvy smerujúce nadol (charakteristické pre atmosférický blesk z mrakov)
            if (step in 2..(steps - 2) && Random.nextFloat() < 0.55f) {
                val side = if (Random.nextBoolean()) 1f else -1f
                val b1x = mx + side * (22f + Random.nextFloat() * 34f)
                val b1y = my + (35f + Random.nextFloat() * 55f)
                branches.add(Triple(Pair(mx, my), Pair(b1x, b1y), step))

                // Sub-vetva pokračujúca ešte nižšie
                if (Random.nextFloat() < 0.65f) {
                    val b2x = b1x + side * (16f + Random.nextFloat() * 32f) + (Random.nextFloat() - 0.5f) * 18f
                    val b2y = b1y + (28f + Random.nextFloat() * 48f)
                    branches.add(Triple(Pair(b1x, b1y), Pair(b2x, b2y), step + 1))
                }
            }
        }

        mainPts.add(Pair(targetX, targetY))
        secPts.add(Pair(targetX, targetY))

        mainBoltPoints = mainPts
        secondaryBoltPoints = secPts
        branchSegments = branches

        // Radiálne iskry v bode dopadu na zemi
        val sparkCount = if (isCrit) 10 else 7
        val sparks = mutableListOf<Pair<Float, Float>>()
        for (i in 0 until sparkCount) {
            val baseAngle = (i.toFloat() / sparkCount) * (2.0 * PI).toFloat()
            val angle = baseAngle + (Random.nextFloat() - 0.5f) * 0.45f
            val len = impactRadius * (0.55f + Random.nextFloat() * 0.65f)
            sparks.add(Pair(angle, len))
        }
        groundSparks = sparks
    }

    fun update(deltaTime: Float) {
        if (!isActive) return
        lifetime -= deltaTime
        if (lifetime <= 0f) {
            isActive = false
        }
    }
}
