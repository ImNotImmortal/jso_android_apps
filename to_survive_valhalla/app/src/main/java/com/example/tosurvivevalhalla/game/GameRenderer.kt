package com.example.tosurvivevalhalla.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.tosurvivevalhalla.enemies.Enemy
import com.example.tosurvivevalhalla.enemies.alphawildwolfboss.AlphaWildWolfBoss
import com.example.tosurvivevalhalla.enemies.alphawildwolfboss.AlphaWildWolfBossRenderer
import com.example.tosurvivevalhalla.enemies.aurochs.TundraAurochs
import com.example.tosurvivevalhalla.enemies.aurochs.TundraAurochsRenderer
import com.example.tosurvivevalhalla.enemies.jotunnaurochsboss.JotunnAurochsBoss
import com.example.tosurvivevalhalla.enemies.jotunnaurochsboss.JotunnAurochsBossRenderer
import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.enemies.walkingtree.WalkingTreeRenderer
import com.example.tosurvivevalhalla.enemies.walkingtreeboss.WalkingTreeBoss
import com.example.tosurvivevalhalla.enemies.walkingtreeboss.WalkingTreeBossRenderer
import com.example.tosurvivevalhalla.enemies.wildwolf.WildWolf
import com.example.tosurvivevalhalla.enemies.wildwolf.WildWolfRenderer
import com.example.tosurvivevalhalla.equipment.active.bow.Arrow
import com.example.tosurvivevalhalla.equipment.active.bow.BowRenderer
import com.example.tosurvivevalhalla.equipment.active.chainlightning.ChainLightningBoltEffect
import com.example.tosurvivevalhalla.equipment.active.chainlightning.ChainLightningRenderer
import com.example.tosurvivevalhalla.equipment.active.fallingaxe.FallingAxeProjectile
import com.example.tosurvivevalhalla.equipment.active.fallingaxe.FallingAxeRenderer
import com.example.tosurvivevalhalla.equipment.active.fireball.FireballProjectile
import com.example.tosurvivevalhalla.equipment.active.fireball.FireballRenderer
import com.example.tosurvivevalhalla.equipment.active.flamespheres.FlameSpheresRenderer
import com.example.tosurvivevalhalla.equipment.active.mjolnir.MjolnirProjectile
import com.example.tosurvivevalhalla.equipment.active.mjolnir.MjolnirRenderer
import com.example.tosurvivevalhalla.equipment.active.sword.SwordRenderer
import com.example.tosurvivevalhalla.equipment.active.sword.SwordSlashEffect
import com.example.tosurvivevalhalla.equipment.active.throwingaxe.ThrowingAxeProjectile
import com.example.tosurvivevalhalla.equipment.active.throwingaxe.ThrowingAxeRenderer
import com.example.tosurvivevalhalla.equipment.active.throwingaxe.ThrowingAxeState
import com.example.tosurvivevalhalla.equipment.active.thunderstrike.ThunderstrikeEffect
import com.example.tosurvivevalhalla.equipment.active.thunderstrike.ThunderstrikeRenderer
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.player.Player
import com.example.tosurvivevalhalla.player.PlayerRenderer
import com.example.tosurvivevalhalla.progression.XpOrbType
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

    // Vykresľovače hrdinu, nepriateľov a útokov (umiestnené v príslušných zložkách)
    private val playerRenderer = PlayerRenderer()
    private val walkingTreeRenderer = WalkingTreeRenderer()
    private val walkingTreeBossRenderer = WalkingTreeBossRenderer()
    private val wildWolfRenderer = WildWolfRenderer()
    private val alphaWildWolfBossRenderer = AlphaWildWolfBossRenderer()
    private val tundraAurochsRenderer = TundraAurochsRenderer()
    private val jotunnAurochsBossRenderer = JotunnAurochsBossRenderer()

    // Predalokované náhľadové inštancie 6 nepriateľov pre ikonky v modale Test Settings (nulová alokácia)
    private val previewWalkingTree = WalkingTree().apply { isFacingRight = true; isMoving = false; animTime = 0.4f }
    private val previewWildWolf = WildWolf().apply { isFacingRight = true; isMoving = false; animTime = 0.6f }
    private val previewTundraAurochs = TundraAurochs().apply { isFacingRight = true; isMoving = false; animTime = 0.5f }
    private val previewWalkingTreeBoss = WalkingTreeBoss().apply { isFacingRight = true; isMoving = false; animTime = 0.4f }
    private val previewAlphaWildWolfBoss = AlphaWildWolfBoss().apply { isFacingRight = true; isMoving = false; animTime = 0.6f }
    private val previewJotunnAurochsBoss = JotunnAurochsBoss().apply { isFacingRight = true; isMoving = false; animTime = 0.5f }

    private val bowRenderer = BowRenderer()
    private val chainLightningRenderer = ChainLightningRenderer()
    private val fallingAxeRenderer = FallingAxeRenderer()
    private val fireballRenderer = FireballRenderer()
    private val flameSpheresRenderer = FlameSpheresRenderer()
    private val mjolnirRenderer = MjolnirRenderer()
    private val swordRenderer = SwordRenderer()
    private val throwingAxeRenderer = ThrowingAxeRenderer()
    private val thunderstrikeRenderer = ThunderstrikeRenderer()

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

        val enemySpriteSize = 110f * scale

        // 1b. Hnijúca zelená dymová aura bossov, pripravovaných/aktívnych stien z chápadiel, dopadnutých kusov dreva a šípky rozbehu Alfa Wild Wolf
        for (enemy in gameState.enemySpawner.enemies) {
            if (!enemy.isAlive) continue
            if (enemy is WalkingTreeBoss) {
                walkingTreeBossRenderer.drawRotAura(canvas, enemy, gameState.survivalTimeSeconds)
                walkingTreeBossRenderer.drawTentacleWallCastTelegraph(
                    canvas,
                    enemy,
                    cameraX,
                    cameraY,
                    width,
                    height,
                    gameState.survivalTimeSeconds
                )
            }
            if (enemy is AlphaWildWolfBoss) {
                alphaWildWolfBossRenderer.drawChargeTelegraph(
                    canvas,
                    enemy,
                    gameState.survivalTimeSeconds,
                    enemySpriteSize
                )
            }
            if (enemy is JotunnAurochsBoss) {
                jotunnAurochsBossRenderer.drawGroundEffects(
                    canvas,
                    enemy,
                    gameState.survivalTimeSeconds,
                    enemySpriteSize
                )
            }
        }
        for (wall in gameState.tentacleWalls) {
            walkingTreeBossRenderer.drawTentacleWallAura(
                canvas,
                wall,
                cameraX,
                cameraY,
                width,
                height,
                gameState.survivalTimeSeconds
            )
        }
        for (woodAttack in gameState.rottingWoodAttacks) {
            walkingTreeBossRenderer.drawRottingWoodGroundLayer(canvas, woodAttack, gameState.survivalTimeSeconds)
        }

        // 1c. Pevné nekonečné steny z chápadiel bossa (bariéry, cez ktoré hráč nemôže prejsť)
        for (wall in gameState.tentacleWalls) {
            walkingTreeBossRenderer.drawTentacleWallBody(
                canvas,
                wall,
                cameraX,
                cameraY,
                width,
                height,
                gameState.survivalTimeSeconds
            )
        }

        // 2. Vykreslenie Nepriateľov (Walking Tree, Wild wolf, Walking Tree Boss, ...)
        for (enemy in gameState.enemySpawner.enemies) {
            if (!enemy.isAlive) continue

            when (enemy.typeId) {
                WildWolf.Config.typeId -> wildWolfRenderer.drawWildWolf(canvas, enemy, enemySpriteSize)
                TundraAurochs.Config.typeId -> tundraAurochsRenderer.drawTundraAurochs(canvas, enemy, enemySpriteSize)
                AlphaWildWolfBoss.Config.typeId -> alphaWildWolfBossRenderer.drawAlphaWildWolfBoss(
                    canvas,
                    enemy,
                    enemySpriteSize
                )
                JotunnAurochsBoss.Config.typeId -> jotunnAurochsBossRenderer.drawJotunnAurochsBoss(
                    canvas,
                    enemy,
                    enemySpriteSize,
                    gameState.survivalTimeSeconds
                )
                WalkingTreeBoss.Config.typeId -> walkingTreeBossRenderer.drawWalkingTreeBoss(
                    canvas,
                    enemy,
                    enemySpriteSize,
                    gameState.survivalTimeSeconds
                )
                else -> walkingTreeRenderer.drawWalkingTree(canvas, enemy, enemySpriteSize)
            }
        }

        // 3. Vykreslenie XP guličiek (klasická tyrkysová vs. červená boss level-up gulička)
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
        val redXpOrbPaint = Paint().apply {
            color = Color.parseColor("#FF2424")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val redXpOrbGlowPaint = Paint().apply {
            color = Color.parseColor("#77FF1E1E")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val redXpOrbCorePaint = Paint().apply {
            color = Color.parseColor("#FFFFB3B3")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        for (orb in gameState.xpOrbs) {
            if (orb.type == XpOrbType.LEVEL_UP_RED) {
                canvas.drawCircle(orb.x, orb.y, orb.radius * 2.2f, redXpOrbGlowPaint)
                canvas.drawCircle(orb.x, orb.y, orb.radius, redXpOrbPaint)
                canvas.drawCircle(orb.x - orb.radius * 0.25f, orb.y - orb.radius * 0.25f, orb.radius * 0.35f, redXpOrbCorePaint)
            } else {
                canvas.drawCircle(orb.x, orb.y, orb.radius * 2f, xpOrbGlowPaint)
                canvas.drawCircle(orb.x, orb.y, orb.radius, xpOrbPaint)
            }
        }

        // 4. Vykreslenie Vikingského lukostrelca (VYCENTROVANÉHO UPROSTRED OBRAZOVKY)
        val playerSpriteSize = 128f * scale
        playerRenderer.drawVikingArcher(canvas, player, playerSpriteSize)

        // 4b. Vykreslenie letiacich kusov hnijúceho dreva (vrhnutých bossom vzduchom)
        for (woodAttack in gameState.rottingWoodAttacks) {
            walkingTreeBossRenderer.drawFlyingRottingWood(canvas, woodAttack)
        }

        // 5a. Vykreslenie Šípov z Luku
        for (arrow in gameState.bow.arrows) {
            if (!arrow.isActive) continue
            bowRenderer.drawProjectile(canvas, arrow, scale)
        }

        // 5b. Vykreslenie Vrhacích Sekier
        for (axe in gameState.throwingAxe.projectiles) {
            if (!axe.isActive) continue
            throwingAxeRenderer.drawProjectile(canvas, axe, scale)
        }

        // 5c. Vykreslenie Seknutí Mečom
        for (slash in gameState.sword.slashEffects) {
            if (!slash.isActive) continue
            swordRenderer.drawSlashEffect(canvas, slash, scale)
        }

        // 5d. Vykreslenie Rotujúcich Plamenných Sfér v Orbite
        flameSpheresRenderer.drawFlameSpheres(canvas, gameState.flameSpheres, player, scale)

        // 5e. Vykreslenie Mjolnir Kladív
        for (hammer in gameState.mjolnir.projectiles) {
            if (!hammer.isActive) continue
            mjolnirRenderer.drawProjectile(canvas, hammer, scale)
        }

        // 5f. Vykreslenie Padajúcich Sekier (Valkýrsky Labrys)
        for (axe in gameState.fallingAxe.projectiles) {
            if (!axe.isActive) continue
            fallingAxeRenderer.drawProjectile(canvas, axe, scale)
        }

        // 5g. Vykreslenie Letiacich Ohnivých Gulí
        for (fireball in gameState.fireball.projectiles) {
            if (!fireball.isActive) continue
            fireballRenderer.drawProjectile(canvas, fireball, scale)
        }

        // Plamienky na zapálených nepriateľoch (Burn DoT)
        for (entry in gameState.fireball.burningEnemies) {
            val enemy = entry.key
            if (enemy.isAlive) {
                fireballRenderer.drawBurningEnemyFlame(
                    canvas = canvas,
                    x = enemy.x,
                    y = enemy.y - enemy.radius - 2f * scale,
                    scale = scale,
                    timeSec = gameState.survivalTimeSeconds,
                    seed = System.identityHashCode(enemy)
                )
            }
        }

        // 5h. Vykreslenie Elektrických Reťazových Bleskov
        for (bolt in gameState.chainLightning.boltEffects) {
            if (!bolt.isActive) continue
            chainLightningRenderer.drawBolt(canvas, bolt, scale)
        }

        // 5h2. Vykreslenie Thunderstrike
        for (strike in gameState.thunderstrike.strikeEffects) {
            if (!strike.isActive) continue
            thunderstrikeRenderer.drawStrikeEffect(canvas, strike, scale)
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

        // 9. Modálne okná pre Hlavné Menu, Level Up, Potvrdenie reštartu, Potvrdenie návratu do menu, Test Settings, Pauzu a Game Over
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
        } else if (gameState.isTestSettingsOpen) {
            renderTestSettingsModal(canvas, gameState, width, height)
        } else if (gameState.isPaused) {
            renderPauseModal(canvas, gameState, width, height)
        }
    }

    private fun renderHUD(canvas: Canvas, gameState: GameState, screenWidth: Float) {
        val player = gameState.player
        val layout = TopHudConfig.calculateLayout(screenWidth)
        val scale = layout.scale
        val top = layout.top
        val bannerHeight = layout.bannerHeight

        // --- 1. SURVIVAL TIME (PRESNÝ STRED OBRAZOVKY) ---
        canvas.drawRoundRect(layout.timeRect, 18f * scale, 18f * scale, hudBgPaint)

        val seconds = gameState.survivalTimeSeconds.toInt()
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        val timeString = String.format(Locale.getDefault(), "%02d:%02d", minutes, remainingSeconds)

        val timeTextPaint = Paint(textPaint).apply { textSize = TopHudConfig.FONT_SIZE_TIME_TEXT * scale }
        canvas.drawText(timeString, layout.timeRect.centerX(), top + (bannerHeight * 0.68f), timeTextPaint)

        // --- 2. ŽIVOTY (VĽAVO OD ČASU) ---
        canvas.drawRoundRect(layout.hpRect, 18f * scale, 18f * scale, hudBgPaint)

        val barMarginX = 18f * scale
        val barTop = top + (20f * scale)
        val barHeight = bannerHeight - (40f * scale)
        val barWidth = layout.hpBannerWidth - (barMarginX * 2)
        val hpRatio = (player.hp / player.maxHp).coerceIn(0f, 1f)

        val bgBarRect = RectF(layout.hpRect.left + barMarginX, barTop, layout.hpRect.left + barMarginX + barWidth, barTop + barHeight)
        val fillBarRect = RectF(layout.hpRect.left + barMarginX, barTop, layout.hpRect.left + barMarginX + (barWidth * hpRatio), barTop + barHeight)

        canvas.drawRoundRect(bgBarRect, 8f * scale, 8f * scale, hpBgPaint)
        if (hpRatio > 0f) {
            canvas.drawRoundRect(fillBarRect, 8f * scale, 8f * scale, hpFillPaint)
        }

        val hpText = "${player.hp.toInt()} / ${player.maxHp.toInt()}"
        val hpTextPaint = Paint(labelPaint).apply {
            color = Color.parseColor("#FFFFFF")
            textSize = TopHudConfig.FONT_SIZE_HP_TEXT * scale
            isFakeBoldText = true
        }
        canvas.drawText(hpText, layout.hpRect.centerX(), barTop + (barHeight * 0.65f), hpTextPaint)

        // --- 3. XP BAR & LEVEL (VPRAVO OD ČASU - ROVNAKÁ DĹŽKA AKO HP BAR) ---
        canvas.drawRoundRect(layout.xpRect, 18f * scale, 18f * scale, hudBgPaint)

        val xpBarTop = top + (20f * scale)
        val xpBarHeight = bannerHeight - (40f * scale)
        val xpBarWidth = layout.xpBannerWidth - (barMarginX * 2)

        val xpRatio = (player.xp.toFloat() / player.xpToNextLevel.toFloat()).coerceIn(0f, 1f)
        val xpBgBarRect = RectF(layout.xpRect.left + barMarginX, xpBarTop, layout.xpRect.left + barMarginX + xpBarWidth, xpBarTop + xpBarHeight)
        val xpFillBarRect = RectF(layout.xpRect.left + barMarginX, xpBarTop, layout.xpRect.left + barMarginX + (xpBarWidth * xpRatio), xpBarTop + xpBarHeight)

        canvas.drawRoundRect(xpBgBarRect, 8f * scale, 8f * scale, xpBgPaint)
        if (xpRatio > 0f) {
            canvas.drawRoundRect(xpFillBarRect, 8f * scale, 8f * scale, xpFillPaint)
        }

        val xpText = "${player.xp} / ${player.xpToNextLevel} XP"
        val xpTextPaint = Paint(labelPaint).apply {
            color = Color.parseColor("#FFFFFF")
            textSize = TopHudConfig.FONT_SIZE_XP_TEXT * scale
            isFakeBoldText = true
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText(xpText, layout.xpRect.left + barMarginX + (10f * scale), barTop + (barHeight * 0.65f), xpTextPaint)

        val levelText = "LVL ${player.level}"
        val levelTextPaint = Paint(labelPaint).apply {
            color = Color.parseColor("#00E5FF")
            textSize = TopHudConfig.FONT_SIZE_LEVEL_TEXT * scale
            isFakeBoldText = true
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(levelText, layout.xpRect.right - barMarginX - (8f * scale), barTop + (barHeight * 0.65f), levelTextPaint)

        // --- 4. TLAČIDLO PAUZA (VPRAVO OD XP BARU) ---
        canvas.drawRoundRect(layout.pauseRect, 18f * scale, 18f * scale, hudBgPaint)

        val pauseBarWidth = 8f * scale
        val pauseBarHeight = 38f * scale
        val pauseBarSpacing = 6f * scale
        val totalPauseWidth = (pauseBarWidth * 2) + pauseBarSpacing
        val pauseStartX = layout.pauseRect.centerX() - (totalPauseWidth / 2f)
        val pauseStartY = layout.pauseRect.centerY() - (pauseBarHeight / 2f)

        val pauseBarPaint = Paint().apply {
            color = Color.parseColor("#F5E6C8")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val leftBarRect = RectF(pauseStartX, pauseStartY, pauseStartX + pauseBarWidth, pauseStartY + pauseBarHeight)
        val rightBarRect = RectF(pauseStartX + pauseBarWidth + pauseBarSpacing, pauseStartY, pauseStartX + (pauseBarWidth * 2) + pauseBarSpacing, pauseStartY + pauseBarHeight)

        canvas.drawRoundRect(leftBarRect, 3f * scale, 3f * scale, pauseBarPaint)
        canvas.drawRoundRect(rightBarRect, 3f * scale, 3f * scale, pauseBarPaint)

        // --- 5. BOSS HP BARY POD HORNÝM UI (AK SÚ BOSSOVIA AKTÍVNI A ŽIVÍ) ---
        renderTopBossHealthBars(canvas, gameState, screenWidth)
    }

    private fun renderTopBossHealthBars(canvas: Canvas, gameState: GameState, screenWidth: Float) {
        val activeBosses = gameState.enemySpawner.enemies.filter { it.isBoss && it.isAlive }
        if (activeBosses.isEmpty()) return

        for ((index, boss) in activeBosses.withIndex()) {
            val bossLayout = TopHudConfig.calculateBossBarLayout(screenWidth, index)
            val scale = bossLayout.scale
            val rect = bossLayout.rect

            val bossName = if (boss.name.isNotEmpty()) {
                boss.name
            } else if (boss is WalkingTreeBoss) {
                WalkingTreeBoss.BOSS_NAME
            } else if (boss is AlphaWildWolfBoss) {
                AlphaWildWolfBoss.BOSS_NAME
            } else if (boss is JotunnAurochsBoss) {
                JotunnAurochsBoss.BOSS_NAME
            } else {
                "BOSS ${index + 1}"
            }

            val cardMargin = 8f * scale
            val cardTop = rect.top - (28f * scale)
            val cardRect = RectF(rect.left - cardMargin, cardTop, rect.right + cardMargin, rect.bottom + cardMargin)
            canvas.drawRoundRect(cardRect, 10f * scale, 10f * scale, hudBgPaint)

            val namePaint = Paint(labelPaint).apply {
                color = Color.parseColor("#FFD700")
                textSize = TopHudConfig.FONT_SIZE_BOSS_NAME * scale
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(bossName.uppercase(Locale.getDefault()), rect.centerX(), rect.top - (6f * scale), namePaint)

            val barBorderPaint = Paint().apply {
                color = Color.parseColor("#1E293B")
                style = Paint.Style.STROKE
                strokeWidth = 3f * scale
                isAntiAlias = true
            }

            val bossHpBgPaint = Paint().apply {
                color = Color.parseColor("#2B0A0A")
                style = Paint.Style.FILL
                isAntiAlias = true
            }

            val bossHpFillPaint = Paint().apply {
                color = Color.parseColor("#DC2626")
                style = Paint.Style.FILL
                isAntiAlias = true
            }

            val hpRatio = (boss.hp.toFloat() / boss.maxHp.toFloat()).coerceIn(0f, 1f)
            val cornerRadius = 6f * scale

            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, bossHpBgPaint)
            if (hpRatio > 0f) {
                val fillRect = RectF(rect.left, rect.top, rect.left + (rect.width() * hpRatio), rect.bottom)
                canvas.drawRoundRect(fillRect, cornerRadius, cornerRadius, bossHpFillPaint)
            }
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, barBorderPaint)

            val hpText = "${boss.hp} / ${boss.maxHp}"
            val hpTextPaint = Paint(labelPaint).apply {
                color = Color.parseColor("#FFFFFF")
                textSize = TopHudConfig.FONT_SIZE_BOSS_HP_TEXT * scale
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(hpText, rect.centerX(), rect.centerY() + (5f * scale), hpTextPaint)
        }
    }

    private fun renderActionBars(canvas: Canvas, gameState: GameState, screenWidth: Float, screenHeight: Float) {
        val cols = BottomBarConfig.COLS
        val rows = BottomBarConfig.ROWS
        val cornerRadius = BottomBarConfig.SLOT_CORNER_RADIUS
        val iconPadding = BottomBarConfig.ICON_PADDING

        val slotBorder = Paint().apply {
            color = Color.parseColor(BottomBarConfig.COLOR_SLOT_BORDER)
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }

        val activeSlotBorder = Paint().apply {
            color = Color.parseColor(BottomBarConfig.COLOR_ACTIVE_SLOT_BORDER)
            style = Paint.Style.STROKE
            strokeWidth = 4f
            isAntiAlias = true
        }

        val levelTextPaint = Paint().apply {
            color = Color.parseColor(BottomBarConfig.COLOR_LEVEL_TEXT)
            textSize = BottomBarConfig.FONT_SIZE_LEVEL_TEXT
            isFakeBoldText = true
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }

        val cooldownOverlayPaint = Paint().apply {
            color = Color.parseColor(BottomBarConfig.COLOR_COOLDOWN_OVERLAY)
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val cooldownTextPaint = Paint().apply {
            color = Color.parseColor(BottomBarConfig.COLOR_COOLDOWN_TEXT)
            textSize = BottomBarConfig.FONT_SIZE_COOLDOWN_TEXT
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        val unlockedWeapons = gameState.getOrderedUnlockedWeapons()

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val slotRect = BottomBarConfig.getSlotRect(r, c, screenWidth, screenHeight)

                if (r == 0) {
                    // 1. Riadok: Aktívne zbrane
                    if (c < unlockedWeapons.size) {
                        val (equipment, upgradeType) = unlockedWeapons[c]
                        canvas.drawRoundRect(slotRect, cornerRadius, cornerRadius, hudBgPaint)
                        canvas.drawRoundRect(slotRect, cornerRadius, cornerRadius, activeSlotBorder)

                        // Vykreslenie ikonky zbrane
                        val iconRect = RectF(
                            slotRect.left + iconPadding,
                            slotRect.top + iconPadding,
                            slotRect.right - iconPadding,
                            slotRect.bottom - iconPadding,
                        )
                        drawUpgradeIcon(canvas, upgradeType, iconRect)

                        // Rotujúci tieň (Clockwise Sweep) a transparentné číslo odpočtu cooldownu
                        val remCd = equipment.remainingCooldown
                        val cdFrac = equipment.cooldownFraction

                        if (remCd > 0.01f && cdFrac > 0.001f) {
                            canvas.save()
                            val clipPath = Path().apply {
                                addRoundRect(slotRect, cornerRadius, cornerRadius, Path.Direction.CW)
                            }
                            canvas.clipPath(clipPath)

                            val startAngle = -90f + 360f * (1f - cdFrac)
                            val sweepAngle = 360f * cdFrac
                            val arcBounds = RectF(
                                slotRect.centerX() - slotRect.width(),
                                slotRect.centerY() - slotRect.height(),
                                slotRect.centerX() + slotRect.width(),
                                slotRect.centerY() + slotRect.height(),
                            )
                            canvas.drawArc(arcBounds, startAngle, sweepAngle, true, cooldownOverlayPaint)
                            canvas.restore()

                            val cdText = String.format(Locale.US, "%.1f", remCd)
                            canvas.drawText(cdText, slotRect.centerX(), slotRect.centerY() + 11f, cooldownTextPaint)
                        }

                        val lvlStr = "L${equipment.level}"
                        canvas.drawText(lvlStr, slotRect.right - 8f, slotRect.bottom - 8f, levelTextPaint)
                    } else {
                        canvas.drawRoundRect(slotRect, cornerRadius, cornerRadius, hudBgPaint)
                        canvas.drawRoundRect(slotRect, cornerRadius, cornerRadius, slotBorder)
                    }
                } else {
                    // 2. Riadok: Pasívne zbrane / výbava (vyhradené pre budúce pasívne schopnosti)
                    canvas.drawRoundRect(slotRect, cornerRadius, cornerRadius, hudBgPaint)
                    canvas.drawRoundRect(slotRect, cornerRadius, cornerRadius, slotBorder)
                }
            }
        }
    }

    private fun renderPauseModal(canvas: Canvas, gameState: GameState, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val isTestMode = gameState.isTestGameMode
        val cardWidth = 600f * scale
        val cardHeight = (if (isTestMode) 525f else 440f) * scale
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
        val resumeRect = getPauseResumeBtnRect(screenWidth, screenHeight, isTestMode)
        canvas.drawRoundRect(resumeRect, 18f * scale, 18f * scale, retryBtnPaint)
        canvas.drawText(LanguageManager.getString(StringKey.RESUME_BUTTON), resumeRect.centerX(), resumeRect.centerY() + (12f * scale), btnTextPaint)

        // 2. TEST SETTINGS (len v režime Test hra) -> Otvorí modal výberu spawnovania nepriateľov
        if (isTestMode) {
            val testSettingsRect = getPauseTestSettingsBtnRect(screenWidth, screenHeight)
            val testSettingsBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0284C7")
                style = Paint.Style.FILL
            }
            val testSettingsTextPaint = Paint(retryBtnTextPaint).apply {
                color = Color.parseColor("#FFFFFF")
                textSize = 36f * scale
            }
            canvas.drawRoundRect(testSettingsRect, 18f * scale, 18f * scale, testSettingsBgPaint)
            canvas.drawText(
                LanguageManager.getString(StringKey.TEST_SETTINGS_BUTTON),
                testSettingsRect.centerX(),
                testSettingsRect.centerY() + (12f * scale),
                testSettingsTextPaint
            )
        }

        // 3. REŠTART (RESTART) -> Vyhodí potvrdzovací modal na reštart
        val restartRect = getPauseRestartBtnRect(screenWidth, screenHeight, isTestMode)
        val restartBgPaint = Paint().apply { color = Color.parseColor("#C62828"); style = Paint.Style.FILL }
        canvas.drawRoundRect(restartRect, 18f * scale, 18f * scale, restartBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.RESTART_BUTTON), restartRect.centerX(), restartRect.centerY() + (12f * scale), btnTextPaint)

        // 4. UKONČIŤ HRU / HLAVNÉ MENU -> Vyhodí potvrdzovací modal na návrat do menu
        val exitRect = getPauseExitBtnRect(screenWidth, screenHeight, isTestMode)
        val exitBgPaint = Paint().apply { color = Color.parseColor("#37474F"); style = Paint.Style.FILL }
        canvas.drawRoundRect(exitRect, 18f * scale, 18f * scale, exitBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.EXIT_GAME_BUTTON), exitRect.centerX(), exitRect.centerY() + (12f * scale), btnTextPaint)
    }

    private fun renderTestSettingsModal(canvas: Canvas, gameState: GameState, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val scale = getTestSettingsScale(screenWidth, screenHeight)
        val cardWidth = TEST_SETTINGS_CARD_WIDTH * scale
        val cardHeight = TEST_SETTINGS_CARD_HEIGHT * scale
        val cardLeft = (screenWidth - cardWidth) / 2f
        val cardTop = (screenHeight - cardHeight) / 2f

        val cardRect = RectF(cardLeft, cardTop, cardLeft + cardWidth, cardTop + cardHeight)
        canvas.drawRoundRect(cardRect, 24f * scale, 24f * scale, hudBgPaint)

        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            style = Paint.Style.STROKE
            strokeWidth = 3f * scale
        }
        canvas.drawRoundRect(cardRect, 24f * scale, 24f * scale, cardBorderPaint)

        val titlePaint = Paint(pauseTitlePaint).apply { textSize = 44f * scale }
        val subTitlePaint = Paint(textPaint).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 23f * scale
        }
        val sectionPaint = Paint(labelPaint).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 21f * scale
            textAlign = Paint.Align.LEFT
        }

        canvas.drawText(LanguageManager.getString(StringKey.TEST_SETTINGS_TITLE), screenWidth / 2f, cardTop + (58f * scale), titlePaint)
        canvas.drawText(LanguageManager.getString(StringKey.TEST_SETTINGS_SUBTITLE), screenWidth / 2f, cardTop + (96f * scale), subTitlePaint)

        val gridLeft = getTestSettingsEnemyTileRect(0, screenWidth, screenHeight).left
        val gridRight = getTestSettingsEnemyTileRect(2, screenWidth, screenHeight).right
        canvas.drawText(LanguageManager.getString(StringKey.TEST_SETTINGS_REGULAR_LABEL), gridLeft, cardTop + (140f * scale), sectionPaint)
        canvas.drawText(LanguageManager.getString(StringKey.TEST_SETTINGS_BOSSES_LABEL), gridLeft, cardTop + (354f * scale), sectionPaint)

        val activeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EE143322")
            style = Paint.Style.FILL
        }
        val inactiveBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DD18202C")
            style = Paint.Style.FILL
        }
        val activeBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#22C55E")
            style = Paint.Style.STROKE
            strokeWidth = 4.2f * scale
        }
        val inactiveBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            style = Paint.Style.STROKE
            strokeWidth = 2.4f * scale
        }
        val dimOverlayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5C0B0E14")
            style = Paint.Style.FILL
        }
        val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
        val badgeTextPaint = Paint(labelPaint).apply {
            textSize = 17f * scale
            textAlign = Paint.Align.CENTER
        }
        val bossTagPaint = Paint(labelPaint).apply {
            color = Color.parseColor("#FACC15")
            textSize = 16f * scale
            textAlign = Paint.Align.LEFT
        }
        val tileNamePaint = Paint(labelPaint).apply {
            textSize = 20f * scale
            textAlign = Paint.Align.CENTER
        }

        // 1. Sekcia nepriateľov (3 bežní + 3 bossovia)
        for (i in TEST_SETTINGS_ENEMY_IDS.indices) {
            val typeId = TEST_SETTINGS_ENEMY_IDS[i]
            val isEnabled = gameState.enemySpawner.isTestEnemyEnabled(typeId)
            val isBossEntry = i >= 3
            val tileRect = getTestSettingsEnemyTileRect(i, screenWidth, screenHeight)

            canvas.drawRoundRect(tileRect, 16f * scale, 16f * scale, if (isEnabled) activeBgPaint else inactiveBgPaint)

            // Vykreslíme živú cel-shaded ikonku príslušného nepriateľa orezanú vnútri dlaždice
            canvas.save()
            canvas.clipRect(
                tileRect.left + (6f * scale),
                tileRect.top + (6f * scale),
                tileRect.right - (6f * scale),
                tileRect.bottom - (34f * scale)
            )
            drawTestSettingsEnemyIcon(canvas, typeId, tileRect.centerX(), tileRect.top + (82f * scale), scale)
            if (!isEnabled) {
                canvas.drawRect(tileRect, dimOverlayPaint)
            }
            canvas.restore()

            // Štítok "BOSS" vľavo hore pre bossov
            if (isBossEntry) {
                canvas.drawText("BOSS", tileRect.left + (12f * scale), tileRect.top + (26f * scale), bossTagPaint)
            }

            // Stavový štítok ON / OFF vpravo hore
            val pillW = 56f * scale
            val pillH = 24f * scale
            val pillRight = tileRect.right - (10f * scale)
            val pillTop = tileRect.top + (10f * scale)
            val pillRect = RectF(pillRight - pillW, pillTop, pillRight, pillTop + pillH)
            badgeBgPaint.color = if (isEnabled) Color.parseColor("#16A34A") else Color.parseColor("#334155")
            canvas.drawRoundRect(pillRect, 9f * scale, 9f * scale, badgeBgPaint)
            badgeTextPaint.color = if (isEnabled) Color.parseColor("#FFFFFF") else Color.parseColor("#94A3B8")
            canvas.drawText(
                if (isEnabled) "ON" else "OFF",
                pillRect.centerX(),
                pillRect.centerY() + (6f * scale),
                badgeTextPaint
            )

            // Meno nepriateľa naspodku dlaždice
            tileNamePaint.color = if (isEnabled) Color.parseColor("#F8FAFC") else Color.parseColor("#94A3B8")
            canvas.drawText(
                getTestSettingsEnemyDisplayName(typeId),
                tileRect.centerX(),
                tileRect.bottom - (12f * scale),
                tileNamePaint
            )

            // Orámovanie aktívnej / neaktívnej dlaždice
            canvas.drawRoundRect(tileRect, 16f * scale, 16f * scale, if (isEnabled) activeBorderPaint else inactiveBorderPaint)
        }

        // Oddeľovacia čiara medzi nepriateľmi a útokmi/kúzlami
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            style = Paint.Style.STROKE
            strokeWidth = 2f * scale
        }
        val dividerY = cardTop + (558f * scale)
        canvas.drawLine(gridLeft, dividerY, gridRight, dividerY, dividerPaint)

        // 2. Sekcia útokov a kúziel (všetkých 9 aktívnych zbraní / kúziel v mriežke 3×3)
        canvas.drawText(LanguageManager.getString(StringKey.TEST_SETTINGS_WEAPONS_LABEL), gridLeft, cardTop + (592f * scale), sectionPaint)

        for (i in TEST_SETTINGS_WEAPON_TYPES.indices) {
            val weaponType = TEST_SETTINGS_WEAPON_TYPES[i]
            val isEnabled = gameState.isWeaponEnabled(weaponType)
            val tileRect = getTestSettingsWeaponTileRect(i, screenWidth, screenHeight)

            canvas.drawRoundRect(tileRect, 16f * scale, 16f * scale, if (isEnabled) activeBgPaint else inactiveBgPaint)

            // Ikonka zbrane / kúzla vycentrovaná v hornej časti dlaždice
            val iconSize = 76f * scale
            val iconLeft = tileRect.centerX() - (iconSize / 2f)
            val iconTop = tileRect.top + (26f * scale)
            val iconRect = RectF(iconLeft, iconTop, iconLeft + iconSize, iconTop + iconSize)

            canvas.save()
            canvas.clipRect(
                tileRect.left + (6f * scale),
                tileRect.top + (6f * scale),
                tileRect.right - (6f * scale),
                tileRect.bottom - (32f * scale)
            )
            drawUpgradeIcon(canvas, weaponType, iconRect)
            if (!isEnabled) {
                canvas.drawRect(tileRect, dimOverlayPaint)
            }
            canvas.restore()

            // Stavový štítok ON / OFF vpravo hore
            val pillW = 56f * scale
            val pillH = 24f * scale
            val pillRight = tileRect.right - (10f * scale)
            val pillTop = tileRect.top + (10f * scale)
            val pillRect = RectF(pillRight - pillW, pillTop, pillRight, pillTop + pillH)
            badgeBgPaint.color = if (isEnabled) Color.parseColor("#16A34A") else Color.parseColor("#334155")
            canvas.drawRoundRect(pillRect, 9f * scale, 9f * scale, badgeBgPaint)
            badgeTextPaint.color = if (isEnabled) Color.parseColor("#FFFFFF") else Color.parseColor("#94A3B8")
            canvas.drawText(
                if (isEnabled) "ON" else "OFF",
                pillRect.centerX(),
                pillRect.centerY() + (6f * scale),
                badgeTextPaint
            )

            // Názov útoku / kúzla naspodku dlaždice
            tileNamePaint.color = if (isEnabled) Color.parseColor("#F8FAFC") else Color.parseColor("#94A3B8")
            canvas.drawText(
                getTestSettingsWeaponDisplayName(weaponType),
                tileRect.centerX(),
                tileRect.bottom - (13f * scale),
                tileNamePaint
            )

            // Orámovanie aktívnej / neaktívnej dlaždice
            canvas.drawRoundRect(tileRect, 16f * scale, 16f * scale, if (isEnabled) activeBorderPaint else inactiveBorderPaint)
        }

        // Spodné tlačidlá: SPÄŤ (návrat do Pauzy) a POTVRDIŤ (potvrdí výber a rovno zruší pauzu)
        val actionBtnTextPaint = Paint(retryBtnTextPaint).apply {
            color = Color.parseColor("#FFFFFF")
            textSize = 32f * scale
        }

        val backRect = getTestSettingsBackBtnRect(screenWidth, screenHeight)
        val backBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#455A64")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(backRect, 18f * scale, 18f * scale, backBgPaint)
        canvas.drawText(
            LanguageManager.getString(StringKey.BACK_BUTTON),
            backRect.centerX(),
            backRect.centerY() + (11f * scale),
            actionBtnTextPaint
        )

        val confirmRect = getTestSettingsConfirmBtnRect(screenWidth, screenHeight)
        val confirmBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#16A34A")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(confirmRect, 18f * scale, 18f * scale, confirmBgPaint)
        canvas.drawText(
            LanguageManager.getString(StringKey.CONFIRM_BUTTON),
            confirmRect.centerX(),
            confirmRect.centerY() + (11f * scale),
            actionBtnTextPaint
        )
    }

    private fun drawTestSettingsEnemyIcon(canvas: Canvas, typeId: String, cx: Float, cy: Float, scale: Float) {
        when (typeId) {
            WalkingTree.Config.typeId -> {
                previewWalkingTree.x = cx
                previewWalkingTree.y = cy
                walkingTreeRenderer.drawWalkingTree(canvas, previewWalkingTree, 86f * scale)
            }
            WildWolf.Config.typeId -> {
                previewWildWolf.x = cx
                previewWildWolf.y = cy + (5f * scale)
                wildWolfRenderer.drawWildWolf(canvas, previewWildWolf, 88f * scale)
            }
            TundraAurochs.Config.typeId -> {
                previewTundraAurochs.x = cx - (4f * scale)
                previewTundraAurochs.y = cy + (5f * scale)
                tundraAurochsRenderer.drawTundraAurochs(canvas, previewTundraAurochs, 80f * scale)
            }
            WalkingTreeBoss.Config.typeId -> {
                previewWalkingTreeBoss.x = cx
                previewWalkingTreeBoss.y = cy + (2f * scale)
                walkingTreeBossRenderer.drawWalkingTreeBoss(canvas, previewWalkingTreeBoss, 38f * scale, 0.4f)
            }
            AlphaWildWolfBoss.Config.typeId -> {
                previewAlphaWildWolfBoss.x = cx
                previewAlphaWildWolfBoss.y = cy + (5f * scale)
                alphaWildWolfBossRenderer.drawAlphaWildWolfBoss(canvas, previewAlphaWildWolfBoss, 44f * scale)
            }
            JotunnAurochsBoss.Config.typeId -> {
                previewJotunnAurochsBoss.x = cx - (4f * scale)
                previewJotunnAurochsBoss.y = cy + (6f * scale)
                jotunnAurochsBossRenderer.drawJotunnAurochsBoss(canvas, previewJotunnAurochsBoss, 38f * scale, 0.5f)
            }
        }
    }

    private fun getTestSettingsEnemyDisplayName(typeId: String): String {
        return when (typeId) {
            WalkingTree.Config.typeId -> "Walking Tree"
            WildWolf.Config.typeId -> "Wild Wolf"
            TundraAurochs.Config.typeId -> "Tundrový zubor"
            WalkingTreeBoss.Config.typeId -> WalkingTreeBoss.BOSS_NAME
            AlphaWildWolfBoss.Config.typeId -> AlphaWildWolfBoss.BOSS_NAME
            JotunnAurochsBoss.Config.typeId -> JotunnAurochsBoss.BOSS_NAME
            else -> typeId
        }
    }

    private fun getTestSettingsWeaponDisplayName(type: UpgradeType): String {
        val badgeKey = when (type) {
            UpgradeType.BOW_UPGRADE -> StringKey.BOW_BADGE
            UpgradeType.THROWING_AXE_UPGRADE -> StringKey.THROWING_AXE_BADGE
            UpgradeType.SWORD_UPGRADE -> StringKey.SWORD_BADGE
            UpgradeType.FLAME_SPHERES_UPGRADE -> StringKey.FLAME_SPHERES_BADGE
            UpgradeType.MJOLNIR_UPGRADE -> StringKey.MJOLNIR_BADGE
            UpgradeType.FALLING_AXE_UPGRADE -> StringKey.FALLING_AXE_BADGE
            UpgradeType.FIREBALL_UPGRADE -> StringKey.FIREBALL_BADGE
            UpgradeType.CHAIN_LIGHTNING_UPGRADE -> StringKey.CHAIN_LIGHTNING_BADGE
            UpgradeType.THUNDERSTRIKE_UPGRADE -> StringKey.THUNDERSTRIKE_BADGE
            UpgradeType.HEAL_FALLBACK -> StringKey.HEAL_BADGE
        }
        val raw = LanguageManager.getString(badgeKey).substringBefore(" (").lowercase(Locale.getDefault())
        return raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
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
            UpgradeType.BOW_UPGRADE -> bowRenderer.drawIcon(canvas, rect)
            UpgradeType.THROWING_AXE_UPGRADE -> throwingAxeRenderer.drawIcon(canvas, rect)
            UpgradeType.SWORD_UPGRADE -> swordRenderer.drawIcon(canvas, rect)
            UpgradeType.FLAME_SPHERES_UPGRADE -> flameSpheresRenderer.drawIcon(canvas, rect)
            UpgradeType.MJOLNIR_UPGRADE -> mjolnirRenderer.drawIcon(canvas, rect)
            UpgradeType.FALLING_AXE_UPGRADE -> fallingAxeRenderer.drawIcon(canvas, rect)
            UpgradeType.FIREBALL_UPGRADE -> fireballRenderer.drawIcon(canvas, rect)
            UpgradeType.CHAIN_LIGHTNING_UPGRADE -> chainLightningRenderer.drawIcon(canvas, rect)
            UpgradeType.THUNDERSTRIKE_UPGRADE -> thunderstrikeRenderer.drawIcon(canvas, rect)
            UpgradeType.HEAL_FALLBACK -> drawHealthHeartIcon(canvas, rect)
        }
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

    private fun renderMainMenu(canvas: Canvas, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)

        // Titulok hry
        val titlePaint = Paint(pauseTitlePaint).apply { textSize = 72f * scale }
        val titleY = (screenHeight / 2f) - (250f * scale)
        canvas.drawText(LanguageManager.getString(StringKey.MAIN_MENU_TITLE), screenWidth / 2f, titleY, titlePaint)

        // 1. Tlačidlo "ZAČAŤ NOVÚ HRU" (ponechané v menu, ale vizuálne aj funkčne znefunkčnené)
        val startRect = getMainMenuStartBtnRect(screenWidth, screenHeight)
        val disabledBtnBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#3E4552")
            style = Paint.Style.FILL
        }
        val disabledBtnBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5C6678")
            style = Paint.Style.STROKE
            strokeWidth = 3f * scale
        }
        val disabledBtnTextPaint = Paint(retryBtnTextPaint).apply {
            color = Color.parseColor("#8E98A8")
            textSize = 36f * scale
        }
        canvas.drawRoundRect(startRect, 22f * scale, 22f * scale, disabledBtnBgPaint)
        canvas.drawRoundRect(startRect, 22f * scale, 22f * scale, disabledBtnBorderPaint)
        canvas.drawText(
            LanguageManager.getString(StringKey.START_GAME_BUTTON),
            startRect.centerX(),
            startRect.centerY() + (12f * scale),
            disabledBtnTextPaint
        )

        // 2. Tlačidlo "TEST HRA" (spustí aktuálnu verziu hry bez spawnovania nepriateľov)
        val testGameRect = getMainMenuTestGameBtnRect(screenWidth, screenHeight)
        canvas.drawRoundRect(testGameRect, 22f * scale, 22f * scale, retryBtnPaint)
        val testGameTextPaint = Paint(retryBtnTextPaint).apply { textSize = 36f * scale }
        canvas.drawText(
            LanguageManager.getString(StringKey.TEST_GAME_BUTTON),
            testGameRect.centerX(),
            testGameRect.centerY() + (12f * scale),
            testGameTextPaint
        )

        // 3. Tlačidlo "UKONČIŤ"
        val exitRect = getMainMenuExitBtnRect(screenWidth, screenHeight)
        val exitBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C62828")
            style = Paint.Style.FILL
        }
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
            val cy = (screenHeight / 2f) - (90f * scale)
            return RectF(cx - btnWidth / 2f, cy - btnHeight / 2f, cx + btnWidth / 2f, cy + btnHeight / 2f)
        }

        fun getMainMenuTestGameBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val btnWidth = 540f * scale
            val btnHeight = 115f * scale
            val cx = screenWidth / 2f
            val cy = (screenHeight / 2f) + (50f * scale)
            return RectF(cx - btnWidth / 2f, cy - btnHeight / 2f, cx + btnWidth / 2f, cy + btnHeight / 2f)
        }

        fun getMainMenuExitBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val btnWidth = 540f * scale
            val btnHeight = 115f * scale
            val cx = screenWidth / 2f
            val cy = (screenHeight / 2f) + (190f * scale)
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
            return TopHudConfig.calculateLayout(screenWidth).pauseTouchRect
        }

        private const val TEST_SETTINGS_CARD_WIDTH = 920f
        private const val TEST_SETTINGS_CARD_HEIGHT = 1280f

        private fun getTestSettingsScale(screenWidth: Float, screenHeight: Float): Float {
            return minOf(screenWidth / 1080f, screenHeight / 1520f).coerceAtLeast(0.45f)
        }

        val TEST_SETTINGS_ENEMY_IDS: List<String> =
            com.example.tosurvivevalhalla.levels.testing.TestingLevel.TEST_ENEMY_TYPE_IDS

        val TEST_SETTINGS_WEAPON_TYPES: List<UpgradeType> =
            com.example.tosurvivevalhalla.levels.testing.TestingLevel.TEST_WEAPON_TYPES

        fun getTestSettingsEnemyTileRect(index: Int, screenWidth: Float, screenHeight: Float): RectF {
            val scale = getTestSettingsScale(screenWidth, screenHeight)
            val cardHeight = TEST_SETTINGS_CARD_HEIGHT * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val tileW = 266f * scale
            val tileH = 166f * scale
            val gapX = 20f * scale
            val totalRowW = (3 * tileW) + (2 * gapX)
            val startX = (screenWidth - totalRowW) / 2f

            val row = index / 3
            val col = index % 3
            val left = startX + col * (tileW + gapX)
            val top = if (row == 0) cardTop + (152f * scale) else cardTop + (366f * scale)
            return RectF(left, top, left + tileW, top + tileH)
        }

        fun getTestSettingsWeaponTileRect(index: Int, screenWidth: Float, screenHeight: Float): RectF {
            val scale = getTestSettingsScale(screenWidth, screenHeight)
            val cardHeight = TEST_SETTINGS_CARD_HEIGHT * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val tileW = 266f * scale
            val tileH = 148f * scale
            val gapX = 20f * scale
            val gapY = 16f * scale
            val totalRowW = (3 * tileW) + (2 * gapX)
            val startX = (screenWidth - totalRowW) / 2f

            val row = index / 3
            val col = index % 3
            val left = startX + col * (tileW + gapX)
            val top = cardTop + (606f * scale) + row * (tileH + gapY)
            return RectF(left, top, left + tileW, top + tileH)
        }

        fun getTestSettingsBackBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = getTestSettingsScale(screenWidth, screenHeight)
            val cardHeight = TEST_SETTINGS_CARD_HEIGHT * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 390f * scale
            val btnHeight = 74f * scale
            val spacing = 24f * scale
            val btnLeft = (screenWidth / 2f) - btnWidth - (spacing / 2f)
            val btnTop = cardTop + (1146f * scale)
            return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        }

        fun getTestSettingsConfirmBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = getTestSettingsScale(screenWidth, screenHeight)
            val cardHeight = TEST_SETTINGS_CARD_HEIGHT * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 390f * scale
            val btnHeight = 74f * scale
            val spacing = 24f * scale
            val btnLeft = (screenWidth / 2f) + (spacing / 2f)
            val btnTop = cardTop + (1146f * scale)
            return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        }

        fun getPauseResumeBtnRect(screenWidth: Float, screenHeight: Float, isTestGameMode: Boolean = false): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = (if (isTestGameMode) 525f else 440f) * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 500f * scale
            val btnHeight = 70f * scale
            val btnLeft = (screenWidth - btnWidth) / 2f
            val btnTop = cardTop + (170f * scale)
            return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        }

        fun getPauseTestSettingsBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = 525f * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 500f * scale
            val btnHeight = 70f * scale
            val btnLeft = (screenWidth - btnWidth) / 2f
            val btnTop = cardTop + (255f * scale)
            return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        }

        fun getPauseRestartBtnRect(screenWidth: Float, screenHeight: Float, isTestGameMode: Boolean = false): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = (if (isTestGameMode) 525f else 440f) * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 500f * scale
            val btnHeight = 70f * scale
            val btnLeft = (screenWidth - btnWidth) / 2f
            val btnTop = cardTop + (if (isTestGameMode) 340f else 255f) * scale
            return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        }

        fun getPauseExitBtnRect(screenWidth: Float, screenHeight: Float, isTestGameMode: Boolean = false): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = (if (isTestGameMode) 525f else 440f) * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 500f * scale
            val btnHeight = 70f * scale
            val btnLeft = (screenWidth - btnWidth) / 2f
            val btnTop = cardTop + (if (isTestGameMode) 425f else 340f) * scale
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
