package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

enum class MidgardSerpentVariant {
    CLASSIC_VENOM,
    ABYSSAL_FJORD_WYRM,
    MUSPEL_MAGMA_VIPER,
    FROST_ADDER,
    BLOODSCALE_FANG,
    HELHEIM_BONE_SERPENT
}

private val serpentSpecs = listOf(
    ProposalVariantCardSpec(
        variant = MidgardSerpentVariant.CLASSIC_VENOM,
        title = "1. JÖRMUNGANDROV HAD (Classic Venom Serpent)",
        subtitle = "Segmentované šupinaté telo, jedovaté neónové pruhy, tesáky a kvapkajúca kyselinová mláka",
        swatches = listOf(0xFF132A13, 0xFF31572C, 0xFF80ED99, 0xFFC7F9CC),
        accentBorder = Color(0xFF80ED99)
    ),
    ProposalVariantCardSpec(
        variant = MidgardSerpentVariant.ABYSSAL_FJORD_WYRM,
        title = "2. MORSKÝ DRAK FJORDOV (Abyssal Fjord-Wyrm)",
        subtitle = "Hlbokomorské modro-tyrkysové šupiny, chrbtové morské plutvy a bioluminiscenčný jed",
        swatches = listOf(0xFF0B1E2E, 0xFF184E68, 0xFF38BDF8, 0xFFE0F2FE),
        accentBorder = Color(0xFF38BDF8)
    ),
    ProposalVariantCardSpec(
        variant = MidgardSerpentVariant.MUSPEL_MAGMA_VIPER,
        title = "3. SOPEČNÁ ZMIJA (Muspel Magma-Viper)",
        subtitle = "Uhlíkovo-čierne šupiny s lávovými prasklinami, rohatá lebka a žeravé kvapky magmy",
        swatches = listOf(0xFF1B1110, 0xFF4A1F18, 0xFFF97316, 0xFFFEF08A),
        accentBorder = Color(0xFFF97316)
    ),
    ProposalVariantCardSpec(
        variant = MidgardSerpentVariant.FROST_ADDER,
        title = "4. MRAZIVÁ ZMIJA (Niflheim Frost-Adder)",
        subtitle = "Ľadovo modro-strieborné šupiny, ostré cencúľové hroty pozdĺž chrbta a mrazivá hmla",
        swatches = listOf(0xFF15283B, 0xFF4B789E, 0xFFBAE6FD, 0xFFF8FAFC),
        accentBorder = Color(0xFF7DD3FC)
    ),
    ProposalVariantCardSpec(
        variant = MidgardSerpentVariant.BLOODSCALE_FANG,
        title = "5. KRVAVÁ ZMIJA (Bloodscale Fang-Serpent)",
        subtitle = "Karmínovo-čierna pruhovaná kobra so zubatým golierom, zlatými očami a šarlátovým jedom",
        swatches = listOf(0xFF1C0D10, 0xFF5E1722, 0xFFDC2626, 0xFFFACC15),
        accentBorder = Color(0xFFDC2626)
    ),
    ProposalVariantCardSpec(
        variant = MidgardSerpentVariant.HELHEIM_BONE_SERPENT,
        title = "6. KOSTENÝ BAZILIŠEK (Helheim Bone-Serpent)",
        subtitle = "Odkrytá rohatá hadia lebka, stavce zviazané fialovou seidr-energiou a jedovatá mláka",
        swatches = listOf(0xFF161221, 0xFF3E3354, 0xFFDDD6C5, 0xFFA855F7),
        accentBorder = Color(0xFFA855F7)
    )
)

@Preview(name = "Jörmungandrov Had - Prehľad 6 modelov", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 920, heightDp = 820)
@Composable
fun MidgardSerpentAllProposalsPreview() {
    val renderer = MidgardSerpentProposalsRenderer()
    ProposalSixGridScreen(
        headerTitle = "JÖRMUNGANDROV HAD / MIDGARD VENOM SERPENT — 6 VIZUÁLNYCH MODELOV",
        cards = serpentSpecs
    ) { canvas, cx, cy, size, variant ->
        renderer.drawVariant(canvas, cx, cy, size, variant)
    }
}

@Preview(name = "Had 1 - Klasik", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun MidgardSerpentVariant1Preview() = ProposalSingleScreen(serpentSpecs[0], MidgardSerpentProposalsRenderer()::drawVariant)

@Preview(name = "Had 2 - Morský Drak Fjordov", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun MidgardSerpentVariant2Preview() = ProposalSingleScreen(serpentSpecs[1], MidgardSerpentProposalsRenderer()::drawVariant)

@Preview(name = "Had 3 - Sopečná Zmija", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun MidgardSerpentVariant3Preview() = ProposalSingleScreen(serpentSpecs[2], MidgardSerpentProposalsRenderer()::drawVariant)

@Preview(name = "Had 4 - Mrazivá Zmija", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun MidgardSerpentVariant4Preview() = ProposalSingleScreen(serpentSpecs[3], MidgardSerpentProposalsRenderer()::drawVariant)

@Preview(name = "Had 5 - Krvavá Zmija", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun MidgardSerpentVariant5Preview() = ProposalSingleScreen(serpentSpecs[4], MidgardSerpentProposalsRenderer()::drawVariant)

@Preview(name = "Had 6 - Kostený Bazilišek", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun MidgardSerpentVariant6Preview() = ProposalSingleScreen(serpentSpecs[5], MidgardSerpentProposalsRenderer()::drawVariant)

class MidgardSerpentProposalsRenderer {

    private data class SerpentPalette(
        val ink: Int,
        val scaleDark: Int,
        val scaleMid: Int,
        val scaleLight: Int,
        val venomMain: Int,
        val venomCore: Int,
        val puddleDark: Int,
        val tongue: Int,
        val fang: Int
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

    fun drawVariant(canvas: Canvas, cx: Float, cy: Float, spriteSize: Float, variant: MidgardSerpentVariant) {
        val p = paletteFor(variant)
        val s = spriteSize * 0.0092f
        val outlineW = (2.4f * s).coerceAtLeast(1.5f)

        canvas.save()
        canvas.translate(cx, cy)

        // 1. Tieň + jedovatá / magmová / mrazivá mláka pod hlavou
        rect.set(-54f * s, 26f * s, 50f * s, 46f * s)
        canvas.drawOval(rect, shadowPaint)

        rect.set(8f * s, 22f * s, 58f * s, 44f * s)
        fillPaint.color = withProposalAlpha(p.puddleDark, 150)
        canvas.drawOval(rect, fillPaint)
        rect.set(16f * s, 26f * s, 50f * s, 40f * s)
        fillPaint.color = withProposalAlpha(p.venomMain, 195)
        canvas.drawOval(rect, fillPaint)
        fillPaint.color = p.venomCore
        canvas.drawCircle(27f * s, 32f * s, 3.2f * s, fillPaint)
        canvas.drawCircle(42f * s, 35f * s, 2.2f * s, fillPaint)

        // 2. S-kľukaté segmentované telo
        val segX = floatArrayOf(-56f, -46f, -33f, -18f, -3f, 9f, 12f, 2f, -12f, -16f, -8f, 6f, 18f)
        val segY = floatArrayOf(18f, 26f, 30f, 27f, 20f, 13f, 3f, -5f, -10f, -20f, -29f, -31f, -24f)
        val segR = floatArrayOf(5.5f, 8.2f, 10.2f, 11.8f, 12.6f, 12.4f, 11.8f, 11.5f, 11.2f, 10.6f, 10.2f, 10.6f, 11.2f)

        // Chvostový tŕň / morská plutva
        path.reset()
        if (variant == MidgardSerpentVariant.ABYSSAL_FJORD_WYRM) {
            path.moveTo(-54f * s, 16f * s)
            path.lineTo(-70f * s, 4f * s)
            path.lineTo(-63f * s, 17f * s)
            path.lineTo(-70f * s, 28f * s)
            path.lineTo(-52f * s, 22f * s)
        } else {
            path.moveTo(-55f * s, 15f * s)
            path.lineTo(-68f * s, 6f * s)
            path.lineTo(-52f * s, 22f * s)
        }
        path.close()
        fillPaint.color = p.venomMain
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW * 0.8f
        canvas.drawPath(path, strokePaint)

        // Jednotlivé články tela
        for (i in segX.indices) {
            val sx = segX[i] * s
            val sy = segY[i] * s
            val r = segR[i] * s

            // Chrbtové ostne pre Mrazivú zmiju / Morského draka
            if ((variant == MidgardSerpentVariant.FROST_ADDER || variant == MidgardSerpentVariant.ABYSSAL_FJORD_WYRM) && i % 2 == 0 && i >= 2) {
                path.reset()
                path.moveTo(sx - 4f * s, sy - r * 0.7f)
                path.lineTo(sx, sy - r * 1.65f)
                path.lineTo(sx + 4f * s, sy - r * 0.7f)
                path.close()
                fillPaint.color = p.venomMain
                canvas.drawPath(path, fillPaint)
                strokePaint.color = p.ink
                strokePaint.strokeWidth = outlineW * 0.65f
                canvas.drawPath(path, strokePaint)
            }

            fillPaint.color = p.scaleDark
            canvas.drawCircle(sx, sy, r, fillPaint)
            fillPaint.color = p.scaleMid
            canvas.drawCircle(sx - r * 0.08f, sy - r * 0.14f, r * 0.82f, fillPaint)

            if (variant == MidgardSerpentVariant.HELHEIM_BONE_SERPENT) {
                // Odkryté biele stavce a rebrá na článkoch
                fillPaint.color = p.fang
                canvas.drawCircle(sx, sy - r * 0.25f, r * 0.42f, fillPaint)
                strokePaint.color = p.venomMain
                strokePaint.strokeWidth = 1.8f * s
                canvas.drawCircle(sx, sy, r * 0.62f, strokePaint)
            } else if (i % 2 == 1) {
                path.reset()
                path.moveTo(sx, sy - r * 0.85f)
                path.lineTo(sx + r * 0.55f, sy - r * 0.15f)
                path.lineTo(sx, sy + r * 0.35f)
                path.lineTo(sx - r * 0.55f, sy - r * 0.15f)
                path.close()
                fillPaint.color = p.venomMain
                canvas.drawPath(path, fillPaint)
            } else {
                fillPaint.color = p.scaleLight
                canvas.drawCircle(sx - r * 0.15f, sy - r * 0.35f, r * 0.35f, fillPaint)
            }

            strokePaint.color = p.ink
            strokePaint.strokeWidth = outlineW * 0.85f
            canvas.drawCircle(sx, sy, r, strokePaint)
        }

        // 3. Golier / plutvy / rohy za hlavou podľa variantu
        when (variant) {
            MidgardSerpentVariant.BLOODSCALE_FANG -> {
                // Široký zubatý kobra golier
                path.reset()
                path.moveTo(-4f * s, -22f * s)
                path.quadTo(-16f * s, -44f * s, 8f * s, -46f * s)
                path.lineTo(24f * s, -34f * s)
                path.lineTo(8f * s, -12f * s)
                path.close()
                fillPaint.color = p.venomMain
                canvas.drawPath(path, fillPaint)
                strokePaint.color = p.ink
                strokePaint.strokeWidth = outlineW * 0.8f
                canvas.drawPath(path, strokePaint)
            }
            MidgardSerpentVariant.MUSPEL_MAGMA_VIPER, MidgardSerpentVariant.HELHEIM_BONE_SERPENT -> {
                // Zahnuté dračie rohy na temene
                path.reset()
                path.moveTo(10f * s, -32f * s)
                path.quadTo(-4f * s, -46f * s, -14f * s, -43f * s)
                path.quadTo(-2f * s, -37f * s, 16f * s, -28f * s)
                path.close()
                fillPaint.color = if (variant == MidgardSerpentVariant.HELHEIM_BONE_SERPENT) p.fang else p.venomMain
                canvas.drawPath(path, fillPaint)
                strokePaint.color = p.ink
                strokePaint.strokeWidth = outlineW * 0.75f
                canvas.drawPath(path, strokePaint)
            }
            else -> {
                path.reset()
                path.moveTo(2f * s, -34f * s)
                path.lineTo(-6f * s, -44f * s)
                path.lineTo(10f * s, -36f * s)
                path.lineTo(14f * s, -46f * s)
                path.lineTo(22f * s, -34f * s)
                path.close()
                fillPaint.color = p.venomMain
                canvas.drawPath(path, fillPaint)
                strokePaint.color = p.ink
                strokePaint.strokeWidth = outlineW * 0.75f
                canvas.drawPath(path, strokePaint)
            }
        }

        // 4. Hlava s otvorenou papuľou, jazykom a tesákmi
        path.reset()
        path.moveTo(16f * s, -16f * s)
        path.lineTo(44f * s, -4f * s)
        path.lineTo(36f * s, 2f * s)
        path.lineTo(12f * s, -8f * s)
        path.close()
        fillPaint.color = if (variant == MidgardSerpentVariant.HELHEIM_BONE_SERPENT) p.fang else p.scaleDark
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW * 0.9f
        canvas.drawPath(path, strokePaint)

        path.reset()
        path.moveTo(20f * s, -19f * s)
        path.lineTo(48f * s, -16f * s)
        path.lineTo(41f * s, -5f * s)
        path.lineTo(18f * s, -12f * s)
        path.close()
        fillPaint.color = AndroidColor.parseColor("#2A0F18")
        canvas.drawPath(path, fillPaint)

        // Rozoklaný jazyk
        strokePaint.color = p.tongue
        strokePaint.strokeWidth = 2.4f * s
        canvas.drawLine(36f * s, -9f * s, 56f * s, -4f * s, strokePaint)
        canvas.drawLine(56f * s, -4f * s, 63f * s, -9f * s, strokePaint)
        canvas.drawLine(56f * s, -4f * s, 62f * s, 2f * s, strokePaint)

        // Horná lebka hada
        path.reset()
        path.moveTo(8f * s, -26f * s)
        path.quadTo(22f * s, -40f * s, 42f * s, -31f * s)
        path.lineTo(54f * s, -19f * s)
        path.lineTo(42f * s, -15f * s)
        path.lineTo(16f * s, -17f * s)
        path.close()
        fillPaint.color = if (variant == MidgardSerpentVariant.HELHEIM_BONE_SERPENT) p.fang else p.scaleMid
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(14f * s, -28f * s)
        path.quadTo(28f * s, -36f * s, 42f * s, -28f * s)
        path.lineTo(34f * s, -24f * s)
        path.close()
        fillPaint.color = if (variant == MidgardSerpentVariant.HELHEIM_BONE_SERPENT) AndroidColor.parseColor("#F5F0E1") else p.scaleLight
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(8f * s, -26f * s)
        path.quadTo(22f * s, -40f * s, 42f * s, -31f * s)
        path.lineTo(54f * s, -19f * s)
        path.lineTo(42f * s, -15f * s)
        path.lineTo(16f * s, -17f * s)
        path.close()
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // Jedovaté tesáky
        path.reset()
        path.moveTo(46f * s, -17f * s)
        path.lineTo(49f * s, -5f * s)
        path.lineTo(41f * s, -15f * s)
        path.close()
        fillPaint.color = p.fang
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW * 0.65f
        canvas.drawPath(path, strokePaint)

        path.reset()
        path.moveTo(39f * s, -16f * s)
        path.lineTo(40f * s, -7f * s)
        path.lineTo(35f * s, -15f * s)
        path.close()
        fillPaint.color = p.fang
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)

        // Kvapky jedu
        fillPaint.color = p.venomMain
        canvas.drawCircle(47f * s, 3f * s, 3.0f * s, fillPaint)
        canvas.drawCircle(45f * s, 14f * s, 2.4f * s, fillPaint)
        fillPaint.color = p.venomCore
        canvas.drawCircle(47f * s, 2.5f * s, 1.2f * s, fillPaint)

        // Oko so zvislou zreničkou
        drawProposalRadialGlow(canvas, glowPaint, 34f * s, -25f * s, 10f * s, withProposalAlpha(p.venomMain, 225))
        fillPaint.color = p.venomCore
        rect.set(29f * s, -28.5f * s, 39f * s, -21.5f * s)
        canvas.drawOval(rect, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = 1.6f * s
        canvas.drawOval(rect, strokePaint)
        canvas.drawLine(34f * s, -28f * s, 34f * s, -22f * s, strokePaint)

        canvas.restore()
    }

    private fun paletteFor(variant: MidgardSerpentVariant): SerpentPalette = when (variant) {
        MidgardSerpentVariant.CLASSIC_VENOM -> SerpentPalette(
            ink = AndroidColor.parseColor("#0A150A"),
            scaleDark = AndroidColor.parseColor("#132A13"),
            scaleMid = AndroidColor.parseColor("#2A5026"),
            scaleLight = AndroidColor.parseColor("#4B7F3F"),
            venomMain = AndroidColor.parseColor("#80ED99"),
            venomCore = AndroidColor.parseColor("#C7F9CC"),
            puddleDark = AndroidColor.parseColor("#38B000"),
            tongue = AndroidColor.parseColor("#E11D48"),
            fang = AndroidColor.parseColor("#F4F7EE")
        )
        MidgardSerpentVariant.ABYSSAL_FJORD_WYRM -> SerpentPalette(
            ink = AndroidColor.parseColor("#06121C"),
            scaleDark = AndroidColor.parseColor("#0B2438"),
            scaleMid = AndroidColor.parseColor("#184E68"),
            scaleLight = AndroidColor.parseColor("#357EA1"),
            venomMain = AndroidColor.parseColor("#38BDF8"),
            venomCore = AndroidColor.parseColor("#E0F2FE"),
            puddleDark = AndroidColor.parseColor("#0284C7"),
            tongue = AndroidColor.parseColor("#7DD3FC"),
            fang = AndroidColor.parseColor("#F0F9FF")
        )
        MidgardSerpentVariant.MUSPEL_MAGMA_VIPER -> SerpentPalette(
            ink = AndroidColor.parseColor("#120908"),
            scaleDark = AndroidColor.parseColor("#1E1210"),
            scaleMid = AndroidColor.parseColor("#4A1F18"),
            scaleLight = AndroidColor.parseColor("#7C2D12"),
            venomMain = AndroidColor.parseColor("#F97316"),
            venomCore = AndroidColor.parseColor("#FEF08A"),
            puddleDark = AndroidColor.parseColor("#C2410C"),
            tongue = AndroidColor.parseColor("#FACC15"),
            fang = AndroidColor.parseColor("#FDE68A")
        )
        MidgardSerpentVariant.FROST_ADDER -> SerpentPalette(
            ink = AndroidColor.parseColor("#0D1B2A"),
            scaleDark = AndroidColor.parseColor("#1E3A54"),
            scaleMid = AndroidColor.parseColor("#4B789E"),
            scaleLight = AndroidColor.parseColor("#8AB4D4"),
            venomMain = AndroidColor.parseColor("#BAE6FD"),
            venomCore = AndroidColor.parseColor("#FFFFFF"),
            puddleDark = AndroidColor.parseColor("#38BDF8"),
            tongue = AndroidColor.parseColor("#7DD3FC"),
            fang = AndroidColor.parseColor("#F8FAFC")
        )
        MidgardSerpentVariant.BLOODSCALE_FANG -> SerpentPalette(
            ink = AndroidColor.parseColor("#120608"),
            scaleDark = AndroidColor.parseColor("#290E14"),
            scaleMid = AndroidColor.parseColor("#5E1722"),
            scaleLight = AndroidColor.parseColor("#991B1B"),
            venomMain = AndroidColor.parseColor("#EF4444"),
            venomCore = AndroidColor.parseColor("#FACC15"),
            puddleDark = AndroidColor.parseColor("#991B1B"),
            tongue = AndroidColor.parseColor("#FB7185"),
            fang = AndroidColor.parseColor("#F5EFE6")
        )
        MidgardSerpentVariant.HELHEIM_BONE_SERPENT -> SerpentPalette(
            ink = AndroidColor.parseColor("#0D0A14"),
            scaleDark = AndroidColor.parseColor("#1E182E"),
            scaleMid = AndroidColor.parseColor("#3E3354"),
            scaleLight = AndroidColor.parseColor("#675987"),
            venomMain = AndroidColor.parseColor("#A855F7"),
            venomCore = AndroidColor.parseColor("#F3E8FF"),
            puddleDark = AndroidColor.parseColor("#7E22CE"),
            tongue = AndroidColor.parseColor("#C084FC"),
            fang = AndroidColor.parseColor("#DDD6C5")
        )
    }
}
