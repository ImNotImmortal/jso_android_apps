package com.example.tosurvivevalhalla.equipment.active.sword

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Zodpovedá za vykresľovanie vizuálnych efektov Meča (seknutia mečom, swinging meč, ikona).
 */
class SwordRenderer {
    // Znovupoužiteľné Paint a Path objekty pre animáciu švihnutia mečom (bez alokácií každý snímok)
    private val swordOuterGlowPaint = Paint().apply {
        color = Color.parseColor("#00E5FF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val swordInnerSlashPaint = Paint().apply {
        color = Color.parseColor("#E0F7FA")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val swordEdgeGlintPaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val swordWindStreakPaint = Paint().apply {
        color = Color.parseColor("#80DEEA")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val swordBladeLightPaint = Paint().apply {
        color = Color.parseColor("#ECEFF1")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val swordBladeDarkPaint = Paint().apply {
        color = Color.parseColor("#90A4AE")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val swordBladeFullerPaint = Paint().apply {
        color = Color.parseColor("#607D8B")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val swordGuardPaint = Paint().apply {
        color = Color.parseColor("#FFD700")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val swordGuardStrokePaint = Paint().apply {
        color = Color.parseColor("#B8860B")
        style = Paint.Style.STROKE
        isAntiAlias = true
    }
    private val swordGripPaint = Paint().apply {
        color = Color.parseColor("#5D3A1A")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
        isAntiAlias = true
    }
    private val swordSlashPath = Path()
    private val swordBladePath = Path()
    private val swordArcRect = RectF()
    private val swordGuardRect = RectF()

    /**
     * Vykreslí HUD / Level-Up ikonu Meča.
     */
    fun drawIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width()

        canvas.save()
        canvas.rotate(45f, cx, cy)

        val bladePaint = Paint().apply {
            color = Color.parseColor("#ECEFF1")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val bladeDarkPaint = Paint().apply {
            color = Color.parseColor("#90A4AE")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val guardPaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val guardStrokePaint = Paint().apply {
            color = Color.parseColor("#B8860B")
            style = Paint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = true
        }

        val gripPaint = Paint().apply {
            color = Color.parseColor("#5D3A1A")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val glintPaint = Paint().apply {
            color = Color.parseColor("#FFFFFF")
            style = Paint.Style.STROKE
            strokeWidth = 3f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        val bladeLength = size * 0.72f
        val bladeWidth = size * 0.15f
        val handleLength = size * 0.28f

        canvas.drawLine(cx, cy + size * 0.08f, cx, cy + size * 0.08f + handleLength, Paint(gripPaint).apply { strokeWidth = 8f; strokeCap = Paint.Cap.ROUND })

        val guardRect = RectF(cx - size * 0.24f, cy + size * 0.04f, cx + size * 0.24f, cy + size * 0.12f)
        canvas.drawRoundRect(guardRect, 4f, 4f, guardPaint)
        canvas.drawRoundRect(guardRect, 4f, 4f, guardStrokePaint)

        canvas.drawCircle(cx, cy + size * 0.08f + handleLength, 7f, guardPaint)
        canvas.drawCircle(cx, cy + size * 0.08f + handleLength, 7f, guardStrokePaint)

        val bladePath = Path().apply {
            moveTo(cx - bladeWidth / 2f, cy + size * 0.04f)
            lineTo(cx, cy - bladeLength)
            lineTo(cx, cy + size * 0.04f)
            close()
        }
        canvas.drawPath(bladePath, bladePaint)

        val bladeDarkPath = Path().apply {
            moveTo(cx, cy + size * 0.04f)
            lineTo(cx, cy - bladeLength)
            lineTo(cx + bladeWidth / 2f, cy + size * 0.04f)
            close()
        }
        canvas.drawPath(bladeDarkPath, bladeDarkPaint)

        canvas.drawLine(cx - bladeWidth / 2f, cy + size * 0.04f, cx, cy - bladeLength, glintPaint)

        canvas.restore()
    }

    /**
     * Vykreslí dynamické seknutie mečom:
     * zužujúcu sa oblúkovú stopu s jasným strieborno-azúrovým jadrom a rotujúcu čepeľ meča na čele seku.
     */
    fun drawSlashEffect(canvas: Canvas, slash: SwordSlashEffect, scale: Float) {
        val progress = (1f - (slash.lifetime / slash.maxLifetime)).coerceIn(0f, 1f)

        // Predná hrana (čepeľ) preletí oblúkom svižne počas prvých 68% animácie (cubic ease-out)
        val rawLead = (progress / 0.68f).coerceIn(0f, 1f)
        val invLead = 1f - rawLead
        val leadProgress = 1f - (invLead * invLead * invLead)

        // Zadný chvost stopy začína miznúť po 12% a dobieha prednú hranu
        val rawTail = ((progress - 0.12f) / 0.88f).coerceIn(0f, 1f)
        val tailProgress = rawTail * rawTail

        val halfArcRad = Math.toRadians((slash.arcAngle / 2f).toDouble()).toFloat()
        // Pri seku doprava (cos >= 0) ide smer zhora nadol v smere hodín; pri seku doľava (cos < 0) naopak
        val isClockwise = if (cos(slash.angle) >= 0f) slash.isSwingFromTop else !slash.isSwingFromTop
        val startAngleRad = if (isClockwise) slash.angle - halfArcRad else slash.angle + halfArcRad
        val endAngleRad = if (isClockwise) slash.angle + halfArcRad else slash.angle - halfArcRad
        val totalSweepRad = endAngleRad - startAngleRad

        val leadAngleRad = startAngleRad + totalSweepRad * leadProgress
        val tailAngleRad = startAngleRad + totalSweepRad * tailProgress
        val activeSweepRad = leadAngleRad - tailAngleRad

        val cx = slash.x
        val cy = slash.y
        val outerRadius = slash.radius

        // Plynulý nábeh a dohasínanie stopy seku
        val trailFadeIn = (progress / 0.08f).coerceIn(0f, 1f)
        val trailFadeOut = 1f - ((progress - 0.35f) / 0.65f).coerceIn(0f, 1f)
        val trailAlphaFactor = trailFadeIn * trailFadeOut

        if (abs(activeSweepRad) > 0.015f && trailAlphaFactor > 0.01f) {
            // 1. Vonkajšia širšia tyrkysová žiara seku (tapered crescent)
            val outerThickness = (outerRadius * 0.42f).coerceIn(44f * scale, 145f * scale)
            buildCrescentSlashPath(
                cx = cx,
                cy = cy,
                outerRadius = outerRadius,
                maxThickness = outerThickness,
                tailAngleRad = tailAngleRad,
                leadAngleRad = leadAngleRad,
                scale = scale
            )
            swordOuterGlowPaint.alpha = (115 * trailAlphaFactor).toInt().coerceIn(0, 255)
            canvas.drawPath(swordSlashPath, swordOuterGlowPaint)

            // 2. Vnútorné ostré jadro seku
            val innerThickness = (outerRadius * 0.25f).coerceIn(26f * scale, 90f * scale)
            buildCrescentSlashPath(
                cx = cx,
                cy = cy,
                outerRadius = outerRadius,
                maxThickness = innerThickness,
                tailAngleRad = tailAngleRad,
                leadAngleRad = leadAngleRad,
                scale = scale
            )
            swordInnerSlashPaint.alpha = (205 * trailAlphaFactor).toInt().coerceIn(0, 255)
            canvas.drawPath(swordSlashPath, swordInnerSlashPaint)

            // 3. Biely ostrý záblesk na vonkajšom okraji rezu (predných 65% stopy)
            val tailDeg = Math.toDegrees(tailAngleRad.toDouble()).toFloat()
            val activeSweepDeg = Math.toDegrees(activeSweepRad.toDouble()).toFloat()
            swordArcRect.set(cx - outerRadius, cy - outerRadius, cx + outerRadius, cy + outerRadius)
            swordEdgeGlintPaint.strokeWidth = 4.5f * scale
            swordEdgeGlintPaint.alpha = (240 * trailAlphaFactor).toInt().coerceIn(0, 255)
            canvas.drawArc(
                swordArcRect,
                tailDeg + activeSweepDeg * 0.35f,
                activeSweepDeg * 0.65f,
                false,
                swordEdgeGlintPaint
            )

            // 4. Vnútorná linka prúdenia vzduchu (motion blur)
            val streakRadius = (outerRadius - innerThickness * 0.65f).coerceAtLeast(24f * scale)
            swordArcRect.set(cx - streakRadius, cy - streakRadius, cx + streakRadius, cy + streakRadius)
            swordWindStreakPaint.strokeWidth = 2.5f * scale
            swordWindStreakPaint.alpha = (145 * trailAlphaFactor).toInt().coerceIn(0, 255)
            canvas.drawArc(
                swordArcRect,
                tailDeg + activeSweepDeg * 0.18f,
                activeSweepDeg * 0.72f,
                false,
                swordWindStreakPaint
            )
        }

        // 5. Samotný švihajúci meč pozdĺž prednej hrany seku
        val bladeFadeIn = (progress / 0.06f).coerceIn(0f, 1f)
        val bladeFadeOut = 1f - ((progress - 0.62f) / 0.38f).coerceIn(0f, 1f)
        val bladeAlpha = (255 * bladeFadeIn * bladeFadeOut).toInt().coerceIn(0, 255)
        if (bladeAlpha > 5) {
            val leadAngleDeg = Math.toDegrees(leadAngleRad.toDouble()).toFloat()
            drawSwingingSword(
                canvas = canvas,
                cx = cx,
                cy = cy,
                angleDeg = leadAngleDeg,
                radius = outerRadius,
                scale = scale,
                isClockwise = isClockwise,
                alpha = bladeAlpha
            )
        }
    }

    /**
     * Zostaví uzavretý tvar srpku (tapered crescent) zúžený do ostrej špičky na konci stopy
     * a najširší priamo za švihajúcou čepeľou meča.
     */
    private fun buildCrescentSlashPath(
        cx: Float,
        cy: Float,
        outerRadius: Float,
        maxThickness: Float,
        tailAngleRad: Float,
        leadAngleRad: Float,
        scale: Float,
        segments: Int = 18
    ) {
        swordSlashPath.reset()
        val sweepRad = leadAngleRad - tailAngleRad

        // Vonkajší oblúk od chvosta k čepeli
        for (i in 0..segments) {
            val u = i.toFloat() / segments
            val theta = tailAngleRad + sweepRad * u
            val ox = cx + cos(theta) * outerRadius
            val oy = cy + sin(theta) * outerRadius
            if (i == 0) swordSlashPath.moveTo(ox, oy) else swordSlashPath.lineTo(ox, oy)
        }

        // Vnútorný oblúk od čepele späť k ostrej špičke chvosta
        for (i in segments downTo 0) {
            val u = i.toFloat() / segments
            val theta = tailAngleRad + sweepRad * u
            val profile = u * (0.25f + 0.75f * u)
            val innerRadius = (outerRadius - maxThickness * profile).coerceAtLeast(16f * scale)
            val ix = cx + cos(theta) * innerRadius
            val iy = cy + sin(theta) * innerRadius
            swordSlashPath.lineTo(ix, iy)
        }

        swordSlashPath.close()
    }

    /**
     * Vykreslí samotný vikingský meč vysunutý od ruky hrdinu až po dosah seknutia (radius),
     * zladený farebne s ikonou meča (strieborná čepeľ s ostrou hranou, zlatá záštita a hlavica).
     */
    private fun drawSwingingSword(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        angleDeg: Float,
        radius: Float,
        scale: Float,
        isClockwise: Boolean,
        alpha: Int
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(angleDeg)

        val pommelX = 20f * scale
        val gripStartX = 23f * scale
        val gripEndX = 42f * scale
        val guardCenterX = 44f * scale
        val guardHalfWidth = 3.5f * scale
        val guardHalfHeight = 18f * scale
        val bladeStartX = guardCenterX + guardHalfWidth - 1f * scale
        val tipX = radius.coerceAtLeast(bladeStartX + 36f * scale)
        val bladeLen = tipX - bladeStartX
        val shoulderX = tipX - (bladeLen * 0.22f).coerceIn(16f * scale, 38f * scale)
        val bladeHalfW = (bladeLen * 0.072f).coerceIn(7.5f * scale, 13.5f * scale)

        // Predná (rezná) strana čepele je +Y pri švihu v smere hodín, -Y pri opačnom švihu
        val cutSign = if (isClockwise) 1f else -1f

        // 1. Svetlá polovica čepele (rezná strana)
        swordBladePath.reset()
        swordBladePath.moveTo(bladeStartX, 0f)
        swordBladePath.lineTo(bladeStartX, cutSign * bladeHalfW)
        swordBladePath.lineTo(shoulderX, cutSign * bladeHalfW * 0.9f)
        swordBladePath.lineTo(tipX, 0f)
        swordBladePath.close()
        swordBladeLightPaint.alpha = alpha
        canvas.drawPath(swordBladePath, swordBladeLightPaint)

        // 2. Tmavšia (tieňovaná) polovica čepele
        swordBladePath.reset()
        swordBladePath.moveTo(bladeStartX, 0f)
        swordBladePath.lineTo(bladeStartX, -cutSign * bladeHalfW)
        swordBladePath.lineTo(shoulderX, -cutSign * bladeHalfW * 0.9f)
        swordBladePath.lineTo(tipX, 0f)
        swordBladePath.close()
        swordBladeDarkPaint.alpha = alpha
        canvas.drawPath(swordBladePath, swordBladeDarkPaint)

        // 3. Stredový žliabok (fuller) čepele
        swordBladeFullerPaint.strokeWidth = (2.6f * scale).coerceAtLeast(1.5f)
        swordBladeFullerPaint.alpha = (alpha * 0.75f).toInt()
        canvas.drawLine(bladeStartX + 5f * scale, 0f, shoulderX - 4f * scale, 0f, swordBladeFullerPaint)

        // 4. Ostrý biely lesk na reznej hrane čepele
        swordEdgeGlintPaint.strokeWidth = 2.5f * scale
        swordEdgeGlintPaint.alpha = alpha
        canvas.drawLine(bladeStartX, cutSign * bladeHalfW, shoulderX, cutSign * bladeHalfW * 0.9f, swordEdgeGlintPaint)
        canvas.drawLine(shoulderX, cutSign * bladeHalfW * 0.9f, tipX, 0f, swordEdgeGlintPaint)

        // 5. Hnedá rukoväť
        swordGripPaint.strokeWidth = 6.5f * scale
        swordGripPaint.alpha = alpha
        canvas.drawLine(gripStartX, 0f, gripEndX, 0f, swordGripPaint)

        // 6. Zlatá záštita (crossguard)
        swordGuardRect.set(
            guardCenterX - guardHalfWidth,
            -guardHalfHeight,
            guardCenterX + guardHalfWidth,
            guardHalfHeight
        )
        swordGuardPaint.alpha = alpha
        swordGuardStrokePaint.strokeWidth = 1.8f * scale
        swordGuardStrokePaint.alpha = alpha
        canvas.drawRoundRect(swordGuardRect, 3f * scale, 3f * scale, swordGuardPaint)
        canvas.drawRoundRect(swordGuardRect, 3f * scale, 3f * scale, swordGuardStrokePaint)

        // 7. Zlatá hlavica (pommel)
        canvas.drawCircle(pommelX, 0f, 5f * scale, swordGuardPaint)
        canvas.drawCircle(pommelX, 0f, 5f * scale, swordGuardStrokePaint)

        canvas.restore()
    }
}
