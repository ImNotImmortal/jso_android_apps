package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

enum class BlightedBjornVariant {
    CLASSIC_BLIGHTED,
    POLAR_FROST_BEAR,
    IRONCLAD_WAR_BEAR,
    SEIDR_RUNE_BEAR,
    MUSPEL_CINDER_BEAR,
    BOG_ROT_BEAR
}

private val bjornSpecs = listOf(
    ProposalVariantCardSpec(
        variant = BlightedBjornVariant.CLASSIC_BLIGHTED,
        title = "1. SEVERSKÝ MEDVEĎ (Classic Blighted Bjorn)",
        subtitle = "Kolosálna zdivočená šelma, prasknuté kmene a korene v kožušine, jazvy a zakrvavené pazúry",
        swatches = listOf(0xFF1F1510, 0xFF4A3222, 0xFF78523A, 0xFF4D6B3C, 0xFFDC2626),
        accentBorder = Color(0xFFDC2626)
    ),
    ProposalVariantCardSpec(
        variant = BlightedBjornVariant.POLAR_FROST_BEAR,
        title = "2. POLÁRNY ĽADOVÝ (Fimbulvetr Frost-Bear)",
        subtitle = "Snehobiely polárny kolos s ľadovými kryštálmi na hrbe, modrými tieňmi a mrazivým revom",
        swatches = listOf(0xFF1A2838, 0xFF6E8CA8, 0xFFE2EEF8, 0xFF38BDF8),
        accentBorder = Color(0xFF7DD3FC)
    ),
    ProposalVariantCardSpec(
        variant = BlightedBjornVariant.IRONCLAD_WAR_BEAR,
        title = "3. ŽELEZNÝ BOJOVÝ (Ironclad War-Bear)",
        subtitle = "Tmavý vojnový medveď s nitovanými oceľovými plecnicami, hrotnatým náhubkom a jazvami",
        swatches = listOf(0xFF16181C, 0xFF3B3734, 0xFF64748B, 0xFFCBD5E1, 0xFFEF4444),
        accentBorder = Color(0xFF94A3B8)
    ),
    ProposalVariantCardSpec(
        variant = BlightedBjornVariant.SEIDR_RUNE_BEAR,
        title = "4. RUNOVÝ BERSERKR (Seidr Rune-Bear)",
        subtitle = "Čierny tieňový medveď so svietiacimi runami v srsti, totemovým parožím a fialovou aurou",
        swatches = listOf(0xFF11101C, 0xFF2B2542, 0xFF38BDF8, 0xFFC084FC),
        accentBorder = Color(0xFFA855F7)
    ),
    ProposalVariantCardSpec(
        variant = BlightedBjornVariant.MUSPEL_CINDER_BEAR,
        title = "5. POPOLAVÝ MEDVEĎ (Muspel Cinder-Bear)",
        subtitle = "Sadzami sčernalá srsť so žeravými prasklinami cez chrbát, horiaca hriva a ohnivé pazúry",
        swatches = listOf(0xFF1A0E0C, 0xFF452017, 0xFFF97316, 0xFFFEF08A),
        accentBorder = Color(0xFFF97316)
    ),
    ProposalVariantCardSpec(
        variant = BlightedBjornVariant.BOG_ROT_BEAR,
        title = "6. MOČIARNY PRASTARÝ (Bog-Rot Ancient Bear)",
        subtitle = "Rašelinový medveď obrastený svietiacimi toxickými hubami, lianami a jedovatými pazúrmi",
        swatches = listOf(0xFF141D14, 0xFF32422B, 0xFF6B583E, 0xFFA3E635),
        accentBorder = Color(0xFF84CC16)
    )
)

@Preview(name = "Severský Medveď - Prehľad 6 modelov", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 920, heightDp = 820)
@Composable
fun BlightedBjornAllProposalsPreview() {
    val renderer = BlightedBjornProposalsRenderer()
    ProposalSixGridScreen(
        headerTitle = "SEVERSKÝ MEDVEĎ / BLIGHTED BJORN — 6 VIZUÁLNYCH MODELOV",
        cards = bjornSpecs
    ) { canvas, cx, cy, size, variant ->
        renderer.drawVariant(canvas, cx, cy, size, variant)
    }
}

@Preview(name = "Medveď 1 - Klasik", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornVariant1Preview() = ProposalSingleScreen(bjornSpecs[0], BlightedBjornProposalsRenderer()::drawVariant)

@Preview(name = "Medveď 2 - Polárny Ľadový", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornVariant2Preview() = ProposalSingleScreen(bjornSpecs[1], BlightedBjornProposalsRenderer()::drawVariant)

@Preview(name = "Medveď 3 - Železný Bojový", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornVariant3Preview() = ProposalSingleScreen(bjornSpecs[2], BlightedBjornProposalsRenderer()::drawVariant)

@Preview(name = "Medveď 4 - Runový Berserkr", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornVariant4Preview() = ProposalSingleScreen(bjornSpecs[3], BlightedBjornProposalsRenderer()::drawVariant)

@Preview(name = "Medveď 5 - Popolavý Medveď", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornVariant5Preview() = ProposalSingleScreen(bjornSpecs[4], BlightedBjornProposalsRenderer()::drawVariant)

@Preview(name = "Medveď 6 - Močiarny Prastarý", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornVariant6Preview() = ProposalSingleScreen(bjornSpecs[5], BlightedBjornProposalsRenderer()::drawVariant)

class BlightedBjornProposalsRenderer {

    private data class BjornPalette(
        val ink: Int,
        val furDark: Int,
        val furMid: Int,
        val furLight: Int,
        val detailDark: Int,
        val detailLight: Int,
        val clawBase: Int,
        val clawTip: Int,
        val eyeGlow: Int,
        val eyeCore: Int
    )

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = AndroidColor.argb(120, 6, 11, 10)
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val path = Path()
    private val rect = RectF()

    fun drawVariant(canvas: Canvas, cx: Float, cy: Float, spriteSize: Float, variant: BlightedBjornVariant) {
        val p = paletteFor(variant)
        val s = spriteSize * 0.0092f
        val outlineW = (2.4f * s).coerceAtLeast(1.5f)

        canvas.save()
        canvas.translate(cx, cy)

        // 1. Tieň pod medveďom + jemná aura pri magických variantoch
        rect.set(-54f * s, 28f * s, 54f * s, 46f * s)
        canvas.drawOval(rect, shadowPaint)
        if (variant == BlightedBjornVariant.SEIDR_RUNE_BEAR || variant == BlightedBjornVariant.MUSPEL_CINDER_BEAR) {
            drawProposalRadialGlow(canvas, glowPaint, 0f, -4f * s, 56f * s, withProposalAlpha(p.eyeGlow, 85))
        }

        // 2. Zadné nohy
        drawBearLimb(canvas, -34f * s, 10f * s, -42f * s, 34f * s, 18f * s, p.furDark, p.furDark, p.ink, outlineW)
        drawBearLimb(canvas, -14f * s, 12f * s, -18f * s, 36f * s, 18f * s, p.furDark, p.furMid, p.ink, outlineW)

        // 3. Masívny zhrbený trup medveďa
        path.reset()
        path.moveTo(-44f * s, 4f * s)
        path.quadTo(-46f * s, -26f * s, -12f * s, -34f * s)
        path.quadTo(12f * s, -40f * s, 30f * s, -24f * s)
        path.quadTo(38f * s, -6f * s, 30f * s, 16f * s)
        path.quadTo(0f, 26f * s, -36f * s, 20f * s)
        path.close()
        fillPaint.color = p.furMid
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(-36f * s, -12f * s)
        path.quadTo(-8f * s, -34f * s, 24f * s, -22f * s)
        path.quadTo(8f * s, -14f * s, -24f * s, -6f * s)
        path.close()
        fillPaint.color = p.furLight
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(-36f * s, 14f * s)
        path.quadTo(-2f * s, 24f * s, 28f * s, 14f * s)
        path.quadTo(2f * s, 12f * s, -28f * s, 6f * s)
        path.close()
        fillPaint.color = p.furDark
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(-44f * s, 4f * s)
        path.quadTo(-46f * s, -26f * s, -12f * s, -34f * s)
        path.quadTo(12f * s, -40f * s, 30f * s, -24f * s)
        path.quadTo(38f * s, -6f * s, 30f * s, 16f * s)
        path.quadTo(0f, 26f * s, -36f * s, 20f * s)
        path.close()
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // 4. Unikátne chrbtové prvky a zbroj podľa variantu
        when (variant) {
            BlightedBjornVariant.CLASSIC_BLIGHTED -> {
                // Prasknuté kmene a mach zarastené v kožušine
                drawJaggedCluster(canvas, -22f * s, -28f * s, -34f * s, -48f * s, -18f * s, -53f * s, -11f * s, -32f * s, p.detailDark, p.ink, outlineW * 0.85f)
                drawJaggedCluster(canvas, -4f * s, -34f * s, 2f * s, -54f * s, 16f * s, -51f * s, 12f * s, -31f * s, p.detailLight, p.ink, outlineW * 0.85f)
                drawMossBlob(canvas, -16f * s, -31f * s, 10f * s, 4.5f * s, AndroidColor.parseColor("#4D6B3C"), AndroidColor.parseColor("#6E9456"), p.ink, outlineW * 0.5f)
                drawMossBlob(canvas, 6f * s, -32f * s, 9f * s, 4.2f * s, AndroidColor.parseColor("#4D6B3C"), AndroidColor.parseColor("#6E9456"), p.ink, outlineW * 0.5f)
                strokePaint.color = p.clawTip
                strokePaint.strokeWidth = 2.6f * s
                canvas.drawLine(-4f * s, -12f * s, 10f * s, -4f * s, strokePaint)
                canvas.drawLine(-1f * s, -5f * s, 11f * s, 2f * s, strokePaint)
            }
            BlightedBjornVariant.POLAR_FROST_BEAR -> {
                // Ľadové kryštály vyrastajúce z hrbu
                drawJaggedCluster(canvas, -24f * s, -26f * s, -30f * s, -49f * s, -14f * s, -46f * s, -8f * s, -32f * s, p.detailLight, p.ink, outlineW * 0.8f)
                drawJaggedCluster(canvas, -6f * s, -34f * s, 4f * s, -55f * s, 15f * s, -45f * s, 14f * s, -30f * s, p.detailDark, p.ink, outlineW * 0.8f)
                fillPaint.color = AndroidColor.parseColor("#FFFFFF")
                canvas.drawCircle(-20f * s, -42f * s, 2.2f * s, fillPaint)
                canvas.drawCircle(5f * s, -46f * s, 2.4f * s, fillPaint)
            }
            BlightedBjornVariant.IRONCLAD_WAR_BEAR -> {
                // Nitovaná oceľová plecnica s ostňami
                path.reset()
                path.moveTo(-22f * s, -26f * s)
                path.quadTo(4f * s, -38f * s, 24f * s, -22f * s)
                path.lineTo(18f * s, 4f * s)
                path.quadTo(-4f * s, 8f * s, -20f * s, -4f * s)
                path.close()
                fillPaint.color = p.detailDark
                canvas.drawPath(path, fillPaint)
                strokePaint.color = p.ink
                strokePaint.strokeWidth = outlineW
                canvas.drawPath(path, strokePaint)
                // Ostne na plecnici + nity
                drawSpike(canvas, -10f * s, -31f * s, -18f, 13f * s, p.detailLight, p.ink, outlineW * 0.7f)
                drawSpike(canvas, 6f * s, -32f * s, 8f, 14f * s, p.detailLight, p.ink, outlineW * 0.7f)
                fillPaint.color = p.detailLight
                canvas.drawCircle(-13f * s, -14f * s, 2.0f * s, fillPaint)
                canvas.drawCircle(-2f * s, -22f * s, 2.0f * s, fillPaint)
                canvas.drawCircle(11f * s, -15f * s, 2.0f * s, fillPaint)
                canvas.drawCircle(8f * s, -2f * s, 2.0f * s, fillPaint)
            }
            BlightedBjornVariant.SEIDR_RUNE_BEAR -> {
                // Svietiace severské runy namaľované na kožušine + kosteno-duchovné parožie na pleciach
                strokePaint.color = p.detailLight
                strokePaint.strokeWidth = 2.6f * s
                canvas.drawLine(-16f * s, -18f * s, -16f * s, 2f * s, strokePaint)
                canvas.drawLine(-16f * s, -10f * s, -24f * s, -18f * s, strokePaint)
                canvas.drawLine(-16f * s, -10f * s, -8f * s, -18f * s, strokePaint)
                canvas.drawLine(4f * s, -16f * s, 12f * s, -8f * s, strokePaint)
                canvas.drawLine(12f * s, -8f * s, 4f * s, 0f, strokePaint)
                // Duchovné totemové rohy za hlavou
                strokePaint.color = p.eyeGlow
                strokePaint.strokeWidth = 3.2f * s
                canvas.drawLine(8f * s, -32f * s, -2f * s, -50f * s, strokePaint)
                canvas.drawLine(3f * s, -42f * s, 11f * s, -48f * s, strokePaint)
                canvas.drawLine(18f * s, -31f * s, 22f * s, -52f * s, strokePaint)
            }
            BlightedBjornVariant.MUSPEL_CINDER_BEAR -> {
                // Plápolajúca ohnivá hriva a lávové praskliny v srsti
                drawJaggedCluster(canvas, -26f * s, -24f * s, -20f * s, -48f * s, -4f * s, -44f * s, 4f * s, -32f * s, p.detailDark, p.ink, outlineW * 0.7f)
                drawJaggedCluster(canvas, -8f * s, -30f * s, 4f * s, -52f * s, 18f * s, -44f * s, 22f * s, -26f * s, p.detailLight, p.ink, outlineW * 0.7f)
                strokePaint.color = p.eyeGlow
                strokePaint.strokeWidth = 2.4f * s
                canvas.drawLine(-24f * s, -6f * s, -4f * s, -12f * s, strokePaint)
                canvas.drawLine(-14f * s, 4f * s, 8f * s, -2f * s, strokePaint)
            }
            BlightedBjornVariant.BOG_ROT_BEAR -> {
                // Svietiace močiarne huby a liany na chrbte
                drawMossBlob(canvas, -14f * s, -30f * s, 16f * s, 6f * s, p.detailDark, AndroidColor.parseColor("#4D7C0F"), p.ink, outlineW * 0.55f)
                drawGlowingMushroom(canvas, -20f * s, -34f * s, 10f * s, p.detailLight, p.eyeGlow, p.ink, outlineW * 0.65f)
                drawGlowingMushroom(canvas, -4f * s, -37f * s, 13f * s, p.detailLight, p.eyeGlow, p.ink, outlineW * 0.65f)
                drawGlowingMushroom(canvas, 11f * s, -33f * s, 8.5f * s, p.detailLight, p.eyeGlow, p.ink, outlineW * 0.65f)
            }
        }

        // 5. Predná stojná laba
        drawBearLimb(canvas, 8f * s, 10f * s, 14f * s, 36f * s, 20f * s, p.furDark, p.furMid, p.ink, outlineW)
        drawBearClaws(canvas, 22f * s, 37f * s, 0f, s, p.clawBase, p.clawTip, p.ink)

        // 6. Hlava medveďa s ušami a revúcou tlamou
        fillPaint.color = p.furDark
        canvas.drawCircle(22f * s, -31f * s, 6.5f * s, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawCircle(22f * s, -31f * s, 6.5f * s, strokePaint)

        path.reset()
        path.moveTo(14f * s, -25f * s)
        path.quadTo(28f * s, -36f * s, 44f * s, -26f * s)
        path.lineTo(56f * s, -17f * s)
        path.lineTo(52f * s, -9f * s)
        path.lineTo(36f * s, -10f * s)
        path.lineTo(48f * s, -2f * s)
        path.lineTo(36f * s, 4f * s)
        path.lineTo(14f * s, -2f * s)
        path.close()
        fillPaint.color = p.furMid
        canvas.drawPath(path, fillPaint)

        // Otvorená tlama
        path.reset()
        path.moveTo(34f * s, -12f * s)
        path.lineTo(52f * s, -10f * s)
        path.lineTo(47f * s, -2f * s)
        path.lineTo(34f * s, -3f * s)
        path.close()
        fillPaint.color = if (variant == BlightedBjornVariant.MUSPEL_CINDER_BEAR) AndroidColor.parseColor("#EA580C") else AndroidColor.parseColor("#7F1D1D")
        canvas.drawPath(path, fillPaint)

        // Tesáky
        fillPaint.color = p.clawBase
        path.reset()
        path.moveTo(46f * s, -11f * s)
        path.lineTo(48f * s, -5f * s)
        path.lineTo(43f * s, -10f * s)
        path.close()
        canvas.drawPath(path, fillPaint)
        path.reset()
        path.moveTo(42f * s, -3f * s)
        path.lineTo(44f * s, -8f * s)
        path.lineTo(39f * s, -3f * s)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Kontúra hlavy
        path.reset()
        path.moveTo(14f * s, -25f * s)
        path.quadTo(28f * s, -36f * s, 44f * s, -26f * s)
        path.lineTo(56f * s, -17f * s)
        path.lineTo(52f * s, -9f * s)
        path.lineTo(36f * s, -10f * s)
        path.lineTo(48f * s, -2f * s)
        path.lineTo(36f * s, 4f * s)
        path.lineTo(14f * s, -2f * s)
        path.close()
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // Oceľová čelenka/prilba na hlave pre Ironclad War-Bear
        if (variant == BlightedBjornVariant.IRONCLAD_WAR_BEAR) {
            path.reset()
            path.moveTo(22f * s, -29f * s)
            path.lineTo(46f * s, -25f * s)
            path.lineTo(49f * s, -17f * s)
            path.lineTo(28f * s, -18f * s)
            path.close()
            fillPaint.color = p.detailDark
            canvas.drawPath(path, fillPaint)
            strokePaint.color = p.ink
            strokePaint.strokeWidth = outlineW * 0.8f
            canvas.drawPath(path, strokePaint)
        }

        // Ňufák a žiariace oko
        fillPaint.color = p.ink
        canvas.drawCircle(54f * s, -15f * s, 3.6f * s, fillPaint)
        drawProposalRadialGlow(canvas, glowPaint, 37f * s, -21f * s, 9f * s, withProposalAlpha(p.eyeGlow, 235))
        fillPaint.color = p.eyeGlow
        canvas.drawCircle(37f * s, -21f * s, 3.0f * s, fillPaint)
        fillPaint.color = p.eyeCore
        canvas.drawCircle(37.8f * s, -21.5f * s, 1.2f * s, fillPaint)

        // 7. Zdvihnutá útočná laba s pazúrmi
        drawBearLimb(canvas, 24f * s, 4f * s, 46f * s, 16f * s, 18f * s, p.furMid, p.furLight, p.ink, outlineW)
        drawBearClaws(canvas, 54f * s, 18f * s, 18f, s * 1.18f, p.clawBase, p.clawTip, p.ink)

        canvas.restore()
    }

    private fun drawJaggedCluster(
        canvas: Canvas,
        x0: Float, y0: Float,
        x1: Float, y1: Float,
        x2: Float, y2: Float,
        x3: Float, y3: Float,
        color: Int,
        ink: Int,
        outlineW: Float
    ) {
        path.reset()
        path.moveTo(x0, y0)
        path.lineTo(x1, y1)
        path.lineTo((x1 + x2) * 0.5f, (y1 + y2) * 0.5f + 6f)
        path.lineTo(x2, y2)
        path.lineTo(x3, y3)
        path.close()
        fillPaint.color = color
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)
    }

    private fun drawSpike(canvas: Canvas, x: Float, y: Float, rotDeg: Float, len: Float, color: Int, ink: Int, outlineW: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(rotDeg)
        path.reset()
        path.moveTo(-len * 0.28f, 0f)
        path.lineTo(0f, -len)
        path.lineTo(len * 0.28f, 0f)
        path.close()
        fillPaint.color = color
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)
        canvas.restore()
    }

    private fun drawMossBlob(canvas: Canvas, cx: Float, cy: Float, rx: Float, ry: Float, dark: Int, light: Int, ink: Int, outlineW: Float) {
        rect.set(cx - rx, cy - ry, cx + rx, cy + ry)
        fillPaint.color = dark
        canvas.drawOval(rect, fillPaint)
        rect.set(cx - rx * 0.7f, cy - ry * 0.8f, cx + rx * 0.5f, cy + ry * 0.3f)
        fillPaint.color = light
        canvas.drawOval(rect, fillPaint)
        rect.set(cx - rx, cy - ry, cx + rx, cy + ry)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawOval(rect, strokePaint)
    }

    private fun drawGlowingMushroom(canvas: Canvas, cx: Float, cy: Float, size: Float, capColor: Int, glowColor: Int, ink: Int, outlineW: Float) {
        drawProposalRadialGlow(canvas, glowPaint, cx, cy - size * 0.5f, size * 1.2f, withProposalAlpha(glowColor, 145))
        strokePaint.color = ink
        strokePaint.strokeWidth = size * 0.45f
        canvas.drawLine(cx, cy + size * 0.3f, cx, cy - size * 0.4f, strokePaint)
        strokePaint.color = AndroidColor.parseColor("#D6CFC2")
        strokePaint.strokeWidth = size * 0.28f
        canvas.drawLine(cx, cy + size * 0.3f, cx, cy - size * 0.4f, strokePaint)
        rect.set(cx - size * 0.75f, cy - size * 1.05f, cx + size * 0.75f, cy - size * 0.2f)
        fillPaint.color = capColor
        canvas.drawArc(rect, 180f, 180f, true, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawArc(rect, 180f, 180f, true, strokePaint)
    }

    private fun drawBearLimb(canvas: Canvas, x0: Float, y0: Float, x1: Float, y1: Float, width: Float, dark: Int, main: Int, ink: Int, outlineW: Float) {
        strokePaint.color = ink
        strokePaint.strokeWidth = width + outlineW * 1.8f
        canvas.drawLine(x0, y0, x1, y1, strokePaint)
        strokePaint.color = dark
        strokePaint.strokeWidth = width
        canvas.drawLine(x0, y0, x1, y1, strokePaint)
        strokePaint.color = main
        strokePaint.strokeWidth = width * 0.66f
        canvas.drawLine(x0 - width * 0.08f, y0 - width * 0.08f, x1 - width * 0.08f, y1 - width * 0.08f, strokePaint)
    }

    private fun drawBearClaws(canvas: Canvas, x: Float, y: Float, rotDeg: Float, s: Float, ivory: Int, tip: Int, ink: Int) {
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(rotDeg)
        for (i in -1..1) {
            val oy = i * 5.2f * s
            path.reset()
            path.moveTo(-2f * s, oy - 2.2f * s)
            path.quadTo(8f * s, oy - 2.5f * s, 14f * s, oy + 3.2f * s)
            path.quadTo(5f * s, oy + 1.8f * s, -2f * s, oy + 2.2f * s)
            path.close()
            fillPaint.color = ivory
            canvas.drawPath(path, fillPaint)
            fillPaint.color = tip
            canvas.drawCircle(11.5f * s, oy + 2.0f * s, 2.2f * s, fillPaint)
            strokePaint.color = ink
            strokePaint.strokeWidth = 1.6f * s
            canvas.drawPath(path, strokePaint)
        }
        canvas.restore()
    }

    private fun paletteFor(variant: BlightedBjornVariant): BjornPalette = when (variant) {
        BlightedBjornVariant.CLASSIC_BLIGHTED -> BjornPalette(
            ink = AndroidColor.parseColor("#120B08"),
            furDark = AndroidColor.parseColor("#1F1510"),
            furMid = AndroidColor.parseColor("#4A3222"),
            furLight = AndroidColor.parseColor("#78523A"),
            detailDark = AndroidColor.parseColor("#3B2B1F"),
            detailLight = AndroidColor.parseColor("#6B533E"),
            clawBase = AndroidColor.parseColor("#E7DFCE"),
            clawTip = AndroidColor.parseColor("#DC2626"),
            eyeGlow = AndroidColor.parseColor("#DC2626"),
            eyeCore = AndroidColor.parseColor("#FEF2F2")
        )
        BlightedBjornVariant.POLAR_FROST_BEAR -> BjornPalette(
            ink = AndroidColor.parseColor("#12202E"),
            furDark = AndroidColor.parseColor("#54728F"),
            furMid = AndroidColor.parseColor("#B6CEE3"),
            furLight = AndroidColor.parseColor("#EDF6FD"),
            detailDark = AndroidColor.parseColor("#38BDF8"),
            detailLight = AndroidColor.parseColor("#BAE6FD"),
            clawBase = AndroidColor.parseColor("#E0F2FE"),
            clawTip = AndroidColor.parseColor("#0284C7"),
            eyeGlow = AndroidColor.parseColor("#38BDF8"),
            eyeCore = AndroidColor.parseColor("#FFFFFF")
        )
        BlightedBjornVariant.IRONCLAD_WAR_BEAR -> BjornPalette(
            ink = AndroidColor.parseColor("#0F1114"),
            furDark = AndroidColor.parseColor("#211F1D"),
            furMid = AndroidColor.parseColor("#3D3935"),
            furLight = AndroidColor.parseColor("#5E5852"),
            detailDark = AndroidColor.parseColor("#52606D"),
            detailLight = AndroidColor.parseColor("#CBD5E1"),
            clawBase = AndroidColor.parseColor("#CBD5E1"),
            clawTip = AndroidColor.parseColor("#DC2626"),
            eyeGlow = AndroidColor.parseColor("#EF4444"),
            eyeCore = AndroidColor.parseColor("#FEF2F2")
        )
        BlightedBjornVariant.SEIDR_RUNE_BEAR -> BjornPalette(
            ink = AndroidColor.parseColor("#0A0912"),
            furDark = AndroidColor.parseColor("#161426"),
            furMid = AndroidColor.parseColor("#2B2542"),
            furLight = AndroidColor.parseColor("#473D6E"),
            detailDark = AndroidColor.parseColor("#38BDF8"),
            detailLight = AndroidColor.parseColor("#C084FC"),
            clawBase = AndroidColor.parseColor("#D8B4FE"),
            clawTip = AndroidColor.parseColor("#38BDF8"),
            eyeGlow = AndroidColor.parseColor("#C084FC"),
            eyeCore = AndroidColor.parseColor("#FAF5FF")
        )
        BlightedBjornVariant.MUSPEL_CINDER_BEAR -> BjornPalette(
            ink = AndroidColor.parseColor("#120806"),
            furDark = AndroidColor.parseColor("#1F120F"),
            furMid = AndroidColor.parseColor("#3D2119"),
            furLight = AndroidColor.parseColor("#6B3222"),
            detailDark = AndroidColor.parseColor("#EA580C"),
            detailLight = AndroidColor.parseColor("#FACC15"),
            clawBase = AndroidColor.parseColor("#FB923C"),
            clawTip = AndroidColor.parseColor("#FEF08A"),
            eyeGlow = AndroidColor.parseColor("#F97316"),
            eyeCore = AndroidColor.parseColor("#FFFBEB")
        )
        BlightedBjornVariant.BOG_ROT_BEAR -> BjornPalette(
            ink = AndroidColor.parseColor("#0C120C"),
            furDark = AndroidColor.parseColor("#1B241A"),
            furMid = AndroidColor.parseColor("#364530"),
            furLight = AndroidColor.parseColor("#5C6B4B"),
            detailDark = AndroidColor.parseColor("#3F6212"),
            detailLight = AndroidColor.parseColor("#A3E635"),
            clawBase = AndroidColor.parseColor("#D9F99D"),
            clawTip = AndroidColor.parseColor("#65A30D"),
            eyeGlow = AndroidColor.parseColor("#A3E635"),
            eyeCore = AndroidColor.parseColor("#F7FEE7")
        )
    }
}
