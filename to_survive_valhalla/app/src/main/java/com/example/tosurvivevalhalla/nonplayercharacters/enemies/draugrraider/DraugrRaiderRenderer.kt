package com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrraider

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
 * Dedikovaný 2D cel-shaded vektorový renderer pre nepriateľa **Draugr Bojovník** ([DraugrRaider]),
 * vychádzajúci z vizuálneho návrhu č. 1 (*Classic Draugr Raider*):
 * - Zvetraná modrosivá koža (`#5B7082` / `#3B4B59`), tmavá tunika (`#1E262E` – `#3E4E5E`),
 *   potrhaný kožušinový golier (`#6D6860`), hrdzavá železná prilba spangenhelm s prasklinou (`#5C6C7A` / `#8B5A3C`).
 * - Prasknutý okrúhly vikingský štít s vyštiepeným okrajom a zabodnutým zlomeným šípom.
 * - Zhrdzavená vikingská bradatá sekera so sekovou animáciou pri útoku na hrdinu.
 * - Žiarivé bledomodré nemŕtve oči (`#67E8F9` / `#ECFEFF`) s jemným pulzovaním a chladným odleskom pod nohami.
 * - Nulová alokácia v render slučke (všetky `Paint`, `Path`, `RectF` a shadery sú predalokované).
 */
class DraugrRaiderRenderer {

    // Predalokované štetce (Classic Draugr Raider paleta)
    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#11161C")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val plankStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8211161C")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#77060A0E")
        style = Paint.Style.FILL
    }
    private val dustPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#558E99A6")
        style = Paint.Style.FILL
    }
    private val skinBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5B7082")
        style = Paint.Style.FILL
    }
    private val skinShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3B4B59")
        style = Paint.Style.FILL
    }
    private val tunicBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2A3540")
        style = Paint.Style.FILL
    }
    private val tunicDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E262E")
        style = Paint.Style.FILL
    }
    private val tunicLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3E4E5E")
        style = Paint.Style.FILL
    }
    private val furBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6D6860")
        style = Paint.Style.FILL
    }
    private val furShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#47433D")
        style = Paint.Style.FILL
    }
    private val metalDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2E3740")
        style = Paint.Style.FILL
    }
    private val metalDarkStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2E3740")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val metalBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5C6C7A")
        style = Paint.Style.FILL
    }
    private val metalHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9DB0C2")
        style = Paint.Style.FILL
    }
    private val rustPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8B5A3C")
        style = Paint.Style.FILL
    }
    private val rustTranslucentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B48B5A3C")
        style = Paint.Style.FILL
    }
    private val rustStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8B5A3C")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val haftWoodStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5C3D28")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val shieldWoodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6E4B32")
        style = Paint.Style.FILL
    }
    private val shieldWoodDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4D3320")
        style = Paint.Style.FILL
    }
    private val shieldRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6A4B38")
        style = Paint.Style.FILL
    }
    private val capeBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2B343D")
        style = Paint.Style.FILL
    }
    private val capeShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1B2127")
        style = Paint.Style.FILL
    }
    private val beardBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#647482")
        style = Paint.Style.FILL
    }
    private val beardHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#93A5B5")
        style = Paint.Style.FILL
    }
    private val arrowShaftStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B68B59")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val arrowFletchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B91C1C")
        style = Paint.Style.FILL
    }
    private val eyeOuterGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5F67E8F9")
        style = Paint.Style.FILL
    }
    private val eyeInnerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#BD67E8F9")
        style = Paint.Style.FILL
    }
    private val eyeCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#ECFEFF")
        style = Paint.Style.FILL
    }
    private val slashArcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9967E8F9")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    // Predalokovaný radiálny gradient pre jemnú chladnú draugr auru pod nohami
    private val coldAuraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            AURA_GRADIENT_RADIUS,
            intArrayOf(
                Color.parseColor("#4267E8F9"),
                Color.parseColor("#1867E8F9"),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.62f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    // Predalokovaný radiálny gradient pre červený buff zo zavytia Alfa Wild Wolf bossa
    private val howlRageAuraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            AURA_GRADIENT_RADIUS,
            intArrayOf(
                Color.parseColor("#9EE61E1E"),
                Color.parseColor("#66C41C1C"),
                Color.parseColor("#228F1111"),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.45f, 0.78f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    // Predalokované cesty a obdĺžniky pre nulovú alokáciu
    private val path = Path()
    private val accentPath = Path()
    private val shieldClipPath = Path()
    private val rect = RectF()

    fun drawDraugrRaider(canvas: Canvas, enemy: Enemy, spriteSize: Float) {
        val u = spriteSize / 100f
        val t = enemy.animTime
        val moving = enemy.isMoving

        val stride = if (moving) sin(t * 1.15f) else 0f
        val strideCos = if (moving) cos(t * 1.15f) else 1f
        val bodyBobY = if (moving) -abs(stride) * 2.8f * u else sin(t * 0.9f) * 1.0f * u
        val torsoLeanDeg = 6.5f + if (moving) stride * 2.6f else sin(t * 0.8f) * 1.0f
        val capeFlutter = if (moving) sin(t * 1.45f) * 3.8f * u else sin(t * 0.85f) * 1.4f * u
        val eyePulse = 0.88f + 0.22f * sin(t * 1.8f)

        // Výpočet švihu bradatou sekerou pri útoku na hrdinu
        val swingAmount = computeAxeSwingAmount(enemy)

        canvas.save()
        canvas.translate(enemy.x, enemy.y)
        if (!enemy.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        // 0. Zemná aura (červená pri buffe Alfa vlka, inak jemná chladná modrá) + tieň + prach pri pochode
        drawGroundLayer(canvas, u, t, moving, enemy.isHowlBuffActive)

        // 1. Potrhaný zadný plášť
        drawTatteredCape(canvas, u, bodyBobY, capeFlutter)

        // 2. Zadná ruka a zhrdzavená bradatá sekera (so švihom pri útoku)
        drawAxeArmAndWeapon(canvas, u, bodyBobY, stride, swingAmount)

        // 3. Nohy v zvetraných čižmách (animácia kroku)
        drawLegs(canvas, u, stride, strideCos, moving)

        // 4. Trup, kožušinový golier, hlava s prilbou spangenhelm a prasknutý okrúhly štít
        canvas.save()
        canvas.translate(0f, bodyBobY)
        canvas.rotate(torsoLeanDeg + swingAmount * 7.5f)

        drawTorso(canvas, u)
        drawShoulderFur(canvas, u)
        drawHeadAndSpangenhelm(canvas, u, eyePulse)
        drawShieldArmAndCrackedShield(canvas, u, stride, swingAmount)

        canvas.restore()
        canvas.restore()
    }

    private fun computeAxeSwingAmount(enemy: Enemy): Float {
        val duration = enemy.attackCooldownDuration
        val remaining = enemy.attackCooldownTimer
        if (duration <= 0f || remaining <= 0f) return 0f
        val elapsedFraction = (1f - (remaining / duration)).coerceIn(0f, 1f)
        // Rýchly náprah a prudký sek v prvých ~42 % cooldownu
        return when {
            elapsedFraction < 0.14f -> -(elapsedFraction / 0.14f) * 0.35f
            elapsedFraction < 0.28f -> {
                val p = (elapsedFraction - 0.14f) / 0.14f
                -0.35f + p * 1.35f
            }
            elapsedFraction < 0.44f -> {
                val p = (elapsedFraction - 0.28f) / 0.16f
                1.0f - p
            }
            else -> 0f
        }
    }

    private fun drawGroundLayer(
        canvas: Canvas,
        u: Float,
        t: Float,
        moving: Boolean,
        isHowlBuffActive: Boolean
    ) {
        val auraCy = 41.5f * u

        if (isHowlBuffActive) {
            val pulse = 0.92f + 0.14f * sin(t * 3.4f)
            canvas.save()
            canvas.translate(0f, auraCy)
            canvas.scale((38f * u * pulse) / AURA_GRADIENT_RADIUS, (12f * u * pulse) / AURA_GRADIENT_RADIUS)
            canvas.drawCircle(0f, 0f, AURA_GRADIENT_RADIUS, howlRageAuraPaint)
            canvas.restore()
        } else {
            val pulse = 0.94f + 0.08f * sin(t * 1.6f)
            canvas.save()
            canvas.translate(0f, auraCy)
            canvas.scale((30f * u * pulse) / AURA_GRADIENT_RADIUS, (8.6f * u * pulse) / AURA_GRADIENT_RADIUS)
            canvas.drawCircle(0f, 0f, AURA_GRADIENT_RADIUS, coldAuraPaint)
            canvas.restore()
        }

        // Tieň pod bojovníkom
        rect.set(-28f * u, 37.5f * u, 28f * u, 46.5f * u)
        canvas.drawOval(rect, shadowPaint)

        // Kúdoľ prachu za nohami pri pochode
        if (moving) {
            val dustShift = ((t * 2.2f) % 1f)
            val dx1 = (-18f - dustShift * 14f) * u
            val dy1 = (40f - dustShift * 4f) * u
            dustPaint.alpha = ((1f - dustShift) * 90f).toInt().coerceIn(0, 90)
            canvas.drawCircle(dx1, dy1, (3.6f + dustShift * 2.4f) * u, dustPaint)
        }
    }

    private fun drawTatteredCape(canvas: Canvas, u: Float, bodyBobY: Float, capeFlutter: Float) {
        val reach = -31f
        val bottom = 28f

        path.reset()
        path.moveTo(-10f * u, -18f * u + bodyBobY)
        path.quadTo((reach * 0.55f) * u - capeFlutter * 0.45f, -4f * u + bodyBobY, reach * u - capeFlutter, (bottom - 4f) * u + bodyBobY * 0.5f)
        path.lineTo((reach + 7f) * u - capeFlutter * 0.9f, (bottom + 5f) * u)
        path.lineTo((reach + 12f) * u - capeFlutter * 0.7f, (bottom - 2f) * u)
        path.lineTo((reach + 18f) * u - capeFlutter * 0.55f, (bottom + 7f) * u)
        path.lineTo((reach + 24f) * u - capeFlutter * 0.35f, (bottom - 1f) * u)
        path.lineTo(-4f * u, (bottom + 3f) * u)
        path.lineTo(-2f * u, -12f * u + bodyBobY)
        path.close()
        canvas.drawPath(path, capeBasePaint)

        // Vnútorný tieň plášťa
        accentPath.reset()
        accentPath.moveTo(-8f * u, -13f * u + bodyBobY)
        accentPath.quadTo((reach * 0.45f) * u - capeFlutter * 0.35f, 4f * u + bodyBobY * 0.6f, (reach + 8f) * u - capeFlutter * 0.75f, (bottom + 1f) * u)
        accentPath.lineTo(-4f * u, (bottom + 2f) * u)
        accentPath.close()
        canvas.drawPath(accentPath, capeShadowPaint)

        outlinePaint.strokeWidth = 1.6f * u
        canvas.drawPath(path, outlinePaint)
    }

    private fun drawLegs(canvas: Canvas, u: Float, stride: Float, strideCos: Float, moving: Boolean) {
        val frontOffset = if (moving) stride * 8.5f * u else 0f
        val backOffset = -frontOffset
        val frontLift = if (moving && strideCos > 0f) strideCos * 3.8f * u else 0f
        val backLift = if (moving && strideCos < 0f) -strideCos * 3.8f * u else 0f

        // Zadná noha (vykračujúca dopredu)
        drawSingleLeg(
            canvas = canvas,
            u = u,
            hipX = 5.5f * u,
            hipY = 14f * u,
            footX = 11.5f * u + frontOffset,
            footY = 40.5f * u - frontLift,
            trouserPaint = tunicDarkPaint,
            trimPaint = furShadowPaint,
            thickness = 5.2f
        )

        // Predná oporná noha
        drawSingleLeg(
            canvas = canvas,
            u = u,
            hipX = -5.5f * u,
            hipY = 14f * u,
            footX = -10.5f * u + backOffset,
            footY = 40.0f * u - backLift,
            trouserPaint = tunicBasePaint,
            trimPaint = furBasePaint,
            thickness = 5.4f
        )
    }

    private fun drawSingleLeg(
        canvas: Canvas,
        u: Float,
        hipX: Float,
        hipY: Float,
        footX: Float,
        footY: Float,
        trouserPaint: Paint,
        trimPaint: Paint,
        thickness: Float
    ) {
        val kneeX = (hipX + footX) * 0.5f + 2.2f * u
        val kneeY = (hipY + footY) * 0.5f
        val hw = thickness * u
        outlinePaint.strokeWidth = 1.5f * u

        // Stehno
        path.reset()
        path.moveTo(hipX - hw * 0.9f, hipY)
        path.lineTo(hipX + hw * 0.9f, hipY)
        path.lineTo(kneeX + hw * 0.8f, kneeY)
        path.lineTo(kneeX - hw * 0.8f, kneeY)
        path.close()
        canvas.drawPath(path, trouserPaint)
        canvas.drawPath(path, outlinePaint)

        // Čižma
        path.reset()
        path.moveTo(kneeX - hw * 0.78f, kneeY)
        path.lineTo(kneeX + hw * 0.78f, kneeY)
        path.lineTo(footX + hw * 0.7f, footY - 3.5f * u)
        path.lineTo(footX + hw * 1.45f, footY - 1.5f * u)
        path.quadTo(footX + hw * 1.55f, footY + 2.5f * u, footX - hw * 0.8f, footY + 2.2f * u)
        path.lineTo(footX - hw * 0.85f, footY - 3.0f * u)
        path.close()
        canvas.drawPath(path, metalDarkPaint)
        canvas.drawPath(path, outlinePaint)

        // Kožušinový lem čižmy
        rect.set(kneeX - hw * 0.9f, kneeY - 1.8f * u, kneeX + hw * 0.95f, kneeY + 2.6f * u)
        canvas.drawRoundRect(rect, 1.5f * u, 1.5f * u, trimPaint)
        canvas.drawRoundRect(rect, 1.5f * u, 1.5f * u, outlinePaint)
    }

    private fun drawTorso(canvas: Canvas, u: Float) {
        // Hlavná silueta trupu (vikingská tunika)
        path.reset()
        path.moveTo(-14.5f * u, -16.5f * u)
        path.lineTo(14.0f * u, -16.0f * u)
        path.lineTo(13.5f * u, 12.5f * u)
        path.lineTo(16.5f * u, 23.0f * u)
        path.lineTo(9.0f * u, 20.5f * u)
        path.lineTo(2.0f * u, 24.5f * u)
        path.lineTo(-6.5f * u, 21.0f * u)
        path.lineTo(-15.5f * u, 23.5f * u)
        path.lineTo(-13.0f * u, 12.0f * u)
        path.close()
        canvas.drawPath(path, tunicBasePaint)

        // Predný svetlejší panel hrude
        accentPath.reset()
        accentPath.moveTo(-2f * u, -15.5f * u)
        accentPath.lineTo(13.2f * u, -15.2f * u)
        accentPath.lineTo(12.8f * u, 11.5f * u)
        accentPath.lineTo(-1.5f * u, 11.5f * u)
        accentPath.close()
        canvas.drawPath(accentPath, tunicLightPaint)

        // Diagonálny kožený / železný popruh
        metalDarkStrokePaint.strokeWidth = 3.8f * u
        canvas.drawLine(-12f * u, -14f * u, 11.5f * u, 9.5f * u, metalDarkStrokePaint)

        // Opasok + hrdzavá pracka
        outlinePaint.strokeWidth = 1.5f * u
        rect.set(-14.2f * u, 8.8f * u, 14.2f * u, 14.5f * u)
        canvas.drawRect(rect, metalDarkPaint)
        canvas.drawRect(rect, outlinePaint)

        rect.set(-2.5f * u, 8.0f * u, 6.5f * u, 15.2f * u)
        canvas.drawRoundRect(rect, 1.5f * u, 1.5f * u, rustPaint)
        canvas.drawRoundRect(rect, 1.5f * u, 1.5f * u, outlinePaint)

        // Vonkajší obrys trupu
        outlinePaint.strokeWidth = 1.6f * u
        canvas.drawPath(path, outlinePaint)
    }

    private fun drawShoulderFur(canvas: Canvas, u: Float) {
        val w = 1.05f
        path.reset()
        path.moveTo(-19f * u * w, -11.5f * u)
        path.quadTo(-16f * u * w, -20.5f * u, -3f * u * w, -19.5f * u)
        path.lineTo(11f * u * w, -19.0f * u)
        path.quadTo(19f * u * w, -16.5f * u, 17f * u * w, -9.0f * u)
        path.lineTo(11f * u * w, -11.5f * u)
        path.lineTo(7f * u * w, -5.5f * u)
        path.lineTo(1.5f * u * w, -10.5f * u)
        path.lineTo(-4.5f * u * w, -5.0f * u)
        path.lineTo(-10.5f * u * w, -10.2f * u)
        path.lineTo(-15.5f * u * w, -6.2f * u)
        path.close()
        canvas.drawPath(path, furBasePaint)

        accentPath.reset()
        accentPath.moveTo(-17.5f * u * w, -10.8f * u)
        accentPath.lineTo(-10.5f * u * w, -10.2f * u)
        accentPath.lineTo(-4.5f * u * w, -5.0f * u)
        accentPath.lineTo(1.5f * u * w, -10.5f * u)
        accentPath.lineTo(7f * u * w, -5.5f * u)
        accentPath.lineTo(15.5f * u * w, -9.5f * u)
        accentPath.lineTo(11.5f * u * w, -13.5f * u)
        accentPath.lineTo(-12.5f * u * w, -14.0f * u)
        accentPath.close()
        canvas.drawPath(accentPath, furShadowPaint)

        outlinePaint.strokeWidth = 1.6f * u
        canvas.drawPath(path, outlinePaint)
    }

    private fun drawHeadAndSpangenhelm(canvas: Canvas, u: Float, eyePulse: Float) {
        canvas.save()
        canvas.translate(2.5f * u, -29.5f * u)

        // 1. Zvetraná modrosivá nemŕtva tvár
        canvas.drawCircle(1.0f * u, 1.5f * u, 10.6f * u, skinBasePaint)

        accentPath.reset()
        rect.set(-9.5f * u, -9.0f * u, 11.5f * u, 12.0f * u)
        accentPath.addArc(rect, 115f, 115f)
        canvas.drawPath(accentPath, skinShadowPaint)

        outlinePaint.strokeWidth = 1.6f * u
        canvas.drawCircle(1.0f * u, 1.5f * u, 10.6f * u, outlinePaint)

        // 2. Zvetraná rozstrapkaná brada
        val len = 17.5f
        path.reset()
        path.moveTo(-6.5f * u, 4.5f * u)
        path.lineTo(10.8f * u, 5.0f * u)
        path.quadTo(12.2f * u, 12.0f * u, 7.2f * u, (len - 2f) * u)
        path.lineTo(3.8f * u, (len + 3.5f) * u)
        path.lineTo(0.2f * u, (len - 2.5f) * u)
        path.lineTo(-4.0f * u, (len + 1.5f) * u)
        path.quadTo(-9.0f * u, 12.0f * u, -6.5f * u, 4.5f * u)
        path.close()
        canvas.drawPath(path, beardBasePaint)

        accentPath.reset()
        accentPath.moveTo(1.0f * u, 6.2f * u)
        accentPath.lineTo(8.2f * u, 6.4f * u)
        accentPath.lineTo(4.8f * u, (len - 1f) * u)
        accentPath.lineTo(1.8f * u, (len - 3.5f) * u)
        accentPath.close()
        canvas.drawPath(accentPath, beardHighlightPaint)

        outlinePaint.strokeWidth = 1.5f * u
        canvas.drawPath(path, outlinePaint)

        // 3. Žiarivé bledomodré nemŕtve oko
        val ex = 6.2f * u
        val ey = 1.0f * u
        val er = 2.5f * u
        canvas.drawCircle(ex, ey, er * 2.15f * eyePulse, eyeOuterGlowPaint)
        canvas.drawCircle(ex, ey, er * 1.28f * eyePulse, eyeInnerGlowPaint)
        canvas.drawCircle(ex + 0.3f * u, ey, er * 0.72f, eyeCorePaint)
        outlinePaint.strokeWidth = 0.85f * u
        canvas.drawCircle(ex, ey, er * 1.05f, outlinePaint)

        // Prísne obočie
        outlinePaint.strokeWidth = 1.8f * u
        canvas.drawLine(3.0f * u, -2.2f * u, 9.8f * u, -0.8f * u, outlinePaint)

        // 4. Hrdzavý spangenhelm s prasklinou a nánosníkom
        path.reset()
        path.moveTo(-11.2f * u, -1.5f * u)
        path.cubicTo(-11.2f * u, -15.5f * u, 11.8f * u, -15.5f * u, 12.8f * u, -1.5f * u)
        path.quadTo(1.2f * u, -4.5f * u, -11.2f * u, -1.5f * u)
        path.close()
        canvas.drawPath(path, metalBasePaint)

        // Odlesk kupoly
        accentPath.reset()
        accentPath.moveTo(-4.0f * u, -12.0f * u)
        accentPath.quadTo(4.2f * u, -12.6f * u, 8.6f * u, -4.4f * u)
        accentPath.quadTo(1.8f * u, -5.8f * u, -4.0f * u, -12.0f * u)
        accentPath.close()
        canvas.drawPath(accentPath, metalHighlightPaint)

        // Hrdzavá škvrna na boku prilby
        rect.set(-8.5f * u, -9.5f * u, -1.5f * u, -4.2f * u)
        canvas.drawOval(rect, rustTranslucentPaint)

        outlinePaint.strokeWidth = 1.6f * u
        canvas.drawPath(path, outlinePaint)

        // Prasklina / zásek v prilbe
        outlinePaint.strokeWidth = 1.4f * u
        canvas.drawLine(2.5f * u, -12.2f * u, 0.2f * u, -7.8f * u, outlinePaint)
        canvas.drawLine(0.2f * u, -7.8f * u, 2.0f * u, -5.2f * u, outlinePaint)

        // Hrdzavý čelný pásik prilby
        accentPath.reset()
        accentPath.moveTo(-11.4f * u, -3.8f * u)
        accentPath.quadTo(1.2f * u, -6.4f * u, 13.0f * u, -3.5f * u)
        accentPath.lineTo(12.6f * u, -0.6f * u)
        accentPath.quadTo(1.2f * u, -3.4f * u, -11.0f * u, -0.6f * u)
        accentPath.close()
        canvas.drawPath(accentPath, rustPaint)
        outlinePaint.strokeWidth = 1.5f * u
        canvas.drawPath(accentPath, outlinePaint)

        // Nánosník
        rect.set(8.8f * u, -4.0f * u, 11.8f * u, 5.0f * u)
        canvas.drawRoundRect(rect, 1.0f * u, 1.0f * u, rustPaint)
        outlinePaint.strokeWidth = 1.4f * u
        canvas.drawRoundRect(rect, 1.0f * u, 1.0f * u, outlinePaint)

        canvas.restore()
    }

    private fun drawAxeArmAndWeapon(
        canvas: Canvas,
        u: Float,
        bodyBobY: Float,
        stride: Float,
        swingAmount: Float
    ) {
        val shoulderX = 10f * u
        val shoulderY = -12f * u + bodyBobY
        val armAngleDeg = (-stride * 8f) + (swingAmount * 68f)

        canvas.save()
        canvas.translate(shoulderX, shoulderY)
        canvas.rotate(armAngleDeg)
        canvas.translate(-shoulderX, -shoulderY)

        val handX = 22.0f * u
        val handY = -13.5f * u + bodyBobY

        // Zadná ruka smerom k rukoväti sekery
        path.reset()
        path.moveTo(7f * u, -13f * u + bodyBobY)
        path.lineTo(13.5f * u, -15f * u + bodyBobY)
        path.lineTo(handX + 3.2f * u, handY + 2.5f * u)
        path.lineTo(handX - 2.8f * u, handY + 5.2f * u)
        path.lineTo(5.5f * u, -6.5f * u + bodyBobY)
        path.close()
        canvas.drawPath(path, skinShadowPaint)
        outlinePaint.strokeWidth = 1.6f * u
        canvas.drawPath(path, outlinePaint)

        // Porisko sekery
        val haftBottomX = handX - 10f * u
        val haftBottomY = handY + 14f * u
        val haftTopX = handX + 11.5f * u
        val haftTopY = handY - 18f * u

        outlinePaint.strokeWidth = 5.6f * u
        canvas.drawLine(haftBottomX, haftBottomY, haftTopX, haftTopY, outlinePaint)

        haftWoodStrokePaint.strokeWidth = 3.4f * u
        canvas.drawLine(haftBottomX, haftBottomY, haftTopX, haftTopY, haftWoodStrokePaint)

        // Kožené omotávky na porisku
        rustStrokePaint.strokeWidth = 2.0f * u
        canvas.drawLine(handX - 2f * u, handY + 4f * u, handX + 2.5f * u, handY - 2f * u, rustStrokePaint)

        // Bradatá čepeľ zhrdzavenej vikingskej sekery
        canvas.save()
        canvas.translate(haftTopX - 2.0f * u, haftTopY + 3.0f * u)
        canvas.rotate(33f)

        path.reset()
        path.moveTo(-4.0f * u, -5.5f * u)
        path.lineTo(4.0f * u, -6.0f * u)
        path.quadTo(11.5f * u, -11.5f * u, 18.5f * u, -13.0f * u)
        path.quadTo(23.5f * u, -1.5f * u, 19.5f * u, 15.5f * u)
        path.quadTo(11.5f * u, 14.5f * u, 6.5f * u, 8.5f * u)
        path.quadTo(5.0f * u, 3.0f * u, 2.5f * u, 4.5f * u)
        path.lineTo(-4.0f * u, 5.0f * u)
        path.close()
        canvas.drawPath(path, metalBasePaint)

        // Lesklé ostrie čepele
        accentPath.reset()
        accentPath.moveTo(15.0f * u, -11.2f * u)
        accentPath.lineTo(18.5f * u, -13.0f * u)
        accentPath.quadTo(23.5f * u, -1.5f * u, 19.5f * u, 15.5f * u)
        accentPath.lineTo(15.2f * u, 13.0f * u)
        accentPath.quadTo(19.0f * u, -0.5f * u, 15.0f * u, -11.2f * u)
        accentPath.close()
        canvas.drawPath(accentPath, metalHighlightPaint)

        // Hrdza na čepeli
        canvas.drawCircle(9.5f * u, -2.0f * u, 3.8f * u, rustTranslucentPaint)
        canvas.drawCircle(12.0f * u, 6.5f * u, 2.8f * u, rustTranslucentPaint)

        outlinePaint.strokeWidth = 1.7f * u
        canvas.drawPath(path, outlinePaint)
        canvas.restore()

        // Ruka zvierajúca porisko
        canvas.drawCircle(handX, handY, 4.2f * u, metalDarkPaint)
        outlinePaint.strokeWidth = 1.5f * u
        canvas.drawCircle(handX, handY, 4.2f * u, outlinePaint)

        canvas.restore()

        // Jemný chladný oblúk švihu na vrchole seku
        if (swingAmount > 0.35f) {
            val alpha = (((swingAmount - 0.35f) / 0.65f) * 160f).toInt().coerceIn(0, 160)
            slashArcPaint.alpha = alpha
            slashArcPaint.strokeWidth = 3.2f * u
            rect.set(6f * u, -34f * u + bodyBobY, 52f * u, 16f * u + bodyBobY)
            canvas.drawArc(rect, -52f, 92f, false, slashArcPaint)
        }
    }

    private fun drawShieldArmAndCrackedShield(
        canvas: Canvas,
        u: Float,
        stride: Float,
        swingAmount: Float
    ) {
        val sx = (-13.0f - swingAmount * 2.5f) * u
        val sy = (3.5f + stride * 1.4f) * u
        val rx = 15.5f * u
        val ry = 19.5f * u

        // Predná ruka siahajúca za štít
        path.reset()
        path.moveTo(-14f * u, -10f * u)
        path.lineTo(-7f * u, -10f * u)
        path.lineTo(sx + 5f * u, sy + 2f * u)
        path.lineTo(sx - 4f * u, sy - 2f * u)
        path.close()
        canvas.drawPath(path, skinBasePaint)
        outlinePaint.strokeWidth = 1.5f * u
        canvas.drawPath(path, outlinePaint)

        canvas.save()
        canvas.translate(sx, sy)
        canvas.rotate(-9f + stride * 3.5f - swingAmount * 8f)

        // Skutočne vyštiepená silueta štítu (ovál s vykrojeným trojuholníkovým zásekom vpravo hore)
        val irx = rx * 0.84f
        val iry = ry * 0.84f
        buildNotchedShieldPath(shieldClipPath, rx, ry)

        // Vonkajší železný lem štítu
        canvas.drawPath(shieldClipPath, shieldRimPaint)

        // Drevené dosky vo vnútri vyštiepeného štítu
        canvas.save()
        canvas.clipPath(shieldClipPath)

        rect.set(-irx, -iry, irx, iry)
        canvas.drawOval(rect, shieldWoodPaint)

        // Tmavší pravý tieň dosiek
        accentPath.reset()
        accentPath.addArc(rect, -90f, 180f)
        accentPath.close()
        canvas.drawPath(accentPath, shieldWoodDarkPaint)

        // Zvislé čiary dosiek dreva
        plankStrokePaint.strokeWidth = 1.1f * u
        canvas.drawLine(-irx * 0.42f, -iry * 0.88f, -irx * 0.42f, iry * 0.88f, plankStrokePaint)
        canvas.drawLine(irx * 0.42f, -iry * 0.88f, irx * 0.42f, iry * 0.88f, plankStrokePaint)

        // Praskliny na štíte
        outlinePaint.strokeWidth = 1.7f * u
        accentPath.reset()
        accentPath.moveTo(rx * 0.48f, -ry * 0.42f)
        accentPath.lineTo(irx * 0.24f, -iry * 0.18f)
        accentPath.lineTo(irx * 0.55f, iry * 0.08f)
        accentPath.moveTo(-rx * 0.65f, ry * 0.55f)
        accentPath.lineTo(-irx * 0.18f, iry * 0.22f)
        canvas.drawPath(accentPath, outlinePaint)

        // Vnútorný obrys dreva
        rect.set(-irx, -iry, irx, iry)
        outlinePaint.strokeWidth = 1.4f * u
        canvas.drawOval(rect, outlinePaint)

        // Nýty po kovovom okraji štítu (vynecháme oblasť vyštiepeného záseku)
        for (i in 0 until 6) {
            val angle = i * (Math.PI / 3.0) + 0.3
            val nx = (cos(angle) * rx * 0.92f).toFloat()
            val ny = (sin(angle) * ry * 0.92f).toFloat()
            if (!(nx > rx * 0.45f && ny < -ry * 0.25f)) {
                canvas.drawCircle(nx, ny, 1.1f * u, metalHighlightPaint)
            }
        }

        canvas.restore()

        // Vonkajší obrys vyštiepeného štítu
        outlinePaint.strokeWidth = 1.8f * u
        canvas.drawPath(shieldClipPath, outlinePaint)

        // Stredová železná puklica (Shield Boss)
        val bossR = 5.2f * u
        canvas.drawCircle(0f, 0f, bossR, metalBasePaint)
        canvas.drawCircle(-bossR * 0.25f, -bossR * 0.28f, bossR * 0.42f, metalHighlightPaint)
        outlinePaint.strokeWidth = 1.6f * u
        canvas.drawCircle(0f, 0f, bossR, outlinePaint)

        // Zabodnutý zlomený vikingský šíp v štíte
        arrowShaftStrokePaint.strokeWidth = 1.8f * u
        canvas.drawLine(-irx * 0.45f, -iry * 0.25f, -rx * 1.15f, -ry * 0.62f, arrowShaftStrokePaint)
        canvas.drawCircle(-rx * 1.15f, -ry * 0.62f, 2.0f * u, arrowFletchPaint)

        canvas.restore()
    }

    /**
     * Vytvorí oválny okraj štítu so skutočným vyštiepeným zásekom v pravom hornom kvadrante,
     * aby cez vyštiepené miesto presvitalo skutočné herné pozadie.
     */
    private fun buildNotchedShieldPath(out: Path, rx: Float, ry: Float) {
        out.reset()
        rect.set(-rx, -ry, rx, ry)
        // Začneme tesne za zásekom (-18°) a obídeme štít po predný okraj záseku (-50° -> 328° oblúk)
        out.arcTo(rect, -18f, 328f, true)
        out.lineTo(rx * 0.46f, -ry * 0.42f)
        out.close()
    }

    companion object {
        private const val AURA_GRADIENT_RADIUS = 100f
    }
}
