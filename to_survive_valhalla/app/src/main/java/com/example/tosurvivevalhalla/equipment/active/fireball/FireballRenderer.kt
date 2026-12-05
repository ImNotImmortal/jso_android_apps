package com.example.tosurvivevalhalla.equipment.active.fireball

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.tosurvivevalhalla.equipment.active.electricHash
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Zodpovedá za vykresľovanie vizuálnych efektov Ohnivej Gule (projektily kométy, plamene na nepriateľoch, ikona).
 */
class FireballRenderer {
    // Znovupoužiteľné Paint a Path objekty pre projektil Ohnivej gule (bez alokácií každý snímok)
    private val fbHaloPaint = Paint().apply {
        color = Color.parseColor("#FF3D00")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val fbOuterFlamePaint = Paint().apply {
        color = Color.parseColor("#DD2C00")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val fbMidFlamePaint = Paint().apply {
        color = Color.parseColor("#FF6D00")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val fbInnerCorePaint = Paint().apply {
        color = Color.parseColor("#FFD600")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val fbWhiteHotPaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val fbEmberPaint = Paint().apply {
        color = Color.parseColor("#FFD600")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val fbPath = Path()

    /**
     * Vykreslí letiaci projektil Ohnivej gule ako živú ohnivú kométu:
     * pulzujúca tepelná aura, vlniaci sa karmínový a oranžový plamenný chvost s bočnými jazykmi,
     * bielo-žeravé jadro a prúd odletujúcich uhlíkov/iskier v brázde.
     */
    fun drawProjectile(canvas: Canvas, fireball: FireballProjectile, scale: Float) {
        val angleDeg = Math.toDegrees(atan2(fireball.dirY.toDouble(), fireball.dirX.toDouble())).toFloat()
        val idHash = System.identityHashCode(fireball)
        val phase = fireball.distanceTraveled * 0.045f + (idHash and 0xFF) * 0.12f
        val wave1 = sin(phase)
        val wave2 = cos(phase * 1.45f)
        val pulse = 0.5f + 0.5f * sin(phase * 1.9f)

        val baseR = 28f * scale
        val burnBoost = if (fireball.isBurnEnabled) 1.22f else 1.0f
        val tailGrow = (fireball.distanceTraveled / (90f * scale)).coerceIn(0.28f, 1.0f)

        canvas.save()
        canvas.translate(fireball.x, fireball.y)
        canvas.rotate(angleDeg)

        // 1. Pulzujúca tepelná aura okolo hlavy ohnivej gule
        fbHaloPaint.color = Color.parseColor("#FF3D00")
        fbHaloPaint.alpha = (52 + (26 * pulse).toInt()).coerceIn(0, 255)
        canvas.drawCircle(-6f * scale, 0f, (42f + 6f * pulse) * scale * (if (fireball.isBurnEnabled) 1.12f else 1.0f), fbHaloPaint)

        fbHaloPaint.color = Color.parseColor("#FF6D00")
        fbHaloPaint.alpha = (75 + (28 * pulse).toInt()).coerceIn(0, 255)
        canvas.drawCircle(0f, 0f, (30f + 3f * pulse) * scale, fbHaloPaint)

        // 2. Vonkajší karmínovo-červený plamenný chvost (vlniaci sa tvar kométy)
        val outerTailLen = 112f * scale * tailGrow * burnBoost
        val outerTailY = wave1 * 11f * scale
        fbPath.reset()
        fbPath.moveTo(baseR, 0f)
        fbPath.cubicTo(
            baseR, -baseR * 0.92f,
            -baseR * 0.35f, -baseR * 1.20f + wave2 * 5f * scale,
            -outerTailLen, outerTailY
        )
        fbPath.cubicTo(
            -baseR * 0.35f, baseR * 1.20f + wave2 * 5f * scale,
            baseR, baseR * 0.92f,
            baseR, 0f
        )
        fbPath.close()
        fbOuterFlamePaint.alpha = 230
        canvas.drawPath(fbPath, fbOuterFlamePaint)

        // 2b. Dva bočné mihotavé plamenné jazyky odtŕhajúce sa z bokov gule
        val tongueLen = 62f * scale * tailGrow * burnBoost
        for (side in -1..1 step 2) {
            val s = side.toFloat()
            val tWave = if (side < 0) wave2 else -wave1
            fbPath.reset()
            fbPath.moveTo(baseR * 0.25f, s * baseR * 0.72f)
            fbPath.cubicTo(
                -baseR * 0.45f, s * (baseR * 1.22f + tWave * 5f * scale),
                -tongueLen * 0.75f, s * (baseR * 1.05f + tWave * 7f * scale),
                -tongueLen, s * (baseR * 0.68f + tWave * 8f * scale)
            )
            fbPath.cubicTo(
                -tongueLen * 0.65f, s * baseR * 0.48f,
                -baseR * 0.30f, s * baseR * 0.42f,
                baseR * 0.25f, s * baseR * 0.72f
            )
            fbPath.close()
            fbOuterFlamePaint.alpha = 185
            canvas.drawPath(fbPath, fbOuterFlamePaint)
        }

        // 3. Stredná jasne oranžová vrstva plameňa
        val midR = 21.5f * scale
        val midTailLen = 76f * scale * tailGrow * burnBoost
        val midTailY = wave2 * 7f * scale
        fbPath.reset()
        fbPath.moveTo(midR + 2f * scale, 0f)
        fbPath.cubicTo(
            midR + 2f * scale, -midR * 0.95f,
            -midR * 0.35f, -midR * 1.12f - wave1 * 3.5f * scale,
            -midTailLen, midTailY
        )
        fbPath.cubicTo(
            -midR * 0.35f, midR * 1.12f - wave1 * 3.5f * scale,
            midR + 2f * scale, midR * 0.95f,
            midR + 2f * scale, 0f
        )
        fbPath.close()
        canvas.drawPath(fbPath, fbMidFlamePaint)

        // 4. Vnútorné žeravé žlto-zlaté jadro
        val coreR = 14.5f * scale
        val coreTailLen = 44f * scale * tailGrow
        val coreTailY = -wave1 * 4f * scale
        fbPath.reset()
        fbPath.moveTo(coreR + 3.5f * scale, 0f)
        fbPath.cubicTo(
            coreR + 3.5f * scale, -coreR * 0.92f,
            -coreR * 0.30f, -coreR * 1.04f,
            -coreTailLen, coreTailY
        )
        fbPath.cubicTo(
            -coreR * 0.30f, coreR * 1.04f,
            coreR + 3.5f * scale, coreR * 0.92f,
            coreR + 3.5f * scale, 0f
        )
        fbPath.close()
        canvas.drawPath(fbPath, fbInnerCorePaint)

        // 5. Bielo-žeravý stred sústredený k prednému čelu kométy
        val hotR = (8.2f + 1.2f * pulse) * scale
        fbPath.reset()
        fbPath.moveTo(hotR + 5f * scale, 0f)
        fbPath.cubicTo(
            hotR + 5f * scale, -hotR * 0.88f,
            -hotR * 0.4f, -hotR * 0.85f,
            -hotR * 2.0f, 0f
        )
        fbPath.cubicTo(
            -hotR * 0.4f, hotR * 0.85f,
            hotR + 5f * scale, hotR * 0.88f,
            hotR + 5f * scale, 0f
        )
        fbPath.close()
        canvas.drawPath(fbPath, fbWhiteHotPaint)

        // 6. Prúd odletujúcich žeravých uhlíkov a iskier v brázde
        val emberCount = if (fireball.isBurnEnabled) 9 else 7
        val maxEmberDist = 135f * scale * tailGrow * burnBoost
        for (i in 0 until emberCount) {
            val rawDist = (fireball.distanceTraveled * 0.65f + i * (maxEmberDist / emberCount)) % maxEmberDist
            val t = (rawDist / maxEmberDist).coerceIn(0f, 1f)
            val ex = -16f * scale - rawDist
            val lane = electricHash(idHash + i * 73)
            val ey = lane * (14f + 22f * t) * scale + sin(phase * 1.6f + i * 1.7f) * 5f * scale
            val emberR = ((4.6f - 2.6f * t) * scale).coerceAtLeast(1.3f * scale)
            val emberAlpha = ((1f - t * t) * 235).toInt().coerceIn(0, 255)

            fbEmberPaint.color = when {
                t < 0.25f -> Color.parseColor("#FFFFFF")
                t < 0.62f -> Color.parseColor("#FFD600")
                else -> Color.parseColor("#FF6D00")
            }
            fbEmberPaint.alpha = emberAlpha
            canvas.drawCircle(ex, ey, emberR, fbEmberPaint)
        }

        canvas.restore()
    }

    /**
     * Vykreslí mihotavý plamienok na zapálenom nepriateľovi (Burn DoT z Ohnivej gule).
     */
    fun drawBurningEnemyFlame(
        canvas: Canvas,
        x: Float,
        y: Float,
        scale: Float,
        timeSec: Float,
        seed: Int
    ) {
        val phase = timeSec * 12f + (seed and 0xFF) * 0.1f
        val sway = sin(phase) * 3.5f * scale
        val h = (18f + 3.5f * cos(phase * 1.3f)) * scale
        val w = 9f * scale

        // Vonkajší oranžový plamienok
        fbPath.reset()
        fbPath.moveTo(x + sway, y - h)
        fbPath.cubicTo(x + w, y - h * 0.45f, x + w * 0.9f, y, x, y + 3f * scale)
        fbPath.cubicTo(x - w * 0.9f, y, x - w, y - h * 0.45f, x + sway, y - h)
        fbPath.close()
        canvas.drawPath(fbPath, fbMidFlamePaint)

        // Vnútorný žltý plamienok
        val ih = h * 0.58f
        val iw = w * 0.55f
        fbPath.reset()
        fbPath.moveTo(x + sway * 0.5f, y - ih)
        fbPath.cubicTo(x + iw, y - ih * 0.4f, x + iw * 0.85f, y, x, y + 1.5f * scale)
        fbPath.cubicTo(x - iw * 0.85f, y, x - iw, y - ih * 0.4f, x + sway * 0.5f, y - ih)
        fbPath.close()
        canvas.drawPath(fbPath, fbInnerCorePaint)
    }

    /**
     * Vykreslí HUD / Level-Up ikonu Ohnivej gule.
     */
    fun drawIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width()

        val tailPaint = Paint().apply {
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        for (i in 1..4) {
            val tx = cx - (i * size * 0.09f)
            val ty = cy + (i * size * 0.06f)
            val r = (size * 0.15f) * (1f - i * 0.18f)
            tailPaint.color = if (i <= 2) Color.parseColor("#FF6D00") else Color.parseColor("#DD2C00")
            tailPaint.alpha = 255 - (i * 45)
            canvas.drawCircle(tx, ty, r, tailPaint)
        }

        val fbGlowPaint = Paint().apply { color = Color.parseColor("#FF3D00"); style = Paint.Style.FILL; isAntiAlias = true }
        val fbCorePaint = Paint().apply { color = Color.parseColor("#FFD600"); style = Paint.Style.FILL; isAntiAlias = true }
        val fbHotPaint = Paint().apply { color = Color.parseColor("#FFFFFF"); style = Paint.Style.FILL; isAntiAlias = true }

        val headX = cx + size * 0.12f
        val headY = cy - size * 0.08f
        canvas.drawCircle(headX, headY, size * 0.22f, fbGlowPaint)
        canvas.drawCircle(headX, headY, size * 0.14f, fbCorePaint)
        canvas.drawCircle(headX, headY, size * 0.07f, fbHotPaint)
    }
}
