package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

enum class IronTuskBoarVariant {
    CLASSIC_IRON_TUSK,
    ARMORED_WAR_BOAR,
    TUNDRA_FROST_BOAR,
    GOLDEN_GULLINBURSTI,
    MUSPEL_EMBER_BOAR,
    HELHEIM_SKULL_BOAR
}

private val boarSpecs = listOf(
    ProposalVariantCardSpec(
        variant = IronTuskBoarVariant.CLASSIC_IRON_TUSK,
        title = "1. DIVOKÝ KANEC (Classic Iron-Tusk Boar)",
        subtitle = "Štetinatý hrebeň, bahno na bokoch, veľké zahnuté zakrvavené kly a zúrivý nájazdový postoj",
        swatches = listOf(0xFF1B1613, 0xFF4A3A31, 0xFFE5D9C3, 0xFFC92A2A),
        accentBorder = Color(0xFFE5D9C3)
    ),
    ProposalVariantCardSpec(
        variant = IronTuskBoarVariant.ARMORED_WAR_BOAR,
        title = "2. OBRNENÝ KANEC (Runic War-Boar)",
        subtitle = "Nitovaný oceľový čelný plát, železom okované kly, kožené popruhy a zúrivé červené oko",
        swatches = listOf(0xFF181A1F, 0xFF453B36, 0xFF64748B, 0xFFD97706, 0xFFEF4444),
        accentBorder = Color(0xFF94A3B8)
    ),
    ProposalVariantCardSpec(
        variant = IronTuskBoarVariant.TUNDRA_FROST_BOAR,
        title = "3. ĽADOVÝ DIVIAK (Tundra Frost-Boar)",
        subtitle = "Hustá zimná srsť tundry, cencúľový hrebeň na chrbte, zľadovatené kly a mrazivá para",
        swatches = listOf(0xFF192736, 0xFF5A7690, 0xFFDCEBF7, 0xFF38BDF8),
        accentBorder = Color(0xFF7DD3FC)
    ),
    ProposalVariantCardSpec(
        variant = IronTuskBoarVariant.GOLDEN_GULLINBURSTI,
        title = "4. ZLATÝ GULLINBURSTI (Gilded Bristle-Boar)",
        subtitle = "Mytologický Freyrov diviak so žiariacim zlatým štetinatým hrebeňom a pozlátenými klami",
        swatches = listOf(0xFF24190E, 0xFF6E4B1F, 0xFFEAB308, 0xFFFEF08A),
        accentBorder = Color(0xFFEAB308)
    ),
    ProposalVariantCardSpec(
        variant = IronTuskBoarVariant.MUSPEL_EMBER_BOAR,
        title = "5. PEKELNÝ KANEC (Muspel Ember-Boar)",
        subtitle = "Obhorená srsť z Muspelheimu, plápolajúca ohnivá hriva, žeravé magmové kly a dym",
        swatches = listOf(0xFF1A0D0B, 0xFF4A1D16, 0xFFFF5714, 0xFFFACC15),
        accentBorder = Color(0xFFFF5714)
    ),
    ProposalVariantCardSpec(
        variant = IronTuskBoarVariant.HELHEIM_SKULL_BOAR,
        title = "6. PRÍZRAČNÝ KANEC (Helheim Skull-Boar)",
        subtitle = "Odkrytá kostená lebka diviaka, roztrhaná tmavotyrkysová koža, presvitajúce rebrá a duchovné kly",
        swatches = listOf(0xFF101A1E, 0xFF2C434D, 0xFFD9D4C7, 0xFF2DD4BF),
        accentBorder = Color(0xFF2DD4BF)
    )
)

@Preview(name = "Divoký Kanec - Prehľad 6 modelov", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 920, heightDp = 820)
@Composable
fun IronTuskBoarAllProposalsPreview() {
    val renderer = IronTuskBoarProposalsRenderer()
    ProposalSixGridScreen(
        headerTitle = "DIVOKÝ KANEC / IRON-TUSK BOAR — 6 VIZUÁLNYCH MODELOV",
        cards = boarSpecs
    ) { canvas, cx, cy, size, variant ->
        renderer.drawVariant(canvas, cx, cy, size, variant)
    }
}

@Preview(name = "Kanec 1 - Klasik", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun IronTuskBoarVariant1Preview() = ProposalSingleScreen(boarSpecs[0], IronTuskBoarProposalsRenderer()::drawVariant)

@Preview(name = "Kanec 2 - Obrnený Kanec", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun IronTuskBoarVariant2Preview() = ProposalSingleScreen(boarSpecs[1], IronTuskBoarProposalsRenderer()::drawVariant)

@Preview(name = "Kanec 3 - Ľadový Diviak", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun IronTuskBoarVariant3Preview() = ProposalSingleScreen(boarSpecs[2], IronTuskBoarProposalsRenderer()::drawVariant)

@Preview(name = "Kanec 4 - Zlatý Gullinbursti", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun IronTuskBoarVariant4Preview() = ProposalSingleScreen(boarSpecs[3], IronTuskBoarProposalsRenderer()::drawVariant)

@Preview(name = "Kanec 5 - Pekelný Kanec", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun IronTuskBoarVariant5Preview() = ProposalSingleScreen(boarSpecs[4], IronTuskBoarProposalsRenderer()::drawVariant)

@Preview(name = "Kanec 6 - Prízračný Kanec", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun IronTuskBoarVariant6Preview() = ProposalSingleScreen(boarSpecs[5], IronTuskBoarProposalsRenderer()::drawVariant)

class IronTuskBoarProposalsRenderer {

    private data class BoarPalette(
        val ink: Int,
        val furDark: Int,
        val furMid: Int,
        val furLight: Int,
        val maneColor: Int,
        val bellyColor: Int,
        val snoutColor: Int,
        val tuskBase: Int,
        val tuskTip: Int,
        val ringColor: Int,
        val eyeGlow: Int,
        val eyeCore: Int,
        val dustColor: Int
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

    fun drawVariant(canvas: Canvas, cx: Float, cy: Float, spriteSize: Float, variant: IronTuskBoarVariant) {
        val p = paletteFor(variant)
        val s = spriteSize * 0.0092f
        val outlineW = (2.4f * s).coerceAtLeast(1.5f)

        canvas.save()
        canvas.translate(cx, cy)

        // 1. Tieň + prach / sneh / žeravý dym za zadnými raticami
        rect.set(-50f * s, 24f * s, 50f * s, 42f * s)
        canvas.drawOval(rect, shadowPaint)

        if (variant == IronTuskBoarVariant.GOLDEN_GULLINBURSTI || variant == IronTuskBoarVariant.MUSPEL_EMBER_BOAR || variant == IronTuskBoarVariant.HELHEIM_SKULL_BOAR) {
            drawProposalRadialGlow(canvas, glowPaint, 0f, -2f * s, 52f * s, withProposalAlpha(p.eyeGlow, 85))
        }

        fillPaint.color = withProposalAlpha(p.dustColor, 130)
        canvas.drawCircle(-56f * s, 24f * s, 10f * s, fillPaint)
        canvas.drawCircle(-64f * s, 18f * s, 7f * s, fillPaint)
        canvas.drawCircle(-49f * s, 17f * s, 6.5f * s, fillPaint)

        // 2. Krátky zatočený chvostík
        strokePaint.color = p.ink
        strokePaint.strokeWidth = 4.2f * s
        path.reset()
        path.moveTo(-42f * s, -4f * s)
        path.quadTo(-56f * s, -12f * s, -52f * s, -22f * s)
        canvas.drawPath(path, strokePaint)
        strokePaint.color = p.maneColor
        strokePaint.strokeWidth = 2.0f * s
        canvas.drawPath(path, strokePaint)

        // 3. Krátke svalnaté nohy s raticami
        drawBoarLeg(canvas, -30f * s, 10f * s, -40f * s, 32f * s, p.furDark, p.ink, outlineW, s)
        drawBoarLeg(canvas, -16f * s, 12f * s, -22f * s, 34f * s, p.furMid, p.ink, outlineW, s)
        drawBoarLeg(canvas, 12f * s, 12f * s, 22f * s, 34f * s, p.furDark, p.ink, outlineW, s)
        drawBoarLeg(canvas, 22f * s, 10f * s, 34f * s, 31f * s, p.furMid, p.ink, outlineW, s)

        // 4. Štetinatý hrebeň / zlatá hriva / cencúle / plamene pozdĺž chrbta
        path.reset()
        path.moveTo(-36f * s, -10f * s)
        path.lineTo(-32f * s, -26f * s)
        path.lineTo(-22f * s, -18f * s)
        path.lineTo(-14f * s, -34f * s)
        path.lineTo(-4f * s, -24f * s)
        path.lineTo(6f * s, -38f * s)
        path.lineTo(16f * s, -26f * s)
        path.lineTo(24f * s, -35f * s)
        path.lineTo(32f * s, -20f * s)
        path.close()
        fillPaint.color = p.maneColor
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW * 0.9f
        canvas.drawPath(path, strokePaint)

        // 5. Zavalité svalnaté telo
        path.reset()
        path.moveTo(-44f * s, 4f * s)
        path.quadTo(-42f * s, -20f * s, -8f * s, -25f * s)
        path.quadTo(22f * s, -28f * s, 38f * s, -12f * s)
        path.quadTo(44f * s, 6f * s, 30f * s, 18f * s)
        path.quadTo(-2f * s, 24f * s, -36f * s, 17f * s)
        path.close()
        fillPaint.color = p.furMid
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(-32f * s, -8f * s)
        path.quadTo(-4f * s, -22f * s, 26f * s, -15f * s)
        path.quadTo(4f * s, -10f * s, -24f * s, -3f * s)
        path.close()
        fillPaint.color = p.furLight
        canvas.drawPath(path, fillPaint)

        rect.set(-34f * s, 4f * s, 18f * s, 20f * s)
        fillPaint.color = p.bellyColor
        canvas.drawOval(rect, fillPaint)

        // Unikátne detaily na tele podľa variantu
        when (variant) {
            IronTuskBoarVariant.ARMORED_WAR_BOAR -> {
                // Kovové sedlové pláty a popruhy
                path.reset()
                path.moveTo(-20f * s, -22f * s)
                path.lineTo(14f * s, -23f * s)
                path.lineTo(18f * s, 2f * s)
                path.lineTo(-16f * s, 4f * s)
                path.close()
                fillPaint.color = p.ringColor
                canvas.drawPath(path, fillPaint)
                strokePaint.color = p.ink
                strokePaint.strokeWidth = outlineW * 0.85f
                canvas.drawPath(path, strokePaint)
                strokePaint.color = AndroidColor.parseColor("#D97706")
                strokePaint.strokeWidth = 2.6f * s
                canvas.drawLine(-16f * s, -10f * s, 14f * s, -10f * s, strokePaint)
            }
            IronTuskBoarVariant.GOLDEN_GULLINBURSTI -> {
                // Zlaté ozdobné runové pásy po boku
                strokePaint.color = p.maneColor
                strokePaint.strokeWidth = 2.6f * s
                canvas.drawLine(-24f * s, -2f * s, 14f * s, -4f * s, strokePaint)
                canvas.drawCircle(-6f * s, -3f * s, 5.5f * s, strokePaint)
            }
            IronTuskBoarVariant.HELHEIM_SKULL_BOAR -> {
                // Odkryté svietiace rebrá na boku
                strokePaint.color = p.tuskBase
                strokePaint.strokeWidth = 3.0f * s
                for (i in 0..3) {
                    val rx = (-18f + i * 9f) * s
                    canvas.drawLine(rx, -10f * s, rx - 2f * s, 8f * s, strokePaint)
                }
                drawProposalRadialGlow(canvas, glowPaint, -4f * s, -1f * s, 16f * s, withProposalAlpha(p.eyeGlow, 140))
            }
            else -> Unit
        }

        // Kontúra tela
        path.reset()
        path.moveTo(-44f * s, 4f * s)
        path.quadTo(-42f * s, -20f * s, -8f * s, -25f * s)
        path.quadTo(22f * s, -28f * s, 38f * s, -12f * s)
        path.quadTo(44f * s, 6f * s, 30f * s, 18f * s)
        path.quadTo(-2f * s, 24f * s, -36f * s, 17f * s)
        path.close()
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // 6. Hlava, ucho a rypák
        path.reset()
        path.moveTo(22f * s, -20f * s)
        path.lineTo(16f * s, -34f * s)
        path.lineTo(31f * s, -24f * s)
        path.close()
        fillPaint.color = p.furDark
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)

        path.reset()
        path.moveTo(16f * s, -16f * s)
        path.quadTo(36f * s, -24f * s, 58f * s, -4f * s)
        path.lineTo(60f * s, 8f * s)
        path.lineTo(44f * s, 16f * s)
        path.lineTo(18f * s, 14f * s)
        path.close()
        fillPaint.color = if (variant == IronTuskBoarVariant.HELHEIM_SKULL_BOAR) p.tuskBase else p.furMid
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)

        // Oceľový čelný chránič pre Obrneného Kanca
        if (variant == IronTuskBoarVariant.ARMORED_WAR_BOAR) {
            path.reset()
            path.moveTo(26f * s, -19f * s)
            path.lineTo(54f * s, -4f * s)
            path.lineTo(48f * s, 2f * s)
            path.lineTo(25f * s, -8f * s)
            path.close()
            fillPaint.color = p.ringColor
            canvas.drawPath(path, fillPaint)
            strokePaint.color = p.ink
            strokePaint.strokeWidth = outlineW * 0.8f
            canvas.drawPath(path, strokePaint)
        }

        // Oválny rypák (pri Skull-Boar nosná dutina)
        rect.set(52f * s, -5f * s, 63f * s, 9f * s)
        fillPaint.color = p.snoutColor
        canvas.drawOval(rect, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawOval(rect, strokePaint)
        fillPaint.color = p.ink
        canvas.drawCircle(57f * s, 0f, 1.8f * s, fillPaint)
        canvas.drawCircle(59.5f * s, 4f * s, 1.8f * s, fillPaint)

        // 7. Zahnuté kly
        path.reset()
        path.moveTo(49f * s, 9f * s)
        path.quadTo(66f * s, 6f * s, 69f * s, -12f * s)
        path.quadTo(59f * s, -1f * s, 47f * s, 3f * s)
        path.close()
        fillPaint.color = p.tuskBase
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW * 0.75f
        canvas.drawPath(path, strokePaint)

        path.reset()
        path.moveTo(39f * s, 14f * s)
        path.quadTo(62f * s, 16f * s, 66f * s, -16f * s)
        path.quadTo(54f * s, 4f * s, 39f * s, 4f * s)
        path.close()
        fillPaint.color = p.tuskBase
        canvas.drawPath(path, fillPaint)

        // Špička kla (krvavá / ľadová / zlatá / žeravá)
        path.reset()
        path.moveTo(57f * s, -2f * s)
        path.quadTo(63f * s, -7f * s, 66f * s, -16f * s)
        path.quadTo(61f * s, -5f * s, 53f * s, -1f * s)
        path.close()
        fillPaint.color = p.tuskTip
        canvas.drawPath(path, fillPaint)

        // Obrnený prstenec pri koreni kla
        strokePaint.color = p.ringColor
        strokePaint.strokeWidth = 4.2f * s
        canvas.drawLine(46f * s, 6f * s, 49f * s, 14f * s, strokePaint)

        path.reset()
        path.moveTo(39f * s, 14f * s)
        path.quadTo(62f * s, 16f * s, 66f * s, -16f * s)
        path.quadTo(54f * s, 4f * s, 39f * s, 4f * s)
        path.close()
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW * 0.9f
        canvas.drawPath(path, strokePaint)

        // 8. Zúrivé oko pod zamračeným obočím
        if (variant == IronTuskBoarVariant.HELHEIM_SKULL_BOAR) {
            fillPaint.color = p.ink
            canvas.drawCircle(39f * s, -7f * s, 4.8f * s, fillPaint)
        }
        drawProposalRadialGlow(canvas, glowPaint, 39f * s, -7f * s, 8.5f * s, withProposalAlpha(p.eyeGlow, 225))
        fillPaint.color = p.eyeGlow
        canvas.drawCircle(39f * s, -7f * s, 3.2f * s, fillPaint)
        fillPaint.color = p.eyeCore
        canvas.drawCircle(39.6f * s, -7.3f * s, 1.5f * s, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = 2.6f * s
        canvas.drawLine(33f * s, -12f * s, 45f * s, -8f * s, strokePaint)

        canvas.restore()
    }

    private fun drawBoarLeg(canvas: Canvas, x0: Float, y0: Float, x1: Float, y1: Float, furColor: Int, ink: Int, outlineW: Float, s: Float) {
        strokePaint.color = ink
        strokePaint.strokeWidth = 10.5f * s + outlineW
        canvas.drawLine(x0, y0, x1, y1, strokePaint)
        strokePaint.color = furColor
        strokePaint.strokeWidth = 9.0f * s
        canvas.drawLine(x0, y0, x1, y1, strokePaint)
        fillPaint.color = ink
        canvas.drawCircle(x1, y1 + 1.5f * s, 4.8f * s, fillPaint)
    }

    private fun paletteFor(variant: IronTuskBoarVariant): BoarPalette = when (variant) {
        IronTuskBoarVariant.CLASSIC_IRON_TUSK -> BoarPalette(
            ink = AndroidColor.parseColor("#110D0B"),
            furDark = AndroidColor.parseColor("#1B1613"),
            furMid = AndroidColor.parseColor("#4A3A31"),
            furLight = AndroidColor.parseColor("#6E584B"),
            maneColor = AndroidColor.parseColor("#1B1613"),
            bellyColor = AndroidColor.parseColor("#3A2E24"),
            snoutColor = AndroidColor.parseColor("#7D564E"),
            tuskBase = AndroidColor.parseColor("#E5D9C3"),
            tuskTip = AndroidColor.parseColor("#C92A2A"),
            ringColor = AndroidColor.parseColor("#64748B"),
            eyeGlow = AndroidColor.parseColor("#C92A2A"),
            eyeCore = AndroidColor.parseColor("#F97316"),
            dustColor = AndroidColor.parseColor("#8C7A66")
        )
        IronTuskBoarVariant.ARMORED_WAR_BOAR -> BoarPalette(
            ink = AndroidColor.parseColor("#0F1114"),
            furDark = AndroidColor.parseColor("#211E1D"),
            furMid = AndroidColor.parseColor("#453B36"),
            furLight = AndroidColor.parseColor("#665851"),
            maneColor = AndroidColor.parseColor("#2A2624"),
            bellyColor = AndroidColor.parseColor("#2B2523"),
            snoutColor = AndroidColor.parseColor("#6B4E49"),
            tuskBase = AndroidColor.parseColor("#CBD5E1"),
            tuskTip = AndroidColor.parseColor("#DC2626"),
            ringColor = AndroidColor.parseColor("#64748B"),
            eyeGlow = AndroidColor.parseColor("#EF4444"),
            eyeCore = AndroidColor.parseColor("#FEF2F2"),
            dustColor = AndroidColor.parseColor("#78716C")
        )
        IronTuskBoarVariant.TUNDRA_FROST_BOAR -> BoarPalette(
            ink = AndroidColor.parseColor("#101D2B"),
            furDark = AndroidColor.parseColor("#3E5870"),
            furMid = AndroidColor.parseColor("#7E9CB8"),
            furLight = AndroidColor.parseColor("#DCEBF7"),
            maneColor = AndroidColor.parseColor("#7DD3FC"),
            bellyColor = AndroidColor.parseColor("#4B6882"),
            snoutColor = AndroidColor.parseColor("#6D89A3"),
            tuskBase = AndroidColor.parseColor("#E0F2FE"),
            tuskTip = AndroidColor.parseColor("#38BDF8"),
            ringColor = AndroidColor.parseColor("#0284C7"),
            eyeGlow = AndroidColor.parseColor("#38BDF8"),
            eyeCore = AndroidColor.parseColor("#FFFFFF"),
            dustColor = AndroidColor.parseColor("#BAE6FD")
        )
        IronTuskBoarVariant.GOLDEN_GULLINBURSTI -> BoarPalette(
            ink = AndroidColor.parseColor("#170F07"),
            furDark = AndroidColor.parseColor("#3B2812"),
            furMid = AndroidColor.parseColor("#6E4B1F"),
            furLight = AndroidColor.parseColor("#A1702D"),
            maneColor = AndroidColor.parseColor("#FACC15"),
            bellyColor = AndroidColor.parseColor("#473014"),
            snoutColor = AndroidColor.parseColor("#8C6239"),
            tuskBase = AndroidColor.parseColor("#FEF08A"),
            tuskTip = AndroidColor.parseColor("#EAB308"),
            ringColor = AndroidColor.parseColor("#D97706"),
            eyeGlow = AndroidColor.parseColor("#FACC15"),
            eyeCore = AndroidColor.parseColor("#FFFBEB"),
            dustColor = AndroidColor.parseColor("#FDE047")
        )
        IronTuskBoarVariant.MUSPEL_EMBER_BOAR -> BoarPalette(
            ink = AndroidColor.parseColor("#120806"),
            furDark = AndroidColor.parseColor("#1F100D"),
            furMid = AndroidColor.parseColor("#4A1D16"),
            furLight = AndroidColor.parseColor("#7C2D12"),
            maneColor = AndroidColor.parseColor("#FF5714"),
            bellyColor = AndroidColor.parseColor("#2B110D"),
            snoutColor = AndroidColor.parseColor("#5C241B"),
            tuskBase = AndroidColor.parseColor("#FB923C"),
            tuskTip = AndroidColor.parseColor("#FEF08A"),
            ringColor = AndroidColor.parseColor("#291917"),
            eyeGlow = AndroidColor.parseColor("#FACC15"),
            eyeCore = AndroidColor.parseColor("#FFFBEB"),
            dustColor = AndroidColor.parseColor("#F97316")
        )
        IronTuskBoarVariant.HELHEIM_SKULL_BOAR -> BoarPalette(
            ink = AndroidColor.parseColor("#081014"),
            furDark = AndroidColor.parseColor("#142329"),
            furMid = AndroidColor.parseColor("#2C434D"),
            furLight = AndroidColor.parseColor("#4A6A75"),
            maneColor = AndroidColor.parseColor("#2DD4BF"),
            bellyColor = AndroidColor.parseColor("#101A1E"),
            snoutColor = AndroidColor.parseColor("#9C9688"),
            tuskBase = AndroidColor.parseColor("#E3DDD0"),
            tuskTip = AndroidColor.parseColor("#2DD4BF"),
            ringColor = AndroidColor.parseColor("#115E59"),
            eyeGlow = AndroidColor.parseColor("#2DD4BF"),
            eyeCore = AndroidColor.parseColor("#F0FDFA"),
            dustColor = AndroidColor.parseColor("#5EEAD4")
        )
    }
}
