package com.example.tosurvivevalhalla.nonplayercharacters.enemies.jotunnaurochsboss

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dedikovaný 2D cel-shaded vektorový renderer pre bossa **Jotunn Aurochs** ([JotunnAurochsBoss]).
 * Vychádza z boss vizuálneho návrhu č. 1 (*Kráľ Tundry / Jötunn Aurochs King*):
 * - 2× veľkosť oproti bežnému zubru, dvojhrbá kráľovská hriva, zlatá reťaz cez plece,
 *   zlaté kmeňové pruhy na boku, zlatý krúžok v nose, vojnová runa na čele a mohutné
 *   korunné rohy so zlatými obrúčkami.
 * - Vykresľuje všetky 3 špeciálne útoky:
 *   1. **Aurochs Charge:** výstražná šípka trasy, znížený baranidlový postoj, prachová stopa a liečivý záblesk pri zásahu.
 *   2. **Drtivý dupot:** varovné kruhy (130 px, 200 px) a dve po sebe idúce rozširujúce sa rázové vlny.
 *   3. **Zemný otras prednými nohami:** vzopnutie na zadné nohy, 500 px varovný kruh a masívna seizmická rázová vlna s trhlinami.
 * - Nulová alokácia v render slučke (všetky `Paint`, `Path`, `RectF` a `RadialGradient` sú predalokované).
 */
class JotunnAurochsBossRenderer {

    companion object {
        private const val AURA_GRADIENT_RADIUS = 100f
    }

    // --- Paleta Kráľ Tundry (TUNDRA_KING) ---
    private val bodyRearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6A4730")
        style = Paint.Style.FILL
    }
    private val bodyShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3D2618")
        style = Paint.Style.FILL
    }
    private val maneBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2B1B12")
        style = Paint.Style.FILL
    }
    private val maneDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#140D09")
        style = Paint.Style.FILL
    }
    private val maneLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#593924")
        style = Paint.Style.FILL
    }
    private val hoofPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#14100D")
        style = Paint.Style.FILL
    }
    private val muzzlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#221712")
        style = Paint.Style.FILL
    }
    private val hornBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B4843E")
        style = Paint.Style.FILL
    }
    private val hornMidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F2E5C9")
        style = Paint.Style.FILL
    }
    private val hornTipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3B2816")
        style = Paint.Style.FILL
    }
    private val goldAccentStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F59E0B")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val goldChainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D4A243")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val goldTribalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D9A441")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val eyeSocketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0D0D10")
        style = Paint.Style.FILL
    }
    private val eyeGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F59E0B")
        style = Paint.Style.FILL
    }
    private val enragedEyeGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF4D1A")
        style = Paint.Style.FILL
    }
    private val eyeCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFF7CC")
        style = Paint.Style.FILL
    }
    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0B0B0D")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val tailStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#140D09")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val rimLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E3B866")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7308100C")
        style = Paint.Style.FILL
    }
    private val steamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CCF5E8CE")
        style = Paint.Style.FILL
    }
    private val dustPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#999E835C")
        style = Paint.Style.FILL
    }
    private val bossGroundAuraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            AURA_GRADIENT_RADIUS,
            intArrayOf(
                Color.parseColor("#70EAB308"),
                Color.parseColor("#33D97706"),
                Color.parseColor("#00EAB308")
            ),
            floatArrayOf(0f, 0.55f, 1.0f),
            Shader.TileMode.CLAMP
        )
    }

    // --- Efekty rozbehu Aurochs Charge ---
    private val chargeFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#44F59E0B")
        style = Paint.Style.FILL
    }
    private val chargeSweepPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#77EA580C")
        style = Paint.Style.FILL
    }
    private val chargeHeadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CCF59E0B")
        style = Paint.Style.FILL
    }
    private val chargeBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EEFDE047")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val chargeChevronPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EEFEF3C7")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    // --- Efekty Drtivého dupotu (130 px, 200 px) a Zemného otrasu prednými nohami (500 px) ---
    private val stompTelegraphFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2EEAB308")
        style = Paint.Style.FILL
    }
    private val stompTelegraphBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CCF59E0B")
        style = Paint.Style.STROKE
    }
    private val stompWaveOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EEF59E0B")
        style = Paint.Style.STROKE
    }
    private val stompWaveInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DDFFF7CC")
        style = Paint.Style.STROKE
    }
    private val slamTelegraphFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#28DC2626")
        style = Paint.Style.FILL
    }
    private val slamTelegraphSweepPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#44EA580C")
        style = Paint.Style.FILL
    }
    private val slamTelegraphBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EEFF5A1F")
        style = Paint.Style.STROKE
    }
    private val slamWaveOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EEFF6B1A")
        style = Paint.Style.STROKE
    }
    private val slamWaveCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EEFEF08A")
        style = Paint.Style.STROKE
    }
    private val slamCrackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CCF59E0B")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    // --- Efekty regenerácie (0.5 HP/s) a 5 % liečenia z Aurochs Charge ---
    private val regenCrossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DD86EFAC")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val regenSparkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CC5CE67A")
        style = Paint.Style.FILL
    }
    private val chargeHealRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DD4ADE80")
        style = Paint.Style.STROKE
    }

    private val bodyPath = Path()
    private val accentPath = Path()
    private val legPath = Path()
    private val telegraphPath = Path()
    private val shadowRect = RectF()

    /**
     * Vykreslí zemné telegrafy a rázové vlny všetkých 3 špeciálnych útokov pod bossom.
     */
    fun drawGroundEffects(
        canvas: Canvas,
        boss: JotunnAurochsBoss,
        timeSeconds: Float,
        baseSpriteSize: Float = 110f
    ) {
        val pulse = 0.72f + 0.28f * sin((timeSeconds * 14f).toDouble()).toFloat()

        // 1. Zemná výstraha a stopa pre Útok 1: Aurochs Charge
        if (boss.isTelegraphingCharge || boss.isCharging) {
            drawChargeGroundTelegraph(canvas, boss, timeSeconds, pulse)
        }

        // 2. Zemná výstraha pre Útok 2: Drtivý dupot (130 px a 200 px)
        if (boss.isCrushingStomping) {
            val sp = boss.stompProgress
            val wave1Active = !boss.stompWave1Fired
            val wave2Active = !boss.stompWave2Fired

            if (wave2Active) {
                stompTelegraphFillPaint.alpha = (28 + 22 * sp).toInt().coerceIn(0, 80)
                canvas.drawCircle(boss.stompOriginX, boss.stompOriginY, boss.stompWave2Radius, stompTelegraphFillPaint)
                stompTelegraphBorderPaint.strokeWidth = 3.2f
                stompTelegraphBorderPaint.alpha = (115 + 75 * pulse).toInt().coerceIn(0, 220)
                canvas.drawCircle(boss.stompOriginX, boss.stompOriginY, boss.stompWave2Radius, stompTelegraphBorderPaint)
            }
            if (wave1Active) {
                stompTelegraphFillPaint.alpha = (46 + 38 * sp).toInt().coerceIn(0, 110)
                canvas.drawCircle(boss.stompOriginX, boss.stompOriginY, boss.stompWave1Radius, stompTelegraphFillPaint)
                stompTelegraphBorderPaint.strokeWidth = 4.2f
                stompTelegraphBorderPaint.alpha = (165 + 80 * pulse).toInt().coerceIn(0, 255)
                canvas.drawCircle(boss.stompOriginX, boss.stompOriginY, boss.stompWave1Radius, stompTelegraphBorderPaint)
            }
        }

        // Doznievajúce rozširujúce sa kruhové vlny Drtivého dupotu
        if (boss.stompWave1VisualTimer > 0f) {
            val t = (1f - boss.stompWave1VisualTimer / JotunnAurochsBoss.STOMP_WAVE_VISUAL_DURATION_SECONDS).coerceIn(0f, 1f)
            drawShockwaveRing(canvas, boss.stompOriginX, boss.stompOriginY, boss.stompWave1Radius, t, isLargeSlam = false)
        }
        if (boss.stompWave2VisualTimer > 0f) {
            val t = (1f - boss.stompWave2VisualTimer / JotunnAurochsBoss.STOMP_WAVE_VISUAL_DURATION_SECONDS).coerceIn(0f, 1f)
            drawShockwaveRing(canvas, boss.stompOriginX, boss.stompOriginY, boss.stompWave2Radius, t, isLargeSlam = false)
        }

        // 3. Zemná výstraha pre Útok 3: Zemný otras prednými nohami (500 px)
        if (boss.isFrontHoofSlamming && !boss.frontSlamImpactFired) {
            val wp = boss.frontSlamWindupProgress
            val slamRadius = boss.frontSlamRadius
            slamTelegraphFillPaint.alpha = (28 + 30 * wp).toInt().coerceIn(0, 90)
            canvas.drawCircle(boss.frontSlamOriginX, boss.frontSlamOriginY, slamRadius, slamTelegraphFillPaint)

            // Rozširujúca sa vnútorná vlna ukazujúca presný moment dopadu predných nôh
            val fillRadius = slamRadius * wp
            if (fillRadius > 8f) {
                slamTelegraphSweepPaint.alpha = (45 + 55 * wp).toInt().coerceIn(0, 125)
                canvas.drawCircle(boss.frontSlamOriginX, boss.frontSlamOriginY, fillRadius, slamTelegraphSweepPaint)
            }

            slamTelegraphBorderPaint.strokeWidth = 4.6f
            slamTelegraphBorderPaint.alpha = (155 + 95 * pulse).toInt().coerceIn(0, 255)
            canvas.drawCircle(boss.frontSlamOriginX, boss.frontSlamOriginY, slamRadius, slamTelegraphBorderPaint)
        }

        // Doznievajúca 500 px rázová vlna s radiálnymi trhlinami po údere prednými nohami
        if (boss.frontSlamWaveVisualTimer > 0f) {
            val t = (1f - boss.frontSlamWaveVisualTimer / JotunnAurochsBoss.FRONT_SLAM_WAVE_VISUAL_DURATION_SECONDS).coerceIn(0f, 1f)
            drawShockwaveRing(canvas, boss.frontSlamOriginX, boss.frontSlamOriginY, boss.frontSlamRadius, t, isLargeSlam = true)
        }

        // 4. Liečivý záblesk pri 5 % obnove HP z Aurochs Charge
        if (boss.chargeHealPulseTimer > 0f) {
            val t = (1f - boss.chargeHealPulseTimer / JotunnAurochsBoss.CHARGE_HEAL_PULSE_DURATION_SECONDS).coerceIn(0f, 1f)
            val fade = 1f - t
            val u = (baseSpriteSize * JotunnAurochsBoss.SIZE_MULTIPLIER * 1.24f) / 100f
            chargeHealRingPaint.strokeWidth = (4.5f * fade + 1.5f) * (u / 2.2f).coerceAtLeast(0.8f)
            chargeHealRingPaint.alpha = (210f * fade).toInt().coerceIn(0, 220)
            canvas.drawCircle(boss.x, boss.y, boss.radius * (0.85f + t * 0.95f), chargeHealRingPaint)
        }
    }

    private fun drawChargeGroundTelegraph(
        canvas: Canvas,
        boss: JotunnAurochsBoss,
        timeSeconds: Float,
        pulse: Float
    ) {
        val length = boss.chargeTargetDistance
        if (length <= 1f) return

        val angleDeg = (atan2(boss.chargeDirY.toDouble(), boss.chargeDirX.toDouble()) * (180.0 / PI)).toFloat()
        val halfWidth = (boss.radius * 0.62f).coerceAtLeast(36f)
        val headLength = minOf(78f, length * 0.28f)
        val shaftEnd = (length - headLength).coerceAtLeast(0f)
        val headHalfWidth = halfWidth * 1.48f

        val originX = if (boss.isCharging) boss.chargeStartX else boss.x
        val originY = if (boss.isCharging) boss.chargeStartY else boss.y

        canvas.save()
        canvas.translate(originX, originY)
        canvas.rotate(angleDeg)

        if (boss.isTelegraphingCharge) {
            val progress = boss.chargeTelegraphProgress

            // Silueta výstražnej šípky
            telegraphPath.reset()
            telegraphPath.moveTo(0f, -halfWidth)
            telegraphPath.lineTo(shaftEnd, -halfWidth)
            telegraphPath.lineTo(shaftEnd, -headHalfWidth)
            telegraphPath.lineTo(length, 0f)
            telegraphPath.lineTo(shaftEnd, headHalfWidth)
            telegraphPath.lineTo(shaftEnd, halfWidth)
            telegraphPath.lineTo(0f, halfWidth)
            telegraphPath.close()

            chargeFillPaint.alpha = (55 + 40 * pulse).toInt().coerceIn(0, 120)
            canvas.drawPath(telegraphPath, chargeFillPaint)

            // Postupne sa plniaca vnútorná vlna podľa priebehu zamierenia
            val sweepLen = length * progress
            if (sweepLen > 4f) {
                val sweepShaftEnd = minOf(sweepLen, shaftEnd)
                telegraphPath.reset()
                telegraphPath.moveTo(0f, -halfWidth * 0.85f)
                telegraphPath.lineTo(sweepShaftEnd, -halfWidth * 0.85f)
                if (sweepLen > shaftEnd) {
                    val headRatio = ((sweepLen - shaftEnd) / headLength).coerceIn(0f, 1f)
                    val tipW = headHalfWidth * (1f - headRatio)
                    telegraphPath.lineTo(shaftEnd, -headHalfWidth * 0.92f)
                    telegraphPath.lineTo(sweepLen, -tipW * 0.92f)
                    telegraphPath.lineTo(sweepLen, tipW * 0.92f)
                    telegraphPath.lineTo(shaftEnd, headHalfWidth * 0.92f)
                }
                telegraphPath.lineTo(sweepShaftEnd, halfWidth * 0.85f)
                telegraphPath.lineTo(0f, halfWidth * 0.85f)
                telegraphPath.close()
                chargeSweepPaint.alpha = (85 + 80 * progress).toInt().coerceIn(0, 190)
                canvas.drawPath(telegraphPath, chargeSweepPaint)
            }

            // Špicatá zlatá hlava šípky
            telegraphPath.reset()
            telegraphPath.moveTo(shaftEnd, -headHalfWidth)
            telegraphPath.lineTo(length, 0f)
            telegraphPath.lineTo(shaftEnd, headHalfWidth)
            telegraphPath.lineTo(shaftEnd + headLength * 0.24f, 0f)
            telegraphPath.close()
            chargeHeadPaint.alpha = (150 + 90 * pulse).toInt().coerceIn(0, 255)
            canvas.drawPath(telegraphPath, chargeHeadPaint)

            // Bežiace šípky (>>>) pozdĺž koridoru
            chargeChevronPaint.strokeWidth = 5.4f
            val chevronSpacing = 96f
            val scrollOffset = (timeSeconds * 280f) % chevronSpacing
            val chevronHalfH = halfWidth * 0.60f
            val chevronDepth = 26f
            var cx = 42f + scrollOffset
            while (cx < shaftEnd - 12f) {
                val distRatio = (cx / length).coerceIn(0f, 1f)
                chargeChevronPaint.alpha = (130 + 115 * distRatio).toInt().coerceIn(0, 255)
                telegraphPath.reset()
                telegraphPath.moveTo(cx - chevronDepth, -chevronHalfH)
                telegraphPath.lineTo(cx, 0f)
                telegraphPath.lineTo(cx - chevronDepth, chevronHalfH)
                canvas.drawPath(telegraphPath, chargeChevronPaint)
                cx += chevronSpacing
            }

            // Obrys šípky
            telegraphPath.reset()
            telegraphPath.moveTo(0f, -halfWidth)
            telegraphPath.lineTo(shaftEnd, -halfWidth)
            telegraphPath.lineTo(shaftEnd, -headHalfWidth)
            telegraphPath.lineTo(length, 0f)
            telegraphPath.lineTo(shaftEnd, headHalfWidth)
            telegraphPath.lineTo(shaftEnd, halfWidth)
            telegraphPath.lineTo(0f, halfWidth)
            telegraphPath.close()
            chargeBorderPaint.strokeWidth = 4.0f
            chargeBorderPaint.alpha = (180 + 75 * pulse).toInt().coerceIn(0, 255)
            canvas.drawPath(telegraphPath, chargeBorderPaint)
        } else {
            // Prachovo-zlatá stopa za rozbehnutým bossom
            val traveled = boss.chargeTraveledDistance.coerceIn(0f, length)
            if (traveled > 12f) {
                telegraphPath.reset()
                telegraphPath.moveTo(0f, -halfWidth * 0.55f)
                telegraphPath.lineTo(traveled, -halfWidth * 0.78f)
                telegraphPath.lineTo(traveled, halfWidth * 0.78f)
                telegraphPath.lineTo(0f, halfWidth * 0.55f)
                telegraphPath.close()
                chargeFillPaint.alpha = 65
                canvas.drawPath(telegraphPath, chargeFillPaint)
            }
        }

        canvas.restore()
    }

    private fun drawShockwaveRing(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        maxRadius: Float,
        progress: Float,
        isLargeSlam: Boolean
    ) {
        val eased = 1f - (1f - progress) * (1f - progress)
        val fade = (1f - progress).coerceIn(0f, 1f)
        val currentRadius = maxRadius * (0.28f + 0.72f * eased)

        if (isLargeSlam) {
            slamWaveOuterPaint.strokeWidth = 14f * fade + 3f
            slamWaveOuterPaint.alpha = (230 * fade).toInt().coerceIn(0, 255)
            canvas.drawCircle(cx, cy, currentRadius, slamWaveOuterPaint)

            slamWaveCorePaint.strokeWidth = 6f * fade + 1.5f
            slamWaveCorePaint.alpha = (210 * fade).toInt().coerceIn(0, 255)
            canvas.drawCircle(cx, cy, currentRadius * 0.94f, slamWaveCorePaint)

            // Radiálne trhliny zeme pri 500 px otrase
            slamCrackPaint.strokeWidth = 4.5f * fade + 1.2f
            slamCrackPaint.alpha = (190 * fade).toInt().coerceIn(0, 220)
            val crackCount = 10
            val innerR = 45f
            val outerR = currentRadius * 0.92f
            if (outerR > innerR + 10f) {
                for (i in 0 until crackCount) {
                    val angle = (i * (2.0 * PI / crackCount)) + 0.18
                    val midAngle = angle + if (i % 2 == 0) 0.08 else -0.08
                    val cosA = cos(angle).toFloat()
                    val sinA = sin(angle).toFloat()
                    val midR = (innerR + outerR) * 0.52f
                    val cosM = cos(midAngle).toFloat()
                    val sinM = sin(midAngle).toFloat()

                    telegraphPath.reset()
                    telegraphPath.moveTo(cx + cosA * innerR, cy + sinA * innerR)
                    telegraphPath.lineTo(cx + cosM * midR, cy + sinM * midR)
                    telegraphPath.lineTo(cx + cosA * outerR, cy + sinA * outerR)
                    canvas.drawPath(telegraphPath, slamCrackPaint)
                }
            }
        } else {
            stompWaveOuterPaint.strokeWidth = 10f * fade + 2.5f
            stompWaveOuterPaint.alpha = (230 * fade).toInt().coerceIn(0, 255)
            canvas.drawCircle(cx, cy, currentRadius, stompWaveOuterPaint)

            stompWaveInnerPaint.strokeWidth = 4f * fade + 1f
            stompWaveInnerPaint.alpha = (190 * fade).toInt().coerceIn(0, 255)
            canvas.drawCircle(cx, cy, currentRadius * 0.91f, stompWaveInnerPaint)
        }
    }

    /**
     * Vykreslí bossa Jotunn Aurochs (Kráľ Tundry) v 2× veľkosti s animáciami útokov a regenerácie.
     */
    fun drawJotunnAurochsBoss(
        canvas: Canvas,
        enemy: Enemy,
        baseSpriteSize: Float,
        timeSeconds: Float
    ) {
        val boss = enemy as? JotunnAurochsBoss
        val isCharging = boss?.isCharging == true
        val isTelegraphing = boss?.isTelegraphingCharge == true
        val isStomping = boss?.isCrushingStomping == true
        val isFrontSlamming = boss?.isFrontHoofSlamming == true
        val isEnraged = isCharging || isTelegraphing || isFrontSlamming

        val regenPulse = if (boss != null && boss.regenPulseTimer > 0f) {
            (boss.regenPulseTimer / JotunnAurochsBoss.REGEN_PULSE_DURATION_SECONDS).coerceIn(0f, 1f)
        } else {
            0f
        }

        // 2× väčší sprite než bežný Tundrový zubor (zodpovedá polomeru 88 px)
        val u = (baseSpriteSize * JotunnAurochsBoss.SIZE_MULTIPLIER * 1.24f) / 100f
        val humpExtra = 6.5f
        val p = enemy.animTime
        val moving = enemy.isMoving
        val strideSin = sin(p.toDouble()).toFloat()
        val strideCos = cos(p.toDouble()).toFloat()

        // Výpočet pózy podľa aktuálneho špeciálneho útoku
        var bodyBobY = if (moving) -abs(strideSin) * (if (isCharging) 3.8f else 2.2f) * u else strideSin * 1.0f * u
        var bodyPitchDeg = when {
            isCharging -> 5.8f + strideCos * 3.5f
            isTelegraphing -> 6.5f
            moving -> 1.4f + strideCos * 2.4f
            else -> 0.8f
        }
        var headDropY = when {
            isCharging -> 6.5f
            isTelegraphing -> 5.2f
            else -> 0f
        }
        var frontHoofLift = 0f

        if (boss != null && isStomping) {
            val sp = boss.stompProgress
            // Dvojité rázne podupnutie všetkými nohami (v 0.45 s a 0.80 s)
            val bounce = sin(sp * 2.0 * PI).toFloat()
            bodyBobY = -abs(bounce) * 5.2f * u
            bodyPitchDeg = bounce * 3.5f
            headDropY = 3.0f
        } else if (boss != null && isFrontSlamming) {
            if (!boss.frontSlamImpactFired) {
                // Vzopnutie na zadné nohy a zdvihnutie predných kopýt vysoko nad zem
                val wp = boss.frontSlamWindupProgress
                val ease = sin(wp * PI * 0.5).toFloat()
                bodyPitchDeg = -22f * ease
                bodyBobY = -8.5f * ease * u
                headDropY = -5.5f * ease
                frontHoofLift = 12f * ease
            } else {
                // Tvrdý dopad prednými nohami na zem
                val postT = ((boss.frontSlamElapsedSeconds - boss.frontSlamWindupSeconds) /
                    (boss.frontSlamTotalDurationSeconds - boss.frontSlamWindupSeconds).coerceAtLeast(0.05f)).coerceIn(0f, 1f)
                val slamSnap = 1f - postT
                bodyPitchDeg = 10f * slamSnap
                bodyBobY = 3.8f * slamSnap * u
                headDropY = 6.0f * slamSnap
            }
        }

        val tailSway = sin((p - 1.0f).toDouble()).toFloat() * (if (moving) 4.2f else 2.0f) * u

        outlinePaint.strokeWidth = 1.75f * u
        tailStrokePaint.strokeWidth = 2.7f * u
        rimLightPaint.strokeWidth = 1.65f * u
        goldChainPaint.strokeWidth = 2.2f * u
        goldTribalPaint.strokeWidth = 1.9f * u

        canvas.save()
        canvas.translate(enemy.x, enemy.y)
        if (!enemy.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        // 0a. Kráľovská zlatá zemná aura bossa (mäkký radiálny gradient)
        val auraPulse = 0.92f + 0.08f * sin((timeSeconds * 3.2f).toDouble()).toFloat()
        canvas.save()
        canvas.translate(0f, 26f * u)
        canvas.scale((64f * u * auraPulse) / AURA_GRADIENT_RADIUS, (24f * u * auraPulse) / AURA_GRADIENT_RADIUS)
        canvas.drawCircle(0f, 0f, AURA_GRADIENT_RADIUS, bossGroundAuraPaint)
        canvas.restore()

        // 0b. Tieň na zemi
        val shadowScale = if (moving) 1f + 0.08f * abs(strideSin) else 1f
        shadowRect.set(-46f * u * shadowScale, 23f * u, 46f * u * shadowScale, 33.5f * u)
        canvas.drawOval(shadowRect, shadowPaint)

        // 0c. Prach od kopýt pri behu / rozbehu
        if (moving || isTelegraphing) {
            val dustPhase = ((p / 3.1415927f) % 1f + 1f) % 1f
            val dustScale = if (isCharging) 1.75f else 1.25f
            dustPaint.alpha = ((1f - dustPhase) * (if (isCharging) 185f else 125f)).toInt().coerceIn(0, 200)
            canvas.drawCircle((-40f - dustPhase * 20f) * u, (25f - dustPhase * 5f) * u, (4.2f + dustPhase * 3.2f) * u * dustScale, dustPaint)
            canvas.drawCircle((-26f - dustPhase * 16f) * u, (27f - dustPhase * 4f) * u, (3.0f + dustPhase * 2.5f) * u * dustScale, dustPaint)
        }

        // --- TELO A POHYBLIVÉ ČASTI ---
        canvas.save()
        canvas.translate(0f, bodyBobY)
        canvas.rotate(bodyPitchDeg)

        // 1. Vzdialenejšie končatiny
        drawAurochsLeg(
            canvas, u,
            topX = -25f * u, topY = 5f * u,
            phase = p + 0.55f,
            moving = moving,
            idleOffset = -0.35f,
            upperPaint = bodyShadowPaint,
            lowerPaint = maneDarkPaint,
            isFront = false,
            isCharging = isCharging,
            extraLift = 0f
        )
        drawAurochsLeg(
            canvas, u,
            topX = 16f * u, topY = 4f * u,
            phase = p + 3.1415927f + 0.50f,
            moving = moving,
            idleOffset = 0.40f,
            upperPaint = maneDarkPaint,
            lowerPaint = maneDarkPaint,
            isFront = true,
            isCharging = isCharging,
            extraLift = frontHoofLift
        )

        // 2. Bičovitý chvost so strapcom
        bodyPath.reset()
        bodyPath.moveTo(-36f * u, -4f * u)
        bodyPath.quadTo(-48f * u, -2f * u + tailSway * 0.4f, -52f * u, 9f * u + tailSway)
        canvas.drawPath(bodyPath, tailStrokePaint)

        bodyPath.reset()
        bodyPath.moveTo(-51f * u, 7f * u + tailSway)
        bodyPath.lineTo(-56f * u, 13.5f * u + tailSway * 1.15f)
        bodyPath.lineTo(-50.5f * u, 16.5f * u + tailSway * 1.15f)
        bodyPath.lineTo(-47f * u, 10.5f * u + tailSway * 0.9f)
        bodyPath.close()
        canvas.drawPath(bodyPath, maneBasePaint)
        canvas.drawPath(bodyPath, outlinePaint)

        // 3. Masívna zadná časť trupu stúpajúca k vysokému kráľovskému hrbu
        bodyPath.reset()
        bodyPath.moveTo(-37f * u, -4f * u)
        bodyPath.lineTo(-27f * u, -13f * u)
        bodyPath.lineTo(-10f * u, -18f * u)
        bodyPath.lineTo(12f * u, (-24f - humpExtra) * u)
        bodyPath.lineTo(26f * u, -14f * u)
        bodyPath.lineTo(25f * u, 10f * u)
        bodyPath.lineTo(4f * u, 13f * u)
        bodyPath.lineTo(-18f * u, 10f * u)
        bodyPath.lineTo(-34f * u, 8f * u)
        bodyPath.lineTo(-39f * u, 1f * u)
        bodyPath.close()
        canvas.drawPath(bodyPath, bodyRearPaint)

        // Tieňovanie podbrušia
        accentPath.reset()
        accentPath.moveTo(-37f * u, 2f * u)
        accentPath.lineTo(-18f * u, 4f * u)
        accentPath.lineTo(10f * u, 6f * u)
        accentPath.lineTo(24f * u, 8f * u)
        accentPath.lineTo(4f * u, 13f * u)
        accentPath.lineTo(-18f * u, 10f * u)
        accentPath.lineTo(-34f * u, 8f * u)
        accentPath.close()
        canvas.drawPath(accentPath, bodyShadowPaint)
        canvas.drawPath(bodyPath, outlinePaint)

        // Zlaté kmeňové pruhy na zadnom boku (podpis modelu Kráľ Tundry)
        canvas.drawLine(-26f * u, -7f * u, -18f * u, 3f * u, goldTribalPaint)
        canvas.drawLine(-21f * u, -9f * u, -14f * u, 1f * u, goldTribalPaint)

        // 4. Mohutná kráľovská dvojhrbá hriva
        bodyPath.reset()
        bodyPath.moveTo(-12f * u, -17f * u)
        bodyPath.lineTo(-4f * u, (-24f - humpExtra * 0.65f) * u)
        bodyPath.lineTo(3f * u, (-22f - humpExtra * 0.80f) * u)
        bodyPath.lineTo(10f * u, (-28.5f - humpExtra) * u)
        bodyPath.lineTo(18f * u, (-25.5f - humpExtra * 0.85f) * u)
        bodyPath.lineTo(24f * u, (-22f - humpExtra * 0.50f) * u)
        bodyPath.lineTo(30f * u, (-14f + headDropY * 0.4f) * u)
        bodyPath.lineTo(32f * u, (4f + headDropY * 0.4f) * u)
        bodyPath.lineTo(26f * u, 14f * u)
        bodyPath.lineTo(19f * u, 11f * u)
        bodyPath.lineTo(14f * u, 17.5f * u)
        bodyPath.lineTo(8f * u, 12f * u)
        bodyPath.lineTo(2f * u, 16f * u)
        bodyPath.lineTo(-3f * u, 9f * u)
        bodyPath.lineTo(-9f * u, 11f * u)
        bodyPath.lineTo(-6f * u, 1f * u)
        bodyPath.lineTo(-13f * u, -5f * u)
        bodyPath.lineTo(-8f * u, -11f * u)
        bodyPath.close()
        canvas.drawPath(bodyPath, maneBasePaint)

        // Svetlejšia horná vrstva hrivy
        accentPath.reset()
        accentPath.moveTo(-5f * u, -18f * u)
        accentPath.lineTo(3f * u, (-22f - humpExtra * 0.70f) * u)
        accentPath.lineTo(11f * u, (-26.5f - humpExtra * 0.92f) * u)
        accentPath.lineTo(19f * u, (-23.5f - humpExtra * 0.70f) * u)
        accentPath.lineTo(22f * u, -15f * u)
        accentPath.lineTo(12f * u, -14f * u)
        accentPath.lineTo(5f * u, -17f * u)
        accentPath.close()
        canvas.drawPath(accentPath, maneLightPaint)

        // Tmavý spodok hrudnej hrivy
        accentPath.reset()
        accentPath.moveTo(-2f * u, 3f * u)
        accentPath.lineTo(12f * u, 5f * u)
        accentPath.lineTo(24f * u, 7f * u)
        accentPath.lineTo(14f * u, 17.5f * u)
        accentPath.lineTo(8f * u, 12f * u)
        accentPath.lineTo(2f * u, 16f * u)
        accentPath.close()
        canvas.drawPath(accentPath, maneDarkPaint)
        canvas.drawPath(bodyPath, outlinePaint)

        // Ťažká zlatá reťaz prehodená cez plece (Kráľ Tundry)
        bodyPath.reset()
        bodyPath.moveTo(15f * u, (-23f - humpExtra * 0.6f) * u)
        bodyPath.quadTo(22f * u, -10f * u, 18f * u, 5f * u)
        canvas.drawPath(bodyPath, goldChainPaint)

        // 5. Bližšie končatiny v popredí
        drawAurochsLeg(
            canvas, u,
            topX = -22f * u, topY = 4f * u,
            phase = p,
            moving = moving,
            idleOffset = 0.25f,
            upperPaint = bodyRearPaint,
            lowerPaint = bodyShadowPaint,
            isFront = false,
            isCharging = isCharging,
            extraLift = 0f
        )
        drawAurochsLeg(
            canvas, u,
            topX = 11f * u, topY = 5f * u,
            phase = p + 3.1415927f,
            moving = moving,
            idleOffset = -0.25f,
            upperPaint = maneBasePaint,
            lowerPaint = maneDarkPaint,
            isFront = true,
            isCharging = isCharging,
            extraLift = frontHoofLift
        )

        // 6. Zlatistý mesačný rim-light pozdĺž chrbta a hrbu
        bodyPath.reset()
        bodyPath.moveTo(-28f * u, -11.5f * u)
        bodyPath.lineTo(-10f * u, -16.8f * u)
        bodyPath.lineTo(10f * u, (-27.2f - humpExtra * 0.96f) * u)
        bodyPath.lineTo(22f * u, (-21f - humpExtra * 0.45f) * u)
        canvas.drawPath(bodyPath, rimLightPaint)

        // 7. Kráľovská hlava, zlatý nosný krúžok, runa na čele a korunné rohy so zlatými obrúčkami
        drawKingHeadAndHorns(canvas, u, headDropY, p, isEnraged)

        canvas.restore()

        // 8. Jemný zelený signál regenerácie HP (+0.5 HP/s alebo +5 % z Charge) nad hrbom
        if (regenPulse > 0f) {
            val lift = (1f - regenPulse) * 16f * u
            val alpha = (220f * regenPulse).toInt().coerceIn(0, 235)
            regenCrossPaint.alpha = alpha
            regenCrossPaint.strokeWidth = 2.2f * u
            val rx = 8f * u
            val ry = (-38f * u) - lift
            canvas.drawLine(rx - 4.0f * u, ry, rx + 4.0f * u, ry, regenCrossPaint)
            canvas.drawLine(rx, ry - 4.0f * u, rx, ry + 4.0f * u, regenCrossPaint)

            regenSparkPaint.alpha = (170f * regenPulse).toInt().coerceIn(0, 190)
            canvas.drawCircle(-4f * u, -34f * u - lift * 0.8f, 2.0f * u, regenSparkPaint)
            canvas.drawCircle(18f * u, -33f * u - lift * 1.1f, 1.7f * u, regenSparkPaint)
        }

        canvas.restore()
    }

    private fun drawAurochsLeg(
        canvas: Canvas,
        u: Float,
        topX: Float,
        topY: Float,
        phase: Float,
        moving: Boolean,
        idleOffset: Float,
        upperPaint: Paint,
        lowerPaint: Paint,
        isFront: Boolean,
        isCharging: Boolean,
        extraLift: Float
    ) {
        val reach = if (moving) sin(phase.toDouble()).toFloat() else idleOffset
        val lift = if (moving) maxOf(0f, cos(phase.toDouble()).toFloat()) else 0f
        val strideAmp = if (isCharging) 1.35f else 1.0f

        val kneeX = topX + reach * 7.5f * u * strideAmp + (if (isFront) 2.5f + extraLift * 0.35f else -2.5f) * u
        val kneeY = topY + 12.0f * u - lift * 3.0f * u - extraLift * 0.55f * u
        val hoofX = kneeX + reach * 6.5f * u * strideAmp + (if (isFront) 3.5f + extraLift * 0.45f else -2.0f) * u
        val hoofY = topY + 23.0f * u - lift * 4.5f * u - extraLift * u

        val topW = if (isFront) 7.8f * u else 8.8f * u
        val kneeW = if (isFront) 4.6f * u else 4.2f * u

        legPath.reset()
        legPath.moveTo(topX - topW, topY - 3f * u)
        legPath.lineTo(topX + topW, topY - 2f * u)
        legPath.lineTo(kneeX + kneeW, kneeY)
        legPath.lineTo(kneeX - kneeW, kneeY + 1f * u)
        legPath.close()
        canvas.drawPath(legPath, upperPaint)
        canvas.drawPath(legPath, outlinePaint)

        legPath.reset()
        legPath.moveTo(kneeX - 2.9f * u, kneeY - 0.5f * u)
        legPath.lineTo(kneeX + 2.9f * u, kneeY - 0.5f * u)
        legPath.lineTo(hoofX + 2.8f * u, hoofY - 3.0f * u)
        legPath.lineTo(hoofX - 2.8f * u, hoofY - 3.0f * u)
        legPath.close()
        canvas.drawPath(legPath, lowerPaint)
        canvas.drawPath(legPath, outlinePaint)

        legPath.reset()
        legPath.moveTo(hoofX - 3.2f * u, hoofY - 3.2f * u)
        legPath.lineTo(hoofX + 3.4f * u, hoofY - 3.2f * u)
        legPath.lineTo(hoofX + 4.6f * u, hoofY + 0.8f * u)
        legPath.lineTo(hoofX - 3.0f * u, hoofY + 0.8f * u)
        legPath.close()
        canvas.drawPath(legPath, hoofPaint)
        canvas.drawPath(legPath, outlinePaint)
    }

    private fun drawKingHeadAndHorns(
        canvas: Canvas,
        u: Float,
        headDropY: Float,
        animTime: Float,
        isEnraged: Boolean
    ) {
        val hx = 30f * u
        val hy = (-4f + headDropY) * u

        // 1. Vzdialenejší korunný roh
        drawKingHorn(canvas, u, baseX = hx + 3f * u, baseY = hy - 11f * u, isNear = false)

        // 2. Ucho
        bodyPath.reset()
        bodyPath.moveTo(hx - 6f * u, hy - 8f * u)
        bodyPath.lineTo(hx - 14f * u, hy - 12f * u)
        bodyPath.lineTo(hx - 7f * u, hy - 3f * u)
        bodyPath.close()
        canvas.drawPath(bodyPath, maneDarkPaint)
        canvas.drawPath(bodyPath, outlinePaint)

        // 3. Masívna hlava
        bodyPath.reset()
        bodyPath.moveTo(hx - 9f * u, hy - 13f * u)
        bodyPath.lineTo(hx + 2f * u, hy - 16f * u)
        bodyPath.lineTo(hx + 11f * u, hy - 11f * u)
        bodyPath.lineTo(hx + 16f * u, hy + 2f * u)
        bodyPath.lineTo(hx + 13f * u, hy + 11f * u)
        bodyPath.lineTo(hx + 3f * u, hy + 12f * u)
        bodyPath.lineTo(hx - 7f * u, hy + 9f * u)
        bodyPath.lineTo(hx - 11f * u, hy - 2f * u)
        bodyPath.close()
        canvas.drawPath(bodyPath, maneBasePaint)
        canvas.drawPath(bodyPath, outlinePaint)

        // Huňatá brada
        bodyPath.reset()
        bodyPath.moveTo(hx - 5f * u, hy + 9f * u)
        bodyPath.lineTo(hx + 8f * u, hy + 10f * u)
        bodyPath.lineTo(hx + 3f * u, hy + 19f * u)
        bodyPath.lineTo(hx - 1f * u, hy + 15f * u)
        bodyPath.lineTo(hx - 4f * u, hy + 20f * u)
        bodyPath.lineTo(hx - 8f * u, hy + 11f * u)
        bodyPath.close()
        canvas.drawPath(bodyPath, maneDarkPaint)
        canvas.drawPath(bodyPath, outlinePaint)

        // Ňufák a nozdra
        bodyPath.reset()
        bodyPath.moveTo(hx + 8f * u, hy + 1f * u)
        bodyPath.lineTo(hx + 16.5f * u, hy + 2f * u)
        bodyPath.lineTo(hx + 14.5f * u, hy + 11.5f * u)
        bodyPath.lineTo(hx + 5.5f * u, hy + 11f * u)
        bodyPath.close()
        canvas.drawPath(bodyPath, muzzlePaint)
        canvas.drawPath(bodyPath, outlinePaint)

        canvas.drawCircle(hx + 13f * u, hy + 6.5f * u, 1.8f * u, eyeSocketPaint)

        // Zlatý nosný krúžok Kráľa Tundry
        goldAccentStrokePaint.strokeWidth = 2.0f * u
        canvas.drawCircle(hx + 14.5f * u, hy + 11.5f * u, 3.3f * u, goldAccentStrokePaint)

        // Zlatá vojnová runa na čele
        goldAccentStrokePaint.strokeWidth = 1.6f * u
        canvas.drawLine(hx + 5f * u, hy - 11f * u, hx + 8f * u, hy - 4f * u, goldAccentStrokePaint)
        canvas.drawLine(hx + 2f * u, hy - 9f * u, hx + 9f * u, hy - 9f * u, goldAccentStrokePaint)

        // 4. Prúd teplej pary fŕkajúci z nozdier
        val steamPhase = ((animTime * (if (isEnraged) 0.60f else 0.32f)) % 1f + 1f) % 1f
        val steamScale = if (isEnraged) 1.55f else 1.25f
        steamPaint.alpha = ((1f - steamPhase) * (if (isEnraged) 220f else 170f)).toInt().coerceIn(0, 230)
        canvas.drawCircle(hx + (19f + steamPhase * 12f) * u, hy + (7.5f + steamPhase * 2.5f) * u, (2.4f + steamPhase * 2.2f) * u * steamScale, steamPaint)
        val steamPhase2 = (steamPhase + 0.5f) % 1f
        steamPaint.alpha = ((1f - steamPhase2) * (if (isEnraged) 195f else 140f)).toInt().coerceIn(0, 210)
        canvas.drawCircle(hx + (21f + steamPhase2 * 14f) * u, hy + (8.4f + steamPhase2 * 1.5f) * u, (2.1f + steamPhase2 * 2.6f) * u * steamScale, steamPaint)

        // 5. Hlboko posadené oko (jantárové, pri útokoch žeravo oranžovo-červené)
        bodyPath.reset()
        bodyPath.moveTo(hx + 0.5f * u, hy - 4.5f * u)
        bodyPath.lineTo(hx + 7.8f * u, hy - 1.5f * u)
        bodyPath.lineTo(hx + 6.2f * u, hy + 1.5f * u)
        bodyPath.lineTo(hx + 0.5f * u, hy - 0.5f * u)
        bodyPath.close()
        canvas.drawPath(bodyPath, eyeSocketPaint)

        canvas.drawCircle(
            hx + 4.4f * u,
            hy - 1.2f * u,
            (if (isEnraged) 2.9f else 2.5f) * u,
            if (isEnraged) enragedEyeGlowPaint else eyeGlowPaint
        )
        canvas.drawCircle(hx + 4.9f * u, hy - 1.5f * u, 1.1f * u, eyeCorePaint)

        // 6. Bližší obrovský korunný roh so zlatými obrúčkami
        drawKingHorn(canvas, u, baseX = hx - 2f * u, baseY = hy - 10.5f * u, isNear = true)
    }

    private fun drawKingHorn(
        canvas: Canvas,
        u: Float,
        baseX: Float,
        baseY: Float,
        isNear: Boolean
    ) {
        val len = 1.32f
        val dx = if (isNear) 1f else 0.85f
        val dy = if (isNear) 1f else 1.12f
        val forwardReach = 22f * len * dx
        val tipLift = -24f * len * dy
        val baseThick = 5.2f * u

        bodyPath.reset()
        bodyPath.moveTo(baseX - 2f * u, baseY - baseThick * 0.45f)
        bodyPath.quadTo(
            baseX + forwardReach * 0.62f * u,
            baseY + 2f * u,
            baseX + forwardReach * u,
            baseY + tipLift * u
        )
        bodyPath.quadTo(
            baseX + forwardReach * 0.72f * u,
            baseY + 7.5f * u,
            baseX - 1f * u,
            baseY + baseThick * 0.75f
        )
        bodyPath.close()
        canvas.drawPath(bodyPath, if (isNear) hornMidPaint else hornBasePaint)

        val tipStartX = baseX + forwardReach * 0.68f * u
        val tipStartY = baseY + tipLift * 0.42f * u
        accentPath.reset()
        accentPath.moveTo(tipStartX - 1.5f * u, tipStartY - 1.5f * u)
        accentPath.lineTo(baseX + forwardReach * u, baseY + tipLift * u)
        accentPath.lineTo(tipStartX + 2.0f * u, tipStartY + 2.8f * u)
        accentPath.close()
        canvas.drawPath(accentPath, hornTipPaint)
        canvas.drawPath(bodyPath, outlinePaint)

        // Dvojité zlaté kráľovské obrúčky na prednom rohu
        if (isNear) {
            goldAccentStrokePaint.strokeWidth = 2.2f * u
            canvas.drawLine(baseX + 4f * u, baseY - 2f * u, baseX + 5.5f * u, baseY + 4.5f * u, goldAccentStrokePaint)
            canvas.drawLine(baseX + 10f * u, baseY - 1.5f * u, baseX + 12f * u, baseY + 4.5f * u, goldAccentStrokePaint)
        }
    }
}
