package com.example.tosurvivevalhalla.equipment.active.bow

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.atan2

/**
 * Zodpovedá za vykresľovanie vizuálnych efektov Luku (šípy, ikona Luku).
 */
class BowRenderer {
    // Predalokované štetce a cesty pre vikingský šíp (bez alokácií každý snímok)
    private val arrowTrailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#55DCEBFF")
        style = Paint.Style.FILL
    }
    private val arrowStreakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#66E8F4FF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val arrowCritGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#66FFCA28")
        style = Paint.Style.FILL
    }
    private val arrowShaftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#C6975E")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val arrowShaftShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#63401D")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val arrowShaftHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F5DFB5")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val arrowFletchingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#C62828")
        style = Paint.Style.FILL
    }
    private val arrowFletchingTipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F4ECD8")
        style = Paint.Style.FILL
    }
    private val arrowBindingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D8A657")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
    }
    private val arrowTipLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EAF4FF")
        style = Paint.Style.FILL
    }
    private val arrowTipDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7E93A8")
        style = Paint.Style.FILL
    }
    private val arrowTipCritLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFF3C4")
        style = Paint.Style.FILL
    }
    private val arrowTipCritDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E0A020")
        style = Paint.Style.FILL
    }
    private val arrowOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#18202B")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val arrowRidgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val arrowPath = Path()
    private val arrowAccentPath = Path()

    fun drawIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()

        canvas.save()
        canvas.rotate(-45f, cx, cy)

        val bowPaint = Paint().apply {
            color = Color.parseColor("#CD853F")
            style = Paint.Style.STROKE
            strokeWidth = 7f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        val gripPaint = Paint().apply {
            color = Color.parseColor("#593822")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val stringPaint = Paint().apply {
            color = Color.parseColor("#332211")
            strokeWidth = 2.5f
            isAntiAlias = true
        }

        val shaftPaint = Paint().apply {
            color = Color.parseColor("#5D3A1A")
            strokeWidth = 5f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        val tipPaint = Paint().apply {
            color = Color.parseColor("#90A4AE")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val size = rect.width() * 0.65f

        val arcRect = RectF(cx - size * 0.35f, cy - size * 0.5f, cx + size * 0.35f, cy + size * 0.5f)
        canvas.drawArc(arcRect, 280f, 160f, false, bowPaint)

        val gripRect = RectF(cx + size * 0.12f, cy - size * 0.15f, cx + size * 0.28f, cy + size * 0.15f)
        canvas.drawRoundRect(gripRect, 6f, 6f, gripPaint)

        val topTipX = cx - size * 0.2f
        val topTipY = cy - size * 0.5f
        val botTipX = cx - size * 0.2f
        val botTipY = cy + size * 0.5f
        canvas.drawLine(topTipX, topTipY, botTipX, botTipY, stringPaint)

        canvas.drawLine(cx - size * 0.3f, cy, cx + size * 0.55f, cy, shaftPaint)

        val tipPath = Path().apply {
            moveTo(cx + size * 0.65f, cy)
            lineTo(cx + size * 0.48f, cy - 7f)
            lineTo(cx + size * 0.48f, cy + 7f)
            close()
        }
        canvas.drawPath(tipPath, tipPaint)

        val featherPath = Path().apply {
            moveTo(cx - size * 0.3f, cy)
            lineTo(cx - size * 0.42f, cy - 10f)
            lineTo(cx - size * 0.37f, cy)
            lineTo(cx - size * 0.42f, cy + 10f)
            close()
        }
        canvas.drawPath(featherPath, Paint(stringPaint).apply { color = Color.parseColor("#E53935"); style = Paint.Style.FILL })

        canvas.restore()
    }

    /**
     * Vykreslí letiaci vikingský šíp s kovaným hrotom so spätnými háčikmi,
     * jaseňovým drievkom, karmínovo-slonovinovými letkami a aerodynamickou stopou.
     * Kritické šípy (isCrit) majú zlatý lesk a žiarivú stopu.
     */
    fun drawProjectile(canvas: Canvas, arrow: Arrow, scale: Float) {
        val s = scale.coerceAtLeast(0.75f)
        val isCrit = arrow.isCrit
        val angle = Math.toDegrees(atan2(arrow.dirY.toDouble(), arrow.dirX.toDouble())).toFloat()

        canvas.save()
        canvas.translate(arrow.x, arrow.y)
        canvas.rotate(angle)

        // 1. Aerodynamická stopa letu za šípom
        arrowTrailPaint.color = if (isCrit) Color.parseColor("#68FFD54F") else Color.parseColor("#44DCEBFF")
        arrowPath.reset()
        arrowPath.moveTo(12f * s, 0f)
        arrowPath.lineTo(-22f * s, -4.6f * s)
        arrowPath.lineTo(-62f * s, 0f)
        arrowPath.lineTo(-22f * s, 4.6f * s)
        arrowPath.close()
        canvas.drawPath(arrowPath, arrowTrailPaint)

        // Dve jemné prúdnice vzduchu pozdĺž letiek
        arrowStreakPaint.color = if (isCrit) Color.parseColor("#99FFE082") else Color.parseColor("#66E8F4FF")
        arrowStreakPaint.strokeWidth = 1.4f * s
        canvas.drawLine(-16f * s, -5.8f * s, -44f * s, -4.4f * s, arrowStreakPaint)
        canvas.drawLine(-16f * s, 5.8f * s, -44f * s, 4.4f * s, arrowStreakPaint)

        // Pri kritickom výstrele jemná zlatá aura okolo hrotu
        if (isCrit) {
            arrowPath.reset()
            arrowPath.moveTo(32f * s, 0f)
            arrowPath.lineTo(10f * s, -10.5f * s)
            arrowPath.lineTo(14f * s, 0f)
            arrowPath.lineTo(10f * s, 10.5f * s)
            arrowPath.close()
            canvas.drawPath(arrowPath, arrowCritGlowPaint)
        }

        // 2. Karmínové operenie (letky) s bielymi špičkami na konci šípu
        // Horná letka
        arrowPath.reset()
        arrowPath.moveTo(-11f * s, -1.5f * s)
        arrowPath.lineTo(-22f * s, -7.8f * s)
        arrowPath.lineTo(-29.5f * s, -6.8f * s)
        arrowPath.lineTo(-24.5f * s, -1.6f * s)
        arrowPath.close()
        canvas.drawPath(arrowPath, arrowFletchingPaint)

        // Slonovinová špička hornej letky
        arrowAccentPath.reset()
        arrowAccentPath.moveTo(-19.5f * s, -6.4f * s)
        arrowAccentPath.lineTo(-22f * s, -7.8f * s)
        arrowAccentPath.lineTo(-29.5f * s, -6.8f * s)
        arrowAccentPath.lineTo(-26.8f * s, -4.1f * s)
        arrowAccentPath.close()
        canvas.drawPath(arrowAccentPath, arrowFletchingTipPaint)

        arrowOutlinePaint.strokeWidth = 1.15f * s
        canvas.drawPath(arrowPath, arrowOutlinePaint)

        // Spodná letka
        arrowPath.reset()
        arrowPath.moveTo(-11f * s, 1.5f * s)
        arrowPath.lineTo(-22f * s, 7.8f * s)
        arrowPath.lineTo(-29.5f * s, 6.8f * s)
        arrowPath.lineTo(-24.5f * s, 1.6f * s)
        arrowPath.close()
        canvas.drawPath(arrowPath, arrowFletchingPaint)

        // Slonovinová špička spodnej letky
        arrowAccentPath.reset()
        arrowAccentPath.moveTo(-19.5f * s, 6.4f * s)
        arrowAccentPath.lineTo(-22f * s, 7.8f * s)
        arrowAccentPath.lineTo(-29.5f * s, 6.8f * s)
        arrowAccentPath.lineTo(-26.8f * s, 4.1f * s)
        arrowAccentPath.close()
        canvas.drawPath(arrowAccentPath, arrowFletchingTipPaint)
        canvas.drawPath(arrowPath, arrowOutlinePaint)

        // 3. Jaseňové drievko šípu s tieňom a horným leskom (3D objem)
        arrowShaftShadowPaint.strokeWidth = 5.0f * s
        canvas.drawLine(-28f * s, 0.5f * s, 14.5f * s, 0.5f * s, arrowShaftShadowPaint)

        arrowShaftPaint.strokeWidth = 3.8f * s
        canvas.drawLine(-27.5f * s, 0f, 14.5f * s, 0f, arrowShaftPaint)

        arrowShaftHighlightPaint.strokeWidth = 1.35f * s
        canvas.drawLine(-26f * s, -0.95f * s, 12.5f * s, -0.95f * s, arrowShaftHighlightPaint)

        // Zlaté/šľachové viazanie pri letkách a za hrotom
        arrowBindingPaint.strokeWidth = 2.4f * s
        canvas.drawLine(-11.5f * s, -2.6f * s, -11.5f * s, 2.6f * s, arrowBindingPaint)
        canvas.drawLine(-24.5f * s, -2.5f * s, -24.5f * s, 2.5f * s, arrowBindingPaint)
        canvas.drawLine(12.2f * s, -2.9f * s, 12.2f * s, 2.9f * s, arrowBindingPaint)

        // Končík šípu (nock) na samotnom konci
        canvas.drawCircle(-28.5f * s, 0f, 1.9f * s, arrowFletchingTipPaint)

        // 4. Kovaný vikingský hrot so spätnými háčikmi (dvojplošné ostrie)
        val upperTipPaint = if (isCrit) arrowTipCritLightPaint else arrowTipLightPaint
        val lowerTipPaint = if (isCrit) arrowTipCritDarkPaint else arrowTipDarkPaint

        // Horná osvetlená fazeta hrotu
        arrowPath.reset()
        arrowPath.moveTo(29.5f * s, 0f)
        arrowPath.lineTo(10.5f * s, -7.8f * s)
        arrowPath.lineTo(14.5f * s, -2.0f * s)
        arrowPath.lineTo(14.5f * s, 0f)
        arrowPath.close()
        canvas.drawPath(arrowPath, upperTipPaint)

        // Spodná zatienená fazeta hrotu
        arrowAccentPath.reset()
        arrowAccentPath.moveTo(29.5f * s, 0f)
        arrowAccentPath.lineTo(14.5f * s, 0f)
        arrowAccentPath.lineTo(14.5f * s, 2.0f * s)
        arrowAccentPath.lineTo(10.5f * s, 7.8f * s)
        arrowAccentPath.close()
        canvas.drawPath(arrowAccentPath, lowerTipPaint)

        // Celý obrys hrotu
        arrowPath.reset()
        arrowPath.moveTo(29.5f * s, 0f)
        arrowPath.lineTo(10.5f * s, -7.8f * s)
        arrowPath.lineTo(14.5f * s, -2.0f * s)
        arrowPath.lineTo(14.5f * s, 2.0f * s)
        arrowPath.lineTo(10.5f * s, 7.8f * s)
        arrowPath.close()
        arrowOutlinePaint.strokeWidth = 1.3f * s
        canvas.drawPath(arrowPath, arrowOutlinePaint)

        // Ostrý stredový hrebeň a lesk špičky
        arrowRidgePaint.strokeWidth = 1.35f * s
        canvas.drawLine(14.5f * s, 0f, 27.5f * s, 0f, arrowRidgePaint)

        canvas.restore()
    }
}
