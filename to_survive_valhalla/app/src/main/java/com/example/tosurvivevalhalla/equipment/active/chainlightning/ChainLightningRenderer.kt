package com.example.tosurvivevalhalla.equipment.active.chainlightning

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.tosurvivevalhalla.equipment.active.electricHash
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Zodpovedá za vykresľovanie vizuálnych efektov Reťazového Blesku (bleskové výboje, orby, ikona).
 */
class ChainLightningRenderer {
    // Znovupoužiteľné Paint a Path objekty pre Reťazový blesk (Seidr plazma v elektrickej modrej a žltej)
    private val clBlueGlowPaint = Paint().apply {
        color = Color.parseColor("#2979FF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val clCyanSheathPaint = Paint().apply {
        color = Color.parseColor("#00E5FF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val clYellowCorePaint = Paint().apply {
        color = Color.parseColor("#FFEE58")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val clWhiteHotPaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val clOrbBluePaint = Paint().apply {
        color = Color.parseColor("#2979FF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val clOrbYellowPaint = Paint().apply {
        color = Color.parseColor("#FFD600")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val clOrbWhitePaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val clPath = Path()

    /**
     * Vykreslí Reťazový Blesk v štýle Seidr plazmy v elektrických farbách (modrá + žltá):
     * 1. Hlavný viacvrstvový plazmový výboj,
     * 2. Druhé tenšie kmitajúce plazmové vlákno obopínajúce hlavný prúd medzi cieľmi,
     * 3. Rozvetvené elektrické výboje (forks),
     * 4. Trojvrstvové žiariace elektrické plazmové orby na každom zasiahnutom cieli.
     */
    fun drawBolt(canvas: Canvas, bolt: ChainLightningBoltEffect, scale: Float) {
        val alphaFraction = (bolt.lifetime / bolt.maxLifetime).coerceIn(0f, 1f)
        val animProgress = (1.0f - alphaFraction).coerceIn(0.01f, 1.0f)
        val propagationFrac = (animProgress / 0.40f).coerceIn(0.01f, 1.0f)

        val totalSegs = bolt.jaggedSegments.size
        if (totalSegs <= 0) return

        val instanceSeed = System.identityHashCode(bolt)
        val flickerTick = (animProgress * 12f).toInt()
        val baseSeed = instanceSeed xor (flickerTick * 51827)

        val rawSegIndex = totalSegs * propagationFrac
        val currentSegIndex = rawSegIndex.toInt().coerceIn(0, totalSegs - 1)
        val currentSegFrac = (rawSegIndex - currentSegIndex).coerceIn(0f, 1f)

        // 1. Hlavný hrubý plazmový lúč (modrá aura -> azúr -> elektrická žltá -> biely stred)
        clBlueGlowPaint.strokeWidth = 13.5f * scale
        clBlueGlowPaint.alpha = (alphaFraction * 165).toInt().coerceIn(0, 255)
        clCyanSheathPaint.strokeWidth = 7.2f * scale
        clCyanSheathPaint.alpha = (alphaFraction * 220).toInt().coerceIn(0, 255)
        clYellowCorePaint.strokeWidth = 3.8f * scale
        clYellowCorePaint.alpha = (alphaFraction * 245).toInt().coerceIn(0, 255)
        clWhiteHotPaint.strokeWidth = 1.8f * scale
        clWhiteHotPaint.alpha = (alphaFraction * 255).toInt().coerceIn(0, 255)

        clPath.reset()
        for (j in 0..currentSegIndex) {
            val seg = bolt.jaggedSegments[j]
            val p1 = seg.first
            val p2 = seg.second
            val endX = if (j == currentSegIndex) p1.first + (p2.first - p1.first) * currentSegFrac else p2.first
            val endY = if (j == currentSegIndex) p1.second + (p2.second - p1.second) * currentSegFrac else p2.second
            if (j == 0) {
                clPath.moveTo(p1.first, p1.second)
            }
            clPath.lineTo(endX, endY)
        }
        canvas.drawPath(clPath, clBlueGlowPaint)
        canvas.drawPath(clPath, clCyanSheathPaint)
        canvas.drawPath(clPath, clYellowCorePaint)
        canvas.drawPath(clPath, clWhiteHotPaint)

        // 2. Druhé tenšie kmitajúce plazmové vlákno obopínajúce každý preskok medzi uzlami
        val nodeCount = bolt.points.size
        if (nodeCount >= 2) {
            clBlueGlowPaint.strokeWidth = 5.5f * scale
            clBlueGlowPaint.alpha = (alphaFraction * 125).toInt().coerceIn(0, 255)
            clYellowCorePaint.strokeWidth = 2.0f * scale
            clYellowCorePaint.alpha = (alphaFraction * 215).toInt().coerceIn(0, 255)
            clWhiteHotPaint.strokeWidth = 0.9f * scale
            clWhiteHotPaint.alpha = (alphaFraction * 220).toInt().coerceIn(0, 255)

            val hops = nodeCount - 1
            for (k in 0 until hops) {
                val hopStartFrac = k.toFloat() / hops
                val hopEndFrac = (k + 1).toFloat() / hops
                if (propagationFrac <= hopStartFrac) break
                val hopProgress = ((propagationFrac - hopStartFrac) / (hopEndFrac - hopStartFrac)).coerceIn(0f, 1f)

                val p1 = bolt.points[k]
                val p2 = bolt.points[k + 1]
                val dx = p2.first - p1.first
                val dy = p2.second - p1.second
                val dist = sqrt(dx * dx + dy * dy)
                if (dist < 2f) continue

                val nx = -dy / dist
                val ny = dx / dist
                val weaveSteps = 6
                val maxAmp = (dist * 0.16f).coerceIn(14f * scale, 34f * scale)

                clPath.reset()
                clPath.moveTo(p1.first, p1.second)
                for (s in 1..weaveSteps) {
                    val u = (s.toFloat() / weaveSteps) * hopProgress
                    val envelope = sin(u * Math.PI.toFloat())
                    val jitter = electricHash(baseSeed + k * 193 + s * 41) * maxAmp * envelope
                    val wx = p1.first + dx * u + nx * jitter
                    val wy = p1.second + dy * u + ny * jitter
                    clPath.lineTo(wx, wy)
                }
                canvas.drawPath(clPath, clBlueGlowPaint)
                canvas.drawPath(clPath, clYellowCorePaint)
                canvas.drawPath(clPath, clWhiteHotPaint)
            }
        }

        // 3. Bočné elektrické vetvy (forks) v modro-žltej
        clBlueGlowPaint.strokeWidth = 5.2f * scale
        clBlueGlowPaint.alpha = (alphaFraction * 135).toInt().coerceIn(0, 255)
        clYellowCorePaint.strokeWidth = 2.2f * scale
        clYellowCorePaint.alpha = (alphaFraction * 200).toInt().coerceIn(0, 255)
        clWhiteHotPaint.strokeWidth = 1.0f * scale
        clWhiteHotPaint.alpha = (alphaFraction * 210).toInt().coerceIn(0, 255)

        for (branch in bolt.branchSegments) {
            if (branch.third <= currentSegIndex) {
                val p1 = branch.first
                val p2 = branch.second
                canvas.drawLine(p1.first, p1.second, p2.first, p2.second, clBlueGlowPaint)
                canvas.drawLine(p1.first, p1.second, p2.first, p2.second, clYellowCorePaint)
                canvas.drawLine(p1.first, p1.second, p2.first, p2.second, clWhiteHotPaint)
            }
        }

        // 4. Trojvrstvové žiariace elektrické plazmové orby na zasiahnutých uzloch
        val orbPulse = 0.88f + 0.24f * sin(animProgress * 18f)
        for (k in 0 until nodeCount) {
            val nodeFrac = k.toFloat() / (nodeCount - 1).coerceAtLeast(1)
            if (propagationFrac >= nodeFrac) {
                val pt = bolt.points[k]
                val isOrigin = (k == 0)
                val sizeMult = if (isOrigin) 0.65f else 1.0f

                // Vonkajšia mäkká elektrická modrá plazmová guľa
                clOrbBluePaint.color = Color.parseColor("#2979FF")
                clOrbBluePaint.alpha = (alphaFraction * 115).toInt().coerceIn(0, 255)
                canvas.drawCircle(pt.first, pt.second, 24f * scale * sizeMult * orbPulse, clOrbBluePaint)

                // Stredný azúrový prstenec plazmy
                clCyanSheathPaint.strokeWidth = 2.4f * scale
                clCyanSheathPaint.alpha = (alphaFraction * 170).toInt().coerceIn(0, 255)
                canvas.drawCircle(pt.first, pt.second, 15.5f * scale * sizeMult * orbPulse, clCyanSheathPaint)

                // Jasné elektrické žlté plazmové jadro
                clOrbYellowPaint.alpha = (alphaFraction * 215).toInt().coerceIn(0, 255)
                canvas.drawCircle(pt.first, pt.second, 11.5f * scale * sizeMult, clOrbYellowPaint)

                // Bielo-žeravý stred orbu
                clOrbWhitePaint.alpha = (alphaFraction * 255).toInt().coerceIn(0, 255)
                canvas.drawCircle(pt.first, pt.second, 5.2f * scale * sizeMult, clOrbWhitePaint)
            }
        }
    }

    /**
     * Vykreslí HUD / Level-Up ikonu Reťazového Blesku v štýle Seidr plazmy
     * v elektrických farbách (modrá + žltá): Z-reťazec preskakujúci medzi 4 žiariacimi plazmovými orbami.
     */
    fun drawIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width()

        val n0x = cx - size * 0.31f
        val n0y = cy - size * 0.29f
        val n1x = cx + size * 0.27f
        val n1y = cy - size * 0.17f
        val n2x = cx - size * 0.23f
        val n2y = cy + size * 0.17f
        val n3x = cx + size * 0.31f
        val n3y = cy + size * 0.29f

        // Z-cesta s ostrými elektrickými zlomami medzi 4 plazmovými orbami
        clPath.reset()
        clPath.moveTo(n0x, n0y)
        clPath.lineTo(cx - size * 0.04f, cy - size * 0.29f)
        clPath.lineTo(cx + size * 0.06f, cy - size * 0.17f)
        clPath.lineTo(n1x, n1y)
        clPath.lineTo(cx + size * 0.06f, cy + size * 0.03f)
        clPath.lineTo(cx - size * 0.06f, cy - size * 0.03f)
        clPath.lineTo(n2x, n2y)
        clPath.lineTo(cx + size * 0.02f, cy + size * 0.17f)
        clPath.lineTo(cx + size * 0.09f, cy + size * 0.29f)
        clPath.lineTo(n3x, n3y)

        // 1. Elektrická modrá žiara + azúrový obal + žlté jadro + biely stred
        clBlueGlowPaint.strokeWidth = size * 0.11f
        clBlueGlowPaint.alpha = 180
        clCyanSheathPaint.strokeWidth = size * 0.068f
        clCyanSheathPaint.alpha = 225
        clYellowCorePaint.strokeWidth = size * 0.038f
        clYellowCorePaint.alpha = 250
        clWhiteHotPaint.strokeWidth = size * 0.018f
        clWhiteHotPaint.alpha = 255

        canvas.drawPath(clPath, clBlueGlowPaint)
        canvas.drawPath(clPath, clCyanSheathPaint)
        canvas.drawPath(clPath, clYellowCorePaint)
        canvas.drawPath(clPath, clWhiteHotPaint)

        // 2. Jemné sprievodné plazmové vlákno popri strednej diagonále
        clPath.reset()
        clPath.moveTo(n1x, n1y)
        clPath.lineTo(cx - size * 0.04f, cy - size * 0.08f)
        clPath.lineTo(cx + size * 0.04f, cy + size * 0.09f)
        clPath.lineTo(n2x, n2y)
        clCyanSheathPaint.strokeWidth = size * 0.032f
        clCyanSheathPaint.alpha = 165
        clYellowCorePaint.strokeWidth = size * 0.016f
        clYellowCorePaint.alpha = 215
        canvas.drawPath(clPath, clCyanSheathPaint)
        canvas.drawPath(clPath, clYellowCorePaint)

        // 3. Štyri žiariace modro-žlté plazmové orby v uzloch
        val nodeCoords = floatArrayOf(n0x, n0y, n1x, n1y, n2x, n2y, n3x, n3y)
        clOrbBluePaint.color = Color.parseColor("#2979FF")
        clOrbBluePaint.alpha = 155
        clOrbYellowPaint.alpha = 240
        clOrbWhitePaint.alpha = 255

        var idx = 0
        while (idx < nodeCoords.size) {
            val nx = nodeCoords[idx]
            val ny = nodeCoords[idx + 1]
            canvas.drawCircle(nx, ny, size * 0.105f, clOrbBluePaint)
            canvas.drawCircle(nx, ny, size * 0.062f, clOrbYellowPaint)
            canvas.drawCircle(nx, ny, size * 0.030f, clOrbWhitePaint)
            idx += 2
        }
    }
}
