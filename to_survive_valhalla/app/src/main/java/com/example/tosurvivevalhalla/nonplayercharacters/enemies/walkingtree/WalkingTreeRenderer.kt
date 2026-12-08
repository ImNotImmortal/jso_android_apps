package com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Zodpovedá za vykresľovanie nepriateľa WalkingTree (chodiaci strom / démonický peň).
 */
class WalkingTreeRenderer {
    private val wolfShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6605080F")
        style = Paint.Style.FILL
    }
    private val wolfRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#70C4D1E0")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    private val treeOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#18100A")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val treeBarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5F3D22")
        style = Paint.Style.FILL
    }
    private val treeBarkDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3B2312")
        style = Paint.Style.FILL
    }
    private val treeBarkLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#835834")
        style = Paint.Style.FILL
    }
    private val treeBarkCrackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#241409")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val treeMossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2E6B3E")
        style = Paint.Style.FILL
    }
    private val treeMossLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4E9A54")
        style = Paint.Style.FILL
    }
    private val treeCavityPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1B0D06")
        style = Paint.Style.FILL
    }
    private val treeEyeGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#66FF2A14")
        style = Paint.Style.FILL
    }
    private val treeEyeRedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF2E1A")
        style = Paint.Style.FILL
    }
    private val treeEyeCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFE066")
        style = Paint.Style.FILL
    }
    private val treePath = Path()
    private val treeAccentPath = Path()
    private val treeShadowRect = RectF()

    /**
     * Vykreslí monstrozny severský démonický peň WalkingTree.
     */
    fun drawWalkingTree(canvas: Canvas, enemy: Enemy, spriteSize: Float) {
        val u = (spriteSize * 1.05f) / 100f
        val walkP = enemy.animTime * 0.72f
        val moving = enemy.isMoving
        val walkSin = sin(walkP.toDouble()).toFloat()
        val walkCos = cos(walkP.toDouble()).toFloat()

        // Ťažký kolísavý krok starého pňa (alebo pomalé hrozivé kolísanie pri útoku)
        val bodyBobY = if (moving) -abs(walkSin) * 3.8f * u else walkSin * 1.4f * u
        val bodyTiltDeg = if (moving) walkSin * 6.0f else walkSin * 2.2f
        val twigSway = sin((walkP - 0.8f).toDouble()).toFloat() * (if (moving) 3.2f else 1.5f) * u
        val eyePulse = 0.88f + 0.12f * sin((enemy.animTime * 1.6f).toDouble()).toFloat()

        treeOutlinePaint.strokeWidth = 1.7f * u
        treeBarkCrackPaint.strokeWidth = 1.45f * u
        wolfRimPaint.strokeWidth = 1.3f * u

        canvas.save()
        canvas.translate(enemy.x, enemy.y)
        if (!enemy.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        // 0. Tieň na zemi
        val shadowScale = if (moving) 1f + 0.06f * abs(walkCos) else 1f
        treeShadowRect.set(
            -31f * u * shadowScale,
            34.5f * u,
            31f * u * shadowScale,
            43.5f * u
        )
        canvas.drawOval(treeShadowRect, wolfShadowPaint)

        // --- TELO, KORENE A KONÁRE ---
        canvas.save()
        canvas.translate(0f, bodyBobY)

        // 1. Vzdialenejšia koreňová noha (tmavšia)
        drawTreeRootLeg(
            canvas = canvas,
            u = u,
            baseX = 11.5f * u,
            baseY = 20.5f * u,
            phase = walkP + 3.1415927f,
            moving = moving,
            idleOffset = 0.25f,
            barkPaint = treeBarkDarkPaint
        )

        // 2. Zadné haluzové rameno (siahajúce vpred k hráčovi)
        drawTreeBranchArm(
            canvas = canvas,
            u = u,
            shoulderX = 18.0f * u,
            shoulderY = -6.0f * u,
            swing = if (moving) -walkSin else sin((walkP * 1.5f).toDouble()).toFloat() * 0.45f,
            isFront = false
        )

        // 3. Bližšia koreňová noha
        drawTreeRootLeg(
            canvas = canvas,
            u = u,
            baseX = -11.5f * u,
            baseY = 21.5f * u,
            phase = walkP,
            moving = moving,
            idleOffset = -0.25f,
            barkPaint = treeBarkPaint
        )

        // --- KMEŇ A KORUNA (s ťažkým náklonom pri chôdzi) ---
        canvas.save()
        canvas.rotate(bodyTiltDeg)

        // Zlomené vrcholové vetvičky na korune pňa (jemne sa kývu)
        treeAccentPath.reset()
        treeAccentPath.moveTo(-14f * u, -30f * u)
        treeAccentPath.lineTo(-22f * u + twigSway * 0.6f, -44f * u)
        treeAccentPath.lineTo(-15f * u + twigSway * 0.4f, -39f * u)
        treeAccentPath.lineTo(-13f * u + twigSway * 0.7f, -48f * u)
        treeAccentPath.lineTo(-8f * u, -33f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeBarkDarkPaint)
        canvas.drawPath(treeAccentPath, treeOutlinePaint)

        treeAccentPath.reset()
        treeAccentPath.moveTo(8f * u, -31f * u)
        treeAccentPath.lineTo(14f * u + twigSway * 0.7f, -46f * u)
        treeAccentPath.lineTo(16f * u + twigSway * 0.5f, -38f * u)
        treeAccentPath.lineTo(23f * u + twigSway * 0.8f, -43f * u)
        treeAccentPath.lineTo(17f * u, -28f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeBarkPaint)
        canvas.drawPath(treeAccentPath, treeOutlinePaint)

        // 4. Hlavný popraskaný kmeň starého pňa
        treePath.reset()
        treePath.moveTo(-21.5f * u, -33.5f * u) // ľavý roh rozštiepenej koruny
        treePath.lineTo(-13.5f * u, -27.5f * u)
        treePath.lineTo(-4.5f * u, -37.5f * u)  // stredný hrot koruny
        treePath.lineTo(4.0f * u, -28.5f * u)
        treePath.lineTo(13.5f * u, -35.5f * u)  // pravý hrot koruny
        treePath.lineTo(22.5f * u, -25.0f * u)
        treePath.quadTo(25.5f * u, -2.0f * u, 28.0f * u, 21.5f * u) // pravý bok kmeňa
        treePath.quadTo(12.0f * u, 27.5f * u, 0f, 25.0f * u)        // spodný koreňový okraj
        treePath.quadTo(-14.0f * u, 28.0f * u, -28.5f * u, 22.0f * u)
        treePath.quadTo(-26.0f * u, -3.0f * u, -21.5f * u, -33.5f * u)
        treePath.close()
        canvas.drawPath(treePath, treeBarkPaint)

        // Zatienená ľavá (zadná) strana kmeňa
        treeAccentPath.reset()
        treeAccentPath.moveTo(-21.5f * u, -33.5f * u)
        treeAccentPath.lineTo(-13.5f * u, -27.5f * u)
        treeAccentPath.lineTo(-7.0f * u, -33.0f * u)
        treeAccentPath.quadTo(-10.5f * u, -4.0f * u, -8.5f * u, 25.5f * u)
        treeAccentPath.quadTo(-19.5f * u, 27.0f * u, -28.5f * u, 22.0f * u)
        treeAccentPath.quadTo(-26.0f * u, -3.0f * u, -21.5f * u, -33.5f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeBarkDarkPaint)

        // Osvetlená pravá (predná) strana kmeňa
        treeAccentPath.reset()
        treeAccentPath.moveTo(9.5f * u, -31.5f * u)
        treeAccentPath.lineTo(13.5f * u, -35.5f * u)
        treeAccentPath.lineTo(22.5f * u, -25.0f * u)
        treeAccentPath.quadTo(25.5f * u, -2.0f * u, 28.0f * u, 21.5f * u)
        treeAccentPath.lineTo(16.5f * u, 24.5f * u)
        treeAccentPath.quadTo(15.5f * u, -2.0f * u, 9.5f * u, -31.5f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeBarkLightPaint)

        // Hluboké zvislé ryhy a praskliny v kôre
        canvas.drawLine(-16.5f * u, -22f * u, -19.5f * u, 16f * u, treeBarkCrackPaint)
        canvas.drawLine(-4.5f * u, -31f * u, -6.0f * u, -17f * u, treeBarkCrackPaint)
        canvas.drawLine(17.5f * u, -18f * u, 20.0f * u, 14f * u, treeBarkCrackPaint)
        canvas.drawLine(4.5f * u, 12f * u, 5.5f * u, 23f * u, treeBarkCrackPaint)

        // Zelené machové chumáče na ramene, korune a pri koreňoch
        treeAccentPath.reset()
        treeAccentPath.moveTo(-22f * u, -27f * u)
        treeAccentPath.quadTo(-15f * u, -30f * u, -10f * u, -23f * u)
        treeAccentPath.quadTo(-14f * u, -16f * u, -24f * u, -19f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeMossPaint)
        canvas.drawCircle(-17.5f * u, -23.5f * u, 3.2f * u, treeMossLightPaint)

        treeAccentPath.reset()
        treeAccentPath.moveTo(-18f * u, 11f * u)
        treeAccentPath.quadTo(-6f * u, 7f * u, 3f * u, 14f * u)
        treeAccentPath.quadTo(-4f * u, 21f * u, -19f * u, 19f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeMossPaint)
        canvas.drawCircle(-8.5f * u, 13.5f * u, 3.6f * u, treeMossLightPaint)

        treeAccentPath.reset()
        treeAccentPath.moveTo(11f * u, -29f * u)
        treeAccentPath.quadTo(18f * u, -27f * u, 22f * u, -20f * u)
        treeAccentPath.quadTo(15f * u, -18f * u, 10f * u, -23f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeMossPaint)
        canvas.drawCircle(16.0f * u, -23.5f * u, 2.5f * u, treeMossLightPaint)

        // Obrys kmeňa + jemný mesačný obrys vrchu koruny
        canvas.drawPath(treePath, treeOutlinePaint)
        treeAccentPath.reset()
        treeAccentPath.moveTo(-21.0f * u, -33.5f * u)
        treeAccentPath.lineTo(-13.5f * u, -27.8f * u)
        treeAccentPath.lineTo(-4.5f * u, -37.2f * u)
        treeAccentPath.lineTo(4.0f * u, -28.8f * u)
        treeAccentPath.lineTo(13.5f * u, -35.2f * u)
        canvas.drawPath(treeAccentPath, wolfRimPaint)

        // 5. Zlovestná vyrezaná tvár v kôre – žeravé oči a rozštiepená papuľa
        // Ľavé oko
        treeAccentPath.reset()
        treeAccentPath.moveTo(-9.5f * u, -13.5f * u)
        treeAccentPath.lineTo(1.5f * u, -10.5f * u)
        treeAccentPath.lineTo(-1.0f * u, -4.2f * u)
        treeAccentPath.lineTo(-9.0f * u, -6.0f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeCavityPaint)
        canvas.drawCircle(-4.2f * u, -8.5f * u, 6.2f * u * eyePulse, treeEyeGlowPaint)
        canvas.drawCircle(-4.2f * u, -8.5f * u, 3.3f * u, treeEyeRedPaint)
        canvas.drawCircle(-3.6f * u, -8.7f * u, 1.5f * u, treeEyeCorePaint)

        // Pravé oko
        treeAccentPath.reset()
        treeAccentPath.moveTo(7.5f * u, -10.5f * u)
        treeAccentPath.lineTo(18.5f * u, -13.5f * u)
        treeAccentPath.lineTo(18.0f * u, -6.0f * u)
        treeAccentPath.lineTo(9.5f * u, -4.2f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeCavityPaint)
        canvas.drawCircle(13.4f * u, -8.5f * u, 6.4f * u * eyePulse, treeEyeGlowPaint)
        canvas.drawCircle(13.4f * u, -8.5f * u, 3.4f * u, treeEyeRedPaint)
        canvas.drawCircle(14.0f * u, -8.7f * u, 1.55f * u, treeEyeCorePaint)

        // Zlovestná dutina úst s drevenými zubami
        treeAccentPath.reset()
        treeAccentPath.moveTo(-6.5f * u, 1.5f * u)
        treeAccentPath.lineTo(0.5f * u, 3.8f * u)
        treeAccentPath.lineTo(3.0f * u, 0.8f * u)
        treeAccentPath.lineTo(7.5f * u, 3.5f * u)
        treeAccentPath.lineTo(16.0f * u, 1.0f * u)
        treeAccentPath.lineTo(14.0f * u, 9.2f * u)
        treeAccentPath.lineTo(9.0f * u, 6.5f * u)
        treeAccentPath.lineTo(5.5f * u, 10.2f * u)
        treeAccentPath.lineTo(1.0f * u, 6.8f * u)
        treeAccentPath.lineTo(-4.5f * u, 8.8f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeCavityPaint)
        canvas.drawPath(treeAccentPath, treeOutlinePaint)

        // 6. Predné haluzové rameno s ostrými konármi-pazúrmi
        drawTreeBranchArm(
            canvas = canvas,
            u = u,
            shoulderX = -17.5f * u,
            shoulderY = -5.5f * u,
            swing = if (moving) walkSin else -sin((walkP * 1.5f).toDouble()).toFloat() * 0.45f,
            isFront = true
        )

        canvas.restore() // koniec náklonu kmeňa
        canvas.restore() // koniec bodyBobY
        canvas.restore() // koniec transformácie WalkingTree
    }

    /**
     * Vykreslí ťažkú koreňovú nohu WalkingTree s rozvetvenými koreňmi na konci.
     */
    private fun drawTreeRootLeg(
        canvas: Canvas,
        u: Float,
        baseX: Float,
        baseY: Float,
        phase: Float,
        moving: Boolean,
        idleOffset: Float,
        barkPaint: Paint
    ) {
        val swing = if (moving) sin(phase.toDouble()).toFloat() else idleOffset
        val lift = if (moving) maxOf(0f, cos(phase.toDouble()).toFloat()) else 0f

        val footX = baseX + swing * 12.5f * u
        val footY = baseY + 17.5f * u - lift * 6.5f * u

        treePath.reset()
        treePath.moveTo(baseX - 6.8f * u, baseY - 3.0f * u)
        treePath.lineTo(baseX + 6.8f * u, baseY - 3.0f * u)
        treePath.lineTo(footX + 5.2f * u, footY - 2.0f * u)
        treePath.lineTo(footX + 10.5f * u, footY + 2.5f * u) // predný koreňový prst
        treePath.lineTo(footX + 2.5f * u, footY + 1.5f * u)
        treePath.lineTo(footX - 1.5f * u, footY + 3.5f * u)  // stredný koreň
        treePath.lineTo(footX - 7.5f * u, footY + 1.2f * u)  // zadný koreň
        treePath.close()
        canvas.drawPath(treePath, barkPaint)
        canvas.drawPath(treePath, treeOutlinePaint)
    }

    /**
     * Vykreslí sukovitú haluzovú ruku WalkingTree zakončenú troma ostrými konárikmi.
     */
    private fun drawTreeBranchArm(
        canvas: Canvas,
        u: Float,
        shoulderX: Float,
        shoulderY: Float,
        swing: Float,
        isFront: Boolean
    ) {
        val elbowX = shoulderX + (if (isFront) -7.5f else 9.5f) * u + swing * 4.5f * u
        val elbowY = shoulderY + 10.5f * u - swing * 2.0f * u
        val handX = elbowX + (if (isFront) 13.5f else 12.5f) * u + swing * 7.5f * u
        val handY = elbowY + 5.5f * u - swing * 5.0f * u

        treePath.reset()
        treePath.moveTo(shoulderX - 4.0f * u, shoulderY - 4.2f * u)
        treePath.lineTo(shoulderX + 4.2f * u, shoulderY - 3.5f * u)
        treePath.lineTo(elbowX + 3.8f * u, elbowY - 2.0f * u)
        treePath.lineTo(handX + 2.2f * u, handY - 2.4f * u)
        // Tri ostré haluzové pazúry
        treePath.lineTo(handX + 10.5f * u, handY - 5.2f * u)
        treePath.lineTo(handX + 4.8f * u, handY - 0.5f * u)
        treePath.lineTo(handX + 11.5f * u, handY + 1.5f * u)
        treePath.lineTo(handX + 4.0f * u, handY + 2.6f * u)
        treePath.lineTo(handX + 8.5f * u, handY + 7.2f * u)
        treePath.lineTo(handX - 1.5f * u, handY + 2.5f * u)
        treePath.lineTo(elbowX - 4.2f * u, elbowY + 3.8f * u)
        treePath.close()

        canvas.drawPath(treePath, if (isFront) treeBarkPaint else treeBarkDarkPaint)
        canvas.drawPath(treePath, treeOutlinePaint)

        // Malý chumáč machu na prednom lakti
        if (isFront) {
            canvas.drawCircle(elbowX - 0.5f * u, elbowY - 1.5f * u, 3.0f * u, treeMossPaint)
        }
    }
}
