package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

enum class CarrionRavenBossVariant {
    DREAD_RAVEN_KING,
    HUGINN_SOVEREIGN,
    HELHEIM_DEATH_ROC,
    FIMBULVETR_STORM_RAVEN,
    VALHALLA_BLOOD_ROC,
    MUSPEL_ASH_PHOENIX
}

private val carrionRavenBossSpecs = listOf(
    ProposalVariantCardSpec(
        variant = CarrionRavenBossVariant.DREAD_RAVEN_KING,
        title = "B1. KRÁĽ KRKAVCOV (Dread Raven-King)",
        subtitle = "Zlatá vojnová koruna, dvojité ostré krídla s karmínovými runami, lebkový talizman a vír pier",
        swatches = listOf(0xFF0A0D14, 0xFF1F2937, 0xFFD99A2B, 0xFFEF4444),
        accentBorder = Color(0xFFEF4444)
    ),
    ProposalVariantCardSpec(
        variant = CarrionRavenBossVariant.HUGINN_SOVEREIGN,
        title = "B2. HUGINN VŠEVEDIACI (Allfather's Sovereign)",
        subtitle = "Zlatá runová svätožiara, prstenec Bifrostu, žiariace azúrové sigily na krídlach a blesky",
        swatches = listOf(0xFF0B1426, 0xFF1D3E6B, 0xFFEAB308, 0xFF38BDF8),
        accentBorder = Color(0xFF38BDF8)
    ),
    ProposalVariantCardSpec(
        variant = CarrionRavenBossVariant.HELHEIM_DEATH_ROC,
        title = "B3. HELHEIMSKÝ KOSTIROH (Helheim Death-Roc)",
        subtitle = "Rohatá železná koruna na vtáčej lebke, horiaci tyrkysový hrudný kôš, kostené krídla a lebky",
        swatches = listOf(0xFF0F181D, 0xFF233842, 0xFFE2DCCB, 0xFF2DD4BF),
        accentBorder = Color(0xFF2DD4BF)
    ),
    ProposalVariantCardSpec(
        variant = CarrionRavenBossVariant.FIMBULVETR_STORM_RAVEN,
        title = "B4. VLÁDCA FIMBULVETRU (Storm-Raven Monarch)",
        subtitle = "Ľadovcová koruna z kryštálov, obrnené zamrznuté ramená, cencúľové letky a mrazivý vír",
        swatches = listOf(0xFF122336, 0xFF3E6A94, 0xFFE0F2FE, 0xFF38BDF8),
        accentBorder = Color(0xFF7DD3FC)
    ),
    ProposalVariantCardSpec(
        variant = CarrionRavenBossVariant.VALHALLA_BLOOD_ROC,
        title = "B5. KRVAVÝ KRÁĽ BOJÍSK (Valhalla Blood-Roc)",
        subtitle = "Nitované oceľové plecnice, hrotnatý kovový náhubok na zobáku, zjazvené vínové krídla a krv",
        swatches = listOf(0xFF170B0E, 0xFF4A1822, 0xFF64748B, 0xFFDC2626, 0xFFF59E0B),
        accentBorder = Color(0xFFDC2626)
    ),
    ProposalVariantCardSpec(
        variant = CarrionRavenBossVariant.MUSPEL_ASH_PHOENIX,
        title = "B6. MUSPELSKÝ FÉNIX (Muspel Ash-Phoenix)",
        subtitle = "Čadičová rohatá koruna, rozžeravené lávové rebrá krídel, trojitý ohnivý chvost a popolavý vír",
        swatches = listOf(0xFF180C0A, 0xFF451912, 0xFFFF5714, 0xFFFDE047),
        accentBorder = Color(0xFFFF5714)
    )
)

@Preview(name = "Krkavec Skazy Boss - Prehľad 6 modelov", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 920, heightDp = 820)
@Composable
fun CarrionRavenBossAllProposalsPreview() {
    val renderer = CarrionRavenBossProposalsRenderer()
    ProposalSixGridScreen(
        headerTitle = "KRKAVEC SKAZY BOSS / CARRION RAVEN BOSS — 6 VIZUÁLNYCH MODELOV",
        cards = carrionRavenBossSpecs
    ) { canvas, cx, cy, size, variant ->
        renderer.drawVariant(canvas, cx, cy, size, variant)
    }
}

@Preview(name = "Krkavec Boss B1", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun CarrionRavenBossVariant1Preview() = ProposalSingleScreen(carrionRavenBossSpecs[0], CarrionRavenBossProposalsRenderer()::drawVariant)

@Preview(name = "Krkavec Boss B2", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun CarrionRavenBossVariant2Preview() = ProposalSingleScreen(carrionRavenBossSpecs[1], CarrionRavenBossProposalsRenderer()::drawVariant)

@Preview(name = "Krkavec Boss B3", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun CarrionRavenBossVariant3Preview() = ProposalSingleScreen(carrionRavenBossSpecs[2], CarrionRavenBossProposalsRenderer()::drawVariant)

@Preview(name = "Krkavec Boss B4", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun CarrionRavenBossVariant4Preview() = ProposalSingleScreen(carrionRavenBossSpecs[3], CarrionRavenBossProposalsRenderer()::drawVariant)

@Preview(name = "Krkavec Boss B5", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun CarrionRavenBossVariant5Preview() = ProposalSingleScreen(carrionRavenBossSpecs[4], CarrionRavenBossProposalsRenderer()::drawVariant)

@Preview(name = "Krkavec Boss B6", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun CarrionRavenBossVariant6Preview() = ProposalSingleScreen(carrionRavenBossSpecs[5], CarrionRavenBossProposalsRenderer()::drawVariant)

private data class RavenBossPalette(
    val bodyDark: Int,
    val bodyMid: Int,
    val featherHi: Int,
    val accentGlow: Int,
    val secondaryTrim: Int,
    val beakColor: Int,
    val eyeColor: Int,
    val outline: Int = AndroidColor.parseColor("#0A0C10")
)

private class CarrionRavenBossProposalsRenderer {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private fun palette(v: CarrionRavenBossVariant) = when (v) {
        CarrionRavenBossVariant.DREAD_RAVEN_KING -> RavenBossPalette(
            bodyDark = AndroidColor.parseColor("#0B0E14"),
            bodyMid = AndroidColor.parseColor("#1F2937"),
            featherHi = AndroidColor.parseColor("#475569"),
            accentGlow = AndroidColor.parseColor("#EF4444"),
            secondaryTrim = AndroidColor.parseColor("#D99A2B"),
            beakColor = AndroidColor.parseColor("#64748B"),
            eyeColor = AndroidColor.parseColor("#FF2E2E")
        )
        CarrionRavenBossVariant.HUGINN_SOVEREIGN -> RavenBossPalette(
            bodyDark = AndroidColor.parseColor("#0B1426"),
            bodyMid = AndroidColor.parseColor("#1D3E6B"),
            featherHi = AndroidColor.parseColor("#3B82F6"),
            accentGlow = AndroidColor.parseColor("#38BDF8"),
            secondaryTrim = AndroidColor.parseColor("#EAB308"),
            beakColor = AndroidColor.parseColor("#D9A13B"),
            eyeColor = AndroidColor.parseColor("#E0F2FE")
        )
        CarrionRavenBossVariant.HELHEIM_DEATH_ROC -> RavenBossPalette(
            bodyDark = AndroidColor.parseColor("#0F181D"),
            bodyMid = AndroidColor.parseColor("#233842"),
            featherHi = AndroidColor.parseColor("#E2DCCB"),
            accentGlow = AndroidColor.parseColor("#2DD4BF"),
            secondaryTrim = AndroidColor.parseColor("#64748B"),
            beakColor = AndroidColor.parseColor("#E2DCCB"),
            eyeColor = AndroidColor.parseColor("#99F6E4")
        )
        CarrionRavenBossVariant.FIMBULVETR_STORM_RAVEN -> RavenBossPalette(
            bodyDark = AndroidColor.parseColor("#122336"),
            bodyMid = AndroidColor.parseColor("#3E6A94"),
            featherHi = AndroidColor.parseColor("#E0F2FE"),
            accentGlow = AndroidColor.parseColor("#38BDF8"),
            secondaryTrim = AndroidColor.parseColor("#BAE6FD"),
            beakColor = AndroidColor.parseColor("#93C5FD"),
            eyeColor = AndroidColor.parseColor("#FFFFFF")
        )
        CarrionRavenBossVariant.VALHALLA_BLOOD_ROC -> RavenBossPalette(
            bodyDark = AndroidColor.parseColor("#170B0E"),
            bodyMid = AndroidColor.parseColor("#4A1822"),
            featherHi = AndroidColor.parseColor("#7F1D1D"),
            accentGlow = AndroidColor.parseColor("#DC2626"),
            secondaryTrim = AndroidColor.parseColor("#64748B"),
            beakColor = AndroidColor.parseColor("#94A3B8"),
            eyeColor = AndroidColor.parseColor("#F59E0B")
        )
        CarrionRavenBossVariant.MUSPEL_ASH_PHOENIX -> RavenBossPalette(
            bodyDark = AndroidColor.parseColor("#180C0A"),
            bodyMid = AndroidColor.parseColor("#451912"),
            featherHi = AndroidColor.parseColor("#EA580C"),
            accentGlow = AndroidColor.parseColor("#FF5714"),
            secondaryTrim = AndroidColor.parseColor("#FDE047"),
            beakColor = AndroidColor.parseColor("#F59E0B"),
            eyeColor = AndroidColor.parseColor("#FEF08A")
        )
    }

    fun drawVariant(canvas: Canvas, cx: Float, cy: Float, size: Float, variant: CarrionRavenBossVariant) {
        val p = palette(variant)
        val s = size * 0.50f
        val ol = (s * 0.044f).coerceAtLeast(1.8f)

        // Boss ground aura ring
        drawBossGroundAura(canvas, glow, stroke, cx, cy + s * 0.48f, s * 0.92f, s * 0.30f, p.accentGlow, 14)

        // Back arcane halo / aura for sovereign variants
        if (variant == CarrionRavenBossVariant.HUGINN_SOVEREIGN) {
            stroke.color = withProposalAlpha(p.secondaryTrim, 185)
            stroke.strokeWidth = ol * 1.15f
            canvas.drawCircle(cx, cy - s * 0.14f, s * 0.62f, stroke)
            stroke.color = withProposalAlpha(p.accentGlow, 150)
            stroke.strokeWidth = ol * 0.7f
            canvas.drawCircle(cx, cy - s * 0.14f, s * 0.52f, stroke)
        } else if (variant == CarrionRavenBossVariant.MUSPEL_ASH_PHOENIX) {
            drawProposalRadialGlow(canvas, glow, cx, cy - s * 0.05f, s * 0.95f, withProposalAlpha(p.accentGlow, 95))
        }

        // Regal multi-plume tail
        drawBossTail(canvas, cx, cy, s, ol, p, variant)

        // Sweeping double-layered boss wings
        drawBossWing(canvas, cx, cy, s, ol, p, variant, -1f)
        drawBossWing(canvas, cx, cy, s, ol, p, variant, 1f)

        // Armored torso / ribcage
        drawBossTorso(canvas, cx, cy, s, ol, p, variant)

        // Boss talons
        drawBossTalons(canvas, cx, cy, s, ol, p, variant)

        // Head, beak, crown / crest
        drawBossHeadAndCrown(canvas, cx, cy, s, ol, p, variant)

        // Orbiting boss projectiles (feathers, skulls, ice shards, embers)
        drawOrbitingRelics(canvas, cx, cy, s, ol, p, variant)
    }

    private fun drawBossTail(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: RavenBossPalette,
        variant: CarrionRavenBossVariant
    ) {
        val tailCount = if (variant == CarrionRavenBossVariant.MUSPEL_ASH_PHOENIX) 5 else 3
        for (i in 0 until tailCount) {
            val offset = (i - (tailCount - 1) / 2f) * s * 0.14f
            val len = s * (0.64f - kotlin.math.abs(i - (tailCount - 1) / 2f) * 0.08f)
            val path = Path().apply {
                moveTo(cx + offset * 0.35f, cy + s * 0.16f)
                quadTo(cx + offset * 1.15f, cy + s * 0.45f, cx + offset * 1.45f, cy + len)
                lineTo(cx + offset * 0.85f, cy + len - s * 0.11f)
                quadTo(cx + offset * 0.2f, cy + s * 0.42f, cx + offset * 0.05f, cy + s * 0.18f)
                close()
            }
            fill.color = if (variant == CarrionRavenBossVariant.MUSPEL_ASH_PHOENIX && i % 2 == 0) p.accentGlow else p.bodyDark
            canvas.drawPath(path, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.85f
            canvas.drawPath(path, stroke)

            if (variant == CarrionRavenBossVariant.MUSPEL_ASH_PHOENIX) {
                fill.color = p.secondaryTrim
                canvas.drawCircle(cx + offset * 1.25f, cy + len - s * 0.06f, s * 0.045f, fill)
            }
        }
    }

    private fun drawBossWing(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: RavenBossPalette,
        variant: CarrionRavenBossVariant,
        dir: Float
    ) {
        val wingPath = Path().apply {
            moveTo(cx + dir * s * 0.14f, cy - s * 0.08f)
            quadTo(cx + dir * s * 0.56f, cy - s * 0.62f, cx + dir * s * 1.02f, cy - s * 0.34f)
            lineTo(cx + dir * s * 0.86f, cy - s * 0.14f)
            lineTo(cx + dir * s * 1.00f, cy - s * 0.02f)
            lineTo(cx + dir * s * 0.78f, cy + s * 0.10f)
            lineTo(cx + dir * s * 0.90f, cy + s * 0.24f)
            lineTo(cx + dir * s * 0.64f, cy + s * 0.28f)
            lineTo(cx + dir * s * 0.70f, cy + s * 0.40f)
            quadTo(cx + dir * s * 0.36f, cy + s * 0.30f, cx + dir * s * 0.14f, cy + s * 0.18f)
            close()
        }

        fill.color = if (variant == CarrionRavenBossVariant.HELHEIM_DEATH_ROC) withProposalAlpha(p.bodyMid, 225) else p.bodyDark
        canvas.drawPath(wingPath, fill)

        // Upper cel-shaded plumage layer
        val upperCoverts = Path().apply {
            moveTo(cx + dir * s * 0.16f, cy - s * 0.06f)
            quadTo(cx + dir * s * 0.52f, cy - s * 0.48f, cx + dir * s * 0.88f, cy - s * 0.26f)
            quadTo(cx + dir * s * 0.55f, cy - s * 0.08f, cx + dir * s * 0.18f, cy + s * 0.04f)
            close()
        }
        fill.color = p.bodyMid
        canvas.drawPath(upperCoverts, fill)

        stroke.color = p.outline
        stroke.strokeWidth = ol
        canvas.drawPath(wingPath, stroke)

        // Variant-specific wing boss details
        when (variant) {
            CarrionRavenBossVariant.DREAD_RAVEN_KING -> {
                // Glowing crimson wing runes & gold shoulder trim
                stroke.color = p.accentGlow
                stroke.strokeWidth = ol * 0.85f
                canvas.drawLine(cx + dir * s * 0.44f, cy - s * 0.24f, cx + dir * s * 0.68f, cy - s * 0.12f, stroke)
                canvas.drawLine(cx + dir * s * 0.56f, cy - s * 0.30f, cx + dir * s * 0.54f, cy - s * 0.06f, stroke)
                // Gold shoulder mantle
                fill.color = p.secondaryTrim
                canvas.drawOval(RectF(cx + dir * s * 0.16f - s * 0.12f, cy - s * 0.24f, cx + dir * s * 0.16f + s * 0.12f, cy - s * 0.04f), fill)
                stroke.color = p.outline
                stroke.strokeWidth = ol * 0.8f
                canvas.drawOval(RectF(cx + dir * s * 0.16f - s * 0.12f, cy - s * 0.24f, cx + dir * s * 0.16f + s * 0.12f, cy - s * 0.04f), stroke)
            }
            CarrionRavenBossVariant.HUGINN_SOVEREIGN -> {
                // Glowing cyan Odinic runic wing sigils
                stroke.color = p.accentGlow
                stroke.strokeWidth = ol * 0.95f
                canvas.drawLine(cx + dir * s * 0.36f, cy - s * 0.24f, cx + dir * s * 0.78f, cy - s * 0.20f, stroke)
                canvas.drawLine(cx + dir * s * 0.52f, cy - s * 0.34f, cx + dir * s * 0.66f, cy - s * 0.04f, stroke)
                canvas.drawLine(cx + dir * s * 0.66f, cy - s * 0.32f, cx + dir * s * 0.46f, cy - s * 0.08f, stroke)
                fill.color = p.secondaryTrim
                canvas.drawCircle(cx + dir * s * 0.58f, cy - s * 0.20f, s * 0.055f, fill)
            }
            CarrionRavenBossVariant.HELHEIM_DEATH_ROC -> {
                // Exposed bleached wing bones & struts
                stroke.color = p.featherHi
                stroke.strokeWidth = ol * 1.45f
                canvas.drawLine(cx + dir * s * 0.16f, cy - s * 0.06f, cx + dir * s * 0.54f, cy - s * 0.40f, stroke)
                canvas.drawLine(cx + dir * s * 0.54f, cy - s * 0.40f, cx + dir * s * 0.96f, cy - s * 0.30f, stroke)
                stroke.strokeWidth = ol * 0.85f
                canvas.drawLine(cx + dir * s * 0.54f, cy - s * 0.40f, cx + dir * s * 0.92f, cy - s * 0.04f, stroke)
                canvas.drawLine(cx + dir * s * 0.54f, cy - s * 0.40f, cx + dir * s * 0.82f, cy + s * 0.20f, stroke)
                stroke.color = p.accentGlow
                stroke.strokeWidth = ol * 0.65f
                canvas.drawLine(cx + dir * s * 0.40f, cy - s * 0.14f, cx + dir * s * 0.76f, cy + s * 0.04f, stroke)
            }
            CarrionRavenBossVariant.FIMBULVETR_STORM_RAVEN -> {
                // Jagged glacier shoulder spikes & crystalline primaries
                for (k in 0..2) {
                    val bx = cx + dir * (s * 0.30f + k * s * 0.18f)
                    val by = cy - s * (0.28f + (if (k == 1) 0.10f else 0.04f))
                    val spike = Path().apply {
                        moveTo(bx - dir * s * 0.06f, by + s * 0.08f)
                        lineTo(bx + dir * s * 0.04f, by - s * 0.18f)
                        lineTo(bx + dir * s * 0.10f, by + s * 0.06f)
                        close()
                    }
                    fill.color = p.featherHi
                    canvas.drawPath(spike, fill)
                    stroke.color = p.outline
                    stroke.strokeWidth = ol * 0.75f
                    canvas.drawPath(spike, stroke)
                }
            }
            CarrionRavenBossVariant.VALHALLA_BLOOD_ROC -> {
                // Riveted iron wing pauldrons + crimson slashes
                val plate = Path().apply {
                    moveTo(cx + dir * s * 0.16f, cy - s * 0.16f)
                    lineTo(cx + dir * s * 0.54f, cy - s * 0.42f)
                    lineTo(cx + dir * s * 0.62f, cy - s * 0.14f)
                    lineTo(cx + dir * s * 0.24f, cy + s * 0.04f)
                    close()
                }
                fill.color = p.secondaryTrim
                canvas.drawPath(plate, fill)
                stroke.color = p.outline
                stroke.strokeWidth = ol * 0.9f
                canvas.drawPath(plate, stroke)
                fill.color = p.accentGlow
                canvas.drawCircle(cx + dir * s * 0.88f, cy - s * 0.24f, s * 0.055f, fill)
                canvas.drawCircle(cx + dir * s * 0.82f, cy + s * 0.16f, s * 0.045f, fill)
            }
            CarrionRavenBossVariant.MUSPEL_ASH_PHOENIX -> {
                // Molten wing ribs & blazing feather tips
                stroke.color = p.accentGlow
                stroke.strokeWidth = ol * 1.25f
                canvas.drawLine(cx + dir * s * 0.20f, cy - s * 0.06f, cx + dir * s * 0.94f, cy - s * 0.30f, stroke)
                canvas.drawLine(cx + dir * s * 0.36f, cy - s * 0.10f, cx + dir * s * 0.94f, cy - s * 0.02f, stroke)
                stroke.color = p.secondaryTrim
                stroke.strokeWidth = ol * 0.65f
                canvas.drawLine(cx + dir * s * 0.24f, cy - s * 0.08f, cx + dir * s * 0.88f, cy - s * 0.28f, stroke)
            }
        }
    }

    private fun drawBossTorso(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: RavenBossPalette,
        variant: CarrionRavenBossVariant
    ) {
        val bodyRect = RectF(cx - s * 0.26f, cy - s * 0.22f, cx + s * 0.26f, cy + s * 0.34f)
        fill.color = p.bodyMid
        canvas.drawOval(bodyRect, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol
        canvas.drawOval(bodyRect, stroke)

        // Chest boss emblem / core / ribcage
        when (variant) {
            CarrionRavenBossVariant.HELHEIM_DEATH_ROC -> {
                drawProposalRadialGlow(canvas, glow, cx, cy + s * 0.08f, s * 0.24f, withProposalAlpha(p.accentGlow, 170))
                stroke.color = p.featherHi
                stroke.strokeWidth = ol * 0.85f
                for (r in -1..1) {
                    val ry = cy + s * (0.04f + r * 0.08f)
                    canvas.drawArc(RectF(cx - s * 0.16f, ry - s * 0.05f, cx + s * 0.16f, ry + s * 0.06f), 15f, 150f, false, stroke)
                }
            }
            CarrionRavenBossVariant.DREAD_RAVEN_KING -> {
                // Skull talisman on gold chest chain
                stroke.color = p.secondaryTrim
                stroke.strokeWidth = ol * 0.75f
                canvas.drawArc(RectF(cx - s * 0.20f, cy - s * 0.16f, cx + s * 0.20f, cy + s * 0.12f), 20f, 140f, false, stroke)
                fill.color = AndroidColor.parseColor("#DDD7C5")
                canvas.drawCircle(cx, cy + s * 0.09f, s * 0.075f, fill)
                stroke.color = p.outline
                stroke.strokeWidth = ol * 0.7f
                canvas.drawCircle(cx, cy + s * 0.09f, s * 0.075f, stroke)
                fill.color = p.eyeColor
                canvas.drawCircle(cx - s * 0.025f, cy + s * 0.08f, s * 0.018f, fill)
                canvas.drawCircle(cx + s * 0.025f, cy + s * 0.08f, s * 0.018f, fill)
            }
            else -> {
                // Glowing chest rune / fire core
                drawProposalRadialGlow(canvas, glow, cx, cy + s * 0.06f, s * 0.20f, withProposalAlpha(p.accentGlow, 130))
                fill.color = p.secondaryTrim
                val diamond = Path().apply {
                    moveTo(cx, cy - s * 0.04f)
                    lineTo(cx + s * 0.08f, cy + s * 0.07f)
                    lineTo(cx, cy + s * 0.18f)
                    lineTo(cx - s * 0.08f, cy + s * 0.07f)
                    close()
                }
                canvas.drawPath(diamond, fill)
                stroke.color = p.outline
                stroke.strokeWidth = ol * 0.7f
                canvas.drawPath(diamond, stroke)
            }
        }
    }

    private fun drawBossTalons(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: RavenBossPalette,
        variant: CarrionRavenBossVariant
    ) {
        val talonColor = if (variant == CarrionRavenBossVariant.VALHALLA_BLOOD_ROC) p.accentGlow else p.beakColor
        for (dir in listOf(-1f, 1f)) {
            val tx = cx + dir * s * 0.14f
            val ty = cy + s * 0.30f
            for (c in -1..1) {
                stroke.color = p.outline
                stroke.strokeWidth = ol * 1.15f
                canvas.drawLine(tx, ty, tx + c * s * 0.07f + dir * s * 0.03f, ty + s * 0.15f, stroke)
                stroke.color = talonColor
                stroke.strokeWidth = ol * 0.65f
                canvas.drawLine(tx, ty, tx + c * s * 0.07f + dir * s * 0.03f, ty + s * 0.15f, stroke)
            }
        }
    }

    private fun drawBossHeadAndCrown(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: RavenBossPalette,
        variant: CarrionRavenBossVariant
    ) {
        val headCy = cy - s * 0.32f
        val headR = s * 0.21f

        // Head
        fill.color = if (variant == CarrionRavenBossVariant.HELHEIM_DEATH_ROC) p.featherHi else p.bodyDark
        canvas.drawCircle(cx, headCy, headR, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol
        canvas.drawCircle(cx, headCy, headR, stroke)

        // Heavy predatory boss beak
        val beak = Path().apply {
            moveTo(cx - s * 0.09f, headCy + s * 0.04f)
            lineTo(cx + s * 0.09f, headCy + s * 0.04f)
            lineTo(cx, headCy + s * 0.30f)
            close()
        }
        fill.color = p.beakColor
        canvas.drawPath(beak, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol * 0.9f
        canvas.drawPath(beak, stroke)

        // Glowing eyes
        for (dir in listOf(-1f, 1f)) {
            val ex = cx + dir * s * 0.085f
            val ey = headCy - s * 0.01f
            drawProposalRadialGlow(canvas, glow, ex, ey, s * 0.09f, withProposalAlpha(p.eyeColor, 175))
            fill.color = p.eyeColor
            canvas.drawCircle(ex, ey, s * 0.036f, fill)
        }

        // Regal Boss Crown / Horns / Crest
        val crownPath = Path().apply {
            moveTo(cx - s * 0.19f, headCy - s * 0.12f)
            lineTo(cx - s * 0.24f, headCy - s * 0.36f)
            lineTo(cx - s * 0.09f, headCy - s * 0.22f)
            lineTo(cx, headCy - s * 0.44f)
            lineTo(cx + s * 0.09f, headCy - s * 0.22f)
            lineTo(cx + s * 0.24f, headCy - s * 0.36f)
            lineTo(cx + s * 0.19f, headCy - s * 0.12f)
            close()
        }
        fill.color = when (variant) {
            CarrionRavenBossVariant.DREAD_RAVEN_KING, CarrionRavenBossVariant.HUGINN_SOVEREIGN -> p.secondaryTrim
            CarrionRavenBossVariant.FIMBULVETR_STORM_RAVEN -> p.featherHi
            CarrionRavenBossVariant.MUSPEL_ASH_PHOENIX -> p.accentGlow
            else -> p.secondaryTrim
        }
        canvas.drawPath(crownPath, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol * 0.9f
        canvas.drawPath(crownPath, stroke)

        // Crown jewel
        fill.color = p.accentGlow
        canvas.drawCircle(cx, headCy - s * 0.22f, s * 0.042f, fill)
    }

    private fun drawOrbitingRelics(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: RavenBossPalette,
        variant: CarrionRavenBossVariant
    ) {
        val positions = listOf(
            -0.78f to 0.44f,
            0.78f to 0.44f,
            -0.62f to -0.62f,
            0.62f to -0.62f
        )
        positions.forEachIndexed { idx, (ox, oy) ->
            val px = cx + ox * s
            val py = cy + oy * s
            if (variant == CarrionRavenBossVariant.HELHEIM_DEATH_ROC && idx < 2) {
                // Orbiting spectral skulls
                drawProposalRadialGlow(canvas, glow, px, py, s * 0.14f, withProposalAlpha(p.accentGlow, 140))
                fill.color = p.featherHi
                canvas.drawCircle(px, py, s * 0.07f, fill)
                stroke.color = p.outline
                stroke.strokeWidth = ol * 0.7f
                canvas.drawCircle(px, py, s * 0.07f, stroke)
            } else {
                // Sharp hovering boss feathers / shards
                val shard = Path().apply {
                    moveTo(px, py - s * 0.09f)
                    lineTo(px + s * 0.04f, py + s * 0.02f)
                    lineTo(px, py + s * 0.09f)
                    lineTo(px - s * 0.04f, py + s * 0.02f)
                    close()
                }
                fill.color = if (idx % 2 == 0) p.accentGlow else p.secondaryTrim
                canvas.drawPath(shard, fill)
                stroke.color = p.outline
                stroke.strokeWidth = ol * 0.65f
                canvas.drawPath(shard, stroke)
            }
        }
    }
}
