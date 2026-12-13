package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

enum class BlightedBjornBossVariant {
    ELDER_BLIGHT_BJORN,
    FIMBULVETR_FROST_MONARCH,
    IRONCLAD_JARL_BEAR,
    SEIDR_BERSERK_LORD,
    MUSPEL_PYRE_BJORN,
    BOG_ROT_OVERLORD
}

private val bjornBossSpecs = listOf(
    ProposalVariantCardSpec(
        variant = BlightedBjornBossVariant.ELDER_BLIGHT_BJORN,
        title = "B1. PRASTARÝ KRÁĽ LESA (Elder Blight-Bjorn)",
        subtitle = "Prerastené kmene a parohy z ramien, machový plášť, hlboké jazvy a zemská rázová vlna",
        swatches = listOf(0xFF1A110C, 0xFF472E1E, 0xFF4D6B3C, 0xFFDC2626),
        accentBorder = Color(0xFFDC2626)
    ),
    ProposalVariantCardSpec(
        variant = BlightedBjornBossVariant.FIMBULVETR_FROST_MONARCH,
        title = "B2. BIELY CISÁR ZIMY (Frost-Monarch)",
        subtitle = "Ľadovcová koruna z kryštálov, obrovské ľadové ostne na pleciach a mrazivý rev",
        swatches = listOf(0xFF162436, 0xFF6B8BA8, 0xFFE8F4FC, 0xFF38BDF8),
        accentBorder = Color(0xFF7DD3FC)
    ),
    ProposalVariantCardSpec(
        variant = BlightedBjornBossVariant.IRONCLAD_JARL_BEAR,
        title = "B3. ŽELEZNÝ BOJOVÝ KOLOS (Ironclad Jarl-Bear)",
        subtitle = "Rohatá vikingská prilba, ostnaté oceľové plecnice s runami, reťaze a zakrvavené pazúry",
        swatches = listOf(0xFF15171C, 0xFF3A3531, 0xFF64748B, 0xFFD97706, 0xFFEF4444),
        accentBorder = Color(0xFF94A3B8)
    ),
    ProposalVariantCardSpec(
        variant = BlightedBjornBossVariant.SEIDR_BERSERK_LORD,
        title = "B4. RUNOVÝ PÁN BERSERKROV (Seidr Lord)",
        subtitle = "Svietiace jelenie parohy, vypálené runy po celej srsti, levitujúce runové kamene a aura",
        swatches = listOf(0xFF100E1C, 0xFF2A2245, 0xFF38BDF8, 0xFFC084FC),
        accentBorder = Color(0xFFA855F7)
    ),
    ProposalVariantCardSpec(
        variant = BlightedBjornBossVariant.MUSPEL_PYRE_BJORN,
        title = "B5. OHNIVÝ MEDVEDÍ TITÁN (Muspel Pyre-Bjorn)",
        subtitle = "Ohnivá hriva a lávové praskliny cez celý chrbát, žeravé pazúry a plamenný kruh",
        swatches = listOf(0xFF180C0A, 0xFF471C13, 0xFFFF5714, 0xFFFEF08A),
        accentBorder = Color(0xFFFF5714)
    ),
    ProposalVariantCardSpec(
        variant = BlightedBjornBossVariant.BOG_ROT_OVERLORD,
        title = "B6. PÁN RAŠELINÍSK (Bog-Rot Overlord)",
        subtitle = "Obrie svietiace toxické huby na hrbe, prepletené korene, trofejné lebky a jedovaté spóry",
        swatches = listOf(0xFF121C12, 0xFF2E4027, 0xFF6B583E, 0xFFA3E635),
        accentBorder = Color(0xFF84CC16)
    )
)

@Preview(name = "Severský Medveď Boss - Prehľad 6 modelov", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 920, heightDp = 820)
@Composable
fun BlightedBjornBossAllProposalsPreview() {
    val renderer = BlightedBjornBossProposalsRenderer()
    ProposalSixGridScreen(
        headerTitle = "SEVERSKÝ MEDVEĎ BOSS / BLIGHTED BJORN BOSS — 6 VIZUÁLNYCH MODELOV",
        cards = bjornBossSpecs
    ) { canvas, cx, cy, size, variant ->
        renderer.drawVariant(canvas, cx, cy, size, variant)
    }
}

@Preview(name = "Medveď Boss B1", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornBossVariant1Preview() = ProposalSingleScreen(bjornBossSpecs[0], BlightedBjornBossProposalsRenderer()::drawVariant)

@Preview(name = "Medveď Boss B2", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornBossVariant2Preview() = ProposalSingleScreen(bjornBossSpecs[1], BlightedBjornBossProposalsRenderer()::drawVariant)

@Preview(name = "Medveď Boss B3", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornBossVariant3Preview() = ProposalSingleScreen(bjornBossSpecs[2], BlightedBjornBossProposalsRenderer()::drawVariant)

@Preview(name = "Medveď Boss B4", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornBossVariant4Preview() = ProposalSingleScreen(bjornBossSpecs[3], BlightedBjornBossProposalsRenderer()::drawVariant)

@Preview(name = "Medveď Boss B5", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornBossVariant5Preview() = ProposalSingleScreen(bjornBossSpecs[4], BlightedBjornBossProposalsRenderer()::drawVariant)

@Preview(name = "Medveď Boss B6", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornBossVariant6Preview() = ProposalSingleScreen(bjornBossSpecs[5], BlightedBjornBossProposalsRenderer()::drawVariant)

private data class BjornBossPalette(
    val furDark: Int,
    val furMid: Int,
    val furHi: Int,
    val accentGlow: Int,
    val armorOrBranch: Int,
    val clawColor: Int,
    val eyeColor: Int,
    val outline: Int = AndroidColor.parseColor("#0B0A0A")
)

private class BlightedBjornBossProposalsRenderer {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private fun palette(v: BlightedBjornBossVariant) = when (v) {
        BlightedBjornBossVariant.ELDER_BLIGHT_BJORN -> BjornBossPalette(
            furDark = AndroidColor.parseColor("#1A110C"),
            furMid = AndroidColor.parseColor("#472E1E"),
            furHi = AndroidColor.parseColor("#754E36"),
            accentGlow = AndroidColor.parseColor("#DC2626"),
            armorOrBranch = AndroidColor.parseColor("#4D6B3C"),
            clawColor = AndroidColor.parseColor("#DC2626"),
            eyeColor = AndroidColor.parseColor("#FF2E2E")
        )
        BlightedBjornBossVariant.FIMBULVETR_FROST_MONARCH -> BjornBossPalette(
            furDark = AndroidColor.parseColor("#2A4259"),
            furMid = AndroidColor.parseColor("#9AB7CF"),
            furHi = AndroidColor.parseColor("#E8F4FC"),
            accentGlow = AndroidColor.parseColor("#38BDF8"),
            armorOrBranch = AndroidColor.parseColor("#BAE6FD"),
            clawColor = AndroidColor.parseColor("#7DD3FC"),
            eyeColor = AndroidColor.parseColor("#E0F2FE")
        )
        BlightedBjornBossVariant.IRONCLAD_JARL_BEAR -> BjornBossPalette(
            furDark = AndroidColor.parseColor("#15171C"),
            furMid = AndroidColor.parseColor("#3A3531"),
            furHi = AndroidColor.parseColor("#57504B"),
            accentGlow = AndroidColor.parseColor("#EF4444"),
            armorOrBranch = AndroidColor.parseColor("#64748B"),
            clawColor = AndroidColor.parseColor("#CBD5E1"),
            eyeColor = AndroidColor.parseColor("#EF4444")
        )
        BlightedBjornBossVariant.SEIDR_BERSERK_LORD -> BjornBossPalette(
            furDark = AndroidColor.parseColor("#100E1C"),
            furMid = AndroidColor.parseColor("#2A2245"),
            furHi = AndroidColor.parseColor("#45386E"),
            accentGlow = AndroidColor.parseColor("#C084FC"),
            armorOrBranch = AndroidColor.parseColor("#38BDF8"),
            clawColor = AndroidColor.parseColor("#C084FC"),
            eyeColor = AndroidColor.parseColor("#38BDF8")
        )
        BlightedBjornBossVariant.MUSPEL_PYRE_BJORN -> BjornBossPalette(
            furDark = AndroidColor.parseColor("#180C0A"),
            furMid = AndroidColor.parseColor("#471C13"),
            furHi = AndroidColor.parseColor("#7C2D12"),
            accentGlow = AndroidColor.parseColor("#FF5714"),
            armorOrBranch = AndroidColor.parseColor("#F97316"),
            clawColor = AndroidColor.parseColor("#FEF08A"),
            eyeColor = AndroidColor.parseColor("#FEF08A")
        )
        BlightedBjornBossVariant.BOG_ROT_OVERLORD -> BjornBossPalette(
            furDark = AndroidColor.parseColor("#121C12"),
            furMid = AndroidColor.parseColor("#2E4027"),
            furHi = AndroidColor.parseColor("#556647"),
            accentGlow = AndroidColor.parseColor("#A3E635"),
            armorOrBranch = AndroidColor.parseColor("#A3E635"),
            clawColor = AndroidColor.parseColor("#84CC16"),
            eyeColor = AndroidColor.parseColor("#D9F99D")
        )
    }

    fun drawVariant(canvas: Canvas, cx: Float, cy: Float, size: Float, variant: BlightedBjornBossVariant) {
        val p = palette(variant)
        val s = size * 0.50f
        val ol = (s * 0.044f).coerceAtLeast(1.8f)

        // Boss shockwave aura ring
        drawBossGroundAura(canvas, glow, stroke, cx, cy + s * 0.52f, s * 0.94f, s * 0.30f, p.accentGlow, 12)

        // Back shoulder branches / ice spikes / mushroom cluster / antlers
        drawShoulderTrophies(canvas, cx, cy, s, ol, p, variant)

        // Massive towering bear torso & hunched shoulders
        val body = Path().apply {
            moveTo(cx - s * 0.64f, cy + s * 0.24f)
            quadTo(cx - s * 0.72f, cy - s * 0.38f, cx, cy - s * 0.52f)
            quadTo(cx + s * 0.72f, cy - s * 0.38f, cx + s * 0.64f, cy + s * 0.24f)
            quadTo(cx + s * 0.44f, cy + s * 0.52f, cx, cy + s * 0.50f)
            quadTo(cx - s * 0.44f, cy + s * 0.52f, cx - s * 0.64f, cy + s * 0.24f)
            close()
        }
        fill.color = p.furDark
        canvas.drawPath(body, fill)

        // Cel-shaded fur mantle highlight
        val mantle = Path().apply {
            moveTo(cx - s * 0.52f, cy - s * 0.06f)
            quadTo(cx - s * 0.56f, cy - s * 0.36f, cx, cy - s * 0.46f)
            quadTo(cx + s * 0.56f, cy - s * 0.36f, cx + s * 0.52f, cy - s * 0.06f)
            quadTo(cx, cy + s * 0.14f, cx - s * 0.52f, cy - s * 0.06f)
            close()
        }
        fill.color = p.furMid
        canvas.drawPath(mantle, fill)

        stroke.color = p.outline
        stroke.strokeWidth = ol * 1.1f
        canvas.drawPath(body, stroke)

        // Variant torso details (war pauldrons, runes, lava fissures, scars)
        drawTorsoDetails(canvas, cx, cy, s, ol, p, variant)

        // Colossal foreground claws / gauntlets
        drawBossPaws(canvas, cx, cy, s, ol, p, variant, -1f)
        drawBossPaws(canvas, cx, cy, s, ol, p, variant, 1f)

        // Roaring apex bear head + helm/crown/antlers
        drawBossHead(canvas, cx, cy, s, ol, p, variant)
    }

    private fun drawShoulderTrophies(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: BjornBossPalette,
        variant: BlightedBjornBossVariant
    ) {
        when (variant) {
            BlightedBjornBossVariant.ELDER_BLIGHT_BJORN -> {
                // Splintered ancient branches erupting from shoulders
                stroke.color = AndroidColor.parseColor("#5C3D28")
                stroke.strokeWidth = ol * 1.75f
                for (dir in listOf(-1f, 1f)) {
                    canvas.drawLine(cx + dir * s * 0.34f, cy - s * 0.36f, cx + dir * s * 0.72f, cy - s * 0.74f, stroke)
                    canvas.drawLine(cx + dir * s * 0.52f, cy - s * 0.54f, cx + dir * s * 0.46f, cy - s * 0.78f, stroke)
                    fill.color = p.armorOrBranch
                    canvas.drawCircle(cx + dir * s * 0.70f, cy - s * 0.72f, s * 0.08f, fill)
                }
            }
            BlightedBjornBossVariant.FIMBULVETR_FROST_MONARCH -> {
                // Towering glacier crystals on back
                for (dir in listOf(-1f, 1f)) {
                    for (k in 0..1) {
                        val bx = cx + dir * (s * 0.36f + k * s * 0.22f)
                        val by = cy - s * (0.34f - k * 0.08f)
                        val crystal = Path().apply {
                            moveTo(bx - dir * s * 0.10f, by + s * 0.08f)
                            lineTo(bx + dir * s * 0.14f, by - s * (0.44f - k * 0.10f))
                            lineTo(bx + dir * s * 0.16f, by + s * 0.08f)
                            close()
                        }
                        fill.color = p.armorOrBranch
                        canvas.drawPath(crystal, fill)
                        stroke.color = p.outline
                        stroke.strokeWidth = ol * 0.85f
                        canvas.drawPath(crystal, stroke)
                    }
                }
            }
            BlightedBjornBossVariant.MUSPEL_PYRE_BJORN -> {
                // Roaring flame mane behind shoulders
                for (i in -3..3) {
                    val fx = cx + i * s * 0.18f
                    val fy = cy - s * 0.34f + kotlin.math.abs(i) * s * 0.06f
                    val flame = Path().apply {
                        moveTo(fx - s * 0.12f, fy + s * 0.10f)
                        quadTo(fx - s * 0.04f, fy - s * 0.28f, fx + s * 0.04f, fy - s * 0.38f)
                        quadTo(fx + s * 0.14f, fy - s * 0.16f, fx + s * 0.12f, fy + s * 0.10f)
                        close()
                    }
                    fill.color = if (i % 2 == 0) p.accentGlow else p.clawColor
                    canvas.drawPath(flame, fill)
                }
            }
            BlightedBjornBossVariant.BOG_ROT_OVERLORD -> {
                // Giant glowing swamp mushrooms on hunched back
                for (dir in listOf(-1f, 1f)) {
                    val mx = cx + dir * s * 0.44f
                    val my = cy - s * 0.46f
                    drawProposalRadialGlow(canvas, glow, mx, my, s * 0.24f, withProposalAlpha(p.accentGlow, 145))
                    fill.color = AndroidColor.parseColor("#6B583E")
                    canvas.drawRect(mx - s * 0.04f, my, mx + s * 0.04f, my + s * 0.18f, fill)
                    fill.color = p.accentGlow
                    canvas.drawArc(RectF(mx - s * 0.18f, my - s * 0.12f, mx + s * 0.18f, my + s * 0.12f), 180f, 180f, true, fill)
                    stroke.color = p.outline
                    stroke.strokeWidth = ol * 0.8f
                    canvas.drawArc(RectF(mx - s * 0.18f, my - s * 0.12f, mx + s * 0.18f, my + s * 0.12f), 180f, 180f, true, stroke)
                }
            }
            else -> Unit
        }
    }

    private fun drawTorsoDetails(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: BjornBossPalette,
        variant: BlightedBjornBossVariant
    ) {
        when (variant) {
            BlightedBjornBossVariant.IRONCLAD_JARL_BEAR -> {
                // Riveted steel pauldrons + crimson war straps
                for (dir in listOf(-1f, 1f)) {
                    val plate = RectF(cx + dir * s * 0.26f - s * 0.24f, cy - s * 0.36f, cx + dir * s * 0.26f + s * 0.24f, cy + s * 0.02f)
                    fill.color = p.armorOrBranch
                    canvas.drawRoundRect(plate, s * 0.08f, s * 0.08f, fill)
                    stroke.color = p.outline
                    stroke.strokeWidth = ol
                    canvas.drawRoundRect(plate, s * 0.08f, s * 0.08f, stroke)
                    // Shoulder spike
                    val sp = Path().apply {
                        moveTo(cx + dir * s * 0.36f, cy - s * 0.34f)
                        lineTo(cx + dir * s * 0.54f, cy - s * 0.56f)
                        lineTo(cx + dir * s * 0.48f, cy - s * 0.22f)
                        close()
                    }
                    fill.color = AndroidColor.parseColor("#CBD5E1")
                    canvas.drawPath(sp, fill)
                    canvas.drawPath(sp, stroke)
                }
                stroke.color = AndroidColor.parseColor("#D97706")
                stroke.strokeWidth = ol * 1.15f
                canvas.drawLine(cx - s * 0.36f, cy - s * 0.08f, cx + s * 0.36f, cy + s * 0.22f, stroke)
                canvas.drawLine(cx + s * 0.36f, cy - s * 0.08f, cx - s * 0.36f, cy + s * 0.22f, stroke)
            }
            BlightedBjornBossVariant.SEIDR_BERSERK_LORD -> {
                // Carved glowing runic scars + floating rune stones
                stroke.color = p.armorOrBranch
                stroke.strokeWidth = ol * 0.9f
                canvas.drawLine(cx - s * 0.38f, cy - s * 0.22f, cx - s * 0.24f, cy + s * 0.08f, stroke)
                canvas.drawLine(cx + s * 0.38f, cy - s * 0.22f, cx + s * 0.24f, cy + s * 0.08f, stroke)
                stroke.color = p.accentGlow
                canvas.drawLine(cx - s * 0.44f, cy - s * 0.08f, cx - s * 0.20f, cy - s * 0.14f, stroke)
                canvas.drawLine(cx + s * 0.44f, cy - s * 0.08f, cx + s * 0.20f, cy - s * 0.14f, stroke)
                for (dir in listOf(-1f, 1f)) {
                    val rx = cx + dir * s * 0.82f
                    val ry = cy - s * 0.26f
                    fill.color = p.furDark
                    canvas.drawCircle(rx, ry, s * 0.085f, fill)
                    stroke.color = p.accentGlow
                    stroke.strokeWidth = ol * 0.7f
                    canvas.drawCircle(rx, ry, s * 0.085f, stroke)
                }
            }
            BlightedBjornBossVariant.MUSPEL_PYRE_BJORN -> {
                // Glowing magma cracks across chest
                stroke.color = p.accentGlow
                stroke.strokeWidth = ol * 1.0f
                canvas.drawLine(cx - s * 0.36f, cy - s * 0.20f, cx, cy + s * 0.08f, stroke)
                canvas.drawLine(cx + s * 0.36f, cy - s * 0.20f, cx, cy + s * 0.08f, stroke)
                stroke.color = p.clawColor
                stroke.strokeWidth = ol * 0.55f
                canvas.drawLine(cx - s * 0.28f, cy - s * 0.16f, cx, cy + s * 0.08f, stroke)
                canvas.drawLine(cx + s * 0.28f, cy - s * 0.16f, cx, cy + s * 0.08f, stroke)
            }
            else -> {
                // Deep crimson battle scars across chest
                stroke.color = p.accentGlow
                stroke.strokeWidth = ol * 0.85f
                canvas.drawLine(cx - s * 0.34f, cy - s * 0.16f, cx - s * 0.14f, cy + s * 0.14f, stroke)
                canvas.drawLine(cx + s * 0.34f, cy - s * 0.16f, cx + s * 0.14f, cy + s * 0.14f, stroke)
            }
        }
    }

    private fun drawBossPaws(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: BjornBossPalette,
        variant: BlightedBjornBossVariant,
        dir: Float
    ) {
        val px = cx + dir * s * 0.56f
        val py = cy + s * 0.34f
        fill.color = if (variant == BlightedBjornBossVariant.IRONCLAD_JARL_BEAR) p.armorOrBranch else p.furMid
        canvas.drawOval(RectF(px - s * 0.22f, py - s * 0.16f, px + s * 0.22f, py + s * 0.16f), fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol
        canvas.drawOval(RectF(px - s * 0.22f, py - s * 0.16f, px + s * 0.22f, py + s * 0.16f), stroke)

        // 4 massive razor claws
        for (c in -1..2) {
            val clx = px + (c - 0.5f) * s * 0.09f
            val claw = Path().apply {
                moveTo(clx - s * 0.03f, py + s * 0.10f)
                lineTo(clx + s * 0.03f, py + s * 0.10f)
                lineTo(clx + dir * s * 0.02f, py + s * 0.32f)
                close()
            }
            fill.color = p.clawColor
            canvas.drawPath(claw, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.7f
            canvas.drawPath(claw, stroke)
        }
    }

    private fun drawBossHead(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: BjornBossPalette,
        variant: BlightedBjornBossVariant
    ) {
        val hy = cy - s * 0.16f

        // Bear ears
        for (dir in listOf(-1f, 1f)) {
            fill.color = p.furDark
            canvas.drawCircle(cx + dir * s * 0.24f, hy - s * 0.24f, s * 0.10f, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.9f
            canvas.drawCircle(cx + dir * s * 0.24f, hy - s * 0.24f, s * 0.10f, stroke)
        }

        // Massive ursine head
        fill.color = p.furMid
        canvas.drawOval(RectF(cx - s * 0.30f, hy - s * 0.28f, cx + s * 0.30f, hy + s * 0.28f), fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol * 1.05f
        canvas.drawOval(RectF(cx - s * 0.30f, hy - s * 0.28f, cx + s * 0.30f, hy + s * 0.28f), stroke)

        // Crown / War Helm / Antlers on head
        when (variant) {
            BlightedBjornBossVariant.IRONCLAD_JARL_BEAR -> {
                // Horned Nordic war-helm on bear brow
                val helm = Path().apply {
                    moveTo(cx - s * 0.28f, hy - s * 0.08f)
                    quadTo(cx, hy - s * 0.38f, cx + s * 0.28f, hy - s * 0.08f)
                    lineTo(cx, hy + s * 0.04f)
                    close()
                }
                fill.color = p.armorOrBranch
                canvas.drawPath(helm, fill)
                stroke.color = p.outline
                stroke.strokeWidth = ol * 0.9f
                canvas.drawPath(helm, stroke)
                for (dir in listOf(-1f, 1f)) {
                    val horn = Path().apply {
                        moveTo(cx + dir * s * 0.22f, hy - s * 0.18f)
                        quadTo(cx + dir * s * 0.44f, hy - s * 0.32f, cx + dir * s * 0.36f, hy - s * 0.56f)
                        quadTo(cx + dir * s * 0.24f, hy - s * 0.34f, cx + dir * s * 0.12f, hy - s * 0.24f)
                        close()
                    }
                    fill.color = AndroidColor.parseColor("#E5D9C3")
                    canvas.drawPath(horn, fill)
                    canvas.drawPath(horn, stroke)
                }
            }
            BlightedBjornBossVariant.SEIDR_BERSERK_LORD -> {
                // Glowing elk antlers
                stroke.color = p.armorOrBranch
                stroke.strokeWidth = ol * 1.4f
                for (dir in listOf(-1f, 1f)) {
                    canvas.drawLine(cx + dir * s * 0.12f, hy - s * 0.24f, cx + dir * s * 0.44f, hy - s * 0.62f, stroke)
                    canvas.drawLine(cx + dir * s * 0.26f, hy - s * 0.42f, cx + dir * s * 0.20f, hy - s * 0.64f, stroke)
                    canvas.drawLine(cx + dir * s * 0.34f, hy - s * 0.50f, cx + dir * s * 0.54f, hy - s * 0.48f, stroke)
                }
            }
            BlightedBjornBossVariant.FIMBULVETR_FROST_MONARCH -> {
                // Jagged glacier crown
                val crown = Path().apply {
                    moveTo(cx - s * 0.24f, hy - s * 0.18f)
                    lineTo(cx - s * 0.22f, hy - s * 0.46f)
                    lineTo(cx - s * 0.08f, hy - s * 0.28f)
                    lineTo(cx, hy - s * 0.56f)
                    lineTo(cx + s * 0.08f, hy - s * 0.28f)
                    lineTo(cx + s * 0.22f, hy - s * 0.46f)
                    lineTo(cx + s * 0.24f, hy - s * 0.18f)
                    close()
                }
                fill.color = p.armorOrBranch
                canvas.drawPath(crown, fill)
                stroke.color = p.outline
                stroke.strokeWidth = ol * 0.9f
                canvas.drawPath(crown, stroke)
            }
            else -> Unit
        }

        // Snout & roaring fanged jaws
        fill.color = p.furHi
        canvas.drawOval(RectF(cx - s * 0.18f, hy + s * 0.02f, cx + s * 0.18f, hy + s * 0.30f), fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol * 0.9f
        canvas.drawOval(RectF(cx - s * 0.18f, hy + s * 0.02f, cx + s * 0.18f, hy + s * 0.30f), stroke)

        // Open roaring maw
        fill.color = AndroidColor.parseColor("#3B0A0E")
        canvas.drawOval(RectF(cx - s * 0.13f, hy + s * 0.12f, cx + s * 0.13f, hy + s * 0.27f), fill)
        // Fangs
        fill.color = AndroidColor.parseColor("#F8FAFC")
        for (dir in listOf(-1f, 1f)) {
            val fang = Path().apply {
                moveTo(cx + dir * s * 0.09f, hy + s * 0.12f)
                lineTo(cx + dir * s * 0.04f, hy + s * 0.12f)
                lineTo(cx + dir * s * 0.07f, hy + s * 0.24f)
                close()
            }
            canvas.drawPath(fang, fill)
        }

        // Nose
        fill.color = p.outline
        canvas.drawOval(RectF(cx - s * 0.07f, hy + s * 0.03f, cx + s * 0.07f, hy + s * 0.11f), fill)

        // Glowing boss eyes
        for (dir in listOf(-1f, 1f)) {
            val ex = cx + dir * s * 0.12f
            val ey = hy - s * 0.05f
            drawProposalRadialGlow(canvas, glow, ex, ey, s * 0.10f, withProposalAlpha(p.eyeColor, 185))
            fill.color = p.eyeColor
            canvas.drawCircle(ex, ey, s * 0.038f, fill)
        }
    }
}
