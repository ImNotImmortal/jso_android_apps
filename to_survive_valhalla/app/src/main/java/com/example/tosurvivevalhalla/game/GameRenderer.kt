package com.example.tosurvivevalhalla.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.tosurvivevalhalla.enemies.Enemy
import com.example.tosurvivevalhalla.enemies.wildwolf.WildWolf
import com.example.tosurvivevalhalla.equipment.active.bow.Arrow
import com.example.tosurvivevalhalla.equipment.active.chainlightning.ChainLightningBoltEffect
import com.example.tosurvivevalhalla.equipment.active.fallingaxe.FallingAxeProjectile
import com.example.tosurvivevalhalla.equipment.active.fireball.FireballProjectile
import com.example.tosurvivevalhalla.equipment.active.mjolnir.MjolnirProjectile
import com.example.tosurvivevalhalla.equipment.active.sword.SwordSlashEffect
import com.example.tosurvivevalhalla.equipment.active.throwingaxe.ThrowingAxeProjectile
import com.example.tosurvivevalhalla.equipment.active.throwingaxe.ThrowingAxeState
import com.example.tosurvivevalhalla.equipment.active.thunderstrike.ThunderstrikeEffect
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.player.Player
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Vykresľovač hry. Zabezpečuje kreslenie prostredia, hráča, nepriateľov, šípov, XP guličiek,
 * čistého HUD bez popiskov posunutého nižšie pod kameru/výrez, akčných slotov, pauzy a Game Over okna.
 */
class GameRenderer {

    // Predalokované štetce a cesty pre škandinávsku krajinu (lesy a lúky bez kolízie)
    private val bgPaint = Paint().apply {
        color = Color.parseColor("#1E2E24")
        style = Paint.Style.FILL
    }
    private val meadowPatchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#263B2C")
        style = Paint.Style.FILL
    }
    private val meadowBrightPatchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2F4734")
        style = Paint.Style.FILL
    }
    private val forestFloorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#16241D")
        style = Paint.Style.FILL
    }
    private val forestDeepFloorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#121E18")
        style = Paint.Style.FILL
    }
    private val dirtPatchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2E2C23")
        style = Paint.Style.FILL
    }
    private val grassTuftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3E6045")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val fernPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#264B37")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val flowerGoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#C7B35E")
        style = Paint.Style.FILL
    }
    private val flowerHeatherPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9277AD")
        style = Paint.Style.FILL
    }
    private val flowerWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CDD9D1")
        style = Paint.Style.FILL
    }
    private val landShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4D08100C")
        style = Paint.Style.FILL
    }
    private val landOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0D1914")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val pineTrunkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#39281C")
        style = Paint.Style.FILL
    }
    private val pineDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#142E25")
        style = Paint.Style.FILL
    }
    private val pineMidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E4235")
        style = Paint.Style.FILL
    }
    private val pineLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2C5B4A")
        style = Paint.Style.FILL
    }
    private val pineFrostRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#457A67")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val boulderDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3C474F")
        style = Paint.Style.FILL
    }
    private val boulderLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#57656F")
        style = Paint.Style.FILL
    }
    private val boulderMossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2C563A")
        style = Paint.Style.FILL
    }
    private val logBarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#453223")
        style = Paint.Style.FILL
    }
    private val logHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5E4531")
        style = Paint.Style.FILL
    }
    private val runestoneGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#807DD3FC")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val landPath = Path()
    private val landAccentPath = Path()
    private val landRect = RectF()

    private val hudBgPaint = Paint().apply {
        color = Color.parseColor("#CC1E2430")
        style = Paint.Style.FILL
    }

    private val hpFillPaint = Paint().apply {
        color = Color.parseColor("#4CAF50") // Zelená výplň zdravia
        style = Paint.Style.FILL
    }

    private val hpBgPaint = Paint().apply {
        color = Color.parseColor("#663E1010") // Tmavobordové pozadie HP lišty
        style = Paint.Style.FILL
    }

    private val xpFillPaint = Paint().apply {
        color = Color.parseColor("#00BCD4") // Tyrkysová výplň XP baru
        style = Paint.Style.FILL
    }

    private val xpBgPaint = Paint().apply {
        color = Color.parseColor("#003D4D") // Tmavomodré pozadie XP baru
        style = Paint.Style.FILL
    }

    private val textPaint = Paint().apply {
        color = Color.parseColor("#F5E6C8")
        textSize = 58f
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val labelPaint = Paint().apply {
        color = Color.parseColor("#A0B0C0")
        textSize = 28f
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    // Predalokované štetce a cesty pre vikingský šíp (bez alokácií každý snímok)
    private val arrowTrailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#55DCEBFF")
        style = Paint.Style.FILL
    }
    private val arrowStreakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#66E8F4FF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val arrowCritGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#66FFCA28")
        style = Paint.Style.FILL
    }
    private val arrowShaftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#C6975E")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val arrowShaftShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#63401D")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val arrowShaftHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F5DFB5")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val arrowFletchingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#C62828")
        style = Paint.Style.FILL
    }
    private val arrowFletchingTipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F4ECD8")
        style = Paint.Style.FILL
    }
    private val arrowBindingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D8A657")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
    }
    private val arrowTipLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EAF4FF")
        style = Paint.Style.FILL
    }
    private val arrowTipDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7E93A8")
        style = Paint.Style.FILL
    }
    private val arrowTipCritLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFF3C4")
        style = Paint.Style.FILL
    }
    private val arrowTipCritDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E0A020")
        style = Paint.Style.FILL
    }
    private val arrowOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#18202B")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val arrowRidgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val arrowPath = Path()
    private val arrowAccentPath = Path()

    // Znovupoužiteľné Paint a Path objekty pre animáciu švihnutia mečom (bez alokácií každý snímok)
    private val swordOuterGlowPaint = Paint().apply {
        color = Color.parseColor("#00E5FF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val swordInnerSlashPaint = Paint().apply {
        color = Color.parseColor("#E0F7FA")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val swordEdgeGlintPaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val swordWindStreakPaint = Paint().apply {
        color = Color.parseColor("#80DEEA")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val swordBladeLightPaint = Paint().apply {
        color = Color.parseColor("#ECEFF1")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val swordBladeDarkPaint = Paint().apply {
        color = Color.parseColor("#90A4AE")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val swordBladeFullerPaint = Paint().apply {
        color = Color.parseColor("#607D8B")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val swordGuardPaint = Paint().apply {
        color = Color.parseColor("#FFD700")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val swordGuardStrokePaint = Paint().apply {
        color = Color.parseColor("#B8860B")
        style = Paint.Style.STROKE
        isAntiAlias = true
    }
    private val swordGripPaint = Paint().apply {
        color = Color.parseColor("#5D3A1A")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
        isAntiAlias = true
    }
    private val swordSlashPath = Path()
    private val swordBladePath = Path()
    private val swordArcRect = RectF()
    private val swordGuardRect = RectF()

    // Znovupoužiteľné Paint a Path objekty pre Runovú vrhaciu sekeru (bez alokácií každý snímok)
    private val runeAxeShaftPaint = Paint().apply {
        color = Color.parseColor("#4E342E")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val runeAxeGoldRingPaint = Paint().apply {
        color = Color.parseColor("#FFD700")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val runeAxeGoldFillPaint = Paint().apply {
        color = Color.parseColor("#FFD700")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val runeAxeGoldStrokePaint = Paint().apply {
        color = Color.parseColor("#B8860B")
        style = Paint.Style.STROKE
        isAntiAlias = true
    }
    private val runeAxeSpikePaint = Paint().apply {
        color = Color.parseColor("#455A64")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val runeAxeBladePaint = Paint().apply {
        color = Color.parseColor("#546E7A")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val runeAxeCyanGlowPaint = Paint().apply {
        color = Color.parseColor("#00E5FF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val runeAxeIceCorePaint = Paint().apply {
        color = Color.parseColor("#E0F7FA")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val runeAxeSpinInnerPaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val runeAxePath = Path()
    private val runeAxeEdgePath = Path()
    private val runeAxeRect = RectF()

    // Znovupoužiteľné Paint a Path objekty pre Valkýrsky Labrys (Padajúca sekera, bez alokácií každý snímok)
    private val labrysShaftPaint = Paint().apply {
        color = Color.parseColor("#4E342E")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val labrysBladePaint = Paint().apply {
        color = Color.parseColor("#455A64")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val labrysGoldFillPaint = Paint().apply {
        color = Color.parseColor("#FFD700")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val labrysGoldStrokePaint = Paint().apply {
        color = Color.parseColor("#B8860B")
        style = Paint.Style.STROKE
        isAntiAlias = true
    }
    private val labrysGoldTrimPaint = Paint().apply {
        color = Color.parseColor("#FFD700")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val labrysEdgeWarmPaint = Paint().apply {
        color = Color.parseColor("#FFF8E1")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val labrysEdgeCorePaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val labrysGlowArcPaint = Paint().apply {
        color = Color.parseColor("#FFD700")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }
    private val labrysPath = Path()
    private val labrysEdgePath = Path()
    private val labrysRect = RectF()

    // Znovupoužiteľné Paint a Path objekty pre elektrizujúci efekt projektilu Mjolnir (bez alokácií každý snímok)
    private val mjolnirAuraOuterPaint = Paint().apply {
        color = Color.parseColor("#2979FF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val mjolnirAuraInnerPaint = Paint().apply {
        color = Color.parseColor("#00E5FF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val mjolnirBoltGlowPaint = Paint().apply {
        color = Color.parseColor("#00E5FF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val mjolnirBoltCorePaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val mjolnirSparkPaint = Paint().apply {
        color = Color.parseColor("#E0F7FA")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val mjolnirBoltPath = Path()

    // Znovupoužiteľné Paint a Path objekty pre projektil Ohnivej gule (bez alokácií každý snímok)
    private val fbHaloPaint = Paint().apply {
        color = Color.parseColor("#FF3D00")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val fbOuterFlamePaint = Paint().apply {
        color = Color.parseColor("#DD2C00")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val fbMidFlamePaint = Paint().apply {
        color = Color.parseColor("#FF6D00")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val fbInnerCorePaint = Paint().apply {
        color = Color.parseColor("#FFD600")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val fbWhiteHotPaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val fbEmberPaint = Paint().apply {
        color = Color.parseColor("#FFD600")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val fbPath = Path()

    // Znovupoužiteľné Paint a Path objekty pre Reťazový blesk (Seidr plazma v elektrickej modrej a žltej)
    private val clBlueGlowPaint = Paint().apply {
        color = Color.parseColor("#2979FF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val clCyanSheathPaint = Paint().apply {
        color = Color.parseColor("#00E5FF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val clYellowCorePaint = Paint().apply {
        color = Color.parseColor("#FFEE58")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val clWhiteHotPaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val clOrbBluePaint = Paint().apply {
        color = Color.parseColor("#2979FF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val clOrbYellowPaint = Paint().apply {
        color = Color.parseColor("#FFD600")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val clOrbWhitePaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val clPath = Path()

    // Znovupoužiteľné Paint, Path a RectF objekty pre Thunderstrike (blesk z oblohy)
    private val tsOuterAuraPaint = Paint().apply {
        color = Color.parseColor("#5E35B1")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val tsBoltSheathPaint = Paint().apply {
        color = Color.parseColor("#40C4FF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val tsBoltGoldPaint = Paint().apply {
        color = Color.parseColor("#FFE57F")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val tsBoltWhitePaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    private val tsImpactFillPaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val tsScorchPaint = Paint().apply {
        color = Color.parseColor("#141926")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val tsRingPaint = Paint().apply {
        color = Color.parseColor("#40C4FF")
        style = Paint.Style.STROKE
        isAntiAlias = true
    }
    private val tsCloudDarkPaint = Paint().apply {
        color = Color.parseColor("#37474F")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val tsCloudLightPaint = Paint().apply {
        color = Color.parseColor("#546E7A")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val tsPath = Path()
    private val tsOvalRect = RectF()

    // Modal Overlays
    private val overlayPaint = Paint().apply {
        color = Color.parseColor("#DD0B0E14")
        style = Paint.Style.FILL
    }

    private val gameOverTitlePaint = Paint().apply {
        color = Color.parseColor("#E53935")
        textSize = 58f
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val pauseTitlePaint = Paint().apply {
        color = Color.parseColor("#D4AF37")
        textSize = 58f
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val retryBtnPaint = Paint().apply {
        color = Color.parseColor("#D4AF37")
        style = Paint.Style.FILL
    }

    private val retryBtnTextPaint = Paint().apply {
        color = Color.parseColor("#121620")
        textSize = 34f
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val critDamageTextPaint = Paint().apply {
        color = Color.parseColor("#FFD700")
        textSize = 52f
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val critGlowPaint = Paint().apply {
        color = Color.parseColor("#FF3D00")
        textSize = 52f
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val normalDamageTextPaint = Paint().apply {
        color = Color.parseColor("#FFFFFF")
        textSize = 36f
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    // Predalokované štetce a cesty pre animovaného WalkingTree (bez alokácií v render slučke)
    private val treeOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#18100A")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val treeBarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5F3D22")
        style = Paint.Style.FILL
    }
    private val treeBarkDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3B2312")
        style = Paint.Style.FILL
    }
    private val treeBarkLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#835834")
        style = Paint.Style.FILL
    }
    private val treeBarkCrackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#241409")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val treeMossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2E6B3E")
        style = Paint.Style.FILL
    }
    private val treeMossLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4E9A54")
        style = Paint.Style.FILL
    }
    private val treeCavityPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1B0D06")
        style = Paint.Style.FILL
    }
    private val treeEyeGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#66FF2A14")
        style = Paint.Style.FILL
    }
    private val treeEyeRedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF2E1A")
        style = Paint.Style.FILL
    }
    private val treeEyeCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFE066")
        style = Paint.Style.FILL
    }
    private val treePath = Path()
    private val treeAccentPath = Path()
    private val treeShadowRect = RectF()

    // Predalokované štetce a cesty pre vikingského lukostrelca (bez alokácií v render slučke)
    private val archerOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#161A22")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val archerCloakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#B42828")
        style = Paint.Style.FILL
    }
    private val archerCloakShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7D1818")
        style = Paint.Style.FILL
    }
    private val archerCloakTrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DDA84A")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val archerTunicPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2F5873")
        style = Paint.Style.FILL
    }
    private val archerTunicLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#477B9B")
        style = Paint.Style.FILL
    }
    private val archerTunicDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1F3B4F")
        style = Paint.Style.FILL
    }
    private val archerFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CBC4B5")
        style = Paint.Style.FILL
    }
    private val archerFurShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8C8475")
        style = Paint.Style.FILL
    }
    private val archerLeatherPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6D4224")
        style = Paint.Style.FILL
    }
    private val archerLeatherDarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#472A15")
        style = Paint.Style.FILL
    }
    private val archerLeatherStrapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7A4B2A")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val archerSkinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F0BA8C")
        style = Paint.Style.FILL
    }
    private val archerSkinShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CF9364")
        style = Paint.Style.FILL
    }
    private val archerBeardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D96F24")
        style = Paint.Style.FILL
    }
    private val archerBeardHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F39D4A")
        style = Paint.Style.FILL
    }
    private val archerSteelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#92A6BC")
        style = Paint.Style.FILL
    }
    private val archerSteelHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DCE8F5")
        style = Paint.Style.FILL
    }
    private val archerGoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E3B44C")
        style = Paint.Style.FILL
    }
    private val archerBowWoodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#A66734")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val archerBowHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DFAA6E")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val archerBowStringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EAE4D4")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val archerEyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4FC3F7")
        style = Paint.Style.FILL
    }
    private val archerPath = Path()
    private val archerAccentPath = Path()
    private val archerBowPath = Path()
    private val archerShadowRect = RectF()
    private val archerTempRect = RectF()

    // Predalokované štetce a cesty pre realistického horského vlka (bez alokácií v render slučke)
    private val wolfShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6605080F")
        style = Paint.Style.FILL
    }
    private val wolfDustPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#44A5B0BE")
        style = Paint.Style.FILL
    }
    private val wolfOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#181A1F")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val wolfRimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#70C4D1E0")
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val wolfDarkFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2E2C2A")
        style = Paint.Style.FILL
    }
    private val wolfFarFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#47443F")
        style = Paint.Style.FILL
    }
    private val wolfMidFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#77746C")
        style = Paint.Style.FILL
    }
    private val wolfTawnyFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#92816B")
        style = Paint.Style.FILL
    }
    private val wolfSilverFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#A2A098")
        style = Paint.Style.FILL
    }
    private val wolfCreamFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DDD9CE")
        style = Paint.Style.FILL
    }
    private val wolfHighlightFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F2F0E8")
        style = Paint.Style.FILL
    }
    private val wolfInnerEarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#967E77")
        style = Paint.Style.FILL
    }
    private val wolfNosePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#141519")
        style = Paint.Style.FILL
    }
    private val wolfEyeIrisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F5A623")
        style = Paint.Style.FILL
    }
    private val wolfPath = Path()
    private val wolfAccentPath = Path()
    private val wolfLegPath = Path()
    private val wolfShadowRect = RectF()

    fun render(canvas: Canvas, gameState: GameState) {
        val width = canvas.width.toFloat()
        val height = canvas.height.toFloat()
        val scale = (width / 1080f).coerceAtLeast(0.5f)
        val player = gameState.player

        // Synchronizácia rozmerov obrazovky v GameState pre presnú detekciu dotykov
        gameState.screenWidth = width.toInt()
        gameState.screenHeight = height.toInt()

        // Výpočet pozície kamery vycentrovanej na hrdinu vo svetových súradniciach
        val cameraX = player.x - width / 2f
        val cameraY = player.y - height / 2f

        // --- TRANSFORMAČNÝ BLOK SVETOVEJ KAMERY ---
        canvas.save()
        canvas.translate(-cameraX, -cameraY)

        // 1. Škandinávska krajina – nekonečné severské lesy a lúky (čisto vizuálne pozadie bez kolízie)
        drawScandinavianLandscape(canvas, cameraX, cameraY, width, height)

        // 2. Vykreslenie Nepriateľov (Walking Tree, Wild wolf, ...)
        val enemySpriteSize = 110f * scale

        for (enemy in gameState.enemySpawner.enemies) {
            if (!enemy.isAlive) continue

            if (enemy.typeId == WildWolf.Config.typeId) {
                drawWildWolf(canvas, enemy, enemySpriteSize)
            } else {
                drawWalkingTree(canvas, enemy, enemySpriteSize)
            }
        }

        // 3. Vykreslenie XP guličiek
        val xpOrbPaint = Paint().apply {
            color = Color.parseColor("#00FFFF")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val xpOrbGlowPaint = Paint().apply {
            color = Color.parseColor("#6600FFFF")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        for (orb in gameState.xpOrbs) {
            canvas.drawCircle(orb.x, orb.y, orb.radius * 2f, xpOrbGlowPaint)
            canvas.drawCircle(orb.x, orb.y, orb.radius, xpOrbPaint)
        }

        // 4. Vykreslenie Vikingského lukostrelca (VYCENTROVANÉHO UPROSTRED OBRAZOVKY)
        val playerSpriteSize = 128f * scale
        drawVikingArcher(canvas, player, playerSpriteSize)

        // 5a. Vykreslenie Šípov z Luku (vikingský šíp s hrotom, letkami a aerodynamickou stopou)
        for (arrow in gameState.bow.arrows) {
            if (!arrow.isActive) continue
            drawArrowProjectile(canvas, arrow, scale)
        }

        // 5b. Vykreslenie Vrhacích Sekier (Runová sekera s ľadovo-azúrovým vírom)
        for (axe in gameState.throwingAxe.projectiles) {
            if (!axe.isActive) continue
            drawRuneThrowingAxeProjectile(canvas, axe, scale)
        }

        // 5c. Vykreslenie Seknutí Mečom (dynamický švih mečom + zužujúca sa stopa seku)
        for (slash in gameState.sword.slashEffects) {
            if (!slash.isActive) continue
            drawSwordSlashEffect(canvas, slash, scale)
        }

        // 5d. Vykreslenie Rotujúcich Plamenných Sfér v Orbite
        if (gameState.flameSpheres.isVisibleInWorld) {
            val fadeFrac = gameState.flameSpheres.getSphereAlphaFraction()

            val fireGlowPaint = Paint().apply {
                color = Color.parseColor("#88FF3D00")
                style = Paint.Style.FILL
                alpha = (0x88 * fadeFrac).toInt()
                isAntiAlias = true
            }
            val fireCorePaint = Paint().apply {
                color = Color.parseColor("#FFD600")
                style = Paint.Style.FILL
                alpha = (255 * fadeFrac).toInt()
                isAntiAlias = true
            }
            val fireHotPaint = Paint().apply {
                color = Color.parseColor("#FFFFFF")
                style = Paint.Style.FILL
                alpha = (255 * fadeFrac).toInt()
                isAntiAlias = true
            }
            val trailPaint = Paint().apply {
                style = Paint.Style.FILL
                isAntiAlias = true
            }

            val sphereCount = gameState.flameSpheres.sphereCount.coerceAtLeast(1)
            val angleStep = 360f / sphereCount
            val baseAngleDeg = gameState.flameSpheres.currentAngleDeg
            val radius = gameState.flameSpheres.orbitRadius
            val scaleRadius = scale * (0.3f + 0.7f * fadeFrac)

            for (i in 0 until sphereCount) {
                val mainAngleDeg = baseAngleDeg + (i * angleStep)

                for (t in 1..3) {
                    val trailAngleDeg = mainAngleDeg - (t * 9f)
                    val trailRad = Math.toRadians(trailAngleDeg.toDouble())
                    val tx = player.x + cos(trailRad).toFloat() * radius
                    val ty = player.y + sin(trailRad).toFloat() * radius

                    val trailAlpha = ((1f - t * 0.28f) * 200 * fadeFrac).toInt().coerceIn(0, 255)
                    val trailSize = (22f - t * 5f) * scaleRadius

                    trailPaint.color = if (t == 1) Color.parseColor("#FF6D00") else Color.parseColor("#DD2C00")
                    trailPaint.alpha = trailAlpha
                    canvas.drawCircle(tx, ty, trailSize, trailPaint)
                }

                val mainRad = Math.toRadians(mainAngleDeg.toDouble())
                val fx = player.x + cos(mainRad).toFloat() * radius
                val fy = player.y + sin(mainRad).toFloat() * radius

                canvas.drawCircle(fx, fy, 26f * scaleRadius, fireGlowPaint)
                canvas.drawCircle(fx, fy, 16f * scaleRadius, fireCorePaint)
                canvas.drawCircle(fx, fy, 8f * scaleRadius, fireHotPaint)
            }
        }

        // 5e. Vykreslenie Mjolnir Kladív (s elektrizujúcou aurou, bleskovou stopou a výbojmi)
        for (hammer in gameState.mjolnir.projectiles) {
            if (!hammer.isActive) continue
            drawMjolnirProjectile(canvas, hammer, scale)
        }

        // 5f. Vykreslenie Padajúcich Sekier (Valkýrsky Labrys so zlatým vírom a čiarami pádu)
        for (axe in gameState.fallingAxe.projectiles) {
            if (!axe.isActive) continue
            drawValkyrieLabrysProjectile(canvas, axe, scale)
        }

        // 5g. Vykreslenie Letiacich Ohnivých Gulí (plamenná kométa s jazykmi ohňa a iskrami)
        for (fireball in gameState.fireball.projectiles) {
            if (!fireball.isActive) continue
            drawFireballProjectile(canvas, fireball, scale)
        }

        // Plamienky na zapálených nepriateľoch (Burn DoT)
        for (entry in gameState.fireball.burningEnemies) {
            val enemy = entry.key
            if (enemy.isAlive) {
                drawBurningEnemyFlame(
                    canvas = canvas,
                    x = enemy.x,
                    y = enemy.y - enemy.radius - 2f * scale,
                    scale = scale,
                    timeSec = gameState.survivalTimeSeconds,
                    seed = System.identityHashCode(enemy)
                )
            }
        }

        // 5h. Vykreslenie Elektrických Reťazových Bleskov (Seidr plazma v modro-žltých farbách elektriny)
        for (bolt in gameState.chainLightning.boltEffects) {
            if (!bolt.isActive) continue
            drawChainLightningBolt(canvas, bolt, scale)
        }

        // 5h2. Vykreslenie Thunderstrike (blesky udierajúce vertikálne z oblohy)
        for (strike in gameState.thunderstrike.strikeEffects) {
            if (!strike.isActive) continue
            drawThunderstrikeEffect(canvas, strike, scale)
        }

        // 5i. Vyskakujúce čísla poškodenia (Damage Text)
        for (damageText in gameState.damageTexts) {
            if (!damageText.isActive) continue

            val alphaFraction = (damageText.lifetime / damageText.maxLifetime).coerceIn(0f, 1f)
            val alphaInt = (alphaFraction * 255).toInt()

            if (damageText.isCrit) {
                val scaledCritPaint = Paint(critDamageTextPaint).apply {
                    textSize = 52f * scale
                    alpha = alphaInt
                }
                val scaledGlowPaint = Paint(critGlowPaint).apply {
                    textSize = 52f * scale
                    alpha = (alphaInt * 0.7f).toInt()
                }

                val text = "${damageText.damageAmount}!"
                canvas.drawText(text, damageText.x + (2f * scale), damageText.y + (2f * scale), scaledGlowPaint)
                canvas.drawText(text, damageText.x, damageText.y, scaledCritPaint)
            } else {
                val scaledNormalPaint = Paint(normalDamageTextPaint).apply {
                    textSize = 36f * scale
                    alpha = alphaInt
                }
                canvas.drawText("${damageText.damageAmount}", damageText.x, damageText.y, scaledNormalPaint)
            }
        }

        // --- KONIEC TRANSFORMÁCIE KAMERY ---
        canvas.restore()

        // 6. Joystick, HUD a Action Bars sa vykresľujú iba ak nie je otvorené Hlavné Menu
        if (!gameState.isMainMenuOpen) {
            gameState.joystick.render(canvas)
            renderHUD(canvas, gameState, width)
            renderActionBars(canvas, gameState, width, height)
        }

        // 9. Modálne okná pre Hlavné Menu, Level Up, Potvrdenie reštartu, Potvrdenie návratu do menu, Pauzu a Game Over
        if (gameState.isMainMenuOpen) {
            renderMainMenu(canvas, width, height)
        } else if (gameState.isGameOver) {
            renderGameOverModal(canvas, gameState, width, height)
        } else if (gameState.isLevelUpModalOpen) {
            renderLevelUpModal(canvas, gameState, width, height)
        } else if (gameState.isRestartConfirmOpen) {
            renderRestartConfirmModal(canvas, width, height)
        } else if (gameState.isMainMenuConfirmOpen) {
            renderMainMenuConfirmModal(canvas, width, height)
        } else if (gameState.isPaused) {
            renderPauseModal(canvas, width, height)
        }
    }

    private fun renderHUD(canvas: Canvas, gameState: GameState, screenWidth: Float) {
        val player = gameState.player

        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val hpBannerWidth = 270f * scale
        val timeBannerWidth = 260f * scale
        val xpBannerWidth = 270f * scale
        val pauseButtonWidth = 90f * scale
        val bannerHeight = 100f * scale
        val spacing = 10f * scale
        val top = 160f * scale

        val totalWidth = hpBannerWidth + spacing + timeBannerWidth + spacing + xpBannerWidth + spacing + pauseButtonWidth
        val startLeft = (screenWidth - totalWidth) / 2f

        // --- 1. ŽIVOTY (VĽAVO - BEZ POPISKU, CENTROVANÝ BAR) ---
        val hpRect = RectF(startLeft, top, startLeft + hpBannerWidth, top + bannerHeight)
        canvas.drawRoundRect(hpRect, 18f * scale, 18f * scale, hudBgPaint)

        val barMarginX = 18f * scale
        val barTop = top + (20f * scale)
        val barHeight = bannerHeight - (40f * scale)
        val barWidth = hpBannerWidth - (barMarginX * 2)
        val hpRatio = (player.hp / player.maxHp).coerceIn(0f, 1f)

        val bgBarRect = RectF(startLeft + barMarginX, barTop, startLeft + barMarginX + barWidth, barTop + barHeight)
        val fillBarRect = RectF(startLeft + barMarginX, barTop, startLeft + barMarginX + (barWidth * hpRatio), barTop + barHeight)

        canvas.drawRoundRect(bgBarRect, 8f * scale, 8f * scale, hpBgPaint)
        if (hpRatio > 0f) {
            canvas.drawRoundRect(fillBarRect, 8f * scale, 8f * scale, hpFillPaint)
        }

        val hpText = "${player.hp.toInt()} / ${player.maxHp.toInt()}"
        val hpTextPaint = Paint(labelPaint).apply {
            color = Color.parseColor("#FFFFFF")
            textSize = 26f * scale
            isFakeBoldText = true
        }
        canvas.drawText(hpText, startLeft + hpBannerWidth / 2f, barTop + (barHeight * 0.65f), hpTextPaint)

        // --- 2. SURVIVAL TIME (UPROSTRED - BEZ POPISKU) ---
        val timeBannerLeft = startLeft + hpBannerWidth + spacing
        val timeRect = RectF(timeBannerLeft, top, timeBannerLeft + timeBannerWidth, top + bannerHeight)
        canvas.drawRoundRect(timeRect, 18f * scale, 18f * scale, hudBgPaint)

        val seconds = gameState.survivalTimeSeconds.toInt()
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        val timeString = String.format(Locale.getDefault(), "%02d:%02d", minutes, remainingSeconds)

        val timeTextPaint = Paint(textPaint).apply { textSize = 46f * scale }
        canvas.drawText(timeString, timeBannerLeft + timeBannerWidth / 2f, top + (bannerHeight * 0.68f), timeTextPaint)

        // --- 3. XP BAR & LEVEL (VPRAVO - BEZ POPISKU) ---
        val xpBannerLeft = timeBannerLeft + timeBannerWidth + spacing
        val xpRect = RectF(xpBannerLeft, top, xpBannerLeft + xpBannerWidth, top + bannerHeight)
        canvas.drawRoundRect(xpRect, 18f * scale, 18f * scale, hudBgPaint)

        val xpBarTop = top + (20f * scale)
        val xpBarHeight = bannerHeight - (40f * scale)
        val xpBarWidth = xpBannerWidth - (barMarginX * 2)

        val xpRatio = (player.xp.toFloat() / player.xpToNextLevel.toFloat()).coerceIn(0f, 1f)
        val xpBgBarRect = RectF(xpBannerLeft + barMarginX, xpBarTop, xpBannerLeft + barMarginX + xpBarWidth, xpBarTop + xpBarHeight)
        val xpFillBarRect = RectF(xpBannerLeft + barMarginX, xpBarTop, xpBannerLeft + barMarginX + (xpBarWidth * xpRatio), xpBarTop + xpBarHeight)

        canvas.drawRoundRect(xpBgBarRect, 8f * scale, 8f * scale, xpBgPaint)
        if (xpRatio > 0f) {
            canvas.drawRoundRect(xpFillBarRect, 8f * scale, 8f * scale, xpFillPaint)
        }

        val xpText = "${player.xp} / ${player.xpToNextLevel} XP"
        val xpTextPaint = Paint(labelPaint).apply {
            color = Color.parseColor("#FFFFFF")
            textSize = 18f * scale
            isFakeBoldText = true
        }
        canvas.drawText(xpText, xpBannerLeft + barMarginX + xpBarWidth / 2f - (30f * scale), barTop + (barHeight * 0.62f), xpTextPaint)

        val levelText = "LVL ${player.level}"
        val levelTextPaint = Paint(labelPaint).apply {
            color = Color.parseColor("#00E5FF")
            textSize = 24f * scale
            isFakeBoldText = true
        }
        canvas.drawText(levelText, xpBannerLeft + xpBannerWidth - (55f * scale), barTop + (barHeight * 0.65f), levelTextPaint)

        // --- 4. TLAČIDLO PAUZA (VPRAVO OD XP BARU) ---
        val pauseBannerLeft = xpBannerLeft + xpBannerWidth + spacing
        val pauseRect = RectF(pauseBannerLeft, top, pauseBannerLeft + pauseButtonWidth, top + bannerHeight)
        canvas.drawRoundRect(pauseRect, 18f * scale, 18f * scale, hudBgPaint)

        val pauseBarWidth = 8f * scale
        val pauseBarHeight = 38f * scale
        val pauseBarSpacing = 6f * scale
        val totalPauseWidth = (pauseBarWidth * 2) + pauseBarSpacing
        val pauseStartX = pauseRect.centerX() - (totalPauseWidth / 2f)
        val pauseStartY = pauseRect.centerY() - (pauseBarHeight / 2f)

        val pauseBarPaint = Paint().apply {
            color = Color.parseColor("#F5E6C8")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val leftBarRect = RectF(pauseStartX, pauseStartY, pauseStartX + pauseBarWidth, pauseStartY + pauseBarHeight)
        val rightBarRect = RectF(pauseStartX + pauseBarWidth + pauseBarSpacing, pauseStartY, pauseStartX + (pauseBarWidth * 2) + pauseBarSpacing, pauseStartY + pauseBarHeight)

        canvas.drawRoundRect(leftBarRect, 3f * scale, 3f * scale, pauseBarPaint)
        canvas.drawRoundRect(rightBarRect, 3f * scale, 3f * scale, pauseBarPaint)
    }

    private fun renderActionBars(canvas: Canvas, gameState: GameState, screenWidth: Float, screenHeight: Float) {
        val cols = GameState.MAX_ACTIVE_WEAPONS
        val rows = 2
        val slotSize = 112f
        val spacing = 8f

        val totalRowWidth = cols * slotSize + (cols - 1) * spacing
        val startX = (screenWidth - totalRowWidth) / 2f
        val startY = screenHeight - (rows * slotSize + (rows - 1) * spacing) - 120f

        val slotBorder = Paint().apply {
            color = Color.parseColor("#445566")
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }

        val activeSlotBorder = Paint().apply {
            color = Color.parseColor("#FFD700")
            style = Paint.Style.STROKE
            strokeWidth = 4f
            isAntiAlias = true
        }

        val levelTextPaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            textSize = 20f
            isFakeBoldText = true
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }

        val cooldownOverlayPaint = Paint().apply {
            color = Color.parseColor("#990B111E")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val cooldownTextPaint = Paint().apply {
            color = Color.parseColor("#E0FFFFFF")
            textSize = 34f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        val unlockedWeapons = gameState.getOrderedUnlockedWeapons()

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val left = startX + c * (slotSize + spacing)
                val top = startY + r * (slotSize + spacing)
                val slotRect = RectF(left, top, left + slotSize, top + slotSize)

                if (r == 0) {
                    // 1. Riadok: Aktívne zbrane
                    if (c < unlockedWeapons.size) {
                        val (equipment, upgradeType) = unlockedWeapons[c]
                        canvas.drawRoundRect(slotRect, 16f, 16f, hudBgPaint)
                        canvas.drawRoundRect(slotRect, 16f, 16f, activeSlotBorder)

                        // Vykreslenie ikonky zbrane
                        val iconPadding = 12f
                        val iconRect = RectF(
                            slotRect.left + iconPadding,
                            slotRect.top + iconPadding,
                            slotRect.right - iconPadding,
                            slotRect.bottom - iconPadding
                        )
                        drawUpgradeIcon(canvas, upgradeType, iconRect)

                        // Rotujúci tieň (Clockwise Sweep) a transparentné číslo odpočtu cooldownu
                        val remCd = equipment.remainingCooldown
                        val cdFrac = equipment.cooldownFraction

                        if (remCd > 0.01f && cdFrac > 0.001f) {
                            canvas.save()
                            val clipPath = Path().apply {
                                addRoundRect(slotRect, 16f, 16f, Path.Direction.CW)
                            }
                            canvas.clipPath(clipPath)

                            val startAngle = -90f + 360f * (1f - cdFrac)
                            val sweepAngle = 360f * cdFrac
                            val arcBounds = RectF(
                                slotRect.centerX() - slotRect.width(),
                                slotRect.centerY() - slotRect.height(),
                                slotRect.centerX() + slotRect.width(),
                                slotRect.centerY() + slotRect.height()
                            )
                            canvas.drawArc(arcBounds, startAngle, sweepAngle, true, cooldownOverlayPaint)
                            canvas.restore()

                            val cdText = String.format(Locale.US, "%.1f", remCd)
                            canvas.drawText(cdText, slotRect.centerX(), slotRect.centerY() + 11f, cooldownTextPaint)
                        }

                        val lvlStr = "L${equipment.level}"
                        canvas.drawText(lvlStr, slotRect.right - 8f, slotRect.bottom - 8f, levelTextPaint)
                    } else {
                        canvas.drawRoundRect(slotRect, 16f, 16f, hudBgPaint)
                        canvas.drawRoundRect(slotRect, 16f, 16f, slotBorder)
                    }
                } else {
                    // 2. Riadok: Pasívne zbrane / výbava (vyhradené pre budúce pasívne schopnosti)
                    canvas.drawRoundRect(slotRect, 16f, 16f, hudBgPaint)
                    canvas.drawRoundRect(slotRect, 16f, 16f, slotBorder)
                }
            }
        }
    }

    private fun drawAnatomicalBowIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()

        canvas.save()
        canvas.rotate(-45f, cx, cy)

        val bowPaint = Paint().apply {
            color = Color.parseColor("#CD853F")
            style = Paint.Style.STROKE
            strokeWidth = 7f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        val gripPaint = Paint().apply {
            color = Color.parseColor("#593822")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val stringPaint = Paint().apply {
            color = Color.parseColor("#332211")
            strokeWidth = 2.5f
            isAntiAlias = true
        }

        val shaftPaint = Paint().apply {
            color = Color.parseColor("#5D3A1A")
            strokeWidth = 5f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        val tipPaint = Paint().apply {
            color = Color.parseColor("#90A4AE")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val size = rect.width() * 0.65f

        val arcRect = RectF(cx - size * 0.35f, cy - size * 0.5f, cx + size * 0.35f, cy + size * 0.5f)
        canvas.drawArc(arcRect, 280f, 160f, false, bowPaint)

        val gripRect = RectF(cx + size * 0.12f, cy - size * 0.15f, cx + size * 0.28f, cy + size * 0.15f)
        canvas.drawRoundRect(gripRect, 6f, 6f, gripPaint)

        val topTipX = cx - size * 0.2f
        val topTipY = cy - size * 0.5f
        val botTipX = cx - size * 0.2f
        val botTipY = cy + size * 0.5f
        canvas.drawLine(topTipX, topTipY, botTipX, botTipY, stringPaint)

        canvas.drawLine(cx - size * 0.3f, cy, cx + size * 0.55f, cy, shaftPaint)

        val tipPath = Path().apply {
            moveTo(cx + size * 0.65f, cy)
            lineTo(cx + size * 0.48f, cy - 7f)
            lineTo(cx + size * 0.48f, cy + 7f)
            close()
        }
        canvas.drawPath(tipPath, tipPaint)

        val featherPath = Path().apply {
            moveTo(cx - size * 0.3f, cy)
            lineTo(cx - size * 0.42f, cy - 10f)
            lineTo(cx - size * 0.37f, cy)
            lineTo(cx - size * 0.42f, cy + 10f)
            close()
        }
        canvas.drawPath(featherPath, Paint(stringPaint).apply { color = Color.parseColor("#E53935"); style = Paint.Style.FILL })

        canvas.restore()
    }

    /**
     * Vykreslí letiaci vikingský šíp s kovaným hrotom so spätnými háčikmi,
     * jaseňovým drievkom, karmínovo-slonovinovými letkami a aerodynamickou stopou.
     * Kritické šípy (isCrit) majú zlatý lesk a žiarivú stopu.
     */
    private fun drawArrowProjectile(canvas: Canvas, arrow: Arrow, scale: Float) {
        val s = scale.coerceAtLeast(0.75f)
        val isCrit = arrow.isCrit
        val angle = Math.toDegrees(atan2(arrow.dirY.toDouble(), arrow.dirX.toDouble())).toFloat()

        canvas.save()
        canvas.translate(arrow.x, arrow.y)
        canvas.rotate(angle)

        // 1. Aerodynamická stopa letu za šípom
        arrowTrailPaint.color = if (isCrit) Color.parseColor("#68FFD54F") else Color.parseColor("#44DCEBFF")
        arrowPath.reset()
        arrowPath.moveTo(12f * s, 0f)
        arrowPath.lineTo(-22f * s, -4.6f * s)
        arrowPath.lineTo(-62f * s, 0f)
        arrowPath.lineTo(-22f * s, 4.6f * s)
        arrowPath.close()
        canvas.drawPath(arrowPath, arrowTrailPaint)

        // Dve jemné prúdnice vzduchu pozdĺž letiek
        arrowStreakPaint.color = if (isCrit) Color.parseColor("#99FFE082") else Color.parseColor("#66E8F4FF")
        arrowStreakPaint.strokeWidth = 1.4f * s
        canvas.drawLine(-16f * s, -5.8f * s, -44f * s, -4.4f * s, arrowStreakPaint)
        canvas.drawLine(-16f * s, 5.8f * s, -44f * s, 4.4f * s, arrowStreakPaint)

        // Pri kritickom výstrele jemná zlatá aura okolo hrotu
        if (isCrit) {
            arrowPath.reset()
            arrowPath.moveTo(32f * s, 0f)
            arrowPath.lineTo(10f * s, -10.5f * s)
            arrowPath.lineTo(14f * s, 0f)
            arrowPath.lineTo(10f * s, 10.5f * s)
            arrowPath.close()
            canvas.drawPath(arrowPath, arrowCritGlowPaint)
        }

        // 2. Karmínové operenie (letky) s bielymi špičkami na konci šípu
        // Horná letka
        arrowPath.reset()
        arrowPath.moveTo(-11f * s, -1.5f * s)
        arrowPath.lineTo(-22f * s, -7.8f * s)
        arrowPath.lineTo(-29.5f * s, -6.8f * s)
        arrowPath.lineTo(-24.5f * s, -1.6f * s)
        arrowPath.close()
        canvas.drawPath(arrowPath, arrowFletchingPaint)

        // Slonovinová špička hornej letky
        arrowAccentPath.reset()
        arrowAccentPath.moveTo(-19.5f * s, -6.4f * s)
        arrowAccentPath.lineTo(-22f * s, -7.8f * s)
        arrowAccentPath.lineTo(-29.5f * s, -6.8f * s)
        arrowAccentPath.lineTo(-26.8f * s, -4.1f * s)
        arrowAccentPath.close()
        canvas.drawPath(arrowAccentPath, arrowFletchingTipPaint)

        arrowOutlinePaint.strokeWidth = 1.15f * s
        canvas.drawPath(arrowPath, arrowOutlinePaint)

        // Spodná letka
        arrowPath.reset()
        arrowPath.moveTo(-11f * s, 1.5f * s)
        arrowPath.lineTo(-22f * s, 7.8f * s)
        arrowPath.lineTo(-29.5f * s, 6.8f * s)
        arrowPath.lineTo(-24.5f * s, 1.6f * s)
        arrowPath.close()
        canvas.drawPath(arrowPath, arrowFletchingPaint)

        // Slonovinová špička spodnej letky
        arrowAccentPath.reset()
        arrowAccentPath.moveTo(-19.5f * s, 6.4f * s)
        arrowAccentPath.lineTo(-22f * s, 7.8f * s)
        arrowAccentPath.lineTo(-29.5f * s, 6.8f * s)
        arrowAccentPath.lineTo(-26.8f * s, 4.1f * s)
        arrowAccentPath.close()
        canvas.drawPath(arrowAccentPath, arrowFletchingTipPaint)
        canvas.drawPath(arrowPath, arrowOutlinePaint)

        // 3. Jaseňové drievko šípu s tieňom a horným leskom (3D objem)
        arrowShaftShadowPaint.strokeWidth = 5.0f * s
        canvas.drawLine(-28f * s, 0.5f * s, 14.5f * s, 0.5f * s, arrowShaftShadowPaint)

        arrowShaftPaint.strokeWidth = 3.8f * s
        canvas.drawLine(-27.5f * s, 0f, 14.5f * s, 0f, arrowShaftPaint)

        arrowShaftHighlightPaint.strokeWidth = 1.35f * s
        canvas.drawLine(-26f * s, -0.95f * s, 12.5f * s, -0.95f * s, arrowShaftHighlightPaint)

        // Zlaté/šľachové viazanie pri letkách a za hrotom
        arrowBindingPaint.strokeWidth = 2.4f * s
        canvas.drawLine(-11.5f * s, -2.6f * s, -11.5f * s, 2.6f * s, arrowBindingPaint)
        canvas.drawLine(-24.5f * s, -2.5f * s, -24.5f * s, 2.5f * s, arrowBindingPaint)
        canvas.drawLine(12.2f * s, -2.9f * s, 12.2f * s, 2.9f * s, arrowBindingPaint)

        // Končík šípu (nock) na samotnom konci
        canvas.drawCircle(-28.5f * s, 0f, 1.9f * s, arrowFletchingTipPaint)

        // 4. Kovaný vikingský hrot so spätnými háčikmi (dvojplošné ostrie)
        val upperTipPaint = if (isCrit) arrowTipCritLightPaint else arrowTipLightPaint
        val lowerTipPaint = if (isCrit) arrowTipCritDarkPaint else arrowTipDarkPaint

        // Horná osvetlená fazeta hrotu
        arrowPath.reset()
        arrowPath.moveTo(29.5f * s, 0f)
        arrowPath.lineTo(10.5f * s, -7.8f * s)
        arrowPath.lineTo(14.5f * s, -2.0f * s)
        arrowPath.lineTo(14.5f * s, 0f)
        arrowPath.close()
        canvas.drawPath(arrowPath, upperTipPaint)

        // Spodná zatienená fazeta hrotu
        arrowAccentPath.reset()
        arrowAccentPath.moveTo(29.5f * s, 0f)
        arrowAccentPath.lineTo(14.5f * s, 0f)
        arrowAccentPath.lineTo(14.5f * s, 2.0f * s)
        arrowAccentPath.lineTo(10.5f * s, 7.8f * s)
        arrowAccentPath.close()
        canvas.drawPath(arrowAccentPath, lowerTipPaint)

        // Celý obrys hrotu
        arrowPath.reset()
        arrowPath.moveTo(29.5f * s, 0f)
        arrowPath.lineTo(10.5f * s, -7.8f * s)
        arrowPath.lineTo(14.5f * s, -2.0f * s)
        arrowPath.lineTo(14.5f * s, 2.0f * s)
        arrowPath.lineTo(10.5f * s, 7.8f * s)
        arrowPath.close()
        arrowOutlinePaint.strokeWidth = 1.3f * s
        canvas.drawPath(arrowPath, arrowOutlinePaint)

        // Ostrý stredový hrebeň a lesk špičky
        arrowRidgePaint.strokeWidth = 1.35f * s
        canvas.drawLine(14.5f * s, 0f, 27.5f * s, 0f, arrowRidgePaint)

        canvas.restore()
    }

    /**
     * Vykreslí letiacu Runovú vrhaciu sekeru spolu s rotujúcim ľadovo-azúrovým vírom.
     * Pri návrate späť k hrdinovi (RETURNING) mierne zosilní žiaru víru.
     */
    private fun drawRuneThrowingAxeProjectile(canvas: Canvas, axe: ThrowingAxeProjectile, scale: Float) {
        val axeSize = 62f * scale
        val spinRadius = axeSize * 0.62f
        val isReturning = axe.state == ThrowingAxeState.RETURNING
        val outerAlpha = if (isReturning) 120 else 85
        val innerAlpha = if (isReturning) 205 else 165

        canvas.save()
        canvas.rotate(axe.rotationAngle, axe.x, axe.y)

        // Rotujúce ľadovo-azúrové vírivé oblúky okolo sekery
        runeAxeRect.set(
            axe.x - spinRadius,
            axe.y - spinRadius,
            axe.x + spinRadius,
            axe.y + spinRadius
        )
        runeAxeCyanGlowPaint.strokeWidth = spinRadius * 0.14f
        runeAxeCyanGlowPaint.alpha = outerAlpha
        runeAxeSpinInnerPaint.strokeWidth = spinRadius * 0.055f
        runeAxeSpinInnerPaint.alpha = innerAlpha

        canvas.drawArc(runeAxeRect, -110f, 85f, false, runeAxeCyanGlowPaint)
        canvas.drawArc(runeAxeRect, -95f, 65f, false, runeAxeSpinInnerPaint)
        canvas.drawArc(runeAxeRect, 70f, 85f, false, runeAxeCyanGlowPaint)
        canvas.drawArc(runeAxeRect, 85f, 65f, false, runeAxeSpinInnerPaint)

        // Samotná runová sekera
        drawRuneThrowingAxe(canvas, axe.x, axe.y, axeSize)

        canvas.restore()
    }

    /**
     * Vykreslí HUD / Level-Up ikonu Runovej vrhacej sekery pod uhlom -35° s azúrovými oblúkmi rotácie.
     */
    private fun drawRuneThrowingAxeIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width()

        // Náznak rotácie (dva jemné azúrové oblúky)
        val iconArcRadius = size * 0.41f
        runeAxeRect.set(
            cx - iconArcRadius,
            cy - iconArcRadius,
            cx + iconArcRadius,
            cy + iconArcRadius
        )
        runeAxeCyanGlowPaint.strokeWidth = (size * 0.036f).coerceAtLeast(2.2f)
        runeAxeCyanGlowPaint.alpha = 195
        canvas.drawArc(runeAxeRect, -145f, 75f, false, runeAxeCyanGlowPaint)
        canvas.drawArc(runeAxeRect, 35f, 75f, false, runeAxeCyanGlowPaint)

        canvas.save()
        canvas.rotate(-35f, cx, cy)
        drawRuneThrowingAxe(canvas, cx, cy, size * 0.76f)
        canvas.restore()
    }

    /**
     * Vykreslí model Runovej Valhalla sekery (tmavá rúčka so zlatými krúžkami, zadný tŕň,
     * masívna severská čepeľ s ľadovo-azúrovým ostrím, žiariacou Tiwaz runou a zlatou objímkou).
     */
    private fun drawRuneThrowingAxe(canvas: Canvas, x: Float, y: Float, size: Float) {
        val half = size / 2f

        // 1. Tmavá drevená rúčka
        runeAxeShaftPaint.strokeWidth = size * 0.12f
        canvas.drawLine(x - size * 0.08f, y - half * 0.85f, x - size * 0.08f, y + half * 0.88f, runeAxeShaftPaint)

        // 2. Zlaté krúžky na rúčke
        runeAxeGoldRingPaint.strokeWidth = size * 0.045f
        canvas.drawLine(x - size * 0.15f, y + half * 0.35f, x - size * 0.01f, y + half * 0.35f, runeAxeGoldRingPaint)
        canvas.drawLine(x - size * 0.15f, y + half * 0.72f, x - size * 0.01f, y + half * 0.72f, runeAxeGoldRingPaint)

        // 3. Zadný tŕň
        runeAxePath.reset()
        runeAxePath.moveTo(x - size * 0.14f, y - half * 0.58f)
        runeAxePath.lineTo(x - half * 0.75f, y - half * 0.45f)
        runeAxePath.lineTo(x - size * 0.14f, y - half * 0.25f)
        runeAxePath.close()
        canvas.drawPath(runeAxePath, runeAxeSpikePaint)

        // 4. Široká severská čepeľ
        runeAxePath.reset()
        runeAxePath.moveTo(x - size * 0.02f, y - half * 0.64f)
        runeAxePath.lineTo(x + half * 0.76f, y - half * 0.88f)
        runeAxePath.cubicTo(
            x + half * 1.00f, y - half * 0.42f,
            x + half * 0.96f, y + half * 0.08f,
            x + half * 0.66f, y + half * 0.42f
        )
        runeAxePath.cubicTo(
            x + half * 0.32f, y + half * 0.12f,
            x + half * 0.22f, y - half * 0.12f,
            x - size * 0.02f, y - half * 0.22f
        )
        runeAxePath.close()
        canvas.drawPath(runeAxePath, runeAxeBladePaint)

        // 5. Ľadovo-azúrové svietiace ostrie čepele
        runeAxeEdgePath.reset()
        runeAxeEdgePath.moveTo(x + half * 0.75f, y - half * 0.86f)
        runeAxeEdgePath.cubicTo(
            x + half * 0.98f, y - half * 0.42f,
            x + half * 0.94f, y + half * 0.08f,
            x + half * 0.66f, y + half * 0.40f
        )
        runeAxeCyanGlowPaint.strokeWidth = size * 0.095f
        runeAxeCyanGlowPaint.alpha = 135
        canvas.drawPath(runeAxeEdgePath, runeAxeCyanGlowPaint)

        runeAxeIceCorePaint.strokeWidth = size * 0.045f
        runeAxeIceCorePaint.alpha = 255
        canvas.drawPath(runeAxeEdgePath, runeAxeIceCorePaint)

        // 6. Žiariaca vyrezávaná Tiwaz runa v strede čepele
        val rx = x + half * 0.45f
        val ry = y - half * 0.34f
        runeAxeCyanGlowPaint.strokeWidth = size * 0.065f
        runeAxeCyanGlowPaint.alpha = 145
        canvas.drawLine(rx, ry - size * 0.11f, rx, ry + size * 0.11f, runeAxeCyanGlowPaint)
        canvas.drawLine(rx - size * 0.07f, ry - size * 0.04f, rx, ry - size * 0.11f, runeAxeCyanGlowPaint)
        canvas.drawLine(rx + size * 0.07f, ry - size * 0.04f, rx, ry - size * 0.11f, runeAxeCyanGlowPaint)

        runeAxeIceCorePaint.strokeWidth = size * 0.028f
        runeAxeIceCorePaint.alpha = 255
        canvas.drawLine(rx, ry - size * 0.11f, rx, ry + size * 0.11f, runeAxeIceCorePaint)
        canvas.drawLine(rx - size * 0.07f, ry - size * 0.04f, rx, ry - size * 0.11f, runeAxeIceCorePaint)
        canvas.drawLine(rx + size * 0.07f, ry - size * 0.04f, rx, ry - size * 0.11f, runeAxeIceCorePaint)

        // 7. Zlatá kovová objímka
        runeAxeRect.set(
            x - size * 0.16f,
            y - half * 0.68f,
            x + size * 0.02f,
            y - half * 0.68f + size * 0.26f
        )
        val cornerR = size * 0.03f
        canvas.drawRoundRect(runeAxeRect, cornerR, cornerR, runeAxeGoldFillPaint)
        runeAxeGoldStrokePaint.strokeWidth = (size * 0.018f).coerceAtLeast(1.2f)
        canvas.drawRoundRect(runeAxeRect, cornerR, cornerR, runeAxeGoldStrokePaint)
    }

    /**
     * Rýchly deterministický hash v rozsahu [-1f, 1f] pre realistické kmitanie bleskov bez alokácií.
     */
    private fun electricHash(seed: Int): Float {
        var x = seed * 747796405 + 289133645
        x = ((x ushr ((x ushr 28) + 4)) xor x) * 277803737
        x = (x ushr 22) xor x
        return ((x and 0xFFFF) / 32767.5f) - 1f
    }

    /**
     * Vykreslí letiaci projektil Mjolniru s elektrizujúcim efektom:
     * pulzujúca plazmová aura, dva kľukaté blesky v trajektórii letu,
     * praskajúce elektrické výboje okolo rotujúceho kladiva a odletujúce iskry.
     */
    private fun drawMjolnirProjectile(canvas: Canvas, hammer: MjolnirProjectile, scale: Float) {
        val hx = hammer.x
        val hy = hammer.y
        val hammerSize = 60f * scale

        // Nezávislé kmitanie pre každé kladivo (~25 zábleskov/s pri rýchlosti 650 px/s)
        val instanceSeed = System.identityHashCode(hammer)
        val flickerTick = (hammer.distanceTraveled / 26f).toInt()
        val baseSeed = instanceSeed xor (flickerTick * 92821)

        // 1. Pulzujúca elektrická aura za kladivom
        val pulse = 0.5f + 0.5f * sin(hammer.distanceTraveled * 0.08f)
        mjolnirAuraOuterPaint.alpha = (50 + (28 * pulse).toInt()).coerceIn(0, 255)
        mjolnirAuraInnerPaint.alpha = (68 + (36 * pulse).toInt()).coerceIn(0, 255)
        canvas.drawCircle(hx, hy, (42f + 6f * pulse) * scale, mjolnirAuraOuterPaint)
        canvas.drawCircle(hx, hy, (27f + 4f * pulse) * scale, mjolnirAuraInnerPaint)

        // 2. Kľukatá blesková stopa ťahajúca sa za letiacim Mjolnirom
        val trailLength = hammer.distanceTraveled.coerceAtMost(115f * scale)
        if (trailLength > 12f * scale) {
            val perpX = -hammer.dirY
            val perpY = hammer.dirX
            val segments = 5

            for (boltIdx in 0..1) {
                val lateralOffset = if (boltIdx == 0) -12f * scale else 12f * scale
                val thisTrailLen = trailLength * (if (boltIdx == 0) 1.0f else 0.78f)

                mjolnirBoltPath.reset()
                val startX = hx + perpX * (lateralOffset * 0.65f)
                val startY = hy + perpY * (lateralOffset * 0.65f)
                mjolnirBoltPath.moveTo(startX, startY)

                for (seg in 1..segments) {
                    val t = seg.toFloat() / segments
                    val backDist = thisTrailLen * t
                    val jitterAmp = (18f * scale) * (1f - t * 0.35f)
                    val jitter = electricHash(baseSeed + boltIdx * 131 + seg * 37) * jitterAmp
                    val taperOffset = lateralOffset * (1f - t * 0.45f) + jitter
                    val px = hx - hammer.dirX * backDist + perpX * taperOffset
                    val py = hy - hammer.dirY * backDist + perpY * taperOffset
                    mjolnirBoltPath.lineTo(px, py)
                }

                mjolnirBoltGlowPaint.strokeWidth = (if (boltIdx == 0) 6.5f else 5.0f) * scale
                mjolnirBoltGlowPaint.alpha = if (boltIdx == 0) 165 else 125
                canvas.drawPath(mjolnirBoltPath, mjolnirBoltGlowPaint)

                mjolnirBoltCorePaint.strokeWidth = (if (boltIdx == 0) 2.4f else 1.8f) * scale
                mjolnirBoltCorePaint.alpha = if (boltIdx == 0) 235 else 195
                canvas.drawPath(mjolnirBoltPath, mjolnirBoltCorePaint)
            }
        }

        // 3. Samotný model rotujúceho Mjolniru (nezmenený)
        canvas.save()
        canvas.rotate(hammer.rotationAngle, hx, hy)
        drawDoubleHeadedMjolnirHammer(canvas, hx, hy, hammerSize)
        canvas.restore()

        // 4. Praskajúce elektrické oblúky (výboje) obopínajúce rotujúce kladivo
        val arcCount = 3
        val arcSteps = 4
        for (arcIdx in 0 until arcCount) {
            val startAngle = (electricHash(baseSeed + arcIdx * 211 + 7) * Math.PI).toFloat()
            val arcSpan = (1.15f + 0.55f * (0.5f + 0.5f * electricHash(baseSeed + arcIdx * 211 + 19)))
            val baseR = (26f + 10f * (arcIdx % 2)) * scale

            mjolnirBoltPath.reset()
            for (step in 0..arcSteps) {
                val u = step.toFloat() / arcSteps
                val theta = startAngle + arcSpan * u
                val radialJitter = if (step == 0 || step == arcSteps) {
                    electricHash(baseSeed + arcIdx * 313 + step * 53) * 4f * scale
                } else {
                    electricHash(baseSeed + arcIdx * 313 + step * 53) * 12f * scale
                }
                val r = baseR + radialJitter
                val px = hx + cos(theta) * r
                val py = hy + sin(theta) * r
                if (step == 0) mjolnirBoltPath.moveTo(px, py) else mjolnirBoltPath.lineTo(px, py)
            }

            mjolnirBoltGlowPaint.strokeWidth = 5.2f * scale
            mjolnirBoltGlowPaint.alpha = 185
            canvas.drawPath(mjolnirBoltPath, mjolnirBoltGlowPaint)

            mjolnirBoltCorePaint.strokeWidth = 2.0f * scale
            mjolnirBoltCorePaint.alpha = 245
            canvas.drawPath(mjolnirBoltPath, mjolnirBoltCorePaint)
        }

        // 5. Odletujúce elektrické iskry okolo kladiva a v jeho brázde
        for (sparkIdx in 0..4) {
            val sAngle = (electricHash(baseSeed + sparkIdx * 97 + 41) * Math.PI).toFloat()
            val sDist = (28f + 22f * (0.5f + 0.5f * electricHash(baseSeed + sparkIdx * 97 + 67))) * scale
            val sx = hx + cos(sAngle) * sDist - hammer.dirX * (sparkIdx * 6f * scale)
            val sy = hy + sin(sAngle) * sDist - hammer.dirY * (sparkIdx * 6f * scale)
            val sparkR = (2.2f + 1.8f * (0.5f + 0.5f * electricHash(baseSeed + sparkIdx * 97 + 89))) * scale

            mjolnirSparkPaint.color = if (sparkIdx % 2 == 0) Color.parseColor("#FFFFFF") else Color.parseColor("#00E5FF")
            mjolnirSparkPaint.alpha = 225
            canvas.drawCircle(sx, sy, sparkR, mjolnirSparkPaint)
        }
    }

    private fun drawDoubleHeadedMjolnirHammer(canvas: Canvas, x: Float, y: Float, size: Float) {
        val half = size / 2f

        val handlePaint = Paint().apply {
            color = Color.parseColor("#5C3A1E")
            strokeWidth = size * 0.13f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        val wrapPaint = Paint().apply {
            color = Color.parseColor("#1C1613")
            strokeWidth = size * 0.16f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        val steelHeadPaint = Paint().apply {
            color = Color.parseColor("#78909C")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val steelHighlightPaint = Paint().apply {
            color = Color.parseColor("#CFD8DC")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val goldRunePaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val electricGlowPaint = Paint().apply {
            color = Color.parseColor("#00E5FF")
            style = Paint.Style.STROKE
            strokeWidth = size * 0.05f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        canvas.drawLine(x, y - half * 0.85f, x, y + half * 0.85f, handlePaint)

        canvas.drawLine(x, y + half * 0.15f, x, y + half * 0.25f, wrapPaint)
        canvas.drawLine(x, y + half * 0.45f, x, y + half * 0.55f, wrapPaint)

        val headWidth = size * 0.85f
        val headHeight = size * 0.42f
        val headLeft = x - headWidth / 2f
        val headTop = y - half * 0.75f

        val headRect = RectF(headLeft, headTop, headLeft + headWidth, headTop + headHeight)
        canvas.drawRoundRect(headRect, 10f, 10f, steelHeadPaint)

        val highlightRect = RectF(headLeft + 4f, headTop + 3f, headLeft + headWidth - 4f, headTop + headHeight * 0.4f)
        canvas.drawRoundRect(highlightRect, 4f, 4f, steelHighlightPaint)

        canvas.drawCircle(x, headTop + headHeight / 2f, size * 0.12f, goldRunePaint)

        canvas.drawLine(headLeft, headTop, headLeft - 6f, headTop - 6f, electricGlowPaint)
        canvas.drawLine(headLeft + headWidth, headTop, headLeft + headWidth + 6f, headTop - 6f, electricGlowPaint)
    }

    /**
     * Vykreslí letiaci a padajúci Valkýrsky Labrys (Padajúca sekera) so zlatým vírom
     * a zvislými zlatými rýchlostnými čiarami, ktoré zosilnejú pri páde nadol.
     */
    private fun drawValkyrieLabrysProjectile(canvas: Canvas, axe: FallingAxeProjectile, scale: Float) {
        val axeSize = 92.4f * scale
        val arcRadius = axeSize * 0.62f

        // 1. Zvislé rýchlostné čiary pádu nad sekerou (zobrazujú sa plynule pri páde nadol)
        if (axe.velY > 0f) {
            val fallFactor = (axe.velY / 600f).coerceIn(0f, 1f)
            val streakOuterAlpha = (105 * fallFactor).toInt().coerceIn(0, 255)
            val streakCoreAlpha = (175 * fallFactor).toInt().coerceIn(0, 255)
            val dx = arcRadius * 0.50f
            val baseTopY = axe.y - arcRadius - 11f * scale
            val streakLen = (36f + 22f * fallFactor) * scale

            labrysGlowArcPaint.strokeWidth = 7.5f * scale
            labrysGlowArcPaint.alpha = streakOuterAlpha
            labrysEdgeWarmPaint.strokeWidth = 2.8f * scale
            labrysEdgeWarmPaint.alpha = streakCoreAlpha

            // Ľavá, stredná (dlhšia) a pravá čiara pádu
            canvas.drawLine(axe.x - dx, baseTopY, axe.x - dx, baseTopY + streakLen, labrysGlowArcPaint)
            canvas.drawLine(axe.x - dx, baseTopY + 5f * scale, axe.x - dx, baseTopY + streakLen, labrysEdgeWarmPaint)

            canvas.drawLine(axe.x, baseTopY - 11f * scale, axe.x, baseTopY + streakLen - 5f * scale, labrysGlowArcPaint)
            canvas.drawLine(axe.x, baseTopY - 4f * scale, axe.x, baseTopY + streakLen - 5f * scale, labrysEdgeWarmPaint)

            canvas.drawLine(axe.x + dx, baseTopY + 3f * scale, axe.x + dx, baseTopY + streakLen + 3f * scale, labrysGlowArcPaint)
            canvas.drawLine(axe.x + dx, baseTopY + 8f * scale, axe.x + dx, baseTopY + streakLen + 3f * scale, labrysEdgeWarmPaint)
        }

        // 2. Rotujúci zlatý ťažký vír + samotný Valkýrsky Labrys
        canvas.save()
        canvas.rotate(axe.rotationAngle, axe.x, axe.y)

        labrysRect.set(
            axe.x - arcRadius,
            axe.y - arcRadius,
            axe.x + arcRadius,
            axe.y + arcRadius
        )
        labrysGlowArcPaint.strokeWidth = arcRadius * 0.16f
        labrysGlowArcPaint.alpha = 115
        labrysEdgeWarmPaint.strokeWidth = arcRadius * 0.055f
        labrysEdgeWarmPaint.alpha = 195

        canvas.drawArc(labrysRect, -45f, 115f, false, labrysGlowArcPaint)
        canvas.drawArc(labrysRect, -30f, 90f, false, labrysEdgeWarmPaint)
        canvas.drawArc(labrysRect, 135f, 115f, false, labrysGlowArcPaint)
        canvas.drawArc(labrysRect, 150f, 90f, false, labrysEdgeWarmPaint)

        drawValkyrieLabrys(canvas, axe.x, axe.y, axeSize)
        canvas.restore()
    }

    /**
     * Vykreslí HUD / Level-Up ikonu Valkýrskeho Labrysu so zvislými zlatými čiarami pádu.
     */
    private fun drawValkyrieLabrysIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width()

        // Tri zvislé zlaté čiary pádu v hornej časti slotu
        labrysGlowArcPaint.strokeWidth = (size * 0.032f).coerceAtLeast(2.2f)
        labrysGlowArcPaint.alpha = 215
        canvas.drawLine(cx - size * 0.27f, cy - size * 0.41f, cx - size * 0.27f, cy - size * 0.22f, labrysGlowArcPaint)
        canvas.drawLine(cx - size * 0.10f, cy - size * 0.44f, cx - size * 0.10f, cy - size * 0.25f, labrysGlowArcPaint)
        canvas.drawLine(cx + size * 0.12f, cy - size * 0.41f, cx + size * 0.12f, cy - size * 0.25f, labrysGlowArcPaint)

        canvas.save()
        canvas.translate(cx, cy + size * 0.06f)
        canvas.rotate(32f)
        drawValkyrieLabrys(canvas, 0f, 0f, size * 0.72f)
        canvas.restore()
    }

    /**
     * Vykreslí monumentálnu symetrickú dvojčepeľovú sekeru Valkýrsky Labrys:
     * ťažká tmavá rúčka, vysoký zlatý kopijovitý hrot, krídlové čepele so zlatým zdobením
     * a centrálny zlatý kosoštvorcový štítok.
     */
    private fun drawValkyrieLabrys(canvas: Canvas, x: Float, y: Float, size: Float) {
        val half = size / 2f

        // 1. Ťažká tmavá drevená rúčka
        labrysShaftPaint.strokeWidth = size * 0.12f
        canvas.drawLine(x, y - half * 0.80f, x, y + half * 0.94f, labrysShaftPaint)

        // 2. Vysoký zlatý kopijovitý hrot navrchu
        labrysPath.reset()
        labrysPath.moveTo(x - size * 0.09f, y - half * 0.58f)
        labrysPath.lineTo(x, y - half * 1.04f)
        labrysPath.lineTo(x + size * 0.09f, y - half * 0.58f)
        labrysPath.close()
        canvas.drawPath(labrysPath, labrysGoldFillPaint)

        // 3. Masívne symetrické krídlové dvojčepele (ľavá a pravá)
        labrysGoldTrimPaint.strokeWidth = size * 0.035f
        labrysEdgeWarmPaint.strokeWidth = size * 0.065f
        labrysEdgeWarmPaint.alpha = 255
        labrysEdgeCorePaint.strokeWidth = size * 0.025f
        labrysEdgeCorePaint.alpha = 255

        for (i in 0..1) {
            val dir = if (i == 0) -1f else 1f

            labrysPath.reset()
            labrysPath.moveTo(x + dir * size * 0.08f, y - half * 0.50f)
            labrysPath.lineTo(x + dir * half * 0.88f, y - half * 0.88f)
            labrysPath.cubicTo(
                x + dir * half * 1.08f, y - half * 0.34f,
                x + dir * half * 1.06f, y + half * 0.10f,
                x + dir * half * 0.78f, y + half * 0.52f
            )
            labrysPath.cubicTo(
                x + dir * half * 0.45f, y + half * 0.24f,
                x + dir * half * 0.28f, y + half * 0.12f,
                x + dir * size * 0.08f, y + half * 0.08f
            )
            labrysPath.close()
            canvas.drawPath(labrysPath, labrysBladePaint)

            // Zlaté krídlové zdobenie vnútri čepele
            canvas.drawLine(
                x + dir * size * 0.12f, y - half * 0.36f,
                x + dir * half * 0.65f, y - half * 0.58f,
                labrysGoldTrimPaint
            )
            canvas.drawLine(
                x + dir * size * 0.12f, y - half * 0.14f,
                x + dir * half * 0.62f, y - half * 0.14f,
                labrysGoldTrimPaint
            )

            // Svetlé strieborno-zlaté ostrie na vonkajšom okraji
            labrysEdgePath.reset()
            labrysEdgePath.moveTo(x + dir * half * 0.86f, y - half * 0.86f)
            labrysEdgePath.cubicTo(
                x + dir * half * 1.06f, y - half * 0.34f,
                x + dir * half * 1.04f, y + half * 0.10f,
                x + dir * half * 0.76f, y + half * 0.50f
            )
            canvas.drawPath(labrysEdgePath, labrysEdgeWarmPaint)
            canvas.drawPath(labrysEdgePath, labrysEdgeCorePaint)
        }

        // 4. Stredový zlatý kosoštvorcový štítok
        labrysPath.reset()
        labrysPath.moveTo(x, y - half * 0.52f)
        labrysPath.lineTo(x + size * 0.15f, y - half * 0.22f)
        labrysPath.lineTo(x, y + half * 0.08f)
        labrysPath.lineTo(x - size * 0.15f, y - half * 0.22f)
        labrysPath.close()
        canvas.drawPath(labrysPath, labrysGoldFillPaint)
        labrysGoldStrokePaint.strokeWidth = (size * 0.02f).coerceAtLeast(1.3f)
        canvas.drawPath(labrysPath, labrysGoldStrokePaint)
    }

    /**
     * Vykreslí letiaci projektil Ohnivej gule ako živú ohnivú kométu:
     * pulzujúca tepelná aura, vlniaci sa karmínový a oranžový plamenný chvost s bočnými jazykmi,
     * bielo-žeravé jadro a prúd odletujúcich uhlíkov/iskier v brázde.
     */
    private fun drawFireballProjectile(canvas: Canvas, fireball: FireballProjectile, scale: Float) {
        val angleDeg = Math.toDegrees(atan2(fireball.dirY.toDouble(), fireball.dirX.toDouble())).toFloat()
        val idHash = System.identityHashCode(fireball)
        val phase = fireball.distanceTraveled * 0.045f + (idHash and 0xFF) * 0.12f
        val wave1 = sin(phase)
        val wave2 = cos(phase * 1.45f)
        val pulse = 0.5f + 0.5f * sin(phase * 1.9f)

        val baseR = 28f * scale
        val burnBoost = if (fireball.isBurnEnabled) 1.22f else 1.0f
        val tailGrow = (fireball.distanceTraveled / (90f * scale)).coerceIn(0.28f, 1.0f)

        canvas.save()
        canvas.translate(fireball.x, fireball.y)
        canvas.rotate(angleDeg)

        // 1. Pulzujúca tepelná aura okolo hlavy ohnivej gule
        fbHaloPaint.color = Color.parseColor("#FF3D00")
        fbHaloPaint.alpha = (52 + (26 * pulse).toInt()).coerceIn(0, 255)
        canvas.drawCircle(-6f * scale, 0f, (42f + 6f * pulse) * scale * (if (fireball.isBurnEnabled) 1.12f else 1.0f), fbHaloPaint)

        fbHaloPaint.color = Color.parseColor("#FF6D00")
        fbHaloPaint.alpha = (75 + (28 * pulse).toInt()).coerceIn(0, 255)
        canvas.drawCircle(0f, 0f, (30f + 3f * pulse) * scale, fbHaloPaint)

        // 2. Vonkajší karmínovo-červený plamenný chvost (vlniaci sa tvar kométy)
        val outerTailLen = 112f * scale * tailGrow * burnBoost
        val outerTailY = wave1 * 11f * scale
        fbPath.reset()
        fbPath.moveTo(baseR, 0f)
        fbPath.cubicTo(
            baseR, -baseR * 0.92f,
            -baseR * 0.35f, -baseR * 1.20f + wave2 * 5f * scale,
            -outerTailLen, outerTailY
        )
        fbPath.cubicTo(
            -baseR * 0.35f, baseR * 1.20f + wave2 * 5f * scale,
            baseR, baseR * 0.92f,
            baseR, 0f
        )
        fbPath.close()
        fbOuterFlamePaint.alpha = 230
        canvas.drawPath(fbPath, fbOuterFlamePaint)

        // 2b. Dva bočné mihotavé plamenné jazyky odtŕhajúce sa z bokov gule
        val tongueLen = 62f * scale * tailGrow * burnBoost
        for (side in -1..1 step 2) {
            val s = side.toFloat()
            val tWave = if (side < 0) wave2 else -wave1
            fbPath.reset()
            fbPath.moveTo(baseR * 0.25f, s * baseR * 0.72f)
            fbPath.cubicTo(
                -baseR * 0.45f, s * (baseR * 1.22f + tWave * 5f * scale),
                -tongueLen * 0.75f, s * (baseR * 1.05f + tWave * 7f * scale),
                -tongueLen, s * (baseR * 0.68f + tWave * 8f * scale)
            )
            fbPath.cubicTo(
                -tongueLen * 0.65f, s * baseR * 0.48f,
                -baseR * 0.30f, s * baseR * 0.42f,
                baseR * 0.25f, s * baseR * 0.72f
            )
            fbPath.close()
            fbOuterFlamePaint.alpha = 185
            canvas.drawPath(fbPath, fbOuterFlamePaint)
        }

        // 3. Stredná jasne oranžová vrstva plameňa
        val midR = 21.5f * scale
        val midTailLen = 76f * scale * tailGrow * burnBoost
        val midTailY = wave2 * 7f * scale
        fbPath.reset()
        fbPath.moveTo(midR + 2f * scale, 0f)
        fbPath.cubicTo(
            midR + 2f * scale, -midR * 0.95f,
            -midR * 0.35f, -midR * 1.12f - wave1 * 3.5f * scale,
            -midTailLen, midTailY
        )
        fbPath.cubicTo(
            -midR * 0.35f, midR * 1.12f - wave1 * 3.5f * scale,
            midR + 2f * scale, midR * 0.95f,
            midR + 2f * scale, 0f
        )
        fbPath.close()
        canvas.drawPath(fbPath, fbMidFlamePaint)

        // 4. Vnútorné žeravé žlto-zlaté jadro
        val coreR = 14.5f * scale
        val coreTailLen = 44f * scale * tailGrow
        val coreTailY = -wave1 * 4f * scale
        fbPath.reset()
        fbPath.moveTo(coreR + 3.5f * scale, 0f)
        fbPath.cubicTo(
            coreR + 3.5f * scale, -coreR * 0.92f,
            -coreR * 0.30f, -coreR * 1.04f,
            -coreTailLen, coreTailY
        )
        fbPath.cubicTo(
            -coreR * 0.30f, coreR * 1.04f,
            coreR + 3.5f * scale, coreR * 0.92f,
            coreR + 3.5f * scale, 0f
        )
        fbPath.close()
        canvas.drawPath(fbPath, fbInnerCorePaint)

        // 5. Bielo-žeravý stred sústredený k prednému čelu kométy
        val hotR = (8.2f + 1.2f * pulse) * scale
        fbPath.reset()
        fbPath.moveTo(hotR + 5f * scale, 0f)
        fbPath.cubicTo(
            hotR + 5f * scale, -hotR * 0.88f,
            -hotR * 0.4f, -hotR * 0.85f,
            -hotR * 2.0f, 0f
        )
        fbPath.cubicTo(
            -hotR * 0.4f, hotR * 0.85f,
            hotR + 5f * scale, hotR * 0.88f,
            hotR + 5f * scale, 0f
        )
        fbPath.close()
        canvas.drawPath(fbPath, fbWhiteHotPaint)

        // 6. Prúd odletujúcich žeravých uhlíkov a iskier v brázde
        val emberCount = if (fireball.isBurnEnabled) 9 else 7
        val maxEmberDist = 135f * scale * tailGrow * burnBoost
        for (i in 0 until emberCount) {
            val rawDist = (fireball.distanceTraveled * 0.65f + i * (maxEmberDist / emberCount)) % maxEmberDist
            val t = (rawDist / maxEmberDist).coerceIn(0f, 1f)
            val ex = -16f * scale - rawDist
            val lane = electricHash(idHash + i * 73)
            val ey = lane * (14f + 22f * t) * scale + sin(phase * 1.6f + i * 1.7f) * 5f * scale
            val emberR = ((4.6f - 2.6f * t) * scale).coerceAtLeast(1.3f * scale)
            val emberAlpha = ((1f - t * t) * 235).toInt().coerceIn(0, 255)

            fbEmberPaint.color = when {
                t < 0.25f -> Color.parseColor("#FFFFFF")
                t < 0.62f -> Color.parseColor("#FFD600")
                else -> Color.parseColor("#FF6D00")
            }
            fbEmberPaint.alpha = emberAlpha
            canvas.drawCircle(ex, ey, emberR, fbEmberPaint)
        }

        canvas.restore()
    }

    /**
     * Vykreslí mihotavý plamienok na zapálenom nepriateľovi (Burn DoT z Ohnivej gule).
     */
    private fun drawBurningEnemyFlame(
        canvas: Canvas,
        x: Float,
        y: Float,
        scale: Float,
        timeSec: Float,
        seed: Int
    ) {
        val phase = timeSec * 12f + (seed and 0xFF) * 0.1f
        val sway = sin(phase) * 3.5f * scale
        val h = (18f + 3.5f * cos(phase * 1.3f)) * scale
        val w = 9f * scale

        // Vonkajší oranžový plamienok
        fbPath.reset()
        fbPath.moveTo(x + sway, y - h)
        fbPath.cubicTo(x + w, y - h * 0.45f, x + w * 0.9f, y, x, y + 3f * scale)
        fbPath.cubicTo(x - w * 0.9f, y, x - w, y - h * 0.45f, x + sway, y - h)
        fbPath.close()
        canvas.drawPath(fbPath, fbMidFlamePaint)

        // Vnútorný žltý plamienok
        val ih = h * 0.58f
        val iw = w * 0.55f
        fbPath.reset()
        fbPath.moveTo(x + sway * 0.5f, y - ih)
        fbPath.cubicTo(x + iw, y - ih * 0.4f, x + iw * 0.85f, y, x, y + 1.5f * scale)
        fbPath.cubicTo(x - iw * 0.85f, y, x - iw, y - ih * 0.4f, x + sway * 0.5f, y - ih)
        fbPath.close()
        canvas.drawPath(fbPath, fbInnerCorePaint)
    }

    /**
     * Vykreslí Reťazový Blesk v štýle Seidr plazmy (návrh č. 3) v elektrických farbách (modrá + žltá):
     * 1. Hlavný viacvrstvový plazmový výboj (elektrická modrá žiara -> azúrový obal -> žlté jadro -> biely stred),
     * 2. Druhé tenšie kmitajúce plazmové vlákno obopínajúce hlavný prúd medzi cieľmi,
     * 3. Rozvetvené elektrické výboje (forks),
     * 4. Trojvrstvové žiariace elektrické plazmové orby na každom zasiahnutom cieli.
     */
    private fun drawChainLightningBolt(canvas: Canvas, bolt: ChainLightningBoltEffect, scale: Float) {
        val alphaFraction = (bolt.lifetime / bolt.maxLifetime).coerceIn(0f, 1f)
        val animProgress = (1.0f - alphaFraction).coerceIn(0.01f, 1.0f)
        val propagationFrac = (animProgress / 0.40f).coerceIn(0.01f, 1.0f)

        val totalSegs = bolt.jaggedSegments.size
        if (totalSegs <= 0) return

        val instanceSeed = System.identityHashCode(bolt)
        val flickerTick = (animProgress * 12f).toInt()
        val baseSeed = instanceSeed xor (flickerTick * 51827)

        val rawSegIndex = totalSegs * propagationFrac
        val currentSegIndex = rawSegIndex.toInt().coerceIn(0, totalSegs - 1)
        val currentSegFrac = (rawSegIndex - currentSegIndex).coerceIn(0f, 1f)

        // 1. Hlavný hrubý plazmový lúč (modrá aura -> azúr -> elektrická žltá -> biely stred)
        clBlueGlowPaint.strokeWidth = 13.5f * scale
        clBlueGlowPaint.alpha = (alphaFraction * 165).toInt().coerceIn(0, 255)
        clCyanSheathPaint.strokeWidth = 7.2f * scale
        clCyanSheathPaint.alpha = (alphaFraction * 220).toInt().coerceIn(0, 255)
        clYellowCorePaint.strokeWidth = 3.8f * scale
        clYellowCorePaint.alpha = (alphaFraction * 245).toInt().coerceIn(0, 255)
        clWhiteHotPaint.strokeWidth = 1.8f * scale
        clWhiteHotPaint.alpha = (alphaFraction * 255).toInt().coerceIn(0, 255)

        clPath.reset()
        for (j in 0..currentSegIndex) {
            val seg = bolt.jaggedSegments[j]
            val p1 = seg.first
            val p2 = seg.second
            val endX = if (j == currentSegIndex) p1.first + (p2.first - p1.first) * currentSegFrac else p2.first
            val endY = if (j == currentSegIndex) p1.second + (p2.second - p1.second) * currentSegFrac else p2.second
            if (j == 0) {
                clPath.moveTo(p1.first, p1.second)
            }
            clPath.lineTo(endX, endY)
        }
        canvas.drawPath(clPath, clBlueGlowPaint)
        canvas.drawPath(clPath, clCyanSheathPaint)
        canvas.drawPath(clPath, clYellowCorePaint)
        canvas.drawPath(clPath, clWhiteHotPaint)

        // 2. Druhé tenšie kmitajúce plazmové vlákno obopínajúce každý preskok medzi uzlami
        val nodeCount = bolt.points.size
        if (nodeCount >= 2) {
            clBlueGlowPaint.strokeWidth = 5.5f * scale
            clBlueGlowPaint.alpha = (alphaFraction * 125).toInt().coerceIn(0, 255)
            clYellowCorePaint.strokeWidth = 2.0f * scale
            clYellowCorePaint.alpha = (alphaFraction * 215).toInt().coerceIn(0, 255)
            clWhiteHotPaint.strokeWidth = 0.9f * scale
            clWhiteHotPaint.alpha = (alphaFraction * 220).toInt().coerceIn(0, 255)

            val hops = nodeCount - 1
            for (k in 0 until hops) {
                val hopStartFrac = k.toFloat() / hops
                val hopEndFrac = (k + 1).toFloat() / hops
                if (propagationFrac <= hopStartFrac) break
                val hopProgress = ((propagationFrac - hopStartFrac) / (hopEndFrac - hopStartFrac)).coerceIn(0f, 1f)

                val p1 = bolt.points[k]
                val p2 = bolt.points[k + 1]
                val dx = p2.first - p1.first
                val dy = p2.second - p1.second
                val dist = sqrt(dx * dx + dy * dy)
                if (dist < 2f) continue

                val nx = -dy / dist
                val ny = dx / dist
                val weaveSteps = 6
                val maxAmp = (dist * 0.16f).coerceIn(14f * scale, 34f * scale)

                clPath.reset()
                clPath.moveTo(p1.first, p1.second)
                for (s in 1..weaveSteps) {
                    val u = (s.toFloat() / weaveSteps) * hopProgress
                    val envelope = sin(u * Math.PI.toFloat())
                    val jitter = electricHash(baseSeed + k * 193 + s * 41) * maxAmp * envelope
                    val wx = p1.first + dx * u + nx * jitter
                    val wy = p1.second + dy * u + ny * jitter
                    clPath.lineTo(wx, wy)
                }
                canvas.drawPath(clPath, clBlueGlowPaint)
                canvas.drawPath(clPath, clYellowCorePaint)
                canvas.drawPath(clPath, clWhiteHotPaint)
            }
        }

        // 3. Bočné elektrické vetvy (forks) v modro-žltej
        clBlueGlowPaint.strokeWidth = 5.2f * scale
        clBlueGlowPaint.alpha = (alphaFraction * 135).toInt().coerceIn(0, 255)
        clYellowCorePaint.strokeWidth = 2.2f * scale
        clYellowCorePaint.alpha = (alphaFraction * 200).toInt().coerceIn(0, 255)
        clWhiteHotPaint.strokeWidth = 1.0f * scale
        clWhiteHotPaint.alpha = (alphaFraction * 210).toInt().coerceIn(0, 255)

        for (branch in bolt.branchSegments) {
            if (branch.third <= currentSegIndex) {
                val p1 = branch.first
                val p2 = branch.second
                canvas.drawLine(p1.first, p1.second, p2.first, p2.second, clBlueGlowPaint)
                canvas.drawLine(p1.first, p1.second, p2.first, p2.second, clYellowCorePaint)
                canvas.drawLine(p1.first, p1.second, p2.first, p2.second, clWhiteHotPaint)
            }
        }

        // 4. Trojvrstvové žiariace elektrické plazmové orby na zasiahnutých uzloch (signatúra návrhu č. 3)
        val orbPulse = 0.88f + 0.24f * sin(animProgress * 18f)
        for (k in 0 until nodeCount) {
            val nodeFrac = k.toFloat() / (nodeCount - 1).coerceAtLeast(1)
            if (propagationFrac >= nodeFrac) {
                val pt = bolt.points[k]
                val isOrigin = (k == 0)
                val sizeMult = if (isOrigin) 0.65f else 1.0f

                // Vonkajšia mäkká elektrická modrá plazmová guľa
                clOrbBluePaint.color = Color.parseColor("#2979FF")
                clOrbBluePaint.alpha = (alphaFraction * 115).toInt().coerceIn(0, 255)
                canvas.drawCircle(pt.first, pt.second, 24f * scale * sizeMult * orbPulse, clOrbBluePaint)

                // Stredný azúrový prstenec plazmy
                clCyanSheathPaint.strokeWidth = 2.4f * scale
                clCyanSheathPaint.alpha = (alphaFraction * 170).toInt().coerceIn(0, 255)
                canvas.drawCircle(pt.first, pt.second, 15.5f * scale * sizeMult * orbPulse, clCyanSheathPaint)

                // Jasné elektrické žlté plazmové jadro
                clOrbYellowPaint.alpha = (alphaFraction * 215).toInt().coerceIn(0, 255)
                canvas.drawCircle(pt.first, pt.second, 11.5f * scale * sizeMult, clOrbYellowPaint)

                // Bielo-žeravý stred orbu
                clOrbWhitePaint.alpha = (alphaFraction * 255).toInt().coerceIn(0, 255)
                canvas.drawCircle(pt.first, pt.second, 5.2f * scale * sizeMult, clOrbWhitePaint)
            }
        }
    }

    /**
     * Vykreslí vertikálny nebeský blesk Thunderstrike udierajúci zhora z oblohy na cieľového nepriateľa,
     * vrátane bočných výbojov, ohoreného miesta dopadu, tlakovej rázovej vlny a radiálnych iskier.
     */
    private fun drawThunderstrikeEffect(canvas: Canvas, strike: ThunderstrikeEffect, scale: Float) {
        val pts = strike.mainBoltPoints
        if (pts.size < 2) return

        val animProgress = (1f - strike.lifetime / strike.maxLifetime).coerceIn(0f, 1f)
        // Rýchly zostup blesku z oblohy počas prvých 14 % animácie
        val descentFrac = (animProgress / 0.14f).coerceIn(0f, 1f)
        val fadeFrac = if (animProgress < 0.14f) 1f else ((1f - animProgress) / 0.86f).coerceIn(0f, 1f)
        val flicker = 0.78f + 0.22f * abs(sin(animProgress * 34f))
        val boltAlpha = (fadeFrac * flicker).coerceIn(0f, 1f)
        val critMult = if (strike.isCrit) 1.32f else 1.0f

        val totalSegs = pts.size - 1
        val exactSeg = descentFrac * totalSegs
        val fullSegs = exactSeg.toInt().coerceIn(0, totalSegs)
        val segFrac = exactSeg - fullSegs

        val tx = strike.targetX
        val ty = strike.targetY

        // 1. Efekty na zemi v bode dopadu (po dopade blesku z oblohy)
        if (descentFrac >= 0.85f) {
            val impactProgress = ((animProgress - 0.12f) / 0.88f).coerceIn(0f, 1f)
            val impactFade = (1f - impactProgress).coerceIn(0f, 1f)
            val baseR = strike.impactRadius.coerceAtLeast(36f)

            // 1a. Tmavý ohorený kráter na zemi
            tsScorchPaint.alpha = (impactFade * 115).toInt().coerceIn(0, 255)
            tsOvalRect.set(tx - baseR * 0.62f, ty - baseR * 0.38f, tx + baseR * 0.62f, ty + baseR * 0.38f)
            canvas.drawOval(tsOvalRect, tsScorchPaint)

            // 1b. Rozširujúca sa elektrická tlaková vlna (perspektívna elipsa na zemi)
            val ringRadius = baseR * (0.28f + 0.92f * impactProgress)
            tsRingPaint.color = if (strike.isCrit) Color.parseColor("#FFD600") else Color.parseColor("#40C4FF")
            tsRingPaint.strokeWidth = (6.5f * (1f - impactProgress * 0.55f)) * scale * critMult
            tsRingPaint.alpha = (impactFade * 220).toInt().coerceIn(0, 255)
            tsOvalRect.set(tx - ringRadius, ty - ringRadius * 0.62f, tx + ringRadius, ty + ringRadius * 0.62f)
            canvas.drawOval(tsOvalRect, tsRingPaint)

            // Druhý vnútorný biely prstenec pri čerstvom dopade
            if (impactProgress < 0.55f) {
                val innerFade = (1f - impactProgress / 0.55f).coerceIn(0f, 1f)
                val innerR = baseR * (0.18f + 0.58f * impactProgress)
                tsRingPaint.color = Color.parseColor("#FFFFFF")
                tsRingPaint.strokeWidth = 3.2f * scale
                tsRingPaint.alpha = (innerFade * 235).toInt().coerceIn(0, 255)
                tsOvalRect.set(tx - innerR, ty - innerR * 0.62f, tx + innerR, ty + innerR * 0.62f)
                canvas.drawOval(tsOvalRect, tsRingPaint)
            }

            // 1c. Silný záblesk v bode úderu
            if (impactProgress < 0.42f) {
                val flashFade = (1f - impactProgress / 0.42f).coerceIn(0f, 1f)
                tsImpactFillPaint.color = if (strike.isCrit) Color.parseColor("#FFE57F") else Color.parseColor("#80D8FF")
                tsImpactFillPaint.alpha = (flashFade * 165).toInt().coerceIn(0, 255)
                canvas.drawCircle(tx, ty, baseR * 0.68f * (0.7f + 0.4f * impactProgress), tsImpactFillPaint)

                tsImpactFillPaint.color = Color.parseColor("#FFFFFF")
                tsImpactFillPaint.alpha = (flashFade * 245).toInt().coerceIn(0, 255)
                canvas.drawCircle(tx, ty, 20f * scale * critMult * flashFade, tsImpactFillPaint)
            }

            // 1d. Prízemné radiálne iskry vystreľujúce z dopadu
            tsBoltGoldPaint.color = if (strike.isCrit) Color.parseColor("#FFD600") else Color.parseColor("#B3E5FC")
            tsBoltGoldPaint.strokeWidth = 2.6f * scale
            tsBoltGoldPaint.alpha = (impactFade * 215).toInt().coerceIn(0, 255)
            for ((angle, sparkLen) in strike.groundSparks) {
                val startDist = sparkLen * (0.15f + 0.45f * impactProgress)
                val endDist = sparkLen * (0.48f + 0.68f * impactProgress)
                val sx1 = tx + cos(angle) * startDist
                val sy1 = ty + sin(angle) * startDist * 0.65f
                val sx2 = tx + cos(angle) * endDist
                val sy2 = ty + sin(angle) * endDist * 0.65f
                canvas.drawLine(sx1, sy1, sx2, sy2, tsBoltGoldPaint)
            }
        }

        // 2. Zostavenie cesty hlavného stĺpu blesku z oblohy
        tsPath.reset()
        tsPath.moveTo(pts[0].first, pts[0].second)
        for (i in 1..fullSegs) {
            tsPath.lineTo(pts[i].first, pts[i].second)
        }
        if (fullSegs < totalSegs && segFrac > 0.001f) {
            val p1 = pts[fullSegs]
            val p2 = pts[fullSegs + 1]
            tsPath.lineTo(p1.first + (p2.first - p1.first) * segFrac, p1.second + (p2.second - p1.second) * segFrac)
        }

        // Štvorvrstvový stĺp nebeského blesku (hlboká fialová/zlatá aura -> azúrový obal -> elektrická zlatá -> biele jadro)
        tsOuterAuraPaint.color = if (strike.isCrit) Color.parseColor("#FF8F00") else Color.parseColor("#5E35B1")
        tsOuterAuraPaint.strokeWidth = 30f * scale * critMult
        tsOuterAuraPaint.alpha = (boltAlpha * 115).toInt().coerceIn(0, 255)

        tsBoltSheathPaint.color = if (strike.isCrit) Color.parseColor("#FFD54F") else Color.parseColor("#40C4FF")
        tsBoltSheathPaint.strokeWidth = 15f * scale * critMult
        tsBoltSheathPaint.alpha = (boltAlpha * 205).toInt().coerceIn(0, 255)

        tsBoltGoldPaint.color = if (strike.isCrit) Color.parseColor("#FFF59D") else Color.parseColor("#FFE57F")
        tsBoltGoldPaint.strokeWidth = 7.5f * scale * critMult
        tsBoltGoldPaint.alpha = (boltAlpha * 240).toInt().coerceIn(0, 255)

        tsBoltWhitePaint.strokeWidth = 3.6f * scale * critMult
        tsBoltWhitePaint.alpha = (boltAlpha * 255).toInt().coerceIn(0, 255)

        canvas.drawPath(tsPath, tsOuterAuraPaint)
        canvas.drawPath(tsPath, tsBoltSheathPaint)
        canvas.drawPath(tsPath, tsBoltGoldPaint)
        canvas.drawPath(tsPath, tsBoltWhitePaint)

        // 3. Sekundárne sprievodné vlákno ovíjajúce hlavný stĺp
        val secPts = strike.secondaryBoltPoints
        if (secPts.size >= 2) {
            val secTotal = secPts.size - 1
            val secFull = (descentFrac * secTotal).toInt().coerceIn(0, secTotal)
            if (secFull >= 1) {
                tsPath.reset()
                tsPath.moveTo(secPts[0].first, secPts[0].second)
                for (i in 1..secFull) {
                    tsPath.lineTo(secPts[i].first, secPts[i].second)
                }
                tsBoltSheathPaint.strokeWidth = 4.2f * scale
                tsBoltSheathPaint.alpha = (boltAlpha * 145).toInt().coerceIn(0, 255)
                tsBoltWhitePaint.strokeWidth = 1.6f * scale
                tsBoltWhitePaint.alpha = (boltAlpha * 185).toInt().coerceIn(0, 255)
                canvas.drawPath(tsPath, tsBoltSheathPaint)
                canvas.drawPath(tsPath, tsBoltWhitePaint)
            }
        }

        // 4. Bočné atmosférické vetvy smerujúce šikmo nadol
        tsBoltSheathPaint.strokeWidth = 5.5f * scale
        tsBoltSheathPaint.alpha = (boltAlpha * 155).toInt().coerceIn(0, 255)
        tsBoltGoldPaint.strokeWidth = 2.6f * scale
        tsBoltGoldPaint.alpha = (boltAlpha * 200).toInt().coerceIn(0, 255)
        tsBoltWhitePaint.strokeWidth = 1.2f * scale
        tsBoltWhitePaint.alpha = (boltAlpha * 225).toInt().coerceIn(0, 255)

        for (branch in strike.branchSegments) {
            if (branch.third <= fullSegs) {
                val p1 = branch.first
                val p2 = branch.second
                canvas.drawLine(p1.first, p1.second, p2.first, p2.second, tsBoltSheathPaint)
                canvas.drawLine(p1.first, p1.second, p2.first, p2.second, tsBoltGoldPaint)
                canvas.drawLine(p1.first, p1.second, p2.first, p2.second, tsBoltWhitePaint)
            }
        }
    }

    private fun renderPauseModal(canvas: Canvas, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val cardWidth = 600f * scale
        val cardHeight = 440f * scale
        val cardLeft = (screenWidth - cardWidth) / 2f
        val cardTop = (screenHeight - cardHeight) / 2f

        val cardRect = RectF(cardLeft, cardTop, cardLeft + cardWidth, cardTop + cardHeight)
        canvas.drawRoundRect(cardRect, 24f * scale, 24f * scale, hudBgPaint)

        val titlePaint = Paint(pauseTitlePaint).apply { textSize = 54f * scale }
        val subTitlePaint = Paint(textPaint).apply { textSize = 28f * scale }

        canvas.drawText(LanguageManager.getString(StringKey.PAUSE_TITLE), screenWidth / 2f, cardTop + (75f * scale), titlePaint)
        canvas.drawText(LanguageManager.getString(StringKey.PAUSE_SUBTITLE), screenWidth / 2f, cardTop + (130f * scale), subTitlePaint)

        val btnTextPaint = Paint(retryBtnTextPaint).apply { textSize = 36f * scale }

        // 1. POKRAČOVAŤ (RESUME)
        val resumeRect = getPauseResumeBtnRect(screenWidth, screenHeight)
        canvas.drawRoundRect(resumeRect, 18f * scale, 18f * scale, retryBtnPaint)
        canvas.drawText(LanguageManager.getString(StringKey.RESUME_BUTTON), resumeRect.centerX(), resumeRect.centerY() + (12f * scale), btnTextPaint)

        // 2. REŠTART (RESTART) -> Vyhodí potvrdzovací modal na reštart
        val restartRect = getPauseRestartBtnRect(screenWidth, screenHeight)
        val restartBgPaint = Paint().apply { color = Color.parseColor("#C62828"); style = Paint.Style.FILL }
        canvas.drawRoundRect(restartRect, 18f * scale, 18f * scale, restartBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.RESTART_BUTTON), restartRect.centerX(), restartRect.centerY() + (12f * scale), btnTextPaint)

        // 3. UKONČIŤ HRU / HLAVNÉ MENU -> Vyhodí potvrdzovací modal na návrat do menu
        val exitRect = getPauseExitBtnRect(screenWidth, screenHeight)
        val exitBgPaint = Paint().apply { color = Color.parseColor("#37474F"); style = Paint.Style.FILL }
        canvas.drawRoundRect(exitRect, 18f * scale, 18f * scale, exitBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.EXIT_GAME_BUTTON), exitRect.centerX(), exitRect.centerY() + (12f * scale), btnTextPaint)
    }

    private fun renderGameOverModal(canvas: Canvas, gameState: GameState, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val cardWidth = 640f * scale
        val cardHeight = 440f * scale
        val cardLeft = (screenWidth - cardWidth) / 2f
        val cardTop = (screenHeight - cardHeight) / 2f

        val cardRect = RectF(cardLeft, cardTop, cardLeft + cardWidth, cardTop + cardHeight)
        canvas.drawRoundRect(cardRect, 24f * scale, 24f * scale, hudBgPaint)

        val seconds = gameState.survivalTimeSeconds.toInt()
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        val timeString = String.format(Locale.getDefault(), "%02d:%02d", minutes, remainingSeconds)

        val titlePaint = Paint(gameOverTitlePaint).apply { textSize = 54f * scale }
        val subTitlePaint = Paint(textPaint).apply { textSize = 32f * scale }

        canvas.drawText("PADOL SI V BOJI", screenWidth / 2f, cardTop + (85f * scale), titlePaint)

        val subText = "Prežil si: $timeString"
        canvas.drawText(subText, screenWidth / 2f, cardTop + (165f * scale), subTitlePaint)

        val btnRect = getGameOverRetryBtnRect(screenWidth, screenHeight)
        val btnTextPaint = Paint(retryBtnTextPaint).apply { textSize = 36f * scale }

        canvas.drawRoundRect(btnRect, 18f * scale, 18f * scale, retryBtnPaint)
        canvas.drawText("ZNOVA HRAŤ", screenWidth / 2f, btnRect.centerY() + (12f * scale), btnTextPaint)
    }

    /**
     * Vykreslí postavu hráča ako detailného vikingského lukostrelca s plynulou animáciou behu a dýchania.
     * Pôvodný pixel-art dizajn bol archivovaný v LegacyVikingHeroArchive.
     */
    private fun drawVikingArcher(canvas: Canvas, player: Player, spriteSize: Float) {
        val u = spriteSize / 100f
        val p = player.animTime
        val moving = player.isMoving
        val strideSin = sin(p.toDouble()).toFloat()
        val strideCos = cos(p.toDouble()).toFloat()

        // Pri behu postava dvakrát za cyklus jemne odpruží a nakloní sa dopredu; pri státí pokojne dýcha
        val bodyBobY = if (moving) -abs(strideSin) * 4.4f * u else strideSin * 1.35f * u
        val bodyLeanDeg = if (moving) 7.5f + strideCos * 2.2f else strideSin * 0.8f
        val cloakFlutter = sin((p - 0.9f).toDouble()).toFloat() * (if (moving) 6.5f else 2.2f) * u
        val bowSwayY = sin((p - 0.5f).toDouble()).toFloat() * (if (moving) 2.2f else 1.1f) * u

        archerOutlinePaint.strokeWidth = 1.6f * u
        archerCloakTrimPaint.strokeWidth = 1.7f * u

        canvas.save()
        canvas.translate(player.x, player.y)
        if (!player.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        // 0. Tieň na zemi + jemný prach za čižmami pri behu
        val shadowScale = if (moving) 1f - 0.08f * abs(strideSin) else 1f
        archerShadowRect.set(
            -25f * u * shadowScale,
            39.5f * u,
            25f * u * shadowScale,
            47.5f * u
        )
        canvas.drawOval(archerShadowRect, wolfShadowPaint)

        if (moving) {
            val dustPhase = ((p / 3.1415927f) % 1f + 1f) % 1f
            wolfDustPaint.alpha = ((1f - dustPhase) * 90f).toInt().coerceIn(0, 90)
            canvas.drawCircle(
                (-16f - dustPhase * 18f) * u,
                (42f - dustPhase * 4.5f) * u,
                (2.2f + dustPhase * 2.8f) * u,
                wolfDustPaint
            )
        }

        // --- TELO, PLÁŠŤ, KONČATINY A LUK ---
        canvas.save()
        canvas.translate(0f, bodyBobY)

        // 1. Vlajúci karmínový vikingský plášť (za postavou)
        val cloakTrailX = if (moving) -39f * u else -26f * u
        val cloakBottomY = if (moving) 27f * u else 33f * u
        archerPath.reset()
        archerPath.moveTo(-7f * u, -17f * u)
        archerPath.quadTo(-20f * u, -6f * u + cloakFlutter * 0.35f, cloakTrailX, cloakBottomY + cloakFlutter * 0.7f)
        archerPath.quadTo(-22f * u, cloakBottomY + 6.5f * u + cloakFlutter * 0.4f, -4f * u, 25f * u)
        archerPath.lineTo(-2f * u, -12f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerCloakPaint)

        // Vnútorný tieň plášťa
        archerAccentPath.reset()
        archerAccentPath.moveTo(-5f * u, -12f * u)
        archerAccentPath.quadTo(-16f * u, 5f * u + cloakFlutter * 0.25f, cloakTrailX + 7f * u, cloakBottomY + 2f * u + cloakFlutter * 0.55f)
        archerAccentPath.quadTo(-17f * u, cloakBottomY + 5f * u + cloakFlutter * 0.35f, -4f * u, 25f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerCloakShadowPaint)

        // Zlatý lem spodného okraja plášťa
        archerAccentPath.reset()
        archerAccentPath.moveTo(cloakTrailX + 1.5f * u, cloakBottomY + cloakFlutter * 0.7f)
        archerAccentPath.quadTo(-22f * u, cloakBottomY + 5.5f * u + cloakFlutter * 0.4f, -5.5f * u, 24.5f * u)
        canvas.drawPath(archerAccentPath, archerCloakTrimPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)

        // 2. Kožený tulec na chrbte so šípmi s karmínovými letkami
        canvas.save()
        canvas.rotate(bodyLeanDeg * 0.85f)
        // Šípy trčiace z tulca nad zadným ramenom
        val quiverArrowShaftPaint = arrowShaftPaint.apply { strokeWidth = 2.1f * u }
        for (i in 0..2) {
            val ox = (-15.5f - i * 3.2f) * u
            val oy = (-26.5f + i * 2.0f) * u
            canvas.drawLine(ox, oy, ox + 7.5f * u, oy + 12f * u, quiverArrowShaftPaint)
            // Karmínová letka so slonovinovou špičkou
            archerAccentPath.reset()
            archerAccentPath.moveTo(ox - 1.2f * u, oy - 2.2f * u)
            archerAccentPath.lineTo(ox + 3.4f * u, oy - 3.6f * u)
            archerAccentPath.lineTo(ox + 3.8f * u, oy + 2.8f * u)
            archerAccentPath.lineTo(ox - 2.6f * u, oy + 2.4f * u)
            archerAccentPath.close()
            canvas.drawPath(archerAccentPath, arrowFletchingPaint)
            canvas.drawCircle(ox + 0.5f * u, oy - 1.5f * u, 1.2f * u, arrowFletchingTipPaint)
        }
        // Telo koženého tulca
        archerPath.reset()
        archerPath.moveTo(-18.5f * u, -17.5f * u)
        archerPath.lineTo(-9.5f * u, -21.5f * u)
        archerPath.lineTo(-4.0f * u, 2.5f * u)
        archerPath.lineTo(-12.5f * u, 4.5f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerLeatherPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)
        canvas.restore()

        // 3. Animované nohy v kožených vikingských čižmách s kožušinovým lemom
        // Vzdialenejšia noha
        drawArcherLeg(
            canvas = canvas,
            u = u,
            hipX = 4.5f * u,
            hipY = 15.5f * u,
            phase = p + 3.1415927f,
            moving = moving,
            idleOffset = 0.28f,
            trouserPaint = archerTunicDarkPaint,
            bootPaint = archerLeatherDarkPaint
        )
        // Bližšia noha
        drawArcherLeg(
            canvas = canvas,
            u = u,
            hipX = -4.5f * u,
            hipY = 15.5f * u,
            phase = p,
            moving = moving,
            idleOffset = -0.26f,
            trouserPaint = archerTunicPaint,
            bootPaint = archerLeatherPaint
        )

        // --- HORNÁ ČASŤ TELA (s náklonom pri behu) ---
        canvas.save()
        canvas.rotate(bodyLeanDeg)

        // 4. Zadná (napínacia) ruka smerujúca k tetive
        val drawHandX = (13.5f - (if (moving) strideSin * 2.5f else 0f)) * u
        val drawHandY = (-1.5f + bowSwayY * 0.6f) * u
        archerPath.reset()
        archerPath.moveTo(4f * u, -11f * u)
        archerPath.lineTo(10f * u, -10f * u)
        archerPath.lineTo(drawHandX + 2.5f * u, drawHandY + 2.5f * u)
        archerPath.lineTo(drawHandX - 2.5f * u, drawHandY - 2.5f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerTunicDarkPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)
        canvas.drawCircle(drawHandX, drawHandY, 3.6f * u, archerLeatherDarkPaint)

        // 5. Trup – severská tunika, kožený popruh tulca a opasok so zlatou prackou
        archerPath.reset()
        archerPath.moveTo(-12.5f * u, -15.5f * u)
        archerPath.lineTo(12.0f * u, -15.5f * u)
        archerPath.lineTo(13.5f * u, 13.5f * u)
        archerPath.lineTo(15.5f * u, 22.0f * u)
        archerPath.quadTo(0f, 25.0f * u, -15.5f * u, 21.5f * u)
        archerPath.lineTo(-12.5f * u, 13.5f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerTunicPaint)

        // Predný svetlejší panel tuniky
        archerAccentPath.reset()
        archerAccentPath.moveTo(-2f * u, -15.0f * u)
        archerAccentPath.lineTo(11.5f * u, -15.0f * u)
        archerAccentPath.lineTo(12.8f * u, 13.0f * u)
        archerAccentPath.lineTo(-1f * u, 13.0f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerTunicLightPaint)

        // Diagonálny kožený popruh tulca cez hruď
        archerLeatherStrapPaint.strokeWidth = 4.4f * u
        canvas.drawLine(-10.5f * u, -13.5f * u, 11.0f * u, 10.5f * u, archerLeatherStrapPaint)

        // Kožený opasok + zlatá vikingská pracka
        archerAccentPath.reset()
        archerAccentPath.addRect(-13.2f * u, 9.2f * u, 13.6f * u, 14.5f * u, Path.Direction.CW)
        canvas.drawPath(archerAccentPath, archerLeatherDarkPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)

        archerAccentPath.reset()
        archerTempRect.set(-1.5f * u, 8.6f * u, 7.5f * u, 15.1f * u)
        archerAccentPath.addRoundRect(archerTempRect, 1.5f * u, 1.5f * u, Path.Direction.CW)
        canvas.drawPath(archerAccentPath, archerGoldPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)

        // Obrys trupu
        canvas.drawPath(archerPath, archerOutlinePaint)

        // 6. Vlčí kožušinový golier cez ramená (typický pre severského lovca)
        archerPath.reset()
        archerPath.moveTo(-16.5f * u, -11.5f * u)
        archerPath.quadTo(-14.5f * u, -19.5f * u, -4f * u, -18.5f * u)
        archerPath.lineTo(10.5f * u, -18.0f * u)
        archerPath.quadTo(17.5f * u, -15.5f * u, 15.5f * u, -8.5f * u)
        archerPath.lineTo(10.5f * u, -11.0f * u)
        archerPath.lineTo(6.5f * u, -6.2f * u)
        archerPath.lineTo(1.5f * u, -9.8f * u)
        archerPath.lineTo(-4.5f * u, -5.8f * u)
        archerPath.lineTo(-9.5f * u, -10.0f * u)
        archerPath.lineTo(-14.0f * u, -6.8f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerFurPaint)

        // Tieňovanie kožušiny
        archerAccentPath.reset()
        archerAccentPath.moveTo(-15.5f * u, -11.0f * u)
        archerAccentPath.lineTo(-9.5f * u, -10.0f * u)
        archerAccentPath.lineTo(-4.5f * u, -5.8f * u)
        archerAccentPath.lineTo(1.5f * u, -9.8f * u)
        archerAccentPath.lineTo(6.5f * u, -6.2f * u)
        archerAccentPath.lineTo(14.5f * u, -9.5f * u)
        archerAccentPath.lineTo(11.0f * u, -13.0f * u)
        archerAccentPath.lineTo(-11.0f * u, -13.5f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerFurShadowPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)

        // 7. Hlava – vikingská prilba (Spangenhelm s nánosníkom), tvár a medeno-zlatá brada
        canvas.save()
        canvas.translate(1.0f * u, -27.5f * u + (if (moving) strideCos * 1.0f * u else 0f))

        // Tvár
        canvas.drawCircle(1.5f * u, 2.0f * u, 10.2f * u, archerSkinPaint)
        // Jemný tieň líca
        archerAccentPath.reset()
        archerTempRect.set(-8.5f * u, -8.0f * u, 11.5f * u, 12.0f * u)
        archerAccentPath.addArc(archerTempRect, 120f, 100f)
        canvas.drawPath(archerAccentPath, archerSkinShadowPaint)
        canvas.drawCircle(1.5f * u, 2.0f * u, 10.2f * u, archerOutlinePaint)

        // Sústreďujúce sa oko lukostrelca smerujúce vpred
        canvas.drawCircle(6.2f * u, 1.2f * u, 2.2f * u, arrowFletchingTipPaint)
        canvas.drawCircle(6.8f * u, 1.2f * u, 1.25f * u, archerEyePaint)
        canvas.drawCircle(7.0f * u, 1.2f * u, 0.55f * u, wolfNosePaint)
        // Prísne obočie
        canvas.drawLine(3.6f * u, -1.5f * u, 9.2f * u, -0.5f * u, archerOutlinePaint)

        // Hustá zapletaná medená vikingská brada a fúzy
        val beardBob = if (moving) strideSin * 1.2f * u else 0f
        archerPath.reset()
        archerPath.moveTo(-6.5f * u, 4.5f * u)
        archerPath.lineTo(10.8f * u, 5.2f * u)
        archerPath.quadTo(12.5f * u, 11.5f * u, 7.0f * u, 16.5f * u + beardBob)
        archerPath.lineTo(3.5f * u, 19.5f * u + beardBob)
        archerPath.lineTo(0.2f * u, 16.0f * u + beardBob)
        archerPath.lineTo(-4.0f * u, 17.8f * u + beardBob)
        archerPath.quadTo(-9.0f * u, 12.0f * u, -6.5f * u, 4.5f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerBeardPaint)

        // Svetlé pramene brady
        archerAccentPath.reset()
        archerAccentPath.moveTo(1.0f * u, 6.2f * u)
        archerAccentPath.lineTo(8.5f * u, 6.5f * u)
        archerAccentPath.lineTo(5.2f * u, 15.5f * u + beardBob)
        archerAccentPath.lineTo(2.0f * u, 14.0f * u + beardBob)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerBeardHighlightPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)

        // Oceľová vikingská prilba (Spangenhelm) s bronzovým lemom a nánosníkom
        archerPath.reset()
        archerPath.moveTo(-10.5f * u, -1.5f * u)
        archerPath.cubicTo(-10.5f * u, -14.5f * u, 11.5f * u, -14.5f * u, 12.5f * u, -1.5f * u)
        archerPath.quadTo(1.5f * u, -4.5f * u, -10.5f * u, -1.5f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerSteelPaint)

        // Lesklý odlesk kupoly prilby
        archerAccentPath.reset()
        archerAccentPath.moveTo(-3.5f * u, -11.5f * u)
        archerAccentPath.quadTo(4.5f * u, -12.0f * u, 8.2f * u, -4.2f * u)
        archerAccentPath.quadTo(2.0f * u, -5.5f * u, -3.5f * u, -11.5f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerSteelHighlightPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)

        // Malý špicatý hrebeň / krídelko na boku prilby
        archerAccentPath.reset()
        archerAccentPath.moveTo(-8.0f * u, -5.0f * u)
        archerAccentPath.quadTo(-15.5f * u, -12.0f * u, -11.5f * u, -18.5f * u)
        archerAccentPath.quadTo(-9.0f * u, -12.0f * u, -4.0f * u, -9.0f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerSteelHighlightPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)

        // Bronzový lem čela a stredový nánosník (nasal guard)
        archerAccentPath.reset()
        archerAccentPath.moveTo(-10.8f * u, -3.8f * u)
        archerAccentPath.quadTo(1.5f * u, -6.2f * u, 12.8f * u, -3.5f * u)
        archerAccentPath.lineTo(12.4f * u, -0.8f * u)
        archerAccentPath.quadTo(1.5f * u, -3.4f * u, -10.4f * u, -0.8f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerGoldPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)

        // Nánosník prilby
        archerAccentPath.reset()
        archerTempRect.set(8.6f * u, -4.0f * u, 11.4f * u, 4.5f * u)
        archerAccentPath.addRoundRect(archerTempRect, 1.0f * u, 1.0f * u, Path.Direction.CW)
        canvas.drawPath(archerAccentPath, archerGoldPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)

        canvas.restore() // koniec hlavy

        // 8. Predná ruka s koženým chráničom predlaktia a veľký vikingský reflexný luk so šípom
        val bowX = 24.5f * u
        val bowY = -3.0f * u + bowSwayY

        // Predná ruka siahajúca k rukoväti luku
        archerPath.reset()
        archerPath.moveTo(-7.5f * u, -10.5f * u)
        archerPath.lineTo(-1.0f * u, -12.5f * u)
        archerPath.lineTo(bowX - 1.5f * u, bowY - 2.6f * u)
        archerPath.lineTo(bowX - 1.5f * u, bowY + 3.0f * u)
        archerPath.lineTo(-4.0f * u, -3.0f * u)
        archerPath.close()
        canvas.drawPath(archerPath, archerTunicPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)

        // Kožený chránič predlaktia (bracer) so zlatými pásikmi
        archerAccentPath.reset()
        archerAccentPath.moveTo(6.5f * u, -8.5f * u)
        archerAccentPath.lineTo(bowX - 2.5f * u, bowY - 2.6f * u)
        archerAccentPath.lineTo(bowX - 2.5f * u, bowY + 2.8f * u)
        archerAccentPath.lineTo(6.5f * u, -2.2f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, archerLeatherPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)

        // Vikingský reflexný luk (Recurve War-Bow)
        val topTipX = bowX - 6.5f * u
        val topTipY = bowY - 26.5f * u
        val botTipX = bowX - 6.5f * u
        val botTipY = bowY + 26.5f * u
        val stringPullX = drawHandX - 1.5f * u
        val stringPullY = bowY + 1.0f * u

        // Napnutá tetiva (mierne pritiahnutá k zadnej ruke)
        archerBowStringPaint.strokeWidth = 1.4f * u
        canvas.drawLine(topTipX, topTipY, stringPullX, stringPullY, archerBowStringPaint)
        canvas.drawLine(stringPullX, stringPullY, botTipX, botTipY, archerBowStringPaint)

        // Telo tisového luku (vonkajší tmavý obrys + drevo + svetlá hrana)
        archerBowPath.reset()
        archerBowPath.moveTo(topTipX, topTipY)
        archerBowPath.cubicTo(bowX + 4.5f * u, bowY - 19f * u, bowX + 3.5f * u, bowY - 7f * u, bowX, bowY)
        archerBowPath.cubicTo(bowX + 3.5f * u, bowY + 7f * u, bowX + 4.5f * u, bowY + 19f * u, botTipX, botTipY)

        archerOutlinePaint.strokeWidth = 6.2f * u
        canvas.drawPath(archerBowPath, archerOutlinePaint)
        archerBowWoodPaint.strokeWidth = 4.0f * u
        canvas.drawPath(archerBowPath, archerBowWoodPaint)
        archerBowHighlightPaint.strokeWidth = 1.4f * u
        canvas.drawPath(archerBowPath, archerBowHighlightPaint)
        archerOutlinePaint.strokeWidth = 1.6f * u

        // Rohovinové končeky luku (horn nocks)
        canvas.drawCircle(topTipX, topTipY, 2.0f * u, arrowFletchingTipPaint)
        canvas.drawCircle(botTipX, botTipY, 2.0f * u, arrowFletchingTipPaint)

        // Založený pripravený šíp na tetive (v zhode s dizajnom letiaceho šípu)
        arrowShaftPaint.strokeWidth = 2.4f * u
        canvas.drawLine(stringPullX, stringPullY, bowX + 14.5f * u, bowY + 0.5f * u, arrowShaftPaint)

        // Malá karmínová letka na konci založeného šípu
        archerAccentPath.reset()
        archerAccentPath.moveTo(stringPullX + 5.0f * u, stringPullY)
        archerAccentPath.lineTo(stringPullX - 1.5f * u, stringPullY - 3.6f * u)
        archerAccentPath.lineTo(stringPullX - 3.0f * u, stringPullY)
        archerAccentPath.lineTo(stringPullX - 1.5f * u, stringPullY + 3.6f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, arrowFletchingPaint)

        // Oceľový hrot založeného šípu
        archerAccentPath.reset()
        archerAccentPath.moveTo(bowX + 20.5f * u, bowY + 0.5f * u)
        archerAccentPath.lineTo(bowX + 12.0f * u, bowY - 3.6f * u)
        archerAccentPath.lineTo(bowX + 13.8f * u, bowY + 0.5f * u)
        archerAccentPath.lineTo(bowX + 12.0f * u, bowY + 4.6f * u)
        archerAccentPath.close()
        canvas.drawPath(archerAccentPath, arrowTipLightPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)

        // Ruka pevne zvierajúca rukoväť luku
        canvas.drawCircle(bowX - 0.5f * u, bowY + 0.5f * u, 3.8f * u, archerLeatherDarkPaint)
        canvas.drawCircle(bowX - 0.5f * u, bowY + 0.5f * u, 3.8f * u, archerOutlinePaint)

        canvas.restore() // koniec hornej časti tela
        canvas.restore() // koniec bodyBobY
        canvas.restore() // koniec transformácie hráča
    }

    /**
     * Vykreslí animovanú nohu vikingského lukostrelca (stehno -> koleno -> čižma s kožušinovým lemom).
     */
    private fun drawArcherLeg(
        canvas: Canvas,
        u: Float,
        hipX: Float,
        hipY: Float,
        phase: Float,
        moving: Boolean,
        idleOffset: Float,
        trouserPaint: Paint,
        bootPaint: Paint
    ) {
        val swing = if (moving) sin(phase.toDouble()).toFloat() else idleOffset
        val lift = if (moving) maxOf(0f, cos(phase.toDouble()).toFloat()) else 0f

        val kneeX = hipX + swing * 9.5f * u + (if (moving) 2.5f * u else 0f)
        val kneeY = hipY + 11.5f * u - lift * 4.0f * u
        val footX = hipX + swing * 15.5f * u - lift * 3.5f * u
        val footY = hipY + 24.5f * u - lift * 7.5f * u

        // Nohavica (bedro -> koleno)
        archerPath.reset()
        archerPath.moveTo(hipX - 4.8f * u, hipY - 1.5f * u)
        archerPath.lineTo(hipX + 4.8f * u, hipY - 1.5f * u)
        archerPath.lineTo(kneeX + 4.0f * u, kneeY + 1.0f * u)
        archerPath.lineTo(kneeX - 4.0f * u, kneeY + 1.0f * u)
        archerPath.close()
        canvas.drawPath(archerPath, trouserPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)

        // Kožená čižma (koleno -> chodidlo)
        archerPath.reset()
        archerPath.moveTo(kneeX - 3.6f * u, kneeY)
        archerPath.lineTo(kneeX + 3.6f * u, kneeY)
        archerPath.lineTo(footX + 3.5f * u, footY - 1.2f * u)
        archerPath.lineTo(footX + 7.2f * u, footY + 2.2f * u)
        archerPath.quadTo(footX + 2.0f * u, footY + 4.2f * u, footX - 4.2f * u, footY + 2.8f * u)
        archerPath.close()
        canvas.drawPath(archerPath, bootPaint)
        canvas.drawPath(archerPath, archerOutlinePaint)

        // Kožušinový lem na vrchu čižmy
        archerAccentPath.reset()
        archerTempRect.set(kneeX - 4.2f * u, kneeY - 1.8f * u, kneeX + 4.2f * u, kneeY + 2.6f * u)
        archerAccentPath.addRoundRect(archerTempRect, 1.6f * u, 1.6f * u, Path.Direction.CW)
        canvas.drawPath(archerAccentPath, archerFurPaint)
        canvas.drawPath(archerAccentPath, archerOutlinePaint)
    }

    private fun renderLevelUpModal(canvas: Canvas, gameState: GameState, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val titleY = (screenHeight / 2f) - (280f * scale)

        val titleTextPaint = Paint(gameOverTitlePaint).apply { textSize = 54f * scale; color = Color.parseColor("#FFD700") }
        val subTitleTextPaint = Paint(textPaint).apply { textSize = 32f * scale }

        canvas.drawText(LanguageManager.getString(StringKey.LEVEL_UP_TITLE), screenWidth / 2f, titleY, titleTextPaint)
        canvas.drawText(LanguageManager.getString(StringKey.LEVEL_UP_SUBTITLE), screenWidth / 2f, titleY + (50f * scale), subTitleTextPaint)

        val cardBgPaint = Paint().apply { color = Color.parseColor("#EE1A2232"); style = Paint.Style.FILL }
        val cardBorderPaint = Paint().apply { style = Paint.Style.STROKE; isAntiAlias = true }
        val cardBadgeTextPaint = Paint().apply { isFakeBoldText = true; isAntiAlias = true }
        val cardTitlePaint = Paint().apply { isFakeBoldText = true; isAntiAlias = true }
        val cardDescPaint = Paint(textPaint).apply { color = Color.parseColor("#E0E6ED") }
        val dividerPaint = Paint().apply { strokeWidth = 2f * scale; style = Paint.Style.STROKE; isAntiAlias = true }

        for (i in gameState.currentUpgradeOptions.indices) {
            val option = gameState.currentUpgradeOptions[i]
            val cardRect = getLevelUpCardRect(i, screenWidth, screenHeight)

            canvas.drawRoundRect(cardRect, 20f * scale, 20f * scale, cardBgPaint)

            val isHeal = option.type == com.example.tosurvivevalhalla.upgrades.UpgradeType.HEAL_FALLBACK
            val mainColor = if (isHeal) Color.parseColor("#4CAF50") else Color.parseColor("#FFD700")
            val titleColor = if (isHeal) Color.parseColor("#81C784") else Color.parseColor("#00E5FF")

            val currentBorderPaint = Paint(cardBorderPaint).apply {
                color = mainColor
                strokeWidth = 4f * scale
            }
            canvas.drawRoundRect(cardRect, 20f * scale, 20f * scale, currentBorderPaint)

            val badgePaint = Paint(cardBadgeTextPaint).apply {
                color = mainColor
                textSize = 22f * scale
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(option.levelBadge, cardRect.centerX(), cardRect.top + (38f * scale), badgePaint)

            val titlePaint = Paint(cardTitlePaint).apply {
                color = titleColor
                textSize = 28f * scale
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(option.title, cardRect.centerX(), cardRect.top + (76f * scale), titlePaint)

            val iconSize = 80f * scale
            val iconLeft = cardRect.centerX() - (iconSize / 2f)
            val iconTop = cardRect.top + (90f * scale)
            val iconRect = RectF(iconLeft, iconTop, iconLeft + iconSize, iconTop + iconSize)

            drawUpgradeIcon(canvas, option.type, iconRect)

            dividerPaint.color = if (isHeal) Color.parseColor("#444CAF50") else Color.parseColor("#44FFD700")
            canvas.drawLine(cardRect.left + (16f * scale), cardRect.top + (185f * scale), cardRect.right - (16f * scale), cardRect.top + (185f * scale), dividerPaint)

            val descPaint = Paint(cardDescPaint).apply {
                textSize = 22f * scale
                textAlign = Paint.Align.CENTER
            }

            val padding = 16f * scale
            val maxTextWidth = cardRect.width() - (padding * 2)
            val startTextY = cardRect.top + (220f * scale)
            val lineHeight = 30f * scale

            drawTextMultiline(canvas, option.description, cardRect.centerX(), startTextY, maxTextWidth, lineHeight, descPaint)
        }
    }

    private fun renderRestartConfirmModal(canvas: Canvas, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val cardWidth = 640f * scale
        val cardHeight = 420f * scale
        val cardLeft = (screenWidth - cardWidth) / 2f
        val cardTop = (screenHeight - cardHeight) / 2f

        val cardRect = RectF(cardLeft, cardTop, cardLeft + cardWidth, cardTop + cardHeight)
        canvas.drawRoundRect(cardRect, 24f * scale, 24f * scale, hudBgPaint)

        val titlePaint = Paint(gameOverTitlePaint).apply { textSize = 48f * scale; color = Color.parseColor("#FFD700") }
        val subTitlePaint = Paint(textPaint).apply { textSize = 30f * scale }

        canvas.drawText(LanguageManager.getString(StringKey.RESTART_CONFIRM_TITLE), screenWidth / 2f, cardTop + (80f * scale), titlePaint)

        val padding = 20f * scale
        val startY = cardTop + (155f * scale)
        drawTextMultiline(canvas, LanguageManager.getString(StringKey.RESTART_CONFIRM_SUBTITLE), screenWidth / 2f, startY, cardWidth - (padding * 2), 34f * scale, subTitlePaint)

        val btnTextPaint = Paint(retryBtnTextPaint).apply { textSize = 34f * scale }

        // 1. ÁNO (YES) -> Reštartovať hru
        val yesRect = getRestartConfirmYesBtnRect(screenWidth, screenHeight)
        val yesBgPaint = Paint().apply { color = Color.parseColor("#C62828"); style = Paint.Style.FILL }
        canvas.drawRoundRect(yesRect, 18f * scale, 18f * scale, yesBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.YES_BUTTON), yesRect.centerX(), yesRect.centerY() + (11f * scale), btnTextPaint)

        // 2. NIE (NO) -> Späť do pauzy
        val noRect = getRestartConfirmNoBtnRect(screenWidth, screenHeight)
        val noBgPaint = Paint().apply { color = Color.parseColor("#455A64"); style = Paint.Style.FILL }
        canvas.drawRoundRect(noRect, 18f * scale, 18f * scale, noBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.NO_BUTTON), noRect.centerX(), noRect.centerY() + (11f * scale), btnTextPaint)
    }

    private fun renderMainMenuConfirmModal(canvas: Canvas, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val cardWidth = 640f * scale
        val cardHeight = 420f * scale
        val cardLeft = (screenWidth - cardWidth) / 2f
        val cardTop = (screenHeight - cardHeight) / 2f

        val cardRect = RectF(cardLeft, cardTop, cardLeft + cardWidth, cardTop + cardHeight)
        canvas.drawRoundRect(cardRect, 24f * scale, 24f * scale, hudBgPaint)

        val titlePaint = Paint(gameOverTitlePaint).apply { textSize = 48f * scale; color = Color.parseColor("#FFD700") }
        val subTitlePaint = Paint(textPaint).apply { textSize = 30f * scale }

        canvas.drawText(LanguageManager.getString(StringKey.MAIN_MENU_CONFIRM_TITLE), screenWidth / 2f, cardTop + (80f * scale), titlePaint)

        val padding = 20f * scale
        val startY = cardTop + (155f * scale)
        drawTextMultiline(canvas, LanguageManager.getString(StringKey.MAIN_MENU_CONFIRM_SUBTITLE), screenWidth / 2f, startY, cardWidth - (padding * 2), 34f * scale, subTitlePaint)

        val btnTextPaint = Paint(retryBtnTextPaint).apply { textSize = 34f * scale }

        // 1. ÁNO (YES) -> Návrat do hlavného menu
        val yesRect = getMainMenuConfirmYesBtnRect(screenWidth, screenHeight)
        val yesBgPaint = Paint().apply { color = Color.parseColor("#C62828"); style = Paint.Style.FILL }
        canvas.drawRoundRect(yesRect, 18f * scale, 18f * scale, yesBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.YES_BUTTON), yesRect.centerX(), yesRect.centerY() + (11f * scale), btnTextPaint)

        // 2. NIE (NO) -> Späť do pauzy
        val noRect = getMainMenuConfirmNoBtnRect(screenWidth, screenHeight)
        val noBgPaint = Paint().apply { color = Color.parseColor("#455A64"); style = Paint.Style.FILL }
        canvas.drawRoundRect(noRect, 18f * scale, 18f * scale, noBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.NO_BUTTON), noRect.centerX(), noRect.centerY() + (11f * scale), btnTextPaint)
    }

    private fun drawHealthHeartIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width() * 0.45f

        val heartPaint = Paint().apply {
            color = Color.parseColor("#E53935")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val path = Path().apply {
            moveTo(cx, cy + size * 0.6f)
            cubicTo(cx - size * 1.1f, cy, cx - size * 0.9f, cy - size * 0.9f, cx, cy - size * 0.35f)
            cubicTo(cx + size * 0.9f, cy - size * 0.9f, cx + size * 1.1f, cy, cx, cy + size * 0.6f)
            close()
        }
        canvas.drawPath(path, heartPaint)
    }

    private fun drawUpgradeIcon(canvas: Canvas, type: UpgradeType, rect: RectF) {
        when (type) {
            UpgradeType.BOW_UPGRADE -> drawAnatomicalBowIcon(canvas, rect)
            UpgradeType.THROWING_AXE_UPGRADE -> drawRuneThrowingAxeIcon(canvas, rect)
            UpgradeType.SWORD_UPGRADE -> drawSwordIcon(canvas, rect)
            UpgradeType.FLAME_SPHERES_UPGRADE -> drawFlameSpheresIcon(canvas, rect)
            UpgradeType.MJOLNIR_UPGRADE -> drawDoubleHeadedMjolnirHammer(canvas, rect.centerX(), rect.centerY(), rect.width() * 0.75f)
            UpgradeType.FALLING_AXE_UPGRADE -> drawValkyrieLabrysIcon(canvas, rect)
            UpgradeType.FIREBALL_UPGRADE -> drawFireballIcon(canvas, rect)
            UpgradeType.CHAIN_LIGHTNING_UPGRADE -> drawChainLightningIcon(canvas, rect)
            UpgradeType.THUNDERSTRIKE_UPGRADE -> drawThunderstrikeIcon(canvas, rect)
            UpgradeType.HEAL_FALLBACK -> drawHealthHeartIcon(canvas, rect)
        }
    }

    private fun drawSwordIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width()

        canvas.save()
        canvas.rotate(-45f, cx, cy)

        val bladePaint = Paint().apply {
            color = Color.parseColor("#CFD8DC")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val bladeEdgePaint = Paint().apply {
            color = Color.parseColor("#ECEFF1")
            style = Paint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = true
        }
        val bladePath = Path().apply {
            moveTo(cx - size * 0.08f, cy + size * 0.1f)
            lineTo(cx - size * 0.08f, cy - size * 0.38f)
            lineTo(cx, cy - size * 0.48f)
            lineTo(cx + size * 0.08f, cy - size * 0.38f)
            lineTo(cx + size * 0.08f, cy + size * 0.1f)
            close()
        }
        canvas.drawPath(bladePath, bladePaint)
        canvas.drawPath(bladePath, bladeEdgePaint)

        val fullerPaint = Paint().apply {
            color = Color.parseColor("#90A4AE")
            strokeWidth = size * 0.04f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }
        canvas.drawLine(cx, cy + size * 0.08f, cx, cy - size * 0.35f, fullerPaint)

        val guardPaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val guardRect = RectF(cx - size * 0.25f, cy + size * 0.10f, cx + size * 0.25f, cy + size * 0.18f)
        canvas.drawRoundRect(guardRect, 4f, 4f, guardPaint)

        val gripPaint = Paint().apply {
            color = Color.parseColor("#5D3A1A")
            strokeWidth = size * 0.08f
            strokeCap = Paint.Cap.BUTT
            isAntiAlias = true
        }
        canvas.drawLine(cx, cy + size * 0.18f, cx, cy + size * 0.38f, gripPaint)

        val pommelPaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawCircle(cx, cy + size * 0.41f, size * 0.07f, pommelPaint)

        val arcPaint = Paint().apply {
            color = Color.parseColor("#00E5FF")
            style = Paint.Style.STROKE
            strokeWidth = 4f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }
        val arcRect = RectF(cx - size * 0.42f, cy - size * 0.42f, cx + size * 0.42f, cy + size * 0.42f)
        canvas.drawArc(arcRect, 200f, 100f, false, arcPaint)

        canvas.restore()
    }

    /**
     * Vykreslí dynamickú animáciu švihnutia mečom:
     * 1. Rýchly prechod čepele oblúkom podľa smeru švihu (zhora/zdola) s ease-out zrýchlením,
     * 2. Zužujúcu sa dvojvrstvovú energetickú stopu seku (srpok) za čepeľou + ostrý svetelný okraj,
     * 3. Samotný rotujúci vikingský meč, ktorý po dokončení švihu plynule zmizne.
     */
    private fun drawSwordSlashEffect(canvas: Canvas, slash: SwordSlashEffect, scale: Float) {
        val progress = (1f - (slash.lifetime / slash.maxLifetime)).coerceIn(0f, 1f)

        // Predná hrana (čepeľ) preletí oblúkom svižne počas prvých 68% animácie (cubic ease-out)
        val rawLead = (progress / 0.68f).coerceIn(0f, 1f)
        val invLead = 1f - rawLead
        val leadProgress = 1f - (invLead * invLead * invLead)

        // Zadný chvost stopy začína miznúť po 12% a dobieha prednú hranu
        val rawTail = ((progress - 0.12f) / 0.88f).coerceIn(0f, 1f)
        val tailProgress = rawTail * rawTail

        val halfArcRad = Math.toRadians((slash.arcAngle / 2f).toDouble()).toFloat()
        // Pri seku doprava (cos >= 0) ide smer zhora nadol v smere hodín; pri seku doľava (cos < 0) naopak
        val isClockwise = if (cos(slash.angle) >= 0f) slash.isSwingFromTop else !slash.isSwingFromTop
        val startAngleRad = if (isClockwise) slash.angle - halfArcRad else slash.angle + halfArcRad
        val endAngleRad = if (isClockwise) slash.angle + halfArcRad else slash.angle - halfArcRad
        val totalSweepRad = endAngleRad - startAngleRad

        val leadAngleRad = startAngleRad + totalSweepRad * leadProgress
        val tailAngleRad = startAngleRad + totalSweepRad * tailProgress
        val activeSweepRad = leadAngleRad - tailAngleRad

        val cx = slash.x
        val cy = slash.y
        val outerRadius = slash.radius

        // Plynulý nábeh a dohasínanie stopy seku
        val trailFadeIn = (progress / 0.08f).coerceIn(0f, 1f)
        val trailFadeOut = 1f - ((progress - 0.35f) / 0.65f).coerceIn(0f, 1f)
        val trailAlphaFactor = trailFadeIn * trailFadeOut

        if (abs(activeSweepRad) > 0.015f && trailAlphaFactor > 0.01f) {
            // 1. Vonkajšia širšia tyrkysová žiara seku (tapered crescent)
            val outerThickness = (outerRadius * 0.42f).coerceIn(44f * scale, 145f * scale)
            buildCrescentSlashPath(
                cx = cx,
                cy = cy,
                outerRadius = outerRadius,
                maxThickness = outerThickness,
                tailAngleRad = tailAngleRad,
                leadAngleRad = leadAngleRad,
                scale = scale
            )
            swordOuterGlowPaint.alpha = (115 * trailAlphaFactor).toInt().coerceIn(0, 255)
            canvas.drawPath(swordSlashPath, swordOuterGlowPaint)

            // 2. Vnútorné ostré jadro seku
            val innerThickness = (outerRadius * 0.25f).coerceIn(26f * scale, 90f * scale)
            buildCrescentSlashPath(
                cx = cx,
                cy = cy,
                outerRadius = outerRadius,
                maxThickness = innerThickness,
                tailAngleRad = tailAngleRad,
                leadAngleRad = leadAngleRad,
                scale = scale
            )
            swordInnerSlashPaint.alpha = (205 * trailAlphaFactor).toInt().coerceIn(0, 255)
            canvas.drawPath(swordSlashPath, swordInnerSlashPaint)

            // 3. Biely ostrý záblesk na vonkajšom okraji rezu (predných 65% stopy)
            val tailDeg = Math.toDegrees(tailAngleRad.toDouble()).toFloat()
            val activeSweepDeg = Math.toDegrees(activeSweepRad.toDouble()).toFloat()
            swordArcRect.set(cx - outerRadius, cy - outerRadius, cx + outerRadius, cy + outerRadius)
            swordEdgeGlintPaint.strokeWidth = 4.5f * scale
            swordEdgeGlintPaint.alpha = (240 * trailAlphaFactor).toInt().coerceIn(0, 255)
            canvas.drawArc(
                swordArcRect,
                tailDeg + activeSweepDeg * 0.35f,
                activeSweepDeg * 0.65f,
                false,
                swordEdgeGlintPaint
            )

            // 4. Vnútorná linka prúdenia vzduchu (motion blur)
            val streakRadius = (outerRadius - innerThickness * 0.65f).coerceAtLeast(24f * scale)
            swordArcRect.set(cx - streakRadius, cy - streakRadius, cx + streakRadius, cy + streakRadius)
            swordWindStreakPaint.strokeWidth = 2.5f * scale
            swordWindStreakPaint.alpha = (145 * trailAlphaFactor).toInt().coerceIn(0, 255)
            canvas.drawArc(
                swordArcRect,
                tailDeg + activeSweepDeg * 0.18f,
                activeSweepDeg * 0.72f,
                false,
                swordWindStreakPaint
            )
        }

        // 5. Samotný švihajúci meč pozdĺž prednej hrany seku
        val bladeFadeIn = (progress / 0.06f).coerceIn(0f, 1f)
        val bladeFadeOut = 1f - ((progress - 0.62f) / 0.38f).coerceIn(0f, 1f)
        val bladeAlpha = (255 * bladeFadeIn * bladeFadeOut).toInt().coerceIn(0, 255)
        if (bladeAlpha > 5) {
            val leadAngleDeg = Math.toDegrees(leadAngleRad.toDouble()).toFloat()
            drawSwingingSword(
                canvas = canvas,
                cx = cx,
                cy = cy,
                angleDeg = leadAngleDeg,
                radius = outerRadius,
                scale = scale,
                isClockwise = isClockwise,
                alpha = bladeAlpha
            )
        }
    }

    /**
     * Zostaví uzavretý tvar srpku (tapered crescent) zúžený do ostrej špičky na konci stopy
     * a najširší priamo za švihajúcou čepeľou meča.
     */
    private fun buildCrescentSlashPath(
        cx: Float,
        cy: Float,
        outerRadius: Float,
        maxThickness: Float,
        tailAngleRad: Float,
        leadAngleRad: Float,
        scale: Float,
        segments: Int = 18
    ) {
        swordSlashPath.reset()
        val sweepRad = leadAngleRad - tailAngleRad

        // Vonkajší oblúk od chvosta k čepeli
        for (i in 0..segments) {
            val u = i.toFloat() / segments
            val theta = tailAngleRad + sweepRad * u
            val ox = cx + cos(theta) * outerRadius
            val oy = cy + sin(theta) * outerRadius
            if (i == 0) swordSlashPath.moveTo(ox, oy) else swordSlashPath.lineTo(ox, oy)
        }

        // Vnútorný oblúk od čepele späť k ostrej špičke chvosta
        for (i in segments downTo 0) {
            val u = i.toFloat() / segments
            val theta = tailAngleRad + sweepRad * u
            val profile = u * (0.25f + 0.75f * u)
            val innerRadius = (outerRadius - maxThickness * profile).coerceAtLeast(16f * scale)
            val ix = cx + cos(theta) * innerRadius
            val iy = cy + sin(theta) * innerRadius
            swordSlashPath.lineTo(ix, iy)
        }

        swordSlashPath.close()
    }

    /**
     * Vykreslí samotný vikingský meč vysunutý od ruky hrdinu až po dosah seknutia (radius),
     * zladený farebne s ikonou meča (strieborná čepeľ s ostrou hranou, zlatá záštita a hlavica).
     */
    private fun drawSwingingSword(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        angleDeg: Float,
        radius: Float,
        scale: Float,
        isClockwise: Boolean,
        alpha: Int
    ) {
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(angleDeg)

        val pommelX = 20f * scale
        val gripStartX = 23f * scale
        val gripEndX = 42f * scale
        val guardCenterX = 44f * scale
        val guardHalfWidth = 3.5f * scale
        val guardHalfHeight = 18f * scale
        val bladeStartX = guardCenterX + guardHalfWidth - 1f * scale
        val tipX = radius.coerceAtLeast(bladeStartX + 36f * scale)
        val bladeLen = tipX - bladeStartX
        val shoulderX = tipX - (bladeLen * 0.22f).coerceIn(16f * scale, 38f * scale)
        val bladeHalfW = (bladeLen * 0.072f).coerceIn(7.5f * scale, 13.5f * scale)

        // Predná (rezná) strana čepele je +Y pri švihu v smere hodín, -Y pri opačnom švihu
        val cutSign = if (isClockwise) 1f else -1f

        // 1. Svetlá polovica čepele (rezná strana)
        swordBladePath.reset()
        swordBladePath.moveTo(bladeStartX, 0f)
        swordBladePath.lineTo(bladeStartX, cutSign * bladeHalfW)
        swordBladePath.lineTo(shoulderX, cutSign * bladeHalfW * 0.9f)
        swordBladePath.lineTo(tipX, 0f)
        swordBladePath.close()
        swordBladeLightPaint.alpha = alpha
        canvas.drawPath(swordBladePath, swordBladeLightPaint)

        // 2. Tmavšia (tieňovaná) polovica čepele
        swordBladePath.reset()
        swordBladePath.moveTo(bladeStartX, 0f)
        swordBladePath.lineTo(bladeStartX, -cutSign * bladeHalfW)
        swordBladePath.lineTo(shoulderX, -cutSign * bladeHalfW * 0.9f)
        swordBladePath.lineTo(tipX, 0f)
        swordBladePath.close()
        swordBladeDarkPaint.alpha = alpha
        canvas.drawPath(swordBladePath, swordBladeDarkPaint)

        // 3. Stredový žliabok (fuller) čepele
        swordBladeFullerPaint.strokeWidth = (2.6f * scale).coerceAtLeast(1.5f)
        swordBladeFullerPaint.alpha = (alpha * 0.75f).toInt()
        canvas.drawLine(bladeStartX + 5f * scale, 0f, shoulderX - 4f * scale, 0f, swordBladeFullerPaint)

        // 4. Ostrý biely lesk na reznej hrane čepele
        swordEdgeGlintPaint.strokeWidth = 2.5f * scale
        swordEdgeGlintPaint.alpha = alpha
        canvas.drawLine(bladeStartX, cutSign * bladeHalfW, shoulderX, cutSign * bladeHalfW * 0.9f, swordEdgeGlintPaint)
        canvas.drawLine(shoulderX, cutSign * bladeHalfW * 0.9f, tipX, 0f, swordEdgeGlintPaint)

        // 5. Hnedá rukoväť
        swordGripPaint.strokeWidth = 6.5f * scale
        swordGripPaint.alpha = alpha
        canvas.drawLine(gripStartX, 0f, gripEndX, 0f, swordGripPaint)

        // 6. Zlatá záštita (crossguard)
        swordGuardRect.set(
            guardCenterX - guardHalfWidth,
            -guardHalfHeight,
            guardCenterX + guardHalfWidth,
            guardHalfHeight
        )
        swordGuardPaint.alpha = alpha
        swordGuardStrokePaint.strokeWidth = 1.8f * scale
        swordGuardStrokePaint.alpha = alpha
        canvas.drawRoundRect(swordGuardRect, 3f * scale, 3f * scale, swordGuardPaint)
        canvas.drawRoundRect(swordGuardRect, 3f * scale, 3f * scale, swordGuardStrokePaint)

        // 7. Zlatá hlavica (pommel)
        canvas.drawCircle(pommelX, 0f, 5f * scale, swordGuardPaint)
        canvas.drawCircle(pommelX, 0f, 5f * scale, swordGuardStrokePaint)

        canvas.restore()
    }

    private fun drawFlameSpheresIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width()

        val orbitPaint = Paint().apply {
            color = Color.parseColor("#55FF6D00")
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }
        val orbitRadius = size * 0.32f
        canvas.drawCircle(cx, cy, orbitRadius, orbitPaint)

        val heroCorePaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawCircle(cx, cy, size * 0.08f, heroCorePaint)

        val fireGlowPaint = Paint().apply { color = Color.parseColor("#88FF3D00"); style = Paint.Style.FILL; isAntiAlias = true }
        val fireCorePaint = Paint().apply { color = Color.parseColor("#FFD600"); style = Paint.Style.FILL; isAntiAlias = true }
        val fireHotPaint = Paint().apply { color = Color.parseColor("#FFFFFF"); style = Paint.Style.FILL; isAntiAlias = true }

        val angles = arrayOf(-90f, 30f, 150f)
        for (angleDeg in angles) {
            val rad = Math.toRadians(angleDeg.toDouble())
            val sx = cx + cos(rad).toFloat() * orbitRadius
            val sy = cy + sin(rad).toFloat() * orbitRadius

            canvas.drawCircle(sx, sy, size * 0.12f, fireGlowPaint)
            canvas.drawCircle(sx, sy, size * 0.07f, fireCorePaint)
            canvas.drawCircle(sx, sy, size * 0.035f, fireHotPaint)
        }
    }

    private fun drawFireballIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width()

        val tailPaint = Paint().apply {
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        for (i in 1..4) {
            val tx = cx - (i * size * 0.09f)
            val ty = cy + (i * size * 0.06f)
            val r = (size * 0.15f) * (1f - i * 0.18f)
            tailPaint.color = if (i <= 2) Color.parseColor("#FF6D00") else Color.parseColor("#DD2C00")
            tailPaint.alpha = 255 - (i * 45)
            canvas.drawCircle(tx, ty, r, tailPaint)
        }

        val fbGlowPaint = Paint().apply { color = Color.parseColor("#FF3D00"); style = Paint.Style.FILL; isAntiAlias = true }
        val fbCorePaint = Paint().apply { color = Color.parseColor("#FFD600"); style = Paint.Style.FILL; isAntiAlias = true }
        val fbHotPaint = Paint().apply { color = Color.parseColor("#FFFFFF"); style = Paint.Style.FILL; isAntiAlias = true }

        val headX = cx + size * 0.12f
        val headY = cy - size * 0.08f
        canvas.drawCircle(headX, headY, size * 0.22f, fbGlowPaint)
        canvas.drawCircle(headX, headY, size * 0.14f, fbCorePaint)
        canvas.drawCircle(headX, headY, size * 0.07f, fbHotPaint)
    }

    /**
     * Vykreslí HUD / Level-Up ikonu Reťazového Blesku v štýle Seidr plazmy (návrh č. 3)
     * v elektrických farbách (modrá + žltá): Z-reťazec preskakujúci medzi 4 žiariacimi plazmovými orbami.
     */
    private fun drawChainLightningIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width()

        val n0x = cx - size * 0.31f
        val n0y = cy - size * 0.29f
        val n1x = cx + size * 0.27f
        val n1y = cy - size * 0.17f
        val n2x = cx - size * 0.23f
        val n2y = cy + size * 0.17f
        val n3x = cx + size * 0.31f
        val n3y = cy + size * 0.29f

        // Z-cesta s ostrými elektrickými zlomami medzi 4 plazmovými orbami
        clPath.reset()
        clPath.moveTo(n0x, n0y)
        clPath.lineTo(cx - size * 0.04f, cy - size * 0.29f)
        clPath.lineTo(cx + size * 0.06f, cy - size * 0.17f)
        clPath.lineTo(n1x, n1y)
        clPath.lineTo(cx + size * 0.06f, cy + size * 0.03f)
        clPath.lineTo(cx - size * 0.06f, cy - size * 0.03f)
        clPath.lineTo(n2x, n2y)
        clPath.lineTo(cx + size * 0.02f, cy + size * 0.17f)
        clPath.lineTo(cx + size * 0.09f, cy + size * 0.29f)
        clPath.lineTo(n3x, n3y)

        // 1. Elektrická modrá žiara + azúrový obal + žlté jadro + biely stred
        clBlueGlowPaint.strokeWidth = size * 0.11f
        clBlueGlowPaint.alpha = 180
        clCyanSheathPaint.strokeWidth = size * 0.068f
        clCyanSheathPaint.alpha = 225
        clYellowCorePaint.strokeWidth = size * 0.038f
        clYellowCorePaint.alpha = 250
        clWhiteHotPaint.strokeWidth = size * 0.018f
        clWhiteHotPaint.alpha = 255

        canvas.drawPath(clPath, clBlueGlowPaint)
        canvas.drawPath(clPath, clCyanSheathPaint)
        canvas.drawPath(clPath, clYellowCorePaint)
        canvas.drawPath(clPath, clWhiteHotPaint)

        // 2. Jemné sprievodné plazmové vlákno popri strednej diagonále
        clPath.reset()
        clPath.moveTo(n1x, n1y)
        clPath.lineTo(cx - size * 0.04f, cy - size * 0.08f)
        clPath.lineTo(cx + size * 0.04f, cy + size * 0.09f)
        clPath.lineTo(n2x, n2y)
        clCyanSheathPaint.strokeWidth = size * 0.032f
        clCyanSheathPaint.alpha = 165
        clYellowCorePaint.strokeWidth = size * 0.016f
        clYellowCorePaint.alpha = 215
        canvas.drawPath(clPath, clCyanSheathPaint)
        canvas.drawPath(clPath, clYellowCorePaint)

        // 3. Štyri žiariace modro-žlté plazmové orby v uzloch
        val nodeCoords = floatArrayOf(n0x, n0y, n1x, n1y, n2x, n2y, n3x, n3y)
        clOrbBluePaint.color = Color.parseColor("#2979FF")
        clOrbBluePaint.alpha = 155
        clOrbYellowPaint.alpha = 240
        clOrbWhitePaint.alpha = 255

        var idx = 0
        while (idx < nodeCoords.size) {
            val nx = nodeCoords[idx]
            val ny = nodeCoords[idx + 1]
            canvas.drawCircle(nx, ny, size * 0.105f, clOrbBluePaint)
            canvas.drawCircle(nx, ny, size * 0.062f, clOrbYellowPaint)
            canvas.drawCircle(nx, ny, size * 0.030f, clOrbWhitePaint)
            idx += 2
        }
    }

    /**
     * Vykreslí HUD / Level-Up ikonu Thunderstrike: tmavý búrkový mrak hore,
     * z ktorého udiera zvislý zlatý nebeský blesk do elektrickej rázovej vlny na zemi.
     */
    private fun drawThunderstrikeIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width()

        // 1. Elektrická rázová vlna na zemi v spodnej časti ikony
        tsRingPaint.color = Color.parseColor("#40C4FF")
        tsRingPaint.strokeWidth = size * 0.042f
        tsRingPaint.alpha = 215
        tsOvalRect.set(
            cx - size * 0.30f,
            cy + size * 0.25f,
            cx + size * 0.30f,
            cy + size * 0.42f
        )
        canvas.drawOval(tsOvalRect, tsRingPaint)

        tsImpactFillPaint.color = Color.parseColor("#FFE57F")
        tsImpactFillPaint.alpha = 180
        canvas.drawCircle(cx, cy + size * 0.33f, size * 0.09f, tsImpactFillPaint)

        // 2. Zvislý zubatý nebeský blesk udierajúci z mraku nadol do bodu dopadu
        tsPath.reset()
        tsPath.moveTo(cx + size * 0.03f, cy - size * 0.14f)
        tsPath.lineTo(cx - size * 0.10f, cy + size * 0.04f)
        tsPath.lineTo(cx + size * 0.07f, cy + size * 0.04f)
        tsPath.lineTo(cx - size * 0.04f, cy + size * 0.20f)
        tsPath.lineTo(cx + size * 0.05f, cy + size * 0.20f)
        tsPath.lineTo(cx, cy + size * 0.34f)

        tsOuterAuraPaint.color = Color.parseColor("#5E35B1")
        tsOuterAuraPaint.strokeWidth = size * 0.14f
        tsOuterAuraPaint.alpha = 155
        tsBoltSheathPaint.color = Color.parseColor("#40C4FF")
        tsBoltSheathPaint.strokeWidth = size * 0.088f
        tsBoltSheathPaint.alpha = 220
        tsBoltGoldPaint.color = Color.parseColor("#FFD600")
        tsBoltGoldPaint.strokeWidth = size * 0.048f
        tsBoltGoldPaint.alpha = 250
        tsBoltWhitePaint.strokeWidth = size * 0.022f
        tsBoltWhitePaint.alpha = 255

        canvas.drawPath(tsPath, tsOuterAuraPaint)
        canvas.drawPath(tsPath, tsBoltSheathPaint)
        canvas.drawPath(tsPath, tsBoltGoldPaint)
        canvas.drawPath(tsPath, tsBoltWhitePaint)

        // 3. Tmavý severský búrkový mrak v hornej časti ikony
        val cloudY = cy - size * 0.23f
        tsCloudDarkPaint.alpha = 255
        canvas.drawCircle(cx - size * 0.18f, cloudY + size * 0.04f, size * 0.135f, tsCloudDarkPaint)
        canvas.drawCircle(cx + size * 0.18f, cloudY + size * 0.04f, size * 0.135f, tsCloudDarkPaint)
        canvas.drawCircle(cx, cloudY - size * 0.02f, size * 0.165f, tsCloudDarkPaint)

        tsCloudLightPaint.alpha = 230
        canvas.drawCircle(cx - size * 0.14f, cloudY + size * 0.01f, size * 0.105f, tsCloudLightPaint)
        canvas.drawCircle(cx + size * 0.14f, cloudY + size * 0.02f, size * 0.10f, tsCloudLightPaint)
        canvas.drawCircle(cx, cloudY - size * 0.05f, size * 0.125f, tsCloudLightPaint)

        // Elektrický podsvit mraku v mieste zrodu blesku
        tsImpactFillPaint.color = Color.parseColor("#80D8FF")
        tsImpactFillPaint.alpha = 185
        canvas.drawCircle(cx + size * 0.02f, cloudY + size * 0.11f, size * 0.075f, tsImpactFillPaint)
        tsImpactFillPaint.color = Color.parseColor("#FFFFFF")
        tsImpactFillPaint.alpha = 235
        canvas.drawCircle(cx + size * 0.02f, cloudY + size * 0.11f, size * 0.036f, tsImpactFillPaint)
    }

    private fun drawTextMultiline(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        lineHeight: Float,
        paint: Paint
    ) {
        val words = text.split(" ")
        var currentLine = ""
        var y = startY

        for (word in words) {
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(testLine) <= maxWidth) {
                currentLine = testLine
            } else {
                if (currentLine.isNotEmpty()) {
                    canvas.drawText(currentLine, x, y, paint)
                    y += lineHeight
                }
                currentLine = word
            }
        }
        if (currentLine.isNotEmpty()) {
            canvas.drawText(currentLine, x, y, paint)
        }
    }

    /**
     * Vykreslí nepriateľa WalkingTree v 2D vektorovom cel-shaded štýle s ťažkopádnou animáciou
     * koreňových nôh, kývajúcich sa haluzí a žeravých očí.
     * Pôvodný 16x16 pixel-art dizajn bol archivovaný v LegacyWalkingTreeArchive.
     */
    private fun drawWalkingTree(canvas: Canvas, enemy: Enemy, spriteSize: Float) {
        val u = (spriteSize * 1.05f) / 100f
        val walkP = enemy.animTime * 0.72f
        val moving = enemy.isMoving
        val walkSin = sin(walkP.toDouble()).toFloat()
        val walkCos = cos(walkP.toDouble()).toFloat()

        // Ťažký kolísavý krok starého pňa (alebo pomalé hrozivé kolísanie pri útoku)
        val bodyBobY = if (moving) -abs(walkSin) * 3.8f * u else walkSin * 1.4f * u
        val bodyTiltDeg = if (moving) walkSin * 6.0f else walkSin * 2.2f
        val twigSway = sin((walkP - 0.8f).toDouble()).toFloat() * (if (moving) 3.2f else 1.5f) * u
        val eyePulse = 0.88f + 0.12f * sin((enemy.animTime * 1.6f).toDouble()).toFloat()

        treeOutlinePaint.strokeWidth = 1.7f * u
        treeBarkCrackPaint.strokeWidth = 1.45f * u
        wolfRimPaint.strokeWidth = 1.3f * u

        canvas.save()
        canvas.translate(enemy.x, enemy.y)
        if (!enemy.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        // 0. Tieň na zemi
        val shadowScale = if (moving) 1f + 0.06f * abs(walkCos) else 1f
        treeShadowRect.set(
            -31f * u * shadowScale,
            34.5f * u,
            31f * u * shadowScale,
            43.5f * u
        )
        canvas.drawOval(treeShadowRect, wolfShadowPaint)

        // --- TELO, KORENE A KONÁRE ---
        canvas.save()
        canvas.translate(0f, bodyBobY)

        // 1. Vzdialenejšia koreňová noha (tmavšia)
        drawTreeRootLeg(
            canvas = canvas,
            u = u,
            baseX = 11.5f * u,
            baseY = 20.5f * u,
            phase = walkP + 3.1415927f,
            moving = moving,
            idleOffset = 0.25f,
            barkPaint = treeBarkDarkPaint
        )

        // 2. Zadné haluzové rameno (siahajúce vpred k hráčovi)
        drawTreeBranchArm(
            canvas = canvas,
            u = u,
            shoulderX = 18.0f * u,
            shoulderY = -6.0f * u,
            swing = if (moving) -walkSin else sin((walkP * 1.5f).toDouble()).toFloat() * 0.45f,
            isFront = false
        )

        // 3. Bližšia koreňová noha
        drawTreeRootLeg(
            canvas = canvas,
            u = u,
            baseX = -11.5f * u,
            baseY = 21.5f * u,
            phase = walkP,
            moving = moving,
            idleOffset = -0.25f,
            barkPaint = treeBarkPaint
        )

        // --- KMEŇ A KORUNA (s ťažkým náklonom pri chôdzi) ---
        canvas.save()
        canvas.rotate(bodyTiltDeg)

        // Zlomené vrcholové vetvičky na korune pňa (jemne sa kývu)
        treeAccentPath.reset()
        treeAccentPath.moveTo(-14f * u, -30f * u)
        treeAccentPath.lineTo(-22f * u + twigSway * 0.6f, -44f * u)
        treeAccentPath.lineTo(-15f * u + twigSway * 0.4f, -39f * u)
        treeAccentPath.lineTo(-13f * u + twigSway * 0.7f, -48f * u)
        treeAccentPath.lineTo(-8f * u, -33f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeBarkDarkPaint)
        canvas.drawPath(treeAccentPath, treeOutlinePaint)

        treeAccentPath.reset()
        treeAccentPath.moveTo(8f * u, -31f * u)
        treeAccentPath.lineTo(14f * u + twigSway * 0.7f, -46f * u)
        treeAccentPath.lineTo(16f * u + twigSway * 0.5f, -38f * u)
        treeAccentPath.lineTo(23f * u + twigSway * 0.8f, -43f * u)
        treeAccentPath.lineTo(17f * u, -28f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeBarkPaint)
        canvas.drawPath(treeAccentPath, treeOutlinePaint)

        // 4. Hlavný popraskaný kmeň starého pňa
        treePath.reset()
        treePath.moveTo(-21.5f * u, -33.5f * u) // ľavý roh rozštiepenej koruny
        treePath.lineTo(-13.5f * u, -27.5f * u)
        treePath.lineTo(-4.5f * u, -37.5f * u)  // stredný hrot koruny
        treePath.lineTo(4.0f * u, -28.5f * u)
        treePath.lineTo(13.5f * u, -35.5f * u)  // pravý hrot koruny
        treePath.lineTo(22.5f * u, -25.0f * u)
        treePath.quadTo(25.5f * u, -2.0f * u, 28.0f * u, 21.5f * u) // pravý bok kmeňa
        treePath.quadTo(12.0f * u, 27.5f * u, 0f, 25.0f * u)        // spodný koreňový okraj
        treePath.quadTo(-14.0f * u, 28.0f * u, -28.5f * u, 22.0f * u)
        treePath.quadTo(-26.0f * u, -3.0f * u, -21.5f * u, -33.5f * u)
        treePath.close()
        canvas.drawPath(treePath, treeBarkPaint)

        // Zatienená ľavá (zadná) strana kmeňa
        treeAccentPath.reset()
        treeAccentPath.moveTo(-21.5f * u, -33.5f * u)
        treeAccentPath.lineTo(-13.5f * u, -27.5f * u)
        treeAccentPath.lineTo(-7.0f * u, -33.0f * u)
        treeAccentPath.quadTo(-10.5f * u, -4.0f * u, -8.5f * u, 25.5f * u)
        treeAccentPath.quadTo(-19.5f * u, 27.0f * u, -28.5f * u, 22.0f * u)
        treeAccentPath.quadTo(-26.0f * u, -3.0f * u, -21.5f * u, -33.5f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeBarkDarkPaint)

        // Osvetlená pravá (predná) strana kmeňa
        treeAccentPath.reset()
        treeAccentPath.moveTo(9.5f * u, -31.5f * u)
        treeAccentPath.lineTo(13.5f * u, -35.5f * u)
        treeAccentPath.lineTo(22.5f * u, -25.0f * u)
        treeAccentPath.quadTo(25.5f * u, -2.0f * u, 28.0f * u, 21.5f * u)
        treeAccentPath.lineTo(16.5f * u, 24.5f * u)
        treeAccentPath.quadTo(15.5f * u, -2.0f * u, 9.5f * u, -31.5f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeBarkLightPaint)

        // Hlboké zvislé ryhy a praskliny v kôre
        canvas.drawLine(-16.5f * u, -22f * u, -19.5f * u, 16f * u, treeBarkCrackPaint)
        canvas.drawLine(-4.5f * u, -31f * u, -6.0f * u, -17f * u, treeBarkCrackPaint)
        canvas.drawLine(17.5f * u, -18f * u, 20.0f * u, 14f * u, treeBarkCrackPaint)
        canvas.drawLine(4.5f * u, 12f * u, 5.5f * u, 23f * u, treeBarkCrackPaint)

        // Zelené machové chumáče na ramene, korune a pri koreňoch (odkaz na pôvodný dizajn)
        treeAccentPath.reset()
        treeAccentPath.moveTo(-22f * u, -27f * u)
        treeAccentPath.quadTo(-15f * u, -30f * u, -10f * u, -23f * u)
        treeAccentPath.quadTo(-14f * u, -16f * u, -24f * u, -19f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeMossPaint)
        canvas.drawCircle(-17.5f * u, -23.5f * u, 3.2f * u, treeMossLightPaint)

        treeAccentPath.reset()
        treeAccentPath.moveTo(-18f * u, 11f * u)
        treeAccentPath.quadTo(-6f * u, 7f * u, 3f * u, 14f * u)
        treeAccentPath.quadTo(-4f * u, 21f * u, -19f * u, 19f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeMossPaint)
        canvas.drawCircle(-8.5f * u, 13.5f * u, 3.6f * u, treeMossLightPaint)

        treeAccentPath.reset()
        treeAccentPath.moveTo(11f * u, -29f * u)
        treeAccentPath.quadTo(18f * u, -27f * u, 22f * u, -20f * u)
        treeAccentPath.quadTo(15f * u, -18f * u, 10f * u, -23f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeMossPaint)
        canvas.drawCircle(16.0f * u, -23.5f * u, 2.5f * u, treeMossLightPaint)

        // Obrys kmeňa + jemný mesačný obrys vrchu koruny
        canvas.drawPath(treePath, treeOutlinePaint)
        treeAccentPath.reset()
        treeAccentPath.moveTo(-21.0f * u, -33.5f * u)
        treeAccentPath.lineTo(-13.5f * u, -27.8f * u)
        treeAccentPath.lineTo(-4.5f * u, -37.2f * u)
        treeAccentPath.lineTo(4.0f * u, -28.8f * u)
        treeAccentPath.lineTo(13.5f * u, -35.2f * u)
        canvas.drawPath(treeAccentPath, wolfRimPaint)

        // 5. Zlovestná vyrezaná tvár v kôre – žeravé oči a rozštiepená papuľa
        // Ľavé oko (mierne menšie v perspektíve)
        treeAccentPath.reset()
        treeAccentPath.moveTo(-9.5f * u, -13.5f * u)
        treeAccentPath.lineTo(1.5f * u, -10.5f * u)
        treeAccentPath.lineTo(-1.0f * u, -4.2f * u)
        treeAccentPath.lineTo(-9.0f * u, -6.0f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeCavityPaint)
        canvas.drawCircle(-4.2f * u, -8.5f * u, 6.2f * u * eyePulse, treeEyeGlowPaint)
        canvas.drawCircle(-4.2f * u, -8.5f * u, 3.3f * u, treeEyeRedPaint)
        canvas.drawCircle(-3.6f * u, -8.7f * u, 1.5f * u, treeEyeCorePaint)

        // Pravé oko (bližšie k smeru pohybu)
        treeAccentPath.reset()
        treeAccentPath.moveTo(7.5f * u, -10.5f * u)
        treeAccentPath.lineTo(18.5f * u, -13.5f * u)
        treeAccentPath.lineTo(18.0f * u, -6.0f * u)
        treeAccentPath.lineTo(9.5f * u, -4.2f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeCavityPaint)
        canvas.drawCircle(13.4f * u, -8.5f * u, 6.4f * u * eyePulse, treeEyeGlowPaint)
        canvas.drawCircle(13.4f * u, -8.5f * u, 3.4f * u, treeEyeRedPaint)
        canvas.drawCircle(14.0f * u, -8.7f * u, 1.55f * u, treeEyeCorePaint)

        // Zlovestná dutina úst s drevenými zubami
        treeAccentPath.reset()
        treeAccentPath.moveTo(-6.5f * u, 1.5f * u)
        treeAccentPath.lineTo(0.5f * u, 3.8f * u)
        treeAccentPath.lineTo(3.0f * u, 0.8f * u)
        treeAccentPath.lineTo(7.5f * u, 3.5f * u)
        treeAccentPath.lineTo(16.0f * u, 1.0f * u)
        treeAccentPath.lineTo(14.0f * u, 9.2f * u)
        treeAccentPath.lineTo(9.0f * u, 6.5f * u)
        treeAccentPath.lineTo(5.5f * u, 10.2f * u)
        treeAccentPath.lineTo(1.0f * u, 6.8f * u)
        treeAccentPath.lineTo(-4.5f * u, 8.8f * u)
        treeAccentPath.close()
        canvas.drawPath(treeAccentPath, treeCavityPaint)
        canvas.drawPath(treeAccentPath, treeOutlinePaint)

        // 6. Predné haluzové rameno s ostrými konármi-pazúrmi
        drawTreeBranchArm(
            canvas = canvas,
            u = u,
            shoulderX = -17.5f * u,
            shoulderY = -5.5f * u,
            swing = if (moving) walkSin else -sin((walkP * 1.5f).toDouble()).toFloat() * 0.45f,
            isFront = true
        )

        canvas.restore() // koniec náklonu kmeňa
        canvas.restore() // koniec bodyBobY
        canvas.restore() // koniec transformácie WalkingTree
    }

    /**
     * Vykreslí ťažkú koreňovú nohu WalkingTree s rozvetvenými koreňmi na konci.
     */
    private fun drawTreeRootLeg(
        canvas: Canvas,
        u: Float,
        baseX: Float,
        baseY: Float,
        phase: Float,
        moving: Boolean,
        idleOffset: Float,
        barkPaint: Paint
    ) {
        val swing = if (moving) sin(phase.toDouble()).toFloat() else idleOffset
        val lift = if (moving) maxOf(0f, cos(phase.toDouble()).toFloat()) else 0f

        val footX = baseX + swing * 12.5f * u
        val footY = baseY + 17.5f * u - lift * 6.5f * u

        treePath.reset()
        treePath.moveTo(baseX - 6.8f * u, baseY - 3.0f * u)
        treePath.lineTo(baseX + 6.8f * u, baseY - 3.0f * u)
        treePath.lineTo(footX + 5.2f * u, footY - 2.0f * u)
        treePath.lineTo(footX + 10.5f * u, footY + 2.5f * u) // predný koreňový prst
        treePath.lineTo(footX + 2.5f * u, footY + 1.5f * u)
        treePath.lineTo(footX - 1.5f * u, footY + 3.5f * u)  // stredný koreň
        treePath.lineTo(footX - 7.5f * u, footY + 1.2f * u)  // zadný koreň
        treePath.close()
        canvas.drawPath(treePath, barkPaint)
        canvas.drawPath(treePath, treeOutlinePaint)
    }

    /**
     * Vykreslí sukovitú haluzovú ruku WalkingTree zakončenú troma ostrými konárikmi.
     */
    private fun drawTreeBranchArm(
        canvas: Canvas,
        u: Float,
        shoulderX: Float,
        shoulderY: Float,
        swing: Float,
        isFront: Boolean
    ) {
        val elbowX = shoulderX + (if (isFront) -7.5f else 9.5f) * u + swing * 4.5f * u
        val elbowY = shoulderY + 10.5f * u - swing * 2.0f * u
        val handX = elbowX + (if (isFront) 13.5f else 12.5f) * u + swing * 7.5f * u
        val handY = elbowY + 5.5f * u - swing * 5.0f * u

        treePath.reset()
        treePath.moveTo(shoulderX - 4.0f * u, shoulderY - 4.2f * u)
        treePath.lineTo(shoulderX + 4.2f * u, shoulderY - 3.5f * u)
        treePath.lineTo(elbowX + 3.8f * u, elbowY - 2.0f * u)
        treePath.lineTo(handX + 2.2f * u, handY - 2.4f * u)
        // Tri ostré haluzové pazúry
        treePath.lineTo(handX + 10.5f * u, handY - 5.2f * u)
        treePath.lineTo(handX + 4.8f * u, handY - 0.5f * u)
        treePath.lineTo(handX + 11.5f * u, handY + 1.5f * u)
        treePath.lineTo(handX + 4.0f * u, handY + 2.6f * u)
        treePath.lineTo(handX + 8.5f * u, handY + 7.2f * u)
        treePath.lineTo(handX - 1.5f * u, handY + 2.5f * u)
        treePath.lineTo(elbowX - 4.2f * u, elbowY + 3.8f * u)
        treePath.close()

        canvas.drawPath(treePath, if (isFront) treeBarkPaint else treeBarkDarkPaint)
        canvas.drawPath(treePath, treeOutlinePaint)

        // Malý chumáč machu na prednom lakti
        if (isFront) {
            canvas.drawCircle(elbowX - 0.5f * u, elbowY - 1.5f * u, 3.0f * u, treeMossPaint)
        }
    }

    /**
     * Deterministický hash pre súradnice nekonečnej škandinávskej mapy (bez pamäťovej záťaže).
     */
    private fun scandiHash(x: Int, y: Int, salt: Int): Int {
        var h = x * 374761393 + y * 668265263 + salt * 1442695041
        h = (h xor (h ushr 13)) * 1274126177
        return h xor (h ushr 16)
    }

    private fun scandiFloat(x: Int, y: Int, salt: Int): Float {
        return (scandiHash(x, y, salt) and 0x7FFFFFFF) / 2147483647f
    }

    /**
     * Plynulý biomový šum rozdeľujúci nekonečnú krajinu na škandinávske lúky (< 0.48) a ihličnaté lesy (>= 0.48).
     */
    private fun scandiBiomeValue(col: Int, row: Int): Float {
        val fx = col / 4.0f
        val fy = row / 4.0f
        val x0 = floor(fx).toInt()
        val y0 = floor(fy).toInt()
        val tx = fx - x0
        val ty = fy - y0
        val sx = tx * tx * (3f - 2f * tx)
        val sy = ty * ty * (3f - 2f * ty)

        val v00 = scandiFloat(x0, y0, 11)
        val v10 = scandiFloat(x0 + 1, y0, 11)
        val v01 = scandiFloat(x0, y0 + 1, 11)
        val v11 = scandiFloat(x0 + 1, y0 + 1, 11)

        val nx0 = v00 + (v10 - v00) * sx
        val nx1 = v01 + (v11 - v01) * sx
        var value = nx0 + (nx1 - nx0) * sy

        // Štartovacia čistinka uprostred mapy je lúka lemovaná blízkymi severskými lesmi
        val distSq = col * col + row * row
        if (distSq <= 2) {
            value *= 0.55f
        } else if (distSq in 5..10 && value < 0.52f) {
            value = (value + 0.28f).coerceAtMost(0.95f)
        }
        return value
    }

    /**
     * Vykreslí nekonečnú škandinávsku krajinu – plynulé prechody lúk s poľnými kvetmi a trávou
     * a temných ihličnatých lesov so smrekmi, machovými balvanmi, padnutými kmeňmi a runovými kameňmi.
     * Čisto vizuálne pozadie bez kolízie.
     */
    private fun drawScandinavianLandscape(
        canvas: Canvas,
        cameraX: Float,
        cameraY: Float,
        width: Float,
        height: Float
    ) {
        // 0. Základná severská machovo-trávnatá pôda
        canvas.drawRect(cameraX, cameraY, cameraX + width, cameraY + height, bgPaint)

        val tileSize = 240f
        val startCol = floor(cameraX / tileSize).toInt() - 1
        val endCol = floor((cameraX + width) / tileSize).toInt() + 1
        val startRow = floor(cameraY / tileSize).toInt() - 1
        val endRow = floor((cameraY + height) / tileSize).toInt() + 1

        // 1. Vrstva biomových plôch (prekrývajúce sa organické lúky, lesná pôda a zemité čistinky)
        for (row in startRow..endRow) {
            for (col in startCol..endCol) {
                val biome = scandiBiomeValue(col, row)
                val cx = (col + 0.25f + scandiFloat(col, row, 1) * 0.50f) * tileSize
                val cy = (row + 0.25f + scandiFloat(col, row, 2) * 0.50f) * tileSize
                val rx = tileSize * (0.62f + scandiFloat(col, row, 3) * 0.34f)
                val ry = tileSize * (0.50f + scandiFloat(col, row, 4) * 0.28f)
                landRect.set(cx - rx, cy - ry, cx + rx, cy + ry)

                when {
                    biome < 0.34f -> {
                        canvas.drawOval(landRect, meadowPatchPaint)
                        val innerRx = rx * 0.62f
                        val innerRy = ry * 0.58f
                        landRect.set(cx - innerRx, cy - innerRy, cx + innerRx, cy + innerRy)
                        canvas.drawOval(landRect, meadowBrightPatchPaint)
                    }
                    biome < 0.48f -> {
                        canvas.drawOval(landRect, meadowPatchPaint)
                    }
                    biome < 0.66f -> {
                        canvas.drawOval(landRect, forestFloorPaint)
                    }
                    else -> {
                        canvas.drawOval(landRect, forestFloorPaint)
                        val innerRx = rx * 0.68f
                        val innerRy = ry * 0.62f
                        landRect.set(cx - innerRx, cy - innerRy, cx + innerRx, cy + innerRy)
                        canvas.drawOval(landRect, forestDeepFloorPaint)
                    }
                }

                // Občasná zemitá lesná / lúčna cestička alebo kamienková plôška
                if (scandiFloat(col, row, 5) > 0.78f) {
                    val dx = (col + 0.2f + scandiFloat(col, row, 6) * 0.6f) * tileSize
                    val dy = (row + 0.2f + scandiFloat(col, row, 7) * 0.6f) * tileSize
                    val drx = 34f + scandiFloat(col, row, 8) * 32f
                    val dry = 20f + scandiFloat(col, row, 9) * 18f
                    landRect.set(dx - drx, dy - dry, dx + drx, dy + dry)
                    canvas.drawOval(landRect, dirtPatchPaint)
                }
            }
        }

        // 2. Vrstva nízkych detailov terénu (trsy trávy, papradie, severské kvietky a padnuté kmene)
        grassTuftPaint.strokeWidth = 2.6f
        fernPaint.strokeWidth = 2.4f
        for (row in startRow..endRow) {
            for (col in startCol..endCol) {
                val biome = scandiBiomeValue(col, row)

                if (biome < 0.52f) {
                    // Lúčne trsy trávy (3 až 5 trsov na dlaždicu)
                    val tuftCount = 3 + (scandiHash(col, row, 21) and 0x7FFFFFFF) % 3
                    for (t in 0 until tuftCount) {
                        val tx = (col + 0.08f + scandiFloat(col, row, 30 + t * 3) * 0.84f) * tileSize
                        val ty = (row + 0.08f + scandiFloat(col, row, 31 + t * 3) * 0.84f) * tileSize
                        val h = 11f + scandiFloat(col, row, 32 + t * 3) * 7f
                        canvas.drawLine(tx, ty, tx - h * 0.45f, ty - h * 0.85f, grassTuftPaint)
                        canvas.drawLine(tx, ty, tx + h * 0.08f, ty - h, grassTuftPaint)
                        canvas.drawLine(tx, ty, tx + h * 0.52f, ty - h * 0.8f, grassTuftPaint)
                    }

                    // Jemné severské lúčne kvietky (vres, púpava, moruška)
                    if (biome < 0.44f && scandiFloat(col, row, 45) > 0.28f) {
                        val flowerCount = 2 + (scandiHash(col, row, 46) and 0x7FFFFFFF) % 4
                        val clusterX = (col + 0.18f + scandiFloat(col, row, 47) * 0.64f) * tileSize
                        val clusterY = (row + 0.18f + scandiFloat(col, row, 48) * 0.64f) * tileSize
                        val flowerPaint = when ((scandiHash(col, row, 49) and 0x7FFFFFFF) % 3) {
                            0 -> flowerGoldPaint
                            1 -> flowerHeatherPaint
                            else -> flowerWhitePaint
                        }
                        for (f in 0 until flowerCount) {
                            val fx = clusterX + (scandiFloat(col, row, 50 + f * 2) - 0.5f) * 58f
                            val fy = clusterY + (scandiFloat(col, row, 51 + f * 2) - 0.5f) * 44f
                            canvas.drawCircle(fx, fy, 3.2f, flowerPaint)
                        }
                    }
                } else {
                    // Lesné papradie a machové trsy
                    val fernCount = 2 + (scandiHash(col, row, 60) and 0x7FFFFFFF) % 2
                    for (f in 0 until fernCount) {
                        val fx = (col + 0.12f + scandiFloat(col, row, 61 + f * 2) * 0.76f) * tileSize
                        val fy = (row + 0.12f + scandiFloat(col, row, 62 + f * 2) * 0.76f) * tileSize
                        canvas.drawLine(fx, fy, fx - 12f, fy - 7f, fernPaint)
                        canvas.drawLine(fx, fy, fx + 12f, fy - 7f, fernPaint)
                        canvas.drawLine(fx, fy, fx - 9f, fy + 6f, fernPaint)
                        canvas.drawLine(fx, fy, fx + 9f, fy + 6f, fernPaint)
                    }

                    // Občasný padnutý machom obrastený kmeň v lese
                    if (scandiFloat(col, row, 70) > 0.86f) {
                        val lx = (col + 0.25f + scandiFloat(col, row, 71) * 0.50f) * tileSize
                        val ly = (row + 0.25f + scandiFloat(col, row, 72) * 0.50f) * tileSize
                        val lAngle = (scandiFloat(col, row, 73) - 0.5f) * 55f
                        drawFallenMossyLog(canvas, lx, ly, lAngle)
                    }
                }
            }
        }

        // 3. Vrstva vyšších prvkov krajiny (zoradené zhora nadol pre prirodzenú hĺbku):
        // severské smreky/borovice, machové žulové balvany a zriedkavé runové kamene
        for (row in startRow..endRow) {
            for (col in startCol..endCol) {
                val biome = scandiBiomeValue(col, row)

                // Severské žulové balvany (najmä na hranici lesa a lúky)
                if (scandiFloat(col, row, 80) > 0.77f) {
                    val bx = (col + 0.16f + scandiFloat(col, row, 81) * 0.68f) * tileSize
                    val by = (row + 0.16f + scandiFloat(col, row, 82) * 0.68f) * tileSize
                    val bScale = 0.75f + scandiFloat(col, row, 83) * 0.55f
                    drawNordicBoulder(canvas, bx, by, bScale)
                }

                // Zriedkavý starobylý vikingský runový kameň na lúkach
                if (biome < 0.48f && scandiFloat(col, row, 90) > 0.965f) {
                    val rx = (col + 0.30f + scandiFloat(col, row, 91) * 0.40f) * tileSize
                    val ry = (row + 0.30f + scandiFloat(col, row, 92) * 0.40f) * tileSize
                    drawNordicRunestone(canvas, rx, ry)
                }

                // Severské ihličnany (smreky a borovice) – husté v lesoch, ojedinelé na okraji lúky
                val treeCount = when {
                    biome >= 0.68f -> 2 + (scandiHash(col, row, 100) and 0x7FFFFFFF) % 2
                    biome >= 0.48f -> 1 + (scandiHash(col, row, 100) and 0x7FFFFFFF) % 2
                    biome >= 0.41f && scandiFloat(col, row, 101) > 0.62f -> 1
                    else -> 0
                }
                for (i in 0 until treeCount) {
                    val tx = (col + 0.12f + scandiFloat(col, row, 110 + i * 4) * 0.76f) * tileSize
                    val ty = (row + 0.14f + scandiFloat(col, row, 111 + i * 4) * 0.72f) * tileSize
                    val tScale = 0.74f + scandiFloat(col, row, 112 + i * 4) * 0.50f
                    drawNordicSpruceTree(canvas, tx, ty, tScale)
                }
            }
        }
    }

    /**
     * Vykreslí škandinávsky smrek v pozadí (chladná tmavozelená silueta s vrstvenými vetvami, bez kolízie).
     */
    private fun drawNordicSpruceTree(canvas: Canvas, x: Float, y: Float, treeScale: Float) {
        val s = treeScale
        landOutlinePaint.strokeWidth = 2.0f * s
        pineFrostRimPaint.strokeWidth = 1.6f * s

        // Mäkký tieň koruny na lesnej pôde
        landRect.set(x - 38f * s, y - 4f * s, x + 42f * s, y + 22f * s)
        canvas.drawOval(landRect, landShadowPaint)

        // Kmeň smreka
        landRect.set(x - 6.5f * s, y - 14f * s, x + 6.5f * s, y + 10f * s)
        canvas.drawRect(landRect, pineTrunkPaint)
        canvas.drawRect(landRect, landOutlinePaint)

        // 1. Spodné tmavé poschodie vetiev
        landPath.reset()
        landPath.moveTo(x, y - 62f * s)
        landPath.lineTo(x + 36f * s, y - 8f * s)
        landPath.lineTo(x + 20f * s, y - 11f * s)
        landPath.lineTo(x + 28f * s, y - 2f * s)
        landPath.quadTo(x, y + 5f * s, x - 28f * s, y - 2f * s)
        landPath.lineTo(x - 20f * s, y - 11f * s)
        landPath.lineTo(x - 36f * s, y - 8f * s)
        landPath.close()
        canvas.drawPath(landPath, pineDarkPaint)
        canvas.drawPath(landPath, landOutlinePaint)

        // 2. Stredné poschodie ihličia
        landPath.reset()
        landPath.moveTo(x, y - 84f * s)
        landPath.lineTo(x + 29f * s, y - 32f * s)
        landPath.lineTo(x + 15f * s, y - 34f * s)
        landPath.lineTo(x + 22f * s, y - 25f * s)
        landPath.quadTo(x, y - 19f * s, x - 22f * s, y - 25f * s)
        landPath.lineTo(x - 15f * s, y - 34f * s)
        landPath.lineTo(x - 29f * s, y - 32f * s)
        landPath.close()
        canvas.drawPath(landPath, pineMidPaint)
        canvas.drawPath(landPath, landOutlinePaint)

        // 3. Vrchné osvetlené poschodie smreka
        landPath.reset()
        landPath.moveTo(x, y - 106f * s)
        landPath.lineTo(x + 21f * s, y - 56f * s)
        landPath.lineTo(x + 10f * s, y - 58f * s)
        landPath.lineTo(x + 15f * s, y - 50f * s)
        landPath.quadTo(x, y - 45f * s, x - 15f * s, y - 50f * s)
        landPath.lineTo(x - 10f * s, y - 58f * s)
        landPath.lineTo(x - 21f * s, y - 56f * s)
        landPath.close()
        canvas.drawPath(landPath, pineLightPaint)
        canvas.drawPath(landPath, landOutlinePaint)

        // Jemný chladný severský odlesk na pravej strane špičky
        canvas.drawLine(x + 1.5f * s, y - 102f * s, x + 17f * s, y - 59f * s, pineFrostRimPaint)
    }

    /**
     * Vykreslí škandinávsky machom obrastený žulový balvan v pozadí.
     */
    private fun drawNordicBoulder(canvas: Canvas, x: Float, y: Float, rockScale: Float) {
        val s = rockScale
        landOutlinePaint.strokeWidth = 1.8f * s

        landRect.set(x - 26f * s, y + 1f * s, x + 28f * s, y + 15f * s)
        canvas.drawOval(landRect, landShadowPaint)

        landPath.reset()
        landPath.moveTo(x - 24f * s, y + 6f * s)
        landPath.lineTo(x - 19f * s, y - 12f * s)
        landPath.lineTo(x - 3f * s, y - 20f * s)
        landPath.lineTo(x + 16f * s, y - 14f * s)
        landPath.lineTo(x + 24f * s, y + 4f * s)
        landPath.quadTo(x, y + 12f * s, x - 24f * s, y + 6f * s)
        landPath.close()
        canvas.drawPath(landPath, boulderDarkPaint)

        // Svetlejšia vrchná plocha kameňa
        landAccentPath.reset()
        landAccentPath.moveTo(x - 16f * s, y - 10f * s)
        landAccentPath.lineTo(x - 3f * s, y - 19f * s)
        landAccentPath.lineTo(x + 15f * s, y - 13f * s)
        landAccentPath.lineTo(x + 20f * s, y - 1f * s)
        landAccentPath.lineTo(x + 2f * s, y - 3f * s)
        landAccentPath.close()
        canvas.drawPath(landAccentPath, boulderLightPaint)

        // Zelená machová čiapočka na boku balvana
        landAccentPath.reset()
        landAccentPath.moveTo(x - 18f * s, y - 10f * s)
        landAccentPath.quadTo(x - 7f * s, y - 19f * s, x + 5f * s, y - 14f * s)
        landAccentPath.quadTo(x - 2f * s, y - 6f * s, x - 16f * s, y - 4f * s)
        landAccentPath.close()
        canvas.drawPath(landAccentPath, boulderMossPaint)

        canvas.drawPath(landPath, landOutlinePaint)
    }

    /**
     * Vykreslí padnutý lesný kmeň obrastený machom na zemi.
     */
    private fun drawFallenMossyLog(canvas: Canvas, x: Float, y: Float, angleDeg: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(angleDeg)
        landOutlinePaint.strokeWidth = 1.6f

        landRect.set(-34f, -3f, 34f, 11f)
        canvas.drawOval(landRect, landShadowPaint)

        landRect.set(-32f, -7f, 32f, 7f)
        canvas.drawRoundRect(landRect, 6f, 6f, logBarkPaint)
        landRect.set(-28f, -6f, 26f, -1f)
        canvas.drawRoundRect(landRect, 3f, 3f, logHighlightPaint)

        // Machové chumáče na kmeni
        canvas.drawCircle(-10f, -4f, 6.5f, boulderMossPaint)
        canvas.drawCircle(-2f, -5f, 5.0f, boulderMossPaint)
        canvas.drawCircle(14f, -3f, 5.5f, boulderMossPaint)

        landRect.set(-32f, -7f, 32f, 7f)
        canvas.drawRoundRect(landRect, 6f, 6f, landOutlinePaint)
        canvas.restore()
    }

    /**
     * Vykreslí zriedkavý starobylý severský runový kameň na lúke.
     */
    private fun drawNordicRunestone(canvas: Canvas, x: Float, y: Float) {
        landOutlinePaint.strokeWidth = 1.8f
        runestoneGlowPaint.strokeWidth = 2.0f

        landRect.set(x - 20f, y + 4f, x + 24f, y + 16f)
        canvas.drawOval(landRect, landShadowPaint)

        landPath.reset()
        landPath.moveTo(x - 14f, y + 9f)
        landPath.lineTo(x - 16f, y - 22f)
        landPath.quadTo(x - 2f, y - 42f, x + 13f, y - 24f)
        landPath.lineTo(x + 15f, y + 9f)
        landPath.quadTo(x, y + 13f, x - 14f, y + 9f)
        landPath.close()
        canvas.drawPath(landPath, boulderDarkPaint)

        // Svetlejšia hrana stély
        landAccentPath.reset()
        landAccentPath.moveTo(x - 1f, y - 34f)
        landAccentPath.quadTo(x + 11f, y - 26f, x + 13f, y - 22f)
        landAccentPath.lineTo(x + 14f, y + 8f)
        landAccentPath.lineTo(x + 4f, y + 9f)
        landAccentPath.close()
        canvas.drawPath(landAccentPath, boulderLightPaint)
        canvas.drawPath(landPath, landOutlinePaint)

        // Jemný mach pri päte kameňa
        canvas.drawCircle(x - 10f, y + 8f, 6f, boulderMossPaint)
        canvas.drawCircle(x + 9f, y + 8f, 5f, boulderMossPaint)

        // Vyrytá severská runa (Ansuz / Algiz) s jemnou ľadovo-modrou žiarou
        canvas.drawLine(x - 1f, y - 22f, x - 1f, y + 1f, runestoneGlowPaint)
        canvas.drawLine(x - 1f, y - 16f, x - 8f, y - 23f, runestoneGlowPaint)
        canvas.drawLine(x - 1f, y - 16f, x + 6f, y - 23f, runestoneGlowPaint)
        canvas.drawLine(x - 1f, y - 7f, x + 5f, y - 12f, runestoneGlowPaint)
    }

    /**
     * Vykreslí realistického horského vlka (Canis lupus) s vrstvenou srsťou a plynulou animáciou behu/cválania.
     */
    private fun drawWildWolf(canvas: Canvas, enemy: Enemy, spriteSize: Float) {
        val u = (spriteSize * 1.18f) / 100f
        val p = enemy.animTime
        val moving = enemy.isMoving
        val strideSin = sin(p.toDouble()).toFloat()
        val strideCos = cos(p.toDouble()).toFloat()

        // Pohyb tela počas cvalu (jemné pohupovanie + náklon) alebo napäté dýchanie pri útoku
        val bodyBobY = if (moving) -strideSin * 3.8f * u else strideSin * 1.1f * u
        val bodyPitchDeg = if (moving) strideCos * 4.8f else strideSin * 1.0f
        val tailSway = sin((p - 1.0f).toDouble()).toFloat() * (if (moving) 4.8f else 2.0f) * u
        val headBobY = sin((p - 0.65f).toDouble()).toFloat() * (if (moving) 2.2f else 1.2f) * u
        val headPitchDeg = sin((p - 0.8f).toDouble()).toFloat() * (if (moving) 3.0f else 1.8f)

        wolfOutlinePaint.strokeWidth = 1.45f * u
        wolfRimPaint.strokeWidth = 1.35f * u

        canvas.save()
        canvas.translate(enemy.x, enemy.y)
        if (!enemy.isFacingRight) {
            canvas.scale(-1f, 1f)
        }

        // 0. Tieň na zemi (rozťahuje sa pri natiahnutom skoku)
        val shadowScale = if (moving) 1f + 0.09f * abs(strideSin) else 1f
        wolfShadowRect.set(
            -35f * u * shadowScale,
            26.5f * u,
            35f * u * shadowScale,
            34.0f * u
        )
        canvas.drawOval(wolfShadowRect, wolfShadowPaint)

        // Jemné obláčiky prachu od zadných labiek pri behu
        if (moving) {
            val dustPhase = ((p / 3.1415927f) % 1f + 1f) % 1f
            val dustAlpha = ((1f - dustPhase) * 95f).toInt().coerceIn(0, 95)
            wolfDustPaint.alpha = dustAlpha
            val dx1 = (-32f - dustPhase * 18f) * u
            val dy1 = (28.5f - dustPhase * 4.5f) * u
            canvas.drawCircle(dx1, dy1, (2.2f + dustPhase * 3.0f) * u, wolfDustPaint)
            val dx2 = (-18f - dustPhase * 14f) * u
            val dy2 = (29.5f - dustPhase * 3.0f) * u
            canvas.drawCircle(dx2, dy2, (1.6f + dustPhase * 2.2f) * u, wolfDustPaint)
        }

        // --- TELO A POHYBLIVÉ ČASTI ---
        canvas.save()
        canvas.translate(0f, bodyBobY)
        canvas.rotate(bodyPitchDeg)

        // 1. Vzdialenejšie končatiny (tmavšie v tieni)
        drawWolfHindLeg(
            canvas = canvas,
            u = u,
            hipX = -19.5f * u,
            hipY = 1.5f * u,
            phase = p + 0.45f,
            moving = moving,
            idleReach = -0.22f,
            legPaint = wolfFarFurPaint,
            lowerPaint = wolfDarkFurPaint
        )
        drawWolfFrontLeg(
            canvas = canvas,
            u = u,
            shoulderX = 18.0f * u,
            shoulderY = 2.5f * u,
            phase = p + 3.1415927f + 0.45f,
            moving = moving,
            idleReach = 0.24f,
            legPaint = wolfFarFurPaint,
            lowerPaint = wolfDarkFurPaint
        )

        // 2. Huňatý chvost horského vlka (nízko nesený, mierne vlnivý, s tmavou špičkou)
        wolfPath.reset()
        wolfPath.moveTo(-23f * u, -4.5f * u)
        wolfPath.quadTo(-38f * u, -4.5f * u + tailSway * 0.45f, -54f * u, 4.5f * u + tailSway * 1.45f)
        wolfPath.quadTo(-48f * u, 11.5f * u + tailSway * 1.15f, -36f * u, 10.5f * u + tailSway * 0.65f)
        wolfPath.quadTo(-29f * u, 8.5f * u + tailSway * 0.25f, -24f * u, 3.5f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfMidFurPaint)

        // Svetlá spodná srsť chvosta
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(-25f * u, 1.5f * u)
        wolfAccentPath.quadTo(-36f * u, 6.5f * u + tailSway * 0.6f, -47f * u, 7.2f * u + tailSway * 1.15f)
        wolfAccentPath.quadTo(-41f * u, 10.8f * u + tailSway * 0.85f, -26f * u, 4.5f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfCreamFurPaint)

        // Tmavý horský chrbát chvosta a čierna špička
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(-23f * u, -4.5f * u)
        wolfAccentPath.quadTo(-38f * u, -4.2f * u + tailSway * 0.45f, -54f * u, 4.5f * u + tailSway * 1.45f)
        wolfAccentPath.quadTo(-49f * u, 8.2f * u + tailSway * 1.25f, -43f * u, 5.2f * u + tailSway * 0.9f)
        wolfAccentPath.quadTo(-34f * u, 0.2f * u + tailSway * 0.4f, -24f * u, -1.0f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfDarkFurPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // 3. Atletický trup horského vlka (hlboký hrudník, vtiahnuté slabiny, svalnaté bedrá)
        wolfPath.reset()
        wolfPath.moveTo(20f * u, -13.0f * u)
        wolfPath.cubicTo(11f * u, -15.5f * u, 2f * u, -11.0f * u, -7f * u, -11.5f * u)
        wolfPath.cubicTo(-16f * u, -12.0f * u, -24f * u, -9.5f * u, -27.5f * u, -2.5f * u)
        wolfPath.cubicTo(-29.5f * u, 3.5f * u, -24.5f * u, 9.0f * u, -18f * u, 8.5f * u)
        wolfPath.cubicTo(-10f * u, 7.0f * u, -4f * u, 6.2f * u, 4f * u, 10.5f * u)
        wolfPath.cubicTo(13f * u, 13.5f * u, 22f * u, 10.5f * u, 26f * u, 2.5f * u)
        wolfPath.quadTo(27f * u, -6.0f * u, 20f * u, -13.0f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfMidFurPaint)

        // Teplý hnedosivý bok (horský tón srsti na rebrách a stehnách)
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(14f * u, -6.5f * u)
        wolfAccentPath.quadTo(0f, -5.0f * u, -19f * u, -5.0f * u)
        wolfAccentPath.quadTo(-25f * u, 0.5f * u, -18f * u, 5.5f * u)
        wolfAccentPath.quadTo(-4f * u, 3.5f * u, 12f * u, 6.0f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfTawnyFurPaint)

        // Krémovo-biele brucho a spodná časť hrudníka
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(-17f * u, 6.5f * u)
        wolfAccentPath.cubicTo(-9f * u, 3.5f * u, -2f * u, 3.5f * u, 7f * u, 6.0f * u)
        wolfAccentPath.quadTo(17f * u, 8.0f * u, 24.5f * u, 1.5f * u)
        wolfAccentPath.cubicTo(21.5f * u, 10.0f * u, 13f * u, 13.0f * u, 4f * u, 10.2f * u)
        wolfAccentPath.cubicTo(-4f * u, 6.2f * u, -10f * u, 7.0f * u, -17f * u, 8.2f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfCreamFurPaint)

        // Tmavé horské sedlo pozdĺž chrbtice s chumáčmi srsti
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(20f * u, -13.0f * u)
        wolfAccentPath.cubicTo(11f * u, -15.5f * u, 2f * u, -11.0f * u, -7f * u, -11.5f * u)
        wolfAccentPath.cubicTo(-16f * u, -12.0f * u, -24f * u, -9.5f * u, -27.2f * u, -2.5f * u)
        wolfAccentPath.lineTo(-22f * u, -3.5f * u)
        wolfAccentPath.lineTo(-17f * u, -5.8f * u)
        wolfAccentPath.lineTo(-12f * u, -4.2f * u)
        wolfAccentPath.lineTo(-6f * u, -6.2f * u)
        wolfAccentPath.lineTo(1f * u, -4.0f * u)
        wolfAccentPath.lineTo(8f * u, -6.8f * u)
        wolfAccentPath.lineTo(14f * u, -5.0f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfDarkFurPaint)

        // Obrys trupu + jemný mesačný odlesk pozdĺž chrbta
        canvas.drawPath(wolfPath, wolfOutlinePaint)
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(18f * u, -13.4f * u)
        wolfAccentPath.cubicTo(10f * u, -15.0f * u, 1f * u, -11.0f * u, -8f * u, -11.3f * u)
        wolfAccentPath.quadTo(-17f * u, -11.5f * u, -23.5f * u, -7.2f * u)
        canvas.drawPath(wolfAccentPath, wolfRimPaint)

        // 4. Bližšie končatiny (osvetlené, so svalnatým stehnom/plecom a svetlým predkolením)
        drawWolfHindLeg(
            canvas = canvas,
            u = u,
            hipX = -21.5f * u,
            hipY = 2.5f * u,
            phase = p,
            moving = moving,
            idleReach = 0.14f,
            legPaint = wolfMidFurPaint,
            lowerPaint = wolfCreamFurPaint
        )
        drawWolfFrontLeg(
            canvas = canvas,
            u = u,
            shoulderX = 14.5f * u,
            shoulderY = 3.5f * u,
            phase = p + 3.1415927f,
            moving = moving,
            idleReach = -0.14f,
            legPaint = wolfSilverFurPaint,
            lowerPaint = wolfCreamFurPaint
        )

        // 5. Hustý zimný krčný golier / hriva horského vlka
        wolfPath.reset()
        wolfPath.moveTo(13f * u, -14.0f * u)
        wolfPath.lineTo(24f * u, -13.5f * u)
        wolfPath.lineTo(28f * u, -2.0f * u)
        wolfPath.lineTo(23.5f * u, 6.5f * u)
        wolfPath.lineTo(16.5f * u, 11.2f * u)
        wolfPath.lineTo(18.0f * u, 6.8f * u)
        wolfPath.lineTo(11.5f * u, 8.8f * u)
        wolfPath.lineTo(14.5f * u, 3.0f * u)
        wolfPath.lineTo(9.5f * u, 2.2f * u)
        wolfPath.lineTo(14.0f * u, -3.5f * u)
        wolfPath.lineTo(10.0f * u, -7.0f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfSilverFurPaint)

        // Svetlý krémový chumáč na hrudi
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(17.5f * u, -3.5f * u)
        wolfAccentPath.lineTo(27.5f * u, -2.0f * u)
        wolfAccentPath.lineTo(23.5f * u, 6.8f * u)
        wolfAccentPath.lineTo(16.5f * u, 11.0f * u)
        wolfAccentPath.lineTo(18.0f * u, 6.5f * u)
        wolfAccentPath.lineTo(13.5f * u, 7.2f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfCreamFurPaint)

        // Tmavá srsť na zátylku
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(13f * u, -14.0f * u)
        wolfAccentPath.lineTo(24f * u, -13.5f * u)
        wolfAccentPath.lineTo(22.5f * u, -7.0f * u)
        wolfAccentPath.lineTo(15.5f * u, -8.0f * u)
        wolfAccentPath.lineTo(11.5f * u, -7.2f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfDarkFurPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // 6. Realistická hlava vlka (s jemným kývaním pri behu)
        canvas.save()
        canvas.translate(23f * u, -10.5f * u + headBobY)
        canvas.rotate(headPitchDeg)

        // Vzdialenejšie špicaté ucho
        wolfPath.reset()
        wolfPath.moveTo(4.5f * u, -7.5f * u)
        wolfPath.lineTo(8.0f * u, -20.0f * u)
        wolfPath.lineTo(11.5f * u, -8.5f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfDarkFurPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // Silueta lebky, líca a dlhého špicatého ňufáka
        wolfPath.reset()
        wolfPath.moveTo(-2.5f * u, -4.5f * u)
        wolfPath.quadTo(4.0f * u, -10.5f * u, 12.5f * u, -7.5f * u) // čelo a nadočnicový oblúk
        wolfPath.lineTo(26.0f * u, -1.5f * u)                       // horná línia ňufáka
        wolfPath.quadTo(28.5f * u, 0.2f * u, 27.0f * u, 2.2f * u)   // špička nosa
        wolfPath.lineTo(22.5f * u, 4.0f * u)                        // horná pera
        wolfPath.lineTo(23.5f * u, 5.2f * u)                        // mierne pootvorená spodná čeľusť
        wolfPath.quadTo(18.0f * u, 7.6f * u, 11.5f * u, 7.0f * u)   // brada
        wolfPath.lineTo(4.0f * u, 9.2f * u)                         // strapaté líce (cheek ruff)
        wolfPath.lineTo(5.2f * u, 5.8f * u)
        wolfPath.lineTo(-1.0f * u, 6.2f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfMidFurPaint)

        // Teplý sivohnedý chrbát nosa a čelo
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(4.5f * u, -8.5f * u)
        wolfAccentPath.lineTo(13.0f * u, -7.0f * u)
        wolfAccentPath.lineTo(25.5f * u, -1.2f * u)
        wolfAccentPath.lineTo(22.0f * u, 1.5f * u)
        wolfAccentPath.lineTo(10.5f * u, -1.5f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfTawnyFurPaint)

        // Charakteristická biela/krémová vlčia maska na lícach a spodnej čeľusti
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(0.5f * u, 1.5f * u)
        wolfAccentPath.quadTo(9.0f * u, -1.5f * u, 16.5f * u, 1.8f * u)
        wolfAccentPath.lineTo(25.0f * u, 2.0f * u)
        wolfAccentPath.lineTo(22.5f * u, 4.0f * u)
        wolfAccentPath.lineTo(23.2f * u, 5.2f * u)
        wolfAccentPath.quadTo(17.5f * u, 7.4f * u, 11.5f * u, 6.8f * u)
        wolfAccentPath.lineTo(4.0f * u, 9.0f * u)
        wolfAccentPath.lineTo(5.0f * u, 5.6f * u)
        wolfAccentPath.lineTo(-0.8f * u, 6.0f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfCreamFurPaint)

        // Tmavá srsť na temene a nad okom
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(-2.0f * u, -4.5f * u)
        wolfAccentPath.quadTo(5.0f * u, -10.5f * u, 13.5f * u, -7.0f * u)
        wolfAccentPath.lineTo(16.0f * u, -4.5f * u)
        wolfAccentPath.quadTo(8.0f * u, -5.0f * u, 0.5f * u, -1.5f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfDarkFurPaint)

        // Obrys hlavy
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // Pootvorená papuľa s bielym tesákom
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(15.5f * u, 4.2f * u)
        wolfAccentPath.lineTo(23.8f * u, 3.5f * u)
        canvas.drawPath(wolfAccentPath, wolfOutlinePaint)

        wolfAccentPath.reset()
        wolfAccentPath.moveTo(21.2f * u, 3.6f * u)
        wolfAccentPath.lineTo(22.6f * u, 3.5f * u)
        wolfAccentPath.lineTo(21.7f * u, 5.9f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfHighlightFurPaint)

        // Čierny vlhký vlčí nos s drobným leskom
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(24.8f * u, -1.5f * u)
        wolfAccentPath.quadTo(28.5f * u, -0.5f * u, 27.6f * u, 2.0f * u)
        wolfAccentPath.lineTo(24.8f * u, 1.8f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfNosePaint)
        canvas.drawCircle(26.4f * u, -0.3f * u, 0.7f * u, wolfHighlightFurPaint)

        // Bližšie špicaté vlčie ucho so svetlým vnútrom
        wolfPath.reset()
        wolfPath.moveTo(-0.5f * u, -6.5f * u)
        wolfPath.lineTo(3.2f * u, -21.0f * u)
        wolfPath.lineTo(8.2f * u, -8.5f * u)
        wolfPath.close()
        canvas.drawPath(wolfPath, wolfFarFurPaint)

        wolfAccentPath.reset()
        wolfAccentPath.moveTo(1.5f * u, -7.8f * u)
        wolfAccentPath.lineTo(3.6f * u, -17.2f * u)
        wolfAccentPath.lineTo(6.6f * u, -9.0f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfInnerEarPaint)
        canvas.drawPath(wolfPath, wolfOutlinePaint)

        // Prenikavé jantárové vlčie oko
        wolfAccentPath.reset()
        wolfAccentPath.moveTo(10.8f * u, -3.2f * u)
        wolfAccentPath.quadTo(13.6f * u, -5.2f * u, 16.0f * u, -2.5f * u)
        wolfAccentPath.quadTo(13.5f * u, -1.2f * u, 10.8f * u, -3.2f * u)
        wolfAccentPath.close()
        canvas.drawPath(wolfAccentPath, wolfNosePaint)
        canvas.drawCircle(13.4f * u, -3.2f * u, 1.55f * u, wolfEyeIrisPaint)
        canvas.drawCircle(13.7f * u, -3.2f * u, 0.75f * u, wolfNosePaint)
        canvas.drawCircle(12.9f * u, -3.7f * u, 0.45f * u, wolfHighlightFurPaint)

        canvas.restore() // koniec hlavy
        canvas.restore() // koniec tela
        canvas.restore() // koniec transformácie vlka
    }

    /**
     * Vykreslí kĺbovú prednú končatinu vlka (plece -> lakeť -> zápästie -> labka).
     */
    private fun drawWolfFrontLeg(
        canvas: Canvas,
        u: Float,
        shoulderX: Float,
        shoulderY: Float,
        phase: Float,
        moving: Boolean,
        idleReach: Float,
        legPaint: Paint,
        lowerPaint: Paint
    ) {
        val reach = if (moving) sin(phase.toDouble()).toFloat() else idleReach
        val tuck = if (moving) maxOf(0f, cos(phase.toDouble()).toFloat()) else 0f

        val elbowX = shoulderX - 3.0f * u + reach * 6.5f * u
        val elbowY = shoulderY + 10.5f * u - tuck * 2.5f * u
        val wristX = elbowX + 1.5f * u + reach * 10.5f * u - tuck * 4.5f * u
        val wristY = elbowY + 11.0f * u - tuck * 5.2f * u
        val pawX = wristX + 3.6f * u + reach * 2.2f * u
        val pawY = wristY + 2.8f * u

        // Horná svalnatá časť končatiny (plece -> lakeť)
        wolfLegPath.reset()
        wolfLegPath.moveTo(shoulderX - 5.2f * u, shoulderY - 2.0f * u)
        wolfLegPath.lineTo(shoulderX + 5.0f * u, shoulderY - 1.5f * u)
        wolfLegPath.lineTo(elbowX + 3.1f * u, elbowY)
        wolfLegPath.lineTo(elbowX - 3.2f * u, elbowY + 0.5f * u)
        wolfLegPath.close()
        canvas.drawPath(wolfLegPath, legPaint)
        canvas.drawPath(wolfLegPath, wolfOutlinePaint)

        // Štíhle predkolenie (lakeť -> zápästie -> labka)
        wolfLegPath.reset()
        wolfLegPath.moveTo(elbowX - 2.7f * u, elbowY - 1.0f * u)
        wolfLegPath.lineTo(elbowX + 2.6f * u, elbowY - 1.0f * u)
        wolfLegPath.lineTo(wristX + 1.9f * u, wristY)
        wolfLegPath.lineTo(pawX + 2.6f * u, pawY)
        wolfLegPath.quadTo(pawX, pawY + 1.8f * u, wristX - 2.0f * u, pawY + 0.6f * u)
        wolfLegPath.lineTo(wristX - 2.1f * u, wristY)
        wolfLegPath.close()
        canvas.drawPath(wolfLegPath, lowerPaint)
        canvas.drawPath(wolfLegPath, wolfOutlinePaint)

        // Tmavá labka s pazúrmi
        canvas.drawCircle(pawX + 0.5f * u, pawY + 0.2f * u, 2.1f * u, wolfDarkFurPaint)
    }

    /**
     * Vykreslí kĺbovú zadnú končatinu vlka (bedro -> koleno -> pätový kĺb -> labka).
     */
    private fun drawWolfHindLeg(
        canvas: Canvas,
        u: Float,
        hipX: Float,
        hipY: Float,
        phase: Float,
        moving: Boolean,
        idleReach: Float,
        legPaint: Paint,
        lowerPaint: Paint
    ) {
        val reach = if (moving) sin(phase.toDouble()).toFloat() else idleReach
        val tuck = if (moving) maxOf(0f, cos(phase.toDouble()).toFloat()) else 0f

        val kneeX = hipX + 4.5f * u + reach * 7.5f * u
        val kneeY = hipY + 8.8f * u - tuck * 2.8f * u
        val hockX = kneeX - 8.2f * u + reach * 4.5f * u
        val hockY = kneeY + 8.0f * u - tuck * 3.5f * u
        val pawX = hockX + 3.8f * u + reach * 7.2f * u
        val pawY = hockY + 9.8f * u - tuck * 2.5f * u

        // Silné vlčie stehno (bedro -> koleno -> pätový kĺb)
        wolfLegPath.reset()
        wolfLegPath.moveTo(hipX - 6.2f * u, hipY - 3.5f * u)
        wolfLegPath.lineTo(hipX + 5.8f * u, hipY - 1.5f * u)
        wolfLegPath.lineTo(kneeX + 3.4f * u, kneeY + 0.5f * u)
        wolfLegPath.lineTo(hockX + 2.4f * u, hockY + 0.5f * u)
        wolfLegPath.lineTo(hockX - 2.6f * u, hockY - 0.5f * u)
        wolfLegPath.quadTo(hipX - 7.5f * u, hipY + 6.5f * u, hipX - 6.2f * u, hipY - 3.5f * u)
        wolfLegPath.close()
        canvas.drawPath(wolfLegPath, legPaint)
        canvas.drawPath(wolfLegPath, wolfOutlinePaint)

        // Spodná časť nohy (pätový kĺb -> labka)
        wolfLegPath.reset()
        wolfLegPath.moveTo(hockX - 2.1f * u, hockY - 1.0f * u)
        wolfLegPath.lineTo(hockX + 2.2f * u, hockY - 0.6f * u)
        wolfLegPath.lineTo(pawX + 2.6f * u, pawY)
        wolfLegPath.quadTo(pawX, pawY + 1.8f * u, pawX - 3.2f * u, pawY + 0.6f * u)
        wolfLegPath.close()
        canvas.drawPath(wolfLegPath, lowerPaint)
        canvas.drawPath(wolfLegPath, wolfOutlinePaint)

        // Tmavá zadná labka
        canvas.drawCircle(pawX + 0.6f * u, pawY + 0.2f * u, 2.1f * u, wolfDarkFurPaint)
    }

    private fun renderMainMenu(canvas: Canvas, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)

        // Titulok hry
        val titlePaint = Paint(pauseTitlePaint).apply { textSize = 72f * scale }
        val titleY = (screenHeight / 2f) - (220f * scale)
        canvas.drawText(LanguageManager.getString(StringKey.MAIN_MENU_TITLE), screenWidth / 2f, titleY, titlePaint)

        // 1. Tlačidlo "ZAČAŤ NOVÚ HRU"
        val startRect = getMainMenuStartBtnRect(screenWidth, screenHeight)
        canvas.drawRoundRect(startRect, 22f * scale, 22f * scale, retryBtnPaint)
        val startTextPaint = Paint(retryBtnTextPaint).apply { textSize = 36f * scale }
        canvas.drawText(
            LanguageManager.getString(StringKey.START_GAME_BUTTON),
            startRect.centerX(),
            startRect.centerY() + (12f * scale),
            startTextPaint
        )

        // 2. Tlačidlo "UKONČIŤ"
        val exitRect = getMainMenuExitBtnRect(screenWidth, screenHeight)
        val exitBgPaint = Paint().apply { color = Color.parseColor("#C62828"); style = Paint.Style.FILL }
        canvas.drawRoundRect(exitRect, 22f * scale, 22f * scale, exitBgPaint)
        val exitTextPaint = Paint(retryBtnTextPaint).apply { textSize = 36f * scale }
        canvas.drawText(
            LanguageManager.getString(StringKey.EXIT_GAME_BUTTON),
            exitRect.centerX(),
            exitRect.centerY() + (12f * scale),
            exitTextPaint
        )
    }

    companion object {
        fun getMainMenuStartBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val btnWidth = 540f * scale
            val btnHeight = 115f * scale
            val cx = screenWidth / 2f
            val cy = (screenHeight / 2f) - (30f * scale)
            return RectF(cx - btnWidth / 2f, cy - btnHeight / 2f, cx + btnWidth / 2f, cy + btnHeight / 2f)
        }

        fun getMainMenuExitBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val btnWidth = 540f * scale
            val btnHeight = 115f * scale
            val cx = screenWidth / 2f
            val cy = (screenHeight / 2f) + (110f * scale)
            return RectF(cx - btnWidth / 2f, cy - btnHeight / 2f, cx + btnWidth / 2f, cy + btnHeight / 2f)
        }

        fun getLevelUpCardRect(index: Int, screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardWidth = 320f * scale
            val cardHeight = 440f * scale
            val spacing = 20f * scale

            val totalWidth = (3 * cardWidth) + (2 * spacing)
            val startX = (screenWidth - totalWidth) / 2f
            val cardTop = (screenHeight / 2f) - (120f * scale)

            val left = startX + (index * (cardWidth + spacing))
            return RectF(left, cardTop, left + cardWidth, cardTop + cardHeight)
        }

        fun getSettingsLangOptionRect(index: Int, screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = 560f * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 460f * scale
            val btnHeight = 55f * scale
            val btnLeft = (screenWidth - btnWidth) / 2f
            val startTop = cardTop + (160f * scale)
            val spacing = 12f * scale
            val btnTop = startTop + index * (btnHeight + spacing)
            return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        }

        fun getSettingsBackBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = 560f * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 320f * scale
            val btnHeight = 60f * scale
            val btnLeft = (screenWidth - btnWidth) / 2f
            val btnTop = cardTop + (445f * scale)
            return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        }

        fun getRestartConfirmYesBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = 440f * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 270f * scale
            val btnHeight = 90f * scale
            val spacing = 24f * scale
            val startX = screenWidth / 2f - btnWidth - (spacing / 2f)
            val btnTop = cardTop + (290f * scale)
            return RectF(startX, btnTop, startX + btnWidth, btnTop + btnHeight)
        }

        fun getRestartConfirmNoBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = 440f * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 270f * scale
            val btnHeight = 90f * scale
            val spacing = 24f * scale
            val startX = screenWidth / 2f + (spacing / 2f)
            val btnTop = cardTop + (290f * scale)
            return RectF(startX, btnTop, startX + btnWidth, btnTop + btnHeight)
        }

        fun getHudPauseBtnRect(screenWidth: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val hpBannerWidth = 270f * scale
            val timeBannerWidth = 260f * scale
            val xpBannerWidth = 270f * scale
            val pauseButtonWidth = 90f * scale
            val bannerHeight = 100f * scale
            val spacing = 10f * scale
            val top = 160f * scale

            val totalWidth = hpBannerWidth + spacing + timeBannerWidth + spacing + xpBannerWidth + spacing + pauseButtonWidth
            val startLeft = (screenWidth - totalWidth) / 2f
            val timeBannerLeft = startLeft + hpBannerWidth + spacing
            val xpBannerLeft = timeBannerLeft + timeBannerWidth + spacing
            val pauseBannerLeft = xpBannerLeft + xpBannerWidth + spacing

            val margin = 14f * scale
            return RectF(
                pauseBannerLeft - margin,
                top - margin,
                pauseBannerLeft + pauseButtonWidth + margin,
                top + bannerHeight + margin
            )
        }

        fun getPauseResumeBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = 440f * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 500f * scale
            val btnHeight = 70f * scale
            val btnLeft = (screenWidth - btnWidth) / 2f
            val btnTop = cardTop + (170f * scale)
            return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        }

        fun getPauseRestartBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = 440f * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 500f * scale
            val btnHeight = 70f * scale
            val btnLeft = (screenWidth - btnWidth) / 2f
            val btnTop = cardTop + (255f * scale)
            return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        }

        fun getPauseExitBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = 440f * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 500f * scale
            val btnHeight = 70f * scale
            val btnLeft = (screenWidth - btnWidth) / 2f
            val btnTop = cardTop + (340f * scale)
            return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        }

        fun getMainMenuConfirmYesBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = 420f * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 240f * scale
            val btnHeight = 85f * scale
            val spacing = 24f * scale
            val startX = screenWidth / 2f - btnWidth - (spacing / 2f)
            val btnTop = cardTop + (280f * scale)
            return RectF(startX, btnTop, startX + btnWidth, btnTop + btnHeight)
        }

        fun getMainMenuConfirmNoBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = 420f * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 240f * scale
            val btnHeight = 85f * scale
            val spacing = 24f * scale
            val startX = screenWidth / 2f + (spacing / 2f)
            val btnTop = cardTop + (280f * scale)
            return RectF(startX, btnTop, startX + btnWidth, btnTop + btnHeight)
        }

        fun getGameOverRetryBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = 440f * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 440f * scale
            val btnHeight = 85f * scale
            val btnLeft = (screenWidth - btnWidth) / 2f
            val btnTop = cardTop + (280f * scale)
            return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        }
    }
}
