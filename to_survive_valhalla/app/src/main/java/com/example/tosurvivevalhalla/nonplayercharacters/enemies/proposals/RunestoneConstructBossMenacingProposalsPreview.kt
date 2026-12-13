package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

enum class RunestoneBossMenacingVariant {
    BLOOD_RUNE_EXECUTIONER,
    ABYSSAL_VOID_MONOLITH,
    SHATTERED_CALDERA_BEHEMOTH,
    HELHEIM_CAGE_WARDEN,
    JOTUNHEIM_RIME_REAPER,
    BLIGHTED_PLAGUE_MONOLITH
}

private val runestoneBossMenacingSpecs = listOf(
    ProposalVariantCardSpec(
        variant = RunestoneBossMenacingVariant.BLOOD_RUNE_EXECUTIONER,
        title = "B7. KRVAVÝ RUNOVÝ KAT (Blood-Rune Executioner)",
        subtitle = "Rozštiepený čadič s krvavými runami, katovská ostnatá koruna, zabodnuté kopije a reťazové sekáče",
        swatches = listOf(0xFF141114, 0xFF3A2D32, 0xFF991B1B, 0xFFFF2E2E),
        accentBorder = Color(0xFFEF4444)
    ),
    ProposalVariantCardSpec(
        variant = RunestoneBossMenacingVariant.ABYSSAL_VOID_MONOLITH,
        title = "B8. PRIEPASTNÝ MONOLIT (Abyssal Void-Monolith)",
        subtitle = "Čierne obsidiánové úlomky okolo fialovej čiernej diery, 3 zvislé oči, dýkové runy a blesky",
        swatches = listOf(0xFF0B0714, 0xFF281945, 0xFF9333EA, 0xFFE9D5FF),
        accentBorder = Color(0xFFA855F7)
    ),
    ProposalVariantCardSpec(
        variant = RunestoneBossMenacingVariant.SHATTERED_CALDERA_BEHEMOTH,
        title = "B9. ROZŠTIEPENÝ SURTROV KOLOS (Caldera Behemoth)",
        subtitle = "Pukajúci vulkanický kolos s démonskými rohmi, ohnivou papuľou pece a lávovými drvičmi",
        swatches = listOf(0xFF140A08, 0xFF3B1A12, 0xFFFF5714, 0xFFFEF08A),
        accentBorder = Color(0xFFFF5714)
    ),
    ProposalVariantCardSpec(
        variant = RunestoneBossMenacingVariant.HELHEIM_CAGE_WARDEN,
        title = "B10. HELHEIMSKÝ KLIETKOVÝ GOLEM (Cage-Warden)",
        subtitle = "Mrežovaná železná klietka duší s uväznenými lebkami v hrudi, okovy a kosákové monolity",
        swatches = listOf(0xFF0E1619, 0xFF293B40, 0xFFE2DCCB, 0xFF14B8A6),
        accentBorder = Color(0xFF2DD4BF)
    ),
    ProposalVariantCardSpec(
        variant = RunestoneBossMenacingVariant.JOTUNHEIM_RIME_REAPER,
        title = "B11. MRAZIVÝ TRHAČ (Jotunheim Rime-Reaper)",
        subtitle = "Ostré asymetrické ľadovcové čepele, krutá ľadová maska, sekerové päste a úlomky mrazu",
        swatches = listOf(0xFF0B1929, 0xFF2B5882, 0xFF7DD3FC, 0xFFF0F9FF),
        accentBorder = Color(0xFF38BDF8)
    ),
    ProposalVariantCardSpec(
        variant = RunestoneBossMenacingVariant.BLIGHTED_PLAGUE_MONOLITH,
        title = "B12. PRASTARÝ MOROVÝ OBELISK (Plague-Monolith)",
        subtitle = "Žulový horor prerastený tŕnitými koreňmi, lebka jeleňa v korune a kvapkajúci zelený jed",
        swatches = listOf(0xFF121A10, 0xFF38472F, 0xFF6B4C35, 0xFF84CC16, 0xFFD9F99D),
        accentBorder = Color(0xFF84CC16)
    )
)

@Preview(name = "Runový Golem Boss Hrozivé (B7-B12)", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 920, heightDp = 820)
@Composable
fun RunestoneBossMenacingAllProposalsPreview() {
    val renderer = RunestoneBossMenacingRenderer()
    ProposalSixGridScreen(
        headerTitle = "RUNOVÝ GOLEM BOSS — HROZIVÁ SÉRIA (B7–B12)",
        cards = runestoneBossMenacingSpecs
    ) { canvas, cx, cy, size, variant ->
        renderer.drawVariant(canvas, cx, cy, size, variant)
    }
}

@Preview(name = "Golem Boss B7", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneBossVariant7Preview() = ProposalSingleScreen(runestoneBossMenacingSpecs[0], RunestoneBossMenacingRenderer()::drawVariant)

@Preview(name = "Golem Boss B8", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneBossVariant8Preview() = ProposalSingleScreen(runestoneBossMenacingSpecs[1], RunestoneBossMenacingRenderer()::drawVariant)

@Preview(name = "Golem Boss B9", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneBossVariant9Preview() = ProposalSingleScreen(runestoneBossMenacingSpecs[2], RunestoneBossMenacingRenderer()::drawVariant)

@Preview(name = "Golem Boss B10", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneBossVariant10Preview() = ProposalSingleScreen(runestoneBossMenacingSpecs[3], RunestoneBossMenacingRenderer()::drawVariant)

@Preview(name = "Golem Boss B11", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneBossVariant11Preview() = ProposalSingleScreen(runestoneBossMenacingSpecs[4], RunestoneBossMenacingRenderer()::drawVariant)

@Preview(name = "Golem Boss B12", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneBossVariant12Preview() = ProposalSingleScreen(runestoneBossMenacingSpecs[5], RunestoneBossMenacingRenderer()::drawVariant)

private data class MenacingGolemPalette(
    val rockShadow: Int,
    val rockMid: Int,
    val rockEdge: Int,
    val energyOuter: Int,
    val energyHot: Int,
    val ironOrBone: Int,
    val outline: Int = AndroidColor.parseColor("#07080A")
)

private class RunestoneBossMenacingRenderer {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private fun palette(v: RunestoneBossMenacingVariant) = when (v) {
        RunestoneBossMenacingVariant.BLOOD_RUNE_EXECUTIONER -> MenacingGolemPalette(
            rockShadow = AndroidColor.parseColor("#141114"),
            rockMid = AndroidColor.parseColor("#33292E"),
            rockEdge = AndroidColor.parseColor("#54454D"),
            energyOuter = AndroidColor.parseColor("#DC2626"),
            energyHot = AndroidColor.parseColor("#FCA5A5"),
            ironOrBone = AndroidColor.parseColor("#71717A")
        )
        RunestoneBossMenacingVariant.ABYSSAL_VOID_MONOLITH -> MenacingGolemPalette(
            rockShadow = AndroidColor.parseColor("#0A0612"),
            rockMid = AndroidColor.parseColor("#24173D"),
            rockEdge = AndroidColor.parseColor("#473070"),
            energyOuter = AndroidColor.parseColor("#9333EA"),
            energyHot = AndroidColor.parseColor("#F3E8FF"),
            ironOrBone = AndroidColor.parseColor("#C084FC")
        )
        RunestoneBossMenacingVariant.SHATTERED_CALDERA_BEHEMOTH -> MenacingGolemPalette(
            rockShadow = AndroidColor.parseColor("#140907"),
            rockMid = AndroidColor.parseColor("#361A14"),
            rockEdge = AndroidColor.parseColor("#5C2B1E"),
            energyOuter = AndroidColor.parseColor("#FF5714"),
            energyHot = AndroidColor.parseColor("#FEF08A"),
            ironOrBone = AndroidColor.parseColor("#EA580C")
        )
        RunestoneBossMenacingVariant.HELHEIM_CAGE_WARDEN -> MenacingGolemPalette(
            rockShadow = AndroidColor.parseColor("#0D1518"),
            rockMid = AndroidColor.parseColor("#26383D"),
            rockEdge = AndroidColor.parseColor("#485F66"),
            energyOuter = AndroidColor.parseColor("#14B8A6"),
            energyHot = AndroidColor.parseColor("#CCFBF1"),
            ironOrBone = AndroidColor.parseColor("#E2DCCB")
        )
        RunestoneBossMenacingVariant.JOTUNHEIM_RIME_REAPER -> MenacingGolemPalette(
            rockShadow = AndroidColor.parseColor("#0A1726"),
            rockMid = AndroidColor.parseColor("#22496E"),
            rockEdge = AndroidColor.parseColor("#7DD3FC"),
            energyOuter = AndroidColor.parseColor("#38BDF8"),
            energyHot = AndroidColor.parseColor("#FFFFFF"),
            ironOrBone = AndroidColor.parseColor("#E0F2FE")
        )
        RunestoneBossMenacingVariant.BLIGHTED_PLAGUE_MONOLITH -> MenacingGolemPalette(
            rockShadow = AndroidColor.parseColor("#11190F"),
            rockMid = AndroidColor.parseColor("#314029"),
            rockEdge = AndroidColor.parseColor("#526645"),
            energyOuter = AndroidColor.parseColor("#84CC16"),
            energyHot = AndroidColor.parseColor("#ECFCCB"),
            ironOrBone = AndroidColor.parseColor("#DDD6C2")
        )
    }

    fun drawVariant(canvas: Canvas, cx: Float, cy: Float, size: Float, variant: RunestoneBossMenacingVariant) {
        val p = palette(variant)
        val s = size * 0.50f
        val ol = (s * 0.044f).coerceAtLeast(1.8f)

        // Violent shattered tectonic ground crater + glowing fissures
        drawShatteredGroundCrater(canvas, cx, cy + s * 0.54f, s, ol, p)

        // Back dread glow & jagged energy lightning arcs
        drawProposalRadialGlow(canvas, glow, cx, cy - s * 0.04f, s * 0.96f, withProposalAlpha(p.energyOuter, 95))
        drawJaggedLightningArcs(canvas, cx, cy, s, ol, p)

        // Towering jagged shoulder spires behind torso (creates menacing hunched silhouette)
        drawMenacingShoulderSpires(canvas, cx, cy, s, ol, p, variant, -1f)
        drawMenacingShoulderSpires(canvas, cx, cy, s, ol, p, variant, 1f)

        // Fractured lower floating monolith tail / shackles
        drawShatteredLowerCore(canvas, cx, cy, s, ol, p)

        // Split-open jagged monolith torso with blazing interior chasm / cage / singularity
        drawShatteredTorso(canvas, cx, cy, s, ol, p, variant)

        // Colossal weaponized crusher arms (chained cleavers, ice-axes, magma crushers, scythe-stones)
        drawWeaponizedCrusherArm(canvas, cx, cy, s, ol, p, variant, -1f)
        drawWeaponizedCrusherArm(canvas, cx, cy, s, ol, p, variant, 1f)

        // Terrifying horned / skull-fused monolith head with slanted visor & furnace maw
        drawMenacingHead(canvas, cx, cy, s, ol, p, variant)

        // Orbiting razor rune-daggers / shattered debris
        drawRazorDebris(canvas, cx, cy, s, ol, p, variant)
    }

    private fun drawShatteredGroundCrater(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: MenacingGolemPalette
    ) {
        drawBossGroundAura(canvas, glow, stroke, cx, cy, s * 0.94f, s * 0.28f, p.energyOuter, 10)
        // Jagged radial earth cracks
        val crackAngles = listOf(-2.7f, -2.0f, -1.1f, -0.35f, 0.35f, 1.15f, 2.05f, 2.75f)
        for (ang in crackAngles) {
            val cos = kotlin.math.cos(ang).toFloat()
            val sin = kotlin.math.sin(ang).toFloat()
            val crack = Path().apply {
                moveTo(cx + cos * s * 0.28f, cy + sin * s * 0.09f)
                lineTo(cx + cos * s * 0.62f + sin * s * 0.06f, cy + sin * s * 0.19f)
                lineTo(cx + cos * s * 0.96f, cy + sin * s * 0.29f)
            }
            stroke.color = p.outline
            stroke.strokeWidth = ol * 1.3f
            canvas.drawPath(crack, stroke)
            stroke.color = p.energyOuter
            stroke.strokeWidth = ol * 0.55f
            canvas.drawPath(crack, stroke)
        }
    }

    private fun drawJaggedLightningArcs(canvas: Canvas, cx: Float, cy: Float, s: Float, ol: Float, p: MenacingGolemPalette) {
        for (dir in listOf(-1f, 1f)) {
            val arc = Path().apply {
                moveTo(cx + dir * s * 0.16f, cy - s * 0.02f)
                lineTo(cx + dir * s * 0.42f, cy - s * 0.18f)
                lineTo(cx + dir * s * 0.52f, cy + s * 0.02f)
                lineTo(cx + dir * s * 0.74f, cy + s * 0.14f)
            }
            stroke.color = p.energyOuter
            stroke.strokeWidth = ol * 1.45f
            canvas.drawPath(arc, stroke)
            stroke.color = p.energyHot
            stroke.strokeWidth = ol * 0.55f
            canvas.drawPath(arc, stroke)
        }
    }

    private fun drawMenacingShoulderSpires(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: MenacingGolemPalette,
        variant: RunestoneBossMenacingVariant,
        dir: Float
    ) {
        val spire = Path().apply {
            moveTo(cx + dir * s * 0.24f, cy - s * 0.28f)
            lineTo(cx + dir * s * 0.54f, cy - s * 0.76f)
            lineTo(cx + dir * s * 0.66f, cy - s * 0.50f)
            lineTo(cx + dir * s * 0.86f, cy - s * 0.58f)
            lineTo(cx + dir * s * 0.68f, cy - s * 0.08f)
            lineTo(cx + dir * s * 0.30f, cy - s * 0.02f)
            close()
        }
        fill.color = p.rockShadow
        canvas.drawPath(spire, fill)

        // Sharp lit bevel facet
        val facet = Path().apply {
            moveTo(cx + dir * s * 0.30f, cy - s * 0.28f)
            lineTo(cx + dir * s * 0.54f, cy - s * 0.72f)
            lineTo(cx + dir * s * 0.56f, cy - s * 0.24f)
            close()
        }
        fill.color = p.rockEdge
        canvas.drawPath(facet, fill)

        stroke.color = p.outline
        stroke.strokeWidth = ol * 1.05f
        canvas.drawPath(spire, stroke)

        // Glowing jagged fracture running up shoulder spire
        stroke.color = p.energyOuter
        stroke.strokeWidth = ol * 0.8f
        canvas.drawLine(cx + dir * s * 0.36f, cy - s * 0.16f, cx + dir * s * 0.54f, cy - s * 0.56f, stroke)
        canvas.drawLine(cx + dir * s * 0.54f, cy - s * 0.34f, cx + dir * s * 0.74f, cy - s * 0.48f, stroke)

        // Impaled Viking weapons for Blood-Rune Executioner
        if (variant == RunestoneBossMenacingVariant.BLOOD_RUNE_EXECUTIONER) {
            stroke.color = AndroidColor.parseColor("#78523A")
            stroke.strokeWidth = ol * 1.15f
            canvas.drawLine(cx + dir * s * 0.44f, cy - s * 0.46f, cx + dir * s * 0.88f, cy - s * 0.82f, stroke)
            fill.color = p.ironOrBone
            val spearHead = Path().apply {
                moveTo(cx + dir * s * 0.84f, cy - s * 0.78f)
                lineTo(cx + dir * s * 0.96f, cy - s * 0.88f)
                lineTo(cx + dir * s * 0.80f, cy - s * 0.86f)
                close()
            }
            canvas.drawPath(spearHead, fill)
        }
    }

    private fun drawShatteredLowerCore(canvas: Canvas, cx: Float, cy: Float, s: Float, ol: Float, p: MenacingGolemPalette) {
        val tail = Path().apply {
            moveTo(cx - s * 0.24f, cy + s * 0.22f)
            lineTo(cx + s * 0.24f, cy + s * 0.22f)
            lineTo(cx + s * 0.12f, cy + s * 0.56f)
            lineTo(cx, cy + s * 0.68f)
            lineTo(cx - s * 0.12f, cy + s * 0.56f)
            close()
        }
        fill.color = p.rockShadow
        canvas.drawPath(tail, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol
        canvas.drawPath(tail, stroke)

        // Dangling iron shackles beneath waist
        stroke.color = p.ironOrBone
        stroke.strokeWidth = ol * 0.85f
        for (dir in listOf(-1f, 1f)) {
            canvas.drawLine(cx + dir * s * 0.18f, cy + s * 0.28f, cx + dir * s * 0.26f, cy + s * 0.54f, stroke)
            canvas.drawCircle(cx + dir * s * 0.27f, cy + s * 0.56f, s * 0.035f, stroke)
        }
    }

    private fun drawShatteredTorso(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: MenacingGolemPalette,
        variant: RunestoneBossMenacingVariant
    ) {
        // Blazing inner core cavern visible behind fractured rock plates
        drawProposalRadialGlow(canvas, glow, cx, cy - s * 0.02f, s * 0.44f, withProposalAlpha(p.energyOuter, 215))
        fill.color = if (variant == RunestoneBossMenacingVariant.ABYSSAL_VOID_MONOLITH) AndroidColor.parseColor("#080312") else p.energyOuter
        canvas.drawOval(RectF(cx - s * 0.28f, cy - s * 0.24f, cx + s * 0.28f, cy + s * 0.24f), fill)

        // Left & Right jagged cracked rib-slabs framing the burning interior chasm
        for (dir in listOf(-1f, 1f)) {
            val slab = Path().apply {
                moveTo(cx + dir * s * 0.12f, cy - s * 0.34f)
                lineTo(cx + dir * s * 0.46f, cy - s * 0.28f)
                lineTo(cx + dir * s * 0.52f, cy + s * 0.06f)
                lineTo(cx + dir * s * 0.32f, cy + s * 0.30f)
                lineTo(cx + dir * s * 0.14f, cy + s * 0.22f)
                lineTo(cx + dir * s * 0.24f, cy + s * 0.04f)
                lineTo(cx + dir * s * 0.16f, cy - s * 0.12f)
                close()
            }
            fill.color = p.rockMid
            canvas.drawPath(slab, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 1.05f
            canvas.drawPath(slab, stroke)

            // Jagged glowing chest fissure
            stroke.color = p.energyHot
            stroke.strokeWidth = ol * 0.65f
            canvas.drawLine(cx + dir * s * 0.24f, cy - s * 0.20f, cx + dir * s * 0.42f, cy - s * 0.08f, stroke)
            canvas.drawLine(cx + dir * s * 0.42f, cy - s * 0.08f, cx + dir * s * 0.32f, cy + s * 0.16f, stroke)
        }

        // Variant-specific horrifying chest interior
        when (variant) {
            RunestoneBossMenacingVariant.HELHEIM_CAGE_WARDEN -> {
                // Trapped screaming skull behind vertical iron cage bars!
                fill.color = p.ironOrBone
                canvas.drawCircle(cx, cy - s * 0.02f, s * 0.12f, fill)
                stroke.color = p.outline
                stroke.strokeWidth = ol * 0.8f
                canvas.drawCircle(cx, cy - s * 0.02f, s * 0.12f, stroke)
                fill.color = p.outline
                canvas.drawCircle(cx - s * 0.04f, cy - s * 0.04f, s * 0.024f, fill)
                canvas.drawCircle(cx + s * 0.04f, cy - s * 0.04f, s * 0.024f, fill)
                canvas.drawOval(RectF(cx - s * 0.035f, cy + s * 0.01f, cx + s * 0.035f, cy + s * 0.07f), fill)
                // Iron cage bars
                stroke.color = AndroidColor.parseColor("#52525B")
                stroke.strokeWidth = ol * 0.9f
                for (bx in listOf(-0.10f, 0f, 0.10f)) {
                    canvas.drawLine(cx + bx * s, cy - s * 0.20f, cx + bx * s, cy + s * 0.20f, stroke)
                }
            }
            RunestoneBossMenacingVariant.ABYSSAL_VOID_MONOLITH -> {
                // Swirling black hole singularity ringed in blinding violet
                stroke.color = p.energyHot
                stroke.strokeWidth = ol * 1.1f
                canvas.drawCircle(cx, cy - s * 0.01f, s * 0.17f, stroke)
                fill.color = AndroidColor.parseColor("#040208")
                canvas.drawCircle(cx, cy - s * 0.01f, s * 0.12f, fill)
            }
            else -> {
                // Jagged furnace core crystal with vertical slit
                val core = Path().apply {
                    moveTo(cx, cy - s * 0.22f)
                    lineTo(cx + s * 0.13f, cy - s * 0.02f)
                    lineTo(cx, cy + s * 0.20f)
                    lineTo(cx - s * 0.13f, cy - s * 0.02f)
                    close()
                }
                fill.color = p.energyHot
                canvas.drawPath(core, fill)
                stroke.color = p.outline
                stroke.strokeWidth = ol * 0.75f
                canvas.drawPath(core, stroke)
            }
        }
    }

    private fun drawWeaponizedCrusherArm(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: MenacingGolemPalette,
        variant: RunestoneBossMenacingVariant,
        dir: Float
    ) {
        val fx = cx + dir * s * 0.74f
        val fy = cy + s * 0.20f

        // Heavy iron chain tethering forearm to shoulder
        stroke.color = p.outline
        stroke.strokeWidth = ol * 1.4f
        canvas.drawLine(cx + dir * s * 0.56f, cy - s * 0.12f, fx, fy - s * 0.12f, stroke)
        stroke.color = p.ironOrBone
        stroke.strokeWidth = ol * 0.7f
        canvas.drawLine(cx + dir * s * 0.56f, cy - s * 0.12f, fx, fy - s * 0.12f, stroke)

        // Massive jagged weapon-gauntlet (cleaver / ice-axe / crusher claw)
        val fist = Path().apply {
            moveTo(fx - dir * s * 0.16f, fy - s * 0.20f)
            lineTo(fx + dir * s * 0.16f, fy - s * 0.26f)
            lineTo(fx + dir * s * 0.26f, fy + s * 0.04f)
            lineTo(fx + dir * s * 0.18f, fy + s * 0.34f)
            lineTo(fx + dir * s * 0.02f, fy + s * 0.20f)
            lineTo(fx - dir * s * 0.08f, fy + s * 0.34f)
            lineTo(fx - dir * s * 0.22f, fy + s * 0.10f)
            close()
        }
        fill.color = if (variant == RunestoneBossMenacingVariant.JOTUNHEIM_RIME_REAPER) p.rockEdge else p.rockShadow
        canvas.drawPath(fist, fill)

        // Glowing jagged blade edge
        val edge = Path().apply {
            moveTo(fx + dir * s * 0.16f, fy - s * 0.24f)
            lineTo(fx + dir * s * 0.26f, fy + s * 0.04f)
            lineTo(fx + dir * s * 0.18f, fy + s * 0.34f)
        }
        stroke.color = p.energyOuter
        stroke.strokeWidth = ol * 1.25f
        canvas.drawPath(edge, stroke)

        stroke.color = p.outline
        stroke.strokeWidth = ol
        canvas.drawPath(fist, stroke)

        // Glowing gauntlet core
        fill.color = p.energyHot
        canvas.drawCircle(fx, fy + s * 0.02f, s * 0.055f, fill)
    }

    private fun drawMenacingHead(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: MenacingGolemPalette,
        variant: RunestoneBossMenacingVariant
    ) {
        val hy = cy - s * 0.44f

        // Curved demon / iron executioner horns framing the head
        for (dir in listOf(-1f, 1f)) {
            val horn = Path().apply {
                moveTo(cx + dir * s * 0.16f, hy - s * 0.14f)
                quadTo(cx + dir * s * 0.44f, hy - s * 0.28f, cx + dir * s * 0.30f, hy - s * 0.56f)
                quadTo(cx + dir * s * 0.22f, hy - s * 0.30f, cx + dir * s * 0.06f, hy - s * 0.22f)
                close()
            }
            fill.color = when (variant) {
                RunestoneBossMenacingVariant.SHATTERED_CALDERA_BEHEMOTH -> p.energyOuter
                RunestoneBossMenacingVariant.BLIGHTED_PLAGUE_MONOLITH -> p.ironOrBone
                else -> p.ironOrBone
            }
            canvas.drawPath(horn, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.9f
            canvas.drawPath(horn, stroke)
        }

        // Sharp angular armored monolith helm / skull face
        val head = Path().apply {
            moveTo(cx, hy - s * 0.28f)
            lineTo(cx + s * 0.24f, hy - s * 0.12f)
            lineTo(cx + s * 0.18f, hy + s * 0.18f)
            lineTo(cx, hy + s * 0.28f)
            lineTo(cx - s * 0.18f, hy + s * 0.18f)
            lineTo(cx - s * 0.24f, hy - s * 0.12f)
            close()
        }
        fill.color = if (variant == RunestoneBossMenacingVariant.BLIGHTED_PLAGUE_MONOLITH) p.ironOrBone else p.rockShadow
        canvas.drawPath(head, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol * 1.05f
        canvas.drawPath(head, stroke)

        // Terrifying eyes: 3 vertical abyssal eyes for Void, or sharply slanted predatory glare slits
        drawProposalRadialGlow(canvas, glow, cx, hy - s * 0.02f, s * 0.24f, withProposalAlpha(p.energyOuter, 180))
        if (variant == RunestoneBossMenacingVariant.ABYSSAL_VOID_MONOLITH) {
            fill.color = p.energyHot
            for (eyOff in listOf(-0.12f, 0.0f, 0.12f)) {
                canvas.drawOval(RectF(cx - s * 0.07f, hy + eyOff * s - s * 0.028f, cx + s * 0.07f, hy + eyOff * s + s * 0.028f), fill)
            }
        } else {
            // Fierce V-slanted glowing eye slits
            for (dir in listOf(-1f, 1f)) {
                val eye = Path().apply {
                    moveTo(cx + dir * s * 0.03f, hy + s * 0.01f)
                    lineTo(cx + dir * s * 0.17f, hy - s * 0.08f)
                    lineTo(cx + dir * s * 0.14f, hy + s * 0.03f)
                    close()
                }
                fill.color = p.energyHot
                canvas.drawPath(eye, fill)
            }
            // Jagged furnace / skull jaw grille
            stroke.color = p.energyOuter
            stroke.strokeWidth = ol * 0.7f
            canvas.drawLine(cx - s * 0.10f, hy + s * 0.13f, cx - s * 0.04f, hy + s * 0.18f, stroke)
            canvas.drawLine(cx - s * 0.04f, hy + s * 0.18f, cx + s * 0.04f, hy + s * 0.18f, stroke)
            canvas.drawLine(cx + s * 0.04f, hy + s * 0.18f, cx + s * 0.10f, hy + s * 0.13f, stroke)
        }
    }

    private fun drawRazorDebris(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: MenacingGolemPalette,
        variant: RunestoneBossMenacingVariant
    ) {
        val spots = listOf(-0.88f to -0.18f, 0.88f to -0.18f, -0.56f to -0.78f, 0.56f to -0.78f)
        for ((ox, oy) in spots) {
            val px = cx + ox * s
            val py = cy + oy * s
            val dagger = Path().apply {
                moveTo(px, py - s * 0.14f)
                lineTo(px + s * 0.055f, py)
                lineTo(px, py + s * 0.14f)
                lineTo(px - s * 0.055f, py)
                close()
            }
            fill.color = if (variant == RunestoneBossMenacingVariant.ABYSSAL_VOID_MONOLITH) p.energyOuter else p.rockMid
            canvas.drawPath(dagger, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.7f
            canvas.drawPath(dagger, stroke)
            fill.color = p.energyHot
            canvas.drawCircle(px, py, s * 0.025f, fill)
        }
    }
}
