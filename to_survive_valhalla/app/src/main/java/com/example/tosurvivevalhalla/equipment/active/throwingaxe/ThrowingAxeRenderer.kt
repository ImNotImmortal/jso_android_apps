package com.example.tosurvivevalhalla.equipment.active.throwingaxe

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/**
 * Zodpovedá za vykresľovanie vizuálnych efektov Runovej vrhacej sekery (projektil, ikona, model sekery).
 */
class ThrowingAxeRenderer {
    // Znovupoužiteľné Paint a Path objekty pre Runovú vrhaciu sekeru (bez alokácií každý snímok)
    private val runeAxeShaftPaint = Paint().apply {
        color = Color.parseColor("#4E342E")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val runeAxeGoldRingPaint = Paint().apply {
        color = Color.parseColor("#FFD700")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val runeAxeGoldFillPaint = Paint().apply {
        color = Color.parseColor("#FFD700")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val runeAxeGoldStrokePaint = Paint().apply {
        color = Color.parseColor("#B8860B")
        style = Paint.Style.STROKE
        isAntiAlias = true
    }
    private val runeAxeSpikePaint = Paint().apply {
        color = Color.parseColor("#455A64")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val runeAxeBladePaint = Paint().apply {
        color = Color.parseColor("#546E7A")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val runeAxeCyanGlowPaint = Paint().apply {
        color = Color.parseColor("#00E5FF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val runeAxeIceCorePaint = Paint().apply {
        color = Color.parseColor("#E0F7FA")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val runeAxeSpinInnerPaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val runeAxePath = Path()
    private val runeAxeEdgePath = Path()
    private val runeAxeRect = RectF()

    /**
     * Vykreslí letiacu Runovú vrhaciu sekeru spolu s rotujúcim ľadovo-azúrovým vírom.
     * Pri návrate späť k hrdinovi (RETURNING) mierne zosilní žiaru víru.
     */
    fun drawProjectile(canvas: Canvas, axe: ThrowingAxeProjectile, scale: Float) {
        val axeSize = 62f * scale
        val spinRadius = axeSize * 0.62f
        val isReturning = axe.state == ThrowingAxeState.RETURNING
        val outerAlpha = if (isReturning) 120 else 85
        val innerAlpha = if (isReturning) 205 else 165

        canvas.save()
        canvas.rotate(axe.rotationAngle, axe.x, axe.y)

        // Rotujúce ľadovo-azúrové vírivé oblúky okolo sekery
        runeAxeRect.set(
            axe.x - spinRadius,
            axe.y - spinRadius,
            axe.x + spinRadius,
            axe.y + spinRadius
        )
        runeAxeCyanGlowPaint.strokeWidth = spinRadius * 0.14f
        runeAxeCyanGlowPaint.alpha = outerAlpha
        runeAxeSpinInnerPaint.strokeWidth = spinRadius * 0.055f
        runeAxeSpinInnerPaint.alpha = innerAlpha

        canvas.drawArc(runeAxeRect, -110f, 85f, false, runeAxeCyanGlowPaint)
        canvas.drawArc(runeAxeRect, -95f, 65f, false, runeAxeSpinInnerPaint)
        canvas.drawArc(runeAxeRect, 70f, 85f, false, runeAxeCyanGlowPaint)
        canvas.drawArc(runeAxeRect, 85f, 65f, false, runeAxeSpinInnerPaint)

        // Samotná runová sekera
        drawRuneThrowingAxe(canvas, axe.x, axe.y, axeSize)

        canvas.restore()
    }

    /**
     * Vykreslí HUD / Level-Up ikonu Runovej vrhacej sekery pod uhlom -35° s azúrovými oblúkmi rotácie.
     */
    fun drawIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width()

        // Náznak rotácie (dva jemné azúrové oblúky)
        val iconArcRadius = size * 0.41f
        runeAxeRect.set(
            cx - iconArcRadius,
            cy - iconArcRadius,
            cx + iconArcRadius,
            cy + iconArcRadius
        )
        runeAxeCyanGlowPaint.strokeWidth = (size * 0.036f).coerceAtLeast(2.2f)
        runeAxeCyanGlowPaint.alpha = 195
        canvas.drawArc(runeAxeRect, -145f, 75f, false, runeAxeCyanGlowPaint)
        canvas.drawArc(runeAxeRect, 35f, 75f, false, runeAxeCyanGlowPaint)

        canvas.save()
        canvas.rotate(-35f, cx, cy)
        drawRuneThrowingAxe(canvas, cx, cy, size * 0.76f)
        canvas.restore()
    }

    /**
     * Vykreslí model Runovej Valhalla sekery (tmavá rúčka so zlatými krúžkami, zadný tŕň,
     * masívna severská čepeľ s ľadovo-azúrovým ostrím, žiariacou Tiwaz runou a zlatou objímkou).
     */
    fun drawRuneThrowingAxe(canvas: Canvas, x: Float, y: Float, size: Float) {
        val half = size / 2f

        // 1. Tmavá drevená rúčka
        runeAxeShaftPaint.strokeWidth = size * 0.12f
        canvas.drawLine(x - size * 0.08f, y - half * 0.85f, x - size * 0.08f, y + half * 0.88f, runeAxeShaftPaint)

        // 2. Zlaté krúžky na rúčke
        runeAxeGoldRingPaint.strokeWidth = size * 0.045f
        canvas.drawLine(x - size * 0.15f, y + half * 0.35f, x - size * 0.01f, y + half * 0.35f, runeAxeGoldRingPaint)
        canvas.drawLine(x - size * 0.15f, y + half * 0.72f, x - size * 0.01f, y + half * 0.72f, runeAxeGoldRingPaint)

        // 3. Zadný tŕň
        runeAxePath.reset()
        runeAxePath.moveTo(x - size * 0.14f, y - half * 0.58f)
        runeAxePath.lineTo(x - half * 0.75f, y - half * 0.45f)
        runeAxePath.lineTo(x - size * 0.14f, y - half * 0.25f)
        runeAxePath.close()
        canvas.drawPath(runeAxePath, runeAxeSpikePaint)

        // 4. Široká severská čepeľ
        runeAxePath.reset()
        runeAxePath.moveTo(x - size * 0.02f, y - half * 0.64f)
        runeAxePath.lineTo(x + half * 0.76f, y - half * 0.88f)
        runeAxePath.cubicTo(
            x + half * 1.00f, y - half * 0.42f,
            x + half * 0.96f, y + half * 0.08f,
            x + half * 0.66f, y + half * 0.42f
        )
        runeAxePath.cubicTo(
            x + half * 0.32f, y + half * 0.12f,
            x + half * 0.22f, y - half * 0.12f,
            x - size * 0.02f, y - half * 0.22f
        )
        runeAxePath.close()
        canvas.drawPath(runeAxePath, runeAxeBladePaint)

        // 5. Ľadovo-azúrové svietiace ostrie čepele
        runeAxeEdgePath.reset()
        runeAxeEdgePath.moveTo(x + half * 0.75f, y - half * 0.86f)
        runeAxeEdgePath.cubicTo(
            x + half * 0.98f, y - half * 0.42f,
            x + half * 0.94f, y + half * 0.08f,
            x + half * 0.66f, y + half * 0.40f
        )
        runeAxeCyanGlowPaint.strokeWidth = size * 0.095f
        runeAxeCyanGlowPaint.alpha = 135
        canvas.drawPath(runeAxeEdgePath, runeAxeCyanGlowPaint)

        runeAxeIceCorePaint.strokeWidth = size * 0.045f
        runeAxeIceCorePaint.alpha = 255
        canvas.drawPath(runeAxeEdgePath, runeAxeIceCorePaint)

        // 6. Žiariaca vyrezávaná Tiwaz runa v strede čepele
        val rx = x + half * 0.45f
        val ry = y - half * 0.34f
        runeAxeCyanGlowPaint.strokeWidth = size * 0.065f
        runeAxeCyanGlowPaint.alpha = 145
        canvas.drawLine(rx, ry - size * 0.11f, rx, ry + size * 0.11f, runeAxeCyanGlowPaint)
        canvas.drawLine(rx - size * 0.07f, ry - size * 0.04f, rx, ry - size * 0.11f, runeAxeCyanGlowPaint)
        canvas.drawLine(rx + size * 0.07f, ry - size * 0.04f, rx, ry - size * 0.11f, runeAxeCyanGlowPaint)

        runeAxeIceCorePaint.strokeWidth = size * 0.028f
        runeAxeIceCorePaint.alpha = 255
        canvas.drawLine(rx, ry - size * 0.11f, rx, ry + size * 0.11f, runeAxeIceCorePaint)
        canvas.drawLine(rx - size * 0.07f, ry - size * 0.04f, rx, ry - size * 0.11f, runeAxeIceCorePaint)
        canvas.drawLine(rx + size * 0.07f, ry - size * 0.04f, rx, ry - size * 0.11f, runeAxeIceCorePaint)

        // 7. Zlatá kovová objímka
        runeAxeRect.set(
            x - size * 0.16f,
            y - half * 0.68f,
            x + size * 0.02f,
            y - half * 0.68f + size * 0.26f
        )
        val cornerR = size * 0.03f
        canvas.drawRoundRect(runeAxeRect, cornerR, cornerR, runeAxeGoldFillPaint)
        runeAxeGoldStrokePaint.strokeWidth = (size * 0.018f).coerceAtLeast(1.2f)
        canvas.drawRoundRect(runeAxeRect, cornerR, cornerR, runeAxeGoldStrokePaint)
    }
}
