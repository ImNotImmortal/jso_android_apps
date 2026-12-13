package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 6 vizuálnych ukážok pre nové typy nepriateľov v 2D cel-shaded štýle hry **To Survive Valhalla**:
 * 1. Krkavec Skazy (Carrion Raven)
 * 2. Runový Golem (Runestone Construct)
 * 3. Jörmungandrov Had (Midgard Venom Serpent)
 * 4. Severský Medveď (Blighted Bjorn)
 * 5. Divoký Kanec (Iron-Tusk Boar)
 * 6. Ohnivý Elementál (Muspel Fire Elemental)
 */

@Preview(
    name = "Prehľad 6 nových nepriateľov",
    showBackground = true,
    backgroundColor = 0xFF0E1612,
    widthDp = 920,
    heightDp = 820
)
@Composable
fun EnemyConceptsShowcaseAllPreview() {
    val renderer = EnemyConceptsShowcaseRenderer()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1612))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "6 VIZUÁLNYCH UKÁŽOK NOVÝCH NEPRIATEĽOV — TO SURVIVE VALHALLA",
            color = Color(0xFFE6DEC8),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ConceptPreviewCard(
                title = "1. KRKAVEC SKAZY (Carrion Raven)",
                subtitle = "Lesklé modročierne perie, rozpäté krídla v nálete, ostrý zobák, červené oči a tieňové perie",
                swatches = listOf(0xFF0B0E14, 0xFF1F2937, 0xFF475569, 0xFFEF4444),
                accentBorder = Color(0xFFEF4444),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawConcept(canvas, cx, cy, size, EnemyConceptType.CARRION_RAVEN)
            }

            ConceptPreviewCard(
                title = "2. RUNOVÝ GOLEM (Runestone Construct)",
                subtitle = "Levitujúce machové žulové bloky spojené modrým runovým jadrom a vyrytými runami",
                swatches = listOf(0xFF26292E, 0xFF525861, 0xFF4A6B3F, 0xFF3B82F6, 0xFF93C5FD),
                accentBorder = Color(0xFF3B82F6),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawConcept(canvas, cx, cy, size, EnemyConceptType.RUNESTONE_CONSTRUCT)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ConceptPreviewCard(
                title = "3. JÖRMUNGANDROV HAD (Midgard Venom Serpent)",
                subtitle = "Segmentované šupinaté telo, jedovaté neónové pruhy, tesáky a kvapkajúca kyselinová mláka",
                swatches = listOf(0xFF132A13, 0xFF31572C, 0xFF80ED99, 0xFFC7F9CC),
                accentBorder = Color(0xFF80ED99),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawConcept(canvas, cx, cy, size, EnemyConceptType.MIDGARD_VENOM_SERPENT)
            }

            ConceptPreviewCard(
                title = "4. SEVERSKÝ MEDVEĎ (Blighted Bjorn)",
                subtitle = "Kolosálna zdivočená šelma, prasknuté kmene a korene v kožušine, jazvy a zakrvavené pazúry",
                swatches = listOf(0xFF1F1510, 0xFF4A3222, 0xFF78523A, 0xFF4D6B3C, 0xFFDC2626),
                accentBorder = Color(0xFFDC2626),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawConcept(canvas, cx, cy, size, EnemyConceptType.BLIGHTED_BJORN)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ConceptPreviewCard(
                title = "5. DIVOKÝ KANEC (Iron-Tusk Boar)",
                subtitle = "Štetinatý hrebeň, bahno na bokoch, veľké zahnuté zakrvavené kly a zúrivý nájazdový postoj",
                swatches = listOf(0xFF1B1613, 0xFF4A3A31, 0xFFE5D9C3, 0xFFC92A2A),
                accentBorder = Color(0xFFE5D9C3),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawConcept(canvas, cx, cy, size, EnemyConceptType.IRON_TUSK_BOAR)
            }

            ConceptPreviewCard(
                title = "6. OHNIVÝ ELEMENTÁL (Muspel Fire Elemental)",
                subtitle = "Ohnivý vír z Muspelheimu, levitujúce čadičové pláty, žeravé jadro a plápolajúca koruna",
                swatches = listOf(0xFF1A0F0D, 0xFF7C1D13, 0xFFFF5714, 0xFFFACC15, 0xFFFFFBEB),
                accentBorder = Color(0xFFFF5714),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawConcept(canvas, cx, cy, size, EnemyConceptType.FIRE_ELEMENTAL)
            }
        }
    }
}

@Preview(name = "1. Krkavec Skazy (Carrion Raven)", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun CarrionRavenShowcasePreview() {
    SingleConceptShowcase(
        title = "1. KRKAVEC SKAZY (Carrion Raven)",
        subtitle = "Rýchly vzdušný náletník • baseHp=2 • 280 px/s • radius=26 px",
        swatches = listOf(0xFF0B0E14, 0xFF1F2937, 0xFF475569, 0xFFEF4444),
        accentBorder = Color(0xFFEF4444),
        type = EnemyConceptType.CARRION_RAVEN
    )
}

@Preview(name = "2. Runový Golem (Runestone Construct)", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun RunestoneConstructShowcasePreview() {
    SingleConceptShowcase(
        title = "2. RUNOVÝ GOLEM (Runestone Construct)",
        subtitle = "Obrnený runový konštrukt • baseHp=24 • 95 px/s • radius=50 px",
        swatches = listOf(0xFF26292E, 0xFF525861, 0xFF4A6B3F, 0xFF3B82F6, 0xFF93C5FD),
        accentBorder = Color(0xFF3B82F6),
        type = EnemyConceptType.RUNESTONE_CONSTRUCT
    )
}

@Preview(name = "3. Jörmungandrov Had (Midgard Venom Serpent)", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun MidgardVenomSerpentShowcasePreview() {
    SingleConceptShowcase(
        title = "3. JÖRMUNGANDROV HAD (Midgard Venom Serpent)",
        subtitle = "Jedovatý plaz • baseHp=6 • 195 px/s • radius=34 px",
        swatches = listOf(0xFF132A13, 0xFF31572C, 0xFF80ED99, 0xFFC7F9CC),
        accentBorder = Color(0xFF80ED99),
        type = EnemyConceptType.MIDGARD_VENOM_SERPENT
    )
}

@Preview(name = "4. Severský Medveď (Blighted Bjorn)", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun BlightedBjornShowcasePreview() {
    SingleConceptShowcase(
        title = "4. SEVERSKÝ MEDVEĎ (Blighted Bjorn)",
        subtitle = "Ťažká lesná šelma • baseHp=15 • 185 px/s • radius=48 px",
        swatches = listOf(0xFF1F1510, 0xFF4A3222, 0xFF78523A, 0xFF4D6B3C, 0xFFDC2626),
        accentBorder = Color(0xFFDC2626),
        type = EnemyConceptType.BLIGHTED_BJORN
    )
}

@Preview(name = "5. Divoký Kanec (Iron-Tusk Boar)", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun IronTuskBoarShowcasePreview() {
    SingleConceptShowcase(
        title = "5. DIVOKÝ KANEC (Iron-Tusk Boar)",
        subtitle = "Divé zviera / nárazník • baseHp=7 • 215 px/s • radius=36 px",
        swatches = listOf(0xFF1B1613, 0xFF4A3A31, 0xFFE5D9C3, 0xFFC92A2A),
        accentBorder = Color(0xFFE5D9C3),
        type = EnemyConceptType.IRON_TUSK_BOAR
    )
}

@Preview(name = "6. Ohnivý Elementál (Muspel Fire Elemental)", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 420, heightDp = 360)
@Composable
fun FireElementalShowcasePreview() {
    SingleConceptShowcase(
        title = "6. OHNIVÝ ELEMENTÁL (Muspel Fire Elemental)",
        subtitle = "Ohnivý živel z Muspelheimu • baseHp=10 • 185 px/s • radius=38 px",
        swatches = listOf(0xFF1A0F0D, 0xFF7C1D13, 0xFFFF5714, 0xFFFACC15, 0xFFFFFBEB),
        accentBorder = Color(0xFFFF5714),
        type = EnemyConceptType.FIRE_ELEMENTAL
    )
}

@Composable
private fun SingleConceptShowcase(
    title: String,
    subtitle: String,
    swatches: List<Long>,
    accentBorder: Color,
    type: EnemyConceptType
) {
    val renderer = EnemyConceptsShowcaseRenderer()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1612))
            .padding(14.dp)
    ) {
        ConceptPreviewCard(
            title = title,
            subtitle = subtitle,
            swatches = swatches,
            accentBorder = accentBorder,
            modifier = Modifier.fillMaxSize()
        ) { canvas, cx, cy, size ->
            renderer.drawConcept(canvas, cx, cy, size, type)
        }
    }
}

@Composable
private fun ConceptPreviewCard(
    title: String,
    subtitle: String,
    swatches: List<Long>,
    accentBorder: Color,
    modifier: Modifier = Modifier,
    drawContent: (Canvas, Float, Float, Float) -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF16241D))
            .border(1.4.dp, accentBorder.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                color = Color(0xFFF3EBDC),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                swatches.forEach { argb ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(argb))
                            .border(0.8.dp, Color(0xAA000000), CircleShape)
                    )
                }
            }
        }

        Text(
            text = subtitle,
            color = Color(0xFFB5C4B9),
            fontSize = 9.5.sp,
            lineHeight = 12.sp
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF1A2B22))
        ) {
            ComposeCanvas(modifier = Modifier.fillMaxSize()) {
                val native = drawContext.canvas.nativeCanvas
                val minDim = minOf(size.width, size.height)
                drawContent(native, size.width * 0.5f, size.height * 0.54f, minDim * 0.86f)
            }
        }
    }
}

enum class EnemyConceptType {
    CARRION_RAVEN,
    RUNESTONE_CONSTRUCT,
    MIDGARD_VENOM_SERPENT,
    BLIGHTED_BJORN,
    IRON_TUSK_BOAR,
    FIRE_ELEMENTAL
}

/**
 * 2D cel-shaded vektorový vykresľovač všetkých 6 vizuálnych ukážok nových nepriateľov.
 */
class EnemyConceptsShowcaseRenderer {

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

    fun drawConcept(canvas: Canvas, cx: Float, cy: Float, spriteSize: Float, type: EnemyConceptType) {
        val s = spriteSize * 0.0092f
        val outlineW = (2.4f * s).coerceAtLeast(1.5f)

        canvas.save()
        canvas.translate(cx, cy)

        when (type) {
            EnemyConceptType.CARRION_RAVEN -> drawCarrionRaven(canvas, s, outlineW)
            EnemyConceptType.RUNESTONE_CONSTRUCT -> drawRunestoneConstruct(canvas, s, outlineW)
            EnemyConceptType.MIDGARD_VENOM_SERPENT -> drawMidgardVenomSerpent(canvas, s, outlineW)
            EnemyConceptType.BLIGHTED_BJORN -> drawBlightedBjorn(canvas, s, outlineW)
            EnemyConceptType.IRON_TUSK_BOAR -> drawIronTuskBoar(canvas, s, outlineW)
            EnemyConceptType.FIRE_ELEMENTAL -> drawFireElemental(canvas, s, outlineW)
        }

        canvas.restore()
    }

    // =========================================================================
    // 1. KRKAVEC SKAZY (CARRION RAVEN)
    // =========================================================================
    private fun drawCarrionRaven(canvas: Canvas, s: Float, outlineW: Float) {
        val ink = AndroidColor.parseColor("#07090D")
        val featherDark = AndroidColor.parseColor("#0E131C")
        val featherMid = AndroidColor.parseColor("#1F2937")
        val featherSheen = AndroidColor.parseColor("#475569")
        val beakDark = AndroidColor.parseColor("#334155")
        val beakLight = AndroidColor.parseColor("#94A3B8")
        val eyeRed = AndroidColor.parseColor("#EF4444")
        val eyeCore = AndroidColor.parseColor("#FEF2F2")

        // 1. Vzdušný tieň krúžiaceho havrana hlbšie na zemi (zdôrazňuje let)
        rect.set(-44f * s, 36f * s, 44f * s, 50f * s)
        fillPaint.color = AndroidColor.argb(95, 5, 8, 12)
        canvas.drawOval(rect, fillPaint)

        // Jemná červeno-tieňová stopa pod krídlami
        drawRadialGlow(canvas, -6f * s, 2f * s, 56f * s, AndroidColor.argb(55, 239, 68, 68), AndroidColor.TRANSPARENT)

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
        fillPaint.color = featherDark
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // Lesklý modrosivý lem horného krídla
        path.reset()
        path.moveTo(-6f * s, -10f * s)
        path.quadTo(-25f * s, -41f * s, -49f * s, -42f * s)
        path.quadTo(-30f * s, -30f * s, -14f * s, -8f * s)
        path.close()
        fillPaint.color = featherSheen
        canvas.drawPath(path, fillPaint)

        // 3. Rozprestretý vejárový chvost
        path.reset()
        path.moveTo(-18f * s, 6f * s)
        path.lineTo(-56f * s, 10f * s)
        path.lineTo(-48f * s, 18f * s)
        path.lineTo(-58f * s, 25f * s)
        path.lineTo(-42f * s, 26f * s)
        path.lineTo(-46f * s, 34f * s)
        path.lineTo(-14f * s, 18f * s)
        path.close()
        fillPaint.color = featherDark
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // 4. Svalnaté telo havrana v strmhlavom nálete
        path.reset()
        path.moveTo(-24f * s, 10f * s)
        path.quadTo(-6f * s, -14f * s, 22f * s, -14f * s)
        path.quadTo(32f * s, -4f * s, 20f * s, 12f * s)
        path.quadTo(0f, 24f * s, -24f * s, 10f * s)
        path.close()
        fillPaint.color = featherMid
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // Tmavosivý brušný tieň
        path.reset()
        path.moveTo(-20f * s, 11f * s)
        path.quadTo(2f * s, 19f * s, 20f * s, 10f * s)
        path.quadTo(4f * s, 10f * s, -14f * s, 6f * s)
        path.close()
        fillPaint.color = featherDark
        canvas.drawPath(path, fillPaint)

        // 5. Ostré zahnuté pazúry pripravené na nálet
        strokePaint.color = ink
        strokePaint.strokeWidth = 3.2f * s
        canvas.drawLine(4f * s, 16f * s, 10f * s, 28f * s, strokePaint)
        canvas.drawLine(10f * s, 28f * s, 19f * s, 31f * s, strokePaint)
        canvas.drawLine(10f * s, 28f * s, 12f * s, 35f * s, strokePaint)
        canvas.drawLine(10f * s, 28f * s, 3f * s, 33f * s, strokePaint)

        strokePaint.color = beakLight
        strokePaint.strokeWidth = 1.6f * s
        canvas.drawLine(11f * s, 28f * s, 18f * s, 31f * s, strokePaint)
        canvas.drawLine(10f * s, 28f * s, 12f * s, 34f * s, strokePaint)

        // 6. Hlava, strapatý krčný golier a ostrý zahnutý zobák
        path.reset()
        path.moveTo(14f * s, -16f * s)
        path.quadTo(28f * s, -28f * s, 40f * s, -16f * s)
        path.quadTo(41f * s, -4f * s, 28f * s, 2f * s)
        path.lineTo(14f * s, 0f)
        path.close()
        fillPaint.color = featherMid
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // Zobák (horná zahnutá + spodná čeľusť)
        path.reset()
        path.moveTo(36f * s, -18f * s)
        path.quadTo(56f * s, -17f * s, 64f * s, -4f * s)
        path.quadTo(50f * s, -7f * s, 36f * s, -8f * s)
        path.close()
        fillPaint.color = beakDark
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW * 0.9f
        canvas.drawPath(path, strokePaint)

        // Svetlý odlesk hornej hrany zobáka
        path.reset()
        path.moveTo(39f * s, -16f * s)
        path.quadTo(52f * s, -15f * s, 60f * s, -7f * s)
        path.lineTo(48f * s, -11f * s)
        path.close()
        fillPaint.color = beakLight
        canvas.drawPath(path, fillPaint)

        // Spodný zobák (mierne pootvorený v škriekajúcom nálete)
        path.reset()
        path.moveTo(36f * s, -7f * s)
        path.lineTo(54f * s, -1f * s)
        path.lineTo(35f * s, -1f * s)
        path.close()
        fillPaint.color = featherDark
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)

        // Žiarivé červené oko + svetelná linka rýchlosti
        drawRadialGlow(canvas, 33f * s, -14f * s, 11f * s, AndroidColor.argb(230, 239, 68, 68), AndroidColor.TRANSPARENT)
        strokePaint.color = AndroidColor.argb(180, 239, 68, 68)
        strokePaint.strokeWidth = 2.6f * s
        canvas.drawLine(31f * s, -14f * s, 15f * s, -18f * s, strokePaint)
        fillPaint.color = eyeRed
        canvas.drawCircle(33f * s, -14f * s, 3.8f * s, fillPaint)
        fillPaint.color = eyeCore
        canvas.drawCircle(34f * s, -14.6f * s, 1.5f * s, fillPaint)

        // 7. Predné mohutné krídlo smerujúce nadol (rozdelené letky)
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
        fillPaint.color = featherMid
        canvas.drawPath(path, fillPaint)

        // Lesklý horný pás pier na prednom krídle
        path.reset()
        path.moveTo(6f * s, -4f * s)
        path.quadTo(-14f * s, -17f * s, -36f * s, -8f * s)
        path.quadTo(-48f * s, -1f * s, -54f * s, -3f * s)
        path.quadTo(-34f * s, 2f * s, -10f * s, 4f * s)
        path.close()
        fillPaint.color = featherSheen
        canvas.drawPath(path, fillPaint)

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
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        strokePaint.strokeWidth = outlineW * 0.65f
        canvas.drawLine(-16f * s, 2f * s, -46f * s, 8f * s, strokePaint)
        canvas.drawLine(-12f * s, 8f * s, -38f * s, 17f * s, strokePaint)

        // 8. Poletujúce temné pierka okolo náletu
        drawFloatingFeather(canvas, -42f * s, -26f * s, -30f, s * 0.85f, featherDark, featherSheen, ink)
        drawFloatingFeather(canvas, 44f * s, 24f * s, 24f, s * 0.9f, featherDark, featherSheen, ink)
        drawFloatingFeather(canvas, -14f * s, 38f * s, -15f, s * 0.72f, featherDark, featherSheen, ink)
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

    // =========================================================================
    // 2. RUNOVÝ GOLEM (RUNESTONE CONSTRUCT)
    // =========================================================================
    private fun drawRunestoneConstruct(canvas: Canvas, s: Float, outlineW: Float) {
        val ink = AndroidColor.parseColor("#101318")
        val stoneDark = AndroidColor.parseColor("#26292E")
        val stoneMid = AndroidColor.parseColor("#525861")
        val stoneLight = AndroidColor.parseColor("#7D8590")
        val mossDark = AndroidColor.parseColor("#35522B")
        val mossLight = AndroidColor.parseColor("#5A8245")
        val runeBlue = AndroidColor.parseColor("#3B82F6")
        val runeBright = AndroidColor.parseColor("#93C5FD")
        val runeWhite = AndroidColor.parseColor("#EFF6FF")

        // 1. Tieň + žiariaci runový magický kruh na zemi pod vznášajúcim sa golemom
        rect.set(-48f * s, 32f * s, 48f * s, 50f * s)
        canvas.drawOval(rect, shadowPaint)
        strokePaint.color = AndroidColor.argb(165, 59, 130, 246)
        strokePaint.strokeWidth = 2.4f * s
        rect.set(-46f * s, 33f * s, 46f * s, 49f * s)
        canvas.drawOval(rect, strokePaint)
        drawRadialGlow(canvas, 0f, 39f * s, 42f * s, AndroidColor.argb(95, 59, 130, 246), AndroidColor.TRANSPARENT)

        // 2. Energetické modré väzby spájajúce vznášajúce sa kamenné bloky
        drawRadialGlow(canvas, 0f, -2f * s, 36f * s, AndroidColor.argb(190, 59, 130, 246), AndroidColor.TRANSPARENT)
        strokePaint.color = runeBlue
        strokePaint.strokeWidth = 5.0f * s
        canvas.drawLine(-34f * s, -8f * s, 34f * s, -8f * s, strokePaint)
        canvas.drawLine(0f, -34f * s, 0f, 24f * s, strokePaint)
        canvas.drawLine(-16f * s, 14f * s, -18f * s, 32f * s, strokePaint)
        canvas.drawLine(16f * s, 14f * s, 18f * s, 32f * s, strokePaint)
        strokePaint.color = runeBright
        strokePaint.strokeWidth = 2.2f * s
        canvas.drawLine(-34f * s, -8f * s, 34f * s, -8f * s, strokePaint)
        canvas.drawLine(0f, -34f * s, 0f, 24f * s, strokePaint)

        // 3. Levitujúce kamenné nohy (holene / stĺpy)
        drawStoneSlab(canvas, -22f * s, 26f * s, 16f * s, 22f * s, -6f, stoneDark, stoneMid, stoneLight, ink, outlineW)
        drawStoneSlab(canvas, 22f * s, 26f * s, 16f * s, 22f * s, 6f, stoneDark, stoneMid, stoneLight, ink, outlineW)

        // 4. Masívny hlavný žulový trup s prasklinami a runovým jadrom
        path.reset()
        path.moveTo(-26f * s, -22f * s)
        path.lineTo(26f * s, -22f * s)
        path.lineTo(31f * s, -4f * s)
        path.lineTo(20f * s, 18f * s)
        path.lineTo(-20f * s, 18f * s)
        path.lineTo(-31f * s, -4f * s)
        path.close()
        fillPaint.color = stoneMid
        canvas.drawPath(path, fillPaint)

        // Svetlá fazeta zhora a tmavý tieň zdola
        path.reset()
        path.moveTo(-26f * s, -22f * s)
        path.lineTo(26f * s, -22f * s)
        path.lineTo(18f * s, -12f * s)
        path.lineTo(-18f * s, -12f * s)
        path.close()
        fillPaint.color = stoneLight
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(-20f * s, 18f * s)
        path.lineTo(20f * s, 18f * s)
        path.lineTo(28f * s, 1f * s)
        path.lineTo(14f * s, 9f * s)
        path.lineTo(-14f * s, 9f * s)
        path.lineTo(-28f * s, 1f * s)
        path.close()
        fillPaint.color = stoneDark
        canvas.drawPath(path, fillPaint)

        // Machový porast na hornom okraji žuly
        drawMossPatch(canvas, -19f * s, -21f * s, 11f * s, 5.5f * s, mossDark, mossLight, ink, outlineW * 0.55f)
        drawMossPatch(canvas, 17f * s, -19f * s, 9.5f * s, 5f * s, mossDark, mossLight, ink, outlineW * 0.55f)

        // Kontúra trupu
        path.reset()
        path.moveTo(-26f * s, -22f * s)
        path.lineTo(26f * s, -22f * s)
        path.lineTo(31f * s, -4f * s)
        path.lineTo(20f * s, 18f * s)
        path.lineTo(-20f * s, 18f * s)
        path.lineTo(-31f * s, -4f * s)
        path.close()
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // Žiariace modré runové jadro v strede hrude + vyryté praskliny
        drawRadialGlow(canvas, 0f, -2f * s, 18f * s, AndroidColor.argb(235, 59, 130, 246), AndroidColor.TRANSPARENT)
        path.reset()
        path.moveTo(0f, -13f * s)
        path.lineTo(9f * s, -2f * s)
        path.lineTo(0f, 10f * s)
        path.lineTo(-9f * s, -2f * s)
        path.close()
        fillPaint.color = runeBlue
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW * 0.7f
        canvas.drawPath(path, strokePaint)

        path.reset()
        path.moveTo(0f, -8.5f * s)
        path.lineTo(5f * s, -2f * s)
        path.lineTo(0f, 5.5f * s)
        path.lineTo(-5f * s, -2f * s)
        path.close()
        fillPaint.color = runeWhite
        canvas.drawPath(path, fillPaint)

        // Vyryté staroseverské runy na ľavej a pravej strane trupu
        strokePaint.color = runeBright
        strokePaint.strokeWidth = 2.0f * s
        // Runa vľavo (Algiz)
        canvas.drawLine(-19f * s, -9f * s, -19f * s, 6f * s, strokePaint)
        canvas.drawLine(-19f * s, -3f * s, -24f * s, -9f * s, strokePaint)
        canvas.drawLine(-19f * s, -3f * s, -14f * s, -9f * s, strokePaint)
        // Runa vpravo (Ansuz)
        canvas.drawLine(18f * s, -9f * s, 18f * s, 6f * s, strokePaint)
        canvas.drawLine(18f * s, -9f * s, 24f * s, -5f * s, strokePaint)
        canvas.drawLine(18f * s, -2f * s, 24f * s, 2f * s, strokePaint)

        // 5. Levitujúca kamenná hlava (monolit) s modrým runovým priezorom
        drawStoneSlab(canvas, 0f, -35f * s, 24f * s, 18f * s, 0f, stoneDark, stoneMid, stoneLight, ink, outlineW)
        drawMossPatch(canvas, -6f * s, -44f * s, 8f * s, 4f * s, mossDark, mossLight, ink, outlineW * 0.5f)
        drawRadialGlow(canvas, 0f, -34f * s, 13f * s, AndroidColor.argb(220, 147, 197, 253), AndroidColor.TRANSPARENT)
        strokePaint.color = runeBright
        strokePaint.strokeWidth = 3.2f * s
        canvas.drawLine(-7f * s, -34f * s, 7f * s, -34f * s, strokePaint)
        fillPaint.color = runeWhite
        canvas.drawCircle(-4f * s, -34f * s, 1.8f * s, fillPaint)
        canvas.drawCircle(4f * s, -34f * s, 1.8f * s, fillPaint)

        // 6. Vznášajúce sa masívne ramená a obrovské kamenné päste
        drawStoneSlab(canvas, -42f * s, -15f * s, 18f * s, 18f * s, -16f, stoneDark, stoneMid, stoneLight, ink, outlineW)
        drawStoneSlab(canvas, 42f * s, -15f * s, 18f * s, 18f * s, 16f, stoneDark, stoneMid, stoneLight, ink, outlineW)
        drawMossPatch(canvas, -44f * s, -23f * s, 7.5f * s, 4f * s, mossDark, mossLight, ink, outlineW * 0.5f)

        // Masívne predlaktia / päste so žiariacou runou na kĺboch
        drawStoneSlab(canvas, -47f * s, 10f * s, 21f * s, 24f * s, 8f, stoneDark, stoneMid, stoneLight, ink, outlineW)
        drawStoneSlab(canvas, 47f * s, 10f * s, 21f * s, 24f * s, -8f, stoneDark, stoneMid, stoneLight, ink, outlineW)
        strokePaint.color = runeBright
        strokePaint.strokeWidth = 2.0f * s
        canvas.drawLine(-47f * s, 3f * s, -47f * s, 17f * s, strokePaint)
        canvas.drawLine(47f * s, 3f * s, 47f * s, 17f * s, strokePaint)

        // 7. Orbitujúce malé runové úlomky skál
        drawStoneSlab(canvas, -28f * s, -40f * s, 8f * s, 7f * s, -28f, stoneDark, stoneMid, stoneLight, ink, outlineW * 0.7f)
        drawStoneSlab(canvas, 30f * s, -38f * s, 7.5f * s, 6.5f * s, 32f, stoneDark, stoneMid, stoneLight, ink, outlineW * 0.7f)
        drawStoneSlab(canvas, 34f * s, 32f * s, 7f * s, 6f * s, -20f, stoneDark, stoneMid, stoneLight, ink, outlineW * 0.7f)
    }

    private fun drawStoneSlab(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
        rotDeg: Float,
        dark: Int,
        mid: Int,
        light: Int,
        ink: Int,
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
        fillPaint.color = mid
        canvas.drawPath(path, fillPaint)

        // Svetlá horná hrana
        path.reset()
        path.moveTo(-hw * 0.78f, -hh)
        path.lineTo(hw * 0.85f, -hh * 0.92f)
        path.lineTo(hw * 0.55f, -hh * 0.42f)
        path.lineTo(-hw * 0.65f, -hh * 0.48f)
        path.close()
        fillPaint.color = light
        canvas.drawPath(path, fillPaint)

        // Tmavá spodná hrana
        path.reset()
        path.moveTo(-hw * 0.82f, hh * 0.90f)
        path.lineTo(hw * 0.72f, hh)
        path.lineTo(hw, hh * 0.25f)
        path.lineTo(hw * 0.45f, hh * 0.50f)
        path.lineTo(-hw * 0.55f, hh * 0.42f)
        path.close()
        fillPaint.color = dark
        canvas.drawPath(path, fillPaint)

        // Kontúra
        path.reset()
        path.moveTo(-hw * 0.78f, -hh)
        path.lineTo(hw * 0.85f, -hh * 0.92f)
        path.lineTo(hw, hh * 0.25f)
        path.lineTo(hw * 0.72f, hh)
        path.lineTo(-hw * 0.82f, hh * 0.90f)
        path.lineTo(-hw, -hh * 0.15f)
        path.close()
        strokePaint.color = ink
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

    // =========================================================================
    // 3. JÖRMUNGANDROV HAD (MIDGARD VENOM SERPENT)
    // =========================================================================
    private fun drawMidgardVenomSerpent(canvas: Canvas, s: Float, outlineW: Float) {
        val ink = AndroidColor.parseColor("#0A150A")
        val scaleDark = AndroidColor.parseColor("#132A13")
        val scaleMid = AndroidColor.parseColor("#2A5026")
        val scaleLight = AndroidColor.parseColor("#4B7F3F")
        val venomNeon = AndroidColor.parseColor("#80ED99")
        val venomCore = AndroidColor.parseColor("#C7F9CC")
        val fangWhite = AndroidColor.parseColor("#F4F7EE")
        val tongueRed = AndroidColor.parseColor("#E11D48")

        // 1. Tieň + bublajúca kyselinová mláka pod hlavou hada
        rect.set(-54f * s, 26f * s, 50f * s, 46f * s)
        canvas.drawOval(rect, shadowPaint)

        rect.set(8f * s, 22f * s, 58f * s, 44f * s)
        fillPaint.color = AndroidColor.argb(145, 56, 176, 0)
        canvas.drawOval(rect, fillPaint)
        rect.set(16f * s, 26f * s, 50f * s, 40f * s)
        fillPaint.color = AndroidColor.argb(190, 128, 237, 153)
        canvas.drawOval(rect, fillPaint)
        fillPaint.color = venomCore
        canvas.drawCircle(27f * s, 32f * s, 3.2f * s, fillPaint)
        canvas.drawCircle(42f * s, 35f * s, 2.2f * s, fillPaint)

        // 2. S-kľukaté segmentované telo hada (od chvosta po vztýčený krk)
        val segX = floatArrayOf(-56f, -46f, -33f, -18f, -3f, 9f, 12f, 2f, -12f, -16f, -8f, 6f, 18f)
        val segY = floatArrayOf(18f, 26f, 30f, 27f, 20f, 13f, 3f, -5f, -10f, -20f, -29f, -31f, -24f)
        val segR = floatArrayOf(5.5f, 8.2f, 10.2f, 11.8f, 12.6f, 12.4f, 11.8f, 11.5f, 11.2f, 10.6f, 10.2f, 10.6f, 11.2f)

        // Chvostový tŕň
        path.reset()
        path.moveTo(-55f * s, 15f * s)
        path.lineTo(-68f * s, 6f * s)
        path.lineTo(-52f * s, 22f * s)
        path.close()
        fillPaint.color = venomNeon
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW * 0.8f
        canvas.drawPath(path, strokePaint)

        // Jednotlivé šupinaté články tela
        for (i in segX.indices) {
            val sx = segX[i] * s
            val sy = segY[i] * s
            val r = segR[i] * s

            fillPaint.color = scaleDark
            canvas.drawCircle(sx, sy, r, fillPaint)

            fillPaint.color = scaleMid
            canvas.drawCircle(sx - r * 0.08f, sy - r * 0.14f, r * 0.82f, fillPaint)

            // Svetlý jedovatý chrbtový pruh / šupina
            if (i % 2 == 1) {
                path.reset()
                path.moveTo(sx, sy - r * 0.85f)
                path.lineTo(sx + r * 0.55f, sy - r * 0.15f)
                path.lineTo(sx, sy + r * 0.35f)
                path.lineTo(sx - r * 0.55f, sy - r * 0.15f)
                path.close()
                fillPaint.color = venomNeon
                canvas.drawPath(path, fillPaint)
            } else {
                fillPaint.color = scaleLight
                canvas.drawCircle(sx - r * 0.15f, sy - r * 0.35f, r * 0.35f, fillPaint)
            }

            strokePaint.color = ink
            strokePaint.strokeWidth = outlineW * 0.85f
            canvas.drawCircle(sx, sy, r, strokePaint)
        }

        // 3. Roztiahnutý golier / chrbtové ostne za hlavou (kobra-zmija silueta)
        path.reset()
        path.moveTo(2f * s, -34f * s)
        path.lineTo(-6f * s, -44f * s)
        path.lineTo(10f * s, -36f * s)
        path.lineTo(14f * s, -46f * s)
        path.lineTo(22f * s, -34f * s)
        path.close()
        fillPaint.color = venomNeon
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW * 0.75f
        canvas.drawPath(path, strokePaint)

        // 4. Ostrá zmijia hlava s roztvorenou papuľou a jedovatými tesákmi
        // Spodná čeľusť
        path.reset()
        path.moveTo(16f * s, -16f * s)
        path.lineTo(44f * s, -4f * s)
        path.lineTo(36f * s, 2f * s)
        path.lineTo(12f * s, -8f * s)
        path.close()
        fillPaint.color = scaleDark
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW * 0.9f
        canvas.drawPath(path, strokePaint)

        // Vnútro papule
        path.reset()
        path.moveTo(20f * s, -19f * s)
        path.lineTo(48f * s, -16f * s)
        path.lineTo(41f * s, -5f * s)
        path.lineTo(18f * s, -12f * s)
        path.close()
        fillPaint.color = AndroidColor.parseColor("#2A0F18")
        canvas.drawPath(path, fillPaint)

        // Rozoklaný jazyk
        strokePaint.color = tongueRed
        strokePaint.strokeWidth = 2.4f * s
        canvas.drawLine(36f * s, -9f * s, 56f * s, -4f * s, strokePaint)
        canvas.drawLine(56f * s, -4f * s, 63f * s, -9f * s, strokePaint)
        canvas.drawLine(56f * s, -4f * s, 62f * s, 2f * s, strokePaint)

        // Horná lebka hada
        path.reset()
        path.moveTo(8f * s, -26f * s)
        path.quadTo(22f * s, -40f * s, 42f * s, -31f * s)
        path.lineTo(54f * s, -19f * s)
        path.lineTo(42f * s, -15f * s)
        path.lineTo(16f * s, -17f * s)
        path.close()
        fillPaint.color = scaleMid
        canvas.drawPath(path, fillPaint)

        // Svetlý nadočnicový hrebeň
        path.reset()
        path.moveTo(14f * s, -28f * s)
        path.quadTo(28f * s, -36f * s, 42f * s, -28f * s)
        path.lineTo(34f * s, -24f * s)
        path.close()
        fillPaint.color = scaleLight
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(8f * s, -26f * s)
        path.quadTo(22f * s, -40f * s, 42f * s, -31f * s)
        path.lineTo(54f * s, -19f * s)
        path.lineTo(42f * s, -15f * s)
        path.lineTo(16f * s, -17f * s)
        path.close()
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // Dva zahnuté jedovaté tesáky + kvapkajúci jed
        path.reset()
        path.moveTo(46f * s, -17f * s)
        path.lineTo(49f * s, -5f * s)
        path.lineTo(41f * s, -15f * s)
        path.close()
        fillPaint.color = fangWhite
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW * 0.65f
        canvas.drawPath(path, strokePaint)

        path.reset()
        path.moveTo(39f * s, -16f * s)
        path.lineTo(40f * s, -7f * s)
        path.lineTo(35f * s, -15f * s)
        path.close()
        fillPaint.color = fangWhite
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)

        // Kvapky kyseliny padajúce z tesákov do mláky
        fillPaint.color = venomNeon
        canvas.drawCircle(47f * s, 3f * s, 3.0f * s, fillPaint)
        canvas.drawCircle(45f * s, 14f * s, 2.4f * s, fillPaint)
        fillPaint.color = venomCore
        canvas.drawCircle(47f * s, 2.5f * s, 1.2f * s, fillPaint)

        // Prenikavé zvislé zreničkové oko
        drawRadialGlow(canvas, 34f * s, -25f * s, 10f * s, AndroidColor.argb(220, 128, 237, 153), AndroidColor.TRANSPARENT)
        fillPaint.color = venomCore
        rect.set(29f * s, -28.5f * s, 39f * s, -21.5f * s)
        canvas.drawOval(rect, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = 1.6f * s
        canvas.drawOval(rect, strokePaint)
        canvas.drawLine(34f * s, -28f * s, 34f * s, -22f * s, strokePaint)
    }

    // =========================================================================
    // 4. SEVERSKÝ MEDVEĎ (BLIGHTED BJORN)
    // =========================================================================
    private fun drawBlightedBjorn(canvas: Canvas, s: Float, outlineW: Float) {
        val ink = AndroidColor.parseColor("#120B08")
        val furDark = AndroidColor.parseColor("#1F1510")
        val furMid = AndroidColor.parseColor("#4A3222")
        val furLight = AndroidColor.parseColor("#78523A")
        val barkDark = AndroidColor.parseColor("#3B2B1F")
        val barkLight = AndroidColor.parseColor("#6B533E")
        val mossGreen = AndroidColor.parseColor("#4D6B3C")
        val clawIvory = AndroidColor.parseColor("#E7DFCE")
        val bloodRed = AndroidColor.parseColor("#DC2626")

        // 1. Mohutný tieň pod šelmou
        rect.set(-54f * s, 28f * s, 54f * s, 46f * s)
        canvas.drawOval(rect, shadowPaint)

        // 2. Zadné nohy
        drawBearLimb(canvas, -34f * s, 10f * s, -42f * s, 34f * s, 18f * s, furDark, furDark, ink, outlineW)
        drawBearLimb(canvas, -14f * s, 12f * s, -18f * s, 36f * s, 18f * s, furDark, furMid, ink, outlineW)

        // 3. Masívny zhrbený trup medveďa s hustou srsťou
        path.reset()
        path.moveTo(-44f * s, 4f * s)
        path.quadTo(-46f * s, -26f * s, -12f * s, -34f * s)
        path.quadTo(12f * s, -40f * s, 30f * s, -24f * s)
        path.quadTo(38f * s, -6f * s, 30f * s, 16f * s)
        path.quadTo(0f, 26f * s, -36f * s, 20f * s)
        path.close()
        fillPaint.color = furMid
        canvas.drawPath(path, fillPaint)

        // Svetlý hrebeň srsti cez hrb
        path.reset()
        path.moveTo(-36f * s, -12f * s)
        path.quadTo(-8f * s, -34f * s, 24f * s, -22f * s)
        path.quadTo(8f * s, -14f * s, -24f * s, -6f * s)
        path.close()
        fillPaint.color = furLight
        canvas.drawPath(path, fillPaint)

        // Brušný tieň
        path.reset()
        path.moveTo(-36f * s, 14f * s)
        path.quadTo(-2f * s, 24f * s, 28f * s, 14f * s)
        path.quadTo(2f * s, 12f * s, -28f * s, 6f * s)
        path.close()
        fillPaint.color = furDark
        canvas.drawPath(path, fillPaint)

        // Kontúra trupu
        path.reset()
        path.moveTo(-44f * s, 4f * s)
        path.quadTo(-46f * s, -26f * s, -12f * s, -34f * s)
        path.quadTo(12f * s, -40f * s, 30f * s, -24f * s)
        path.quadTo(38f * s, -6f * s, 30f * s, 16f * s)
        path.quadTo(0f, 26f * s, -36f * s, 20f * s)
        path.close()
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // 4. Prasknuté kmene a korene zarastené v kožušine na chrbte (Blighted Bjorn!)
        path.reset()
        path.moveTo(-22f * s, -28f * s)
        path.lineTo(-34f * s, -48f * s)
        path.lineTo(-24f * s, -45f * s)
        path.lineTo(-18f * s, -53f * s)
        path.lineTo(-11f * s, -32f * s)
        path.close()
        fillPaint.color = barkDark
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawPath(path, strokePaint)

        path.reset()
        path.moveTo(-4f * s, -34f * s)
        path.lineTo(2f * s, -54f * s)
        path.lineTo(9f * s, -46f * s)
        path.lineTo(16f * s, -51f * s)
        path.lineTo(12f * s, -31f * s)
        path.close()
        fillPaint.color = barkLight
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)

        // Zelený mach okolo zarastených kmeňov
        drawMossPatch(canvas, -16f * s, -31f * s, 10f * s, 4.5f * s, mossGreen, AndroidColor.parseColor("#6E9456"), ink, outlineW * 0.5f)
        drawMossPatch(canvas, 6f * s, -32f * s, 9f * s, 4.2f * s, mossGreen, AndroidColor.parseColor("#6E9456"), ink, outlineW * 0.5f)

        // Bojová jazva cez plece
        strokePaint.color = bloodRed
        strokePaint.strokeWidth = 2.6f * s
        canvas.drawLine(-4f * s, -12f * s, 10f * s, -4f * s, strokePaint)
        canvas.drawLine(-1f * s, -5f * s, 11f * s, 2f * s, strokePaint)

        // 5. Predná stojná laba
        drawBearLimb(canvas, 8f * s, 10f * s, 14f * s, 36f * s, 20f * s, furDark, furMid, ink, outlineW)
        drawBearClaws(canvas, 22f * s, 37f * s, 0f, s, clawIvory, bloodRed, ink)

        // 6. Hlava medveďa s guľatými ušami a revúcou krvavou tlamou
        fillPaint.color = furDark
        canvas.drawCircle(22f * s, -31f * s, 6.5f * s, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawCircle(22f * s, -31f * s, 6.5f * s, strokePaint)

        // Lebka a papuľa
        path.reset()
        path.moveTo(14f * s, -25f * s)
        path.quadTo(28f * s, -36f * s, 44f * s, -26f * s)
        path.lineTo(56f * s, -17f * s)
        path.lineTo(52f * s, -9f * s)
        path.lineTo(36f * s, -10f * s)
        path.lineTo(48f * s, -2f * s)
        path.lineTo(36f * s, 4f * s)
        path.lineTo(14f * s, -2f * s)
        path.close()
        fillPaint.color = furMid
        canvas.drawPath(path, fillPaint)

        // Krvavá otvorená tlama
        path.reset()
        path.moveTo(34f * s, -12f * s)
        path.lineTo(52f * s, -10f * s)
        path.lineTo(47f * s, -2f * s)
        path.lineTo(34f * s, -3f * s)
        path.close()
        fillPaint.color = AndroidColor.parseColor("#7F1D1D")
        canvas.drawPath(path, fillPaint)

        // Tesáky
        fillPaint.color = clawIvory
        path.reset()
        path.moveTo(46f * s, -11f * s)
        path.lineTo(48f * s, -5f * s)
        path.lineTo(43f * s, -10f * s)
        path.close()
        canvas.drawPath(path, fillPaint)
        path.reset()
        path.moveTo(42f * s, -3f * s)
        path.lineTo(44f * s, -8f * s)
        path.lineTo(39f * s, -3f * s)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Kontúra hlavy
        path.reset()
        path.moveTo(14f * s, -25f * s)
        path.quadTo(28f * s, -36f * s, 44f * s, -26f * s)
        path.lineTo(56f * s, -17f * s)
        path.lineTo(52f * s, -9f * s)
        path.lineTo(36f * s, -10f * s)
        path.lineTo(48f * s, -2f * s)
        path.lineTo(36f * s, 4f * s)
        path.lineTo(14f * s, -2f * s)
        path.close()
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // Čierny ňufák a zúrivé červené oko
        fillPaint.color = ink
        canvas.drawCircle(54f * s, -15f * s, 3.6f * s, fillPaint)
        drawRadialGlow(canvas, 37f * s, -21f * s, 9f * s, AndroidColor.argb(230, 220, 38, 38), AndroidColor.TRANSPARENT)
        fillPaint.color = bloodRed
        canvas.drawCircle(37f * s, -21f * s, 3.0f * s, fillPaint)
        fillPaint.color = AndroidColor.parseColor("#FEF2F2")
        canvas.drawCircle(37.8f * s, -21.5f * s, 1.2f * s, fillPaint)

        // 7. Zdvihnutá mohutná útočná laba s obrovskými zakrvavenými pazúrmi
        drawBearLimb(canvas, 24f * s, 4f * s, 46f * s, 16f * s, 18f * s, furMid, furLight, ink, outlineW)
        drawBearClaws(canvas, 54f * s, 18f * s, 18f, s * 1.18f, clawIvory, bloodRed, ink)
    }

    private fun drawBearLimb(
        canvas: Canvas,
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        width: Float,
        dark: Int,
        main: Int,
        ink: Int,
        outlineW: Float
    ) {
        strokePaint.color = ink
        strokePaint.strokeWidth = width + outlineW * 1.8f
        canvas.drawLine(x0, y0, x1, y1, strokePaint)
        strokePaint.color = dark
        strokePaint.strokeWidth = width
        canvas.drawLine(x0, y0, x1, y1, strokePaint)
        strokePaint.color = main
        strokePaint.strokeWidth = width * 0.66f
        canvas.drawLine(x0 - width * 0.08f, y0 - width * 0.08f, x1 - width * 0.08f, y1 - width * 0.08f, strokePaint)
    }

    private fun drawBearClaws(
        canvas: Canvas,
        x: Float,
        y: Float,
        rotDeg: Float,
        s: Float,
        ivory: Int,
        blood: Int,
        ink: Int
    ) {
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(rotDeg)
        for (i in -1..1) {
            val oy = i * 5.2f * s
            path.reset()
            path.moveTo(-2f * s, oy - 2.2f * s)
            path.quadTo(8f * s, oy - 2.5f * s, 14f * s, oy + 3.2f * s)
            path.quadTo(5f * s, oy + 1.8f * s, -2f * s, oy + 2.2f * s)
            path.close()
            fillPaint.color = ivory
            canvas.drawPath(path, fillPaint)
            // Krvavá špička pazúra
            fillPaint.color = blood
            canvas.drawCircle(11.5f * s, oy + 2.0f * s, 2.2f * s, fillPaint)
            strokePaint.color = ink
            strokePaint.strokeWidth = 1.6f * s
            canvas.drawPath(path, strokePaint)
        }
        canvas.restore()
    }

    // =========================================================================
    // 5. DIVOKÝ KANEC (IRON-TUSK BOAR)
    // =========================================================================
    private fun drawIronTuskBoar(canvas: Canvas, s: Float, outlineW: Float) {
        val ink = AndroidColor.parseColor("#110D0B")
        val furDark = AndroidColor.parseColor("#1B1613")
        val furMid = AndroidColor.parseColor("#4A3A31")
        val furLight = AndroidColor.parseColor("#6E584B")
        val mudColor = AndroidColor.parseColor("#3A2E24")
        val snoutPink = AndroidColor.parseColor("#7D564E")
        val tuskIvory = AndroidColor.parseColor("#E5D9C3")
        val tuskBlood = AndroidColor.parseColor("#C92A2A")
        val ironRing = AndroidColor.parseColor("#64748B")
        val eyeAmber = AndroidColor.parseColor("#F97316")

        // 1. Tieň na zemi + obláčiky prachu z nájazdu za zadnými kopytami
        rect.set(-50f * s, 24f * s, 50f * s, 42f * s)
        canvas.drawOval(rect, shadowPaint)

        fillPaint.color = AndroidColor.argb(120, 140, 122, 102)
        canvas.drawCircle(-56f * s, 24f * s, 10f * s, fillPaint)
        canvas.drawCircle(-64f * s, 18f * s, 7f * s, fillPaint)
        canvas.drawCircle(-49f * s, 17f * s, 6.5f * s, fillPaint)

        // 2. Krátky zatočený chvostík so štetkou
        strokePaint.color = ink
        strokePaint.strokeWidth = 4.2f * s
        path.reset()
        path.moveTo(-42f * s, -4f * s)
        path.quadTo(-56f * s, -12f * s, -52f * s, -22f * s)
        canvas.drawPath(path, strokePaint)
        strokePaint.color = furMid
        strokePaint.strokeWidth = 2.0f * s
        canvas.drawPath(path, strokePaint)

        // 3. Krátke svalnaté nohy s raticami (v rozbehu)
        drawBoarLeg(canvas, -30f * s, 10f * s, -40f * s, 32f * s, furDark, ink, outlineW, s)
        drawBoarLeg(canvas, -16f * s, 12f * s, -22f * s, 34f * s, furMid, ink, outlineW, s)
        drawBoarLeg(canvas, 12f * s, 12f * s, 22f * s, 34f * s, furDark, ink, outlineW, s)
        drawBoarLeg(canvas, 22f * s, 10f * s, 34f * s, 31f * s, furMid, ink, outlineW, s)

        // 4. Štetinatý ježatý hrebeň pozdĺž chrbta (za trupom)
        path.reset()
        path.moveTo(-36f * s, -10f * s)
        path.lineTo(-32f * s, -26f * s)
        path.lineTo(-22f * s, -18f * s)
        path.lineTo(-14f * s, -34f * s)
        path.lineTo(-4f * s, -24f * s)
        path.lineTo(6f * s, -38f * s)
        path.lineTo(16f * s, -26f * s)
        path.lineTo(24f * s, -35f * s)
        path.lineTo(32f * s, -20f * s)
        path.close()
        fillPaint.color = furDark
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW * 0.9f
        canvas.drawPath(path, strokePaint)

        // 5. Zavalité súdkovité svalnaté telo diviaka
        path.reset()
        path.moveTo(-44f * s, 4f * s)
        path.quadTo(-42f * s, -20f * s, -8f * s, -25f * s)
        path.quadTo(22f * s, -28f * s, 38f * s, -12f * s)
        path.quadTo(44f * s, 6f * s, 30f * s, 18f * s)
        path.quadTo(-2f * s, 24f * s, -36f * s, 17f * s)
        path.close()
        fillPaint.color = furMid
        canvas.drawPath(path, fillPaint)

        // Svetlé štetiny na chrbte
        path.reset()
        path.moveTo(-32f * s, -8f * s)
        path.quadTo(-4f * s, -22f * s, 26f * s, -15f * s)
        path.quadTo(4f * s, -10f * s, -24f * s, -3f * s)
        path.close()
        fillPaint.color = furLight
        canvas.drawPath(path, fillPaint)

        // Zabahnené škvrny na bokoch a bruchu
        rect.set(-34f * s, 4f * s, 18f * s, 20f * s)
        fillPaint.color = mudColor
        canvas.drawOval(rect, fillPaint)

        // Kontúra tela
        path.reset()
        path.moveTo(-44f * s, 4f * s)
        path.quadTo(-42f * s, -20f * s, -8f * s, -25f * s)
        path.quadTo(22f * s, -28f * s, 38f * s, -12f * s)
        path.quadTo(44f * s, 6f * s, 30f * s, 18f * s)
        path.quadTo(-2f * s, 24f * s, -36f * s, 17f * s)
        path.close()
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // 6. Klinovitá ťažká hlava, špicaté uši a rypák
        // Ucho
        path.reset()
        path.moveTo(22f * s, -20f * s)
        path.lineTo(16f * s, -34f * s)
        path.lineTo(31f * s, -24f * s)
        path.close()
        fillPaint.color = furDark
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)

        // Hlava a rypák
        path.reset()
        path.moveTo(16f * s, -16f * s)
        path.quadTo(36f * s, -24f * s, 58f * s, -4f * s)
        path.lineTo(60f * s, 8f * s)
        path.lineTo(44f * s, 16f * s)
        path.lineTo(18f * s, 14f * s)
        path.close()
        fillPaint.color = furMid
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)

        // Oválny rypák s nozdrami + para z nozdier
        rect.set(52f * s, -5f * s, 63f * s, 9f * s)
        fillPaint.color = snoutPink
        canvas.drawOval(rect, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawOval(rect, strokePaint)
        fillPaint.color = ink
        canvas.drawCircle(57f * s, 0f, 1.8f * s, fillPaint)
        canvas.drawCircle(59.5f * s, 4f * s, 1.8f * s, fillPaint)

        // 7. Obrovské zahnuté slonovinové zakrvavené kly so železným prstencom (Iron-Tusk!)
        // Zadný menší kel
        path.reset()
        path.moveTo(49f * s, 9f * s)
        path.quadTo(66f * s, 6f * s, 69f * s, -12f * s)
        path.quadTo(59f * s, -1f * s, 47f * s, 3f * s)
        path.close()
        fillPaint.color = tuskIvory
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW * 0.75f
        canvas.drawPath(path, strokePaint)

        // Predný mohutný kel
        path.reset()
        path.moveTo(39f * s, 14f * s)
        path.quadTo(62f * s, 16f * s, 66f * s, -16f * s)
        path.quadTo(54f * s, 4f * s, 39f * s, 4f * s)
        path.close()
        fillPaint.color = tuskIvory
        canvas.drawPath(path, fillPaint)

        // Krvavá špička kla
        path.reset()
        path.moveTo(57f * s, -2f * s)
        path.quadTo(63f * s, -7f * s, 66f * s, -16f * s)
        path.quadTo(61f * s, -5f * s, 53f * s, -1f * s)
        path.close()
        fillPaint.color = tuskBlood
        canvas.drawPath(path, fillPaint)

        // Železný obrnený prstenec pri koreni kla
        strokePaint.color = ironRing
        strokePaint.strokeWidth = 4.2f * s
        canvas.drawLine(46f * s, 6f * s, 49f * s, 14f * s, strokePaint)

        // Kontúra predného kla
        path.reset()
        path.moveTo(39f * s, 14f * s)
        path.quadTo(62f * s, 16f * s, 66f * s, -16f * s)
        path.quadTo(54f * s, 4f * s, 39f * s, 4f * s)
        path.close()
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW * 0.9f
        canvas.drawPath(path, strokePaint)

        // 8. Malé zúrivé oko pod zamračeným obočím
        drawRadialGlow(canvas, 39f * s, -7f * s, 8f * s, AndroidColor.argb(215, 201, 42, 42), AndroidColor.TRANSPARENT)
        fillPaint.color = tuskBlood
        canvas.drawCircle(39f * s, -7f * s, 3.2f * s, fillPaint)
        fillPaint.color = eyeAmber
        canvas.drawCircle(39.6f * s, -7.3f * s, 1.5f * s, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = 2.6f * s
        canvas.drawLine(33f * s, -12f * s, 45f * s, -8f * s, strokePaint)
    }

    private fun drawBoarLeg(
        canvas: Canvas,
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        furColor: Int,
        ink: Int,
        outlineW: Float,
        s: Float
    ) {
        strokePaint.color = ink
        strokePaint.strokeWidth = 10.5f * s + outlineW
        canvas.drawLine(x0, y0, x1, y1, strokePaint)
        strokePaint.color = furColor
        strokePaint.strokeWidth = 9.0f * s
        canvas.drawLine(x0, y0, x1, y1, strokePaint)

        // Tmavá ratica
        fillPaint.color = ink
        canvas.drawCircle(x1, y1 + 1.5f * s, 4.8f * s, fillPaint)
    }

    // =========================================================================
    // 6. OHNIVÝ ELEMENTÁL (MUSPEL FIRE ELEMENTAL)
    // =========================================================================
    private fun drawFireElemental(canvas: Canvas, s: Float, outlineW: Float) {
        val ink = AndroidColor.parseColor("#180A07")
        val basaltDark = AndroidColor.parseColor("#1A0F0D")
        val basaltMid = AndroidColor.parseColor("#3F1D17")
        val flameRed = AndroidColor.parseColor("#B91C1C")
        val flameOrange = AndroidColor.parseColor("#FF5714")
        val flameGold = AndroidColor.parseColor("#FACC15")
        val coreWhite = AndroidColor.parseColor("#FFFBEB")

        // 1. Spálený žeravý kruh na zemi pod ohnivým vírom
        rect.set(-44f * s, 30f * s, 44f * s, 48f * s)
        fillPaint.color = AndroidColor.argb(145, 22, 10, 8)
        canvas.drawOval(rect, fillPaint)
        drawRadialGlow(canvas, 0f, 38f * s, 42f * s, AndroidColor.argb(175, 255, 87, 20), AndroidColor.TRANSPARENT)
        strokePaint.color = AndroidColor.argb(190, 250, 204, 21)
        strokePaint.strokeWidth = 2.0f * s
        rect.set(-34f * s, 33f * s, 34f * s, 45f * s)
        canvas.drawOval(rect, strokePaint)

        // 2. Silná celková žiara elementála
        drawRadialGlow(canvas, 0f, -6f * s, 58f * s, AndroidColor.argb(150, 255, 87, 20), AndroidColor.TRANSPARENT)

        // 3. Vonkajšia silueta ohnivého tela (vír naspodku, široká hruď a plápolajúce rohy hore)
        path.reset()
        path.moveTo(0f, 40f * s)
        path.quadTo(-20f * s, 26f * s, -16f * s, 8f * s)
        path.quadTo(-34f * s, -6f * s, -28f * s, -26f * s)
        path.lineTo(-18f * s, -18f * s)
        path.quadTo(-20f * s, -44f * s, -10f * s, -54f * s)
        path.lineTo(-4f * s, -36f * s)
        path.lineTo(3f * s, -58f * s)
        path.lineTo(10f * s, -38f * s)
        path.lineTo(20f * s, -50f * s)
        path.quadTo(28f * s, -26f * s, 28f * s, -14f * s)
        path.quadTo(32f * s, 4f * s, 14f * s, 14f * s)
        path.quadTo(18f * s, 28f * s, 0f, 40f * s)
        path.close()
        fillPaint.color = flameRed
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // 4. Stredná jasne oranžová vrstva plameňov
        path.reset()
        path.moveTo(0f, 34f * s)
        path.quadTo(-14f * s, 20f * s, -12f * s, 6f * s)
        path.quadTo(-24f * s, -8f * s, -18f * s, -24f * s)
        path.lineTo(-8f * s, -44f * s)
        path.lineTo(0f, -29f * s)
        path.lineTo(6f * s, -48f * s)
        path.lineTo(14f * s, -28f * s)
        path.quadTo(22f * s, -12f * s, 18f * s, 4f * s)
        path.quadTo(12f * s, 20f * s, 0f, 34f * s)
        path.close()
        fillPaint.color = flameOrange
        canvas.drawPath(path, fillPaint)

        // 5. Zlatožlté + rozžeravené biele jadro elementála
        path.reset()
        path.moveTo(0f, 22f * s)
        path.quadTo(-11f * s, 8f * s, -10f * s, -8f * s)
        path.quadTo(-6f * s, -26f * s, 2f * s, -34f * s)
        path.quadTo(11f * s, -20f * s, 10f * s, -4f * s)
        path.quadTo(8f * s, 10f * s, 0f, 22f * s)
        path.close()
        fillPaint.color = flameGold
        canvas.drawPath(path, fillPaint)

        drawRadialGlow(canvas, 0f, -4f * s, 16f * s, coreWhite, AndroidColor.TRANSPARENT)
        fillPaint.color = coreWhite
        canvas.drawCircle(0f, -4f * s, 7.5f * s, fillPaint)

        // 6. Ohnivé ruky s pazúrmi z magmy
        drawFlameArm(canvas, -24f * s, -10f * s, -50f * s, 2f * s, -1f, s, flameRed, flameOrange, flameGold, ink, outlineW)
        drawFlameArm(canvas, 24f * s, -10f * s, 50f * s, 2f * s, 1f, s, flameRed, flameOrange, flameGold, ink, outlineW)

        // 7. Levitujúce čadičové (sopečné) ramenné a hrudné pláty s lávovými prasklinami
        drawBasaltArmorPlate(canvas, -30f * s, -14f * s, 18f * s, 15f * s, -22f, basaltDark, basaltMid, flameOrange, ink, outlineW)
        drawBasaltArmorPlate(canvas, 30f * s, -14f * s, 18f * s, 15f * s, 22f, basaltDark, basaltMid, flameOrange, ink, outlineW)
        drawBasaltArmorPlate(canvas, -15f * s, 10f * s, 11f * s, 9f * s, 14f, basaltDark, basaltMid, flameOrange, ink, outlineW * 0.85f)
        drawBasaltArmorPlate(canvas, 15f * s, 10f * s, 11f * s, 9f * s, -14f, basaltDark, basaltMid, flameOrange, ink, outlineW * 0.85f)

        // 8. Tvár z roztaveného čadiča a bielo-zlatých očí
        path.reset()
        path.moveTo(-11f * s, -24f * s)
        path.lineTo(0f, -31f * s)
        path.lineTo(11f * s, -24f * s)
        path.lineTo(9f * s, -13f * s)
        path.lineTo(0f, -9f * s)
        path.lineTo(-9f * s, -13f * s)
        path.close()
        fillPaint.color = basaltDark
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawPath(path, strokePaint)

        // Zúrivé zošikmené ohnivé oči
        fillPaint.color = coreWhite
        path.reset()
        path.moveTo(-8f * s, -23f * s)
        path.lineTo(-2f * s, -20f * s)
        path.lineTo(-7f * s, -18f * s)
        path.close()
        canvas.drawPath(path, fillPaint)

        path.reset()
        path.moveTo(8f * s, -23f * s)
        path.lineTo(2f * s, -20f * s)
        path.lineTo(7f * s, -18f * s)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Žeravá ústna štrbina
        strokePaint.color = flameGold
        strokePaint.strokeWidth = 2.0f * s
        canvas.drawLine(-5f * s, -13.5f * s, 0f, -12f * s, strokePaint)
        canvas.drawLine(0f, -12f * s, 5f * s, -13.5f * s, strokePaint)

        // 9. Stúpajúce žeravé iskry okolo elementála
        val sparkCoords = floatArrayOf(
            -42f, -32f, 3.2f,
            40f, -35f, 2.8f,
            -26f, -46f, 2.4f,
            28f, -42f, 3.0f,
            -38f, 22f, 2.5f,
            39f, 18f, 2.6f,
            -4f, -61f, 2.2f
        )
        var i = 0
        while (i < sparkCoords.size) {
            val sx = sparkCoords[i] * s
            val sy = sparkCoords[i + 1] * s
            val sr = sparkCoords[i + 2] * s
            fillPaint.color = if (i % 2 == 0) flameGold else coreWhite
            canvas.drawCircle(sx, sy, sr, fillPaint)
            i += 3
        }
    }

    private fun drawFlameArm(
        canvas: Canvas,
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        side: Float,
        s: Float,
        red: Int,
        orange: Int,
        gold: Int,
        ink: Int,
        outlineW: Float
    ) {
        path.reset()
        path.moveTo(x0, y0 - 6f * s)
        path.quadTo((x0 + x1) * 0.5f, y0 - 10f * s, x1, y1 - 6f * s)
        path.lineTo(x1 + side * 12f * s, y1 - 2f * s)
        path.lineTo(x1 + side * 4f * s, y1 + 3f * s)
        path.lineTo(x1 + side * 11f * s, y1 + 9f * s)
        path.lineTo(x1 - side * 2f * s, y1 + 9f * s)
        path.quadTo((x0 + x1) * 0.5f, y0 + 12f * s, x0, y0 + 8f * s)
        path.close()
        fillPaint.color = red
        canvas.drawPath(path, fillPaint)
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawPath(path, strokePaint)

        strokePaint.color = orange
        strokePaint.strokeWidth = 5.5f * s
        canvas.drawLine(x0, y0, x1, y1 + 1f * s, strokePaint)
        strokePaint.color = gold
        strokePaint.strokeWidth = 2.4f * s
        canvas.drawLine(x0 + side * 3f * s, y0, x1 + side * 3f * s, y1 + 1f * s, strokePaint)
    }

    private fun drawBasaltArmorPlate(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
        rotDeg: Float,
        dark: Int,
        mid: Int,
        lavaColor: Int,
        ink: Int,
        outlineW: Float
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(rotDeg)
        val hw = w * 0.5f
        val hh = h * 0.5f

        path.reset()
        path.moveTo(-hw * 0.8f, -hh)
        path.lineTo(hw, -hh * 0.4f)
        path.lineTo(hw * 0.7f, hh)
        path.lineTo(-hw * 0.9f, hh * 0.6f)
        path.close()
        fillPaint.color = dark
        canvas.drawPath(path, fillPaint)

        // Svetlejšia hrana čadiča
        path.reset()
        path.moveTo(-hw * 0.8f, -hh)
        path.lineTo(hw, -hh * 0.4f)
        path.lineTo(0f, 0f)
        path.close()
        fillPaint.color = mid
        canvas.drawPath(path, fillPaint)

        // Žeravá prasklina cez plát
        strokePaint.color = lavaColor
        strokePaint.strokeWidth = outlineW * 0.75f
        canvas.drawLine(-hw * 0.4f, -hh * 0.3f, hw * 0.45f, hh * 0.35f, strokePaint)

        path.reset()
        path.moveTo(-hw * 0.8f, -hh)
        path.lineTo(hw, -hh * 0.4f)
        path.lineTo(hw * 0.7f, hh)
        path.lineTo(-hw * 0.9f, hh * 0.6f)
        path.close()
        strokePaint.color = ink
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)
        canvas.restore()
    }

    // =========================================================================
    // POMOCNÉ FUNKCIE
    // =========================================================================
    private fun drawRadialGlow(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        centerColor: Int,
        edgeColor: Int
    ) {
        if (radius <= 0.5f) return
        glowPaint.shader = RadialGradient(cx, cy, radius, centerColor, edgeColor, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy, radius, glowPaint)
        glowPaint.shader = null
    }
}
