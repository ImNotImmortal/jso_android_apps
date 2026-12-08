package com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf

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
 * Zodpovedá za vykresľovanie nepriateľa WildWolf podľa modelu „Besný lovec“ (Feral Timber Alpha):
 * - nízky prikrčený lovecký cval s hlavou v línii chrbtice
 * - dozadu sklopené uši a zubatá naježená srsť na kohútiku a chrbte
 * - rozďavená vrčiaca papuľa s hornými aj spodnými tesákmi, slinami a chňapnutím pri útoku
 * - tmavá studená lesná paleta s mesačným rim-lightom pre vysoký kontrast na tmavom pozadí
 */
class WildWolfRenderer {
    // Predalokované štetce a cesty pre nulovú alokáciu pamäte v render slučke
    private val wolfShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7704080C")
        style = Paint.Style.FILL
    }
    private val wolfDustPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#488E99A6")
        style = Paint.Style.FILL
    }
    private val wolfOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0D1014")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val wolfWrinklePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0D1014")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val wolfRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9AB0C4")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val wolfDarkFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#181B20")
        style = Paint.Style.FILL
    }
    private val wolfFarFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2A2E35")
        style = Paint.Style.FILL
    }
    private val wolfMidFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#454B54")
        style = Paint.Style.FILL
    }
    private val wolfFlankFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5E6570")
        style = Paint.Style.FILL
    }
    private val wolfBellyFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#777E87")
        style = Paint.Style.FILL
    }
    private val wolfRuffFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#68707A")
        style = Paint.Style.FILL
    }
    private val wolfInnerMouthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6B1219")
        style = Paint.Style.FILL
    }
    private val wolfGumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#261216")
        style = Paint.Style.FILL
    }
    private val wolfToothPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F4F3EC")
        style = Paint.Style.FILL
    }
    private val wolfClawPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CFC9B8")
        style = Paint.Style.FILL
    }
    private val wolfNosePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0E1013")
        style = Paint.Style.FILL
    }
    private val wolfEyeIrisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F5A623")
        style = Paint.Style.FILL
    }
    private val wolfEyeGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#55F5A623")
        style = Paint.Style.FILL
    }
    private val wolfSalivaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CCEEF4F8")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    // Mäkké radiálne gradienty pre pulzujúcu červenú auru buffu zvnútra von (bez tvrdých obvodových kruhov)
    private val howlRageBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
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
    private val howlRageWavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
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
    private val howlRageCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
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

    private val wolfPath = Path()
    private val wolfAccentPath = Path()
    private val wolfLegPath = Path()
    private val wolfShadowRect = RectF()

    /**
     * Vykreslí divokého vlka WildWolf (model Besný lovec).
     */
    fun drawWildWolf(canvas: Canvas, enemy: Enemy, spriteSize: Float) {
        val u = (spriteSize * 1.18f) / 100f
        val p = enemy.animTime
        val moving = enemy.isMoving
        val strideSin = sin(p.toDouble()).toFloat()
        val strideCos = cos(p.toDouble()).toFloat()

        // Dynamika výpadu a chňapnutia čeľusťou pri boji zblízka (synchronizované s attackCooldownTimer)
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

        // Pohyb tela: prikrčený natiahnutý cval pri behu, napätý predátorský výpad pri hryzení
        val bodyBobY = if (moving) -strideSin * 3.4f * u else strideSin * 1.1f * u
        val bodyPitchDeg = if (moving) strideCos * 5.0f + 1.5f else 2.5f + biteSnap * 4.0f + strideSin * 1.2f
        val lungeX = if (!moving) biteSnap * 4.5f * u else 0f
        val tailSway = sin((p - 1.1f).toDouble()).toFloat() * (if (moving) 4.2f else 2.4f) * u
        val headBobY = sin((p - 0.65f).toDouble()).toFloat() * (if (moving) 1.8f else 1.0f) * u
        val headPitchDeg = 4.0f + sin((p - 0.8f).toDouble()).toFloat() * (if (moving) 2.5f else 1.8f) + biteSnap * 4.5f

        // Otvorenie čeľuste (pri behu rozďavené vrčanie, pri čerstvom uhryznutí rýchle sklapnutie)
        val jawOpen = if (moving) {
            0.94f + 0.12f * sin((p - 0.5f).toDouble()).toFloat()
        } else if (biteSnap > 0f) {
            1.05f - biteSnap * 0.75f
        } else {
            0.96f + 0.14f * sin((p * 1.4f).toDouble()).toFloat()
        }

        wolfOutlinePaint.strokeWidth = 1.45f * u
        wolfWrinklePaint.strokeWidth = 1.1f * u
        wolfRimPaint.strokeWidth = 1.35f * u
        wolfSalivaPaint.strokeWidth = 0.9f * u

        canvas.save()
        canvas.translate(enemy.x, enemy.y)
        if (!enemy.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        // 0. Tieň na zemi + červená zúrivá žiara pulzujúca zvnútra von pri buffe zo zavytia bossa
        val shadowScale = if (moving) 1f + 0.11f * abs(strideSin) else 1f
        if (enemy.isHowlBuffActive) {
            drawInsideOutRagePulse(
                canvas = canvas,
                centerY = 26f * u,
                baseRx = 72f * u,
                baseRy = 38f * u,
                pulseTime = (10f - enemy.howlBuffRemainingSeconds).coerceAtLeast(0f)
            )
        }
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
            val dustAlpha = ((1f - dustPhase) * 92f).toInt().coerceIn(0, 92)
            wolfDustPaint.alpha = dustAlpha
            val dx1 = (-33f - dustPhase * 18f) * u
            val dy1 = (27.5f - dustPhase * 4.8f) * u
            canvas.drawCircle(dx1, dy1, (2.4f + dustPhase * 3.0f) * u, wolfDustPaint)
            val dx2 = (-20f - dustPhase * 14f) * u
            val dy2 = (28.5f - dustPhase * 3.2f) * u
            canvas.drawCircle(dx2, dy2, (1.8f + dustPhase * 2.2f) * u, wolfDustPaint)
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

        // 2. Strapatý, nízko natiahnutý zježený chvost (agresívny zubatý tvar)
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

        // Tmavá horná hrana chvosta a čierna špička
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

        // 3. Trup divokého predátora (vysoké plecia s naježenou srsťou, hlboký hrudník, vtiahnuté slabiny)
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

        // Osvetlená bočná rovina srsti na rebrách
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(15f * u, -8.0f * u)
        wolfAccentPath.lineTo(-22f * u, -5.5f * u)
        wolfAccentPath.lineTo(-24f * u, 3.5f * u)
        wolfAccentPath.lineTo(-12f * u, 3.2f * u)
        wolfAccentPath.lineTo(12f * u, 7.0f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfFlankFurPaint)

        // Tlmená spodná línia brucha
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

        // Obrys trupu + mesačný rim-light po hornej naježenej línii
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

        // 4. Bližšie končatiny (svalnaté, zježené lakte a ostré pazúry)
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

        // 5. Agresívna naježená šijová hriva (ostré ostne smerujúce dozadu)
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

        // Tmavá srsť na zátylku
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(13f * u, -14.0f * u)
        wolfAccentPath.lineTo(24f * u, -10.5f * u)
        wolfAccentPath.lineTo(23f * u, -5.0f * u)
        wolfAccentPath.lineTo(14.5f * u, -6.5f * u)
        wolfAccentPath.lineTo(5.5f * u, -8.5f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfDarkFurPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // 6. Divoká agresívna hlava (nízko vysunutá vpred, plochá lebka, sklopené uši, vrčiaca tlama)
        canvas.save()
        canvas.translate(25.5f * u, -6.5f * u + headBobY)
        canvas.rotate(headPitchDeg)

        // Vzdialenejšie ucho sklopené šikmo dozadu
        wolfPath.reset()
        wolfPath.moveTo(3.5f * u, -7.2f * u)
        wolfPath.lineTo(-4.0f * u, -16.8f * u)
        wolfPath.lineTo(9.2f * u, -8.5f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfDarkFurPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // Rozsah otvorenia spodnej čeľuste
        val jawDropY = 4.0f + 6.0f * jawOpen

        // Vnútro rozďavenej papule (tmavočervený hltan)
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

        // Spodné ostré tesáky a zuby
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

        // Horná lebka, dlhý plochý vlčí ňufák a strapatý lícny golier
        wolfPath.reset()
        wolfPath.moveTo(-3.5f * u, -4.5f * u)
        wolfPath.lineTo(4.5f * u, -9.8f * u)
        wolfPath.lineTo(13.5f * u, -8.2f * u)
        wolfPath.lineTo(28.5f * u, -3.2f * u)
        wolfPath.lineTo(30.0f * u, -0.5f * u)
        wolfPath.lineTo(27.0f * u, 2.2f * u)
        // Vyhrnutý vrčiaci horný pysk
        wolfPath.lineTo(22.5f * u, 1.0f * u)
        wolfPath.lineTo(18.0f * u, 2.4f * u)
        wolfPath.lineTo(12.5f * u, 1.2f * u)
        wolfPath.lineTo(8.5f * u, 4.8f * u)
        // Zubaté strapaté líce
        wolfPath.lineTo(2.5f * u, 10.2f * u)
        wolfPath.lineTo(4.0f * u, 6.2f * u)
        wolfPath.lineTo(-2.5f * u, 7.8f * u)
        wolfPath.lineTo(0.2f * u, 3.2f * u)
        wolfPath.lineTo(-5.2f * u, 2.0f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfMidFurPaint)

        // Tmavé zamračené čelo a chrbát ňufáka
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

        // Drsná zježená lícna hrana
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(0.5f * u, 2.0f * u)
        wolfAccentPath.lineTo(9.5f * u, 1.5f * u)
        wolfAccentPath.lineTo(8.5f * u, 4.8f * u)
        wolfAccentPath.lineTo(2.5f * u, 10.2f * u)
        wolfAccentPath.lineTo(4.0f * u, 6.2f * u)
        wolfAccentPath.lineTo(-2.5f * u, 7.8f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfFlankFurPaint)

        // Obrys hlavy + mesačný rim-light na čele a nose
        canvas.drawPath(wolfPath, wolfOutlinePaint)
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(4.5f * u, -9.8f * u)
        wolfAccentPath.lineTo(13.5f * u, -8.2f * u)
        wolfAccentPath.lineTo(27.5f * u, -3.3f * u)
        canvas.drawPath(wolfAccentPath, wolfRimPaint)

        // Tmavé horné ďasno
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(13.0f * u, 0.9f * u)
        wolfAccentPath.lineTo(26.5f * u, 1.0f * u)
        wolfAccentPath.lineTo(25.5f * u, 2.4f * u)
        wolfAccentPath.lineTo(12.5f * u, 2.2f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfGumPaint)

        // Vrásky vrčania na ňufáku
        canvas.drawLine(17.5f * u, -3.8f * u, 21.0f * u, -2.0f * u, wolfWrinklePaint)
        canvas.drawLine(20.5f * u, -3.2f * u, 23.5f * u, -1.6f * u, wolfWrinklePaint)

        // Horné ostré tesáky (dlhý očný zub + rad bočných zubov)
        drawFang(canvas, 23.8f * u, 1.8f * u, 26.6f * u, 1.9f * u, 25.0f * u, 8.2f * u)
        drawFang(canvas, 19.8f * u, 1.9f * u, 22.0f * u, 1.8f * u, 20.9f * u, 5.4f * u)
        drawFang(canvas, 16.0f * u, 1.8f * u, 18.2f * u, 1.9f * u, 17.0f * u, 4.9f * u)
        drawFang(canvas, 12.8f * u, 1.8f * u, 14.8f * u, 1.8f * u, 13.8f * u, 4.4f * u)

        // Vlákna slín medzi čeľusťami pri doširoka otvorenej tlame
        if (jawOpen > 0.55f) {
            canvas.drawLine(21.2f * u, 4.8f * u, 20.5f * u, (jawDropY - 1.6f) * u, wolfSalivaPaint)
            canvas.drawLine(16.8f * u, 4.2f * u, 16.2f * u, (jawDropY - 2.8f) * u, wolfSalivaPaint)
        }

        // Čierny ostrý vlčí nos
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(26.3f * u, -3.5f * u)
        wolfAccentPath.lineTo(30.3f * u, -0.8f * u)
        wolfAccentPath.lineTo(27.7f * u, 1.6f * u)
        wolfAccentPath.lineTo(25.7f * u, -0.6f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfNosePaint)

        // Bližšie ucho sklopené agresívne dozadu s tmavým vnútrom
        wolfPath.reset()
        wolfPath.moveTo(-1.5f * u, -6.5f * u)
        wolfPath.lineTo(-10.5f * u, -16.8f * u)
        wolfPath.lineTo(6.2f * u, -8.5f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfFarFurPaint)

        wolfAccentPath.reset()
        wolfAccentPath.moveTo(-0.5f * u, -7.8f * u)
        wolfAccentPath.lineTo(-7.2f * u, -14.2f * u)
        wolfAccentPath.lineTo(3.5f * u, -8.8f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfDarkFurPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // Úzke šikmé prenikavé jantárové oko pod zamračeným čelom (pri zavytí svorky žiari silnejšie)
        canvas.drawCircle(13.0f * u, -4.6f * u, (if (enemy.isHowlBuffActive) 4.4f else 2.8f) * u, wolfEyeGlowPaint)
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

        canvas.restore() // koniec hlavy
        canvas.restore() // koniec tela
        canvas.restore() // koniec transformácie vlka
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

    /**
     * Vykreslí kĺbovú prednú končatinu vlka (plece -> zježený lakeť -> zápästie -> labka s pazúrmi).
     */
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

        // Horná svalnatá časť končatiny so zježeným lakťovým chumáčom
        wolfLegPath.reset()
        wolfLegPath.moveTo(shoulderX - 5.4f * u, shoulderY - 2.0f * u)
        wolfLegPath.lineTo(shoulderX + 5.2f * u, shoulderY - 1.5f * u)
        wolfLegPath.lineTo(elbowX + 3.0f * u, elbowY)
        wolfLegPath.lineTo(elbowX - 5.2f * u, elbowY + 1.4f * u)
        wolfLegPath.lineTo(elbowX - 2.8f * u, elbowY - 0.5f * u)
        wolfLegPath.close()
        canvas.drawPath(wolfLegPath, upperPaint)
        canvas.drawPath(wolfLegPath, wolfOutlinePaint)

        // Štíhle predkolenie a laba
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

        // Tmavá labka s 3 ostrými pazúrmi
        canvas.drawCircle(pawX + 0.6f * u, pawY + 0.3f * u, 2.3f * u, wolfDarkFurPaint)
        drawClaws(canvas, pawX + 2.2f * u, pawY + 0.2f * u, u)
    }

    /**
     * Vykreslí kĺbovú zadnú končatinu vlka (bedro -> koleno -> pätový kĺb -> labka s pazúrmi).
     */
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

        // Silné uhlovité stehno s ostrým pätovým hrotom srsti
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

        // Spodná časť nohy a labka
        wolfLegPath.reset()
        wolfLegPath.moveTo(hockX - 2.1f * u, hockY - 1.0f * u)
        wolfLegPath.lineTo(hockX + 2.2f * u, hockY - 0.6f * u)
        wolfLegPath.lineTo(pawX + 2.8f * u, pawY)
        wolfLegPath.lineTo(pawX - 3.2f * u, pawY + 1.0f * u)
        wolfLegPath.close()
        canvas.drawPath(wolfLegPath, lowerPaint)
        canvas.drawPath(wolfLegPath, wolfOutlinePaint)

        // Ostré pazúry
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
    }

    /**
     * Vykreslí mäkkú červenú žiaru pulzujúcu zvnútra smerom von pod posilneným vlkom (bez obvodových kruhov).
     */
    private fun drawInsideOutRagePulse(
        canvas: Canvas,
        centerY: Float,
        baseRx: Float,
        baseRy: Float,
        pulseTime: Float
    ) {
        val breath = 0.88f + 0.12f * sin((pulseTime * 5.2f).toDouble()).toFloat()
        canvas.save()
        canvas.translate(0f, centerY)
        canvas.scale((baseRx * breath) / RAGE_GRADIENT_RADIUS, (baseRy * breath) / RAGE_GRADIENT_RADIUS)
        howlRageBasePaint.alpha = (180 + 45 * breath).toInt().coerceIn(0, 255)
        canvas.drawCircle(0f, 0f, RAGE_GRADIENT_RADIUS, howlRageBasePaint)
        canvas.restore()

        for (i in 0..1) {
            val phase = ((pulseTime * 1.15f + i * 0.5f) % 1f + 1f) % 1f
            val scaleFactor = 0.22f + phase * 1.38f
            val fadeIn = (phase / 0.16f).coerceIn(0f, 1f)
            val fadeOut = (1f - phase) * (1f - phase)
            val alpha = (245f * fadeIn * fadeOut).toInt().coerceIn(0, 255)
            if (alpha > 4) {
                canvas.save()
                canvas.translate(0f, centerY)
                canvas.scale(
                    (baseRx * scaleFactor) / RAGE_GRADIENT_RADIUS,
                    (baseRy * scaleFactor) / RAGE_GRADIENT_RADIUS
                )
                howlRageWavePaint.alpha = alpha
                canvas.drawCircle(0f, 0f, RAGE_GRADIENT_RADIUS, howlRageWavePaint)
                canvas.restore()
            }
        }

        val corePulse = 0.5f + 0.5f * sin((pulseTime * 7.2f).toDouble()).toFloat()
        val coreScale = 0.36f + corePulse * 0.26f
        canvas.save()
        canvas.translate(0f, centerY)
        canvas.scale((baseRx * coreScale) / RAGE_GRADIENT_RADIUS, (baseRy * coreScale) / RAGE_GRADIENT_RADIUS)
        howlRageCorePaint.alpha = (145 + 95 * corePulse).toInt().coerceIn(0, 255)
        canvas.drawCircle(0f, 0f, RAGE_GRADIENT_RADIUS, howlRageCorePaint)
        canvas.restore()
    }

    companion object {
        private const val RAGE_GRADIENT_RADIUS = 100f
    }
}
