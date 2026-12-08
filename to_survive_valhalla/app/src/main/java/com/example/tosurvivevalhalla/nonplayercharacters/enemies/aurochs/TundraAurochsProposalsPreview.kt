package com.example.tosurvivevalhalla.nonplayercharacters.enemies.aurochs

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
 * Vizuálne návrhy pre nepriateľa Praveký Zubor (Tundra Aurochs):
 * - 6 návrhov pre bežného nepriateľa
 * - 6 návrhov pre bossa vychádzajúceho z pravekého zubra
 *
 * Všetky návrhy sa vykresľujú procedurálne v 2D cel-shaded štýle hry na tmavom severskom pozadí (#16241D).
 */

@Preview(
    name = "Praveký Zubor - Prehľad 6 bežných návrhov",
    showBackground = true,
    backgroundColor = 0xFF0E1612,
    widthDp = 860,
    heightDp = 790
)
@Composable
fun TundraAurochsRegularAllPreview() {
    val renderer = TundraAurochsProposalsRenderer()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1612))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "PRAVEKÝ ZUBOR (BEŽNÝ NEPRIATEĽ) — 6 VIZUÁLNYCH NÁVRHOV",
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
            AurochsPreviewCard(
                title = "1. TUNDROVÝ ZUBOR (Tundra Aurochs)",
                subtitle = "Klasický praveký zubor, tmavá hriva, mohutný hrb, slonovinové rohy a para",
                swatches = listOf(0xFF171210, 0xFF3E2B22, 0xFF7C5840, 0xFFE5D8C0, 0xFFF59E0B),
                accentBorder = Color(0xFFD99426),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, AurochsRegularVariant.TUNDRA_CLASSIC)
            }

            AurochsPreviewCard(
                title = "2. HORSKÝ ZÚRIVEC (Ironhorn Charger)",
                subtitle = "Nízky baranidlový postoj, dlhé dopredu zahnuté železné rohy, prúd pary",
                swatches = listOf(0xFF15171A, 0xFF363C44, 0xFF66707D, 0xFFB8C1CC, 0xFFFF5A1F),
                accentBorder = Color(0xFF94A3B8),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, AurochsRegularVariant.IRONHORN_CHARGER)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AurochsPreviewCard(
                title = "3. MRAZIVÝ ZUBOR (Fimbulvetr Frost-Bull)",
                subtitle = "Zasnežený hrb, ľadové kryštálové rohy, mrazivý dych a azúrové oko",
                swatches = listOf(0xFF141F2B, 0xFF3A556E, 0xFF8DB3CC, 0xFFD8F3FF, 0xFF38BDF8),
                accentBorder = Color(0xFF38BDF8),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, AurochsRegularVariant.FROST_BULL)
            }

            AurochsPreviewCard(
                title = "4. LESNÝ MACHOVÝ ZUBOR (Ancient Mossback)",
                subtitle = "Hustý mach na hrbe, vetvičky na zvetraných rohoch, smaragdovo-zlaté oko",
                swatches = listOf(0xFF1A1914, 0xFF3D3A2A, 0xFF5B6E3A, 0xFFBFA984, 0xFFA3E635),
                accentBorder = Color(0xFF84CC16),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, AurochsRegularVariant.MOSSBACK)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AurochsPreviewCard(
                title = "5. KRVAVÝ ROH (Bloodhorn Ravager)",
                subtitle = "Zjazvený bok, natrhnuté ucho, zakrvavené hroty rohov, žeravé červené oko",
                swatches = listOf(0xFF1A1211, 0xFF4A2B24, 0xFF755244, 0xFFA81414, 0xFFFF3B1F),
                accentBorder = Color(0xFFC81E1E),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, AurochsRegularVariant.BLOODHORN)
            }

            AurochsPreviewCard(
                title = "6. POPOLAVÝ STÁDOVÝ BÝK (Ashen Steppe Bull)",
                subtitle = "Svižnejšia štíhlejšia silueta, lýrovité rohy, hustý prach od kopýt",
                swatches = listOf(0xFF1D1B1A, 0xFF4E4844, 0xFF8A8076, 0xFFD6CBBF, 0xFFFACC15),
                accentBorder = Color(0xFFC2A878),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, AurochsRegularVariant.ASHEN_STEPPE)
            }
        }
    }
}

@Preview(
    name = "Boss Praveký Zubor - Prehľad 6 boss návrhov",
    showBackground = true,
    backgroundColor = 0xFF0E1612,
    widthDp = 860,
    heightDp = 790
)
@Composable
fun TundraAurochsBossAllPreview() {
    val renderer = TundraAurochsProposalsRenderer()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1612))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "BOSS PRAVEKÝ ZUBOR — 6 VIZUÁLNYCH NÁVRHOV BOSSA",
            color = Color(0xFFF3D27A),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AurochsPreviewCard(
                title = "B1. KRÁĽ TUNDRY (Jötunn Aurochs King)",
                subtitle = "Obrovský dvojhrbý alfa býk, zlaté kruhy a reťaze na korunných rohoch",
                swatches = listOf(0xFF14100E, 0xFF3B281E, 0xFFB4843E, 0xFFEFE3CC, 0xFFF59E0B),
                accentBorder = Color(0xFFEAB308),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, AurochsBossVariant.TUNDRA_KING)
            }

            AurochsPreviewCard(
                title = "B2. ŽELEZNÉ BARANIDLO (Ironclad War-Bull)",
                subtitle = "Nýtovaný čelný štít, okované rohy s hrotmi, zabodnuté vikingské šípy",
                swatches = listOf(0xFF16181D, 0xFF3C424D, 0xFF7C8594, 0xFFC2410C, 0xFFFF6B1A),
                accentBorder = Color(0xFFEA580C),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, AurochsBossVariant.IRONCLAD_WARBULL)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AurochsPreviewCard(
                title = "B3. RUNOVÝ KOLOS (Seidr Runebull)",
                subtitle = "Žiariace modro-fialové runy v srsti a rohoch, elektrické oblúky a aura",
                swatches = listOf(0xFF111420, 0xFF26304A, 0xFF4F6594, 0xFF38BDF8, 0xFFA855F7),
                accentBorder = Color(0xFFA855F7),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, AurochsBossVariant.SEIDR_RUNEBULL)
            }

            AurochsPreviewCard(
                title = "B4. SOPEČNÝ BÝK (Muspel Magma Bull)",
                subtitle = "Obsidiánová koža s lávovými puklinami, rozžeravené rohy a žeravé uhlíky",
                swatches = listOf(0xFF140D0B, 0xFF3A1912, 0xFFC2270F, 0xFFFF6A14, 0xFFFFE066),
                accentBorder = Color(0xFFFF5A1F),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, AurochsBossVariant.MUSPEL_MAGMA)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AurochsPreviewCard(
                title = "B5. ĽADOVCOVÝ TITÁN (Glacier Behemoth)",
                subtitle = "Ľadovcové hroty vyrastajúce z chrbta, krištáľové rohy, mrazivá víchrica",
                swatches = listOf(0xFF0E1A26, 0xFF24435E, 0xFF69A9CC, 0xFFC4F1FF, 0xFF38BDF8),
                accentBorder = Color(0xFF38BDF8),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, AurochsBossVariant.GLACIER_BEHEMOTH)
            }

            AurochsPreviewCard(
                title = "B6. PRAVEKÝ KOSTIROH (Draugr Dread-Aurochs)",
                subtitle = "Odhalená lebka a rebrá z Helheimu, spektrálny tyrkysový oheň v rohoch",
                swatches = listOf(0xFF0E1519, 0xFF26363D, 0xFFD4D2C5, 0xFF2DD4BF, 0xFF99F6E4),
                accentBorder = Color(0xFF2DD4BF),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, AurochsBossVariant.DRAUGR_DREAD)
            }
        }
    }
}

// --- Jednotlivé náhľady (6 bežných) ---

@Preview(name = "Bežný 1 - Tundrový zubor", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun TundraAurochsRegular1Preview() {
    val renderer = TundraAurochsProposalsRenderer()
    SingleAurochsContainer {
        AurochsPreviewCard(
            title = "1. TUNDROVÝ ZUBOR (Tundra Aurochs)",
            subtitle = "Klasický praveký zubor, tmavá hriva, mohutný hrb, slonovinové rohy a para",
            swatches = listOf(0xFF171210, 0xFF3E2B22, 0xFF7C5840, 0xFFE5D8C0, 0xFFF59E0B),
            accentBorder = Color(0xFFD99426)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, AurochsRegularVariant.TUNDRA_CLASSIC)
        }
    }
}

@Preview(name = "Bežný 2 - Horský zúrivec", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun TundraAurochsRegular2Preview() {
    val renderer = TundraAurochsProposalsRenderer()
    SingleAurochsContainer {
        AurochsPreviewCard(
            title = "2. HORSKÝ ZÚRIVEC (Ironhorn Charger)",
            subtitle = "Nízky baranidlový postoj, dlhé dopredu zahnuté železné rohy, prúd pary",
            swatches = listOf(0xFF15171A, 0xFF363C44, 0xFF66707D, 0xFFB8C1CC, 0xFFFF5A1F),
            accentBorder = Color(0xFF94A3B8)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, AurochsRegularVariant.IRONHORN_CHARGER)
        }
    }
}

@Preview(name = "Bežný 3 - Mrazivý zubor", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun TundraAurochsRegular3Preview() {
    val renderer = TundraAurochsProposalsRenderer()
    SingleAurochsContainer {
        AurochsPreviewCard(
            title = "3. MRAZIVÝ ZUBOR (Fimbulvetr Frost-Bull)",
            subtitle = "Zasnežený hrb, ľadové kryštálové rohy, mrazivý dych a azúrové oko",
            swatches = listOf(0xFF141F2B, 0xFF3A556E, 0xFF8DB3CC, 0xFFD8F3FF, 0xFF38BDF8),
            accentBorder = Color(0xFF38BDF8)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, AurochsRegularVariant.FROST_BULL)
        }
    }
}

@Preview(name = "Bežný 4 - Lesný machový zubor", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun TundraAurochsRegular4Preview() {
    val renderer = TundraAurochsProposalsRenderer()
    SingleAurochsContainer {
        AurochsPreviewCard(
            title = "4. LESNÝ MACHOVÝ ZUBOR (Ancient Mossback)",
            subtitle = "Hustý mach na hrbe, vetvičky na zvetraných rohoch, smaragdovo-zlaté oko",
            swatches = listOf(0xFF1A1914, 0xFF3D3A2A, 0xFF5B6E3A, 0xFFBFA984, 0xFFA3E635),
            accentBorder = Color(0xFF84CC16)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, AurochsRegularVariant.MOSSBACK)
        }
    }
}

@Preview(name = "Bežný 5 - Krvavý roh", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun TundraAurochsRegular5Preview() {
    val renderer = TundraAurochsProposalsRenderer()
    SingleAurochsContainer {
        AurochsPreviewCard(
            title = "5. KRVAVÝ ROH (Bloodhorn Ravager)",
            subtitle = "Zjazvený bok, natrhnuté ucho, zakrvavené hroty rohov, žeravé červené oko",
            swatches = listOf(0xFF1A1211, 0xFF4A2B24, 0xFF755244, 0xFFA81414, 0xFFFF3B1F),
            accentBorder = Color(0xFFC81E1E)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, AurochsRegularVariant.BLOODHORN)
        }
    }
}

@Preview(name = "Bežný 6 - Popolavý stádový býk", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun TundraAurochsRegular6Preview() {
    val renderer = TundraAurochsProposalsRenderer()
    SingleAurochsContainer {
        AurochsPreviewCard(
            title = "6. POPOLAVÝ STÁDOVÝ BÝK (Ashen Steppe Bull)",
            subtitle = "Svižnejšia štíhlejšia silueta, lýrovité rohy, hustý prach od kopýt",
            swatches = listOf(0xFF1D1B1A, 0xFF4E4844, 0xFF8A8076, 0xFFD6CBBF, 0xFFFACC15),
            accentBorder = Color(0xFFC2A878)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, AurochsRegularVariant.ASHEN_STEPPE)
        }
    }
}

// --- Jednotlivé náhľady (6 bossov) ---

@Preview(name = "Boss 1 - Kráľ tundry", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun TundraAurochsBoss1Preview() {
    val renderer = TundraAurochsProposalsRenderer()
    SingleAurochsContainer {
        AurochsPreviewCard(
            title = "B1. KRÁĽ TUNDRY (Jötunn Aurochs King)",
            subtitle = "Obrovský dvojhrbý alfa býk, zlaté kruhy a reťaze na korunných rohoch",
            swatches = listOf(0xFF14100E, 0xFF3B281E, 0xFFB4843E, 0xFFEFE3CC, 0xFFF59E0B),
            accentBorder = Color(0xFFEAB308)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, AurochsBossVariant.TUNDRA_KING)
        }
    }
}

@Preview(name = "Boss 2 - Železné baranidlo", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun TundraAurochsBoss2Preview() {
    val renderer = TundraAurochsProposalsRenderer()
    SingleAurochsContainer {
        AurochsPreviewCard(
            title = "B2. ŽELEZNÉ BARANIDLO (Ironclad War-Bull)",
            subtitle = "Nýtovaný čelný štít, okované rohy s hrotmi, zabodnuté vikingské šípy",
            swatches = listOf(0xFF16181D, 0xFF3C424D, 0xFF7C8594, 0xFFC2410C, 0xFFFF6B1A),
            accentBorder = Color(0xFFEA580C)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, AurochsBossVariant.IRONCLAD_WARBULL)
        }
    }
}

@Preview(name = "Boss 3 - Runový kolos", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun TundraAurochsBoss3Preview() {
    val renderer = TundraAurochsProposalsRenderer()
    SingleAurochsContainer {
        AurochsPreviewCard(
            title = "B3. RUNOVÝ KOLOS (Seidr Runebull)",
            subtitle = "Žiariace modro-fialové runy v srsti a rohoch, elektrické oblúky a aura",
            swatches = listOf(0xFF111420, 0xFF26304A, 0xFF4F6594, 0xFF38BDF8, 0xFFA855F7),
            accentBorder = Color(0xFFA855F7)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, AurochsBossVariant.SEIDR_RUNEBULL)
        }
    }
}

@Preview(name = "Boss 4 - Sopečný býk", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun TundraAurochsBoss4Preview() {
    val renderer = TundraAurochsProposalsRenderer()
    SingleAurochsContainer {
        AurochsPreviewCard(
            title = "B4. SOPEČNÝ BÝK (Muspel Magma Bull)",
            subtitle = "Obsidiánová koža s lávovými puklinami, rozžeravené rohy a žeravé uhlíky",
            swatches = listOf(0xFF140D0B, 0xFF3A1912, 0xFFC2270F, 0xFFFF6A14, 0xFFFFE066),
            accentBorder = Color(0xFFFF5A1F)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, AurochsBossVariant.MUSPEL_MAGMA)
        }
    }
}

@Preview(name = "Boss 5 - Ľadovcový titán", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun TundraAurochsBoss5Preview() {
    val renderer = TundraAurochsProposalsRenderer()
    SingleAurochsContainer {
        AurochsPreviewCard(
            title = "B5. ĽADOVCOVÝ TITÁN (Glacier Behemoth)",
            subtitle = "Ľadovcové hroty vyrastajúce z chrbta, krištáľové rohy, mrazivá víchrica",
            swatches = listOf(0xFF0E1A26, 0xFF24435E, 0xFF69A9CC, 0xFFC4F1FF, 0xFF38BDF8),
            accentBorder = Color(0xFF38BDF8)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, AurochsBossVariant.GLACIER_BEHEMOTH)
        }
    }
}

@Preview(name = "Boss 6 - Praveký kostiroh", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun TundraAurochsBoss6Preview() {
    val renderer = TundraAurochsProposalsRenderer()
    SingleAurochsContainer {
        AurochsPreviewCard(
            title = "B6. PRAVEKÝ KOSTIROH (Draugr Dread-Aurochs)",
            subtitle = "Odhalená lebka a rebrá z Helheimu, spektrálny tyrkysový oheň v rohoch",
            swatches = listOf(0xFF0E1519, 0xFF26363D, 0xFFD4D2C5, 0xFF2DD4BF, 0xFF99F6E4),
            accentBorder = Color(0xFF2DD4BF)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, AurochsBossVariant.DRAUGR_DREAD)
        }
    }
}

@Composable
private fun SingleAurochsContainer(content: @Composable () -> Unit) {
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
private fun AurochsPreviewCard(
    title: String,
    subtitle: String,
    swatches: List<Long>,
    accentBorder: Color,
    modifier: Modifier = Modifier,
    drawBeast: (Canvas, Float, Float, Float) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF16241D))
            .border(1.5.dp, accentBorder.copy(alpha = 0.72f), RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color(0xFFF3EFE6),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = Color(0xFF9FB2A7),
                    fontSize = 9.5.sp,
                    lineHeight = 12.sp
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.padding(start = 6.dp)
            ) {
                swatches.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(0.75.dp, Color(0x66FFFFFF), CircleShape)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 6.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF16241D))
        ) {
            ComposeCanvas(modifier = Modifier.fillMaxSize()) {
                val nativeCanvas = drawContext.canvas.nativeCanvas
                val w = size.width
                val h = size.height

                // Jemný trávnatý textúrový detail tmavého severského pozadia
                val groundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#1D2E25")
                    style = Paint.Style.FILL
                }
                nativeCanvas.drawOval(
                    RectF(w * 0.14f, h * 0.64f, w * 0.86f, h * 0.90f),
                    groundPaint
                )

                val spriteSize = minOf(w * 0.44f, h * 0.86f)
                drawBeast(nativeCanvas, w * 0.49f, h * 0.56f, spriteSize)
            }
        }
    }
}

enum class AurochsRegularVariant {
    TUNDRA_CLASSIC,
    IRONHORN_CHARGER,
    FROST_BULL,
    MOSSBACK,
    BLOODHORN,
    ASHEN_STEPPE
}

enum class AurochsBossVariant {
    TUNDRA_KING,
    IRONCLAD_WARBULL,
    SEIDR_RUNEBULL,
    MUSPEL_MAGMA,
    GLACIER_BEHEMOTH,
    DRAUGR_DREAD
}

private data class AurochsPalette(
    val bodyRear: Int,
    val bodyShadow: Int,
    val maneBase: Int,
    val maneDark: Int,
    val maneLight: Int,
    val hoof: Int,
    val hornBase: Int,
    val hornMid: Int,
    val hornTip: Int,
    val muzzle: Int,
    val eyeGlow: Int,
    val eyeCore: Int,
    val rimLight: Int,
    val steamColor: Int,
    val dustColor: Int,
    val auraInner: Int = 0,
    val auraOuter: Int = 0
)

/**
 * Procedurálny cel-shaded renderer pre 12 vizuálnych návrhov Pravekého Zubra (6 bežných + 6 bossov).
 */
class TundraAurochsProposalsRenderer {

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#0B0B0D")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#6608110C")
        style = Paint.Style.FILL
    }
    private val path = Path()
    private val accentPath = Path()
    private val legPath = Path()
    private val rect = RectF()

    fun drawRegular(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        spriteSize: Float,
        variant: AurochsRegularVariant
    ) {
        val palette = when (variant) {
            AurochsRegularVariant.TUNDRA_CLASSIC -> AurochsPalette(
                bodyRear = AndroidColor.parseColor("#6E4C36"),
                bodyShadow = AndroidColor.parseColor("#472F20"),
                maneBase = AndroidColor.parseColor("#352218"),
                maneDark = AndroidColor.parseColor("#1A120E"),
                maneLight = AndroidColor.parseColor("#5C3D2B"),
                hoof = AndroidColor.parseColor("#181513"),
                hornBase = AndroidColor.parseColor("#9C8C73"),
                hornMid = AndroidColor.parseColor("#E5D8C0"),
                hornTip = AndroidColor.parseColor("#2A221D"),
                muzzle = AndroidColor.parseColor("#2A201B"),
                eyeGlow = AndroidColor.parseColor("#F59E0B"),
                eyeCore = AndroidColor.parseColor("#FFF4B8"),
                rimLight = AndroidColor.parseColor("#B89878"),
                steamColor = AndroidColor.parseColor("#AAE6EEF2"),
                dustColor = AndroidColor.parseColor("#88968468")
            )
            AurochsRegularVariant.IRONHORN_CHARGER -> AurochsPalette(
                bodyRear = AndroidColor.parseColor("#4D5560"),
                bodyShadow = AndroidColor.parseColor("#2D323A"),
                maneBase = AndroidColor.parseColor("#23272E"),
                maneDark = AndroidColor.parseColor("#121418"),
                maneLight = AndroidColor.parseColor("#464F5C"),
                hoof = AndroidColor.parseColor("#101215"),
                hornBase = AndroidColor.parseColor("#545E6B"),
                hornMid = AndroidColor.parseColor("#B8C1CC"),
                hornTip = AndroidColor.parseColor("#1F242B"),
                muzzle = AndroidColor.parseColor("#1B1F24"),
                eyeGlow = AndroidColor.parseColor("#FF5A1F"),
                eyeCore = AndroidColor.parseColor("#FFE4B5"),
                rimLight = AndroidColor.parseColor("#9AA9BD"),
                steamColor = AndroidColor.parseColor("#CCEBF5FF"),
                dustColor = AndroidColor.parseColor("#88889098")
            )
            AurochsRegularVariant.FROST_BULL -> AurochsPalette(
                bodyRear = AndroidColor.parseColor("#4C6B85"),
                bodyShadow = AndroidColor.parseColor("#2B4257"),
                maneBase = AndroidColor.parseColor("#2A4154"),
                maneDark = AndroidColor.parseColor("#142230"),
                maneLight = AndroidColor.parseColor("#7EA6C2"),
                hoof = AndroidColor.parseColor("#172533"),
                hornBase = AndroidColor.parseColor("#5B9EC4"),
                hornMid = AndroidColor.parseColor("#CBEFFF"),
                hornTip = AndroidColor.parseColor("#38BDF8"),
                muzzle = AndroidColor.parseColor("#1D3042"),
                eyeGlow = AndroidColor.parseColor("#38BDF8"),
                eyeCore = AndroidColor.parseColor("#E8FAFF"),
                rimLight = AndroidColor.parseColor("#D6F3FF"),
                steamColor = AndroidColor.parseColor("#BB99E6FF"),
                dustColor = AndroidColor.parseColor("#99B8D8E8")
            )
            AurochsRegularVariant.MOSSBACK -> AurochsPalette(
                bodyRear = AndroidColor.parseColor("#5B4E38"),
                bodyShadow = AndroidColor.parseColor("#3A3222"),
                maneBase = AndroidColor.parseColor("#2F2B1D"),
                maneDark = AndroidColor.parseColor("#1A1912"),
                maneLight = AndroidColor.parseColor("#5B6E3A"),
                hoof = AndroidColor.parseColor("#1B1914"),
                hornBase = AndroidColor.parseColor("#6E634D"),
                hornMid = AndroidColor.parseColor("#BFA984"),
                hornTip = AndroidColor.parseColor("#3A3528"),
                muzzle = AndroidColor.parseColor("#26221A"),
                eyeGlow = AndroidColor.parseColor("#A3E635"),
                eyeCore = AndroidColor.parseColor("#F4FFD1"),
                rimLight = AndroidColor.parseColor("#9BB865"),
                steamColor = AndroidColor.parseColor("#99D9E8C8"),
                dustColor = AndroidColor.parseColor("#8869704C")
            )
            AurochsRegularVariant.BLOODHORN -> AurochsPalette(
                bodyRear = AndroidColor.parseColor("#6B483B"),
                bodyShadow = AndroidColor.parseColor("#422820"),
                maneBase = AndroidColor.parseColor("#2E1915"),
                maneDark = AndroidColor.parseColor("#180E0C"),
                maneLight = AndroidColor.parseColor("#59322A"),
                hoof = AndroidColor.parseColor("#1A1110"),
                hornBase = AndroidColor.parseColor("#8C7A65"),
                hornMid = AndroidColor.parseColor("#D8C9B2"),
                hornTip = AndroidColor.parseColor("#A81414"),
                muzzle = AndroidColor.parseColor("#261513"),
                eyeGlow = AndroidColor.parseColor("#FF3B1F"),
                eyeCore = AndroidColor.parseColor("#FFD6BA"),
                rimLight = AndroidColor.parseColor("#B37668"),
                steamColor = AndroidColor.parseColor("#AAEFD5CE"),
                dustColor = AndroidColor.parseColor("#888A6558")
            )
            AurochsRegularVariant.ASHEN_STEPPE -> AurochsPalette(
                bodyRear = AndroidColor.parseColor("#8C8277"),
                bodyShadow = AndroidColor.parseColor("#5A534C"),
                maneBase = AndroidColor.parseColor("#403B37"),
                maneDark = AndroidColor.parseColor("#1E1C1A"),
                maneLight = AndroidColor.parseColor("#706860"),
                hoof = AndroidColor.parseColor("#1B1918"),
                hornBase = AndroidColor.parseColor("#756D62"),
                hornMid = AndroidColor.parseColor("#DCD1C2"),
                hornTip = AndroidColor.parseColor("#1F1C1A"),
                muzzle = AndroidColor.parseColor("#292522"),
                eyeGlow = AndroidColor.parseColor("#FACC15"),
                eyeCore = AndroidColor.parseColor("#FFFCE0"),
                rimLight = AndroidColor.parseColor("#CFC5B8"),
                steamColor = AndroidColor.parseColor("#AAE8E2D8"),
                dustColor = AndroidColor.parseColor("#AAAEA18C")
            )
        }

        drawAurochsCore(
            canvas = canvas,
            cx = cx,
            cy = cy,
            spriteSize = spriteSize,
            palette = palette,
            isBoss = false,
            regularVariant = variant,
            bossVariant = null
        )
    }

    fun drawBoss(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        spriteSize: Float,
        variant: AurochsBossVariant
    ) {
        val palette = when (variant) {
            AurochsBossVariant.TUNDRA_KING -> AurochsPalette(
                bodyRear = AndroidColor.parseColor("#6A4730"),
                bodyShadow = AndroidColor.parseColor("#3D2618"),
                maneBase = AndroidColor.parseColor("#2B1B12"),
                maneDark = AndroidColor.parseColor("#140D09"),
                maneLight = AndroidColor.parseColor("#593924"),
                hoof = AndroidColor.parseColor("#14100D"),
                hornBase = AndroidColor.parseColor("#B4843E"),
                hornMid = AndroidColor.parseColor("#F2E5C9"),
                hornTip = AndroidColor.parseColor("#3B2816"),
                muzzle = AndroidColor.parseColor("#221712"),
                eyeGlow = AndroidColor.parseColor("#F59E0B"),
                eyeCore = AndroidColor.parseColor("#FFF7CC"),
                rimLight = AndroidColor.parseColor("#E3B866"),
                steamColor = AndroidColor.parseColor("#CCF5E8CE"),
                dustColor = AndroidColor.parseColor("#999E835C"),
                auraInner = AndroidColor.parseColor("#66EAB308"),
                auraOuter = AndroidColor.parseColor("#00EAB308")
            )
            AurochsBossVariant.IRONCLAD_WARBULL -> AurochsPalette(
                bodyRear = AndroidColor.parseColor("#474D57"),
                bodyShadow = AndroidColor.parseColor("#262A31"),
                maneBase = AndroidColor.parseColor("#1F232B"),
                maneDark = AndroidColor.parseColor("#0F1116"),
                maneLight = AndroidColor.parseColor("#4C5563"),
                hoof = AndroidColor.parseColor("#111318"),
                hornBase = AndroidColor.parseColor("#647080"),
                hornMid = AndroidColor.parseColor("#CBD5E1"),
                hornTip = AndroidColor.parseColor("#C2410C"),
                muzzle = AndroidColor.parseColor("#1A1D24"),
                eyeGlow = AndroidColor.parseColor("#FF6B1A"),
                eyeCore = AndroidColor.parseColor("#FFF0C2"),
                rimLight = AndroidColor.parseColor("#9DB2CC"),
                steamColor = AndroidColor.parseColor("#CCFFDBC2"),
                dustColor = AndroidColor.parseColor("#997A7F87"),
                auraInner = AndroidColor.parseColor("#66EA580C"),
                auraOuter = AndroidColor.parseColor("#00EA580C")
            )
            AurochsBossVariant.SEIDR_RUNEBULL -> AurochsPalette(
                bodyRear = AndroidColor.parseColor("#2E3B5C"),
                bodyShadow = AndroidColor.parseColor("#1A2238"),
                maneBase = AndroidColor.parseColor("#1A1F33"),
                maneDark = AndroidColor.parseColor("#0D101C"),
                maneLight = AndroidColor.parseColor("#455785"),
                hoof = AndroidColor.parseColor("#0F1320"),
                hornBase = AndroidColor.parseColor("#3B4E7A"),
                hornMid = AndroidColor.parseColor("#8FC2FF"),
                hornTip = AndroidColor.parseColor("#C084FC"),
                muzzle = AndroidColor.parseColor("#141929"),
                eyeGlow = AndroidColor.parseColor("#38BDF8"),
                eyeCore = AndroidColor.parseColor("#F0FDFF"),
                rimLight = AndroidColor.parseColor("#A5B4FC"),
                steamColor = AndroidColor.parseColor("#BBBA8CFF"),
                dustColor = AndroidColor.parseColor("#886366F1"),
                auraInner = AndroidColor.parseColor("#779333EA"),
                auraOuter = AndroidColor.parseColor("#0038BDF8")
            )
            AurochsBossVariant.MUSPEL_MAGMA -> AurochsPalette(
                bodyRear = AndroidColor.parseColor("#381B16"),
                bodyShadow = AndroidColor.parseColor("#1F0E0B"),
                maneBase = AndroidColor.parseColor("#211210"),
                maneDark = AndroidColor.parseColor("#0F0807"),
                maneLight = AndroidColor.parseColor("#542117"),
                hoof = AndroidColor.parseColor("#140B09"),
                hornBase = AndroidColor.parseColor("#A8200D"),
                hornMid = AndroidColor.parseColor("#FF6A14"),
                hornTip = AndroidColor.parseColor("#FFE57A"),
                muzzle = AndroidColor.parseColor("#1A0D0B"),
                eyeGlow = AndroidColor.parseColor("#FFE066"),
                eyeCore = AndroidColor.parseColor("#FFFFFF"),
                rimLight = AndroidColor.parseColor("#FF7A2F"),
                steamColor = AndroidColor.parseColor("#BBFF8B3D"),
                dustColor = AndroidColor.parseColor("#99B83A14"),
                auraInner = AndroidColor.parseColor("#77FF4500"),
                auraOuter = AndroidColor.parseColor("#00B91C1C")
            )
            AurochsBossVariant.GLACIER_BEHEMOTH -> AurochsPalette(
                bodyRear = AndroidColor.parseColor("#2E5270"),
                bodyShadow = AndroidColor.parseColor("#193145"),
                maneBase = AndroidColor.parseColor("#1E3B54"),
                maneDark = AndroidColor.parseColor("#0E1D2B"),
                maneLight = AndroidColor.parseColor("#6EAAD1"),
                hoof = AndroidColor.parseColor("#122436"),
                hornBase = AndroidColor.parseColor("#38BDF8"),
                hornMid = AndroidColor.parseColor("#C4F1FF"),
                hornTip = AndroidColor.parseColor("#FFFFFF"),
                muzzle = AndroidColor.parseColor("#132638"),
                eyeGlow = AndroidColor.parseColor("#7DD3FC"),
                eyeCore = AndroidColor.parseColor("#FFFFFF"),
                rimLight = AndroidColor.parseColor("#E0F8FF"),
                steamColor = AndroidColor.parseColor("#CCB5F0FF"),
                dustColor = AndroidColor.parseColor("#99A5D8F3"),
                auraInner = AndroidColor.parseColor("#6638BDF8"),
                auraOuter = AndroidColor.parseColor("#0038BDF8")
            )
            AurochsBossVariant.DRAUGR_DREAD -> AurochsPalette(
                bodyRear = AndroidColor.parseColor("#2A3B42"),
                bodyShadow = AndroidColor.parseColor("#172328"),
                maneBase = AndroidColor.parseColor("#1C292E"),
                maneDark = AndroidColor.parseColor("#0C1317"),
                maneLight = AndroidColor.parseColor("#46606A"),
                hoof = AndroidColor.parseColor("#131D21"),
                hornBase = AndroidColor.parseColor("#6E7B75"),
                hornMid = AndroidColor.parseColor("#D8D4C5"),
                hornTip = AndroidColor.parseColor("#2DD4BF"),
                muzzle = AndroidColor.parseColor("#D4D1C2"),
                eyeGlow = AndroidColor.parseColor("#2DD4BF"),
                eyeCore = AndroidColor.parseColor("#ECFEFF"),
                rimLight = AndroidColor.parseColor("#88E8DC"),
                steamColor = AndroidColor.parseColor("#BB5EEAD4"),
                dustColor = AndroidColor.parseColor("#88388279"),
                auraInner = AndroidColor.parseColor("#702DD4BF"),
                auraOuter = AndroidColor.parseColor("#0014B8A6")
            )
        }

        drawAurochsCore(
            canvas = canvas,
            cx = cx,
            cy = cy,
            spriteSize = spriteSize * 1.12f,
            palette = palette,
            isBoss = true,
            regularVariant = null,
            bossVariant = variant
        )
    }

    private fun drawAurochsCore(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        spriteSize: Float,
        palette: AurochsPalette,
        isBoss: Boolean,
        regularVariant: AurochsRegularVariant?,
        bossVariant: AurochsBossVariant?
    ) {
        val u = spriteSize / 100f
        val humpExtra = when {
            isBoss -> 6.5f
            regularVariant == AurochsRegularVariant.ASHEN_STEPPE -> -2.5f
            regularVariant == AurochsRegularVariant.IRONHORN_CHARGER -> 2.5f
            else -> 0f
        }
        val headDropY = when {
            regularVariant == AurochsRegularVariant.IRONHORN_CHARGER -> 5.5f
            bossVariant == AurochsBossVariant.IRONCLAD_WARBULL -> 4.5f
            else -> 0f
        }

        outlinePaint.strokeWidth = (if (isBoss) 1.75f else 1.5f) * u

        canvas.save()
        canvas.translate(cx, cy)

        // 0a. Boss ground aura (soft radial gradient, no harsh outlines)
        if (isBoss && palette.auraInner != 0) {
            fillPaint.shader = RadialGradient(
                0f,
                26f * u,
                58f * u,
                intArrayOf(palette.auraInner, palette.auraOuter),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.save()
            canvas.translate(0f, 26f * u)
            canvas.scale(1.18f, 0.44f)
            canvas.drawCircle(0f, 0f, 54f * u, fillPaint)
            canvas.restore()
            fillPaint.shader = null
        }

        // 0b. Ground shadow
        rect.set(-44f * u, 23f * u, 44f * u, 33f * u)
        canvas.drawOval(rect, shadowPaint)

        // 0c. Dust / ember / frost clouds kicked behind hooves
        fillPaint.color = palette.dustColor
        val dustScale = if (regularVariant == AurochsRegularVariant.ASHEN_STEPPE || isBoss) 1.35f else 1.0f
        canvas.drawCircle(-43f * u, 25f * u, 4.5f * u * dustScale, fillPaint)
        canvas.drawCircle(-51f * u, 22f * u, 3.3f * u * dustScale, fillPaint)
        canvas.drawCircle(-33f * u, 27f * u, 3.0f * u * dustScale, fillPaint)

        // 1. Far legs (darker, behind body)
        drawAurochsLeg(
            canvas, u,
            topX = -25f * u, topY = 5f * u,
            kneeX = -32f * u, kneeY = 17f * u,
            hoofX = -38f * u, hoofY = 27.5f * u,
            upperColor = palette.bodyShadow,
            lowerColor = palette.maneDark,
            hoofColor = palette.hoof,
            isFront = false
        )
        drawAurochsLeg(
            canvas, u,
            topX = 16f * u, topY = 4f * u,
            kneeX = 25f * u, kneeY = 16f * u,
            hoofX = 33f * u, hoofY = 26.5f * u,
            upperColor = palette.maneDark,
            lowerColor = palette.maneDark,
            hoofColor = palette.hoof,
            isFront = true
        )

        // 2. Whip-like tufted tail
        strokePaint.color = palette.maneDark
        strokePaint.strokeWidth = 2.6f * u
        path.reset()
        path.moveTo(-36f * u, -4f * u)
        path.quadTo(-48f * u, -2f * u, -52f * u, 9f * u)
        canvas.drawPath(path, strokePaint)
        fillPaint.color = palette.maneBase
        path.reset()
        path.moveTo(-51f * u, 7f * u)
        path.lineTo(-56f * u, 13.5f * u)
        path.lineTo(-50.5f * u, 16.5f * u)
        path.lineTo(-47f * u, 10.5f * u)
        path.close()
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, outlinePaint)

        // 3. Hindquarters & muscular torso (sloping powerfully up toward the huge front hump)
        fillPaint.color = palette.bodyRear
        path.reset()
        path.moveTo(-37f * u, -4f * u)
        path.lineTo(-27f * u, -13f * u)
        path.lineTo(-10f * u, -18f * u)
        path.lineTo(12f * u, -24f * u - humpExtra * u)
        path.lineTo(26f * u, -14f * u)
        path.lineTo(25f * u, 10f * u)
        path.lineTo(4f * u, 13f * u)
        path.lineTo(-18f * u, 10f * u)
        path.lineTo(-34f * u, 8f * u)
        path.lineTo(-39f * u, 1f * u)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Underbelly & rear thigh shadow
        fillPaint.color = palette.bodyShadow
        accentPath.reset()
        accentPath.moveTo(-37f * u, 2f * u)
        accentPath.lineTo(-18f * u, 4f * u)
        accentPath.lineTo(10f * u, 6f * u)
        accentPath.lineTo(24f * u, 8f * u)
        accentPath.lineTo(4f * u, 13f * u)
        accentPath.lineTo(-18f * u, 10f * u)
        accentPath.lineTo(-34f * u, 8f * u)
        accentPath.close()
        canvas.drawPath(accentPath, fillPaint)
        canvas.drawPath(path, outlinePaint)

        // 4. Special flank markings (scars, magma cracks, Draugr ribs, runes)
        drawBodyDetails(canvas, u, regularVariant, bossVariant)

        // 5. Massive shaggy forequarters / shoulder hump / chest mane (signature aurochs silhouette)
        fillPaint.color = palette.maneBase
        path.reset()
        path.moveTo(-12f * u, -17f * u)
        path.lineTo(-4f * u, -24f * u - humpExtra * 0.65f * u)
        path.lineTo(3f * u, -22f * u - humpExtra * 0.8f * u)
        path.lineTo(10f * u, -28.5f * u - humpExtra * u)
        path.lineTo(18f * u, -25.5f * u - humpExtra * 0.85f * u)
        path.lineTo(24f * u, -22f * u - humpExtra * 0.5f * u)
        path.lineTo(30f * u, -14f * u + headDropY * 0.4f * u)
        path.lineTo(32f * u, 4f * u + headDropY * 0.4f * u)
        path.lineTo(26f * u, 14f * u)
        path.lineTo(19f * u, 11f * u)
        path.lineTo(14f * u, 17.5f * u) // shaggy chest beard/dewlap
        path.lineTo(8f * u, 12f * u)
        path.lineTo(2f * u, 16f * u)
        path.lineTo(-3f * u, 9f * u)
        path.lineTo(-9f * u, 11f * u)
        path.lineTo(-6f * u, 1f * u)
        path.lineTo(-13f * u, -5f * u)
        path.lineTo(-8f * u, -11f * u)
        path.close()
        canvas.drawPath(path, fillPaint)

        // Highlight tuft layer on top of hump
        fillPaint.color = palette.maneLight
        accentPath.reset()
        accentPath.moveTo(-5f * u, -18f * u)
        accentPath.lineTo(3f * u, -22f * u - humpExtra * 0.7f * u)
        accentPath.lineTo(11f * u, -26.5f * u - humpExtra * 0.92f * u)
        accentPath.lineTo(19f * u, -23.5f * u - humpExtra * 0.7f * u)
        accentPath.lineTo(22f * u, -15f * u)
        accentPath.lineTo(12f * u, -14f * u)
        accentPath.lineTo(5f * u, -17f * u)
        accentPath.close()
        canvas.drawPath(accentPath, fillPaint)

        // Deep dark shadow tufts under shoulder
        fillPaint.color = palette.maneDark
        accentPath.reset()
        accentPath.moveTo(-2f * u, 3f * u)
        accentPath.lineTo(12f * u, 5f * u)
        accentPath.lineTo(24f * u, 7f * u)
        accentPath.lineTo(14f * u, 17.5f * u)
        accentPath.lineTo(8f * u, 12f * u)
        accentPath.lineTo(2f * u, 16f * u)
        accentPath.close()
        canvas.drawPath(accentPath, fillPaint)
        canvas.drawPath(path, outlinePaint)

        // Variant hump overlays (moss, frost snow cap, glacier ice spikes, magma ridges, stuck arrows, iron pauldron)
        drawHumpOverlays(canvas, u, regularVariant, bossVariant, humpExtra)

        // 6. Near legs (strong muscular thighs & shaggy front chaps)
        drawAurochsLeg(
            canvas, u,
            topX = -22f * u, topY = 4f * u,
            kneeX = -19f * u, kneeY = 17f * u,
            hoofX = -15f * u, hoofY = 28.5f * u,
            upperColor = palette.bodyRear,
            lowerColor = palette.bodyShadow,
            hoofColor = palette.hoof,
            isFront = false
        )
        drawAurochsLeg(
            canvas, u,
            topX = 11f * u, topY = 5f * u,
            kneeX = 9f * u, kneeY = 17.5f * u,
            hoofX = 14f * u, hoofY = 28.5f * u,
            upperColor = palette.maneBase,
            lowerColor = palette.maneDark,
            hoofColor = palette.hoof,
            isFront = true
        )

        // 7. Rim light along back & hump
        strokePaint.color = palette.rimLight
        strokePaint.strokeWidth = 1.6f * u
        path.reset()
        path.moveTo(-28f * u, -11.5f * u)
        path.lineTo(-10f * u, -16.8f * u)
        path.lineTo(10f * u, -27.2f * u - humpExtra * 0.96f * u)
        path.lineTo(22f * u, -21f * u - humpExtra * 0.45f * u)
        canvas.drawPath(path, strokePaint)

        // 8. Massive lowered head, horns, eyes, beard & snorting steam
        drawAurochsHeadAndHorns(canvas, u, palette, isBoss, regularVariant, bossVariant, headDropY)

        canvas.restore()
    }

    private fun drawAurochsLeg(
        canvas: Canvas,
        u: Float,
        topX: Float,
        topY: Float,
        kneeX: Float,
        kneeY: Float,
        hoofX: Float,
        hoofY: Float,
        upperColor: Int,
        lowerColor: Int,
        hoofColor: Int,
        isFront: Boolean
    ) {
        val topW = if (isFront) 7.5f * u else 8.5f * u
        val kneeW = if (isFront) 4.4f * u else 4.0f * u

        // Upper muscular leg / shaggy chap
        fillPaint.color = upperColor
        legPath.reset()
        legPath.moveTo(topX - topW, topY - 3f * u)
        legPath.lineTo(topX + topW, topY - 2f * u)
        legPath.lineTo(kneeX + kneeW, kneeY)
        legPath.lineTo(kneeX - kneeW, kneeY + 1f * u)
        legPath.close()
        canvas.drawPath(legPath, fillPaint)
        canvas.drawPath(legPath, outlinePaint)

        // Lower slender strong cannon bone
        fillPaint.color = lowerColor
        legPath.reset()
        legPath.moveTo(kneeX - 2.8f * u, kneeY - 0.5f * u)
        legPath.lineTo(kneeX + 2.8f * u, kneeY - 0.5f * u)
        legPath.lineTo(hoofX + 2.6f * u, hoofY - 3.0f * u)
        legPath.lineTo(hoofX - 2.6f * u, hoofY - 3.0f * u)
        legPath.close()
        canvas.drawPath(legPath, fillPaint)
        canvas.drawPath(legPath, outlinePaint)

        // Heavy cloven hoof
        fillPaint.color = hoofColor
        legPath.reset()
        legPath.moveTo(hoofX - 3.0f * u, hoofY - 3.2f * u)
        legPath.lineTo(hoofX + 3.2f * u, hoofY - 3.2f * u)
        legPath.lineTo(hoofX + 4.4f * u, hoofY + 0.8f * u)
        legPath.lineTo(hoofX - 2.8f * u, hoofY + 0.8f * u)
        legPath.close()
        canvas.drawPath(legPath, fillPaint)
        canvas.drawPath(legPath, outlinePaint)
    }

    private fun drawBodyDetails(
        canvas: Canvas,
        u: Float,
        regularVariant: AurochsRegularVariant?,
        bossVariant: AurochsBossVariant?
    ) {
        if (regularVariant == AurochsRegularVariant.BLOODHORN) {
            // Jagged crimson battle scars across flank
            strokePaint.color = AndroidColor.parseColor("#B91C1C")
            strokePaint.strokeWidth = 2.0f * u
            canvas.drawLine(-24f * u, -6f * u, -12f * u, 3f * u, strokePaint)
            canvas.drawLine(-20f * u, -9f * u, -8f * u, -1f * u, strokePaint)
        }

        if (bossVariant == AurochsBossVariant.MUSPEL_MAGMA) {
            // Glowing magma fissures along body
            strokePaint.color = AndroidColor.parseColor("#FF5A1F")
            strokePaint.strokeWidth = 2.6f * u
            path.reset()
            path.moveTo(-29f * u, -2f * u)
            path.lineTo(-19f * u, -6f * u)
            path.lineTo(-11f * u, 1f * u)
            path.lineTo(-2f * u, -4f * u)
            canvas.drawPath(path, strokePaint)
            strokePaint.color = AndroidColor.parseColor("#FFE066")
            strokePaint.strokeWidth = 1.1f * u
            canvas.drawPath(path, strokePaint)
        }

        if (bossVariant == AurochsBossVariant.SEIDR_RUNEBULL) {
            // Glowing Norse rune carved onto flank
            strokePaint.color = AndroidColor.parseColor("#38BDF8")
            strokePaint.strokeWidth = 2.0f * u
            path.reset()
            path.moveTo(-22f * u, -8f * u)
            path.lineTo(-22f * u, 4f * u)
            path.moveTo(-22f * u, -5f * u)
            path.lineTo(-15f * u, -9f * u)
            path.moveTo(-22f * u, -1f * u)
            path.lineTo(-16f * u, -4f * u)
            canvas.drawPath(path, strokePaint)
        }

        if (bossVariant == AurochsBossVariant.DRAUGR_DREAD) {
            // Exposed pale bone ribs & eerie teal glow inside ribcage
            fillPaint.color = AndroidColor.parseColor("#662DD4BF")
            rect.set(-28f * u, -7f * u, -9f * u, 5f * u)
            canvas.drawOval(rect, fillPaint)

            strokePaint.color = AndroidColor.parseColor("#DDD8C8")
            strokePaint.strokeWidth = 2.1f * u
            for (i in 0..3) {
                val rx = (-25f + i * 4.5f) * u
                path.reset()
                path.moveTo(rx, -7f * u)
                path.quadTo(rx + 2.2f * u, -1f * u, rx - 0.5f * u, 4.5f * u)
                canvas.drawPath(path, strokePaint)
            }
        }

        if (bossVariant == AurochsBossVariant.TUNDRA_KING) {
            // Gold tribal stripe across haunch
            strokePaint.color = AndroidColor.parseColor("#D9A441")
            strokePaint.strokeWidth = 1.9f * u
            canvas.drawLine(-26f * u, -7f * u, -18f * u, 3f * u, strokePaint)
            canvas.drawLine(-21f * u, -9f * u, -14f * u, 1f * u, strokePaint)
        }
    }

    private fun drawHumpOverlays(
        canvas: Canvas,
        u: Float,
        regularVariant: AurochsRegularVariant?,
        bossVariant: AurochsBossVariant?,
        humpExtra: Float
    ) {
        when (regularVariant) {
            AurochsRegularVariant.FROST_BULL -> {
                // Snow cap & small frost shards along hump
                fillPaint.color = AndroidColor.parseColor("#D8F3FF")
                path.reset()
                path.moveTo(-4f * u, -23f * u)
                path.lineTo(4f * u, -24f * u)
                path.lineTo(10f * u, -29f * u)
                path.lineTo(18f * u, -26f * u)
                path.lineTo(22f * u, -20f * u)
                path.lineTo(13f * u, -21f * u)
                path.lineTo(5f * u, -19f * u)
                path.close()
                canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, outlinePaint)
            }
            AurochsRegularVariant.MOSSBACK -> {
                // Thick mossy clumps on hump
                fillPaint.color = AndroidColor.parseColor("#5B7834")
                path.reset()
                path.moveTo(-7f * u, -19f * u)
                path.lineTo(2f * u, -24.5f * u)
                path.lineTo(11f * u, -29f * u)
                path.lineTo(19f * u, -24f * u)
                path.lineTo(15f * u, -17f * u)
                path.lineTo(6f * u, -19f * u)
                path.lineTo(-1f * u, -15f * u)
                path.close()
                canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, outlinePaint)
                fillPaint.color = AndroidColor.parseColor("#84B048")
                canvas.drawCircle(6f * u, -22f * u, 2.5f * u, fillPaint)
                canvas.drawCircle(13f * u, -23f * u, 2.1f * u, fillPaint)
            }
            else -> Unit
        }

        when (bossVariant) {
            AurochsBossVariant.IRONCLAD_WARBULL -> {
                // Riveted Norse iron shoulder armor plate
                fillPaint.color = AndroidColor.parseColor("#5C6673")
                path.reset()
                path.moveTo(-2f * u, -19f * u)
                path.lineTo(12f * u, -24f * u - humpExtra * 0.5f * u)
                path.lineTo(22f * u, -14f * u)
                path.lineTo(18f * u, -2f * u)
                path.lineTo(2f * u, -4f * u)
                path.close()
                canvas.drawPath(path, fillPaint)
                canvas.drawPath(path, outlinePaint)

                // Rivets
                fillPaint.color = AndroidColor.parseColor("#CBD5E1")
                canvas.drawCircle(4f * u, -15f * u, 1.4f * u, fillPaint)
                canvas.drawCircle(12f * u, -19f * u, 1.4f * u, fillPaint)
                canvas.drawCircle(17f * u, -11f * u, 1.4f * u, fillPaint)
                canvas.drawCircle(7f * u, -7f * u, 1.4f * u, fillPaint)

                // Broken arrows stuck in thick hump
                strokePaint.color = AndroidColor.parseColor("#8B5A2B")
                strokePaint.strokeWidth = 1.6f * u
                canvas.drawLine(3f * u, -25f * u - humpExtra * 0.6f * u, -4f * u, -37f * u - humpExtra * 0.6f * u, strokePaint)
                canvas.drawLine(14f * u, -27f * u - humpExtra * 0.7f * u, 10f * u, -39f * u - humpExtra * 0.7f * u, strokePaint)
                strokePaint.color = AndroidColor.parseColor("#E2E8F0")
                strokePaint.strokeWidth = 1.3f * u
                canvas.drawLine(-4f * u, -37f * u - humpExtra * 0.6f * u, -1f * u, -39f * u - humpExtra * 0.6f * u, strokePaint)
                canvas.drawLine(10f * u, -39f * u - humpExtra * 0.7f * u, 13f * u, -41f * u - humpExtra * 0.7f * u, strokePaint)
            }
            AurochsBossVariant.GLACIER_BEHEMOTH -> {
                // Towering jagged glacier ice spikes erupting from hump
                val spikes = listOf(
                    Triple(-6f, -20f, 15f),
                    Triple(4f, -25f - humpExtra * 0.6f, 21f),
                    Triple(14f, -27f - humpExtra * 0.8f, 18f)
                )
                for ((sx, sy, sh) in spikes) {
                    fillPaint.color = AndroidColor.parseColor("#7DD3FC")
                    path.reset()
                    path.moveTo((sx - 4.2f) * u, sy * u)
                    path.lineTo((sx - 1.5f) * u, (sy - sh) * u)
                    path.lineTo((sx + 4.0f) * u, (sy + 2f) * u)
                    path.close()
                    canvas.drawPath(path, fillPaint)
                    fillPaint.color = AndroidColor.parseColor("#E0F8FF")
                    accentPath.reset()
                    accentPath.moveTo((sx - 1.5f) * u, (sy - sh) * u)
                    accentPath.lineTo((sx + 1.0f) * u, (sy - sh * 0.35f) * u)
                    accentPath.lineTo((sx + 4.0f) * u, (sy + 2f) * u)
                    accentPath.close()
                    canvas.drawPath(accentPath, fillPaint)
                    canvas.drawPath(path, outlinePaint)
                }
            }
            AurochsBossVariant.MUSPEL_MAGMA -> {
                // Glowing molten cracks & embers rising from hump
                strokePaint.color = AndroidColor.parseColor("#FF5A1F")
                strokePaint.strokeWidth = 2.8f * u
                path.reset()
                path.moveTo(0f, -15f * u)
                path.lineTo(8f * u, -24f * u - humpExtra * 0.6f * u)
                path.lineTo(17f * u, -17f * u)
                canvas.drawPath(path, strokePaint)
                strokePaint.color = AndroidColor.parseColor("#FFF099")
                strokePaint.strokeWidth = 1.2f * u
                canvas.drawPath(path, strokePaint)

                fillPaint.color = AndroidColor.parseColor("#FF9922")
                canvas.drawCircle(2f * u, -34f * u - humpExtra * 0.6f * u, 2.0f * u, fillPaint)
                canvas.drawCircle(13f * u, -38f * u - humpExtra * 0.7f * u, 1.6f * u, fillPaint)
                canvas.drawCircle(22f * u, -32f * u - humpExtra * 0.5f * u, 1.8f * u, fillPaint)
            }
            AurochsBossVariant.SEIDR_RUNEBULL -> {
                // Glowing Seidr rune on massive shoulder
                strokePaint.color = AndroidColor.parseColor("#C084FC")
                strokePaint.strokeWidth = 2.3f * u
                path.reset()
                path.moveTo(8f * u, -21f * u - humpExtra * 0.4f * u)
                path.lineTo(14f * u, -12f * u)
                path.lineTo(8f * u, -3f * u)
                path.lineTo(2f * u, -12f * u)
                path.close()
                canvas.drawPath(path, strokePaint)
                strokePaint.color = AndroidColor.parseColor("#38BDF8")
                strokePaint.strokeWidth = 1.3f * u
                canvas.drawLine(8f * u, -24f * u - humpExtra * 0.4f * u, 8f * u, 0f, strokePaint)
            }
            AurochsBossVariant.TUNDRA_KING -> {
                // Double-ridged royal mane highlight & heavy gold shoulder chain
                strokePaint.color = AndroidColor.parseColor("#D4A243")
                strokePaint.strokeWidth = 2.2f * u
                path.reset()
                path.moveTo(15f * u, -23f * u - humpExtra * 0.6f * u)
                path.quadTo(22f * u, -10f * u, 18f * u, 5f * u)
                canvas.drawPath(path, strokePaint)
            }
            else -> Unit
        }
    }

    private fun drawAurochsHeadAndHorns(
        canvas: Canvas,
        u: Float,
        palette: AurochsPalette,
        isBoss: Boolean,
        regularVariant: AurochsRegularVariant?,
        bossVariant: AurochsBossVariant?,
        headDropY: Float
    ) {
        val hx = 30f * u
        val hy = (-4f + headDropY) * u

        // 1. Far horn (behind head, gives awesome 3D bull perspective!)
        drawHorn(
            canvas, u,
            baseX = hx + 3f * u,
            baseY = hy - 11f * u,
            isNear = false,
            palette = palette,
            isBoss = isBoss,
            regularVariant = regularVariant,
            bossVariant = bossVariant
        )

        // 2. Ear tucked behind horn
        fillPaint.color = palette.maneDark
        path.reset()
        path.moveTo(hx - 6f * u, hy - 8f * u)
        path.lineTo(hx - 14f * u, hy - 12f * u)
        if (regularVariant == AurochsRegularVariant.BLOODHORN) {
            // Battle notch in ear
            path.lineTo(hx - 11f * u, hy - 8f * u)
            path.lineTo(hx - 13f * u, hy - 6f * u)
        }
        path.lineTo(hx - 7f * u, hy - 3f * u)
        path.close()
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, outlinePaint)

        // 3. Broad lowered bull head & shaggy forehead crown
        val isSkull = bossVariant == AurochsBossVariant.DRAUGR_DREAD
        fillPaint.color = if (isSkull) AndroidColor.parseColor("#DDD8C8") else palette.maneBase
        path.reset()
        path.moveTo(hx - 9f * u, hy - 13f * u)
        path.lineTo(hx + 2f * u, hy - 16f * u)
        path.lineTo(hx + 11f * u, hy - 11f * u)
        path.lineTo(hx + 16f * u, hy + 2f * u)
        path.lineTo(hx + 13f * u, hy + 11f * u)
        path.lineTo(hx + 3f * u, hy + 12f * u)
        path.lineTo(hx - 7f * u, hy + 9f * u)
        path.lineTo(hx - 11f * u, hy - 2f * u)
        path.close()
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, outlinePaint)

        // Shaggy chin beard / icicles
        fillPaint.color = if (bossVariant == AurochsBossVariant.GLACIER_BEHEMOTH) {
            AndroidColor.parseColor("#B5EEFF")
        } else {
            palette.maneDark
        }
        path.reset()
        path.moveTo(hx - 5f * u, hy + 9f * u)
        path.lineTo(hx + 8f * u, hy + 10f * u)
        path.lineTo(hx + 3f * u, hy + 19f * u)
        path.lineTo(hx - 1f * u, hy + 15f * u)
        path.lineTo(hx - 4f * u, hy + 20f * u)
        path.lineTo(hx - 8f * u, hy + 11f * u)
        path.close()
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, outlinePaint)

        // Broad dark muzzle / snout & flared nostril
        fillPaint.color = if (isSkull) AndroidColor.parseColor("#2A363B") else palette.muzzle
        path.reset()
        path.moveTo(hx + 8f * u, hy + 1f * u)
        path.lineTo(hx + 16.5f * u, hy + 2f * u)
        path.lineTo(hx + 14.5f * u, hy + 11.5f * u)
        path.lineTo(hx + 5.5f * u, hy + 11f * u)
        path.close()
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, outlinePaint)

        // Nostril
        fillPaint.color = AndroidColor.parseColor("#0B0B0D")
        canvas.drawCircle(hx + 13f * u, hy + 6.5f * u, 1.8f * u, fillPaint)

        // Nose ring for Tundra King / Ironclad War-Bull
        if (bossVariant == AurochsBossVariant.TUNDRA_KING || bossVariant == AurochsBossVariant.IRONCLAD_WARBULL) {
            strokePaint.color = if (bossVariant == AurochsBossVariant.TUNDRA_KING) {
                AndroidColor.parseColor("#F59E0B")
            } else {
                AndroidColor.parseColor("#CBD5E1")
            }
            strokePaint.strokeWidth = 2.0f * u
            canvas.drawCircle(hx + 14.5f * u, hy + 11.5f * u, 3.3f * u, strokePaint)
        }

        // Armored Norse brow-plate for Ironclad War-Bull
        if (bossVariant == AurochsBossVariant.IRONCLAD_WARBULL) {
            fillPaint.color = AndroidColor.parseColor("#737E8C")
            path.reset()
            path.moveTo(hx - 4f * u, hy - 13f * u)
            path.lineTo(hx + 7f * u, hy - 12f * u)
            path.lineTo(hx + 13f * u, hy + 1f * u)
            path.lineTo(hx + 5f * u, hy + 2f * u)
            path.lineTo(hx - 2f * u, hy - 5f * u)
            path.close()
            canvas.drawPath(path, fillPaint)
            canvas.drawPath(path, outlinePaint)
        }

        // Forehead golden war rune for Tundra King
        if (bossVariant == AurochsBossVariant.TUNDRA_KING) {
            strokePaint.color = AndroidColor.parseColor("#F59E0B")
            strokePaint.strokeWidth = 1.6f * u
            canvas.drawLine(hx + 5f * u, hy - 11f * u, hx + 8f * u, hy - 4f * u, strokePaint)
            canvas.drawLine(hx + 2f * u, hy - 9f * u, hx + 9f * u, hy - 9f * u, strokePaint)
        }

        // 4. Snorting steam / frost / fire jet from nostril
        fillPaint.color = palette.steamColor
        val jetScale = if (isBoss || regularVariant == AurochsRegularVariant.IRONHORN_CHARGER) 1.35f else 1.0f
        canvas.drawCircle(hx + 19f * u, hy + 7.5f * u, 2.6f * u * jetScale, fillPaint)
        canvas.drawCircle(hx + 24.5f * u, hy + 9.0f * u, 3.6f * u * jetScale, fillPaint)
        canvas.drawCircle(hx + 30.5f * u, hy + 7.2f * u, 2.7f * u * jetScale, fillPaint)

        // 5. Fierce deep-set predator/bull eye under heavy brow ridge
        fillPaint.color = AndroidColor.parseColor("#0D0D10")
        path.reset()
        path.moveTo(hx + 0.5f * u, hy - 4.5f * u)
        path.lineTo(hx + 7.8f * u, hy - 1.5f * u)
        path.lineTo(hx + 6.2f * u, hy + 1.5f * u)
        path.lineTo(hx + 0.5f * u, hy - 0.5f * u)
        path.close()
        canvas.drawPath(path, fillPaint)

        fillPaint.color = palette.eyeGlow
        canvas.drawCircle(hx + 4.4f * u, hy - 1.2f * u, (if (isBoss) 2.5f else 2.0f) * u, fillPaint)
        fillPaint.color = palette.eyeCore
        canvas.drawCircle(hx + 4.9f * u, hy - 1.5f * u, 1.0f * u, fillPaint)

        // 6. Near horn (huge foreground sweeping curved horn!)
        drawHorn(
            canvas, u,
            baseX = hx - 2f * u,
            baseY = hy - 10.5f * u,
            isNear = true,
            palette = palette,
            isBoss = isBoss,
            regularVariant = regularVariant,
            bossVariant = bossVariant
        )
    }

    private fun drawHorn(
        canvas: Canvas,
        u: Float,
        baseX: Float,
        baseY: Float,
        isNear: Boolean,
        palette: AurochsPalette,
        isBoss: Boolean,
        regularVariant: AurochsRegularVariant?,
        bossVariant: AurochsBossVariant?
    ) {
        val len = when {
            isBoss -> 1.32f
            regularVariant == AurochsRegularVariant.IRONHORN_CHARGER -> 1.24f
            regularVariant == AurochsRegularVariant.ASHEN_STEPPE -> 1.15f
            else -> 1.0f
        }
        val dx = if (isNear) 1f else 0.85f
        val dy = if (isNear) 1f else 1.12f

        val forwardReach = when {
            regularVariant == AurochsRegularVariant.IRONHORN_CHARGER -> 28f * len * dx
            bossVariant == AurochsBossVariant.IRONCLAD_WARBULL -> 27f * len * dx
            else -> 22f * len * dx
        }
        val tipLift = when {
            regularVariant == AurochsRegularVariant.IRONHORN_CHARGER -> -11f * len * dy
            regularVariant == AurochsRegularVariant.ASHEN_STEPPE -> -25f * len * dy
            bossVariant == AurochsBossVariant.TUNDRA_KING -> -24f * len * dy
            else -> -19f * len * dy
        }
        val baseThick = (if (isBoss) 5.2f else 4.2f) * u

        // Full horn silhouette
        fillPaint.color = if (isNear) palette.hornMid else palette.hornBase
        path.reset()
        path.moveTo(baseX - 2f * u, baseY - baseThick * 0.45f)
        path.quadTo(
            baseX + forwardReach * 0.62f * u,
            baseY + 2f * u,
            baseX + forwardReach * u,
            baseY + tipLift * u
        )
        path.quadTo(
            baseX + forwardReach * 0.72f * u,
            baseY + 7.5f * u,
            baseX - 1f * u,
            baseY + baseThick * 0.75f
        )
        path.close()
        canvas.drawPath(path, fillPaint)

        // Colored / blood / molten / spectral tip
        fillPaint.color = palette.hornTip
        accentPath.reset()
        val tipStartX = baseX + forwardReach * 0.68f * u
        val tipStartY = baseY + tipLift * 0.42f * u
        accentPath.moveTo(tipStartX - 1.5f * u, tipStartY - 1.5f * u)
        accentPath.lineTo(baseX + forwardReach * u, baseY + tipLift * u)
        accentPath.lineTo(tipStartX + 2.0f * u, tipStartY + 2.8f * u)
        accentPath.close()
        canvas.drawPath(accentPath, fillPaint)

        canvas.drawPath(path, outlinePaint)

        // Growth ridges / iron bands / golden rings on near horn
        if (isNear) {
            when (bossVariant) {
                AurochsBossVariant.TUNDRA_KING -> {
                    strokePaint.color = AndroidColor.parseColor("#F59E0B")
                    strokePaint.strokeWidth = 2.2f * u
                    canvas.drawLine(baseX + 4f * u, baseY - 2f * u, baseX + 5.5f * u, baseY + 4.5f * u, strokePaint)
                    canvas.drawLine(baseX + 10f * u, baseY - 1.5f * u, baseX + 12f * u, baseY + 4.5f * u, strokePaint)
                }
                AurochsBossVariant.IRONCLAD_WARBULL -> {
                    strokePaint.color = AndroidColor.parseColor("#334155")
                    strokePaint.strokeWidth = 2.6f * u
                    canvas.drawLine(baseX + 6f * u, baseY - 2f * u, baseX + 7.5f * u, baseY + 5f * u, strokePaint)
                    canvas.drawLine(baseX + 14f * u, baseY - 1f * u, baseX + 16f * u, baseY + 4.5f * u, strokePaint)
                }
                AurochsBossVariant.SEIDR_RUNEBULL -> {
                    // Arcane spark jumping from horn tip
                    strokePaint.color = AndroidColor.parseColor("#38BDF8")
                    strokePaint.strokeWidth = 1.6f * u
                    val tx = baseX + forwardReach * u
                    val ty = baseY + tipLift * u
                    canvas.drawLine(tx, ty, tx + 5f * u, ty - 6f * u, strokePaint)
                    canvas.drawLine(tx + 5f * u, ty - 6f * u, tx + 1f * u, ty - 11f * u, strokePaint)
                }
                else -> {
                    strokePaint.color = palette.hornBase
                    strokePaint.strokeWidth = 1.2f * u
                    canvas.drawLine(baseX + 3.5f * u, baseY - 1.5f * u, baseX + 4.5f * u, baseY + 3.5f * u, strokePaint)
                    canvas.drawLine(baseX + 7.5f * u, baseY - 1.0f * u, baseX + 8.5f * u, baseY + 3.8f * u, strokePaint)
                }
            }

            // Little twigs/leaves on Mossback's horn
            if (regularVariant == AurochsRegularVariant.MOSSBACK) {
                strokePaint.color = AndroidColor.parseColor("#6E583A")
                strokePaint.strokeWidth = 1.2f * u
                val mx = baseX + 11f * u
                val my = baseY - 1f * u
                canvas.drawLine(mx, my, mx + 2f * u, my - 7f * u, strokePaint)
                fillPaint.color = AndroidColor.parseColor("#84CC16")
                canvas.drawCircle(mx + 2.5f * u, my - 7.5f * u, 2.0f * u, fillPaint)
            }
        }
    }
}
