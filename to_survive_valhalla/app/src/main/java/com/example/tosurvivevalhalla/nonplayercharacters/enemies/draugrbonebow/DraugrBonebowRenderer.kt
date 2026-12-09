package com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * 2D cel-shaded vykresľovač pre nepriateľa **Draugr Lukostrelec** ([DraugrBonebow])
 * založený na vizuálnom návrhu č. 1 (*Classic Draugr Bonebow*), vrátane vykresľovania
 * vystrelených prekliatych šípov ([CursedArrowProjectile]).
 *
 * Všetky objekty [Paint], [Path], [RectF] a [RadialGradient] sú predalokované pre nulovú
 * alokáciu v hernej render slučke (Zero-Allocation Loop).
 */
class DraugrBonebowRenderer {

    private val outlineColor = Color.parseColor("#111618")
    private val boneBase = Color.parseColor("#D5D2C1")
    private val boneShadow = Color.parseColor("#9B9784")
    private val boneHighlight = Color.parseColor("#F1EFE3")
    private val cloakBase = Color.parseColor("#3F5041")
    private val cloakShadow = Color.parseColor("#222B24")
    private val cloakLight = Color.parseColor("#697565")
    private val hoodInner = Color.parseColor("#12171A")
    private val leatherBase = Color.parseColor("#5C4330")
    private val leatherDark = Color.parseColor("#38281D")
    private val trimMetal = Color.parseColor("#6C7A82")
    private val bowBase = Color.parseColor("#C7BEAA")
    private val bowWrap = Color.parseColor("#5C3D28")
    private val stringColor = Color.parseColor("#DDE8EE")
    private val arrowShaft = Color.parseColor("#D5D2C1")
    private val arrowTipGlow = Color.parseColor("#38BDF8")
    private val arrowTipCore = Color.parseColor("#E0F7FF")
    private val fletchingColor = Color.parseColor("#546458")

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7005090E")
        style = Paint.Style.FILL
    }
    private val howlAuraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f, 0f, 1f,
            intArrayOf(
                Color.argb(145, 255, 42, 42),
                Color.argb(72, 220, 22, 22),
                Color.argb(0, 180, 0, 0)
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
    }
    private val blueGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f, 0f, 1f,
            intArrayOf(
                Color.parseColor("#F0F9FF"),
                Color.argb(215, 56, 189, 248),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
    }
    private val trailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val fireFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val fireStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val fireGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f, 0f, 1f,
            intArrayOf(
                Color.argb(220, 255, 241, 118),
                Color.argb(185, 255, 109, 0),
                Color.argb(0, 213, 0, 0)
            ),
            floatArrayOf(0f, 0.50f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    private val path = Path()
    private val rect = RectF()

    fun drawDraugrBonebow(canvas: Canvas, enemy: Enemy, spriteSize: Float) {
        val bonebow = enemy as? DraugrBonebow
        val phase = enemy.animTime
        val isMoving = enemy.isMoving
        val drawProgress = bonebow?.drawProgress ?: 0.55f
        val isDrawing = bonebow?.isDrawingBow ?: false
        val postShot = (bonebow?.postShotRecoilTimer ?: 0f) > 0f

        val s = spriteSize * 0.0112f
        val outlineW = (2.3f * s).coerceAtLeast(1.4f)

        val stride = if (isMoving) sin(phase) else 0f
        val bobY = if (isMoving) -abs(cos(phase)) * 2.8f * s else sin(phase * 0.85f) * 1.1f * s
        val cloakFlutter = sin(phase * 1.15f + 0.5f) * (if (isMoving) 4.2f else 1.8f) * s

        canvas.save()
        canvas.translate(enemy.x, enemy.y)

        // 0. Pulzujúca červená aura pri buffe zo zavytia Alfa Wild Wolf bossa
        if (enemy.isHowlBuffActive) {
            val pulse = 0.85f + 0.15f * sin(phase * 3.0f)
            canvas.save()
            canvas.translate(0f, 28f * s)
            canvas.scale(46f * s * pulse, 18f * s * pulse)
            howlAuraPaint.alpha = (180 + (55 * pulse).toInt()).coerceIn(0, 255)
            canvas.drawCircle(0f, 0f, 1f, howlAuraPaint)
            canvas.restore()
        }

        // 1. Tieň na zemi
        rect.set(-36f * s, 26f * s, 38f * s, 40f * s)
        canvas.drawOval(rect, shadowPaint)

        // Zrkadlenie podľa smeru pohľadu na hráča
        if (!enemy.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        canvas.translate(0f, bobY)

        // 2. Zotletý tmavozelený plášť a kožený tulec na chrbte
        drawTatteredCloak(canvas, s, outlineW, cloakFlutter)
        drawBackQuiver(canvas, s, outlineW)

        // 3. Kostlivé nohy v streleckom postoji
        drawSkeletalLegs(canvas, s, outlineW, stride)

        // 4. Vyziabnutý trup s odhalenými rebrami a roztrhanou tunikou
        drawSkeletalTorso(canvas, s, outlineW)

        // Výpočet natiahnutia tetivy (pokojový stav vs. natiahnutie 0..1 vs. uvoľnenie po výstrele)
        val effectivePull = when {
            isDrawing -> 0.25f + drawProgress * 0.85f
            postShot -> 0.05f
            else -> 0.40f
        }
        val pullHandX = (14f - effectivePull * 13f) * s
        val pullHandY = -7f * s

        // 5. Zadná napínacia ruka
        drawDrawingArm(canvas, s, outlineW, pullHandX, pullHandY)

        // 6. Kapucňa a vybielená lebka s jedovato modrými očami
        drawHead(canvas, s, outlineW, isDrawing, drawProgress)

        // 7. Predná ruka držiaca rohový luk + tetiva + prekliaty šíp
        drawBowAndArrow(canvas, s, outlineW, pullHandX, pullHandY, isDrawing, drawProgress, postShot)

        canvas.restore()
    }

    /**
     * Vykreslí letiaci prekliaty šíp ([CursedArrowProjectile]) vo svetových súradniciach.
     */
    fun drawCursedArrow(canvas: Canvas, arrow: CursedArrowProjectile, scale: Float, timeSec: Float) {
        if (!arrow.isActive) return
        val s = (if (arrow.isBossProjectile) scale * 1.25f else scale).coerceAtLeast(0.55f)
        val halfLen = 28f * s

        canvas.save()
        canvas.translate(arrow.x, arrow.y)
        canvas.rotate(arrow.angleDeg)

        // 1. Svetelná stopa za šípom (horiaci boss šíp má ohnivo-zlatú kométu, bežný azúrovú)
        if (arrow.leavesBurningTrail) {
            trailPaint.color = Color.argb(135, 255, 87, 20)
            trailPaint.strokeWidth = 14.0f * s
            canvas.drawLine(-halfLen - 44f * s, 0f, halfLen * 0.1f, 0f, trailPaint)
            trailPaint.color = Color.argb(200, 255, 196, 0)
            trailPaint.strokeWidth = 7.2f * s
            canvas.drawLine(-halfLen - 30f * s, 0f, halfLen * 0.45f, 0f, trailPaint)
            trailPaint.color = Color.argb(225, 255, 249, 196)
            trailPaint.strokeWidth = 3.2f * s
            canvas.drawLine(-halfLen - 18f * s, 0f, halfLen * 0.55f, 0f, trailPaint)
        } else {
            trailPaint.color = Color.argb(95, 56, 189, 248)
            trailPaint.strokeWidth = 7.5f * s
            canvas.drawLine(-halfLen - 26f * s, 0f, -halfLen * 0.2f, 0f, trailPaint)
            trailPaint.color = Color.argb(165, 224, 247, 255)
            trailPaint.strokeWidth = 3.0f * s
            canvas.drawLine(-halfLen - 16f * s, 0f, halfLen * 0.4f, 0f, trailPaint)
        }

        // 2. Tmavozelené operenie
        fillPaint.color = fletchingColor
        path.reset()
        path.moveTo(-halfLen, 0f)
        path.lineTo(-halfLen + 11f * s, -6.2f * s)
        path.lineTo(-halfLen + 15f * s, 0f)
        path.lineTo(-halfLen + 11f * s, 6.2f * s)
        path.close()
        canvas.drawPath(path, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = 1.6f * s
        canvas.drawPath(path, strokePaint)

        // 3. Kostený driek šípu
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = 5.4f * s
        canvas.drawLine(-halfLen + 4f * s, 0f, halfLen - 4f * s, 0f, strokePaint)
        strokePaint.color = arrowShaft
        strokePaint.strokeWidth = 3.0f * s
        canvas.drawLine(-halfLen + 4f * s, 0f, halfLen - 4f * s, 0f, strokePaint)

        // 4. Žiara okolo jedovato modrého hrotu (pri ohnivom šípe aj ohnivá aura)
        val pulse = 0.9f + 0.14f * sin(timeSec * 14f)
        if (arrow.leavesBurningTrail) {
            drawFireGlow(canvas, halfLen - 2f * s, 0f, 24f * s * pulse, 215)
        }
        drawBlueGlow(canvas, halfLen + 2f * s, 0f, 16f * s * pulse, 230)

        // 5. Zubatý prekliaty hrot
        path.reset()
        path.moveTo(halfLen + 11f * s, 0f)
        path.lineTo(halfLen - 6f * s, -6.8f * s)
        path.lineTo(halfLen - 1f * s, 0f)
        path.lineTo(halfLen - 6f * s, 6.8f * s)
        path.close()
        fillPaint.color = arrowTipGlow
        canvas.drawPath(path, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = 1.8f * s
        canvas.drawPath(path, strokePaint)

        fillPaint.color = arrowTipCore
        canvas.drawCircle(halfLen + 3.5f * s, 0f, 2.3f * s, fillPaint)

        canvas.restore()
    }

    /**
     * Vykreslí horiacu zem ([CursedArrowFireTrail]) zanechanú v trajektórii nekonečného prekliateho šípu.
     * Používa orezanie na viditeľný výrez kamery (Liang-Barsky slab intersection), takže aj pri
     * nekonečnom lete šípu kreslí len viditeľnú časť s nulovou alokáciou objektov.
     */
    fun drawCursedFireTrail(
        canvas: Canvas,
        trail: CursedArrowFireTrail,
        cameraX: Float,
        cameraY: Float,
        screenWidth: Float,
        screenHeight: Float,
        timeSec: Float
    ) {
        if (!trail.isActive || trail.activeLength <= 1f) return

        val margin = trail.trailHalfWidth + 64f
        val minX = cameraX - margin
        val maxX = cameraX + screenWidth + margin
        val minY = cameraY - margin
        val maxY = cameraY + screenHeight + margin

        var dMin = trail.tailDistance
        var dMax = trail.headDistance

        val dx = trail.dirX
        val dy = trail.dirY

        if (abs(dx) < 0.0001f) {
            if (trail.startX < minX || trail.startX > maxX) return
        } else {
            val tx1 = (minX - trail.startX) / dx
            val tx2 = (maxX - trail.startX) / dx
            dMin = max(dMin, min(tx1, tx2))
            dMax = min(dMax, max(tx1, tx2))
        }

        if (abs(dy) < 0.0001f) {
            if (trail.startY < minY || trail.startY > maxY) return
        } else {
            val ty1 = (minY - trail.startY) / dy
            val ty2 = (maxY - trail.startY) / dy
            dMin = max(dMin, min(ty1, ty2))
            dMax = min(dMax, max(ty1, ty2))
        }

        if (dMax <= dMin) return

        val visStartX = trail.startX + dx * dMin
        val visStartY = trail.startY + dy * dMin
        val visEndX = trail.startX + dx * dMax
        val visEndY = trail.startY + dy * dMax

        val hw = trail.trailHalfWidth
        val pulse = 0.90f + 0.10f * sin(timeSec * 10f)

        // 1. Spálený / zuhoľnatený pás zeme pod plameňmi
        fireStrokePaint.color = Color.argb(128, 22, 11, 8)
        fireStrokePaint.strokeWidth = hw * 2.15f
        canvas.drawLine(visStartX, visStartY, visEndX, visEndY, fireStrokePaint)

        // 2. Žeravý vonkajší ohnivý pás
        fireStrokePaint.color = Color.argb((170 * pulse).toInt().coerceIn(0, 255), 217, 56, 0)
        fireStrokePaint.strokeWidth = hw * 1.62f
        canvas.drawLine(visStartX, visStartY, visEndX, visEndY, fireStrokePaint)

        // 3. Jasné roztavené jadro ohnivej čiary
        fireStrokePaint.color = Color.argb((215 * pulse).toInt().coerceIn(0, 255), 255, 115, 0)
        fireStrokePaint.strokeWidth = hw * 0.92f
        canvas.drawLine(visStartX, visStartY, visEndX, visEndY, fireStrokePaint)

        // 4. Procedurálne plamene ukotvené k zemi (pevné svetové kroky po 34 px -> nešmýkajú sa)
        val step = 34f
        val maxTrailSpan = (trail.burnDurationSeconds * trail.arrowSpeed).coerceAtLeast(1f)
        val perpX = -dy
        val perpY = dx
        var d = ceil(dMin / step) * step
        var idx = (d / step).toInt()

        while (d <= dMax) {
            // Hladké dohasínanie plameňov smerom k 5-sekundovému chvostu
            val lifeFrac = ((d - trail.tailDistance) / maxTrailSpan).coerceIn(0f, 1f)
            val fade = (lifeFrac * 4.5f).coerceIn(0.15f, 1f)

            val flicker = 0.78f + 0.28f * sin(timeSec * 12.5f + idx * 1.73f)
            val sway = sin(timeSec * 8.5f + idx * 2.17f) * 4.5f
            val lateral = sin(idx * 2.91f) * hw * 0.36f

            val fx = trail.startX + dx * d + perpX * lateral
            val fy = trail.startY + dy * d + perpY * lateral

            val flameH = (20f + (idx % 3) * 5.5f) * flicker * fade
            val flameW = (11f + (idx % 2) * 3.0f) * (0.85f + 0.15f * flicker) * fade

            // Jemná žeravá podsvietená škvrna pod plameňom
            drawFireGlow(canvas, fx, fy, flameW * 1.65f, (135 * fade).toInt().coerceIn(0, 255))

            // Vonkajší oranžovo-červený plameň
            path.reset()
            path.moveTo(fx - flameW, fy + 3f)
            path.quadTo(fx - flameW * 0.75f, fy - flameH * 0.55f, fx + sway, fy - flameH)
            path.quadTo(fx + flameW * 0.75f, fy - flameH * 0.55f, fx + flameW, fy + 3f)
            path.close()
            fireFillPaint.color = Color.argb((225 * fade).toInt().coerceIn(0, 255), 255, 72, 0)
            canvas.drawPath(path, fireFillPaint)

            // Vnútorný zlatožltý jazyk plameňa
            path.reset()
            path.moveTo(fx - flameW * 0.55f, fy + 2f)
            path.quadTo(fx - flameW * 0.35f, fy - flameH * 0.38f, fx + sway * 0.65f, fy - flameH * 0.70f)
            path.quadTo(fx + flameW * 0.35f, fy - flameH * 0.38f, fx + flameW * 0.55f, fy + 2f)
            path.close()
            fireFillPaint.color = Color.argb((235 * fade).toInt().coerceIn(0, 255), 255, 224, 90)
            canvas.drawPath(path, fireFillPaint)

            // Občasná prekliata azúrová iskra duší nad plameňom (tematické prepojenie na Dread Huntsmana)
            if (idx % 3 == 0) {
                val sparkLift = ((timeSec * 36f + idx * 13f) % 24f) * fade
                fireFillPaint.color = Color.argb((185 * fade).toInt().coerceIn(0, 255), 56, 189, 248)
                canvas.drawCircle(fx + sway * 0.9f, fy - flameH * 0.55f - sparkLift, 2.4f * fade, fireFillPaint)
            }

            d += step
            idx++
        }
    }

    // ------------------------------------------------------------------------
    // ČASTI POSTAVY (CLASSIC DRAUGR BONEBOW)
    // ------------------------------------------------------------------------

    private fun drawTatteredCloak(canvas: Canvas, s: Float, outlineW: Float, flutter: Float) {
        // Vnútorný tieň
        path.reset()
        path.moveTo(-10f * s, -22f * s)
        path.quadTo(-36f * s + flutter * 0.4f, -4f * s, -40f * s + flutter, 26f * s)
        path.lineTo(-26f * s + flutter * 0.6f, 20f * s)
        path.lineTo(-18f * s + flutter * 0.4f, 29f * s)
        path.lineTo(-10f * s, 22f * s)
        path.lineTo(10f * s, 19f * s)
        path.lineTo(6f * s, -22f * s)
        path.close()
        fillPaint.color = cloakShadow
        canvas.drawPath(path, fillPaint)

        // Hlavný tmavozelený potrhaný plášť
        path.reset()
        path.moveTo(-14f * s, -20f * s)
        path.quadTo(-44f * s + flutter * 0.5f, -6f * s, -42f * s + flutter, 22f * s)
        path.lineTo(-32f * s + flutter * 0.7f, 16f * s)
        path.lineTo(-25f * s + flutter * 0.55f, 28f * s)
        path.lineTo(-15f * s + flutter * 0.35f, 18f * s)
        path.lineTo(-7f * s + flutter * 0.2f, 27f * s)
        path.lineTo(-6f * s, 17f * s)
        path.lineTo(2f * s, -18f * s)
        path.close()
        fillPaint.color = cloakBase
        canvas.drawPath(path, fillPaint)

        // Svetlý záhyb plášťa
        path.reset()
        path.moveTo(-16f * s, -17f * s)
        path.quadTo(-36f * s + flutter * 0.45f, -2f * s, -33f * s + flutter * 0.7f, 13f * s)
        path.lineTo(-25f * s + flutter * 0.55f, 12f * s)
        path.quadTo(-28f * s + flutter * 0.4f, -2f * s, -10f * s, -15f * s)
        path.close()
        fillPaint.color = cloakLight
        canvas.drawPath(path, fillPaint)

        // Kontúra plášťa
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW
        path.reset()
        path.moveTo(-14f * s, -20f * s)
        path.quadTo(-44f * s + flutter * 0.5f, -6f * s, -42f * s + flutter, 22f * s)
        path.lineTo(-32f * s + flutter * 0.7f, 16f * s)
        path.lineTo(-25f * s + flutter * 0.55f, 28f * s)
        path.lineTo(-15f * s + flutter * 0.35f, 18f * s)
        path.lineTo(-7f * s + flutter * 0.2f, 27f * s)
        path.lineTo(-6f * s, 17f * s)
        canvas.drawPath(path, strokePaint)
    }

    private fun drawBackQuiver(canvas: Canvas, s: Float, outlineW: Float) {
        canvas.save()
        canvas.translate(-17f * s, -17f * s)
        canvas.rotate(-26f)

        val qw = 8.5f * s
        val qh = 23f * s

        // 3 kostené šípy trčiace z tulca
        for (i in 0..2) {
            val ax = (-qw * 0.55f) + i * (qw * 0.55f)
            val topY = -qh * 0.5f - (9f + (i % 2) * 3.5f) * s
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

        // Kožené telo tulca
        rect.set(-qw * 0.5f, -qh * 0.5f, qw * 0.5f, qh * 0.5f)
        fillPaint.color = leatherBase
        canvas.drawRoundRect(rect, 3f * s, 3f * s, fillPaint)

        rect.set(-qw * 0.5f, -qh * 0.5f, 0f, qh * 0.5f)
        fillPaint.color = leatherDark
        canvas.drawRoundRect(rect, 2f * s, 2f * s, fillPaint)

        rect.set(-qw * 0.6f, -qh * 0.54f, qw * 0.6f, -qh * 0.34f)
        fillPaint.color = trimMetal
        canvas.drawRoundRect(rect, 2f * s, 2f * s, fillPaint)

        rect.set(-qw * 0.5f, -qh * 0.5f, qw * 0.5f, qh * 0.5f)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawRoundRect(rect, 3f * s, 3f * s, strokePaint)

        canvas.restore()
    }

    private fun drawSkeletalLegs(canvas: Canvas, s: Float, outlineW: Float, stride: Float) {
        val backShiftX = stride * 7.5f * s
        val frontShiftX = -stride * 7.5f * s
        val backLiftY = (-stride).coerceAtLeast(0f) * 3.5f * s
        val frontLiftY = stride.coerceAtLeast(0f) * 3.5f * s

        val boneW = 4.6f * s
        drawSkeletalLimb(
            canvas,
            -8f * s, 11f * s,
            -16f * s + backShiftX * 0.5f, 23f * s - backLiftY * 0.5f,
            -22f * s + backShiftX, 34f * s - backLiftY,
            boneW, outlineW, isBack = true
        )
        drawRaggedBoot(canvas, -22f * s + backShiftX, 34f * s - backLiftY, s, outlineW, isBack = true)

        drawSkeletalLimb(
            canvas,
            5f * s, 11f * s,
            12f * s + frontShiftX * 0.5f, 22f * s - frontLiftY * 0.5f,
            16f * s + frontShiftX, 35f * s - frontLiftY,
            boneW, outlineW, isBack = false
        )
        drawRaggedBoot(canvas, 16f * s + frontShiftX, 35f * s - frontLiftY, s, outlineW, isBack = false)
    }

    private fun drawSkeletalLimb(
        canvas: Canvas,
        x0: Float, y0: Float,
        x1: Float, y1: Float,
        x2: Float, y2: Float,
        width: Float,
        outlineW: Float,
        isBack: Boolean
    ) {
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = width + outlineW * 1.4f
        canvas.drawLine(x0, y0, x1, y1, strokePaint)
        canvas.drawLine(x1, y1, x2, y2, strokePaint)

        strokePaint.color = if (isBack) boneShadow else boneBase
        strokePaint.strokeWidth = width
        canvas.drawLine(x0, y0, x1, y1, strokePaint)
        canvas.drawLine(x1, y1, x2, y2, strokePaint)

        fillPaint.color = if (isBack) boneShadow else boneHighlight
        canvas.drawCircle(x1, y1, width * 0.65f, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.75f
        canvas.drawCircle(x1, y1, width * 0.65f, strokePaint)
    }

    private fun drawRaggedBoot(canvas: Canvas, fx: Float, fy: Float, s: Float, outlineW: Float, isBack: Boolean) {
        path.reset()
        path.moveTo(fx - 4.5f * s, fy - 7f * s)
        path.lineTo(fx + 3.5f * s, fy - 7f * s)
        path.lineTo(fx + 5f * s, fy)
        path.lineTo(fx + 10.5f * s, fy + 2.5f * s)
        path.lineTo(fx + 9.5f * s, fy + 5.5f * s)
        path.lineTo(fx - 5.5f * s, fy + 5.5f * s)
        path.close()
        fillPaint.color = if (isBack) leatherDark else leatherBase
        canvas.drawPath(path, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawPath(path, strokePaint)
    }

    private fun drawSkeletalTorso(canvas: Canvas, s: Float, outlineW: Float) {
        // Zotletá spodná tunika
        path.reset()
        path.moveTo(-13f * s, -15f * s)
        path.lineTo(13f * s, -14f * s)
        path.lineTo(11f * s, 14f * s)
        path.lineTo(5f * s, 19f * s)
        path.lineTo(-2f * s, 14f * s)
        path.lineTo(-8f * s, 20f * s)
        path.lineTo(-14f * s, 12f * s)
        path.close()
        fillPaint.color = cloakShadow
        canvas.drawPath(path, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // Dutina hrudného koša
        rect.set(-9.5f * s, -14f * s, 10.5f * s, 5f * s)
        fillPaint.color = hoodInner
        canvas.drawOval(rect, fillPaint)

        // Chrbtica a 4 páry odhalených rebier
        strokePaint.color = boneShadow
        strokePaint.strokeWidth = 3.2f * s
        canvas.drawLine(1f * s, -15f * s, 0f, 7f * s, strokePaint)

        for (i in 0..3) {
            val ry = (-12f + i * 4.7f) * s
            val rw = (10.5f - i * 1.1f) * s
            rect.set(-rw + 1f * s, ry - 2.2f * s, rw + 1f * s, ry + 3.6f * s)
            strokePaint.color = outlineColor
            strokePaint.strokeWidth = 4.2f * s
            canvas.drawArc(rect, 15f, 150f, false, strokePaint)
            strokePaint.color = if (i % 2 == 0) boneBase else boneHighlight
            strokePaint.strokeWidth = 2.3f * s
            canvas.drawArc(rect, 15f, 150f, false, strokePaint)
        }

        // Šikmý kožený popruh tulca cez hruď
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = 5.6f * s
        canvas.drawLine(-11f * s, -15f * s, 10f * s, 9f * s, strokePaint)
        strokePaint.color = leatherBase
        strokePaint.strokeWidth = 3.4f * s
        canvas.drawLine(-11f * s, -15f * s, 10f * s, 9f * s, strokePaint)

        // Opasok s kovovou prackou
        rect.set(-13f * s, 6f * s, 13f * s, 11.5f * s)
        fillPaint.color = leatherDark
        canvas.drawRoundRect(rect, 2f * s, 2f * s, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.8f
        canvas.drawRoundRect(rect, 2f * s, 2f * s, strokePaint)

        rect.set(-3.5f * s, 5.2f * s, 4.5f * s, 12.2f * s)
        fillPaint.color = trimMetal
        canvas.drawRoundRect(rect, 1.5f * s, 1.5f * s, fillPaint)
        canvas.drawRoundRect(rect, 1.5f * s, 1.5f * s, strokePaint)

        // Roztrhaný tmavozelený golier cez ramená
        path.reset()
        path.moveTo(-18f * s, -15f * s)
        path.quadTo(-4f * s, -22f * s, 15f * s, -16f * s)
        path.lineTo(13f * s, -7f * s)
        path.lineTo(4f * s, -10f * s)
        path.lineTo(-4f * s, -6f * s)
        path.lineTo(-16f * s, -8f * s)
        path.close()
        fillPaint.color = cloakBase
        canvas.drawPath(path, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.9f
        canvas.drawPath(path, strokePaint)
    }

    private fun drawDrawingArm(canvas: Canvas, s: Float, outlineW: Float, handX: Float, handY: Float) {
        val shoulderX = -11f * s
        val shoulderY = -12f * s
        val elbowX = (-19f * s + (handX - 2f * s) * 0.4f)
        val elbowY = -5f * s

        drawSkeletalLimb(canvas, shoulderX, shoulderY, elbowX, elbowY, handX, handY, 3.8f * s, outlineW, isBack = true)

        fillPaint.color = boneBase
        canvas.drawCircle(handX, handY, 3.5f * s, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.75f
        canvas.drawCircle(handX, handY, 3.5f * s, strokePaint)
    }

    private fun drawHead(canvas: Canvas, s: Float, outlineW: Float, isDrawing: Boolean, drawProgress: Float) {
        val hx = 2f * s
        val hy = -28f * s

        // Špicatá tmavozelená kapucňa
        path.reset()
        path.moveTo(hx - 14f * s, hy + 10f * s)
        path.quadTo(hx - 20f * s, hy - 8f * s, hx - 12f * s, hy - 17f * s)
        path.lineTo(hx + 2f * s, hy - 15f * s)
        path.quadTo(hx + 14f * s, hy - 14f * s, hx + 14f * s, hy + 2f * s)
        path.lineTo(hx + 10f * s, hy + 11f * s)
        path.close()
        fillPaint.color = cloakBase
        canvas.drawPath(path, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.95f
        canvas.drawPath(path, strokePaint)

        // Tieň v kapucni
        rect.set(hx - 8f * s, hy - 11f * s, hx + 12f * s, hy + 10f * s)
        fillPaint.color = hoodInner
        canvas.drawOval(rect, fillPaint)

        // Vybielená lebka
        val fx = hx + 2f * s
        val fy = hy + 1f * s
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

        // Zuby sánky
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = 1.1f * s
        canvas.drawLine(fx + 2f * s, fy + 6.5f * s, fx + 8f * s, fy + 6.5f * s, strokePaint)
        canvas.drawLine(fx + 4.5f * s, fy + 5.5f * s, fx + 4.5f * s, fy + 8.8f * s, strokePaint)
        canvas.drawLine(fx + 6.8f * s, fy + 5.5f * s, fx + 6.8f * s, fy + 8.8f * s, strokePaint)

        // Očnica + žiarivé jedovato modré oko (pri mierení žiari jasnejšie)
        fillPaint.color = hoodInner
        rect.set(fx + 1.5f * s, fy - 4.5f * s, fx + 8.5f * s, fy + 1.5f * s)
        canvas.drawOval(rect, fillPaint)
        canvas.drawCircle(fx + 8.2f * s, fy + 3.2f * s, 1.3f * s, fillPaint)

        val eyeGlowR = (6.5f + if (isDrawing) drawProgress * 3.0f else 0f) * s
        drawBlueGlow(canvas, fx + 5.3f * s, fy - 1.6f * s, eyeGlowR, 235)
        fillPaint.color = arrowTipCore
        canvas.drawCircle(fx + 5.3f * s, fy - 1.6f * s, 1.9f * s, fillPaint)

        // Svetlý predný lem kapucne
        strokePaint.color = cloakLight
        strokePaint.strokeWidth = 2.6f * s
        path.reset()
        path.moveTo(hx - 8f * s, hy + 9f * s)
        path.quadTo(hx - 10f * s, hy - 12f * s, hx + 8f * s, hy - 11f * s)
        canvas.drawPath(path, strokePaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.7f
        canvas.drawPath(path, strokePaint)
    }

    private fun drawBowAndArrow(
        canvas: Canvas,
        s: Float,
        outlineW: Float,
        pullX: Float,
        pullY: Float,
        isDrawing: Boolean,
        drawProgress: Float,
        postShot: Boolean
    ) {
        val gripX = 28f * s
        val gripY = -7f * s
        val bendBack = if (isDrawing) drawProgress * 3.2f * s else 0f
        val tipX = 17f * s - bendBack
        val tipTopY = -39f * s
        val tipBotY = 25f * s

        // Predná vystretá ruka držiaca luk
        drawSkeletalLimb(canvas, 9f * s, -12f * s, 19f * s, -9f * s, gripX, gripY, 3.8f * s, outlineW, isBack = false)

        // Tetiva
        strokePaint.color = stringColor
        strokePaint.strokeWidth = 1.7f * s
        canvas.drawLine(tipX, tipTopY, pullX, pullY, strokePaint)
        canvas.drawLine(pullX, pullY, tipX, tipBotY, strokePaint)

        // Telo rohového / kosteného luku
        val bowThickness = 5.2f * s
        path.reset()
        path.moveTo(tipX, tipTopY)
        path.cubicTo(
            gripX + 8f * s, tipTopY + 8f * s,
            gripX + 6f * s, gripY - 12f * s,
            gripX, gripY
        )
        path.cubicTo(
            gripX + 6f * s, gripY + 12f * s,
            gripX + 8f * s, tipBotY - 8f * s,
            tipX, tipBotY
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

        // Rohovinové prstence / omoty pozdĺž luku
        drawBowRing(canvas, gripX + 2.5f * s, gripY - 16f * s, 2.6f * s, outlineW)
        drawBowRing(canvas, gripX + 2.5f * s, gripY + 16f * s, 2.6f * s, outlineW)
        drawBowRing(canvas, tipX + 6f * s, tipTopY + 10f * s, 2.6f * s, outlineW)
        drawBowRing(canvas, tipX + 6f * s, tipBotY - 10f * s, 2.6f * s, outlineW)

        // Kožený omot rukoväte + predná ruka
        rect.set(gripX - 3.5f * s, gripY - 6.5f * s, gripX + 3.5f * s, gripY + 6.5f * s)
        fillPaint.color = bowWrap
        canvas.drawRoundRect(rect, 2f * s, 2f * s, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.75f
        canvas.drawRoundRect(rect, 2f * s, 2f * s, strokePaint)

        fillPaint.color = boneBase
        canvas.drawCircle(gripX - 1f * s, gripY, 3.8f * s, fillPaint)
        canvas.drawCircle(gripX - 1f * s, gripY, 3.8f * s, strokePaint)

        // Natiahnutý prekliaty šíp (počas pokoja alebo natiahnutia; tesne po výstrele na tetive nie je)
        if (!postShot) {
            val arrowLen = 48f * s
            val tipBaseX = pullX + arrowLen - 5f * s
            val tipEndX = pullX + arrowLen + 8.5f * s

            // Operenie
            fillPaint.color = fletchingColor
            path.reset()
            path.moveTo(pullX, pullY)
            path.lineTo(pullX + 8f * s, pullY - 4.2f * s)
            path.lineTo(pullX + 11f * s, pullY)
            path.lineTo(pullX + 8f * s, pullY + 4.2f * s)
            path.close()
            canvas.drawPath(path, fillPaint)
            strokePaint.color = outlineColor
            strokePaint.strokeWidth = outlineW * 0.55f
            canvas.drawPath(path, strokePaint)

            // Kostený driek
            strokePaint.color = outlineColor
            strokePaint.strokeWidth = 2.4f * s + outlineW * 0.9f
            canvas.drawLine(pullX + 3f * s, pullY, pullX + arrowLen - 4f * s, pullY, strokePaint)
            strokePaint.color = arrowShaft
            strokePaint.strokeWidth = 2.4f * s
            canvas.drawLine(pullX + 3f * s, pullY, pullX + arrowLen - 4f * s, pullY, strokePaint)

            // Zosilňujúca sa jedovato modrá žiara hrotu pri natiahnutí tetivy (telegraf výstrelu!)
            val glowR = (if (isDrawing) 12f + drawProgress * 9.5f else 10.5f) * s
            val glowAlpha = if (isDrawing) (175 + (80 * drawProgress).toInt()).coerceIn(0, 255) else 190
            drawBlueGlow(canvas, tipEndX - 3f * s, pullY, glowR, glowAlpha)

            // Zubatý modrý hrot
            path.reset()
            path.moveTo(tipEndX, pullY)
            path.lineTo(tipBaseX - 2.5f * s, pullY - 4.5f * s)
            path.lineTo(tipBaseX + 1.5f * s, pullY)
            path.lineTo(tipBaseX - 2.5f * s, pullY + 4.5f * s)
            path.close()
            fillPaint.color = arrowTipGlow
            canvas.drawPath(path, fillPaint)
            strokePaint.color = outlineColor
            strokePaint.strokeWidth = outlineW * 0.65f
            canvas.drawPath(path, strokePaint)

            fillPaint.color = arrowTipCore
            canvas.drawCircle(tipEndX - 4.5f * s, pullY, 1.8f * s, fillPaint)
        }
    }

    private fun drawBowRing(canvas: Canvas, rx: Float, ry: Float, r: Float, outlineW: Float) {
        fillPaint.color = bowWrap
        canvas.drawCircle(rx, ry, r, fillPaint)
        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.65f
        canvas.drawCircle(rx, ry, r, strokePaint)
    }

    private fun drawBlueGlow(canvas: Canvas, cx: Float, cy: Float, radius: Float, alpha: Int) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(radius, radius)
        blueGlowPaint.alpha = alpha
        canvas.drawCircle(0f, 0f, 1f, blueGlowPaint)
        canvas.restore()
    }

    private fun drawFireGlow(canvas: Canvas, cx: Float, cy: Float, radius: Float, alpha: Int) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(radius, radius)
        fireGlowPaint.alpha = alpha
        canvas.drawCircle(0f, 0f, 1f, fireGlowPaint)
        canvas.restore()
    }
}
