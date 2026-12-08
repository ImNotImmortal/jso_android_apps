package com.example.tosurvivevalhalla.nonplayercharacters.enemies.alphawildwolfboss

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Zodpovedá za vykresľovanie bossa [AlphaWildWolfBoss] podľa modelu „Krvavý tesák“ (Battle-Scarred Alpha)
 * v 2× väčšom meradle oproti bežnému WildWolf:
 * - železito-hnedá zdivočená srsť s mesačným rim-lightom
 * - natrhnuté bojové ucho s ostrým zásekom a výrazná jazva cez oko a ňufák
 * - krvavé fŕkance na pysku, špičkách tesákov a predných labách
 * - žeravé oranžovo-červené predátorské oko, chňapnutie čeľusťou pri útoku a boss HP bar nad hlavou
 */
class AlphaWildWolfBossRenderer {
    // Predalokované štetce a cesty pre nulovú alokáciu pamäte v render slučke
    private val wolfShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#77060404")
        style = Paint.Style.FILL
    }
    private val wolfDustPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4D877568")
        style = Paint.Style.FILL
    }
    private val wolfOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#100C0B")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val wolfWrinklePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#100C0B")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val wolfRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#998778")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val wolfDarkFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#201A17")
        style = Paint.Style.FILL
    }
    private val wolfFarFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#362E29")
        style = Paint.Style.FILL
    }
    private val wolfMidFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#52463E")
        style = Paint.Style.FILL
    }
    private val wolfFlankFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6E5F54")
        style = Paint.Style.FILL
    }
    private val wolfBellyFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#85776B")
        style = Paint.Style.FILL
    }
    private val wolfRuffFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#63554A")
        style = Paint.Style.FILL
    }
    private val wolfInnerMouthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7A0D12")
        style = Paint.Style.FILL
    }
    private val wolfGumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2B0D0F")
        style = Paint.Style.FILL
    }
    private val wolfToothPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F5EFE4")
        style = Paint.Style.FILL
    }
    private val wolfClawPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D4C5B4")
        style = Paint.Style.FILL
    }
    private val wolfNosePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#120E0D")
        style = Paint.Style.FILL
    }
    private val wolfEyeIrisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF5A1F")
        style = Paint.Style.FILL
    }
    private val wolfEyeGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#66FF4A14")
        style = Paint.Style.FILL
    }
    private val wolfScarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D95353")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val wolfBloodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#A81414")
        style = Paint.Style.FILL
    }

    // Boss HP bar a meno nad bossom
    private val hpBarBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CC140808")
        style = Paint.Style.FILL
    }
    private val hpBarFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DC2626")
        style = Paint.Style.FILL
    }
    private val hpBarBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E6D5A7")
        style = Paint.Style.STROKE
    }
    private val bossLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F8D47A")
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        setShadowLayer(4f, 0f, 1.5f, Color.BLACK)
    }

    // Štetce pre výstražnú šípku (telegraph) a pohybové stopy pri rozbehu bossa
    private val telegraphFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#38DC2626")
        style = Paint.Style.FILL
    }
    private val telegraphSweepPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#58FF2E1A")
        style = Paint.Style.FILL
    }
    private val telegraphBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DDFF3B1F")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val telegraphHeadFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CCFF2E1A")
        style = Paint.Style.FILL
    }
    private val telegraphChevronPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EEFFD166")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val telegraphRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#99FF3B1F")
        style = Paint.Style.STROKE
    }
    private val chargeStreakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#AAFF4A2A")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val chargeCoreStreakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CCFFF0C8")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val howlWavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EEFF5A1F")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val howlWaveCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EEFFD166")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    // Mäkké radiálne gradienty pre pulzujúcu červenú auru buffu zvnútra von (bez tvrdých obvodových kruhov)
    private val rageBaseGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            RAGE_GRADIENT_RADIUS,
            intArrayOf(
                Color.parseColor("#9EE61E1E"),
                Color.parseColor("#66C41C1C"),
                Color.parseColor("#228F1111"),
                Color.parseColor("#008F1111")
            ),
            floatArrayOf(0f, 0.45f, 0.78f, 1.0f),
            Shader.TileMode.CLAMP
        )
    }
    private val ragePulseWavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            RAGE_GRADIENT_RADIUS,
            intArrayOf(
                Color.parseColor("#10FF2E1A"),
                Color.parseColor("#48FF2E1A"),
                Color.parseColor("#CCFF2614"),
                Color.parseColor("#55C81414"),
                Color.parseColor("#00C81414")
            ),
            floatArrayOf(0f, 0.30f, 0.62f, 0.85f, 1.0f),
            Shader.TileMode.CLAMP
        )
    }
    private val rageCoreGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            RAGE_GRADIENT_RADIUS,
            intArrayOf(
                Color.parseColor("#B8FF4A1F"),
                Color.parseColor("#55DC1C1C"),
                Color.parseColor("#00DC1C1C")
            ),
            floatArrayOf(0f, 0.55f, 1.0f),
            Shader.TileMode.CLAMP
        )
    }
    private val summonBurstPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            RAGE_GRADIENT_RADIUS,
            intArrayOf(
                Color.parseColor("#00A81414"),
                Color.parseColor("#55D9261C"),
                Color.parseColor("#99FF6A2B"),
                Color.parseColor("#00A81414")
            ),
            floatArrayOf(0f, 0.52f, 0.80f, 1.0f),
            Shader.TileMode.CLAMP
        )
    }

    private val wolfPath = Path()
    private val wolfAccentPath = Path()
    private val wolfLegPath = Path()
    private val telegraphPath = Path()
    private val wolfShadowRect = RectF()
    private val howlWaveRect = RectF()
    private val hpBgRect = RectF()
    private val hpFillRect = RectF()

    /**
     * Vykreslí zemné efekty bossa:
     * - mäkké červené pulzovanie zvnútra von počas 10 s buffu ([AlphaWildWolfBoss.isHowlBuffActive])
     * - šíriace sa zvukové rázové vlny po zemi pri zavytí ([AlphaWildWolfBoss.isHowlingAnimationActive])
     * - výstražnú šípku pred rozbehom a jemnú stopu počas rozbehu
     */
    fun drawChargeTelegraph(
        canvas: Canvas,
        boss: AlphaWildWolfBoss,
        timeSeconds: Float,
        baseSpriteSize: Float = 110f
    ) {
        // 0a. Červená zúrivá žiara pulzujúca pod bossom zvnútra von (škálovaná cez u = 2× veľkosť bežného vlka)
        if (boss.isHowlBuffActive) {
            val u = (baseSpriteSize * AlphaWildWolfBoss.SIZE_MULTIPLIER * 1.18f) / 100f
            drawInsideOutRagePulse(
                canvas = canvas,
                centerX = boss.x,
                centerY = boss.y + 26f * u,
                baseRx = 72f * u,
                baseRy = 38f * u,
                timeSeconds = timeSeconds
            )
        }

        // 0b. Šíriace sa zvukové vlny zavytia po zemi (signál buffu pre svorku)
        if (boss.isHowlingAnimationActive) {
            val hp = boss.howlAnimProgress
            for (i in 0..2) {
                val waveT = ((hp - i * 0.16f) / 0.68f).coerceIn(0f, 1f)
                if (waveT > 0f && waveT < 1f) {
                    val fade = 1f - waveT
                    val waveRadius = boss.radius * (0.9f + waveT * 4.8f)
                    howlWavePaint.strokeWidth = 5.5f * fade + 1.5f
                    howlWavePaint.alpha = (210 * fade).toInt().coerceIn(0, 255)
                    canvas.drawCircle(boss.x, boss.y, waveRadius, howlWavePaint)

                    howlWaveCorePaint.strokeWidth = 2.4f * fade + 0.8f
                    howlWaveCorePaint.alpha = (180 * fade).toInt().coerceIn(0, 255)
                    canvas.drawCircle(boss.x, boss.y, waveRadius * 0.96f, howlWaveCorePaint)
                }
            }
        }

        // 0c. Mäkká rozširujúca sa vlna pri privolaní 6 extra vlkov (70 % a 45 % HP)
        if (boss.isSummonAnimationActive) {
            val sp = boss.summonAnimProgress
            val fade = (1f - sp) * (1f - sp)
            val radius = boss.radius * 0.8f + sp * (boss.summonSpawnRadius * 1.25f)
            val alpha = (230f * fade).toInt().coerceIn(0, 255)
            if (alpha > 4) {
                canvas.save()
                canvas.translate(boss.x, boss.y)
                canvas.scale(radius / RAGE_GRADIENT_RADIUS, radius / RAGE_GRADIENT_RADIUS)
                summonBurstPaint.alpha = alpha
                canvas.drawCircle(0f, 0f, RAGE_GRADIENT_RADIUS, summonBurstPaint)
                canvas.restore()
            }
        }

        val isTelegraph = boss.isTelegraphingCharge
        val isCharging = boss.isCharging
        if (!isTelegraph && !isCharging) return

        val length = boss.chargeTargetDistance
        if (length <= 1f) return

        val angleDeg = (atan2(boss.chargeDirY.toDouble(), boss.chargeDirX.toDouble()) * (180.0 / PI)).toFloat()
        val pulse = 0.72f + 0.28f * sin((timeSeconds * 16.0f).toDouble()).toFloat()
        val halfWidth = (boss.radius * 0.56f).coerceAtLeast(28f)
        val headLength = minOf(68f, length * 0.28f)
        val shaftEnd = (length - headLength).coerceAtLeast(0f)
        val headHalfWidth = halfWidth * 1.52f

        val originX = if (isCharging) boss.chargeStartX else boss.x
        val originY = if (isCharging) boss.chargeStartY else boss.y

        canvas.save()
        canvas.translate(originX, originY)
        canvas.rotate(angleDeg)

        if (isTelegraph) {
            val progress = boss.telegraphProgress

            // 1. Pulzujúci výstražný kruh pod bossom (prikrčenie pred skokom)
            telegraphRingPaint.strokeWidth = 4.0f
            telegraphRingPaint.alpha = (140 + 90 * pulse).toInt().coerceIn(0, 255)
            val ringRadius = boss.radius * (0.95f + 0.14f * (1f - progress))
            canvas.drawCircle(0f, 0f, ringRadius, telegraphRingPaint)

            // 2. Plná silueta šípky (koridor + špicatá hlava šípky)
            telegraphPath.reset()
            telegraphPath.moveTo(0f, -halfWidth)
            telegraphPath.lineTo(shaftEnd, -halfWidth)
            telegraphPath.lineTo(shaftEnd, -headHalfWidth)
            telegraphPath.lineTo(length, 0f)
            telegraphPath.lineTo(shaftEnd, headHalfWidth)
            telegraphPath.lineTo(shaftEnd, halfWidth)
            telegraphPath.lineTo(0f, halfWidth)
            telegraphPath.close()

            telegraphFillPaint.alpha = (55 + 35 * pulse).toInt().coerceIn(0, 255)
            canvas.drawPath(telegraphPath, telegraphFillPaint)

            // 3. Plniaca sa vnútorná vlna podľa postupu odpočtu (telegraphProgress 0 -> 1)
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
                telegraphSweepPaint.alpha = (85 + 75 * progress).toInt().coerceIn(0, 255)
                canvas.drawPath(telegraphPath, telegraphSweepPaint)
            }

            // 4. Zvýraznená hlava šípky na konci trasy
            telegraphPath.reset()
            telegraphPath.moveTo(shaftEnd, -headHalfWidth)
            telegraphPath.lineTo(length, 0f)
            telegraphPath.lineTo(shaftEnd, headHalfWidth)
            telegraphPath.lineTo(shaftEnd + headLength * 0.24f, 0f)
            telegraphPath.close()
            telegraphHeadFillPaint.alpha = (150 + 90 * pulse).toInt().coerceIn(0, 255)
            canvas.drawPath(telegraphPath, telegraphHeadFillPaint)

            // 5. Animované smerové šípky (>>>) bežiace vpred pozdĺž koridoru
            telegraphChevronPaint.strokeWidth = 5.0f
            val chevronSpacing = 88f
            val scrollOffset = (timeSeconds * 260f) % chevronSpacing
            val chevronHalfH = halfWidth * 0.62f
            val chevronDepth = 24f
            var cx = 36f + scrollOffset
            while (cx < shaftEnd - 12f) {
                val distRatio = (cx / length).coerceIn(0f, 1f)
                telegraphChevronPaint.alpha = (130 + 115 * distRatio).toInt().coerceIn(0, 255)
                telegraphPath.reset()
                telegraphPath.moveTo(cx - chevronDepth, -chevronHalfH)
                telegraphPath.lineTo(cx, 0f)
                telegraphPath.lineTo(cx - chevronDepth, chevronHalfH)
                canvas.drawPath(telegraphPath, telegraphChevronPaint)
                cx += chevronSpacing
            }

            // 6. Ostrý svietiaci obrys celej šípky
            telegraphPath.reset()
            telegraphPath.moveTo(0f, -halfWidth)
            telegraphPath.lineTo(shaftEnd, -halfWidth)
            telegraphPath.lineTo(shaftEnd, -headHalfWidth)
            telegraphPath.lineTo(length, 0f)
            telegraphPath.lineTo(shaftEnd, headHalfWidth)
            telegraphPath.lineTo(shaftEnd, halfWidth)
            telegraphPath.lineTo(0f, halfWidth)
            telegraphPath.close()
            telegraphBorderPaint.strokeWidth = 3.8f
            telegraphBorderPaint.alpha = (180 + 75 * pulse).toInt().coerceIn(0, 255)
            canvas.drawPath(telegraphPath, telegraphBorderPaint)
        } else {
            // Počas samotného rozbehu jemná krvavo-červená stopa za bežiacim vlkom
            val traveled = boss.chargeTraveledDistance.coerceIn(0f, length)
            if (traveled > 10f) {
                telegraphPath.reset()
                telegraphPath.moveTo(0f, -halfWidth * 0.55f)
                telegraphPath.lineTo(traveled, -halfWidth * 0.72f)
                telegraphPath.lineTo(traveled, halfWidth * 0.72f)
                telegraphPath.lineTo(0f, halfWidth * 0.55f)
                telegraphPath.close()
                telegraphFillPaint.alpha = 55
                canvas.drawPath(telegraphPath, telegraphFillPaint)
            }
        }

        canvas.restore()
    }

    /**
     * Vykreslí bossa Alfa Wild Wolf (2× väčší model Krvavý tesák).
     */
    fun drawAlphaWildWolfBoss(canvas: Canvas, enemy: Enemy, baseSpriteSize: Float) {
        val bossSpriteSize = baseSpriteSize * AlphaWildWolfBoss.SIZE_MULTIPLIER
        val u = (bossSpriteSize * 1.18f) / 100f
        val p = enemy.animTime
        val moving = enemy.isMoving
        val strideSin = sin(p.toDouble()).toFloat()
        val strideCos = cos(p.toDouble()).toFloat()

        // Dynamika výpadu a chňapnutia čeľusťou pri boji zblízka
        val biteProgress = if (!moving && enemy.attackCooldownDuration > 0f && enemy.attackCooldownTimer > 0f) {
            (enemy.attackCooldownTimer / enemy.attackCooldownDuration).coerceIn(0f, 1f)
        } else {
            0f
        }
        val biteSnap = if (biteProgress > 0.72f) {
            ((biteProgress - 0.72f) / 0.28f).coerceIn(0f, 1f)
        } else {
            0f
        }

        val wolfBoss = enemy as? AlphaWildWolfBoss
        val isTelegraphing = wolfBoss?.isTelegraphingCharge == true
        val isCharging = wolfBoss?.isCharging == true
        val isHowling = wolfBoss?.isHowlingAnimationActive == true
        val howlProgress = wolfBoss?.howlAnimProgress ?: 0f
        val howlLift = if (isHowling) sin(howlProgress * PI).toFloat().coerceIn(0f, 1f) else 0f

        // Pohyb tela: prikrčenie pred skokom, extrémne dravý predklon pri rozbehu, inak mohutný cval
        val bodyBobY = when {
            isTelegraphing -> 5.2f * u + sin((p * 2.0f).toDouble()).toFloat() * 0.8f * u
            isCharging -> -strideSin * 2.2f * u + 2.5f * u
            moving -> -strideSin * 3.4f * u
            else -> strideSin * 1.1f * u
        }
        val bodyPitchDeg = when {
            isTelegraphing -> -5.5f
            isCharging -> 7.0f + strideCos * 2.5f
            moving -> strideCos * 5.0f + 1.5f
            else -> 2.5f + biteSnap * 4.2f + strideSin * 1.2f
        }
        val lungeX = when {
            isTelegraphing -> -3.5f * u
            isCharging -> 4.0f * u
            !moving -> biteSnap * 4.5f * u
            else -> 0f
        }
        val tailSway = sin((p - 1.1f).toDouble()).toFloat() * (if (moving) 4.2f else 2.4f) * u
        val headBobY = sin((p - 0.65f).toDouble()).toFloat() * (if (moving) 1.8f else 1.0f) * u - howlLift * 6.5f * u
        val headPitchDeg = when {
            isTelegraphing -> 8.5f
            isCharging -> 6.0f
            else -> 4.0f + sin((p - 0.8f).toDouble()).toFloat() * (if (moving) 2.5f else 1.8f) + biteSnap * 4.5f - howlLift * 44.0f
        }

        val jawOpen = when {
            isHowling -> 1.16f
            isTelegraphing || isCharging -> 1.12f
            moving -> 0.94f + 0.12f * sin((p - 0.5f).toDouble()).toFloat()
            biteSnap > 0f -> 1.05f - biteSnap * 0.75f
            else -> 0.96f + 0.14f * sin((p * 1.4f).toDouble()).toFloat()
        }

        wolfOutlinePaint.strokeWidth = 1.45f * u
        wolfWrinklePaint.strokeWidth = 1.1f * u
        wolfRimPaint.strokeWidth = 1.35f * u
        chargeStreakPaint.strokeWidth = 3.2f * u
        chargeCoreStreakPaint.strokeWidth = 1.4f * u

        canvas.save()
        canvas.translate(enemy.x, enemy.y)
        if (!enemy.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        // Dynamické rýchlostné čiary za vlkom počas rozbehu (Charge)
        if (isCharging) {
            canvas.drawLine(-28f * u, -14f * u, -72f * u, -16f * u, chargeStreakPaint)
            canvas.drawLine(-32f * u, -2f * u, -84f * u, -2f * u, chargeStreakPaint)
            canvas.drawLine(-26f * u, 11f * u, -66f * u, 13f * u, chargeStreakPaint)
            canvas.drawLine(-30f * u, -2f * u, -68f * u, -2f * u, chargeCoreStreakPaint)
        }

        // 0. Tieň na zemi
        val shadowScale = if (moving) 1f + 0.11f * abs(strideSin) else 1f
        wolfShadowRect.set(
            -39f * u * shadowScale,
            25.5f * u,
            39f * u * shadowScale,
            33.5f * u
        )
        canvas.drawOval(wolfShadowRect, wolfShadowPaint)

        // Obláčiky prachu od zadných labiek pri behu
        if (moving) {
            val dustPhase = ((p / 3.1415927f) % 1f + 1f) % 1f
            val dustAlpha = ((1f - dustPhase) * 95f).toInt().coerceIn(0, 95)
            wolfDustPaint.alpha = dustAlpha
            val dx1 = (-33f - dustPhase * 18f) * u
            val dy1 = (27.5f - dustPhase * 4.8f) * u
            canvas.drawCircle(dx1, dy1, (2.6f + dustPhase * 3.2f) * u, wolfDustPaint)
            val dx2 = (-20f - dustPhase * 14f) * u
            val dy2 = (28.5f - dustPhase * 3.2f) * u
            canvas.drawCircle(dx2, dy2, (1.9f + dustPhase * 2.4f) * u, wolfDustPaint)
        }

        // --- TELO A POHYBLIVÉ ČASTI ---
        canvas.save()
        canvas.translate(lungeX, bodyBobY)
        canvas.rotate(bodyPitchDeg)

        // 1. Vzdialenejšie končatiny (v tieni)
        drawWolfHindLeg(
            canvas = canvas,
            u = u,
            hipX = -22.5f * u,
            hipY = 1.5f * u,
            phase = p + 0.55f,
            moving = moving,
            idleReach = -0.24f,
            upperPaint = wolfFarFurPaint,
            lowerPaint = wolfDarkFurPaint
        )
        drawWolfFrontLeg(
            canvas = canvas,
            u = u,
            shoulderX = 18.5f * u,
            shoulderY = 3.0f * u,
            phase = p + 3.1415927f + 0.50f,
            moving = moving,
            idleReach = 0.28f,
            upperPaint = wolfFarFurPaint,
            lowerPaint = wolfDarkFurPaint
        )

        // 2. Bojmi ošklbaný, nízko natiahnutý zježený chvost
        wolfPath.reset()
        wolfPath.moveTo(-25f * u, -4.5f * u)
        wolfPath.lineTo(-34f * u, -5.5f * u + tailSway * 0.3f)
        wolfPath.lineTo(-38f * u, -2.5f * u + tailSway * 0.5f)
        wolfPath.lineTo(-47f * u, -4.2f * u + tailSway * 0.85f)
        wolfPath.lineTo(-56f * u, 2.5f * u + tailSway * 1.25f)
        wolfPath.lineTo(-50f * u, 6.2f * u + tailSway * 1.1f)
        wolfPath.lineTo(-44f * u, 8.8f * u + tailSway * 0.85f)
        wolfPath.lineTo(-39f * u, 5.5f * u + tailSway * 0.6f)
        wolfPath.lineTo(-33f * u, 8.2f * u + tailSway * 0.4f)
        wolfPath.lineTo(-26f * u, 3.0f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfMidFurPaint)

        wolfAccentPath.reset()
        wolfAccentPath.moveTo(-25f * u, -4.5f * u)
        wolfAccentPath.lineTo(-34f * u, -5.5f * u + tailSway * 0.3f)
        wolfAccentPath.lineTo(-38f * u, -2.5f * u + tailSway * 0.5f)
        wolfAccentPath.lineTo(-47f * u, -4.2f * u + tailSway * 0.85f)
        wolfAccentPath.lineTo(-56f * u, 2.5f * u + tailSway * 1.25f)
        wolfAccentPath.lineTo(-47f * u, 5.8f * u + tailSway * 1.0f)
        wolfAccentPath.lineTo(-42f * u, 2.2f * u + tailSway * 0.65f)
        wolfAccentPath.lineTo(-26f * u, -0.5f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfDarkFurPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // 3. Trup zjazveného alfa vlka
        wolfPath.reset()
        wolfPath.moveTo(21f * u, -13.0f * u)
        wolfPath.lineTo(14f * u, -15.5f * u)
        wolfPath.lineTo(10f * u, -11.7f * u)
        wolfPath.lineTo(4f * u, -14.7f * u)
        wolfPath.lineTo(0f * u, -10.3f * u)
        wolfPath.lineTo(-7f * u, -12.6f * u)
        wolfPath.lineTo(-11f * u, -9.0f * u)
        wolfPath.lineTo(-19f * u, -10.0f * u)
        wolfPath.lineTo(-27.5f * u, -4.5f * u)
        wolfPath.lineTo(-29.0f * u, 3.5f * u)
        wolfPath.lineTo(-22.0f * u, 7.2f * u)
        wolfPath.lineTo(-12.5f * u, 3.2f * u)
        wolfPath.lineTo(-3.5f * u, 5.4f * u)
        wolfPath.lineTo(7.5f * u, 10.5f * u)
        wolfPath.lineTo(19.5f * u, 9.0f * u)
        wolfPath.lineTo(26.5f * u, 2.5f * u)
        wolfPath.lineTo(25.0f * u, -8.5f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfMidFurPaint)

        // Bočná rovina srsti
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(15f * u, -8.0f * u)
        wolfAccentPath.lineTo(-22f * u, -5.5f * u)
        wolfAccentPath.lineTo(-24f * u, 3.5f * u)
        wolfAccentPath.lineTo(-12f * u, 3.2f * u)
        wolfAccentPath.lineTo(12f * u, 7.0f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfFlankFurPaint)

        // Spodná línia brucha
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(-19f * u, 5.2f * u)
        wolfAccentPath.lineTo(-12f * u, 3.2f * u)
        wolfAccentPath.lineTo(7.5f * u, 7.3f * u)
        wolfAccentPath.lineTo(20f * u, 6.7f * u)
        wolfAccentPath.lineTo(19.5f * u, 9.0f * u)
        wolfAccentPath.lineTo(7.5f * u, 10.5f * u)
        wolfAccentPath.lineTo(-3.5f * u, 5.4f * u)
        wolfAccentPath.lineTo(-12.5f * u, 3.2f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfBellyFurPaint)

        // Tmavý zježený chrbtový pruh
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(21f * u, -13.0f * u)
        wolfAccentPath.lineTo(14f * u, -15.5f * u)
        wolfAccentPath.lineTo(10f * u, -11.7f * u)
        wolfAccentPath.lineTo(4f * u, -14.7f * u)
        wolfAccentPath.lineTo(0f * u, -10.3f * u)
        wolfAccentPath.lineTo(-7f * u, -12.6f * u)
        wolfAccentPath.lineTo(-11f * u, -9.0f * u)
        wolfAccentPath.lineTo(-19f * u, -10.0f * u)
        wolfAccentPath.lineTo(-27.0f * u, -4.5f * u)
        wolfAccentPath.lineTo(-18f * u, -3.0f * u)
        wolfAccentPath.lineTo(-8f * u, -5.5f * u)
        wolfAccentPath.lineTo(2f * u, -3.5f * u)
        wolfAccentPath.lineTo(14f * u, -7.0f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfDarkFurPaint)

        // Obrys trupu + mesačný rim-light na naježenom chrbte
        canvas.drawPath(wolfPath, wolfOutlinePaint)
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(19f * u, -13.7f * u)
        wolfAccentPath.lineTo(14f * u, -15.5f * u)
        wolfAccentPath.lineTo(10f * u, -11.9f * u)
        wolfAccentPath.lineTo(4f * u, -14.7f * u)
        wolfAccentPath.lineTo(0f * u, -10.5f * u)
        wolfAccentPath.lineTo(-7f * u, -12.6f * u)
        wolfAccentPath.lineTo(-19f * u, -10.0f * u)
        canvas.drawPath(wolfAccentPath, wolfRimPaint)

        // 4. Bližšie končatiny (so zakrvavenými labami a ostrými pazúrmi)
        drawWolfHindLeg(
            canvas = canvas,
            u = u,
            hipX = -24.5f * u,
            hipY = 2.0f * u,
            phase = p,
            moving = moving,
            idleReach = 0.16f,
            upperPaint = wolfMidFurPaint,
            lowerPaint = wolfFlankFurPaint
        )
        drawWolfFrontLeg(
            canvas = canvas,
            u = u,
            shoulderX = 14.0f * u,
            shoulderY = 4.0f * u,
            phase = p + 3.1415927f,
            moving = moving,
            idleReach = -0.16f,
            upperPaint = wolfFlankFurPaint,
            lowerPaint = wolfBellyFurPaint
        )

        // 5. Rozstrapatená šijová hriva alfa vlka
        wolfPath.reset()
        wolfPath.moveTo(13f * u, -14.0f * u)
        wolfPath.lineTo(24f * u, -10.5f * u)
        wolfPath.lineTo(29f * u, -2.5f * u)
        wolfPath.lineTo(24.5f * u, 7.5f * u)
        wolfPath.lineTo(15.5f * u, 13.0f * u)
        wolfPath.lineTo(17.5f * u, 7.5f * u)
        wolfPath.lineTo(8.5f * u, 9.5f * u)
        wolfPath.lineTo(14.5f * u, 3.0f * u)
        wolfPath.lineTo(5.0f * u, 1.8f * u)
        wolfPath.lineTo(13.0f * u, -4.0f * u)
        wolfPath.lineTo(4.0f * u, -8.5f * u)
        wolfPath.lineTo(13.5f * u, -10.0f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfRuffFurPaint)

        wolfAccentPath.reset()
        wolfAccentPath.moveTo(13f * u, -14.0f * u)
        wolfAccentPath.lineTo(24f * u, -10.5f * u)
        wolfAccentPath.lineTo(23f * u, -5.0f * u)
        wolfAccentPath.lineTo(14.5f * u, -6.5f * u)
        wolfAccentPath.lineTo(5.5f * u, -8.5f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfDarkFurPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // 6. Hlava modelu Krvavý tesák (jazva cez oko, natrhnuté ucho, zakrvavená tlama a kly)
        canvas.save()
        canvas.translate(25.5f * u, -6.5f * u + headBobY)
        canvas.rotate(headPitchDeg)

        // Vzdialenejšie sklopené ucho
        wolfPath.reset()
        wolfPath.moveTo(3.5f * u, -7.2f * u)
        wolfPath.lineTo(-4.0f * u, -16.8f * u)
        wolfPath.lineTo(9.2f * u, -8.5f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfDarkFurPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        val jawDropY = 4.0f + 6.0f * jawOpen

        // Vnútro rozďavenej papule
        wolfPath.reset()
        wolfPath.moveTo(8.5f * u, 1.0f * u)
        wolfPath.lineTo(26.5f * u, 0.8f * u)
        wolfPath.lineTo(24.0f * u, (jawDropY + 1.2f) * u)
        wolfPath.lineTo(10.0f * u, (jawDropY - 0.8f) * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfInnerMouthPaint)

        // Spodná čeľusť
        wolfPath.reset()
        wolfPath.moveTo(8.5f * u, 4.5f * u)
        wolfPath.lineTo(24.8f * u, jawDropY * u)
        wolfPath.lineTo(23.2f * u, (jawDropY + 3.0f) * u)
        wolfPath.lineTo(13.5f * u, (jawDropY + 2.2f) * u)
        wolfPath.lineTo(5.0f * u, 9.5f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfMidFurPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // Spodné kly a tesáky
        drawFang(
            canvas,
            21.8f * u, (jawDropY - 0.8f) * u,
            24.4f * u, jawDropY * u,
            23.6f * u, (jawDropY - 5.8f) * u
        )
        drawFang(
            canvas,
            17.5f * u, (jawDropY - 2.4f) * u,
            19.8f * u, (jawDropY - 1.5f) * u,
            19.0f * u, (jawDropY - 4.8f) * u
        )
        drawFang(
            canvas,
            13.8f * u, (jawDropY - 3.8f) * u,
            15.8f * u, (jawDropY - 3.0f) * u,
            15.2f * u, (jawDropY - 5.5f) * u
        )

        // Horná lebka, dlhý ňufák a strapaté líce
        wolfPath.reset()
        wolfPath.moveTo(-3.5f * u, -4.5f * u)
        wolfPath.lineTo(4.5f * u, -9.8f * u)
        wolfPath.lineTo(13.5f * u, -8.2f * u)
        wolfPath.lineTo(28.5f * u, -3.2f * u)
        wolfPath.lineTo(30.0f * u, -0.5f * u)
        wolfPath.lineTo(27.0f * u, 2.2f * u)
        wolfPath.lineTo(22.5f * u, 1.0f * u)
        wolfPath.lineTo(18.0f * u, 2.4f * u)
        wolfPath.lineTo(12.5f * u, 1.2f * u)
        wolfPath.lineTo(8.5f * u, 4.8f * u)
        wolfPath.lineTo(2.5f * u, 10.2f * u)
        wolfPath.lineTo(4.0f * u, 6.2f * u)
        wolfPath.lineTo(-2.5f * u, 7.8f * u)
        wolfPath.lineTo(0.2f * u, 3.2f * u)
        wolfPath.lineTo(-5.2f * u, 2.0f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfMidFurPaint)

        // Tmavé čelo a temeno
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(-3.5f * u, -4.5f * u)
        wolfAccentPath.lineTo(4.5f * u, -9.8f * u)
        wolfAccentPath.lineTo(13.5f * u, -8.2f * u)
        wolfAccentPath.lineTo(28.5f * u, -3.2f * u)
        wolfAccentPath.lineTo(22.0f * u, -2.5f * u)
        wolfAccentPath.lineTo(15.5f * u, -4.2f * u)
        wolfAccentPath.lineTo(7.5f * u, -2.8f * u)
        wolfAccentPath.lineTo(-1.0f * u, -1.0f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfDarkFurPaint)

        // Zježená lícna hrana
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(0.5f * u, 2.0f * u)
        wolfAccentPath.lineTo(9.5f * u, 1.5f * u)
        wolfAccentPath.lineTo(8.5f * u, 4.8f * u)
        wolfAccentPath.lineTo(2.5f * u, 10.2f * u)
        wolfAccentPath.lineTo(4.0f * u, 6.2f * u)
        wolfAccentPath.lineTo(-2.5f * u, 7.8f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfFlankFurPaint)

        // Krvavé fŕkance na pysku a brade (Krvavý tesák)
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(20.5f * u, 0.2f * u)
        wolfAccentPath.lineTo(26.5f * u, 1.6f * u)
        wolfAccentPath.lineTo(24.0f * u, 2.2f * u)
        wolfAccentPath.lineTo(19.0f * u, 2.2f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfBloodPaint)
        canvas.drawCircle(24.5f * u, (jawDropY + 2.0f) * u, 1.6f * u, wolfBloodPaint)

        // Obrys hlavy + rim-light
        canvas.drawPath(wolfPath, wolfOutlinePaint)
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(4.5f * u, -9.8f * u)
        wolfAccentPath.lineTo(13.5f * u, -8.2f * u)
        wolfAccentPath.lineTo(27.5f * u, -3.3f * u)
        canvas.drawPath(wolfAccentPath, wolfRimPaint)

        // Horné ďasno
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(13.0f * u, 0.9f * u)
        wolfAccentPath.lineTo(26.5f * u, 1.0f * u)
        wolfAccentPath.lineTo(25.5f * u, 2.4f * u)
        wolfAccentPath.lineTo(12.5f * u, 2.2f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfGumPaint)

        // Vrásky hnevu na ňufáku
        canvas.drawLine(17.5f * u, -3.8f * u, 21.0f * u, -2.0f * u, wolfWrinklePaint)
        canvas.drawLine(20.5f * u, -3.2f * u, 23.5f * u, -1.6f * u, wolfWrinklePaint)

        // Horné ostré tesáky
        drawFang(canvas, 23.8f * u, 1.8f * u, 26.6f * u, 1.9f * u, 25.0f * u, 8.2f * u)
        drawFang(canvas, 19.8f * u, 1.9f * u, 22.0f * u, 1.8f * u, 20.9f * u, 5.4f * u)
        drawFang(canvas, 16.0f * u, 1.8f * u, 18.2f * u, 1.9f * u, 17.0f * u, 4.9f * u)
        drawFang(canvas, 12.8f * u, 1.8f * u, 14.8f * u, 1.8f * u, 13.8f * u, 4.4f * u)

        // Zakrvavená špička hlavného očného tesáka
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(24.4f * u, 5.4f * u)
        wolfAccentPath.lineTo(25.6f * u, 5.4f * u)
        wolfAccentPath.lineTo(25.0f * u, 8.2f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfBloodPaint)

        // Čierny ostrý nos
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(26.3f * u, -3.5f * u)
        wolfAccentPath.lineTo(30.3f * u, -0.8f * u)
        wolfAccentPath.lineTo(27.7f * u, 1.6f * u)
        wolfAccentPath.lineTo(25.7f * u, -0.6f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfNosePaint)

        // Bližšie ucho s ostrým bojovým zásekom (natrhnuté ucho modelu Krvavý tesák)
        wolfPath.reset()
        wolfPath.moveTo(-1.5f * u, -6.5f * u)
        wolfPath.lineTo(-9.8f * u, -16.2f * u)
        wolfPath.lineTo(-2.5f * u, -13.2f * u)
        wolfPath.lineTo(-4.0f * u, -10.8f * u)
        wolfPath.lineTo(0.8f * u, -11.4f * u)
        wolfPath.lineTo(5.8f * u, -8.5f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfFarFurPaint)

        wolfAccentPath.reset()
        wolfAccentPath.moveTo(-0.5f * u, -7.8f * u)
        wolfAccentPath.lineTo(-7.2f * u, -14.2f * u)
        wolfAccentPath.lineTo(3.5f * u, -8.8f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfDarkFurPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // Žeravé oranžovo-červené predátorské oko pod zamračeným čelom (pri buffe žiari intenzívnejšie)
        val eyeGlowRadius = if (enemy.isHowlBuffActive || isHowling) 4.8f * u else 3.0f * u
        canvas.drawCircle(13.0f * u, -4.6f * u, eyeGlowRadius, wolfEyeGlowPaint)
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(9.2f * u, -6.2f * u)
        wolfAccentPath.lineTo(16.6f * u, -3.4f * u)
        wolfAccentPath.lineTo(14.8f * u, -2.0f * u)
        wolfAccentPath.lineTo(10.0f * u, -3.8f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfNosePaint)

        wolfAccentPath.reset()
        wolfAccentPath.moveTo(10.6f * u, -5.4f * u)
        wolfAccentPath.lineTo(15.4f * u, -3.6f * u)
        wolfAccentPath.lineTo(14.2f * u, -2.7f * u)
        wolfAccentPath.lineTo(11.0f * u, -4.0f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfEyeIrisPaint)
        canvas.drawCircle(13.2f * u, -4.0f * u, 0.72f * u, wolfNosePaint)

        // Výrazná bojová jazva cez oko a ňufák
        wolfScarPaint.strokeWidth = 1.45f * u
        canvas.drawLine(10.5f * u, -7.8f * u, 15.8f * u, -0.2f * u, wolfScarPaint)
        wolfScarPaint.strokeWidth = 0.95f * u
        canvas.drawLine(12.2f * u, -7.2f * u, 14.5f * u, -4.2f * u, wolfScarPaint)

        // Zvukové oblúky zavytia vychádzajúce zo zdvihnutej otvorenej papule
        if (isHowling) {
            val mouthOriginX = 27.5f * u
            val mouthOriginY = 3.0f * u
            for (i in 0..2) {
                val arcT = ((howlProgress * 1.45f - i * 0.22f) % 1f + 1f) % 1f
                val arcFade = (1f - arcT) * howlLift
                if (arcFade > 0.05f) {
                    val arcR = (9f + arcT * 28f) * u
                    howlWaveRect.set(
                        mouthOriginX - arcR * 0.35f,
                        mouthOriginY - arcR,
                        mouthOriginX + arcR * 1.35f,
                        mouthOriginY + arcR
                    )
                    howlWavePaint.strokeWidth = (2.8f * arcFade + 0.9f) * u
                    howlWavePaint.alpha = (235 * arcFade).toInt().coerceIn(0, 255)
                    canvas.drawArc(howlWaveRect, -48f, 96f, false, howlWavePaint)

                    howlWaveCorePaint.strokeWidth = (1.4f * arcFade + 0.5f) * u
                    howlWaveCorePaint.alpha = (210 * arcFade).toInt().coerceIn(0, 255)
                    canvas.drawArc(howlWaveRect, -34f, 68f, false, howlWaveCorePaint)
                }
            }
        }

        canvas.restore() // koniec hlavy
        canvas.restore() // koniec tela
        canvas.restore() // koniec transformácie bossa

        // HP bar a meno bossa nad hlavou (v svetových súradniciach bez preklopenia textu)
        drawBossHealthBar(canvas, enemy, u)
    }

    private fun drawFang(
        canvas: Canvas,
        x1: Float, y1: Float,
        x2: Float, y2: Float,
        tipX: Float, tipY: Float
    ) {
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(x1, y1)
        wolfAccentPath.lineTo(x2, y2)
        wolfAccentPath.lineTo(tipX, tipY)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfToothPaint)
        canvas.drawPath(wolfAccentPath, wolfOutlinePaint)
    }

    private fun drawWolfFrontLeg(
        canvas: Canvas,
        u: Float,
        shoulderX: Float,
        shoulderY: Float,
        phase: Float,
        moving: Boolean,
        idleReach: Float,
        upperPaint: Paint,
        lowerPaint: Paint
    ) {
        val reach = if (moving) sin(phase.toDouble()).toFloat() else idleReach
        val tuck = if (moving) maxOf(0f, cos(phase.toDouble()).toFloat()) else 0f

        val elbowX = shoulderX - 3.6f * u + reach * 7.8f * u
        val elbowY = shoulderY + 10.5f * u - tuck * 2.8f * u
        val wristX = elbowX + 2.2f * u + reach * 12.2f * u - tuck * 5.0f * u
        val wristY = elbowY + 11.2f * u - tuck * 5.6f * u
        val pawX = wristX + 4.0f * u + reach * 2.5f * u
        val pawY = wristY + 2.8f * u

        wolfLegPath.reset()
        wolfLegPath.moveTo(shoulderX - 5.4f * u, shoulderY - 2.0f * u)
        wolfLegPath.lineTo(shoulderX + 5.2f * u, shoulderY - 1.5f * u)
        wolfLegPath.lineTo(elbowX + 3.0f * u, elbowY)
        wolfLegPath.lineTo(elbowX - 5.2f * u, elbowY + 1.4f * u)
        wolfLegPath.lineTo(elbowX - 2.8f * u, elbowY - 0.5f * u)
        wolfLegPath.close()
        canvas.drawPath(wolfLegPath, upperPaint)
        canvas.drawPath(wolfLegPath, wolfOutlinePaint)

        wolfLegPath.reset()
        wolfLegPath.moveTo(elbowX - 2.6f * u, elbowY - 1.0f * u)
        wolfLegPath.lineTo(elbowX + 2.6f * u, elbowY - 1.0f * u)
        wolfLegPath.lineTo(wristX + 2.0f * u, wristY)
        wolfLegPath.lineTo(pawX + 2.8f * u, pawY)
        wolfLegPath.lineTo(wristX - 2.2f * u, pawY + 1.0f * u)
        wolfLegPath.lineTo(wristX - 2.0f * u, wristY)
        wolfLegPath.close()
        canvas.drawPath(wolfLegPath, lowerPaint)
        canvas.drawPath(wolfLegPath, wolfOutlinePaint)

        canvas.drawCircle(pawX + 0.6f * u, pawY + 0.3f * u, 2.3f * u, wolfDarkFurPaint)
        drawClaws(canvas, pawX + 2.2f * u, pawY + 0.2f * u, u)
    }

    private fun drawWolfHindLeg(
        canvas: Canvas,
        u: Float,
        hipX: Float,
        hipY: Float,
        phase: Float,
        moving: Boolean,
        idleReach: Float,
        upperPaint: Paint,
        lowerPaint: Paint
    ) {
        val reach = if (moving) sin(phase.toDouble()).toFloat() else idleReach
        val tuck = if (moving) maxOf(0f, cos(phase.toDouble()).toFloat()) else 0f

        val kneeX = hipX + 4.8f * u + reach * 8.5f * u
        val kneeY = hipY + 8.5f * u - tuck * 3.0f * u
        val hockX = kneeX - 9.0f * u + reach * 4.8f * u
        val hockY = kneeY + 8.2f * u - tuck * 3.8f * u
        val pawX = hockX + 4.2f * u + reach * 8.0f * u
        val pawY = hockY + 9.8f * u - tuck * 2.8f * u

        wolfLegPath.reset()
        wolfLegPath.moveTo(hipX - 6.4f * u, hipY - 3.5f * u)
        wolfLegPath.lineTo(hipX + 5.8f * u, hipY - 1.5f * u)
        wolfLegPath.lineTo(kneeX + 3.4f * u, kneeY + 0.5f * u)
        wolfLegPath.lineTo(hockX + 2.4f * u, hockY + 0.5f * u)
        wolfLegPath.lineTo(hockX - 4.8f * u, hockY - 0.8f * u)
        wolfLegPath.lineTo(hipX - 7.5f * u, hipY + 5.5f * u)
        wolfLegPath.close()
        canvas.drawPath(wolfLegPath, upperPaint)
        canvas.drawPath(wolfLegPath, wolfOutlinePaint)

        wolfLegPath.reset()
        wolfLegPath.moveTo(hockX - 2.1f * u, hockY - 1.0f * u)
        wolfLegPath.lineTo(hockX + 2.2f * u, hockY - 0.6f * u)
        wolfLegPath.lineTo(pawX + 2.8f * u, pawY)
        wolfLegPath.lineTo(pawX - 3.2f * u, pawY + 1.0f * u)
        wolfLegPath.close()
        canvas.drawPath(wolfLegPath, lowerPaint)
        canvas.drawPath(wolfLegPath, wolfOutlinePaint)

        drawClaws(canvas, pawX + 2.0f * u, pawY + 0.3f * u, u)
    }

    private fun drawClaws(canvas: Canvas, x: Float, y: Float, u: Float) {
        for (i in 0..2) {
            val ox = x + (i - 1) * 1.1f * u
            val oy = y + (i - 1) * 0.7f * u
            wolfAccentPath.reset()
            wolfAccentPath.moveTo(ox, oy - 0.7f * u)
            wolfAccentPath.lineTo(ox + 3.0f * u, oy + 1.2f * u)
            wolfAccentPath.lineTo(ox - 0.4f * u, oy + 0.9f * u)
            wolfAccentPath.close()
            canvas.drawPath(wolfAccentPath, wolfClawPaint)
            canvas.drawPath(wolfAccentPath, wolfOutlinePaint)
        }
        // Krvavé stopy na labách (Krvavý tesák)
        canvas.drawCircle(x + 1.2f * u, y + 0.6f * u, 1.3f * u, wolfBloodPaint)
    }

    private fun drawBossHealthBar(canvas: Canvas, enemy: Enemy, u: Float) {
        val barWidth = 74f * u
        val barHeight = 6.2f * u
        val barLeft = enemy.x - barWidth / 2f
        val barTop = enemy.y - 34f * u
        val cornerRadius = 2.5f * u

        hpBgRect.set(barLeft, barTop, barLeft + barWidth, barTop + barHeight)
        canvas.drawRoundRect(hpBgRect, cornerRadius, cornerRadius, hpBarBgPaint)

        val hpRatio = if (enemy.maxHp > 0) {
            (enemy.hp.toFloat() / enemy.maxHp.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        if (hpRatio > 0f) {
            hpFillRect.set(barLeft, barTop, barLeft + barWidth * hpRatio, barTop + barHeight)
            canvas.drawRoundRect(hpFillRect, cornerRadius, cornerRadius, hpBarFillPaint)
        }

        hpBarBorderPaint.strokeWidth = 1.2f * u
        canvas.drawRoundRect(hpBgRect, cornerRadius, cornerRadius, hpBarBorderPaint)

        bossLabelPaint.textSize = 9.0f * u
        val label = enemy.name.ifEmpty { AlphaWildWolfBoss.BOSS_NAME }
        canvas.drawText(label, enemy.x, barTop - 3.0f * u, bossLabelPaint)
    }

    /**
     * Vykreslí mäkkú červenú žiaru pulzujúcu zvnútra smerom von pod bossom (čistý radiálny gradient bez obvodov).
     */
    private fun drawInsideOutRagePulse(
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        baseRx: Float,
        baseRy: Float,
        timeSeconds: Float
    ) {
        // 1. Mäkký dýchajúci červený základ pod labami
        val breath = 0.88f + 0.12f * sin((timeSeconds * 5.2f).toDouble()).toFloat()
        canvas.save()
        canvas.translate(centerX, centerY)
        canvas.scale((baseRx * breath) / RAGE_GRADIENT_RADIUS, (baseRy * breath) / RAGE_GRADIENT_RADIUS)
        rageBaseGlowPaint.alpha = (180 + 45 * breath).toInt().coerceIn(0, 255)
        canvas.drawCircle(0f, 0f, RAGE_GRADIENT_RADIUS, rageBaseGlowPaint)
        canvas.restore()

        // 2. Dve plynulé červené vlny expandujúce zo stredu smerom von do stratena
        for (i in 0..1) {
            val phase = ((timeSeconds * 1.15f + i * 0.5f) % 1f + 1f) % 1f
            val scaleFactor = 0.22f + phase * 1.38f
            val fadeIn = (phase / 0.16f).coerceIn(0f, 1f)
            val fadeOut = (1f - phase) * (1f - phase)
            val alpha = (245f * fadeIn * fadeOut).toInt().coerceIn(0, 255)
            if (alpha > 4) {
                canvas.save()
                canvas.translate(centerX, centerY)
                canvas.scale(
                    (baseRx * scaleFactor) / RAGE_GRADIENT_RADIUS,
                    (baseRy * scaleFactor) / RAGE_GRADIENT_RADIUS
                )
                ragePulseWavePaint.alpha = alpha
                canvas.drawCircle(0f, 0f, RAGE_GRADIENT_RADIUS, ragePulseWavePaint)
                canvas.restore()
            }
        }

        // 3. Horúce pulzujúce jadro priamo v strede pod vlkom (zdroj pulzovania zvnútra)
        val corePulse = 0.5f + 0.5f * sin((timeSeconds * 7.2f).toDouble()).toFloat()
        val coreScale = 0.36f + corePulse * 0.26f
        canvas.save()
        canvas.translate(centerX, centerY)
        canvas.scale((baseRx * coreScale) / RAGE_GRADIENT_RADIUS, (baseRy * coreScale) / RAGE_GRADIENT_RADIUS)
        rageCoreGlowPaint.alpha = (145 + 95 * corePulse).toInt().coerceIn(0, 255)
        canvas.drawCircle(0f, 0f, RAGE_GRADIENT_RADIUS, rageCoreGlowPaint)
        canvas.restore()
    }

    companion object {
        private const val RAGE_GRADIENT_RADIUS = 100f
    }
}
