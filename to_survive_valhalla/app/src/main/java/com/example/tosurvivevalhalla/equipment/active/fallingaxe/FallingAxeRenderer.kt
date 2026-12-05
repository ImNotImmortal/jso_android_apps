package com.example.tosurvivevalhalla.equipment.active.fallingaxe

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/**
 * Zodpovedá za vykresľovanie vizuálnych efektov Padajúcej Sekery / Valkýrskeho Labrysu (projektil, ikona, model).
 */
class FallingAxeRenderer {
    // Znovupoužiteľné Paint a Path objekty pre Valkýrsky Labrys (Padajúca sekera, bez alokácií každý snímok)
    private val labrysShaftPaint = Paint().apply {
        color = Color.parseColor("#4E342E")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val labrysBladePaint = Paint().apply {
        color = Color.parseColor("#455A64")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val labrysGoldFillPaint = Paint().apply {
        color = Color.parseColor("#FFD700")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val labrysGoldStrokePaint = Paint().apply {
        color = Color.parseColor("#B8860B")
        style = Paint.Style.STROKE
        isAntiAlias = true
    }
    private val labrysGoldTrimPaint = Paint().apply {
        color = Color.parseColor("#FFD700")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val labrysEdgeWarmPaint = Paint().apply {
        color = Color.parseColor("#FFF8E1")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val labrysEdgeCorePaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val labrysGlowArcPaint = Paint().apply {
        color = Color.parseColor("#FFD700")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val labrysPath = Path()
    private val labrysEdgePath = Path()
    private val labrysRect = RectF()

    /**
     * Vykreslí letiaci a padajúci Valkýrsky Labrys (Padajúca sekera) so zlatým vírom
     * a zvislými zlatými rýchlostnými čiarami, ktoré zosilnejú pri páde nadol.
     */
    fun drawProjectile(canvas: Canvas, axe: FallingAxeProjectile, scale: Float) {
        val axeSize = 92.4f * scale
        val arcRadius = axeSize * 0.62f

        // 1. Zvislé rýchlostné čiary pádu nad sekerou (zobrazujú sa plynule pri páde nadol)
        if (axe.velY > 0f) {
            val fallFactor = (axe.velY / 600f).coerceIn(0f, 1f)
            val streakOuterAlpha = (105 * fallFactor).toInt().coerceIn(0, 255)
            val streakCoreAlpha = (175 * fallFactor).toInt().coerceIn(0, 255)
            val dx = arcRadius * 0.50f
            val baseTopY = axe.y - arcRadius - 11f * scale
            val streakLen = (36f + 22f * fallFactor) * scale

            labrysGlowArcPaint.strokeWidth = 7.5f * scale
            labrysGlowArcPaint.alpha = streakOuterAlpha
            labrysEdgeWarmPaint.strokeWidth = 2.8f * scale
            labrysEdgeWarmPaint.alpha = streakCoreAlpha

            // Ľavá, stredná (dlhšia) a pravá čiara pádu
            canvas.drawLine(axe.x - dx, baseTopY, axe.x - dx, baseTopY + streakLen, labrysGlowArcPaint)
            canvas.drawLine(axe.x - dx, baseTopY + 5f * scale, axe.x - dx, baseTopY + streakLen, labrysEdgeWarmPaint)

            canvas.drawLine(axe.x, baseTopY - 11f * scale, axe.x, baseTopY + streakLen - 5f * scale, labrysGlowArcPaint)
            canvas.drawLine(axe.x, baseTopY - 4f * scale, axe.x, baseTopY + streakLen - 5f * scale, labrysEdgeWarmPaint)

            canvas.drawLine(axe.x + dx, baseTopY + 3f * scale, axe.x + dx, baseTopY + streakLen + 3f * scale, labrysGlowArcPaint)
            canvas.drawLine(axe.x + dx, baseTopY + 8f * scale, axe.x + dx, baseTopY + streakLen + 3f * scale, labrysEdgeWarmPaint)
        }

        // 2. Rotujúci zlatý ťažký vír + samotný Valkýrsky Labrys
        canvas.save()
        canvas.rotate(axe.rotationAngle, axe.x, axe.y)

        labrysRect.set(
            axe.x - arcRadius,
            axe.y - arcRadius,
            axe.x + arcRadius,
            axe.y + arcRadius
        )
        labrysGlowArcPaint.strokeWidth = arcRadius * 0.16f
        labrysGlowArcPaint.alpha = 115
        labrysEdgeWarmPaint.strokeWidth = arcRadius * 0.055f
        labrysEdgeWarmPaint.alpha = 195

        canvas.drawArc(labrysRect, -45f, 115f, false, labrysGlowArcPaint)
        canvas.drawArc(labrysRect, -30f, 90f, false, labrysEdgeWarmPaint)
        canvas.drawArc(labrysRect, 135f, 115f, false, labrysGlowArcPaint)
        canvas.drawArc(labrysRect, 150f, 90f, false, labrysEdgeWarmPaint)

        drawValkyrieLabrys(canvas, axe.x, axe.y, axeSize)
        canvas.restore()
    }

    /**
     * Vykreslí HUD / Level-Up ikonu Valkýrskeho Labrysu so zvislými zlatými čiarami pádu.
     */
    fun drawIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width()

        // Tri zvislé zlaté čiary pádu v hornej časti slotu
        labrysGlowArcPaint.strokeWidth = (size * 0.032f).coerceAtLeast(2.2f)
        labrysGlowArcPaint.alpha = 215
        canvas.drawLine(cx - size * 0.27f, cy - size * 0.41f, cx - size * 0.27f, cy - size * 0.22f, labrysGlowArcPaint)
        canvas.drawLine(cx - size * 0.10f, cy - size * 0.44f, cx - size * 0.10f, cy - size * 0.25f, labrysGlowArcPaint)
        canvas.drawLine(cx + size * 0.12f, cy - size * 0.41f, cx + size * 0.12f, cy - size * 0.25f, labrysGlowArcPaint)

        canvas.save()
        canvas.translate(cx, cy + size * 0.06f)
        canvas.rotate(32f)
        drawValkyrieLabrys(canvas, 0f, 0f, size * 0.72f)
        canvas.restore()
    }

    /**
     * Vykreslí monumentálnu symetrickú dvojčepeľovú sekeru Valkýrsky Labrys:
     * ťažká tmavá rúčka, vysoký zlatý kopijovitý hrot, krídlové čepele so zlatým zdobením
     * a centrálny zlatý kosoštvorcový štítok.
     */
    fun drawValkyrieLabrys(canvas: Canvas, x: Float, y: Float, size: Float) {
        val half = size / 2f

        // 1. Ťažká tmavá drevená rúčka
        labrysShaftPaint.strokeWidth = size * 0.12f
        canvas.drawLine(x, y - half * 0.80f, x, y + half * 0.94f, labrysShaftPaint)

        // 2. Vysoký zlatý kopijovitý hrot navrchu
        labrysPath.reset()
        labrysPath.moveTo(x - size * 0.09f, y - half * 0.58f)
        labrysPath.lineTo(x, y - half * 1.04f)
        labrysPath.lineTo(x + size * 0.09f, y - half * 0.58f)
        labrysPath.close()
        canvas.drawPath(labrysPath, labrysGoldFillPaint)

        // 3. Masívne symetrické krídlové dvojčepele (ľavá a pravá)
        labrysGoldTrimPaint.strokeWidth = size * 0.035f
        labrysEdgeWarmPaint.strokeWidth = size * 0.065f
        labrysEdgeWarmPaint.alpha = 255
        labrysEdgeCorePaint.strokeWidth = size * 0.025f
        labrysEdgeCorePaint.alpha = 255

        for (i in 0..1) {
            val dir = if (i == 0) -1f else 1f

            labrysPath.reset()
            labrysPath.moveTo(x + dir * size * 0.08f, y - half * 0.50f)
            labrysPath.lineTo(x + dir * half * 0.88f, y - half * 0.88f)
            labrysPath.cubicTo(
                x + dir * half * 1.08f, y - half * 0.34f,
                x + dir * half * 1.06f, y + half * 0.10f,
                x + dir * half * 0.78f, y + half * 0.52f
            )
            labrysPath.cubicTo(
                x + dir * half * 0.45f, y + half * 0.24f,
                x + dir * half * 0.28f, y + half * 0.12f,
                x + dir * size * 0.08f, y + half * 0.08f
            )
            labrysPath.close()
            canvas.drawPath(labrysPath, labrysBladePaint)

            // Zlaté krídlové zdobenie vnútri čepele
            canvas.drawLine(
                x + dir * size * 0.12f, y - half * 0.36f,
                x + dir * half * 0.65f, y - half * 0.58f,
                labrysGoldTrimPaint
            )
            canvas.drawLine(
                x + dir * size * 0.12f, y - half * 0.14f,
                x + dir * half * 0.62f, y - half * 0.14f,
                labrysGoldTrimPaint
            )

            // Svetlé strieborno-zlaté ostrie na vonkajšom okraji
            labrysEdgePath.reset()
            labrysEdgePath.moveTo(x + dir * half * 0.86f, y - half * 0.86f)
            labrysEdgePath.cubicTo(
                x + dir * half * 1.06f, y - half * 0.34f,
                x + dir * half * 1.04f, y + half * 0.10f,
                x + dir * half * 0.76f, y + half * 0.50f
            )
            canvas.drawPath(labrysEdgePath, labrysEdgeWarmPaint)
            canvas.drawPath(labrysEdgePath, labrysEdgeCorePaint)
        }

        // 4. Stredový zlatý kosoštvorcový štítok
        labrysPath.reset()
        labrysPath.moveTo(x, y - half * 0.52f)
        labrysPath.lineTo(x + size * 0.15f, y - half * 0.22f)
        labrysPath.lineTo(x, y + half * 0.08f)
        labrysPath.lineTo(x - size * 0.15f, y - half * 0.22f)
        labrysPath.close()
        canvas.drawPath(labrysPath, labrysGoldFillPaint)
        labrysGoldStrokePaint.strokeWidth = (size * 0.02f).coerceAtLeast(1.3f)
        canvas.drawPath(labrysPath, labrysGoldStrokePaint)
    }
}
