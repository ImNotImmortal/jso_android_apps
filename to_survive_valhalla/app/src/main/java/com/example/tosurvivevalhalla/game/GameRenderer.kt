package com.example.tosurvivevalhalla.game

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import java.util.Locale
import kotlin.math.atan2

/**
 * Vykresľovač hry. Zabezpečuje kreslenie prostredia, hráča, nepriateľov, šípov, XP guličiek,
 * čistého HUD bez popiskov posunutého nižšie pod kameru/výrez, akčných slotov, pauzy a Game Over okna.
 */
class GameRenderer {

    private val bgPaint = Paint().apply {
        color = Color.parseColor("#121620")
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint().apply {
        color = Color.parseColor("#1C2333")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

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

    private val arrowShaftPaint = Paint().apply {
        color = Color.parseColor("#F5E6C8")
        strokeWidth = 6f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        isAntiAlias = true
    }

    private val arrowTipPaint = Paint().apply {
        color = Color.parseColor("#D0E0F0")
        style = Paint.Style.FILL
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

    // Pixel Art Bitmapy pre postavičky
    private val vikingBitmap: Bitmap = createVikingPixelArtBitmap()
    private val deadTreeBitmap: Bitmap = createDeadTreePixelArtBitmap()

    fun render(canvas: Canvas, gameState: GameState) {
        val width = canvas.width.toFloat()
        val height = canvas.height.toFloat()

        // 1. Pozadie a mriežka
        canvas.drawRect(0f, 0f, width, height, bgPaint)

        val tileSize = 120f
        var x = 0f
        while (x < width) {
            canvas.drawLine(x, 0f, x, height, gridPaint)
            x += tileSize
        }
        var y = 0f
        while (y < height) {
            canvas.drawLine(0f, y, width, y, gridPaint)
            y += tileSize
        }

        // 2. Vykreslenie Nepriateľov (Mŕtve pne)
        val enemySpriteSize = 110f
        val spritePaint = Paint().apply { isFilterBitmap = false }

        for (enemy in gameState.enemySpawner.enemies) {
            if (!enemy.isAlive) continue

            val enemyRect = RectF(
                enemy.x - enemySpriteSize / 2f,
                enemy.y - enemySpriteSize / 2f,
                enemy.x + enemySpriteSize / 2f,
                enemy.y + enemySpriteSize / 2f
            )
            canvas.drawBitmap(deadTreeBitmap, null, enemyRect, spritePaint)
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

        // 4. Vykreslenie Vikingského bojovníka
        val player = gameState.player
        val playerSpriteSize = 128f

        val playerRect = RectF(
            player.x - playerSpriteSize / 2f,
            player.y - playerSpriteSize / 2f,
            player.x + playerSpriteSize / 2f,
            player.y + playerSpriteSize / 2f
        )

        canvas.save()
        if (!player.isFacingRight) {
            canvas.scale(-1f, 1f, player.x, player.y)
        }
        canvas.drawBitmap(vikingBitmap, null, playerRect, spritePaint)
        canvas.restore()

        // 5. Vykreslenie Šípov
        for (arrow in gameState.bow.arrows) {
            if (!arrow.isActive) continue

            canvas.save()
            val angle = Math.toDegrees(atan2(arrow.dirY.toDouble(), arrow.dirX.toDouble())).toFloat()
            canvas.rotate(angle, arrow.x, arrow.y)

            canvas.drawLine(arrow.x - 16f, arrow.y, arrow.x + 12f, arrow.y, arrowShaftPaint)

            val tipPath = Path().apply {
                moveTo(arrow.x + 18f, arrow.y)
                lineTo(arrow.x + 10f, arrow.y - 6f)
                lineTo(arrow.x + 10f, arrow.y + 6f)
                close()
            }
            canvas.drawPath(tipPath, arrowTipPaint)

            canvas.restore()
        }

        // 6. Joystick, HUD a Action Bars sa vykresľujú iba ak nie je otvorené Hlavné Menu
        if (!gameState.isMainMenuOpen) {
            gameState.joystick.render(canvas)
            renderHUD(canvas, gameState, width)
            renderActionBars(canvas, width, height)
        }

        // 9. Modálne okná pre Hlavné Menu, Pauzu a Game Over
        if (gameState.isMainMenuOpen) {
            renderMainMenu(canvas, width, height)
        } else if (gameState.isGameOver) {
            renderGameOverModal(canvas, gameState, width, height)
        } else if (gameState.isPaused) {
            renderPauseModal(canvas, width, height)
        }
    }

    private fun renderHUD(canvas: Canvas, gameState: GameState, screenWidth: Float) {
        val player = gameState.player

        val hpBannerWidth = 310f
        val timeBannerWidth = 360f
        val xpBannerWidth = 310f
        val bannerHeight = 110f // Kompaktnejšia výška
        val spacing = 12f
        val top = 180f // Posunuté nižšie pod výrez kamery

        val totalWidth = hpBannerWidth + spacing + timeBannerWidth + spacing + xpBannerWidth
        val startLeft = (screenWidth - totalWidth) / 2f

        // --- 1. ŽIVOTY (VĽAVO - BEZ POPISKU, CENTROVANÝ BAR) ---
        val hpRect = RectF(startLeft, top, startLeft + hpBannerWidth, top + bannerHeight)
        canvas.drawRoundRect(hpRect, 20f, 20f, hudBgPaint)

        val barMarginX = 20f
        val barTop = top + 22f
        val barHeight = 66f
        val barWidth = hpBannerWidth - (barMarginX * 2)
        val hpRatio = (player.hp / player.maxHp).coerceIn(0f, 1f)

        val bgBarRect = RectF(startLeft + barMarginX, barTop, startLeft + barMarginX + barWidth, barTop + barHeight)
        val fillBarRect = RectF(startLeft + barMarginX, barTop, startLeft + barMarginX + (barWidth * hpRatio), barTop + barHeight)

        canvas.drawRoundRect(bgBarRect, 10f, 10f, hpBgPaint)
        if (hpRatio > 0f) {
            canvas.drawRoundRect(fillBarRect, 10f, 10f, hpFillPaint)
        }

        val hpText = "${player.hp.toInt()} / ${player.maxHp.toInt()}"
        val hpTextPaint = Paint(labelPaint).apply {
            color = Color.parseColor("#FFFFFF")
            textSize = 28f
            isFakeBoldText = true
        }
        canvas.drawText(hpText, startLeft + hpBannerWidth / 2f, barTop + 42f, hpTextPaint)

        // --- 2. SURVIVAL TIME (UPROSTRED - BEZ POPISKU) ---
        val timeBannerLeft = startLeft + hpBannerWidth + spacing
        val timeRect = RectF(timeBannerLeft, top, timeBannerLeft + timeBannerWidth, top + bannerHeight)
        canvas.drawRoundRect(timeRect, 20f, 20f, hudBgPaint)

        val seconds = gameState.survivalTimeSeconds.toInt()
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        val timeString = String.format(Locale.getDefault(), "%02d:%02d", minutes, remainingSeconds)

        canvas.drawText(timeString, timeBannerLeft + timeBannerWidth / 2f, top + 72f, textPaint.apply { textSize = 52f })

        // --- 3. XP BAR & LEVEL (VPRAVO - BEZ POPISKU) ---
        val xpBannerLeft = timeBannerLeft + timeBannerWidth + spacing
        val xpRect = RectF(xpBannerLeft, top, xpBannerLeft + xpBannerWidth, top + bannerHeight)
        canvas.drawRoundRect(xpRect, 20f, 20f, hudBgPaint)

        val xpBarTop = top + 22f
        val xpBarHeight = 66f
        val xpBarWidth = xpBannerWidth - (barMarginX * 2)

        val xpRatio = (player.xp.toFloat() / player.xpToNextLevel.toFloat()).coerceIn(0f, 1f)
        val xpBgBarRect = RectF(xpBannerLeft + barMarginX, xpBarTop, xpBannerLeft + barMarginX + xpBarWidth, xpBarTop + xpBarHeight)
        val xpFillBarRect = RectF(xpBannerLeft + barMarginX, xpBarTop, xpBannerLeft + barMarginX + (xpBarWidth * xpRatio), xpBarTop + xpBarHeight)

        canvas.drawRoundRect(xpBgBarRect, 10f, 10f, xpBgPaint)
        if (xpRatio > 0f) {
            canvas.drawRoundRect(xpFillBarRect, 10f, 10f, xpFillPaint)
        }

        val xpText = "${player.xp} / ${player.xpToNextLevel} XP"
        val xpTextPaint = Paint(labelPaint).apply {
            color = Color.parseColor("#FFFFFF")
            textSize = 20f
            isFakeBoldText = true
        }
        canvas.drawText(xpText, xpBannerLeft + barMarginX + xpBarWidth / 2f - 35f, barTop + 41f, xpTextPaint)

        val levelText = "LVL ${player.level}"
        val levelTextPaint = Paint(labelPaint).apply {
            color = Color.parseColor("#00E5FF")
            textSize = 28f
            isFakeBoldText = true
        }
        canvas.drawText(levelText, xpBannerLeft + xpBannerWidth - 65f, barTop + 42f, levelTextPaint)
    }

    private fun renderActionBars(canvas: Canvas, screenWidth: Float, screenHeight: Float) {
        val cols = 8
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

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val left = startX + c * (slotSize + spacing)
                val top = startY + r * (slotSize + spacing)
                val slotRect = RectF(left, top, left + slotSize, top + slotSize)

                canvas.drawRoundRect(slotRect, 16f, 16f, hudBgPaint)
                canvas.drawRoundRect(slotRect, 16f, 16f, slotBorder)

                if (r == 0 && c == 0) {
                    drawAnatomicalBowIcon(canvas, slotRect)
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

    private fun renderPauseModal(canvas: Canvas, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val cardWidth = 600f
        val cardHeight = 520f
        val cardLeft = (screenWidth - cardWidth) / 2f
        val cardTop = (screenHeight - cardHeight) / 2f

        val cardRect = RectF(cardLeft, cardTop, cardLeft + cardWidth, cardTop + cardHeight)
        canvas.drawRoundRect(cardRect, 24f, 24f, hudBgPaint)

        canvas.drawText(LanguageManager.getString(StringKey.PAUSE_TITLE), screenWidth / 2f, cardTop + 70f, pauseTitlePaint)
        canvas.drawText(LanguageManager.getString(StringKey.PAUSE_SUBTITLE), screenWidth / 2f, cardTop + 125f, textPaint.apply { textSize = 28f })

        // 1. POKRAČOVAŤ (RESUME)
        val resumeRect = getPauseResumeBtnRect(screenWidth, screenHeight)
        canvas.drawRoundRect(resumeRect, 16f, 16f, retryBtnPaint)
        canvas.drawText(LanguageManager.getString(StringKey.RESUME_BUTTON), resumeRect.centerX(), resumeRect.centerY() + 10f, retryBtnTextPaint)

        // 2. REŠTART (RESTART)
        val restartRect = getPauseRestartBtnRect(screenWidth, screenHeight)
        val restartBgPaint = Paint().apply { color = Color.parseColor("#C62828"); style = Paint.Style.FILL }
        canvas.drawRoundRect(restartRect, 16f, 16f, restartBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.RESTART_BUTTON), restartRect.centerX(), restartRect.centerY() + 10f, retryBtnTextPaint)

        // 3. HLAVNÉ MENU (MAIN MENU)
        val menuRect = getPauseMainMenuBtnRect(screenWidth, screenHeight)
        val menuBgPaint = Paint().apply { color = Color.parseColor("#37474F"); style = Paint.Style.FILL }
        canvas.drawRoundRect(menuRect, 16f, 16f, menuBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.MAIN_MENU_BUTTON), menuRect.centerX(), menuRect.centerY() + 10f, retryBtnTextPaint)

        // 4. NASTAVENIA (SETTINGS)
        val settingsRect = getPauseSettingsBtnRect(screenWidth, screenHeight)
        val settingsBgPaint = Paint().apply { color = Color.parseColor("#455A64"); style = Paint.Style.FILL }
        canvas.drawRoundRect(settingsRect, 16f, 16f, settingsBgPaint)
        canvas.drawText(LanguageManager.getString(StringKey.SETTINGS_BUTTON), settingsRect.centerX(), settingsRect.centerY() + 10f, retryBtnTextPaint)
    }

    private fun renderGameOverModal(canvas: Canvas, gameState: GameState, screenWidth: Float, screenHeight: Float) {
        canvas.drawRect(0f, 0f, screenWidth, screenHeight, overlayPaint)

        val cardWidth = 560f
        val cardHeight = 400f
        val cardLeft = (screenWidth - cardWidth) / 2f
        val cardTop = (screenHeight - cardHeight) / 2f

        val cardRect = RectF(cardLeft, cardTop, cardLeft + cardWidth, cardTop + cardHeight)
        canvas.drawRoundRect(cardRect, 24f, 24f, hudBgPaint)

        val seconds = gameState.survivalTimeSeconds.toInt()
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        val timeString = String.format(Locale.getDefault(), "%02d:%02d", minutes, remainingSeconds)

        canvas.drawText("PADOL SI V BOJI", screenWidth / 2f, cardTop + 80f, gameOverTitlePaint)

        val subText = "Prežil si: $timeString"
        canvas.drawText(subText, screenWidth / 2f, cardTop + 160f, textPaint)

        val btnWidth = 360f
        val btnHeight = 80f
        val btnLeft = (screenWidth - btnWidth) / 2f
        val btnTop = cardTop + 240f

        val btnRect = RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        canvas.drawRoundRect(btnRect, 16f, 16f, retryBtnPaint)
        canvas.drawText("ZNOVA HRAŤ", screenWidth / 2f, btnTop + 52f, retryBtnTextPaint)
    }

    private fun createVikingPixelArtBitmap(): Bitmap {
        val size = 16
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)

        val _0 = 0x00000000.toInt()
        val H = 0xFF8B9BB4.toInt()
        val G = 0xFFD4AF37.toInt()
        val F = 0xFFFFC896.toInt()
        val E = 0xFF1A1A1A.toInt()
        val B = 0xFFD9572B.toInt()
        val T = 0xFFA82B2B.toInt()
        val L = 0xFF593822.toInt()
        val S = 0xFF4A5468.toInt()
        val A = 0xFFC0D0E0.toInt()

        val pixels = intArrayOf(
            _0, _0, _0, G, _0, _0, _0, _0, _0, _0, _0, G, _0, _0, _0, _0,
            _0, _0, G, H, H, _0, _0, _0, _0, H, H, G, _0, _0, _0, _0,
            _0, _0, _0, H, H, H, G, G, H, H, H, _0, _0, _0, _0, _0,
            _0, _0, _0, H, F, F, F, F, F, F, H, _0, _0, _0, _0, _0,
            _0, _0, _0, H, E, F, F, F, E, F, H, _0, _0, _0, _0, _0,
            _0, _0, _0, B, B, B, B, B, B, B, B, _0, _0, _0, _0, _0,
            _0, _0, B, B, B, B, B, B, B, B, B, B, _0, _0, _0, _0,
            _0, _0, _0, B, B, B, B, B, B, B, B, _0, _0, _0, _0, _0,
            _0, S, S, T, T, T, T, T, T, T, T, A, A, _0, _0, _0,
            S, S, S, S, T, T, T, T, T, T, T, A, A, A, _0, _0,
            S, S, S, S, T, T, L, L, T, T, T, _0, A, _0, _0, _0,
            _0, S, S, T, T, L, G, G, L, T, T, _0, _0, _0, _0, _0,
            _0, _0, _0, T, T, T, T, T, T, T, T, _0, _0, _0, _0, _0,
            _0, _0, _0, L, L, _0, _0, _0, _0, L, L, _0, _0, _0, _0, _0,
            _0, _0, _0, L, L, _0, _0, _0, _0, L, L, _0, _0, _0, _0, _0,
            _0, _0, _0, L, L, _0, _0, _0, _0, L, L, _0, _0, _0, _0, _0
        )

        bitmap.setPixels(pixels, 0, size, 0, 0, size, size)
        return bitmap
    }

    private fun createDeadTreePixelArtBitmap(): Bitmap {
        val size = 16
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)

        val _0 = 0x00000000.toInt()
        val W = 0xFF5D3A1A.toInt()
        val D = 0xFF3D2410.toInt()
        val L = 0xFF7D522A.toInt()
        val R = 0xFFFF1A1A.toInt()
        val Y = 0xFFFFD700.toInt()
        val M = 0xFF2A5A35.toInt()

        val pixels = intArrayOf(
            _0, _0, D, W, _0, _0, W, D, _0, W, D, _0, _0, _0, _0, _0,
            _0, D, W, L, L, W, L, L, W, L, W, D, _0, _0, _0, _0,
            _0, W, L, D, D, L, D, D, L, D, W, D, _0, _0, _0, _0,
            _0, D, W, W, W, W, W, W, W, W, W, D, _0, _0, _0, _0,
            _0, W, D, R, Y, R, D, D, R, Y, R, W, _0, _0, _0, _0,
            _0, W, D, R, R, R, D, D, R, R, R, W, _0, _0, _0, _0,
            _0, D, W, W, D, D, D, D, D, W, W, D, _0, _0, _0, _0,
            _0, W, D, W, W, M, M, W, W, D, W, D, _0, _0, _0, _0,
            _0, W, D, M, W, W, W, W, M, D, W, D, _0, _0, _0, _0,
            _0, D, W, W, D, W, W, D, W, W, W, D, _0, _0, _0, _0,
            _0, W, D, W, W, W, W, W, W, D, W, D, _0, _0, _0, _0,
            _0, D, W, W, D, W, W, D, W, W, W, D, _0, _0, _0, _0,
            D, W, D, _0, W, D, _0, D, W, _0, D, W, D, _0, _0, _0,
            W, D, _0, _0, D, W, _0, W, D, _0, _0, D, W, _0, _0, _0,
            W, D, _0, _0, _0, D, _0, D, _0, _0, _0, _0, D, _0, _0, _0,
            _0, _0, _0, _0, _0, _0, _0, _0, _0, _0, _0, _0, _0, _0, _0, _0
        )

        bitmap.setPixels(pixels, 0, size, 0, 0, size, size)
        return bitmap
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
            val timeBannerWidth = 200f * scale
            val xpBannerWidth = 280f * scale
            val pauseButtonWidth = 90f * scale
            val bannerHeight = 110f * scale
            val spacing = 12f * scale
            val top = 160f * scale

            val timeBannerLeft = (screenWidth - timeBannerWidth) / 2f
            val xpBannerLeft = timeBannerLeft + timeBannerWidth + spacing
            val pauseBannerLeft = xpBannerLeft + xpBannerWidth + spacing

            val margin = 12f * scale
            return RectF(
                pauseBannerLeft - margin,
                top - margin,
                pauseBannerLeft + pauseButtonWidth + margin,
                top + bannerHeight + margin
            )
        }

        fun getPauseResumeBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = 520f * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 500f * scale
            val btnHeight = 70f * scale
            val btnLeft = (screenWidth - btnWidth) / 2f
            val btnTop = cardTop + (165f * scale)
            return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        }

        fun getPauseRestartBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = 520f * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 500f * scale
            val btnHeight = 70f * scale
            val btnLeft = (screenWidth - btnWidth) / 2f
            val btnTop = cardTop + (250f * scale)
            return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        }

        fun getPauseMainMenuBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = 520f * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 500f * scale
            val btnHeight = 70f * scale
            val btnLeft = (screenWidth - btnWidth) / 2f
            val btnTop = cardTop + (335f * scale)
            return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        }

        fun getPauseSettingsBtnRect(screenWidth: Float, screenHeight: Float): RectF {
            val scale = (screenWidth / 1080f).coerceAtLeast(0.5f)
            val cardHeight = 520f * scale
            val cardTop = (screenHeight - cardHeight) / 2f
            val btnWidth = 500f * scale
            val btnHeight = 70f * scale
            val btnLeft = (screenWidth - btnWidth) / 2f
            val btnTop = cardTop + (420f * scale)
            return RectF(btnLeft, btnTop, btnLeft + btnWidth, btnTop + btnHeight)
        }
    }
}
