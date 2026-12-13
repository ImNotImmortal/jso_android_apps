package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

enum class FireElementalBossVariant {
    MUSPEL_FLAME_LORD,
    CALDERA_MAGMA_SOVEREIGN,
    ASTRAL_NOVA_ARCHON,
    HELHEIM_SOUL_PYRE_LORD,
    SURTR_CRIMSON_AVATAR,
    ASHEN_CINDER_SOVEREIGN
}

private val fireElementalBossSpecs = listOf(
    ProposalVariantCardSpec(
        variant = FireElementalBossVariant.MUSPEL_FLAME_LORD,
        title = "B1. PÁN PLAMEŇOV (Muspel Flame-Lord)",
        subtitle = "Rohatá sopečná koruna, levitujúce čadičové plecnice, solárne jadro a dvojité plamenné čepele",
        swatches = listOf(0xFF1A0D0B, 0xFF7C1D13, 0xFFFF5714, 0xFFFACC15, 0xFFFFFBEB),
        accentBorder = Color(0xFFFF5714)
    ),
    ProposalVariantCardSpec(
        variant = FireElementalBossVariant.CALDERA_MAGMA_SOVEREIGN,
        title = "B2. OBSIDIÁNOVÝ KOLOS (Magma-Sovereign)",
        subtitle = "Sopečné čadičové brnenie s komínmi lávy, ostnatá prilba a obrie roztavené kladivové päste",
        swatches = listOf(0xFF140B0A, 0xFF3A1A16, 0xFFEA580C, 0xFFFDE047),
        accentBorder = Color(0xFFEA580C)
    ),
    ProposalVariantCardSpec(
        variant = FireElementalBossVariant.ASTRAL_NOVA_ARCHON,
        title = "B3. HVIEZDNY ARCHÓN (Astral Nova-Archon)",
        subtitle = "Azúrovo-biela plazma, zlatý runový astroláb za chrbtom, dvojité bleskové kopije a elektrické iskry",
        swatches = listOf(0xFF0A1426, 0xFF1D4ED8, 0xFF38BDF8, 0xFFEAB308, 0xFFE0F7FF),
        accentBorder = Color(0xFF38BDF8)
    ),
    ProposalVariantCardSpec(
        variant = FireElementalBossVariant.HELHEIM_SOUL_PYRE_LORD,
        title = "B4. PÁN HRANÍC HELHEIMU (Soul-Pyre Lord)",
        subtitle = "Rohatá železná koruna nad horiacou lebkou, smaragdový oheň duší, rebrové štíty a kosy",
        swatches = listOf(0xFF0C1A12, 0xFF166534, 0xFF22C55E, 0xFFE2DCCB),
        accentBorder = Color(0xFF22C55E)
    ),
    ProposalVariantCardSpec(
        variant = FireElementalBossVariant.SURTR_CRIMSON_AVATAR,
        title = "B5. SURTROV KRVAVÝ AVATAR (Crimson Avatar)",
        subtitle = "Šarlátový oheň Ragnaröku, železná koruna Surtra, plamenný obojručný meč a búrka uhlíkov",
        swatches = listOf(0xFF1C080B, 0xFF7F1D1D, 0xFFEF4444, 0xFFFACC15),
        accentBorder = Color(0xFFEF4444)
    ),
    ProposalVariantCardSpec(
        variant = FireElementalBossVariant.ASHEN_CINDER_SOVEREIGN,
        title = "B6. CISÁR POPOLA (Ashen Cinder-Sovereign)",
        subtitle = "Búrkový mrak popola a čadičových úlomkov, žeravá koruna, pukajúce srdce a cyklón iskier",
        swatches = listOf(0xFF141111, 0xFF3B3534, 0xFF78716C, 0xFFF97316, 0xFFFEF08A),
        accentBorder = Color(0xFF9CA3AF)
    )
)

@Preview(name = "Ohnivý Elementál Boss - Prehľad 6 modelov", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 920, heightDp = 820)
@Composable
fun FireElementalBossAllProposalsPreview() {
    val renderer = FireElementalBossProposalsRenderer()
    ProposalSixGridScreen(
        headerTitle = "OHNIVÝ ELEMENTÁL BOSS / MUSPEL FIRE ELEMENTAL BOSS — 6 VIZUÁLNYCH MODELOV",
        cards = fireElementalBossSpecs
    ) { canvas, cx, cy, size, variant ->
        renderer.drawVariant(canvas, cx, cy, size, variant)
    }
}

@Preview(name = "Elementál Boss B1", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun FireElementalBossVariant1Preview() = ProposalSingleScreen(fireElementalBossSpecs[0], FireElementalBossProposalsRenderer()::drawVariant)

@Preview(name = "Elementál Boss B2", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun FireElementalBossVariant2Preview() = ProposalSingleScreen(fireElementalBossSpecs[1], FireElementalBossProposalsRenderer()::drawVariant)

@Preview(name = "Elementál Boss B3", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun FireElementalBossVariant3Preview() = ProposalSingleScreen(fireElementalBossSpecs[2], FireElementalBossProposalsRenderer()::drawVariant)

@Preview(name = "Elementál Boss B4", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun FireElementalBossVariant4Preview() = ProposalSingleScreen(fireElementalBossSpecs[3], FireElementalBossProposalsRenderer()::drawVariant)

@Preview(name = "Elementál Boss B5", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun FireElementalBossVariant5Preview() = ProposalSingleScreen(fireElementalBossSpecs[4], FireElementalBossProposalsRenderer()::drawVariant)

@Preview(name = "Elementál Boss B6", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun FireElementalBossVariant6Preview() = ProposalSingleScreen(fireElementalBossSpecs[5], FireElementalBossProposalsRenderer()::drawVariant)

private data class ElementalBossPalette(
    val outerFlame: Int,
    val midFlame: Int,
    val coreHot: Int,
    val armorDark: Int,
    val armorTrim: Int,
    val eyeColor: Int,
    val outline: Int = AndroidColor.parseColor("#0D0807")
)

private class FireElementalBossProposalsRenderer {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private fun palette(v: FireElementalBossVariant) = when (v) {
        FireElementalBossVariant.MUSPEL_FLAME_LORD -> ElementalBossPalette(
            outerFlame = AndroidColor.parseColor("#9A1C12"),
            midFlame = AndroidColor.parseColor("#FF5714"),
            coreHot = AndroidColor.parseColor("#FFFBEB"),
            armorDark = AndroidColor.parseColor("#241513"),
            armorTrim = AndroidColor.parseColor("#FACC15"),
            eyeColor = AndroidColor.parseColor("#FFFFFF")
        )
        FireElementalBossVariant.CALDERA_MAGMA_SOVEREIGN -> ElementalBossPalette(
            outerFlame = AndroidColor.parseColor("#7C2D12"),
            midFlame = AndroidColor.parseColor("#EA580C"),
            coreHot = AndroidColor.parseColor("#FEF08A"),
            armorDark = AndroidColor.parseColor("#1D1210"),
            armorTrim = AndroidColor.parseColor("#F97316"),
            eyeColor = AndroidColor.parseColor("#FEF08A")
        )
        FireElementalBossVariant.ASTRAL_NOVA_ARCHON -> ElementalBossPalette(
            outerFlame = AndroidColor.parseColor("#1D4ED8"),
            midFlame = AndroidColor.parseColor("#38BDF8"),
            coreHot = AndroidColor.parseColor("#F0F9FF"),
            armorDark = AndroidColor.parseColor("#0F1F3D"),
            armorTrim = AndroidColor.parseColor("#EAB308"),
            eyeColor = AndroidColor.parseColor("#FFFFFF")
        )
        FireElementalBossVariant.HELHEIM_SOUL_PYRE_LORD -> ElementalBossPalette(
            outerFlame = AndroidColor.parseColor("#14532D"),
            midFlame = AndroidColor.parseColor("#22C55E"),
            coreHot = AndroidColor.parseColor("#DCFCE7"),
            armorDark = AndroidColor.parseColor("#1A2420"),
            armorTrim = AndroidColor.parseColor("#E2DCCB"),
            eyeColor = AndroidColor.parseColor("#BBF7D0")
        )
        FireElementalBossVariant.SURTR_CRIMSON_AVATAR -> ElementalBossPalette(
            outerFlame = AndroidColor.parseColor("#7F1D1D"),
            midFlame = AndroidColor.parseColor("#EF4444"),
            coreHot = AndroidColor.parseColor("#FEF08A"),
            armorDark = AndroidColor.parseColor("#1F0D0F"),
            armorTrim = AndroidColor.parseColor("#64748B"),
            eyeColor = AndroidColor.parseColor("#FACC15")
        )
        FireElementalBossVariant.ASHEN_CINDER_SOVEREIGN -> ElementalBossPalette(
            outerFlame = AndroidColor.parseColor("#3B3534"),
            midFlame = AndroidColor.parseColor("#78716C"),
            coreHot = AndroidColor.parseColor("#FEF08A"),
            armorDark = AndroidColor.parseColor("#181515"),
            armorTrim = AndroidColor.parseColor("#F97316"),
            eyeColor = AndroidColor.parseColor("#FF7A1A")
        )
    }

    fun drawVariant(canvas: Canvas, cx: Float, cy: Float, size: Float, variant: FireElementalBossVariant) {
        val p = palette(variant)
        val s = size * 0.50f
        val ol = (s * 0.044f).coerceAtLeast(1.8f)

        // Cataclysmic boss ground aura
        val auraColor = if (variant == FireElementalBossVariant.ASHEN_CINDER_SOVEREIGN) p.armorTrim else p.midFlame
        drawBossGroundAura(canvas, glow, stroke, cx, cy + s * 0.54f, s * 0.94f, s * 0.30f, auraColor, 14)

        // Back radiant aura / Astral astrolabe ring
        drawProposalRadialGlow(canvas, glow, cx, cy - s * 0.04f, s * 0.96f, withProposalAlpha(auraColor, 95))
        if (variant == FireElementalBossVariant.ASTRAL_NOVA_ARCHON) {
            stroke.color = withProposalAlpha(p.armorTrim, 215)
            stroke.strokeWidth = ol * 1.15f
            canvas.drawCircle(cx, cy - s * 0.14f, s * 0.68f, stroke)
            stroke.color = withProposalAlpha(p.midFlame, 175)
            stroke.strokeWidth = ol * 0.7f
            canvas.drawCircle(cx, cy - s * 0.14f, s * 0.56f, stroke)
        }

        // Swirling elemental vortex body
        val vortex = Path().apply {
            moveTo(cx, cy + s * 0.64f)
            quadTo(cx - s * 0.42f, cy + s * 0.34f, cx - s * 0.48f, cy - s * 0.12f)
            quadTo(cx - s * 0.54f, cy - s * 0.50f, cx - s * 0.20f, cy - s * 0.58f)
            lineTo(cx, cy - s * 0.84f)
            lineTo(cx + s * 0.20f, cy - s * 0.58f)
            quadTo(cx + s * 0.54f, cy - s * 0.50f, cx + s * 0.48f, cy - s * 0.12f)
            quadTo(cx + s * 0.42f, cy + s * 0.34f, cx, cy + s * 0.64f)
            close()
        }
        fill.color = p.outerFlame
        canvas.drawPath(vortex, fill)

        val innerFlame = Path().apply {
            moveTo(cx, cy + s * 0.44f)
            quadTo(cx - s * 0.30f, cy + s * 0.16f, cx - s * 0.32f, cy - s * 0.16f)
            quadTo(cx - s * 0.26f, cy - s * 0.48f, cx, cy - s * 0.68f)
            quadTo(cx + s * 0.26f, cy - s * 0.48f, cx + s * 0.32f, cy - s * 0.16f)
            quadTo(cx + s * 0.30f, cy + s * 0.16f, cx, cy + s * 0.44f)
            close()
        }
        fill.color = p.midFlame
        canvas.drawPath(innerFlame, fill)

        stroke.color = p.outline
        stroke.strokeWidth = ol
        canvas.drawPath(vortex, stroke)

        // Blazing furnace core
        drawProposalRadialGlow(canvas, glow, cx, cy - s * 0.04f, s * 0.36f, withProposalAlpha(p.coreHot, 185))
        fill.color = if (variant == FireElementalBossVariant.ASHEN_CINDER_SOVEREIGN) p.armorTrim else p.coreHot
        canvas.drawOval(RectF(cx - s * 0.16f, cy - s * 0.20f, cx + s * 0.16f, cy + s * 0.16f), fill)

        // Floating volcanic / bone / astral boss pauldrons & weapon arms
        drawBossShouldersAndWeapons(canvas, cx, cy, s, ol, p, variant, -1f)
        drawBossShouldersAndWeapons(canvas, cx, cy, s, ol, p, variant, 1f)

        // Head / Skull + Boss Crown
        drawBossHeadAndCrown(canvas, cx, cy, s, ol, p, variant)

        // Rising storm of embers / plasma sparks
        val embers = listOf(-0.82f to -0.46f, 0.82f to -0.46f, -0.66f to 0.46f, 0.66f to 0.46f, -0.34f to -0.78f, 0.34f to -0.78f)
        embers.forEachIndexed { idx, (ox, oy) ->
            val ex = cx + ox * s
            val ey = cy + oy * s
            fill.color = if (idx % 2 == 0) p.coreHot else auraColor
            canvas.drawCircle(ex, ey, s * (0.042f + (idx % 2) * 0.015f), fill)
        }
    }

    private fun drawBossShouldersAndWeapons(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: ElementalBossPalette,
        variant: FireElementalBossVariant,
        dir: Float
    ) {
        // Floating armored shoulder shard
        val sx = cx + dir * s * 0.54f
        val sy = cy - s * 0.24f
        val pauldron = Path().apply {
            moveTo(sx - dir * s * 0.16f, sy - s * 0.10f)
            lineTo(sx + dir * s * 0.22f, sy - s * 0.28f)
            lineTo(sx + dir * s * 0.26f, sy + s * 0.08f)
            lineTo(sx - dir * s * 0.08f, sy + s * 0.14f)
            close()
        }
        fill.color = if (variant == FireElementalBossVariant.HELHEIM_SOUL_PYRE_LORD) p.armorTrim else p.armorDark
        canvas.drawPath(pauldron, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol
        canvas.drawPath(pauldron, stroke)

        // Glowing trim crack on pauldron
        stroke.color = if (variant == FireElementalBossVariant.ASHEN_CINDER_SOVEREIGN) p.armorTrim else p.midFlame
        stroke.strokeWidth = ol * 0.75f
        canvas.drawLine(sx - dir * s * 0.04f, sy - s * 0.08f, sx + dir * s * 0.14f, sy + s * 0.02f, stroke)

        // Weapon arm (flame blades / magma hammer-fists / plasma lances / greatsword)
        val wx = cx + dir * s * 0.74f
        val wy = cy + s * 0.16f
        when (variant) {
            FireElementalBossVariant.CALDERA_MAGMA_SOVEREIGN -> {
                // Giant volcanic hammer-fist
                val fist = RectF(wx - s * 0.18f, wy - s * 0.16f, wx + s * 0.18f, wy + s * 0.22f)
                fill.color = p.armorDark
                canvas.drawRoundRect(fist, s * 0.06f, s * 0.06f, fill)
                stroke.color = p.outline
                stroke.strokeWidth = ol
                canvas.drawRoundRect(fist, s * 0.06f, s * 0.06f, stroke)
                stroke.color = p.coreHot
                stroke.strokeWidth = ol * 0.8f
                canvas.drawLine(wx - s * 0.10f, wy, wx + s * 0.10f, wy + s * 0.08f, stroke)
            }
            FireElementalBossVariant.SURTR_CRIMSON_AVATAR -> {
                // Blazing Surtr greatsword blade on right, flame gauntlet on left
                if (dir > 0f) {
                    val blade = Path().apply {
                        moveTo(wx - s * 0.08f, wy + s * 0.32f)
                        lineTo(wx + s * 0.08f, wy + s * 0.32f)
                        lineTo(wx + s * 0.14f, wy - s * 0.56f)
                        lineTo(wx, wy - s * 0.78f)
                        lineTo(wx - s * 0.14f, wy - s * 0.56f)
                        close()
                    }
                    fill.color = p.midFlame
                    canvas.drawPath(blade, fill)
                    fill.color = p.coreHot
                    canvas.drawRect(wx - s * 0.03f, wy - s * 0.52f, wx + s * 0.03f, wy + s * 0.26f, fill)
                    stroke.color = p.outline
                    stroke.strokeWidth = ol * 0.9f
                    canvas.drawPath(blade, stroke)
                } else {
                    fill.color = p.midFlame
                    canvas.drawCircle(wx, wy, s * 0.15f, fill)
                    fill.color = p.coreHot
                    canvas.drawCircle(wx, wy, s * 0.07f, fill)
                }
            }
            else -> {
                // Sweeping elemental blade-arm
                val blade = Path().apply {
                    moveTo(wx - dir * s * 0.12f, wy - s * 0.14f)
                    lineTo(wx + dir * s * 0.12f, wy - s * 0.04f)
                    lineTo(wx + dir * s * 0.20f, wy + s * 0.38f)
                    lineTo(wx - dir * s * 0.06f, wy + s * 0.20f)
                    close()
                }
                fill.color = if (variant == FireElementalBossVariant.ASHEN_CINDER_SOVEREIGN) p.armorTrim else p.midFlame
                canvas.drawPath(blade, fill)
                stroke.color = p.outline
                stroke.strokeWidth = ol * 0.85f
                canvas.drawPath(blade, stroke)
            }
        }
    }

    private fun drawBossHeadAndCrown(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        ol: Float,
        p: ElementalBossPalette,
        variant: FireElementalBossVariant
    ) {
        val hy = cy - s * 0.42f

        // Head / Armored helm / Spectral Skull
        if (variant == FireElementalBossVariant.HELHEIM_SOUL_PYRE_LORD) {
            fill.color = p.armorTrim
            canvas.drawCircle(cx, hy, s * 0.19f, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol
            canvas.drawCircle(cx, hy, s * 0.19f, stroke)
        } else {
            val head = Path().apply {
                moveTo(cx, hy - s * 0.24f)
                lineTo(cx + s * 0.20f, hy - s * 0.04f)
                lineTo(cx + s * 0.14f, hy + s * 0.18f)
                lineTo(cx, hy + s * 0.24f)
                lineTo(cx - s * 0.14f, hy + s * 0.18f)
                lineTo(cx - s * 0.20f, hy - s * 0.04f)
                close()
            }
            fill.color = p.armorDark
            canvas.drawPath(head, fill)
            stroke.color = p.outline
            stroke.strokeWidth = ol
            canvas.drawPath(head, stroke)
        }

        // Horned Boss Crown floating above / resting on head
        val crown = Path().apply {
            moveTo(cx - s * 0.22f, hy - s * 0.10f)
            lineTo(cx - s * 0.34f, hy - s * 0.44f)
            lineTo(cx - s * 0.10f, hy - s * 0.24f)
            lineTo(cx, hy - s * 0.50f)
            lineTo(cx + s * 0.10f, hy - s * 0.24f)
            lineTo(cx + s * 0.34f, hy - s * 0.44f)
            lineTo(cx + s * 0.22f, hy - s * 0.10f)
            close()
        }
        fill.color = p.armorTrim
        canvas.drawPath(crown, fill)
        stroke.color = p.outline
        stroke.strokeWidth = ol * 0.9f
        canvas.drawPath(crown, stroke)

        // Blazing eyes
        for (dir in listOf(-1f, 1f)) {
            val ex = cx + dir * s * 0.085f
            val ey = hy + s * 0.01f
            drawProposalRadialGlow(canvas, glow, ex, ey, s * 0.10f, withProposalAlpha(p.eyeColor, 195))
            fill.color = p.eyeColor
            canvas.drawOval(RectF(ex - s * 0.048f, ey - s * 0.028f, ex + s * 0.048f, ey + s * 0.028f), fill)
        }
    }
}
