package com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dedikovaný 2D cel-shaded vektorový renderer pre bossa **Runarok** ([RunarokBoss]),
 * vychádzajúci z vizuálneho návrhu B1 (*Prastarý Runový Titán / Ancient Runestone Titan*):
 * - 2× zväčšený korunovaný žulový monolit (`#21262D`, `#525A66`, `#7E8794`) s machovými
 *   akcentmi (`#35522B`, `#4A6B3F`), tmavými kontúrami (`#0B0D10`), obrovským zafírovým jadrom
 *   (`#3B82F6` / `#DBEAFE`), orbitálnou runovou svätožiarou a 4 orbitujúcimi runovými obeliskmi.
 * - Špecializované vizuálne efekty a animácie pre všetky 3 schopnosti bossa:
 *   1. **Rotujúce runové lúče:** Dva protiľahlé modré energetické lúče (`340 px`) so žiarivým
 *      jadrom a praskajúcimi výbojmi otáčajúce sa okolo jadra bossa.
 *   2. **Seizmický kruh:** Vysoký náprah pästí s výstražným kruhom (`80 px`) a expandujúci
 *      energetický prstenec (`80 → 360 px`) s runovými značkami.
 *   3. **Runová mína:** Svietiaci kamenný znak s vyrytou runou, odpočtovým kruhom (`1.2 s`)
 *      a výbuchom s polomerom `100 px`.
 * - Nulová alokácia v render slučke (všetky `Paint`, `Path`, `RectF` a shadery sú predalokované).
 */
class RunarokBossRenderer {

    // Predalokované štetce (Ancient Runestone Titan B1 paleta)
    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0B0D10")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(135, 5, 9, 12)
        style = Paint.Style.FILL
    }
    private val stoneDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#21262D")
        style = Paint.Style.FILL
    }
    private val stoneMidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#525A66")
        style = Paint.Style.FILL
    }
    private val stoneHiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7E8794")
        style = Paint.Style.FILL
    }
    private val mossDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#35522B")
        style = Paint.Style.FILL
    }
    private val mossLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4A6B3F")
        style = Paint.Style.FILL
    }
    private val coreOuterFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3B82F6")
        style = Paint.Style.FILL
    }
    private val coreInnerFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DBEAFE")
        style = Paint.Style.FILL
    }
    private val coreWhiteFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.FILL
    }
    private val runeStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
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
    private val runeCoreStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EFF6FF")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val fxFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val fxStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    // Predalokované radiálne gradienty
    private val sapphireGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            GLOW_RADIUS,
            intArrayOf(
                Color.argb(220, 59, 130, 246),
                Color.argb(105, 59, 130, 246),
                Color.TRANSPARENT,
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
    }
    private val howlAuraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            GLOW_RADIUS,
            intArrayOf(
                Color.parseColor("#A6E61E1E"),
                Color.parseColor("#66C41C1C"),
                Color.parseColor("#228F1111"),
                Color.TRANSPARENT,
            ),
            floatArrayOf(0f, 0.45f, 0.78f, 1f),
            Shader.TileMode.CLAMP,
        )
    }

    // Predalokované cesty a obdĺžniky pre nulovú alokáciu
    private val path = Path()
    private val rect = RectF()

    /**
     * Vykreslí zemné efekty bossa (runový kruh, auru buffu a telegraf prípravy Seizmického kruhu).
     */
    fun drawGroundEffects(canvas: Canvas, boss: RunarokBoss, timeSec: Float, spriteSize: Float) {
        if (!boss.isAlive) return
        val s = (spriteSize * RunarokBoss.SIZE_MULTIPLIER) * 0.56f
        val ol = (s * 0.044f).coerceAtLeast(1.8f)
        val pulse = 0.93f + 0.09f * sin(timeSec * 3.0f)

        // 1. Zafírová boss aura + runový kruh na zemi s 12 runovými značkami (B1 Ancient Titan)
        val groundCy = boss.y + s * 0.56f
        val rx = s * 0.90f
        val ry = s * 0.28f

        if (boss.isHowlBuffActive) {
            val howlPulse = 0.88f + 0.14f * sin(timeSec * 5.8f)
            drawRadialGlow(canvas, howlAuraPaint, boss.x, groundCy, rx * 1.30f * howlPulse, ry * 1.45f * howlPulse, 235)
        } else {
            drawRadialGlow(canvas, sapphireGlowPaint, boss.x, groundCy, rx * 1.15f * pulse, ry * 1.25f * pulse, 150)
        }

        rect.set(boss.x - rx * 0.88f, groundCy - ry * 0.80f, boss.x + rx * 0.88f, groundCy + ry * 0.80f)
        canvas.drawOval(rect, shadowPaint)

        fxStrokePaint.color = Color.argb((175f * pulse).toInt().coerceIn(110, 230), 59, 130, 246)
        fxStrokePaint.strokeWidth = ol * 1.05f
        rect.set(boss.x - rx, groundCy - ry, boss.x + rx, groundCy + ry)
        canvas.drawOval(rect, fxStrokePaint)

        fxStrokePaint.color = Color.argb(120, 147, 197, 253)
        fxStrokePaint.strokeWidth = ol * 0.65f
        rect.set(boss.x - rx * 0.78f, groundCy - ry * 0.78f, boss.x + rx * 0.78f, groundCy + ry * 0.78f)
        canvas.drawOval(rect, fxStrokePaint)

        val tickRot = timeSec * 0.35f
        fxStrokePaint.color = Color.argb(190, 147, 197, 253)
        fxStrokePaint.strokeWidth = ol * 0.75f
        for (i in 0 until 12) {
            val angle = tickRot + (i.toFloat() / 12f) * (2f * PI.toFloat())
            val cosA = cos(angle)
            val sinA = sin(angle)
            canvas.drawLine(
                boss.x + cosA * rx * 0.80f,
                groundCy + sinA * ry * 0.80f,
                boss.x + cosA * rx * 0.99f,
                groundCy + sinA * ry * 0.99f,
                fxStrokePaint,
            )
        }

        // 2. Výstražný telegraf pred úderom Seizmického kruhu (polomer 80 px)
        if (boss.isPreparingSeismicRing) {
            val progress = boss.seismicWindupProgress
            val warnR = boss.seismicRingStartRadius
            fxFillPaint.color = Color.argb((25 + 60 * progress).toInt().coerceIn(0, 95), 59, 130, 246)
            canvas.drawCircle(boss.x, boss.y, warnR, fxFillPaint)
            fxStrokePaint.color = Color.argb((130 + 115 * progress).toInt().coerceIn(0, 245), 147, 197, 253)
            fxStrokePaint.strokeWidth = (3.5f + 3.0f * progress) * (spriteSize / 110f).coerceAtLeast(0.6f)
            canvas.drawCircle(boss.x, boss.y, warnR * (0.55f + 0.45f * progress), fxStrokePaint)
        }
    }

    /**
     * Vykreslí expandujúci prstenec energie zo schopnosti **Seizmický kruh** (`80 → 360 px`).
     */
    fun drawSeismicRingWave(canvas: Canvas, wave: SeismicRingWave, timeSec: Float) {
        if (!wave.isActive) return
        val p = wave.progress
        val fade = (1f - p * 0.72f).coerceIn(0.15f, 1f)
        val r = wave.currentRadius

        // Vonkajší žiarivý pás prstenca
        fxStrokePaint.color = Color.argb((110 * fade).toInt().coerceIn(0, 255), 59, 130, 246)
        fxStrokePaint.strokeWidth = wave.ringHalfWidth * 2.0f
        canvas.drawCircle(wave.x, wave.y, r, fxStrokePaint)

        // Hlavný sýtomodrý energetický prstenec
        fxStrokePaint.color = Color.argb((220 * fade).toInt().coerceIn(0, 255), 96, 165, 250)
        fxStrokePaint.strokeWidth = wave.ringHalfWidth * 0.95f
        canvas.drawCircle(wave.x, wave.y, r, fxStrokePaint)

        // Jasná bielo-modrá čelná hrana vlny
        fxStrokePaint.color = Color.argb((245 * fade).toInt().coerceIn(0, 255), 239, 246, 255)
        fxStrokePaint.strokeWidth = 4.2f
        canvas.drawCircle(wave.x, wave.y, r + wave.ringHalfWidth * 0.35f, fxStrokePaint)

        // 12 radiálnych seizmických lúčov po obvode prstenca
        fxStrokePaint.color = Color.argb((195 * fade).toInt().coerceIn(0, 255), 147, 197, 253)
        fxStrokePaint.strokeWidth = 3.2f
        val spin = timeSec * 1.1f
        for (i in 0 until 12) {
            val angle = spin + (i * (2.0 * PI / 12.0)).toFloat()
            val c = cos(angle)
            val sn = sin(angle)
            val inner = (r - wave.ringHalfWidth * 0.75f).coerceAtLeast(10f)
            val outer = r + wave.ringHalfWidth * 0.75f
            canvas.drawLine(wave.x + c * inner, wave.y + sn * inner, wave.x + c * outer, wave.y + sn * outer, fxStrokePaint)
        }
    }

    /**
     * Vykreslí položenú **Runovú mínu** (svietiaci kamenný znak + odpočtový kruh `100 px` + efekt výbuchu).
     */
    fun drawRunestoneMine(canvas: Canvas, mine: RunestoneMine, timeSec: Float) {
        if (!mine.isActive) return

        if (!mine.hasExploded) {
            val p = mine.fuseProgress
            val pulse = 0.85f + 0.15f * sin(timeSec * (8f + p * 14f))

            // 1. Výstražný kruh dosahu výbuchu (polomer 100 px)
            fxFillPaint.color = Color.argb((24 + (62 * p)).toInt().coerceIn(0, 110), 59, 130, 246)
            canvas.drawCircle(mine.x, mine.y, mine.explosionRadius, fxFillPaint)

            // Napĺňajúci sa vnútorný odpočtový kruh podľa fuseProgress (0..10.0 s)
            fxFillPaint.color = Color.argb((30 + (65 * p)).toInt().coerceIn(0, 120), 147, 197, 253)
            canvas.drawCircle(mine.x, mine.y, mine.explosionRadius * p, fxFillPaint)

            fxStrokePaint.color = Color.argb((150 + (100 * p)).toInt().coerceIn(0, 255), 147, 197, 253)
            fxStrokePaint.strokeWidth = 3.0f + 2.0f * p
            canvas.drawCircle(mine.x, mine.y, mine.explosionRadius, fxStrokePaint)

            // 2. Stredový kamenný runový znak (trigger zóna na stúpenie)
            val stoneR = mine.triggerRadius * 0.88f
            drawRadialGlow(canvas, sapphireGlowPaint, mine.x, mine.y, stoneR * 1.45f * pulse, stoneR * 1.45f * pulse, 190)

            path.reset()
            for (i in 0 until 8) {
                val angle = (i * (2.0 * PI / 8.0) + PI / 8.0).toFloat()
                val px = mine.x + cos(angle) * stoneR
                val py = mine.y + sin(angle) * stoneR
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            canvas.drawPath(path, stoneDarkPaint)
            outlinePaint.strokeWidth = 3.0f
            canvas.drawPath(path, outlinePaint)

            // Vnútorný vyvýšený kameň
            path.reset()
            for (i in 0 until 8) {
                val angle = (i * (2.0 * PI / 8.0) + PI / 8.0).toFloat()
                val px = mine.x + cos(angle) * stoneR * 0.72f
                val py = mine.y + sin(angle) * stoneR * 0.72f
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            canvas.drawPath(path, stoneMidPaint)

            // Vyrytá žiariaca runa Algiz v strede kameňa
            val runeScale = stoneR * 0.50f
            runeBrightStrokePaint.strokeWidth = 4.2f
            canvas.drawLine(mine.x, mine.y - runeScale, mine.x, mine.y + runeScale, runeBrightStrokePaint)
            canvas.drawLine(mine.x, mine.y, mine.x - runeScale * 0.75f, mine.y - runeScale * 0.75f, runeBrightStrokePaint)
            canvas.drawLine(mine.x, mine.y, mine.x + runeScale * 0.75f, mine.y - runeScale * 0.75f, runeBrightStrokePaint)

            runeCoreStrokePaint.strokeWidth = 1.9f
            canvas.drawLine(mine.x, mine.y - runeScale, mine.x, mine.y + runeScale, runeCoreStrokePaint)
            canvas.drawLine(mine.x, mine.y, mine.x - runeScale * 0.75f, mine.y - runeScale * 0.75f, runeCoreStrokePaint)
            canvas.drawLine(mine.x, mine.y, mine.x + runeScale * 0.75f, mine.y - runeScale * 0.75f, runeCoreStrokePaint)
        } else {
            // Efekt runovej explózie (polomer 100 px)
            val ep = mine.explosionProgress
            val fade = (1f - ep).coerceIn(0f, 1f)
            val blastR = mine.explosionRadius * (0.72f + 0.36f * ep)

            drawRadialGlow(canvas, sapphireGlowPaint, mine.x, mine.y, blastR * 1.15f, blastR * 1.15f, (240 * fade).toInt())

            fxFillPaint.color = Color.argb((175 * fade).toInt().coerceIn(0, 255), 59, 130, 246)
            canvas.drawCircle(mine.x, mine.y, blastR * 0.88f, fxFillPaint)

            fxFillPaint.color = Color.argb((215 * fade * fade).toInt().coerceIn(0, 255), 239, 246, 255)
            canvas.drawCircle(mine.x, mine.y, blastR * 0.45f, fxFillPaint)

            fxStrokePaint.color = Color.argb((240 * fade).toInt().coerceIn(0, 255), 219, 234, 254)
            fxStrokePaint.strokeWidth = 6.5f * fade + 1.5f
            canvas.drawCircle(mine.x, mine.y, blastR, fxStrokePaint)

            // Odletujúce runové lúče a kamenné úlomky
            fxStrokePaint.color = Color.argb((220 * fade).toInt().coerceIn(0, 255), 147, 197, 253)
            fxStrokePaint.strokeWidth = 3.8f * fade + 1.0f
            for (i in 0 until 8) {
                val angle = (i * (2.0 * PI / 8.0)).toFloat()
                val c = cos(angle)
                val sn = sin(angle)
                canvas.drawLine(
                    mine.x + c * blastR * 0.25f,
                    mine.y + sn * blastR * 0.25f,
                    mine.x + c * blastR * 1.05f,
                    mine.y + sn * blastR * 1.05f,
                    fxStrokePaint,
                )
            }
        }
    }

    /**
     * Vykreslí 2 protiľahlé rotujúce modré energetické lúče (`dĺžka 340 px`) nad bojiskom.
     */
    fun drawRotatingBeams(canvas: Canvas, boss: RunarokBoss, timeSec: Float) {
        if (!boss.isAlive || !boss.isChannelingBeams) return

        val dirX = cos(boss.beamAngleRad)
        val dirY = sin(boss.beamAngleRad)
        val len = boss.rotatingBeamsLength
        val pulse = 0.88f + 0.16f * sin(timeSec * 22f)

        val x1 = boss.x - dirX * len
        val y1 = boss.y - dirY * len
        val x2 = boss.x + dirX * len
        val y2 = boss.y + dirY * len

        // 1. Široká vonkajšia zafírová žiara oboch lúčov
        fxStrokePaint.color = Color.argb(105, 59, 130, 246)
        fxStrokePaint.strokeWidth = boss.rotatingBeamsHalfWidth * 2.5f * pulse
        canvas.drawLine(x1, y1, x2, y2, fxStrokePaint)

        // 2. Sýty elektrický modrý prúd energie
        fxStrokePaint.color = Color.argb(220, 96, 165, 250)
        fxStrokePaint.strokeWidth = boss.rotatingBeamsHalfWidth * 1.35f * pulse
        canvas.drawLine(x1, y1, x2, y2, fxStrokePaint)

        // 3. Bielo-modré horúce jadro lúčov
        fxStrokePaint.color = Color.argb(250, 239, 246, 255)
        fxStrokePaint.strokeWidth = boss.rotatingBeamsHalfWidth * 0.55f
        canvas.drawLine(x1, y1, x2, y2, fxStrokePaint)

        // 4. Stredový ohniskový záblesk a koncové energetické uzly v dĺžke 340 px
        drawRadialGlow(canvas, sapphireGlowPaint, boss.x, boss.y, 44f * pulse, 44f * pulse, 235)
        drawRadialGlow(canvas, sapphireGlowPaint, x1, y1, 30f * pulse, 30f * pulse, 225)
        drawRadialGlow(canvas, sapphireGlowPaint, x2, y2, 30f * pulse, 30f * pulse, 225)

        canvas.drawCircle(x1, y1, 8.5f * pulse, coreWhiteFillPaint)
        canvas.drawCircle(x2, y2, 8.5f * pulse, coreWhiteFillPaint)
    }

    /**
     * Vykreslí samotné telo bossa **Runarok** (B1 *Ancient Runestone Titan*).
     */
    fun drawRunarokBoss(canvas: Canvas, enemy: Enemy, spriteSize: Float, timeSec: Float) {
        val boss = enemy as? RunarokBoss
        val bossScale = spriteSize * RunarokBoss.SIZE_MULTIPLIER
        val s = bossScale * 0.56f
        val ol = (s * 0.044f).coerceAtLeast(1.8f)

        val t = enemy.animTime
        val moving = enemy.isMoving
        val hoverY = sin(t * 1.1f) * (if (moving) 0.045f else 0.030f) * s
        val headHoverY = sin(t * 1.1f - 0.5f) * 0.036f * s
        val stride = if (moving) sin(t * 1.05f) else 0f
        val pulse = 0.88f + 0.14f * sin(timeSec * 3.2f)

        val isBeams = boss?.isChannelingBeams == true
        val isSeismicPrep = boss?.isPreparingSeismicRing == true
        val isSeismicRecover = boss?.isRecoveringSeismicRing == true
        val isMineCast = boss?.isCastingRuneMine == true

        val fistLiftY = if (boss != null) {
            when {
                isSeismicPrep -> -boss.seismicWindupProgress * s * 0.34f
                isSeismicRecover -> (1f - boss.seismicRecoveryProgress) * s * 0.24f
                isBeams -> -s * 0.12f
                isMineCast -> -boss.runeMineCastProgress * s * 0.14f
                else -> 0f
            }
        } else {
            0f
        }
        val fistSpreadX = when {
            isBeams -> s * 0.12f
            isSeismicPrep -> s * 0.06f
            else -> 0f
        }

        canvas.save()
        canvas.translate(enemy.x, enemy.y)
        if (!enemy.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        // 1. Zadná orbitálna runová svätožiara (B1 Ancient Titan)
        runeStrokePaint.color = Color.argb(if (isBeams) 225 else 145, 59, 130, 246)
        runeStrokePaint.strokeWidth = ol * (if (isBeams) 1.35f else 1.0f)
        canvas.drawCircle(0f, -s * 0.04f + hoverY * 0.5f, s * 0.72f * (if (isBeams) 1.04f else 1.0f), runeStrokePaint)

        // 2. Energetické lúče spájajúce trup s levitujúcimi päsťami a plecnicami
        runeStrokePaint.color = Color.argb(175, 59, 130, 246)
        runeStrokePaint.strokeWidth = ol * 1.1f
        canvas.drawLine(-s * 0.68f - fistSpreadX, s * 0.16f + fistLiftY, s * 0.68f + fistSpreadX, s * 0.16f + fistLiftY, runeStrokePaint)
        canvas.drawLine(-s * 0.50f, -s * 0.26f + hoverY, s * 0.50f, -s * 0.26f + hoverY, runeStrokePaint)

        // 3. Spodný levitujúci podstavec / panvový monolit
        val hipY = hoverY * 0.55f
        path.reset()
        path.moveTo(-s * 0.28f, s * 0.24f + hipY)
        path.lineTo(s * 0.28f, s * 0.24f + hipY)
        path.lineTo(s * 0.18f, s * 0.54f + hipY)
        path.lineTo(0f, s * 0.62f + hipY)
        path.lineTo(-s * 0.18f, s * 0.54f + hipY)
        path.close()
        canvas.drawPath(path, stoneDarkPaint)
        outlinePaint.strokeWidth = ol
        canvas.drawPath(path, outlinePaint)

        // 4. Masívny hlavný trup monolitu + mach + praskliny + zafírové jadro
        canvas.save()
        canvas.translate(0f, hoverY)
        canvas.rotate(stride * 2.0f)
        drawTorsoMonolith(canvas, s, ol, pulse, isBeams)
        canvas.restore()

        // 5. Kolosálne levitujúce plecnice a ťažké kovadlinové päste (ľavá a pravá)
        drawBossArm(canvas, s, ol, hoverY, stride, fistLiftY, fistSpreadX, -1f)
        drawBossArm(canvas, s, ol, hoverY, stride, fistLiftY, fistSpreadX, 1f)

        // 6. Korunovaná monolitická hlava so svietiacimi očami
        drawBossHeadstone(canvas, s, ol, headHoverY, pulse)

        // 7. 4 orbitujúce mini runové obelisky
        drawOrbitingObelisks(canvas, s, ol, timeSec, isBeams)

        canvas.restore()
    }

    private fun drawTorsoMonolith(canvas: Canvas, s: Float, ol: Float, pulse: Float, isBeams: Boolean) {
        // Hlavný tvar monolitu
        path.reset()
        path.moveTo(-s * 0.36f, -s * 0.34f)
        path.lineTo(s * 0.36f, -s * 0.34f)
        path.lineTo(s * 0.44f, s * 0.04f)
        path.lineTo(s * 0.26f, s * 0.28f)
        path.lineTo(-s * 0.26f, s * 0.28f)
        path.lineTo(-s * 0.44f, s * 0.04f)
        path.close()
        canvas.drawPath(path, stoneMidPaint)

        // Horná svetlá cel-shaded fazeta
        path.reset()
        path.moveTo(-s * 0.34f, -s * 0.32f)
        path.lineTo(s * 0.34f, -s * 0.32f)
        path.lineTo(s * 0.22f, -s * 0.16f)
        path.lineTo(-s * 0.22f, -s * 0.16f)
        path.close()
        canvas.drawPath(path, stoneHiPaint)

        // Machové akcenty na ramenách trupu (Ancient Titan paleta #4A6B3F)
        drawMossPatch(canvas, -s * 0.24f, -s * 0.32f, s * 0.11f, s * 0.055f, ol * 0.55f)
        drawMossPatch(canvas, s * 0.22f, -s * 0.30f, s * 0.095f, s * 0.050f, ol * 0.55f)

        // Kontúra trupu
        path.reset()
        path.moveTo(-s * 0.36f, -s * 0.34f)
        path.lineTo(s * 0.36f, -s * 0.34f)
        path.lineTo(s * 0.44f, s * 0.04f)
        path.lineTo(s * 0.26f, s * 0.28f)
        path.lineTo(-s * 0.26f, s * 0.28f)
        path.lineTo(-s * 0.44f, s * 0.04f)
        path.close()
        outlinePaint.strokeWidth = ol * 1.05f
        canvas.drawPath(path, outlinePaint)

        // Modré runové praskliny vychádzajúce zo srdca monolitu
        runeStrokePaint.color = Color.parseColor("#3B82F6")
        runeStrokePaint.strokeWidth = ol * 0.72f
        canvas.drawLine(-s * 0.28f, -s * 0.20f, -s * 0.12f, -s * 0.04f, runeStrokePaint)
        canvas.drawLine(s * 0.28f, -s * 0.20f, s * 0.12f, -s * 0.04f, runeStrokePaint)
        canvas.drawLine(-s * 0.22f, s * 0.18f, -s * 0.08f, s * 0.06f, runeStrokePaint)
        canvas.drawLine(s * 0.22f, s * 0.18f, s * 0.08f, s * 0.06f, runeStrokePaint)

        // Masívne zafírové boss jadro v hrudi
        val coreGlowR = s * 0.34f * pulse * (if (isBeams) 1.25f else 1.0f)
        drawRadialGlow(canvas, sapphireGlowPaint, 0f, -s * 0.02f, coreGlowR, coreGlowR, if (isBeams) 245 else 195)

        path.reset()
        path.moveTo(0f, -s * 0.20f)
        path.lineTo(s * 0.15f, -s * 0.02f)
        path.lineTo(0f, s * 0.16f)
        path.lineTo(-s * 0.15f, -s * 0.02f)
        path.close()
        canvas.drawPath(path, coreOuterFillPaint)
        canvas.drawCircle(0f, -s * 0.02f, s * 0.075f * pulse, coreInnerFillPaint)
        outlinePaint.strokeWidth = ol * 0.85f
        canvas.drawPath(path, outlinePaint)
    }

    private fun drawBossArm(
        canvas: Canvas,
        s: Float,
        ol: Float,
        hoverY: Float,
        stride: Float,
        fistLiftY: Float,
        fistSpreadX: Float,
        dir: Float,
    ) {
        // Obrovská levitujúca plecnica
        val sx = dir * s * 0.56f
        val sy = -s * 0.24f + hoverY * 0.7f + dir * stride * s * 0.025f + fistLiftY * 0.35f
        path.reset()
        path.moveTo(sx - dir * s * 0.16f, sy - s * 0.14f)
        path.lineTo(sx + dir * s * 0.18f, sy - s * 0.24f)
        path.lineTo(sx + dir * s * 0.24f, sy + s * 0.10f)
        path.lineTo(sx - dir * s * 0.10f, sy + s * 0.16f)
        path.close()
        canvas.drawPath(path, stoneMidPaint)
        outlinePaint.strokeWidth = ol
        canvas.drawPath(path, outlinePaint)

        // Žiariaca runa na plecnici
        runeStrokePaint.color = Color.parseColor("#3B82F6")
        runeStrokePaint.strokeWidth = ol * 0.85f
        canvas.drawLine(sx - dir * s * 0.04f, sy - s * 0.10f, sx + dir * s * 0.12f, sy + s * 0.04f, runeStrokePaint)

        // Ťažká levitujúca kovadlinová päsť bossa
        val fx = dir * (s * 0.70f + fistSpreadX)
        val fy = s * 0.20f + hoverY * 0.45f - dir * stride * s * 0.035f + fistLiftY
        path.reset()
        path.moveTo(fx - s * 0.15f, fy - s * 0.14f)
        path.lineTo(fx + s * 0.15f, fy - s * 0.14f)
        path.lineTo(fx + s * 0.18f, fy + s * 0.12f)
        path.lineTo(fx, fy + s * 0.22f)
        path.lineTo(fx - s * 0.18f, fy + s * 0.12f)
        path.close()
        canvas.drawPath(path, stoneDarkPaint)
        outlinePaint.strokeWidth = ol
        canvas.drawPath(path, outlinePaint)

        // Žiariace runové hánky
        canvas.drawCircle(fx, fy + s * 0.04f, s * 0.055f, coreOuterFillPaint)
        canvas.drawCircle(fx, fy + s * 0.04f, s * 0.025f, coreInnerFillPaint)
    }

    private fun drawBossHeadstone(canvas: Canvas, s: Float, ol: Float, headHoverY: Float, pulse: Float) {
        val hy = -s * 0.50f + headHoverY
        path.reset()
        path.moveTo(-s * 0.19f, hy + s * 0.14f)
        path.lineTo(-s * 0.22f, hy - s * 0.10f)
        path.lineTo(0f, hy - s * 0.24f)
        path.lineTo(s * 0.22f, hy - s * 0.10f)
        path.lineTo(s * 0.19f, hy + s * 0.14f)
        path.close()
        canvas.drawPath(path, stoneMidPaint)
        outlinePaint.strokeWidth = ol
        canvas.drawPath(path, outlinePaint)

        // Žiariace oči bossa
        drawRadialGlow(canvas, sapphireGlowPaint, 0f, hy - s * 0.02f, s * 0.18f * pulse, s * 0.18f * pulse, 185)
        canvas.drawRect(-s * 0.12f, hy - s * 0.04f, -s * 0.03f, hy + s * 0.02f, coreInnerFillPaint)
        canvas.drawRect(s * 0.03f, hy - s * 0.04f, s * 0.12f, hy + s * 0.02f, coreInnerFillPaint)

        // Trojhrotá kamenná runová koruna (B1 Ancient Titan)
        path.reset()
        path.moveTo(-s * 0.22f, hy - s * 0.12f)
        path.lineTo(-s * 0.28f, hy - s * 0.36f)
        path.lineTo(-s * 0.10f, hy - s * 0.22f)
        path.lineTo(0f, hy - s * 0.42f)
        path.lineTo(s * 0.10f, hy - s * 0.22f)
        path.lineTo(s * 0.28f, hy - s * 0.36f)
        path.lineTo(s * 0.22f, hy - s * 0.12f)
        path.close()
        canvas.drawPath(path, stoneHiPaint)
        outlinePaint.strokeWidth = ol * 0.9f
        canvas.drawPath(path, outlinePaint)
    }

    private fun drawOrbitingObelisks(canvas: Canvas, s: Float, ol: Float, timeSec: Float, isBeams: Boolean) {
        val bobSpeed = if (isBeams) 4.2f else 1.8f
        val orbitShift = if (isBeams) 0.06f else 0.03f
        for (i in 0 until 4) {
            val baseX = OBELISK_SPOTS_X[i]
            val baseY = OBELISK_SPOTS_Y[i]
            val phase = i * 1.57f
            val px = (baseX + cos(timeSec * bobSpeed + phase) * orbitShift) * s
            val py = (baseY + sin(timeSec * bobSpeed + phase) * orbitShift) * s

            path.reset()
            path.moveTo(px, py - s * 0.14f)
            path.lineTo(px + s * 0.07f, py - s * 0.03f)
            path.lineTo(px + s * 0.05f, py + s * 0.11f)
            path.lineTo(px - s * 0.05f, py + s * 0.11f)
            path.lineTo(px - s * 0.07f, py - s * 0.03f)
            path.close()
            canvas.drawPath(path, stoneDarkPaint)
            outlinePaint.strokeWidth = ol * 0.75f
            canvas.drawPath(path, outlinePaint)
            canvas.drawCircle(px, py, s * 0.032f, coreOuterFillPaint)
            canvas.drawCircle(px, py, s * 0.014f, coreInnerFillPaint)
        }
    }

    private fun drawMossPatch(canvas: Canvas, cx: Float, cy: Float, rx: Float, ry: Float, outlineW: Float) {
        rect.set(cx - rx, cy - ry, cx + rx, cy + ry)
        canvas.drawOval(rect, mossDarkPaint)
        rect.set(cx - rx * 0.75f, cy - ry * 0.85f, cx + rx * 0.55f, cy + ry * 0.35f)
        canvas.drawOval(rect, mossLightPaint)
        rect.set(cx - rx, cy - ry, cx + rx, cy + ry)
        outlinePaint.strokeWidth = outlineW
        canvas.drawOval(rect, outlinePaint)
    }

    private fun drawRadialGlow(
        canvas: Canvas,
        paint: Paint,
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        alpha: Int,
    ) {
        if (rx <= 0.5f || ry <= 0.5f) return
        paint.alpha = alpha.coerceIn(0, 255)
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(rx / GLOW_RADIUS, ry / GLOW_RADIUS)
        canvas.drawCircle(0f, 0f, GLOW_RADIUS, paint)
        canvas.restore()
    }

    companion object {
        private const val GLOW_RADIUS = 100f
        private val OBELISK_SPOTS_X = floatArrayOf(-0.84f, 0.84f, -0.58f, 0.58f)
        private val OBELISK_SPOTS_Y = floatArrayOf(-0.34f, -0.34f, 0.56f, 0.56f)
    }
}
