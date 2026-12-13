package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

enum class CarrionRavenVariant {
    CLASSIC_CARRION,
    RUNIC_OMEN,
    HELHEIM_BONEWING,
    FROST_RAVEN,
    BLOOD_BEAK,
    CINDER_RAVEN
}

private val carrionRavenSpecs = listOf(
    ProposalVariantCardSpec(
        variant = CarrionRavenVariant.CLASSIC_CARRION,
        title = "1. KRKAVEC SKAZY (Classic Carrion Raven)",
        subtitle = "Lesklé modročierne perie, rozpäté krídla v nálete, ostrý zobák, červené oči a tieňové perie",
        swatches = listOf(0xFF0B0E14, 0xFF1F2937, 0xFF475569, 0xFFEF4444),
        accentBorder = Color(0xFFEF4444)
    ),
    ProposalVariantCardSpec(
        variant = CarrionRavenVariant.RUNIC_OMEN,
        title = "2. HUGINN RUNOVÝ (Runic Omen Raven)",
        subtitle = "Odinov havran so zlatou čelenkou, svietiacimi azúrovými runami na krídlach a iskrami",
        swatches = listOf(0xFF0D1524, 0xFF1E3A5F, 0xFFD9A13B, 0xFF38BDF8),
        accentBorder = Color(0xFF38BDF8)
    ),
    ProposalVariantCardSpec(
        variant = CarrionRavenVariant.HELHEIM_BONEWING,
        title = "3. KOSTNÝ KRKAVEC (Helheim Bone-Wing)",
        subtitle = "Vybielená vtáčia lebka, kostené lišty krídel s potrhanou tyrkysovou blanou a hmlou duší",
        swatches = listOf(0xFF11181C, 0xFF273942, 0xFFDDD7C5, 0xFF2DD4BF),
        accentBorder = Color(0xFF2DD4BF)
    ),
    ProposalVariantCardSpec(
        variant = CarrionRavenVariant.FROST_RAVEN,
        title = "4. MRAZIVÝ HAVRAN (Fimbulvetr Frost-Raven)",
        subtitle = "Zasnežené bielo-sivé operenie, kryštálové cencúle na koncoch letiek a ľadový chochol",
        swatches = listOf(0xFF162638, 0xFF4A6E8F, 0xFFD8ECFA, 0xFF38BDF8),
        accentBorder = Color(0xFF7DD3FC)
    ),
    ProposalVariantCardSpec(
        variant = CarrionRavenVariant.BLOOD_BEAK,
        title = "5. KRVAVÝ MRCHOŽRÚT (Blood-Beak Carrion)",
        subtitle = "Zjazvené potrhané vínovo-čierne krídla, zakrvavený zobák aj pazúry a jantárové oči",
        swatches = listOf(0xFF170B0E, 0xFF3B1820, 0xFF991B1B, 0xFFF59E0B),
        accentBorder = Color(0xFFB91C1C)
    ),
    ProposalVariantCardSpec(
        variant = CarrionRavenVariant.CINDER_RAVEN,
        title = "6. POPOLAVÝ HAVRAN (Muspel Cinder-Raven)",
        subtitle = "Obhorené uhlíkové perie, žeravé plamenné špičky krídel, horiaci chvost a iskry",
        swatches = listOf(0xFF170D0B, 0xFF381E17, 0xFFF97316, 0xFFFEF08A),
        accentBorder = Color(0xFFF97316)
    )
)

@Preview(name = "Krkavec Skazy - Prehľad 6 modelov", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 920, heightDp = 820)
@Composable
fun CarrionRavenAllProposalsPreview() {
    val renderer = CarrionRavenProposalsRenderer()
    ProposalSixGridScreen(
        headerTitle = "KRKAVEC SKAZY / CARRION RAVEN — 6 VIZUÁLNYCH MODELOV",
        cards = carrionRavenSpecs
    ) { canvas, cx, cy, size, variant ->
        renderer.drawVariant(canvas, cx, cy, size, variant)
    }
}

@Preview(name = "Krkavec 1 - Klasik", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun CarrionRavenVariant1Preview() = ProposalSingleScreen(carrionRavenSpecs[0], CarrionRavenProposalsRenderer()::drawVariant)

@Preview(name = "Krkavec 2 - Huginn Runový", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun CarrionRavenVariant2Preview() = ProposalSingleScreen(carrionRavenSpecs[1], CarrionRavenProposalsRenderer()::drawVariant)

@Preview(name = "Krkavec 3 - Kostný Krkavec", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun CarrionRavenVariant3Preview() = ProposalSingleScreen(carrionRavenSpecs[2], CarrionRavenProposalsRenderer()::drawVariant)

@Preview(name = "Krkavec 4 - Mrazivý Havran", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun CarrionRavenVariant4Preview() = ProposalSingleScreen(carrionRavenSpecs[3], CarrionRavenProposalsRenderer()::drawVariant)

@Preview(name = "Krkavec 5 - Krvavý Mrchožrút", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun CarrionRavenVariant5Preview() = ProposalSingleScreen(carrionRavenSpecs[4], CarrionRavenProposalsRenderer()::drawVariant)

@Preview(name = "Krkavec 6 - Popolavý Havran", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun CarrionRavenVariant6Preview() = ProposalSingleScreen(carrionRavenSpecs[5], CarrionRavenProposalsRenderer()::drawVariant)

class CarrionRavenProposalsRenderer {

    private data class RavenPalette(
        val ink: Int,
        val featherDark: Int,
        val featherMid: Int,
        val featherSheen: Int,
        val beakDark: Int,
        val beakLight: Int,
        val eyeGlow: Int,
        val eyeCore: Int,
        val accent: Int,
        val aura: Int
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

    fun drawVariant(canvas: Canvas, cx: Float, cy: Float, spriteSize: Float, variant: CarrionRavenVariant) {
        val p = paletteFor(variant)
        val s = spriteSize * 0.0092f
        val outlineW = (2.4f * s).coerceAtLeast(1.5f)

        canvas.save()
        canvas.translate(cx, cy)

        // 1. Tieň na zemi + atmosférická aura
        rect.set(-44f * s, 36f * s, 44f * s, 50f * s)
        fillPaint.color = AndroidColor.argb(95, 5, 8, 12)
        canvas.drawOval(rect, fillPaint)
        drawProposalRadialGlow(canvas, glowPaint, -4f * s, 2f * s, 58f * s, withProposalAlpha(p.aura, 85))

        // 2. Zadné (horné) rozprestreté krídlo
        path.reset()
        path.moveTo(-4f * s, -8f * s)
        path.quadTo(-26f * s, -48f * s, -56f * s, -46f * s)
        path.lineTo(-42f * s, -32f * s)
        path.lineTo(-59f * s, -28f * s)
        path.lineTo(-40f * s, -18f * s)
        path.lineTo(-52f * s, -10f * s)
        path.lineTo(-14f * s, 2f * s)
        path.close()
        fillPaint.color = p.featherDark
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // Lem / kosť / žeravé špičky horného krídla
        path.reset()
        path.moveTo(-6f * s, -10f * s)
        path.quadTo(-25f * s, -41f * s, -49f * s, -42f * s)
        path.quadTo(-30f * s, -30f * s, -14f * s, -8f * s)
        path.close()
        fillPaint.color = if (variant == CarrionRavenVariant.HELHEIM_BONEWING) p.beakLight else p.featherSheen
        canvas.drawPath(path, fillPaint)

        if (variant == CarrionRavenVariant.CINDER_RAVEN) {
            fillPaint.color = p.accent
            canvas.drawCircle(-54f * s, -44f * s, 5.2f * s, fillPaint)
            canvas.drawCircle(-56f * s, -28f * s, 4.5f * s, fillPaint)
        } else if (variant == CarrionRavenVariant.FROST_RAVEN) {
            drawIceTip(canvas, -56f * s, -46f * s, -155f, s, p.accent, p.ink)
            drawIceTip(canvas, -59f * s, -28f * s, -172f, s, p.accent, p.ink)
        }

        // 3. Chvost (pri Cinder horiace plamene, pri ostatných vejárové perie)
        path.reset()
        path.moveTo(-18f * s, 6f * s)
        path.lineTo(-56f * s, 10f * s)
        path.lineTo(-48f * s, 18f * s)
        path.lineTo(-58f * s, 25f * s)
        path.lineTo(-42f * s, 26f * s)
        path.lineTo(-46f * s, 34f * s)
        path.lineTo(-14f * s, 18f * s)
        path.close()
        fillPaint.color = if (variant == CarrionRavenVariant.CINDER_RAVEN) AndroidColor.parseColor("#B91C1C") else p.featherDark
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        if (variant == CarrionRavenVariant.CINDER_RAVEN) {
            path.reset()
            path.moveTo(-24f * s, 10f * s)
            path.lineTo(-49f * s, 14f * s)
            path.lineTo(-43f * s, 20f * s)
            path.lineTo(-50f * s, 25f * s)
            path.lineTo(-22f * s, 18f * s)
            path.close()
            fillPaint.color = p.accent
            canvas.drawPath(path, fillPaint)
        }

        // 4. Telo havrana
        path.reset()
        path.moveTo(-24f * s, 10f * s)
        path.quadTo(-6f * s, -14f * s, 22f * s, -14f * s)
        path.quadTo(32f * s, -4f * s, 20f * s, 12f * s)
        path.quadTo(0f, 24f * s, -24f * s, 10f * s)
        path.close()
        fillPaint.color = p.featherMid
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // Brušný tieň / odkryté rebrá pre Kostného Krkavca
        if (variant == CarrionRavenVariant.HELHEIM_BONEWING) {
            strokePaint.color = p.beakLight
            strokePaint.strokeWidth = 2.6f * s
            for (i in 0..2) {
                val rx = (-8f + i * 8f) * s
                canvas.drawArc(rx - 4f * s, -4f * s, rx + 5f * s, 14f * s, -20f, 130f, false, strokePaint)
            }
            drawProposalRadialGlow(canvas, glowPaint, 4f * s, 4f * s, 14f * s, withProposalAlpha(p.accent, 175))
        } else {
            path.reset()
            path.moveTo(-20f * s, 11f * s)
            path.quadTo(2f * s, 19f * s, 20f * s, 10f * s)
            path.quadTo(4f * s, 10f * s, -14f * s, 6f * s)
            path.close()
            fillPaint.color = p.featherDark
            canvas.drawPath(path, fillPaint)
        }

        // 5. Ostré zahnuté pazúry
        strokePaint.color = p.ink
        strokePaint.strokeWidth = 3.2f * s
        canvas.drawLine(4f * s, 16f * s, 10f * s, 28f * s, strokePaint)
        canvas.drawLine(10f * s, 28f * s, 19f * s, 31f * s, strokePaint)
        canvas.drawLine(10f * s, 28f * s, 12f * s, 35f * s, strokePaint)
        canvas.drawLine(10f * s, 28f * s, 3f * s, 33f * s, strokePaint)

        strokePaint.color = if (variant == CarrionRavenVariant.BLOOD_BEAK) AndroidColor.parseColor("#DC2626") else p.beakLight
        strokePaint.strokeWidth = 1.7f * s
        canvas.drawLine(11f * s, 28f * s, 18f * s, 31f * s, strokePaint)
        canvas.drawLine(10f * s, 28f * s, 12f * s, 34f * s, strokePaint)

        // 6. Hlava + unikátne pokrývky/detaily podľa variantu
        if (variant == CarrionRavenVariant.FROST_RAVEN) {
            // Ľadový chochol na temene
            path.reset()
            path.moveTo(22f * s, -22f * s)
            path.lineTo(14f * s, -36f * s)
            path.lineTo(27f * s, -27f * s)
            path.lineTo(28f * s, -39f * s)
            path.lineTo(34f * s, -22f * s)
            path.close()
            fillPaint.color = p.accent
            canvas.drawPath(path, fillPaint)
            strokePaint.color = p.ink
            strokePaint.strokeWidth = outlineW * 0.7f
            canvas.drawPath(path, strokePaint)
        } else if (variant == CarrionRavenVariant.CINDER_RAVEN) {
            // Ohnivý hrebeň na hlave
            path.reset()
            path.moveTo(16f * s, -18f * s)
            path.lineTo(12f * s, -34f * s)
            path.lineTo(24f * s, -25f * s)
            path.lineTo(28f * s, -38f * s)
            path.lineTo(35f * s, -20f * s)
            path.close()
            fillPaint.color = p.accent
            canvas.drawPath(path, fillPaint)
        }

        path.reset()
        path.moveTo(14f * s, -16f * s)
        path.quadTo(28f * s, -28f * s, 40f * s, -16f * s)
        path.quadTo(41f * s, -4f * s, 28f * s, 2f * s)
        path.lineTo(14f * s, 0f)
        path.close()
        fillPaint.color = if (variant == CarrionRavenVariant.HELHEIM_BONEWING) p.beakLight else p.featherMid
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // Zlatá runová čelenka pre Huginna
        if (variant == CarrionRavenVariant.RUNIC_OMEN) {
            strokePaint.color = p.ink
            strokePaint.strokeWidth = 5.0f * s
            canvas.drawLine(17f * s, -19f * s, 37f * s, -20f * s, strokePaint)
            strokePaint.color = AndroidColor.parseColor("#D9A13B")
            strokePaint.strokeWidth = 2.8f * s
            canvas.drawLine(17f * s, -19f * s, 37f * s, -20f * s, strokePaint)
            fillPaint.color = p.accent
            canvas.drawCircle(35f * s, -20f * s, 2.5f * s, fillPaint)
        }

        // Zobák
        path.reset()
        path.moveTo(36f * s, -18f * s)
        path.quadTo(56f * s, -17f * s, 64f * s, -4f * s)
        path.quadTo(50f * s, -7f * s, 36f * s, -8f * s)
        path.close()
        fillPaint.color = p.beakDark
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW * 0.9f
        canvas.drawPath(path, strokePaint)

        path.reset()
        path.moveTo(39f * s, -16f * s)
        path.quadTo(52f * s, -15f * s, 60f * s, -7f * s)
        path.lineTo(48f * s, -11f * s)
        path.close()
        fillPaint.color = if (variant == CarrionRavenVariant.BLOOD_BEAK) AndroidColor.parseColor("#DC2626") else p.beakLight
        canvas.drawPath(path, fillPaint)

        // Spodný zobák
        path.reset()
        path.moveTo(36f * s, -7f * s)
        path.lineTo(54f * s, -1f * s)
        path.lineTo(35f * s, -1f * s)
        path.close()
        fillPaint.color = if (variant == CarrionRavenVariant.BLOOD_BEAK) AndroidColor.parseColor("#7F1D1D") else p.featherDark
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)

        if (variant == CarrionRavenVariant.BLOOD_BEAK) {
            fillPaint.color = AndroidColor.parseColor("#DC2626")
            canvas.drawCircle(58f * s, 3f * s, 2.4f * s, fillPaint)
            canvas.drawCircle(56f * s, 11f * s, 1.8f * s, fillPaint)
        }

        // Oko so žiarou a linkou rýchlosti
        if (variant == CarrionRavenVariant.HELHEIM_BONEWING) {
            fillPaint.color = p.ink
            canvas.drawCircle(33f * s, -14f * s, 5.2f * s, fillPaint)
        }
        drawProposalRadialGlow(canvas, glowPaint, 33f * s, -14f * s, 11f * s, withProposalAlpha(p.eyeGlow, 235))
        strokePaint.color = withProposalAlpha(p.eyeGlow, 185)
        strokePaint.strokeWidth = 2.6f * s
        canvas.drawLine(31f * s, -14f * s, 15f * s, -18f * s, strokePaint)
        fillPaint.color = p.eyeGlow
        canvas.drawCircle(33f * s, -14f * s, 3.8f * s, fillPaint)
        fillPaint.color = p.eyeCore
        canvas.drawCircle(34f * s, -14.6f * s, 1.5f * s, fillPaint)

        // 7. Predné mohutné krídlo
        path.reset()
        path.moveTo(8f * s, -6f * s)
        path.quadTo(-12f * s, -22f * s, -36f * s, -12f * s)
        path.quadTo(-54f * s, 0f, -64f * s, -6f * s)
        path.lineTo(-46f * s, 8f * s)
        path.lineTo(-60f * s, 15f * s)
        path.lineTo(-38f * s, 17f * s)
        path.lineTo(-46f * s, 27f * s)
        path.lineTo(-22f * s, 21f * s)
        path.quadTo(-4f * s, 14f * s, 12f * s, 4f * s)
        path.close()
        fillPaint.color = p.featherMid
        canvas.drawPath(path, fillPaint)

        // Lesklý vrchný pruh / kostená lišta krídla
        path.reset()
        path.moveTo(6f * s, -4f * s)
        path.quadTo(-14f * s, -17f * s, -36f * s, -8f * s)
        path.quadTo(-48f * s, -1f * s, -54f * s, -3f * s)
        path.quadTo(-34f * s, 2f * s, -10f * s, 4f * s)
        path.close()
        fillPaint.color = if (variant == CarrionRavenVariant.HELHEIM_BONEWING) p.beakLight else p.featherSheen
        canvas.drawPath(path, fillPaint)

        // Špeciálne zdobenie predného krídla podľa variantu
        when (variant) {
            CarrionRavenVariant.RUNIC_OMEN -> {
                strokePaint.color = p.accent
                strokePaint.strokeWidth = 2.2f * s
                canvas.drawLine(-16f * s, -2f * s, -28f * s, 4f * s, strokePaint)
                canvas.drawLine(-22f * s, 1f * s, -24f * s, -7f * s, strokePaint)
                canvas.drawLine(-22f * s, 1f * s, -17f * s, 8f * s, strokePaint)
                canvas.drawLine(-34f * s, -1f * s, -44f * s, 4f * s, strokePaint)
            }
            CarrionRavenVariant.HELHEIM_BONEWING -> {
                strokePaint.color = p.beakLight
                strokePaint.strokeWidth = 2.8f * s
                canvas.drawLine(-8f * s, 0f, -54f * s, -4f * s, strokePaint)
                canvas.drawLine(-18f * s, 4f * s, -50f * s, 12f * s, strokePaint)
                canvas.drawLine(-16f * s, 9f * s, -40f * s, 22f * s, strokePaint)
            }
            CarrionRavenVariant.BLOOD_BEAK -> {
                strokePaint.color = AndroidColor.parseColor("#DC2626")
                strokePaint.strokeWidth = 2.2f * s
                canvas.drawLine(-14f * s, -4f * s, -26f * s, 9f * s, strokePaint)
                canvas.drawLine(-20f * s, -6f * s, -32f * s, 6f * s, strokePaint)
            }
            CarrionRavenVariant.CINDER_RAVEN -> {
                fillPaint.color = p.accent
                canvas.drawCircle(-61f * s, -5f * s, 4.5f * s, fillPaint)
                canvas.drawCircle(-57f * s, 14f * s, 4.2f * s, fillPaint)
                canvas.drawCircle(-44f * s, 25f * s, 3.8f * s, fillPaint)
            }
            CarrionRavenVariant.FROST_RAVEN -> {
                drawIceTip(canvas, -64f * s, -6f * s, -165f, s, p.accent, p.ink)
                drawIceTip(canvas, -60f * s, 15f * s, 165f, s, p.accent, p.ink)
            }
            CarrionRavenVariant.CLASSIC_CARRION -> Unit
        }

        // Kontúra predného krídla + vnútorné linky letiek
        path.reset()
        path.moveTo(8f * s, -6f * s)
        path.quadTo(-12f * s, -22f * s, -36f * s, -12f * s)
        path.quadTo(-54f * s, 0f, -64f * s, -6f * s)
        path.lineTo(-46f * s, 8f * s)
        path.lineTo(-60f * s, 15f * s)
        path.lineTo(-38f * s, 17f * s)
        path.lineTo(-46f * s, 27f * s)
        path.lineTo(-22f * s, 21f * s)
        path.quadTo(-4f * s, 14f * s, 12f * s, 4f * s)
        path.close()
        strokePaint.color = p.ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)
        strokePaint.strokeWidth = outlineW * 0.65f
        canvas.drawLine(-16f * s, 2f * s, -46f * s, 8f * s, strokePaint)
        canvas.drawLine(-12f * s, 8f * s, -38f * s, 17f * s, strokePaint)

        // 8. Poletujúce pierka / iskry okolo náletu
        drawFloatingFeather(canvas, -42f * s, -26f * s, -30f, s * 0.85f, p.featherDark, p.featherSheen, p.ink)
        drawFloatingFeather(canvas, 44f * s, 24f * s, 24f, s * 0.9f, p.featherDark, p.featherSheen, p.ink)
        if (variant == CarrionRavenVariant.RUNIC_OMEN || variant == CarrionRavenVariant.CINDER_RAVEN || variant == CarrionRavenVariant.HELHEIM_BONEWING) {
            fillPaint.color = p.accent
            canvas.drawCircle(-30f * s, -38f * s, 2.6f * s, fillPaint)
            canvas.drawCircle(24f * s, 30f * s, 2.4f * s, fillPaint)
            canvas.drawCircle(-48f * s, 34f * s, 2.2f * s, fillPaint)
        } else {
            drawFloatingFeather(canvas, -14f * s, 38f * s, -15f, s * 0.72f, p.featherDark, p.featherSheen, p.ink)
        }

        canvas.restore()
    }

    private fun drawIceTip(canvas: Canvas, x: Float, y: Float, rotDeg: Float, s: Float, iceColor: Int, ink: Int) {
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(rotDeg)
        path.reset()
        path.moveTo(-4f * s, -3f * s)
        path.lineTo(10f * s, 0f)
        path.lineTo(-4f * s, 3f * s)
        path.close()
        fillPaint.color = iceColor
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = 1.4f * s
        canvas.drawPath(path, strokePaint)
        canvas.restore()
    }

    private fun drawFloatingFeather(
        canvas: Canvas,
        x: Float,
        y: Float,
        rotDeg: Float,
        s: Float,
        base: Int,
        sheen: Int,
        ink: Int
    ) {
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(rotDeg)
        path.reset()
        path.moveTo(-11f * s, 0f)
        path.quadTo(0f, -5.5f * s, 11f * s, 0f)
        path.quadTo(0f, 4.5f * s, -11f * s, 0f)
        path.close()
        fillPaint.color = base
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = 1.4f * s
        canvas.drawPath(path, strokePaint)
        strokePaint.color = sheen
        strokePaint.strokeWidth = 1.1f * s
        canvas.drawLine(-8f * s, 0f, 9f * s, 0f, strokePaint)
        canvas.restore()
    }

    private fun paletteFor(variant: CarrionRavenVariant): RavenPalette = when (variant) {
        CarrionRavenVariant.CLASSIC_CARRION -> RavenPalette(
            ink = AndroidColor.parseColor("#07090D"),
            featherDark = AndroidColor.parseColor("#0E131C"),
            featherMid = AndroidColor.parseColor("#1F2937"),
            featherSheen = AndroidColor.parseColor("#475569"),
            beakDark = AndroidColor.parseColor("#334155"),
            beakLight = AndroidColor.parseColor("#94A3B8"),
            eyeGlow = AndroidColor.parseColor("#EF4444"),
            eyeCore = AndroidColor.parseColor("#FEF2F2"),
            accent = AndroidColor.parseColor("#EF4444"),
            aura = AndroidColor.parseColor("#EF4444")
        )
        CarrionRavenVariant.RUNIC_OMEN -> RavenPalette(
            ink = AndroidColor.parseColor("#080E1A"),
            featherDark = AndroidColor.parseColor("#0F1D33"),
            featherMid = AndroidColor.parseColor("#1E3A5F"),
            featherSheen = AndroidColor.parseColor("#4B739E"),
            beakDark = AndroidColor.parseColor("#926B24"),
            beakLight = AndroidColor.parseColor("#FDE68A"),
            eyeGlow = AndroidColor.parseColor("#38BDF8"),
            eyeCore = AndroidColor.parseColor("#F0F9FF"),
            accent = AndroidColor.parseColor("#38BDF8"),
            aura = AndroidColor.parseColor("#38BDF8")
        )
        CarrionRavenVariant.HELHEIM_BONEWING -> RavenPalette(
            ink = AndroidColor.parseColor("#080E10"),
            featherDark = AndroidColor.parseColor("#152229"),
            featherMid = AndroidColor.parseColor("#273942"),
            featherSheen = AndroidColor.parseColor("#4E6E78"),
            beakDark = AndroidColor.parseColor("#948E7D"),
            beakLight = AndroidColor.parseColor("#E5DFCE"),
            eyeGlow = AndroidColor.parseColor("#2DD4BF"),
            eyeCore = AndroidColor.parseColor("#F0FDFA"),
            accent = AndroidColor.parseColor("#2DD4BF"),
            aura = AndroidColor.parseColor("#2DD4BF")
        )
        CarrionRavenVariant.FROST_RAVEN -> RavenPalette(
            ink = AndroidColor.parseColor("#0E1B29"),
            featherDark = AndroidColor.parseColor("#2E4B68"),
            featherMid = AndroidColor.parseColor("#678DAE"),
            featherSheen = AndroidColor.parseColor("#D8ECFA"),
            beakDark = AndroidColor.parseColor("#475569"),
            beakLight = AndroidColor.parseColor("#E2E8F0"),
            eyeGlow = AndroidColor.parseColor("#38BDF8"),
            eyeCore = AndroidColor.parseColor("#FFFFFF"),
            accent = AndroidColor.parseColor("#7DD3FC"),
            aura = AndroidColor.parseColor("#7DD3FC")
        )
        CarrionRavenVariant.BLOOD_BEAK -> RavenPalette(
            ink = AndroidColor.parseColor("#0F0608"),
            featherDark = AndroidColor.parseColor("#1F0D12"),
            featherMid = AndroidColor.parseColor("#3F1A24"),
            featherSheen = AndroidColor.parseColor("#6E2A38"),
            beakDark = AndroidColor.parseColor("#473C38"),
            beakLight = AndroidColor.parseColor("#B8A99A"),
            eyeGlow = AndroidColor.parseColor("#F59E0B"),
            eyeCore = AndroidColor.parseColor("#FEF9C3"),
            accent = AndroidColor.parseColor("#DC2626"),
            aura = AndroidColor.parseColor("#991B1B")
        )
        CarrionRavenVariant.CINDER_RAVEN -> RavenPalette(
            ink = AndroidColor.parseColor("#120806"),
            featherDark = AndroidColor.parseColor("#1E110E"),
            featherMid = AndroidColor.parseColor("#3A2019"),
            featherSheen = AndroidColor.parseColor("#6E3727"),
            beakDark = AndroidColor.parseColor("#2B1A16"),
            beakLight = AndroidColor.parseColor("#FB923C"),
            eyeGlow = AndroidColor.parseColor("#FACC15"),
            eyeCore = AndroidColor.parseColor("#FFFBEB"),
            accent = AndroidColor.parseColor("#F97316"),
            aura = AndroidColor.parseColor("#F97316")
        )
    }
}
