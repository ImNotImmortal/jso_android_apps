package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

enum class RunestoneConstructVariant {
    CLASSIC_RUNESTONE,
    GLACIER_MONOLITH,
    OBSIDIAN_MAGMA,
    CRYPT_MENHIR,
    FOREST_DOLMEN,
    ASGARD_GILDED
}

private val runestoneSpecs = listOf(
    ProposalVariantCardSpec(
        variant = RunestoneConstructVariant.CLASSIC_RUNESTONE,
        title = "1. RUNOVÝ GOLEM (Classic Runestone Construct)",
        subtitle = "Levitujúce machové žulové bloky spojené modrým runovým jadrom a vyrytými runami",
        swatches = listOf(0xFF26292E, 0xFF525861, 0xFF4A6B3F, 0xFF3B82F6, 0xFF93C5FD),
        accentBorder = Color(0xFF3B82F6)
    ),
    ProposalVariantCardSpec(
        variant = RunestoneConstructVariant.GLACIER_MONOLITH,
        title = "2. ĽADOVCOVÝ MONOLIT (Jotunheim Glacier Golem)",
        subtitle = "Ostré kryštalické ľadové bloky, hrotnaté ramená, ľadová koruna a mrazivé jadro",
        swatches = listOf(0xFF13263A, 0xFF3B6D96, 0xFFA8D8EA, 0xFFE0FBFC),
        accentBorder = Color(0xFF7DD3FC)
    ),
    ProposalVariantCardSpec(
        variant = RunestoneConstructVariant.OBSIDIAN_MAGMA,
        title = "3. MAGMOVÝ KOLOS (Muspel Obsidian Construct)",
        subtitle = "Čierne obsidiánové kvádre s lávovými prasklinami, rohatý monolit a žeravé jadro",
        swatches = listOf(0xFF170E0D, 0xFF36201D, 0xFFEA580C, 0xFFFDE047),
        accentBorder = Color(0xFFEA580C)
    ),
    ProposalVariantCardSpec(
        variant = RunestoneConstructVariant.CRYPT_MENHIR,
        title = "4. HROBOVÝ MENHIR (Helheim Crypt Sentinel)",
        subtitle = "Zvetraný náhrobný menhir omotaný železnými reťazami s tyrkysovým jadrom duší",
        swatches = listOf(0xFF141C1E, 0xFF334548, 0xFF78716C, 0xFF2DD4BF),
        accentBorder = Color(0xFF2DD4BF)
    ),
    ProposalVariantCardSpec(
        variant = RunestoneConstructVariant.FOREST_DOLMEN,
        title = "5. LESNÝ DOLMEN (Yggdrasil Root-Golem)",
        subtitle = "Prastaré menhiry zviazané koreňmi Yggdrasilu, machová koruna a smaragdové runy",
        swatches = listOf(0xFF1B2418, 0xFF4D5944, 0xFF6B4C35, 0xFFA3E635),
        accentBorder = Color(0xFF84CC16)
    ),
    ProposalVariantCardSpec(
        variant = RunestoneConstructVariant.ASGARD_GILDED,
        title = "6. STRÁŽCA ASGARDU (Asgardian Gilded Construct)",
        subtitle = "Tmavý mramor so zlatým kovaním, korunovaný monolit a fialovo-zlaté jadro Bifrostu",
        swatches = listOf(0xFF1B1829, 0xFF474066, 0xFFD9A13B, 0xFFFDE68A, 0xFFC084FC),
        accentBorder = Color(0xFFD9A13B)
    )
)

@Preview(name = "Runový Golem - Prehľad 6 modelov", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 920, heightDp = 820)
@Composable
fun RunestoneConstructAllProposalsPreview() {
    val renderer = RunestoneConstructProposalsRenderer()
    ProposalSixGridScreen(
        headerTitle = "RUNOVÝ GOLEM / RUNESTONE CONSTRUCT — 6 VIZUÁLNYCH MODELOV",
        cards = runestoneSpecs
    ) { canvas, cx, cy, size, variant ->
        renderer.drawVariant(canvas, cx, cy, size, variant)
    }
}

@Preview(name = "Golem 1 - Klasik", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneVariant1Preview() = ProposalSingleScreen(runestoneSpecs[0], RunestoneConstructProposalsRenderer()::drawVariant)

@Preview(name = "Golem 2 - Ľadovcový Monolit", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneVariant2Preview() = ProposalSingleScreen(runestoneSpecs[1], RunestoneConstructProposalsRenderer()::drawVariant)

@Preview(name = "Golem 3 - Magmový Kolos", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneVariant3Preview() = ProposalSingleScreen(runestoneSpecs[2], RunestoneConstructProposalsRenderer()::drawVariant)

@Preview(name = "Golem 4 - Hrobový Menhir", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneVariant4Preview() = ProposalSingleScreen(runestoneSpecs[3], RunestoneConstructProposalsRenderer()::drawVariant)

@Preview(name = "Golem 5 - Lesný Dolmen", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneVariant5Preview() = ProposalSingleScreen(runestoneSpecs[4], RunestoneConstructProposalsRenderer()::drawVariant)

@Preview(name = "Golem 6 - Strážca Asgardu", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneVariant6Preview() = ProposalSingleScreen(runestoneSpecs[5], RunestoneConstructProposalsRenderer()::drawVariant)

class RunestoneConstructProposalsRenderer {

    private data class GolemPalette(
        val ink: Int,
        val stoneDark: Int,
        val stoneMid: Int,
        val stoneLight: Int,
        val runeMain: Int,
        val runeBright: Int,
        val runeWhite: Int,
        val trimColor: Int,
        val trimLight: Int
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

    fun drawVariant(canvas: Canvas, cx: Float, cy: Float, spriteSize: Float, variant: RunestoneConstructVariant) {
        val p = paletteFor(variant)
        val s = spriteSize * 0.0092f
        val outlineW = (2.4f * s).coerceAtLeast(1.5f)

        canvas.save()
        canvas.translate(cx, cy)

        // 1. Tieň + žiariaci runový magický kruh na zemi
        rect.set(-48f * s, 32f * s, 48f * s, 50f * s)
        canvas.drawOval(rect, shadowPaint)
        strokePaint.color = withProposalAlpha(p.runeMain, 175)
        strokePaint.strokeWidth = 2.4f * s
        rect.set(-46f * s, 33f * s, 46f * s, 49f * s)
        canvas.drawOval(rect, strokePaint)
        drawProposalRadialGlow(canvas, glowPaint, 0f, 39f * s, 42f * s, withProposalAlpha(p.runeMain, 100))

        // 2. Energetické väzby / korene držiace kamenné bloky pokope
        drawProposalRadialGlow(canvas, glowPaint, 0f, -2f * s, 38f * s, withProposalAlpha(p.runeMain, 195))
        strokePaint.color = if (variant == RunestoneConstructVariant.FOREST_DOLMEN) p.trimColor else p.runeMain
        strokePaint.strokeWidth = 5.4f * s
        canvas.drawLine(-34f * s, -8f * s, 34f * s, -8f * s, strokePaint)
        canvas.drawLine(0f, -34f * s, 0f, 24f * s, strokePaint)
        canvas.drawLine(-16f * s, 14f * s, -18f * s, 32f * s, strokePaint)
        canvas.drawLine(16f * s, 14f * s, 18f * s, 32f * s, strokePaint)
        strokePaint.color = p.runeBright
        strokePaint.strokeWidth = 2.2f * s
        canvas.drawLine(-34f * s, -8f * s, 34f * s, -8f * s, strokePaint)
        canvas.drawLine(0f, -34f * s, 0f, 24f * s, strokePaint)

        // 3. Levitujúce kamenné nohy
        drawStoneSlab(canvas, -22f * s, 26f * s, 16f * s, 22f * s, -6f, p, outlineW)
        drawStoneSlab(canvas, 22f * s, 26f * s, 16f * s, 22f * s, 6f, p, outlineW)

        // 4. Masívny hlavný trup
        path.reset()
        path.moveTo(-26f * s, -22f * s)
        path.lineTo(26f * s, -22f * s)
        path.lineTo(31f * s, -4f * s)
        path.lineTo(20f * s, 18f * s)
        path.lineTo(-20f * s, 18f * s)
        path.lineTo(-31f * s, -4f * s)
        path.close()
        fillPaint.color = p.stoneMid
        canvas.drawPath(path, fillPaint)

        // Horná svetlá fazeta
        path.reset()
        path.moveTo(-26f * s, -22f * s)
        path.lineTo(26f * s, -22f * s)
        path.lineTo(18f * s, -12f * s)
        path.lineTo(-18f * s, -12f * s)
        path.close()
        fillPaint.color = p.stoneLight
        canvas.drawPath(path, fillPaint)

        // Spodná tmavá fazeta
        path.reset()
        path.moveTo(-20f * s, 18f * s)
        path.lineTo(20f * s, 18f * s)
        path.lineTo(28f * s, 1f * s)
        path.lineTo(14f * s, 9f * s)
        path.lineTo(-14f * s, 9f * s)
        path.lineTo(-28f * s, 1f * s)
        path.close()
        fillPaint.color = p.stoneDark
        canvas.drawPath(path, fillPaint)

        // Špeciálna dekorácia trupu podľa variantu
        when (variant) {
            RunestoneConstructVariant.CLASSIC_RUNESTONE -> {
                drawMossPatch(canvas, -19f * s, -21f * s, 11f * s, 5.5f * s, p.trimColor, p.trimLight, p.ink, outlineW * 0.55f)
                drawMossPatch(canvas, 17f * s, -19f * s, 9.5f * s, 5f * s, p.trimColor, p.trimLight, p.ink, outlineW * 0.55f)
            }
            RunestoneConstructVariant.FOREST_DOLMEN -> {
                drawMossPatch(canvas, -16f * s, -22f * s, 14f * s, 6.5f * s, AndroidColor.parseColor("#2D4F24"), AndroidColor.parseColor("#5C8C3E"), p.ink, outlineW * 0.55f)
                drawMossPatch(canvas, 15f * s, -21f * s, 12f * s, 6.0f * s, AndroidColor.parseColor("#2D4F24"), AndroidColor.parseColor("#5C8C3E"), p.ink, outlineW * 0.55f)
                strokePaint.color = p.trimColor
                strokePaint.strokeWidth = 3.6f * s
                canvas.drawLine(-24f * s, -14f * s, 16f * s, 14f * s, strokePaint)
                canvas.drawLine(22f * s, -10f * s, -14f * s, 12f * s, strokePaint)
            }
            RunestoneConstructVariant.OBSIDIAN_MAGMA -> {
                strokePaint.color = p.runeMain
                strokePaint.strokeWidth = 2.6f * s
                canvas.drawLine(-24f * s, -14f * s, -8f * s, -4f * s, strokePaint)
                canvas.drawLine(25f * s, -10f * s, 9f * s, 0f, strokePaint)
                canvas.drawLine(-16f * s, 12f * s, -4f * s, 5f * s, strokePaint)
                canvas.drawLine(16f * s, 13f * s, 5f * s, 6f * s, strokePaint)
            }
            RunestoneConstructVariant.CRYPT_MENHIR -> {
                // Hrdzavá železná reťaz cez hruď
                strokePaint.color = p.ink
                strokePaint.strokeWidth = 5.4f * s
                canvas.drawLine(-27f * s, -15f * s, 23f * s, 12f * s, strokePaint)
                strokePaint.color = p.trimColor
                strokePaint.strokeWidth = 3.0f * s
                canvas.drawLine(-27f * s, -15f * s, 23f * s, 12f * s, strokePaint)
            }
            RunestoneConstructVariant.ASGARD_GILDED -> {
                // Zlaté kovanie pozdĺž okrajov trupu
                strokePaint.color = p.trimColor
                strokePaint.strokeWidth = 3.6f * s
                canvas.drawLine(-24f * s, -20f * s, 24f * s, -20f * s, strokePaint)
                canvas.drawLine(-18f * s, 16f * s, 18f * s, 16f * s, strokePaint)
            }
            RunestoneConstructVariant.GLACIER_MONOLITH -> {
                // Kryštálové ľadové hroty na chrbte
                drawSpike(canvas, -22f * s, -22f * s, -26f, 16f * s, p.stoneLight, p.ink, outlineW * 0.7f)
                drawSpike(canvas, 22f * s, -22f * s, 26f, 16f * s, p.stoneLight, p.ink, outlineW * 0.7f)
            }
        }

        // Kontúra trupu
        path.reset()
        path.moveTo(-26f * s, -22f * s)
        path.lineTo(26f * s, -22f * s)
        path.lineTo(31f * s, -4f * s)
        path.lineTo(20f * s, 18f * s)
        path.lineTo(-20f * s, 18f * s)
        path.lineTo(-31f * s, -4f * s)
        path.close()
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // Žiariace centrálne runové jadro
        drawProposalRadialGlow(canvas, glowPaint, 0f, -2f * s, 18f * s, withProposalAlpha(p.runeMain, 235))
        path.reset()
        path.moveTo(0f, -13f * s)
        path.lineTo(9f * s, -2f * s)
        path.lineTo(0f, 10f * s)
        path.lineTo(-9f * s, -2f * s)
        path.close()
        fillPaint.color = p.runeMain
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW * 0.7f
        canvas.drawPath(path, strokePaint)

        path.reset()
        path.moveTo(0f, -8.5f * s)
        path.lineTo(5f * s, -2f * s)
        path.lineTo(0f, 5.5f * s)
        path.lineTo(-5f * s, -2f * s)
        path.close()
        fillPaint.color = p.runeWhite
        canvas.drawPath(path, fillPaint)

        // Staroseverské runy po stranách
        strokePaint.color = p.runeBright
        strokePaint.strokeWidth = 2.0f * s
        canvas.drawLine(-19f * s, -9f * s, -19f * s, 6f * s, strokePaint)
        canvas.drawLine(-19f * s, -3f * s, -24f * s, -9f * s, strokePaint)
        canvas.drawLine(-19f * s, -3f * s, -14f * s, -9f * s, strokePaint)
        canvas.drawLine(18f * s, -9f * s, 18f * s, 6f * s, strokePaint)
        canvas.drawLine(18f * s, -9f * s, 24f * s, -5f * s, strokePaint)
        canvas.drawLine(18f * s, -2f * s, 24f * s, 2f * s, strokePaint)

        // 5. Levitujúca hlava (monolit) + koruna/rohy podľa variantu
        drawStoneSlab(canvas, 0f, -35f * s, 24f * s, 18f * s, 0f, p, outlineW)
        when (variant) {
            RunestoneConstructVariant.CLASSIC_RUNESTONE -> {
                drawMossPatch(canvas, -6f * s, -44f * s, 8f * s, 4f * s, p.trimColor, p.trimLight, p.ink, outlineW * 0.5f)
            }
            RunestoneConstructVariant.GLACIER_MONOLITH -> {
                drawSpike(canvas, 0f, -43f * s, 0f, 15f * s, p.runeWhite, p.ink, outlineW * 0.7f)
                drawSpike(canvas, -8f * s, -42f * s, -22f, 11f * s, p.stoneLight, p.ink, outlineW * 0.65f)
                drawSpike(canvas, 8f * s, -42f * s, 22f, 11f * s, p.stoneLight, p.ink, outlineW * 0.65f)
            }
            RunestoneConstructVariant.OBSIDIAN_MAGMA -> {
                drawSpike(canvas, -11f * s, -42f * s, -32f, 15f * s, p.stoneDark, p.ink, outlineW * 0.75f)
                drawSpike(canvas, 11f * s, -42f * s, 32f, 15f * s, p.stoneDark, p.ink, outlineW * 0.75f)
            }
            RunestoneConstructVariant.FOREST_DOLMEN -> {
                drawMossPatch(canvas, 0f, -44f * s, 13f * s, 5.5f * s, AndroidColor.parseColor("#2D4F24"), AndroidColor.parseColor("#65A30D"), p.ink, outlineW * 0.55f)
            }
            RunestoneConstructVariant.ASGARD_GILDED -> {
                path.reset()
                path.moveTo(-11f * s, -42f * s)
                path.lineTo(-14f * s, -52f * s)
                path.lineTo(-4f * s, -45f * s)
                path.lineTo(0f, -55f * s)
                path.lineTo(4f * s, -45f * s)
                path.lineTo(14f * s, -52f * s)
                path.lineTo(11f * s, -42f * s)
                path.close()
                fillPaint.color = p.trimColor
                canvas.drawPath(path, fillPaint)
                strokePaint.color = p.ink
                strokePaint.strokeWidth = outlineW * 0.75f
                canvas.drawPath(path, strokePaint)
            }
            RunestoneConstructVariant.CRYPT_MENHIR -> {
                // Špicatý vrchol náhrobného kameňa
                path.reset()
                path.moveTo(-11f * s, -43f * s)
                path.lineTo(0f, -53f * s)
                path.lineTo(11f * s, -43f * s)
                path.close()
                fillPaint.color = p.stoneLight
                canvas.drawPath(path, fillPaint)
                strokePaint.color = p.ink
                strokePaint.strokeWidth = outlineW * 0.8f
                canvas.drawPath(path, strokePaint)
            }
        }

        // Očný priezor
        drawProposalRadialGlow(canvas, glowPaint, 0f, -34f * s, 13f * s, withProposalAlpha(p.runeBright, 225))
        strokePaint.color = p.runeBright
        strokePaint.strokeWidth = 3.2f * s
        canvas.drawLine(-7f * s, -34f * s, 7f * s, -34f * s, strokePaint)
        fillPaint.color = p.runeWhite
        canvas.drawCircle(-4f * s, -34f * s, 1.8f * s, fillPaint)
        canvas.drawCircle(4f * s, -34f * s, 1.8f * s, fillPaint)

        // 6. Vznášajúce sa ramená a obrovské kamenné päste
        drawStoneSlab(canvas, -42f * s, -15f * s, 18f * s, 18f * s, -16f, p, outlineW)
        drawStoneSlab(canvas, 42f * s, -15f * s, 18f * s, 18f * s, 16f, p, outlineW)
        if (variant == RunestoneConstructVariant.GLACIER_MONOLITH) {
            drawSpike(canvas, -45f * s, -22f * s, -35f, 15f * s, p.runeWhite, p.ink, outlineW * 0.7f)
            drawSpike(canvas, 45f * s, -22f * s, 35f, 15f * s, p.runeWhite, p.ink, outlineW * 0.7f)
        } else if (variant == RunestoneConstructVariant.CLASSIC_RUNESTONE || variant == RunestoneConstructVariant.FOREST_DOLMEN) {
            drawMossPatch(canvas, -44f * s, -23f * s, 7.5f * s, 4f * s, AndroidColor.parseColor("#35522B"), AndroidColor.parseColor("#5A8245"), p.ink, outlineW * 0.5f)
        }

        drawStoneSlab(canvas, -47f * s, 10f * s, 21f * s, 24f * s, 8f, p, outlineW)
        drawStoneSlab(canvas, 47f * s, 10f * s, 21f * s, 24f * s, -8f, p, outlineW)
        strokePaint.color = p.runeBright
        strokePaint.strokeWidth = 2.0f * s
        canvas.drawLine(-47f * s, 3f * s, -47f * s, 17f * s, strokePaint)
        canvas.drawLine(47f * s, 3f * s, 47f * s, 17f * s, strokePaint)

        // 7. Orbitujúce kamenné úlomky
        drawStoneSlab(canvas, -28f * s, -40f * s, 8f * s, 7f * s, -28f, p, outlineW * 0.7f)
        drawStoneSlab(canvas, 30f * s, -38f * s, 7.5f * s, 6.5f * s, 32f, p, outlineW * 0.7f)
        drawStoneSlab(canvas, 34f * s, 32f * s, 7f * s, 6f * s, -20f, p, outlineW * 0.7f)

        canvas.restore()
    }

    private fun drawSpike(canvas: Canvas, x: Float, y: Float, rotDeg: Float, len: Float, color: Int, ink: Int, outlineW: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(rotDeg)
        path.reset()
        path.moveTo(-len * 0.30f, 0f)
        path.lineTo(0f, -len)
        path.lineTo(len * 0.30f, 0f)
        path.close()
        fillPaint.color = color
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)
        canvas.restore()
    }

    private fun drawStoneSlab(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
        rotDeg: Float,
        p: GolemPalette,
        outlineW: Float
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(rotDeg)
        val hw = w * 0.5f
        val hh = h * 0.5f

        path.reset()
        path.moveTo(-hw * 0.78f, -hh)
        path.lineTo(hw * 0.85f, -hh * 0.92f)
        path.lineTo(hw, hh * 0.25f)
        path.lineTo(hw * 0.72f, hh)
        path.lineTo(-hw * 0.82f, hh * 0.90f)
        path.lineTo(-hw, -hh * 0.15f)
        path.close()
        fillPaint.color = p.stoneMid
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(-hw * 0.78f, -hh)
        path.lineTo(hw * 0.85f, -hh * 0.92f)
        path.lineTo(hw * 0.55f, -hh * 0.42f)
        path.lineTo(-hw * 0.65f, -hh * 0.48f)
        path.close()
        fillPaint.color = p.stoneLight
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(-hw * 0.82f, hh * 0.90f)
        path.lineTo(hw * 0.72f, hh)
        path.lineTo(hw, hh * 0.25f)
        path.lineTo(hw * 0.45f, hh * 0.50f)
        path.lineTo(-hw * 0.55f, hh * 0.42f)
        path.close()
        fillPaint.color = p.stoneDark
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(-hw * 0.78f, -hh)
        path.lineTo(hw * 0.85f, -hh * 0.92f)
        path.lineTo(hw, hh * 0.25f)
        path.lineTo(hw * 0.72f, hh)
        path.lineTo(-hw * 0.82f, hh * 0.90f)
        path.lineTo(-hw, -hh * 0.15f)
        path.close()
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)
        canvas.restore()
    }

    private fun drawMossPatch(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        dark: Int,
        light: Int,
        ink: Int,
        outlineW: Float
    ) {
        rect.set(cx - rx, cy - ry, cx + rx, cy + ry)
        fillPaint.color = dark
        canvas.drawOval(rect, fillPaint)
        rect.set(cx - rx * 0.75f, cy - ry * 0.85f, cx + rx * 0.55f, cy + ry * 0.35f)
        fillPaint.color = light
        canvas.drawOval(rect, fillPaint)
        rect.set(cx - rx, cy - ry, cx + rx, cy + ry)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawOval(rect, strokePaint)
    }

    private fun paletteFor(variant: RunestoneConstructVariant): GolemPalette = when (variant) {
        RunestoneConstructVariant.CLASSIC_RUNESTONE -> GolemPalette(
            ink = AndroidColor.parseColor("#101318"),
            stoneDark = AndroidColor.parseColor("#26292E"),
            stoneMid = AndroidColor.parseColor("#525861"),
            stoneLight = AndroidColor.parseColor("#7D8590"),
            runeMain = AndroidColor.parseColor("#3B82F6"),
            runeBright = AndroidColor.parseColor("#93C5FD"),
            runeWhite = AndroidColor.parseColor("#EFF6FF"),
            trimColor = AndroidColor.parseColor("#35522B"),
            trimLight = AndroidColor.parseColor("#5A8245")
        )
        RunestoneConstructVariant.GLACIER_MONOLITH -> GolemPalette(
            ink = AndroidColor.parseColor("#0C1926"),
            stoneDark = AndroidColor.parseColor("#1E3C59"),
            stoneMid = AndroidColor.parseColor("#477FA8"),
            stoneLight = AndroidColor.parseColor("#A8D8EA"),
            runeMain = AndroidColor.parseColor("#38BDF8"),
            runeBright = AndroidColor.parseColor("#BAE6FD"),
            runeWhite = AndroidColor.parseColor("#F0F9FF"),
            trimColor = AndroidColor.parseColor("#7DD3FC"),
            trimLight = AndroidColor.parseColor("#E0FBFC")
        )
        RunestoneConstructVariant.OBSIDIAN_MAGMA -> GolemPalette(
            ink = AndroidColor.parseColor("#0D0707"),
            stoneDark = AndroidColor.parseColor("#1A100F"),
            stoneMid = AndroidColor.parseColor("#382320"),
            stoneLight = AndroidColor.parseColor("#5E3D37"),
            runeMain = AndroidColor.parseColor("#EA580C"),
            runeBright = AndroidColor.parseColor("#FB923C"),
            runeWhite = AndroidColor.parseColor("#FEF08A"),
            trimColor = AndroidColor.parseColor("#B91C1C"),
            trimLight = AndroidColor.parseColor("#F97316")
        )
        RunestoneConstructVariant.CRYPT_MENHIR -> GolemPalette(
            ink = AndroidColor.parseColor("#0B1113"),
            stoneDark = AndroidColor.parseColor("#1C272B"),
            stoneMid = AndroidColor.parseColor("#3B4D52"),
            stoneLight = AndroidColor.parseColor("#657A80"),
            runeMain = AndroidColor.parseColor("#14B8A6"),
            runeBright = AndroidColor.parseColor("#5EEAD4"),
            runeWhite = AndroidColor.parseColor("#F0FDFA"),
            trimColor = AndroidColor.parseColor("#78716C"),
            trimLight = AndroidColor.parseColor("#A8A29E")
        )
        RunestoneConstructVariant.FOREST_DOLMEN -> GolemPalette(
            ink = AndroidColor.parseColor("#0E140D"),
            stoneDark = AndroidColor.parseColor("#2A3327"),
            stoneMid = AndroidColor.parseColor("#525E4C"),
            stoneLight = AndroidColor.parseColor("#7D8A74"),
            runeMain = AndroidColor.parseColor("#65A30D"),
            runeBright = AndroidColor.parseColor("#A3E635"),
            runeWhite = AndroidColor.parseColor("#F7FEE7"),
            trimColor = AndroidColor.parseColor("#6B4C35"),
            trimLight = AndroidColor.parseColor("#9C7354")
        )
        RunestoneConstructVariant.ASGARD_GILDED -> GolemPalette(
            ink = AndroidColor.parseColor("#0E0C17"),
            stoneDark = AndroidColor.parseColor("#231F36"),
            stoneMid = AndroidColor.parseColor("#474066"),
            stoneLight = AndroidColor.parseColor("#766D9E"),
            runeMain = AndroidColor.parseColor("#A855F7"),
            runeBright = AndroidColor.parseColor("#E9D5FF"),
            runeWhite = AndroidColor.parseColor("#FFFBEB"),
            trimColor = AndroidColor.parseColor("#D9A13B"),
            trimLight = AndroidColor.parseColor("#FDE68A")
        )
    }
}
