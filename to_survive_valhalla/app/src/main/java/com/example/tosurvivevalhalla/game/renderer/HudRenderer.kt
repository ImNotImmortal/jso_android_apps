package com.example.tosurvivevalhalla.game.renderer

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.alphawildwolfboss.AlphaWildWolfBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.jotunnaurochsboss.JotunnAurochsBoss
import com.example.tosurvivevalhalla.nonplayercharacters.enemies.walkingtreeboss.WalkingTreeBoss
import com.example.tosurvivevalhalla.equipment.active.bow.BowRenderer
import com.example.tosurvivevalhalla.equipment.active.chainlightning.ChainLightningRenderer
import com.example.tosurvivevalhalla.equipment.active.fallingaxe.FallingAxeRenderer
import com.example.tosurvivevalhalla.equipment.active.fireball.FireballRenderer
import com.example.tosurvivevalhalla.equipment.active.flamespheres.FlameSpheresRenderer
import com.example.tosurvivevalhalla.equipment.active.mjolnir.MjolnirRenderer
import com.example.tosurvivevalhalla.equipment.active.sword.SwordRenderer
import com.example.tosurvivevalhalla.equipment.active.throwingaxe.ThrowingAxeRenderer
import com.example.tosurvivevalhalla.equipment.active.thunderstrike.ThunderstrikeRenderer
import com.example.tosurvivevalhalla.game.BottomBarConfig
import com.example.tosurvivevalhalla.game.GameState
import com.example.tosurvivevalhalla.game.TopHudConfig
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import java.util.Locale

/**
 * Vykresľovač horného HUD rozhrania, HP/XP líšt, boss HP barov, dolného akčného baru a čísel poškodenia.
 */
class HudRenderer {

    private val bowRenderer = BowRenderer()
    private val chainLightningRenderer = ChainLightningRenderer()
    private val fallingAxeRenderer = FallingAxeRenderer()
    private val fireballRenderer = FireballRenderer()
    private val flameSpheresRenderer = FlameSpheresRenderer()
    private val mjolnirRenderer = MjolnirRenderer()
    private val swordRenderer = SwordRenderer()
    private val throwingAxeRenderer = ThrowingAxeRenderer()
    private val thunderstrikeRenderer = ThunderstrikeRenderer()

    private val hudBgPaint = Paint().apply {
        color = Color.parseColor("#CC1E2430")
        style = Paint.Style.FILL
    }

    private val hpFillPaint = Paint().apply {
        color = Color.parseColor("#4CAF50")
        style = Paint.Style.FILL
    }

    private val hpBgPaint = Paint().apply {
        color = Color.parseColor("#663E1010")
        style = Paint.Style.FILL
    }

    private val xpFillPaint = Paint().apply {
        color = Color.parseColor("#00BCD4")
        style = Paint.Style.FILL
    }

    private val xpBgPaint = Paint().apply {
        color = Color.parseColor("#003D4D")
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

    fun renderHUD(canvas: Canvas, gameState: GameState, screenWidth: Float) {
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

        // --- 6. CLEAN-UP BANNER (po skončení spawnovania do vyčistenia posledných nepriateľov) ---
        renderCleanUpBanner(canvas, gameState, screenWidth, layout)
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

    private fun renderCleanUpBanner(
        canvas: Canvas,
        gameState: GameState,
        screenWidth: Float,
        hudLayout: TopHudConfig.Layout
    ) {
        if (!gameState.isInCleanUpPhase) return

        val scale = hudLayout.scale
        val activeBossCount = gameState.enemySpawner.enemies.count { it.isBoss && it.isAlive }
        val remainingEnemies = gameState.enemySpawner.enemies.count { it.isAlive }

        val bannerW = 480f * scale
        val bannerH = 44f * scale
        val bannerTop = if (activeBossCount > 0) {
            TopHudConfig.calculateBossBarLayout(screenWidth, activeBossCount - 1).rect.bottom + (22f * scale)
        } else {
            hudLayout.hpRect.bottom + (16f * scale)
        }
        val bannerLeft = (screenWidth - bannerW) / 2f
        val bannerRect = RectF(bannerLeft, bannerTop, bannerLeft + bannerW, bannerTop + bannerH)

        val cleanupBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DD142B1F")
            style = Paint.Style.FILL
        }
        val cleanupBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FACC15")
            style = Paint.Style.STROKE
            strokeWidth = 2.5f * scale
        }
        val cleanupTextPaint = Paint(labelPaint).apply {
            color = Color.parseColor("#FDE047")
            textSize = 23f * scale
            textAlign = Paint.Align.CENTER
        }
        canvas.drawRoundRect(bannerRect, 14f * scale, 14f * scale, cleanupBgPaint)
        canvas.drawRoundRect(bannerRect, 14f * scale, 14f * scale, cleanupBorderPaint)
        val cleanupText = String.format(
            Locale.getDefault(),
            LanguageManager.getString(StringKey.CLEANUP_BANNER),
            remainingEnemies
        )
        canvas.drawText(cleanupText, bannerRect.centerX(), bannerRect.centerY() + (8f * scale), cleanupTextPaint)
    }

    fun renderActionBars(canvas: Canvas, gameState: GameState, screenWidth: Float, screenHeight: Float) {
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
                    if (c < unlockedWeapons.size) {
                        val (equipment, upgradeType) = unlockedWeapons[c]
                        canvas.drawRoundRect(slotRect, cornerRadius, cornerRadius, hudBgPaint)
                        canvas.drawRoundRect(slotRect, cornerRadius, cornerRadius, activeSlotBorder)

                        val iconRect = RectF(
                            slotRect.left + iconPadding,
                            slotRect.top + iconPadding,
                            slotRect.right - iconPadding,
                            slotRect.bottom - iconPadding,
                        )
                        drawUpgradeIcon(canvas, upgradeType, iconRect)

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
                    canvas.drawRoundRect(slotRect, cornerRadius, cornerRadius, hudBgPaint)
                    canvas.drawRoundRect(slotRect, cornerRadius, cornerRadius, slotBorder)
                }
            }
        }
    }

    fun drawHealthHeartIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width() * 0.4f
        val heartPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E53935")
            style = Paint.Style.FILL
        }
        val path = Path().apply {
            moveTo(cx, cy + size * 0.6f)
            cubicTo(cx - size * 1.1f, cy, cx - size * 0.9f, cy - size * 0.9f, cx, cy - size * 0.35f)
            cubicTo(cx + size * 0.9f, cy - size * 0.9f, cx + size * 1.1f, cy, cx, cy + size * 0.6f)
            close()
        }
        canvas.drawPath(path, heartPaint)
    }

    fun drawUpgradeIcon(canvas: Canvas, type: UpgradeType, rect: RectF) {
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

    fun renderDamageTexts(canvas: Canvas, gameState: GameState) {
        val dtList = gameState.damageTexts
        for (i in dtList.indices) {
            val dt = dtList[i]
            if (!dt.isActive) continue

            val textStr = dt.damageAmount.toString()
            val textPaint = if (dt.isCrit) critDamageTextPaint else normalDamageTextPaint

            if (dt.isCrit) {
                canvas.drawText(textStr, dt.x, dt.y, critGlowPaint)
            }
            canvas.drawText(textStr, dt.x, dt.y, textPaint)
        }
    }
}
