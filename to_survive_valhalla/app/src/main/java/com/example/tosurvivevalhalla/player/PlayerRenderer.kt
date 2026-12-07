package com.example.tosurvivevalhalla.player

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Zodpovedá za vykresľovanie postavy hrdinu (vikingského lukostrelca).
 */
class PlayerRenderer {
    private val wolfShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6605080F")
        style = Paint.Style.FILL
    }
    private val wolfDustPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#44A5B0BE")
        style = Paint.Style.FILL
    }
    private val wolfNosePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#141519")
        style = Paint.Style.FILL
    }

    private val archerOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#161A22")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val archerCloakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B42828")
        style = Paint.Style.FILL
    }
    private val archerCloakShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7D1818")
        style = Paint.Style.FILL
    }
    private val archerCloakTrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DDA84A")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val archerTunicPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2F5873")
        style = Paint.Style.FILL
    }
    private val archerTunicLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#477B9B")
        style = Paint.Style.FILL
    }
    private val archerTunicDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1F3B4F")
        style = Paint.Style.FILL
    }
    private val archerFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CBC4B5")
        style = Paint.Style.FILL
    }
    private val archerFurShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8C8475")
        style = Paint.Style.FILL
    }
    private val archerLeatherPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6D4224")
        style = Paint.Style.FILL
    }
    private val archerLeatherDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#472A15")
        style = Paint.Style.FILL
    }
    private val archerLeatherStrapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7A4B2A")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val archerSkinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F0BA8C")
        style = Paint.Style.FILL
    }
    private val archerSkinShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CF9364")
        style = Paint.Style.FILL
    }
    private val archerBeardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D96F24")
        style = Paint.Style.FILL
    }
    private val archerBeardHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F39D4A")
        style = Paint.Style.FILL
    }
    private val archerSteelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#92A6BC")
        style = Paint.Style.FILL
    }
    private val archerSteelHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DCE8F5")
        style = Paint.Style.FILL
    }
    private val archerGoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E3B44C")
        style = Paint.Style.FILL
    }
    private val archerBowWoodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#A66734")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val archerBowHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DFAA6E")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val archerBowStringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EAE4D4")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val archerArrowShaftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#C6975E")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val archerArrowFletchingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#C62828")
        style = Paint.Style.FILL
    }
    private val archerArrowFletchingTipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F4ECD8")
        style = Paint.Style.FILL
    }
    private val archerArrowTipLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EAF4FF")
        style = Paint.Style.FILL
    }
    private val archerEyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4FC3F7")
        style = Paint.Style.FILL
    }
    private val slowFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4438BDF8")
        style = Paint.Style.FILL
    }
    private val slowRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#BB7DD3FC")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val archerPath = Path()
    private val archerAccentPath = Path()
    private val archerBowPath = Path()
    private val archerShadowRect = RectF()
    private val archerTempRect = RectF()

    /**
     * Vykreslí postavu hráča ako detailného vikingského lukostrelca s plynulou animáciou behu a dýchania.
     */
    fun drawVikingArcher(canvas: Canvas, player: Player, spriteSize: Float) {
        val u = spriteSize / 100f
        val p = player.animTime
        val moving = player.isMoving
        val strideSin = sin(p.toDouble()).toFloat()
        val strideCos = cos(p.toDouble()).toFloat()

        // Pri behu postava dvakrát za cyklus jemne odpruží a nakloní sa dopredu; pri státí pokojne dýcha
        val bodyBobY = if (moving) -abs(strideSin) * 4.4f * u else strideSin * 1.35f * u
        val bodyLeanDeg = if (moving) 7.5f + strideCos * 2.2f else strideSin * 0.8f
        val cloakFlutter = sin((p - 0.9f).toDouble()).toFloat() * (if (moving) 6.5f else 2.2f) * u
        val bowSwayY = sin((p - 0.5f).toDouble()).toFloat() * (if (moving) 2.2f else 1.1f) * u

        archerOutlinePaint.strokeWidth = 1.6f * u
        archerCloakTrimPaint.strokeWidth = 1.7f * u

        canvas.save()
        canvas.translate(player.x, player.y)
        if (!player.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        // 0. Tieň na zemi + jemný prach za čižmami pri behu + vizuál spomalenia
        if (player.isSlowed) {
            val slowPulse = 0.85f + 0.15f * sin((p * 2.2f).toDouble()).toFloat()
            archerShadowRect.set(
                -34f * u * slowPulse,
                34f * u,
                34f * u * slowPulse,
                51f * u
            )
            slowFillPaint.alpha = (75 * slowPulse).toInt().coerceIn(0, 110)
            canvas.drawOval(archerShadowRect, slowFillPaint)
            slowRingPaint.strokeWidth = 2.2f * u
            slowRingPaint.alpha = (165 * slowPulse).toInt().coerceIn(0, 210)
            canvas.drawOval(archerShadowRect, slowRingPaint)
        }

        val shadowScale = if (moving) 1f - 0.08f * abs(strideSin) else 1f
        archerShadowRect.set(
            -25f * u * shadowScale,
            39.5f * u,
            25f * u * shadowScale,
            47.5f * u
        )
        canvas.drawOval(archerShadowRect, wolfShadowPaint)

        if (moving) {
            val dustPhase = ((p / 3.1415927f) % 1f + 1f) % 1f
            wolfDustPaint.alpha = ((1f - dustPhase) * 90f).toInt().coerceIn(0, 90)
            canvas.drawCircle(
                (-16f - dustPhase * 18f) * u,
                (42f - dustPhase * 4.5f) * u,
                (2.2f + dustPhase * 2.8f) * u,
                wolfDustPaint
            )
        }

        // --- TELO, PLÁŠŤ, KONČATINY A LUK ---
        canvas.save()
        canvas.translate(0f, bodyBobY)

        // 1. Vlajúci karmínový vikingský plášť (za postavou)
        val cloakTrailX = if (moving) -39f * u else -26f * u
        val cloakBottomY = if (moving) 27f * u else 33f * u
        archerPath.reset()
        archerPath.moveTo(-7f * u, -17f * u)
        archerPath.quadTo(-20f * u, -6f * u + cloakFlutter * 0.35f, cloakTrailX, cloakBottomY + cloakFlutter * 0.7f)
        archerPath.quadTo(-22f * u, cloakBottomY + 6.5f * u + cloakFlutter * 0.4f, -4f * u, 25f * u)
        archerPath.lineTo(-2f * u, -12f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerCloakPaint)

        // Vnútorný tieň plášťa
        archerAccentPath.reset()
        archerAccentPath.moveTo(-5f * u, -12f * u)
        archerAccentPath.quadTo(-16f * u, 5f * u + cloakFlutter * 0.25f, cloakTrailX + 7f * u, cloakBottomY + 2f * u + cloakFlutter * 0.55f)
        archerAccentPath.quadTo(-17f * u, cloakBottomY + 5f * u + cloakFlutter * 0.35f, -4f * u, 25f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerCloakShadowPaint)

        // Zlatý lem spodného okraja plášťa
        archerAccentPath.reset()
        archerAccentPath.moveTo(cloakTrailX + 1.5f * u, cloakBottomY + cloakFlutter * 0.7f)
        archerAccentPath.quadTo(-22f * u, cloakBottomY + 5.5f * u + cloakFlutter * 0.4f, -5.5f * u, 24.5f * u)
        canvas.drawPath(archerAccentPath, archerCloakTrimPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)

        // 2. Kožený tulec na chrbte so šípmi s karmínovými letkami
        canvas.save()
        canvas.rotate(bodyLeanDeg * 0.85f)
        // Šípy trčiace z tulca nad zadným ramenom
        val quiverArrowShaftPaint = archerArrowShaftPaint.apply { strokeWidth = 2.1f * u }
        for (i in 0..2) {
            val ox = (-15.5f - i * 3.2f) * u
            val oy = (-26.5f + i * 2.0f) * u
            canvas.drawLine(ox, oy, ox + 7.5f * u, oy + 12f * u, quiverArrowShaftPaint)
            // Karmínová letka so slonovinovou špičkou
            archerAccentPath.reset()
            archerAccentPath.moveTo(ox - 1.2f * u, oy - 2.2f * u)
            archerAccentPath.lineTo(ox + 3.4f * u, oy - 3.6f * u)
            archerAccentPath.lineTo(ox + 3.8f * u, oy + 2.8f * u)
            archerAccentPath.lineTo(ox - 2.6f * u, oy + 2.4f * u)
            archerAccentPath.close()
            canvas.drawPath(archerAccentPath, archerArrowFletchingPaint)
            canvas.drawCircle(ox + 0.5f * u, oy - 1.5f * u, 1.2f * u, archerArrowFletchingTipPaint)
        }
        // Telo koženého tulca
        archerPath.reset()
        archerPath.moveTo(-18.5f * u, -17.5f * u)
        archerPath.lineTo(-9.5f * u, -21.5f * u)
        archerPath.lineTo(-4.0f * u, 2.5f * u)
        archerPath.lineTo(-12.5f * u, 4.5f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerLeatherPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)
        canvas.restore()

        // 3. Animované nohy v kožených vikingských čižmách s kožušinovým lemom
        // Vzdialenejšia noha
        drawArcherLeg(
            canvas = canvas,
            u = u,
            hipX = 4.5f * u,
            hipY = 15.5f * u,
            phase = p + 3.1415927f,
            moving = moving,
            idleOffset = 0.28f,
            trouserPaint = archerTunicDarkPaint,
            bootPaint = archerLeatherDarkPaint
        )
        // Bližšia noha
        drawArcherLeg(
            canvas = canvas,
            u = u,
            hipX = -4.5f * u,
            hipY = 15.5f * u,
            phase = p,
            moving = moving,
            idleOffset = -0.26f,
            trouserPaint = archerTunicPaint,
            bootPaint = archerLeatherPaint
        )

        // --- HORNÁ ČASŤ TELA (s náklonom pri behu) ---
        canvas.save()
        canvas.rotate(bodyLeanDeg)

        // 4. Zadná (napínacia) ruka smerujúca k tetive
        val drawHandX = (13.5f - (if (moving) strideSin * 2.5f else 0f)) * u
        val drawHandY = (-1.5f + bowSwayY * 0.6f) * u
        archerPath.reset()
        archerPath.moveTo(4f * u, -11f * u)
        archerPath.lineTo(10f * u, -10f * u)
        archerPath.lineTo(drawHandX + 2.5f * u, drawHandY + 2.5f * u)
        archerPath.lineTo(drawHandX - 2.5f * u, drawHandY - 2.5f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerTunicDarkPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)
        canvas.drawCircle(drawHandX, drawHandY, 3.6f * u, archerLeatherDarkPaint)

        // 5. Trup – severská tunika, kožený popruh tulca a opasok so zlatou prackou
        archerPath.reset()
        archerPath.moveTo(-12.5f * u, -15.5f * u)
        archerPath.lineTo(12.0f * u, -15.5f * u)
        archerPath.lineTo(13.5f * u, 13.5f * u)
        archerPath.lineTo(15.5f * u, 22.0f * u)
        archerPath.quadTo(0f, 25.0f * u, -15.5f * u, 21.5f * u)
        archerPath.lineTo(-12.5f * u, 13.5f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerTunicPaint)

        // Predný svetlejší panel tuniky
        archerAccentPath.reset()
        archerAccentPath.moveTo(-2f * u, -15.0f * u)
        archerAccentPath.lineTo(11.5f * u, -15.0f * u)
        archerAccentPath.lineTo(12.8f * u, 13.0f * u)
        archerAccentPath.lineTo(-1f * u, 13.0f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerTunicLightPaint)

        // Diagonálny kožený popruh tulca cez hruď
        archerLeatherStrapPaint.strokeWidth = 4.4f * u
        canvas.drawLine(-10.5f * u, -13.5f * u, 11.0f * u, 10.5f * u, archerLeatherStrapPaint)

        // Kožený opasok + zlatá vikingská pracka
        archerAccentPath.reset()
        archerAccentPath.addRect(-13.2f * u, 9.2f * u, 13.6f * u, 14.5f * u, Path.Direction.CW)
        canvas.drawPath(archerAccentPath, archerLeatherDarkPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)

        archerAccentPath.reset()
        archerTempRect.set(-1.5f * u, 8.6f * u, 7.5f * u, 15.1f * u)
        archerAccentPath.addRoundRect(archerTempRect, 1.5f * u, 1.5f * u, Path.Direction.CW)
        canvas.drawPath(archerAccentPath, archerGoldPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)

        // Obrys trupu
        canvas.drawPath(archerPath, archerOutlinePaint)

        // 6. Vlčí kožušinový golier cez ramená (typický pre severského lovca)
        archerPath.reset()
        archerPath.moveTo(-16.5f * u, -11.5f * u)
        archerPath.quadTo(-14.5f * u, -19.5f * u, -4f * u, -18.5f * u)
        archerPath.lineTo(10.5f * u, -18.0f * u)
        archerPath.quadTo(17.5f * u, -15.5f * u, 15.5f * u, -8.5f * u)
        archerPath.lineTo(10.5f * u, -11.0f * u)
        archerPath.lineTo(6.5f * u, -6.2f * u)
        archerPath.lineTo(1.5f * u, -9.8f * u)
        archerPath.lineTo(-4.5f * u, -5.8f * u)
        archerPath.lineTo(-9.5f * u, -10.0f * u)
        archerPath.lineTo(-14.0f * u, -6.8f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerFurPaint)

        // Tieňovanie kožušiny
        archerAccentPath.reset()
        archerAccentPath.moveTo(-15.5f * u, -11.0f * u)
        archerAccentPath.lineTo(-9.5f * u, -10.0f * u)
        archerAccentPath.lineTo(-4.5f * u, -5.8f * u)
        archerAccentPath.lineTo(1.5f * u, -9.8f * u)
        archerAccentPath.lineTo(6.5f * u, -6.2f * u)
        archerAccentPath.lineTo(14.5f * u, -9.5f * u)
        archerAccentPath.lineTo(11.0f * u, -13.0f * u)
        archerAccentPath.lineTo(-11.0f * u, -13.5f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerFurShadowPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)

        // 7. Hlava – vikingská prilba (Spangenhelm s nánosníkom), tvár a medeno-zlatá brada
        canvas.save()
        canvas.translate(1.0f * u, -27.5f * u + (if (moving) strideCos * 1.0f * u else 0f))

        // Tvár
        canvas.drawCircle(1.5f * u, 2.0f * u, 10.2f * u, archerSkinPaint)
        // Jemný tieň líca
        archerAccentPath.reset()
        archerTempRect.set(-8.5f * u, -8.0f * u, 11.5f * u, 12.0f * u)
        archerAccentPath.addArc(archerTempRect, 120f, 100f)
        canvas.drawPath(archerAccentPath, archerSkinShadowPaint)
        canvas.drawCircle(1.5f * u, 2.0f * u, 10.2f * u, archerOutlinePaint)

        // Sústreďujúce sa oko lukostrelca smerujúce vpred
        canvas.drawCircle(6.2f * u, 1.2f * u, 2.2f * u, archerArrowFletchingTipPaint)
        canvas.drawCircle(6.8f * u, 1.2f * u, 1.25f * u, archerEyePaint)
        canvas.drawCircle(7.0f * u, 1.2f * u, 0.55f * u, wolfNosePaint)
        // Prísne obočie
        canvas.drawLine(3.6f * u, -1.5f * u, 9.2f * u, -0.5f * u, archerOutlinePaint)

        // Hustá zapletaná medená vikingská brada a fúzy
        val beardBob = if (moving) strideSin * 1.2f * u else 0f
        archerPath.reset()
        archerPath.moveTo(-6.5f * u, 4.5f * u)
        archerPath.lineTo(10.8f * u, 5.2f * u)
        archerPath.quadTo(12.5f * u, 11.5f * u, 7.0f * u, 16.5f * u + beardBob)
        archerPath.lineTo(3.5f * u, 19.5f * u + beardBob)
        archerPath.lineTo(0.2f * u, 16.0f * u + beardBob)
        archerPath.lineTo(-4.0f * u, 17.8f * u + beardBob)
        archerPath.quadTo(-9.0f * u, 12.0f * u, -6.5f * u, 4.5f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerBeardPaint)

        // Svetlé pramene brady
        archerAccentPath.reset()
        archerAccentPath.moveTo(1.0f * u, 6.2f * u)
        archerAccentPath.lineTo(8.5f * u, 6.5f * u)
        archerAccentPath.lineTo(5.2f * u, 15.5f * u + beardBob)
        archerAccentPath.lineTo(2.0f * u, 14.0f * u + beardBob)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerBeardHighlightPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)

        // Oceľová vikingská prilba (Spangenhelm) s bronzovým lemom a nánosníkom
        archerPath.reset()
        archerPath.moveTo(-10.5f * u, -1.5f * u)
        archerPath.cubicTo(-10.5f * u, -14.5f * u, 11.5f * u, -14.5f * u, 12.5f * u, -1.5f * u)
        archerPath.quadTo(1.5f * u, -4.5f * u, -10.5f * u, -1.5f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerSteelPaint)

        // Lesklý odlesk kupoly prilby
        archerAccentPath.reset()
        archerAccentPath.moveTo(-3.5f * u, -11.5f * u)
        archerAccentPath.quadTo(4.5f * u, -12.0f * u, 8.2f * u, -4.2f * u)
        archerAccentPath.quadTo(2.0f * u, -5.5f * u, -3.5f * u, -11.5f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerSteelHighlightPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)

        // Malý špicatý hrebeň / krídelko na boku prilby
        archerAccentPath.reset()
        archerAccentPath.moveTo(-8.0f * u, -5.0f * u)
        archerAccentPath.quadTo(-15.5f * u, -12.0f * u, -11.5f * u, -18.5f * u)
        archerAccentPath.quadTo(-9.0f * u, -12.0f * u, -4.0f * u, -9.0f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerSteelHighlightPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)

        // Bronzový lem čela a stredový nánosník (nasal guard)
        archerAccentPath.reset()
        archerAccentPath.moveTo(-10.8f * u, -3.8f * u)
        archerAccentPath.quadTo(1.5f * u, -6.2f * u, 12.8f * u, -3.5f * u)
        archerAccentPath.lineTo(12.4f * u, -0.8f * u)
        archerAccentPath.quadTo(1.5f * u, -3.4f * u, -10.4f * u, -0.8f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerGoldPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)

        // Nánosník prilby
        archerAccentPath.reset()
        archerTempRect.set(8.6f * u, -4.0f * u, 11.4f * u, 4.5f * u)
        archerAccentPath.addRoundRect(archerTempRect, 1.0f * u, 1.0f * u, Path.Direction.CW)
        canvas.drawPath(archerAccentPath, archerGoldPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)

        canvas.restore() // koniec hlavy

        // 8. Predná ruka s koženým chráničom predlaktia a veľký vikingský reflexný luk so šípom
        val bowX = 24.5f * u
        val bowY = -3.0f * u + bowSwayY

        // Predná ruka siahajúca k rukoväti luku
        archerPath.reset()
        archerPath.moveTo(-7.5f * u, -10.5f * u)
        archerPath.lineTo(-1.0f * u, -12.5f * u)
        archerPath.lineTo(bowX - 1.5f * u, bowY - 2.6f * u)
        archerPath.lineTo(bowX - 1.5f * u, bowY + 3.0f * u)
        archerPath.lineTo(-4.0f * u, -3.0f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerTunicPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)

        // Kožený chránič predlaktia (bracer) so zlatými pásikmi
        archerAccentPath.reset()
        archerAccentPath.moveTo(6.5f * u, -8.5f * u)
        archerAccentPath.lineTo(bowX - 2.5f * u, bowY - 2.6f * u)
        archerAccentPath.lineTo(bowX - 2.5f * u, bowY + 2.8f * u)
        archerAccentPath.lineTo(6.5f * u, -2.2f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerLeatherPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)

        // Vikingský reflexný luk (Recurve War-Bow)
        val topTipX = bowX - 6.5f * u
        val topTipY = bowY - 26.5f * u
        val botTipX = bowX - 6.5f * u
        val botTipY = bowY + 26.5f * u
        val stringPullX = drawHandX - 1.5f * u
        val stringPullY = bowY + 1.0f * u

        // Napnutá tetiva (mierne pritiahnutá k zadnej ruke)
        archerBowStringPaint.strokeWidth = 1.4f * u
        canvas.drawLine(topTipX, topTipY, stringPullX, stringPullY, archerBowStringPaint)
        canvas.drawLine(stringPullX, stringPullY, botTipX, botTipY, archerBowStringPaint)

        // Telo tisového luku (vonkajší tmavý obrys + drevo + svetlá hrana)
        archerBowPath.reset()
        archerBowPath.moveTo(topTipX, topTipY)
        archerBowPath.cubicTo(bowX + 4.5f * u, bowY - 19f * u, bowX + 3.5f * u, bowY - 7f * u, bowX, bowY)
        archerBowPath.cubicTo(bowX + 3.5f * u, bowY + 7f * u, bowX + 4.5f * u, bowY + 19f * u, botTipX, botTipY)

        archerOutlinePaint.strokeWidth = 6.2f * u
        canvas.drawPath(archerBowPath, archerOutlinePaint)
        archerBowWoodPaint.strokeWidth = 4.0f * u
        canvas.drawPath(archerBowPath, archerBowWoodPaint)
        archerBowHighlightPaint.strokeWidth = 1.4f * u
        canvas.drawPath(archerBowPath, archerBowHighlightPaint)
        archerOutlinePaint.strokeWidth = 1.6f * u

        // Rohovinové končeky luku (horn nocks)
        canvas.drawCircle(topTipX, topTipY, 2.0f * u, archerArrowFletchingTipPaint)
        canvas.drawCircle(botTipX, botTipY, 2.0f * u, archerArrowFletchingTipPaint)

        // Založený pripravený šíp na tetive (v zhode s dizajnom letiaceho šípu)
        archerArrowShaftPaint.strokeWidth = 2.4f * u
        canvas.drawLine(stringPullX, stringPullY, bowX + 14.5f * u, bowY + 0.5f * u, archerArrowShaftPaint)

        // Malá karmínová letka na konci založeného šípu
        archerAccentPath.reset()
        archerAccentPath.moveTo(stringPullX + 5.0f * u, stringPullY)
        archerAccentPath.lineTo(stringPullX - 1.5f * u, stringPullY - 3.6f * u)
        archerAccentPath.lineTo(stringPullX - 3.0f * u, stringPullY)
        archerAccentPath.lineTo(stringPullX - 1.5f * u, stringPullY + 3.6f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerArrowFletchingPaint)

        // Oceľový hrot založeného šípu
        archerAccentPath.reset()
        archerAccentPath.moveTo(bowX + 20.5f * u, bowY + 0.5f * u)
        archerAccentPath.lineTo(bowX + 12.0f * u, bowY - 3.6f * u)
        archerAccentPath.lineTo(bowX + 13.8f * u, bowY + 0.5f * u)
        archerAccentPath.lineTo(bowX + 12.0f * u, bowY + 4.6f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerArrowTipLightPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)

        // Ruka pevne zvierajúca rukoväť luku
        canvas.drawCircle(bowX - 0.5f * u, bowY + 0.5f * u, 3.8f * u, archerLeatherDarkPaint)
        canvas.drawCircle(bowX - 0.5f * u, bowY + 0.5f * u, 3.8f * u, archerOutlinePaint)

        canvas.restore() // koniec hornej časti tela
        canvas.restore() // koniec bodyBobY
        canvas.restore() // koniec transformácie hráča
    }

    /**
     * Vykreslí animovanú nohu vikingského lukostrelca (stehno -> koleno -> čižma s kožušinovým lemom).
     */
    private fun drawArcherLeg(
        canvas: Canvas,
        u: Float,
        hipX: Float,
        hipY: Float,
        phase: Float,
        moving: Boolean,
        idleOffset: Float,
        trouserPaint: Paint,
        bootPaint: Paint
    ) {
        val swing = if (moving) sin(phase.toDouble()).toFloat() else idleOffset
        val lift = if (moving) maxOf(0f, cos(phase.toDouble()).toFloat()) else 0f

        val kneeX = hipX + swing * 9.5f * u + (if (moving) 2.5f * u else 0f)
        val kneeY = hipY + 11.5f * u - lift * 4.0f * u
        val footX = hipX + swing * 15.5f * u - lift * 3.5f * u
        val footY = hipY + 24.5f * u - lift * 7.5f * u

        // Nohavica (bedro -> koleno)
        archerPath.reset()
        archerPath.moveTo(hipX - 4.8f * u, hipY - 1.5f * u)
        archerPath.lineTo(hipX + 4.8f * u, hipY - 1.5f * u)
        archerPath.lineTo(kneeX + 4.0f * u, kneeY + 1.0f * u)
        archerPath.lineTo(kneeX - 4.0f * u, kneeY + 1.0f * u)
        archerPath.close()
        canvas.drawPath(archerPath, trouserPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)

        // Kožená čižma (koleno -> chodidlo)
        archerPath.reset()
        archerPath.moveTo(kneeX - 3.6f * u, kneeY)
        archerPath.lineTo(kneeX + 3.6f * u, kneeY)
        archerPath.lineTo(footX + 3.5f * u, footY - 1.2f * u)
        archerPath.lineTo(footX + 7.2f * u, footY + 2.2f * u)
        archerPath.quadTo(footX + 2.0f * u, footY + 4.2f * u, footX - 4.2f * u, footY + 2.8f * u)
        archerPath.close()
        canvas.drawPath(archerPath, bootPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)

        // Kožušinový lem na vrchu čižmy
        archerAccentPath.reset()
        archerTempRect.set(kneeX - 4.2f * u, kneeY - 1.8f * u, kneeX + 4.2f * u, kneeY + 2.6f * u)
        archerAccentPath.addRoundRect(archerTempRect, 1.6f * u, 1.6f * u, Path.Direction.CW)
        canvas.drawPath(archerAccentPath, archerFurPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)
    }
}
