package com.example.tosurvivevalhalla.equipment.active.thunderstrike

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Zodpovedá za vykresľovanie vizuálnych efektov Thunderstrike (blesky z oblohy, dopadové efekty na zemi, mraky, ikona).
 */
class ThunderstrikeRenderer {
    // Znovupoužiteľné Paint, Path a RectF objekty pre Thunderstrike (blesk z oblohy)
    private val tsOuterAuraPaint = Paint().apply {
        color = Color.parseColor("#5E35B1")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val tsBoltSheathPaint = Paint().apply {
        color = Color.parseColor("#40C4FF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val tsBoltGoldPaint = Paint().apply {
        color = Color.parseColor("#FFE57F")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val tsBoltWhitePaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val tsImpactFillPaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val tsScorchPaint = Paint().apply {
        color = Color.parseColor("#141926")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val tsRingPaint = Paint().apply {
        color = Color.parseColor("#40C4FF")
        style = Paint.Style.STROKE
        isAntiAlias = true
    }
    private val tsCloudDarkPaint = Paint().apply {
        color = Color.parseColor("#37474F")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val tsCloudLightPaint = Paint().apply {
        color = Color.parseColor("#546E7A")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val tsPath = Path()
    private val tsOvalRect = RectF()

    /**
     * Vykreslí vertikálny nebeský blesk Thunderstrike udierajúci zhora z oblohy na cieľového nepriateľa,
     * vrátane bočných výbojov, ohoreného miesta dopadu, tlakovej rázovej vlny a radiálnych iskier.
     */
    fun drawStrikeEffect(canvas: Canvas, strike: ThunderstrikeEffect, scale: Float) {
        val pts = strike.mainBoltPoints
        if (pts.size < 2) return

        val animProgress = (1f - strike.lifetime / strike.maxLifetime).coerceIn(0f, 1f)
        // Rýchly zostup blesku z oblohy počas prvých 14 % animácie
        val descentFrac = (animProgress / 0.14f).coerceIn(0f, 1f)
        val fadeFrac = if (animProgress < 0.14f) 1f else ((1f - animProgress) / 0.86f).coerceIn(0f, 1f)
        val flicker = 0.78f + 0.22f * abs(sin(animProgress * 34f))
        val boltAlpha = (fadeFrac * flicker).coerceIn(0f, 1f)
        val critMult = if (strike.isCrit) 1.32f else 1.0f

        val totalSegs = pts.size - 1
        val exactSeg = descentFrac * totalSegs
        val fullSegs = exactSeg.toInt().coerceIn(0, totalSegs)
        val segFrac = exactSeg - fullSegs

        val tx = strike.targetX
        val ty = strike.targetY

        // 1. Efekty na zemi v bode dopadu (po dopade blesku z oblohy)
        if (descentFrac >= 0.85f) {
            val impactProgress = ((animProgress - 0.12f) / 0.88f).coerceIn(0f, 1f)
            val impactFade = (1f - impactProgress).coerceIn(0f, 1f)
            val baseR = strike.impactRadius.coerceAtLeast(36f)

            // 1a. Tmavý ohorený kráter na zemi
            tsScorchPaint.alpha = (impactFade * 115).toInt().coerceIn(0, 255)
            tsOvalRect.set(tx - baseR * 0.62f, ty - baseR * 0.38f, tx + baseR * 0.62f, ty + baseR * 0.38f)
            canvas.drawOval(tsOvalRect, tsScorchPaint)

            // 1b. Rozširujúca sa elektrická tlaková vlna (perspektívna elipsa na zemi)
            val ringRadius = baseR * (0.28f + 0.92f * impactProgress)
            tsRingPaint.color = if (strike.isCrit) Color.parseColor("#FFD600") else Color.parseColor("#40C4FF")
            tsRingPaint.strokeWidth = (6.5f * (1f - impactProgress * 0.55f)) * scale * critMult
            tsRingPaint.alpha = (impactFade * 220).toInt().coerceIn(0, 255)
            tsOvalRect.set(tx - ringRadius, ty - ringRadius * 0.62f, tx + ringRadius, ty + ringRadius * 0.62f)
            canvas.drawOval(tsOvalRect, tsRingPaint)

            // Druhý vnútorný biely prstenec pri čerstvom dopade
            if (impactProgress < 0.55f) {
                val innerFade = (1f - impactProgress / 0.55f).coerceIn(0f, 1f)
                val innerR = baseR * (0.18f + 0.58f * impactProgress)
                tsRingPaint.color = Color.parseColor("#FFFFFF")
                tsRingPaint.strokeWidth = 3.2f * scale
                tsRingPaint.alpha = (innerFade * 235).toInt().coerceIn(0, 255)
                tsOvalRect.set(tx - innerR, ty - innerR * 0.62f, tx + innerR, ty + innerR * 0.62f)
                canvas.drawOval(tsOvalRect, tsRingPaint)
            }

            // 1c. Silný záblesk v bode úderu
            if (impactProgress < 0.42f) {
                val flashFade = (1f - impactProgress / 0.42f).coerceIn(0f, 1f)
                tsImpactFillPaint.color = if (strike.isCrit) Color.parseColor("#FFE57F") else Color.parseColor("#80D8FF")
                tsImpactFillPaint.alpha = (flashFade * 165).toInt().coerceIn(0, 255)
                canvas.drawCircle(tx, ty, baseR * 0.68f * (0.7f + 0.4f * impactProgress), tsImpactFillPaint)

                tsImpactFillPaint.color = Color.parseColor("#FFFFFF")
                tsImpactFillPaint.alpha = (flashFade * 245).toInt().coerceIn(0, 255)
                canvas.drawCircle(tx, ty, 20f * scale * critMult * flashFade, tsImpactFillPaint)
            }

            // 1d. Prízemné radiálne iskry vystreľujúce z dopadu
            tsBoltGoldPaint.color = if (strike.isCrit) Color.parseColor("#FFD600") else Color.parseColor("#B3E5FC")
            tsBoltGoldPaint.strokeWidth = 2.6f * scale
            tsBoltGoldPaint.alpha = (impactFade * 215).toInt().coerceIn(0, 255)
            for ((angle, sparkLen) in strike.groundSparks) {
                val startDist = sparkLen * (0.15f + 0.45f * impactProgress)
                val endDist = sparkLen * (0.48f + 0.68f * impactProgress)
                val sx1 = tx + cos(angle) * startDist
                val sy1 = ty + sin(angle) * startDist * 0.65f
                val sx2 = tx + cos(angle) * endDist
                val sy2 = ty + sin(angle) * endDist * 0.65f
                canvas.drawLine(sx1, sy1, sx2, sy2, tsBoltGoldPaint)
            }
        }

        // 2. Zostavenie cesty hlavného stĺpu blesku z oblohy
        tsPath.reset()
        tsPath.moveTo(pts[0].first, pts[0].second)
        for (i in 1..fullSegs) {
            tsPath.lineTo(pts[i].first, pts[i].second)
        }
        if (fullSegs < totalSegs && segFrac > 0.001f) {
            val p1 = pts[fullSegs]
            val p2 = pts[fullSegs + 1]
            tsPath.lineTo(p1.first + (p2.first - p1.first) * segFrac, p1.second + (p2.second - p1.second) * segFrac)
        }

        // Štvorvrstvový stĺp nebeského blesku (hlboká fialová/zlatá aura -> azúrový obal -> elektrická zlatá -> biele jadro)
        tsOuterAuraPaint.color = if (strike.isCrit) Color.parseColor("#FF8F00") else Color.parseColor("#5E35B1")
        tsOuterAuraPaint.strokeWidth = 30f * scale * critMult
        tsOuterAuraPaint.alpha = (boltAlpha * 115).toInt().coerceIn(0, 255)

        tsBoltSheathPaint.color = if (strike.isCrit) Color.parseColor("#FFD54F") else Color.parseColor("#40C4FF")
        tsBoltSheathPaint.strokeWidth = 15f * scale * critMult
        tsBoltSheathPaint.alpha = (boltAlpha * 205).toInt().coerceIn(0, 255)

        tsBoltGoldPaint.color = if (strike.isCrit) Color.parseColor("#FFF59D") else Color.parseColor("#FFE57F")
        tsBoltGoldPaint.strokeWidth = 7.5f * scale * critMult
        tsBoltGoldPaint.alpha = (boltAlpha * 240).toInt().coerceIn(0, 255)

        tsBoltWhitePaint.strokeWidth = 3.6f * scale * critMult
        tsBoltWhitePaint.alpha = (boltAlpha * 255).toInt().coerceIn(0, 255)

        canvas.drawPath(tsPath, tsOuterAuraPaint)
        canvas.drawPath(tsPath, tsBoltSheathPaint)
        canvas.drawPath(tsPath, tsBoltGoldPaint)
        canvas.drawPath(tsPath, tsBoltWhitePaint)

        // 3. Sekundárne sprievodné vlákno ovíjajúce hlavný stĺp
        val secPts = strike.secondaryBoltPoints
        if (secPts.size >= 2) {
            val secTotal = secPts.size - 1
            val secFull = (descentFrac * secTotal).toInt().coerceIn(0, secTotal)
            if (secFull >= 1) {
                tsPath.reset()
                tsPath.moveTo(secPts[0].first, secPts[0].second)
                for (i in 1..secFull) {
                    tsPath.lineTo(secPts[i].first, secPts[i].second)
                }
                tsBoltSheathPaint.strokeWidth = 4.2f * scale
                tsBoltSheathPaint.alpha = (boltAlpha * 145).toInt().coerceIn(0, 255)
                tsBoltWhitePaint.strokeWidth = 1.6f * scale
                tsBoltWhitePaint.alpha = (boltAlpha * 185).toInt().coerceIn(0, 255)
                canvas.drawPath(tsPath, tsBoltSheathPaint)
                canvas.drawPath(tsPath, tsBoltWhitePaint)
            }
        }

        // 4. Bočné atmosférické vetvy smerujúce šikmo nadol
        tsBoltSheathPaint.strokeWidth = 5.5f * scale
        tsBoltSheathPaint.alpha = (boltAlpha * 155).toInt().coerceIn(0, 255)
        tsBoltGoldPaint.strokeWidth = 2.6f * scale
        tsBoltGoldPaint.alpha = (boltAlpha * 200).toInt().coerceIn(0, 255)
        tsBoltWhitePaint.strokeWidth = 1.2f * scale
        tsBoltWhitePaint.alpha = (boltAlpha * 225).toInt().coerceIn(0, 255)

        for (branch in strike.branchSegments) {
            if (branch.third <= fullSegs) {
                val p1 = branch.first
                val p2 = branch.second
                canvas.drawLine(p1.first, p1.second, p2.first, p2.second, tsBoltSheathPaint)
                canvas.drawLine(p1.first, p1.second, p2.first, p2.second, tsBoltGoldPaint)
                canvas.drawLine(p1.first, p1.second, p2.first, p2.second, tsBoltWhitePaint)
            }
        }
    }

    /**
     * Vykreslí HUD / Level-Up ikonu Thunderstrike: tmavý búrkový mrak hore,
     * z ktorého udiera zvislý zlatý nebeský blesk do elektrickej rázovej vlny na zemi.
     */
    fun drawIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width()

        // 1. Elektrická rázová vlna na zemi v spodnej časti ikony
        tsRingPaint.color = Color.parseColor("#40C4FF")
        tsRingPaint.strokeWidth = size * 0.042f
        tsRingPaint.alpha = 215
        tsOvalRect.set(
            cx - size * 0.30f,
            cy + size * 0.25f,
            cx + size * 0.30f,
            cy + size * 0.42f
        )
        canvas.drawOval(tsOvalRect, tsRingPaint)

        tsImpactFillPaint.color = Color.parseColor("#FFE57F")
        tsImpactFillPaint.alpha = 180
        canvas.drawCircle(cx, cy + size * 0.33f, size * 0.09f, tsImpactFillPaint)

        // 2. Zvislý zubatý nebeský blesk udierajúci z mraku nadol do bodu dopadu
        tsPath.reset()
        tsPath.moveTo(cx + size * 0.03f, cy - size * 0.14f)
        tsPath.lineTo(cx - size * 0.10f, cy + size * 0.04f)
        tsPath.lineTo(cx + size * 0.07f, cy + size * 0.04f)
        tsPath.lineTo(cx - size * 0.04f, cy + size * 0.20f)
        tsPath.lineTo(cx + size * 0.05f, cy + size * 0.20f)
        tsPath.lineTo(cx, cy + size * 0.34f)

        tsOuterAuraPaint.color = Color.parseColor("#5E35B1")
        tsOuterAuraPaint.strokeWidth = size * 0.14f
        tsOuterAuraPaint.alpha = 155
        tsBoltSheathPaint.color = Color.parseColor("#40C4FF")
        tsBoltSheathPaint.strokeWidth = size * 0.088f
        tsBoltSheathPaint.alpha = 220
        tsBoltGoldPaint.color = Color.parseColor("#FFD600")
        tsBoltGoldPaint.strokeWidth = size * 0.048f
        tsBoltGoldPaint.alpha = 250
        tsBoltWhitePaint.strokeWidth = size * 0.022f
        tsBoltWhitePaint.alpha = 255

        canvas.drawPath(tsPath, tsOuterAuraPaint)
        canvas.drawPath(tsPath, tsBoltSheathPaint)
        canvas.drawPath(tsPath, tsBoltGoldPaint)
        canvas.drawPath(tsPath, tsBoltWhitePaint)

        // 3. Tmavý severský búrkový mrak v hornej časti ikony
        val cloudY = cy - size * 0.23f
        tsCloudDarkPaint.alpha = 255
        canvas.drawCircle(cx - size * 0.18f, cloudY + size * 0.04f, size * 0.135f, tsCloudDarkPaint)
        canvas.drawCircle(cx + size * 0.18f, cloudY + size * 0.04f, size * 0.135f, tsCloudDarkPaint)
        canvas.drawCircle(cx, cloudY - size * 0.02f, size * 0.165f, tsCloudDarkPaint)

        tsCloudLightPaint.alpha = 230
        canvas.drawCircle(cx - size * 0.14f, cloudY + size * 0.01f, size * 0.105f, tsCloudLightPaint)
        canvas.drawCircle(cx + size * 0.14f, cloudY + size * 0.02f, size * 0.10f, tsCloudLightPaint)
        canvas.drawCircle(cx, cloudY - size * 0.05f, size * 0.125f, tsCloudLightPaint)

        // Elektrický podsvit mraku v mieste zrodu blesku
        tsImpactFillPaint.color = Color.parseColor("#80D8FF")
        tsImpactFillPaint.alpha = 185
        canvas.drawCircle(cx + size * 0.02f, cloudY + size * 0.11f, size * 0.075f, tsImpactFillPaint)
        tsImpactFillPaint.color = Color.parseColor("#FFFFFF")
        tsImpactFillPaint.alpha = 235
        canvas.drawCircle(cx + size * 0.02f, cloudY + size * 0.11f, size * 0.036f, tsImpactFillPaint)
    }
}
