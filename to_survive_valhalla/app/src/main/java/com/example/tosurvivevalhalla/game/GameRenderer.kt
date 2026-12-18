package com.example.tosurvivevalhalla.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.alphawildwolfboss.AlphaWildWolfBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.alphawildwolfboss.AlphaWildWolfBossRenderer
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.aurochs.TundraAurochs
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.aurochs.TundraAurochsRenderer
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.DraugrBonebow
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrbonebow.DraugrBonebowRenderer
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrraider.DraugrRaider
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.draugrraider.DraugrRaiderRenderer
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadhuntsmanboss.DreadHuntsmanBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadhuntsmanboss.DreadHuntsmanBossRenderer
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadjarlboss.DreadJarlBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.dreadjarlboss.DreadJarlBossRenderer
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.jotunnaurochsboss.JotunnAurochsBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.jotunnaurochsboss.JotunnAurochsBossRenderer
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.RunarokBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runarokboss.RunarokBossRenderer
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runestoneconstruct.RunestoneConstruct
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.runestoneconstruct.RunestoneConstructRenderer
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTree
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtree.WalkingTreeRenderer
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.WalkingTreeBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.WalkingTreeBossRenderer
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf.WildWolf
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.wildwolf.WildWolfRenderer
import com.example.tosurvivevalhalla.equipment.active.bow.BowRenderer
import com.example.tosurvivevalhalla.equipment.active.chainlightning.ChainLightningRenderer
import com.example.tosurvivevalhalla.equipment.active.fallingaxe.FallingAxeRenderer
import com.example.tosurvivevalhalla.equipment.active.fireball.FireballRenderer
import com.example.tosurvivevalhalla.equipment.active.flamespheres.FlameSpheresRenderer
import com.example.tosurvivevalhalla.equipment.active.mjolnir.MjolnirRenderer
import com.example.tosurvivevalhalla.equipment.active.sword.SwordRenderer
import com.example.tosurvivevalhalla.equipment.active.throwingaxe.ThrowingAxeRenderer
import com.example.tosurvivevalhalla.equipment.active.thunderstrike.ThunderstrikeRenderer
import com.example.tosurvivevalhalla.game.renderer.EnvironmentRenderer
import com.example.tosurvivevalhalla.game.renderer.HudRenderer
import com.example.tosurvivevalhalla.game.renderer.ModalRenderer
import com.example.tosurvivevalhalla.game.ui.MenuLayoutConfig
import com.example.tosurvivevalhalla.player.PlayerRenderer
import com.example.tosurvivevalhalla.progression.XpOrbType
import com.example.tosurvivevalhalla.upgrades.UpgradeType

/**
 * Vykresľovač hry. Zabezpečuje kreslenie prostredia, hráča, nepriateľov, šípov, XP guličiek,
 * HUD rozhrania, akčných slotov, pauzy a Game Over / Victory modalov.
 */
class GameRenderer {

    private val environmentRenderer = EnvironmentRenderer()
    private val hudRenderer = HudRenderer()
    private val modalRenderer = ModalRenderer(hudRenderer)

    // Vykresľovače hrdinu, nepriateľov a útokov
    private val playerRenderer = PlayerRenderer()
    private val walkingTreeRenderer = WalkingTreeRenderer()
    private val walkingTreeBossRenderer = WalkingTreeBossRenderer()
    private val wildWolfRenderer = WildWolfRenderer()
    private val alphaWildWolfBossRenderer = AlphaWildWolfBossRenderer()
    private val tundraAurochsRenderer = TundraAurochsRenderer()
    private val draugrRaiderRenderer = DraugrRaiderRenderer()
    private val draugrBonebowRenderer = DraugrBonebowRenderer()
    private val runestoneConstructRenderer = RunestoneConstructRenderer()
    private val jotunnAurochsBossRenderer = JotunnAurochsBossRenderer()
    private val dreadJarlBossRenderer = DreadJarlBossRenderer()
    private val dreadHuntsmanBossRenderer = DreadHuntsmanBossRenderer()
    private val runarokBossRenderer = RunarokBossRenderer()

    private val bowRenderer = BowRenderer()
    private val chainLightningRenderer = ChainLightningRenderer()
    private val fallingAxeRenderer = FallingAxeRenderer()
    private val fireballRenderer = FireballRenderer()
    private val flameSpheresRenderer = FlameSpheresRenderer()
    private val mjolnirRenderer = MjolnirRenderer()
    private val swordRenderer = SwordRenderer()
    private val throwingAxeRenderer = ThrowingAxeRenderer()
    private val thunderstrikeRenderer = ThunderstrikeRenderer()

    private val xpOrbPaint = Paint().apply {
        color = Color.parseColor("#00FFFF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val xpOrbGlowPaint = Paint().apply {
        color = Color.parseColor("#6600FFFF")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val redXpOrbPaint = Paint().apply {
        color = Color.parseColor("#FF2424")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val redXpOrbGlowPaint = Paint().apply {
        color = Color.parseColor("#77FF1E1E")
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    private val redXpOrbCorePaint = Paint().apply {
        color = Color.parseColor("#FFFFB3B3")
        style = Paint.Style.FILL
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
        environmentRenderer.drawScandinavianLandscape(canvas, cameraX, cameraY, width, height)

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
            if (enemy is DreadJarlBoss) {
                dreadJarlBossRenderer.drawGroundEffects(
                    canvas,
                    enemy,
                    gameState.survivalTimeSeconds,
                    enemySpriteSize
                )
            }
            if (enemy is DreadHuntsmanBoss) {
                dreadHuntsmanBossRenderer.drawGroundEffects(
                    canvas,
                    enemy,
                    gameState.survivalTimeSeconds,
                    enemySpriteSize
                )
            }
            if (enemy is RunarokBoss) {
                runarokBossRenderer.drawGroundEffects(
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
        for (fireTrail in gameState.cursedFireTrails) {
            draugrBonebowRenderer.drawCursedFireTrail(
                canvas,
                fireTrail,
                cameraX,
                cameraY,
                width,
                height,
                gameState.survivalTimeSeconds
            )
        }
        for (rainZone in gameState.boneArrowRainZones) {
            dreadHuntsmanBossRenderer.drawArrowRainGroundZone(canvas, rainZone, gameState.survivalTimeSeconds)
        }
        for (wave in gameState.seismicRingWaves) {
            runarokBossRenderer.drawSeismicRingWave(canvas, wave, gameState.survivalTimeSeconds)
        }
        for (mine in gameState.runestoneMines) {
            runarokBossRenderer.drawRunestoneMine(canvas, mine, gameState.survivalTimeSeconds)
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
                DraugrRaider.Config.typeId -> draugrRaiderRenderer.drawDraugrRaider(canvas, enemy, enemySpriteSize)
                DraugrBonebow.Config.typeId -> draugrBonebowRenderer.drawDraugrBonebow(canvas, enemy, enemySpriteSize)
                RunestoneConstruct.Config.typeId -> runestoneConstructRenderer.drawRunestoneConstruct(canvas, enemy, enemySpriteSize)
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
                DreadJarlBoss.Config.typeId -> dreadJarlBossRenderer.drawDreadJarlBoss(
                    canvas,
                    enemy,
                    enemySpriteSize,
                    gameState.survivalTimeSeconds
                )
                DreadHuntsmanBoss.Config.typeId -> dreadHuntsmanBossRenderer.drawDreadHuntsmanBoss(
                    canvas,
                    enemy,
                    enemySpriteSize,
                    gameState.survivalTimeSeconds
                )
                RunarokBoss.Config.typeId -> runarokBossRenderer.drawRunarokBoss(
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

        // 4b. Vykreslenie letiacich kusov hnijúceho dreva a prekliatych šípov nepriateľov
        for (woodAttack in gameState.rottingWoodAttacks) {
            walkingTreeBossRenderer.drawFlyingRottingWood(canvas, woodAttack)
        }
        for (arrow in gameState.cursedArrows) {
            if (!arrow.isActive) continue
            draugrBonebowRenderer.drawCursedArrow(canvas, arrow, scale, gameState.survivalTimeSeconds)
        }
        for (rainZone in gameState.boneArrowRainZones) {
            if (!rainZone.isActive) continue
            dreadHuntsmanBossRenderer.drawArrowRainVolleyOverlay(canvas, rainZone, scale, gameState.survivalTimeSeconds)
        }
        for (enemy in gameState.enemySpawner.enemies) {
            if (enemy is RunarokBoss && enemy.isAlive) {
                runarokBossRenderer.drawRotatingBeams(canvas, enemy, gameState.survivalTimeSeconds)
            }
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
        hudRenderer.renderDamageTexts(canvas, gameState)

        // --- KONIEC TRANSFORMÁCIE KAMERY ---
        canvas.restore()

        // 6. Joystick, HUD a Action Bars sa vykresľujú iba ak nie je otvorené Hlavné Menu
        if (!gameState.isMainMenuOpen) {
            gameState.joystick.render(canvas)
            hudRenderer.renderHUD(canvas, gameState, width)
            hudRenderer.renderActionBars(canvas, gameState, width, height)
        }

        // 9. Modálne okná pre Hlavné Menu, Víťazstvo, Game Over, Level Up, Potvrdenia, Test Settings a Pauzu
        if (gameState.isMainMenuOpen) {
            modalRenderer.renderMainMenu(canvas, width, height)
        } else if (gameState.isLevelCompleted) {
            modalRenderer.renderVictoryModal(canvas, gameState, width, height)
        } else if (gameState.isGameOver) {
            modalRenderer.renderGameOverModal(canvas, gameState, width, height)
        } else if (gameState.isLevelUpModalOpen) {
            modalRenderer.renderLevelUpModal(canvas, gameState, width, height)
        } else if (gameState.isRestartConfirmOpen) {
            modalRenderer.renderRestartConfirmModal(canvas, width, height)
        } else if (gameState.isMainMenuConfirmOpen) {
            modalRenderer.renderMainMenuConfirmModal(canvas, width, height)
        } else if (gameState.isTestSettingsOpen) {
            modalRenderer.renderTestSettingsModal(canvas, gameState, width, height)
        } else if (gameState.isTestInfoOpen) {
            modalRenderer.renderTestInfoModal(canvas, gameState, width, height)
        } else if (gameState.isPaused) {
            modalRenderer.renderPauseModal(canvas, gameState, width, height)
        }
    }

    companion object {
        fun getMainMenuStartBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getMainMenuStartBtnRect(screenWidth, screenHeight)

        fun getMainMenuLevel1BtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getMainMenuLevel1BtnRect(screenWidth, screenHeight)

        fun getMainMenuTestGameBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getMainMenuTestGameBtnRect(screenWidth, screenHeight)

        fun getMainMenuExitBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getMainMenuExitBtnRect(screenWidth, screenHeight)

        fun getLevelUpCardRect(index: Int, screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getLevelUpCardRect(index, screenWidth, screenHeight)

        fun getSettingsLangOptionRect(index: Int, screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getSettingsLangOptionRect(index, screenWidth, screenHeight)

        fun getSettingsBackBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getSettingsBackBtnRect(screenWidth, screenHeight)

        fun getRestartConfirmYesBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getRestartConfirmYesBtnRect(screenWidth, screenHeight)

        fun getRestartConfirmNoBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getRestartConfirmNoBtnRect(screenWidth, screenHeight)

        fun getHudPauseBtnRect(screenWidth: Float): RectF =
            MenuLayoutConfig.getHudPauseBtnRect(screenWidth)

        val TEST_SETTINGS_ENEMY_IDS: List<String>
            get() = MenuLayoutConfig.TEST_SETTINGS_ENEMY_IDS

        val TEST_SETTINGS_WEAPON_TYPES: List<UpgradeType>
            get() = MenuLayoutConfig.TEST_SETTINGS_WEAPON_TYPES

        fun getTestSettingsEnemyTileRect(index: Int, screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getTestSettingsEnemyTileRect(index, screenWidth, screenHeight)

        fun getTestSettingsWeaponTileRect(index: Int, screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getTestSettingsWeaponTileRect(index, screenWidth, screenHeight)

        fun getTestSettingsBackBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getTestSettingsBackBtnRect(screenWidth, screenHeight)

        fun getTestSettingsConfirmBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getTestSettingsConfirmBtnRect(screenWidth, screenHeight)

        fun getTestInfoBackBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getTestInfoBackBtnRect(screenWidth, screenHeight)

        fun getPauseResumeBtnRect(screenWidth: Float, screenHeight: Float, isTestGameMode: Boolean = false): RectF =
            MenuLayoutConfig.getPauseResumeBtnRect(screenWidth, screenHeight, isTestGameMode)

        fun getPauseTestSettingsBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getPauseTestSettingsBtnRect(screenWidth, screenHeight)

        fun getPauseTestInfoBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getPauseTestInfoBtnRect(screenWidth, screenHeight)

        fun getPauseRestartBtnRect(screenWidth: Float, screenHeight: Float, isTestGameMode: Boolean = false): RectF =
            MenuLayoutConfig.getPauseRestartBtnRect(screenWidth, screenHeight, isTestGameMode)

        fun getPauseExitBtnRect(screenWidth: Float, screenHeight: Float, isTestGameMode: Boolean = false): RectF =
            MenuLayoutConfig.getPauseExitBtnRect(screenWidth, screenHeight, isTestGameMode)

        fun getMainMenuConfirmYesBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getMainMenuConfirmYesBtnRect(screenWidth, screenHeight)

        fun getMainMenuConfirmNoBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getMainMenuConfirmNoBtnRect(screenWidth, screenHeight)

        fun getGameOverRetryBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getGameOverRetryBtnRect(screenWidth, screenHeight)

        fun getVictoryReplayBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getVictoryReplayBtnRect(screenWidth, screenHeight)

        fun getVictoryMainMenuBtnRect(screenWidth: Float, screenHeight: Float): RectF =
            MenuLayoutConfig.getVictoryMainMenuBtnRect(screenWidth, screenHeight)
    }
}
