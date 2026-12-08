package com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Vizuálne ukážky 5 návrhov pre nový, divoký a agresívny model WildWolf (+ súčasný model na porovnanie).
 * Otvor tento súbor v Android Studiu v režime Split / Design pre náhľad všetkých návrhov na reálnom
 * tmavom lesnom pozadí hry (#16241D).
 */
@Preview(
    name = "WildWolf - Porovnanie 5 návrhov",
    showBackground = true,
    backgroundColor = 0xFF0E1612,
    widthDp = 820,
    heightDp = 760
)
@Composable
fun WildWolfAllProposalsPreview() {
    val currentRenderer = WildWolfRenderer()
    val proposalsRenderer = WildWolfProposalsRenderer()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1612))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "WILD WOLF — VIZUÁLNE NÁVRHY NOVÉHO MODELU (divokosť & agresivita)",
            color = Color(0xFFE6DEC8),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )

        // Riadok 1: Súčasný model vs Návrh 1
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WolfPreviewCard(
                title = "0. AKTÍVNY WildWolfRenderer (Besný lovec)",
                subtitle = "Aktuálne nasadený model priamo z WildWolfRenderer.kt",
                swatches = listOf(0xFF181B20, 0xFF454B54, 0xFF68707A, 0xFFF5A623),
                accentBorder = Color(0xFF56C97E),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, spriteSize ->
                val sample = WildWolf(x = cx, y = cy).apply {
                    isMoving = true
                    isFacingRight = true
                    animTime = 0.75f
                }
                currentRenderer.drawWildWolf(canvas, sample, spriteSize)
            }

            WolfPreviewCard(
                title = "1. BESNÝ LOVEC (Feral Timber Alpha)",
                subtitle = "Prikrčený cval, sklopené uši, naježený chrbát, rozďavená papuľa",
                swatches = listOf(0xFF181B20, 0xFF3E444D, 0xFF6B737D, 0xFFF5A623),
                accentBorder = Color(0xFFD99426),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, spriteSize ->
                proposalsRenderer.drawProposal1FeralAlpha(canvas, cx, cy, spriteSize, animTime = 0.75f)
            }
        }

        // Riadok 2: Návrh 2 vs Návrh 3
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WolfPreviewCard(
                title = "2. KRVAVÝ TESÁK (Battle-Scarred Alpha)",
                subtitle = "Jazva cez oko, natrhnuté ucho, krvavé tesáky a kly",
                swatches = listOf(0xFF231E1C, 0xFF4F443C, 0xFF9E1B1B, 0xFFFF5A1F),
                accentBorder = Color(0xFFA82424),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, spriteSize ->
                proposalsRenderer.drawProposal2Bloodfang(canvas, cx, cy, spriteSize, animTime = 0.75f)
            }

            WolfPreviewCard(
                title = "3. FENRIROV POTOMOK (Shadow Mythic)",
                subtitle = "Ostnatá zježená srsť, žiariace červené oči, tieňový opar",
                swatches = listOf(0xFF11141B, 0xFF283447, 0xFF88A7CC, 0xFFFF2A14),
                accentBorder = Color(0xFFD92B1C),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, spriteSize ->
                proposalsRenderer.drawProposal3FenrirBrood(canvas, cx, cy, spriteSize, animTime = 0.75f)
            }
        }

        // Riadok 3: Návrh 4 vs Návrh 5
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WolfPreviewCard(
                title = "4. VLK Z FIMBULVETRU (Frost Killer)",
                subtitle = "Vychudnutý s rebrami, mrazivý dych z papule, ľadová zrenička",
                swatches = listOf(0xFF18202A, 0xFF4C5E70, 0xFF9AB2C4, 0xFF6CF0FF),
                accentBorder = Color(0xFF56B8D6),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, spriteSize ->
                proposalsRenderer.drawProposal4Fimbulwinter(canvas, cx, cy, spriteSize, animTime = 0.75f)
            }

            WolfPreviewCard(
                title = "5. HORSKÝ WARG (Primal Dire Wolf)",
                subtitle = "Vysoké zhrbené plecia, masívna lebka, celé zuboradie a veľké pazúry",
                swatches = listOf(0xFF191614, 0xFF473E36, 0xFF706356, 0xFFFF7B00),
                accentBorder = Color(0xFFC96F24),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, spriteSize ->
                proposalsRenderer.drawProposal5PrimalWarg(canvas, cx, cy, spriteSize, animTime = 0.75f)
            }
        }
    }
}

@Preview(name = "Návrh 1 - Besný lovec", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 290)
@Composable
fun WildWolfProposal1Preview() {
    val renderer = WildWolfProposalsRenderer()
    SingleProposalContainer {
        WolfPreviewCard(
            title = "1. BESNÝ LOVEC (Feral Timber Alpha)",
            subtitle = "Prikrčený cval, sklopené uši, naježený chrbát, rozďavená papuľa",
            swatches = listOf(0xFF181B20, 0xFF3E444D, 0xFF6B737D, 0xFFF5A623),
            accentBorder = Color(0xFFD99426)
        ) { canvas, cx, cy, spriteSize ->
            renderer.drawProposal1FeralAlpha(canvas, cx, cy, spriteSize, animTime = 0.75f)
        }
    }
}

@Preview(name = "Návrh 2 - Krvavý tesák", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 290)
@Composable
fun WildWolfProposal2Preview() {
    val renderer = WildWolfProposalsRenderer()
    SingleProposalContainer {
        WolfPreviewCard(
            title = "2. KRVAVÝ TESÁK (Battle-Scarred Alpha)",
            subtitle = "Jazva cez oko, natrhnuté ucho, krvavé tesáky a kly",
            swatches = listOf(0xFF231E1C, 0xFF4F443C, 0xFF9E1B1B, 0xFFFF5A1F),
            accentBorder = Color(0xFFA82424)
        ) { canvas, cx, cy, spriteSize ->
            renderer.drawProposal2Bloodfang(canvas, cx, cy, spriteSize, animTime = 0.75f)
        }
    }
}

@Preview(name = "Návrh 3 - Fenrirov potomok", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 290)
@Composable
fun WildWolfProposal3Preview() {
    val renderer = WildWolfProposalsRenderer()
    SingleProposalContainer {
        WolfPreviewCard(
            title = "3. FENRIROV POTOMOK (Shadow Mythic)",
            subtitle = "Ostnatá zježená srsť, žiariace červené oči, tieňový opar",
            swatches = listOf(0xFF11141B, 0xFF283447, 0xFF88A7CC, 0xFFFF2A14),
            accentBorder = Color(0xFFD92B1C)
        ) { canvas, cx, cy, spriteSize ->
            renderer.drawProposal3FenrirBrood(canvas, cx, cy, spriteSize, animTime = 0.75f)
        }
    }
}

@Preview(name = "Návrh 4 - Vlk z Fimbulvetru", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 290)
@Composable
fun WildWolfProposal4Preview() {
    val renderer = WildWolfProposalsRenderer()
    SingleProposalContainer {
        WolfPreviewCard(
            title = "4. VLK Z FIMBULVETRU (Frost Killer)",
            subtitle = "Vychudnutý s rebrami, mrazivý dych z papule, ľadová zrenička",
            swatches = listOf(0xFF18202A, 0xFF4C5E70, 0xFF9AB2C4, 0xFF6CF0FF),
            accentBorder = Color(0xFF56B8D6)
        ) { canvas, cx, cy, spriteSize ->
            renderer.drawProposal4Fimbulwinter(canvas, cx, cy, spriteSize, animTime = 0.75f)
        }
    }
}

@Preview(name = "Návrh 5 - Horský Warg", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 290)
@Composable
fun WildWolfProposal5Preview() {
    val renderer = WildWolfProposalsRenderer()
    SingleProposalContainer {
        WolfPreviewCard(
            title = "5. HORSKÝ WARG (Primal Dire Wolf)",
            subtitle = "Vysoké zhrbené plecia, masívna lebka, celé zuboradie a veľké pazúry",
            swatches = listOf(0xFF191614, 0xFF473E36, 0xFF706356, 0xFFFF7B00),
            accentBorder = Color(0xFFC96F24)
        ) { canvas, cx, cy, spriteSize ->
            renderer.drawProposal5PrimalWarg(canvas, cx, cy, spriteSize, animTime = 0.75f)
        }
    }
}

@Composable
private fun SingleProposalContainer(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1612))
            .padding(10.dp)
    ) {
        content()
    }
}

@Composable
private fun WolfPreviewCard(
    title: String,
    subtitle: String,
    swatches: List<Long>,
    accentBorder: Color,
    modifier: Modifier = Modifier,
    drawWolf: (Canvas, Float, Float, Float) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF16241D))
            .border(1.5.dp, accentBorder.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF101B16))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color(0xFFF0E8D5),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    color = Color(0xFF9EB0A6),
                    fontSize = 9.5.sp,
                    maxLines = 1
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                swatches.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(0.8.dp, Color(0x88FFFFFF), CircleShape)
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            ComposeCanvas(modifier = Modifier.fillMaxSize()) {
                val native = drawContext.canvas.nativeCanvas
                drawForestGroundBackdrop(native, size.width, size.height)
                val cx = size.width * 0.49f
                val cy = size.height * 0.52f
                val spriteSize = minOf(size.width * 0.48f, size.height * 0.92f)
                drawWolf(native, cx, cy, spriteSize)
            }
        }
    }
}

private fun drawForestGroundBackdrop(canvas: Canvas, width: Float, height: Float) {
    val deepPatchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#121E18")
        style = Paint.Style.FILL
    }
    val dirtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#23271F")
        style = Paint.Style.FILL
    }
    val grassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#35543C")
        style = Paint.Style.STROKE
        strokeWidth = 2.2f
        strokeCap = Paint.Cap.ROUND
    }
    canvas.drawOval(RectF(width * 0.08f, height * 0.56f, width * 0.92f, height * 0.94f), deepPatchPaint)
    canvas.drawOval(RectF(width * 0.18f, height * 0.68f, width * 0.80f, height * 0.88f), dirtPaint)

    val tuftPositions = listOf(0.14f to 0.78f, 0.25f to 0.30f, 0.78f to 0.34f, 0.86f to 0.80f, 0.40f to 0.86f)
    for ((rx, ry) in tuftPositions) {
        val gx = width * rx
        val gy = height * ry
        canvas.drawLine(gx, gy, gx - 5f, gy - 11f, grassPaint)
        canvas.drawLine(gx, gy, gx + 1f, gy - 13f, grassPaint)
        canvas.drawLine(gx, gy, gx + 6f, gy - 9f, grassPaint)
    }
}

/**
 * Renderer pre 5 vizuálnych návrhov agresívneho divokého vlka.
 */
private class WildWolfProposalsRenderer {
    private val path = Path()
    private val accent = Path()
    private val legPath = Path()
    private val shadowRect = RectF()

    private fun fillPaint(hex: String) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor(hex)
        style = Paint.Style.FILL
    }

    private fun strokePaint(hex: String) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor(hex)
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    private data class WolfStyle(
        val outline: Paint,
        val rim: Paint,
        val darkFur: Paint,
        val farFur: Paint,
        val midFur: Paint,
        val flankFur: Paint,
        val bellyFur: Paint,
        val ruffFur: Paint,
        val innerMouth: Paint,
        val gum: Paint,
        val tooth: Paint,
        val claw: Paint,
        val nose: Paint,
        val eyeIris: Paint,
        val eyeGlow: Paint?,
        val dust: Paint,
        val shadow: Paint,
        val verticalSlitPupil: Boolean = false,
        val earNotch: Boolean = false,
        val scarPaint: Paint? = null,
        val bloodPaint: Paint? = null,
        val frostBreathPaint: Paint? = null,
        val showRibs: Boolean = false,
        val hunchedWarg: Boolean = false,
        val shadowSpikes: Boolean = false,
        val salivaPaint: Paint? = null
    )

    // --- NÁVRH 1: BESNÝ LOVEC (Feral Timber Alpha) ---
    fun drawProposal1FeralAlpha(canvas: Canvas, x: Float, y: Float, spriteSize: Float, animTime: Float) {
        val style = WolfStyle(
            outline = strokePaint("#0D1014"),
            rim = strokePaint("#9AB0C4"),
            darkFur = fillPaint("#181B20"),
            farFur = fillPaint("#2A2E35"),
            midFur = fillPaint("#454B54"),
            flankFur = fillPaint("#5E6570"),
            bellyFur = fillPaint("#777E87"),
            ruffFur = fillPaint("#68707A"),
            innerMouth = fillPaint("#6B1219"),
            gum = fillPaint("#261216"),
            tooth = fillPaint("#F4F3EC"),
            claw = fillPaint("#CFC9B8"),
            nose = fillPaint("#0E1013"),
            eyeIris = fillPaint("#F5A623"),
            eyeGlow = fillPaint("#55F5A623"),
            dust = fillPaint("#488E99A6"),
            shadow = fillPaint("#7704080C"),
            salivaPaint = strokePaint("#CCEEF4F8")
        )
        drawSavageWolf(canvas, x, y, spriteSize, animTime, style)
    }

    // --- NÁVRH 2: KRVAVÝ TESÁK (Battle-Scarred Alpha) ---
    fun drawProposal2Bloodfang(canvas: Canvas, x: Float, y: Float, spriteSize: Float, animTime: Float) {
        val style = WolfStyle(
            outline = strokePaint("#100C0B"),
            rim = strokePaint("#998778"),
            darkFur = fillPaint("#201A17"),
            farFur = fillPaint("#362E29"),
            midFur = fillPaint("#52463E"),
            flankFur = fillPaint("#6E5F54"),
            bellyFur = fillPaint("#85776B"),
            ruffFur = fillPaint("#63554A"),
            innerMouth = fillPaint("#7A0D12"),
            gum = fillPaint("#2B0D0F"),
            tooth = fillPaint("#F5EFE4"),
            claw = fillPaint("#D4C5B4"),
            nose = fillPaint("#120E0D"),
            eyeIris = fillPaint("#FF5A1F"),
            eyeGlow = fillPaint("#66FF4A14"),
            dust = fillPaint("#4D877568"),
            shadow = fillPaint("#77060404"),
            earNotch = true,
            scarPaint = strokePaint("#D95353"),
            bloodPaint = fillPaint("#A81414")
        )
        drawSavageWolf(canvas, x, y, spriteSize, animTime, style)
    }

    // --- NÁVRH 3: FENRIROV POTOMOK (Mythic Shadow Wolf) ---
    fun drawProposal3FenrirBrood(canvas: Canvas, x: Float, y: Float, spriteSize: Float, animTime: Float) {
        val style = WolfStyle(
            outline = strokePaint("#07090D"),
            rim = strokePaint("#8EB4DB"),
            darkFur = fillPaint("#11141C"),
            farFur = fillPaint("#1B2230"),
            midFur = fillPaint("#273245"),
            flankFur = fillPaint("#35445C"),
            bellyFur = fillPaint("#475873"),
            ruffFur = fillPaint("#2D3A4F"),
            innerMouth = fillPaint("#9E1111"),
            gum = fillPaint("#17090B"),
            tooth = fillPaint("#F2F6FA"),
            claw = fillPaint("#B8CBE0"),
            nose = fillPaint("#090B10"),
            eyeIris = fillPaint("#FF2A14"),
            eyeGlow = fillPaint("#88FF2612"),
            dust = fillPaint("#58141924"),
            shadow = fillPaint("#8503050A"),
            shadowSpikes = true
        )
        drawSavageWolf(canvas, x, y, spriteSize, animTime, style)
    }

    // --- NÁVRH 4: VLK Z FIMBULVETRU (Frost-Bitten Starving Killer) ---
    fun drawProposal4Fimbulwinter(canvas: Canvas, x: Float, y: Float, spriteSize: Float, animTime: Float) {
        val style = WolfStyle(
            outline = strokePaint("#0D151D"),
            rim = strokePaint("#D2F1FF"),
            darkFur = fillPaint("#1A232E"),
            farFur = fillPaint("#2F3D4D"),
            midFur = fillPaint("#4C5F73"),
            flankFur = fillPaint("#70869C"),
            bellyFur = fillPaint("#9EB4C7"),
            ruffFur = fillPaint("#8BA3B8"),
            innerMouth = fillPaint("#5E1828"),
            gum = fillPaint("#221722"),
            tooth = fillPaint("#F0FAFF"),
            claw = fillPaint("#CDE6F2"),
            nose = fillPaint("#101720"),
            eyeIris = fillPaint("#6CF0FF"),
            eyeGlow = fillPaint("#666CF0FF"),
            dust = fillPaint("#52B8D8EB"),
            shadow = fillPaint("#70050A10"),
            verticalSlitPupil = true,
            frostBreathPaint = fillPaint("#60C8EEFF"),
            showRibs = true
        )
        drawSavageWolf(canvas, x, y, spriteSize, animTime, style)
    }

    // --- NÁVRH 5: HORSKÝ WARG (Primal Dire Wolf) ---
    fun drawProposal5PrimalWarg(canvas: Canvas, x: Float, y: Float, spriteSize: Float, animTime: Float) {
        val style = WolfStyle(
            outline = strokePaint("#0E0C0A"),
            rim = strokePaint("#A89A88"),
            darkFur = fillPaint("#191614"),
            farFur = fillPaint("#2F2924"),
            midFur = fillPaint("#4A4038"),
            flankFur = fillPaint("#695B4E"),
            bellyFur = fillPaint("#7D6F61"),
            ruffFur = fillPaint("#574B40"),
            innerMouth = fillPaint("#781116"),
            gum = fillPaint("#240E10"),
            tooth = fillPaint("#F2EBD9"),
            claw = fillPaint("#DDD4BE"),
            nose = fillPaint("#110E0C"),
            eyeIris = fillPaint("#FF8C14"),
            eyeGlow = fillPaint("#66FF7B00"),
            dust = fillPaint("#508A7C6A"),
            shadow = fillPaint("#7D050504"),
            hunchedWarg = true
        )
        drawSavageWolf(canvas, x, y, spriteSize, animTime, style)
    }

    /**
     * Spoločná geometria divokého agresívneho vlka prispôsobená pre každý z 5 návrhov:
     * - znížená hlava v línii s chrbticou (predátorský postoj, nie psí postoj)
     * - dozadu sklopené uši
     * - zubatá naježená srsť na kohútiku a chrbte
     * - doširoka otvorená vrčiaca papuľa s hornými aj spodnými tesákmi
     * - ostré viditeľné pazúry a agresívny natiahnutý cval
     */
    private fun drawSavageWolf(
        canvas: Canvas,
        x: Float,
        y: Float,
        spriteSize: Float,
        animTime: Float,
        s: WolfStyle
    ) {
        val u = (spriteSize * 1.18f) / 100f
        val p = animTime
        val strideSin = sin(p.toDouble()).toFloat()
        val strideCos = cos(p.toDouble()).toFloat()

        val bodyBobY = -strideSin * 3.4f * u
        val bodyPitchDeg = strideCos * 5.0f + (if (s.hunchedWarg) 2.5f else 1.5f)
        val tailSway = sin((p - 1.1f).toDouble()).toFloat() * 4.2f * u

        s.outline.strokeWidth = 1.45f * u
        s.rim.strokeWidth = (if (s.shadowSpikes) 1.65f else 1.35f) * u

        canvas.save()
        canvas.translate(x, y)

        // 0. Tieň pod vlkom
        val shadowScale = 1f + 0.11f * abs(strideSin)
        shadowRect.set(-39f * u * shadowScale, 25.5f * u, 39f * u * shadowScale, 33.5f * u)
        canvas.drawOval(shadowRect, s.shadow)

        // Prach / tieňový opar od zadných labiek
        val dust1X = -38f * u
        val dust1Y = 26.5f * u
        canvas.drawCircle(dust1X, dust1Y, 4.2f * u, s.dust)
        canvas.drawCircle(-46f * u, 23.0f * u, 3.0f * u, s.dust)
        canvas.drawCircle(-26f * u, 28.0f * u, 2.5f * u, s.dust)

        canvas.save()
        canvas.translate(0f, bodyBobY)
        canvas.rotate(bodyPitchDeg)

        // 1. Vzdialenejšie končatiny (v tieni)
        drawHindLeg(
            canvas, u,
            hipX = -22.5f * u,
            hipY = (if (s.hunchedWarg) 4.0f else 1.5f) * u,
            phase = p + 0.55f,
            upperPaint = s.farFur,
            lowerPaint = s.darkFur,
            s = s
        )
        drawFrontLeg(
            canvas, u,
            shoulderX = 18.5f * u,
            shoulderY = (if (s.hunchedWarg) 1.5f else 3.0f) * u,
            phase = p + 3.14159f + 0.50f,
            upperPaint = s.farFur,
            lowerPaint = s.darkFur,
            s = s
        )

        // 2. Strapatý, nízko natiahnutý zježený chvost (agresívny zubatý tvar)
        val tailLen = if (s.hunchedWarg) -49f else -56f
        path.reset()
        path.moveTo(-25f * u, -4.5f * u)
        path.lineTo(-34f * u, -5.5f * u + tailSway * 0.3f)
        path.lineTo(-38f * u, -2.5f * u + tailSway * 0.5f)
        path.lineTo(-47f * u, -4.2f * u + tailSway * 0.85f)
        path.lineTo(tailLen * u, 2.5f * u + tailSway * 1.25f)
        path.lineTo((tailLen + 6f) * u, 6.2f * u + tailSway * 1.1f)
        path.lineTo(-44f * u, 8.8f * u + tailSway * 0.85f)
        path.lineTo(-39f * u, 5.5f * u + tailSway * 0.6f)
        path.lineTo(-33f * u, 8.2f * u + tailSway * 0.4f)
        path.lineTo(-26f * u, 3.0f * u)
        path.close()
        canvas.drawPath(path, s.midFur)

        // Tmavá horná hrana chvosta a ostrá čierna špička
        accent.reset()
        accent.moveTo(-25f * u, -4.5f * u)
        accent.lineTo(-34f * u, -5.5f * u + tailSway * 0.3f)
        accent.lineTo(-38f * u, -2.5f * u + tailSway * 0.5f)
        accent.lineTo(-47f * u, -4.2f * u + tailSway * 0.85f)
        accent.lineTo(tailLen * u, 2.5f * u + tailSway * 1.25f)
        accent.lineTo((tailLen + 9f) * u, 5.8f * u + tailSway * 1.0f)
        accent.lineTo(-42f * u, 2.2f * u + tailSway * 0.65f)
        accent.lineTo(-26f * u, -0.5f * u)
        accent.close()
        canvas.drawPath(accent, s.darkFur)
        canvas.drawPath(path, s.outline)

        // 3. Trup divokého predátora (vysoké svalnaté plecia, hlboký hrudník, ostro vtiahnuté slabiny)
        val shoulderTopY = if (s.hunchedWarg) -21.5f else -15.5f
        val hipTopY = if (s.hunchedWarg) -7.5f else -10.0f
        val bellyTuckY = if (s.showRibs) 0.5f else 3.2f
        val chestBottomY = if (s.hunchedWarg) 13.0f else 10.5f

        path.reset()
        // Zubatá naježená línia od pliec k bedrám (hackles)
        path.moveTo(21f * u, (shoulderTopY + 2.5f) * u)
        path.lineTo(14f * u, shoulderTopY * u)
        path.lineTo(10f * u, (shoulderTopY + 3.8f) * u)
        path.lineTo(4f * u, (shoulderTopY + 0.8f) * u)
        path.lineTo(0f * u, (shoulderTopY + 5.2f) * u)
        path.lineTo(-7f * u, (hipTopY - 2.6f) * u)
        path.lineTo(-11f * u, (hipTopY + 1.0f) * u)
        path.lineTo(-19f * u, hipTopY * u)
        path.lineTo(-27.5f * u, -4.5f * u)
        // Zadné bedrá a ostro vtiahnuté brucho (gaunt predator waist)
        path.lineTo(-29.0f * u, 3.5f * u)
        path.lineTo(-22.0f * u, 7.2f * u)
        path.lineTo(-12.5f * u, bellyTuckY * u)
        path.lineTo(-3.5f * u, (bellyTuckY + 2.2f) * u)
        // Hlboký svalnatý hrudník
        path.lineTo(7.5f * u, chestBottomY * u)
        path.lineTo(19.5f * u, (chestBottomY - 1.5f) * u)
        path.lineTo(26.5f * u, 2.5f * u)
        path.lineTo(25.0f * u, -8.5f * u)
        path.close()
        canvas.drawPath(path, s.midFur)

        // Bočná rovina srsti (osvetlené rebrá / bok)
        accent.reset()
        accent.moveTo(15f * u, (shoulderTopY + 7.5f) * u)
        accent.lineTo(-22f * u, (hipTopY + 4.5f) * u)
        accent.lineTo(-24f * u, 3.5f * u)
        accent.lineTo(-12f * u, bellyTuckY * u)
        accent.lineTo(12f * u, (chestBottomY - 3.5f) * u)
        accent.close()
        canvas.drawPath(accent, s.flankFur)

        // Spodná línia brucha (tlmená, nie biela „psie“ fľaky)
        accent.reset()
        accent.moveTo(-19f * u, 5.2f * u)
        accent.lineTo(-12f * u, bellyTuckY * u)
        accent.lineTo(7.5f * u, (chestBottomY - 3.2f) * u)
        accent.lineTo(20f * u, (chestBottomY - 3.8f) * u)
        accent.lineTo(19.5f * u, (chestBottomY - 1.5f) * u)
        accent.lineTo(7.5f * u, chestBottomY * u)
        accent.lineTo(-3.5f * u, (bellyTuckY + 2.2f) * u)
        accent.lineTo(-12.5f * u, bellyTuckY * u)
        accent.close()
        canvas.drawPath(accent, s.bellyFur)

        // Vychudnuté rebrá pre Návrh 4 (Vlk z Fimbulvetru)
        if (s.showRibs) {
            val ribPaint = strokePaint("#2A3642").apply { strokeWidth = 1.65f * u }
            for (i in 0..3) {
                val rx = (2f - i * 4.8f) * u
                canvas.drawLine(rx, -4.5f * u, rx - 1.8f * u, 2.2f * u, ribPaint)
            }
        }

        // Tmavý zježený chrbtový pruh / sedlo
        accent.reset()
        accent.moveTo(21f * u, (shoulderTopY + 2.5f) * u)
        accent.lineTo(14f * u, shoulderTopY * u)
        accent.lineTo(10f * u, (shoulderTopY + 3.8f) * u)
        accent.lineTo(4f * u, (shoulderTopY + 0.8f) * u)
        accent.lineTo(0f * u, (shoulderTopY + 5.2f) * u)
        accent.lineTo(-7f * u, (hipTopY - 2.6f) * u)
        accent.lineTo(-11f * u, (hipTopY + 1.0f) * u)
        accent.lineTo(-19f * u, hipTopY * u)
        accent.lineTo(-27.0f * u, -4.5f * u)
        accent.lineTo(-18f * u, -3.0f * u)
        accent.lineTo(-8f * u, -5.5f * u)
        accent.lineTo(2f * u, -3.5f * u)
        accent.lineTo(14f * u, (shoulderTopY + 8.5f) * u)
        accent.close()
        canvas.drawPath(accent, s.darkFur)

        // Obrys trupu + ostrý mesačný rim-light na naježenom chrbte
        canvas.drawPath(path, s.outline)
        accent.reset()
        accent.moveTo(19f * u, (shoulderTopY + 1.8f) * u)
        accent.lineTo(14f * u, shoulderTopY * u)
        accent.lineTo(10f * u, (shoulderTopY + 3.6f) * u)
        accent.lineTo(4f * u, (shoulderTopY + 0.8f) * u)
        accent.lineTo(0f * u, (shoulderTopY + 5.0f) * u)
        accent.lineTo(-7f * u, (hipTopY - 2.6f) * u)
        accent.lineTo(-19f * u, hipTopY * u)
        canvas.drawPath(accent, s.rim)

        // 4. Bližšie končatiny (svalnaté, ostré lakte + dlhé pazúry)
        drawHindLeg(
            canvas, u,
            hipX = -24.5f * u,
            hipY = (if (s.hunchedWarg) 4.5f else 2.0f) * u,
            phase = p,
            upperPaint = s.midFur,
            lowerPaint = s.flankFur,
            s = s
        )
        drawFrontLeg(
            canvas, u,
            shoulderX = 14.0f * u,
            shoulderY = (if (s.hunchedWarg) 2.5f else 4.0f) * u,
            phase = p + 3.14159f,
            upperPaint = s.flankFur,
            lowerPaint = s.bellyFur,
            s = s
        )

        // 5. Agresívna naježená šijová hriva (ostré ostne smerujúce dozadu)
        val ruffTopY = if (s.hunchedWarg) -21.0f else -15.0f
        val spikeScale = if (s.shadowSpikes) 1.30f else 1.0f
        path.reset()
        path.moveTo(13f * u, (ruffTopY + 1.0f) * u)
        path.lineTo(24f * u, (ruffTopY + 4.5f) * u)
        path.lineTo(29f * u, -2.5f * u)
        path.lineTo(24.5f * u, 7.5f * u)
        path.lineTo(15.5f * u, 13.0f * u)
        path.lineTo(17.5f * u, 7.5f * u)
        path.lineTo((11.0f - 2.5f * spikeScale) * u, 9.5f * u)
        path.lineTo(14.5f * u, 3.0f * u)
        path.lineTo((8.0f - 3.0f * spikeScale) * u, 1.8f * u)
        path.lineTo(13.0f * u, -4.0f * u)
        path.lineTo((7.5f - 3.5f * spikeScale) * u, -8.5f * u)
        path.lineTo(13.5f * u, -10.0f * u)
        path.close()
        canvas.drawPath(path, s.ruffFur)

        // Tmavé zježené pruhy hrivy
        accent.reset()
        accent.moveTo(13f * u, (ruffTopY + 1.0f) * u)
        accent.lineTo(24f * u, (ruffTopY + 4.5f) * u)
        accent.lineTo(23f * u, -5.0f * u)
        accent.lineTo(14.5f * u, -6.5f * u)
        accent.lineTo((8.5f - 3.0f * spikeScale) * u, -8.5f * u)
        accent.close()
        canvas.drawPath(accent, s.darkFur)
        canvas.drawPath(path, s.outline)

        // 6. DIVOKÁ AGRESÍVNA HLAVA (nízko vysunutá vpred, plochá vlčia lebka, sklopené uši, otvorená tlama)
        canvas.save()
        val headX = if (s.hunchedWarg) 25.0f * u else 25.5f * u
        val headY = if (s.hunchedWarg) -5.5f * u else -6.5f * u
        val headScale = if (s.hunchedWarg) 1.12f else 1.0f
        canvas.translate(headX, headY)
        canvas.scale(headScale, headScale)
        canvas.rotate(4.0f) // mierny agresívny predklon k obeti

        // Mrazivý dych vychádzajúci z papule (Návrh 4)
        s.frostBreathPaint?.let { breath ->
            canvas.drawCircle(29.5f * u, 3.5f * u, 3.8f * u, breath)
            canvas.drawCircle(35.0f * u, 1.5f * u, 5.2f * u, breath)
            canvas.drawCircle(41.0f * u, -1.5f * u, 4.0f * u, breath)
        }

        // Vzdialenejšie ucho (sklopené šikmo dozadu — agresia!)
        path.reset()
        path.moveTo(3.5f * u, -7.2f * u)
        path.lineTo(-4.0f * u, -16.8f * u)
        path.lineTo(9.2f * u, -8.5f * u)
        path.close()
        canvas.drawPath(path, s.darkFur)
        canvas.drawPath(path, s.outline)

        // Vnútro rozďavenej papule (tmavý hltan / krvavé vnútro)
        path.reset()
        path.moveTo(8.5f * u, 1.0f * u)
        path.lineTo(26.5f * u, 0.8f * u)
        path.lineTo(24.0f * u, 11.2f * u)
        path.lineTo(10.0f * u, 9.2f * u)
        path.close()
        canvas.drawPath(path, s.innerMouth)

        // Spodná čeľusť (široko otvorená na hryzenie)
        path.reset()
        path.moveTo(8.5f * u, 4.5f * u)
        path.lineTo(24.8f * u, 10.0f * u)
        path.lineTo(23.2f * u, 13.0f * u)
        path.lineTo(13.5f * u, 12.2f * u)
        path.lineTo(5.0f * u, 9.5f * u)
        path.close()
        canvas.drawPath(path, s.midFur)
        canvas.drawPath(path, s.outline)

        // Spodné ostré tesáky a zuby (trčia nahor z dolnej čeľuste)
        drawFang(canvas, 21.8f * u, 9.2f * u, 24.4f * u, 10.0f * u, 23.6f * u, 4.2f * u, s.tooth, s.outline)
        drawFang(canvas, 17.5f * u, 7.6f * u, 19.8f * u, 8.5f * u, 19.0f * u, 5.2f * u, s.tooth, s.outline)
        drawFang(canvas, 13.8f * u, 6.2f * u, 15.8f * u, 7.0f * u, 15.2f * u, 4.5f * u, s.tooth, s.outline)

        // Horná lebka + dlhý plochý vlčí ňufák + zježené lícne chumáče
        val snoutLen = if (s.showRibs) 30.5f else 28.5f
        path.reset()
        path.moveTo(-3.5f * u, -4.5f * u)
        path.lineTo(4.5f * u, -9.8f * u)         // zadné temeno
        path.lineTo(13.5f * u, -8.2f * u)        // ťažké zamračené čelo (takmer plochý prechod)
        path.lineTo(snoutLen * u, -3.2f * u)     // dlhý rovný vlčí chrbát nosa
        path.lineTo((snoutLen + 1.5f) * u, -0.5f * u)
        path.lineTo((snoutLen - 1.5f) * u, 2.2f * u)
        // Zvlnený vyhrnutý horný pysk (snarl)
        path.lineTo(22.5f * u, 1.0f * u)
        path.lineTo(18.0f * u, 2.4f * u)
        path.lineTo(12.5f * u, 1.2f * u)
        path.lineTo(8.5f * u, 4.8f * u)
        // Zježený zubatý lícny golier (cheek ruff)
        path.lineTo(2.5f * u, 10.2f * u)
        path.lineTo(4.0f * u, 6.2f * u)
        path.lineTo(-2.5f * u, 7.8f * u)
        path.lineTo(0.2f * u, 3.2f * u)
        path.lineTo(-5.2f * u, 2.0f * u)
        path.close()
        canvas.drawPath(path, s.midFur)

        // Tmavé čelo, zamračený nadočnicový oblúk a temeno
        accent.reset()
        accent.moveTo(-3.5f * u, -4.5f * u)
        accent.lineTo(4.5f * u, -9.8f * u)
        accent.lineTo(13.5f * u, -8.2f * u)
        accent.lineTo(snoutLen * u, -3.2f * u)
        accent.lineTo(22.0f * u, -2.5f * u)
        accent.lineTo(15.5f * u, -4.2f * u)
        accent.lineTo(7.5f * u, -2.8f * u)
        accent.lineTo(-1.0f * u, -1.0f * u)
        accent.close()
        canvas.drawPath(accent, s.darkFur)

        // Svetlejšia zježená lícna hrana (tlmená, drsná)
        accent.reset()
        accent.moveTo(0.5f * u, 2.0f * u)
        accent.lineTo(9.5f * u, 1.5f * u)
        accent.lineTo(8.5f * u, 4.8f * u)
        accent.lineTo(2.5f * u, 10.2f * u)
        accent.lineTo(4.0f * u, 6.2f * u)
        accent.lineTo(-2.5f * u, 7.8f * u)
        accent.close()
        canvas.drawPath(accent, s.flankFur)

        // Krvavé fŕkance na pysku (Návrh 2)
        s.bloodPaint?.let { blood ->
            accent.reset()
            accent.moveTo(20.5f * u, 0.2f * u)
            accent.lineTo((snoutLen - 2.0f) * u, 1.6f * u)
            accent.lineTo(24.0f * u, 2.2f * u)
            accent.lineTo(19.0f * u, 2.2f * u)
            accent.close()
            canvas.drawPath(accent, blood)
            canvas.drawCircle(24.5f * u, 12.0f * u, 1.6f * u, blood)
        }

        // Obrys hornej hlavy + rim-light na čele a nose
        canvas.drawPath(path, s.outline)
        accent.reset()
        accent.moveTo(4.5f * u, -9.8f * u)
        accent.lineTo(13.5f * u, -8.2f * u)
        accent.lineTo((snoutLen - 1.0f) * u, -3.3f * u)
        canvas.drawPath(accent, s.rim)

        // Tmavé horné ďasno + vrásky vrčania na ňufáku
        accent.reset()
        accent.moveTo(13.0f * u, 0.9f * u)
        accent.lineTo(26.5f * u, 1.0f * u)
        accent.lineTo(25.5f * u, 2.4f * u)
        accent.lineTo(12.5f * u, 2.2f * u)
        accent.close()
        canvas.drawPath(accent, s.gum)

        // Vrásky hnevu na ňufáku
        val wrinklePaint = strokePaint("#0D1014").apply { strokeWidth = 1.1f * u }
        canvas.drawLine(17.5f * u, -3.8f * u, 21.0f * u, -2.0f * u, wrinklePaint)
        canvas.drawLine(20.5f * u, -3.2f * u, 23.5f * u, -1.6f * u, wrinklePaint)

        // Horné ostré tesáky (dlhý špicatý očný zub + rad bočných zubov)
        drawFang(canvas, 23.8f * u, 1.8f * u, 26.6f * u, 1.9f * u, 25.0f * u, 8.2f * u, s.tooth, s.outline)
        drawFang(canvas, 19.8f * u, 1.9f * u, 22.0f * u, 1.8f * u, 20.9f * u, 5.4f * u, s.tooth, s.outline)
        drawFang(canvas, 16.0f * u, 1.8f * u, 18.2f * u, 1.9f * u, 17.0f * u, 4.9f * u, s.tooth, s.outline)
        drawFang(canvas, 12.8f * u, 1.8f * u, 14.8f * u, 1.8f * u, 13.8f * u, 4.4f * u, s.tooth, s.outline)

        // Krvavá špička tesáka (Návrh 2)
        s.bloodPaint?.let { blood ->
            accent.reset()
            accent.moveTo(24.4f * u, 5.4f * u)
            accent.lineTo(25.6f * u, 5.4f * u)
            accent.lineTo(25.0f * u, 8.2f * u)
            accent.close()
            canvas.drawPath(accent, blood)
        }

        // Vlákno slín medzi zubami (Návrh 1)
        s.salivaPaint?.let { saliva ->
            saliva.strokeWidth = 0.9f * u
            canvas.drawLine(21.2f * u, 4.8f * u, 20.5f * u, 8.4f * u, saliva)
            canvas.drawLine(16.8f * u, 4.2f * u, 16.2f * u, 7.2f * u, saliva)
        }

        // Čierny ostrý nos
        accent.reset()
        accent.moveTo((snoutLen - 2.2f) * u, -3.5f * u)
        accent.lineTo((snoutLen + 1.8f) * u, -0.8f * u)
        accent.lineTo((snoutLen - 0.8f) * u, 1.6f * u)
        accent.lineTo((snoutLen - 2.8f) * u, -0.6f * u)
        accent.close()
        canvas.drawPath(accent, s.nose)

        // Bližšie ucho (sklopené agresívne dozadu, pre Návrh 2 s bojovým zásekom)
        path.reset()
        path.moveTo(-1.5f * u, -6.5f * u)
        if (s.earNotch) {
            path.lineTo(-9.8f * u, -16.2f * u)
            path.lineTo(-2.5f * u, -13.2f * u)
            path.lineTo(-4.0f * u, -10.8f * u) // ostrý bojový zásek v uchu
            path.lineTo(0.8f * u, -11.4f * u)
            path.lineTo(5.8f * u, -8.5f * u)
        } else {
            val earTipX = if (s.hunchedWarg) -7.2f else -10.5f
            val earTipY = if (s.hunchedWarg) -14.2f else -16.8f
            path.lineTo(earTipX * u, earTipY * u)
            path.lineTo(6.2f * u, -8.5f * u)
        }
        path.close()
        canvas.drawPath(path, s.farFur)

        accent.reset()
        accent.moveTo(-0.5f * u, -7.8f * u)
        accent.lineTo(-7.2f * u, -14.2f * u)
        accent.lineTo(3.5f * u, -8.8f * u)
        accent.close()
        canvas.drawPath(accent, s.darkFur) // tmavé divoké vnútro ucha (žiadna ružová)
        canvas.drawPath(path, s.outline)

        // ÚZKE ŠIKMÉ PREDÁTORSKÉ OKO pod zamračeným čelom
        s.eyeGlow?.let { glow ->
            canvas.drawCircle(13.0f * u, -4.6f * u, (if (s.shadowSpikes) 4.4f else 2.8f) * u, glow)
            if (s.shadowSpikes) {
                // Krátka ohnivá stopa svetla za okom pri behu (Návrh 3)
                accent.reset()
                accent.moveTo(11.5f * u, -5.2f * u)
                accent.lineTo(2.5f * u, -7.2f * u)
                accent.lineTo(10.5f * u, -3.8f * u)
                accent.close()
                canvas.drawPath(accent, glow)
            }
        }

        // Čierna očná jamka (šikmá mračiaca sa štrbina)
        accent.reset()
        accent.moveTo(9.2f * u, -6.2f * u)
        accent.lineTo(16.6f * u, -3.4f * u)
        accent.lineTo(14.8f * u, -2.0f * u)
        accent.lineTo(10.0f * u, -3.8f * u)
        accent.close()
        canvas.drawPath(accent, s.nose)

        // Žiariaca úzka dúhovka (bez roztomilej bielej bodky)
        accent.reset()
        accent.moveTo(10.6f * u, -5.4f * u)
        accent.lineTo(15.4f * u, -3.6f * u)
        accent.lineTo(14.2f * u, -2.7f * u)
        accent.lineTo(11.0f * u, -4.0f * u)
        accent.close()
        canvas.drawPath(accent, s.eyeIris)

        // Predátorská zrenička
        if (s.verticalSlitPupil) {
            canvas.drawLine(13.1f * u, -5.0f * u, 12.9f * u, -2.8f * u, s.outline)
        } else {
            canvas.drawCircle(13.2f * u, -4.0f * u, 0.72f * u, s.nose)
        }

        // Bojová jazva cez oko a ňufák (Návrh 2)
        s.scarPaint?.let { scar ->
            scar.strokeWidth = 1.45f * u
            canvas.drawLine(10.5f * u, -7.8f * u, 15.8f * u, -0.2f * u, scar)
            scar.strokeWidth = 0.95f * u
            canvas.drawLine(12.2f * u, -7.2f * u, 14.5f * u, -4.2f * u, scar)
        }

        canvas.restore() // koniec hlavy
        canvas.restore() // koniec tela
        canvas.restore() // koniec transformácie
    }

    private fun drawFang(
        canvas: Canvas,
        x1: Float, y1: Float,
        x2: Float, y2: Float,
        tipX: Float, tipY: Float,
        fill: Paint,
        outline: Paint
    ) {
        accent.reset()
        accent.moveTo(x1, y1)
        accent.lineTo(x2, y2)
        accent.lineTo(tipX, tipY)
        accent.close()
        canvas.drawPath(accent, fill)
        canvas.drawPath(accent, outline)
    }

    private fun drawFrontLeg(
        canvas: Canvas,
        u: Float,
        shoulderX: Float,
        shoulderY: Float,
        phase: Float,
        upperPaint: Paint,
        lowerPaint: Paint,
        s: WolfStyle
    ) {
        val reach = sin(phase.toDouble()).toFloat()
        val tuck = maxOf(0f, cos(phase.toDouble()).toFloat())
        val thick = if (s.hunchedWarg) 1.18f else if (s.showRibs) 0.86f else 1.0f

        val elbowX = shoulderX - 3.6f * u + reach * 7.8f * u
        val elbowY = shoulderY + 10.5f * u - tuck * 2.8f * u
        val wristX = elbowX + 2.2f * u + reach * 12.2f * u - tuck * 5.0f * u
        val wristY = elbowY + 11.2f * u - tuck * 5.6f * u
        val pawX = wristX + 4.0f * u + reach * 2.5f * u
        val pawY = wristY + 2.8f * u

        // Horná svalnatá časť s ostrým lakťovým chumáčom srsti
        legPath.reset()
        legPath.moveTo(shoulderX - 5.4f * thick * u, shoulderY - 2.0f * u)
        legPath.lineTo(shoulderX + 5.2f * thick * u, shoulderY - 1.5f * u)
        legPath.lineTo(elbowX + 3.0f * thick * u, elbowY)
        legPath.lineTo(elbowX - 5.2f * u, elbowY + 1.4f * u) // zježený lakeť
        legPath.lineTo(elbowX - 2.8f * thick * u, elbowY - 0.5f * u)
        legPath.close()
        canvas.drawPath(legPath, upperPaint)
        canvas.drawPath(legPath, s.outline)

        // Predkolenie a laby
        legPath.reset()
        legPath.moveTo(elbowX - 2.6f * thick * u, elbowY - 1.0f * u)
        legPath.lineTo(elbowX + 2.6f * thick * u, elbowY - 1.0f * u)
        legPath.lineTo(wristX + 2.0f * thick * u, wristY)
        legPath.lineTo(pawX + 2.8f * thick * u, pawY)
        legPath.lineTo(wristX - 2.2f * thick * u, pawY + 1.0f * u)
        legPath.lineTo(wristX - 2.0f * thick * u, wristY)
        legPath.close()
        canvas.drawPath(legPath, lowerPaint)
        canvas.drawPath(legPath, s.outline)

        // Tmavá laba + 3 ostré viditeľné pazúry
        canvas.drawCircle(pawX + 0.6f * u, pawY + 0.3f * u, 2.3f * thick * u, s.darkFur)
        drawClaws(canvas, pawX + 2.2f * u, pawY + 0.2f * u, u * thick, s)
    }

    private fun drawHindLeg(
        canvas: Canvas,
        u: Float,
        hipX: Float,
        hipY: Float,
        phase: Float,
        upperPaint: Paint,
        lowerPaint: Paint,
        s: WolfStyle
    ) {
        val reach = sin(phase.toDouble()).toFloat()
        val tuck = maxOf(0f, cos(phase.toDouble()).toFloat())
        val thick = if (s.hunchedWarg) 1.12f else if (s.showRibs) 0.85f else 1.0f

        val kneeX = hipX + 4.8f * u + reach * 8.5f * u
        val kneeY = hipY + 8.5f * u - tuck * 3.0f * u
        val hockX = kneeX - 9.0f * u + reach * 4.8f * u
        val hockY = kneeY + 8.2f * u - tuck * 3.8f * u
        val pawX = hockX + 4.2f * u + reach * 8.0f * u
        val pawY = hockY + 9.8f * u - tuck * 2.8f * u

        // Silné uhlovité stehno s ostrým pätovým chumáčom
        legPath.reset()
        legPath.moveTo(hipX - 6.4f * thick * u, hipY - 3.5f * u)
        legPath.lineTo(hipX + 5.8f * thick * u, hipY - 1.5f * u)
        legPath.lineTo(kneeX + 3.4f * thick * u, kneeY + 0.5f * u)
        legPath.lineTo(hockX + 2.4f * thick * u, hockY + 0.5f * u)
        legPath.lineTo(hockX - 4.8f * u, hockY - 0.8f * u) // ostrý pätový hrot srsti
        legPath.lineTo(hipX - 7.5f * thick * u, hipY + 5.5f * u)
        legPath.close()
        canvas.drawPath(legPath, upperPaint)
        canvas.drawPath(legPath, s.outline)

        // Spodná noha a laba
        legPath.reset()
        legPath.moveTo(hockX - 2.1f * thick * u, hockY - 1.0f * u)
        legPath.lineTo(hockX + 2.2f * thick * u, hockY - 0.6f * u)
        legPath.lineTo(pawX + 2.8f * thick * u, pawY)
        legPath.lineTo(pawX - 3.2f * thick * u, pawY + 1.0f * u)
        legPath.close()
        canvas.drawPath(legPath, lowerPaint)
        canvas.drawPath(legPath, s.outline)

        // Pazúry
        drawClaws(canvas, pawX + 2.0f * u, pawY + 0.3f * u, u * thick, s)
    }

    private fun drawClaws(canvas: Canvas, x: Float, y: Float, u: Float, s: WolfStyle) {
        val clawLen = if (s.hunchedWarg) 3.8f else 3.0f
        for (i in 0..2) {
            val ox = x + (i - 1) * 1.1f * u
            val oy = y + (i - 1) * 0.7f * u
            accent.reset()
            accent.moveTo(ox, oy - 0.7f * u)
            accent.lineTo(ox + clawLen * u, oy + 1.2f * u)
            accent.lineTo(ox - 0.4f * u, oy + 0.9f * u)
            accent.close()
            canvas.drawPath(accent, s.claw)
            canvas.drawPath(accent, s.outline)
        }
        // Krvavé stopy na labách (Návrh 2)
        s.bloodPaint?.let { blood ->
            canvas.drawCircle(x + 1.2f * u, y + 0.6f * u, 1.3f * u, blood)
        }
    }
}
