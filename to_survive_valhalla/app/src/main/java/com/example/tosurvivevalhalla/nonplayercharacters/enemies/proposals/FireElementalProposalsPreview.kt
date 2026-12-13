package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

enum class FireElementalVariant {
    CLASSIC_MUSPEL,
    OBSIDIAN_MAGMA_TITAN,
    BLUE_ASTRAL_FLAME,
    HELHEIM_SOUL_PYRE,
    CRIMSON_SURTR_SPAWN,
    ASHEN_SMOLDER_WRAITH
}

private val fireElementalSpecs = listOf(
    ProposalVariantCardSpec(
        variant = FireElementalVariant.CLASSIC_MUSPEL,
        title = "1. OHNIVÝ ELEMENTÁL (Classic Muspel Elemental)",
        subtitle = "Ohnivý vír z Muspelheimu, levitujúce čadičové pláty, bielo-zlaté jadro a plápolajúca koruna",
        swatches = listOf(0xFF1A0F0D, 0xFF7C1D13, 0xFFFF5714, 0xFFFACC15, 0xFFFFFBEB),
        accentBorder = Color(0xFFFF5714)
    ),
    ProposalVariantCardSpec(
        variant = FireElementalVariant.OBSIDIAN_MAGMA_TITAN,
        title = "2. MAGMOVÝ TITAN (Obsidian Magma-Core)",
        subtitle = "Ťažké sopečné čadičové brnenie, rohatá sopečná prilba a horiace lávové balvany namiesto pästí",
        swatches = listOf(0xFF140C0B, 0xFF381B18, 0xFFEA580C, 0xFFFDE047),
        accentBorder = Color(0xFFEA580C)
    ),
    ProposalVariantCardSpec(
        variant = FireElementalVariant.BLUE_ASTRAL_FLAME,
        title = "3. MODRÝ PLAMEŇ (Astral Blue-Flame)",
        subtitle = "Extrémne horúca azúrovo-biela plazma s levitujúcim runovým prstencom a elektrickými iskrami",
        swatches = listOf(0xFF0B1629, 0xFF1D4ED8, 0xFF38BDF8, 0xFFE0F7FF),
        accentBorder = Color(0xFF38BDF8)
    ),
    ProposalVariantCardSpec(
        variant = FireElementalVariant.HELHEIM_SOUL_PYRE,
        title = "4. ZELENÝ OHEŇ HELHEIMU (Hel-Fire Soul-Pyre)",
        subtitle = "Nekrotický smaragdový plameň duší obklopený obhorenými kosťami a prízračnou lebkou",
        swatches = listOf(0xFF0D1C14, 0xFF166534, 0xFF22C55E, 0xFFBBF7D0),
        accentBorder = Color(0xFF22C55E)
    ),
    ProposalVariantCardSpec(
        variant = FireElementalVariant.CRIMSON_SURTR_SPAWN,
        title = "5. KRVAVÝ PLAMEŇ SURTRA (Crimson Surtr-Spawn)",
        subtitle = "Hlboký šarlátový pekelný oheň s ostnatou železnou korunou a dlhými plamennými čepeľami",
        swatches = listOf(0xFF1C090C, 0xFF7F1D1D, 0xFFEF4444, 0xFFFACC15),
        accentBorder = Color(0xFFEF4444)
    ),
    ProposalVariantCardSpec(
        variant = FireElementalVariant.ASHEN_SMOLDER_WRAITH,
        title = "6. POPOLAVÝ ŽIVEL (Ashen Smolder-Wraith)",
        subtitle = "Kúdoľ čierno-sivého dymu a popola s tlejúcimi uhlíkmi, pukajúcim žeravým jadrom a iskrami",
        swatches = listOf(0xFF141212, 0xFF3B3534, 0xFF78716C, 0xFFF97316, 0xFFFEF08A),
        accentBorder = Color(0xFF9CA3AF)
    )
)

@Preview(name = "Ohnivý Elementál - Prehľad 6 modelov", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 920, heightDp = 820)
@Composable
fun FireElementalAllProposalsPreview() {
    val renderer = FireElementalProposalsRenderer()
    ProposalSixGridScreen(
        headerTitle = "OHNIVÝ ELEMENTÁL / MUSPEL FIRE ELEMENTAL — 6 VIZUÁLNYCH MODELOV",
        cards = fireElementalSpecs
    ) { canvas, cx, cy, size, variant ->
        renderer.drawVariant(canvas, cx, cy, size, variant)
    }
}

@Preview(name = "Elementál 1 - Klasik Muspel", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun FireElementalVariant1Preview() = ProposalSingleScreen(fireElementalSpecs[0], FireElementalProposalsRenderer()::drawVariant)

@Preview(name = "Elementál 2 - Magmový Titan", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun FireElementalVariant2Preview() = ProposalSingleScreen(fireElementalSpecs[1], FireElementalProposalsRenderer()::drawVariant)

@Preview(name = "Elementál 3 - Modrý Plameň", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun FireElementalVariant3Preview() = ProposalSingleScreen(fireElementalSpecs[2], FireElementalProposalsRenderer()::drawVariant)

@Preview(name = "Elementál 4 - Zelený Oheň Helheimu", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun FireElementalVariant4Preview() = ProposalSingleScreen(fireElementalSpecs[3], FireElementalProposalsRenderer()::drawVariant)

@Preview(name = "Elementál 5 - Krvavý Plameň Surtra", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun FireElementalVariant5Preview() = ProposalSingleScreen(fireElementalSpecs[4], FireElementalProposalsRenderer()::drawVariant)

@Preview(name = "Elementál 6 - Popolavý Živel", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun FireElementalVariant6Preview() = ProposalSingleScreen(fireElementalSpecs[5], FireElementalProposalsRenderer()::drawVariant)

class FireElementalProposalsRenderer {

    private data class ElementalPalette(
        val ink: Int,
        val plateDark: Int,
        val plateMid: Int,
        val flameOuter: Int,
        val flameMid: Int,
        val flameInner: Int,
        val coreWhite: Int,
        val ringGlow: Int
    )

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val path = Path()
    private val rect = RectF()

    fun drawVariant(canvas: Canvas, cx: Float, cy: Float, spriteSize: Float, variant: FireElementalVariant) {
        val p = paletteFor(variant)
        val s = spriteSize * 0.0092f
        val outlineW = (2.4f * s).coerceAtLeast(1.5f)

        canvas.save()
        canvas.translate(cx, cy)

        // 1. Spálený žeravý kruh na zemi
        rect.set(-44f * s, 30f * s, 44f * s, 48f * s)
        fillPaint.color = AndroidColor.argb(145, 22, 10, 8)
        canvas.drawOval(rect, fillPaint)
        drawProposalRadialGlow(canvas, glowPaint, 0f, 38f * s, 42f * s, withProposalAlpha(p.flameMid, 180))
        strokePaint.color = withProposalAlpha(p.ringGlow, 195)
        strokePaint.strokeWidth = 2.0f * s
        rect.set(-34f * s, 33f * s, 34f * s, 45f * s)
        canvas.drawOval(rect, strokePaint)

        // 2. Celková žiara
        drawProposalRadialGlow(canvas, glowPaint, 0f, -6f * s, 60f * s, withProposalAlpha(p.flameMid, 150))

        // Astrálny orbitujúci runový prstenec za Modrým Plameňom
        if (variant == FireElementalVariant.BLUE_ASTRAL_FLAME) {
            strokePaint.color = p.plateMid
            strokePaint.strokeWidth = 4.6f * s
            rect.set(-44f * s, -36f * s, 44f * s, 16f * s)
            canvas.drawOval(rect, strokePaint)
            strokePaint.color = p.flameInner
            strokePaint.strokeWidth = 1.8f * s
            canvas.drawOval(rect, strokePaint)
        }

        // 3. Vonkajšia silueta plameňov / dymu
        path.reset()
        path.moveTo(0f, 40f * s)
        path.quadTo(-20f * s, 26f * s, -16f * s, 8f * s)
        path.quadTo(-34f * s, -6f * s, -28f * s, -26f * s)
        path.lineTo(-18f * s, -18f * s)
        path.quadTo(-20f * s, -44f * s, -10f * s, -54f * s)
        path.lineTo(-4f * s, -36f * s)
        path.lineTo(3f * s, -58f * s)
        path.lineTo(10f * s, -38f * s)
        path.lineTo(20f * s, -50f * s)
        path.quadTo(28f * s, -26f * s, 28f * s, -14f * s)
        path.quadTo(32f * s, 4f * s, 14f * s, 14f * s)
        path.quadTo(18f * s, 28f * s, 0f, 40f * s)
        path.close()
        fillPaint.color = p.flameOuter
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // 4. Stredná vrstva plameňov
        path.reset()
        path.moveTo(0f, 34f * s)
        path.quadTo(-14f * s, 20f * s, -12f * s, 6f * s)
        path.quadTo(-24f * s, -8f * s, -18f * s, -24f * s)
        path.lineTo(-8f * s, -44f * s)
        path.lineTo(0f, -29f * s)
        path.lineTo(6f * s, -48f * s)
        path.lineTo(14f * s, -28f * s)
        path.quadTo(22f * s, -12f * s, 18f * s, 4f * s)
        path.quadTo(12f * s, 20f * s, 0f, 34f * s)
        path.close()
        fillPaint.color = p.flameMid
        canvas.drawPath(path, fillPaint)

        // 5. Vnútorné žeravé jadro
        path.reset()
        path.moveTo(0f, 22f * s)
        path.quadTo(-11f * s, 8f * s, -10f * s, -8f * s)
        path.quadTo(-6f * s, -26f * s, 2f * s, -34f * s)
        path.quadTo(11f * s, -20f * s, 10f * s, -4f * s)
        path.quadTo(8f * s, 10f * s, 0f, 22f * s)
        path.close()
        fillPaint.color = p.flameInner
        canvas.drawPath(path, fillPaint)

        drawProposalRadialGlow(canvas, glowPaint, 0f, -4f * s, 16f * s, p.coreWhite)
        fillPaint.color = p.coreWhite
        canvas.drawCircle(0f, -4f * s, 7.5f * s, fillPaint)

        // 6. Ruky podľa variantu (balvany pre Magma Titan, plamenné čepele pre Surtr, pazúry pre ostatných)
        when (variant) {
            FireElementalVariant.OBSIDIAN_MAGMA_TITAN -> {
                drawFlameArm(canvas, -24f * s, -10f * s, -46f * s, 4f * s, -1f, s, p, outlineW)
                drawFlameArm(canvas, 24f * s, -10f * s, 46f * s, 4f * s, 1f, s, p, outlineW)
                drawBasaltArmorPlate(canvas, -50f * s, 6f * s, 22f * s, 20f * s, -14f, p.plateDark, p.plateMid, p.flameMid, p.ink, outlineW)
                drawBasaltArmorPlate(canvas, 50f * s, 6f * s, 22f * s, 20f * s, 14f, p.plateDark, p.plateMid, p.flameMid, p.ink, outlineW)
            }
            FireElementalVariant.CRIMSON_SURTR_SPAWN -> {
                drawFlameBladeArm(canvas, -24f * s, -8f * s, -62f * s, 14f * s, s, p, outlineW)
                drawFlameBladeArm(canvas, 24f * s, -8f * s, 62f * s, 14f * s, s, p, outlineW)
            }
            else -> {
                drawFlameArm(canvas, -24f * s, -10f * s, -50f * s, 2f * s, -1f, s, p, outlineW)
                drawFlameArm(canvas, 24f * s, -10f * s, 50f * s, 2f * s, 1f, s, p, outlineW)
            }
        }

        // 7. Levitujúce čadičové pláty / kosti / uhlíky okolo tela
        val plateScale = if (variant == FireElementalVariant.OBSIDIAN_MAGMA_TITAN) 1.25f else 1.0f
        drawBasaltArmorPlate(canvas, -30f * s, -14f * s, 18f * s * plateScale, 15f * s * plateScale, -22f, p.plateDark, p.plateMid, p.flameMid, p.ink, outlineW)
        drawBasaltArmorPlate(canvas, 30f * s, -14f * s, 18f * s * plateScale, 15f * s * plateScale, 22f, p.plateDark, p.plateMid, p.flameMid, p.ink, outlineW)
        drawBasaltArmorPlate(canvas, -15f * s, 10f * s, 11f * s * plateScale, 9f * s * plateScale, 14f, p.plateDark, p.plateMid, p.flameMid, p.ink, outlineW * 0.85f)
        drawBasaltArmorPlate(canvas, 15f * s, 10f * s, 11f * s * plateScale, 9f * s * plateScale, -14f, p.plateDark, p.plateMid, p.flameMid, p.ink, outlineW * 0.85f)

        // 8. Tvár a koruna podľa variantu
        if (variant == FireElementalVariant.CRIMSON_SURTR_SPAWN || variant == FireElementalVariant.OBSIDIAN_MAGMA_TITAN) {
            // Ostnatá temná železná/sopečná koruna
            path.reset()
            path.moveTo(-12f * s, -26f * s)
            path.lineTo(-18f * s, -44f * s)
            path.lineTo(-5f * s, -32f * s)
            path.lineTo(0f, -46f * s)
            path.lineTo(5f * s, -32f * s)
            path.lineTo(18f * s, -44f * s)
            path.lineTo(12f * s, -26f * s)
            path.close()
            fillPaint.color = p.plateDark
            canvas.drawPath(path, fillPaint)
            strokePaint.color = p.ink
            strokePaint.strokeWidth = outlineW * 0.8f
            canvas.drawPath(path, strokePaint)
        }

        path.reset()
        path.moveTo(-11f * s, -24f * s)
        path.lineTo(0f, -31f * s)
        path.lineTo(11f * s, -24f * s)
        path.lineTo(9f * s, -13f * s)
        path.lineTo(0f, -9f * s)
        path.lineTo(-9f * s, -13f * s)
        path.close()
        fillPaint.color = if (variant == FireElementalVariant.HELHEIM_SOUL_PYRE) AndroidColor.parseColor("#DDD7C5") else p.plateDark
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawPath(path, strokePaint)

        // Oči
        fillPaint.color = if (variant == FireElementalVariant.HELHEIM_SOUL_PYRE) p.flameMid else p.coreWhite
        path.reset()
        path.moveTo(-8f * s, -23f * s)
        path.lineTo(-2f * s, -20f * s)
        path.lineTo(-7f * s, -18f * s)
        path.close()
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(8f * s, -23f * s)
        path.lineTo(2f * s, -20f * s)
        path.lineTo(7f * s, -18f * s)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Ústna štrbina / zuby lebky
        strokePaint.color = if (variant == FireElementalVariant.HELHEIM_SOUL_PYRE) p.ink else p.flameInner
        strokePaint.strokeWidth = 2.0f * s
        canvas.drawLine(-5f * s, -13.5f * s, 0f, -12f * s, strokePaint)
        canvas.drawLine(0f, -12f * s, 5f * s, -13.5f * s, strokePaint)

        // 9. Stúpajúce iskry
        val sparkCoords = floatArrayOf(
            -42f, -32f, 3.2f,
            40f, -35f, 2.8f,
            -26f, -46f, 2.4f,
            28f, -42f, 3.0f,
            -38f, 22f, 2.5f,
            39f, 18f, 2.6f,
            -4f, -61f, 2.2f
        )
        var i = 0
        while (i < sparkCoords.size) {
            val sx = sparkCoords[i] * s
            val sy = sparkCoords[i + 1] * s
            val sr = sparkCoords[i + 2] * s
            fillPaint.color = if (i % 2 == 0) p.flameInner else p.coreWhite
            canvas.drawCircle(sx, sy, sr, fillPaint)
            i += 3
        }

        canvas.restore()
    }

    private fun drawFlameArm(
        canvas: Canvas,
        x0: Float, y0: Float,
        x1: Float, y1: Float,
        side: Float,
        s: Float,
        p: ElementalPalette,
        outlineW: Float
    ) {
        path.reset()
        path.moveTo(x0, y0 - 6f * s)
        path.quadTo((x0 + x1) * 0.5f, y0 - 10f * s, x1, y1 - 6f * s)
        path.lineTo(x1 + side * 12f * s, y1 - 2f * s)
        path.lineTo(x1 + side * 4f * s, y1 + 3f * s)
        path.lineTo(x1 + side * 11f * s, y1 + 9f * s)
        path.lineTo(x1 - side * 2f * s, y1 + 9f * s)
        path.quadTo((x0 + x1) * 0.5f, y0 + 12f * s, x0, y0 + 8f * s)
        path.close()
        fillPaint.color = p.flameOuter
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawPath(path, strokePaint)

        strokePaint.color = p.flameMid
        strokePaint.strokeWidth = 5.5f * s
        canvas.drawLine(x0, y0, x1, y1 + 1f * s, strokePaint)
        strokePaint.color = p.flameInner
        strokePaint.strokeWidth = 2.4f * s
        canvas.drawLine(x0 + side * 3f * s, y0, x1 + side * 3f * s, y1 + 1f * s, strokePaint)
    }

    private fun drawFlameBladeArm(
        canvas: Canvas,
        x0: Float, y0: Float,
        x1: Float, y1: Float,
        s: Float,
        p: ElementalPalette,
        outlineW: Float
    ) {
        path.reset()
        path.moveTo(x0, y0 - 6f * s)
        path.quadTo((x0 + x1) * 0.55f, y0 - 12f * s, x1, y1)
        path.quadTo((x0 + x1) * 0.45f, y1 + 8f * s, x0, y0 + 8f * s)
        path.close()
        fillPaint.color = p.flameOuter
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawPath(path, strokePaint)

        strokePaint.color = p.flameInner
        strokePaint.strokeWidth = 3.0f * s
        canvas.drawLine(x0, y0, x1, y1, strokePaint)
    }

    private fun drawBasaltArmorPlate(
        canvas: Canvas,
        cx: Float, cy: Float,
        w: Float, h: Float,
        rotDeg: Float,
        dark: Int, mid: Int,
        lavaColor: Int, ink: Int,
        outlineW: Float
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(rotDeg)
        val hw = w * 0.5f
        val hh = h * 0.5f

        path.reset()
        path.moveTo(-hw * 0.8f, -hh)
        path.lineTo(hw, -hh * 0.4f)
        path.lineTo(hw * 0.7f, hh)
        path.lineTo(-hw * 0.9f, hh * 0.6f)
        path.close()
        fillPaint.color = dark
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(-hw * 0.8f, -hh)
        path.lineTo(hw, -hh * 0.4f)
        path.lineTo(0f, 0f)
        path.close()
        fillPaint.color = mid
        canvas.drawPath(path, fillPaint)

        strokePaint.color = lavaColor
        strokePaint.strokeWidth = outlineW * 0.75f
        canvas.drawLine(-hw * 0.4f, -hh * 0.3f, hw * 0.45f, hh * 0.35f, strokePaint)

        path.reset()
        path.moveTo(-hw * 0.8f, -hh)
        path.lineTo(hw, -hh * 0.4f)
        path.lineTo(hw * 0.7f, hh)
        path.lineTo(-hw * 0.9f, hh * 0.6f)
        path.close()
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)
        canvas.restore()
    }

    private fun paletteFor(variant: FireElementalVariant): ElementalPalette = when (variant) {
        FireElementalVariant.CLASSIC_MUSPEL -> ElementalPalette(
            ink = AndroidColor.parseColor("#180A07"),
            plateDark = AndroidColor.parseColor("#1A0F0D"),
            plateMid = AndroidColor.parseColor("#3F1D17"),
            flameOuter = AndroidColor.parseColor("#B91C1C"),
            flameMid = AndroidColor.parseColor("#FF5714"),
            flameInner = AndroidColor.parseColor("#FACC15"),
            coreWhite = AndroidColor.parseColor("#FFFBEB"),
            ringGlow = AndroidColor.parseColor("#FACC15")
        )
        FireElementalVariant.OBSIDIAN_MAGMA_TITAN -> ElementalPalette(
            ink = AndroidColor.parseColor("#120908"),
            plateDark = AndroidColor.parseColor("#170E0D"),
            plateMid = AndroidColor.parseColor("#38201D"),
            flameOuter = AndroidColor.parseColor("#9A3412"),
            flameMid = AndroidColor.parseColor("#EA580C"),
            flameInner = AndroidColor.parseColor("#FDE047"),
            coreWhite = AndroidColor.parseColor("#FEF9C3"),
            ringGlow = AndroidColor.parseColor("#FB923C")
        )
        FireElementalVariant.BLUE_ASTRAL_FLAME -> ElementalPalette(
            ink = AndroidColor.parseColor("#081121"),
            plateDark = AndroidColor.parseColor("#13223D"),
            plateMid = AndroidColor.parseColor("#2B4978"),
            flameOuter = AndroidColor.parseColor("#1D4ED8"),
            flameMid = AndroidColor.parseColor("#38BDF8"),
            flameInner = AndroidColor.parseColor("#BAE6FD"),
            coreWhite = AndroidColor.parseColor("#FFFFFF"),
            ringGlow = AndroidColor.parseColor("#7DD3FC")
        )
        FireElementalVariant.HELHEIM_SOUL_PYRE -> ElementalPalette(
            ink = AndroidColor.parseColor("#08140D"),
            plateDark = AndroidColor.parseColor("#6E6A5E"),
            plateMid = AndroidColor.parseColor("#C7C0AE"),
            flameOuter = AndroidColor.parseColor("#15803D"),
            flameMid = AndroidColor.parseColor("#22C55E"),
            flameInner = AndroidColor.parseColor("#BBF7D0"),
            coreWhite = AndroidColor.parseColor("#F0FDF4"),
            ringGlow = AndroidColor.parseColor("#4ADE80")
        )
        FireElementalVariant.CRIMSON_SURTR_SPAWN -> ElementalPalette(
            ink = AndroidColor.parseColor("#140608"),
            plateDark = AndroidColor.parseColor("#1C0B0E"),
            plateMid = AndroidColor.parseColor("#47171F"),
            flameOuter = AndroidColor.parseColor("#7F1D1D"),
            flameMid = AndroidColor.parseColor("#EF4444"),
            flameInner = AndroidColor.parseColor("#FCA5A5"),
            coreWhite = AndroidColor.parseColor("#FEF08A"),
            ringGlow = AndroidColor.parseColor("#EF4444")
        )
        FireElementalVariant.ASHEN_SMOLDER_WRAITH -> ElementalPalette(
            ink = AndroidColor.parseColor("#0E0D0D"),
            plateDark = AndroidColor.parseColor("#242020"),
            plateMid = AndroidColor.parseColor("#57504F"),
            flameOuter = AndroidColor.parseColor("#3B3534"),
            flameMid = AndroidColor.parseColor("#78716C"),
            flameInner = AndroidColor.parseColor("#F97316"),
            coreWhite = AndroidColor.parseColor("#FEF08A"),
            ringGlow = AndroidColor.parseColor("#F97316")
        )
    }
}
