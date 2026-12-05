package com.example.tosurvivevalhalla.enemies.wildwolf

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.tosurvivevalhalla.enemies.Enemy
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Zodpovedá za vykresľovanie nepriateľa WildWolf (horského vlka).
 */
class WildWolfRenderer {
    // Predalokované štetce a cesty pre realistického horského vlka (bez alokácií v render slučke)
    private val wolfShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6605080F")
        style = Paint.Style.FILL
    }
    private val wolfDustPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#44A5B0BE")
        style = Paint.Style.FILL
    }
    private val wolfOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#181A1F")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val wolfRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#70C4D1E0")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val wolfDarkFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2E2C2A")
        style = Paint.Style.FILL
    }
    private val wolfFarFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#47443F")
        style = Paint.Style.FILL
    }
    private val wolfMidFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#77746C")
        style = Paint.Style.FILL
    }
    private val wolfTawnyFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#92816B")
        style = Paint.Style.FILL
    }
    private val wolfSilverFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#A2A098")
        style = Paint.Style.FILL
    }
    private val wolfCreamFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DDD9CE")
        style = Paint.Style.FILL
    }
    private val wolfHighlightFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F2F0E8")
        style = Paint.Style.FILL
    }
    private val wolfInnerEarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#967E77")
        style = Paint.Style.FILL
    }
    private val wolfNosePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#141519")
        style = Paint.Style.FILL
    }
    private val wolfEyeIrisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F5A623")
        style = Paint.Style.FILL
    }
    private val wolfPath = Path()
    private val wolfAccentPath = Path()
    private val wolfLegPath = Path()
    private val wolfShadowRect = RectF()

    /**
     * Vykreslí horského vlka WildWolf.
     */
    fun drawWildWolf(canvas: Canvas, enemy: Enemy, spriteSize: Float) {
        val u = (spriteSize * 1.18f) / 100f
        val p = enemy.animTime
        val moving = enemy.isMoving
        val strideSin = sin(p.toDouble()).toFloat()
        val strideCos = cos(p.toDouble()).toFloat()

        // Pohyb tela počas cvalu (jemné pohupovanie + náklon) alebo napäté dýchanie pri útoku
        val bodyBobY = if (moving) -strideSin * 3.8f * u else strideSin * 1.1f * u
        val bodyPitchDeg = if (moving) strideCos * 4.8f else strideSin * 1.0f
        val tailSway = sin((p - 1.0f).toDouble()).toFloat() * (if (moving) 4.8f else 2.0f) * u
        val headBobY = sin((p - 0.65f).toDouble()).toFloat() * (if (moving) 2.2f else 1.2f) * u
        val headPitchDeg = sin((p - 0.8f).toDouble()).toFloat() * (if (moving) 3.0f else 1.8f)

        wolfOutlinePaint.strokeWidth = 1.45f * u
        wolfRimPaint.strokeWidth = 1.35f * u

        canvas.save()
        canvas.translate(enemy.x, enemy.y)
        if (!enemy.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        // 0. Tieň na zemi (rozťahuje sa pri natiahnutom skoku)
        val shadowScale = if (moving) 1f + 0.09f * abs(strideSin) else 1f
        wolfShadowRect.set(
            -35f * u * shadowScale,
            26.5f * u,
            35f * u * shadowScale,
            34.0f * u
        )
        canvas.drawOval(wolfShadowRect, wolfShadowPaint)

        // Jemné obláčiky prachu od zadných labiek pri behu
        if (moving) {
            val dustPhase = ((p / 3.1415927f) % 1f + 1f) % 1f
            val dustAlpha = ((1f - dustPhase) * 95f).toInt().coerceIn(0, 95)
            wolfDustPaint.alpha = dustAlpha
            val dx1 = (-32f - dustPhase * 18f) * u
            val dy1 = (28.5f - dustPhase * 4.5f) * u
            canvas.drawCircle(dx1, dy1, (2.2f + dustPhase * 3.0f) * u, wolfDustPaint)
            val dx2 = (-18f - dustPhase * 14f) * u
            val dy2 = (29.5f - dustPhase * 3.0f) * u
            canvas.drawCircle(dx2, dy2, (1.6f + dustPhase * 2.2f) * u, wolfDustPaint)
        }

        // --- TELO A POHYBLIVÉ ČASTI ---
        canvas.save()
        canvas.translate(0f, bodyBobY)
        canvas.rotate(bodyPitchDeg)

        // 1. Vzdialenejšie končatiny (tmavšie v tieni)
        drawWolfHindLeg(
            canvas = canvas,
            u = u,
            hipX = -19.5f * u,
            hipY = 1.5f * u,
            phase = p + 0.45f,
            moving = moving,
            idleReach = -0.22f,
            legPaint = wolfFarFurPaint,
            lowerPaint = wolfDarkFurPaint
        )
        drawWolfFrontLeg(
            canvas = canvas,
            u = u,
            shoulderX = 18.0f * u,
            shoulderY = 2.5f * u,
            phase = p + 3.1415927f + 0.45f,
            moving = moving,
            idleReach = 0.24f,
            legPaint = wolfFarFurPaint,
            lowerPaint = wolfDarkFurPaint
        )

        // 2. Huňatý chvost horského vlka (nízko nesený, mierne vlnivý, s tmavou špičkou)
        wolfPath.reset()
        wolfPath.moveTo(-23f * u, -4.5f * u)
        wolfPath.quadTo(-38f * u, -4.5f * u + tailSway * 0.45f, -54f * u, 4.5f * u + tailSway * 1.45f)
        wolfPath.quadTo(-48f * u, 11.5f * u + tailSway * 1.15f, -36f * u, 10.5f * u + tailSway * 0.65f)
        wolfPath.quadTo(-29f * u, 8.5f * u + tailSway * 0.25f, -24f * u, 3.5f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfMidFurPaint)

        // Svetlá spodná srsť chvosta
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(-25f * u, 1.5f * u)
        wolfAccentPath.quadTo(-36f * u, 6.5f * u + tailSway * 0.6f, -47f * u, 7.2f * u + tailSway * 1.15f)
        wolfAccentPath.quadTo(-41f * u, 10.8f * u + tailSway * 0.85f, -26f * u, 4.5f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfCreamFurPaint)

        // Tmavý horský chrbát chvosta a čierna špička
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(-23f * u, -4.5f * u)
        wolfAccentPath.quadTo(-38f * u, -4.2f * u + tailSway * 0.45f, -54f * u, 4.5f * u + tailSway * 1.45f)
        wolfAccentPath.quadTo(-49f * u, 8.2f * u + tailSway * 1.25f, -43f * u, 5.2f * u + tailSway * 0.9f)
        wolfAccentPath.quadTo(-34f * u, 0.2f * u + tailSway * 0.4f, -24f * u, -1.0f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfDarkFurPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // 3. Atletický trup horského vlka (hlboký hrudník, vtiahnuté slabiny, svalnaté bedrá)
        wolfPath.reset()
        wolfPath.moveTo(20f * u, -13.0f * u)
        wolfPath.cubicTo(11f * u, -15.5f * u, 2f * u, -11.0f * u, -7f * u, -11.5f * u)
        wolfPath.cubicTo(-16f * u, -12.0f * u, -24f * u, -9.5f * u, -27.5f * u, -2.5f * u)
        wolfPath.cubicTo(-29.5f * u, 3.5f * u, -24.5f * u, 9.0f * u, -18f * u, 8.5f * u)
        wolfPath.cubicTo(-10f * u, 7.0f * u, -4f * u, 6.2f * u, 4f * u, 10.5f * u)
        wolfPath.cubicTo(13f * u, 13.5f * u, 22f * u, 10.5f * u, 26f * u, 2.5f * u)
        wolfPath.quadTo(27f * u, -6.0f * u, 20f * u, -13.0f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfMidFurPaint)

        // Teplý hnedosivý bok (horský tón srsti na rebrách a stehnách)
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(14f * u, -6.5f * u)
        wolfAccentPath.quadTo(0f, -5.0f * u, -19f * u, -5.0f * u)
        wolfAccentPath.quadTo(-25f * u, 0.5f * u, -18f * u, 5.5f * u)
        wolfAccentPath.quadTo(-4f * u, 3.5f * u, 12f * u, 6.0f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfTawnyFurPaint)

        // Krémovo-biele brucho a spodná časť hrudníka
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(-17f * u, 6.5f * u)
        wolfAccentPath.cubicTo(-9f * u, 3.5f * u, -2f * u, 3.5f * u, 7f * u, 6.0f * u)
        wolfAccentPath.quadTo(17f * u, 8.0f * u, 24.5f * u, 1.5f * u)
        wolfAccentPath.cubicTo(21.5f * u, 10.0f * u, 13f * u, 13.0f * u, 4f * u, 10.2f * u)
        wolfAccentPath.cubicTo(-4f * u, 6.2f * u, -10f * u, 7.0f * u, -17f * u, 8.2f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfCreamFurPaint)

        // Tmavé horské sedlo pozdĺž chrbtice s chumáčmi srsti
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(20f * u, -13.0f * u)
        wolfAccentPath.cubicTo(11f * u, -15.5f * u, 2f * u, -11.0f * u, -7f * u, -11.5f * u)
        wolfAccentPath.cubicTo(-16f * u, -12.0f * u, -24f * u, -9.5f * u, -27.2f * u, -2.5f * u)
        wolfAccentPath.lineTo(-22f * u, -3.5f * u)
        wolfAccentPath.lineTo(-17f * u, -5.8f * u)
        wolfAccentPath.lineTo(-12f * u, -4.2f * u)
        wolfAccentPath.lineTo(-6f * u, -6.2f * u)
        wolfAccentPath.lineTo(1f * u, -4.0f * u)
        wolfAccentPath.lineTo(8f * u, -6.8f * u)
        wolfAccentPath.lineTo(14f * u, -5.0f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfDarkFurPaint)

        // Obrys trupu + jemný mesačný odlesk pozdĺž chrbta
        canvas.drawPath(wolfPath, wolfOutlinePaint)
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(18f * u, -13.4f * u)
        wolfAccentPath.cubicTo(10f * u, -15.0f * u, 1f * u, -11.0f * u, -8f * u, -11.3f * u)
        wolfAccentPath.quadTo(-17f * u, -11.5f * u, -23.5f * u, -7.2f * u)
        canvas.drawPath(wolfAccentPath, wolfRimPaint)

        // 4. Bližšie končatiny (osvetlené, so svalnatým stehnom/plecom a svetlým predkolením)
        drawWolfHindLeg(
            canvas = canvas,
            u = u,
            hipX = -21.5f * u,
            hipY = 2.5f * u,
            phase = p,
            moving = moving,
            idleReach = 0.14f,
            legPaint = wolfMidFurPaint,
            lowerPaint = wolfCreamFurPaint
        )
        drawWolfFrontLeg(
            canvas = canvas,
            u = u,
            shoulderX = 14.5f * u,
            shoulderY = 3.5f * u,
            phase = p + 3.1415927f,
            moving = moving,
            idleReach = -0.14f,
            legPaint = wolfSilverFurPaint,
            lowerPaint = wolfCreamFurPaint
        )

        // 5. Hustý zimný krčný golier / hriva horského vlka
        wolfPath.reset()
        wolfPath.moveTo(13f * u, -14.0f * u)
        wolfPath.lineTo(24f * u, -13.5f * u)
        wolfPath.lineTo(28f * u, -2.0f * u)
        wolfPath.lineTo(23.5f * u, 6.5f * u)
        wolfPath.lineTo(16.5f * u, 11.2f * u)
        wolfPath.lineTo(18.0f * u, 6.8f * u)
        wolfPath.lineTo(11.5f * u, 8.8f * u)
        wolfPath.lineTo(14.5f * u, 3.0f * u)
        wolfPath.lineTo(9.5f * u, 2.2f * u)
        wolfPath.lineTo(14.0f * u, -3.5f * u)
        wolfPath.lineTo(10.0f * u, -7.0f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfSilverFurPaint)

        // Svetlý krémový chumáč na hrudi
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(17.5f * u, -3.5f * u)
        wolfAccentPath.lineTo(27.5f * u, -2.0f * u)
        wolfAccentPath.lineTo(23.5f * u, 6.8f * u)
        wolfAccentPath.lineTo(16.5f * u, 11.0f * u)
        wolfAccentPath.lineTo(18.0f * u, 6.5f * u)
        wolfAccentPath.lineTo(13.5f * u, 7.2f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfCreamFurPaint)

        // Tmavá srsť na zátylku
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(13f * u, -14.0f * u)
        wolfAccentPath.lineTo(24f * u, -13.5f * u)
        wolfAccentPath.lineTo(22.5f * u, -7.0f * u)
        wolfAccentPath.lineTo(15.5f * u, -8.0f * u)
        wolfAccentPath.lineTo(11.5f * u, -7.2f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfDarkFurPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // 6. Realistická hlava vlka (s jemným kývaním pri behu)
        canvas.save()
        canvas.translate(23f * u, -10.5f * u + headBobY)
        canvas.rotate(headPitchDeg)

        // Vzdialenejšie špicaté ucho
        wolfPath.reset()
        wolfPath.moveTo(4.5f * u, -7.5f * u)
        wolfPath.lineTo(8.0f * u, -20.0f * u)
        wolfPath.lineTo(11.5f * u, -8.5f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfDarkFurPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // Silueta lebky, líca a dlhého špicatého ňufáka
        wolfPath.reset()
        wolfPath.moveTo(-2.5f * u, -4.5f * u)
        wolfPath.quadTo(4.0f * u, -10.5f * u, 12.5f * u, -7.5f * u) // čelo a nadočnicový oblúk
        wolfPath.lineTo(26.0f * u, -1.5f * u)                       // horná línia ňufáka
        wolfPath.quadTo(28.5f * u, 0.2f * u, 27.0f * u, 2.2f * u)   // špička nosa
        wolfPath.lineTo(22.5f * u, 4.0f * u)                        // horná pera
        wolfPath.lineTo(23.5f * u, 5.2f * u)                        // mierne pootvorená spodná čeľusť
        wolfPath.quadTo(18.0f * u, 7.6f * u, 11.5f * u, 7.0f * u)   // brada
        wolfPath.lineTo(4.0f * u, 9.2f * u)                         // strapaté líce (cheek ruff)
        wolfPath.lineTo(5.2f * u, 5.8f * u)
        wolfPath.lineTo(-1.0f * u, 6.2f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfMidFurPaint)

        // Teplý sivohnedý chrbát nosa a čelo
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(4.5f * u, -8.5f * u)
        wolfAccentPath.lineTo(13.0f * u, -7.0f * u)
        wolfAccentPath.lineTo(25.5f * u, -1.2f * u)
        wolfAccentPath.lineTo(22.0f * u, 1.5f * u)
        wolfAccentPath.lineTo(10.5f * u, -1.5f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfTawnyFurPaint)

        // Charakteristická biela/krémová vlčia maska na lícach a spodnej čeľusti
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(0.5f * u, 1.5f * u)
        wolfAccentPath.quadTo(9.0f * u, -1.5f * u, 16.5f * u, 1.8f * u)
        wolfAccentPath.lineTo(25.0f * u, 2.0f * u)
        wolfAccentPath.lineTo(22.5f * u, 4.0f * u)
        wolfAccentPath.lineTo(23.2f * u, 5.2f * u)
        wolfAccentPath.quadTo(17.5f * u, 7.4f * u, 11.5f * u, 6.8f * u)
        wolfAccentPath.lineTo(4.0f * u, 9.0f * u)
        wolfAccentPath.lineTo(5.0f * u, 5.6f * u)
        wolfAccentPath.lineTo(-0.8f * u, 6.0f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfCreamFurPaint)

        // Tmavá srsť na temene a nad okom
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(-2.0f * u, -4.5f * u)
        wolfAccentPath.quadTo(5.0f * u, -10.5f * u, 13.5f * u, -7.0f * u)
        wolfAccentPath.lineTo(16.0f * u, -4.5f * u)
        wolfAccentPath.quadTo(8.0f * u, -5.0f * u, 0.5f * u, -1.5f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfDarkFurPaint)

        // Obrys hlavy
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // Pootvorená papuľa s bielym tesákom
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(15.5f * u, 4.2f * u)
        wolfAccentPath.lineTo(23.8f * u, 3.5f * u)
        canvas.drawPath(wolfAccentPath, wolfOutlinePaint)

        wolfAccentPath.reset()
        wolfAccentPath.moveTo(21.2f * u, 3.6f * u)
        wolfAccentPath.lineTo(22.6f * u, 3.5f * u)
        wolfAccentPath.lineTo(21.7f * u, 5.9f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfHighlightFurPaint)

        // Čierny vlhký vlčí nos s drobným leskom
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(24.8f * u, -1.5f * u)
        wolfAccentPath.quadTo(28.5f * u, -0.5f * u, 27.6f * u, 2.0f * u)
        wolfAccentPath.lineTo(24.8f * u, 1.8f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfNosePaint)
        canvas.drawCircle(26.4f * u, -0.3f * u, 0.7f * u, wolfHighlightFurPaint)

        // Bližšie špicaté vlčie ucho so svetlým vnútrom
        wolfPath.reset()
        wolfPath.moveTo(-0.5f * u, -6.5f * u)
        wolfPath.lineTo(3.2f * u, -21.0f * u)
        wolfPath.lineTo(8.2f * u, -8.5f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfFarFurPaint)

        wolfAccentPath.reset()
        wolfAccentPath.moveTo(1.5f * u, -7.8f * u)
        wolfAccentPath.lineTo(3.6f * u, -17.2f * u)
        wolfAccentPath.lineTo(6.6f * u, -9.0f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfInnerEarPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // Prenikavé jantárové vlčie oko
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(10.8f * u, -3.2f * u)
        wolfAccentPath.quadTo(13.6f * u, -5.2f * u, 16.0f * u, -2.5f * u)
        wolfAccentPath.quadTo(13.5f * u, -1.2f * u, 10.8f * u, -3.2f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfNosePaint)
        canvas.drawCircle(13.4f * u, -3.2f * u, 1.55f * u, wolfEyeIrisPaint)
        canvas.drawCircle(13.7f * u, -3.2f * u, 0.75f * u, wolfNosePaint)
        canvas.drawCircle(12.9f * u, -3.7f * u, 0.45f * u, wolfHighlightFurPaint)

        canvas.restore() // koniec hlavy
        canvas.restore() // koniec tela
        canvas.restore() // koniec transformácie vlka
    }

    /**
     * Vykreslí kĺbovú prednú končatinu vlka (plece -> lakeť -> zápästie -> labka).
     */
    private fun drawWolfFrontLeg(
        canvas: Canvas,
        u: Float,
        shoulderX: Float,
        shoulderY: Float,
        phase: Float,
        moving: Boolean,
        idleReach: Float,
        legPaint: Paint,
        lowerPaint: Paint
    ) {
        val reach = if (moving) sin(phase.toDouble()).toFloat() else idleReach
        val tuck = if (moving) maxOf(0f, cos(phase.toDouble()).toFloat()) else 0f

        val elbowX = shoulderX - 3.0f * u + reach * 6.5f * u
        val elbowY = shoulderY + 10.5f * u - tuck * 2.5f * u
        val wristX = elbowX + 1.5f * u + reach * 10.5f * u - tuck * 4.5f * u
        val wristY = elbowY + 11.0f * u - tuck * 5.2f * u
        val pawX = wristX + 3.6f * u + reach * 2.2f * u
        val pawY = wristY + 2.8f * u

        // Horná svalnatá časť končatiny (plece -> lakeť)
        wolfLegPath.reset()
        wolfLegPath.moveTo(shoulderX - 5.2f * u, shoulderY - 2.0f * u)
        wolfLegPath.lineTo(shoulderX + 5.0f * u, shoulderY - 1.5f * u)
        wolfLegPath.lineTo(elbowX + 3.1f * u, elbowY)
        wolfLegPath.lineTo(elbowX - 3.2f * u, elbowY + 0.5f * u)
        wolfLegPath.close()
        canvas.drawPath(wolfLegPath, legPaint)
        canvas.drawPath(wolfLegPath, wolfOutlinePaint)

        // Štíhle predkolenie (lakeť -> zápästie -> labka)
        wolfLegPath.reset()
        wolfLegPath.moveTo(elbowX - 2.7f * u, elbowY - 1.0f * u)
        wolfLegPath.lineTo(elbowX + 2.6f * u, elbowY - 1.0f * u)
        wolfLegPath.lineTo(wristX + 1.9f * u, wristY)
        wolfLegPath.lineTo(pawX + 2.6f * u, pawY)
        wolfLegPath.quadTo(pawX, pawY + 1.8f * u, wristX - 2.0f * u, pawY + 0.6f * u)
        wolfLegPath.lineTo(wristX - 2.1f * u, wristY)
        wolfLegPath.close()
        canvas.drawPath(wolfLegPath, lowerPaint)
        canvas.drawPath(wolfLegPath, wolfOutlinePaint)

        // Tmavá labka s pazúrmi
        canvas.drawCircle(pawX + 0.5f * u, pawY + 0.2f * u, 2.1f * u, wolfDarkFurPaint)
    }

    /**
     * Vykreslí kĺbovú zadnú končatinu vlka (bedro -> koleno -> pätový kĺb -> labka).
     */
    private fun drawWolfHindLeg(
        canvas: Canvas,
        u: Float,
        hipX: Float,
        hipY: Float,
        phase: Float,
        moving: Boolean,
        idleReach: Float,
        legPaint: Paint,
        lowerPaint: Paint
    ) {
        val reach = if (moving) sin(phase.toDouble()).toFloat() else idleReach
        val tuck = if (moving) maxOf(0f, cos(phase.toDouble()).toFloat()) else 0f

        val kneeX = hipX + 4.5f * u + reach * 7.5f * u
        val kneeY = hipY + 8.8f * u - tuck * 2.8f * u
        val hockX = kneeX - 8.2f * u + reach * 4.5f * u
        val hockY = kneeY + 8.0f * u - tuck * 3.5f * u
        val pawX = hockX + 3.8f * u + reach * 7.2f * u
        val pawY = hockY + 9.8f * u - tuck * 2.5f * u

        // Silné vlčie stehno (bedro -> koleno -> pätový kĺb)
        wolfLegPath.reset()
        wolfLegPath.moveTo(hipX - 6.2f * u, hipY - 3.5f * u)
        wolfLegPath.lineTo(hipX + 5.8f * u, hipY - 1.5f * u)
        wolfLegPath.lineTo(kneeX + 3.4f * u, kneeY + 0.5f * u)
        wolfLegPath.lineTo(hockX + 2.4f * u, hockY + 0.5f * u)
        wolfLegPath.lineTo(hockX - 2.6f * u, hockY - 0.5f * u)
        wolfLegPath.quadTo(hipX - 7.5f * u, hipY + 6.5f * u, hipX - 6.2f * u, hipY - 3.5f * u)
        wolfLegPath.close()
        canvas.drawPath(wolfLegPath, legPaint)
        canvas.drawPath(wolfLegPath, wolfOutlinePaint)

        // Spodná časť nohy (pätový kĺb -> labka)
        wolfLegPath.reset()
        wolfLegPath.moveTo(hockX - 2.1f * u, hockY - 1.0f * u)
        wolfLegPath.lineTo(hockX + 2.2f * u, hockY - 0.6f * u)
        wolfLegPath.lineTo(pawX + 2.6f * u, pawY)
        wolfLegPath.quadTo(pawX, pawY + 1.8f * u, pawX - 3.2f * u, pawY + 0.6f * u)
        wolfLegPath.close()
        canvas.drawPath(wolfLegPath, lowerPaint)
        canvas.drawPath(wolfLegPath, wolfOutlinePaint)
    }
}
