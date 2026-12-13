package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

enum class BlightedBjornBossMenacingVariant {
    BLOOD_MAW_ALPHA,
    HELHEIM_BONE_MAULER,
    FIMBULVETR_DIRE_MAULER,
    IRON_JAWS_WAR_FIEND,
    MUSPEL_HELL_BJORN,
    BLIGHTED_WENDIGO_BJORN
}

private val bjornBossMenacingSpecs = listOf(
    ProposalVariantCardSpec(
        variant = BlightedBjornBossMenacingVariant.BLOOD_MAW_ALPHA,
        title = "B7. KRVAVÝ NETVOR LESA (Blood-Maw Alpha)",
        subtitle = "Zjazvený zhrbený kolos, zlomené kopije v chrbte, roztrhaná krvavá tlama a kosákové pazúry",
        swatches = listOf(0xFF140C09, 0xFF3A2218, 0xFF7F1D1D, 0xFFFF2E2E),
        accentBorder = Color(0xFFEF4444)
    ),
    ProposalVariantCardSpec(
        variant = BlightedBjornBossMenacingVariant.HELHEIM_BONE_MAULER,
        title = "B8. KOSTNÝ LEBKOŽRÚT (Helheim Bone-Mauler)",
        subtitle = "Prasknutá medvedia lebka s horiacimi tyrkysovými očami, odkryté rebrá, reťaze a kostené pazúry",
        swatches = listOf(0xFF0E1518, 0xFF283A40, 0xFFE2DCCB, 0xFF14B8A6),
        accentBorder = Color(0xFF2DD4BF)
    ),
    ProposalVariantCardSpec(
        variant = BlightedBjornBossMenacingVariant.FIMBULVETR_DIRE_MAULER,
        title = "B9. ĽADOVÝ TRHAČ (Fimbulvetr Dire-Mauler)",
        subtitle = "Zjazvená arktická beštia s ostrými ľadovcovými čepeľami v chrbtici a cencúľovými tesákmi",
        swatches = listOf(0xFF0D1B2A, 0xFF41688A, 0xFFDCEEFB, 0xFF38BDF8),
        accentBorder = Color(0xFF38BDF8)
    ),
    ProposalVariantCardSpec(
        variant = BlightedBjornBossMenacingVariant.IRON_JAWS_WAR_FIEND,
        title = "B10. OKOVANÝ VOJNOVÝ BES (Iron-Jaws Fiend)",
        subtitle = "Hrotnatá železná maska a reťaze na tlame, ostnaté plecnice a roztrhané oceľové putá",
        swatches = listOf(0xFF111317, 0xFF352F2C, 0xFF64748B, 0xFFDC2626),
        accentBorder = Color(0xFF94A3B8)
    ),
    ProposalVariantCardSpec(
        variant = BlightedBjornBossMenacingVariant.MUSPEL_HELL_BJORN,
        title = "B11. PEKELNÝ SPÁLENEC (Muspel Hell-Bjorn)",
        subtitle = "Uhlíková koža roztrhaná lávou, obsidiánové tŕne na hrbe, chrliaca ohnivá tlama a žeravé pazúry",
        swatches = listOf(0xFF140907, 0xFF42160E, 0xFFFF5714, 0xFFFEF08A),
        accentBorder = Color(0xFFFF5714)
    ),
    ProposalVariantCardSpec(
        variant = BlightedBjornBossMenacingVariant.BLIGHTED_WENDIGO_BJORN,
        title = "B12. PAROHATÝ WENDIGO-MEDVEĎ (Wendigo-Bjorn)",
        subtitle = "Zakrútené čierne tŕnité parohy, polokostlivá lebka, vypálené seidr runy a kvapkajúci jed",
        swatches = listOf(0xFF12101A, 0xFF2B2438, 0xFFDCD6C4, 0xFFA3E635, 0xFFA855F7),
        accentBorder = Color(0xFFA855F7)
    )
)

@Preview(name = "Severský Medveď Boss Hrozivé (B7-B12)", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 920, heightDp = 820)
@Composable
fun BlightedBjornBossMenacingAllProposalsPreview() {
    val renderer = BlightedBjornBossMenacingRenderer()
    ProposalSixGridScreen(
        headerTitle = "SEVERSKÝ MEDVEĎ BOSS — HROZIVÁ SÉRIA (B7–B12)",
        cards = bjornBossMenacingSpecs
    ) { canvas, cx, cy, size, variant ->
        renderer.drawVariant(canvas, cx, cy, size, variant)
    }
}

@Preview(name = "Medveď Boss B7", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornBossVariant7Preview() = ProposalSingleScreen(bjornBossMenacingSpecs[0], BlightedBjornBossMenacingRenderer()::drawVariant)

@Preview(name = "Medveď Boss B8", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornBossVariant8Preview() = ProposalSingleScreen(bjornBossMenacingSpecs[1], BlightedBjornBossMenacingRenderer()::drawVariant)

@Preview(name = "Medveď Boss B9", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornBossVariant9Preview() = ProposalSingleScreen(bjornBossMenacingSpecs[2], BlightedBjornBossMenacingRenderer()::drawVariant)

@Preview(name = "Medveď Boss B10", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornBossVariant10Preview() = ProposalSingleScreen(bjornBossMenacingSpecs[3], BlightedBjornBossMenacingRenderer()::drawVariant)

@Preview(name = "Medveď Boss B11", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornBossVariant11Preview() = ProposalSingleScreen(bjornBossMenacingSpecs[4], BlightedBjornBossMenacingRenderer()::drawVariant)

@Preview(name = "Medveď Boss B12", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornBossVariant12Preview() = ProposalSingleScreen(bjornBossMenacingSpecs[5], BlightedBjornBossMenacingRenderer()::drawVariant)

private data class MenacingBjornPalette(
    val furShadow: Int,
    val furMid: Int,
    val furRidge: Int,
    val accentGlow: Int,
    val boneOrIron: Int,
    val clawColor: Int,
    val mawColor: Int,
    val eyeColor: Int,
    val outline: Int = AndroidColor.parseColor("#070607")
)

private class BlightedBjornBossMenacingRenderer {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private fun palette(v: BlightedBjornBossMenacingVariant) = when (v) {
        BlightedBjornBossMenacingVariant.BLOOD_MAW_ALPHA -> MenacingBjornPalette(
            furShadow = AndroidColor.parseColor("#140B08"),
            furMid = AndroidColor.parseColor("#382016"),
            furRidge = AndroidColor.parseColor("#5C3524"),
            accentGlow = AndroidColor.parseColor("#DC2626"),
            boneOrIron = AndroidColor.parseColor("#78523A"),
            clawColor = AndroidColor.parseColor("#EF4444"),
            mawColor = AndroidColor.parseColor("#450A0A"),
            eyeColor = AndroidColor.parseColor("#FF2E2E")
        )
        BlightedBjornBossMenacingVariant.HELHEIM_BONE_MAULER -> MenacingBjornPalette(
            furShadow = AndroidColor.parseColor("#0D1417"),
            furMid = AndroidColor.parseColor("#24363D"),
            furRidge = AndroidColor.parseColor("#3F5963"),
            accentGlow = AndroidColor.parseColor("#14B8A6"),
            boneOrIron = AndroidColor.parseColor("#E2DCCB"),
            clawColor = AndroidColor.parseColor("#E2DCCB"),
            mawColor = AndroidColor.parseColor("#0B2E2B"),
            eyeColor = AndroidColor.parseColor("#5EEAD4")
        )
        BlightedBjornBossMenacingVariant.FIMBULVETR_DIRE_MAULER -> MenacingBjornPalette(
            furShadow = AndroidColor.parseColor("#0D1C2B"),
            furMid = AndroidColor.parseColor("#4B7294"),
            furRidge = AndroidColor.parseColor("#CFE6F7"),
            accentGlow = AndroidColor.parseColor("#38BDF8"),
            boneOrIron = AndroidColor.parseColor("#BAE6FD"),
            clawColor = AndroidColor.parseColor("#7DD3FC"),
            mawColor = AndroidColor.parseColor("#102A43"),
            eyeColor = AndroidColor.parseColor("#FFFFFF")
        )
        BlightedBjornBossMenacingVariant.IRON_JAWS_WAR_FIEND -> MenacingBjornPalette(
            furShadow = AndroidColor.parseColor("#111317"),
            furMid = AndroidColor.parseColor("#302B28"),
            furRidge = AndroidColor.parseColor("#4A423E"),
            accentGlow = AndroidColor.parseColor("#DC2626"),
            boneOrIron = AndroidColor.parseColor("#64748B"),
            clawColor = AndroidColor.parseColor("#CBD5E1"),
            mawColor = AndroidColor.parseColor("#450A0A"),
            eyeColor = AndroidColor.parseColor("#FF2E2E")
        )
        BlightedBjornBossMenacingVariant.MUSPEL_HELL_BJORN -> MenacingBjornPalette(
            furShadow = AndroidColor.parseColor("#140907"),
            furMid = AndroidColor.parseColor("#3B150D"),
            furRidge = AndroidColor.parseColor("#6E2414"),
            accentGlow = AndroidColor.parseColor("#FF5714"),
            boneOrIron = AndroidColor.parseColor("#291714"),
            clawColor = AndroidColor.parseColor("#FEF08A"),
            mawColor = AndroidColor.parseColor("#EA580C"),
            eyeColor = AndroidColor.parseColor("#FEF08A")
        )
        BlightedBjornBossMenacingVariant.BLIGHTED_WENDIGO_BJORN -> MenacingBjornPalette(
            furShadow = AndroidColor.parseColor("#100E18"),
            furMid = AndroidColor.parseColor("#272036"),
            furRidge = AndroidColor.parseColor("#423659"),
            accentGlow = AndroidColor.parseColor("#A3E635"),
            boneOrIron = AndroidColor.parseColor("#DDD6C4"),
            clawColor = AndroidColor.parseColor("#A855F7"),
            mawColor = AndroidColor.parseColor("#221036"),
            eyeColor = AndroidColor.parseColor("#A3E635")
        )
    }

    fun drawVariant(canvas: Canvas, cx: Float, cy: Float, size: Float, variant: BlightedBjornBossMenacingVariant) {
        val p = palette(variant)
        val s = size * 0.50f
        val ol = (s * 0.044f).coerceAtLeast(1.8f)

        // Violent clawed ground crater + aura
        drawBossGroundAura(canvas, glow, stroke, cx, cy + s * 0.52f, s * 0.94f, s * 0.28f, p.accentGlow, 10)
        drawClawGroundSlashes(canvas, cx, cy + s * 0.58f, s, ol, p)

        // Dread ambient shadow aura behind hunched monster
        drawProposalRadialGlow(canvas, glow, cx, cy - s * 0.10f, s * 0.92f, withProposalAlpha(p.accentGlow, 85))

        // Towering jagged dorsal hump / spine blades / impaled spears / thorn antlers
        drawMenacingBackTrophies(canvas, cx, cy, s, ol, p, variant)

        // Hulking forward-hunched jagged beast silhouette (sharp fur spikes, NOT round!)
        drawJaggedHunchedBody(canvas, cx, cy, s, ol, p, variant)

        // Massive crouched predator forelimbs & scythe-claws slammed forward
        drawPredatorForelimb(canvas, cx, cy, s, ol, p, variant, -1f)
        drawPredatorForelimb(canvas, cx, cy, s, ol, p, variant, 1f)

        // Terrifying lowered snarling angular predator head + gaping fanged maw
        drawMenacingPredatorHead(canvas, cx, cy, s, ol, p, variant)
    }

    private fun drawClawGroundSlashes(canvas: Canvas, cx: Float, cy: Float, s: Float, ol: Float, p: MenacingBjornPalette) {
        stroke.color = withProposalAlpha(p.accentGlow, 200)
        stroke.strokeWidth = ol * 0.9f
        for (i in -1..1) {
            val sx = cx + i * s * 0.26f
            canvas.drawLine(sx - s * 0.14f, cy - s * 0.06f, sx + s * 0.10f, cy + s * 0.10f, stroke)
        }
    }

    private fun drawMenacingBackTrophies(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: MenacingBjornPalette,
        variant: BlightedBjornBossMenacingVariant
    ) {
        when (variant) {
            BlightedBjornBossMenacingVariant.BLOOD_MAW_ALPHA -> {
                // Broken Viking spears & jagged deadwood stakes jutting out of back hump
                stroke.color = p.boneOrIron
                stroke.strokeWidth = ol * 1.45f
                canvas.drawLine(cx - s * 0.26f, cy - s * 0.34f, cx - s * 0.66f, cy - s * 0.80f, stroke)
                canvas.drawLine(cx + s * 0.20f, cy - s * 0.40f, cx + s * 0.62f, cy - s * 0.84f, stroke)
                canvas.drawLine(cx - s * 0.04f, cy - s * 0.44f, cx - s * 0.18f, cy - s * 0.82f, stroke)
                // Bloodied steel spearheads
                fill.color = AndroidColor.parseColor("#94A3B8")
                for ((tx, ty) in listOf(-0.68f to -0.82f, 0.64f to -0.86f)) {
                    val tip = Path().apply {
                        moveTo(cx + tx * s, cy + ty * s)
                        lineTo(cx + (tx - 0.06f) * s, cy + (ty + 0.12f) * s)
                        lineTo(cx + (tx + 0.08f) * s, cy + (ty + 0.08f) * s)
                        close()
                    }
                    canvas.drawPath(tip, fill)
                }
            }
            BlightedBjornBossMenacingVariant.FIMBULVETR_DIRE_MAULER -> {
                // Razor asymmetric glacier blades bursting from spine
                val spikes = listOf(
                    Triple(-0.46f, -0.34f, -0.76f),
                    Triple(-0.18f, -0.44f, -0.86f),
                    Triple(0.14f, -0.44f, -0.88f),
                    Triple(0.46f, -0.34f, -0.72f)
                )
                for ((bx, by, ty) in spikes) {
                    val blade = Path().apply {
                        moveTo(cx + (bx - 0.11f) * s, cy + by * s)
                        lineTo(cx + (bx * 1.25f) * s, cy + ty * s)
                        lineTo(cx + (bx + 0.11f) * s, cy + by * s)
                        close()
                    }
                    fill.color = p.boneOrIron
                    canvas.drawPath(blade, fill)
                    stroke.color = p.outline
                    stroke.strokeWidth = ol * 0.85f
                    canvas.drawPath(blade, stroke)
                }
            }
            BlightedBjornBossMenacingVariant.MUSPEL_HELL_BJORN -> {
                // Jagged obsidian volcanic spikes + roaring fire plumes
                for (i in -3..3) {
                    val bx = cx + i * s * 0.17f
                    val by = cy - s * 0.36f + kotlin.math.abs(i) * s * 0.06f
                    val h = s * (0.44f - kotlin.math.abs(i) * 0.05f)
                    val flame = Path().apply {
                        moveTo(bx - s * 0.11f, by + s * 0.06f)
                        lineTo(bx + i * s * 0.04f, by - h)
                        lineTo(bx + s * 0.11f, by + s * 0.06f)
                        close()
                    }
                    fill.color = if (i % 2 == 0) p.accentGlow else p.boneOrIron
                    canvas.drawPath(flame, fill)
                    stroke.color = p.outline
                    stroke.strokeWidth = ol * 0.8f
                    canvas.drawPath(flame, stroke)
                }
            }
            BlightedBjornBossMenacingVariant.BLIGHTED_WENDIGO_BJORN -> {
                // Massive twisted black thorn-antlers towering over back & head
                stroke.color = p.outline
                stroke.strokeWidth = ol * 2.0f
                for (dir in listOf(-1f, 1f)) {
                    val ant = Path().apply {
                        moveTo(cx + dir * s * 0.14f, cy - s * 0.32f)
                        quadTo(cx + dir * s * 0.56f, cy - s * 0.54f, cx + dir * s * 0.68f, cy - s * 0.88f)
                        moveTo(cx + dir * s * 0.38f, cy - s * 0.52f)
                        lineTo(cx + dir * s * 0.30f, cy - s * 0.84f)
                        moveTo(cx + dir * s * 0.52f, cy - s * 0.64f)
                        lineTo(cx + dir * s * 0.82f, cy - s * 0.68f)
                    }
                    canvas.drawPath(ant, stroke)
                    stroke.color = p.boneOrIron
                    stroke.strokeWidth = ol * 0.95f
                    canvas.drawPath(ant, stroke)
                    stroke.color = p.outline
                    stroke.strokeWidth = ol * 2.0f
                }
            }
            else -> {
                // Jagged bone/iron dorsal spikes for Bone-Mauler & War-Fiend
                for (i in -2..2) {
                    val bx = cx + i * s * 0.22f
                    val by = cy - s * 0.38f + kotlin.math.abs(i) * s * 0.06f
                    val sp = Path().apply {
                        moveTo(bx - s * 0.09f, by + s * 0.08f)
                        lineTo(bx + i * s * 0.05f, by - s * 0.34f)
                        lineTo(bx + s * 0.09f, by + s * 0.08f)
                        close()
                    }
                    fill.color = p.boneOrIron
                    canvas.drawPath(sp, fill)
                    stroke.color = p.outline
                    stroke.strokeWidth = ol * 0.85f
                    canvas.drawPath(sp, stroke)
                }
            }
        }
    }

    private fun drawJaggedHunchedBody(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: MenacingBjornPalette,
        variant: BlightedBjornBossMenacingVariant
    ) {
        // Sharp, ragged hunched apex-beast silhouette (spiked shoulder fur tufts, deep menacing hunch)
        val body = Path().apply {
            moveTo(cx, cy - s * 0.62f)
            lineTo(cx + s * 0.24f, cy - s * 0.54f)
            lineTo(cx + s * 0.44f, cy - s * 0.60f)
            lineTo(cx + s * 0.62f, cy - s * 0.36f)
            lineTo(cx + s * 0.76f, cy - s * 0.24f)
            lineTo(cx + s * 0.66f, cy + s * 0.06f)
            lineTo(cx + s * 0.54f, cy + s * 0.34f)
            lineTo(cx, cy + s * 0.44f)
            lineTo(cx - s * 0.54f, cy + s * 0.34f)
            lineTo(cx - s * 0.66f, cy + s * 0.06f)
            lineTo(cx - s * 0.76f, cy - s * 0.24f)
            lineTo(cx - s * 0.62f, cy - s * 0.36f)
            lineTo(cx - s * 0.44f, cy - s * 0.60f)
            lineTo(cx - s * 0.24f, cy - s * 0.54f)
            close()
        }
        fill.color = p.furShadow
        canvas.drawPath(body, fill)

        // Angular hunched shoulder highlight plane
        val hump = Path().apply {
            moveTo(cx, cy - s * 0.56f)
            lineTo(cx + s * 0.48f, cy - s * 0.42f)
            lineTo(cx + s * 0.54f, cy - s * 0.08f)
            lineTo(cx, cy + s * 0.06f)
            lineTo(cx - s * 0.54f, cy - s * 0.08f)
            lineTo(cx - s * 0.48f, cy - s * 0.42f)
            close()
        }
        fill.color = p.furMid
        canvas.drawPath(hump, fill)

        stroke.color = p.outline
        stroke.strokeWidth = ol * 1.15f
        canvas.drawPath(body, stroke)

        // Horrifying torso features (exposed ribs, iron armor + chains, magma cracks, deep claw scars)
        when (variant) {
            BlightedBjornBossMenacingVariant.HELHEIM_BONE_MAULER -> {
                drawProposalRadialGlow(canvas, glow, cx, cy + s * 0.08f, s * 0.34f, withProposalAlpha(p.accentGlow, 175))
                stroke.color = p.boneOrIron
                stroke.strokeWidth = ol * 1.1f
                for (r in 0..2) {
                    val ry = cy - s * 0.06f + r * s * 0.11f
                    canvas.drawArc(RectF(cx - s * 0.34f, ry - s * 0.06f, cx + s * 0.34f, ry + s * 0.08f), 15f, 150f, false, stroke)
                }
            }
            BlightedBjornBossMenacingVariant.IRON_JAWS_WAR_FIEND -> {
                for (dir in listOf(-1f, 1f)) {
                    val pauldron = Path().apply {
                        moveTo(cx + dir * s * 0.26f, cy - s * 0.44f)
                        lineTo(cx + dir * s * 0.66f, cy - s * 0.36f)
                        lineTo(cx + dir * s * 0.72f, cy - s * 0.02f)
                        lineTo(cx + dir * s * 0.34f, cy - s * 0.04f)
                        close()
                    }
                    fill.color = p.boneOrIron
                    canvas.drawPath(pauldron, fill)
                    stroke.color = p.outline
                    stroke.strokeWidth = ol
                    canvas.drawPath(pauldron, stroke)
                }
            }
            BlightedBjornBossMenacingVariant.MUSPEL_HELL_BJORN -> {
                stroke.color = p.accentGlow
                stroke.strokeWidth = ol * 1.3f
                canvas.drawLine(cx - s * 0.48f, cy - s * 0.34f, cx - s * 0.16f, cy - s * 0.08f, stroke)
                canvas.drawLine(cx + s * 0.48f, cy - s * 0.34f, cx + s * 0.16f, cy - s * 0.08f, stroke)
                stroke.color = p.clawColor
                stroke.strokeWidth = ol * 0.6f
                canvas.drawLine(cx - s * 0.44f, cy - s * 0.32f, cx - s * 0.18f, cy - s * 0.10f, stroke)
                canvas.drawLine(cx + s * 0.44f, cy - s * 0.32f, cx + s * 0.18f, cy - s * 0.10f, stroke)
            }
            else -> {
                // Glowing / bleeding deep slash scars across shoulders
                stroke.color = p.accentGlow
                stroke.strokeWidth = ol * 0.95f
                canvas.drawLine(cx - s * 0.50f, cy - s * 0.32f, cx - s * 0.24f, cy - s * 0.08f, stroke)
                canvas.drawLine(cx - s * 0.42f, cy - s * 0.38f, cx - s * 0.18f, cy - s * 0.14f, stroke)
                canvas.drawLine(cx + s * 0.48f, cy - s * 0.30f, cx + s * 0.22f, cy - s * 0.06f, stroke)
            }
        }
    }

    private fun drawPredatorForelimb(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: MenacingBjornPalette,
        variant: BlightedBjornBossMenacingVariant,
        dir: Float
    ) {
        // Massive angled forearm lunging forward
        val arm = Path().apply {
            moveTo(cx + dir * s * 0.44f, cy - s * 0.04f)
            lineTo(cx + dir * s * 0.78f, cy + s * 0.14f)
            lineTo(cx + dir * s * 0.72f, cy + s * 0.44f)
            lineTo(cx + dir * s * 0.38f, cy + s * 0.38f)
            close()
        }
        fill.color = p.furMid
        canvas.drawPath(arm, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol * 1.05f
        canvas.drawPath(arm, stroke)

        // Broken iron shackles dangling from wrists for Iron-Jaws & Bone-Mauler
        if (variant == BlightedBjornBossMenacingVariant.IRON_JAWS_WAR_FIEND ||
            variant == BlightedBjornBossMenacingVariant.HELHEIM_BONE_MAULER
        ) {
            stroke.color = AndroidColor.parseColor("#64748B")
            stroke.strokeWidth = ol * 1.25f
            canvas.drawLine(cx + dir * s * 0.44f, cy + s * 0.28f, cx + dir * s * 0.74f, cy + s * 0.28f, stroke)
            canvas.drawLine(cx + dir * s * 0.74f, cy + s * 0.28f, cx + dir * s * 0.90f, cy + s * 0.48f, stroke)
        }

        // 4 Huge curved razor scythe-claws
        val baseY = cy + s * 0.36f
        for (c in 0..3) {
            val clx = cx + dir * (s * 0.42f + c * s * 0.095f)
            val claw = Path().apply {
                moveTo(clx - s * 0.036f, baseY)
                quadTo(clx + dir * s * 0.04f, baseY + s * 0.16f, clx - dir * s * 0.04f, baseY + s * 0.34f)
                quadTo(clx + dir * s * 0.01f, baseY + s * 0.14f, clx + s * 0.036f, baseY)
                close()
            }
            fill.color = p.clawColor
            canvas.drawPath(claw, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.75f
            canvas.drawPath(claw, stroke)
        }
    }

    private fun drawMenacingPredatorHead(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: MenacingBjornPalette,
        variant: BlightedBjornBossMenacingVariant
    ) {
        // Lowered, forward-thrust angular predator skull (sits LOW in front of towering hunch!)
        val hy = cy - s * 0.04f

        // Torn jagged wolf/dire-bear ears (angled BACK in fury, NOT round teddy ears!)
        for (dir in listOf(-1f, 1f)) {
            val ear = Path().apply {
                moveTo(cx + dir * s * 0.16f, hy - s * 0.22f)
                lineTo(cx + dir * s * 0.38f, hy - s * 0.36f)
                lineTo(cx + dir * s * 0.32f, hy - s * 0.12f)
                close()
            }
            fill.color = p.furShadow
            canvas.drawPath(ear, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.95f
            canvas.drawPath(ear, stroke)
        }

        // Sharp angular skull / heavy furrowed cranium
        val cranium = Path().apply {
            moveTo(cx, hy - s * 0.32f)
            lineTo(cx + s * 0.32f, hy - s * 0.18f)
            lineTo(cx + s * 0.36f, hy + s * 0.04f)
            lineTo(cx + s * 0.24f, hy + s * 0.34f)
            lineTo(cx, hy + s * 0.42f)
            lineTo(cx - s * 0.24f, hy + s * 0.34f)
            lineTo(cx - s * 0.36f, hy + s * 0.04f)
            lineTo(cx - s * 0.32f, hy - s * 0.18f)
            close()
        }
        fill.color = when (variant) {
            BlightedBjornBossMenacingVariant.HELHEIM_BONE_MAULER,
            BlightedBjornBossMenacingVariant.BLIGHTED_WENDIGO_BJORN -> p.boneOrIron
            else -> p.furMid
        }
        canvas.drawPath(cranium, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol * 1.15f
        canvas.drawPath(cranium, stroke)

        // Iron executioner faceplate for War-Fiend
        if (variant == BlightedBjornBossMenacingVariant.IRON_JAWS_WAR_FIEND) {
            val mask = Path().apply {
                moveTo(cx - s * 0.30f, hy - s * 0.16f)
                lineTo(cx, hy - s * 0.34f)
                lineTo(cx + s * 0.30f, hy - s * 0.16f)
                lineTo(cx + s * 0.22f, hy + s * 0.04f)
                lineTo(cx, hy - s * 0.04f)
                lineTo(cx - s * 0.22f, hy + s * 0.04f)
                close()
            }
            fill.color = p.boneOrIron
            canvas.drawPath(mask, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol
            canvas.drawPath(mask, stroke)
        }

        // Deep furrowed shadow brow ridge
        val brow = Path().apply {
            moveTo(cx - s * 0.28f, hy - s * 0.14f)
            lineTo(cx, hy - s * 0.04f)
            lineTo(cx + s * 0.28f, hy - s * 0.14f)
            lineTo(cx + s * 0.22f, hy - s * 0.02f)
            lineTo(cx, hy + s * 0.05f)
            lineTo(cx - s * 0.22f, hy - s * 0.02f)
            close()
        }
        fill.color = p.outline
        canvas.drawPath(brow, fill)

        // Fiercely slanted burning predatory slit eyes (one scarred blind eye on Blood-Maw!)
        for (dir in listOf(-1f, 1f)) {
            if (variant == BlightedBjornBossMenacingVariant.BLOOD_MAW_ALPHA && dir < 0f) {
                // Bleeding vertical eye-slash scar!
                stroke.color = p.accentGlow
                stroke.strokeWidth = ol * 1.0f
                canvas.drawLine(cx - s * 0.18f, hy - s * 0.20f, cx - s * 0.08f, hy + s * 0.08f, stroke)
            } else {
                val ex = cx + dir * s * 0.13f
                val ey = hy - s * 0.04f
                drawProposalRadialGlow(canvas, glow, ex, ey, s * 0.13f, withProposalAlpha(p.eyeColor, 200))
                val eyeSlit = Path().apply {
                    moveTo(cx + dir * s * 0.04f, hy + s * 0.01f)
                    lineTo(cx + dir * s * 0.22f, hy - s * 0.09f)
                    lineTo(cx + dir * s * 0.17f, hy + s * 0.02f)
                    close()
                }
                fill.color = p.eyeColor
                canvas.drawPath(eyeSlit, fill)
            }
        }

        // Wide-open TERRIFYING roaring fanged maw (huge jagged upper + lower fangs!)
        val maw = Path().apply {
            moveTo(cx - s * 0.22f, hy + s * 0.14f)
            lineTo(cx, hy + s * 0.08f)
            lineTo(cx + s * 0.22f, hy + s * 0.14f)
            lineTo(cx + s * 0.18f, hy + s * 0.36f)
            lineTo(cx, hy + s * 0.40f)
            lineTo(cx - s * 0.18f, hy + s * 0.36f)
            close()
        }
        fill.color = p.mawColor
        canvas.drawPath(maw, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol
        canvas.drawPath(maw, stroke)

        // Upper jagged fangs (huge outer canines + inner teeth)
        val upperFangs = listOf(-0.15f to 0.16f, -0.06f to 0.09f, 0.06f to 0.09f, 0.15f to 0.16f)
        for ((fx, len) in upperFangs) {
            val tooth = Path().apply {
                moveTo(cx + (fx - 0.036f) * s, hy + s * 0.13f)
                lineTo(cx + (fx + 0.036f) * s, hy + s * 0.13f)
                lineTo(cx + fx * s, hy + (0.13f + len) * s)
                close()
            }
            fill.color = AndroidColor.parseColor("#F8FAFC")
            canvas.drawPath(tooth, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.55f
            canvas.drawPath(tooth, stroke)
        }

        // Lower jagged fangs jutting upward
        for (fx in listOf(-0.12f, 0.0f, 0.12f)) {
            val tooth = Path().apply {
                moveTo(cx + (fx - 0.032f) * s, hy + s * 0.36f)
                lineTo(cx + (fx + 0.032f) * s, hy + s * 0.36f)
                lineTo(cx + fx * s, hy + s * 0.23f)
                close()
            }
            fill.color = AndroidColor.parseColor("#F8FAFC")
            canvas.drawPath(tooth, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol * 0.55f
            canvas.drawPath(tooth, stroke)
        }

        // Dripping blood / venom / molten fire from jaws
        fill.color = p.accentGlow
        canvas.drawCircle(cx - s * 0.14f, hy + s * 0.43f, s * 0.032f, fill)
        canvas.drawCircle(cx + s * 0.11f, hy + s * 0.46f, s * 0.026f, fill)
    }
}
