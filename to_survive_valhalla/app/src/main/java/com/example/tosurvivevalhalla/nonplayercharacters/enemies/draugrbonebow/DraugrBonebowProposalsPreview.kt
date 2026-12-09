package com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow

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
 * Vizuálne návrhy pre nepriateľa Draugr Lukostrelec (Draugr Bonebow):
 * - 6 návrhov pre bežného nepriateľa
 * - 6 návrhov pre bossa vychádzajúceho z Draugr Lukostrelca
 *
 * Všetky návrhy sa vykresľujú procedurálne v 2D cel-shaded štýle hry na tmavom severskom pozadí (#16241D).
 */

@Preview(
    name = "Draugr Lukostrelec - Prehľad 6 bežných návrhov",
    showBackground = true,
    backgroundColor = 0xFF0E1612,
    widthDp = 860,
    heightDp = 790
)
@Composable
fun DraugrBonebowRegularAllPreview() {
    val renderer = DraugrBonebowProposalsRenderer()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1612))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "DRAUGR LUKOSTRELEC / DRAUGR BONEBOW (BEŽNÝ NEPRIATEĽ) — 6 VIZUÁLNYCH NÁVRHOV",
            color = Color(0xFFE6DEC8),
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BonebowPreviewCard(
                title = "1. DRAUGR LUKOSTRELEC (Classic Draugr Bonebow)",
                subtitle = "Vybielené kosti, tmavozelený zotletý plášť s kapucňou, rohový luk, jedovato modrý hrot šípu",
                swatches = listOf(0xFF22282B, 0xFF4B5849, 0xFF697565, 0xFFD5D2C1, 0xFF38BDF8),
                accentBorder = Color(0xFF38BDF8),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, DraugrBonebowRegularVariant.CLASSIC_BONEBOW)
            }

            BonebowPreviewCard(
                title = "2. HROBOVÝ PRÍZRAK (Helheim Crypt-Stalker)",
                subtitle = "Prízračný pohrebný rubáš, železná čelenka, rebrový luk a tyrkysové šípy s hmlou duší",
                swatches = listOf(0xFF121B21, 0xFF2C434E, 0xFFCFCBC0, 0xFF2DD4BF, 0xFF99F6E4),
                accentBorder = Color(0xFF2DD4BF),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, DraugrBonebowRegularVariant.CRYPT_STALKER)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BonebowPreviewCard(
                title = "3. MRAZIVÝ OSTROSTRELEC (Niflheim Frost-Marksman)",
                subtitle = "Biela kožušinová kapucňa s námrazou, ľadové kryštály na pleci, cencúľový spomaľujúci šíp",
                swatches = listOf(0xFF132030, 0xFF3A5A78, 0xFFCBD5E1, 0xFFE0F2FE, 0xFF38BDF8),
                accentBorder = Color(0xFF7DD3FC),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, DraugrBonebowRegularVariant.FROST_MARKSMAN)
            }

            BonebowPreviewCard(
                title = "4. MOČIARNY PYTLIAK (Bog-Venom Bonebow)",
                subtitle = "Machová kapucňa s parôžkom, kostený luk omotaný lianami a jedovato zelený šíp",
                swatches = listOf(0xFF191F16, 0xFF3D4F34, 0xFF8A816B, 0xFFB7B099, 0xFFA3E635),
                accentBorder = Color(0xFF84CC16),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, DraugrBonebowRegularVariant.BOG_POACHER)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BonebowPreviewCard(
                title = "5. KRKAVÍ STOPÁR (Carrion Crow-Archer)",
                subtitle = "Havrania perová pelerína, kostená zobáková maska, reflexný rohový luk a krvavý hrot",
                swatches = listOf(0xFF14151B, 0xFF2F3340, 0xFFD6CFC2, 0xFF991B1B, 0xFFF59E0B),
                accentBorder = Color(0xFFDC2626),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, DraugrBonebowRegularVariant.RAVEN_TRACKER)
            }

            BonebowPreviewCard(
                title = "6. POPOLAVÝ STRELEC (Muspel Pyre-Archer)",
                subtitle = "Zuhoľnatené kosti s uhlíkmi, obhorený plášť, železom kovaný luk a horiaci šíp",
                swatches = listOf(0xFF181312, 0xFF3B2D2A, 0xFF9B8A7E, 0xFFF97316, 0xFFFEF08A),
                accentBorder = Color(0xFFF97316),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawRegular(canvas, cx, cy, size, DraugrBonebowRegularVariant.ASHEN_LONGBOW)
            }
        }
    }
}

@Preview(
    name = "Boss Draugr Lukostrelec - Prehľad 6 boss návrhov",
    showBackground = true,
    backgroundColor = 0xFF0E1612,
    widthDp = 860,
    heightDp = 790
)
@Composable
fun DraugrBonebowBossAllPreview() {
    val renderer = DraugrBonebowProposalsRenderer()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1612))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "BOSS DRAUGR LUKOSTRELEC (DRAUGR BONEBOW) — 6 VIZUÁLNYCH NÁVRHOV BOSSA",
            color = Color(0xFFF3D27A),
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BonebowPreviewCard(
                title = "B1. KOSTNÝ LOVEC (Dread Huntsman)",
                subtitle = "Parohatá zlatá koruna, tmavozelený lovcov plášť, veľký rohový luk a 3-šípová modrá salva",
                swatches = listOf(0xFF181F1D, 0xFF475A47, 0xFFDCD8C8, 0xFFD99A2B, 0xFF38BDF8),
                accentBorder = Color(0xFFEAB308),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, DraugrBonebowBossVariant.BONE_HUNTSMAN)
            }

            BonebowPreviewCard(
                title = "B2. HELHEIMSKÝ OSTREĽOVAČ (Helheim Soul-Sniper)",
                subtitle = "Železná koruna pod kapucňou, žiariace rebrá, vznášajúce sa lebky a chrbticový veľký luk",
                swatches = listOf(0xFF0D161B, 0xFF223A44, 0xFFD4D2C5, 0xFF14B8A6, 0xFF99F6E4),
                accentBorder = Color(0xFF2DD4BF),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, DraugrBonebowBossVariant.HELHEIM_REAPER_BOW)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BonebowPreviewCard(
                title = "B3. MRAZIVÝ PÁN VETRA (Fimbulvetr Wind-Reaver)",
                subtitle = "Ľadovcová koruna, biely vlčí kožušinový plášť, kryštálový veľký luk a mrazivá salva",
                swatches = listOf(0xFF0F1C2B, 0xFF2B4C6F, 0xFF93C5FD, 0xFFE0F7FF, 0xFF38BDF8),
                accentBorder = Color(0xFF38BDF8),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, DraugrBonebowBossVariant.FIMBUL_FROSTBOW)
            }

            BonebowPreviewCard(
                title = "B4. SEIDR RUNOSTRELEC (Seidr Rune-Marksman)",
                subtitle = "Fialovo-zlatý rituálny plášť, runový diadém, levitujúce runy a energetický runový šíp",
                swatches = listOf(0xFF141122, 0xFF342C5E, 0xFFD8D4C8, 0xFFA855F7, 0xFF38BDF8),
                accentBorder = Color(0xFFA855F7),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, DraugrBonebowBossVariant.SEIDR_RUNEBOW)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BonebowPreviewCard(
                title = "B5. PRASTARÝ PAROHATÝ (Blighted Stag-Lord)",
                subtitle = "Obria jelenia lebka s machovým parožím, pralesný plášť, parohový luk a morový troj-šíp",
                swatches = listOf(0xFF151B13, 0xFF384B2F, 0xFFCEC6B0, 0xFF84CC16, 0xFFD9F99D),
                accentBorder = Color(0xFF84CC16),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, DraugrBonebowBossVariant.ELDER_ANTLER_ARCHER)
            }

            BonebowPreviewCard(
                title = "B6. MUSPELSKÝ LUKOSTRELEC (Surtur's Cinder-Archer)",
                subtitle = "Čierna rohatá koruna v plameňoch, obhorený karmínový plášť, lávový luk a ohnivá salva",
                swatches = listOf(0xFF160D0C, 0xFF3B1E18, 0xFFB91C1C, 0xFFF97316, 0xFFFEF08A),
                accentBorder = Color(0xFFFF5A1F),
                modifier = Modifier.weight(1f)
            ) { canvas, cx, cy, size ->
                renderer.drawBoss(canvas, cx, cy, size, DraugrBonebowBossVariant.MUSPEL_PYREBOW)
            }
        }
    }
}

// --- Jednotlivé náhľady (6 bežných) ---

@Preview(name = "Bežný 1 - Draugr Lukostrelec (Klasik)", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrBonebowRegular1Preview() {
    val renderer = DraugrBonebowProposalsRenderer()
    SingleBonebowContainer {
        BonebowPreviewCard(
            title = "1. DRAUGR LUKOSTRELEC (Classic Draugr Bonebow)",
            subtitle = "Vybielené kosti, tmavozelený zotletý plášť s kapucňou, rohový luk, jedovato modrý hrot šípu",
            swatches = listOf(0xFF22282B, 0xFF4B5849, 0xFF697565, 0xFFD5D2C1, 0xFF38BDF8),
            accentBorder = Color(0xFF38BDF8)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, DraugrBonebowRegularVariant.CLASSIC_BONEBOW)
        }
    }
}

@Preview(name = "Bežný 2 - Hrobový Prízrak", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrBonebowRegular2Preview() {
    val renderer = DraugrBonebowProposalsRenderer()
    SingleBonebowContainer {
        BonebowPreviewCard(
            title = "2. HROBOVÝ PRÍZRAK (Helheim Crypt-Stalker)",
            subtitle = "Prízračný pohrebný rubáš, železná čelenka, rebrový luk a tyrkysové šípy s hmlou duší",
            swatches = listOf(0xFF121B21, 0xFF2C434E, 0xFFCFCBC0, 0xFF2DD4BF, 0xFF99F6E4),
            accentBorder = Color(0xFF2DD4BF)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, DraugrBonebowRegularVariant.CRYPT_STALKER)
        }
    }
}

@Preview(name = "Bežný 3 - Mrazivý Ostrostrelec", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrBonebowRegular3Preview() {
    val renderer = DraugrBonebowProposalsRenderer()
    SingleBonebowContainer {
        BonebowPreviewCard(
            title = "3. MRAZIVÝ OSTROSTRELEC (Niflheim Frost-Marksman)",
            subtitle = "Biela kožušinová kapucňa s námrazou, ľadové kryštály na pleci, cencúľový spomaľujúci šíp",
            swatches = listOf(0xFF132030, 0xFF3A5A78, 0xFFCBD5E1, 0xFFE0F2FE, 0xFF38BDF8),
            accentBorder = Color(0xFF7DD3FC)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, DraugrBonebowRegularVariant.FROST_MARKSMAN)
        }
    }
}

@Preview(name = "Bežný 4 - Močiarny Pytliak", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrBonebowRegular4Preview() {
    val renderer = DraugrBonebowProposalsRenderer()
    SingleBonebowContainer {
        BonebowPreviewCard(
            title = "4. MOČIARNY PYTLIAK (Bog-Venom Bonebow)",
            subtitle = "Machová kapucňa s parôžkom, kostený luk omotaný lianami a jedovato zelený šíp",
            swatches = listOf(0xFF191F16, 0xFF3D4F34, 0xFF8A816B, 0xFFB7B099, 0xFFA3E635),
            accentBorder = Color(0xFF84CC16)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, DraugrBonebowRegularVariant.BOG_POACHER)
        }
    }
}

@Preview(name = "Bežný 5 - Krkaví Stopár", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrBonebowRegular5Preview() {
    val renderer = DraugrBonebowProposalsRenderer()
    SingleBonebowContainer {
        BonebowPreviewCard(
            title = "5. KRKAVÍ STOPÁR (Carrion Crow-Archer)",
            subtitle = "Havrania perová pelerína, kostená zobáková maska, reflexný rohový luk a krvavý hrot",
            swatches = listOf(0xFF14151B, 0xFF2F3340, 0xFFD6CFC2, 0xFF991B1B, 0xFFF59E0B),
            accentBorder = Color(0xFFDC2626)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, DraugrBonebowRegularVariant.RAVEN_TRACKER)
        }
    }
}

@Preview(name = "Bežný 6 - Popolavý Strelec", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrBonebowRegular6Preview() {
    val renderer = DraugrBonebowProposalsRenderer()
    SingleBonebowContainer {
        BonebowPreviewCard(
            title = "6. POPOLAVÝ STRELEC (Muspel Pyre-Archer)",
            subtitle = "Zuhoľnatené kosti s uhlíkmi, obhorený plášť, železom kovaný luk a horiaci šíp",
            swatches = listOf(0xFF181312, 0xFF3B2D2A, 0xFF9B8A7E, 0xFFF97316, 0xFFFEF08A),
            accentBorder = Color(0xFFF97316)
        ) { canvas, cx, cy, size ->
            renderer.drawRegular(canvas, cx, cy, size, DraugrBonebowRegularVariant.ASHEN_LONGBOW)
        }
    }
}

// --- Jednotlivé náhľady (6 bossov) ---

@Preview(name = "Boss 1 - Kostný Lovec", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrBonebowBoss1Preview() {
    val renderer = DraugrBonebowProposalsRenderer()
    SingleBonebowContainer {
        BonebowPreviewCard(
            title = "B1. KOSTNÝ LOVEC (Dread Huntsman)",
            subtitle = "Parohatá zlatá koruna, tmavozelený lovcov plášť, veľký rohový luk a 3-šípová modrá salva",
            swatches = listOf(0xFF181F1D, 0xFF475A47, 0xFFDCD8C8, 0xFFD99A2B, 0xFF38BDF8),
            accentBorder = Color(0xFFEAB308)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, DraugrBonebowBossVariant.BONE_HUNTSMAN)
        }
    }
}

@Preview(name = "Boss 2 - Helheimský Ostreľovač", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrBonebowBoss2Preview() {
    val renderer = DraugrBonebowProposalsRenderer()
    SingleBonebowContainer {
        BonebowPreviewCard(
            title = "B2. HELHEIMSKÝ OSTREĽOVAČ (Helheim Soul-Sniper)",
            subtitle = "Železná koruna pod kapucňou, žiariace rebrá, vznášajúce sa lebky a chrbticový veľký luk",
            swatches = listOf(0xFF0D161B, 0xFF223A44, 0xFFD4D2C5, 0xFF14B8A6, 0xFF99F6E4),
            accentBorder = Color(0xFF2DD4BF)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, DraugrBonebowBossVariant.HELHEIM_REAPER_BOW)
        }
    }
}

@Preview(name = "Boss 3 - Mrazivý Pán Vetra", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrBonebowBoss3Preview() {
    val renderer = DraugrBonebowProposalsRenderer()
    SingleBonebowContainer {
        BonebowPreviewCard(
            title = "B3. MRAZIVÝ PÁN VETRA (Fimbulvetr Wind-Reaver)",
            subtitle = "Ľadovcová koruna, biely vlčí kožušinový plášť, kryštálový veľký luk a mrazivá salva",
            swatches = listOf(0xFF0F1C2B, 0xFF2B4C6F, 0xFF93C5FD, 0xFFE0F7FF, 0xFF38BDF8),
            accentBorder = Color(0xFF38BDF8)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, DraugrBonebowBossVariant.FIMBUL_FROSTBOW)
        }
    }
}

@Preview(name = "Boss 4 - Seidr Runostrelec", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrBonebowBoss4Preview() {
    val renderer = DraugrBonebowProposalsRenderer()
    SingleBonebowContainer {
        BonebowPreviewCard(
            title = "B4. SEIDR RUNOSTRELEC (Seidr Rune-Marksman)",
            subtitle = "Fialovo-zlatý rituálny plášť, runový diadém, levitujúce runy a energetický runový šíp",
            swatches = listOf(0xFF141122, 0xFF342C5E, 0xFFD8D4C8, 0xFFA855F7, 0xFF38BDF8),
            accentBorder = Color(0xFFA855F7)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, DraugrBonebowBossVariant.SEIDR_RUNEBOW)
        }
    }
}

@Preview(name = "Boss 5 - Prastarý Parohatý", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrBonebowBoss5Preview() {
    val renderer = DraugrBonebowProposalsRenderer()
    SingleBonebowContainer {
        BonebowPreviewCard(
            title = "B5. PRASTARÝ PAROHATÝ (Blighted Stag-Lord)",
            subtitle = "Obria jelenia lebka s machovým parožím, pralesný plášť, parohový luk a morový troj-šíp",
            swatches = listOf(0xFF151B13, 0xFF384B2F, 0xFFCEC6B0, 0xFF84CC16, 0xFFD9F99D),
            accentBorder = Color(0xFF84CC16)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, DraugrBonebowBossVariant.ELDER_ANTLER_ARCHER)
        }
    }
}

@Preview(name = "Boss 6 - Muspelský Lukostrelec", showBackground = true, backgroundColor = 0xFF0E1612, widthDp = 460, heightDp = 295)
@Composable
fun DraugrBonebowBoss6Preview() {
    val renderer = DraugrBonebowProposalsRenderer()
    SingleBonebowContainer {
        BonebowPreviewCard(
            title = "B6. MUSPELSKÝ LUKOSTRELEC (Surtur's Cinder-Archer)",
            subtitle = "Čierna rohatá koruna v plameňoch, obhorený karmínový plášť, lávový luk a ohnivá salva",
            swatches = listOf(0xFF160D0C, 0xFF3B1E18, 0xFFB91C1C, 0xFFF97316, 0xFFFEF08A),
            accentBorder = Color(0xFFFF5A1F)
        ) { canvas, cx, cy, size ->
            renderer.drawBoss(canvas, cx, cy, size, DraugrBonebowBossVariant.MUSPEL_PYREBOW)
        }
    }
}

@Composable
private fun SingleBonebowContainer(content: @Composable () -> Unit) {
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
private fun BonebowPreviewCard(
    title: String,
    subtitle: String,
    swatches: List<Long>,
    accentBorder: Color,
    modifier: Modifier = Modifier,
    drawArcher: (Canvas, Float, Float, Float) -> Unit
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

                val groundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.parseColor("#1D2E25")
                    style = Paint.Style.FILL
                }
                nativeCanvas.drawOval(
                    RectF(w * 0.14f, h * 0.68f, w * 0.86f, h * 0.92f),
                    groundPaint
                )

                val spriteSize = minOf(w * 0.42f, h * 0.84f)
                drawArcher(nativeCanvas, w * 0.44f, h * 0.56f, spriteSize)
            }
        }
    }
}

enum class DraugrBonebowRegularVariant {
    CLASSIC_BONEBOW,
    CRYPT_STALKER,
    FROST_MARKSMAN,
    BOG_POACHER,
    RAVEN_TRACKER,
    ASHEN_LONGBOW
}

enum class DraugrBonebowBossVariant {
    BONE_HUNTSMAN,
    HELHEIM_REAPER_BOW,
    FIMBUL_FROSTBOW,
    SEIDR_RUNEBOW,
    ELDER_ANTLER_ARCHER,
    MUSPEL_PYREBOW
}

private data class BonebowPalette(
    val outline: Int,
    val boneBase: Int,
    val boneShadow: Int,
    val boneHighlight: Int,
    val cloakBase: Int,
    val cloakShadow: Int,
    val cloakLight: Int,
    val hoodInner: Int,
    val leatherBase: Int,
    val leatherDark: Int,
    val trimOrMetal: Int,
    val metalHighlight: Int,
    val bowBase: Int,
    val bowShadow: Int,
    val bowWrap: Int,
    val stringColor: Int,
    val arrowShaft: Int,
    val arrowTipGlow: Int,
    val arrowTipCore: Int,
    val fletchingColor: Int,
    val eyeGlow: Int,
    val eyeCore: Int,
    val auraColor: Int = 0
)

/**
 * Procedurálny 2D cel-shaded renderer pre 6 bežných a 6 boss návrhov Draugr Lukostrelca (Draugr Bonebow).
 */
class DraugrBonebowProposalsRenderer {

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#7005090E")
        style = Paint.Style.FILL
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val path = Path()
    private val rect = RectF()

    fun drawRegular(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        spriteSize: Float,
        variant: DraugrBonebowRegularVariant
    ) {
        val p = paletteForRegular(variant)
        val s = spriteSize * 0.0102f
        val outlineW = (2.3f * s).coerceAtLeast(1.4f)

        canvas.save()
        canvas.translate(cx, cy)

        // 1. Tieň na zemi + jemná hmla pre spektrálne varianty
        if (variant == DraugrBonebowRegularVariant.CRYPT_STALKER || variant == DraugrBonebowRegularVariant.ASHEN_LONGBOW) {
            drawGroundAura(canvas, s, p.auraColor, isBoss = false)
        }
        rect.set(-40f * s, 27f * s, 44f * s, 43f * s)
        canvas.drawOval(rect, shadowPaint)

        // 2. Zotletý plášť a tulec na chrbte
        drawTatteredCloak(canvas, s, p, outlineW, isBoss = false, feathered = variant == DraugrBonebowRegularVariant.RAVEN_TRACKER, burned = variant == DraugrBonebowRegularVariant.ASHEN_LONGBOW)
        drawBackQuiver(canvas, s, p, outlineW, isBoss = false, frosty = variant == DraugrBonebowRegularVariant.FROST_MARKSMAN, mossy = variant == DraugrBonebowRegularVariant.BOG_POACHER)

        // 3. Kostlivé nohy v lukostreleckom postoji
        drawSkeletalLegs(canvas, s, p, outlineW, isBoss = false)

        // 4. Vyziabnutý trup s odhalenými rebrami a roztrhanou tunikou
        drawSkeletalTorso(
            canvas, s, p, outlineW,
            isBoss = false,
            glowingRibCore = variant == DraugrBonebowRegularVariant.CRYPT_STALKER || variant == DraugrBonebowRegularVariant.ASHEN_LONGBOW,
            mossy = variant == DraugrBonebowRegularVariant.BOG_POACHER,
            frosty = variant == DraugrBonebowRegularVariant.FROST_MARKSMAN,
            feathered = variant == DraugrBonebowRegularVariant.RAVEN_TRACKER
        )

        // 5. Zadná napínacia ruka (drží tetivu za telom)
        drawDrawingArm(canvas, s, p, outlineW, isBoss = false)

        // 6. Lebka / kapucňa / maska podľa variantu
        drawRegularHead(canvas, s, p, outlineW, variant)

        // 7. Predná ruka držiaca luk + rohový/kostený luk + natiahnutý šíp
        drawBowAndFrontArm(
            canvas, s, p, outlineW,
            isBoss = false,
            variantRegular = variant,
            variantBoss = null
        )

        // 8. Atmosférické častice
        drawRegularParticles(canvas, s, p, variant)

        canvas.restore()
    }

    fun drawBoss(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        spriteSize: Float,
        variant: DraugrBonebowBossVariant
    ) {
        val p = paletteForBoss(variant)
        val s = spriteSize * 0.0094f
        val outlineW = (2.45f * s).coerceAtLeast(1.5f)

        canvas.save()
        canvas.translate(cx, cy + 7f * s)

        // 1. Bossovská zemná aura + tieň
        drawGroundAura(canvas, s, p.auraColor, isBoss = true)
        if (variant == DraugrBonebowBossVariant.SEIDR_RUNEBOW) {
            drawGroundRuneRing(canvas, s, p.auraColor, p.arrowTipGlow)
        }
        rect.set(-48f * s, 26f * s, 52f * s, 44f * s)
        canvas.drawOval(rect, shadowPaint)

        // 2. Kráľovský/bossovský potrhaný plášť + obrovský tulec
        drawTatteredCloak(
            canvas, s, p, outlineW,
            isBoss = true,
            feathered = false,
            burned = variant == DraugrBonebowBossVariant.MUSPEL_PYREBOW,
            goldTrim = variant == DraugrBonebowBossVariant.BONE_HUNTSMAN || variant == DraugrBonebowBossVariant.SEIDR_RUNEBOW
        )
        drawBackQuiver(
            canvas, s, p, outlineW,
            isBoss = true,
            frosty = variant == DraugrBonebowBossVariant.FIMBUL_FROSTBOW,
            mossy = variant == DraugrBonebowBossVariant.ELDER_ANTLER_ARCHER
        )

        // 3. Nohy bossa
        drawSkeletalLegs(canvas, s, p, outlineW, isBoss = true)

        // 4. Trup bossa (hrudný kôš, plecia, trofeje)
        drawSkeletalTorso(
            canvas, s, p, outlineW,
            isBoss = true,
            glowingRibCore = variant == DraugrBonebowBossVariant.HELHEIM_REAPER_BOW || variant == DraugrBonebowBossVariant.MUSPEL_PYREBOW || variant == DraugrBonebowBossVariant.SEIDR_RUNEBOW,
            mossy = variant == DraugrBonebowBossVariant.ELDER_ANTLER_ARCHER,
            frosty = variant == DraugrBonebowBossVariant.FIMBUL_FROSTBOW,
            feathered = false
        )
        drawBossShoulders(canvas, s, p, outlineW, variant)

        // 5. Zadná napínacia ruka
        drawDrawingArm(canvas, s, p, outlineW, isBoss = true)

        // 6. Hlava / koruna / parohy bossa
        drawBossHead(canvas, s, p, outlineW, variant)

        // 7. Veľký kostený/runový luk + multi-šípová salva alebo energetický šíp
        drawBowAndFrontArm(
            canvas, s, p, outlineW,
            isBoss = true,
            variantRegular = null,
            variantBoss = variant
        )

        // 8. Bossovské častice (lebky, runy, iskry, ľad, mor)
        drawBossParticles(canvas, s, p, variant)

        canvas.restore()
    }

    // ------------------------------------------------------------------------
    // ZEM, PLÁŠŤ A TULEC
    // ------------------------------------------------------------------------

    private fun drawGroundAura(canvas: Canvas, s: Float, auraColor: Int, isBoss: Boolean) {
        if (auraColor == 0) return
        val rx = if (isBoss) 62f * s else 44f * s
        val ry = if (isBoss) 20f * s else 14f * s
        glowPaint.shader = RadialGradient(
            0f, 34f * s, rx,
            intArrayOf(
                withAlpha(auraColor, if (isBoss) 115 else 75),
                withAlpha(auraColor, if (isBoss) 42 else 22),
                AndroidColor.TRANSPARENT
            ),
            floatArrayOf(0f, 0.58f, 1f),
            Shader.TileMode.CLAMP
        )
        rect.set(-rx, 34f * s - ry, rx, 34f * s + ry)
        canvas.drawOval(rect, glowPaint)
        glowPaint.shader = null
    }

    private fun drawGroundRuneRing(canvas: Canvas, s: Float, ringColor: Int, glowColor: Int) {
        strokePaint.color = withAlpha(ringColor, 165)
        strokePaint.strokeWidth = 2.0f * s
        rect.set(-54f * s, 21f * s, 54f * s, 45f * s)
        canvas.drawOval(rect, strokePaint)

        strokePaint.color = withAlpha(glowColor, 130)
        strokePaint.strokeWidth = 1.2f * s
        rect.set(-44f * s, 25f * s, 44f * s, 41f * s)
        canvas.drawOval(rect, strokePaint)
    }

    private fun drawTatteredCloak(
        canvas: Canvas,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        isBoss: Boolean,
        feathered: Boolean,
        burned: Boolean,
        goldTrim: Boolean = false
    ) {
        val backX = if (isBoss) -52f else -42f
        val topY = if (isBoss) -26f else -22f
        val botY = if (isBoss) 34f else 28f

        // Vnútorný tieň plášťa
        path.reset()
        path.moveTo(-10f * s, topY * s)
        path.quadTo((backX + 6f) * s, -4f * s, (backX + 2f) * s, (botY - 2f) * s)
        path.lineTo((backX + 16f) * s, (botY - 8f) * s)
        path.lineTo((backX + 24f) * s, (botY + 1f) * s)
        path.lineTo(-10f * s, (botY - 6f) * s)
        path.lineTo(10f * s, (botY - 9f) * s)
        path.lineTo(6f * s, topY * s)
        path.close()
        fillPaint.color = p.cloakShadow
        canvas.drawPath(path, fillPaint)

        // Hlavná vrstva potrhaného plášťa
        path.reset()
        path.moveTo(-14f * s, (topY + 2f) * s)
        path.quadTo((backX - 2f) * s, -6f * s, backX * s, (botY - 6f) * s)
        path.lineTo((backX + 10f) * s, (botY - 12f) * s)
        path.lineTo((backX + 17f) * s, botY * s)
        path.lineTo((backX + 27f) * s, (botY - 10f) * s)
        path.lineTo((backX + 35f) * s, (botY - 1f) * s)
        path.lineTo(-6f * s, (botY - 11f) * s)
        path.lineTo(2f * s, (topY + 4f) * s)
        path.close()
        fillPaint.color = p.cloakBase
        canvas.drawPath(path, fillPaint)

        // Svetlý záhyb plášťa
        path.reset()
        path.moveTo(-16f * s, (topY + 5f) * s)
        path.quadTo((backX + 6f) * s, -2f * s, (backX + 9f) * s, (botY - 15f) * s)
        path.lineTo((backX + 17f) * s, (botY - 16f) * s)
        path.quadTo((backX + 14f) * s, -2f * s, -10f * s, (topY + 7f) * s)
        path.close()
        fillPaint.color = p.cloakLight
        canvas.drawPath(path, fillPaint)

        if (feathered) {
            // Havranie pierka lemujúce zadný plášť
            fillPaint.color = p.cloakShadow
            for (i in 0..4) {
                val fx = (backX + 4f + i * 7.5f) * s
                val fy = (botY - 14f + (i % 2) * 5f) * s
                path.reset()
                path.moveTo(fx, fy - 7f * s)
                path.lineTo(fx - 4f * s, fy + 6f * s)
                path.lineTo(fx + 3f * s, fy + 2f * s)
                path.close()
                canvas.drawPath(path, fillPaint)
            }
        }

        if (goldTrim) {
            strokePaint.color = p.trimOrMetal
            strokePaint.strokeWidth = 2.0f * s
            path.reset()
            path.moveTo(backX * s, (botY - 8f) * s)
            path.lineTo((backX + 10f) * s, (botY - 14f) * s)
            path.lineTo((backX + 17f) * s, (botY - 3f) * s)
            path.lineTo((backX + 27f) * s, (botY - 12f) * s)
            canvas.drawPath(path, strokePaint)
        }

        if (burned) {
            // Žeravé okraje spáleného plášťa
            strokePaint.color = p.arrowTipGlow
            strokePaint.strokeWidth = 2.2f * s
            path.reset()
            path.moveTo(backX * s, (botY - 6f) * s)
            path.lineTo((backX + 10f) * s, (botY - 12f) * s)
            path.lineTo((backX + 17f) * s, botY * s)
            path.lineTo((backX + 27f) * s, (botY - 10f) * s)
            canvas.drawPath(path, strokePaint)
        }

        // Kontúra plášťa
        strokePaint.color = p.outline
        strokePaint.strokeWidth = outlineW
        path.reset()
        path.moveTo(-14f * s, (topY + 2f) * s)
        path.quadTo((backX - 2f) * s, -6f * s, backX * s, (botY - 6f) * s)
        path.lineTo((backX + 10f) * s, (botY - 12f) * s)
        path.lineTo((backX + 17f) * s, botY * s)
        path.lineTo((backX + 27f) * s, (botY - 10f) * s)
        path.lineTo((backX + 35f) * s, (botY - 1f) * s)
        path.lineTo(-6f * s, (botY - 11f) * s)
        canvas.drawPath(path, strokePaint)
    }

    private fun drawBackQuiver(
        canvas: Canvas,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        isBoss: Boolean,
        frosty: Boolean,
        mossy: Boolean
    ) {
        canvas.save()
        canvas.translate(-17f * s, -17f * s)
        canvas.rotate(-26f)

        val qw = if (isBoss) 11f * s else 8.5f * s
        val qh = if (isBoss) 28f * s else 23f * s

        // Šípy trčiace z tulca
        val arrowCount = if (isBoss) 4 else 3
        for (i in 0 until arrowCount) {
            val ax = (-qw * 0.55f) + i * (qw * 1.1f / (arrowCount - 1))
            val topY = -qh * 0.5f - (9f + (i % 2) * 3.5f) * s
            strokePaint.color = p.arrowShaft
            strokePaint.strokeWidth = 2.0f * s
            canvas.drawLine(ax, -qh * 0.45f, ax, topY, strokePaint)

            // Operenie šípu
            fillPaint.color = p.fletchingColor
            path.reset()
            path.moveTo(ax, topY)
            path.lineTo(ax - 3.2f * s, topY + 5f * s)
            path.lineTo(ax + 3.2f * s, topY + 5f * s)
            path.close()
            canvas.drawPath(path, fillPaint)
            strokePaint.color = p.outline
            strokePaint.strokeWidth = 1.0f * s
            canvas.drawPath(path, strokePaint)
        }

        // Telo tulca
        rect.set(-qw * 0.5f, -qh * 0.5f, qw * 0.5f, qh * 0.5f)
        fillPaint.color = p.leatherBase
        canvas.drawRoundRect(rect, 3f * s, 3f * s, fillPaint)

        // Tieňová polovica tulca
        rect.set(-qw * 0.5f, -qh * 0.5f, 0f, qh * 0.5f)
        fillPaint.color = p.leatherDark
        canvas.drawRoundRect(rect, 2f * s, 2f * s, fillPaint)

        // Horný obrúčkový lem tulca
        rect.set(-qw * 0.6f, -qh * 0.54f, qw * 0.6f, -qh * 0.34f)
        fillPaint.color = p.trimOrMetal
        canvas.drawRoundRect(rect, 2f * s, 2f * s, fillPaint)

        if (frosty) {
            fillPaint.color = p.metalHighlight
            path.reset()
            path.moveTo(-qw * 0.5f, -qh * 0.2f)
            path.lineTo(-qw * 0.95f, -qh * 0.4f)
            path.lineTo(-qw * 0.3f, 0f)
            path.close()
            canvas.drawPath(path, fillPaint)
        }
        if (mossy) {
            fillPaint.color = p.cloakLight
            canvas.drawCircle(-qw * 0.35f, -qh * 0.1f, 3.5f * s, fillPaint)
            canvas.drawCircle(qw * 0.25f, qh * 0.12f, 3f * s, fillPaint)
        }

        rect.set(-qw * 0.5f, -qh * 0.5f, qw * 0.5f, qh * 0.5f)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawRoundRect(rect, 3f * s, 3f * s, strokePaint)

        canvas.restore()
    }

    // ------------------------------------------------------------------------
    // KOSTLIVÉ NOHY A TRUP
    // ------------------------------------------------------------------------

    private fun drawSkeletalLegs(
        canvas: Canvas,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        isBoss: Boolean
    ) {
        val boneW = if (isBoss) 5.5f * s else 4.6f * s

        // Zadná noha (opretá dozadu)
        drawSkeletalLimb(canvas, -8f * s, 11f * s, -16f * s, 23f * s, -22f * s, 34f * s, boneW, p, outlineW, isBack = true)
        drawRaggedBoot(canvas, -22f * s, 34f * s, s, p, outlineW, isBack = true)

        // Predná noha (vykročená dopredu v streleckom postoji)
        drawSkeletalLimb(canvas, 5f * s, 11f * s, 12f * s, 22f * s, 16f * s, 35f * s, boneW, p, outlineW, isBack = false)
        drawRaggedBoot(canvas, 16f * s, 35f * s, s, p, outlineW, isBack = false)
    }

    private fun drawSkeletalLimb(
        canvas: Canvas,
        x0: Float, y0: Float,
        x1: Float, y1: Float,
        x2: Float, y2: Float,
        width: Float,
        p: BonebowPalette,
        outlineW: Float,
        isBack: Boolean
    ) {
        strokePaint.color = p.outline
        strokePaint.strokeWidth = width + outlineW * 1.4f
        canvas.drawLine(x0, y0, x1, y1, strokePaint)
        canvas.drawLine(x1, y1, x2, y2, strokePaint)

        strokePaint.color = if (isBack) p.boneShadow else p.boneBase
        strokePaint.strokeWidth = width
        canvas.drawLine(x0, y0, x1, y1, strokePaint)
        canvas.drawLine(x1, y1, x2, y2, strokePaint)

        // Kĺb kolena
        fillPaint.color = if (isBack) p.boneShadow else p.boneHighlight
        canvas.drawCircle(x1, y1, width * 0.65f, fillPaint)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = outlineW * 0.75f
        canvas.drawCircle(x1, y1, width * 0.65f, strokePaint)
    }

    private fun drawRaggedBoot(
        canvas: Canvas,
        fx: Float,
        fy: Float,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        isBack: Boolean
    ) {
        path.reset()
        path.moveTo(fx - 4.5f * s, fy - 7f * s)
        path.lineTo(fx + 3.5f * s, fy - 7f * s)
        path.lineTo(fx + 5f * s, fy)
        path.lineTo(fx + 10.5f * s, fy + 2.5f * s)
        path.lineTo(fx + 9.5f * s, fy + 5.5f * s)
        path.lineTo(fx - 5.5f * s, fy + 5.5f * s)
        path.close()
        fillPaint.color = if (isBack) p.leatherDark else p.leatherBase
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = outlineW * 0.85f
        canvas.drawPath(path, strokePaint)
    }

    private fun drawSkeletalTorso(
        canvas: Canvas,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        isBoss: Boolean,
        glowingRibCore: Boolean,
        mossy: Boolean,
        frosty: Boolean,
        feathered: Boolean
    ) {
        val wMul = if (isBoss) 1.15f else 1.0f

        // Zotletá spodná tunika / panva
        path.reset()
        path.moveTo(-13f * s * wMul, -15f * s)
        path.lineTo(13f * s * wMul, -14f * s)
        path.lineTo(11f * s * wMul, 14f * s)
        path.lineTo(5f * s, 19f * s)
        path.lineTo(-2f * s, 14f * s)
        path.lineTo(-8f * s, 20f * s)
        path.lineTo(-14f * s * wMul, 12f * s)
        path.close()
        fillPaint.color = p.cloakShadow
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = outlineW
        canvas.drawPath(path, strokePaint)

        // Vnútorná temnota hrudného koša (prípadne žiariace jadro duší/žeravosti)
        rect.set(-9.5f * s * wMul, -14f * s, 10.5f * s * wMul, 5f * s)
        if (glowingRibCore) {
            glowPaint.shader = RadialGradient(
                1f * s, -5f * s, 13f * s,
                intArrayOf(p.arrowTipCore, p.arrowTipGlow, p.hoodInner),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawOval(rect, glowPaint)
            glowPaint.shader = null
        } else {
            fillPaint.color = p.hoodInner
            canvas.drawOval(rect, fillPaint)
        }

        // Chrbtica / hrudná kosť + 4 páry odhalených rebier
        strokePaint.color = p.boneShadow
        strokePaint.strokeWidth = 3.2f * s
        canvas.drawLine(1f * s, -15f * s, 0f, 7f * s, strokePaint)

        for (i in 0..3) {
            val ry = (-12f + i * 4.7f) * s
            val rw = (10.5f - i * 1.1f) * s * wMul
            strokePaint.color = p.outline
            strokePaint.strokeWidth = 4.2f * s
            canvas.drawArc(RectF(-rw + 1f * s, ry - 2.2f * s, rw + 1f * s, ry + 3.6f * s), 15f, 150f, false, strokePaint)
            strokePaint.color = if (i % 2 == 0) p.boneBase else p.boneHighlight
            strokePaint.strokeWidth = 2.3f * s
            canvas.drawArc(RectF(-rw + 1f * s, ry - 2.2f * s, rw + 1f * s, ry + 3.6f * s), 15f, 150f, false, strokePaint)
        }

        // Šikmý kožený popruh tulca cez hruď
        strokePaint.color = p.outline
        strokePaint.strokeWidth = 5.6f * s
        canvas.drawLine(-11f * s * wMul, -15f * s, 10f * s * wMul, 9f * s, strokePaint)
        strokePaint.color = p.leatherBase
        strokePaint.strokeWidth = 3.4f * s
        canvas.drawLine(-11f * s * wMul, -15f * s, 10f * s * wMul, 9f * s, strokePaint)

        // Opasok s prackou / lebkou
        rect.set(-13f * s * wMul, 6f * s, 13f * s * wMul, 11.5f * s)
        fillPaint.color = p.leatherDark
        canvas.drawRoundRect(rect, 2f * s, 2f * s, fillPaint)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = outlineW * 0.8f
        canvas.drawRoundRect(rect, 2f * s, 2f * s, strokePaint)

        rect.set(-3.5f * s, 5.2f * s, 4.5f * s, 12.2f * s)
        fillPaint.color = p.trimOrMetal
        canvas.drawRoundRect(rect, 1.5f * s, 1.5f * s, fillPaint)
        canvas.drawRoundRect(rect, 1.5f * s, 1.5f * s, strokePaint)

        // Zotletý golier / pelerína cez ramená
        path.reset()
        path.moveTo(-18f * s * wMul, -15f * s)
        path.quadTo(-4f * s, -22f * s, 15f * s * wMul, -16f * s)
        path.lineTo(13f * s * wMul, -7f * s)
        path.lineTo(4f * s, -10f * s)
        path.lineTo(-4f * s, -6f * s)
        path.lineTo(-16f * s * wMul, -8f * s)
        path.close()
        fillPaint.color = if (frosty) p.boneHighlight else p.cloakBase
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = outlineW * 0.9f
        canvas.drawPath(path, strokePaint)

        if (feathered) {
            // Havranie pierka na ramenách
            fillPaint.color = p.cloakShadow
            for (i in -2..2) {
                val fx = (i * 6.5f) * s
                path.reset()
                path.moveTo(fx, -14f * s)
                path.lineTo(fx - 3f * s, -4f * s)
                path.lineTo(fx + 3f * s, -6f * s)
                path.close()
                canvas.drawPath(path, fillPaint)
            }
        }
        if (mossy) {
            fillPaint.color = p.cloakLight
            canvas.drawCircle(-12f * s, -14f * s, 4.5f * s, fillPaint)
            canvas.drawCircle(-7f * s, -16f * s, 3.8f * s, fillPaint)
            canvas.drawCircle(11f * s, -14f * s, 4.0f * s, fillPaint)
        }
    }

    private fun drawBossShoulders(
        canvas: Canvas,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        variant: DraugrBonebowBossVariant
    ) {
        when (variant) {
            DraugrBonebowBossVariant.BONE_HUNTSMAN -> {
                // Zlatá spona plášťa + kostený ramenný chránič
                fillPaint.color = p.boneBase
                rect.set(-22f * s, -22f * s, -7f * s, -10f * s)
                canvas.drawOval(rect, fillPaint)
                strokePaint.color = p.outline
                strokePaint.strokeWidth = outlineW * 0.85f
                canvas.drawOval(rect, strokePaint)
                fillPaint.color = p.trimOrMetal
                canvas.drawCircle(5f * s, -14f * s, 3.6f * s, fillPaint)
                canvas.drawCircle(5f * s, -14f * s, 3.6f * s, strokePaint)
            }
            DraugrBonebowBossVariant.HELHEIM_REAPER_BOW -> {
                // Ostré kostené ramenné tŕne
                fillPaint.color = p.boneBase
                path.reset()
                path.moveTo(-20f * s, -14f * s)
                path.lineTo(-28f * s, -27f * s)
                path.lineTo(-10f * s, -19f * s)
                path.close()
                canvas.drawPath(path, fillPaint)
                strokePaint.color = p.outline
                strokePaint.strokeWidth = outlineW * 0.85f
                canvas.drawPath(path, strokePaint)
            }
            DraugrBonebowBossVariant.FIMBUL_FROSTBOW -> {
                // Ľadovcové kryštály na pleci
                fillPaint.color = p.arrowTipGlow
                path.reset()
                path.moveTo(-20f * s, -14f * s)
                path.lineTo(-26f * s, -30f * s)
                path.lineTo(-16f * s, -22f * s)
                path.lineTo(-13f * s, -32f * s)
                path.lineTo(-8f * s, -16f * s)
                path.close()
                canvas.drawPath(path, fillPaint)
                strokePaint.color = p.outline
                strokePaint.strokeWidth = outlineW * 0.8f
                canvas.drawPath(path, strokePaint)
            }
            DraugrBonebowBossVariant.SEIDR_RUNEBOW -> {
                // Fialovo-zlaté rituálne ramenice
                rect.set(-23f * s, -22f * s, -8f * s, -10f * s)
                fillPaint.color = p.cloakLight
                canvas.drawRoundRect(rect, 4f * s, 4f * s, fillPaint)
                strokePaint.color = p.trimOrMetal
                strokePaint.strokeWidth = 1.6f * s
                canvas.drawRoundRect(rect, 4f * s, 4f * s, strokePaint)
                strokePaint.color = p.outline
                strokePaint.strokeWidth = outlineW * 0.8f
                canvas.drawRoundRect(rect, 4f * s, 4f * s, strokePaint)
            }
            DraugrBonebowBossVariant.ELDER_ANTLER_ARCHER -> {
                // Machové a koreňové plecia s malou lebkou
                fillPaint.color = p.cloakLight
                canvas.drawCircle(-17f * s, -16f * s, 6.5f * s, fillPaint)
                canvas.drawCircle(-11f * s, -18f * s, 5.2f * s, fillPaint)
                strokePaint.color = p.outline
                strokePaint.strokeWidth = outlineW * 0.8f
                canvas.drawCircle(-17f * s, -16f * s, 6.5f * s, strokePaint)
            }
            DraugrBonebowBossVariant.MUSPEL_PYREBOW -> {
                // Sopečné špicaté ramenice s lávovou prasklinou
                fillPaint.color = p.cloakShadow
                path.reset()
                path.moveTo(-22f * s, -12f * s)
                path.lineTo(-27f * s, -26f * s)
                path.lineTo(-10f * s, -20f * s)
                path.lineTo(-8f * s, -11f * s)
                path.close()
                canvas.drawPath(path, fillPaint)
                strokePaint.color = p.arrowTipGlow
                strokePaint.strokeWidth = 1.8f * s
                canvas.drawLine(-22f * s, -21f * s, -13f * s, -15f * s, strokePaint)
                strokePaint.color = p.outline
                strokePaint.strokeWidth = outlineW * 0.85f
                canvas.drawPath(path, strokePaint)
            }
        }
    }

    // ------------------------------------------------------------------------
    // NAPÍNACIA RUKA
    // ------------------------------------------------------------------------

    private fun drawDrawingArm(
        canvas: Canvas,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        isBoss: Boolean
    ) {
        val shoulderX = -11f * s
        val shoulderY = -12f * s
        val elbowX = -22f * s
        val elbowY = -5f * s
        val handX = if (isBoss) 3f * s else 2f * s
        val handY = -7f * s

        drawSkeletalLimb(canvas, shoulderX, shoulderY, elbowX, elbowY, handX, handY, 3.8f * s, p, outlineW, isBack = true)

        // Kostlivá ruka držiaca tetivu
        fillPaint.color = p.boneBase
        canvas.drawCircle(handX, handY, 3.5f * s, fillPaint)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = outlineW * 0.75f
        canvas.drawCircle(handX, handY, 3.5f * s, strokePaint)
    }

    // ------------------------------------------------------------------------
    // HLAVA — BEŽNÍ NEPRIATELIA (6)
    // ------------------------------------------------------------------------

    private fun drawRegularHead(
        canvas: Canvas,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        variant: DraugrBonebowRegularVariant
    ) {
        val hx = 2f * s
        val hy = -28f * s

        when (variant) {
            DraugrBonebowRegularVariant.CLASSIC_BONEBOW -> {
                drawHoodBack(canvas, hx, hy, s, p, outlineW, pointy = true)
                drawSkullFace(canvas, hx + 2f * s, hy + 1f * s, s, p, outlineW, eyeTrail = false)
                drawHoodFrontRim(canvas, hx, hy, s, p, outlineW, furTrim = false)
            }
            DraugrBonebowRegularVariant.CRYPT_STALKER -> {
                drawHoodBack(canvas, hx, hy, s, p, outlineW, pointy = true)
                drawSkullFace(canvas, hx + 2f * s, hy + 1f * s, s, p, outlineW, eyeTrail = true)
                // Zhrdzavená železná čelenka cez čelo
                strokePaint.color = p.trimOrMetal
                strokePaint.strokeWidth = 2.6f * s
                canvas.drawArc(RectF(hx - 10f * s, hy - 12f * s, hx + 13f * s, hy + 2f * s), 205f, 130f, false, strokePaint)
                drawHoodFrontRim(canvas, hx, hy, s, p, outlineW, furTrim = false)
            }
            DraugrBonebowRegularVariant.FROST_MARKSMAN -> {
                drawHoodBack(canvas, hx, hy, s, p, outlineW, pointy = false)
                drawSkullFace(canvas, hx + 2f * s, hy + 1f * s, s, p, outlineW, eyeTrail = false)
                drawHoodFrontRim(canvas, hx, hy, s, p, outlineW, furTrim = true)
                // Ľadové kryštály na vrchu kapucne
                fillPaint.color = p.arrowTipGlow
                path.reset()
                path.moveTo(hx - 4f * s, hy - 13f * s)
                path.lineTo(hx - 1f * s, hy - 24f * s)
                path.lineTo(hx + 3f * s, hy - 13f * s)
                path.close()
                canvas.drawPath(path, fillPaint)
                strokePaint.color = p.outline
                strokePaint.strokeWidth = outlineW * 0.7f
                canvas.drawPath(path, strokePaint)
            }
            DraugrBonebowRegularVariant.BOG_POACHER -> {
                // Malý asymetrický parôžok vyrastajúci z kapucne
                drawAntler(canvas, hx - 5f * s, hy - 12f * s, s * 0.65f, p, outlineW, flip = true)
                drawHoodBack(canvas, hx, hy, s, p, outlineW, pointy = true)
                drawSkullFace(canvas, hx + 2f * s, hy + 1f * s, s, p, outlineW, eyeTrail = false)
                drawHoodFrontRim(canvas, hx, hy, s, p, outlineW, furTrim = false)
                // Mach na kapucni
                fillPaint.color = p.cloakLight
                canvas.drawCircle(hx - 6f * s, hy - 12f * s, 4.2f * s, fillPaint)
                canvas.drawCircle(hx + 1f * s, hy - 14f * s, 3.6f * s, fillPaint)
            }
            DraugrBonebowRegularVariant.RAVEN_TRACKER -> {
                drawHoodBack(canvas, hx, hy, s, p, outlineW, pointy = true)
                // Kostená havrania zobáková maska
                path.reset()
                path.moveTo(hx - 7f * s, hy - 7f * s)
                path.quadTo(hx + 6f * s, hy - 10f * s, hx + 11f * s, hy - 1f * s)
                path.lineTo(hx + 22f * s, hy + 4.5f * s) // ostrý havraní zobák
                path.lineTo(hx + 9f * s, hy + 6.5f * s)
                path.lineTo(hx - 5f * s, hy + 8f * s)
                path.close()
                fillPaint.color = p.boneBase
                canvas.drawPath(path, fillPaint)
                strokePaint.color = p.outline
                strokePaint.strokeWidth = outlineW * 0.85f
                canvas.drawPath(path, strokePaint)

                // Očnica masky s jantárovou žiarou
                fillPaint.color = p.hoodInner
                canvas.drawCircle(hx + 5.5f * s, hy - 1f * s, 3.4f * s, fillPaint)
                drawGlowingEye(canvas, hx + 6f * s, hy - 1f * s, s, p, trail = false)
                drawHoodFrontRim(canvas, hx, hy, s, p, outlineW, furTrim = false)
            }
            DraugrBonebowRegularVariant.ASHEN_LONGBOW -> {
                drawHoodBack(canvas, hx, hy, s, p, outlineW, pointy = false)
                drawSkullFace(canvas, hx + 2f * s, hy + 1f * s, s, p, outlineW, eyeTrail = true)
                // Žeravá prasklina na lebke
                strokePaint.color = p.arrowTipGlow
                strokePaint.strokeWidth = 1.6f * s
                canvas.drawLine(hx - 2f * s, hy - 9f * s, hx + 2f * s, hy - 4f * s, strokePaint)
                drawHoodFrontRim(canvas, hx, hy, s, p, outlineW, furTrim = false)
            }
        }
    }

    // ------------------------------------------------------------------------
    // HLAVA — BOSSOVIA (6)
    // ------------------------------------------------------------------------

    private fun drawBossHead(
        canvas: Canvas,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        variant: DraugrBonebowBossVariant
    ) {
        val hx = 2f * s
        val hy = -30f * s

        when (variant) {
            DraugrBonebowBossVariant.BONE_HUNTSMAN -> {
                // Jelenie parohy za kapucňou
                drawAntler(canvas, hx - 7f * s, hy - 13f * s, s * 0.95f, p, outlineW, flip = true)
                drawAntler(canvas, hx + 6f * s, hy - 13f * s, s * 0.95f, p, outlineW, flip = false)
                drawHoodBack(canvas, hx, hy, s * 1.06f, p, outlineW, pointy = true)
                drawSkullFace(canvas, hx + 2f * s, hy + 1f * s, s * 1.05f, p, outlineW, eyeTrail = true)
                drawHoodFrontRim(canvas, hx, hy, s * 1.06f, p, outlineW, furTrim = false)
                // Zlatá lovcova korunka
                drawCrown(canvas, hx + 1f * s, hy - 10f * s, s, p.trimOrMetal, p.metalHighlight, p.outline, outlineW)
            }
            DraugrBonebowBossVariant.HELHEIM_REAPER_BOW -> {
                drawHoodBack(canvas, hx, hy, s * 1.12f, p, outlineW, pointy = true)
                drawSkullFace(canvas, hx + 2f * s, hy + 1f * s, s * 1.04f, p, outlineW, eyeTrail = true)
                drawHoodFrontRim(canvas, hx, hy, s * 1.12f, p, outlineW, furTrim = false)
                // Vysoká železná ostnatá koruna Helheimu
                drawCrown(canvas, hx, hy - 12f * s, s * 1.08f, p.trimOrMetal, p.metalHighlight, p.outline, outlineW, tallSpikes = true)
            }
            DraugrBonebowBossVariant.FIMBUL_FROSTBOW -> {
                // Koruna z ľadových hrotov
                fillPaint.color = p.arrowTipGlow
                path.reset()
                path.moveTo(hx - 12f * s, hy - 10f * s)
                path.lineTo(hx - 15f * s, hy - 26f * s)
                path.lineTo(hx - 5f * s, hy - 15f * s)
                path.lineTo(hx + 1f * s, hy - 31f * s)
                path.lineTo(hx + 6f * s, hy - 15f * s)
                path.lineTo(hx + 15f * s, hy - 25f * s)
                path.lineTo(hx + 11f * s, hy - 9f * s)
                path.close()
                canvas.drawPath(path, fillPaint)
                strokePaint.color = p.outline
                strokePaint.strokeWidth = outlineW * 0.8f
                canvas.drawPath(path, strokePaint)

                drawHoodBack(canvas, hx, hy, s * 1.06f, p, outlineW, pointy = false)
                drawSkullFace(canvas, hx + 2f * s, hy + 1f * s, s * 1.04f, p, outlineW, eyeTrail = true)
                drawHoodFrontRim(canvas, hx, hy, s * 1.06f, p, outlineW, furTrim = true)
            }
            DraugrBonebowBossVariant.SEIDR_RUNEBOW -> {
                drawHoodBack(canvas, hx, hy, s * 1.08f, p, outlineW, pointy = true)
                drawSkullFace(canvas, hx + 2f * s, hy + 1f * s, s * 1.04f, p, outlineW, eyeTrail = true)
                drawHoodFrontRim(canvas, hx, hy, s * 1.08f, p, outlineW, furTrim = false)
                // Runový diadém so žiariacim kryštálom na čele
                drawCrown(canvas, hx + 1f * s, hy - 10f * s, s * 0.95f, p.trimOrMetal, p.metalHighlight, p.outline, outlineW)
                fillPaint.color = p.arrowTipGlow
                path.reset()
                path.moveTo(hx + 5f * s, hy - 14f * s)
                path.lineTo(hx + 8f * s, hy - 9f * s)
                path.lineTo(hx + 5f * s, hy - 4f * s)
                path.lineTo(hx + 2f * s, hy - 9f * s)
                path.close()
                canvas.drawPath(path, fillPaint)
            }
            DraugrBonebowBossVariant.ELDER_ANTLER_ARCHER -> {
                // Obrovské rozvetvené losie/jelenie parohy
                drawAntler(canvas, hx - 7f * s, hy - 12f * s, s * 1.25f, p, outlineW, flip = true, mossy = true)
                drawAntler(canvas, hx + 6f * s, hy - 12f * s, s * 1.25f, p, outlineW, flip = false, mossy = true)
                // Jelenia lebka ako prilba
                path.reset()
                path.moveTo(hx - 11f * s, hy - 9f * s)
                path.quadTo(hx + 2f * s, hy - 15f * s, hx + 12f * s, hy - 6f * s)
                path.lineTo(hx + 20f * s, hy + 5f * s) // predĺžená jelenia lebka
                path.lineTo(hx + 11f * s, hy + 10f * s)
                path.lineTo(hx - 6f * s, hy + 9f * s)
                path.close()
                fillPaint.color = p.boneBase
                canvas.drawPath(path, fillPaint)
                strokePaint.color = p.outline
                strokePaint.strokeWidth = outlineW * 0.9f
                canvas.drawPath(path, strokePaint)

                // Očnica so zelenou morovou žiarou
                fillPaint.color = p.hoodInner
                canvas.drawOval(RectF(hx + 1f * s, hy - 5f * s, hx + 10f * s, hy + 2f * s), fillPaint)
                drawGlowingEye(canvas, hx + 6f * s, hy - 1.5f * s, s * 1.15f, p, trail = true)
            }
            DraugrBonebowBossVariant.MUSPEL_PYREBOW -> {
                // Zahnuté sopečné rohy v plameňoch
                drawCurvedHorn(canvas, hx - 7f * s, hy - 11f * s, s, p, outlineW, flip = true)
                drawCurvedHorn(canvas, hx + 7f * s, hy - 11f * s, s, p, outlineW, flip = false)
                drawHoodBack(canvas, hx, hy, s * 1.05f, p, outlineW, pointy = false)
                drawSkullFace(canvas, hx + 2f * s, hy + 1f * s, s * 1.04f, p, outlineW, eyeTrail = true)
                drawCrown(canvas, hx + 1f * s, hy - 11f * s, s, p.cloakShadow, p.arrowTipGlow, p.outline, outlineW, tallSpikes = true)
            }
        }
    }

    private fun drawHoodBack(
        canvas: Canvas,
        hx: Float,
        hy: Float,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        pointy: Boolean
    ) {
        path.reset()
        path.moveTo(hx - 14f * s, hy + 10f * s)
        if (pointy) {
            path.quadTo(hx - 20f * s, hy - 8f * s, hx - 12f * s, hy - 17f * s)
            path.lineTo(hx + 2f * s, hy - 15f * s)
        } else {
            path.quadTo(hx - 16f * s, hy - 14f * s, hx, hy - 15f * s)
        }
        path.quadTo(hx + 14f * s, hy - 14f * s, hx + 14f * s, hy + 2f * s)
        path.lineTo(hx + 10f * s, hy + 11f * s)
        path.close()
        fillPaint.color = p.cloakBase
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = outlineW * 0.95f
        canvas.drawPath(path, strokePaint)

        // Vnútorný tieň kapucne
        rect.set(hx - 8f * s, hy - 11f * s, hx + 12f * s, hy + 10f * s)
        fillPaint.color = p.hoodInner
        canvas.drawOval(rect, fillPaint)
    }

    private fun drawHoodFrontRim(
        canvas: Canvas,
        hx: Float,
        hy: Float,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        furTrim: Boolean
    ) {
        strokePaint.color = if (furTrim) p.boneHighlight else p.cloakLight
        strokePaint.strokeWidth = if (furTrim) 4.5f * s else 2.6f * s
        path.reset()
        path.moveTo(hx - 8f * s, hy + 9f * s)
        path.quadTo(hx - 10f * s, hy - 12f * s, hx + 8f * s, hy - 11f * s)
        canvas.drawPath(path, strokePaint)

        strokePaint.color = p.outline
        strokePaint.strokeWidth = outlineW * 0.7f
        canvas.drawPath(path, strokePaint)
    }

    private fun drawSkullFace(
        canvas: Canvas,
        fx: Float,
        fy: Float,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        eyeTrail: Boolean
    ) {
        // Lebečná klenba a lícne kosti
        path.reset()
        path.moveTo(fx - 7f * s, fy - 4f * s)
        path.quadTo(fx + 1f * s, fy - 12f * s, fx + 9.5f * s, fy - 5f * s)
        path.quadTo(fx + 11.5f * s, fy + 1f * s, fx + 8.5f * s, fy + 5.5f * s)
        path.lineTo(fx + 7.5f * s, fy + 9.5f * s) // sánka
        path.lineTo(fx + 1.5f * s, fy + 10f * s)
        path.lineTo(fx - 4f * s, fy + 7f * s)
        path.close()
        fillPaint.color = p.boneBase
        canvas.drawPath(path, fillPaint)

        // Tieň na spodnej časti lebky
        path.reset()
        path.moveTo(fx - 4f * s, fy + 2f * s)
        path.lineTo(fx + 7.5f * s, fy + 4f * s)
        path.lineTo(fx + 7f * s, fy + 9.5f * s)
        path.lineTo(fx - 3f * s, fy + 7.5f * s)
        path.close()
        fillPaint.color = p.boneShadow
        canvas.drawPath(path, fillPaint)

        // Kontúra lebky
        path.reset()
        path.moveTo(fx - 7f * s, fy - 4f * s)
        path.quadTo(fx + 1f * s, fy - 12f * s, fx + 9.5f * s, fy - 5f * s)
        path.quadTo(fx + 11.5f * s, fy + 1f * s, fx + 8.5f * s, fy + 5.5f * s)
        path.lineTo(fx + 7.5f * s, fy + 9.5f * s)
        path.lineTo(fx + 1.5f * s, fy + 10f * s)
        path.lineTo(fx - 4f * s, fy + 7f * s)
        path.close()
        strokePaint.color = p.outline
        strokePaint.strokeWidth = outlineW * 0.8f
        canvas.drawPath(path, strokePaint)

        // Zuby sánky
        strokePaint.color = p.outline
        strokePaint.strokeWidth = 1.1f * s
        canvas.drawLine(fx + 2f * s, fy + 6.5f * s, fx + 8f * s, fy + 6.5f * s, strokePaint)
        canvas.drawLine(fx + 4.5f * s, fy + 5.5f * s, fx + 4.5f * s, fy + 8.8f * s, strokePaint)
        canvas.drawLine(fx + 6.8f * s, fy + 5.5f * s, fx + 6.8f * s, fy + 8.8f * s, strokePaint)

        // Hlboká očnica + nosná dutina
        fillPaint.color = p.hoodInner
        canvas.drawOval(RectF(fx + 1.5f * s, fy - 4.5f * s, fx + 8.5f * s, fy + 1.5f * s), fillPaint)
        canvas.drawCircle(fx + 8.2f * s, fy + 3.2f * s, 1.3f * s, fillPaint)

        // Žiarivé oko
        drawGlowingEye(canvas, fx + 5.3f * s, fy - 1.6f * s, s, p, trail = eyeTrail)
    }

    private fun drawGlowingEye(
        canvas: Canvas,
        ex: Float,
        ey: Float,
        s: Float,
        p: BonebowPalette,
        trail: Boolean
    ) {
        if (trail) {
            strokePaint.color = withAlpha(p.eyeGlow, 175)
            strokePaint.strokeWidth = 2.4f * s
            path.reset()
            path.moveTo(ex, ey)
            path.quadTo(ex - 7f * s, ey - 2f * s, ex - 14f * s, ey - 6f * s)
            canvas.drawPath(path, strokePaint)
        }
        glowPaint.shader = RadialGradient(
            ex, ey, 6.5f * s,
            intArrayOf(p.eyeCore, p.eyeGlow, AndroidColor.TRANSPARENT),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(ex, ey, 6.5f * s, glowPaint)
        glowPaint.shader = null

        fillPaint.color = p.eyeCore
        canvas.drawCircle(ex, ey, 1.9f * s, fillPaint)
    }

    private fun drawCrown(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        s: Float,
        baseColor: Int,
        highlightColor: Int,
        outlineColor: Int,
        outlineW: Float,
        tallSpikes: Boolean = false
    ) {
        val h1 = if (tallSpikes) 14f else 9f
        val h2 = if (tallSpikes) 19f else 12f
        path.reset()
        path.moveTo(cx - 10f * s, cy + 2f * s)
        path.lineTo(cx - 11f * s, cy - h1 * s)
        path.lineTo(cx - 5f * s, cy - 3f * s)
        path.lineTo(cx, cy - h2 * s)
        path.lineTo(cx + 5f * s, cy - 3f * s)
        path.lineTo(cx + 11f * s, cy - h1 * s)
        path.lineTo(cx + 10f * s, cy + 2f * s)
        path.close()
        fillPaint.color = baseColor
        canvas.drawPath(path, fillPaint)

        strokePaint.color = highlightColor
        strokePaint.strokeWidth = 1.4f * s
        canvas.drawLine(cx - 9f * s, cy, cx + 9f * s, cy, strokePaint)

        strokePaint.color = outlineColor
        strokePaint.strokeWidth = outlineW * 0.75f
        canvas.drawPath(path, strokePaint)
    }

    private fun drawAntler(
        canvas: Canvas,
        ax: Float,
        ay: Float,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        flip: Boolean,
        mossy: Boolean = false
    ) {
        val dir = if (flip) -1f else 1f
        strokePaint.color = p.outline
        strokePaint.strokeWidth = 3.1f * s + outlineW * 1.1f
        path.reset()
        path.moveTo(ax, ay)
        path.quadTo(ax + dir * 10f * s, ay - 9f * s, ax + dir * 18f * s, ay - 22f * s)
        path.moveTo(ax + dir * 9f * s, ay - 10f * s)
        path.lineTo(ax + dir * 18f * s, ay - 11f * s)
        path.moveTo(ax + dir * 13f * s, ay - 15f * s)
        path.lineTo(ax + dir * 9f * s, ay - 24f * s)
        canvas.drawPath(path, strokePaint)

        strokePaint.color = p.boneBase
        strokePaint.strokeWidth = 3.1f * s
        canvas.drawPath(path, strokePaint)

        if (mossy) {
            fillPaint.color = p.cloakLight
            canvas.drawCircle(ax + dir * 11f * s, ay - 11f * s, 3.2f * s, fillPaint)
            canvas.drawCircle(ax + dir * 15f * s, ay - 17f * s, 2.6f * s, fillPaint)
        }
    }

    private fun drawCurvedHorn(
        canvas: Canvas,
        hx: Float,
        hy: Float,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        flip: Boolean
    ) {
        val dir = if (flip) -1f else 1f
        path.reset()
        path.moveTo(hx, hy)
        path.quadTo(hx + dir * 16f * s, hy - 3f * s, hx + dir * 18f * s, hy - 20f * s)
        path.quadTo(hx + dir * 10f * s, hy - 8f * s, hx + dir * 2f * s, hy - 5f * s)
        path.close()
        fillPaint.color = p.cloakShadow
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.arrowTipGlow
        strokePaint.strokeWidth = 1.6f * s
        canvas.drawLine(hx + dir * 11f * s, hy - 8f * s, hx + dir * 17f * s, hy - 18f * s, strokePaint)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = outlineW * 0.8f
        canvas.drawPath(path, strokePaint)
    }

    // ------------------------------------------------------------------------
    // ROHOVÝ / KOSTENÝ LUK, PREDNÁ RUKA A ŠÍPY
    // ------------------------------------------------------------------------

    private fun drawBowAndFrontArm(
        canvas: Canvas,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        isBoss: Boolean,
        variantRegular: DraugrBonebowRegularVariant?,
        variantBoss: DraugrBonebowBossVariant?
    ) {
        val gripX = if (isBoss) 33f * s else 28f * s
        val gripY = -7f * s
        val tipX = if (isBoss) 20f * s else 17f * s
        val tipTopY = if (isBoss) -48f * s else -39f * s
        val tipBotY = if (isBoss) 34f * s else 25f * s
        val pullX = if (isBoss) 3f * s else 2f * s
        val pullY = -7f * s

        // 1. Predná vystretá ruka držiaca rukoväť luku
        drawSkeletalLimb(canvas, 9f * s, -12f * s, 19f * s, -9f * s, gripX, gripY, 3.8f * s, p, outlineW, isBack = false)

        // 2. Natiahnutá tetiva (kreslená pod rukou a šípom)
        strokePaint.color = p.stringColor
        strokePaint.strokeWidth = if (isBoss) 2.2f * s else 1.7f * s
        canvas.drawLine(tipX, tipTopY, pullX, pullY, strokePaint)
        canvas.drawLine(pullX, pullY, tipX, tipBotY, strokePaint)

        // 3. Telo rohového / kosteného luku (dvojito zakrivené ramená)
        val bowThickness = if (isBoss) 6.8f * s else 5.2f * s

        path.reset()
        path.moveTo(tipX, tipTopY)
        path.cubicTo(
            gripX + 8f * s, tipTopY + 8f * s,
            gripX + 6f * s, gripY - 12f * s,
            gripX, gripY
        )
        path.cubicTo(
            gripX + 6f * s, gripY + 12f * s,
            gripX + 8f * s, tipBotY - 8f * s,
            tipX, tipBotY
        )

        // Obrys luku
        strokePaint.color = p.outline
        strokePaint.strokeWidth = bowThickness + outlineW * 1.5f
        canvas.drawPath(path, strokePaint)

        // Základná farba kostí / rohu
        strokePaint.color = p.bowBase
        strokePaint.strokeWidth = bowThickness
        canvas.drawPath(path, strokePaint)

        // Svetlý odlesk luku
        strokePaint.color = p.boneHighlight
        strokePaint.strokeWidth = bowThickness * 0.34f
        canvas.drawPath(path, strokePaint)

        // Kostené kĺby / rohovinové prstence pozdĺž ramien luku
        val ribPoints = listOf(
            Pair(gripX + 2.5f * s, gripY - 16f * s),
            Pair(gripX + 2.5f * s, gripY + 16f * s),
            Pair(tipX + 6f * s, tipTopY + 10f * s),
            Pair(tipX + 6f * s, tipBotY - 10f * s)
        )
        for ((rx, ry) in ribPoints) {
            fillPaint.color = p.bowWrap
            canvas.drawCircle(rx, ry, (if (isBoss) 3.4f else 2.6f) * s, fillPaint)
            strokePaint.color = p.outline
            strokePaint.strokeWidth = outlineW * 0.65f
            canvas.drawCircle(rx, ry, (if (isBoss) 3.4f else 2.6f) * s, strokePaint)
        }

        // Špeciálne detaily luku podľa variantu
        if (variantRegular == DraugrBonebowRegularVariant.BOG_POACHER || variantBoss == DraugrBonebowBossVariant.ELDER_ANTLER_ARCHER) {
            // Popínavé liany okolo luku
            strokePaint.color = p.cloakLight
            strokePaint.strokeWidth = 2.0f * s
            canvas.drawLine(gripX + 3f * s, gripY - 18f * s, gripX - 2f * s, gripY - 10f * s, strokePaint)
            canvas.drawLine(gripX + 3f * s, gripY + 18f * s, gripX - 2f * s, gripY + 10f * s, strokePaint)
        }
        if (variantRegular == DraugrBonebowRegularVariant.FROST_MARKSMAN || variantBoss == DraugrBonebowBossVariant.FIMBUL_FROSTBOW) {
            // Ľadové tŕne na špičkách luku
            fillPaint.color = p.arrowTipGlow
            path.reset()
            path.moveTo(tipX, tipTopY)
            path.lineTo(tipX - 6f * s, tipTopY - 8f * s)
            path.lineTo(tipX + 5f * s, tipTopY - 2f * s)
            path.close()
            canvas.drawPath(path, fillPaint)
            path.reset()
            path.moveTo(tipX, tipBotY)
            path.lineTo(tipX - 6f * s, tipBotY + 8f * s)
            path.lineTo(tipX + 5f * s, tipBotY + 2f * s)
            path.close()
            canvas.drawPath(path, fillPaint)
        }
        if (variantBoss == DraugrBonebowBossVariant.HELHEIM_REAPER_BOW || variantBoss == DraugrBonebowBossVariant.BONE_HUNTSMAN) {
            // Malá trofejná lebka na strede veľkého luku
            fillPaint.color = p.boneHighlight
            canvas.drawCircle(gripX + 3.5f * s, gripY, 4.8f * s, fillPaint)
            strokePaint.color = p.outline
            strokePaint.strokeWidth = outlineW * 0.7f
            canvas.drawCircle(gripX + 3.5f * s, gripY, 4.8f * s, strokePaint)
            fillPaint.color = p.eyeGlow
            canvas.drawCircle(gripX + 5f * s, gripY - 1f * s, 1.3f * s, fillPaint)
        }
        if (variantBoss == DraugrBonebowBossVariant.SEIDR_RUNEBOW) {
            // Magický runový kruh mierenia pred lukom
            strokePaint.color = withAlpha(p.arrowTipGlow, 190)
            strokePaint.strokeWidth = 1.9f * s
            canvas.drawOval(RectF(gripX + 12f * s, gripY - 15f * s, gripX + 20f * s, gripY + 15f * s), strokePaint)
        }
        if (variantBoss == DraugrBonebowBossVariant.MUSPEL_PYREBOW) {
            // Lávová žiara na hranách luku
            strokePaint.color = p.arrowTipGlow
            strokePaint.strokeWidth = 2.0f * s
            canvas.drawLine(gripX + 2f * s, gripY - 24f * s, gripX + 2f * s, gripY - 12f * s, strokePaint)
            canvas.drawLine(gripX + 2f * s, gripY + 12f * s, gripX + 2f * s, gripY + 24f * s, strokePaint)
        }

        // Kožený omot rukoväte + kostlivá predná ruka
        rect.set(gripX - 3.5f * s, gripY - 6.5f * s, gripX + 3.5f * s, gripY + 6.5f * s)
        fillPaint.color = p.bowWrap
        canvas.drawRoundRect(rect, 2f * s, 2f * s, fillPaint)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = outlineW * 0.75f
        canvas.drawRoundRect(rect, 2f * s, 2f * s, strokePaint)

        fillPaint.color = p.boneBase
        canvas.drawCircle(gripX - 1f * s, gripY, 3.8f * s, fillPaint)
        canvas.drawCircle(gripX - 1f * s, gripY, 3.8f * s, strokePaint)

        // 4. Natiahnutý šíp (alebo 3-šípová boss salva)
        val isMultiVolley = variantBoss == DraugrBonebowBossVariant.BONE_HUNTSMAN ||
            variantBoss == DraugrBonebowBossVariant.FIMBUL_FROSTBOW ||
            variantBoss == DraugrBonebowBossVariant.ELDER_ANTLER_ARCHER ||
            variantBoss == DraugrBonebowBossVariant.MUSPEL_PYREBOW

        val arrowLen = if (isBoss) 56f * s else 48f * s
        if (isMultiVolley) {
            drawNockedArrow(canvas, pullX, pullY, arrowLen * 0.94f, -15f, s, p, outlineW, flaming = variantBoss == DraugrBonebowBossVariant.MUSPEL_PYREBOW)
            drawNockedArrow(canvas, pullX, pullY, arrowLen * 0.94f, 15f, s, p, outlineW, flaming = variantBoss == DraugrBonebowBossVariant.MUSPEL_PYREBOW)
            drawNockedArrow(canvas, pullX, pullY, arrowLen * 1.04f, 0f, s, p, outlineW, flaming = variantBoss == DraugrBonebowBossVariant.MUSPEL_PYREBOW)
        } else {
            drawNockedArrow(
                canvas, pullX, pullY, arrowLen, 0f, s, p, outlineW,
                flaming = variantRegular == DraugrBonebowRegularVariant.ASHEN_LONGBOW,
                heavyBossBolt = isBoss
            )
        }
    }

    private fun drawNockedArrow(
        canvas: Canvas,
        startX: Float,
        startY: Float,
        length: Float,
        angleDeg: Float,
        s: Float,
        p: BonebowPalette,
        outlineW: Float,
        flaming: Boolean = false,
        heavyBossBolt: Boolean = false
    ) {
        canvas.save()
        canvas.translate(startX, startY)
        canvas.rotate(angleDeg)

        val shaftW = if (heavyBossBolt) 3.2f * s else 2.4f * s

        // Operenie pri tetive
        fillPaint.color = p.fletchingColor
        path.reset()
        path.moveTo(0f, 0f)
        path.lineTo(8f * s, -4.2f * s)
        path.lineTo(11f * s, 0f)
        path.lineTo(8f * s, 4.2f * s)
        path.close()
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = outlineW * 0.55f
        canvas.drawPath(path, strokePaint)

        // Driek šípu
        strokePaint.color = p.outline
        strokePaint.strokeWidth = shaftW + outlineW * 0.9f
        canvas.drawLine(3f * s, 0f, length - 4f * s, 0f, strokePaint)
        strokePaint.color = p.arrowShaft
        strokePaint.strokeWidth = shaftW
        canvas.drawLine(3f * s, 0f, length - 4f * s, 0f, strokePaint)

        // Žiara okolo hrotu šípu
        val tipBaseX = length - 5f * s
        val tipEndX = length + (if (heavyBossBolt) 11f else 8.5f) * s
        val glowR = (if (heavyBossBolt) 15f else 11.5f) * s
        glowPaint.shader = RadialGradient(
            tipEndX - 3f * s, 0f, glowR,
            intArrayOf(p.arrowTipCore, withAlpha(p.arrowTipGlow, 210), AndroidColor.TRANSPARENT),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(tipEndX - 3f * s, 0f, glowR, glowPaint)
        glowPaint.shader = null

        if (flaming) {
            // Plameň okolo hrotu zápalného šípu
            fillPaint.color = p.arrowTipGlow
            path.reset()
            path.moveTo(tipBaseX - 5f * s, -3f * s)
            path.quadTo(tipEndX - 2f * s, -10f * s, tipEndX + 4f * s, 0f)
            path.quadTo(tipEndX - 2f * s, 10f * s, tipBaseX - 5f * s, 3f * s)
            path.close()
            canvas.drawPath(path, fillPaint)
        }

        // Hrot šípu (ostrý zubatý hrot)
        val halfH = if (heavyBossBolt) 5.5f * s else 4.5f * s
        path.reset()
        path.moveTo(tipEndX, 0f)
        path.lineTo(tipBaseX - 2.5f * s, -halfH)
        path.lineTo(tipBaseX + 1.5f * s, 0f)
        path.lineTo(tipBaseX - 2.5f * s, halfH)
        path.close()
        fillPaint.color = p.arrowTipGlow
        canvas.drawPath(path, fillPaint)
        strokePaint.color = p.outline
        strokePaint.strokeWidth = outlineW * 0.65f
        canvas.drawPath(path, strokePaint)

        // Svetelné jadro hrotu
        fillPaint.color = p.arrowTipCore
        canvas.drawCircle(tipEndX - 4.5f * s, 0f, 1.8f * s, fillPaint)

        canvas.restore()
    }

    // ------------------------------------------------------------------------
    // ATMOSFÉRICKÉ ČASTICE
    // ------------------------------------------------------------------------

    private fun drawRegularParticles(
        canvas: Canvas,
        s: Float,
        p: BonebowPalette,
        variant: DraugrBonebowRegularVariant
    ) {
        when (variant) {
            DraugrBonebowRegularVariant.CLASSIC_BONEBOW -> {
                fillPaint.color = withAlpha(p.arrowTipGlow, 175)
                canvas.drawCircle(56f * s, -14f * s, 2.0f * s, fillPaint)
                canvas.drawCircle(63f * s, -2f * s, 1.5f * s, fillPaint)
                canvas.drawCircle(52f * s, 3f * s, 1.4f * s, fillPaint)
            }
            DraugrBonebowRegularVariant.CRYPT_STALKER -> {
                fillPaint.color = withAlpha(p.arrowTipGlow, 165)
                canvas.drawCircle(-34f * s, 12f * s, 3.2f * s, fillPaint)
                canvas.drawCircle(-26f * s, -28f * s, 2.2f * s, fillPaint)
                canvas.drawCircle(58f * s, -15f * s, 2.4f * s, fillPaint)
            }
            DraugrBonebowRegularVariant.FROST_MARKSMAN -> {
                fillPaint.color = p.arrowTipCore
                drawDiamondSpark(canvas, 54f * s, -18f * s, 3.2f * s)
                drawDiamondSpark(canvas, -28f * s, -16f * s, 2.6f * s)
                drawDiamondSpark(canvas, 44f * s, 12f * s, 2.3f * s)
            }
            DraugrBonebowRegularVariant.BOG_POACHER -> {
                // Kvapky jedu z hrotu
                fillPaint.color = p.arrowTipGlow
                canvas.drawCircle(53f * s, 4f * s, 2.1f * s, fillPaint)
                canvas.drawCircle(55f * s, 12f * s, 1.5f * s, fillPaint)
                canvas.drawCircle(-26f * s, 16f * s, 2.2f * s, fillPaint)
            }
            DraugrBonebowRegularVariant.RAVEN_TRACKER -> {
                // Padajúce čierne pierko
                fillPaint.color = p.cloakBase
                path.reset()
                path.moveTo(-34f * s, -22f * s)
                path.quadTo(-28f * s, -28f * s, -23f * s, -20f * s)
                path.quadTo(-29f * s, -20f * s, -34f * s, -22f * s)
                canvas.drawPath(path, fillPaint)
            }
            DraugrBonebowRegularVariant.ASHEN_LONGBOW -> {
                fillPaint.color = p.arrowTipCore
                canvas.drawCircle(54f * s, -18f * s, 2.1f * s, fillPaint)
                canvas.drawCircle(46f * s, -26f * s, 1.5f * s, fillPaint)
                fillPaint.color = p.arrowTipGlow
                canvas.drawCircle(-32f * s, 6f * s, 2.3f * s, fillPaint)
                canvas.drawCircle(-24f * s, -24f * s, 1.7f * s, fillPaint)
            }
        }
    }

    private fun drawBossParticles(
        canvas: Canvas,
        s: Float,
        p: BonebowPalette,
        variant: DraugrBonebowBossVariant
    ) {
        when (variant) {
            DraugrBonebowBossVariant.BONE_HUNTSMAN -> {
                fillPaint.color = withAlpha(p.arrowTipGlow, 200)
                drawDiamondSpark(canvas, 62f * s, -24f * s, 3.4f * s)
                drawDiamondSpark(canvas, 66f * s, 8f * s, 2.8f * s)
                drawDiamondSpark(canvas, -36f * s, -22f * s, 2.6f * s)
            }
            DraugrBonebowBossVariant.HELHEIM_REAPER_BOW -> {
                // Vznášajúce sa malé spektrálne lebky duší
                drawFloatingMiniSkull(canvas, -36f * s, -24f * s, s, p)
                drawFloatingMiniSkull(canvas, 34f * s, -44f * s, s * 0.85f, p)
            }
            DraugrBonebowBossVariant.FIMBUL_FROSTBOW -> {
                fillPaint.color = p.arrowTipCore
                drawDiamondSpark(canvas, -34f * s, -26f * s, 3.8f * s)
                drawDiamondSpark(canvas, 60f * s, -28f * s, 3.6f * s)
                drawDiamondSpark(canvas, 54f * s, 18f * s, 3.0f * s)
                drawDiamondSpark(canvas, -42f * s, 8f * s, 2.6f * s)
            }
            DraugrBonebowBossVariant.SEIDR_RUNEBOW -> {
                // Levitujúce runové znaky okolo bossa
                strokePaint.color = p.arrowTipGlow
                strokePaint.strokeWidth = 2.0f * s
                drawSimpleRune(canvas, -36f * s, -22f * s, 5.5f * s)
                drawSimpleRune(canvas, 38f * s, -42f * s, 5.0f * s)
                strokePaint.color = p.auraColor
                drawSimpleRune(canvas, -42f * s, 10f * s, 4.8f * s)
            }
            DraugrBonebowBossVariant.ELDER_ANTLER_ARCHER -> {
                // Toxické spóry a kvapky jedu
                fillPaint.color = p.arrowTipGlow
                canvas.drawCircle(60f * s, 10f * s, 2.6f * s, fillPaint)
                canvas.drawCircle(52f * s, 18f * s, 2.0f * s, fillPaint)
                canvas.drawCircle(-38f * s, -12f * s, 2.8f * s, fillPaint)
                canvas.drawCircle(-30f * s, 18f * s, 2.4f * s, fillPaint)
            }
            DraugrBonebowBossVariant.MUSPEL_PYREBOW -> {
                // Stúpajúce žeravé uhlíky
                for (i in 0..5) {
                    val angle = i * 1.1f
                    val ex = (cos(angle) * 44f + 8f) * s
                    val ey = (sin(angle) * 28f - 12f) * s
                    fillPaint.color = if (i % 2 == 0) p.arrowTipCore else p.arrowTipGlow
                    canvas.drawCircle(ex, ey, (1.8f + (i % 2) * 1.1f) * s, fillPaint)
                }
            }
        }
    }

    private fun drawDiamondSpark(canvas: Canvas, x: Float, y: Float, r: Float) {
        path.reset()
        path.moveTo(x, y - r)
        path.lineTo(x + r * 0.65f, y)
        path.lineTo(x, y + r)
        path.lineTo(x - r * 0.65f, y)
        path.close()
        canvas.drawPath(path, fillPaint)
    }

    private fun drawFloatingMiniSkull(canvas: Canvas, x: Float, y: Float, s: Float, p: BonebowPalette) {
        glowPaint.shader = RadialGradient(
            x, y, 9f * s,
            intArrayOf(withAlpha(p.arrowTipGlow, 150), AndroidColor.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(x, y, 9f * s, glowPaint)
        glowPaint.shader = null

        fillPaint.color = p.boneHighlight
        canvas.drawCircle(x, y, 4.2f * s, fillPaint)
        fillPaint.color = p.hoodInner
        canvas.drawCircle(x - 1.5f * s, y - 0.5f * s, 1.0f * s, fillPaint)
        canvas.drawCircle(x + 1.5f * s, y - 0.5f * s, 1.0f * s, fillPaint)
    }

    private fun drawSimpleRune(canvas: Canvas, x: Float, y: Float, r: Float) {
        canvas.drawLine(x, y - r, x, y + r, strokePaint)
        canvas.drawLine(x, y - r * 0.5f, x + r * 0.65f, y - r * 0.1f, strokePaint)
        canvas.drawLine(x, y + r * 0.1f, x + r * 0.65f, y + r * 0.55f, strokePaint)
    }

    // ------------------------------------------------------------------------
    // PALETY — 6 BEŽNÝCH + 6 BOSSOV
    // ------------------------------------------------------------------------

    private fun paletteForRegular(variant: DraugrBonebowRegularVariant): BonebowPalette = when (variant) {
        DraugrBonebowRegularVariant.CLASSIC_BONEBOW -> BonebowPalette(
            outline = AndroidColor.parseColor("#111618"),
            boneBase = AndroidColor.parseColor("#D5D2C1"),
            boneShadow = AndroidColor.parseColor("#9B9784"),
            boneHighlight = AndroidColor.parseColor("#F1EFE3"),
            cloakBase = AndroidColor.parseColor("#3F5041"),
            cloakShadow = AndroidColor.parseColor("#222B24"),
            cloakLight = AndroidColor.parseColor("#697565"),
            hoodInner = AndroidColor.parseColor("#12171A"),
            leatherBase = AndroidColor.parseColor("#5C4330"),
            leatherDark = AndroidColor.parseColor("#38281D"),
            trimOrMetal = AndroidColor.parseColor("#6C7A82"),
            metalHighlight = AndroidColor.parseColor("#B5C4CC"),
            bowBase = AndroidColor.parseColor("#C7BEAA"),
            bowShadow = AndroidColor.parseColor("#857D6B"),
            bowWrap = AndroidColor.parseColor("#5C3D28"),
            stringColor = AndroidColor.parseColor("#DDE8EE"),
            arrowShaft = AndroidColor.parseColor("#D5D2C1"),
            arrowTipGlow = AndroidColor.parseColor("#38BDF8"),
            arrowTipCore = AndroidColor.parseColor("#E0F7FF"),
            fletchingColor = AndroidColor.parseColor("#546458"),
            eyeGlow = AndroidColor.parseColor("#38BDF8"),
            eyeCore = AndroidColor.parseColor("#E0F7FF")
        )
        DraugrBonebowRegularVariant.CRYPT_STALKER -> BonebowPalette(
            outline = AndroidColor.parseColor("#0B1217"),
            boneBase = AndroidColor.parseColor("#CFCBC0"),
            boneShadow = AndroidColor.parseColor("#8B8A82"),
            boneHighlight = AndroidColor.parseColor("#ECEAE2"),
            cloakBase = AndroidColor.parseColor("#243942"),
            cloakShadow = AndroidColor.parseColor("#121D24"),
            cloakLight = AndroidColor.parseColor("#3D5B66"),
            hoodInner = AndroidColor.parseColor("#0B141A"),
            leatherBase = AndroidColor.parseColor("#2D3D42"),
            leatherDark = AndroidColor.parseColor("#1A2429"),
            trimOrMetal = AndroidColor.parseColor("#5A737B"),
            metalHighlight = AndroidColor.parseColor("#9CC2CC"),
            bowBase = AndroidColor.parseColor("#BDBBB2"),
            bowShadow = AndroidColor.parseColor("#777A75"),
            bowWrap = AndroidColor.parseColor("#1E3A40"),
            stringColor = AndroidColor.parseColor("#99F6E4"),
            arrowShaft = AndroidColor.parseColor("#C8C7BE"),
            arrowTipGlow = AndroidColor.parseColor("#2DD4BF"),
            arrowTipCore = AndroidColor.parseColor("#CCFBF1"),
            fletchingColor = AndroidColor.parseColor("#1D4E4F"),
            eyeGlow = AndroidColor.parseColor("#2DD4BF"),
            eyeCore = AndroidColor.parseColor("#CCFBF1"),
            auraColor = AndroidColor.parseColor("#14B8A6")
        )
        DraugrBonebowRegularVariant.FROST_MARKSMAN -> BonebowPalette(
            outline = AndroidColor.parseColor("#0D1826"),
            boneBase = AndroidColor.parseColor("#CBD5E1"),
            boneShadow = AndroidColor.parseColor("#889BB0"),
            boneHighlight = AndroidColor.parseColor("#F1F5F9"),
            cloakBase = AndroidColor.parseColor("#2A4866"),
            cloakShadow = AndroidColor.parseColor("#15293D"),
            cloakLight = AndroidColor.parseColor("#4C78A3"),
            hoodInner = AndroidColor.parseColor("#0E1D2E"),
            leatherBase = AndroidColor.parseColor("#475E75"),
            leatherDark = AndroidColor.parseColor("#293A4D"),
            trimOrMetal = AndroidColor.parseColor("#7DD3FC"),
            metalHighlight = AndroidColor.parseColor("#E0F2FE"),
            bowBase = AndroidColor.parseColor("#9CC2DE"),
            bowShadow = AndroidColor.parseColor("#547B9C"),
            bowWrap = AndroidColor.parseColor("#385673"),
            stringColor = AndroidColor.parseColor("#E0F2FE"),
            arrowShaft = AndroidColor.parseColor("#BAE6FD"),
            arrowTipGlow = AndroidColor.parseColor("#38BDF8"),
            arrowTipCore = AndroidColor.parseColor("#F0F9FF"),
            fletchingColor = AndroidColor.parseColor("#E2E8F0"),
            eyeGlow = AndroidColor.parseColor("#38BDF8"),
            eyeCore = AndroidColor.parseColor("#F0F9FF")
        )
        DraugrBonebowRegularVariant.BOG_POACHER -> BonebowPalette(
            outline = AndroidColor.parseColor("#10140E"),
            boneBase = AndroidColor.parseColor("#BEB69E"),
            boneShadow = AndroidColor.parseColor("#827B65"),
            boneHighlight = AndroidColor.parseColor("#DFD9C5"),
            cloakBase = AndroidColor.parseColor("#36452E"),
            cloakShadow = AndroidColor.parseColor("#1D2618"),
            cloakLight = AndroidColor.parseColor("#658046"),
            hoodInner = AndroidColor.parseColor("#12170E"),
            leatherBase = AndroidColor.parseColor("#59442C"),
            leatherDark = AndroidColor.parseColor("#362819"),
            trimOrMetal = AndroidColor.parseColor("#8C6F47"),
            metalHighlight = AndroidColor.parseColor("#C7AA7A"),
            bowBase = AndroidColor.parseColor("#A89D82"),
            bowShadow = AndroidColor.parseColor("#6B634E"),
            bowWrap = AndroidColor.parseColor("#4F6936"),
            stringColor = AndroidColor.parseColor("#D9E5C5"),
            arrowShaft = AndroidColor.parseColor("#B5AC94"),
            arrowTipGlow = AndroidColor.parseColor("#A3E635"),
            arrowTipCore = AndroidColor.parseColor("#ECFCCB"),
            fletchingColor = AndroidColor.parseColor("#4D6334"),
            eyeGlow = AndroidColor.parseColor("#A3E635"),
            eyeCore = AndroidColor.parseColor("#F7FEE7")
        )
        DraugrBonebowRegularVariant.RAVEN_TRACKER -> BonebowPalette(
            outline = AndroidColor.parseColor("#0D0E12"),
            boneBase = AndroidColor.parseColor("#D6CFC2"),
            boneShadow = AndroidColor.parseColor("#948D80"),
            boneHighlight = AndroidColor.parseColor("#F0EBE1"),
            cloakBase = AndroidColor.parseColor("#2A2E3B"),
            cloakShadow = AndroidColor.parseColor("#161821"),
            cloakLight = AndroidColor.parseColor("#474E63"),
            hoodInner = AndroidColor.parseColor("#0F1016"),
            leatherBase = AndroidColor.parseColor("#4D2323"),
            leatherDark = AndroidColor.parseColor("#2E1414"),
            trimOrMetal = AndroidColor.parseColor("#991B1B"),
            metalHighlight = AndroidColor.parseColor("#DC2626"),
            bowBase = AndroidColor.parseColor("#59524B"),
            bowShadow = AndroidColor.parseColor("#302C28"),
            bowWrap = AndroidColor.parseColor("#7F1D1D"),
            stringColor = AndroidColor.parseColor("#E5E0D8"),
            arrowShaft = AndroidColor.parseColor("#3B3F4C"),
            arrowTipGlow = AndroidColor.parseColor("#EF4444"),
            arrowTipCore = AndroidColor.parseColor("#FEE2E2"),
            fletchingColor = AndroidColor.parseColor("#1F232E"),
            eyeGlow = AndroidColor.parseColor("#F59E0B"),
            eyeCore = AndroidColor.parseColor("#FEF3C7")
        )
        DraugrBonebowRegularVariant.ASHEN_LONGBOW -> BonebowPalette(
            outline = AndroidColor.parseColor("#120D0C"),
            boneBase = AndroidColor.parseColor("#9B8A7E"),
            boneShadow = AndroidColor.parseColor("#5E524A"),
            boneHighlight = AndroidColor.parseColor("#C7B7AB"),
            cloakBase = AndroidColor.parseColor("#382925"),
            cloakShadow = AndroidColor.parseColor("#1E1513"),
            cloakLight = AndroidColor.parseColor("#5C423B"),
            hoodInner = AndroidColor.parseColor("#170E0C"),
            leatherBase = AndroidColor.parseColor("#472B21"),
            leatherDark = AndroidColor.parseColor("#291711"),
            trimOrMetal = AndroidColor.parseColor("#8A3B1E"),
            metalHighlight = AndroidColor.parseColor("#F97316"),
            bowBase = AndroidColor.parseColor("#6E5F58"),
            bowShadow = AndroidColor.parseColor("#3B322E"),
            bowWrap = AndroidColor.parseColor("#7C2D12"),
            stringColor = AndroidColor.parseColor("#FDBA74"),
            arrowShaft = AndroidColor.parseColor("#574942"),
            arrowTipGlow = AndroidColor.parseColor("#F97316"),
            arrowTipCore = AndroidColor.parseColor("#FEF08A"),
            fletchingColor = AndroidColor.parseColor("#9A3412"),
            eyeGlow = AndroidColor.parseColor("#F97316"),
            eyeCore = AndroidColor.parseColor("#FEF08A"),
            auraColor = AndroidColor.parseColor("#EA580C")
        )
    }

    private fun paletteForBoss(variant: DraugrBonebowBossVariant): BonebowPalette = when (variant) {
        DraugrBonebowBossVariant.BONE_HUNTSMAN -> BonebowPalette(
            outline = AndroidColor.parseColor("#0F1514"),
            boneBase = AndroidColor.parseColor("#DCD8C8"),
            boneShadow = AndroidColor.parseColor("#9E9A87"),
            boneHighlight = AndroidColor.parseColor("#F5F2E6"),
            cloakBase = AndroidColor.parseColor("#394D3B"),
            cloakShadow = AndroidColor.parseColor("#1D291F"),
            cloakLight = AndroidColor.parseColor("#5D7860"),
            hoodInner = AndroidColor.parseColor("#0F1616"),
            leatherBase = AndroidColor.parseColor("#5C3D24"),
            leatherDark = AndroidColor.parseColor("#362213"),
            trimOrMetal = AndroidColor.parseColor("#D99A2B"),
            metalHighlight = AndroidColor.parseColor("#F8D77E"),
            bowBase = AndroidColor.parseColor("#D4CBB4"),
            bowShadow = AndroidColor.parseColor("#8C826C"),
            bowWrap = AndroidColor.parseColor("#8C5E1A"),
            stringColor = AndroidColor.parseColor("#BAE6FD"),
            arrowShaft = AndroidColor.parseColor("#E0DCCB"),
            arrowTipGlow = AndroidColor.parseColor("#38BDF8"),
            arrowTipCore = AndroidColor.parseColor("#F0F9FF"),
            fletchingColor = AndroidColor.parseColor("#4B634E"),
            eyeGlow = AndroidColor.parseColor("#38BDF8"),
            eyeCore = AndroidColor.parseColor("#F0F9FF"),
            auraColor = AndroidColor.parseColor("#0EA5E9")
        )
        DraugrBonebowBossVariant.HELHEIM_REAPER_BOW -> BonebowPalette(
            outline = AndroidColor.parseColor("#081014"),
            boneBase = AndroidColor.parseColor("#D4D2C5"),
            boneShadow = AndroidColor.parseColor("#8C8E85"),
            boneHighlight = AndroidColor.parseColor("#F0EFE6"),
            cloakBase = AndroidColor.parseColor("#1D343E"),
            cloakShadow = AndroidColor.parseColor("#0D1920"),
            cloakLight = AndroidColor.parseColor("#335766"),
            hoodInner = AndroidColor.parseColor("#081117"),
            leatherBase = AndroidColor.parseColor("#243A42"),
            leatherDark = AndroidColor.parseColor("#122126"),
            trimOrMetal = AndroidColor.parseColor("#52707A"),
            metalHighlight = AndroidColor.parseColor("#99F6E4"),
            bowBase = AndroidColor.parseColor("#C7C7BE"),
            bowShadow = AndroidColor.parseColor("#757B78"),
            bowWrap = AndroidColor.parseColor("#0F766E"),
            stringColor = AndroidColor.parseColor("#5EEAD4"),
            arrowShaft = AndroidColor.parseColor("#D0D1C8"),
            arrowTipGlow = AndroidColor.parseColor("#14B8A6"),
            arrowTipCore = AndroidColor.parseColor("#CCFBF1"),
            fletchingColor = AndroidColor.parseColor("#115E59"),
            eyeGlow = AndroidColor.parseColor("#2DD4BF"),
            eyeCore = AndroidColor.parseColor("#CCFBF1"),
            auraColor = AndroidColor.parseColor("#14B8A6")
        )
        DraugrBonebowBossVariant.FIMBUL_FROSTBOW -> BonebowPalette(
            outline = AndroidColor.parseColor("#0B1522"),
            boneBase = AndroidColor.parseColor("#D4E1EE"),
            boneShadow = AndroidColor.parseColor("#8BA5BE"),
            boneHighlight = AndroidColor.parseColor("#F4F9FF"),
            cloakBase = AndroidColor.parseColor("#224466"),
            cloakShadow = AndroidColor.parseColor("#112438"),
            cloakLight = AndroidColor.parseColor("#477BB0"),
            hoodInner = AndroidColor.parseColor("#0C1A2B"),
            leatherBase = AndroidColor.parseColor("#385878"),
            leatherDark = AndroidColor.parseColor("#1E344A"),
            trimOrMetal = AndroidColor.parseColor("#7DD3FC"),
            metalHighlight = AndroidColor.parseColor("#E0F7FF"),
            bowBase = AndroidColor.parseColor("#7DD3FC"),
            bowShadow = AndroidColor.parseColor("#2B6A94"),
            bowWrap = AndroidColor.parseColor("#1E4466"),
            stringColor = AndroidColor.parseColor("#F0F9FF"),
            arrowShaft = AndroidColor.parseColor("#BAE6FD"),
            arrowTipGlow = AndroidColor.parseColor("#38BDF8"),
            arrowTipCore = AndroidColor.parseColor("#FFFFFF"),
            fletchingColor = AndroidColor.parseColor("#E0F2FE"),
            eyeGlow = AndroidColor.parseColor("#38BDF8"),
            eyeCore = AndroidColor.parseColor("#FFFFFF"),
            auraColor = AndroidColor.parseColor("#38BDF8")
        )
        DraugrBonebowBossVariant.SEIDR_RUNEBOW -> BonebowPalette(
            outline = AndroidColor.parseColor("#0D0B18"),
            boneBase = AndroidColor.parseColor("#D8D4C8"),
            boneShadow = AndroidColor.parseColor("#918C9E"),
            boneHighlight = AndroidColor.parseColor("#F3EFFA"),
            cloakBase = AndroidColor.parseColor("#34245C"),
            cloakShadow = AndroidColor.parseColor("#1B1233"),
            cloakLight = AndroidColor.parseColor("#5B3F99"),
            hoodInner = AndroidColor.parseColor("#100C1F"),
            leatherBase = AndroidColor.parseColor("#382B54"),
            leatherDark = AndroidColor.parseColor("#1E1630"),
            trimOrMetal = AndroidColor.parseColor("#D9A13B"),
            metalHighlight = AndroidColor.parseColor("#FDE68A"),
            bowBase = AndroidColor.parseColor("#5E4B8A"),
            bowShadow = AndroidColor.parseColor("#31264D"),
            bowWrap = AndroidColor.parseColor("#9333EA"),
            stringColor = AndroidColor.parseColor("#E9D5FF"),
            arrowShaft = AndroidColor.parseColor("#C084FC"),
            arrowTipGlow = AndroidColor.parseColor("#38BDF8"),
            arrowTipCore = AndroidColor.parseColor("#F5F3FF"),
            fletchingColor = AndroidColor.parseColor("#7E22CE"),
            eyeGlow = AndroidColor.parseColor("#C084FC"),
            eyeCore = AndroidColor.parseColor("#FAF5FF"),
            auraColor = AndroidColor.parseColor("#A855F7")
        )
        DraugrBonebowBossVariant.ELDER_ANTLER_ARCHER -> BonebowPalette(
            outline = AndroidColor.parseColor("#0E140C"),
            boneBase = AndroidColor.parseColor("#CEC6B0"),
            boneShadow = AndroidColor.parseColor("#8A826C"),
            boneHighlight = AndroidColor.parseColor("#ECE5D3"),
            cloakBase = AndroidColor.parseColor("#304228"),
            cloakShadow = AndroidColor.parseColor("#182414"),
            cloakLight = AndroidColor.parseColor("#5E8040"),
            hoodInner = AndroidColor.parseColor("#0F170C"),
            leatherBase = AndroidColor.parseColor("#523D24"),
            leatherDark = AndroidColor.parseColor("#302213"),
            trimOrMetal = AndroidColor.parseColor("#7B8C46"),
            metalHighlight = AndroidColor.parseColor("#BEF264"),
            bowBase = AndroidColor.parseColor("#BFB599"),
            bowShadow = AndroidColor.parseColor("#7A715B"),
            bowWrap = AndroidColor.parseColor("#4D7C0F"),
            stringColor = AndroidColor.parseColor("#D9F99D"),
            arrowShaft = AndroidColor.parseColor("#B5AC92"),
            arrowTipGlow = AndroidColor.parseColor("#84CC16"),
            arrowTipCore = AndroidColor.parseColor("#F7FEE7"),
            fletchingColor = AndroidColor.parseColor("#3F6212"),
            eyeGlow = AndroidColor.parseColor("#A3E635"),
            eyeCore = AndroidColor.parseColor("#F7FEE7"),
            auraColor = AndroidColor.parseColor("#65A30D")
        )
        DraugrBonebowBossVariant.MUSPEL_PYREBOW -> BonebowPalette(
            outline = AndroidColor.parseColor("#120908"),
            boneBase = AndroidColor.parseColor("#8C7870"),
            boneShadow = AndroidColor.parseColor("#4F413B"),
            boneHighlight = AndroidColor.parseColor("#C2ABA1"),
            cloakBase = AndroidColor.parseColor("#5E1B16"),
            cloakShadow = AndroidColor.parseColor("#300C09"),
            cloakLight = AndroidColor.parseColor("#8F2920"),
            hoodInner = AndroidColor.parseColor("#170B09"),
            leatherBase = AndroidColor.parseColor("#3D201A"),
            leatherDark = AndroidColor.parseColor("#210F0C"),
            trimOrMetal = AndroidColor.parseColor("#B91C1C"),
            metalHighlight = AndroidColor.parseColor("#FB923C"),
            bowBase = AndroidColor.parseColor("#473531"),
            bowShadow = AndroidColor.parseColor("#241917"),
            bowWrap = AndroidColor.parseColor("#991B1B"),
            stringColor = AndroidColor.parseColor("#FDE047"),
            arrowShaft = AndroidColor.parseColor("#4A342E"),
            arrowTipGlow = AndroidColor.parseColor("#F97316"),
            arrowTipCore = AndroidColor.parseColor("#FEF08A"),
            fletchingColor = AndroidColor.parseColor("#DC2626"),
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
