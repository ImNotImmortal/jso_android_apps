package com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadhuntsmanboss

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
 * 2D cel-shaded vektorový vykresľovač pre bossa **Dread Huntsman** ([DreadHuntsmanBoss])
 * založený na vizuálnom boss návrhu B1 (*Kostný Lovec / Dread Huntsman*).
 *
 * - 2× veľkosť oproti klasickému Draugr Lukostrelcovi, rozvetvené jelenie parohy a zlatá korunka,
 *   zotletý tmavozelený plášť so zlatým lemom a sponou, kostený ramenný chránič, veľký tulec,
 *   masívny rohový luk s trofejnou lebkou a animáciami všetkých 3 útokov:
 *   1. **Prekliaty šíp** (`0.45 s` natiahnutie 1 šípu).
 *   2. **Vejárová salva** (3 šípy v `30°` rozptyle + jemný výstražný vejárový telegraf na zemi).
 *   3. **Dážď kostných šípov** (zdvihnutie luku k oblohe, `110 px` výstražný kruh na zemi s `1.0 s`
 *      odpočtom a salva padajúcich kostných šípov).
 * - Nulová alokácia v render slučke (všetky `Paint`, `Path`, `RectF` a `RadialGradient` sú predalokované).
 */
class DreadHuntsmanBossRenderer {

    // --- Paleta B1: Dread Huntsman ---
    private val outlineColor = Color.parseColor("#0F1514")
    private val boneBase = Color.parseColor("#DCD8C8")
    private val boneShadow = Color.parseColor("#9E9A87")
    private val boneHighlight = Color.parseColor("#F5F2E6")
    private val cloakBase = Color.parseColor("#394D3B")
    private val cloakShadow = Color.parseColor("#1D291F")
    private val cloakLight = Color.parseColor("#5D7860")
    private val hoodInner = Color.parseColor("#0F1616")
    private val leatherBase = Color.parseColor("#5C3D24")
    private val leatherDark = Color.parseColor("#362213")
    private val goldTrim = Color.parseColor("#D99A2B")
    private val goldHighlight = Color.parseColor("#F8D77E")
    private val bowBase = Color.parseColor("#D4CBB4")
    private val bowWrap = Color.parseColor("#8C5E1A")
    private val stringColor = Color.parseColor("#BAE6FD")
    private val arrowShaft = Color.parseColor("#E0DCCB")
    private val arrowTipGlow = Color.parseColor("#38BDF8")
    private val arrowTipCore = Color.parseColor("#F0F9FF")
    private val fletchingColor = Color.parseColor("#4B634E")

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#77060A0E")
        style = Paint.Style.FILL
    }
    private val bossAuraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            1f,
            intArrayOf(
                Color.argb(120, 14, 165, 233),
                Color.argb(46, 14, 165, 233),
                Color.TRANSPARENT,
            ),
            floatArrayOf(0f, 0.58f, 1f),
            Shader.TileMode.CLAMP,
        )
    }
    private val howlAuraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            1f,
            intArrayOf(
                Color.argb(165, 255, 40, 40),
                Color.argb(85, 210, 24, 24),
                Color.TRANSPARENT,
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
    }
    private val blueGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            1f,
            intArrayOf(
                Color.parseColor("#F0F9FF"),
                Color.argb(215, 56, 189, 248),
                Color.TRANSPARENT,
            ),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP,
        )
    }
    private val rainFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val rainStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val path = Path()
    private val rect = RectF()
    private val arcRect = RectF()

    /**
     * Vykreslí zemné efekty bossa (azúrová aura, prípadná červená aura buffu a jemné mieriace línie vejárovej salvy).
     */
    fun drawGroundEffects(canvas: Canvas, boss: DreadHuntsmanBoss, timeSec: Float, spriteSize: Float) {
        if (!boss.isAlive) return
        val s = (spriteSize * DreadHuntsmanBoss.SIZE_MULTIPLIER) * 0.0094f

        // 1. Azúrová aura bossa na zemi
        val pulse = 0.92f + 0.08f * sin((timeSec * 3.2f))
        canvas.save()
        canvas.translate(boss.x, boss.y + 34f * s)
        canvas.scale(66f * s * pulse, 22f * s * pulse)
        canvas.drawCircle(0f, 0f, 1f, bossAuraPaint)
        canvas.restore()

        // 2. Červená pulzujúca aura pri buffe zo zavytia Alfa Wild Wolf bossa
        if (boss.isHowlBuffActive) {
            val howlPulse = 0.85f + 0.15f * sin((timeSec * 6.0f))
            canvas.save()
            canvas.translate(boss.x, boss.y + 34f * s)
            canvas.scale(76f * s * howlPulse, 26f * s * howlPulse)
            howlAuraPaint.alpha = (180 + (60 * howlPulse).toInt()).coerceIn(0, 255)
            canvas.drawCircle(0f, 0f, 1f, howlAuraPaint)
            canvas.restore()
        }

        // 3. Výstražný telegraf 30° vejárovej salvy počas natiahnutia tetivy
        if (boss.isDrawingFanVolley) {
            val progress = boss.currentAttackProgress
            val baseAngle = atan2(boss.aimDirY, boss.aimDirX)
            val halfSpreadRad = ((boss.fanVolleySpreadDeg * 0.5f) * PI / 180.0).toFloat()
            val startDist = boss.radius * 0.7f
            val lineLen = (150f + progress * 170f) * (spriteSize / 110f).coerceAtLeast(0.55f)
            val alpha = (55 + (145 * progress).toInt()).coerceIn(0, 210)

            rainStrokePaint.color = Color.argb(alpha, 56, 189, 248)
            rainStrokePaint.strokeWidth = (2.6f + progress * 1.8f) * (spriteSize / 110f).coerceAtLeast(0.6f)
            val angles = floatArrayOf(baseAngle - halfSpreadRad, baseAngle, baseAngle + halfSpreadRad)
            for (angle in angles) {
                val dx = cos(angle)
                val dy = sin(angle)
                canvas.drawLine(
                    boss.x + dx * startDist,
                    boss.y + dy * startDist,
                    boss.x + dx * (startDist + lineLen),
                    boss.y + dy * (startDist + lineLen),
                    rainStrokePaint,
                )
            }
        }
    }

    /**
     * Vykreslí telo bossa **Dread Huntsman** (2× veľkosť, model B1 *Kostný Lovec*).
     */
    fun drawDreadHuntsmanBoss(canvas: Canvas, enemy: Enemy, spriteSize: Float, timeSec: Float) {
        val boss = enemy as? DreadHuntsmanBoss
        val phase = enemy.animTime
        val isMoving = enemy.isMoving
        val activeAttack = boss?.activeAttack ?: DreadHuntsmanAttackType.NONE
        val progress = boss?.currentAttackProgress ?: 0f
        val postShot = (boss?.postShotRecoilTimer ?: 0f) > 0f

        val bossSpriteSize = spriteSize * DreadHuntsmanBoss.SIZE_MULTIPLIER
        val s = bossSpriteSize * 0.0094f
        val outlineW = (2.45f * s).coerceAtLeast(1.4f)

        val stride = if (isMoving) sin(phase) else 0f
        val bobY = if (isMoving) -abs(cos(phase)) * 3.0f * s else sin((phase * 0.85f)) * 1.2f * s
        val cloakFlutter = sin(((phase * 1.15f) + 0.5f)) * (if (isMoving) 4.8f else 2.2f) * s

        canvas.save()
        canvas.translate(enemy.x, enemy.y)

        // 1. Tieň na zemi
        rect.set(-48f * s, 26f * s, 52f * s, 44f * s)
        canvas.drawOval(rect, shadowPaint)

        // Zrkadlenie podľa smeru pohľadu na hráča
        if (!enemy.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        canvas.translate(0f, bobY)

        // 2. Kráľovský potrhaný plášť so zlatým lemom + veľký tulec
        drawTatteredCloak(canvas, s, outlineW, cloakFlutter)
        drawBackQuiver(canvas, s, outlineW)

        // 3. Kostlivé nohy bossa
        drawSkeletalLegs(canvas, s, outlineW, stride)

        // 4. Trup bossa (hrudný kôš, opasok, golier, kostený chránič ramena a zlatá spona)
        drawSkeletalTorso(canvas, s, outlineW)
        drawBossShoulders(canvas, s, outlineW)

        // Výpočet natiahnutia tetivy a náklonu luku podľa aktívneho kúzla
        val isDrawing = activeAttack != DreadHuntsmanAttackType.NONE
        val effectivePull = when {
            isDrawing -> 0.25f + progress * 0.85f
            postShot -> 0.05f
            else -> 0.45f
        }
        val bowTiltDeg = when (activeAttack) {
            DreadHuntsmanAttackType.ARROW_RAIN -> -22f - progress * 36f
            else -> 0f
        }
        val pullHandX = (15f - effectivePull * 13f) * s
        val pullHandY = -7f * s

        // 5. Zadná napínacia ruka
        drawDrawingArm(canvas, s, outlineW, pullHandX, pullHandY, bowTiltDeg)

        // 6. Jelenie parohy, kapucňa, lebka s azúrovou svetelnou stopou oka a zlatá korunka
        drawBossHead(canvas, s, outlineW, isDrawing, progress, timeSec)

        // 7. Veľký rohový luk s trofejnou lebkou + 1 alebo 3 natiahnuté šípy
        drawBowAndArrows(
            canvas = canvas,
            s = s,
            outlineW = outlineW,
            pullHandX = pullHandX,
            pullHandY = pullHandY,
            activeAttack = activeAttack,
            progress = progress,
            postShot = postShot,
            bowTiltDeg = bowTiltDeg,
            timeSec = timeSec,
        )

        canvas.restore()
    }

    /**
     * Vykreslí zemnú výstražnú kružnicu pre 3. útok **Dážď kostných šípov** (polomer `110 px`, `1.0 s` varovanie).
     */
    fun drawArrowRainGroundZone(canvas: Canvas, zone: BoneArrowRainZone, timeSec: Float) {
        if (!zone.isActive) return
        val r = zone.radius

        if (!zone.hasImpacted) {
            val p = zone.warningProgress
            val pulse = 0.85f + 0.15f * sin((timeSec * 14f))

            // Polopriehľadná výplň cieľovej plochy (postupne zosilňuje z modrej do varovnej červeno-azúrovej)
            val fillAlpha = (36 + (76 * p).toInt()).coerceIn(0, 125)
            rainFillPaint.color = Color.argb(fillAlpha, 56, 189, 248)
            canvas.drawCircle(zone.x, zone.y, r, rainFillPaint)

            // Vnútorný rastúci kruh odpočtu (dosiahne okraj presne pri 1.0 s)
            val fillRadius = r * p
            rainFillPaint.color = Color.argb((30 + (65 * p).toInt()).coerceIn(0, 110), 239, 68, 68)
            canvas.drawCircle(zone.x, zone.y, fillRadius, rainFillPaint)

            // Vonkajší výstražný obrys kruhu
            rainStrokePaint.color = Color.argb((150 + (100 * p).toInt()).coerceIn(0, 255), 56, 189, 248)
            rainStrokePaint.strokeWidth = 3.6f * pulse
            canvas.drawCircle(zone.x, zone.y, r, rainStrokePaint)

            // Vnútorný kruh odpočtu a zameriavací kríž
            rainStrokePaint.color = Color.argb((130 + (120 * p).toInt()).coerceIn(0, 255), 248, 113, 113)
            rainStrokePaint.strokeWidth = 2.4f
            canvas.drawCircle(zone.x, zone.y, fillRadius.coerceAtLeast(6f), rainStrokePaint)

            val cross = 16f
            rainStrokePaint.color = Color.argb(180, 224, 247, 255)
            rainStrokePaint.strokeWidth = 2.2f
            canvas.drawLine(zone.x - cross, zone.y, zone.x + cross, zone.y, rainStrokePaint)
            canvas.drawLine(zone.x, zone.y - cross, zone.x, zone.y + cross, rainStrokePaint)
        } else {
            // Nárazová vlna po dopade salvy šípov
            val p = zone.impactProgress
            val fade = (1f - p).coerceIn(0f, 1f)

            rainFillPaint.color = Color.argb((95 * fade).toInt(), 56, 189, 248)
            canvas.drawCircle(zone.x, zone.y, r * (0.94f + 0.10f * p), rainFillPaint)

            rainStrokePaint.color = Color.argb((220 * fade).toInt(), 224, 247, 255)
            rainStrokePaint.strokeWidth = (5.5f * fade).coerceAtLeast(1f)
            canvas.drawCircle(zone.x, zone.y, r * (0.90f + 0.18f * p), rainStrokePaint)
        }
    }

    /**
     * Vykreslí padajúcu salvu kostných šípov v závere varovania a zapichnuté šípy po dopade (nad postavou hrdinu).
     */
    fun drawArrowRainVolleyOverlay(canvas: Canvas, zone: BoneArrowRainZone, scale: Float, timeSec: Float) {
        if (!zone.isActive) return
        val s = scale.coerceAtLeast(0.55f)
        val r = zone.radius

        if (!zone.hasImpacted) {
            // Šípy začínajú padať z oblohy v posledných 32 % odpočtu (cca 0.32 s pred dopadom)
            val p = zone.warningProgress
            if (p < 0.68f) return
            val fallT = ((p - 0.68f) / 0.32f).coerceIn(0f, 1f)

            for (i in 0 until RAIN_ARROW_COUNT) {
                val angle = (i * 2.39996f) + 0.4f
                val radial = r * (0.18f + 0.72f * ((i * 37 % 100) / 100f))
                val targetX = zone.x + cos(angle) * radial
                val targetY = zone.y + sin(angle) * radial
                val stagger = (i % 4) * 0.08f
                val localT = ((fallT - stagger) / (1f - stagger)).coerceIn(0f, 1f)
                val heightOffset = (1f - localT) * 320f * s
                val tipX = targetX - (1f - localT) * 58f * s
                val tipY = targetY - heightOffset
                drawDescendingRainArrow(canvas, tipX, tipY, s)
            }
        } else {
            // Zapichnuté trasúce sa šípy v zemi postupne miznú
            val fade = (1f - zone.impactProgress).coerceIn(0f, 1f)
            val alpha = (230 * fade).toInt().coerceIn(0, 255)
            val wobble = sin((timeSec * 38f)) * 2.5f * fade
            for (i in 0 until RAIN_ARROW_COUNT) {
                val angle = (i * 2.39996f) + 0.4f
                val radial = r * (0.18f + 0.72f * ((i * 37 % 100) / 100f))
                val targetX = zone.x + cos(angle) * radial
                val targetY = zone.y + sin(angle) * radial
                drawEmbeddedRainArrow(canvas, targetX, targetY, s, alpha, wobble * if (i % 2 == 0) 1f else -1f)
            }
        }
    }

    private fun drawDescendingRainArrow(canvas: Canvas, tipX: Float, tipY: Float, s: Float) {
        val alpha = 235
        val tailX = tipX - 16f * s
        val tailY = tipY - 46f * s

        // Modrá svetelná stopa pádu
        rainStrokePaint.color = Color.argb((alpha * 0.45f).toInt(), 56, 189, 248)
        rainStrokePaint.strokeWidth = 5.5f * s
        canvas.drawLine(tailX - 8f * s, tailY - 22f * s, tipX, tipY, rainStrokePaint)

        // Kostený driek
        rainStrokePaint.color = Color.argb(alpha, 15, 21, 20)
        rainStrokePaint.strokeWidth = 4.6f * s
        canvas.drawLine(tailX, tailY, tipX, tipY, rainStrokePaint)
        rainStrokePaint.color = Color.argb(alpha, 224, 220, 203)
        rainStrokePaint.strokeWidth = 2.4f * s
        canvas.drawLine(tailX, tailY, tipX, tipY, rainStrokePaint)

        // Jedovato modrý hrot
        fillPaint.color = Color.argb(alpha, 56, 189, 248)
        canvas.drawCircle(tipX, tipY, 4.2f * s, fillPaint)
        fillPaint.color = Color.argb(alpha, 240, 249, 255)
        canvas.drawCircle(tipX, tipY, 2.0f * s, fillPaint)
    }

    private fun drawEmbeddedRainArrow(canvas: Canvas, tipX: Float, tipY: Float, s: Float, alpha: Int, wobble: Float) {
        val tailX = tipX - (11f + wobble) * s
        val tailY = tipY - 28f * s

        // Malý záblesk na mieste dopadu
        fillPaint.color = Color.argb((alpha * 0.55f).toInt(), 56, 189, 248)
        canvas.drawCircle(tipX, tipY, 5.5f * s, fillPaint)

        rainStrokePaint.color = Color.argb(alpha, 15, 21, 20)
        rainStrokePaint.strokeWidth = 4.2f * s
        canvas.drawLine(tailX, tailY, tipX, tipY, rainStrokePaint)
        rainStrokePaint.color = Color.argb(alpha, 224, 220, 203)
        rainStrokePaint.strokeWidth = 2.2f * s
        canvas.drawLine(tailX, tailY, tipX, tipY, rainStrokePaint)

        // Operenie navrchu zapichnutého šípu
        rainStrokePaint.color = Color.argb(alpha, 75, 99, 78)
        rainStrokePaint.strokeWidth = 3.2f * s
        canvas.drawLine(tailX - 3f * s, tailY + 2f * s, tailX + 3f * s, tailY - 2f * s, rainStrokePaint)
    }

    // ------------------------------------------------------------------------
    // ČASTI MODELU B1: DREAD HUNTSMAN (KOSTNÝ LOVEC)
    // ------------------------------------------------------------------------

    private fun drawTatteredCloak(canvas: Canvas, s: Float, outlineW: Float, flutter: Float) {
        val backX = -52f
        val topY = -26f
        val botY = 34f

        // Vnútorný tieň
        path.reset()
        path.moveTo(-10f * s, topY * s)
        path.quadTo((backX + 6f) * s + flutter * 0.4f, -4f * s, (backX + 2f) * s + flutter, (botY - 2f) * s)
        path.lineTo((backX + 16f) * s + flutter * 0.6f, (botY - 8f) * s)
        path.lineTo((backX + 24f) * s + flutter * 0.4f, (botY + 1f) * s)
        path.lineTo(-10f * s, (botY - 6f) * s)
        path.lineTo(10f * s, (botY - 9f) * s)
        path.lineTo(6f * s, topY * s)
        path.close()
        fillPaint.color = cloakShadow
        canvas.drawPath(path, fillPaint)

        // Hlavná vrstva potrhaného plášťa
        path.reset()
        path.moveTo(-14f * s, (topY + 2f) * s)
        path.quadTo((backX - 2f) * s + flutter * 0.5f, -6f * s, backX * s + flutter, (botY - 6f) * s)
        path.lineTo((backX + 10f) * s + flutter * 0.7f, (botY - 12f) * s)
        path.lineTo((backX + 17f) * s + flutter * 0.55f, botY * s)
        path.lineTo((backX + 27f) * s + flutter * 0.35f, (botY - 10f) * s)
        path.lineTo((backX + 35f) * s + flutter * 0.2f, (botY - 1f) * s)
        path.lineTo(-6f * s, (botY - 11f) * s)
        path.lineTo(2f * s, (topY + 4f) * s)
        path.close()
        fillPaint.color = cloakBase
        canvas.drawPath(path, fillPaint)

        // Svetlý záhyb plášťa
        path.reset()
        path.moveTo(-16f * s, (topY + 5f) * s)
        path.quadTo((backX + 6f) * s + flutter * 0.45f, -2f * s, (backX + 9f) * s + flutter * 0.7f, (botY - 15f) * s)
        path.lineTo((backX + 17f) * s + flutter * 0.55f, (botY - 16f) * s)
        path.quadTo((backX + 14f) * s + flutter * 0.4f, -2f * s, -10f * s, (topY + 7f) * s)
        path.close()
        fillPaint.color = cloakLight
        canvas.drawPath(path, fillPaint)

        // Zlatý kráľovský lem na spodnom okraji plášťa
        strokePaint.color = goldTrim
        strokePaint.strokeWidth = 2.0f * s
        path.reset()
        path.moveTo(backX * s + flutter, (botY - 8f) * s)
        path.lineTo((backX + 10f) * s + flutter * 0.7f, (botY - 14f) * s)
        path.lineTo((backX + 17f) * s + flutter * 0.55f, (botY - 3f) * s)
        path.lineTo((backX + 27f) * s + flutter * 0.35f, (botY - 12f) * s)
        canvas.drawPath(path, strokePaint)

        // Kontúra plášťa
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW
        path.reset()
        path.moveTo(-14f * s, (topY + 2f) * s)
        path.quadTo((backX - 2f) * s + flutter * 0.5f, -6f * s, backX * s + flutter, (botY - 6f) * s)
        path.lineTo((backX + 10f) * s + flutter * 0.7f, (botY - 12f) * s)
        path.lineTo((backX + 17f) * s + flutter * 0.55f, botY * s)
        path.lineTo((backX + 27f) * s + flutter * 0.35f, (botY - 10f) * s)
        path.lineTo((backX + 35f) * s + flutter * 0.2f, (botY - 1f) * s)
        path.lineTo(-6f * s, (botY - 11f) * s)
        canvas.drawPath(path, strokePaint)
    }

    private fun drawBackQuiver(canvas: Canvas, s: Float, outlineW: Float) {
        canvas.save()
        canvas.translate(-21f * s, -21f * s)
        canvas.rotate(-26f)

        val qw = 12f * s
        val qh = 31f * s

        // 5 kostených šípov trčiacich z veľkého tulca
        for (i in 0..4) {
            val ax = (-qw * 0.60f) + i * (qw * 0.30f)
            val topY = -qh * 0.5f - (10f + (i % 2) * 4f) * s
            strokePaint.color = arrowShaft
            strokePaint.strokeWidth = 2.0f * s
            canvas.drawLine(ax, -qh * 0.45f, ax, topY, strokePaint)

            fillPaint.color = fletchingColor
            path.reset()
            path.moveTo(ax, topY)
            path.lineTo(ax - 3.2f * s, topY + 5f * s)
            path.lineTo(ax + 3.2f * s, topY + 5f * s)
            path.close()
            canvas.drawPath(path, fillPaint)
            strokePaint.color = outlineColor
            strokePaint.strokeWidth = 1.0f * s
            canvas.drawPath(path, strokePaint)
        }

        // Kožené telo tulca + zlaté kovanie
        rect.set(-qw * 0.5f, -qh * 0.5f, qw * 0.5f, qh * 0.5f)
        fillPaint.color = leatherBase
        canvas.drawRoundRect(rect, 3f * s, 3f * s, fillPaint)

        rect.set(-qw * 0.5f, -qh * 0.5f, 0f, qh * 0.5f)
        fillPaint.color = leatherDark
        canvas.drawRoundRect(rect, 2f * s, 2f * s, fillPaint)

        rect.set(-qw * 0.6f, -qh * 0.54f, qw * 0.6f, -qh * 0.34f)
        fillPaint.color = goldTrim
        canvas.drawRoundRect(rect, 2f * s, 2f * s, fillPaint)

        rect.set(-qw * 0.5f, -qh * 0.5f, qw * 0.5f, qh * 0.5f)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawRoundRect(rect, 3f * s, 3f * s, strokePaint)

        canvas.restore()
    }

    private fun drawSkeletalLegs(canvas: Canvas, s: Float, outlineW: Float, stride: Float) {
        val backShiftX = stride * 8.5f * s
        val frontShiftX = -stride * 8.5f * s
        val backLiftY = (-stride).coerceAtLeast(0f) * 4.0f * s
        val frontLiftY = stride.coerceAtLeast(0f) * 4.0f * s

        val boneW = 5.4f * s
        drawSkeletalLimb(
            canvas,
            -9f * s, 11f * s,
            -18f * s + backShiftX * 0.5f, 23f * s - backLiftY * 0.5f,
            -25f * s + backShiftX, 34f * s - backLiftY,
            boneW, outlineW, isBack = true,
        )
        drawRaggedBoot(canvas, -25f * s + backShiftX, 34f * s - backLiftY, s, outlineW, isBack = true)

        drawSkeletalLimb(
            canvas,
            6f * s, 11f * s,
            13f * s + frontShiftX * 0.5f, 22f * s - frontLiftY * 0.5f,
            18f * s + frontShiftX, 35f * s - frontLiftY,
            boneW, outlineW, isBack = false,
        )
        drawRaggedBoot(canvas, 18f * s + frontShiftX, 35f * s - frontLiftY, s, outlineW, isBack = false)
    }

    private fun drawSkeletalLimb(
        canvas: Canvas,
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        thickness: Float,
        outlineW: Float,
        isBack: Boolean,
    ) {
        val col = if (isBack) boneShadow else boneBase
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = thickness + outlineW * 1.4f
        canvas.drawLine(x0, y0, x1, y1, strokePaint)
        canvas.drawLine(x1, y1, x2, y2, strokePaint)

        strokePaint.color = col
        strokePaint.strokeWidth = thickness
        canvas.drawLine(x0, y0, x1, y1, strokePaint)
        canvas.drawLine(x1, y1, x2, y2, strokePaint)

        fillPaint.color = if (isBack) boneShadow else boneHighlight
        canvas.drawCircle(x1, y1, thickness * 0.62f, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.7f
        canvas.drawCircle(x1, y1, thickness * 0.62f, strokePaint)
    }

    private fun drawRaggedBoot(canvas: Canvas, bx: Float, by: Float, s: Float, outlineW: Float, isBack: Boolean) {
        path.reset()
        path.moveTo(bx - 5f * s, by - 5f * s)
        path.lineTo(bx + 6f * s, by - 4f * s)
        path.lineTo(bx + 12f * s, by + 4f * s)
        path.lineTo(bx - 6f * s, by + 4.5f * s)
        path.close()
        fillPaint.color = if (isBack) leatherDark else leatherBase
        canvas.drawPath(path, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawPath(path, strokePaint)
    }

    private fun drawSkeletalTorso(canvas: Canvas, s: Float, outlineW: Float) {
        val wMul = 1.15f

        // Zotletá spodná tunika / panva
        path.reset()
        path.moveTo(-13f * s * wMul, -15f * s)
        path.lineTo(13f * s * wMul, -14f * s)
        path.lineTo(11f * s * wMul, 14f * s)
        path.lineTo(5f * s, 19f * s)
        path.lineTo(-2f * s, 14f * s)
        path.lineTo(-8f * s, 20f * s)
        path.lineTo(-14f * s * wMul, 12f * s)
        path.close()
        fillPaint.color = cloakShadow
        canvas.drawPath(path, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // Vnútorná temnota hrudného koša
        rect.set(-9.5f * s * wMul, -14f * s, 10.5f * s * wMul, 5f * s)
        fillPaint.color = hoodInner
        canvas.drawOval(rect, fillPaint)

        // Chrbtica + 4 páry odhalených rebier
        strokePaint.color = boneShadow
        strokePaint.strokeWidth = 3.2f * s
        canvas.drawLine(1f * s, -15f * s, 0f, 7f * s, strokePaint)

        for (i in 0..3) {
            val ry = (-12f + i * 4.7f) * s
            val rw = (10.5f - i * 1.1f) * s * wMul
            arcRect.set(-rw + 1f * s, ry - 2.2f * s, rw + 1f * s, ry + 3.6f * s)
            strokePaint.color = outlineColor
            strokePaint.strokeWidth = 4.2f * s
            canvas.drawArc(arcRect, 15f, 150f, false, strokePaint)
            strokePaint.color = if (i % 2 == 0) boneBase else boneHighlight
            strokePaint.strokeWidth = 2.3f * s
            canvas.drawArc(arcRect, 15f, 150f, false, strokePaint)
        }

        // Šikmý kožený popruh tulca cez hruď
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = 5.6f * s
        canvas.drawLine(-11f * s * wMul, -15f * s, 10f * s * wMul, 9f * s, strokePaint)
        strokePaint.color = leatherBase
        strokePaint.strokeWidth = 3.4f * s
        canvas.drawLine(-11f * s * wMul, -15f * s, 10f * s * wMul, 9f * s, strokePaint)

        // Opasok so zlatou prackou
        rect.set(-13f * s * wMul, 6f * s, 13f * s * wMul, 11.5f * s)
        fillPaint.color = leatherDark
        canvas.drawRoundRect(rect, 2f * s, 2f * s, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.8f
        canvas.drawRoundRect(rect, 2f * s, 2f * s, strokePaint)

        rect.set(-3.5f * s, 5.2f * s, 4.5f * s, 12.2f * s)
        fillPaint.color = goldTrim
        canvas.drawRoundRect(rect, 1.5f * s, 1.5f * s, fillPaint)
        canvas.drawRoundRect(rect, 1.5f * s, 1.5f * s, strokePaint)

        // Zotletý golier cez ramená
        path.reset()
        path.moveTo(-18f * s * wMul, -15f * s)
        path.quadTo(-4f * s, -22f * s, 15f * s * wMul, -16f * s)
        path.lineTo(13f * s * wMul, -7f * s)
        path.lineTo(4f * s, -10f * s)
        path.lineTo(-4f * s, -6f * s)
        path.lineTo(-16f * s * wMul, -8f * s)
        path.close()
        fillPaint.color = cloakBase
        canvas.drawPath(path, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.9f
        canvas.drawPath(path, strokePaint)
    }

    private fun drawBossShoulders(canvas: Canvas, s: Float, outlineW: Float) {
        // Kostený ramenný chránič
        fillPaint.color = boneBase
        rect.set(-22f * s, -22f * s, -7f * s, -10f * s)
        canvas.drawOval(rect, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawOval(rect, strokePaint)

        // Zlatá spona plášťa
        fillPaint.color = goldTrim
        canvas.drawCircle(5f * s, -14f * s, 3.6f * s, fillPaint)
        canvas.drawCircle(5f * s, -14f * s, 3.6f * s, strokePaint)
    }

    private fun drawDrawingArm(
        canvas: Canvas,
        s: Float,
        outlineW: Float,
        pullHandX: Float,
        pullHandY: Float,
        bowTiltDeg: Float,
    ) {
        canvas.save()
        if (bowTiltDeg != 0f) {
            canvas.rotate(bowTiltDeg * 0.55f, -5f * s, -11f * s)
        }
        drawSkeletalLimb(
            canvas,
            -9f * s, -12f * s,
            -16f * s, -5f * s,
            pullHandX, pullHandY,
            4.2f * s, outlineW, isBack = true,
        )
        canvas.restore()
    }

    private fun drawBossHead(
        canvas: Canvas,
        s: Float,
        outlineW: Float,
        isDrawing: Boolean,
        progress: Float,
        timeSec: Float,
    ) {
        val hx = 2f * s
        val hy = -30f * s

        // 1. Rozvetvené jelenie parohy za kapucňou
        drawAntler(canvas, hx - 7f * s, hy - 13f * s, s * 0.95f, outlineW, flip = true)
        drawAntler(canvas, hx + 6f * s, hy - 13f * s, s * 0.95f, outlineW, flip = false)

        // 2. Zadná špicatá kapucňa
        val hs = s * 1.06f
        path.reset()
        path.moveTo(hx - 14f * hs, hy + 10f * hs)
        path.quadTo(hx - 20f * hs, hy - 8f * hs, hx - 12f * hs, hy - 17f * hs)
        path.lineTo(hx + 2f * hs, hy - 15f * hs)
        path.quadTo(hx + 14f * hs, hy - 14f * hs, hx + 14f * hs, hy + 2f * hs)
        path.lineTo(hx + 10f * hs, hy + 11f * hs)
        path.close()
        fillPaint.color = cloakBase
        canvas.drawPath(path, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.95f
        canvas.drawPath(path, strokePaint)

        rect.set(hx - 8f * hs, hy - 11f * hs, hx + 12f * hs, hy + 10f * hs)
        fillPaint.color = hoodInner
        canvas.drawOval(rect, fillPaint)

        // 3. Vybielená lebka so svetelnou stopou oka
        drawSkullFace(canvas, hx + 2f * s, hy + 1f * s, s * 1.05f, outlineW, isDrawing, progress, timeSec)

        // 4. Predný lem kapucne
        strokePaint.color = cloakLight
        strokePaint.strokeWidth = 2.6f * hs
        path.reset()
        path.moveTo(hx - 8f * hs, hy + 9f * hs)
        path.quadTo(hx - 10f * hs, hy - 12f * hs, hx + 8f * hs, hy - 11f * hs)
        canvas.drawPath(path, strokePaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.7f
        canvas.drawPath(path, strokePaint)

        // 5. Zlatá lovcova korunka
        drawCrown(canvas, hx + 1f * s, hy - 10f * s, s, outlineW)
    }

    private fun drawAntler(canvas: Canvas, ax: Float, ay: Float, s: Float, outlineW: Float, flip: Boolean) {
        val dir = if (flip) -1f else 1f
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = 3.1f * s + outlineW * 1.1f
        path.reset()
        path.moveTo(ax, ay)
        path.quadTo(ax + dir * 10f * s, ay - 9f * s, ax + dir * 18f * s, ay - 22f * s)
        path.moveTo(ax + dir * 9f * s, ay - 10f * s)
        path.lineTo(ax + dir * 18f * s, ay - 11f * s)
        path.moveTo(ax + dir * 13f * s, ay - 15f * s)
        path.lineTo(ax + dir * 9f * s, ay - 24f * s)
        canvas.drawPath(path, strokePaint)

        strokePaint.color = boneBase
        strokePaint.strokeWidth = 3.1f * s
        canvas.drawPath(path, strokePaint)
    }

    private fun drawSkullFace(
        canvas: Canvas,
        fx: Float,
        fy: Float,
        s: Float,
        outlineW: Float,
        isDrawing: Boolean,
        progress: Float,
        timeSec: Float,
    ) {
        path.reset()
        path.moveTo(fx - 7f * s, fy - 4f * s)
        path.quadTo(fx + 1f * s, fy - 12f * s, fx + 9.5f * s, fy - 5f * s)
        path.quadTo(fx + 11.5f * s, fy + 1f * s, fx + 8.5f * s, fy + 5.5f * s)
        path.lineTo(fx + 7.5f * s, fy + 9.5f * s)
        path.lineTo(fx + 1.5f * s, fy + 10f * s)
        path.lineTo(fx - 4f * s, fy + 7f * s)
        path.close()
        fillPaint.color = boneBase
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(fx - 4f * s, fy + 2f * s)
        path.lineTo(fx + 7.5f * s, fy + 4f * s)
        path.lineTo(fx + 7f * s, fy + 9.5f * s)
        path.lineTo(fx - 3f * s, fy + 7.5f * s)
        path.close()
        fillPaint.color = boneShadow
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(fx - 7f * s, fy - 4f * s)
        path.quadTo(fx + 1f * s, fy - 12f * s, fx + 9.5f * s, fy - 5f * s)
        path.quadTo(fx + 11.5f * s, fy + 1f * s, fx + 8.5f * s, fy + 5.5f * s)
        path.lineTo(fx + 7.5f * s, fy + 9.5f * s)
        path.lineTo(fx + 1.5f * s, fy + 10f * s)
        path.lineTo(fx - 4f * s, fy + 7f * s)
        path.close()
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.8f
        canvas.drawPath(path, strokePaint)

        // Zuby
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = 1.1f * s
        canvas.drawLine(fx + 2f * s, fy + 6.5f * s, fx + 8f * s, fy + 6.5f * s, strokePaint)
        canvas.drawLine(fx + 4.5f * s, fy + 5.5f * s, fx + 4.5f * s, fy + 8.8f * s, strokePaint)
        canvas.drawLine(fx + 6.8f * s, fy + 5.5f * s, fx + 6.8f * s, fy + 8.8f * s, strokePaint)

        // Očnica a nosná dutina
        rect.set(fx + 1.5f * s, fy - 4.5f * s, fx + 8.5f * s, fy + 1.5f * s)
        fillPaint.color = hoodInner
        canvas.drawOval(rect, fillPaint)
        canvas.drawCircle(fx + 8.2f * s, fy + 3.2f * s, 1.3f * s, fillPaint)

        // Žiarivé oko + azúrová svetelná stopa
        val ex = fx + 5.3f * s
        val ey = fy - 1.6f * s
        val trailWave = sin((timeSec * 6f)) * 1.4f * s
        strokePaint.color = Color.argb(180, 56, 189, 248)
        strokePaint.strokeWidth = 2.4f * s
        path.reset()
        path.moveTo(ex, ey)
        path.quadTo(ex - 7f * s, ey - 2f * s + trailWave, ex - 15f * s, ey - 6f * s - trailWave)
        canvas.drawPath(path, strokePaint)

        val eyeRadius = (6.8f + (if (isDrawing) progress * 3.2f else 0f)) * s
        drawBlueGlow(canvas, ex, ey, eyeRadius, if (isDrawing) 255 else 225)
        fillPaint.color = arrowTipCore
        canvas.drawCircle(ex, ey, 2.0f * s, fillPaint)
    }

    private fun drawCrown(canvas: Canvas, cx: Float, cy: Float, s: Float, outlineW: Float) {
        path.reset()
        path.moveTo(cx - 10f * s, cy + 2f * s)
        path.lineTo(cx - 11f * s, cy - 9f * s)
        path.lineTo(cx - 5f * s, cy - 3f * s)
        path.lineTo(cx, cy - 12f * s)
        path.lineTo(cx + 5f * s, cy - 3f * s)
        path.lineTo(cx + 11f * s, cy - 9f * s)
        path.lineTo(cx + 10f * s, cy + 2f * s)
        path.close()
        fillPaint.color = goldTrim
        canvas.drawPath(path, fillPaint)

        strokePaint.color = goldHighlight
        strokePaint.strokeWidth = 1.4f * s
        canvas.drawLine(cx - 9f * s, cy, cx + 9f * s, cy, strokePaint)

        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.75f
        canvas.drawPath(path, strokePaint)
    }

    private fun drawBowAndArrows(
        canvas: Canvas,
        s: Float,
        outlineW: Float,
        pullHandX: Float,
        pullHandY: Float,
        activeAttack: DreadHuntsmanAttackType,
        progress: Float,
        postShot: Boolean,
        bowTiltDeg: Float,
        timeSec: Float,
    ) {
        val gripX = 33f * s
        val gripY = -7f * s
        val tipX = 20f * s
        val tipTopY = -48f * s
        val tipBotY = 34f * s

        canvas.save()
        if (bowTiltDeg != 0f) {
            canvas.rotate(bowTiltDeg, 9f * s, -12f * s)
        }

        // 1. Predná vystretá ruka držiaca rukoväť veľkého luku
        drawSkeletalLimb(
            canvas,
            9f * s, -12f * s,
            19f * s, -9f * s,
            gripX, gripY,
            4.2f * s, outlineW, isBack = false,
        )

        // 2. Natiahnutá tetiva
        strokePaint.color = stringColor
        strokePaint.strokeWidth = 2.2f * s
        canvas.drawLine(tipX, tipTopY, pullHandX, pullHandY, strokePaint)
        canvas.drawLine(pullHandX, pullHandY, tipX, tipBotY, strokePaint)

        // 3. Telo veľkého rohového / kosteného luku
        val bowThickness = 6.8f * s
        path.reset()
        path.moveTo(tipX, tipTopY)
        path.cubicTo(
            gripX + 8f * s, tipTopY + 8f * s,
            gripX + 6f * s, gripY - 12f * s,
            gripX, gripY,
        )
        path.cubicTo(
            gripX + 6f * s, gripY + 12f * s,
            gripX + 8f * s, tipBotY - 8f * s,
            tipX, tipBotY,
        )
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = bowThickness + outlineW * 1.5f
        canvas.drawPath(path, strokePaint)
        strokePaint.color = bowBase
        strokePaint.strokeWidth = bowThickness
        canvas.drawPath(path, strokePaint)
        strokePaint.color = boneHighlight
        strokePaint.strokeWidth = bowThickness * 0.34f
        canvas.drawPath(path, strokePaint)

        // Rohovinové prstence na ramenách luku
        drawBowRing(canvas, gripX + 2.5f * s, gripY - 16f * s, 3.4f * s, outlineW)
        drawBowRing(canvas, gripX + 2.5f * s, gripY + 16f * s, 3.4f * s, outlineW)
        drawBowRing(canvas, tipX + 6f * s, tipTopY + 10f * s, 3.4f * s, outlineW)
        drawBowRing(canvas, tipX + 6f * s, tipBotY - 10f * s, 3.4f * s, outlineW)

        // Malá trofejná lebka uprostred veľkého luku
        fillPaint.color = boneHighlight
        canvas.drawCircle(gripX + 3.5f * s, gripY, 4.8f * s, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.7f
        canvas.drawCircle(gripX + 3.5f * s, gripY, 4.8f * s, strokePaint)
        fillPaint.color = arrowTipGlow
        canvas.drawCircle(gripX + 5f * s, gripY - 1f * s, 1.3f * s, fillPaint)

        // Kožený omot rukoväte + kostlivá ruka
        rect.set(gripX - 3.5f * s, gripY - 6.5f * s, gripX + 3.5f * s, gripY + 6.5f * s)
        fillPaint.color = bowWrap
        canvas.drawRoundRect(rect, 2f * s, 2f * s, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.75f
        canvas.drawRoundRect(rect, 2f * s, 2f * s, strokePaint)

        fillPaint.color = boneBase
        canvas.drawCircle(gripX - 1f * s, gripY, 3.8f * s, fillPaint)
        canvas.drawCircle(gripX - 1f * s, gripY, 3.8f * s, strokePaint)

        // 4. Natiahnutý šíp / 3-šípová vejárová salva
        if (!postShot) {
            val arrowLen = 56f * s
            val showTripleFan = activeAttack == DreadHuntsmanAttackType.FAN_VOLLEY ||
                activeAttack == DreadHuntsmanAttackType.ARROW_RAIN ||
                activeAttack == DreadHuntsmanAttackType.NONE
            val glowStrength = if (activeAttack != DreadHuntsmanAttackType.NONE) {
                0.7f + progress * 0.7f
            } else {
                0.75f + 0.12f * sin((timeSec * 5f))
            }

            if (showTripleFan) {
                drawNockedArrow(canvas, pullHandX, pullHandY, arrowLen * 0.94f, -15f, s, outlineW, glowStrength)
                drawNockedArrow(canvas, pullHandX, pullHandY, arrowLen * 0.94f, 15f, s, outlineW, glowStrength)
                drawNockedArrow(canvas, pullHandX, pullHandY, arrowLen * 1.04f, 0f, s, outlineW, glowStrength)
            } else {
                drawNockedArrow(canvas, pullHandX, pullHandY, arrowLen * 1.06f, 0f, s, outlineW, glowStrength * 1.15f)
            }
        }

        canvas.restore()
    }

    private fun drawBowRing(canvas: Canvas, cx: Float, cy: Float, r: Float, outlineW: Float) {
        fillPaint.color = bowWrap
        canvas.drawCircle(cx, cy, r, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.65f
        canvas.drawCircle(cx, cy, r, strokePaint)
    }

    private fun drawNockedArrow(
        canvas: Canvas,
        startX: Float,
        startY: Float,
        length: Float,
        angleDeg: Float,
        s: Float,
        outlineW: Float,
        glowStrength: Float,
    ) {
        canvas.save()
        canvas.translate(startX, startY)
        canvas.rotate(angleDeg)

        val shaftW = 2.6f * s

        // Operenie pri tetive
        fillPaint.color = fletchingColor
        path.reset()
        path.moveTo(0f, 0f)
        path.lineTo(8f * s, -4.2f * s)
        path.lineTo(11f * s, 0f)
        path.lineTo(8f * s, 4.2f * s)
        path.close()
        canvas.drawPath(path, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.55f
        canvas.drawPath(path, strokePaint)

        // Driek šípu
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = shaftW + outlineW * 0.9f
        canvas.drawLine(3f * s, 0f, length - 4f * s, 0f, strokePaint)
        strokePaint.color = arrowShaft
        strokePaint.strokeWidth = shaftW
        canvas.drawLine(3f * s, 0f, length - 4f * s, 0f, strokePaint)

        // Jedovato modrá žiara okolo hrotu
        val tipBaseX = length - 5f * s
        val tipEndX = length + 9f * s
        drawBlueGlow(canvas, tipEndX - 3f * s, 0f, 12.5f * s * glowStrength, (220 * glowStrength.coerceAtMost(1.15f)).toInt().coerceIn(0, 255))

        // Zubatý modrý hrot
        path.reset()
        path.moveTo(tipEndX, 0f)
        path.lineTo(tipBaseX - 2.5f * s, -4.8f * s)
        path.lineTo(tipBaseX + 1.5f * s, 0f)
        path.lineTo(tipBaseX - 2.5f * s, 4.8f * s)
        path.close()
        fillPaint.color = arrowTipGlow
        canvas.drawPath(path, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.65f
        canvas.drawPath(path, strokePaint)

        fillPaint.color = arrowTipCore
        canvas.drawCircle(tipEndX - 4.5f * s, 0f, 1.9f * s, fillPaint)

        canvas.restore()
    }

    private fun drawBlueGlow(canvas: Canvas, cx: Float, cy: Float, radius: Float, alpha: Int) {
        if (radius <= 0.1f || alpha <= 0) return
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(radius, radius)
        blueGlowPaint.alpha = alpha
        canvas.drawCircle(0f, 0f, 1f, blueGlowPaint)
        canvas.restore()
    }

    companion object {
        private const val RAIN_ARROW_COUNT = 10
    }
}
