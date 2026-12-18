package com.example.tosurvivevalhalla.nonplayercharacters.enemies.runestoneconstruct

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dedikovaný 2D cel-shaded vektorový renderer pre nepriateľa **Runový Golem** ([RunestoneConstruct]),
 * vychádzajúci z vizuálneho návrhu č. 1 (*Classic Runestone Construct*):
 * - Levitujúce bloky machovej žuly (`#26292E`, `#525861`, `#7D8590`) s tmavými kontúrami (`#101318`)
 *   a machovými plochami (`#35522B`, `#5A8245`).
 * - Centrálne pulzujúce modré runové jadro, energetické väzby, praskliny plné modrej energie
 *   a vyryté staroseverské runy (`#3B82F6`, `#93C5FD`, `#EFF6FF`).
 * - Procedurálna levitačná animácia blokov, orbitujúcich kamenných úlomkov a ťažký úder
 *   kamennou päsťou pri útoku na hrdinu.
 * - Nulová alokácia v render slučke (všetky `Paint`, `Path`, `RectF` a shadery sú predalokované).
 */
class RunestoneConstructRenderer {

    // Predalokované štetce (Classic Runestone Construct paleta)
    private val inkStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#101318")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(122, 6, 11, 10)
        style = Paint.Style.FILL
    }
    private val stoneDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#26292E")
        style = Paint.Style.FILL
    }
    private val stoneMidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#525861")
        style = Paint.Style.FILL
    }
    private val stoneLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7D8590")
        style = Paint.Style.FILL
    }
    private val mossDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#35522B")
        style = Paint.Style.FILL
    }
    private val mossLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5A8245")
        style = Paint.Style.FILL
    }
    private val runeMainFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3B82F6")
        style = Paint.Style.FILL
    }
    private val runeWhiteFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EFF6FF")
        style = Paint.Style.FILL
    }
    private val runeMainStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3B82F6")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val runeBrightStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#93C5FD")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val groundRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(175, 59, 130, 246)
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val slamWavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#93C5FD")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    // Predalokovaný radiálny gradient pre modrú runovú žiaru jadra, priezoru a podlahy
    private val blueRuneGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            GLOW_SHADER_RADIUS,
            intArrayOf(
                Color.argb(235, 59, 130, 246),
                Color.argb(105, 59, 130, 246),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    // Predalokovaný radiálny gradient pre jasnú modrobielu žiaru očného priezoru
    private val visorGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            GLOW_SHADER_RADIUS,
            intArrayOf(
                Color.argb(225, 147, 197, 253),
                Color.argb(95, 59, 130, 246),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    // Predalokovaný radiálny gradient pre červený buff zo zavytia Alfa Wild Wolf bossa
    private val howlRageAuraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            GLOW_SHADER_RADIUS,
            intArrayOf(
                Color.parseColor("#9EE61E1E"),
                Color.parseColor("#66C41C1C"),
                Color.parseColor("#228F1111"),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.45f, 0.78f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    // Predalokované cesty a obdĺžniky pre nulovú alokáciu
    private val path = Path()
    private val rect = RectF()

    fun drawRunestoneConstruct(canvas: Canvas, enemy: Enemy, spriteSize: Float) {
        // Proporcionálna mierka zodpovedajúca masívnemu polomeru 50 px
        val s = spriteSize * 0.0112f
        val outlineW = (2.4f * s).coerceAtLeast(1.5f)
        val t = enemy.animTime
        val moving = enemy.isMoving

        val hoverBase = sin(t * 1.15f)
        val torsoBobY = hoverBase * (if (moving) 2.6f else 1.8f) * s
        val headBobY = sin(t * 1.15f - 0.55f) * (if (moving) 3.0f else 2.0f) * s
        val stride = if (moving) sin(t * 1.1f) else 0f
        val runePulse = 0.86f + 0.16f * sin(t * 2.1f)
        val fistSlam = computeFistSlamAmount(enemy)

        canvas.save()
        canvas.translate(enemy.x, enemy.y)
        if (!enemy.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        // 1. Tieň + žiariaci runový magický kruh na zemi (+ červená aura pri buffe Alfa vlka)
        drawGroundLayer(canvas, s, t, runePulse, enemy.isHowlBuffActive)

        // 2. Energetické modré väzby držiace levitujúce kamenné bloky pokope
        drawEnergyBindings(canvas, s, torsoBobY, headBobY, stride, runePulse, fistSlam)

        // 3. Levitujúce kamenné nohy (ťažký rytmický krok pri pohybe)
        val leftLegY = 26f * s + (if (moving) stride * 3.2f * s else sin(t * 1.15f + 0.6f) * 1.2f * s)
        val rightLegY = 26f * s + (if (moving) -stride * 3.2f * s else sin(t * 1.15f - 0.6f) * 1.2f * s)
        drawStoneSlab(canvas, -22f * s, leftLegY, 16f * s, 22f * s, -6f + stride * 4f, outlineW)
        drawStoneSlab(canvas, 22f * s, rightLegY, 16f * s, 22f * s, 6f - stride * 4f, outlineW)

        // 4. Masívny hlavný trup z machovej žuly + praskliny plné modrej energie + centrálne runové jadro
        canvas.save()
        canvas.translate(0f, torsoBobY)
        canvas.rotate(if (moving) stride * 2.4f else sin(t * 0.7f) * 1.0f)
        drawTorsoAndCore(canvas, s, outlineW, runePulse)
        canvas.restore()

        // 5. Levitujúca hlava (monolit) s machom a žiariacim modrým priezorom
        drawFloatingHead(canvas, s, headBobY, outlineW, runePulse)

        // 6. Vznášajúce sa ramená a obrovské kamenné päste (s animáciou ťažkého úderu)
        drawArmsAndFists(canvas, s, t, torsoBobY, stride, fistSlam, outlineW, runePulse)

        // 7. Orbitujúce kamenné úlomky okolo tela
        drawOrbitingShards(canvas, s, t, outlineW)

        canvas.restore()
    }

    private fun computeFistSlamAmount(enemy: Enemy): Float {
        val duration = enemy.attackCooldownDuration
        val remaining = enemy.attackCooldownTimer
        if (duration <= 0f || remaining <= 0f) return 0f
        val elapsedFraction = (1f - (remaining / duration)).coerceIn(0f, 1f)
        // Pomalý ťažký náprah a rázny dopad kamennej päste v prvých ~42 % cooldownu
        return when {
            elapsedFraction < 0.14f -> -(elapsedFraction / 0.14f) * 0.45f
            elapsedFraction < 0.28f -> {
                val p = (elapsedFraction - 0.14f) / 0.14f
                -0.45f + p * 1.45f
            }
            elapsedFraction < 0.44f -> {
                val p = (elapsedFraction - 0.28f) / 0.16f
                1.0f - p
            }
            else -> 0f
        }
    }

    private fun drawGroundLayer(
        canvas: Canvas,
        s: Float,
        t: Float,
        runePulse: Float,
        isHowlBuffActive: Boolean
    ) {
        if (isHowlBuffActive) {
            val ragePulse = 0.92f + 0.14f * sin(t * 3.4f)
            drawRadialGlow(canvas, howlRageAuraPaint, 0f, 39f * s, 54f * s * ragePulse, 20f * s * ragePulse, 255)
        } else {
            drawRadialGlow(canvas, blueRuneGlowPaint, 0f, 39f * s, 42f * s * runePulse, 17f * s * runePulse, 120)
        }

        rect.set(-48f * s, 32f * s, 48f * s, 50f * s)
        canvas.drawOval(rect, shadowPaint)

        groundRingPaint.strokeWidth = 2.4f * s
        groundRingPaint.alpha = (155f * runePulse).toInt().coerceIn(95, 220)
        rect.set(-46f * s, 33f * s, 46f * s, 49f * s)
        canvas.drawOval(rect, groundRingPaint)
    }

    private fun drawEnergyBindings(
        canvas: Canvas,
        s: Float,
        torsoBobY: Float,
        headBobY: Float,
        stride: Float,
        runePulse: Float,
        fistSlam: Float
    ) {
        drawRadialGlow(
            canvas,
            blueRuneGlowPaint,
            0f,
            -2f * s + torsoBobY,
            38f * s * runePulse,
            38f * s * runePulse,
            205
        )

        val shoulderY = -8f * s + torsoBobY
        val rightSlamY = fistSlam * 8f * s
        runeMainStrokePaint.strokeWidth = 5.4f * s
        canvas.drawLine(-34f * s, shoulderY, 34f * s, shoulderY + rightSlamY * 0.4f, runeMainStrokePaint)
        canvas.drawLine(0f, -34f * s + headBobY, 0f, 24f * s + torsoBobY * 0.5f, runeMainStrokePaint)
        canvas.drawLine(-16f * s, 14f * s + torsoBobY, -18f * s, 30f * s + stride * 2.5f * s, runeMainStrokePaint)
        canvas.drawLine(16f * s, 14f * s + torsoBobY, 18f * s, 30f * s - stride * 2.5f * s, runeMainStrokePaint)

        runeBrightStrokePaint.strokeWidth = 2.2f * s
        canvas.drawLine(-34f * s, shoulderY, 34f * s, shoulderY + rightSlamY * 0.4f, runeBrightStrokePaint)
        canvas.drawLine(0f, -34f * s + headBobY, 0f, 24f * s + torsoBobY * 0.5f, runeBrightStrokePaint)
    }

    private fun drawTorsoAndCore(canvas: Canvas, s: Float, outlineW: Float, runePulse: Float) {
        // Hlavný tvar žulového trupu
        path.reset()
        path.moveTo(-26f * s, -22f * s)
        path.lineTo(26f * s, -22f * s)
        path.lineTo(31f * s, -4f * s)
        path.lineTo(20f * s, 18f * s)
        path.lineTo(-20f * s, 18f * s)
        path.lineTo(-31f * s, -4f * s)
        path.close()
        canvas.drawPath(path, stoneMidPaint)

        // Horná svetlá fazeta
        path.reset()
        path.moveTo(-26f * s, -22f * s)
        path.lineTo(26f * s, -22f * s)
        path.lineTo(18f * s, -12f * s)
        path.lineTo(-18f * s, -12f * s)
        path.close()
        canvas.drawPath(path, stoneLightPaint)

        // Spodná tmavá fazeta
        path.reset()
        path.moveTo(-20f * s, 18f * s)
        path.lineTo(20f * s, 18f * s)
        path.lineTo(28f * s, 1f * s)
        path.lineTo(14f * s, 9f * s)
        path.lineTo(-14f * s, 9f * s)
        path.lineTo(-28f * s, 1f * s)
        path.close()
        canvas.drawPath(path, stoneDarkPaint)

        // Praskliny plné svietiacej modrej energie vystupujúce z jadra
        runeMainStrokePaint.strokeWidth = 2.2f * s
        canvas.drawLine(-25f * s, -14f * s, -11f * s, -6f * s, runeMainStrokePaint)
        canvas.drawLine(25f * s, -11f * s, 11f * s, -3f * s, runeMainStrokePaint)
        canvas.drawLine(-16f * s, 13f * s, -6f * s, 5f * s, runeMainStrokePaint)
        canvas.drawLine(15f * s, 14f * s, 6f * s, 5f * s, runeMainStrokePaint)

        // Machové plochy na hornej časti žulového trupu (Classic Runestone Construct)
        drawMossPatch(canvas, -19f * s, -21f * s, 11f * s, 5.5f * s, outlineW * 0.55f)
        drawMossPatch(canvas, 17f * s, -19f * s, 9.5f * s, 5f * s, outlineW * 0.55f)

        // Kontúra trupu
        path.reset()
        path.moveTo(-26f * s, -22f * s)
        path.lineTo(26f * s, -22f * s)
        path.lineTo(31f * s, -4f * s)
        path.lineTo(20f * s, 18f * s)
        path.lineTo(-20f * s, 18f * s)
        path.lineTo(-31f * s, -4f * s)
        path.close()
        inkStrokePaint.strokeWidth = outlineW
        canvas.drawPath(path, inkStrokePaint)

        // Žiariace centrálne runové jadro
        drawRadialGlow(
            canvas,
            blueRuneGlowPaint,
            0f,
            -2f * s,
            18f * s * runePulse,
            18f * s * runePulse,
            240
        )
        path.reset()
        path.moveTo(0f, -13f * s)
        path.lineTo(9f * s, -2f * s)
        path.lineTo(0f, 10f * s)
        path.lineTo(-9f * s, -2f * s)
        path.close()
        canvas.drawPath(path, runeMainFillPaint)
        inkStrokePaint.strokeWidth = outlineW * 0.7f
        canvas.drawPath(path, inkStrokePaint)

        path.reset()
        path.moveTo(0f, -8.5f * s)
        path.lineTo(5f * s, -2f * s)
        path.lineTo(0f, 5.5f * s)
        path.lineTo(-5f * s, -2f * s)
        path.close()
        canvas.drawPath(path, runeWhiteFillPaint)

        // Vyryté staroseverské runy po oboch stranách jadra (Algiz + Ansuz)
        runeBrightStrokePaint.strokeWidth = 2.0f * s
        canvas.drawLine(-19f * s, -9f * s, -19f * s, 6f * s, runeBrightStrokePaint)
        canvas.drawLine(-19f * s, -3f * s, -24f * s, -9f * s, runeBrightStrokePaint)
        canvas.drawLine(-19f * s, -3f * s, -14f * s, -9f * s, runeBrightStrokePaint)

        canvas.drawLine(18f * s, -9f * s, 18f * s, 6f * s, runeBrightStrokePaint)
        canvas.drawLine(18f * s, -9f * s, 24f * s, -5f * s, runeBrightStrokePaint)
        canvas.drawLine(18f * s, -2f * s, 24f * s, 2f * s, runeBrightStrokePaint)
    }

    private fun drawFloatingHead(
        canvas: Canvas,
        s: Float,
        headBobY: Float,
        outlineW: Float,
        runePulse: Float
    ) {
        val headCy = -35f * s + headBobY
        drawStoneSlab(canvas, 0f, headCy, 24f * s, 18f * s, 0f, outlineW)
        drawMossPatch(canvas, -6f * s, headCy - 9f * s, 8f * s, 4f * s, outlineW * 0.5f)

        // Očný priezor so žiarou a dvoma jadrami očí
        val eyeY = headCy + 1f * s
        drawRadialGlow(
            canvas,
            visorGlowPaint,
            0f,
            eyeY,
            13f * s * runePulse,
            13f * s * runePulse,
            230
        )
        runeBrightStrokePaint.strokeWidth = 3.2f * s
        canvas.drawLine(-7f * s, eyeY, 7f * s, eyeY, runeBrightStrokePaint)
        canvas.drawCircle(-4f * s, eyeY, 1.8f * s, runeWhiteFillPaint)
        canvas.drawCircle(4f * s, eyeY, 1.8f * s, runeWhiteFillPaint)
    }

    private fun drawArmsAndFists(
        canvas: Canvas,
        s: Float,
        t: Float,
        torsoBobY: Float,
        stride: Float,
        fistSlam: Float,
        outlineW: Float,
        runePulse: Float
    ) {
        val leftHover = sin(t * 1.3f + 0.9f) * 2.0f * s
        val rightHover = sin(t * 1.3f - 0.9f) * 2.0f * s

        // Vznášajúce sa kamenné ramená
        val leftShoulderY = -15f * s + torsoBobY * 0.7f + leftHover
        val rightShoulderY = -15f * s + torsoBobY * 0.7f + rightHover - abs(fistSlam) * 2.5f * s
        drawStoneSlab(canvas, -42f * s, leftShoulderY, 18f * s, 18f * s, -16f - stride * 4f, outlineW)
        drawStoneSlab(canvas, 42f * s, rightShoulderY, 18f * s, 18f * s, 16f + stride * 4f - fistSlam * 14f, outlineW)
        drawMossPatch(canvas, -44f * s, leftShoulderY - 8f * s, 7.5f * s, 4f * s, outlineW * 0.5f)

        // Ťažké levitujúce kamenné päste (predná päsť vykonáva ťažký úder pri kontakte)
        val leftFistX = -47f * s - stride * 2.4f * s
        val leftFistY = 10f * s + leftHover * 1.25f + stride * 3.0f * s
        val rightFistX = 47f * s + stride * 2.4f * s + fistSlam * 10f * s
        val rightFistY = 10f * s + rightHover * 1.25f - stride * 3.0f * s + fistSlam * 11f * s
        val rightFistRot = -8f - fistSlam * 22f

        drawStoneSlab(canvas, leftFistX, leftFistY, 21f * s, 24f * s, 8f + stride * 4f, outlineW)
        drawStoneSlab(canvas, rightFistX, rightFistY, 21f * s, 24f * s, rightFistRot, outlineW)

        // Vyryté zvislé modré runové čiary na oboch pästiach
        runeBrightStrokePaint.strokeWidth = 2.0f * s
        canvas.drawLine(leftFistX, leftFistY - 7f * s, leftFistX, leftFistY + 7f * s, runeBrightStrokePaint)
        canvas.drawLine(rightFistX, rightFistY - 7f * s, rightFistX, rightFistY + 7f * s, runeBrightStrokePaint)

        // Krátky modrý runový záblesk pri údere kamennou päsťou
        if (fistSlam > 0.35f) {
            val alpha = ((fistSlam - 0.35f) / 0.65f * 210f * runePulse).toInt().coerceIn(0, 220)
            slamWavePaint.alpha = alpha
            slamWavePaint.strokeWidth = 3.0f * s
            rect.set(
                rightFistX - 18f * s,
                rightFistY - 6f * s,
                rightFistX + 22f * s,
                rightFistY + 24f * s
            )
            canvas.drawArc(rect, -35f, 130f, false, slamWavePaint)
        }
    }

    private fun drawOrbitingShards(canvas: Canvas, s: Float, t: Float, outlineW: Float) {
        val drift1X = cos(t * 0.9f) * 2.5f * s
        val drift1Y = sin(t * 1.25f) * 3.0f * s
        val drift2X = cos(t * 0.85f + 2.1f) * 2.4f * s
        val drift2Y = sin(t * 1.2f + 2.1f) * 2.8f * s
        val drift3X = cos(t * 0.8f + 4.2f) * 2.8f * s
        val drift3Y = sin(t * 1.15f + 4.2f) * 2.6f * s

        drawStoneSlab(canvas, -28f * s + drift1X, -40f * s + drift1Y, 8f * s, 7f * s, -28f + sin(t) * 10f, outlineW * 0.7f)
        drawStoneSlab(canvas, 30f * s + drift2X, -38f * s + drift2Y, 7.5f * s, 6.5f * s, 32f + cos(t) * 10f, outlineW * 0.7f)
        drawStoneSlab(canvas, 34f * s + drift3X, 32f * s + drift3Y, 7f * s, 6f * s, -20f + sin(t * 1.1f) * 12f, outlineW * 0.7f)
    }

    private fun drawStoneSlab(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
        rotDeg: Float,
        outlineW: Float
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(rotDeg)
        val hw = w * 0.5f
        val hh = h * 0.5f

        path.reset()
        path.moveTo(-hw * 0.78f, -hh)
        path.lineTo(hw * 0.85f, -hh * 0.92f)
        path.lineTo(hw, hh * 0.25f)
        path.lineTo(hw * 0.72f, hh)
        path.lineTo(-hw * 0.82f, hh * 0.90f)
        path.lineTo(-hw, -hh * 0.15f)
        path.close()
        canvas.drawPath(path, stoneMidPaint)

        path.reset()
        path.moveTo(-hw * 0.78f, -hh)
        path.lineTo(hw * 0.85f, -hh * 0.92f)
        path.lineTo(hw * 0.55f, -hh * 0.42f)
        path.lineTo(-hw * 0.65f, -hh * 0.48f)
        path.close()
        canvas.drawPath(path, stoneLightPaint)

        path.reset()
        path.moveTo(-hw * 0.82f, hh * 0.90f)
        path.lineTo(hw * 0.72f, hh)
        path.lineTo(hw, hh * 0.25f)
        path.lineTo(hw * 0.45f, hh * 0.50f)
        path.lineTo(-hw * 0.55f, hh * 0.42f)
        path.close()
        canvas.drawPath(path, stoneDarkPaint)

        path.reset()
        path.moveTo(-hw * 0.78f, -hh)
        path.lineTo(hw * 0.85f, -hh * 0.92f)
        path.lineTo(hw, hh * 0.25f)
        path.lineTo(hw * 0.72f, hh)
        path.lineTo(-hw * 0.82f, hh * 0.90f)
        path.lineTo(-hw, -hh * 0.15f)
        path.close()
        inkStrokePaint.strokeWidth = outlineW
        canvas.drawPath(path, inkStrokePaint)
        canvas.restore()
    }

    private fun drawMossPatch(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        outlineW: Float
    ) {
        rect.set(cx - rx, cy - ry, cx + rx, cy + ry)
        canvas.drawOval(rect, mossDarkPaint)
        rect.set(cx - rx * 0.75f, cy - ry * 0.85f, cx + rx * 0.55f, cy + ry * 0.35f)
        canvas.drawOval(rect, mossLightPaint)
        rect.set(cx - rx, cy - ry, cx + rx, cy + ry)
        inkStrokePaint.strokeWidth = outlineW
        canvas.drawOval(rect, inkStrokePaint)
    }

    private fun drawRadialGlow(
        canvas: Canvas,
        paint: Paint,
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        alpha: Int
    ) {
        if (rx <= 0.5f || ry <= 0.5f) return
        paint.alpha = alpha.coerceIn(0, 255)
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(rx / GLOW_SHADER_RADIUS, ry / GLOW_SHADER_RADIUS)
        canvas.drawCircle(0f, 0f, GLOW_SHADER_RADIUS, paint)
        canvas.restore()
    }

    companion object {
        private const val GLOW_SHADER_RADIUS = 100f
    }
}
