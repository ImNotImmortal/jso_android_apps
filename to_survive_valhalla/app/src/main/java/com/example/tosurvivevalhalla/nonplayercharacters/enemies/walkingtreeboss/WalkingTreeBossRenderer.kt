package com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.Enemy
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/**
 * Zodpovedá za vykresľovanie hnijúceho bossa WalkingTreeBoss a jeho animovanej hnijúcej zelenej aury.
 * - Aura sa vykresľuje s presným polomerom 450 px (v svetových súradniciach) ako víriaci jedovatý zelený dym.
 * - Model stromu vychádza z WalkingTree (2,5× väčší), no je prerobený do hnijúcej, zotletej podoby:
 *   sivohnedá zhnitá kôra, hlboké rany s vytekajúcim zeleným slizom, parazitické huby,
 *   zvädnutý mach/pleseň, žiariace toxicky zelené oči a stúpajúce hnilobné výpary z koruny.
 */
class WalkingTreeBossRenderer {
    companion object {
        // Jednotkový polomer pre predalokované radiálne gradienty dymu (škáluje sa cez canvas.scale bez alokácií)
        private const val SMOKE_GRADIENT_RADIUS = 100f
    }

    // --- Štetce s mäkkými radiálnymi gradientmi pre realistický hnijúci zelený dym (bez tvrdej kružnice) ---
    private val auraBaseMiasmaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            SMOKE_GRADIENT_RADIUS,
            intArrayOf(
                Color.parseColor("#54243D12"),
                Color.parseColor("#3E375C1A"),
                Color.parseColor("#1D4E7A22"),
                Color.parseColor("#004E7A22")
            ),
            floatArrayOf(0f, 0.42f, 0.78f, 1.0f),
            Shader.TileMode.CLAMP
        )
    }
    private val smokeDarkPlumePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            SMOKE_GRADIENT_RADIUS,
            intArrayOf(
                Color.parseColor("#52263F14"),
                Color.parseColor("#3439591C"),
                Color.parseColor("#12446920"),
                Color.parseColor("#00446920")
            ),
            floatArrayOf(0f, 0.36f, 0.72f, 1.0f),
            Shader.TileMode.CLAMP
        )
    }
    private val smokeToxicPlumePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            SMOKE_GRADIENT_RADIUS,
            intArrayOf(
                Color.parseColor("#4869A32A"),
                Color.parseColor("#2E7EBD32"),
                Color.parseColor("#0E92CF3C"),
                Color.parseColor("#0092CF3C")
            ),
            floatArrayOf(0f, 0.35f, 0.72f, 1.0f),
            Shader.TileMode.CLAMP
        )
    }
    private val smokeMurkyVaporPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            SMOKE_GRADIENT_RADIUS,
            intArrayOf(
                Color.parseColor("#3A748A54"),
                Color.parseColor("#205F7843"),
                Color.parseColor("#0A4C6332"),
                Color.parseColor("#004C6332")
            ),
            floatArrayOf(0f, 0.38f, 0.74f, 1.0f),
            Shader.TileMode.CLAMP
        )
    }
    private val auraSporeGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = RadialGradient(
            0f,
            0f,
            SMOKE_GRADIENT_RADIUS,
            intArrayOf(
                Color.parseColor("#B8C8F569"),
                Color.parseColor("#5589D435"),
                Color.parseColor("#0089D435")
            ),
            floatArrayOf(0f, 0.45f, 1.0f),
            Shader.TileMode.CLAMP
        )
    }

    // --- Štetce pre hnijúce telo stromu ---
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#77060A06")
        style = Paint.Style.FILL
    }
    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#11140C")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#669BC45A")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val rotBarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#423E2E")
        style = Paint.Style.FILL
    }
    private val rotBarkDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#25241A")
        style = Paint.Style.FILL
    }
    private val rotBarkPalePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5E5B43")
        style = Paint.Style.FILL
    }
    private val rotCrackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#14170D")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val rotSlimeDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#355E1E")
        style = Paint.Style.FILL
    }
    private val rotSlimeBrightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#73BD32")
        style = Paint.Style.FILL
    }
    private val rotSlimeHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B8F25A")
        style = Paint.Style.FILL
    }
    private val rotMoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2F4F24")
        style = Paint.Style.FILL
    }
    private val rotMushroomCapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7F8C3A")
        style = Paint.Style.FILL
    }
    private val rotMushroomUnderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3D451F")
        style = Paint.Style.FILL
    }
    private val rotCavityPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#11160A")
        style = Paint.Style.FILL
    }
    private val rotEyeGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6680FF26")
        style = Paint.Style.FILL
    }
    private val rotEyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#88F02B")
        style = Paint.Style.FILL
    }
    private val rotEyeCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F0FFB8")
        style = Paint.Style.FILL
    }

    // --- Štetce pre Boss HP bar ---
    private val hpBarBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CC11160C")
        style = Paint.Style.FILL
    }
    private val hpBarFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFE52424")
        style = Paint.Style.FILL
    }
    private val hpBarBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFA8E64A")
        style = Paint.Style.STROKE
    }
    private val bossLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFD2FF7A")
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    // Predalokované geometrické objekty (zero-allocation render loop)
    private val treePath = Path()
    private val accentPath = Path()
    private val shadowRect = RectF()
    private val hpBgRect = RectF()
    private val hpFillRect = RectF()

    /**
     * Vykreslí realistickú, organicky víriacu hnijúcu zelenú dymovú auru okolo bossa (`boss.rotAuraRadius` = 450 px).
     * Používa mäkké radiálne gradienty pretiahnutých oblakov dymu bez tvrdej okrajovej kružnice.
     */
    fun drawRotAura(canvas: Canvas, boss: WalkingTreeBoss, timeSeconds: Float) {
        val cx = boss.x
        val cy = boss.y
        val r = boss.rotAuraRadius
        val twoPi = (PI * 2.0).toFloat()

        // 1. Základný mäkký hnilobný opar (hladko mizne do priehľadna pri okraji 450 px)
        val breath = 0.96f + 0.04f * sin((timeSeconds * 1.4f).toDouble()).toFloat()
        drawSoftSmokeEllipsoid(
            canvas = canvas,
            x = cx + sin((timeSeconds * 0.7f).toDouble()).toFloat() * 8f,
            y = cy + cos((timeSeconds * 0.6f).toDouble()).toFloat() * 6f,
            rx = r * 1.02f * breath,
            ry = r * 0.98f * breath,
            rotationDeg = timeSeconds * 8f,
            alpha = 215,
            paint = auraBaseMiasmaPaint
        )

        // 2. Vonkajšie rozfúkané oblaky tmavého hnijúceho dymu (organicky tvoria mäkký okraj bez kružnice)
        val outerCount = 16
        val outerDrift = timeSeconds * 0.22f
        for (i in 0 until outerCount) {
            val seed = i * 1.618034f
            val life = ((timeSeconds * 0.24f + i * 0.0625f) % 1f + 1f) % 1f
            val fade = sin((life * PI)).toFloat()
            val angle = outerDrift + (i.toFloat() / outerCount) * twoPi + sin((timeSeconds * 0.7f + seed).toDouble()).toFloat() * 0.18f
            val dist = r * (0.48f + life * 0.24f + 0.05f * sin((timeSeconds * 1.1f + i).toDouble()).toFloat())
            val px = cx + cos(angle.toDouble()).toFloat() * dist
            val py = cy + sin(angle.toDouble()).toFloat() * dist
            val baseSize = r * (0.28f + life * 0.11f)
            val tangentDeg = (angle * 180f / PI.toFloat()) + 90f + sin((seed + timeSeconds).toDouble()).toFloat() * 18f

            drawSoftSmokeEllipsoid(
                canvas = canvas,
                x = px,
                y = py,
                rx = baseSize * 1.32f,
                ry = baseSize * 0.84f,
                rotationDeg = tangentDeg,
                alpha = (fade * 195f).toInt().coerceIn(0, 220),
                paint = if (i % 3 == 0) smokeMurkyVaporPaint else smokeDarkPlumePaint
            )
        }

        // 3. Stredné víriace prúdy jedovatého a kalného dymu (pohyb v protismere pre plastickú hĺbku)
        val midCount = 14
        val midDrift = -timeSeconds * 0.34f
        for (i in 0 until midCount) {
            val life = ((timeSeconds * 0.31f + i * 0.0714f) % 1f + 1f) % 1f
            val fade = sin((life * PI)).toFloat()
            val angle = midDrift + (i.toFloat() / midCount) * twoPi + life * 0.45f
            val dist = r * (0.22f + life * 0.48f)
            val px = cx + cos(angle.toDouble()).toFloat() * dist
            val py = cy + sin(angle.toDouble()).toFloat() * dist - life * 12f
            val baseSize = r * (0.22f + life * 0.14f)
            val tangentDeg = (angle * 180f / PI.toFloat()) - 75f

            val plumePaint = when (i % 3) {
                0 -> smokeToxicPlumePaint
                1 -> smokeMurkyVaporPaint
                else -> smokeDarkPlumePaint
            }
            drawSoftSmokeEllipsoid(
                canvas = canvas,
                x = px,
                y = py,
                rx = baseSize * 1.42f,
                ry = baseSize * 0.78f,
                rotationDeg = tangentDeg,
                alpha = (fade * 185f).toInt().coerceIn(0, 210),
                paint = plumePaint
            )
        }

        // 4. Hustejšie prúdy hnilobného plynu vyvierajúce priamo z okolia koreňov bossa
        val coreCount = 9
        for (i in 0 until coreCount) {
            val life = ((timeSeconds * 0.42f + i * 0.111f) % 1f + 1f) % 1f
            val fade = sin((life * PI)).toFloat()
            val angle = timeSeconds * 0.46f + (i.toFloat() / coreCount) * twoPi + life * 0.8f
            val dist = r * (0.08f + life * 0.34f)
            val px = cx + cos(angle.toDouble()).toFloat() * dist
            val py = cy + sin(angle.toDouble()).toFloat() * dist - life * 18f
            val size = r * (0.17f + life * 0.12f)

            drawSoftSmokeEllipsoid(
                canvas = canvas,
                x = px,
                y = py,
                rx = size * 1.25f,
                ry = size * 0.92f,
                rotationDeg = (angle * 180f / PI.toFloat()) + 40f,
                alpha = (fade * 200f).toInt().coerceIn(0, 220),
                paint = if (i % 2 == 0) smokeToxicPlumePaint else smokeDarkPlumePaint
            )
        }

        // 5. Jemné vznášajúce sa spóry hniloby s mäkkou žiarou
        val sporeCount = 16
        for (i in 0 until sporeCount) {
            val life = ((timeSeconds * 0.44f + i * 0.173f) % 1f + 1f) % 1f
            val fade = sin((life * PI)).toFloat()
            val baseAngle = (i * 2.39996f) + timeSeconds * 0.22f
            val dist = r * (0.14f + ((i * 41) % 74) / 100f)
            val sx = cx + cos(baseAngle.toDouble()).toFloat() * dist + sin((timeSeconds * 2.2f + i).toDouble()).toFloat() * 10f
            val sy = cy + sin(baseAngle.toDouble()).toFloat() * dist - life * 28f
            val sporeRadius = (5.5f + (i % 3) * 2.6f) * (0.75f + 0.35f * fade)

            drawSoftSmokeEllipsoid(
                canvas = canvas,
                x = sx,
                y = sy,
                rx = sporeRadius,
                ry = sporeRadius,
                rotationDeg = 0f,
                alpha = (fade * 175f).toInt().coerceIn(0, 190),
                paint = auraSporeGlowPaint
            )
        }
    }

    /**
     * Vykreslí jeden mäkký eliptický oblak dymu škálovaním predalokovaného radiálneho gradientu (zero-allocation).
     */
    private fun drawSoftSmokeEllipsoid(
        canvas: Canvas,
        x: Float,
        y: Float,
        rx: Float,
        ry: Float,
        rotationDeg: Float,
        alpha: Int,
        paint: Paint,
    ) {
        if (alpha <= 0 || rx <= 0f || ry <= 0f) return
        paint.alpha = alpha
        canvas.save()
        canvas.translate(x, y)
        if (rotationDeg != 0f) {
            canvas.rotate(rotationDeg)
        }
        canvas.scale(rx / SMOKE_GRADIENT_RADIUS, ry / SMOKE_GRADIENT_RADIUS)
        canvas.drawCircle(0f, 0f, SMOKE_GRADIENT_RADIUS, paint)
        canvas.restore()
    }

    /**
     * Vykreslí 10-sekundovú hnijúcu auru (kruh s priemerom 150 px -> polomer 75 px) a rozlámaný kus
     * hnijúceho dreva na zemi po dopade [RottingWoodAttack]. Počas letu vykreslí mäkký tieň cieľa dopadu.
     */
    fun drawRottingWoodGroundLayer(canvas: Canvas, attack: RottingWoodAttack, timeSeconds: Float) {
        if (!attack.isActive) return

        if (!attack.hasLanded) {
            // Mäkký tieň + jemný zelený náznak dopadu na cieľovej pozícii, aby mal hráč šancu uhnúť sa
            val progress = attack.flightProgress
            val shadowR = 16f + progress * 24f
            shadowRect.set(
                attack.targetX - shadowR * 1.15f,
                attack.targetY - shadowR * 0.65f,
                attack.targetX + shadowR * 1.15f,
                attack.targetY + shadowR * 0.65f
            )
            shadowPaint.alpha = (40 + (progress * 85f).toInt()).coerceIn(40, 130)
            canvas.drawOval(shadowRect, shadowPaint)
            shadowPaint.alpha = 119

            drawSoftSmokeEllipsoid(
                canvas = canvas,
                x = attack.targetX,
                y = attack.targetY,
                rx = attack.auraRadius * (0.35f + progress * 0.45f),
                ry = attack.auraRadius * (0.35f + progress * 0.45f),
                rotationDeg = timeSeconds * 30f,
                alpha = (25 + (progress * 55f).toInt()).coerceIn(20, 85),
                paint = smokeToxicPlumePaint
            )
            return
        }

        // Plynulý nábeh pri dopade (0.25 s) a plynulé rozplynutie v posledných 1.2 s pred zmiznutím
        val fadeIn = (attack.auraElapsedSeconds / 0.25f).coerceIn(0f, 1f)
        val fadeOut = (attack.auraRemainingSeconds / 1.2f).coerceIn(0f, 1f)
        val visibility = minOf(fadeIn, fadeOut)
        if (visibility <= 0f) return

        val cx = attack.targetX
        val cy = attack.targetY
        val r = attack.auraRadius // 300 px
        val twoPi = (PI * 2.0).toFloat()
        val seedBase = ((cx * 0.13f + cy * 0.29f) % 10f)

        // 1. Základný mäkký hnilobný opar (presne v rozsahu polomeru 300 px)
        val breath = 0.95f + 0.05f * sin((timeSeconds * 2.0f + seedBase).toDouble()).toFloat()
        drawSoftSmokeEllipsoid(
            canvas = canvas,
            x = cx,
            y = cy,
            rx = r * 1.02f * breath,
            ry = r * 0.98f * breath,
            rotationDeg = timeSeconds * 14f,
            alpha = (210f * visibility).toInt().coerceIn(0, 220),
            paint = auraBaseMiasmaPaint
        )

        // 2. Víriace mäkké obláčiky dymu tvoriace organický okraj 300 px zóny
        val puffCount = 12
        val drift = timeSeconds * 0.42f + seedBase
        for (i in 0 until puffCount) {
            val life = ((timeSeconds * 0.36f + i.toFloat() / puffCount + seedBase * 0.1f) % 1f + 1f) % 1f
            val fade = sin((life * PI)).toFloat() * visibility
            val angle = drift + (i.toFloat() / puffCount) * twoPi
            val dist = r * (0.28f + life * 0.44f)
            val px = cx + cos(angle.toDouble()).toFloat() * dist
            val py = cy + sin(angle.toDouble()).toFloat() * dist - life * 12f
            val size = r * (0.28f + life * 0.15f)
            val rotDeg = (angle * 180f / PI.toFloat()) + 85f

            drawSoftSmokeEllipsoid(
                canvas = canvas,
                x = px,
                y = py,
                rx = size * 1.35f,
                ry = size * 0.82f,
                rotationDeg = rotDeg,
                alpha = (fade * 195f).toInt().coerceIn(0, 210),
                paint = when (i % 3) {
                    0 -> smokeToxicPlumePaint
                    1 -> smokeMurkyVaporPaint
                    else -> smokeDarkPlumePaint
                }
            )
        }

        // 3. Jemné vznášajúce sa spóry nad hnijúcim kusom dreva
        for (i in 0 until 10) {
            val life = ((timeSeconds * 0.52f + i * 0.1f + seedBase * 0.2f) % 1f + 1f) % 1f
            val fade = sin((life * PI)).toFloat() * visibility
            val angle = i * 2.39996f + timeSeconds * 0.32f + seedBase
            val dist = r * (0.14f + ((i * 37) % 72) / 100f)
            val sx = cx + cos(angle.toDouble()).toFloat() * dist
            val sy = cy + sin(angle.toDouble()).toFloat() * dist - life * 24f
            drawSoftSmokeEllipsoid(
                canvas = canvas,
                x = sx,
                y = sy,
                rx = 6.5f,
                ry = 6.5f,
                rotationDeg = 0f,
                alpha = (fade * 170f).toInt().coerceIn(0, 185),
                paint = auraSporeGlowPaint
            )
        }

        // 4. Rozlámaný kus hnijúceho dreva v strede aury
        drawRottingWoodChunk(
            canvas = canvas,
            x = cx,
            y = cy,
            scale = 1.0f,
            rotationDeg = attack.rotationDeg,
            alphaFactor = visibility
        )
    }

    /**
     * Vykreslí letiaci kus hnijúceho dreva vo vzduchu po parabolickej dráhe so stopou zeleného dymu.
     */
    fun drawFlyingRottingWood(canvas: Canvas, attack: RottingWoodAttack) {
        if (!attack.isActive || attack.hasLanded) return

        val drawX = attack.currentX
        val drawY = attack.currentY - attack.arcHeightOffset
        val airScale = 1.0f + (attack.arcHeightOffset / 175f) * 0.35f

        // Mäkký stopový chvostík hnijúceho dymu za letiacim drevom
        val progress = attack.flightProgress
        for (step in 1..3) {
            val trailP = (progress - step * 0.045f).coerceAtLeast(0f)
            val tx = attack.startX + (attack.targetX - attack.startX) * trailP
            val ty = attack.startY + (attack.targetY - attack.startY) * trailP - sin(trailP * PI).toFloat() * 175f
            val size = (18f + step * 5f)
            drawSoftSmokeEllipsoid(
                canvas = canvas,
                x = tx,
                y = ty,
                rx = size * 1.2f,
                ry = size * 0.9f,
                rotationDeg = attack.rotationDeg,
                alpha = (110 - step * 28).coerceAtLeast(18),
                paint = if (step == 1) smokeToxicPlumePaint else smokeMurkyVaporPaint
            )
        }

        drawRottingWoodChunk(
            canvas = canvas,
            x = drawX,
            y = drawY,
            scale = airScale,
            rotationDeg = attack.rotationDeg,
            alphaFactor = 1f
        )
    }

    /**
     * Vykreslí samotný zotletý rozštiepený kus dreva so zeleným hnilobným slizom a plesňou.
     */
    private fun drawRottingWoodChunk(
        canvas: Canvas,
        x: Float,
        y: Float,
        scale: Float,
        rotationDeg: Float,
        alphaFactor: Float,
    ) {
        val alpha = (255f * alphaFactor).toInt().coerceIn(0, 255)
        if (alpha <= 0) return

        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(rotationDeg)
        canvas.scale(scale, scale)

        rotBarkPaint.alpha = alpha
        rotBarkDarkPaint.alpha = alpha
        rotSlimeBrightPaint.alpha = alpha
        rotMoldPaint.alpha = alpha
        outlinePaint.alpha = alpha
        outlinePaint.strokeWidth = 2.6f

        // Rozštiepený tvar kusu hnijúceho polena
        treePath.reset()
        treePath.moveTo(-24f, -7f)
        treePath.lineTo(-14f, -12f)
        treePath.lineTo(12f, -10f)
        treePath.lineTo(25f, -5f)
        treePath.lineTo(20f, 3f)
        treePath.lineTo(26f, 9f)
        treePath.lineTo(6f, 12f)
        treePath.lineTo(-16f, 11f)
        treePath.lineTo(-26f, 4f)
        treePath.close()
        canvas.drawPath(treePath, rotBarkPaint)

        // Tmavšia zhnitá spodná strana dreva
        accentPath.reset()
        accentPath.moveTo(-24f, 2f)
        accentPath.lineTo(20f, 3f)
        accentPath.lineTo(26f, 9f)
        accentPath.lineTo(6f, 12f)
        accentPath.lineTo(-16f, 11f)
        accentPath.lineTo(-26f, 4f)
        accentPath.close()
        canvas.drawPath(accentPath, rotBarkDarkPaint)

        // Pleseň a vytekajúci zelený hnilobný sliz na dreve
        canvas.drawCircle(-8f, -3f, 5.5f, rotMoldPaint)
        canvas.drawCircle(9f, 2f, 4.8f, rotSlimeBrightPaint)
        canvas.drawCircle(-1f, 4f, 3.2f, rotSlimeBrightPaint)

        canvas.drawPath(treePath, outlinePaint)

        // Obnovíme plnú nepriehľadnosť pre ostatné kreslenie bossa
        rotBarkPaint.alpha = 255
        rotBarkDarkPaint.alpha = 255
        rotSlimeBrightPaint.alpha = 255
        rotMoldPaint.alpha = 255
        outlinePaint.alpha = 255

        canvas.restore()
    }

    /**
     * Vykreslí 1,5-sekundový náznak (telegraf) pripravovanej nekonečnej steny (alebo oboch stien pri 25 % HP),
     * kým sa boss zastaví a chystá sa vypustiť bariéru smerom k hráčovi.
     */
    fun drawTentacleWallCastTelegraph(
        canvas: Canvas,
        boss: WalkingTreeBoss,
        cameraX: Float,
        cameraY: Float,
        screenWidth: Float,
        screenHeight: Float,
        timeSeconds: Float,
    ) {
        if (!boss.isAlive || !boss.isCastingTentacleWall || boss.activeTentacleCastSpecs.isEmpty()) return

        val progress = boss.tentacleCastProgress
        val margin = 200f
        val pulse = 0.78f + 0.22f * sin((timeSeconds * 11f).toDouble()).toFloat()
        val bandAlpha = ((55f + progress * 145f) * pulse).toInt().coerceIn(40, 210)
        val bandHalfH = 26f + progress * 34f

        for (spec in boss.activeTentacleCastSpecs) {
            val orientation = spec.orientation
            val dir = if (spec.direction >= 0f) 1f else -1f

            // Rýchle vyradenie mimo obrazovky na kolmej osi
            if (orientation == TentacleWallOrientation.HORIZONTAL) {
                if (boss.y < cameraY - margin || boss.y > cameraY + screenHeight + margin) continue
            } else {
                if (boss.x < cameraX - margin || boss.x > cameraX + screenWidth + margin) continue
            }

            // Viditeľný úsek v lokálnych súradniciach okolo (boss.x, boss.y) pozdĺž osi +X (pri VERTICAL rotujeme o 90°)
            val localVisibleMin = if (orientation == TentacleWallOrientation.HORIZONTAL) {
                (cameraX - margin) - boss.x
            } else {
                (cameraY - margin) - boss.y
            }
            val localVisibleMax = if (orientation == TentacleWallOrientation.HORIZONTAL) {
                (cameraX + screenWidth + margin) - boss.x
            } else {
                (cameraY + screenHeight + margin) - boss.y
            }

            val segStart: Float
            val segEnd: Float
            if (dir > 0f) {
                if (0f > localVisibleMax) continue
                segStart = maxOf(0f, localVisibleMin)
                segEnd = localVisibleMax
            } else {
                if (0f < localVisibleMin) continue
                segStart = localVisibleMin
                segEnd = minOf(0f, localVisibleMax)
            }
            if (segEnd <= segStart) continue

            canvas.save()
            canvas.translate(boss.x, boss.y)
            if (orientation == TentacleWallOrientation.VERTICAL) {
                canvas.rotate(90f)
            }

            // Mäkký pulzujúci zelený pruh dymu a praskajúcej zeme pozdĺž dráhy budúceho chápadla
            val step = 110f
            var x = floor(segStart / step) * step
            while (x <= segEnd + step) {
                val clampedX = x.coerceIn(segStart, segEnd)
                drawSoftSmokeEllipsoid(
                    canvas = canvas,
                    x = clampedX,
                    y = 0f,
                    rx = step * 0.9f,
                    ry = bandHalfH * 1.45f,
                    rotationDeg = 0f,
                    alpha = bandAlpha,
                    paint = smokeToxicPlumePaint
                )
                x += step
            }

            // Prasklina v zemi pred vyrastením chápadla
            rotCrackPaint.strokeWidth = 3.5f + progress * 4.0f
            rotCrackPaint.alpha = (90 + (progress * 150f).toInt()).coerceIn(90, 240)
            treePath.reset()
            val crackStep = 48f
            var cx = segStart
            treePath.moveTo(cx, 0f)
            while (cx < segEnd) {
                cx = (cx + crackStep).coerceAtMost(segEnd)
                val jag = sin((cx * 0.07f + timeSeconds * 4f).toDouble()).toFloat() * (6f + progress * 8f)
                treePath.lineTo(cx, jag)
            }
            canvas.drawPath(treePath, rotCrackPaint)
            rotCrackPaint.alpha = 255
            canvas.restore()
        }
    }

    /**
     * Vykreslí hnijúcu zelenú dymovú auru pozdĺž viditeľnej časti nekonečnej steny z chápadla (horizontálnej aj vertikálnej).
     */
    fun drawTentacleWallAura(
        canvas: Canvas,
        wall: TentacleWallBarrier,
        cameraX: Float,
        cameraY: Float,
        screenWidth: Float,
        screenHeight: Float,
        timeSeconds: Float,
    ) {
        if (!wall.isActive) return

        val margin = 240f
        val auraH = wall.auraHalfWidth
        val perpMargin = auraH + 80f

        if (wall.orientation == TentacleWallOrientation.HORIZONTAL) {
            if (wall.originY < cameraY - perpMargin || wall.originY > cameraY + screenHeight + perpMargin) return
        } else {
            if (wall.originX < cameraX - perpMargin || wall.originX > cameraX + screenWidth + perpMargin) return
        }

        val localVisibleMin = if (wall.orientation == TentacleWallOrientation.HORIZONTAL) {
            (cameraX - margin) - wall.originX
        } else {
            (cameraY - margin) - wall.originY
        }
        val localVisibleMax = if (wall.orientation == TentacleWallOrientation.HORIZONTAL) {
            (cameraX + screenWidth + margin) - wall.originX
        } else {
            (cameraY + screenHeight + margin) - wall.originY
        }

        val segStart: Float
        val segEnd: Float
        if (wall.direction > 0f) {
            if (0f > localVisibleMax) return
            segStart = maxOf(0f, localVisibleMin)
            segEnd = localVisibleMax
        } else {
            if (0f < localVisibleMin) return
            segStart = localVisibleMin
            segEnd = minOf(0f, localVisibleMax)
        }
        if (segEnd <= segStart) return

        val fadeIn = (wall.elapsedSeconds / 0.35f).coerceIn(0f, 1f)

        canvas.save()
        canvas.translate(wall.originX, wall.originY)
        if (wall.orientation == TentacleWallOrientation.VERTICAL) {
            canvas.rotate(90f)
        }

        // Svetovo ukotvené oblaky dymu v lokálnej osi chápadla (neposúvajú sa s kamerou)
        val step = 105f
        val firstIdx = floor(segStart / step).toInt()
        val lastIdx = floor(segEnd / step).toInt() + 1

        for (idx in firstIdx..lastIdx) {
            val wx = (idx * step).coerceIn(segStart, segEnd)
            val phase = idx * 1.17f
            val driftX = sin((timeSeconds * 0.9f + phase).toDouble()).toFloat() * 18f
            val driftY = cos((timeSeconds * 1.1f + phase * 1.3f).toDouble()).toFloat() * 14f

            // Základný hnilobný opar pozdĺž steny (presne v šírke auraHalfWidth)
            drawSoftSmokeEllipsoid(
                canvas = canvas,
                x = wx + driftX * 0.5f,
                y = driftY * 0.4f,
                rx = step * 1.05f,
                ry = auraH * 1.05f,
                rotationDeg = sin((phase + timeSeconds * 0.4f).toDouble()).toFloat() * 12f,
                alpha = (185f * fadeIn).toInt().coerceIn(0, 200),
                paint = auraBaseMiasmaPaint
            )

            // Horný a dolný (resp. ľavý a pravý) víriaci oblak toxického dymu
            val life = ((timeSeconds * 0.38f + ((abs(idx) * 19) % 100) / 100f) % 1f + 1f) % 1f
            val lifeFade = sin((life * PI)).toFloat() * fadeIn
            val sideSign = if (idx % 2 == 0) 1f else -1f
            val plumeY = sideSign * (24f + life * (auraH * 0.52f))
            drawSoftSmokeEllipsoid(
                canvas = canvas,
                x = wx + driftX,
                y = plumeY,
                rx = 74f + life * 24f,
                ry = 48f + life * 18f,
                rotationDeg = sideSign * 14f,
                alpha = (175f * lifeFade).toInt().coerceIn(0, 190),
                paint = when (abs(idx) % 3) {
                    0 -> smokeToxicPlumePaint
                    1 -> smokeMurkyVaporPaint
                    else -> smokeDarkPlumePaint
                }
            )

            // Drobné vznášajúce sa spóry pozdĺž chápadla
            if (abs(idx) % 2 == 0) {
                val sporeY = sin((phase * 2.1f).toDouble()).toFloat() * (auraH * 0.58f) - life * 22f
                drawSoftSmokeEllipsoid(
                    canvas = canvas,
                    x = wx + cos((timeSeconds + phase).toDouble()).toFloat() * 16f,
                    y = sporeY,
                    rx = 6.0f,
                    ry = 6.0f,
                    rotationDeg = 0f,
                    alpha = (165f * lifeFade).toInt().coerceIn(0, 180),
                    paint = auraSporeGlowPaint
                )
            }
        }

        canvas.restore()
    }

    /**
     * Vykreslí samotnú pevnú nekonečnú stenu z hnijúceho chápadla/konára (horizontálnu aj vertikálnu).
     */
    fun drawTentacleWallBody(
        canvas: Canvas,
        wall: TentacleWallBarrier,
        cameraX: Float,
        cameraY: Float,
        screenWidth: Float,
        screenHeight: Float,
        timeSeconds: Float,
    ) {
        if (!wall.isActive) return

        val margin = 180f
        val perpMargin = wall.wallHalfThickness + 80f

        if (wall.orientation == TentacleWallOrientation.HORIZONTAL) {
            if (wall.originY < cameraY - perpMargin || wall.originY > cameraY + screenHeight + perpMargin) return
        } else {
            if (wall.originX < cameraX - perpMargin || wall.originX > cameraX + screenWidth + perpMargin) return
        }

        val localVisibleMin = if (wall.orientation == TentacleWallOrientation.HORIZONTAL) {
            (cameraX - margin) - wall.originX
        } else {
            (cameraY - margin) - wall.originY
        }
        val localVisibleMax = if (wall.orientation == TentacleWallOrientation.HORIZONTAL) {
            (cameraX + screenWidth + margin) - wall.originX
        } else {
            (cameraY + screenHeight + margin) - wall.originY
        }

        val segStart: Float
        val segEnd: Float
        if (wall.direction > 0f) {
            if (0f > localVisibleMax) return
            segStart = maxOf(0f, localVisibleMin)
            segEnd = localVisibleMax
        } else {
            if (0f < localVisibleMin) return
            segStart = localVisibleMin
            segEnd = minOf(0f, localVisibleMax)
        }
        if (segEnd <= segStart) return

        val halfH = wall.wallHalfThickness * (wall.elapsedSeconds / 0.22f).coerceIn(0.25f, 1f)
        val step = 34f

        canvas.save()
        canvas.translate(wall.originX, wall.originY)
        if (wall.orientation == TentacleWallOrientation.VERTICAL) {
            canvas.rotate(90f)
        }

        // 1. Tieň pod kmeňom chápadla
        shadowRect.set(segStart, halfH * 0.35f, segEnd, halfH * 1.38f)
        canvas.drawRect(shadowRect, shadowPaint)

        // 2. Zvlnený organický obrys kmeňa chápadla
        treePath.reset()
        var x = segStart
        treePath.moveTo(x, -halfH + sin((x * 0.035f).toDouble()).toFloat() * 5.5f)
        while (x < segEnd) {
            x = (x + step).coerceAtMost(segEnd)
            val topWave = sin((x * 0.035f).toDouble()).toFloat() * 5.5f +
                cos((x * 0.085f).toDouble()).toFloat() * 2.5f
            treePath.lineTo(x, -halfH + topWave)
        }
        x = segEnd
        while (x > segStart) {
            val botWave = cos((x * 0.038f).toDouble()).toFloat() * 5.5f +
                sin((x * 0.09f).toDouble()).toFloat() * 2.5f
            treePath.lineTo(x, halfH + botWave)
            x = (x - step).coerceAtLeast(segStart)
        }
        treePath.lineTo(segStart, halfH + cos((segStart * 0.038f).toDouble()).toFloat() * 5.5f)
        treePath.close()

        canvas.drawPath(treePath, rotBarkPaint)

        // 3. Tmavšia vlhká polovica kmeňa
        accentPath.reset()
        x = segStart
        accentPath.moveTo(x, 2f)
        while (x < segEnd) {
            x = (x + step).coerceAtMost(segEnd)
            val midWave = sin((x * 0.042f).toDouble()).toFloat() * 4.0f
            accentPath.lineTo(x, 2f + midWave)
        }
        x = segEnd
        while (x > segStart) {
            val botWave = cos((x * 0.038f).toDouble()).toFloat() * 5.5f +
                sin((x * 0.09f).toDouble()).toFloat() * 2.5f
            accentPath.lineTo(x, halfH + botWave)
            x = (x - step).coerceAtLeast(segStart)
        }
        accentPath.close()
        canvas.drawPath(accentPath, rotBarkDarkPaint)

        // 4. Spleť prasklín, tŕňov, plesne a vytekajúceho zeleného slizu ukotvená pozdĺž osi
        val detailStep = 86f
        val firstDetail = floor(segStart / detailStep).toInt()
        val lastDetail = floor(segEnd / detailStep).toInt() + 1

        rotCrackPaint.strokeWidth = 3.0f
        outlinePaint.strokeWidth = 3.2f
        val slimePulse = 0.88f + 0.12f * sin((timeSeconds * 3.0f).toDouble()).toFloat()

        for (i in firstDetail..lastDetail) {
            val dx = i * detailStep
            if (dx < segStart + 8f || dx > segEnd - 8f) continue

            val thornDir = if (abs(i) % 2 == 0) -1f else 1f
            accentPath.reset()
            accentPath.moveTo(dx - 11f, thornDir * (halfH - 5f))
            accentPath.lineTo(dx + wall.direction * 8f, thornDir * (halfH + 17f))
            accentPath.lineTo(dx + 10f, thornDir * (halfH - 4f))
            accentPath.close()
            canvas.drawPath(accentPath, if (thornDir < 0f) rotBarkPaint else rotBarkDarkPaint)
            canvas.drawPath(accentPath, outlinePaint)

            canvas.drawLine(dx - 18f, -halfH * 0.55f, dx + 14f, halfH * 0.52f, rotCrackPaint)

            if (abs(i) % 2 == 0) {
                canvas.drawCircle(dx + 22f, -5f, 8.5f, rotMoldPaint)
                canvas.drawCircle(dx + 24f, -4f, 4.5f * slimePulse, rotSlimeBrightPaint)
            } else {
                canvas.drawCircle(dx - 20f, 6f, 6.5f * slimePulse, rotSlimeDarkPaint)
                canvas.drawCircle(dx - 19f, 5f, 3.0f * slimePulse, rotSlimeHighlightPaint)
            }
        }

        // Obrys kmeňa chápadla
        canvas.drawPath(treePath, outlinePaint)

        // 5. Zaoblený zotletý koreňový uzol na začiatku bariéry (strana, ktorú môže hráč obísť)
        if (0f in localVisibleMin..localVisibleMax) {
            canvas.drawCircle(0f, 0f, halfH * 1.12f, rotBarkDarkPaint)
            canvas.drawCircle(0f, 0f, halfH * 0.85f, rotBarkPaint)
            canvas.drawCircle(0f, 0f, halfH * 1.12f, outlinePaint)
            canvas.drawCircle(0f, 0f, halfH * 0.38f * slimePulse, rotSlimeBrightPaint)
            canvas.drawCircle(0f, 0f, halfH * 0.18f, rotSlimeHighlightPaint)
        }

        canvas.restore()
    }

    /**
     * Vykreslí 2,5× väčšieho hnijúceho WalkingTree Bossa spolu so stúpajúcimi výparmi a HP barom.
     */
    fun drawWalkingTreeBoss(
        canvas: Canvas,
        enemy: Enemy,
        baseSpriteSize: Float,
        timeSeconds: Float = enemy.animTime,
    ) {
        val bossSpriteSize = baseSpriteSize * WalkingTreeBoss.SIZE_MULTIPLIER
        val u = (bossSpriteSize * 1.05f) / 100f
        val walkP = enemy.animTime * 0.72f
        val moving = enemy.isMoving
        val walkSin = sin(walkP.toDouble()).toFloat()
        val walkCos = cos(walkP.toDouble()).toFloat()

        // Ťažký kolísavý krok starého zhnitého obra
        val bodyBobY = if (moving) -abs(walkSin) * 3.8f * u else walkSin * 1.4f * u
        val bodyTiltDeg = if (moving) walkSin * 6.0f else walkSin * 2.2f
        val twigSway = sin((walkP - 0.8f).toDouble()).toFloat() * (if (moving) 3.4f else 1.6f) * u
        val eyePulse = 0.86f + 0.14f * sin((timeSeconds * 3.2f).toDouble()).toFloat()

        outlinePaint.strokeWidth = 1.65f * u
        rotCrackPaint.strokeWidth = 1.45f * u
        rimPaint.strokeWidth = 1.25f * u

        canvas.save()
        canvas.translate(enemy.x, enemy.y)
        if (!enemy.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        // 0. Tmavý tieň pod koreňmi
        val shadowScale = if (moving) 1f + 0.06f * abs(walkCos) else 1f
        shadowRect.set(
            -33f * u * shadowScale,
            34.5f * u,
            33f * u * shadowScale,
            44.5f * u
        )
        canvas.drawOval(shadowRect, shadowPaint)

        // --- TELO, KORENE A KONÁRE ---
        canvas.save()
        canvas.translate(0f, bodyBobY)

        // 1. Vzdialenejšia hnijúca koreňová noha
        drawRottingRootLeg(
            canvas = canvas,
            u = u,
            baseX = 11.5f * u,
            baseY = 20.5f * u,
            phase = walkP + 3.1415927f,
            moving = moving,
            idleOffset = 0.25f,
            barkPaint = rotBarkDarkPaint
        )

        // 2. Zadné uschnuté haluzové rameno
        drawRottingBranchArm(
            canvas = canvas,
            u = u,
            shoulderX = 18.0f * u,
            shoulderY = -6.0f * u,
            swing = if (moving) -walkSin else sin((walkP * 1.5f).toDouble()).toFloat() * 0.45f,
            isFront = false,
            timeSeconds = timeSeconds
        )

        // 3. Bližšia hnijúca koreňová noha
        drawRottingRootLeg(
            canvas = canvas,
            u = u,
            baseX = -11.5f * u,
            baseY = 21.5f * u,
            phase = walkP,
            moving = moving,
            idleOffset = -0.25f,
            barkPaint = rotBarkPaint
        )

        // --- HNIJÚCI KMEŇ A ROZŠTIEPENÁ KORUNA ---
        canvas.save()
        canvas.rotate(bodyTiltDeg)

        // Zlomené, zvädnuté a rozštiepené konáre na vrchu koruny
        accentPath.reset()
        accentPath.moveTo(-16f * u, -29f * u)
        accentPath.lineTo(-26f * u + twigSway * 0.6f, -45f * u)
        accentPath.lineTo(-18f * u + twigSway * 0.4f, -39f * u)
        accentPath.lineTo(-15f * u + twigSway * 0.8f, -51f * u)
        accentPath.lineTo(-9f * u, -33f * u)
        accentPath.close()
        canvas.drawPath(accentPath, rotBarkDarkPaint)
        canvas.drawPath(accentPath, outlinePaint)

        accentPath.reset()
        accentPath.moveTo(8f * u, -30f * u)
        accentPath.lineTo(15f * u + twigSway * 0.7f, -49f * u)
        accentPath.lineTo(18f * u + twigSway * 0.5f, -38f * u)
        accentPath.lineTo(27f * u + twigSway * 0.9f, -44f * u)
        accentPath.lineTo(19f * u, -26f * u)
        accentPath.close()
        canvas.drawPath(accentPath, rotBarkPaint)
        canvas.drawPath(accentPath, outlinePaint)

        // Stúpajúce hnilobné výpary z vyhnitej koruny
        drawCrownRotFumes(canvas, u, timeSeconds)

        // 4. Hlavný zotletý a krivý kmeň (nerovný, vyžratý hnilobou)
        treePath.reset()
        treePath.moveTo(-22.5f * u, -33.0f * u)
        treePath.lineTo(-14.0f * u, -26.5f * u)
        treePath.lineTo(-5.5f * u, -38.5f * u)
        treePath.lineTo(2.5f * u, -27.5f * u)
        treePath.lineTo(13.5f * u, -36.5f * u)
        treePath.lineTo(23.5f * u, -24.5f * u)
        treePath.quadTo(27.0f * u, -8.0f * u, 24.0f * u, 2.0f * u)     // vyhnitý zárez na pravom boku
        treePath.quadTo(28.5f * u, 12.0f * u, 29.0f * u, 22.0f * u)
        treePath.quadTo(12.0f * u, 28.0f * u, 0f, 25.0f * u)
        treePath.quadTo(-14.5f * u, 28.5f * u, -29.5f * u, 22.5f * u)
        treePath.quadTo(-25.5f * u, 6.0f * u, -27.5f * u, -7.0f * u)
        treePath.quadTo(-26.0f * u, -20.0f * u, -22.5f * u, -33.0f * u)
        treePath.close()
        canvas.drawPath(treePath, rotBarkPaint)

        // Tmavá vlhká zhnitá zadná strana kmeňa
        accentPath.reset()
        accentPath.moveTo(-22.5f * u, -33.0f * u)
        accentPath.lineTo(-14.0f * u, -26.5f * u)
        accentPath.lineTo(-7.0f * u, -33.0f * u)
        accentPath.quadTo(-11.0f * u, -4.0f * u, -8.5f * u, 25.5f * u)
        accentPath.quadTo(-19.5f * u, 27.5f * u, -29.5f * u, 22.5f * u)
        accentPath.quadTo(-25.5f * u, 6.0f * u, -27.5f * u, -7.0f * u)
        accentPath.quadTo(-26.0f * u, -20.0f * u, -22.5f * u, -33.0f * u)
        accentPath.close()
        canvas.drawPath(accentPath, rotBarkDarkPaint)

        // Vybletnutá plesnivá predná strana kmeňa
        accentPath.reset()
        accentPath.moveTo(9.5f * u, -31.5f * u)
        accentPath.lineTo(13.5f * u, -36.5f * u)
        accentPath.lineTo(23.5f * u, -24.5f * u)
        accentPath.quadTo(27.0f * u, -8.0f * u, 24.0f * u, 2.0f * u)
        accentPath.quadTo(28.5f * u, 12.0f * u, 29.0f * u, 22.0f * u)
        accentPath.lineTo(16.5f * u, 24.5f * u)
        accentPath.quadTo(15.5f * u, -2.0f * u, 9.5f * u, -31.5f * u)
        accentPath.close()
        canvas.drawPath(accentPath, rotBarkPalePaint)

        // Hlboké praskliny a hnilobné rany v kôre
        canvas.drawLine(-16.5f * u, -23f * u, -20.5f * u, 16f * u, rotCrackPaint)
        canvas.drawLine(-4.5f * u, -32f * u, -6.5f * u, -16f * u, rotCrackPaint)
        canvas.drawLine(17.5f * u, -19f * u, 21.0f * u, 15f * u, rotCrackPaint)
        canvas.drawLine(3.5f * u, 12f * u, 5.5f * u, 23f * u, rotCrackPaint)

        // Vyhnitá dutina / vred na spodnom boku so žiariacim zeleným slizom
        accentPath.reset()
        accentPath.moveTo(-16.5f * u, 10.5f * u)
        accentPath.quadTo(-8.5f * u, 7.5f * u, -3.0f * u, 14.5f * u)
        accentPath.quadTo(-9.5f * u, 21.5f * u, -18.5f * u, 18.0f * u)
        accentPath.close()
        canvas.drawPath(accentPath, rotCavityPaint)
        canvas.drawCircle(-11.0f * u, 14.8f * u, 3.6f * u, rotSlimeDarkPaint)
        canvas.drawCircle(-10.5f * u, 14.3f * u, 2.1f * u, rotSlimeBrightPaint)

        // Stekajúce pramienky toxického zeleného slizu z kôry (s animovanou kvapkou)
        drawOozingSlimeDrip(canvas, u, x = -12.0f * u, startY = 17.0f * u, length = 8.5f * u, timeSeconds = timeSeconds, phaseOffset = 0.0f)
        drawOozingSlimeDrip(canvas, u, x = 18.5f * u, startY = -20.0f * u, length = 11.0f * u, timeSeconds = timeSeconds, phaseOffset = 0.45f)
        drawOozingSlimeDrip(canvas, u, x = 8.0f * u, startY = 9.0f * u, length = 9.5f * u, timeSeconds = timeSeconds, phaseOffset = 0.78f)

        // Slizká tmavá pleseň na korune a bokoch
        accentPath.reset()
        accentPath.moveTo(-22.5f * u, -27.5f * u)
        accentPath.quadTo(-15.0f * u, -30.5f * u, -9.5f * u, -22.5f * u)
        accentPath.quadTo(-14.0f * u, -15.5f * u, -25.0f * u, -18.5f * u)
        accentPath.close()
        canvas.drawPath(accentPath, rotMoldPaint)
        canvas.drawCircle(-17.5f * u, -23.0f * u, 2.8f * u, rotSlimeDarkPaint)

        accentPath.reset()
        accentPath.moveTo(10.5f * u, -29.5f * u)
        accentPath.quadTo(18.5f * u, -27.5f * u, 23.0f * u, -19.5f * u)
        accentPath.quadTo(15.5f * u, -17.0f * u, 10.0f * u, -23.0f * u)
        accentPath.close()
        canvas.drawPath(accentPath, rotMoldPaint)
        canvas.drawCircle(16.5f * u, -23.0f * u, 2.6f * u, rotSlimeBrightPaint)

        // Parazitické hnilobné huby (choroše) vyrastajúce z kmeňa
        drawRotShelfMushroom(canvas, u, x = -25.5f * u, y = -9.0f * u, width = 10.5f * u, flipX = -1f)
        drawRotShelfMushroom(canvas, u, x = -24.0f * u, y = -1.5f * u, width = 7.5f * u, flipX = -1f)
        drawRotShelfMushroom(canvas, u, x = 24.5f * u, y = 4.5f * u, width = 9.5f * u, flipX = 1f)

        // Obrys kmeňa + chorý zelenkastý lem na vrchu koruny
        canvas.drawPath(treePath, outlinePaint)
        accentPath.reset()
        accentPath.moveTo(-22.0f * u, -33.0f * u)
        accentPath.lineTo(-14.0f * u, -26.8f * u)
        accentPath.lineTo(-5.5f * u, -38.2f * u)
        accentPath.lineTo(2.5f * u, -27.8f * u)
        accentPath.lineTo(13.5f * u, -36.2f * u)
        canvas.drawPath(accentPath, rimPaint)

        // 5. Zhnitá vyžratá tvár – toxicky zelené žiariace oči a rozškľabená papuľa so slizom
        // Ľavé oko
        accentPath.reset()
        accentPath.moveTo(-10.0f * u, -14.0f * u)
        accentPath.lineTo(2.0f * u, -10.5f * u)
        accentPath.lineTo(-1.0f * u, -3.8f * u)
        accentPath.lineTo(-9.5f * u, -5.8f * u)
        accentPath.close()
        canvas.drawPath(accentPath, rotCavityPaint)
        canvas.drawCircle(-4.2f * u, -8.5f * u, 7.2f * u * eyePulse, rotEyeGlowPaint)
        canvas.drawCircle(-4.2f * u, -8.5f * u, 3.6f * u, rotEyePaint)
        canvas.drawCircle(-3.6f * u, -8.7f * u, 1.65f * u, rotEyeCorePaint)

        // Pravé oko
        accentPath.reset()
        accentPath.moveTo(7.2f * u, -10.5f * u)
        accentPath.lineTo(19.0f * u, -14.0f * u)
        accentPath.lineTo(18.5f * u, -5.8f * u)
        accentPath.lineTo(9.5f * u, -3.8f * u)
        accentPath.close()
        canvas.drawPath(accentPath, rotCavityPaint)
        canvas.drawCircle(13.4f * u, -8.5f * u, 7.4f * u * eyePulse, rotEyeGlowPaint)
        canvas.drawCircle(13.4f * u, -8.5f * u, 3.7f * u, rotEyePaint)
        canvas.drawCircle(14.0f * u, -8.7f * u, 1.7f * u, rotEyeCorePaint)

        // Rozškľabená hnijúca papuľa s vylomenými drevenými zubami a zeleným oparom vnútri
        accentPath.reset()
        accentPath.moveTo(-7.0f * u, 1.0f * u)
        accentPath.lineTo(0.2f * u, 4.2f * u)
        accentPath.lineTo(3.0f * u, 0.4f * u)
        accentPath.lineTo(7.5f * u, 4.0f * u)
        accentPath.lineTo(16.5f * u, 0.8f * u)
        accentPath.lineTo(14.5f * u, 10.2f * u)
        accentPath.lineTo(9.2f * u, 6.8f * u)
        accentPath.lineTo(5.5f * u, 11.2f * u)
        accentPath.lineTo(0.8f * u, 7.0f * u)
        accentPath.lineTo(-4.8f * u, 9.5f * u)
        accentPath.close()
        canvas.drawPath(accentPath, rotCavityPaint)
        // Zelená hniloba vnútri úst
        canvas.drawCircle(4.8f * u, 5.5f * u, 4.2f * u * eyePulse, rotSlimeDarkPaint)
        canvas.drawCircle(5.0f * u, 5.5f * u, 2.0f * u, rotSlimeBrightPaint)
        canvas.drawPath(accentPath, outlinePaint)

        // 6. Predné zoschnuté haluzové rameno s visiacim hnilobným machom/slizom
        drawRottingBranchArm(
            canvas = canvas,
            u = u,
            shoulderX = -17.5f * u,
            shoulderY = -5.5f * u,
            swing = if (moving) walkSin else -sin((walkP * 1.5f).toDouble()).toFloat() * 0.45f,
            isFront = true,
            timeSeconds = timeSeconds
        )

        canvas.restore() // koniec náklonu kmeňa
        canvas.restore() // koniec bodyBobY
        canvas.restore() // koniec transformácie WalkingTreeBoss

        // 7. Boss HP bar a označenie BOSS nad korunou stromu (vždy bez zrkadlenia)
        drawBossHealthBar(canvas, enemy, u)
    }

    private fun drawCrownRotFumes(canvas: Canvas, u: Float, timeSeconds: Float) {
        for (i in 0 until 6) {
            val phase = ((timeSeconds * 0.55f + i * 0.167f) % 1f + 1f) % 1f
            val fade = sin((phase * PI)).toFloat()
            val baseX = (-15f + i * 6.0f) * u
            val driftX = sin((timeSeconds * 2.1f + i * 1.4f).toDouble()).toFloat() * 4.5f * u
            val fumeY = (-33f - phase * 22f) * u
            val fumeR = (5.5f + phase * 6.5f) * u
            drawSoftSmokeEllipsoid(
                canvas = canvas,
                x = baseX + driftX,
                y = fumeY,
                rx = fumeR * 1.25f,
                ry = fumeR * 0.85f,
                rotationDeg = sin((timeSeconds + i).toDouble()).toFloat() * 25f,
                alpha = (fade * 175f).toInt().coerceIn(0, 190),
                paint = if (i % 2 == 0) smokeToxicPlumePaint else smokeMurkyVaporPaint
            )
        }
    }

    private fun drawOozingSlimeDrip(
        canvas: Canvas,
        u: Float,
        x: Float,
        startY: Float,
        length: Float,
        timeSeconds: Float,
        phaseOffset: Float,
    ) {
        // Stály prúžok hnilobného slizu
        accentPath.reset()
        accentPath.moveTo(x - 1.7f * u, startY)
        accentPath.lineTo(x + 1.7f * u, startY)
        accentPath.quadTo(x + 1.1f * u, startY + length * 0.6f, x + 0.9f * u, startY + length)
        accentPath.quadTo(x, startY + length + 2.0f * u, x - 0.9f * u, startY + length)
        accentPath.quadTo(x - 1.1f * u, startY + length * 0.6f, x - 1.7f * u, startY)
        accentPath.close()
        canvas.drawPath(accentPath, rotSlimeBrightPaint)

        // Animovaná padajúca kvapka slizu
        val dropPhase = ((timeSeconds * 0.75f + phaseOffset) % 1f + 1f) % 1f
        val dropY = startY + length + dropPhase * 9.5f * u
        val dropR = (1.6f * (1f - dropPhase * 0.45f)) * u
        canvas.drawCircle(x, dropY, dropR, rotSlimeHighlightPaint)
    }

    private fun drawRotShelfMushroom(
        canvas: Canvas,
        u: Float,
        x: Float,
        y: Float,
        width: Float,
        flipX: Float,
    ) {
        // Tmavá spodná strana choroša
        accentPath.reset()
        accentPath.moveTo(x, y - 1.0f * u)
        accentPath.quadTo(x + flipX * width * 0.6f, y + 3.2f * u, x + flipX * width, y + 0.6f * u)
        accentPath.lineTo(x, y + 3.4f * u)
        accentPath.close()
        canvas.drawPath(accentPath, rotMushroomUnderPaint)

        // Klobúk parazitickej huby
        accentPath.reset()
        accentPath.moveTo(x, y - 3.2f * u)
        accentPath.quadTo(x + flipX * width * 0.65f, y - 4.8f * u, x + flipX * width * 1.05f, y + 0.5f * u)
        accentPath.quadTo(x + flipX * width * 0.5f, y + 1.6f * u, x, y + 0.4f * u)
        accentPath.close()
        canvas.drawPath(accentPath, rotMushroomCapPaint)
        canvas.drawPath(accentPath, outlinePaint)

        // Svetlé toxické bodky na klobúku
        canvas.drawCircle(x + flipX * width * 0.42f, y - 1.6f * u, 1.15f * u, rotSlimeHighlightPaint)
        canvas.drawCircle(x + flipX * width * 0.72f, y - 0.8f * u, 0.85f * u, rotSlimeHighlightPaint)
    }

    private fun drawRottingRootLeg(
        canvas: Canvas,
        u: Float,
        baseX: Float,
        baseY: Float,
        phase: Float,
        moving: Boolean,
        idleOffset: Float,
        barkPaint: Paint,
    ) {
        val swing = if (moving) sin(phase.toDouble()).toFloat() else idleOffset
        val lift = if (moving) maxOf(0f, cos(phase.toDouble()).toFloat()) else 0f

        val footX = baseX + swing * 12.5f * u
        val footY = baseY + 17.5f * u - lift * 6.5f * u

        treePath.reset()
        treePath.moveTo(baseX - 6.8f * u, baseY - 3.0f * u)
        treePath.lineTo(baseX + 6.8f * u, baseY - 3.0f * u)
        treePath.lineTo(footX + 5.2f * u, footY - 2.0f * u)
        treePath.lineTo(footX + 10.5f * u, footY + 2.5f * u)
        treePath.lineTo(footX + 2.5f * u, footY + 1.5f * u)
        treePath.lineTo(footX - 1.5f * u, footY + 3.5f * u)
        treePath.lineTo(footX - 7.5f * u, footY + 1.2f * u)
        treePath.close()
        canvas.drawPath(treePath, barkPaint)
        canvas.drawPath(treePath, outlinePaint)

        // Zelený hnilobný sliz pri koreňových prstoch
        canvas.drawCircle(footX + 1.5f * u, footY - 1.0f * u, 2.2f * u, rotSlimeDarkPaint)
    }

    private fun drawRottingBranchArm(
        canvas: Canvas,
        u: Float,
        shoulderX: Float,
        shoulderY: Float,
        swing: Float,
        isFront: Boolean,
        timeSeconds: Float,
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
        // Tri ostré zhnité haluzové pazúry
        treePath.lineTo(handX + 10.8f * u, handY - 5.2f * u)
        treePath.lineTo(handX + 4.8f * u, handY - 0.5f * u)
        treePath.lineTo(handX + 11.8f * u, handY + 1.5f * u)
        treePath.lineTo(handX + 4.0f * u, handY + 2.6f * u)
        treePath.lineTo(handX + 8.5f * u, handY + 7.2f * u)
        treePath.lineTo(handX - 1.5f * u, handY + 2.5f * u)
        treePath.lineTo(elbowX - 4.2f * u, elbowY + 3.8f * u)
        treePath.close()

        canvas.drawPath(treePath, if (isFront) rotBarkPaint else rotBarkDarkPaint)
        canvas.drawPath(treePath, outlinePaint)

        // Visiaci chumáč slizu/plesne na lakti predného ramena
        if (isFront) {
            val sway = sin((timeSeconds * 3.0f).toDouble()).toFloat() * 1.8f * u
            accentPath.reset()
            accentPath.moveTo(elbowX - 3.0f * u, elbowY + 1.5f * u)
            accentPath.lineTo(elbowX + 2.8f * u, elbowY + 1.0f * u)
            accentPath.lineTo(elbowX + 1.5f * u + sway, elbowY + 9.5f * u)
            accentPath.lineTo(elbowX - 0.5f * u + sway * 0.7f, elbowY + 6.5f * u)
            accentPath.lineTo(elbowX - 2.4f * u + sway * 0.9f, elbowY + 11.0f * u)
            accentPath.close()
            canvas.drawPath(accentPath, rotSlimeDarkPaint)
            canvas.drawCircle(elbowX - 0.5f * u, elbowY - 1.0f * u, 2.8f * u, rotMoldPaint)
        }
    }

    private fun drawBossHealthBar(canvas: Canvas, enemy: Enemy, u: Float) {
        val barWidth = 68f * u
        val barHeight = 6.2f * u
        val barLeft = enemy.x - barWidth / 2f
        val barTop = enemy.y - 60f * u
        val cornerRadius = 2.5f * u

        hpBgRect.set(barLeft, barTop, barLeft + barWidth, barTop + barHeight)
        canvas.drawRoundRect(hpBgRect, cornerRadius, cornerRadius, hpBarBgPaint)

        val hpRatio = if (enemy.maxHp > 0) {
            (enemy.hp.toFloat() / enemy.maxHp.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        if (hpRatio > 0f) {
            hpFillRect.set(barLeft, barTop, barLeft + barWidth * hpRatio, barTop + barHeight)
            canvas.drawRoundRect(hpFillRect, cornerRadius, cornerRadius, hpBarFillPaint)
        }

        hpBarBorderPaint.strokeWidth = 1.2f * u
        canvas.drawRoundRect(hpBgRect, cornerRadius, cornerRadius, hpBarBorderPaint)

        bossLabelPaint.textSize = 9.0f * u
        canvas.drawText(WalkingTreeBoss.BOSS_NAME, enemy.x, barTop - 3.0f * u, bossLabelPaint)
    }
}
