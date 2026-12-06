package com.example.tosurvivevalhalla.game

import android.graphics.RectF

/**
 * Zafixovaná konfigurácia a layout parametre horného HUD (Heads-Up Display).
 * Tieto hodnoty a výpočty pozícií sú zafixované pre garantovanie konzistentného vzhľadu a správania pauzy.
 */
object TopHudConfig {
    const val BASE_SCREEN_WIDTH = 1080f

    // Základné rozmery (pred škálovaním)
    const val BASE_HP_BANNER_WIDTH = 260f
    const val BASE_TIME_BANNER_WIDTH = 140f
    const val BASE_XP_BANNER_WIDTH = 260f
    const val BASE_PAUSE_BUTTON_WIDTH = 90f
    const val BASE_BANNER_HEIGHT = 100f
    const val BASE_SPACING = 10f
    const val BASE_TOP_MARGIN = 160f
    const val BASE_TOUCH_MARGIN = 14f

    // Veľkosti písma (sp)
    const val FONT_SIZE_HP_TEXT = 24f
    const val FONT_SIZE_TIME_TEXT = 42f
    const val FONT_SIZE_XP_TEXT = 24f
    const val FONT_SIZE_LEVEL_TEXT = 24f

    // Boss HP Bar parametre pod horným UI (podporuje viacerých bossov pod sebou)
    const val BASE_BOSS_BAR_WIDTH = 560f
    const val BASE_BOSS_BAR_HEIGHT = 32f
    const val BASE_BOSS_BAR_TOP_OFFSET = 285f
    const val BASE_BOSS_BAR_SPACING = 36f
    const val FONT_SIZE_BOSS_NAME = 18f
    const val FONT_SIZE_BOSS_HP_TEXT = 16f

    /**
     * Vypočíta rozmery a pozície prvkov horného HUD pre danú šírku obrazovky.
     */
    fun calculateLayout(screenWidth: Float): Layout {
        val scale = (screenWidth / BASE_SCREEN_WIDTH).coerceAtLeast(0.5f)

        val hpBannerWidth = BASE_HP_BANNER_WIDTH * scale
        val timeBannerWidth = BASE_TIME_BANNER_WIDTH * scale
        val xpBannerWidth = BASE_XP_BANNER_WIDTH * scale
        val pauseButtonWidth = BASE_PAUSE_BUTTON_WIDTH * scale
        val bannerHeight = BASE_BANNER_HEIGHT * scale
        val spacing = BASE_SPACING * scale
        val top = BASE_TOP_MARGIN * scale

        // 1. Odohratý čas (Presný stred obrazovky)
        val timeBannerLeft = (screenWidth - timeBannerWidth) / 2f
        val timeRect = RectF(timeBannerLeft, top, timeBannerLeft + timeBannerWidth, top + bannerHeight)

        // 2. Životy (Vľavo od času)
        val hpBannerLeft = timeBannerLeft - spacing - hpBannerWidth
        val hpRect = RectF(hpBannerLeft, top, hpBannerLeft + hpBannerWidth, top + bannerHeight)

        // 3. XP Bar & Level (Vpravo od času)
        val xpBannerLeft = timeBannerLeft + timeBannerWidth + spacing
        val xpRect = RectF(xpBannerLeft, top, xpBannerLeft + xpBannerWidth, top + bannerHeight)

        // 4. Tlačidlo Pauza (Vpravo od XP baru)
        val pauseBannerLeft = xpBannerLeft + xpBannerWidth + spacing
        val pauseRect = RectF(pauseBannerLeft, top, pauseBannerLeft + pauseButtonWidth, top + bannerHeight)

        val touchMargin = BASE_TOUCH_MARGIN * scale
        val pauseTouchRect = RectF(
            pauseBannerLeft - touchMargin,
            top - touchMargin,
            pauseBannerLeft + pauseButtonWidth + touchMargin,
            top + bannerHeight + touchMargin,
        )

        return Layout(
            scale = scale,
            bannerHeight = bannerHeight,
            top = top,
            hpRect = hpRect,
            hpBannerWidth = hpBannerWidth,
            timeRect = timeRect,
            timeBannerWidth = timeBannerWidth,
            xpRect = xpRect,
            xpBannerWidth = xpBannerWidth,
            pauseRect = pauseRect,
            pauseTouchRect = pauseTouchRect,
        )
    }

    /**
     * Vypočíta rozmery a pozíciu HP baru pre bossa na indexe [bossIndex] pod horným UI.
     */
    fun calculateBossBarLayout(screenWidth: Float, bossIndex: Int = 0): BossBarLayout {
        val scale = (screenWidth / BASE_SCREEN_WIDTH).coerceAtLeast(0.5f)
        val barWidth = BASE_BOSS_BAR_WIDTH * scale
        val barHeight = BASE_BOSS_BAR_HEIGHT * scale
        val itemSpacing = BASE_BOSS_BAR_SPACING * scale
        val top = (BASE_BOSS_BAR_TOP_OFFSET * scale) + (bossIndex * (barHeight + itemSpacing))
        val left = (screenWidth - barWidth) / 2f
        val rect = RectF(left, top, left + barWidth, top + barHeight)

        return BossBarLayout(
            scale = scale,
            rect = rect,
            width = barWidth,
            height = barHeight,
            top = top,
        )
    }

    data class Layout(
        val scale: Float,
        val bannerHeight: Float,
        val top: Float,
        val hpRect: RectF,
        val hpBannerWidth: Float,
        val timeRect: RectF,
        val timeBannerWidth: Float,
        val xpRect: RectF,
        val xpBannerWidth: Float,
        val pauseRect: RectF,
        val pauseTouchRect: RectF,
    )

    data class BossBarLayout(
        val scale: Float,
        val rect: RectF,
        val width: Float,
        val height: Float,
        val top: Float,
    )
}
