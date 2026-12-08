package com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrraider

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
import kotlin.math.cos
import kotlin.math.sin

/**
 * Vizuálne návrhy pre nepriateľa Draugr Bojovník (Draugr Raider):
 * - 6 návrhov pre bežného nepriateľa
 * - 6 návrhov pre bossa vychádzajúceho z Draugr Bojovníka
 *
 * Všetky návrhy sa vykresľujú procedurálne v 2D cel-shaded štýle hry na tmavom severskom pozadí (#16241D).
 */

@Preview(
    name = "Draugr Bojovník - Prehľad 6 bežných návrhov",
    showBackground = true,
    backgroundColor = 0xFF0E1612,
    widthDp = 860,
    heightDp = 790
)
@Composable
fun DraugrRaiderRegularAllPreview() {
    val renderer = DraugrRaiderProposalsRenderer()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1612))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "DRAUGR BOJOVNÍK (BEŽNÝ NEPRIATEĽ) — 6 VIZUÁLNYCH NÁVRHOV",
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
            DraugrPreviewCard(
                title = "1. DRAUGR BOJOVNÍK (Classic Draugr Raider)",
                subtitle = "Modrosivá koža, hrdzavý spangenhelm, prasknutý okrúhly štít, bradatá sekera, bledomodré oči",
                swatches = listOf(0xFF1E262E, 0xFF4B5C6B, 0xFF8B5A3C, 0xFF6B4226, 0xFF67E8F9),
                accentBorder = Color(0xFF67E8F9),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, DraugrRegularVariant.CLASSIC_RAIDER)
            }

            DraugrPreviewCard(
                title = "2. HELHEIMSKÝ KOSTÝR (Helheim Bone-Raider)",
                subtitle = "Odhalená lebka a presvitajúce rebrá, zotletý kostený štít, tyrkysová hmla duší",
                swatches = listOf(0xFF141D22, 0xFF354A54, 0xFFC8C4B2, 0xFF2DD4BF, 0xFF99F6E4),
                accentBorder = Color(0xFF2DD4BF),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, DraugrRegularVariant.HELHEIM_BONE)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DraugrPreviewCard(
                title = "3. MRAZIVÝ DRAUGR (Niflheim Frost-Draugr)",
                subtitle = "Zľadovatená prilba a ramená, biela kožušina, cencúle v brade, kryštálová sekera",
                swatches = listOf(0xFF132030, 0xFF3A5A78, 0xFF93C5FD, 0xFFE0F2FE, 0xFF38BDF8),
                accentBorder = Color(0xFF38BDF8),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, DraugrRegularVariant.FROST_DRAUGR)
            }

            DraugrPreviewCard(
                title = "4. MOČIARNY NÁJAZDNÍK (Bog-Iron Draugr)",
                subtitle = "Rašelinová koža, machové chuchvalce na pleciach, zoxidovaný štít, jedovaté zelené oči",
                swatches = listOf(0xFF1A1E17, 0xFF414E38, 0xFF785233, 0xFF9C7A4C, 0xFFA3E635),
                accentBorder = Color(0xFF84CC16),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, DraugrRegularVariant.BOG_IRON)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DraugrPreviewCard(
                title = "5. KRÚŽKOVÝ HUSKARL (Rusted Huskarl)",
                subtitle = "Okuliarová prilba Gjermundbu, roztrhaný karmínový plášť, krúžková zbroj, ťažký štít",
                swatches = listOf(0xFF1C1F26, 0xFF4E5866, 0xFF7C2D2D, 0xFF9A6B42, 0xFF67E8F9),
                accentBorder = Color(0xFFDC2626),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, DraugrRegularVariant.RUSTED_HUSKARL)
            }

            DraugrPreviewCard(
                title = "6. POPOLAVÝ DRAUGR (Ashen Pyre-Draugr)",
                subtitle = "Zuhoľnatená koža s tlejúcimi škárami, spálený štít, rozžeravené ostrie sekery",
                swatches = listOf(0xFF181414, 0xFF3D3232, 0xFF8A3B1E, 0xFFF97316, 0xFFFDE047),
                accentBorder = Color(0xFFF97316),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, DraugrRegularVariant.ASHEN_PYRE)
            }
        }
    }
}

@Preview(
    name = "Boss Draugr Bojovník - Prehľad 6 boss návrhov",
    showBackground = true,
    backgroundColor = 0xFF0E1612,
    widthDp = 860,
    heightDp = 790
)
@Composable
fun DraugrRaiderBossAllPreview() {
    val renderer = DraugrRaiderProposalsRenderer()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1612))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "BOSS DRAUGR BOJOVNÍK — 6 VIZUÁLNYCH NÁVRHOV BOSSA",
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
            DraugrPreviewCard(
                title = "B1. MŔTVY JARL (Dread Jarl)",
                subtitle = "Kráľovská zlatá koruna s rohmi, karmínový plášť, runový štít a obria dánska sekera",
                swatches = listOf(0xFF191D24, 0xFF4B5C6B, 0xFF991B1B, 0xFFD99A2B, 0xFF67E8F9),
                accentBorder = Color(0xFFEAB308),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, DraugrBossVariant.DREAD_JARL)
            }

            DraugrPreviewCard(
                title = "B2. HELHEIMSKÝ SMRTONOŠ (Helheim Death-Lord)",
                subtitle = "Rohatá lebka v železnej korune, spektrálne rebrá, kostený štít a tyrkysová sekera",
                swatches = listOf(0xFF0E151B, 0xFF283C46, 0xFFD4D2C5, 0xFF14B8A6, 0xFF99F6E4),
                accentBorder = Color(0xFF2DD4BF),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, DraugrBossVariant.HELHEIM_DEATHLORD)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DraugrPreviewCard(
                title = "B3. ĽADOVÝ THAN (Fimbulvetr Frost-Thane)",
                subtitle = "Ľadovcové rohy a ramenice, biely kožušinový plášť, krištáľový štít a mrazivá aura",
                swatches = listOf(0xFF0F1C2B, 0xFF2B4C6F, 0xFF7DD3FC, 0xFFE0F7FF, 0xFF38BDF8),
                accentBorder = Color(0xFF38BDF8),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, DraugrBossVariant.FROST_THANE)
            }

            DraugrPreviewCard(
                title = "B4. RUNOVÝ VOJVODCA (Seidr Rune-Warchief)",
                subtitle = "Čierna zbroj s fialovo-modrými runami, runový magický štít, iskriaca seidr sekera",
                swatches = listOf(0xFF131222, 0xFF312E59, 0xFF6366F1, 0xFFA855F7, 0xFF38BDF8),
                accentBorder = Color(0xFFA855F7),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, DraugrBossVariant.SEIDR_WARCHIEF)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DraugrPreviewCard(
                title = "B5. ŽELEZNÝ ŠTÍTONOŠ (Ironclad Shield-Breaker)",
                subtitle = "Ťažká mriežkovaná prilba, nýtované ramenice so šípmi, ostnatý štít-baranidlo",
                swatches = listOf(0xFF15181E, 0xFF3B4350, 0xFF7C8696, 0xFFB45309, 0xFFF97316),
                accentBorder = Color(0xFF94A3B8),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, DraugrBossVariant.IRONCLAD_BREAKER)
            }

            DraugrPreviewCard(
                title = "B6. MUSPELSKÝ NÁJAZDNÍK (Surtur's Ash-Reaver)",
                subtitle = "Sopečná zbroj s lávovými prasklinami, ohnivá koruna, magmový štít a žeravá sekera",
                swatches = listOf(0xFF160E0D, 0xFF3B1E18, 0xFFB91C1C, 0xFFF97316, 0xFFFEF08A),
                accentBorder = Color(0xFFFF5A1F),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, DraugrBossVariant.MUSPEL_REAVER)
            }
        }
    }
}

// --- Jednotlivé náhľady (6 bežných) ---

@Preview(name = "Bežný 1 - Draugr Bojovník (Klasik)", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrRaiderRegular1Preview() {
    val renderer = DraugrRaiderProposalsRenderer()
    SingleDraugrContainer {
        DraugrPreviewCard(
            title = "1. DRAUGR BOJOVNÍK (Classic Draugr Raider)",
            subtitle = "Modrosivá koža, hrdzavý spangenhelm, prasknutý okrúhly štít, bradatá sekera, bledomodré oči",
            swatches = listOf(0xFF1E262E, 0xFF4B5C6B, 0xFF8B5A3C, 0xFF6B4226, 0xFF67E8F9),
            accentBorder = Color(0xFF67E8F9)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, DraugrRegularVariant.CLASSIC_RAIDER)
        }
    }
}

@Preview(name = "Bežný 2 - Helheimský Kostýr", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrRaiderRegular2Preview() {
    val renderer = DraugrRaiderProposalsRenderer()
    SingleDraugrContainer {
        DraugrPreviewCard(
            title = "2. HELHEIMSKÝ KOSTÝR (Helheim Bone-Raider)",
            subtitle = "Odhalená lebka a presvitajúce rebrá, zotletý kostený štít, tyrkysová hmla duší",
            swatches = listOf(0xFF141D22, 0xFF354A54, 0xFFC8C4B2, 0xFF2DD4BF, 0xFF99F6E4),
            accentBorder = Color(0xFF2DD4BF)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, DraugrRegularVariant.HELHEIM_BONE)
        }
    }
}

@Preview(name = "Bežný 3 - Mrazivý Draugr", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrRaiderRegular3Preview() {
    val renderer = DraugrRaiderProposalsRenderer()
    SingleDraugrContainer {
        DraugrPreviewCard(
            title = "3. MRAZIVÝ DRAUGR (Niflheim Frost-Draugr)",
            subtitle = "Zľadovatená prilba a ramená, biela kožušina, cencúle v brade, kryštálová sekera",
            swatches = listOf(0xFF132030, 0xFF3A5A78, 0xFF93C5FD, 0xFFE0F2FE, 0xFF38BDF8),
            accentBorder = Color(0xFF38BDF8)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, DraugrRegularVariant.FROST_DRAUGR)
        }
    }
}

@Preview(name = "Bežný 4 - Močiarny Nájazdník", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrRaiderRegular4Preview() {
    val renderer = DraugrRaiderProposalsRenderer()
    SingleDraugrContainer {
        DraugrPreviewCard(
            title = "4. MOČIARNY NÁJAZDNÍK (Bog-Iron Draugr)",
            subtitle = "Rašelinová koža, machové chuchvalce na pleciach, zoxidovaný štít, jedovaté zelené oči",
            swatches = listOf(0xFF1A1E17, 0xFF414E38, 0xFF785233, 0xFF9C7A4C, 0xFFA3E635),
            accentBorder = Color(0xFF84CC16)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, DraugrRegularVariant.BOG_IRON)
        }
    }
}

@Preview(name = "Bežný 5 - Krúžkový Huskarl", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrRaiderRegular5Preview() {
    val renderer = DraugrRaiderProposalsRenderer()
    SingleDraugrContainer {
        DraugrPreviewCard(
            title = "5. KRÚŽKOVÝ HUSKARL (Rusted Huskarl)",
            subtitle = "Okuliarová prilba Gjermundbu, roztrhaný karmínový plášť, krúžková zbroj, ťažký štít",
            swatches = listOf(0xFF1C1F26, 0xFF4E5866, 0xFF7C2D2D, 0xFF9A6B42, 0xFF67E8F9),
            accentBorder = Color(0xFFDC2626)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, DraugrRegularVariant.RUSTED_HUSKARL)
        }
    }
}

@Preview(name = "Bežný 6 - Popolavý Draugr", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrRaiderRegular6Preview() {
    val renderer = DraugrRaiderProposalsRenderer()
    SingleDraugrContainer {
        DraugrPreviewCard(
            title = "6. POPOLAVÝ DRAUGR (Ashen Pyre-Draugr)",
            subtitle = "Zuhoľnatená koža s tlejúcimi škárami, spálený štít, rozžeravené ostrie sekery",
            swatches = listOf(0xFF181414, 0xFF3D3232, 0xFF8A3B1E, 0xFFF97316, 0xFFFDE047),
            accentBorder = Color(0xFFF97316)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, DraugrRegularVariant.ASHEN_PYRE)
        }
    }
}

// --- Jednotlivé náhľady (6 bossov) ---

@Preview(name = "Boss 1 - Mŕtvy Jarl", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrRaiderBoss1Preview() {
    val renderer = DraugrRaiderProposalsRenderer()
    SingleDraugrContainer {
        DraugrPreviewCard(
            title = "B1. MŔTVY JARL (Dread Jarl)",
            subtitle = "Kráľovská zlatá koruna s rohmi, karmínový plášť, runový štít a obria dánska sekera",
            swatches = listOf(0xFF191D24, 0xFF4B5C6B, 0xFF991B1B, 0xFFD99A2B, 0xFF67E8F9),
            accentBorder = Color(0xFFEAB308)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, DraugrBossVariant.DREAD_JARL)
        }
    }
}

@Preview(name = "Boss 2 - Helheimský Smrtonoš", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrRaiderBoss2Preview() {
    val renderer = DraugrRaiderProposalsRenderer()
    SingleDraugrContainer {
        DraugrPreviewCard(
            title = "B2. HELHEIMSKÝ SMRTONOŠ (Helheim Death-Lord)",
            subtitle = "Rohatá lebka v železnej korune, spektrálne rebrá, kostený štít a tyrkysová sekera",
            swatches = listOf(0xFF0E151B, 0xFF283C46, 0xFFD4D2C5, 0xFF14B8A6, 0xFF99F6E4),
            accentBorder = Color(0xFF2DD4BF)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, DraugrBossVariant.HELHEIM_DEATHLORD)
        }
    }
}

@Preview(name = "Boss 3 - Ľadový Than", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrRaiderBoss3Preview() {
    val renderer = DraugrRaiderProposalsRenderer()
    SingleDraugrContainer {
        DraugrPreviewCard(
            title = "B3. ĽADOVÝ THAN (Fimbulvetr Frost-Thane)",
            subtitle = "Ľadovcové rohy a ramenice, biely kožušinový plášť, krištáľový štít a mrazivá aura",
            swatches = listOf(0xFF0F1C2B, 0xFF2B4C6F, 0xFF7DD3FC, 0xFFE0F7FF, 0xFF38BDF8),
            accentBorder = Color(0xFF38BDF8)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, DraugrBossVariant.FROST_THANE)
        }
    }
}

@Preview(name = "Boss 4 - Runový Vojvodca", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrRaiderBoss4Preview() {
    val renderer = DraugrRaiderProposalsRenderer()
    SingleDraugrContainer {
        DraugrPreviewCard(
            title = "B4. RUNOVÝ VOJVODCA (Seidr Rune-Warchief)",
            subtitle = "Čierna zbroj s fialovo-modrými runami, runový magický štít, iskriaca seidr sekera",
            swatches = listOf(0xFF131222, 0xFF312E59, 0xFF6366F1, 0xFFA855F7, 0xFF38BDF8),
            accentBorder = Color(0xFFA855F7)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, DraugrBossVariant.SEIDR_WARCHIEF)
        }
    }
}

@Preview(name = "Boss 5 - Železný Štítonoš", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrRaiderBoss5Preview() {
    val renderer = DraugrRaiderProposalsRenderer()
    SingleDraugrContainer {
        DraugrPreviewCard(
            title = "B5. ŽELEZNÝ ŠTÍTONOŠ (Ironclad Shield-Breaker)",
            subtitle = "Ťažká mriežkovaná prilba, nýtované ramenice so šípmi, ostnatý štít-baranidlo",
            swatches = listOf(0xFF15181E, 0xFF3B4350, 0xFF7C8696, 0xFFB45309, 0xFFF97316),
            accentBorder = Color(0xFF94A3B8)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, DraugrBossVariant.IRONCLAD_BREAKER)
        }
    }
}

@Preview(name = "Boss 6 - Muspelský Nájazdník", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrRaiderBoss6Preview() {
    val renderer = DraugrRaiderProposalsRenderer()
    SingleDraugrContainer {
        DraugrPreviewCard(
            title = "B6. MUSPELSKÝ NÁJAZDNÍK (Surtur's Ash-Reaver)",
            subtitle = "Sopečná zbroj s lávovými prasklinami, ohnivá koruna, magmový štít a žeravá sekera",
            swatches = listOf(0xFF160E0D, 0xFF3B1E18, 0xFFB91C1C, 0xFFF97316, 0xFFFEF08A),
            accentBorder = Color(0xFFFF5A1F)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, DraugrBossVariant.MUSPEL_REAVER)
        }
    }
}

@Composable
private fun SingleDraugrContainer(content: @Composable () -> Unit) {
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
private fun DraugrPreviewCard(
    title: String,
    subtitle: String,
    swatches: List<Long>,
    accentBorder: Color,
    modifier: Modifier = Modifier,
    drawWarrior: (Canvas, Float, Float, Float) -> Unit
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

                // Jemný zemitý podklad na tmavom severskom pozadí
                val groundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#1D2E25")
                    style = Paint.Style.FILL
                }
                nativeCanvas.drawOval(
                    RectF(w * 0.16f, h * 0.67f, w * 0.84f, h * 0.91f),
                    groundPaint
                )

                val spriteSize = minOf(w * 0.42f, h * 0.84f)
                drawWarrior(nativeCanvas, w * 0.48f, h * 0.55f, spriteSize)
            }
        }
    }
}

enum class DraugrRegularVariant {
    CLASSIC_RAIDER,
    HELHEIM_BONE,
    FROST_DRAUGR,
    BOG_IRON,
    RUSTED_HUSKARL,
    ASHEN_PYRE
}

enum class DraugrBossVariant {
    DREAD_JARL,
    HELHEIM_DEATHLORD,
    FROST_THANE,
    SEIDR_WARCHIEF,
    IRONCLAD_BREAKER,
    MUSPEL_REAVER
}

private data class DraugrPalette(
    val outline: Int,
    val skinBase: Int,
    val skinShadow: Int,
    val tunicBase: Int,
    val tunicDark: Int,
    val tunicLight: Int,
    val furBase: Int,
    val furShadow: Int,
    val metalDark: Int,
    val metalBase: Int,
    val metalHighlight: Int,
    val rustOrTrim: Int,
    val shieldWood: Int,
    val shieldWoodDark: Int,
    val shieldRim: Int,
    val capeBase: Int,
    val capeShadow: Int,
    val beardBase: Int,
    val beardHighlight: Int,
    val eyeGlow: Int,
    val eyeCore: Int,
    val auraColor: Int = 0
)

/**
 * Procedurálny 2D cel-shaded renderer pre 6 bežných a 6 boss návrhov Draugr Bojovníka.
 */
class DraugrRaiderProposalsRenderer {

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val path = Path()
    private val accentPath = Path()
    private val rect = RectF()

    fun drawRegular(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        spriteSize: Float,
        variant: DraugrRegularVariant
    ) {
        val pal = regularPalette(variant)
        val u = spriteSize / 100f

        canvas.save()
        canvas.translate(cx, cy)

        // 0. Tieň na zemi + jemná spektrálna hmla / efekty
        drawGroundShadow(canvas, u, scaleX = 1.0f, auraColor = pal.auraColor, isBoss = false)
        if (variant == DraugrRegularVariant.HELHEIM_BONE) {
            drawSpectralMistWisps(canvas, u, pal.eyeGlow, isBoss = false)
        } else if (variant == DraugrRegularVariant.ASHEN_PYRE) {
            drawFloatingEmbers(canvas, u, pal.eyeGlow, pal.eyeCore, isBoss = false)
        } else if (variant == DraugrRegularVariant.FROST_DRAUGR) {
            drawFrostSparkles(canvas, u, pal.eyeGlow, isBoss = false)
        }

        // 1. Potrhaný zadný plášť (výraznejší pri Huskarlovi a Mrazivom)
        drawTatteredCape(
            canvas, u, pal,
            isBoss = false,
            wideCape = variant == DraugrRegularVariant.RUSTED_HUSKARL || variant == DraugrRegularVariant.FROST_DRAUGR,
            trimColor = if (variant == DraugrRegularVariant.RUSTED_HUSKARL) pal.rustOrTrim else 0
        )

        // 2. Zadná ruka a bradatá sekera zdvihnutá za/nad plecom v útočnom postoji
        drawAxeArmAndWeapon(
            canvas, u, pal,
            isBoss = false,
            isFrostBlade = variant == DraugrRegularVariant.FROST_DRAUGR,
            isMagmaBlade = variant == DraugrRegularVariant.ASHEN_PYRE,
            isSpectralBlade = variant == DraugrRegularVariant.HELHEIM_BONE,
            isMossy = variant == DraugrRegularVariant.BOG_IRON,
            isRuneBlade = false
        )

        // 3. Nohy v zvetraných kožených čižmách a omotávkach
        drawLegs(canvas, u, pal, isBoss = false)

        // 4. Trup (zhrbený nemŕtvy postoj dopredu)
        canvas.save()
        canvas.rotate(6.5f)
        drawTorso(
            canvas, u, pal,
            isBoss = false,
            showExposedRibs = variant == DraugrRegularVariant.HELHEIM_BONE,
            showChainmail = variant == DraugrRegularVariant.RUSTED_HUSKARL,
            showMagmaCracks = variant == DraugrRegularVariant.ASHEN_PYRE,
            showMoss = variant == DraugrRegularVariant.BOG_IRON,
            showRunes = false,
            showWarHorn = false
        )

        // 5. Potrhaný kožušinový golier / plecia
        drawShoulderFurAndPauldrons(
            canvas, u, pal,
            isBoss = false,
            hasIceSpikes = variant == DraugrRegularVariant.FROST_DRAUGR,
            hasMossClumps = variant == DraugrRegularVariant.BOG_IRON,
            hasMetalPauldrons = variant == DraugrRegularVariant.RUSTED_HUSKARL,
            hasSpikesAndArrows = false,
            hasBoneSpikes = variant == DraugrRegularVariant.HELHEIM_BONE
        )

        // 6. Hlava (tvár/lebka, brada, svietiace oči, prilba)
        drawRegularHead(canvas, u, pal, variant)

        // 7. Predná ruka a prasknutý okrúhly vikingský štít
        drawShieldArmAndShield(
            canvas, u, pal,
            isBoss = false,
            hasCracks = variant == DraugrRegularVariant.CLASSIC_RAIDER || variant == DraugrRegularVariant.ASHEN_PYRE || variant == DraugrRegularVariant.HELHEIM_BONE,
            hasArrowEmbedded = variant == DraugrRegularVariant.CLASSIC_RAIDER,
            hasIceCrust = variant == DraugrRegularVariant.FROST_DRAUGR,
            hasMoss = variant == DraugrRegularVariant.BOG_IRON,
            hasCrossPaint = variant == DraugrRegularVariant.RUSTED_HUSKARL,
            hasSkullEmblem = variant == DraugrRegularVariant.HELHEIM_BONE,
            hasMagmaCracks = variant == DraugrRegularVariant.ASHEN_PYRE,
            hasRuneRing = false,
            hasSpikedRim = false
        )

        canvas.restore()
        canvas.restore()
    }

    fun drawBoss(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        spriteSize: Float,
        variant: DraugrBossVariant
    ) {
        val pal = bossPalette(variant)
        val u = (spriteSize * 0.96f) / 100f

        canvas.save()
        canvas.translate(cx, cy + 1f * u)

        // 0. Mocná boss aura pod nohami + efekty okolo siluety
        drawGroundShadow(canvas, u, scaleX = 1.24f, auraColor = pal.auraColor, isBoss = true)
        when (variant) {
            DraugrBossVariant.HELHEIM_DEATHLORD -> drawSpectralMistWisps(canvas, u, pal.eyeGlow, isBoss = true)
            DraugrBossVariant.MUSPEL_REAVER -> drawFloatingEmbers(canvas, u, pal.eyeGlow, pal.eyeCore, isBoss = true)
            DraugrBossVariant.FROST_THANE -> drawFrostSparkles(canvas, u, pal.eyeGlow, isBoss = true)
            DraugrBossVariant.SEIDR_WARCHIEF -> drawRuneSparks(canvas, u, pal.eyeGlow, pal.rustOrTrim)
            DraugrBossVariant.DREAD_JARL -> drawSpectralMistWisps(canvas, u, pal.eyeGlow, isBoss = true)
            DraugrBossVariant.IRONCLAD_BREAKER -> drawDustCloud(canvas, u)
        }

        // 1. Majestátny roztrhaný kráľovský/vojnový plášť
        drawTatteredCape(
            canvas, u, pal,
            isBoss = true,
            wideCape = true,
            trimColor = if (variant == DraugrBossVariant.DREAD_JARL || variant == DraugrBossVariant.SEIDR_WARCHIEF) pal.rustOrTrim else 0
        )

        // 2. Zadná ruka a gigantická boss sekera
        drawAxeArmAndWeapon(
            canvas, u, pal,
            isBoss = true,
            isFrostBlade = variant == DraugrBossVariant.FROST_THANE,
            isMagmaBlade = variant == DraugrBossVariant.MUSPEL_REAVER,
            isSpectralBlade = variant == DraugrBossVariant.HELHEIM_DEATHLORD,
            isMossy = false,
            isRuneBlade = variant == DraugrBossVariant.DREAD_JARL || variant == DraugrBossVariant.SEIDR_WARCHIEF
        )

        // 3. Ťažké obrnené nohy bossa
        drawLegs(canvas, u, pal, isBoss = true)

        // 4. Široký mohutný trup bossa
        canvas.save()
        canvas.rotate(4.5f)
        drawTorso(
            canvas, u, pal,
            isBoss = true,
            showExposedRibs = variant == DraugrBossVariant.HELHEIM_DEATHLORD,
            showChainmail = variant == DraugrBossVariant.DREAD_JARL || variant == DraugrBossVariant.IRONCLAD_BREAKER,
            showMagmaCracks = variant == DraugrBossVariant.MUSPEL_REAVER,
            showMoss = false,
            showRunes = variant == DraugrBossVariant.SEIDR_WARCHIEF,
            showWarHorn = variant == DraugrBossVariant.DREAD_JARL
        )

        // 5. Masívne plecia, kožušina a zbroj
        drawShoulderFurAndPauldrons(
            canvas, u, pal,
            isBoss = true,
            hasIceSpikes = variant == DraugrBossVariant.FROST_THANE,
            hasMossClumps = false,
            hasMetalPauldrons = true,
            hasSpikesAndArrows = variant == DraugrBossVariant.IRONCLAD_BREAKER,
            hasBoneSpikes = variant == DraugrBossVariant.HELHEIM_DEATHLORD
        )

        // 6. Korunovaná / rohatá hlava bossa
        drawBossHead(canvas, u, pal, variant)

        // 7. Masívny boss štít v prednej ruke
        drawShieldArmAndShield(
            canvas, u, pal,
            isBoss = true,
            hasCracks = variant == DraugrBossVariant.DREAD_JARL || variant == DraugrBossVariant.MUSPEL_REAVER || variant == DraugrBossVariant.IRONCLAD_BREAKER,
            hasArrowEmbedded = variant == DraugrBossVariant.IRONCLAD_BREAKER,
            hasIceCrust = variant == DraugrBossVariant.FROST_THANE,
            hasMoss = false,
            hasCrossPaint = variant == DraugrBossVariant.DREAD_JARL,
            hasSkullEmblem = variant == DraugrBossVariant.HELHEIM_DEATHLORD,
            hasMagmaCracks = variant == DraugrBossVariant.MUSPEL_REAVER,
            hasRuneRing = variant == DraugrBossVariant.SEIDR_WARCHIEF || variant == DraugrBossVariant.DREAD_JARL,
            hasSpikedRim = variant == DraugrBossVariant.IRONCLAD_BREAKER || variant == DraugrBossVariant.MUSPEL_REAVER
        )

        canvas.restore()
        canvas.restore()
    }

    // -------------------------------------------------------------------------
    // ZDIELANÉ KRESLIACE ČASTI
    // -------------------------------------------------------------------------

    private fun drawGroundShadow(canvas: Canvas, u: Float, scaleX: Float, auraColor: Int, isBoss: Boolean) {
        if (auraColor != 0) {
            val rx = (if (isBoss) 42f else 30f) * u
            val cy = 41.5f * u
            auraPaint.shader = RadialGradient(
                0f, cy, rx,
                intArrayOf(
                    withAlpha(auraColor, if (isBoss) 115 else 65),
                    withAlpha(auraColor, if (isBoss) 48 else 22),
                    AndroidColor.TRANSPARENT
                ),
                floatArrayOf(0f, 0.62f, 1f),
                Shader.TileMode.CLAMP
            )
            rect.set(-rx, cy - rx * 0.28f, rx, cy + rx * 0.28f)
            canvas.drawOval(rect, auraPaint)
            auraPaint.shader = null

            if (isBoss) {
                strokePaint.color = withAlpha(auraColor, 130)
                strokePaint.strokeWidth = 1.6f * u
                rect.set(-rx * 0.82f, cy - rx * 0.21f, rx * 0.82f, cy + rx * 0.21f)
                canvas.drawOval(rect, strokePaint)
            }
        }

        fillPaint.color = AndroidColor.parseColor("#77060A0E")
        rect.set(-28f * u * scaleX, 37.5f * u, 28f * u * scaleX, 46.5f * u)
        canvas.drawOval(rect, fillPaint)
    }

    private fun drawTatteredCape(
        canvas: Canvas,
        u: Float,
        pal: DraugrPalette,
        isBoss: Boolean,
        wideCape: Boolean,
        trimColor: Int
    ) {
        val reach = if (isBoss) -46f else if (wideCape) -39f else -31f
        val bottom = if (isBoss) 34f else 28f

        path.reset()
        path.moveTo(-10f * u, -18f * u)
        path.quadTo((reach * 0.55f) * u, -4f * u, reach * u, (bottom - 4f) * u)
        // Roztrhaný zubatý spodný okraj plášťa
        path.lineTo((reach + 7f) * u, (bottom + 5f) * u)
        path.lineTo((reach + 12f) * u, (bottom - 2f) * u)
        path.lineTo((reach + 18f) * u, (bottom + 7f) * u)
        path.lineTo((reach + 24f) * u, (bottom - 1f) * u)
        path.lineTo(-4f * u, (bottom + 3f) * u)
        path.lineTo(-2f * u, -12f * u)
        path.close()
        fillPaint.color = pal.capeBase
        canvas.drawPath(path, fillPaint)

        // Vnútorný tieň plášťa
        accentPath.reset()
        accentPath.moveTo(-8f * u, -13f * u)
        accentPath.quadTo((reach * 0.45f) * u, 4f * u, (reach + 8f) * u, (bottom + 1f) * u)
        accentPath.lineTo(-4f * u, (bottom + 2f) * u)
        accentPath.close()
        fillPaint.color = pal.capeShadow
        canvas.drawPath(accentPath, fillPaint)

        if (trimColor != 0) {
            strokePaint.color = trimColor
            strokePaint.strokeWidth = (if (isBoss) 2.2f else 1.5f) * u
            accentPath.reset()
            accentPath.moveTo((reach + 2f) * u, (bottom - 3f) * u)
            accentPath.lineTo((reach + 7f) * u, (bottom + 4f) * u)
            accentPath.lineTo((reach + 12f) * u, (bottom - 2f) * u)
            accentPath.lineTo((reach + 18f) * u, (bottom + 6f) * u)
            canvas.drawPath(accentPath, strokePaint)
        }

        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.6f * u
        canvas.drawPath(path, strokePaint)
    }

    private fun drawLegs(canvas: Canvas, u: Float, pal: DraugrPalette, isBoss: Boolean) {
        val wMul = if (isBoss) 1.24f else 1.0f
        // Zadná noha (vpredu v kroku)
        drawSingleLeg(
            canvas, u,
            hipX = 5.5f * u * wMul, hipY = 14f * u,
            footX = 13.5f * u * wMul, footY = 40.5f * u,
            trouserColor = pal.tunicDark,
            bootColor = pal.metalDark,
            trimColor = pal.furShadow,
            outline = pal.outline,
            thickness = 5.2f * wMul,
            isBoss = isBoss,
            kneeGuardColor = if (isBoss) pal.metalBase else 0
        )
        // Predná noha (vzadu oporná)
        drawSingleLeg(
            canvas, u,
            hipX = -5.5f * u * wMul, hipY = 14f * u,
            footX = -12.5f * u * wMul, footY = 40.0f * u,
            trouserColor = pal.tunicBase,
            bootColor = pal.metalDark,
            trimColor = pal.furBase,
            outline = pal.outline,
            thickness = 5.4f * wMul,
            isBoss = isBoss,
            kneeGuardColor = if (isBoss) pal.metalBase else 0
        )
    }

    private fun drawSingleLeg(
        canvas: Canvas,
        u: Float,
        hipX: Float,
        hipY: Float,
        footX: Float,
        footY: Float,
        trouserColor: Int,
        bootColor: Int,
        trimColor: Int,
        outline: Int,
        thickness: Float,
        isBoss: Boolean,
        kneeGuardColor: Int
    ) {
        val kneeX = (hipX + footX) * 0.5f + 2.2f * u
        val kneeY = (hipY + footY) * 0.5f
        val hw = thickness * u

        // Stehno
        path.reset()
        path.moveTo(hipX - hw * 0.9f, hipY)
        path.lineTo(hipX + hw * 0.9f, hipY)
        path.lineTo(kneeX + hw * 0.8f, kneeY)
        path.lineTo(kneeX - hw * 0.8f, kneeY)
        path.close()
        fillPaint.color = trouserColor
        canvas.drawPath(path, fillPaint)
        strokePaint.color = outline
        strokePaint.strokeWidth = 1.5f * u
        canvas.drawPath(path, strokePaint)

        // Čižma a omotávky
        path.reset()
        path.moveTo(kneeX - hw * 0.78f, kneeY)
        path.lineTo(kneeX + hw * 0.78f, kneeY)
        path.lineTo(footX + hw * 0.7f, footY - 3.5f * u)
        path.lineTo(footX + hw * 1.45f, footY - 1.5f * u)
        path.quadTo(footX + hw * 1.55f, footY + 2.5f * u, footX - hw * 0.8f, footY + 2.2f * u)
        path.lineTo(footX - hw * 0.85f, footY - 3.0f * u)
        path.close()
        fillPaint.color = bootColor
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)

        // Kožušinový lem čižmy alebo nákolenník
        if (isBoss && kneeGuardColor != 0) {
            fillPaint.color = kneeGuardColor
            rect.set(kneeX - hw * 0.95f, kneeY - 3.2f * u, kneeX + hw * 1.05f, kneeY + 3.4f * u)
            canvas.drawRoundRect(rect, 2f * u, 2f * u, fillPaint)
            canvas.drawRoundRect(rect, 2f * u, 2f * u, strokePaint)
        } else {
            fillPaint.color = trimColor
            rect.set(kneeX - hw * 0.9f, kneeY - 1.8f * u, kneeX + hw * 0.95f, kneeY + 2.6f * u)
            canvas.drawRoundRect(rect, 1.5f * u, 1.5f * u, fillPaint)
            canvas.drawRoundRect(rect, 1.5f * u, 1.5f * u, strokePaint)
        }
    }

    private fun drawTorso(
        canvas: Canvas,
        u: Float,
        pal: DraugrPalette,
        isBoss: Boolean,
        showExposedRibs: Boolean,
        showChainmail: Boolean,
        showMagmaCracks: Boolean,
        showMoss: Boolean,
        showRunes: Boolean,
        showWarHorn: Boolean
    ) {
        val w = if (isBoss) 1.28f else 1.0f

        // Hlavná silueta trupu (vikingská bojová tunika / brnenie)
        path.reset()
        path.moveTo(-14.5f * u * w, -16.5f * u)
        path.lineTo(14.0f * u * w, -16.0f * u)
        path.lineTo(13.5f * u * w, 12.5f * u)
        path.lineTo(16.5f * u * w, 23.0f * u)
        path.lineTo(9.0f * u * w, 20.5f * u)
        path.lineTo(2.0f * u * w, 24.5f * u)
        path.lineTo(-6.5f * u * w, 21.0f * u)
        path.lineTo(-15.5f * u * w, 23.5f * u)
        path.lineTo(-13.0f * u * w, 12.0f * u)
        path.close()
        fillPaint.color = pal.tunicBase
        canvas.drawPath(path, fillPaint)

        // Predný svetlejší panel hrude
        accentPath.reset()
        accentPath.moveTo(-2f * u * w, -15.5f * u)
        accentPath.lineTo(13.2f * u * w, -15.2f * u)
        accentPath.lineTo(12.8f * u * w, 11.5f * u)
        accentPath.lineTo(-1.5f * u * w, 11.5f * u)
        accentPath.close()
        fillPaint.color = pal.tunicLight
        canvas.drawPath(accentPath, fillPaint)

        // Špeciálne detaily trupu podľa variantu
        if (showChainmail) {
            strokePaint.color = pal.metalHighlight
            strokePaint.strokeWidth = 1.0f * u
            for (row in 0..3) {
                val ry = (-10f + row * 5.2f) * u
                for (col in -2..2) {
                    val rx = (col * 4.5f * w + (if (row % 2 == 0) 0f else 2.2f)) * u
                    canvas.drawCircle(rx, ry, 1.5f * u, strokePaint)
                }
            }
        }

        if (showExposedRibs) {
            // Tmavý dutý hrudný kôš so žiariacim jadrom
            fillPaint.color = pal.outline
            rect.set(-7.5f * u * w, -11.5f * u, 9.5f * u * w, 5.5f * u)
            canvas.drawRoundRect(rect, 4f * u, 4f * u, fillPaint)

            fillPaint.color = withAlpha(pal.eyeGlow, 150)
            canvas.drawOval(RectF(-4.5f * u * w, -8.5f * u, 6.5f * u * w, 2.5f * u), fillPaint)

            // Rebrá
            strokePaint.color = pal.beardHighlight
            strokePaint.strokeWidth = 2.0f * u
            for (i in 0..2) {
                val ry = (-8.0f + i * 4.6f) * u
                canvas.drawLine(-6.5f * u * w, ry, 0.5f * u * w, ry + 1.2f * u, strokePaint)
                canvas.drawLine(8.5f * u * w, ry, 2.2f * u * w, ry + 1.2f * u, strokePaint)
            }
        }

        if (showMagmaCracks) {
            strokePaint.color = pal.eyeGlow
            strokePaint.strokeWidth = 1.8f * u
            accentPath.reset()
            accentPath.moveTo(-6f * u * w, -11f * u)
            accentPath.lineTo(-1f * u * w, -5f * u)
            accentPath.lineTo(5f * u * w, -8f * u)
            accentPath.moveTo(-1f * u * w, -5f * u)
            accentPath.lineTo(2f * u * w, 3f * u)
            accentPath.lineTo(8f * u * w, 6f * u)
            canvas.drawPath(accentPath, strokePaint)

            strokePaint.color = pal.eyeCore
            strokePaint.strokeWidth = 0.9f * u
            canvas.drawPath(accentPath, strokePaint)
        }

        if (showRunes) {
            // Seidr žiariaca runa na hrudnom pláte
            strokePaint.color = pal.eyeGlow
            strokePaint.strokeWidth = 1.9f * u
            canvas.drawLine(1.5f * u, -11f * u, 1.5f * u, 5f * u, strokePaint)
            canvas.drawLine(1.5f * u, -9f * u, 7f * u, -4.5f * u, strokePaint)
            canvas.drawLine(1.5f * u, -3f * u, -4f * u, 1.5f * u, strokePaint)
            canvas.drawLine(1.5f * u, -1f * u, 6.5f * u, 3.5f * u, strokePaint)
        }

        if (showMoss) {
            fillPaint.color = AndroidColor.parseColor("#4D6B2A")
            canvas.drawCircle(-7f * u, -6f * u, 4.2f * u, fillPaint)
            canvas.drawCircle(-4f * u, -3f * u, 3.3f * u, fillPaint)
            canvas.drawCircle(6f * u, 2f * u, 3.2f * u, fillPaint)
        }

        // Diagonálny kožený / železný popruh
        strokePaint.color = pal.metalDark
        strokePaint.strokeWidth = (if (isBoss) 5.0f else 3.8f) * u
        canvas.drawLine(-12f * u * w, -14f * u, 11.5f * u * w, 9.5f * u, strokePaint)

        // Opasok + železná/zlatá pracka
        fillPaint.color = pal.metalDark
        rect.set(-14.2f * u * w, 8.8f * u, 14.2f * u * w, 14.5f * u)
        canvas.drawRect(rect, fillPaint)
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.5f * u
        canvas.drawRect(rect, strokePaint)

        fillPaint.color = pal.rustOrTrim
        rect.set(-2.5f * u * w, 8.0f * u, 6.5f * u * w, 15.2f * u)
        canvas.drawRoundRect(rect, 1.5f * u, 1.5f * u, fillPaint)
        canvas.drawRoundRect(rect, 1.5f * u, 1.5f * u, strokePaint)

        // Vojnový roh pri opasku (Dread Jarl)
        if (showWarHorn) {
            accentPath.reset()
            accentPath.moveTo(10f * u * w, 11.5f * u)
            accentPath.quadTo(20f * u * w, 13f * u, 23f * u * w, 21f * u)
            accentPath.lineTo(18.5f * u * w, 23.5f * u)
            accentPath.quadTo(15f * u * w, 16.5f * u, 8.5f * u * w, 15f * u)
            accentPath.close()
            fillPaint.color = AndroidColor.parseColor("#DDD3BE")
            canvas.drawPath(accentPath, fillPaint)
            canvas.drawPath(accentPath, strokePaint)
            // Zlaté krúžky na rohu
            strokePaint.color = pal.rustOrTrim
            strokePaint.strokeWidth = 1.8f * u
            canvas.drawLine(18.5f * u * w, 19.5f * u, 22.2f * u * w, 18.0f * u, strokePaint)
        }

        // Vonkajší obrys trupu
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.6f * u
        canvas.drawPath(path, strokePaint)
    }

    private fun drawShoulderFurAndPauldrons(
        canvas: Canvas,
        u: Float,
        pal: DraugrPalette,
        isBoss: Boolean,
        hasIceSpikes: Boolean,
        hasMossClumps: Boolean,
        hasMetalPauldrons: Boolean,
        hasSpikesAndArrows: Boolean,
        hasBoneSpikes: Boolean
    ) {
        val w = if (isBoss) 1.30f else 1.05f

        // Potrhaný kožušinový golier cez plecia
        path.reset()
        path.moveTo(-19f * u * w, -11.5f * u)
        path.quadTo(-16f * u * w, -20.5f * u, -3f * u * w, -19.5f * u)
        path.lineTo(11f * u * w, -19.0f * u)
        path.quadTo(19f * u * w, -16.5f * u, 17f * u * w, -9.0f * u)
        path.lineTo(11f * u * w, -11.5f * u)
        path.lineTo(7f * u * w, -5.5f * u)
        path.lineTo(1.5f * u * w, -10.5f * u)
        path.lineTo(-4.5f * u * w, -5.0f * u)
        path.lineTo(-10.5f * u * w, -10.2f * u)
        path.lineTo(-15.5f * u * w, -6.2f * u)
        path.close()
        fillPaint.color = pal.furBase
        canvas.drawPath(path, fillPaint)

        // Tieň kožušiny
        accentPath.reset()
        accentPath.moveTo(-17.5f * u * w, -10.8f * u)
        accentPath.lineTo(-10.5f * u * w, -10.2f * u)
        accentPath.lineTo(-4.5f * u * w, -5.0f * u)
        accentPath.lineTo(1.5f * u * w, -10.5f * u)
        accentPath.lineTo(7f * u * w, -5.5f * u)
        accentPath.lineTo(15.5f * u * w, -9.5f * u)
        accentPath.lineTo(11.5f * u * w, -13.5f * u)
        accentPath.lineTo(-12.5f * u * w, -14.0f * u)
        accentPath.close()
        fillPaint.color = pal.furShadow
        canvas.drawPath(accentPath, fillPaint)

        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.6f * u
        canvas.drawPath(path, strokePaint)

        // Kovové ramenice (pauldrons)
        if (hasMetalPauldrons) {
            val pw = if (isBoss) 11.5f else 8.5f
            val ph = if (isBoss) 8.5f else 6.2f
            // Ľavé plece (bližšie k divákovi)
            drawPauldronPlate(canvas, -15.5f * u * w, -14.0f * u, pw * u, ph * u, pal, u, isBoss)
            // Pravé plece (vzdialenejšie)
            drawPauldronPlate(canvas, 13.5f * u * w, -13.5f * u, (pw * 0.85f) * u, (ph * 0.85f) * u, pal, u, isBoss)
        }

        // Ľadové kryštály na pleciach
        if (hasIceSpikes) {
            val scale = if (isBoss) 1.35f else 0.95f
            drawCrystalSpike(canvas, -16f * u * w, -16f * u, -25f * u * w, -31f * u * scale, 6f * u, pal.metalHighlight, pal.eyeGlow, pal.outline, u)
            drawCrystalSpike(canvas, -11f * u * w, -18f * u, -15f * u * w, -35f * u * scale, 5.5f * u, pal.metalHighlight, pal.eyeGlow, pal.outline, u)
            drawCrystalSpike(canvas, 13f * u * w, -17f * u, 21f * u * w, -29f * u * scale, 5f * u, pal.metalHighlight, pal.eyeGlow, pal.outline, u)
        }

        // Kostené hroty na ramenách
        if (hasBoneSpikes) {
            val scale = if (isBoss) 1.3f else 0.9f
            drawCrystalSpike(canvas, -16f * u * w, -15f * u, -26f * u * w, -28f * u * scale, 5.2f * u, pal.beardHighlight, pal.beardBase, pal.outline, u)
            drawCrystalSpike(canvas, 14f * u * w, -15f * u, 23f * u * w, -26f * u * scale, 4.8f * u, pal.beardHighlight, pal.beardBase, pal.outline, u)
        }

        // Machové chuchvalce na pleciach
        if (hasMossClumps) {
            fillPaint.color = AndroidColor.parseColor("#5C7A32")
            canvas.drawCircle(-15f * u * w, -16f * u, 5.2f * u, fillPaint)
            canvas.drawCircle(-10f * u * w, -18.5f * u, 4.2f * u, fillPaint)
            canvas.drawCircle(13f * u * w, -16.5f * u, 4.4f * u, fillPaint)
            strokePaint.color = pal.outline
            strokePaint.strokeWidth = 1.2f * u
            canvas.drawCircle(-15f * u * w, -16f * u, 5.2f * u, strokePaint)
        }

        // Zlomené šípy zabodnuté v ramenici (Ironclad Breaker)
        if (hasSpikesAndArrows) {
            strokePaint.color = AndroidColor.parseColor("#A67C52")
            strokePaint.strokeWidth = 2.0f * u
            canvas.drawLine(-18f * u * w, -18f * u, -29f * u * w, -30f * u, strokePaint)
            canvas.drawLine(-11f * u * w, -20f * u, -17f * u * w, -33f * u, strokePaint)
            fillPaint.color = AndroidColor.parseColor("#B91C1C")
            canvas.drawCircle(-29f * u * w, -30f * u, 2.4f * u, fillPaint)
            canvas.drawCircle(-17f * u * w, -33f * u, 2.2f * u, fillPaint)
        }
    }

    private fun drawPauldronPlate(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        pal: DraugrPalette,
        u: Float,
        isBoss: Boolean
    ) {
        rect.set(cx - rx, cy - ry, cx + rx, cy + ry)
        fillPaint.color = pal.metalBase
        canvas.drawOval(rect, fillPaint)

        // Horný odlesk
        rect.set(cx - rx * 0.65f, cy - ry * 0.72f, cx + rx * 0.55f, cy - ry * 0.08f)
        fillPaint.color = pal.metalHighlight
        canvas.drawOval(rect, fillPaint)

        // Obrys
        rect.set(cx - rx, cy - ry, cx + rx, cy + ry)
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.6f * u
        canvas.drawOval(rect, strokePaint)

        // Nýty alebo ostrý hrot
        fillPaint.color = pal.rustOrTrim
        canvas.drawCircle(cx - rx * 0.45f, cy + ry * 0.25f, 1.3f * u, fillPaint)
        canvas.drawCircle(cx + rx * 0.45f, cy + ry * 0.25f, 1.3f * u, fillPaint)
        if (isBoss) {
            canvas.drawCircle(cx, cy - ry * 0.1f, 1.5f * u, fillPaint)
        }
    }

    private fun drawCrystalSpike(
        canvas: Canvas,
        bx: Float,
        by: Float,
        tx: Float,
        ty: Float,
        halfBase: Float,
        lightColor: Int,
        darkColor: Int,
        outline: Int,
        u: Float
    ) {
        path.reset()
        path.moveTo(bx - halfBase * 0.7f, by + halfBase * 0.4f)
        path.lineTo(tx, ty)
        path.lineTo(bx + halfBase * 0.8f, by - halfBase * 0.2f)
        path.close()
        fillPaint.color = darkColor
        canvas.drawPath(path, fillPaint)

        accentPath.reset()
        accentPath.moveTo(bx - halfBase * 0.6f, by + halfBase * 0.35f)
        accentPath.lineTo(tx, ty)
        accentPath.lineTo(bx + halfBase * 0.1f, by + halfBase * 0.1f)
        accentPath.close()
        fillPaint.color = lightColor
        canvas.drawPath(accentPath, fillPaint)

        strokePaint.color = outline
        strokePaint.strokeWidth = 1.4f * u
        canvas.drawPath(path, strokePaint)
    }

    // -------------------------------------------------------------------------
    // HLAVA — BEŽNÝ NEPRIATEĽ (6 VARIANT)
    // -------------------------------------------------------------------------

    private fun drawRegularHead(
        canvas: Canvas,
        u: Float,
        pal: DraugrPalette,
        variant: DraugrRegularVariant
    ) {
        canvas.save()
        canvas.translate(2.5f * u, -29.5f * u)

        if (variant == DraugrRegularVariant.HELHEIM_BONE) {
            drawSkullHead(canvas, u, pal, isBoss = false)
            // Prasknutá železná obrúč na čele
            path.reset()
            path.moveTo(-10f * u, -4.5f * u)
            path.quadTo(1f * u, -8f * u, 11.5f * u, -4.2f * u)
            path.lineTo(11f * u, -1.5f * u)
            path.quadTo(1f * u, -5f * u, -9.8f * u, -1.5f * u)
            path.close()
            fillPaint.color = pal.metalBase
            canvas.drawPath(path, fillPaint)
            strokePaint.color = pal.outline
            strokePaint.strokeWidth = 1.5f * u
            canvas.drawPath(path, strokePaint)
            canvas.restore()
            return
        }

        // 1. Zvetraná modrosivá / nemŕtva tvár
        fillPaint.color = pal.skinBase
        canvas.drawCircle(1.0f * u, 1.5f * u, 10.6f * u, fillPaint)

        // Tieň líca a prepadnutá tvár
        accentPath.reset()
        rect.set(-9.5f * u, -9.0f * u, 11.5f * u, 12.0f * u)
        accentPath.addArc(rect, 115f, 115f)
        fillPaint.color = pal.skinShadow
        canvas.drawPath(accentPath, fillPaint)

        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.6f * u
        canvas.drawCircle(1.0f * u, 1.5f * u, 10.6f * u, strokePaint)

        // 2. Zvetraná / rozstrapkaná brada (s cencúľmi pre Frost)
        drawDraugrBeard(
            canvas, u, pal,
            isBoss = false,
            hasIcicles = variant == DraugrRegularVariant.FROST_DRAUGR
        )

        // 3. Žiariace nemŕtve oči
        drawGlowingEye(canvas, 6.2f * u, 1.0f * u, 2.5f * u, pal.eyeGlow, pal.eyeCore, pal.outline, u)
        // Prísne mŕtve obočie
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.8f * u
        canvas.drawLine(3.0f * u, -2.2f * u, 9.8f * u, -0.8f * u, strokePaint)

        // 4. Prilba podľa variantu
        when (variant) {
            DraugrRegularVariant.CLASSIC_RAIDER -> {
                drawSpangenhelm(canvas, u, pal, hasCrack = true, hasBrokenHorn = false, hasSpectacleGuard = false, hasMoss = false, hasIceCrest = false)
            }
            DraugrRegularVariant.FROST_DRAUGR -> {
                drawSpangenhelm(canvas, u, pal, hasCrack = false, hasBrokenHorn = false, hasSpectacleGuard = false, hasMoss = false, hasIceCrest = true)
            }
            DraugrRegularVariant.BOG_IRON -> {
                drawSpangenhelm(canvas, u, pal, hasCrack = true, hasBrokenHorn = false, hasSpectacleGuard = false, hasMoss = true, hasIceCrest = false)
            }
            DraugrRegularVariant.RUSTED_HUSKARL -> {
                drawSpangenhelm(canvas, u, pal, hasCrack = false, hasBrokenHorn = false, hasSpectacleGuard = true, hasMoss = false, hasIceCrest = false)
            }
            DraugrRegularVariant.ASHEN_PYRE -> {
                drawSpangenhelm(canvas, u, pal, hasCrack = true, hasBrokenHorn = true, hasSpectacleGuard = false, hasMoss = false, hasIceCrest = false)
            }
            else -> Unit
        }

        canvas.restore()
    }

    private fun drawSpangenhelm(
        canvas: Canvas,
        u: Float,
        pal: DraugrPalette,
        hasCrack: Boolean,
        hasBrokenHorn: Boolean,
        hasSpectacleGuard: Boolean,
        hasMoss: Boolean,
        hasIceCrest: Boolean
    ) {
        // Kupola prilby
        path.reset()
        path.moveTo(-11.2f * u, -1.5f * u)
        path.cubicTo(-11.2f * u, -15.5f * u, 11.8f * u, -15.5f * u, 12.8f * u, -1.5f * u)
        path.quadTo(1.2f * u, -4.5f * u, -11.2f * u, -1.5f * u)
        path.close()
        fillPaint.color = pal.metalBase
        canvas.drawPath(path, fillPaint)

        // Odlesk kupoly
        accentPath.reset()
        accentPath.moveTo(-4.0f * u, -12.0f * u)
        accentPath.quadTo(4.2f * u, -12.6f * u, 8.6f * u, -4.4f * u)
        accentPath.quadTo(1.8f * u, -5.8f * u, -4.0f * u, -12.0f * u)
        accentPath.close()
        fillPaint.color = pal.metalHighlight
        canvas.drawPath(accentPath, fillPaint)

        // Hrdzavá škvrna na boku prilby
        fillPaint.color = withAlpha(pal.rustOrTrim, 170)
        canvas.drawOval(RectF(-8.5f * u, -9.5f * u, -1.5f * u, -4.2f * u), fillPaint)

        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.6f * u
        canvas.drawPath(path, strokePaint)

        // Prasklina / zásek v prilbe
        if (hasCrack) {
            strokePaint.color = pal.outline
            strokePaint.strokeWidth = 1.4f * u
            canvas.drawLine(2.5f * u, -12.2f * u, 0.2f * u, -7.8f * u, strokePaint)
            canvas.drawLine(0.2f * u, -7.8f * u, 2.0f * u, -5.2f * u, strokePaint)
        }

        // Ulomený roh pre Ashen Pyre
        if (hasBrokenHorn) {
            accentPath.reset()
            accentPath.moveTo(-8.5f * u, -6.5f * u)
            accentPath.quadTo(-17f * u, -12f * u, -14.5f * u, -19.5f * u)
            accentPath.lineTo(-10.5f * u, -17.5f * u)
            accentPath.quadTo(-11f * u, -12f * u, -5.5f * u, -9.5f * u)
            accentPath.close()
            fillPaint.color = pal.beardBase
            canvas.drawPath(accentPath, fillPaint)
            canvas.drawPath(accentPath, strokePaint)
        }

        // Ľadové tŕne na prilbe
        if (hasIceCrest) {
            drawCrystalSpike(canvas, -2f * u, -12.5f * u, -7f * u, -23f * u, 3.8f * u, pal.metalHighlight, pal.eyeGlow, pal.outline, u)
            drawCrystalSpike(canvas, 3f * u, -12.2f * u, 6f * u, -21f * u, 3.2f * u, pal.metalHighlight, pal.eyeGlow, pal.outline, u)
        }

        // Mach na prilbe
        if (hasMoss) {
            fillPaint.color = AndroidColor.parseColor("#5C7A32")
            canvas.drawCircle(-4.5f * u, -11.5f * u, 4.2f * u, fillPaint)
            canvas.drawCircle(1.0f * u, -12.8f * u, 3.3f * u, fillPaint)
            strokePaint.color = pal.outline
            strokePaint.strokeWidth = 1.2f * u
            canvas.drawCircle(-4.5f * u, -11.5f * u, 4.2f * u, strokePaint)
        }

        // Čelný pásik prilby
        accentPath.reset()
        accentPath.moveTo(-11.4f * u, -3.8f * u)
        accentPath.quadTo(1.2f * u, -6.4f * u, 13.0f * u, -3.5f * u)
        accentPath.lineTo(12.6f * u, -0.6f * u)
        accentPath.quadTo(1.2f * u, -3.4f * u, -11.0f * u, -0.6f * u)
        accentPath.close()
        fillPaint.color = pal.rustOrTrim
        canvas.drawPath(accentPath, fillPaint)
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.5f * u
        canvas.drawPath(accentPath, strokePaint)

        // Nánosník alebo okuliarová maska Gjermundbu
        if (hasSpectacleGuard) {
            strokePaint.color = pal.metalBase
            strokePaint.strokeWidth = 2.6f * u
            canvas.drawCircle(6.2f * u, 1.0f * u, 4.3f * u, strokePaint)
            strokePaint.color = pal.outline
            strokePaint.strokeWidth = 1.1f * u
            canvas.drawCircle(6.2f * u, 1.0f * u, 5.4f * u, strokePaint)
            // Nánosník
            rect.set(9.0f * u, -3.5f * u, 12.0f * u, 6.0f * u)
            fillPaint.color = pal.metalBase
            canvas.drawRoundRect(rect, 1.0f * u, 1.0f * u, fillPaint)
            canvas.drawRoundRect(rect, 1.0f * u, 1.0f * u, strokePaint)
        } else {
            rect.set(8.8f * u, -4.0f * u, 11.8f * u, 5.0f * u)
            fillPaint.color = pal.rustOrTrim
            canvas.drawRoundRect(rect, 1.0f * u, 1.0f * u, fillPaint)
            strokePaint.color = pal.outline
            strokePaint.strokeWidth = 1.4f * u
            canvas.drawRoundRect(rect, 1.0f * u, 1.0f * u, strokePaint)
        }
    }

    // -------------------------------------------------------------------------
    // HLAVA — BOSS (6 VARIANT)
    // -------------------------------------------------------------------------

    private fun drawBossHead(
        canvas: Canvas,
        u: Float,
        pal: DraugrPalette,
        variant: DraugrBossVariant
    ) {
        canvas.save()
        canvas.translate(2.5f * u, -31.0f * u)

        if (variant == DraugrBossVariant.HELHEIM_DEATHLORD) {
            drawSkullHead(canvas, u, pal, isBoss = true)
            drawBossHorns(canvas, u, pal, hornStyle = 1)
            drawIronCrown(canvas, u, pal, spikeColor = pal.metalHighlight)
            canvas.restore()
            return
        }

        // Hlava / tvár bossa
        fillPaint.color = pal.skinBase
        canvas.drawCircle(1.2f * u, 1.6f * u, 11.4f * u, fillPaint)
        accentPath.reset()
        rect.set(-10.2f * u, -9.8f * u, 12.6f * u, 13.0f * u)
        accentPath.addArc(rect, 115f, 115f)
        fillPaint.color = pal.skinShadow
        canvas.drawPath(accentPath, fillPaint)
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.7f * u
        canvas.drawCircle(1.2f * u, 1.6f * u, 11.4f * u, strokePaint)

        // Dlhá boss brada (okrem plne zavretej prilby Ironclad)
        if (variant != DraugrBossVariant.IRONCLAD_BREAKER) {
            drawDraugrBeard(
                canvas, u, pal,
                isBoss = true,
                hasIcicles = variant == DraugrBossVariant.FROST_THANE
            )
        }

        // Žiariace boss oko + svetelná stopa
        drawGlowingEye(canvas, 6.6f * u, 0.8f * u, 3.0f * u, pal.eyeGlow, pal.eyeCore, pal.outline, u)
        // Spektrálny prúd svetla z oka
        strokePaint.color = withAlpha(pal.eyeGlow, 150)
        strokePaint.strokeWidth = 2.0f * u
        canvas.drawLine(5.8f * u, 0.6f * u, -3.5f * u, -2.5f * u, strokePaint)

        // Rohy / ozdoby prilby podľa bossa
        when (variant) {
            DraugrBossVariant.DREAD_JARL -> {
                drawBossHorns(canvas, u, pal, hornStyle = 0)
                drawSpangenhelm(canvas, u, pal, hasCrack = false, hasBrokenHorn = false, hasSpectacleGuard = true, hasMoss = false, hasIceCrest = false)
                drawIronCrown(canvas, u, pal, spikeColor = pal.rustOrTrim)
            }
            DraugrBossVariant.FROST_THANE -> {
                drawBossHorns(canvas, u, pal, hornStyle = 2)
                drawSpangenhelm(canvas, u, pal, hasCrack = false, hasBrokenHorn = false, hasSpectacleGuard = false, hasMoss = false, hasIceCrest = true)
            }
            DraugrBossVariant.SEIDR_WARCHIEF -> {
                drawBossHorns(canvas, u, pal, hornStyle = 1)
                drawSpangenhelm(canvas, u, pal, hasCrack = false, hasBrokenHorn = false, hasSpectacleGuard = true, hasMoss = false, hasIceCrest = false)
                // Žiariaca runa na čele prilby
                strokePaint.color = pal.eyeGlow
                strokePaint.strokeWidth = 1.8f * u
                canvas.drawLine(3.2f * u, -11.5f * u, 3.2f * u, -4.5f * u, strokePaint)
                canvas.drawLine(0.5f * u, -9.0f * u, 5.8f * u, -6.8f * u, strokePaint)
            }
            DraugrBossVariant.IRONCLAD_BREAKER -> {
                drawFullIronHelm(canvas, u, pal)
            }
            DraugrBossVariant.MUSPEL_REAVER -> {
                drawBossHorns(canvas, u, pal, hornStyle = 3)
                drawSpangenhelm(canvas, u, pal, hasCrack = true, hasBrokenHorn = false, hasSpectacleGuard = true, hasMoss = false, hasIceCrest = false)
                drawIronCrown(canvas, u, pal, spikeColor = pal.eyeGlow)
            }
            else -> Unit
        }

        canvas.restore()
    }

    private fun drawSkullHead(canvas: Canvas, u: Float, pal: DraugrPalette, isBoss: Boolean) {
        val s = if (isBoss) 1.12f else 1.0f
        // Lebečná klenba
        path.reset()
        path.moveTo(-9.5f * u * s, 2f * u * s)
        path.cubicTo(-11f * u * s, -12.5f * u * s, 11.5f * u * s, -12.5f * u * s, 11.5f * u * s, 1.5f * u * s)
        path.lineTo(9.5f * u * s, 7.5f * u * s)
        path.lineTo(10.5f * u * s, 12.2f * u * s)
        path.lineTo(1.5f * u * s, 13.0f * u * s)
        path.lineTo(-4.5f * u * s, 9.5f * u * s)
        path.close()
        fillPaint.color = pal.beardHighlight
        canvas.drawPath(path, fillPaint)
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.6f * u
        canvas.drawPath(path, strokePaint)

        // Očná jamka + žiariaci plameň
        fillPaint.color = pal.outline
        canvas.drawOval(RectF(2.5f * u * s, -2.8f * u * s, 9.5f * u * s, 3.5f * u * s), fillPaint)
        drawGlowingEye(canvas, 6.2f * u * s, 0.4f * u * s, 2.7f * u * s, pal.eyeGlow, pal.eyeCore, pal.outline, u)

        // Nosný otvor a zuby
        fillPaint.color = pal.outline
        canvas.drawCircle(9.8f * u * s, 4.5f * u * s, 1.5f * u * s, fillPaint)
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.3f * u
        canvas.drawLine(3.5f * u * s, 9.5f * u * s, 10.0f * u * s, 9.2f * u * s, strokePaint)
        canvas.drawLine(5.5f * u * s, 8.2f * u * s, 5.5f * u * s, 11.8f * u * s, strokePaint)
        canvas.drawLine(8.0f * u * s, 8.0f * u * s, 8.0f * u * s, 11.6f * u * s, strokePaint)
    }

    private fun drawFullIronHelm(canvas: Canvas, u: Float, pal: DraugrPalette) {
        // Celokrytá veľká prilba železného štítonoša
        path.reset()
        path.moveTo(-12.5f * u, 9.5f * u)
        path.lineTo(-12.0f * u, -6.5f * u)
        path.cubicTo(-11.5f * u, -18f * u, 12.5f * u, -18f * u, 13.5f * u, -5.5f * u)
        path.lineTo(13.8f * u, 9.0f * u)
        path.quadTo(1.5f * u, 13.5f * u, -12.5f * u, 9.5f * u)
        path.close()
        fillPaint.color = pal.metalBase
        canvas.drawPath(path, fillPaint)

        // Odlesk
        fillPaint.color = pal.metalHighlight
        canvas.drawRect(-2f * u, -13f * u, 4.5f * u, 9f * u, fillPaint)

        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.8f * u
        canvas.drawPath(path, strokePaint)

        // Stredový hrebeň prilby
        accentPath.reset()
        accentPath.moveTo(-4f * u, -15.5f * u)
        accentPath.lineTo(1.5f * u, -24f * u)
        accentPath.lineTo(7f * u, -15.0f * u)
        accentPath.close()
        fillPaint.color = pal.rustOrTrim
        canvas.drawPath(accentPath, fillPaint)
        canvas.drawPath(accentPath, strokePaint)

        // Tmavý priezor s ohnivými očami
        fillPaint.color = pal.outline
        rect.set(1.5f * u, -2.5f * u, 13.0f * u, 2.2f * u)
        canvas.drawRoundRect(rect, 1.2f * u, 1.2f * u, fillPaint)
        drawGlowingEye(canvas, 7.6f * u, -0.1f * u, 2.6f * u, pal.eyeGlow, pal.eyeCore, pal.outline, u)

        // Dýchacie štrbiny v lícnici
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.5f * u
        canvas.drawLine(4.5f * u, 4.8f * u, 11.2f * u, 4.8f * u, strokePaint)
        canvas.drawLine(5.0f * u, 7.6f * u, 10.8f * u, 7.6f * u, strokePaint)
    }

    private fun drawBossHorns(canvas: Canvas, u: Float, pal: DraugrPalette, hornStyle: Int) {
        val hornColor = when (hornStyle) {
            2 -> pal.metalHighlight // ľadové
            3 -> pal.eyeGlow        // žeravé
            else -> AndroidColor.parseColor("#D8CEBA")
        }
        val tipColor = when (hornStyle) {
            2 -> pal.eyeGlow
            3 -> pal.eyeCore
            else -> pal.outline
        }

        // Zadný roh (ľavý - väčší a dramaticky zahnutý nahor)
        path.reset()
        path.moveTo(-8.5f * u, -6.5f * u)
        path.cubicTo(-22f * u, -8.5f * u, -24f * u, -22f * u, -14.5f * u, -28f * u)
        path.cubicTo(-17f * u, -19f * u, -14f * u, -12.5f * u, -5.5f * u, -11.0f * u)
        path.close()
        fillPaint.color = hornColor
        canvas.drawPath(path, fillPaint)
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.6f * u
        canvas.drawPath(path, strokePaint)

        // Predný roh (pravý)
        path.reset()
        path.moveTo(8.5f * u, -8.5f * u)
        path.cubicTo(19f * u, -11f * u, 22f * u, -21f * u, 15.5f * u, -26.5f * u)
        path.cubicTo(16f * u, -19f * u, 13f * u, -13.5f * u, 6.0f * u, -11.5f * u)
        path.close()
        fillPaint.color = hornColor
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)

        // Krúžok na rohu alebo žiarivá špička
        fillPaint.color = tipColor
        canvas.drawCircle(-14.8f * u, -27.2f * u, 1.8f * u, fillPaint)
        canvas.drawCircle(15.6f * u, -25.8f * u, 1.6f * u, fillPaint)
    }

    private fun drawIronCrown(canvas: Canvas, u: Float, pal: DraugrPalette, spikeColor: Int) {
        accentPath.reset()
        accentPath.moveTo(-9.5f * u, -10.5f * u)
        accentPath.lineTo(-7.5f * u, -20.5f * u)
        accentPath.lineTo(-3.0f * u, -13.5f * u)
        accentPath.lineTo(1.5f * u, -24.5f * u)
        accentPath.lineTo(5.8f * u, -13.5f * u)
        accentPath.lineTo(10.0f * u, -19.5f * u)
        accentPath.lineTo(11.0f * u, -10.0f * u)
        accentPath.quadTo(1.0f * u, -12.8f * u, -9.5f * u, -10.5f * u)
        accentPath.close()
        fillPaint.color = spikeColor
        canvas.drawPath(accentPath, fillPaint)
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.5f * u
        canvas.drawPath(accentPath, strokePaint)
    }

    private fun drawDraugrBeard(
        canvas: Canvas,
        u: Float,
        pal: DraugrPalette,
        isBoss: Boolean,
        hasIcicles: Boolean
    ) {
        val len = if (isBoss) 24f else 17.5f
        path.reset()
        path.moveTo(-6.5f * u, 4.5f * u)
        path.lineTo(10.8f * u, 5.0f * u)
        path.quadTo(12.2f * u, 12.0f * u, 7.2f * u, (len - 2f) * u)
        path.lineTo(3.8f * u, (len + 3.5f) * u)
        path.lineTo(0.2f * u, (len - 2.5f) * u)
        path.lineTo(-4.0f * u, (len + 1.5f) * u)
        path.quadTo(-9.0f * u, 12.0f * u, -6.5f * u, 4.5f * u)
        path.close()
        fillPaint.color = pal.beardBase
        canvas.drawPath(path, fillPaint)

        // Pramene brady
        accentPath.reset()
        accentPath.moveTo(1.0f * u, 6.2f * u)
        accentPath.lineTo(8.2f * u, 6.4f * u)
        accentPath.lineTo(4.8f * u, (len - 1f) * u)
        accentPath.lineTo(1.8f * u, (len - 3.5f) * u)
        accentPath.close()
        fillPaint.color = pal.beardHighlight
        canvas.drawPath(accentPath, fillPaint)

        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.5f * u
        canvas.drawPath(path, strokePaint)

        if (hasIcicles) {
            fillPaint.color = pal.metalHighlight
            canvas.drawCircle(3.8f * u, (len + 3.0f) * u, 1.8f * u, fillPaint)
            canvas.drawCircle(-4.0f * u, (len + 1.2f) * u, 1.5f * u, fillPaint)
        }
    }

    private fun drawGlowingEye(
        canvas: Canvas,
        ex: Float,
        ey: Float,
        r: Float,
        glowColor: Int,
        coreColor: Int,
        outline: Int,
        u: Float
    ) {
        // Vonkajšia žiara oka
        fillPaint.color = withAlpha(glowColor, 95)
        canvas.drawCircle(ex, ey, r * 2.15f, fillPaint)
        fillPaint.color = withAlpha(glowColor, 185)
        canvas.drawCircle(ex, ey, r * 1.28f, fillPaint)
        // Jasné jadro oka
        fillPaint.color = coreColor
        canvas.drawCircle(ex + 0.3f * u, ey, r * 0.72f, fillPaint)
        strokePaint.color = outline
        strokePaint.strokeWidth = 0.85f * u
        canvas.drawCircle(ex, ey, r * 1.05f, strokePaint)
    }

    // -------------------------------------------------------------------------
    // ZBRAŇ (BRADATÁ SEKERA) A ZADNÁ RUKA
    // -------------------------------------------------------------------------

    private fun drawAxeArmAndWeapon(
        canvas: Canvas,
        u: Float,
        pal: DraugrPalette,
        isBoss: Boolean,
        isFrostBlade: Boolean,
        isMagmaBlade: Boolean,
        isSpectralBlade: Boolean,
        isMossy: Boolean,
        isRuneBlade: Boolean
    ) {
        canvas.save()
        // Sekera držaná vysoko vpravo/hore v útočnom náprahu
        val handX = (if (isBoss) 25.5f else 22.0f) * u
        val handY = (if (isBoss) -15.5f else -13.5f) * u

        // Zadná ruka (z ramena smerom k rukoväti sekery)
        path.reset()
        path.moveTo(7f * u, -13f * u)
        path.lineTo(13.5f * u, -15f * u)
        path.lineTo(handX + 3.2f * u, handY + 2.5f * u)
        path.lineTo(handX - 2.8f * u, handY + 5.2f * u)
        path.lineTo(5.5f * u, -6.5f * u)
        path.close()
        fillPaint.color = pal.skinShadow
        canvas.drawPath(path, fillPaint)
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.6f * u
        canvas.drawPath(path, strokePaint)

        // Porisko sekery (šikmo nahor a dopredu)
        val haftBottomX = handX - (if (isBoss) 14f else 10f) * u
        val haftBottomY = handY + (if (isBoss) 20f else 14f) * u
        val haftTopX = handX + (if (isBoss) 16f else 11.5f) * u
        val haftTopY = handY - (if (isBoss) 24f else 18f) * u

        strokePaint.color = pal.outline
        strokePaint.strokeWidth = (if (isBoss) 7.4f else 5.6f) * u
        canvas.drawLine(haftBottomX, haftBottomY, haftTopX, haftTopY, strokePaint)

        strokePaint.color = AndroidColor.parseColor("#5C3D28")
        strokePaint.strokeWidth = (if (isBoss) 4.8f else 3.4f) * u
        canvas.drawLine(haftBottomX, haftBottomY, haftTopX, haftTopY, strokePaint)

        // Kožené omotávky na porisku
        strokePaint.color = pal.rustOrTrim
        strokePaint.strokeWidth = 2.0f * u
        canvas.drawLine(handX - 2f * u, handY + 4f * u, handX + 2.5f * u, handY - 2f * u, strokePaint)

        // Bradatá čepeľ vikingskej sekery (Bearded Axe / Dane Axe)
        canvas.save()
        canvas.translate(haftTopX - 2.0f * u, haftTopY + 3.0f * u)
        canvas.rotate(33f)

        val bs = if (isBoss) 1.38f else 1.0f
        path.reset()
        // Hlava sekery objímajúca porisko
        path.moveTo(-4.0f * u * bs, -5.5f * u * bs)
        path.lineTo(4.0f * u * bs, -6.0f * u * bs)
        // Horný roh bradatého ostria
        path.quadTo(11.5f * u * bs, -11.5f * u * bs, 18.5f * u * bs, -13.0f * u * bs)
        // Oblé ostrie so zásekmi (zubaté zhrdzavené)
        path.quadTo(23.5f * u * bs, -1.5f * u * bs, 19.5f * u * bs, 15.5f * u * bs)
        // Spodná "brada" (hákovité predĺženie)
        path.quadTo(11.5f * u * bs, 14.5f * u * bs, 6.5f * u * bs, 8.5f * u * bs)
        path.quadTo(5.0f * u * bs, 3.0f * u * bs, 2.5f * u * bs, 4.5f * u * bs)
        path.lineTo(-4.0f * u * bs, 5.0f * u * bs)
        path.close()

        val bladeFill = when {
            isFrostBlade -> pal.metalHighlight
            isSpectralBlade -> pal.eyeGlow
            isMagmaBlade -> pal.metalDark
            else -> pal.metalBase
        }
        fillPaint.color = bladeFill
        canvas.drawPath(path, fillPaint)

        // Ostrá hrana čepele (lesklá / magmová / mrazivá)
        accentPath.reset()
        accentPath.moveTo(15.0f * u * bs, -11.2f * u * bs)
        accentPath.lineTo(18.5f * u * bs, -13.0f * u * bs)
        accentPath.quadTo(23.5f * u * bs, -1.5f * u * bs, 19.5f * u * bs, 15.5f * u * bs)
        accentPath.lineTo(15.2f * u * bs, 13.0f * u * bs)
        accentPath.quadTo(19.0f * u * bs, -0.5f * u * bs, 15.0f * u * bs, -11.2f * u * bs)
        accentPath.close()
        fillPaint.color = when {
            isMagmaBlade -> pal.eyeGlow
            isFrostBlade || isSpectralBlade -> pal.eyeCore
            else -> pal.metalHighlight
        }
        canvas.drawPath(accentPath, fillPaint)

        // Hrdza na čepeli (bežný / klasik)
        if (!isFrostBlade && !isSpectralBlade && !isMagmaBlade) {
            fillPaint.color = withAlpha(pal.rustOrTrim, 185)
            canvas.drawCircle(9.5f * u * bs, -2.0f * u * bs, 3.8f * u * bs, fillPaint)
            canvas.drawCircle(12.0f * u * bs, 6.5f * u * bs, 2.8f * u * bs, fillPaint)
        }

        // Runy na čepeli bossa
        if (isRuneBlade || isSpectralBlade) {
            strokePaint.color = pal.eyeCore
            strokePaint.strokeWidth = 1.6f * u
            canvas.drawLine(8f * u * bs, -4f * u * bs, 13.5f * u * bs, 4f * u * bs, strokePaint)
            canvas.drawLine(12.5f * u * bs, -4f * u * bs, 8.5f * u * bs, 2f * u * bs, strokePaint)
        }

        // Mach/korene na čepeli Bog-Iron
        if (isMossy) {
            fillPaint.color = AndroidColor.parseColor("#5C7A32")
            canvas.drawCircle(5.0f * u * bs, -5.5f * u * bs, 2.6f * u * bs, fillPaint)
        }

        // Obrys čepele + 2 bojové záseky
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.7f * u
        canvas.drawPath(path, strokePaint)

        // Dvojsečná zadná špička pre bossa
        if (isBoss) {
            accentPath.reset()
            accentPath.moveTo(-4.0f * u * bs, -4.5f * u * bs)
            accentPath.lineTo(-12.5f * u * bs, -0.5f * u * bs)
            accentPath.lineTo(-4.0f * u * bs, 4.5f * u * bs)
            accentPath.close()
            fillPaint.color = pal.metalDark
            canvas.drawPath(accentPath, fillPaint)
            canvas.drawPath(accentPath, strokePaint)
        }

        canvas.restore()

        // Ruka zvierajúca porisko
        fillPaint.color = pal.metalDark
        canvas.drawCircle(handX, handY, (if (isBoss) 5.2f else 4.2f) * u, fillPaint)
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.5f * u
        canvas.drawCircle(handX, handY, (if (isBoss) 5.2f else 4.2f) * u, strokePaint)

        canvas.restore()
    }

    // -------------------------------------------------------------------------
    // OKRÚHLY VIKINGSKÝ ŠTÍT (PRASKNUTÝ / RUNOVÝ / OSTNATÝ) A PREDNÁ RUKA
    // -------------------------------------------------------------------------

    private fun drawShieldArmAndShield(
        canvas: Canvas,
        u: Float,
        pal: DraugrPalette,
        isBoss: Boolean,
        hasCracks: Boolean,
        hasArrowEmbedded: Boolean,
        hasIceCrust: Boolean,
        hasMoss: Boolean,
        hasCrossPaint: Boolean,
        hasSkullEmblem: Boolean,
        hasMagmaCracks: Boolean,
        hasRuneRing: Boolean,
        hasSpikedRim: Boolean
    ) {
        val sx = (if (isBoss) -15.5f else -13.0f) * u
        val sy = (if (isBoss) 4.0f else 3.5f) * u
        val rx = (if (isBoss) 19.5f else 15.5f) * u
        val ry = (if (isBoss) 24.5f else 19.5f) * u

        // Predná ruka siahajúca za štít
        path.reset()
        path.moveTo(-14f * u, -10f * u)
        path.lineTo(-7f * u, -10f * u)
        path.lineTo(sx + 5f * u, sy + 2f * u)
        path.lineTo(sx - 4f * u, sy - 2f * u)
        path.close()
        fillPaint.color = pal.skinBase
        canvas.drawPath(path, fillPaint)
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.5f * u
        canvas.drawPath(path, strokePaint)

        canvas.save()
        canvas.translate(sx, sy)
        canvas.rotate(-9f)

        // Ostne po obvode štítu (Ironclad / Muspel Boss)
        if (hasSpikedRim) {
            for (i in 0 until 8) {
                val angle = i * (Math.PI / 4.0)
                val bx = (cos(angle) * rx * 0.96f).toFloat()
                val by = (sin(angle) * ry * 0.96f).toFloat()
                val tx = (cos(angle) * (rx + 6.5f * u)).toFloat()
                val ty = (sin(angle) * (ry + 6.5f * u)).toFloat()
                drawCrystalSpike(canvas, bx, by, tx, ty, 3.0f * u, pal.metalHighlight, pal.metalBase, pal.outline, u)
            }
        }

        // Vonkajší železný lem štítu
        rect.set(-rx, -ry, rx, ry)
        fillPaint.color = pal.shieldRim
        canvas.drawOval(rect, fillPaint)
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.8f * u
        canvas.drawOval(rect, strokePaint)

        // Drevené dosky štítu
        val irx = rx * 0.84f
        val iry = ry * 0.84f
        rect.set(-irx, -iry, irx, iry)
        fillPaint.color = pal.shieldWood
        canvas.drawOval(rect, fillPaint)

        // Tmavší pravý tieň / polovičné maľovanie
        accentPath.reset()
        accentPath.addArc(rect, -90f, 180f)
        accentPath.close()
        fillPaint.color = pal.shieldWoodDark
        canvas.drawPath(accentPath, fillPaint)

        // Štvrtený vikingský bojový vzor (Huskarl / Dread Jarl)
        if (hasCrossPaint) {
            accentPath.reset()
            accentPath.moveTo(0f, 0f)
            accentPath.arcTo(rect, -180f, 90f, false)
            accentPath.close()
            fillPaint.color = pal.capeBase
            canvas.drawPath(accentPath, fillPaint)

            accentPath.reset()
            accentPath.moveTo(0f, 0f)
            accentPath.arcTo(rect, 0f, 90f, false)
            accentPath.close()
            canvas.drawPath(accentPath, fillPaint)
        }

        // Zvislé čiary dosiek dreva
        strokePaint.color = withAlpha(pal.outline, 130)
        strokePaint.strokeWidth = 1.1f * u
        canvas.drawLine(-irx * 0.42f, -iry * 0.88f, -irx * 0.42f, iry * 0.88f, strokePaint)
        canvas.drawLine(irx * 0.42f, -iry * 0.88f, irx * 0.42f, iry * 0.88f, strokePaint)

        // Ľadová krusta na štíte
        if (hasIceCrust) {
            fillPaint.color = withAlpha(pal.metalHighlight, 170)
            canvas.drawOval(RectF(-irx * 0.85f, -iry * 0.78f, irx * 0.35f, iry * 0.1f), fillPaint)
            drawCrystalSpike(canvas, -rx * 0.45f, -ry * 0.75f, -rx * 0.8f, -ry * 1.18f, 3.6f * u, pal.metalHighlight, pal.eyeGlow, pal.outline, u)
        }

        // Mach na štíte
        if (hasMoss) {
            fillPaint.color = AndroidColor.parseColor("#5C7A32")
            canvas.drawCircle(-irx * 0.4f, -iry * 0.55f, 4.2f * u, fillPaint)
            canvas.drawCircle(irx * 0.35f, iry * 0.45f, 3.5f * u, fillPaint)
        }

        // Runový kruh na boss štíte
        if (hasRuneRing) {
            strokePaint.color = pal.eyeGlow
            strokePaint.strokeWidth = 1.8f * u
            rect.set(-irx * 0.74f, -iry * 0.74f, irx * 0.74f, iry * 0.74f)
            canvas.drawOval(rect, strokePaint)
            // 4 malé runové znaky po obvode
            for (a in 0 until 4) {
                val rad = a * (Math.PI / 2.0) + Math.PI / 4.0
                val px = (cos(rad) * irx * 0.74f).toFloat()
                val py = (sin(rad) * iry * 0.74f).toFloat()
                fillPaint.color = pal.eyeCore
                canvas.drawCircle(px, py, 1.8f * u, fillPaint)
            }
        }

        // Prasklina / chýbajúci odštiepený výrez v štíte
        if (hasCracks) {
            strokePaint.color = if (hasMagmaCracks) pal.eyeGlow else pal.outline
            strokePaint.strokeWidth = (if (hasMagmaCracks) 2.2f else 1.7f) * u
            accentPath.reset()
            accentPath.moveTo(rx * 0.72f, -ry * 0.58f)
            accentPath.lineTo(irx * 0.25f, -iry * 0.18f)
            accentPath.lineTo(irx * 0.55f, iry * 0.08f)
            accentPath.moveTo(-rx * 0.65f, ry * 0.55f)
            accentPath.lineTo(-irx * 0.18f, iry * 0.22f)
            canvas.drawPath(accentPath, strokePaint)

            if (hasMagmaCracks) {
                strokePaint.color = pal.eyeCore
                strokePaint.strokeWidth = 0.9f * u
                canvas.drawPath(accentPath, strokePaint)
            } else {
                // Vyštiepený trojuholník v okraji štítu + tmavý lem rezu
                accentPath.reset()
                accentPath.moveTo(rx * 0.86f, -ry * 0.62f)
                accentPath.lineTo(rx * 0.45f, -ry * 0.42f)
                accentPath.lineTo(rx * 0.98f, -ry * 0.30f)
                accentPath.close()
                fillPaint.color = AndroidColor.parseColor("#16241D")
                canvas.drawPath(accentPath, fillPaint)
                strokePaint.color = pal.outline
                strokePaint.strokeWidth = 1.5f * u
                canvas.drawLine(rx * 0.82f, -ry * 0.59f, rx * 0.45f, -ry * 0.42f, strokePaint)
                canvas.drawLine(rx * 0.45f, -ry * 0.42f, rx * 0.93f, -ry * 0.31f, strokePaint)
            }
        }

        // Vnútorný obrys dreva
        rect.set(-irx, -iry, irx, iry)
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.4f * u
        canvas.drawOval(rect, strokePaint)

        // Nýty po kovovom okraji štítu
        fillPaint.color = pal.metalHighlight
        for (i in 0 until 6) {
            val angle = i * (Math.PI / 3.0) + 0.3
            canvas.drawCircle(
                (cos(angle) * rx * 0.92f).toFloat(),
                (sin(angle) * ry * 0.92f).toFloat(),
                1.1f * u,
                fillPaint
            )
        }

        // Stredová železná puklica (Shield Boss) alebo lebka
        val bossR = (if (isBoss) 6.6f else 5.2f) * u
        fillPaint.color = if (hasSkullEmblem) pal.beardHighlight else pal.metalBase
        canvas.drawCircle(0f, 0f, bossR, fillPaint)
        fillPaint.color = if (hasSkullEmblem) pal.eyeGlow else pal.metalHighlight
        if (hasSkullEmblem) {
            canvas.drawCircle(-1.8f * u, -0.6f * u, 1.3f * u, fillPaint)
            canvas.drawCircle(1.8f * u, -0.6f * u, 1.3f * u, fillPaint)
        } else {
            canvas.drawCircle(-bossR * 0.25f, -bossR * 0.28f, bossR * 0.42f, fillPaint)
        }
        strokePaint.color = pal.outline
        strokePaint.strokeWidth = 1.6f * u
        canvas.drawCircle(0f, 0f, bossR, strokePaint)

        // Zabodnutý zlomený vikingský šíp v štíte
        if (hasArrowEmbedded) {
            strokePaint.color = AndroidColor.parseColor("#B68B59")
            strokePaint.strokeWidth = 1.8f * u
            canvas.drawLine(-irx * 0.45f, -iry * 0.25f, -rx * 1.15f, -ry * 0.62f, strokePaint)
            fillPaint.color = AndroidColor.parseColor("#B91C1C")
            canvas.drawCircle(-rx * 1.15f, -ry * 0.62f, 2.0f * u, fillPaint)
        }

        canvas.restore()
    }

    // -------------------------------------------------------------------------
    // ATMOSFÉRICKÉ EFEKTY (HMLA, UHLÍKY, ISKRY, PRACH)
    // -------------------------------------------------------------------------

    private fun drawSpectralMistWisps(canvas: Canvas, u: Float, color: Int, isBoss: Boolean) {
        fillPaint.color = withAlpha(color, if (isBoss) 72 else 52)
        val s = if (isBoss) 1.25f else 1.0f
        canvas.drawCircle(-22f * u * s, 32f * u, 7f * u * s, fillPaint)
        canvas.drawCircle(18f * u * s, 35f * u, 6f * u * s, fillPaint)
        canvas.drawCircle(-28f * u * s, 18f * u, 4.5f * u * s, fillPaint)
        canvas.drawCircle(24f * u * s, 20f * u, 4.2f * u * s, fillPaint)
    }

    private fun drawFloatingEmbers(canvas: Canvas, u: Float, glow: Int, core: Int, isBoss: Boolean) {
        val pts = listOf(-32f to -14f, -24f to -34f, 28f to -28f, 34f to 8f, -26f to 22f, 18f to -42f)
        val count = if (isBoss) pts.size else 4
        for (i in 0 until count) {
            val (px, py) = pts[i]
            fillPaint.color = withAlpha(glow, 150)
            canvas.drawCircle(px * u, py * u, 3.0f * u, fillPaint)
            fillPaint.color = core
            canvas.drawCircle(px * u, py * u, 1.3f * u, fillPaint)
        }
    }

    private fun drawFrostSparkles(canvas: Canvas, u: Float, color: Int, isBoss: Boolean) {
        strokePaint.color = withAlpha(color, 180)
        strokePaint.strokeWidth = 1.2f * u
        val pts = listOf(-30f to -20f, 28f to -30f, -24f to 24f, 30f to 16f, 0f to -48f)
        val count = if (isBoss) pts.size else 3
        for (i in 0 until count) {
            val (px, py) = pts[i]
            val r = (if (isBoss) 3.8f else 2.8f) * u
            canvas.drawLine(px * u - r, py * u, px * u + r, py * u, strokePaint)
            canvas.drawLine(px * u, py * u - r, px * u, py * u + r, strokePaint)
        }
    }

    private fun drawRuneSparks(canvas: Canvas, u: Float, cyan: Int, purple: Int) {
        strokePaint.color = withAlpha(cyan, 195)
        strokePaint.strokeWidth = 1.6f * u
        canvas.drawLine(-32f * u, -10f * u, -25f * u, -18f * u, strokePaint)
        canvas.drawLine(-25f * u, -18f * u, -29f * u, -25f * u, strokePaint)
        strokePaint.color = withAlpha(purple, 195)
        canvas.drawLine(28f * u, -22f * u, 34f * u, -14f * u, strokePaint)
        canvas.drawLine(34f * u, -14f * u, 29f * u, -6f * u, strokePaint)
    }

    private fun drawDustCloud(canvas: Canvas, u: Float) {
        fillPaint.color = AndroidColor.parseColor("#44A5B0BE")
        canvas.drawCircle(-28f * u, 39f * u, 7.5f * u, fillPaint)
        canvas.drawCircle(-19f * u, 41f * u, 5.5f * u, fillPaint)
        canvas.drawCircle(26f * u, 40f * u, 6.5f * u, fillPaint)
    }

    // -------------------------------------------------------------------------
    // PALETY PRE 6 BEŽNÝCH A 6 BOSS VARIANT
    // -------------------------------------------------------------------------

    private fun regularPalette(variant: DraugrRegularVariant): DraugrPalette = when (variant) {
        DraugrRegularVariant.CLASSIC_RAIDER -> DraugrPalette(
            outline = AndroidColor.parseColor("#11161C"),
            skinBase = AndroidColor.parseColor("#5B7082"),
            skinShadow = AndroidColor.parseColor("#3B4B59"),
            tunicBase = AndroidColor.parseColor("#2A3540"),
            tunicDark = AndroidColor.parseColor("#1E262E"),
            tunicLight = AndroidColor.parseColor("#3E4E5E"),
            furBase = AndroidColor.parseColor("#6D6860"),
            furShadow = AndroidColor.parseColor("#47433D"),
            metalDark = AndroidColor.parseColor("#2E3740"),
            metalBase = AndroidColor.parseColor("#5C6C7A"),
            metalHighlight = AndroidColor.parseColor("#9DB0C2"),
            rustOrTrim = AndroidColor.parseColor("#8B5A3C"),
            shieldWood = AndroidColor.parseColor("#6E4B32"),
            shieldWoodDark = AndroidColor.parseColor("#4D3320"),
            shieldRim = AndroidColor.parseColor("#6A4B38"),
            capeBase = AndroidColor.parseColor("#2B343D"),
            capeShadow = AndroidColor.parseColor("#1B2127"),
            beardBase = AndroidColor.parseColor("#647482"),
            beardHighlight = AndroidColor.parseColor("#93A5B5"),
            eyeGlow = AndroidColor.parseColor("#67E8F9"),
            eyeCore = AndroidColor.parseColor("#ECFEFF"),
            auraColor = AndroidColor.parseColor("#67E8F9")
        )
        DraugrRegularVariant.HELHEIM_BONE -> DraugrPalette(
            outline = AndroidColor.parseColor("#0D1317"),
            skinBase = AndroidColor.parseColor("#425B63"),
            skinShadow = AndroidColor.parseColor("#25373D"),
            tunicBase = AndroidColor.parseColor("#1D2C33"),
            tunicDark = AndroidColor.parseColor("#131D22"),
            tunicLight = AndroidColor.parseColor("#2E444F"),
            furBase = AndroidColor.parseColor("#4E5D5C"),
            furShadow = AndroidColor.parseColor("#2F3B3B"),
            metalDark = AndroidColor.parseColor("#243338"),
            metalBase = AndroidColor.parseColor("#4B636B"),
            metalHighlight = AndroidColor.parseColor("#8BA8B0"),
            rustOrTrim = AndroidColor.parseColor("#2DD4BF"),
            shieldWood = AndroidColor.parseColor("#4A5952"),
            shieldWoodDark = AndroidColor.parseColor("#2D3834"),
            shieldRim = AndroidColor.parseColor("#3B4D54"),
            capeBase = AndroidColor.parseColor("#1B2D33"),
            capeShadow = AndroidColor.parseColor("#111D21"),
            beardBase = AndroidColor.parseColor("#A5A18F"),
            beardHighlight = AndroidColor.parseColor("#DDD9C8"),
            eyeGlow = AndroidColor.parseColor("#2DD4BF"),
            eyeCore = AndroidColor.parseColor("#CCFBF1"),
            auraColor = AndroidColor.parseColor("#2DD4BF")
        )
        DraugrRegularVariant.FROST_DRAUGR -> DraugrPalette(
            outline = AndroidColor.parseColor("#0D1724"),
            skinBase = AndroidColor.parseColor("#6D93B3"),
            skinShadow = AndroidColor.parseColor("#436482"),
            tunicBase = AndroidColor.parseColor("#26415C"),
            tunicDark = AndroidColor.parseColor("#182C40"),
            tunicLight = AndroidColor.parseColor("#3D6287"),
            furBase = AndroidColor.parseColor("#D4E4F0"),
            furShadow = AndroidColor.parseColor("#8FAEC7"),
            metalDark = AndroidColor.parseColor("#253D54"),
            metalBase = AndroidColor.parseColor("#5E86AB"),
            metalHighlight = AndroidColor.parseColor("#CBEBFF"),
            rustOrTrim = AndroidColor.parseColor("#7DD3FC"),
            shieldWood = AndroidColor.parseColor("#395A75"),
            shieldWoodDark = AndroidColor.parseColor("#223B4F"),
            shieldRim = AndroidColor.parseColor("#7FB3D5"),
            capeBase = AndroidColor.parseColor("#2E4D6B"),
            capeShadow = AndroidColor.parseColor("#1A3045"),
            beardBase = AndroidColor.parseColor("#9DC5E3"),
            beardHighlight = AndroidColor.parseColor("#E6F6FF"),
            eyeGlow = AndroidColor.parseColor("#38BDF8"),
            eyeCore = AndroidColor.parseColor("#F0F9FF"),
            auraColor = AndroidColor.parseColor("#38BDF8")
        )
        DraugrRegularVariant.BOG_IRON -> DraugrPalette(
            outline = AndroidColor.parseColor("#111610"),
            skinBase = AndroidColor.parseColor("#59664C"),
            skinShadow = AndroidColor.parseColor("#3B4532"),
            tunicBase = AndroidColor.parseColor("#2F3828"),
            tunicDark = AndroidColor.parseColor("#1E2419"),
            tunicLight = AndroidColor.parseColor("#46543B"),
            furBase = AndroidColor.parseColor("#5E5842"),
            furShadow = AndroidColor.parseColor("#3D392A"),
            metalDark = AndroidColor.parseColor("#383126"),
            metalBase = AndroidColor.parseColor("#6E5E48"),
            metalHighlight = AndroidColor.parseColor("#A89574"),
            rustOrTrim = AndroidColor.parseColor("#8C542B"),
            shieldWood = AndroidColor.parseColor("#5C4830"),
            shieldWoodDark = AndroidColor.parseColor("#3D2E1D"),
            shieldRim = AndroidColor.parseColor("#6B5335"),
            capeBase = AndroidColor.parseColor("#35422B"),
            capeShadow = AndroidColor.parseColor("#20291A"),
            beardBase = AndroidColor.parseColor("#59634A"),
            beardHighlight = AndroidColor.parseColor("#879470"),
            eyeGlow = AndroidColor.parseColor("#A3E635"),
            eyeCore = AndroidColor.parseColor("#ECFCCB"),
            auraColor = AndroidColor.parseColor("#84CC16")
        )
        DraugrRegularVariant.RUSTED_HUSKARL -> DraugrPalette(
            outline = AndroidColor.parseColor("#12141A"),
            skinBase = AndroidColor.parseColor("#556370"),
            skinShadow = AndroidColor.parseColor("#38424D"),
            tunicBase = AndroidColor.parseColor("#353D47"),
            tunicDark = AndroidColor.parseColor("#222830"),
            tunicLight = AndroidColor.parseColor("#4D5866"),
            furBase = AndroidColor.parseColor("#736A61"),
            furShadow = AndroidColor.parseColor("#4A433D"),
            metalDark = AndroidColor.parseColor("#2A3038"),
            metalBase = AndroidColor.parseColor("#677382"),
            metalHighlight = AndroidColor.parseColor("#B0BDCB"),
            rustOrTrim = AndroidColor.parseColor("#A67546"),
            shieldWood = AndroidColor.parseColor("#454E59"),
            shieldWoodDark = AndroidColor.parseColor("#2A3138"),
            shieldRim = AndroidColor.parseColor("#7D563B"),
            capeBase = AndroidColor.parseColor("#7C2D2D"),
            capeShadow = AndroidColor.parseColor("#4F1A1A"),
            beardBase = AndroidColor.parseColor("#757B82"),
            beardHighlight = AndroidColor.parseColor("#ABB3BC"),
            eyeGlow = AndroidColor.parseColor("#67E8F9"),
            eyeCore = AndroidColor.parseColor("#ECFEFF"),
            auraColor = AndroidColor.parseColor("#67E8F9")
        )
        DraugrRegularVariant.ASHEN_PYRE -> DraugrPalette(
            outline = AndroidColor.parseColor("#120D0D"),
            skinBase = AndroidColor.parseColor("#453B3B"),
            skinShadow = AndroidColor.parseColor("#292222"),
            tunicBase = AndroidColor.parseColor("#2B2323"),
            tunicDark = AndroidColor.parseColor("#1A1414"),
            tunicLight = AndroidColor.parseColor("#423636"),
            furBase = AndroidColor.parseColor("#4D423E"),
            furShadow = AndroidColor.parseColor("#2B2421"),
            metalDark = AndroidColor.parseColor("#241F1F"),
            metalBase = AndroidColor.parseColor("#524848"),
            metalHighlight = AndroidColor.parseColor("#918181"),
            rustOrTrim = AndroidColor.parseColor("#B54B1D"),
            shieldWood = AndroidColor.parseColor("#3B2B24"),
            shieldWoodDark = AndroidColor.parseColor("#241814"),
            shieldRim = AndroidColor.parseColor("#59392B"),
            capeBase = AndroidColor.parseColor("#38231E"),
            capeShadow = AndroidColor.parseColor("#1F120F"),
            beardBase = AndroidColor.parseColor("#4A4444"),
            beardHighlight = AndroidColor.parseColor("#786F6F"),
            eyeGlow = AndroidColor.parseColor("#F97316"),
            eyeCore = AndroidColor.parseColor("#FEF08A"),
            auraColor = AndroidColor.parseColor("#EA580C")
        )
    }

    private fun bossPalette(variant: DraugrBossVariant): DraugrPalette = when (variant) {
        DraugrBossVariant.DREAD_JARL -> DraugrPalette(
            outline = AndroidColor.parseColor("#101318"),
            skinBase = AndroidColor.parseColor("#566A7A"),
            skinShadow = AndroidColor.parseColor("#34434F"),
            tunicBase = AndroidColor.parseColor("#2B3440"),
            tunicDark = AndroidColor.parseColor("#1A2029"),
            tunicLight = AndroidColor.parseColor("#415061"),
            furBase = AndroidColor.parseColor("#7D756A"),
            furShadow = AndroidColor.parseColor("#4D4740"),
            metalDark = AndroidColor.parseColor("#262D36"),
            metalBase = AndroidColor.parseColor("#5F6E7D"),
            metalHighlight = AndroidColor.parseColor("#ADBFD1"),
            rustOrTrim = AndroidColor.parseColor("#D99A2B"),
            shieldWood = AndroidColor.parseColor("#3B4552"),
            shieldWoodDark = AndroidColor.parseColor("#232A33"),
            shieldRim = AndroidColor.parseColor("#C28725"),
            capeBase = AndroidColor.parseColor("#991B1B"),
            capeShadow = AndroidColor.parseColor("#5E0E0E"),
            beardBase = AndroidColor.parseColor("#708291"),
            beardHighlight = AndroidColor.parseColor("#B2C4D4"),
            eyeGlow = AndroidColor.parseColor("#67E8F9"),
            eyeCore = AndroidColor.parseColor("#ECFEFF"),
            auraColor = AndroidColor.parseColor("#67E8F9")
        )
        DraugrBossVariant.HELHEIM_DEATHLORD -> DraugrPalette(
            outline = AndroidColor.parseColor("#0A1014"),
            skinBase = AndroidColor.parseColor("#364E57"),
            skinShadow = AndroidColor.parseColor("#1C2C33"),
            tunicBase = AndroidColor.parseColor("#192830"),
            tunicDark = AndroidColor.parseColor("#0E181D"),
            tunicLight = AndroidColor.parseColor("#28404C"),
            furBase = AndroidColor.parseColor("#425457"),
            furShadow = AndroidColor.parseColor("#243133"),
            metalDark = AndroidColor.parseColor("#1F2F36"),
            metalBase = AndroidColor.parseColor("#48626B"),
            metalHighlight = AndroidColor.parseColor("#96B8C2"),
            rustOrTrim = AndroidColor.parseColor("#14B8A6"),
            shieldWood = AndroidColor.parseColor("#32454A"),
            shieldWoodDark = AndroidColor.parseColor("#1D2A2E"),
            shieldRim = AndroidColor.parseColor("#527078"),
            capeBase = AndroidColor.parseColor("#162A30"),
            capeShadow = AndroidColor.parseColor("#0B181C"),
            beardBase = AndroidColor.parseColor("#B0ACA0"),
            beardHighlight = AndroidColor.parseColor("#E6E2D5"),
            eyeGlow = AndroidColor.parseColor("#2DD4BF"),
            eyeCore = AndroidColor.parseColor("#CCFBF1"),
            auraColor = AndroidColor.parseColor("#14B8A6")
        )
        DraugrBossVariant.FROST_THANE -> DraugrPalette(
            outline = AndroidColor.parseColor("#0B1522"),
            skinBase = AndroidColor.parseColor("#658FB3"),
            skinShadow = AndroidColor.parseColor("#3B5D7D"),
            tunicBase = AndroidColor.parseColor("#1F3B57"),
            tunicDark = AndroidColor.parseColor("#12263B"),
            tunicLight = AndroidColor.parseColor("#345D85"),
            furBase = AndroidColor.parseColor("#DCEBF7"),
            furShadow = AndroidColor.parseColor("#92B5D1"),
            metalDark = AndroidColor.parseColor("#1F3952"),
            metalBase = AndroidColor.parseColor("#5788B3"),
            metalHighlight = AndroidColor.parseColor("#D4F1FF"),
            rustOrTrim = AndroidColor.parseColor("#38BDF8"),
            shieldWood = AndroidColor.parseColor("#2B5070"),
            shieldWoodDark = AndroidColor.parseColor("#19324A"),
            shieldRim = AndroidColor.parseColor("#7DD3FC"),
            capeBase = AndroidColor.parseColor("#254A6E"),
            capeShadow = AndroidColor.parseColor("#142C45"),
            beardBase = AndroidColor.parseColor("#9AC7E8"),
            beardHighlight = AndroidColor.parseColor("#EDF9FF"),
            eyeGlow = AndroidColor.parseColor("#38BDF8"),
            eyeCore = AndroidColor.parseColor("#F0F9FF"),
            auraColor = AndroidColor.parseColor("#38BDF8")
        )
        DraugrBossVariant.SEIDR_WARCHIEF -> DraugrPalette(
            outline = AndroidColor.parseColor("#0D0C18"),
            skinBase = AndroidColor.parseColor("#50527A"),
            skinShadow = AndroidColor.parseColor("#2E304F"),
            tunicBase = AndroidColor.parseColor("#232240"),
            tunicDark = AndroidColor.parseColor("#151429"),
            tunicLight = AndroidColor.parseColor("#393766"),
            furBase = AndroidColor.parseColor("#54526E"),
            furShadow = AndroidColor.parseColor("#313045"),
            metalDark = AndroidColor.parseColor("#1E1E36"),
            metalBase = AndroidColor.parseColor("#4C4C78"),
            metalHighlight = AndroidColor.parseColor("#9698CC"),
            rustOrTrim = AndroidColor.parseColor("#A855F7"),
            shieldWood = AndroidColor.parseColor("#262447"),
            shieldWoodDark = AndroidColor.parseColor("#17152E"),
            shieldRim = AndroidColor.parseColor("#7E22CE"),
            capeBase = AndroidColor.parseColor("#3B1F5E"),
            capeShadow = AndroidColor.parseColor("#221038"),
            beardBase = AndroidColor.parseColor("#6B6D94"),
            beardHighlight = AndroidColor.parseColor("#A9ABE0"),
            eyeGlow = AndroidColor.parseColor("#38BDF8"),
            eyeCore = AndroidColor.parseColor("#F3E8FF"),
            auraColor = AndroidColor.parseColor("#A855F7")
        )
        DraugrBossVariant.IRONCLAD_BREAKER -> DraugrPalette(
            outline = AndroidColor.parseColor("#101217"),
            skinBase = AndroidColor.parseColor("#4D545E"),
            skinShadow = AndroidColor.parseColor("#30353D"),
            tunicBase = AndroidColor.parseColor("#2E343D"),
            tunicDark = AndroidColor.parseColor("#1C2026"),
            tunicLight = AndroidColor.parseColor("#48515E"),
            furBase = AndroidColor.parseColor("#5E5852"),
            furShadow = AndroidColor.parseColor("#3B3733"),
            metalDark = AndroidColor.parseColor("#232830"),
            metalBase = AndroidColor.parseColor("#626C7A"),
            metalHighlight = AndroidColor.parseColor("#B0BAC9"),
            rustOrTrim = AndroidColor.parseColor("#B45309"),
            shieldWood = AndroidColor.parseColor("#39404A"),
            shieldWoodDark = AndroidColor.parseColor("#232830"),
            shieldRim = AndroidColor.parseColor("#808B9C"),
            capeBase = AndroidColor.parseColor("#3A3634"),
            capeShadow = AndroidColor.parseColor("#211F1E"),
            beardBase = AndroidColor.parseColor("#636B75"),
            beardHighlight = AndroidColor.parseColor("#9AA3B0"),
            eyeGlow = AndroidColor.parseColor("#F97316"),
            eyeCore = AndroidColor.parseColor("#FEF3C7"),
            auraColor = AndroidColor.parseColor("#F97316")
        )
        DraugrBossVariant.MUSPEL_REAVER -> DraugrPalette(
            outline = AndroidColor.parseColor("#120A09"),
            skinBase = AndroidColor.parseColor("#3D2A26"),
            skinShadow = AndroidColor.parseColor("#241714"),
            tunicBase = AndroidColor.parseColor("#291916"),
            tunicDark = AndroidColor.parseColor("#170D0B"),
            tunicLight = AndroidColor.parseColor("#452721"),
            furBase = AndroidColor.parseColor("#4A3028"),
            furShadow = AndroidColor.parseColor("#2B1A15"),
            metalDark = AndroidColor.parseColor("#211614"),
            metalBase = AndroidColor.parseColor("#4F3935"),
            metalHighlight = AndroidColor.parseColor("#8C6961"),
            rustOrTrim = AndroidColor.parseColor("#DC2626"),
            shieldWood = AndroidColor.parseColor("#301D1A"),
            shieldWoodDark = AndroidColor.parseColor("#1C100E"),
            shieldRim = AndroidColor.parseColor("#991B1B"),
            capeBase = AndroidColor.parseColor("#5C1814"),
            capeShadow = AndroidColor.parseColor("#330B09"),
            beardBase = AndroidColor.parseColor("#473A38"),
            beardHighlight = AndroidColor.parseColor("#7A6562"),
            eyeGlow = AndroidColor.parseColor("#F97316"),
            eyeCore = AndroidColor.parseColor("#FEF08A"),
            auraColor = AndroidColor.parseColor("#EF4444")
        )
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return AndroidColor.argb(
            alpha.coerceIn(0, 255),
            AndroidColor.red(color),
            AndroidColor.green(color),
            AndroidColor.blue(color)
        )
    }
}
