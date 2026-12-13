package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

enum class IronTuskBoarBossVariant {
    DREAD_IRON_TUSK,
    JUGGERNAUT_WAR_BOAR,
    GLACIER_TUSK_TITAN,
    MYTHIC_GULLINBURSTI_PRIME,
    MUSPEL_INFERNO_BOAR,
    HELHEIM_DREAD_BOAR
}

private val boarBossSpecs = listOf(
    ProposalVariantCardSpec(
        variant = IronTuskBoarBossVariant.DREAD_IRON_TUSK,
        title = "B1. KRÁĽ DIVIAKOV (Dread Iron-Tusk)",
        subtitle = "Štvorica obrovských zakrvavených klov v železných obručiach, zlomené kopije a zúrivý nájazd",
        swatches = listOf(0xFF1A1411, 0xFF4A382E, 0xFFE5D9C3, 0xFFC92A2A),
        accentBorder = Color(0xFFE5D9C3)
    ),
    ProposalVariantCardSpec(
        variant = IronTuskBoarBossVariant.JUGGERNAUT_WAR_BOAR,
        title = "B2. ŽELEZNÝ VOJNOVÝ DIVIAK (Juggernaut)",
        subtitle = "Ťažké nitované baranidlo na čele, oceľové plátovanie bokov, okované kly a karmínový prapor",
        swatches = listOf(0xFF15181E, 0xFF3E3530, 0xFF64748B, 0xFFD97706, 0xFFDC2626),
        accentBorder = Color(0xFF94A3B8)
    ),
    ProposalVariantCardSpec(
        variant = IronTuskBoarBossVariant.GLACIER_TUSK_TITAN,
        title = "B3. MRAZIVÝ TITÁN TUNDRY (Glacier Titan)",
        subtitle = "Vysoké ľadové kryštály pozdĺž chrbtice, obrovské cencúľové kly a mrazivá rázová aura",
        swatches = listOf(0xFF152436, 0xFF527394, 0xFFE0F2FE, 0xFF38BDF8),
        accentBorder = Color(0xFF7DD3FC)
    ),
    ProposalVariantCardSpec(
        variant = IronTuskBoarBossVariant.MYTHIC_GULLINBURSTI_PRIME,
        title = "B4. ZLATÝ CISÁR GULLINBURSTI (Mythic Prime)",
        subtitle = "Žiariaca zlatá koruna a štetinatý hrebeň, trpasličie runové brnenie a slnečná svätožiara",
        swatches = listOf(0xFF24170B, 0xFF6E4719, 0xFFEAB308, 0xFFFEF08A),
        accentBorder = Color(0xFFEAB308)
    ),
    ProposalVariantCardSpec(
        variant = IronTuskBoarBossVariant.MUSPEL_INFERNO_BOAR,
        title = "B5. PEKELNÝ DIVIAK (Muspel Inferno-Boar)",
        subtitle = "Obsidiánová koža s lávovými puklinami, plápolajúca ohnivá hriva a rozžeravené kly",
        swatches = listOf(0xFF190C0A, 0xFF4A1B14, 0xFFFF5714, 0xFFFEF08A),
        accentBorder = Color(0xFFFF5714)
    ),
    ProposalVariantCardSpec(
        variant = IronTuskBoarBossVariant.HELHEIM_DREAD_BOAR,
        title = "B6. HELHEIMSKÝ KOSTNÝ KANEC (Dread-Boar)",
        subtitle = "Železnou korunou zdobená lebka diviaka, odhalené rebrá v reťaziach a prízračné kly",
        swatches = listOf(0xFF0E181C, 0xFF283E47, 0xFFE2DCCB, 0xFF2DD4BF),
        accentBorder = Color(0xFF2DD4BF)
    )
)

@Preview(name = "Divoký Kanec Boss - Prehľad 6 modelov", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 920, heightDp = 820)
@Composable
fun IronTuskBoarBossAllProposalsPreview() {
    val renderer = IronTuskBoarBossProposalsRenderer()
    ProposalSixGridScreen(
        headerTitle = "DIVOKÝ KANEC BOSS / IRON-TUSK BOAR BOSS — 6 VIZUÁLNYCH MODELOV",
        cards = boarBossSpecs
    ) { canvas, cx, cy, size, variant ->
        renderer.drawVariant(canvas, cx, cy, size, variant)
    }
}

@Preview(name = "Kanec Boss B1", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun IronTuskBoarBossVariant1Preview() = ProposalSingleScreen(boarBossSpecs[0], IronTuskBoarBossProposalsRenderer()::drawVariant)

@Preview(name = "Kanec Boss B2", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun IronTuskBoarBossVariant2Preview() = ProposalSingleScreen(boarBossSpecs[1], IronTuskBoarBossProposalsRenderer()::drawVariant)

@Preview(name = "Kanec Boss B3", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun IronTuskBoarBossVariant3Preview() = ProposalSingleScreen(boarBossSpecs[2], IronTuskBoarBossProposalsRenderer()::drawVariant)

@Preview(name = "Kanec Boss B4", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun IronTuskBoarBossVariant4Preview() = ProposalSingleScreen(boarBossSpecs[3], IronTuskBoarBossProposalsRenderer()::drawVariant)

@Preview(name = "Kanec Boss B5", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun IronTuskBoarBossVariant5Preview() = ProposalSingleScreen(boarBossSpecs[4], IronTuskBoarBossProposalsRenderer()::drawVariant)

@Preview(name = "Kanec Boss B6", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun IronTuskBoarBossVariant6Preview() = ProposalSingleScreen(boarBossSpecs[5], IronTuskBoarBossProposalsRenderer()::drawVariant)

private data class BoarBossPalette(
    val hideDark: Int,
    val hideMid: Int,
    val crestColor: Int,
    val tuskColor: Int,
    val accentGlow: Int,
    val armorTrim: Int,
    val eyeColor: Int,
    val outline: Int = AndroidColor.parseColor("#0B0A09")
)

private class IronTuskBoarBossProposalsRenderer {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private fun palette(v: IronTuskBoarBossVariant) = when (v) {
        IronTuskBoarBossVariant.DREAD_IRON_TUSK -> BoarBossPalette(
            hideDark = AndroidColor.parseColor("#1A1411"),
            hideMid = AndroidColor.parseColor("#4A382E"),
            crestColor = AndroidColor.parseColor("#2B1F19"),
            tuskColor = AndroidColor.parseColor("#E5D9C3"),
            accentGlow = AndroidColor.parseColor("#C92A2A"),
            armorTrim = AndroidColor.parseColor("#64748B"),
            eyeColor = AndroidColor.parseColor("#FF2E2E")
        )
        IronTuskBoarBossVariant.JUGGERNAUT_WAR_BOAR -> BoarBossPalette(
            hideDark = AndroidColor.parseColor("#15181E"),
            hideMid = AndroidColor.parseColor("#3E3530"),
            crestColor = AndroidColor.parseColor("#DC2626"),
            tuskColor = AndroidColor.parseColor("#CBD5E1"),
            accentGlow = AndroidColor.parseColor("#DC2626"),
            armorTrim = AndroidColor.parseColor("#64748B"),
            eyeColor = AndroidColor.parseColor("#EF4444")
        )
        IronTuskBoarBossVariant.GLACIER_TUSK_TITAN -> BoarBossPalette(
            hideDark = AndroidColor.parseColor("#152436"),
            hideMid = AndroidColor.parseColor("#527394"),
            crestColor = AndroidColor.parseColor("#BAE6FD"),
            tuskColor = AndroidColor.parseColor("#E0F2FE"),
            accentGlow = AndroidColor.parseColor("#38BDF8"),
            armorTrim = AndroidColor.parseColor("#93C5FD"),
            eyeColor = AndroidColor.parseColor("#FFFFFF")
        )
        IronTuskBoarBossVariant.MYTHIC_GULLINBURSTI_PRIME -> BoarBossPalette(
            hideDark = AndroidColor.parseColor("#24170B"),
            hideMid = AndroidColor.parseColor("#6E4719"),
            crestColor = AndroidColor.parseColor("#FEF08A"),
            tuskColor = AndroidColor.parseColor("#EAB308"),
            accentGlow = AndroidColor.parseColor("#EAB308"),
            armorTrim = AndroidColor.parseColor("#FACC15"),
            eyeColor = AndroidColor.parseColor("#FFFFFF")
        )
        IronTuskBoarBossVariant.MUSPEL_INFERNO_BOAR -> BoarBossPalette(
            hideDark = AndroidColor.parseColor("#190C0A"),
            hideMid = AndroidColor.parseColor("#4A1B14"),
            crestColor = AndroidColor.parseColor("#FF5714"),
            tuskColor = AndroidColor.parseColor("#FEF08A"),
            accentGlow = AndroidColor.parseColor("#FF5714"),
            armorTrim = AndroidColor.parseColor("#EA580C"),
            eyeColor = AndroidColor.parseColor("#FEF08A")
        )
        IronTuskBoarBossVariant.HELHEIM_DREAD_BOAR -> BoarBossPalette(
            hideDark = AndroidColor.parseColor("#0E181C"),
            hideMid = AndroidColor.parseColor("#283E47"),
            crestColor = AndroidColor.parseColor("#E2DCCB"),
            tuskColor = AndroidColor.parseColor("#2DD4BF"),
            accentGlow = AndroidColor.parseColor("#2DD4BF"),
            armorTrim = AndroidColor.parseColor("#64748B"),
            eyeColor = AndroidColor.parseColor("#99F6E4")
        )
    }

    fun drawVariant(canvas: Canvas, cx: Float, cy: Float, size: Float, variant: IronTuskBoarBossVariant) {
        val p = palette(variant)
        val s = size * 0.50f
        val ol = (s * 0.044f).coerceAtLeast(1.8f)

        // Boss charge aura ring
        drawBossGroundAura(canvas, glow, stroke, cx, cy + s * 0.48f, s * 0.94f, s * 0.28f, p.accentGlow, 12)

        // Solar halo for Gullinbursti Prime
        if (variant == IronTuskBoarBossVariant.MYTHIC_GULLINBURSTI_PRIME) {
            drawProposalRadialGlow(canvas, glow, cx, cy - s * 0.08f, s * 0.90f, withProposalAlpha(p.accentGlow, 95))
            stroke.color = withProposalAlpha(p.crestColor, 180)
            stroke.strokeWidth = ol
            canvas.drawCircle(cx, cy - s * 0.06f, s * 0.66f, stroke)
        }

        // Back towering dorsal bristle / glacier / flame ridge
        drawDorsalRidge(canvas, cx, cy, s, ol, p, variant)

        // Heavy dreadnought hooves
        for (hx in listOf(-0.46f, -0.18f, 0.22f, 0.48f)) {
            fill.color = p.hideDark
            canvas.drawRoundRect(
                RectF(cx + hx * s - s * 0.10f, cy + s * 0.24f, cx + hx * s + s * 0.10f, cy + s * 0.52f),
                s * 0.04f, s * 0.04f, fill
            )
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.85f
            canvas.drawRoundRect(
                RectF(cx + hx * s - s * 0.10f, cy + s * 0.24f, cx + hx * s + s * 0.10f, cy + s * 0.52f),
                s * 0.04f, s * 0.04f, stroke
            )
        }

        // Colossal barrel-chested boar body (front-3/4 charging pose facing slightly right-front)
        val body = Path().apply {
            moveTo(cx - s * 0.72f, cy + s * 0.14f)
            quadTo(cx - s * 0.66f, cy - s * 0.46f, cx + s * 0.02f, cy - s * 0.44f)
            quadTo(cx + s * 0.68f, cy - s * 0.42f, cx + s * 0.72f, cy + s * 0.14f)
            quadTo(cx + s * 0.48f, cy + s * 0.44f, cx, cy + s * 0.40f)
            quadTo(cx - s * 0.48f, cy + s * 0.44f, cx - s * 0.72f, cy + s * 0.14f)
            close()
        }
        fill.color = p.hideDark
        canvas.drawPath(body, fill)

        // Upper shoulder hump highlight
        fill.color = p.hideMid
        canvas.drawOval(RectF(cx - s * 0.54f, cy - s * 0.36f, cx + s * 0.54f, cy + s * 0.14f), fill)

        stroke.color = p.outline
        stroke.strokeWidth = ol * 1.1f
        canvas.drawPath(body, stroke)

        // Variant body armor / spears / ribs / magma cracks
        drawBodyDetails(canvas, cx, cy, s, ol, p, variant)

        // Massive lowered boar head + brow ram + quadruple boss tusks
        drawBossBoarHead(canvas, cx, cy, s, ol, p, variant)
    }

    private fun drawDorsalRidge(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: BoarBossPalette,
        variant: IronTuskBoarBossVariant
    ) {
        val count = 7
        for (i in 0 until count) {
            val t = (i - 3) / 3f
            val bx = cx + t * s * 0.52f
            val by = cy - s * 0.34f + kotlin.math.abs(t) * s * 0.12f
            val h = s * (0.36f - kotlin.math.abs(t) * 0.10f)
            val spike = Path().apply {
                moveTo(bx - s * 0.09f, by + s * 0.08f)
                lineTo(bx + t * s * 0.06f, by - h)
                lineTo(bx + s * 0.09f, by + s * 0.08f)
                close()
            }
            fill.color = if (variant == IronTuskBoarBossVariant.MUSPEL_INFERNO_BOAR && i % 2 == 0) p.tuskColor else p.crestColor
            canvas.drawPath(spike, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.8f
            canvas.drawPath(spike, stroke)
        }
    }

    private fun drawBodyDetails(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: BoarBossPalette,
        variant: IronTuskBoarBossVariant
    ) {
        when (variant) {
            IronTuskBoarBossVariant.DREAD_IRON_TUSK -> {
                // Broken Viking spears lodged in flank as battle trophies
                stroke.color = AndroidColor.parseColor("#8B5A3C")
                stroke.strokeWidth = ol * 1.1f
                canvas.drawLine(cx - s * 0.42f, cy - s * 0.18f, cx - s * 0.72f, cy - s * 0.52f, stroke)
                canvas.drawLine(cx + s * 0.46f, cy - s * 0.14f, cx + s * 0.74f, cy - s * 0.46f, stroke)
            }
            IronTuskBoarBossVariant.JUGGERNAUT_WAR_BOAR, IronTuskBoarBossVariant.MYTHIC_GULLINBURSTI_PRIME -> {
                // Heavy armored flank plates
                val plate = RectF(cx - s * 0.52f, cy - s * 0.24f, cx + s * 0.52f, cy + s * 0.16f)
                fill.color = p.armorTrim
                canvas.drawRoundRect(plate, s * 0.10f, s * 0.10f, fill)
                stroke.color = p.outline
                stroke.strokeWidth = ol * 0.95f
                canvas.drawRoundRect(plate, s * 0.10f, s * 0.10f, stroke)
            }
            IronTuskBoarBossVariant.HELHEIM_DREAD_BOAR -> {
                // Glowing soul ribcage
                drawProposalRadialGlow(canvas, glow, cx, cy - s * 0.02f, s * 0.36f, withProposalAlpha(p.accentGlow, 150))
                stroke.color = p.crestColor
                stroke.strokeWidth = ol * 0.9f
                for (r in -2..2) {
                    val rx = cx + r * s * 0.16f
                    canvas.drawLine(rx, cy - s * 0.18f, rx - r * s * 0.02f, cy + s * 0.18f, stroke)
                }
            }
            IronTuskBoarBossVariant.MUSPEL_INFERNO_BOAR -> {
                stroke.color = p.accentGlow
                stroke.strokeWidth = ol * 1.0f
                canvas.drawLine(cx - s * 0.46f, cy - s * 0.08f, cx + s * 0.46f, cy - s * 0.08f, stroke)
                canvas.drawLine(cx - s * 0.34f, cy + s * 0.10f, cx + s * 0.34f, cy + s * 0.10f, stroke)
            }
            else -> Unit
        }
    }

    private fun drawBossBoarHead(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: BoarBossPalette,
        variant: IronTuskBoarBossVariant
    ) {
        val hy = cy + s * 0.02f

        // Quadruple colossal curved boss tusks (inner & outer pair!)
        for (dir in listOf(-1f, 1f)) {
            // Outer giant tusk
            val outerTusk = Path().apply {
                moveTo(cx + dir * s * 0.24f, hy + s * 0.14f)
                quadTo(cx + dir * s * 0.66f, hy + s * 0.16f, cx + dir * s * 0.78f, hy - s * 0.36f)
                quadTo(cx + dir * s * 0.52f, hy - s * 0.04f, cx + dir * s * 0.22f, hy - s * 0.02f)
                close()
            }
            fill.color = p.tuskColor
            canvas.drawPath(outerTusk, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.95f
            canvas.drawPath(outerTusk, stroke)

            // Blood tip or iron band on outer tusk
            if (variant == IronTuskBoarBossVariant.DREAD_IRON_TUSK) {
                fill.color = p.accentGlow
                canvas.drawCircle(cx + dir * s * 0.75f, hy - s * 0.30f, s * 0.045f, fill)
                stroke.color = p.armorTrim
                stroke.strokeWidth = ol * 1.1f
                canvas.drawLine(cx + dir * s * 0.42f, hy + s * 0.10f, cx + dir * s * 0.48f, hy - s * 0.02f, stroke)
            }

            // Secondary lower fang tusk
            val innerTusk = Path().apply {
                moveTo(cx + dir * s * 0.18f, hy + s * 0.22f)
                quadTo(cx + dir * s * 0.46f, hy + s * 0.34f, cx + dir * s * 0.54f, hy + s * 0.02f)
                quadTo(cx + dir * s * 0.34f, hy + s * 0.18f, cx + dir * s * 0.16f, hy + s * 0.12f)
                close()
            }
            fill.color = p.tuskColor
            canvas.drawPath(innerTusk, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.8f
            canvas.drawPath(innerTusk, stroke)
        }

        // Boar Head / Skull
        val head = Path().apply {
            moveTo(cx - s * 0.34f, hy - s * 0.18f)
            quadTo(cx, hy - s * 0.36f, cx + s * 0.34f, hy - s * 0.18f)
            lineTo(cx + s * 0.26f, hy + s * 0.26f)
            lineTo(cx - s * 0.26f, hy + s * 0.26f)
            close()
        }
        fill.color = if (variant == IronTuskBoarBossVariant.HELHEIM_DREAD_BOAR) p.crestColor else p.hideMid
        canvas.drawPath(head, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol * 1.05f
        canvas.drawPath(head, stroke)

        // Armored brow ram / crown
        val browPlate = Path().apply {
            moveTo(cx - s * 0.30f, hy - s * 0.18f)
            lineTo(cx - s * 0.20f, hy - s * 0.44f)
            lineTo(cx, hy - s * 0.32f)
            lineTo(cx + s * 0.20f, hy - s * 0.44f)
            lineTo(cx + s * 0.30f, hy - s * 0.18f)
            lineTo(cx, hy - s * 0.04f)
            close()
        }
        fill.color = p.armorTrim
        canvas.drawPath(browPlate, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol * 0.9f
        canvas.drawPath(browPlate, stroke)

        // Wide snorting snout
        fill.color = p.hideDark
        canvas.drawOval(RectF(cx - s * 0.18f, hy + s * 0.10f, cx + s * 0.18f, hy + s * 0.34f), fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol * 0.9f
        canvas.drawOval(RectF(cx - s * 0.18f, hy + s * 0.10f, cx + s * 0.18f, hy + s * 0.34f), stroke)
        // Nostrils
        fill.color = p.accentGlow
        canvas.drawCircle(cx - s * 0.06f, hy + s * 0.22f, s * 0.032f, fill)
        canvas.drawCircle(cx + s * 0.06f, hy + s * 0.22f, s * 0.032f, fill)

        // Blazing angry eyes
        for (dir in listOf(-1f, 1f)) {
            val ex = cx + dir * s * 0.16f
            val ey = hy - s * 0.04f
            drawProposalRadialGlow(canvas, glow, ex, ey, s * 0.10f, withProposalAlpha(p.eyeColor, 185))
            fill.color = p.eyeColor
            canvas.drawCircle(ex, ey, s * 0.038f, fill)
        }
    }
}
