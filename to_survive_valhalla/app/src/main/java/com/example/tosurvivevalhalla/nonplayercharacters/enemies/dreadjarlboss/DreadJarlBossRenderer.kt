package com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadjarlboss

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
 * Dedikovaný 2D cel-shaded vektorový renderer pre bossa **Dread Jarl** ([DreadJarlBoss]),
 * vychádzajúci z vizuálneho boss návrhu B1 (*Mŕtvy Jarl / Dread Jarl*):
 * - 2× veľkosť oproti klasickému Draugr Bojovníkovi, kráľovská zlatá koruna s rohmi,
 *   okuliarová prilba Gjermundbu, karmínový roztrhaný plášť so zlatým lemom,
 *   krúžková zbroj s vojnovým rohom pri opasku, nýtované kovové ramenice a nákolenníky.
 * - Štvrtený karmínovo-bridlicový runový štít so zlatým okrajom a obria runová dánska sekera.
 * - Vykresľuje všetky 3 útoky bossa:
 *   1. **Sek bradatou sekerou:** Krátky náprah s varovným oblúkom pred sebou a ostrým sekom (`2 HP`).
 *   2. **Náraz štítom (Shield Bash):** `140 px` výstražný koridor počas `0.4 s` prípravy, výpad štítom vpred a nárazový záblesk (`4 HP` + odhodenie).
 *   3. **Posmrtný zúfalý švih:** Výstražný `115 px` kruh a dramatický `360°` otočkový sek okolo celého tela (`6 HP`).
 * - Nulová alokácia v render slučke (všetky `Paint`, `Path`, `RectF` a `RadialGradient` sú predalokované).
 */
class DreadJarlBossRenderer {

    // --- Paleta Dread Jarl (B1) ---
    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#101318")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val plankStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#82101318")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#77060A0E")
        style = Paint.Style.FILL
    }
    private val mistWispPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4867E8F9")
        style = Paint.Style.FILL
    }
    private val skinBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#566A7A")
        style = Paint.Style.FILL
    }
    private val skinShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#34434F")
        style = Paint.Style.FILL
    }
    private val tunicBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2B3440")
        style = Paint.Style.FILL
    }
    private val tunicDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1A2029")
        style = Paint.Style.FILL
    }
    private val tunicLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#415061")
        style = Paint.Style.FILL
    }
    private val furBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7D756A")
        style = Paint.Style.FILL
    }
    private val furShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4D4740")
        style = Paint.Style.FILL
    }
    private val metalDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#262D36")
        style = Paint.Style.FILL
    }
    private val metalDarkStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#262D36")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val metalBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5F6E7D")
        style = Paint.Style.FILL
    }
    private val metalBaseStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5F6E7D")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val metalHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#ADBFD1")
        style = Paint.Style.FILL
    }
    private val metalHighlightStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#ADBFD1")
        style = Paint.Style.STROKE
    }
    private val goldTrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D99A2B")
        style = Paint.Style.FILL
    }
    private val goldTrimStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D99A2B")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val shieldWoodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3B4552")
        style = Paint.Style.FILL
    }
    private val shieldWoodDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#232A33")
        style = Paint.Style.FILL
    }
    private val shieldRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#C28725")
        style = Paint.Style.FILL
    }
    private val capeBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#991B1B")
        style = Paint.Style.FILL
    }
    private val capeShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5E0E0E")
        style = Paint.Style.FILL
    }
    private val beardBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#708291")
        style = Paint.Style.FILL
    }
    private val beardHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B2C4D4")
        style = Paint.Style.FILL
    }
    private val hornPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D8CEBA")
        style = Paint.Style.FILL
    }
    private val warHornPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DDD3BE")
        style = Paint.Style.FILL
    }
    private val haftWoodStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5C3D28")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val eyeOuterGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5F67E8F9")
        style = Paint.Style.FILL
    }
    private val eyeInnerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#BD67E8F9")
        style = Paint.Style.FILL
    }
    private val eyeTrailStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9667E8F9")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val eyeCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#ECFEFF")
        style = Paint.Style.FILL
    }
    private val runeGlowStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#67E8F9")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val runeCoreStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#ECFEFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val auraRingStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8267E8F9")
        style = Paint.Style.STROKE
    }

    // Predalokované radiálne aury pod bossom
    private val bossAuraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            AURA_GRADIENT_RADIUS,
            intArrayOf(
                Color.parseColor("#7367E8F9"),
                Color.parseColor("#3067E8F9"),
                Color.TRANSPARENT
            ),
            floatArrayOf(0f, 0.62f, 1f),
            Shader.TileMode.CLAMP
        )
    }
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

    // --- Telegrafy a efekty pre 3 špeciálne útoky ---
    private val axeTelegraphFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3867E8F9")
        style = Paint.Style.FILL
    }
    private val axeTelegraphBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#AA67E8F9")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val axeSlashOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CC67E8F9")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val axeSlashCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F0ECFEFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val bashLaneFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#40D99A2B")
        style = Paint.Style.FILL
    }
    private val bashLaneSweepPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#75F59E0B")
        style = Paint.Style.FILL
    }
    private val bashLaneBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DDFBBF24")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val bashImpactRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DD67E8F9")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val desperateDangerFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#38DC2626")
        style = Paint.Style.FILL
    }
    private val desperateDangerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DDF87171")
        style = Paint.Style.STROKE
    }
    private val desperateSpinOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DDDC2626")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val desperateSpinMidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EE67E8F9")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val desperateSpinCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F5FEF08A")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    // Predalokované cesty a obdĺžniky
    private val path = Path()
    private val accentPath = Path()
    private val shieldClipPath = Path()
    private val fxPath = Path()
    private val rect = RectF()

    /**
     * Vykreslí zemné telegrafy a efektové zóny útokov bossa (volá sa pred vykreslením entít).
     */
    fun drawGroundEffects(
        canvas: Canvas,
        boss: DreadJarlBoss,
        timeSec: Float,
        baseSpriteSize: Float
    ) {
        if (!boss.isAlive) return
        val u = (baseSpriteSize * DreadJarlBoss.SIZE_MULTIPLIER * 0.96f) / 100f

        // 1. Sek bradatou sekerou — varovný oblúk počas náprahu a následný ostrý oblúkový švih
        if (boss.isAxeCleaving && !boss.axeHitFired) {
            drawAxeCleaveTelegraph(canvas, boss, u)
        }
        if (boss.axeSlashVisualTimer > 0f) {
            drawAxeCleaveSlash(canvas, boss, u)
        }

        // 2. Náraz štítom (Shield Bash) — výstražná 140 px dráha prípravy + nárazový kruh
        if (boss.isPreparingShieldBash || boss.isLungingShieldBash) {
            drawShieldBashTelegraph(canvas, boss, u)
        }
        if (boss.shieldBashImpactVisualTimer > 0f) {
            drawShieldBashImpact(canvas, boss, u)
        }

        // 3. Posmrtný zúfalý švih — 115 px varovný kruh a 360° otočkový sek
        if (boss.isDesperateCleaving && boss.desperateCleaveElapsedSeconds < boss.desperateCleaveWindupSeconds) {
            drawDesperateCleaveTelegraph(canvas, boss, u)
        }
        if (boss.desperateCleaveVisualTimer > 0f || (boss.isDesperateCleaving && boss.desperateCleaveSpinProgress > 0f)) {
            drawDesperateCleaveSpinFx(canvas, boss, timeSec, u)
        }
    }

    private fun drawAxeCleaveTelegraph(canvas: Canvas, boss: DreadJarlBoss, u: Float) {
        val progress = boss.axeWindupProgress
        val reach = boss.axeArcReach
        val centerDeg = (atan2(boss.axeDirY, boss.axeDirX) * 180.0 / PI).toFloat()
        val halfDeg = (boss.axeArcHalfAngleRad * 180.0 / PI).toFloat()

        rect.set(boss.x - reach, boss.y - reach, boss.x + reach, boss.y + reach)
        fxPath.reset()
        fxPath.moveTo(boss.x, boss.y)
        fxPath.arcTo(rect, centerDeg - halfDeg, halfDeg * 2f, false)
        fxPath.close()

        axeTelegraphFillPaint.alpha = (35 + progress * 75).toInt().coerceIn(35, 110)
        canvas.drawPath(fxPath, axeTelegraphFillPaint)

        axeTelegraphBorderPaint.strokeWidth = 2.6f * u * 0.5f
        axeTelegraphBorderPaint.alpha = (110 + progress * 120).toInt().coerceIn(110, 230)
        canvas.drawArc(rect, centerDeg - halfDeg, halfDeg * 2f, false, axeTelegraphBorderPaint)
    }

    private fun drawAxeCleaveSlash(canvas: Canvas, boss: DreadJarlBoss, u: Float) {
        val frac = (boss.axeSlashVisualTimer / DreadJarlBoss.AXE_SLASH_VISUAL_DURATION_SECONDS).coerceIn(0f, 1f)
        val reach = boss.axeArcReach * (0.94f + (1f - frac) * 0.12f)
        val centerDeg = (atan2(boss.axeDirY, boss.axeDirX) * 180.0 / PI).toFloat()
        val halfDeg = (boss.axeArcHalfAngleRad * 180.0 / PI).toFloat()

        rect.set(boss.x - reach, boss.y - reach, boss.x + reach, boss.y + reach)

        axeSlashOuterPaint.alpha = (frac * 210f).toInt().coerceIn(0, 210)
        axeSlashOuterPaint.strokeWidth = (10f * frac + 3f) * (u * 0.55f)
        canvas.drawArc(rect, centerDeg - halfDeg, halfDeg * 2f, false, axeSlashOuterPaint)

        axeSlashCorePaint.alpha = (frac * 240f).toInt().coerceIn(0, 240)
        axeSlashCorePaint.strokeWidth = (4.5f * frac + 1.5f) * (u * 0.55f)
        canvas.drawArc(rect, centerDeg - halfDeg * 0.85f, halfDeg * 1.7f, false, axeSlashCorePaint)
    }

    private fun drawShieldBashTelegraph(canvas: Canvas, boss: DreadJarlBoss, u: Float) {
        val angleDeg = (atan2(boss.bashDirY, boss.bashDirX) * 180.0 / PI).toFloat()
        val laneLen = boss.shieldBashDistance + boss.radius * 0.55f
        val halfW = boss.radius * 0.68f
        val progress = if (boss.isPreparingShieldBash) boss.shieldBashPrepProgress else 1f

        canvas.save()
        canvas.translate(boss.bashStartX, boss.bashStartY)
        canvas.rotate(angleDeg)

        // Obrys 140 px výpadovej zóny so šípkou vpredu
        fxPath.reset()
        fxPath.moveTo(0f, -halfW)
        fxPath.lineTo(laneLen - 34f, -halfW)
        fxPath.lineTo(laneLen, 0f)
        fxPath.lineTo(laneLen - 34f, halfW)
        fxPath.lineTo(0f, halfW)
        fxPath.close()

        bashLaneFillPaint.alpha = if (boss.isPreparingShieldBash) 70 else 45
        canvas.drawPath(fxPath, bashLaneFillPaint)

        // Plniaci sa ukazovateľ 0.4 s prípravy
        if (boss.isPreparingShieldBash) {
            val fillLen = laneLen * progress
            rect.set(0f, -halfW * 0.88f, fillLen.coerceAtMost(laneLen - 14f), halfW * 0.88f)
            bashLaneSweepPaint.alpha = (75 + progress * 95).toInt().coerceIn(75, 170)
            canvas.drawRect(rect, bashLaneSweepPaint)
        }

        bashLaneBorderPaint.strokeWidth = 2.4f * u * 0.55f
        bashLaneBorderPaint.alpha = if (boss.isPreparingShieldBash) 225 else 150
        canvas.drawPath(fxPath, bashLaneBorderPaint)

        // Šípka v smere výpadu štítom
        val chevX = laneLen * (0.45f + progress * 0.25f)
        canvas.drawLine(chevX - 18f, -halfW * 0.45f, chevX, 0f, bashLaneBorderPaint)
        canvas.drawLine(chevX - 18f, halfW * 0.45f, chevX, 0f, bashLaneBorderPaint)

        canvas.restore()
    }

    private fun drawShieldBashImpact(canvas: Canvas, boss: DreadJarlBoss, u: Float) {
        val frac = (boss.shieldBashImpactVisualTimer / DreadJarlBoss.SHIELD_BASH_IMPACT_VISUAL_SECONDS).coerceIn(0f, 1f)
        val r = 24f + (1f - frac) * 74f
        bashImpactRingPaint.alpha = (frac * 225f).toInt().coerceIn(0, 225)
        bashImpactRingPaint.strokeWidth = (6f * frac + 2f) * (u * 0.55f)
        canvas.drawCircle(boss.shieldBashImpactX, boss.shieldBashImpactY, r, bashImpactRingPaint)
    }

    private fun drawDesperateCleaveTelegraph(canvas: Canvas, boss: DreadJarlBoss, u: Float) {
        val progress = boss.desperateCleaveWindupProgress
        val r = boss.desperateCleaveRadius
        val cx = boss.desperateCleaveOriginX
        val cy = boss.desperateCleaveOriginY

        desperateDangerFillPaint.alpha = (42 + progress * 78).toInt().coerceIn(42, 120)
        canvas.drawCircle(cx, cy, r, desperateDangerFillPaint)

        // Rozširujúci sa vnútorný prstenec odpočítavajúci náprah
        desperateDangerBorderPaint.strokeWidth = 2.8f * u * 0.55f
        desperateDangerBorderPaint.alpha = 210
        canvas.drawCircle(cx, cy, r, desperateDangerBorderPaint)

        desperateDangerBorderPaint.alpha = (120 + progress * 110).toInt().coerceIn(120, 230)
        canvas.drawCircle(cx, cy, r * progress, desperateDangerBorderPaint)
    }

    private fun drawDesperateCleaveSpinFx(
        canvas: Canvas,
        boss: DreadJarlBoss,
        timeSec: Float,
        u: Float
    ) {
        val frac = if (boss.desperateCleaveVisualTimer > 0f) {
            (boss.desperateCleaveVisualTimer / DreadJarlBoss.DESPERATE_CLEAVE_VISUAL_DURATION_SECONDS).coerceIn(0f, 1f)
        } else {
            1f - boss.desperateCleaveSpinProgress * 0.4f
        }
        val cx = boss.desperateCleaveOriginX
        val cy = boss.desperateCleaveOriginY
        val r = boss.desperateCleaveRadius * (0.94f + (1f - frac) * 0.10f)
        val startDeg = (boss.desperateCleaveSpinProgress * 360f + timeSec * 420f) % 360f

        rect.set(cx - r, cy - r, cx + r, cy + r)

        desperateSpinOuterPaint.alpha = (frac * 215f).toInt().coerceIn(0, 215)
        desperateSpinOuterPaint.strokeWidth = (15f * frac + 4f) * (u * 0.55f)
        canvas.drawArc(rect, startDeg, 315f, false, desperateSpinOuterPaint)

        desperateSpinMidPaint.alpha = (frac * 230f).toInt().coerceIn(0, 230)
        desperateSpinMidPaint.strokeWidth = (8.5f * frac + 2.5f) * (u * 0.55f)
        canvas.drawArc(rect, startDeg + 25f, 285f, false, desperateSpinMidPaint)

        desperateSpinCorePaint.alpha = (frac * 245f).toInt().coerceIn(0, 245)
        desperateSpinCorePaint.strokeWidth = (3.8f * frac + 1.2f) * (u * 0.55f)
        canvas.drawArc(rect, startDeg + 55f, 240f, false, desperateSpinCorePaint)
    }

    /**
     * Vykreslí 2× model bossa **Dread Jarl** (*Mŕtvy Jarl*).
     */
    fun drawDreadJarlBoss(
        canvas: Canvas,
        enemy: Enemy,
        baseSpriteSize: Float,
        timeSec: Float
    ) {
        val boss = enemy as? DreadJarlBoss
        val bossSpriteSize = baseSpriteSize * DreadJarlBoss.SIZE_MULTIPLIER
        val u = (bossSpriteSize * 0.96f) / 100f
        val t = enemy.animTime
        val moving = enemy.isMoving

        val stride = if (moving) sin(t * 1.05f) else 0f
        val strideCos = if (moving) cos(t * 1.05f) else 1f
        val bodyBobY = if (moving) -abs(stride) * 2.6f * u else sin(t * 0.85f) * 1.0f * u
        val capeFlutter = if (moving) sin(t * 1.35f) * 4.5f * u else sin(t * 0.8f) * 1.8f * u
        val eyePulse = 0.90f + 0.22f * sin(timeSec * 3.8f + t * 0.4f)

        // Špeciálne pozície pre 3 útoky bossa
        val axeSwingAmount = computeAxeSwingAmount(boss)
        val shieldBashPush = computeShieldBashPush(boss)
        val spinAngleDeg = if (boss != null && boss.isDesperateCleaving && boss.desperateCleaveSpinProgress > 0f) {
            boss.desperateCleaveSpinProgress * 360f
        } else {
            0f
        }
        val desperateWindupLean = if (boss != null && boss.isDesperateCleaving && boss.desperateCleaveSpinProgress <= 0f) {
            -boss.desperateCleaveWindupProgress * 14f
        } else {
            0f
        }

        canvas.save()
        canvas.translate(enemy.x, enemy.y + 1f * u)
        if (!enemy.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        // 0. Mocná boss aura pod nohami + spektrálna hmla
        drawGroundAuraAndShadow(canvas, u, timeSec, enemy.isHowlBuffActive)

        // Ak prebieha 360° otočkový švih, otočíme celú hornú bojovú siluetu
        if (spinAngleDeg > 0f) {
            canvas.save()
            canvas.rotate(spinAngleDeg)
        }

        // 1. Majestátny roztrhaný karmínový kráľovský plášť so zlatým lemom
        drawRoyalCape(canvas, u, bodyBobY, capeFlutter)

        // 2. Zadná ruka a obria runová dánska sekera
        drawAxeArmAndDaneAxe(canvas, u, bodyBobY, stride, axeSwingAmount, spinAngleDeg > 0f)

        // 3. Ťažké obrnené nohy bossa s kovovými nákolenníkmi
        drawBossLegs(canvas, u, stride, strideCos, moving)

        // 4. Široký mohutný trup (krúžková zbroj, zlatá pracka, vojnový roh), ramenice, korunovaná hlava a runový štít
        canvas.save()
        canvas.translate(shieldBashPush * 5f * u, bodyBobY)
        canvas.rotate(4.5f + (if (moving) stride * 2.0f else 0f) + axeSwingAmount * 7f + shieldBashPush * 9f + desperateWindupLean)

        drawBossTorso(canvas, u)
        drawBossShoulders(canvas, u)
        drawBossHeadAndCrown(canvas, u, eyePulse)
        drawShieldArmAndRoyalShield(canvas, u, stride, shieldBashPush)

        canvas.restore()

        if (spinAngleDeg > 0f) {
            canvas.restore()
        }

        canvas.restore()
    }

    private fun computeAxeSwingAmount(boss: DreadJarlBoss?): Float {
        if (boss == null) return 0f
        if (boss.isDesperateCleaving) {
            return if (boss.desperateCleaveSpinProgress <= 0f) {
                -0.45f * boss.desperateCleaveWindupProgress
            } else {
                0.95f
            }
        }
        if (!boss.isAxeCleaving) return 0f
        val windup = boss.axeWindupDurationSeconds.coerceAtLeast(0.01f)
        val total = boss.axeTotalDurationSeconds.coerceAtLeast(windup + 0.01f)
        val elapsed = boss.axeElapsedSeconds
        return if (elapsed < windup) {
            -(elapsed / windup) * 0.45f
        } else {
            val p = ((elapsed - windup) / (total - windup)).coerceIn(0f, 1f)
            if (p < 0.40f) {
                -0.45f + (p / 0.40f) * 1.45f
            } else {
                1.0f - ((p - 0.40f) / 0.60f)
            }
        }
    }

    private fun computeShieldBashPush(boss: DreadJarlBoss?): Float {
        if (boss == null) return 0f
        return when {
            boss.isPreparingShieldBash -> -0.35f * boss.shieldBashPrepProgress
            boss.isLungingShieldBash -> 1.0f
            else -> 0f
        }
    }

    private fun drawGroundAuraAndShadow(
        canvas: Canvas,
        u: Float,
        timeSec: Float,
        isHowlBuffActive: Boolean
    ) {
        val cy = 41.5f * u
        val rx = 42f * u
        val pulse = 0.94f + 0.08f * sin(timeSec * 3.0f)

        canvas.save()
        canvas.translate(0f, cy)
        canvas.scale((rx * pulse) / AURA_GRADIENT_RADIUS, (rx * 0.28f * pulse) / AURA_GRADIENT_RADIUS)
        canvas.drawCircle(0f, 0f, AURA_GRADIENT_RADIUS, if (isHowlBuffActive) howlRageAuraPaint else bossAuraPaint)
        canvas.restore()

        auraRingStrokePaint.strokeWidth = 1.6f * u
        rect.set(-rx * 0.82f * pulse, cy - rx * 0.21f * pulse, rx * 0.82f * pulse, cy + rx * 0.21f * pulse)
        canvas.drawOval(rect, auraRingStrokePaint)

        // Tieň pod bossom
        rect.set(-28f * u * 1.24f, 37.5f * u, 28f * u * 1.24f, 46.5f * u)
        canvas.drawOval(rect, shadowPaint)

        // Spektrálna hmla okolo nôh
        val wispDrift = sin(timeSec * 2.2f) * 2.5f * u
        canvas.drawCircle(-27.5f * u, 32f * u + wispDrift, 8.7f * u, mistWispPaint)
        canvas.drawCircle(22.5f * u, 35f * u - wispDrift, 7.5f * u, mistWispPaint)
        canvas.drawCircle(-35f * u, 18f * u - wispDrift * 0.7f, 5.6f * u, mistWispPaint)
        canvas.drawCircle(30f * u, 20f * u + wispDrift * 0.7f, 5.2f * u, mistWispPaint)
    }

    private fun drawRoyalCape(canvas: Canvas, u: Float, bodyBobY: Float, capeFlutter: Float) {
        val reach = -46f
        val bottom = 34f

        path.reset()
        path.moveTo(-10f * u, -18f * u + bodyBobY)
        path.quadTo((reach * 0.55f) * u - capeFlutter * 0.45f, -4f * u + bodyBobY, reach * u - capeFlutter, (bottom - 4f) * u + bodyBobY * 0.4f)
        path.lineTo((reach + 7f) * u - capeFlutter * 0.85f, (bottom + 5f) * u)
        path.lineTo((reach + 12f) * u - capeFlutter * 0.7f, (bottom - 2f) * u)
        path.lineTo((reach + 18f) * u - capeFlutter * 0.55f, (bottom + 7f) * u)
        path.lineTo((reach + 24f) * u - capeFlutter * 0.35f, (bottom - 1f) * u)
        path.lineTo(-4f * u, (bottom + 3f) * u)
        path.lineTo(-2f * u, -12f * u + bodyBobY)
        path.close()
        canvas.drawPath(path, capeBasePaint)

        accentPath.reset()
        accentPath.moveTo(-8f * u, -13f * u + bodyBobY)
        accentPath.quadTo((reach * 0.45f) * u - capeFlutter * 0.35f, 4f * u + bodyBobY * 0.5f, (reach + 8f) * u - capeFlutter * 0.75f, (bottom + 1f) * u)
        accentPath.lineTo(-4f * u, (bottom + 2f) * u)
        accentPath.close()
        canvas.drawPath(accentPath, capeShadowPaint)

        // Zlatý kráľovský lem plášťa
        goldTrimStrokePaint.strokeWidth = 2.2f * u
        accentPath.reset()
        accentPath.moveTo((reach + 2f) * u - capeFlutter * 0.95f, (bottom - 3f) * u)
        accentPath.lineTo((reach + 7f) * u - capeFlutter * 0.85f, (bottom + 4f) * u)
        accentPath.lineTo((reach + 12f) * u - capeFlutter * 0.7f, (bottom - 2f) * u)
        accentPath.lineTo((reach + 18f) * u - capeFlutter * 0.55f, (bottom + 6f) * u)
        canvas.drawPath(accentPath, goldTrimStrokePaint)

        outlinePaint.strokeWidth = 1.6f * u
        canvas.drawPath(path, outlinePaint)
    }

    private fun drawBossLegs(canvas: Canvas, u: Float, stride: Float, strideCos: Float, moving: Boolean) {
        val wMul = 1.24f
        val frontOffset = if (moving) stride * 8.5f * u else 0f
        val backOffset = -frontOffset
        val frontLift = if (moving && strideCos > 0f) strideCos * 3.8f * u else 0f
        val backLift = if (moving && strideCos < 0f) -strideCos * 3.8f * u else 0f

        drawSingleBossLeg(
            canvas, u,
            hipX = 5.5f * u * wMul, hipY = 14f * u,
            footX = 12.5f * u * wMul + frontOffset, footY = 40.5f * u - frontLift,
            trouserPaint = tunicDarkPaint,
            thickness = 5.2f * wMul
        )
        drawSingleBossLeg(
            canvas, u,
            hipX = -5.5f * u * wMul, hipY = 14f * u,
            footX = -11.5f * u * wMul + backOffset, footY = 40.0f * u - backLift,
            trouserPaint = tunicBasePaint,
            thickness = 5.4f * wMul
        )
    }

    private fun drawSingleBossLeg(
        canvas: Canvas,
        u: Float,
        hipX: Float,
        hipY: Float,
        footX: Float,
        footY: Float,
        trouserPaint: Paint,
        thickness: Float
    ) {
        val kneeX = (hipX + footX) * 0.5f + 2.2f * u
        val kneeY = (hipY + footY) * 0.5f
        val hw = thickness * u
        outlinePaint.strokeWidth = 1.5f * u

        path.reset()
        path.moveTo(hipX - hw * 0.9f, hipY)
        path.lineTo(hipX + hw * 0.9f, hipY)
        path.lineTo(kneeX + hw * 0.8f, kneeY)
        path.lineTo(kneeX - hw * 0.8f, kneeY)
        path.close()
        canvas.drawPath(path, trouserPaint)
        canvas.drawPath(path, outlinePaint)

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

        // Kovový nákolenník bossa
        rect.set(kneeX - hw * 0.95f, kneeY - 3.2f * u, kneeX + hw * 1.05f, kneeY + 3.4f * u)
        canvas.drawRoundRect(rect, 2f * u, 2f * u, metalBasePaint)
        canvas.drawRoundRect(rect, 2f * u, 2f * u, outlinePaint)
    }

    private fun drawBossTorso(canvas: Canvas, u: Float) {
        val w = 1.28f

        path.reset()
        path.moveTo(-14.5f * u * w, -16.5f * u)
        path.lineTo(14.0f * u * w, -16.0f * u)
        path.lineTo(13.5f * u * w, 12.5f * u)
        path.lineTo(16.5f * u * w, 23.0f * u)
        path.lineTo(9.0f * u * w, 20.5f * u)
        path.lineTo(2.0f * u * w, 24.5f * u)
        path.lineTo(-6.5f * u * w, 21.0f * u)
        path.lineTo(-15.5f * u * w, 23.5f * u)
        path.lineTo(-13.0f * u * w, 12.0f * u)
        path.close()
        canvas.drawPath(path, tunicBasePaint)

        accentPath.reset()
        accentPath.moveTo(-2f * u * w, -15.5f * u)
        accentPath.lineTo(13.2f * u * w, -15.2f * u)
        accentPath.lineTo(12.8f * u * w, 11.5f * u)
        accentPath.lineTo(-1.5f * u * w, 11.5f * u)
        accentPath.close()
        canvas.drawPath(accentPath, tunicLightPaint)

        // Krúžková zbroj na hrudi
        metalHighlightStrokePaint.strokeWidth = 1.0f * u
        for (row in 0..3) {
            val ry = (-10f + row * 5.2f) * u
            for (col in -2..2) {
                val rx = (col * 4.5f * w + (if (row % 2 == 0) 0f else 2.2f)) * u
                canvas.drawCircle(rx, ry, 1.5f * u, metalHighlightStrokePaint)
            }
        }

        // Diagonálny popruh
        metalDarkStrokePaint.strokeWidth = 5.0f * u
        canvas.drawLine(-12f * u * w, -14f * u, 11.5f * u * w, 9.5f * u, metalDarkStrokePaint)

        // Opasok + zlatá kráľovská pracka
        outlinePaint.strokeWidth = 1.5f * u
        rect.set(-14.2f * u * w, 8.8f * u, 14.2f * u * w, 14.5f * u)
        canvas.drawRect(rect, metalDarkPaint)
        canvas.drawRect(rect, outlinePaint)

        rect.set(-2.5f * u * w, 8.0f * u, 6.5f * u * w, 15.2f * u)
        canvas.drawRoundRect(rect, 1.5f * u, 1.5f * u, goldTrimPaint)
        canvas.drawRoundRect(rect, 1.5f * u, 1.5f * u, outlinePaint)

        // Vojnový roh pri opasku Dread Jarla
        accentPath.reset()
        accentPath.moveTo(10f * u * w, 11.5f * u)
        accentPath.quadTo(20f * u * w, 13f * u, 23f * u * w, 21f * u)
        accentPath.lineTo(18.5f * u * w, 23.5f * u)
        accentPath.quadTo(15f * u * w, 16.5f * u, 8.5f * u * w, 15f * u)
        accentPath.close()
        canvas.drawPath(accentPath, warHornPaint)
        canvas.drawPath(accentPath, outlinePaint)

        goldTrimStrokePaint.strokeWidth = 1.8f * u
        canvas.drawLine(18.5f * u * w, 19.5f * u, 22.2f * u * w, 18.0f * u, goldTrimStrokePaint)

        outlinePaint.strokeWidth = 1.6f * u
        canvas.drawPath(path, outlinePaint)
    }

    private fun drawBossShoulders(canvas: Canvas, u: Float) {
        val w = 1.30f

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

        // Masívne nýtované kovové ramenice
        drawPauldronPlate(canvas, -15.5f * u * w, -14.0f * u, 11.5f * u, 8.5f * u, u)
        drawPauldronPlate(canvas, 13.5f * u * w, -13.5f * u, 9.8f * u, 7.2f * u, u)
    }

    private fun drawPauldronPlate(canvas: Canvas, cx: Float, cy: Float, rx: Float, ry: Float, u: Float) {
        rect.set(cx - rx, cy - ry, cx + rx, cy + ry)
        canvas.drawOval(rect, metalBasePaint)

        rect.set(cx - rx * 0.65f, cy - ry * 0.72f, cx + rx * 0.55f, cy - ry * 0.08f)
        canvas.drawOval(rect, metalHighlightPaint)

        rect.set(cx - rx, cy - ry, cx + rx, cy + ry)
        outlinePaint.strokeWidth = 1.6f * u
        canvas.drawOval(rect, outlinePaint)

        canvas.drawCircle(cx - rx * 0.45f, cy + ry * 0.25f, 1.3f * u, goldTrimPaint)
        canvas.drawCircle(cx + rx * 0.45f, cy + ry * 0.25f, 1.3f * u, goldTrimPaint)
        canvas.drawCircle(cx, cy - ry * 0.1f, 1.5f * u, goldTrimPaint)
    }

    private fun drawBossHeadAndCrown(canvas: Canvas, u: Float, eyePulse: Float) {
        canvas.save()
        canvas.translate(2.5f * u, -31.0f * u)

        // Tvár bossa
        canvas.drawCircle(1.2f * u, 1.6f * u, 11.4f * u, skinBasePaint)
        accentPath.reset()
        rect.set(-10.2f * u, -9.8f * u, 12.6f * u, 13.0f * u)
        accentPath.addArc(rect, 115f, 115f)
        canvas.drawPath(accentPath, skinShadowPaint)
        outlinePaint.strokeWidth = 1.7f * u
        canvas.drawCircle(1.2f * u, 1.6f * u, 11.4f * u, outlinePaint)

        // Dlhá boss brada
        val len = 24f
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

        // Žiariace bledomodré oko + spektrálny prúd svetla
        val ex = 6.6f * u
        val ey = 0.8f * u
        val er = 3.0f * u
        canvas.drawCircle(ex, ey, er * 2.15f * eyePulse, eyeOuterGlowPaint)
        canvas.drawCircle(ex, ey, er * 1.28f * eyePulse, eyeInnerGlowPaint)
        canvas.drawCircle(ex + 0.3f * u, ey, er * 0.72f, eyeCorePaint)
        outlinePaint.strokeWidth = 0.85f * u
        canvas.drawCircle(ex, ey, er * 1.05f, outlinePaint)

        eyeTrailStrokePaint.strokeWidth = 2.0f * u
        canvas.drawLine(5.8f * u, 0.6f * u, -3.5f * u, -2.5f * u, eyeTrailStrokePaint)

        // Mohutné zahnuté vikingské rohy
        drawBossHorns(canvas, u)

        // Okuliarová prilba Gjermundbu so zlatým pásikom
        path.reset()
        path.moveTo(-11.2f * u, -1.5f * u)
        path.cubicTo(-11.2f * u, -15.5f * u, 11.8f * u, -15.5f * u, 12.8f * u, -1.5f * u)
        path.quadTo(1.2f * u, -4.5f * u, -11.2f * u, -1.5f * u)
        path.close()
        canvas.drawPath(path, metalBasePaint)

        accentPath.reset()
        accentPath.moveTo(-4.0f * u, -12.0f * u)
        accentPath.quadTo(4.2f * u, -12.6f * u, 8.6f * u, -4.4f * u)
        accentPath.quadTo(1.8f * u, -5.8f * u, -4.0f * u, -12.0f * u)
        accentPath.close()
        canvas.drawPath(accentPath, metalHighlightPaint)

        outlinePaint.strokeWidth = 1.6f * u
        canvas.drawPath(path, outlinePaint)

        // Zlatý čelný pásik prilby
        accentPath.reset()
        accentPath.moveTo(-11.4f * u, -3.8f * u)
        accentPath.quadTo(1.2f * u, -6.4f * u, 13.0f * u, -3.5f * u)
        accentPath.lineTo(12.6f * u, -0.6f * u)
        accentPath.quadTo(1.2f * u, -3.4f * u, -11.0f * u, -0.6f * u)
        accentPath.close()
        canvas.drawPath(accentPath, goldTrimPaint)
        outlinePaint.strokeWidth = 1.5f * u
        canvas.drawPath(accentPath, outlinePaint)

        // Okuliarová maska + nánosník
        metalBaseStrokePaint.strokeWidth = 2.6f * u
        canvas.drawCircle(6.2f * u, 1.0f * u, 4.3f * u, metalBaseStrokePaint)
        outlinePaint.strokeWidth = 1.1f * u
        canvas.drawCircle(6.2f * u, 1.0f * u, 5.4f * u, outlinePaint)
        rect.set(9.0f * u, -3.5f * u, 12.0f * u, 6.0f * u)
        canvas.drawRoundRect(rect, 1.0f * u, 1.0f * u, metalBasePaint)
        canvas.drawRoundRect(rect, 1.0f * u, 1.0f * u, outlinePaint)

        // Kráľovská zlatá koruna nad prilbou
        accentPath.reset()
        accentPath.moveTo(-9.5f * u, -10.5f * u)
        accentPath.lineTo(-7.5f * u, -20.5f * u)
        accentPath.lineTo(-3.0f * u, -13.5f * u)
        accentPath.lineTo(1.5f * u, -24.5f * u)
        accentPath.lineTo(5.8f * u, -13.5f * u)
        accentPath.lineTo(10.0f * u, -19.5f * u)
        accentPath.lineTo(11.0f * u, -10.0f * u)
        accentPath.quadTo(1.0f * u, -12.8f * u, -9.5f * u, -10.5f * u)
        accentPath.close()
        canvas.drawPath(accentPath, goldTrimPaint)
        outlinePaint.strokeWidth = 1.5f * u
        canvas.drawPath(accentPath, outlinePaint)

        canvas.restore()
    }

    private fun drawBossHorns(canvas: Canvas, u: Float) {
        outlinePaint.strokeWidth = 1.6f * u

        // Ľavý roh
        path.reset()
        path.moveTo(-8.5f * u, -6.5f * u)
        path.cubicTo(-22f * u, -8.5f * u, -24f * u, -22f * u, -14.5f * u, -28f * u)
        path.cubicTo(-17f * u, -19f * u, -14f * u, -12.5f * u, -5.5f * u, -11.0f * u)
        path.close()
        canvas.drawPath(path, hornPaint)
        canvas.drawPath(path, outlinePaint)

        // Pravý roh
        path.reset()
        path.moveTo(8.5f * u, -8.5f * u)
        path.cubicTo(19f * u, -11f * u, 22f * u, -21f * u, 15.5f * u, -26.5f * u)
        path.cubicTo(16f * u, -19f * u, 13f * u, -13.5f * u, 6.0f * u, -11.5f * u)
        path.close()
        canvas.drawPath(path, hornPaint)
        canvas.drawPath(path, outlinePaint)

        canvas.drawCircle(-14.8f * u, -27.2f * u, 1.8f * u, metalDarkPaint)
        canvas.drawCircle(15.6f * u, -25.8f * u, 1.6f * u, metalDarkPaint)
    }

    private fun drawAxeArmAndDaneAxe(
        canvas: Canvas,
        u: Float,
        bodyBobY: Float,
        stride: Float,
        swingAmount: Float,
        isSpinning: Boolean
    ) {
        val shoulderX = 10f * u
        val shoulderY = -12f * u + bodyBobY
        val armAngleDeg = if (isSpinning) 52f else (-stride * 7f + swingAmount * 74f)

        canvas.save()
        canvas.translate(shoulderX, shoulderY)
        canvas.rotate(armAngleDeg)
        canvas.translate(-shoulderX, -shoulderY)

        val handX = 25.5f * u
        val handY = -15.5f * u + bodyBobY

        // Zadná ruka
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

        // Dlhá násada obrej dánskej sekery
        val haftBottomX = handX - 14f * u
        val haftBottomY = handY + 20f * u
        val haftTopX = handX + 16f * u
        val haftTopY = handY - 24f * u

        outlinePaint.strokeWidth = 7.4f * u
        canvas.drawLine(haftBottomX, haftBottomY, haftTopX, haftTopY, outlinePaint)

        haftWoodStrokePaint.strokeWidth = 4.8f * u
        canvas.drawLine(haftBottomX, haftBottomY, haftTopX, haftTopY, haftWoodStrokePaint)

        goldTrimStrokePaint.strokeWidth = 2.0f * u
        canvas.drawLine(handX - 2f * u, handY + 4f * u, handX + 2.5f * u, handY - 2f * u, goldTrimStrokePaint)

        // Obria runová bradatá čepeľ so zadnou špičkou
        canvas.save()
        canvas.translate(haftTopX - 2.0f * u, haftTopY + 3.0f * u)
        canvas.rotate(33f)

        val bs = 1.38f
        path.reset()
        path.moveTo(-4.0f * u * bs, -5.5f * u * bs)
        path.lineTo(4.0f * u * bs, -6.0f * u * bs)
        path.quadTo(11.5f * u * bs, -11.5f * u * bs, 18.5f * u * bs, -13.0f * u * bs)
        path.quadTo(23.5f * u * bs, -1.5f * u * bs, 19.5f * u * bs, 15.5f * u * bs)
        path.quadTo(11.5f * u * bs, 14.5f * u * bs, 6.5f * u * bs, 8.5f * u * bs)
        path.quadTo(5.0f * u * bs, 3.0f * u * bs, 2.5f * u * bs, 4.5f * u * bs)
        path.lineTo(-4.0f * u * bs, 5.0f * u * bs)
        path.close()
        canvas.drawPath(path, metalBasePaint)

        // Lesklé ostrie čepele
        accentPath.reset()
        accentPath.moveTo(15.0f * u * bs, -11.2f * u * bs)
        accentPath.lineTo(18.5f * u * bs, -13.0f * u * bs)
        accentPath.quadTo(23.5f * u * bs, -1.5f * u * bs, 19.5f * u * bs, 15.5f * u * bs)
        accentPath.lineTo(15.2f * u * bs, 13.0f * u * bs)
        accentPath.quadTo(19.0f * u * bs, -0.5f * u * bs, 15.0f * u * bs, -11.2f * u * bs)
        accentPath.close()
        canvas.drawPath(accentPath, metalHighlightPaint)

        // Žiariaca runa na čepeli
        runeCoreStrokePaint.strokeWidth = 1.6f * u
        canvas.drawLine(8f * u * bs, -4f * u * bs, 13.5f * u * bs, 4f * u * bs, runeCoreStrokePaint)
        canvas.drawLine(12.5f * u * bs, -4f * u * bs, 8.5f * u * bs, 2f * u * bs, runeCoreStrokePaint)

        outlinePaint.strokeWidth = 1.7f * u
        canvas.drawPath(path, outlinePaint)

        // Zadná bojová špička
        accentPath.reset()
        accentPath.moveTo(-4.0f * u * bs, -4.5f * u * bs)
        accentPath.lineTo(-12.5f * u * bs, -0.5f * u * bs)
        accentPath.lineTo(-4.0f * u * bs, 4.5f * u * bs)
        accentPath.close()
        canvas.drawPath(accentPath, metalDarkPaint)
        canvas.drawPath(accentPath, outlinePaint)

        canvas.restore()

        // Ruka zvierajúca porisko
        canvas.drawCircle(handX, handY, 5.2f * u, metalDarkPaint)
        outlinePaint.strokeWidth = 1.5f * u
        canvas.drawCircle(handX, handY, 5.2f * u, outlinePaint)

        canvas.restore()
    }

    private fun drawShieldArmAndRoyalShield(
        canvas: Canvas,
        u: Float,
        stride: Float,
        shieldBashPush: Float
    ) {
        val sx = (-15.5f + shieldBashPush * 22f) * u
        val sy = (4.0f + stride * 1.4f - shieldBashPush * 3f) * u
        val rx = 19.5f * u
        val ry = 24.5f * u

        // Predná ruka za štítom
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
        canvas.rotate(-9f + stride * 3.0f + shieldBashPush * 16f)

        val irx = rx * 0.84f
        val iry = ry * 0.84f
        buildNotchedShieldPath(shieldClipPath, rx, ry)

        // Zlatý železný lem štítu
        canvas.drawPath(shieldClipPath, shieldRimPaint)

        canvas.save()
        canvas.clipPath(shieldClipPath)

        rect.set(-irx, -iry, irx, iry)
        canvas.drawOval(rect, shieldWoodPaint)

        // Tmavší pravý tieň
        accentPath.reset()
        accentPath.addArc(rect, -90f, 180f)
        accentPath.close()
        canvas.drawPath(accentPath, shieldWoodDarkPaint)

        // Štvrtený karmínový kráľovský vzor Dread Jarla
        accentPath.reset()
        accentPath.moveTo(0f, 0f)
        accentPath.arcTo(rect, -180f, 90f, false)
        accentPath.close()
        canvas.drawPath(accentPath, capeBasePaint)

        accentPath.reset()
        accentPath.moveTo(0f, 0f)
        accentPath.arcTo(rect, 0f, 90f, false)
        accentPath.close()
        canvas.drawPath(accentPath, capeBasePaint)

        // Dosky dreva
        plankStrokePaint.strokeWidth = 1.1f * u
        canvas.drawLine(-irx * 0.42f, -iry * 0.88f, -irx * 0.42f, iry * 0.88f, plankStrokePaint)
        canvas.drawLine(irx * 0.42f, -iry * 0.88f, irx * 0.42f, iry * 0.88f, plankStrokePaint)

        // Žiariaci runový kruh + 4 runové body
        runeGlowStrokePaint.strokeWidth = 1.8f * u
        rect.set(-irx * 0.74f, -iry * 0.74f, irx * 0.74f, iry * 0.74f)
        canvas.drawOval(rect, runeGlowStrokePaint)
        for (a in 0 until 4) {
            val rad = a * (PI / 2.0) + PI / 4.0
            val px = (cos(rad) * irx * 0.74f).toFloat()
            val py = (sin(rad) * iry * 0.74f).toFloat()
            canvas.drawCircle(px, py, 1.8f * u, eyeCorePaint)
        }

        // Bojové praskliny na štíte
        outlinePaint.strokeWidth = 1.7f * u
        accentPath.reset()
        accentPath.moveTo(rx * 0.48f, -ry * 0.42f)
        accentPath.lineTo(irx * 0.25f, -iry * 0.18f)
        accentPath.lineTo(irx * 0.55f, iry * 0.08f)
        accentPath.moveTo(-rx * 0.65f, ry * 0.55f)
        accentPath.lineTo(-irx * 0.18f, iry * 0.22f)
        canvas.drawPath(accentPath, outlinePaint)

        // Vnútorný obrys dreva
        rect.set(-irx, -iry, irx, iry)
        outlinePaint.strokeWidth = 1.4f * u
        canvas.drawOval(rect, outlinePaint)

        // Nýty po okraji štítu
        for (i in 0 until 6) {
            val angle = i * (PI / 3.0) + 0.3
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

        // Masívna železná puklica v strede
        val bossR = 6.6f * u
        canvas.drawCircle(0f, 0f, bossR, metalBasePaint)
        canvas.drawCircle(-bossR * 0.25f, -bossR * 0.28f, bossR * 0.42f, metalHighlightPaint)
        outlinePaint.strokeWidth = 1.6f * u
        canvas.drawCircle(0f, 0f, bossR, outlinePaint)

        canvas.restore()
    }

    private fun buildNotchedShieldPath(out: Path, rx: Float, ry: Float) {
        out.reset()
        rect.set(-rx, -ry, rx, ry)
        out.arcTo(rect, -18f, 328f, true)
        out.lineTo(rx * 0.46f, -ry * 0.42f)
        out.close()
    }

    companion object {
        private const val AURA_GRADIENT_RADIUS = 100f
    }
}
