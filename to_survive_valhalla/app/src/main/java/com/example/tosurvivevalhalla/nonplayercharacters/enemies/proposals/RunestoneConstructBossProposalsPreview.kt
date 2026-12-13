package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

enum class RunestoneConstructBossVariant {
    ANCIENT_RUNESTONE_TITAN,
    JOTUNHEIM_GLACIER_COLOSSUS,
    MUSPEL_CALDERA_TITAN,
    HELHEIM_BARROW_COLOSSUS,
    YGGDRASIL_ELDER_MONOLITH,
    BIFROST_ARCH_CONSTRUCT
}

private val runestoneBossSpecs = listOf(
    ProposalVariantCardSpec(
        variant = RunestoneConstructBossVariant.ANCIENT_RUNESTONE_TITAN,
        title = "B1. PRASTARÝ RUNOVÝ TITÁN (Ancient Titan)",
        subtitle = "Korunovaný žulový monolit, 4 orbitujúce runové obelisky, zafírové jadro a runový kruh",
        swatches = listOf(0xFF1F2329, 0xFF4F5763, 0xFF4A6B3F, 0xFF3B82F6, 0xFF93C5FD),
        accentBorder = Color(0xFF3B82F6)
    ),
    ProposalVariantCardSpec(
        variant = RunestoneConstructBossVariant.JOTUNHEIM_GLACIER_COLOSSUS,
        title = "B2. ĽADOVCOVÝ KOLOS (Glacier Colossus)",
        subtitle = "Trojhrotá ľadovcová koruna, kryštálové plecnice, dvojité mrazivé lúče a kryštály ľadu",
        swatches = listOf(0xFF0F2236, 0xFF32658F, 0xFFA8D8EA, 0xFFE0FBFC),
        accentBorder = Color(0xFF7DD3FC)
    ),
    ProposalVariantCardSpec(
        variant = RunestoneConstructBossVariant.MUSPEL_CALDERA_TITAN,
        title = "B3. SOPEČNÝ TITÁN (Muspel Caldera Titan)",
        subtitle = "Rohatý obsidiánový kolos, roztavené kovadlinové päste, sopečné praskliny a solárne jadro",
        swatches = listOf(0xFF170D0C, 0xFF3B1E1A, 0xFFEA580C, 0xFFFDE047),
        accentBorder = Color(0xFFEA580C)
    ),
    ProposalVariantCardSpec(
        variant = RunestoneConstructBossVariant.HELHEIM_BARROW_COLOSSUS,
        title = "B4. STRÁŽCA MOHÝL (Helheim Barrow-Colossus)",
        subtitle = "Železná koruna, hrubé reťaze okolo menhiru, lebkové plecnice a tyrkysová pec duší",
        swatches = listOf(0xFF121A1D, 0xFF314347, 0xFFDDD7C5, 0xFF2DD4BF),
        accentBorder = Color(0xFF2DD4BF)
    ),
    ProposalVariantCardSpec(
        variant = RunestoneConstructBossVariant.YGGDRASIL_ELDER_MONOLITH,
        title = "B5. SRDCE YGGDRASILU (Yggdrasil Elder)",
        subtitle = "Parohatá koruna z koreňov a vetiev, prastaré menhiry, smaragdovo-zlaté jadro a mach",
        swatches = listOf(0xFF182215, 0xFF4B5942, 0xFF6B4C35, 0xFFA3E635, 0xFFEAB308),
        accentBorder = Color(0xFF84CC16)
    ),
    ProposalVariantCardSpec(
        variant = RunestoneConstructBossVariant.BIFROST_ARCH_CONSTRUCT,
        title = "B6. CISÁRSKY STRÁŽCA BIFROSTU (Arch-Construct)",
        subtitle = "Tmavý asgardský mramor so zlatým brnením, svätožiara Bifrostu a fialovo-zlaté jadro",
        swatches = listOf(0xFF191529, 0xFF453D66, 0xFFD9A13B, 0xFFFDE68A, 0xFFC084FC),
        accentBorder = Color(0xFFD9A13B)
    )
)

@Preview(name = "Runový Golem Boss - Prehľad 6 modelov", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 920, heightDp = 820)
@Composable
fun RunestoneConstructBossAllProposalsPreview() {
    val renderer = RunestoneConstructBossProposalsRenderer()
    ProposalSixGridScreen(
        headerTitle = "RUNOVÝ GOLEM BOSS / RUNESTONE CONSTRUCT BOSS — 6 VIZUÁLNYCH MODELOV",
        cards = runestoneBossSpecs
    ) { canvas, cx, cy, size, variant ->
        renderer.drawVariant(canvas, cx, cy, size, variant)
    }
}

@Preview(name = "Golem Boss B1", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneBossVariant1Preview() = ProposalSingleScreen(runestoneBossSpecs[0], RunestoneConstructBossProposalsRenderer()::drawVariant)

@Preview(name = "Golem Boss B2", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneBossVariant2Preview() = ProposalSingleScreen(runestoneBossSpecs[1], RunestoneConstructBossProposalsRenderer()::drawVariant)

@Preview(name = "Golem Boss B3", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneBossVariant3Preview() = ProposalSingleScreen(runestoneBossSpecs[2], RunestoneConstructBossProposalsRenderer()::drawVariant)

@Preview(name = "Golem Boss B4", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneBossVariant4Preview() = ProposalSingleScreen(runestoneBossSpecs[3], RunestoneConstructBossProposalsRenderer()::drawVariant)

@Preview(name = "Golem Boss B5", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneBossVariant5Preview() = ProposalSingleScreen(runestoneBossSpecs[4], RunestoneConstructBossProposalsRenderer()::drawVariant)

@Preview(name = "Golem Boss B6", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneBossVariant6Preview() = ProposalSingleScreen(runestoneBossSpecs[5], RunestoneConstructBossProposalsRenderer()::drawVariant)

private data class GolemBossPalette(
    val stoneDark: Int,
    val stoneMid: Int,
    val stoneHi: Int,
    val coreOuter: Int,
    val coreInner: Int,
    val trim: Int,
    val outline: Int = AndroidColor.parseColor("#0B0D10")
)

private class RunestoneConstructBossProposalsRenderer {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private fun palette(v: RunestoneConstructBossVariant) = when (v) {
        RunestoneConstructBossVariant.ANCIENT_RUNESTONE_TITAN -> GolemBossPalette(
            stoneDark = AndroidColor.parseColor("#21262D"),
            stoneMid = AndroidColor.parseColor("#525A66"),
            stoneHi = AndroidColor.parseColor("#7E8794"),
            coreOuter = AndroidColor.parseColor("#3B82F6"),
            coreInner = AndroidColor.parseColor("#DBEAFE"),
            trim = AndroidColor.parseColor("#4A6B3F")
        )
        RunestoneConstructBossVariant.JOTUNHEIM_GLACIER_COLOSSUS -> GolemBossPalette(
            stoneDark = AndroidColor.parseColor("#0F2236"),
            stoneMid = AndroidColor.parseColor("#32658F"),
            stoneHi = AndroidColor.parseColor("#A8D8EA"),
            coreOuter = AndroidColor.parseColor("#38BDF8"),
            coreInner = AndroidColor.parseColor("#FFFFFF"),
            trim = AndroidColor.parseColor("#E0FBFC")
        )
        RunestoneConstructBossVariant.MUSPEL_CALDERA_TITAN -> GolemBossPalette(
            stoneDark = AndroidColor.parseColor("#170D0C"),
            stoneMid = AndroidColor.parseColor("#3B1E1A"),
            stoneHi = AndroidColor.parseColor("#5E2D24"),
            coreOuter = AndroidColor.parseColor("#EA580C"),
            coreInner = AndroidColor.parseColor("#FEF08A"),
            trim = AndroidColor.parseColor("#F97316")
        )
        RunestoneConstructBossVariant.HELHEIM_BARROW_COLOSSUS -> GolemBossPalette(
            stoneDark = AndroidColor.parseColor("#121A1D"),
            stoneMid = AndroidColor.parseColor("#314347"),
            stoneHi = AndroidColor.parseColor("#5B6F73"),
            coreOuter = AndroidColor.parseColor("#2DD4BF"),
            coreInner = AndroidColor.parseColor("#CCFBF1"),
            trim = AndroidColor.parseColor("#78716C")
        )
        RunestoneConstructBossVariant.YGGDRASIL_ELDER_MONOLITH -> GolemBossPalette(
            stoneDark = AndroidColor.parseColor("#182215"),
            stoneMid = AndroidColor.parseColor("#4B5942"),
            stoneHi = AndroidColor.parseColor("#6B7D5F"),
            coreOuter = AndroidColor.parseColor("#84CC16"),
            coreInner = AndroidColor.parseColor("#FEF08A"),
            trim = AndroidColor.parseColor("#6B4C35")
        )
        RunestoneConstructBossVariant.BIFROST_ARCH_CONSTRUCT -> GolemBossPalette(
            stoneDark = AndroidColor.parseColor("#191529"),
            stoneMid = AndroidColor.parseColor("#453D66"),
            stoneHi = AndroidColor.parseColor("#6B5F99"),
            coreOuter = AndroidColor.parseColor("#C084FC"),
            coreInner = AndroidColor.parseColor("#FEF3C7"),
            trim = AndroidColor.parseColor("#D9A13B")
        )
    }

    fun drawVariant(canvas: Canvas, cx: Float, cy: Float, size: Float, variant: RunestoneConstructBossVariant) {
        val p = palette(variant)
        val s = size * 0.50f
        val ol = (s * 0.044f).coerceAtLeast(1.8f)

        // Boss ground rune circle
        drawBossGroundAura(canvas, glow, stroke, cx, cy + s * 0.56f, s * 0.90f, s * 0.28f, p.coreOuter, 12)

        // Back orbital rune halo for sovereign presence
        stroke.color = withProposalAlpha(if (variant == RunestoneConstructBossVariant.BIFROST_ARCH_CONSTRUCT) p.trim else p.coreOuter, 145)
        stroke.strokeWidth = ol * 1.0f
        canvas.drawCircle(cx, cy - s * 0.04f, s * 0.72f, stroke)

        // Energy tethers linking torso to floating fists and obelisks
        stroke.color = withProposalAlpha(p.coreOuter, 165)
        stroke.strokeWidth = ol * 1.1f
        canvas.drawLine(cx - s * 0.68f, cy + s * 0.16f, cx + s * 0.68f, cy + s * 0.16f, stroke)
        canvas.drawLine(cx - s * 0.50f, cy - s * 0.26f, cx + s * 0.50f, cy - s * 0.26f, stroke)

        // Lower floating pedestal / hip monolith
        val hipPath = Path().apply {
            moveTo(cx - s * 0.28f, cy + s * 0.24f)
            lineTo(cx + s * 0.28f, cy + s * 0.24f)
            lineTo(cx + s * 0.18f, cy + s * 0.54f)
            lineTo(cx, cy + s * 0.62f)
            lineTo(cx - s * 0.18f, cy + s * 0.54f)
            close()
        }
        fill.color = p.stoneDark
        canvas.drawPath(hipPath, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol
        canvas.drawPath(hipPath, stroke)

        // Massive torso monolith
        drawTorsoMonolith(canvas, cx, cy, s, ol, p, variant)

        // Colossal floating shoulders & anvil fists
        drawBossArms(canvas, cx, cy, s, ol, p, variant, -1f)
        drawBossArms(canvas, cx, cy, s, ol, p, variant, 1f)

        // Headstone & Boss Crown / Horns / Branches
        drawBossHeadstone(canvas, cx, cy, s, ol, p, variant)

        // 4 Orbiting mini rune obelisks
        drawOrbitingObelisks(canvas, cx, cy, s, ol, p, variant)
    }

    private fun drawTorsoMonolith(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: GolemBossPalette,
        variant: RunestoneConstructBossVariant
    ) {
        val torso = Path().apply {
            moveTo(cx - s * 0.36f, cy - s * 0.34f)
            lineTo(cx + s * 0.36f, cy - s * 0.34f)
            lineTo(cx + s * 0.44f, cy + s * 0.04f)
            lineTo(cx + s * 0.26f, cy + s * 0.28f)
            lineTo(cx - s * 0.26f, cy + s * 0.28f)
            lineTo(cx - s * 0.44f, cy + s * 0.04f)
            close()
        }
        fill.color = p.stoneMid
        canvas.drawPath(torso, fill)

        // Cel-shaded top bevel
        val bevel = Path().apply {
            moveTo(cx - s * 0.34f, cy - s * 0.32f)
            lineTo(cx + s * 0.34f, cy - s * 0.32f)
            lineTo(cx + s * 0.22f, cy - s * 0.16f)
            lineTo(cx - s * 0.22f, cy - s * 0.16f)
            close()
        }
        fill.color = p.stoneHi
        canvas.drawPath(bevel, fill)

        stroke.color = p.outline
        stroke.strokeWidth = ol * 1.05f
        canvas.drawPath(torso, stroke)

        // Variant torso details (chains, roots, gold inlay, cracks)
        when (variant) {
            RunestoneConstructBossVariant.HELHEIM_BARROW_COLOSSUS -> {
                stroke.color = p.trim
                stroke.strokeWidth = ol * 1.2f
                canvas.drawLine(cx - s * 0.38f, cy - s * 0.14f, cx + s * 0.36f, cy + s * 0.14f, stroke)
                canvas.drawLine(cx + s * 0.38f, cy - s * 0.14f, cx - s * 0.36f, cy + s * 0.14f, stroke)
            }
            RunestoneConstructBossVariant.YGGDRASIL_ELDER_MONOLITH -> {
                stroke.color = p.trim
                stroke.strokeWidth = ol * 1.4f
                val root = Path().apply {
                    moveTo(cx - s * 0.36f, cy + s * 0.22f)
                    quadTo(cx - s * 0.14f, cy, cx - s * 0.28f, cy - s * 0.30f)
                    moveTo(cx + s * 0.36f, cy + s * 0.22f)
                    quadTo(cx + s * 0.14f, cy, cx + s * 0.28f, cy - s * 0.30f)
                }
                canvas.drawPath(root, stroke)
            }
            RunestoneConstructBossVariant.BIFROST_ARCH_CONSTRUCT -> {
                stroke.color = p.trim
                stroke.strokeWidth = ol * 1.05f
                canvas.drawPath(torso, stroke)
            }
            else -> {
                stroke.color = p.coreOuter
                stroke.strokeWidth = ol * 0.7f
                canvas.drawLine(cx - s * 0.28f, cy - s * 0.20f, cx - s * 0.12f, cy - s * 0.04f, stroke)
                canvas.drawLine(cx + s * 0.28f, cy - s * 0.20f, cx + s * 0.12f, cy - s * 0.04f, stroke)
                canvas.drawLine(cx - s * 0.22f, cy + s * 0.18f, cx - s * 0.08f, cy + s * 0.06f, stroke)
                canvas.drawLine(cx + s * 0.22f, cy + s * 0.18f, cx + s * 0.08f, cy + s * 0.06f, stroke)
            }
        }

        // Massive Boss Core in chest
        drawProposalRadialGlow(canvas, glow, cx, cy - s * 0.02f, s * 0.34f, withProposalAlpha(p.coreOuter, 195))
        val corePath = Path().apply {
            moveTo(cx, cy - s * 0.20f)
            lineTo(cx + s * 0.15f, cy - s * 0.02f)
            lineTo(cx, cy + s * 0.16f)
            lineTo(cx - s * 0.15f, cy - s * 0.02f)
            close()
        }
        fill.color = p.coreOuter
        canvas.drawPath(corePath, fill)
        fill.color = p.coreInner
        canvas.drawCircle(cx, cy - s * 0.02f, s * 0.075f, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol * 0.85f
        canvas.drawPath(corePath, stroke)
    }

    private fun drawBossArms(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: GolemBossPalette,
        variant: RunestoneConstructBossVariant,
        dir: Float
    ) {
        // Huge floating pauldron monolith
        val sx = cx + dir * s * 0.56f
        val sy = cy - s * 0.24f
        val pauldron = Path().apply {
            moveTo(sx - dir * s * 0.16f, sy - s * 0.14f)
            lineTo(sx + dir * s * 0.18f, sy - s * 0.24f)
            lineTo(sx + dir * s * 0.24f, sy + s * 0.10f)
            lineTo(sx - dir * s * 0.10f, sy + s * 0.16f)
            close()
        }
        fill.color = p.stoneMid
        canvas.drawPath(pauldron, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol
        canvas.drawPath(pauldron, stroke)

        if (variant == RunestoneConstructBossVariant.HELHEIM_BARROW_COLOSSUS) {
            // Trophy skull embedded in shoulder slab
            fill.color = AndroidColor.parseColor("#DDD7C5")
            canvas.drawCircle(sx + dir * s * 0.04f, sy - s * 0.02f, s * 0.07f, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.7f
            canvas.drawCircle(sx + dir * s * 0.04f, sy - s * 0.02f, s * 0.07f, stroke)
        } else {
            // Glowing rune line on shoulder
            stroke.color = p.coreOuter
            stroke.strokeWidth = ol * 0.85f
            canvas.drawLine(sx - dir * s * 0.04f, sy - s * 0.10f, sx + dir * s * 0.12f, sy + s * 0.04f, stroke)
        }

        // Heavy floating boss fist
        val fx = cx + dir * s * 0.70f
        val fy = cy + s * 0.20f
        val fist = Path().apply {
            moveTo(fx - s * 0.15f, fy - s * 0.14f)
            lineTo(fx + s * 0.15f, fy - s * 0.14f)
            lineTo(fx + s * 0.18f, fy + s * 0.12f)
            lineTo(fx, fy + s * 0.22f)
            lineTo(fx - s * 0.18f, fy + s * 0.12f)
            close()
        }
        fill.color = p.stoneDark
        canvas.drawPath(fist, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol
        canvas.drawPath(fist, stroke)

        // Glowing knuckles
        fill.color = p.coreOuter
        canvas.drawCircle(fx, fy + s * 0.04f, s * 0.055f, fill)
        fill.color = p.coreInner
        canvas.drawCircle(fx, fy + s * 0.04f, s * 0.025f, fill)
    }

    private fun drawBossHeadstone(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: GolemBossPalette,
        variant: RunestoneConstructBossVariant
    ) {
        val hy = cy - s * 0.50f
        val head = Path().apply {
            moveTo(cx - s * 0.19f, hy + s * 0.14f)
            lineTo(cx - s * 0.22f, hy - s * 0.10f)
            lineTo(cx, hy - s * 0.24f)
            lineTo(cx + s * 0.22f, hy - s * 0.10f)
            lineTo(cx + s * 0.19f, hy + s * 0.14f)
            close()
        }
        fill.color = p.stoneMid
        canvas.drawPath(head, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol
        canvas.drawPath(head, stroke)

        // Boss Eyes / Visor rune
        drawProposalRadialGlow(canvas, glow, cx, hy - s * 0.02f, s * 0.18f, withProposalAlpha(p.coreOuter, 170))
        fill.color = p.coreInner
        canvas.drawRect(cx - s * 0.12f, hy - s * 0.04f, cx - s * 0.03f, hy + s * 0.02f, fill)
        canvas.drawRect(cx + s * 0.03f, hy - s * 0.04f, cx + s * 0.12f, hy + s * 0.02f, fill)

        // Variant Boss Crown / Antlers / Spires
        when (variant) {
            RunestoneConstructBossVariant.YGGDRASIL_ELDER_MONOLITH -> {
                stroke.color = p.trim
                stroke.strokeWidth = ol * 1.45f
                for (dir in listOf(-1f, 1f)) {
                    canvas.drawLine(cx + dir * s * 0.12f, hy - s * 0.16f, cx + dir * s * 0.34f, hy - s * 0.36f, stroke)
                    canvas.drawLine(cx + dir * s * 0.22f, hy - s * 0.26f, cx + dir * s * 0.22f, hy - s * 0.42f, stroke)
                    fill.color = p.coreOuter
                    canvas.drawCircle(cx + dir * s * 0.34f, hy - s * 0.36f, s * 0.045f, fill)
                }
            }
            else -> {
                val crown = Path().apply {
                    moveTo(cx - s * 0.22f, hy - s * 0.12f)
                    lineTo(cx - s * 0.28f, hy - s * 0.36f)
                    lineTo(cx - s * 0.10f, hy - s * 0.22f)
                    lineTo(cx, hy - s * 0.42f)
                    lineTo(cx + s * 0.10f, hy - s * 0.22f)
                    lineTo(cx + s * 0.28f, hy - s * 0.36f)
                    lineTo(cx + s * 0.22f, hy - s * 0.12f)
                    close()
                }
                fill.color = when (variant) {
                    RunestoneConstructBossVariant.BIFROST_ARCH_CONSTRUCT -> p.trim
                    RunestoneConstructBossVariant.JOTUNHEIM_GLACIER_COLOSSUS -> p.trim
                    RunestoneConstructBossVariant.MUSPEL_CALDERA_TITAN -> p.coreOuter
                    else -> p.stoneHi
                }
                canvas.drawPath(crown, fill)
                stroke.color = p.outline
                stroke.strokeWidth = ol * 0.9f
                canvas.drawPath(crown, stroke)
            }
        }
    }

    private fun drawOrbitingObelisks(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: GolemBossPalette,
        variant: RunestoneConstructBossVariant
    ) {
        val spots = listOf(-0.84f to -0.34f, 0.84f to -0.34f, -0.58f to 0.56f, 0.58f to 0.56f)
        for ((ox, oy) in spots) {
            val px = cx + ox * s
            val py = cy + oy * s
            val ob = Path().apply {
                moveTo(px, py - s * 0.14f)
                lineTo(px + s * 0.07f, py - s * 0.03f)
                lineTo(px + s * 0.05f, py + s * 0.11f)
                lineTo(px - s * 0.05f, py + s * 0.11f)
                lineTo(px - s * 0.07f, py - s * 0.03f)
                close()
            }
            fill.color = if (variant == RunestoneConstructBossVariant.BIFROST_ARCH_CONSTRUCT) p.trim else p.stoneDark
            canvas.drawPath(ob, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.75f
            canvas.drawPath(ob, stroke)
            fill.color = p.coreOuter
            canvas.drawCircle(px, py, s * 0.032f, fill)
        }
    }
}
