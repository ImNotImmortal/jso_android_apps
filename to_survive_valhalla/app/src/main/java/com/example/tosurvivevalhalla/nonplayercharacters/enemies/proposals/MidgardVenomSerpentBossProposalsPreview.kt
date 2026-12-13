package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

enum class MidgardSerpentBossVariant {
    WORLD_SERPENT_SCION,
    ABYSSAL_FJORD_LEVIATHAN,
    MUSPEL_MAGMA_WYRM,
    NIFLHEIM_FROST_WYRM,
    CRIMSON_COBRA_SOVEREIGN,
    HELHEIM_BONE_LEVIATHAN
}

private val serpentBossSpecs = listOf(
    ProposalVariantCardSpec(
        variant = MidgardSerpentBossVariant.WORLD_SERPENT_SCION,
        title = "B1. JÖRMUNGANDROV DEDIC (World-Serpent Scion)",
        subtitle = "Zvinutý obor s dvojitými rohmi, obrneným golierom, neónovými runami a kyselinovou aurou",
        swatches = listOf(0xFF0E210E, 0xFF284D24, 0xFF80ED99, 0xFFD9F99D),
        accentBorder = Color(0xFF80ED99)
    ),
    ProposalVariantCardSpec(
        variant = MidgardSerpentBossVariant.ABYSSAL_FJORD_LEVIATHAN,
        title = "B2. LEVIATAN FJORDOV (Abyssal Leviathan)",
        subtitle = "Zlatá morská koruna, široké chrbtové plutvy, bioluminiscenčné prstence a vodný vír",
        swatches = listOf(0xFF081A29, 0xFF154A66, 0xFF38BDF8, 0xFFEAB308),
        accentBorder = Color(0xFF38BDF8)
    ),
    ProposalVariantCardSpec(
        variant = MidgardSerpentBossVariant.MUSPEL_MAGMA_WYRM,
        title = "B3. LÁVOVÝ DRAK (Muspel Magma-Wyrm)",
        subtitle = "Obsidiánové šupiny so štyrmi žeravými rohmi, lávový hrebeň a horiace jazierko kaldery",
        swatches = listOf(0xFF190E0D, 0xFF4A1B14, 0xFFFF5714, 0xFFFEF08A),
        accentBorder = Color(0xFFFF5714)
    ),
    ProposalVariantCardSpec(
        variant = MidgardSerpentBossVariant.NIFLHEIM_FROST_WYRM,
        title = "B4. MRAZIVÝ NIDHOGG (Niflheim Frost-Wyrm)",
        subtitle = "Kryštálový ľadový had s ľadovcovou korunou, cencúľovými hrotmi a mrazivou víchricou",
        swatches = listOf(0xFF112336, 0xFF3E6C94, 0xFFBAE6FD, 0xFFFFFFFF),
        accentBorder = Color(0xFF7DD3FC)
    ),
    ProposalVariantCardSpec(
        variant = MidgardSerpentBossVariant.CRIMSON_COBRA_SOVEREIGN,
        title = "B5. KRVAVÝ KRÁĽ ZMIJÍ (Crimson Sovereign)",
        subtitle = "Široký ostnatý kráľovský golier so zlatými runami, zlatá koruna a šarlátový jed",
        swatches = listOf(0xFF1A0B0E, 0xFF631521, 0xFFDC2626, 0xFFEAB308),
        accentBorder = Color(0xFFDC2626)
    ),
    ProposalVariantCardSpec(
        variant = MidgardSerpentBossVariant.HELHEIM_BONE_LEVIATHAN,
        title = "B6. KOSTLIVÝ NÍÐHÖGGR (Bone-Leviathan)",
        subtitle = "Rohatá dračia lebka, rebrové stavce v reťaziach, fialový seidr-oheň a hmla podsvetia",
        swatches = listOf(0xFF141020, 0xFF3A2E52, 0xFFE2DCCB, 0xFFA855F7),
        accentBorder = Color(0xFFA855F7)
    )
)

@Preview(name = "Jörmungandrov Had Boss - Prehľad 6 modelov", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 920, heightDp = 820)
@Composable
fun MidgardSerpentBossAllProposalsPreview() {
    val renderer = MidgardSerpentBossProposalsRenderer()
    ProposalSixGridScreen(
        headerTitle = "JÖRMUNGANDROV HAD BOSS / MIDGARD SERPENT BOSS — 6 VIZUÁLNYCH MODELOV",
        cards = serpentBossSpecs
    ) { canvas, cx, cy, size, variant ->
        renderer.drawVariant(canvas, cx, cy, size, variant)
    }
}

@Preview(name = "Had Boss B1", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun MidgardSerpentBossVariant1Preview() = ProposalSingleScreen(serpentBossSpecs[0], MidgardSerpentBossProposalsRenderer()::drawVariant)

@Preview(name = "Had Boss B2", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun MidgardSerpentBossVariant2Preview() = ProposalSingleScreen(serpentBossSpecs[1], MidgardSerpentBossProposalsRenderer()::drawVariant)

@Preview(name = "Had Boss B3", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun MidgardSerpentBossVariant3Preview() = ProposalSingleScreen(serpentBossSpecs[2], MidgardSerpentBossProposalsRenderer()::drawVariant)

@Preview(name = "Had Boss B4", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun MidgardSerpentBossVariant4Preview() = ProposalSingleScreen(serpentBossSpecs[3], MidgardSerpentBossProposalsRenderer()::drawVariant)

@Preview(name = "Had Boss B5", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun MidgardSerpentBossVariant5Preview() = ProposalSingleScreen(serpentBossSpecs[4], MidgardSerpentBossProposalsRenderer()::drawVariant)

@Preview(name = "Had Boss B6", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun MidgardSerpentBossVariant6Preview() = ProposalSingleScreen(serpentBossSpecs[5], MidgardSerpentBossProposalsRenderer()::drawVariant)

private data class SerpentBossPalette(
    val scaleDark: Int,
    val scaleMid: Int,
    val belly: Int,
    val venomGlow: Int,
    val crownTrim: Int,
    val eyeColor: Int,
    val outline: Int = AndroidColor.parseColor("#0A0D0E")
)

private class MidgardSerpentBossProposalsRenderer {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private fun palette(v: MidgardSerpentBossVariant) = when (v) {
        MidgardSerpentBossVariant.WORLD_SERPENT_SCION -> SerpentBossPalette(
            scaleDark = AndroidColor.parseColor("#0E210E"),
            scaleMid = AndroidColor.parseColor("#284D24"),
            belly = AndroidColor.parseColor("#4C7A42"),
            venomGlow = AndroidColor.parseColor("#80ED99"),
            crownTrim = AndroidColor.parseColor("#D9F99D"),
            eyeColor = AndroidColor.parseColor("#FEF08A")
        )
        MidgardSerpentBossVariant.ABYSSAL_FJORD_LEVIATHAN -> SerpentBossPalette(
            scaleDark = AndroidColor.parseColor("#081A29"),
            scaleMid = AndroidColor.parseColor("#154A66"),
            belly = AndroidColor.parseColor("#2C7DA0"),
            venomGlow = AndroidColor.parseColor("#38BDF8"),
            crownTrim = AndroidColor.parseColor("#EAB308"),
            eyeColor = AndroidColor.parseColor("#E0F2FE")
        )
        MidgardSerpentBossVariant.MUSPEL_MAGMA_WYRM -> SerpentBossPalette(
            scaleDark = AndroidColor.parseColor("#190E0D"),
            scaleMid = AndroidColor.parseColor("#4A1B14"),
            belly = AndroidColor.parseColor("#7C2D12"),
            venomGlow = AndroidColor.parseColor("#FF5714"),
            crownTrim = AndroidColor.parseColor("#FEF08A"),
            eyeColor = AndroidColor.parseColor("#FEF08A")
        )
        MidgardSerpentBossVariant.NIFLHEIM_FROST_WYRM -> SerpentBossPalette(
            scaleDark = AndroidColor.parseColor("#112336"),
            scaleMid = AndroidColor.parseColor("#3E6C94"),
            belly = AndroidColor.parseColor("#93C5FD"),
            venomGlow = AndroidColor.parseColor("#BAE6FD"),
            crownTrim = AndroidColor.parseColor("#FFFFFF"),
            eyeColor = AndroidColor.parseColor("#FFFFFF")
        )
        MidgardSerpentBossVariant.CRIMSON_COBRA_SOVEREIGN -> SerpentBossPalette(
            scaleDark = AndroidColor.parseColor("#1A0B0E"),
            scaleMid = AndroidColor.parseColor("#631521"),
            belly = AndroidColor.parseColor("#991B1B"),
            venomGlow = AndroidColor.parseColor("#DC2626"),
            crownTrim = AndroidColor.parseColor("#EAB308"),
            eyeColor = AndroidColor.parseColor("#FACC15")
        )
        MidgardSerpentBossVariant.HELHEIM_BONE_LEVIATHAN -> SerpentBossPalette(
            scaleDark = AndroidColor.parseColor("#141020"),
            scaleMid = AndroidColor.parseColor("#3A2E52"),
            belly = AndroidColor.parseColor("#E2DCCB"),
            venomGlow = AndroidColor.parseColor("#A855F7"),
            crownTrim = AndroidColor.parseColor("#E2DCCB"),
            eyeColor = AndroidColor.parseColor("#E9D5FF")
        )
    }

    fun drawVariant(canvas: Canvas, cx: Float, cy: Float, size: Float, variant: MidgardSerpentBossVariant) {
        val p = palette(variant)
        val s = size * 0.50f
        val ol = (s * 0.044f).coerceAtLeast(1.8f)

        // Boss venom / elemental pool & ground rune ring
        drawBossGroundAura(canvas, glow, stroke, cx, cy + s * 0.44f, s * 0.94f, s * 0.32f, p.venomGlow, 12)

        // Massive coiled lower segments
        val segments = listOf(
            Triple(-0.56f, 0.42f, 0.22f),
            Triple(-0.24f, 0.50f, 0.25f),
            Triple(0.18f, 0.48f, 0.26f),
            Triple(0.54f, 0.36f, 0.23f),
            Triple(0.46f, 0.10f, 0.21f),
            Triple(-0.44f, 0.12f, 0.22f),
            Triple(-0.20f, -0.04f, 0.23f),
            Triple(0.14f, -0.06f, 0.23f)
        )
        segments.forEachIndexed { idx, (ox, oy, rad) ->
            val sx = cx + ox * s
            val sy = cy + oy * s
            val r = rad * s
            fill.color = if (variant == MidgardSerpentBossVariant.HELHEIM_BONE_LEVIATHAN) {
                if (idx % 2 == 0) p.scaleDark else p.belly
            } else {
                if (idx % 2 == 0) p.scaleDark else p.scaleMid
            }
            canvas.drawCircle(sx, sy, r, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.9f
            canvas.drawCircle(sx, sy, r, stroke)

            // Glowing scale chevron / rib stripe
            stroke.color = p.venomGlow
            stroke.strokeWidth = ol * 0.7f
            canvas.drawArc(RectF(sx - r * 0.62f, sy - r * 0.62f, sx + r * 0.62f, sy + r * 0.62f), 200f, 140f, false, stroke)
        }

        // Flared royal hood / dorsal fins behind neck
        drawBossHoodAndFins(canvas, cx, cy, s, ol, p, variant)

        // Towering armored dragon-serpent head
        drawBossHead(canvas, cx, cy, s, ol, p, variant)

        // Orbiting venom / elemental orbs
        val orbs = listOf(-0.80f to -0.14f, 0.80f to -0.14f, -0.68f to -0.52f, 0.68f to -0.52f)
        for ((ox, oy) in orbs) {
            val px = cx + ox * s
            val py = cy + oy * s
            drawProposalRadialGlow(canvas, glow, px, py, s * 0.14f, withProposalAlpha(p.venomGlow, 175))
            fill.color = p.venomGlow
            canvas.drawCircle(px, py, s * 0.055f, fill)
            fill.color = p.eyeColor
            canvas.drawCircle(px - s * 0.015f, py - s * 0.015f, s * 0.022f, fill)
        }
    }

    private fun drawBossHoodAndFins(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: SerpentBossPalette,
        variant: MidgardSerpentBossVariant
    ) {
        val hoodW = if (variant == MidgardSerpentBossVariant.CRIMSON_COBRA_SOVEREIGN) 0.68f else 0.54f
        val hood = Path().apply {
            moveTo(cx, cy - s * 0.56f)
            quadTo(cx + s * hoodW, cy - s * 0.44f, cx + s * (hoodW * 0.82f), cy + s * 0.02f)
            lineTo(cx + s * 0.24f, cy + s * 0.12f)
            lineTo(cx - s * 0.24f, cy + s * 0.12f)
            lineTo(cx - s * (hoodW * 0.82f), cy + s * 0.02f)
            quadTo(cx - s * hoodW, cy - s * 0.44f, cx, cy - s * 0.56f)
            close()
        }
        fill.color = p.scaleMid
        canvas.drawPath(hood, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol * 1.05f
        canvas.drawPath(hood, stroke)

        // Hood rune ribs / spikes
        for (dir in listOf(-1f, 1f)) {
            stroke.color = if (variant == MidgardSerpentBossVariant.CRIMSON_COBRA_SOVEREIGN) p.crownTrim else p.venomGlow
            stroke.strokeWidth = ol * 0.85f
            canvas.drawLine(cx + dir * s * 0.20f, cy - s * 0.34f, cx + dir * s * (hoodW * 0.72f), cy - s * 0.22f, stroke)
            canvas.drawLine(cx + dir * s * 0.20f, cy - s * 0.16f, cx + dir * s * (hoodW * 0.68f), cy - s * 0.04f, stroke)

            // Outer hood spikes / ice spines / fin tips
            for (k in 0..2) {
                val sy = cy - s * (0.34f - k * 0.14f)
                val sx = cx + dir * s * (hoodW * 0.84f)
                val spike = Path().apply {
                    moveTo(sx - dir * s * 0.06f, sy - s * 0.05f)
                    lineTo(sx + dir * s * 0.14f, sy - s * 0.08f)
                    lineTo(sx - dir * s * 0.04f, sy + s * 0.06f)
                    close()
                }
                fill.color = p.crownTrim
                canvas.drawPath(spike, fill)
                stroke.color = p.outline
                stroke.strokeWidth = ol * 0.7f
                canvas.drawPath(spike, stroke)
            }
        }
    }

    private fun drawBossHead(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: SerpentBossPalette,
        variant: MidgardSerpentBossVariant
    ) {
        val headY = cy - s * 0.28f

        // Massive curved dragon horns
        for (dir in listOf(-1f, 1f)) {
            val horn = Path().apply {
                moveTo(cx + dir * s * 0.16f, headY - s * 0.14f)
                quadTo(cx + dir * s * 0.44f, headY - s * 0.30f, cx + dir * s * 0.34f, headY - s * 0.56f)
                quadTo(cx + dir * s * 0.22f, headY - s * 0.32f, cx + dir * s * 0.06f, headY - s * 0.20f)
                close()
            }
            fill.color = p.crownTrim
            canvas.drawPath(horn, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.9f
            canvas.drawPath(horn, stroke)
        }

        // Regal head shield / skull
        val head = Path().apply {
            moveTo(cx, headY - s * 0.26f)
            lineTo(cx + s * 0.26f, headY - s * 0.06f)
            lineTo(cx + s * 0.18f, headY + s * 0.24f)
            lineTo(cx, headY + s * 0.32f)
            lineTo(cx - s * 0.18f, headY + s * 0.24f)
            lineTo(cx - s * 0.26f, headY - s * 0.06f)
            close()
        }
        fill.color = if (variant == MidgardSerpentBossVariant.HELHEIM_BONE_LEVIATHAN) p.belly else p.scaleDark
        canvas.drawPath(head, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol * 1.05f
        canvas.drawPath(head, stroke)

        // Central crown crest
        val crest = Path().apply {
            moveTo(cx - s * 0.09f, headY - s * 0.18f)
            lineTo(cx, headY - s * 0.46f)
            lineTo(cx + s * 0.09f, headY - s * 0.18f)
            close()
        }
        fill.color = p.crownTrim
        canvas.drawPath(crest, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol * 0.85f
        canvas.drawPath(crest, stroke)

        // Forehead glowing rune
        fill.color = p.venomGlow
        canvas.drawCircle(cx, headY - s * 0.08f, s * 0.045f, fill)

        // Fierce slit eyes
        for (dir in listOf(-1f, 1f)) {
            val ex = cx + dir * s * 0.12f
            val ey = headY + s * 0.02f
            drawProposalRadialGlow(canvas, glow, ex, ey, s * 0.10f, withProposalAlpha(p.eyeColor, 180))
            fill.color = p.eyeColor
            canvas.drawOval(RectF(ex - s * 0.055f, ey - s * 0.032f, ex + s * 0.055f, ey + s * 0.032f), fill)
            fill.color = p.outline
            canvas.drawRect(ex - s * 0.01f, ey - s * 0.028f, ex + s * 0.01f, ey + s * 0.028f, fill)
        }

        // Giant dripping fangs + forked tongue
        for (dir in listOf(-1f, 1f)) {
            val fang = Path().apply {
                moveTo(cx + dir * s * 0.12f, headY + s * 0.22f)
                lineTo(cx + dir * s * 0.05f, headY + s * 0.24f)
                lineTo(cx + dir * s * 0.09f, headY + s * 0.44f)
                close()
            }
            fill.color = AndroidColor.parseColor("#F8FAFC")
            canvas.drawPath(fang, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.7f
            canvas.drawPath(fang, stroke)

            // Venom drip on fang tip
            fill.color = p.venomGlow
            canvas.drawCircle(cx + dir * s * 0.09f, headY + s * 0.45f, s * 0.028f, fill)
        }

        // Forked glowing tongue
        stroke.color = p.venomGlow
        stroke.strokeWidth = ol * 0.75f
        canvas.drawLine(cx, headY + s * 0.30f, cx, headY + s * 0.44f, stroke)
        canvas.drawLine(cx, headY + s * 0.44f, cx - s * 0.05f, headY + s * 0.51f, stroke)
        canvas.drawLine(cx, headY + s * 0.44f, cx + s * 0.05f, headY + s * 0.51f, stroke)
    }
}
