package com.example.tosurvivevalhalla.equipment.active.flamespheres

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.example.tosurvivevalhalla.player.Player
import kotlin.math.cos
import kotlin.math.sin

/**
 * Zodpovedá za vykresľovanie vizuálnych efektov Plamenných Sfér (sféry rotujúce v orbite, ikona).
 */
class FlameSpheresRenderer {
    private val fireGlowPaint = Paint().apply {
        color = Color.parseColor("#88FF3D00")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val fireCorePaint = Paint().apply {
        color = Color.parseColor("#FFD600")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val fireHotPaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val trailPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    /**
     * Vykreslí rotujúce plamenné sféry v orbite okolo hráča.
     */
    fun drawFlameSpheres(canvas: Canvas, flameSpheres: FlameSpheres, player: Player, scale: Float) {
        if (!flameSpheres.isVisibleInWorld) return

        val fadeFrac = flameSpheres.getSphereAlphaFraction()

        fireGlowPaint.alpha = (0x88 * fadeFrac).toInt().coerceIn(0, 255)
        fireCorePaint.alpha = (255 * fadeFrac).toInt().coerceIn(0, 255)
        fireHotPaint.alpha = (255 * fadeFrac).toInt().coerceIn(0, 255)

        val sphereCount = flameSpheres.sphereCount.coerceAtLeast(1)
        val angleStep = 360f / sphereCount
        val baseAngleDeg = flameSpheres.currentAngleDeg
        val radius = flameSpheres.orbitRadius
        val scaleRadius = scale * (0.3f + 0.7f * fadeFrac)

        for (i in 0 until sphereCount) {
            val mainAngleDeg = baseAngleDeg + (i * angleStep)

            for (t in 1..3) {
                val trailAngleDeg = mainAngleDeg - (t * 9f)
                val trailRad = Math.toRadians(trailAngleDeg.toDouble())
                val tx = player.x + cos(trailRad).toFloat() * radius
                val ty = player.y + sin(trailRad).toFloat() * radius

                val trailAlpha = ((1f - t * 0.28f) * 200 * fadeFrac).toInt().coerceIn(0, 255)
                val trailSize = (22f - t * 5f) * scaleRadius

                trailPaint.color = if (t == 1) Color.parseColor("#FF6D00") else Color.parseColor("#DD2C00")
                trailPaint.alpha = trailAlpha
                canvas.drawCircle(tx, ty, trailSize, trailPaint)
            }

            val mainRad = Math.toRadians(mainAngleDeg.toDouble())
            val fx = player.x + cos(mainRad).toFloat() * radius
            val fy = player.y + sin(mainRad).toFloat() * radius

            canvas.drawCircle(fx, fy, 26f * scaleRadius, fireGlowPaint)
            canvas.drawCircle(fx, fy, 16f * scaleRadius, fireCorePaint)
            canvas.drawCircle(fx, fy, 8f * scaleRadius, fireHotPaint)
        }
    }

    /**
     * Vykreslí HUD / Level-Up ikonu Plamenných Sfér.
     */
    fun drawIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width()

        val orbitPaint = Paint().apply {
            color = Color.parseColor("#55FF6D00")
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }
        val orbitRadius = size * 0.32f
        canvas.drawCircle(cx, cy, orbitRadius, orbitPaint)

        val heroCorePaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawCircle(cx, cy, size * 0.08f, heroCorePaint)

        val iconGlowPaint = Paint().apply { color = Color.parseColor("#88FF3D00"); style = Paint.Style.FILL; isAntiAlias = true }
        val iconCorePaint = Paint().apply { color = Color.parseColor("#FFD600"); style = Paint.Style.FILL; isAntiAlias = true }
        val iconHotPaint = Paint().apply { color = Color.parseColor("#FFFFFF"); style = Paint.Style.FILL; isAntiAlias = true }

        val angles = arrayOf(-90f, 30f, 150f)
        for (angleDeg in angles) {
            val rad = Math.toRadians(angleDeg.toDouble())
            val sx = cx + cos(rad).toFloat() * orbitRadius
            val sy = cy + sin(rad).toFloat() * orbitRadius

            canvas.drawCircle(sx, sy, size * 0.12f, iconGlowPaint)
            canvas.drawCircle(sx, sy, size * 0.07f, iconCorePaint)
            canvas.drawCircle(sx, sy, size * 0.035f, iconHotPaint)
        }
    }
}
