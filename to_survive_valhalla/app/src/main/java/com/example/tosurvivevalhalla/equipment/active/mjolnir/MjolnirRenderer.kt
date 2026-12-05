package com.example.tosurvivevalhalla.equipment.active.mjolnir

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.tosurvivevalhalla.equipment.active.electricHash
import kotlin.math.cos
import kotlin.math.sin

/**
 * Zodpovedá za vykresľovanie vizuálnych efektov Mjolniru (projektil kladiva s elektrizujúcou aurou, bleskami a iskrami, model kladiva, ikona).
 */
class MjolnirRenderer {
    // Znovupoužiteľné Paint a Path objekty pre elektrizujúci efekt projektilu Mjolnir (bez alokácií každý snímok)
    private val mjolnirAuraOuterPaint = Paint().apply {
        color = Color.parseColor("#2979FF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val mjolnirAuraInnerPaint = Paint().apply {
        color = Color.parseColor("#00E5FF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val mjolnirBoltGlowPaint = Paint().apply {
        color = Color.parseColor("#00E5FF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val mjolnirBoltCorePaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val mjolnirSparkPaint = Paint().apply {
        color = Color.parseColor("#E0F7FA")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val mjolnirBoltPath = Path()

    /**
     * Vykreslí letiaci projektil Mjolniru s elektrizujúcim efektom:
     * pulzujúca plazmová aura, dva kľukaté blesky v trajektórii letu,
     * praskajúce elektrické výboje okolo rotujúceho kladiva a odletujúce iskry.
     */
    fun drawProjectile(canvas: Canvas, hammer: MjolnirProjectile, scale: Float) {
        val hx = hammer.x
        val hy = hammer.y
        val hammerSize = 60f * scale

        // Nezávislé kmitanie pre každé kladivo (~25 zábleskov/s pri rýchlosti 650 px/s)
        val instanceSeed = System.identityHashCode(hammer)
        val flickerTick = (hammer.distanceTraveled / 26f).toInt()
        val baseSeed = instanceSeed xor (flickerTick * 92821)

        // 1. Pulzujúca elektrická aura za kladivom
        val pulse = 0.5f + 0.5f * sin(hammer.distanceTraveled * 0.08f)
        mjolnirAuraOuterPaint.alpha = (50 + (28 * pulse).toInt()).coerceIn(0, 255)
        mjolnirAuraInnerPaint.alpha = (68 + (36 * pulse).toInt()).coerceIn(0, 255)
        canvas.drawCircle(hx, hy, (42f + 6f * pulse) * scale, mjolnirAuraOuterPaint)
        canvas.drawCircle(hx, hy, (27f + 4f * pulse) * scale, mjolnirAuraInnerPaint)

        // 2. Kľukatá blesková stopa ťahajúca sa za letiacim Mjolnirom
        val trailLength = hammer.distanceTraveled.coerceAtMost(115f * scale)
        if (trailLength > 12f * scale) {
            val perpX = -hammer.dirY
            val perpY = hammer.dirX
            val segments = 5

            for (boltIdx in 0..1) {
                val lateralOffset = if (boltIdx == 0) -12f * scale else 12f * scale
                val thisTrailLen = trailLength * (if (boltIdx == 0) 1.0f else 0.78f)

                mjolnirBoltPath.reset()
                val startX = hx + perpX * (lateralOffset * 0.65f)
                val startY = hy + perpY * (lateralOffset * 0.65f)
                mjolnirBoltPath.moveTo(startX, startY)

                for (seg in 1..segments) {
                    val t = seg.toFloat() / segments
                    val backDist = thisTrailLen * t
                    val jitterAmp = (18f * scale) * (1f - t * 0.35f)
                    val jitter = electricHash(baseSeed + boltIdx * 131 + seg * 37) * jitterAmp
                    val taperOffset = lateralOffset * (1f - t * 0.45f) + jitter
                    val px = hx - hammer.dirX * backDist + perpX * taperOffset
                    val py = hy - hammer.dirY * backDist + perpY * taperOffset
                    mjolnirBoltPath.lineTo(px, py)
                }

                mjolnirBoltGlowPaint.strokeWidth = (if (boltIdx == 0) 6.5f else 5.0f) * scale
                mjolnirBoltGlowPaint.alpha = if (boltIdx == 0) 165 else 125
                canvas.drawPath(mjolnirBoltPath, mjolnirBoltGlowPaint)

                mjolnirBoltCorePaint.strokeWidth = (if (boltIdx == 0) 2.4f else 1.8f) * scale
                mjolnirBoltCorePaint.alpha = if (boltIdx == 0) 235 else 195
                canvas.drawPath(mjolnirBoltPath, mjolnirBoltCorePaint)
            }
        }

        // 3. Samotný model rotujúceho Mjolniru
        canvas.save()
        canvas.rotate(hammer.rotationAngle, hx, hy)
        drawDoubleHeadedMjolnirHammer(canvas, hx, hy, hammerSize)
        canvas.restore()

        // 4. Praskajúce elektrické oblúky (výboje) obopínajúce rotujúce kladivo
        val arcCount = 3
        val arcSteps = 4
        for (arcIdx in 0 until arcCount) {
            val startAngle = (electricHash(baseSeed + arcIdx * 211 + 7) * Math.PI).toFloat()
            val arcSpan = (1.15f + 0.55f * (0.5f + 0.5f * electricHash(baseSeed + arcIdx * 211 + 19)))
            val baseR = (26f + 10f * (arcIdx % 2)) * scale

            mjolnirBoltPath.reset()
            for (step in 0..arcSteps) {
                val u = step.toFloat() / arcSteps
                val theta = startAngle + arcSpan * u
                val radialJitter = if (step == 0 || step == arcSteps) {
                    electricHash(baseSeed + arcIdx * 313 + step * 53) * 4f * scale
                } else {
                    electricHash(baseSeed + arcIdx * 313 + step * 53) * 12f * scale
                }
                val r = baseR + radialJitter
                val px = hx + cos(theta) * r
                val py = hy + sin(theta) * r
                if (step == 0) mjolnirBoltPath.moveTo(px, py) else mjolnirBoltPath.lineTo(px, py)
            }

            mjolnirBoltGlowPaint.strokeWidth = 5.2f * scale
            mjolnirBoltGlowPaint.alpha = 185
            canvas.drawPath(mjolnirBoltPath, mjolnirBoltGlowPaint)

            mjolnirBoltCorePaint.strokeWidth = 2.0f * scale
            mjolnirBoltCorePaint.alpha = 245
            canvas.drawPath(mjolnirBoltPath, mjolnirBoltCorePaint)
        }

        // 5. Odletujúce elektrické iskry okolo kladiva a v jeho brázde
        for (sparkIdx in 0..4) {
            val sAngle = (electricHash(baseSeed + sparkIdx * 97 + 41) * Math.PI).toFloat()
            val sDist = (28f + 22f * (0.5f + 0.5f * electricHash(baseSeed + sparkIdx * 97 + 67))) * scale
            val sx = hx + cos(sAngle) * sDist - hammer.dirX * (sparkIdx * 6f * scale)
            val sy = hy + sin(sAngle) * sDist - hammer.dirY * (sparkIdx * 6f * scale)
            val sparkR = (2.2f + 1.8f * (0.5f + 0.5f * electricHash(baseSeed + sparkIdx * 97 + 89))) * scale

            mjolnirSparkPaint.color = if (sparkIdx % 2 == 0) Color.parseColor("#FFFFFF") else Color.parseColor("#00E5FF")
            mjolnirSparkPaint.alpha = 225
            canvas.drawCircle(sx, sy, sparkR, mjolnirSparkPaint)
        }
    }

    fun drawDoubleHeadedMjolnirHammer(canvas: Canvas, x: Float, y: Float, size: Float) {
        val half = size / 2f

        val handlePaint = Paint().apply {
            color = Color.parseColor("#5C3A1E")
            strokeWidth = size * 0.13f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        val wrapPaint = Paint().apply {
            color = Color.parseColor("#1C1613")
            strokeWidth = size * 0.16f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        val steelHeadPaint = Paint().apply {
            color = Color.parseColor("#78909C")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val steelHighlightPaint = Paint().apply {
            color = Color.parseColor("#CFD8DC")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val goldRunePaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val electricGlowPaint = Paint().apply {
            color = Color.parseColor("#00E5FF")
            style = Paint.Style.STROKE
            strokeWidth = size * 0.05f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        canvas.drawLine(x, y - half * 0.85f, x, y + half * 0.85f, handlePaint)

        canvas.drawLine(x, y + half * 0.15f, x, y + half * 0.25f, wrapPaint)
        canvas.drawLine(x, y + half * 0.45f, x, y + half * 0.55f, wrapPaint)

        val headWidth = size * 0.85f
        val headHeight = size * 0.42f
        val headLeft = x - headWidth / 2f
        val headTop = y - half * 0.75f

        val headRect = RectF(headLeft, headTop, headLeft + headWidth, headTop + headHeight)
        canvas.drawRoundRect(headRect, 10f, 10f, steelHeadPaint)

        val highlightRect = RectF(headLeft + 4f, headTop + 3f, headLeft + headWidth - 4f, headTop + headHeight * 0.4f)
        canvas.drawRoundRect(highlightRect, 4f, 4f, steelHighlightPaint)

        canvas.drawCircle(x, headTop + headHeight / 2f, size * 0.12f, goldRunePaint)

        canvas.drawLine(headLeft, headTop, headLeft - 6f, headTop - 6f, electricGlowPaint)
        canvas.drawLine(headLeft + headWidth, headTop, headLeft + headWidth + 6f, headTop - 6f, electricGlowPaint)
    }

    /**
     * Vykreslí HUD / Level-Up ikonu Mjolniru.
     */
    fun drawIcon(canvas: Canvas, rect: RectF) {
        drawDoubleHeadedMjolnirHammer(canvas, rect.centerX(), rect.centerY(), rect.width() * 0.75f)
    }
}
