package com.example.tosurvivevalhalla.nonplayercharacters.enemies.aurochs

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
 * Dedikovaný 2D cel-shaded vektorový renderer pre bežného nepriateľa **Tundrový zubor** ([TundraAurochs]).
 * Vychádza z vizuálneho návrhu č. 1 (*Tundrový Zubor / Tundra Aurochs*):
 * - Mohutný svalnatý hrb s hustou tmavohnedou hrivou a svetlejšou zadnou časťou tela.
 * - Silné zahnuté slonovinové rohy s tmavými hrotmi, para z nozdier a jantárové oko.
 * - Dynamická animácia dupotu, sklopenie hlavy a prúd pary/prachu počas 2 s zrýchlenia (`isSprinting`),
 *   a jemný zelený záblesk regenerácie pri doplnení HP.
 * - Nulová alokácia v render slučke (všetky `Paint`, `Path` a `RectF` sú predalokované).
 */
class TundraAurochsRenderer {

    private val bodyRearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6E4C36")
        style = Paint.Style.FILL
    }
    private val bodyShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#472F20")
        style = Paint.Style.FILL
    }
    private val maneBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#352218")
        style = Paint.Style.FILL
    }
    private val maneDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1A120E")
        style = Paint.Style.FILL
    }
    private val maneLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5C3D2B")
        style = Paint.Style.FILL
    }
    private val hoofPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#181513")
        style = Paint.Style.FILL
    }
    private val muzzlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2A201B")
        style = Paint.Style.FILL
    }
    private val hornBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9C8C73")
        style = Paint.Style.FILL
    }
    private val hornMidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E5D8C0")
        style = Paint.Style.FILL
    }
    private val hornTipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2A221D")
        style = Paint.Style.FILL
    }
    private val hornRidgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9C8C73")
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
    private val sprintEyeGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF5A1F")
        style = Paint.Style.FILL
    }
    private val eyeCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFF4B8")
        style = Paint.Style.FILL
    }
    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0B0B0D")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val tailStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1A120E")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val rimLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B89878")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6608110C")
        style = Paint.Style.FILL
    }
    private val steamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B8E6EEF2")
        style = Paint.Style.FILL
    }
    private val dustPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#99968468")
        style = Paint.Style.FILL
    }
    private val sprintStreakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#99F5C26B")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val regenSparkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CC5CE67A")
        style = Paint.Style.FILL
    }
    private val regenCrossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DD86EFAC")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val bodyPath = Path()
    private val accentPath = Path()
    private val legPath = Path()
    private val shadowRect = RectF()

    /**
     * Vykreslí Tundrového zubra na svetových súradniciach `enemy.x`, `enemy.y`.
     */
    fun drawTundraAurochs(canvas: Canvas, enemy: Enemy, spriteSize: Float) {
        val aurochs = enemy as? TundraAurochs
        val isSprinting = aurochs?.isSprinting == true
        val regenPulse = if (aurochs != null && aurochs.regenPulseTimer > 0f) {
            (aurochs.regenPulseTimer / TundraAurochs.REGEN_PULSE_DURATION_SECONDS).coerceIn(0f, 1f)
        } else {
            0f
        }

        // Mierne mohutnejší sprite oproti vlkovi (zodpovedá polomeru 44 px a siluete pravekého zubra)
        val u = (spriteSize * 1.30f) / 100f
        val p = enemy.animTime
        val moving = enemy.isMoving
        val strideSin = sin(p.toDouble()).toFloat()
        val strideCos = cos(p.toDouble()).toFloat()

        // Krátky výpad hlavou pri kontakte s hráčom
        val headbuttProgress = if (!moving && enemy.attackCooldownDuration > 0f && enemy.attackCooldownTimer > 0f) {
            (enemy.attackCooldownTimer / enemy.attackCooldownDuration).coerceIn(0f, 1f)
        } else {
            0f
        }
        val headbuttSnap = if (headbuttProgress > 0.72f) {
            ((headbuttProgress - 0.72f) / 0.28f).coerceIn(0f, 1f)
        } else {
            0f
        }

        val bodyBobY = if (moving) {
            -abs(strideSin) * (if (isSprinting) 3.4f else 2.2f) * u
        } else {
            strideSin * 0.9f * u
        }
        val bodyPitchDeg = when {
            isSprinting && moving -> 4.2f + strideCos * 3.8f
            moving -> 1.4f + strideCos * 2.6f
            else -> 1.2f + headbuttSnap * 5.0f
        }
        val lungeX = if (!moving) headbuttSnap * 5.0f * u else 0f
        val headDropY = if (isSprinting) 4.2f else (headbuttSnap * 3.5f)
        val tailSway = sin((p - 1.0f).toDouble()).toFloat() * (if (moving) 4.0f else 1.8f) * u

        outlinePaint.strokeWidth = 1.55f * u
        tailStrokePaint.strokeWidth = 2.6f * u
        rimLightPaint.strokeWidth = 1.55f * u
        hornRidgePaint.strokeWidth = 1.2f * u

        canvas.save()
        canvas.translate(enemy.x, enemy.y)
        if (!enemy.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        // 0. Tieň na zemi
        val shadowScale = if (moving) 1f + 0.08f * abs(strideSin) else 1f
        shadowRect.set(-44f * u * shadowScale, 23f * u, 44f * u * shadowScale, 33f * u)
        canvas.drawOval(shadowRect, shadowPaint)

        // Kúdoly prachu od kopýt pri behu (výraznejšie počas 2 s zrýchlenia na 220 px/s)
        if (moving) {
            val dustPhase = ((p / 3.1415927f) % 1f + 1f) % 1f
            val dustMult = if (isSprinting) 1.45f else 1.0f
            dustPaint.alpha = ((1f - dustPhase) * (if (isSprinting) 165f else 110f)).toInt().coerceIn(0, 180)
            canvas.drawCircle(
                (-38f - dustPhase * 18f) * u,
                (25.5f - dustPhase * 5.0f) * u,
                (3.6f + dustPhase * 3.4f) * u * dustMult,
                dustPaint
            )
            canvas.drawCircle(
                (-24f - dustPhase * 15f) * u,
                (27.0f - dustPhase * 3.5f) * u,
                (2.6f + dustPhase * 2.5f) * u * dustMult,
                dustPaint
            )
        }

        // Rýchlostné prúžky za zubrom počas 2 s zrýchlenia na 220 px/s
        if (isSprinting && moving) {
            sprintStreakPaint.strokeWidth = 2.2f * u
            sprintStreakPaint.alpha = (120 + 60 * abs(strideSin)).toInt().coerceIn(0, 220)
            canvas.drawLine(-42f * u, -12f * u, -66f * u, -12f * u, sprintStreakPaint)
            canvas.drawLine(-46f * u, 1f * u, -72f * u, 2f * u, sprintStreakPaint)
            canvas.drawLine(-39f * u, 13f * u, -60f * u, 14f * u, sprintStreakPaint)
        }

        // --- TELO A POHYBLIVÉ ČASTI ---
        canvas.save()
        canvas.translate(lungeX, bodyBobY)
        canvas.rotate(bodyPitchDeg)

        // 1. Vzdialenejšie končatiny (v tieni)
        drawAurochsLeg(
            canvas, u,
            topX = -25f * u, topY = 5f * u,
            phase = p + 0.55f,
            moving = moving,
            idleOffset = -0.35f,
            upperPaint = bodyShadowPaint,
            lowerPaint = maneDarkPaint,
            isFront = false,
            isSprinting = isSprinting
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
            isSprinting = isSprinting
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

        // 3. Zadná svalnatá časť trupu stúpajúca k mohutnému prednému hrbu
        bodyPath.reset()
        bodyPath.moveTo(-37f * u, -4f * u)
        bodyPath.lineTo(-27f * u, -13f * u)
        bodyPath.lineTo(-10f * u, -18f * u)
        bodyPath.lineTo(12f * u, -24f * u)
        bodyPath.lineTo(26f * u, -14f * u)
        bodyPath.lineTo(25f * u, 10f * u)
        bodyPath.lineTo(4f * u, 13f * u)
        bodyPath.lineTo(-18f * u, 10f * u)
        bodyPath.lineTo(-34f * u, 8f * u)
        bodyPath.lineTo(-39f * u, 1f * u)
        bodyPath.close()
        canvas.drawPath(bodyPath, bodyRearPaint)

        // Tieňovanie podbrušia a zadného stehna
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

        // 4. Mohutná huňatá hriva a vysoký hrb na pleciach (typická silueta pravekého zubra)
        bodyPath.reset()
        bodyPath.moveTo(-12f * u, -17f * u)
        bodyPath.lineTo(-4f * u, -24f * u)
        bodyPath.lineTo(3f * u, -22f * u)
        bodyPath.lineTo(10f * u, -28.5f * u)
        bodyPath.lineTo(18f * u, -25.5f * u)
        bodyPath.lineTo(24f * u, -22f * u)
        bodyPath.lineTo(30f * u, -14f * u + headDropY * 0.4f * u)
        bodyPath.lineTo(32f * u, 4f * u + headDropY * 0.4f * u)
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

        // Svetlejšia vrchná vrstva hrivy na hrbe
        accentPath.reset()
        accentPath.moveTo(-5f * u, -18f * u)
        accentPath.lineTo(3f * u, -22f * u)
        accentPath.lineTo(11f * u, -26.5f * u)
        accentPath.lineTo(19f * u, -23.5f * u)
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
            isSprinting = isSprinting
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
            isSprinting = isSprinting
        )

        // 6. Mesačný rim-light pozdĺž chrbta a hrbu
        bodyPath.reset()
        bodyPath.moveTo(-28f * u, -11.5f * u)
        bodyPath.lineTo(-10f * u, -16.8f * u)
        bodyPath.lineTo(10f * u, -27.2f * u)
        bodyPath.lineTo(22f * u, -21f * u)
        canvas.drawPath(bodyPath, rimLightPaint)

        // 7. Sklonená masívna hlava, zahnuté slonovinové rohy a fŕkajúca para z nozdier
        drawHeadAndHorns(canvas, u, headDropY, p, isSprinting)

        canvas.restore()

        // 8. Jemný vizuálny signál regenerácie HP (+1 HP) nad hrbom
        if (regenPulse > 0f) {
            val lift = (1f - regenPulse) * 14f * u
            val alpha = (210f * regenPulse).toInt().coerceIn(0, 220)
            regenCrossPaint.alpha = alpha
            regenCrossPaint.strokeWidth = 2.0f * u
            val rx = 6f * u
            val ry = -32f * u - lift
            canvas.drawLine(rx - 3.5f * u, ry, rx + 3.5f * u, ry, regenCrossPaint)
            canvas.drawLine(rx, ry - 3.5f * u, rx, ry + 3.5f * u, regenCrossPaint)

            regenSparkPaint.alpha = (160f * regenPulse).toInt().coerceIn(0, 180)
            canvas.drawCircle(-4f * u, -28f * u - lift * 0.8f, 1.8f * u, regenSparkPaint)
            canvas.drawCircle(15f * u, -27f * u - lift * 1.1f, 1.5f * u, regenSparkPaint)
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
        isSprinting: Boolean
    ) {
        val reach = if (moving) sin(phase.toDouble()).toFloat() else idleOffset
        val lift = if (moving) maxOf(0f, cos(phase.toDouble()).toFloat()) else 0f
        val strideAmp = if (isSprinting) 1.25f else 1.0f

        val kneeX = topX + reach * 7.5f * u * strideAmp + (if (isFront) 2.5f else -2.5f) * u
        val kneeY = topY + 12.0f * u - lift * 3.0f * u
        val hoofX = kneeX + reach * 6.5f * u * strideAmp + (if (isFront) 3.5f else -2.0f) * u
        val hoofY = topY + 23.0f * u - lift * 4.5f * u

        val topW = if (isFront) 7.5f * u else 8.5f * u
        val kneeW = if (isFront) 4.4f * u else 4.0f * u

        // Svalnaté horné stehno / huňatá predná noha
        legPath.reset()
        legPath.moveTo(topX - topW, topY - 3f * u)
        legPath.lineTo(topX + topW, topY - 2f * u)
        legPath.lineTo(kneeX + kneeW, kneeY)
        legPath.lineTo(kneeX - kneeW, kneeY + 1f * u)
        legPath.close()
        canvas.drawPath(legPath, upperPaint)
        canvas.drawPath(legPath, outlinePaint)

        // Spodná silná časť nohy
        legPath.reset()
        legPath.moveTo(kneeX - 2.8f * u, kneeY - 0.5f * u)
        legPath.lineTo(kneeX + 2.8f * u, kneeY - 0.5f * u)
        legPath.lineTo(hoofX + 2.6f * u, hoofY - 3.0f * u)
        legPath.lineTo(hoofX - 2.6f * u, hoofY - 3.0f * u)
        legPath.close()
        canvas.drawPath(legPath, lowerPaint)
        canvas.drawPath(legPath, outlinePaint)

        // Ťažké rázštepené kopyto
        legPath.reset()
        legPath.moveTo(hoofX - 3.0f * u, hoofY - 3.2f * u)
        legPath.lineTo(hoofX + 3.2f * u, hoofY - 3.2f * u)
        legPath.lineTo(hoofX + 4.4f * u, hoofY + 0.8f * u)
        legPath.lineTo(hoofX - 2.8f * u, hoofY + 0.8f * u)
        legPath.close()
        canvas.drawPath(legPath, hoofPaint)
        canvas.drawPath(legPath, outlinePaint)
    }

    private fun drawHeadAndHorns(
        canvas: Canvas,
        u: Float,
        headDropY: Float,
        animTime: Float,
        isSprinting: Boolean
    ) {
        val hx = 30f * u
        val hy = (-4f + headDropY) * u

        // 1. Vzdialenejší roh za hlavou
        drawHorn(canvas, u, baseX = hx + 3f * u, baseY = hy - 11f * u, isNear = false)

        // 2. Ucho za základňou rohu
        bodyPath.reset()
        bodyPath.moveTo(hx - 6f * u, hy - 8f * u)
        bodyPath.lineTo(hx - 14f * u, hy - 12f * u)
        bodyPath.lineTo(hx - 7f * u, hy - 3f * u)
        bodyPath.close()
        canvas.drawPath(bodyPath, maneDarkPaint)
        canvas.drawPath(bodyPath, outlinePaint)

        // 3. Široká sklonená hlava s huňatým čelom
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

        // Huňatá brada pod čeľusťou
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

        // Široký tmavý ňufák a nozdra
        bodyPath.reset()
        bodyPath.moveTo(hx + 8f * u, hy + 1f * u)
        bodyPath.lineTo(hx + 16.5f * u, hy + 2f * u)
        bodyPath.lineTo(hx + 14.5f * u, hy + 11.5f * u)
        bodyPath.lineTo(hx + 5.5f * u, hy + 11f * u)
        bodyPath.close()
        canvas.drawPath(bodyPath, muzzlePaint)
        canvas.drawPath(bodyPath, outlinePaint)

        canvas.drawCircle(hx + 13f * u, hy + 6.5f * u, 1.8f * u, eyeSocketPaint)

        // 4. Prúd pary fŕkajúci z nozdier (hustejší počas zrýchlenia)
        val steamPhase = ((animTime * (if (isSprinting) 0.55f else 0.30f)) % 1f + 1f) % 1f
        val steamScale = if (isSprinting) 1.35f else 0.95f
        steamPaint.alpha = ((1f - steamPhase) * (if (isSprinting) 210f else 150f)).toInt().coerceIn(0, 220)
        canvas.drawCircle(
            hx + (18f + steamPhase * 10f) * u,
            hy + (7.5f + steamPhase * 2.5f) * u,
            (2.2f + steamPhase * 2.0f) * u * steamScale,
            steamPaint
        )
        val steamPhase2 = (steamPhase + 0.5f) % 1f
        steamPaint.alpha = ((1f - steamPhase2) * (if (isSprinting) 190f else 120f)).toInt().coerceIn(0, 200)
        canvas.drawCircle(
            hx + (19f + steamPhase2 * 13f) * u,
            hy + (8.2f + steamPhase2 * 1.5f) * u,
            (2.0f + steamPhase2 * 2.4f) * u * steamScale,
            steamPaint
        )

        // 5. Hlboko posadené oko pod zamračeným obočím (počas zrýchlenia sa rozžiari do oranžovo-červena)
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
            (if (isSprinting) 2.4f else 2.0f) * u,
            if (isSprinting) sprintEyeGlowPaint else eyeGlowPaint
        )
        canvas.drawCircle(hx + 4.9f * u, hy - 1.5f * u, 1.0f * u, eyeCorePaint)

        // 6. Bližší roh v popredí
        drawHorn(canvas, u, baseX = hx - 2f * u, baseY = hy - 10.5f * u, isNear = true)
    }

    private fun drawHorn(
        canvas: Canvas,
        u: Float,
        baseX: Float,
        baseY: Float,
        isNear: Boolean
    ) {
        val dx = if (isNear) 1f else 0.85f
        val dy = if (isNear) 1f else 1.12f
        val forwardReach = 22f * dx
        val tipLift = -19f * dy
        val baseThick = 4.2f * u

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

        // Tmavá špička rohu
        val tipStartX = baseX + forwardReach * 0.68f * u
        val tipStartY = baseY + tipLift * 0.42f * u
        accentPath.reset()
        accentPath.moveTo(tipStartX - 1.5f * u, tipStartY - 1.5f * u)
        accentPath.lineTo(baseX + forwardReach * u, baseY + tipLift * u)
        accentPath.lineTo(tipStartX + 2.0f * u, tipStartY + 2.8f * u)
        accentPath.close()
        canvas.drawPath(accentPath, hornTipPaint)
        canvas.drawPath(bodyPath, outlinePaint)

        // Prirodzené ryhy pri koreni rohu
        if (isNear) {
            canvas.drawLine(baseX + 3.5f * u, baseY - 1.5f * u, baseX + 4.5f * u, baseY + 3.5f * u, hornRidgePaint)
            canvas.drawLine(baseX + 7.5f * u, baseY - 1.0f * u, baseX + 8.5f * u, baseY + 3.8f * u, hornRidgePaint)
        }
    }
}
