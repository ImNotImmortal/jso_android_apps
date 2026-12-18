package com.example.tosurvivevalhalla.game.renderer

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
import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.game.ui.MenuLayoutConfig
import com.example.tosurvivevalhalla.game.ui.TestInfoEnemyEntry
import com.example.tosurvivevalhalla.game.ui.TestInfoProvider
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import java.util.Locale

/**
 * Vykresľovač okien hlavného menu, pauzy, nastavení, level-up okna, výhry a game-over obrazoviek.
 */
class ModalRenderer(private val hudRenderer: HudRenderer) {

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

    private val previewWalkingTree = WalkingTree().apply { isFacingRight = true; isMoving = false; animTime = 0.4f }
    private val previewWildWolf = WildWolf().apply { isFacingRight = true; isMoving = false; animTime = 0.6f }
    private val previewTundraAurochs = TundraAurochs().apply { isFacingRight = true; isMoving = false; animTime = 0.5f }
    private val previewDraugrRaider = DraugrRaider().apply { isFacingRight = true; isMoving = false; animTime = 0.45f }
    private val previewDraugrBonebow = DraugrBonebow().apply { isFacingRight = true; isMoving = false; animTime = 0.45f }
    private val previewRunestoneConstruct = RunestoneConstruct().apply { isFacingRight = true; isMoving = false; animTime = 0.5f }
    private val previewWalkingTreeBoss = WalkingTreeBoss().apply { isFacingRight = true; isMoving = false; animTime = 0.4f }
    private val previewAlphaWildWolfBoss = AlphaWildWolfBoss().apply { isFacingRight = true; isMoving = false; animTime = 0.6f }
    private val previewJotunnAurochsBoss = JotunnAurochsBoss().apply { isFacingRight = true; isMoving = false; animTime = 0.5f }
    private val previewDreadJarlBoss = DreadJarlBoss().apply { isFacingRight = true; isMoving = false; animTime = 0.45f }
    private val previewDreadHuntsmanBoss = DreadHuntsmanBoss().apply { isFacingRight = true; isMoving = false; animTime = 0.45f }
    private val previewRunarokBoss = RunarokBoss().apply { isFacingRight = true; isMoving = false; animTime = 0.5f }

    private val hudBgPaint = Paint().apply {
        color = Color.parseColor("#CC1E2430")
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

    fun renderMainMenu(canvas: Canvas, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)

        // Titulok hry
        val titlePaint = Paint(pauseTitlePaint).apply { textSize = 72f * scale }
        val titleY = (screenHeight / 2f) - (315f * scale)
        canvas.drawText(LanguageManager.getString(StringKey.MAIN_MENU_TITLE), screenWidth / 2f, titleY, titlePaint)

        // 1. TLAČIDLO "ZAČAŤ NOVÚ HRU"
        val startRect = MenuLayoutConfig.getMainMenuStartBtnRect(screenWidth, screenHeight)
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

        // 2. TLAČIDLO "LEVEL 1"
        val level1Rect = MenuLayoutConfig.getMainMenuLevel1BtnRect(screenWidth, screenHeight)
        canvas.drawRoundRect(level1Rect, 22f * scale, 22f * scale, retryBtnPaint)
        val level1TextPaint = Paint(retryBtnTextPaint).apply { textSize = 36f * scale }
        canvas.drawText(
            LanguageManager.getString(StringKey.LEVEL_1_BUTTON),
            level1Rect.centerX(),
            level1Rect.centerY() + (12f * scale),
            level1TextPaint
        )

        // 3. TLAČIDLO "TEST HRA"
        val testGameRect = MenuLayoutConfig.getMainMenuTestGameBtnRect(screenWidth, screenHeight)
        val testGameBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1565C0")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(testGameRect, 22f * scale, 22f * scale, testGameBgPaint)
        val testGameTextPaint = Paint(retryBtnTextPaint).apply { textSize = 36f * scale }
        canvas.drawText(
            LanguageManager.getString(StringKey.TEST_GAME_BUTTON),
            testGameRect.centerX(),
            testGameRect.centerY() + (12f * scale),
            testGameTextPaint
        )

        // 4. TLAČIDLO "UKONČIŤ"
        val exitRect = MenuLayoutConfig.getMainMenuExitBtnRect(screenWidth, screenHeight)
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

    fun renderPauseModal(canvas: Canvas, gameState: GameState, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val isTestMode = gameState.isTestGameMode
        val cardWidth = 600f * scale
        val cardHeight = (if (isTestMode) MenuLayoutConfig.PAUSE_CARD_HEIGHT_TEST else MenuLayoutConfig.PAUSE_CARD_HEIGHT_NORMAL) * scale
        val cardLeft = (screenWidth - cardWidth) / 2f
        val cardTop = (screenHeight - cardHeight) / 2f

        val cardRect = RectF(cardLeft, cardTop, cardLeft + cardWidth, cardTop + cardHeight)
        canvas.drawRoundRect(cardRect, 24f * scale, 24f * scale, hudBgPaint)

        val titlePaint = Paint(pauseTitlePaint).apply { textSize = 54f * scale }
        val subTitlePaint = Paint(textPaint).apply { textSize = 28f * scale }

        canvas.drawText(LanguageManager.getString(StringKey.PAUSE_TITLE), screenWidth / 2f, cardTop + (75f * scale), titlePaint)
        canvas.drawText(LanguageManager.getString(StringKey.PAUSE_SUBTITLE), screenWidth / 2f, cardTop + (130f * scale), subTitlePaint)

        val btnTextPaint = Paint(retryBtnTextPaint).apply { textSize = 36f * scale }
        val btnRadius = 22f * scale

        // 1. POKRAČOVAŤ (RESUME)
        val resumeRect = MenuLayoutConfig.getPauseResumeBtnRect(screenWidth, screenHeight, isTestMode)
        canvas.drawRoundRect(resumeRect, btnRadius, btnRadius, retryBtnPaint)
        canvas.drawText(LanguageManager.getString(StringKey.RESUME_BUTTON), resumeRect.centerX(), resumeRect.centerY() + (12f * scale), btnTextPaint)

        // 2. TEST SETTINGS a 3. TEST INFO (len v testovacom leveli)
        if (isTestMode) {
            val testSettingsRect = MenuLayoutConfig.getPauseTestSettingsBtnRect(screenWidth, screenHeight)
            val testSettingsBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0284C7")
                style = Paint.Style.FILL
            }
            val testBtnTextPaint = Paint(retryBtnTextPaint).apply {
                color = Color.parseColor("#FFFFFF")
                textSize = 36f * scale
            }
            canvas.drawRoundRect(testSettingsRect, btnRadius, btnRadius, testSettingsBgPaint)
            canvas.drawText(
                LanguageManager.getString(StringKey.TEST_SETTINGS_BUTTON),
                testSettingsRect.centerX(),
                testSettingsRect.centerY() + (12f * scale),
                testBtnTextPaint
            )

            val testInfoRect = MenuLayoutConfig.getPauseTestInfoBtnRect(screenWidth, screenHeight)
            val testInfoBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0D9488")
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(testInfoRect, btnRadius, btnRadius, testInfoBgPaint)
            canvas.drawText(
                LanguageManager.getString(StringKey.TEST_INFO_BUTTON),
                testInfoRect.centerX(),
                testInfoRect.centerY() + (12f * scale),
                testBtnTextPaint
            )
        }

        // 3. REŠTART (RESTART)
        val restartRect = MenuLayoutConfig.getPauseRestartBtnRect(screenWidth, screenHeight, isTestMode)
        val restartBgPaint = Paint().apply { color = Color.parseColor("#C62828"); style = Paint.Style.FILL }
        canvas.drawRoundRect(restartRect, btnRadius, btnRadius, restartBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.RESTART_BUTTON), restartRect.centerX(), restartRect.centerY() + (12f * scale), btnTextPaint)

        // 4. UKONČIŤ HRU / HLAVNÉ MENU
        val exitRect = MenuLayoutConfig.getPauseExitBtnRect(screenWidth, screenHeight, isTestMode)
        val exitBgPaint = Paint().apply { color = Color.parseColor("#37474F"); style = Paint.Style.FILL }
        canvas.drawRoundRect(exitRect, btnRadius, btnRadius, exitBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.EXIT_GAME_BUTTON), exitRect.centerX(), exitRect.centerY() + (12f * scale), btnTextPaint)
    }

    fun renderTestSettingsModal(canvas: Canvas, gameState: GameState, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val scale = minOf(screenWidth / 1080f, screenHeight / 1520f).coerceAtLeast(0.45f)
        val cardWidth = 920f * scale
        val cardHeight = 1280f * scale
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

        val gridLeft = MenuLayoutConfig.getTestSettingsEnemyTileRect(0, screenWidth, screenHeight).left
        val gridRight = MenuLayoutConfig.getTestSettingsWeaponTileRect(2, screenWidth, screenHeight).right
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
        val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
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

        val enemyIds = MenuLayoutConfig.TEST_SETTINGS_ENEMY_IDS
        val regularEnemyCount = MenuLayoutConfig.TEST_SETTINGS_REGULAR_ENEMY_COUNT
        for (i in enemyIds.indices) {
            val typeId = enemyIds[i]
            val isEnabled = gameState.enemySpawner.isTestEnemyEnabled(typeId)
            val isBossEntry = i >= regularEnemyCount
            val tileRect = MenuLayoutConfig.getTestSettingsEnemyTileRect(i, screenWidth, screenHeight)

            canvas.drawRoundRect(tileRect, 16f * scale, 16f * scale, if (isEnabled) activeBgPaint else inactiveBgPaint)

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

            if (isBossEntry) {
                canvas.drawText("BOSS", tileRect.left + (12f * scale), tileRect.top + (26f * scale), bossTagPaint)
            }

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

            val colsInRow = if (!isBossEntry) regularEnemyCount else (enemyIds.size - regularEnemyCount)
            tileNamePaint.textSize = when {
                colsInRow >= 6 -> 13.5f * scale
                colsInRow >= 5 -> 15.5f * scale
                else -> 18f * scale
            }
            tileNamePaint.color = if (isEnabled) Color.parseColor("#F8FAFC") else Color.parseColor("#94A3B8")
            canvas.drawText(
                getTestSettingsEnemyDisplayName(typeId),
                tileRect.centerX(),
                tileRect.bottom - (12f * scale),
                tileNamePaint
            )

            canvas.drawRoundRect(tileRect, 16f * scale, 16f * scale, if (isEnabled) activeBorderPaint else inactiveBorderPaint)
        }

        tileNamePaint.textSize = 20f * scale

        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            style = Paint.Style.STROKE
            strokeWidth = 2f * scale
        }
        val dividerY = cardTop + (558f * scale)
        canvas.drawLine(gridLeft, dividerY, gridRight, dividerY, dividerPaint)

        canvas.drawText(LanguageManager.getString(StringKey.TEST_SETTINGS_WEAPONS_LABEL), gridLeft, cardTop + (592f * scale), sectionPaint)

        val weaponTypes = MenuLayoutConfig.TEST_SETTINGS_WEAPON_TYPES
        for (i in weaponTypes.indices) {
            val weaponType = weaponTypes[i]
            val isEnabled = gameState.isWeaponEnabled(weaponType)
            val tileRect = MenuLayoutConfig.getTestSettingsWeaponTileRect(i, screenWidth, screenHeight)

            canvas.drawRoundRect(tileRect, 16f * scale, 16f * scale, if (isEnabled) activeBgPaint else inactiveBgPaint)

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
            hudRenderer.drawUpgradeIcon(canvas, weaponType, iconRect)
            if (!isEnabled) {
                canvas.drawRect(tileRect, dimOverlayPaint)
            }
            canvas.restore()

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

            tileNamePaint.color = if (isEnabled) Color.parseColor("#F8FAFC") else Color.parseColor("#94A3B8")
            canvas.drawText(
                getTestSettingsWeaponDisplayName(weaponType),
                tileRect.centerX(),
                tileRect.bottom - (13f * scale),
                tileNamePaint
            )

            canvas.drawRoundRect(tileRect, 16f * scale, 16f * scale, if (isEnabled) activeBorderPaint else inactiveBorderPaint)
        }

        val actionBtnTextPaint = Paint(retryBtnTextPaint).apply {
            color = Color.parseColor("#FFFFFF")
            textSize = 32f * scale
        }

        val backRect = MenuLayoutConfig.getTestSettingsBackBtnRect(screenWidth, screenHeight)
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

        val confirmRect = MenuLayoutConfig.getTestSettingsConfirmBtnRect(screenWidth, screenHeight)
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

    fun renderTestInfoModal(canvas: Canvas, gameState: GameState, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val snapshot = TestInfoProvider.buildSnapshot(gameState)
        val scale = minOf(screenWidth / 1080f, screenHeight / 1520f).coerceAtLeast(0.45f)
        val cardWidth = 920f * scale
        val cardHeight = 1280f * scale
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

        val titlePaint = Paint(pauseTitlePaint).apply { textSize = 42f * scale }
        canvas.drawText(LanguageManager.getString(StringKey.TEST_INFO_TITLE), screenWidth / 2f, cardTop + (54f * scale), titlePaint)

        // Súhrnná lišta hráča (aktuálne HP, regenerácia, level, čas)
        val contentLeft = cardLeft + (40f * scale)
        val contentRight = cardLeft + cardWidth - (40f * scale)
        val contentWidth = contentRight - contentLeft
        val playerChipRect = RectF(contentLeft, cardTop + (72f * scale), contentRight, cardTop + (120f * scale))
        val chipBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DD102638")
            style = Paint.Style.FILL
        }
        val chipBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0D9488")
            style = Paint.Style.STROKE
            strokeWidth = 2.4f * scale
        }
        canvas.drawRoundRect(playerChipRect, 14f * scale, 14f * scale, chipBgPaint)
        canvas.drawRoundRect(playerChipRect, 14f * scale, 14f * scale, chipBorderPaint)

        val totalSec = snapshot.player.survivalTimeSeconds.toInt().coerceAtLeast(0)
        val timeText = String.format(Locale.US, "%02d:%02d", totalSec / 60, totalSec % 60)
        val playerInfoText = String.format(
            Locale.US,
            "HP %.0f/%.0f   |   Regen %.2f/s   |   Lvl %d   |   %s",
            snapshot.player.hp,
            snapshot.player.maxHp,
            snapshot.player.regenPerSecond,
            snapshot.player.level,
            timeText
        )
        val playerChipTextPaint = Paint(labelPaint).apply {
            color = Color.parseColor("#E2E8F0")
            textSize = 22f * scale
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(playerInfoText, playerChipRect.centerX(), playerChipRect.centerY() + (8f * scale), playerChipTextPaint)

        // Sekcia 1: Nepriatelia (vľavo) & Bossovia (vpravo) — 6 riadkov × 2 stĺpce
        val colGap = 18f * scale
        val colWidth = (contentWidth - colGap) / 2f
        val leftColX = contentLeft
        val rightColX = contentLeft + colWidth + colGap

        val sectionPaint = Paint(labelPaint).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 20f * scale
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText(LanguageManager.getString(StringKey.TEST_INFO_ENEMIES_LABEL), leftColX, cardTop + (154f * scale), sectionPaint)
        canvas.drawText(LanguageManager.getString(StringKey.TEST_INFO_BOSSES_LABEL), rightColX, cardTop + (154f * scale), sectionPaint)

        val rowHeight = 56f * scale
        val rowGap = 6f * scale
        val rowsStartTop = cardTop + (166f * scale)

        val rowBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val rowBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f * scale
        }
        val rowNamePaint = Paint(labelPaint).apply {
            textSize = 18f * scale
            textAlign = Paint.Align.LEFT
        }
        val rowHpPaint = Paint(labelPaint).apply {
            textSize = 18f * scale
            textAlign = Paint.Align.RIGHT
        }
        val rowDmgPaint = Paint(textPaint).apply {
            textSize = 15.5f * scale
            textAlign = Paint.Align.LEFT
        }

        fun drawEnemyRow(entry: TestInfoEnemyEntry, left: Float, top: Float) {
            val rect = RectF(left, top, left + colWidth, top + rowHeight)
            val isHighlighted = entry.isEnabled || entry.activeCount > 0
            rowBgPaint.color = when {
                entry.isBoss && entry.activeCount > 0 -> Color.parseColor("#EE332610")
                isHighlighted -> Color.parseColor("#EE142B24")
                else -> Color.parseColor("#DD18202C")
            }
            rowBorderPaint.color = when {
                entry.isBoss && entry.activeCount > 0 -> Color.parseColor("#FACC15")
                isHighlighted -> Color.parseColor("#22C55E")
                else -> Color.parseColor("#334155")
            }
            canvas.drawRoundRect(rect, 11f * scale, 11f * scale, rowBgPaint)
            canvas.drawRoundRect(rect, 11f * scale, 11f * scale, rowBorderPaint)

            val padX = 11f * scale
            val nameWithCount = if (entry.activeCount > 0) "${entry.name} (${entry.activeCount})" else entry.name
            rowNamePaint.color = when {
                entry.isBoss && isHighlighted -> Color.parseColor("#FDE047")
                isHighlighted -> Color.parseColor("#F8FAFC")
                else -> Color.parseColor("#94A3B8")
            }
            canvas.drawText(nameWithCount, left + padX, top + (23f * scale), rowNamePaint)

            rowHpPaint.color = when {
                entry.isBoss && entry.activeCount > 0 -> Color.parseColor("#FB923C")
                isHighlighted -> Color.parseColor("#4ADE80")
                else -> Color.parseColor("#CBD5E1")
            }
            canvas.drawText(entry.hpText, left + colWidth - padX, top + (23f * scale), rowHpPaint)

            rowDmgPaint.color = if (isHighlighted) Color.parseColor("#E2E8F0") else Color.parseColor("#94A3B8")
            canvas.drawText(entry.damageText, left + padX, top + (45f * scale), rowDmgPaint)
        }

        for (i in snapshot.regularEnemies.indices) {
            val rowTop = rowsStartTop + i * (rowHeight + rowGap)
            drawEnemyRow(snapshot.regularEnemies[i], leftColX, rowTop)
        }
        for (i in snapshot.bossEnemies.indices) {
            val rowTop = rowsStartTop + i * (rowHeight + rowGap)
            drawEnemyRow(snapshot.bossEnemies[i], rightColX, rowTop)
        }

        // Oddeľovacia čiara medzi nepriateľmi a útokmi hráča
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            style = Paint.Style.STROKE
            strokeWidth = 2f * scale
        }
        val dividerY = cardTop + (550f * scale)
        canvas.drawLine(contentLeft, dividerY, contentRight, dividerY, dividerPaint)

        // Sekcia 2: Aktuálne hodnoty všetkých 9 útokov hráča (mriežka 3 × 3)
        canvas.drawText(LanguageManager.getString(StringKey.TEST_INFO_WEAPONS_LABEL), contentLeft, cardTop + (580f * scale), sectionPaint)

        val wGapX = 16f * scale
        val wGapY = 14f * scale
        val wCardW = (contentWidth - 2f * wGapX) / 3f
        val wCardH = 174f * scale
        val wGridTop = cardTop + (594f * scale)

        val weaponBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val weaponBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val weaponTitlePaint = Paint(labelPaint).apply {
            textSize = 18.5f * scale
            textAlign = Paint.Align.LEFT
        }
        val weaponPillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val weaponPillTextPaint = Paint(labelPaint).apply {
            textSize = 14f * scale
            textAlign = Paint.Align.CENTER
        }
        val weaponPrimaryPaint = Paint(labelPaint).apply {
            textSize = 19f * scale
            textAlign = Paint.Align.LEFT
        }
        val weaponDetailPaint = Paint(textPaint).apply {
            textSize = 16f * scale
            textAlign = Paint.Align.LEFT
        }

        for (i in snapshot.weapons.indices) {
            val weapon = snapshot.weapons[i]
            val row = i / 3
            val col = i % 3
            val left = contentLeft + col * (wCardW + wGapX)
            val top = wGridTop + row * (wCardH + wGapY)
            val wRect = RectF(left, top, left + wCardW, top + wCardH)

            weaponBgPaint.color = if (weapon.isUnlocked) Color.parseColor("#EE143322") else Color.parseColor("#DD18202C")
            weaponBorderPaint.color = if (weapon.isUnlocked) Color.parseColor("#22C55E") else Color.parseColor("#334155")
            weaponBorderPaint.strokeWidth = (if (weapon.isUnlocked) 3.2f else 2f) * scale
            canvas.drawRoundRect(wRect, 14f * scale, 14f * scale, weaponBgPaint)
            canvas.drawRoundRect(wRect, 14f * scale, 14f * scale, weaponBorderPaint)

            // Malá ikona zbrane vľavo hore
            val iconSize = 36f * scale
            val iconRect = RectF(left + (10f * scale), top + (10f * scale), left + (10f * scale) + iconSize, top + (10f * scale) + iconSize)
            canvas.save()
            canvas.clipRect(iconRect)
            hudRenderer.drawUpgradeIcon(canvas, weapon.type, iconRect)
            canvas.restore()

            // Stavový odznak (LVL X (u/7) alebo OFF) vpravo hore
            val pillText = if (weapon.isUnlocked) "L${weapon.level} (${weapon.totalUpgrades}/${weapon.maxUpgrades})" else "OFF"
            val pillW = (if (weapon.isUnlocked) 82f else 48f) * scale
            val pillH = 24f * scale
            val pillRect = RectF(wRect.right - (10f * scale) - pillW, top + (11f * scale), wRect.right - (10f * scale), top + (11f * scale) + pillH)
            weaponPillBgPaint.color = if (weapon.isUnlocked) Color.parseColor("#16A34A") else Color.parseColor("#334155")
            canvas.drawRoundRect(pillRect, 8f * scale, 8f * scale, weaponPillBgPaint)
            weaponPillTextPaint.color = if (weapon.isUnlocked) Color.parseColor("#FFFFFF") else Color.parseColor("#94A3B8")
            canvas.drawText(pillText, pillRect.centerX(), pillRect.centerY() + (5f * scale), weaponPillTextPaint)

            // Názov zbrane
            weaponTitlePaint.color = if (weapon.isUnlocked) Color.parseColor("#F8FAFC") else Color.parseColor("#94A3B8")
            canvas.drawText(getTestSettingsWeaponDisplayName(weapon.type), left + (12f * scale), top + (70f * scale), weaponTitlePaint)

            // Hlavný riadok (DMG + Kadencia / Cooldown)
            weaponPrimaryPaint.color = if (weapon.isUnlocked) Color.parseColor("#FACC15") else Color.parseColor("#64748B")
            canvas.drawText(weapon.primaryLine, left + (12f * scale), top + (102f * scale), weaponPrimaryPaint)

            // Detailné atribúty (2 riadky)
            weaponDetailPaint.color = if (weapon.isUnlocked) Color.parseColor("#E2E8F0") else Color.parseColor("#64748B")
            canvas.drawText(weapon.secondaryLine, left + (12f * scale), top + (131f * scale), weaponDetailPaint)
            canvas.drawText(weapon.tertiaryLine, left + (12f * scale), top + (156f * scale), weaponDetailPaint)
        }

        // Tlačidlo SPÄŤ
        val backRect = MenuLayoutConfig.getTestInfoBackBtnRect(screenWidth, screenHeight)
        val backBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#455A64")
            style = Paint.Style.FILL
        }
        val backTextPaint = Paint(retryBtnTextPaint).apply {
            color = Color.parseColor("#FFFFFF")
            textSize = 32f * scale
        }
        canvas.drawRoundRect(backRect, 18f * scale, 18f * scale, backBgPaint)
        canvas.drawText(
            LanguageManager.getString(StringKey.BACK_BUTTON),
            backRect.centerX(),
            backRect.centerY() + (11f * scale),
            backTextPaint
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
                tundraAurochsRenderer.drawTundraAurochs(canvas, previewTundraAurochs, 76f * scale)
            }
            DraugrRaider.Config.typeId -> {
                previewDraugrRaider.x = cx - (2f * scale)
                previewDraugrRaider.y = cy + (2f * scale)
                draugrRaiderRenderer.drawDraugrRaider(canvas, previewDraugrRaider, 84f * scale)
            }
            DraugrBonebow.Config.typeId -> {
                previewDraugrBonebow.x = cx - (2f * scale)
                previewDraugrBonebow.y = cy + (3f * scale)
                draugrBonebowRenderer.drawDraugrBonebow(canvas, previewDraugrBonebow, 78f * scale)
            }
            RunestoneConstruct.Config.typeId -> {
                previewRunestoneConstruct.x = cx
                previewRunestoneConstruct.y = cy + (3f * scale)
                runestoneConstructRenderer.drawRunestoneConstruct(canvas, previewRunestoneConstruct, 66f * scale)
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
                jotunnAurochsBossRenderer.drawJotunnAurochsBoss(canvas, previewJotunnAurochsBoss, 36f * scale, 0.5f)
            }
            DreadJarlBoss.Config.typeId -> {
                previewDreadJarlBoss.x = cx - (2f * scale)
                previewDreadJarlBoss.y = cy + (3f * scale)
                dreadJarlBossRenderer.drawDreadJarlBoss(canvas, previewDreadJarlBoss, 41f * scale, 0.45f)
            }
            DreadHuntsmanBoss.Config.typeId -> {
                previewDreadHuntsmanBoss.x = cx - (2f * scale)
                previewDreadHuntsmanBoss.y = cy + (4f * scale)
                dreadHuntsmanBossRenderer.drawDreadHuntsmanBoss(canvas, previewDreadHuntsmanBoss, 38f * scale, 0.45f)
            }
            RunarokBoss.Config.typeId -> {
                previewRunarokBoss.x = cx
                previewRunarokBoss.y = cy + (4f * scale)
                runarokBossRenderer.drawRunarokBoss(canvas, previewRunarokBoss, 33f * scale, 0.5f)
            }
        }
    }

    private fun getTestSettingsEnemyDisplayName(typeId: String): String {
        return when (typeId) {
            WalkingTree.Config.typeId -> "Walking Tree"
            WildWolf.Config.typeId -> "Wild Wolf"
            TundraAurochs.Config.typeId -> "Tundrový zubor"
            DraugrRaider.Config.typeId -> "Draugr Bojovník"
            DraugrBonebow.Config.typeId -> "Draugr Bonebow"
            RunestoneConstruct.Config.typeId -> "Runový Golem"
            WalkingTreeBoss.Config.typeId -> WalkingTreeBoss.BOSS_NAME
            AlphaWildWolfBoss.Config.typeId -> AlphaWildWolfBoss.BOSS_NAME
            JotunnAurochsBoss.Config.typeId -> JotunnAurochsBoss.BOSS_NAME
            DreadJarlBoss.Config.typeId -> DreadJarlBoss.BOSS_NAME
            DreadHuntsmanBoss.Config.typeId -> DreadHuntsmanBoss.BOSS_NAME
            RunarokBoss.Config.typeId -> RunarokBoss.BOSS_NAME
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

    fun renderGameOverModal(canvas: Canvas, gameState: GameState, screenWidth: Float, screenHeight: Float) {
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

        val btnRect = MenuLayoutConfig.getGameOverRetryBtnRect(screenWidth, screenHeight)
        val btnTextPaint = Paint(retryBtnTextPaint).apply { textSize = 36f * scale }

        canvas.drawRoundRect(btnRect, 18f * scale, 18f * scale, retryBtnPaint)
        canvas.drawText("ZNOVA HRAŤ", screenWidth / 2f, btnRect.centerY() + (12f * scale), btnTextPaint)
    }

    fun renderVictoryModal(canvas: Canvas, gameState: GameState, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val cardWidth = 680f * scale
        val cardHeight = 520f * scale
        val cardLeft = (screenWidth - cardWidth) / 2f
        val cardTop = (screenHeight - cardHeight) / 2f

        val cardRect = RectF(cardLeft, cardTop, cardLeft + cardWidth, cardTop + cardHeight)
        canvas.drawRoundRect(cardRect, 24f * scale, 24f * scale, hudBgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FACC15")
            style = Paint.Style.STROKE
            strokeWidth = 4f * scale
        }
        canvas.drawRoundRect(cardRect, 24f * scale, 24f * scale, borderPaint)

        val seconds = gameState.survivalTimeSeconds.toInt()
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        val timeString = String.format(Locale.getDefault(), "%02d:%02d", minutes, remainingSeconds)

        val titlePaint = Paint(gameOverTitlePaint).apply {
            color = Color.parseColor("#FACC15")
            textSize = 58f * scale
        }
        val levelNamePaint = Paint(labelPaint).apply {
            color = Color.parseColor("#4ADE80")
            textSize = 30f * scale
            textAlign = Paint.Align.CENTER
        }
        val subTitlePaint = Paint(textPaint).apply {
            color = Color.parseColor("#E2E8F0")
            textSize = 28f * scale
        }

        canvas.drawText(
            LanguageManager.getString(StringKey.VICTORY_TITLE),
            screenWidth / 2f,
            cardTop + (86f * scale),
            titlePaint
        )
        canvas.drawText(
            gameState.currentLevel.name.uppercase(Locale.getDefault()),
            screenWidth / 2f,
            cardTop + (136f * scale),
            levelNamePaint
        )
        canvas.drawText(
            LanguageManager.getString(StringKey.VICTORY_SUBTITLE),
            screenWidth / 2f,
            cardTop + (182f * scale),
            subTitlePaint
        )
        val survivedText = String.format(
            Locale.getDefault(),
            LanguageManager.getString(StringKey.SURVIVED_TIME),
            timeString
        )
        canvas.drawText(survivedText, screenWidth / 2f, cardTop + (232f * scale), subTitlePaint)

        val btnTextPaint = Paint(retryBtnTextPaint).apply { textSize = 34f * scale }

        // 1. ZNOVA HRAŤ
        val replayRect = MenuLayoutConfig.getVictoryReplayBtnRect(screenWidth, screenHeight)
        val replayBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#16A34A")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(replayRect, 18f * scale, 18f * scale, replayBgPaint)
        canvas.drawText(
            LanguageManager.getString(StringKey.RETRY_BUTTON),
            replayRect.centerX(),
            replayRect.centerY() + (12f * scale),
            btnTextPaint
        )

        // 2. HLAVNÉ MENU
        val menuRect = MenuLayoutConfig.getVictoryMainMenuBtnRect(screenWidth, screenHeight)
        val menuBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#37474F")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(menuRect, 18f * scale, 18f * scale, menuBgPaint)
        canvas.drawText(
            LanguageManager.getString(StringKey.MAIN_MENU_BUTTON),
            menuRect.centerX(),
            menuRect.centerY() + (12f * scale),
            btnTextPaint
        )
    }

    fun renderLevelUpModal(canvas: Canvas, gameState: GameState, screenWidth: Float, screenHeight: Float) {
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
            val cardRect = MenuLayoutConfig.getLevelUpCardRect(i, screenWidth, screenHeight)

            canvas.drawRoundRect(cardRect, 20f * scale, 20f * scale, cardBgPaint)

            val isHeal = option.type == UpgradeType.HEAL_FALLBACK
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

            hudRenderer.drawUpgradeIcon(canvas, option.type, iconRect)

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

    fun renderRestartConfirmModal(canvas: Canvas, screenWidth: Float, screenHeight: Float) {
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

        // 1. ÁNO (YES)
        val yesRect = MenuLayoutConfig.getRestartConfirmYesBtnRect(screenWidth, screenHeight)
        val yesBgPaint = Paint().apply { color = Color.parseColor("#C62828"); style = Paint.Style.FILL }
        canvas.drawRoundRect(yesRect, 18f * scale, 18f * scale, yesBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.YES_BUTTON), yesRect.centerX(), yesRect.centerY() + (11f * scale), btnTextPaint)

        // 2. NIE (NO)
        val noRect = MenuLayoutConfig.getRestartConfirmNoBtnRect(screenWidth, screenHeight)
        val noBgPaint = Paint().apply { color = Color.parseColor("#455A64"); style = Paint.Style.FILL }
        canvas.drawRoundRect(noRect, 18f * scale, 18f * scale, noBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.NO_BUTTON), noRect.centerX(), noRect.centerY() + (11f * scale), btnTextPaint)
    }

    fun renderMainMenuConfirmModal(canvas: Canvas, screenWidth: Float, screenHeight: Float) {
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

        // 1. ÁNO (YES)
        val yesRect = MenuLayoutConfig.getMainMenuConfirmYesBtnRect(screenWidth, screenHeight)
        val yesBgPaint = Paint().apply { color = Color.parseColor("#C62828"); style = Paint.Style.FILL }
        canvas.drawRoundRect(yesRect, 18f * scale, 18f * scale, yesBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.YES_BUTTON), yesRect.centerX(), yesRect.centerY() + (11f * scale), btnTextPaint)

        // 2. NIE (NO)
        val noRect = MenuLayoutConfig.getMainMenuConfirmNoBtnRect(screenWidth, screenHeight)
        val noBgPaint = Paint().apply { color = Color.parseColor("#455A64"); style = Paint.Style.FILL }
        canvas.drawRoundRect(noRect, 18f * scale, 18f * scale, noBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.NO_BUTTON), noRect.centerX(), noRect.centerY() + (11f * scale), btnTextPaint)
    }

    private fun drawTextMultiline(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Float,
        lineHeight: Float,
        paint: Paint
    ) {
        val paragraphs = text.split("\n")
        val lines = mutableListOf<String>()

        for (paragraph in paragraphs) {
            val words = paragraph.split(" ")
            var currentLine = StringBuilder()

            for (word in words) {
                val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
                if (paint.measureText(testLine) <= maxWidth) {
                    currentLine.append(if (currentLine.isEmpty()) word else " $word")
                } else {
                    if (currentLine.isNotEmpty()) lines.add(currentLine.toString())
                    currentLine = StringBuilder(word)
                }
            }
            if (currentLine.isNotEmpty()) lines.add(currentLine.toString())
        }

        var currentY = y
        for (line in lines) {
            canvas.drawText(line, x, currentY, paint)
            currentY += lineHeight
        }
    }
}
