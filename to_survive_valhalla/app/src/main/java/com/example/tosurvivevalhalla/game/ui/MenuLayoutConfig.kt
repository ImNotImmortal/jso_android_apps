package com.example.tosurvivevalhalla.game.ui

import android.graphics.RectF
import com.example.tosurvivevalhalla.game.TopHudConfig
import com.example.tosurvivevalhalla.levels.testing.TestingLevel
import com.example.tosurvivevalhalla.upgrades.UpgradeType

/**
 * Konfigurácia a výpočty layout obdĺžnikov (RectF) pre tlačidlá a modaly v hre.
 */
object MenuLayoutConfig {

    private const val TEST_SETTINGS_CARD_WIDTH = 920f
    const val TEST_SETTINGS_CARD_HEIGHT = 1280f

    const val PAUSE_CARD_HEIGHT_NORMAL = 580f
    const val PAUSE_CARD_HEIGHT_TEST = 840f
    const val PAUSE_BTN_HEIGHT = 112f
    const val PAUSE_RESUME_OFFSET_Y = 170f
    const val PAUSE_TEST_SETTINGS_OFFSET_Y = 300f
    const val PAUSE_TEST_INFO_OFFSET_Y = 430f
    const val PAUSE_RESTART_NORMAL_OFFSET_Y = 300f
    const val PAUSE_RESTART_TEST_OFFSET_Y = 560f
    const val PAUSE_EXIT_NORMAL_OFFSET_Y = 430f
    const val PAUSE_EXIT_TEST_OFFSET_Y = 690f
    const val TEST_INFO_BACK_BTN_OFFSET_Y = 1172f
    const val TEST_INFO_BACK_BTN_HEIGHT = 74f

    val TEST_SETTINGS_ENEMY_IDS: List<String> = TestingLevel.TEST_ENEMY_TYPE_IDS

    val TEST_SETTINGS_REGULAR_ENEMY_COUNT: Int = TestingLevel.spawnRules.count { !it.enemyConfig.isBoss }

    val TEST_SETTINGS_WEAPON_TYPES: List<UpgradeType> = TestingLevel.TEST_WEAPON_TYPES

    private fun getTestSettingsScale(screenWidth: Float, screenHeight: Float): Float {
        return minOf(screenWidth / 1080f, screenHeight / 1520f).coerceAtLeast(0.45f)
    }

    fun getMainMenuStartBtnRect(screenWidth: Float, screenHeight: Float): RectF {
        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val btnWidth = 540f * scale
        val btnHeight = 110f * scale
        val cx = screenWidth / 2f
        val cy = (screenHeight / 2f) - (165f * scale)
        return RectF(cx - btnWidth / 2f, cy - btnHeight / 2f, cx + btnWidth / 2f, cy + btnHeight / 2f)
    }

    fun getMainMenuLevel1BtnRect(screenWidth: Float, screenHeight: Float): RectF {
        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val btnWidth = 540f * scale
        val btnHeight = 110f * scale
        val cx = screenWidth / 2f
        val cy = (screenHeight / 2f) - (30f * scale)
        return RectF(cx - btnWidth / 2f, cy - btnHeight / 2f, cx + btnWidth / 2f, cy + btnHeight / 2f)
    }

    fun getMainMenuTestGameBtnRect(screenWidth: Float, screenHeight: Float): RectF {
        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val btnWidth = 540f * scale
        val btnHeight = 110f * scale
        val cx = screenWidth / 2f
        val cy = (screenHeight / 2f) + (105f * scale)
        return RectF(cx - btnWidth / 2f, cy - btnHeight / 2f, cx + btnWidth / 2f, cy + btnHeight / 2f)
    }

    fun getMainMenuExitBtnRect(screenWidth: Float, screenHeight: Float): RectF {
        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val btnWidth = 540f * scale
        val btnHeight = 110f * scale
        val cx = screenWidth / 2f
        val cy = (screenHeight / 2f) + (240f * scale)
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

    fun getTestSettingsEnemyTileRect(index: Int, screenWidth: Float, screenHeight: Float): RectF {
        val scale = getTestSettingsScale(screenWidth, screenHeight)
        val cardHeight = TEST_SETTINGS_CARD_HEIGHT * scale
        val cardTop = (screenHeight - cardHeight) / 2f
        val tileH = 166f * scale
        val totalRowW = 838f * scale
        val startX = (screenWidth - totalRowW) / 2f

        val regularCount = TEST_SETTINGS_REGULAR_ENEMY_COUNT
        val isRegularRow = index < regularCount
        val colsInRow = if (isRegularRow) regularCount.coerceAtLeast(1) else (TEST_SETTINGS_ENEMY_IDS.size - regularCount).coerceAtLeast(1)
        val col = if (isRegularRow) index else (index - regularCount)
        val gapX = when {
            colsInRow >= 6 -> 10f * scale
            colsInRow >= 5 -> 12f * scale
            colsInRow >= 4 -> 18f * scale
            else -> 20f * scale
        }
        val tileW = (totalRowW - (colsInRow - 1) * gapX) / colsInRow

        val left = startX + col * (tileW + gapX)
        val top = if (isRegularRow) cardTop + (152f * scale) else cardTop + (366f * scale)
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

    fun getTestInfoBackBtnRect(screenWidth: Float, screenHeight: Float): RectF {
        val scale = getTestSettingsScale(screenWidth, screenHeight)
        val cardHeight = TEST_SETTINGS_CARD_HEIGHT * scale
        val cardTop = (screenHeight - cardHeight) / 2f
        val btnWidth = 440f * scale
        val btnHeight = TEST_INFO_BACK_BTN_HEIGHT * scale
        val btnLeft = (screenWidth - btnWidth) / 2f
        val btnTop = cardTop + (TEST_INFO_BACK_BTN_OFFSET_Y * scale)
        return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
    }

    fun getPauseResumeBtnRect(screenWidth: Float, screenHeight: Float, isTestGameMode: Boolean = false): RectF {
        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val cardHeight = (if (isTestGameMode) PAUSE_CARD_HEIGHT_TEST else PAUSE_CARD_HEIGHT_NORMAL) * scale
        val cardTop = (screenHeight - cardHeight) / 2f
        val btnWidth = 500f * scale
        val btnHeight = PAUSE_BTN_HEIGHT * scale
        val btnLeft = (screenWidth - btnWidth) / 2f
        val btnTop = cardTop + (PAUSE_RESUME_OFFSET_Y * scale)
        return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
    }

    fun getPauseTestSettingsBtnRect(screenWidth: Float, screenHeight: Float): RectF {
        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val cardHeight = PAUSE_CARD_HEIGHT_TEST * scale
        val cardTop = (screenHeight - cardHeight) / 2f
        val btnWidth = 500f * scale
        val btnHeight = PAUSE_BTN_HEIGHT * scale
        val btnLeft = (screenWidth - btnWidth) / 2f
        val btnTop = cardTop + (PAUSE_TEST_SETTINGS_OFFSET_Y * scale)
        return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
    }

    fun getPauseTestInfoBtnRect(screenWidth: Float, screenHeight: Float): RectF {
        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val cardHeight = PAUSE_CARD_HEIGHT_TEST * scale
        val cardTop = (screenHeight - cardHeight) / 2f
        val btnWidth = 500f * scale
        val btnHeight = PAUSE_BTN_HEIGHT * scale
        val btnLeft = (screenWidth - btnWidth) / 2f
        val btnTop = cardTop + (PAUSE_TEST_INFO_OFFSET_Y * scale)
        return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
    }

    fun getPauseRestartBtnRect(screenWidth: Float, screenHeight: Float, isTestGameMode: Boolean = false): RectF {
        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val cardHeight = (if (isTestGameMode) PAUSE_CARD_HEIGHT_TEST else PAUSE_CARD_HEIGHT_NORMAL) * scale
        val cardTop = (screenHeight - cardHeight) / 2f
        val btnWidth = 500f * scale
        val btnHeight = PAUSE_BTN_HEIGHT * scale
        val btnLeft = (screenWidth - btnWidth) / 2f
        val btnTop = cardTop + (if (isTestGameMode) PAUSE_RESTART_TEST_OFFSET_Y else PAUSE_RESTART_NORMAL_OFFSET_Y) * scale
        return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
    }

    fun getPauseExitBtnRect(screenWidth: Float, screenHeight: Float, isTestGameMode: Boolean = false): RectF {
        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val cardHeight = (if (isTestGameMode) PAUSE_CARD_HEIGHT_TEST else PAUSE_CARD_HEIGHT_NORMAL) * scale
        val cardTop = (screenHeight - cardHeight) / 2f
        val btnWidth = 500f * scale
        val btnHeight = PAUSE_BTN_HEIGHT * scale
        val btnLeft = (screenWidth - btnWidth) / 2f
        val btnTop = cardTop + (if (isTestGameMode) PAUSE_EXIT_TEST_OFFSET_Y else PAUSE_EXIT_NORMAL_OFFSET_Y) * scale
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

    fun getVictoryReplayBtnRect(screenWidth: Float, screenHeight: Float): RectF {
        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val cardHeight = 520f * scale
        val cardTop = (screenHeight - cardHeight) / 2f
        val btnWidth = 480f * scale
        val btnHeight = 82f * scale
        val btnLeft = (screenWidth - btnWidth) / 2f
        val btnTop = cardTop + (285f * scale)
        return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
    }

    fun getVictoryMainMenuBtnRect(screenWidth: Float, screenHeight: Float): RectF {
        val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
        val cardHeight = 520f * scale
        val cardTop = (screenHeight - cardHeight) / 2f
        val btnWidth = 480f * scale
        val btnHeight = 82f * scale
        val btnLeft = (screenWidth - btnWidth) / 2f
        val btnTop = cardTop + (388f * scale)
        return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
    }
}
