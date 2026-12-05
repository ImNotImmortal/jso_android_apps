package com.example.tosurvivevalhalla.game

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.example.tosurvivevalhalla.language.LanguageManager
import com.example.tosurvivevalhalla.language.StringKey
import com.example.tosurvivevalhalla.upgrades.UpgradeType
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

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

    // Pixel Art Bitmapy pre postavičky
    private val vikingBitmap: Bitmap = createVikingPixelArtBitmap()
    private val deadTreeBitmap: Bitmap = createDeadTreePixelArtBitmap()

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

        // 1. Pozadie a mriežka zarovnaná s kamerou
        canvas.drawRect(cameraX, cameraY, cameraX + width, cameraY + height, bgPaint)

        val tileSize = 120f
        val startCol = floor(cameraX / tileSize).toInt()
        val endCol = floor((cameraX + width) / tileSize).toInt()
        val startRow = floor(cameraY / tileSize).toInt()
        val endRow = floor((cameraY + height) / tileSize).toInt()

        for (col in startCol..endCol) {
            val wx = col * tileSize
            canvas.drawLine(wx, cameraY, wx, cameraY + height, gridPaint)
        }
        for (row in startRow..endRow) {
            val wy = row * tileSize
            canvas.drawLine(cameraX, wy, cameraX + width, wy, gridPaint)
        }

        // 2. Vykreslenie Nepriateľov (Mŕtve pne)
        val enemySpriteSize = 110f * scale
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

        // 4. Vykreslenie Vikingského bojovníka (VYCENTROVANÉHO UPROSTRED OBRAZOVKY)
        val playerSpriteSize = 128f * scale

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

        // 5a. Vykreslenie Šípov z Luku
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

        // 5b. Vykreslenie Vrhacích Sekier
        for (axe in gameState.throwingAxe.projectiles) {
            if (!axe.isActive) continue
            canvas.save()
            canvas.rotate(axe.rotationAngle, axe.x, axe.y)
            drawDoubleHeadedBattleAxe(canvas, axe.x, axe.y, 56f * scale)
            canvas.restore()
        }

        // 5c. Vykreslenie Seknutí Mečom
        for (slash in gameState.sword.slashEffects) {
            if (!slash.isActive) continue
            val alphaFrac = (slash.lifetime / slash.maxLifetime).coerceIn(0f, 1f)
            val slashAlpha = (alphaFrac * 220).toInt()
            val slashPaint = Paint().apply {
                color = Color.parseColor("#E0F7FA")
                style = Paint.Style.STROKE
                strokeWidth = 14f * scale
                strokeCap = Paint.Cap.ROUND
                alpha = slashAlpha
                isAntiAlias = true
            }
            val arcRect = RectF(
                player.x - slash.radius,
                player.y - slash.radius,
                player.x + slash.radius,
                player.y + slash.radius
            )
            val centerAngleDeg = Math.toDegrees(slash.angle.toDouble()).toFloat()
            val startAngleDeg = centerAngleDeg - (slash.arcAngle / 2f)
            val sweepAngleDeg = slash.arcAngle
            canvas.drawArc(arcRect, startAngleDeg, sweepAngleDeg, false, slashPaint)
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

        // 5e. Vykreslenie Mjolnir Kladív
        for (hammer in gameState.mjolnir.projectiles) {
            if (!hammer.isActive) continue
            canvas.save()
            canvas.rotate(hammer.rotationAngle, hammer.x, hammer.y)
            drawDoubleHeadedMjolnirHammer(canvas, hammer.x, hammer.y, 60f * scale)
            canvas.restore()
        }

        // 5f. Vykreslenie Padajúcich Sekier
        for (axe in gameState.fallingAxe.projectiles) {
            if (!axe.isActive) continue
            canvas.save()
            canvas.rotate(axe.rotationAngle, axe.x, axe.y)
            drawHeavyExecutionerFallingAxe(canvas, axe.x, axe.y, 62f * scale)
            canvas.restore()
        }

        // 5g. Vykreslenie Letiacich Ohnivých Gulí
        val fbGlowPaint = Paint().apply {
            color = Color.parseColor("#FF3D00")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val fbCorePaint = Paint().apply {
            color = Color.parseColor("#FFD600")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val fbHotPaint = Paint().apply {
            color = Color.parseColor("#FFFFFF")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val fbTrailPaint = Paint().apply {
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        for (fireball in gameState.fireball.projectiles) {
            if (!fireball.isActive) continue

            for (t in 1..4) {
                val tx = fireball.x - (fireball.dirX * t * 14f * scale)
                val ty = fireball.y - (fireball.dirY * t * 14f * scale)
                val tSize = (24f - t * 4.5f) * scale
                val tAlpha = ((1f - t * 0.22f) * 220).toInt().coerceIn(0, 255)

                fbTrailPaint.color = if (t <= 2) Color.parseColor("#FF6D00") else Color.parseColor("#DD2C00")
                fbTrailPaint.alpha = tAlpha
                canvas.drawCircle(tx, ty, tSize, fbTrailPaint)
            }

            canvas.drawCircle(fireball.x, fireball.y, 28f * scale, fbGlowPaint)
            canvas.drawCircle(fireball.x, fireball.y, 18f * scale, fbCorePaint)
            canvas.drawCircle(fireball.x, fireball.y, 9f * scale, fbHotPaint)
        }

        val burnEmberPaint = Paint().apply {
            color = Color.parseColor("#FF6D00")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        for (entry in gameState.fireball.burningEnemies) {
            val enemy = entry.key
            if (enemy.isAlive) {
                canvas.drawCircle(enemy.x, enemy.y - enemy.radius - 8f, 7f * scale, burnEmberPaint)
                canvas.drawCircle(enemy.x - 6f, enemy.y - enemy.radius - 2f, 4f * scale, fbCorePaint)
            }
        }

        // 5h. Vykreslenie Elektrických Reťazových Bleskov
        val boltGlowPaint = Paint().apply {
            color = Color.parseColor("#00E5FF")
            style = Paint.Style.STROKE
            strokeWidth = 9f * scale
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            isAntiAlias = true
        }
        val boltCorePaint = Paint().apply {
            color = Color.parseColor("#FFEE58")
            style = Paint.Style.STROKE
            strokeWidth = 4f * scale
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            isAntiAlias = true
        }
        val boltHotPaint = Paint().apply {
            color = Color.parseColor("#FFFFFF")
            style = Paint.Style.STROKE
            strokeWidth = 2f * scale
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            isAntiAlias = true
        }
        val branchGlowPaint = Paint(boltGlowPaint).apply { strokeWidth = 5f * scale }
        val branchCorePaint = Paint(boltCorePaint).apply { strokeWidth = 2.5f * scale }
        val nodeFlashPaint = Paint().apply { color = Color.parseColor("#00E5FF"); style = Paint.Style.FILL; isAntiAlias = true }
        val nodeWhitePaint = Paint().apply { color = Color.parseColor("#FFFFFF"); style = Paint.Style.FILL; isAntiAlias = true }

        for (bolt in gameState.chainLightning.boltEffects) {
            if (!bolt.isActive) continue

            val alphaFraction = (bolt.lifetime / bolt.maxLifetime).coerceIn(0f, 1f)
            val animProgress = (1.0f - alphaFraction).coerceIn(0.01f, 1.0f)
            val alphaInt = (alphaFraction * 255).toInt()

            boltGlowPaint.alpha = alphaInt
            boltCorePaint.alpha = alphaInt
            boltHotPaint.alpha = alphaInt
            branchGlowPaint.alpha = (alphaInt * 0.75f).toInt()
            branchCorePaint.alpha = (alphaInt * 0.75f).toInt()
            nodeFlashPaint.alpha = alphaInt
            nodeWhitePaint.alpha = alphaInt

            val propagationFrac = (animProgress / 0.40f).coerceIn(0.01f, 1.0f)
            val totalSegs = bolt.jaggedSegments.size

            if (totalSegs > 0) {
                val rawSegIndex = totalSegs * propagationFrac
                val currentSegIndex = rawSegIndex.toInt().coerceIn(0, totalSegs - 1)
                val currentSegFrac = (rawSegIndex - currentSegIndex).coerceIn(0f, 1f)

                for (j in 0..currentSegIndex) {
                    val seg = bolt.jaggedSegments[j]
                    val p1 = seg.first
                    val p2 = seg.second

                    val endX = if (j == currentSegIndex) p1.first + (p2.first - p1.first) * currentSegFrac else p2.first
                    val endY = if (j == currentSegIndex) p1.second + (p2.second - p1.second) * currentSegFrac else p2.second

                    canvas.drawLine(p1.first, p1.second, endX, endY, boltGlowPaint)
                    canvas.drawLine(p1.first, p1.second, endX, endY, boltCorePaint)
                    canvas.drawLine(p1.first, p1.second, endX, endY, boltHotPaint)
                }

                for (branch in bolt.branchSegments) {
                    if (branch.third <= currentSegIndex) {
                        val p1 = branch.first
                        val p2 = branch.second
                        canvas.drawLine(p1.first, p1.second, p2.first, p2.second, branchGlowPaint)
                        canvas.drawLine(p1.first, p1.second, p2.first, p2.second, branchCorePaint)
                    }
                }

                val nodeCount = bolt.points.size
                for (k in 0 until nodeCount) {
                    val nodeFrac = k.toFloat() / (nodeCount - 1).coerceAtLeast(1)
                    if (propagationFrac >= nodeFrac) {
                        val pt = bolt.points[k]
                        canvas.drawCircle(pt.first, pt.second, 12f * scale, nodeFlashPaint)
                        canvas.drawCircle(pt.first, pt.second, 6f * scale, nodeWhitePaint)
                    }
                }
            }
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

    private fun drawDoubleHeadedBattleAxe(canvas: Canvas, x: Float, y: Float, size: Float) {
        val half = size / 2f

        val shaftPaint = Paint().apply {
            color = Color.parseColor("#5D3A1A")
            strokeWidth = size * 0.12f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        val bladeSteelPaint = Paint().apply {
            color = Color.parseColor("#78909C")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val bladeEdgePaint = Paint().apply {
            color = Color.parseColor("#CFD8DC")
            style = Paint.Style.STROKE
            strokeWidth = size * 0.04f
            isAntiAlias = true
        }

        val goldRunePaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        canvas.drawLine(x, y - half * 0.9f, x, y + half * 0.9f, shaftPaint)

        val rightBladePath = Path().apply {
            moveTo(x + size * 0.04f, y - half * 0.25f)
            cubicTo(
                x + half * 0.6f, y - half * 0.85f,
                x + half * 0.95f, y - half * 0.5f,
                x + half * 0.95f, y
            )
            cubicTo(
                x + half * 0.95f, y + half * 0.5f,
                x + half * 0.6f, y + half * 0.85f,
                x + size * 0.04f, y + half * 0.25f
            )
            close()
        }

        canvas.drawPath(rightBladePath, bladeSteelPaint)
        canvas.drawPath(rightBladePath, bladeEdgePaint)

        val leftBladePath = Path().apply {
            moveTo(x - size * 0.04f, y - half * 0.25f)
            cubicTo(
                x - half * 0.6f, y - half * 0.85f,
                x - half * 0.95f, y - half * 0.5f,
                x - half * 0.95f, y
            )
            cubicTo(
                x - half * 0.95f, y + half * 0.5f,
                x - half * 0.6f, y + half * 0.85f,
                x - size * 0.04f, y + half * 0.25f
            )
            close()
        }

        canvas.drawPath(leftBladePath, bladeSteelPaint)
        canvas.drawPath(leftBladePath, bladeEdgePaint)

        canvas.drawCircle(x, y, size * 0.08f, goldRunePaint)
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

    private fun drawHeavyExecutionerFallingAxe(canvas: Canvas, x: Float, y: Float, size: Float) {
        val half = size / 2f

        val shaftPaint = Paint().apply {
            color = Color.parseColor("#372314")
            strokeWidth = size * 0.14f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }

        val darkSteelPaint = Paint().apply {
            color = Color.parseColor("#37474F")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val lightSteelPaint = Paint().apply {
            color = Color.parseColor("#78909C")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val edgePaint = Paint().apply {
            color = Color.parseColor("#D50000")
            style = Paint.Style.STROKE
            strokeWidth = size * 0.05f
            isAntiAlias = true
        }

        val bracketPaint = Paint().apply {
            color = Color.parseColor("#263238")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val rivetPaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val headX = x
        val headY = y - half * 0.2f

        canvas.drawLine(x, y - half * 0.95f, x, y + half * 0.95f, shaftPaint)

        val topBladePath = Path().apply {
            moveTo(headX + size * 0.04f, headY - half * 0.2f)
            lineTo(headX + half * 0.95f, headY - half * 0.7f)
            lineTo(headX + half * 0.75f, headY + half * 0.1f)
            close()
        }
        canvas.drawPath(topBladePath, darkSteelPaint)

        val bottomBladePath = Path().apply {
            moveTo(headX + size * 0.04f, headY + half * 0.2f)
            lineTo(headX + half * 0.95f, headY + half * 0.7f)
            lineTo(headX + half * 0.75f, headY - half * 0.1f)
            close()
        }
        canvas.drawPath(bottomBladePath, lightSteelPaint)
        canvas.drawPath(bottomBladePath, edgePaint)

        val ravenPath = Path().apply {
            moveTo(headX + half * 0.38f, headY + half * 0.15f)
            lineTo(headX + half * 0.52f, headY + half * 0.08f)
            lineTo(headX + half * 0.58f, headY + half * 0.28f)
            lineTo(headX + half * 0.42f, headY + half * 0.35f)
            close()
        }
        canvas.drawPath(ravenPath, Paint().apply { color = Color.parseColor("#1A1A1A"); style = Paint.Style.FILL })

        val bracketPath = Path().apply {
            moveTo(headX - half * 0.18f, headY)
            lineTo(headX, headY - half * 0.22f)
            lineTo(headX + half * 0.22f, headY)
            lineTo(headX, headY + half * 0.22f)
            close()
        }
        canvas.drawPath(bracketPath, bracketPaint)
        canvas.drawCircle(headX, headY, size * 0.06f, rivetPaint)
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
            UpgradeType.THROWING_AXE_UPGRADE -> drawDoubleHeadedBattleAxe(canvas, rect.centerX(), rect.centerY(), rect.width() * 0.75f)
            UpgradeType.SWORD_UPGRADE -> drawSwordIcon(canvas, rect)
            UpgradeType.FLAME_SPHERES_UPGRADE -> drawFlameSpheresIcon(canvas, rect)
            UpgradeType.MJOLNIR_UPGRADE -> drawDoubleHeadedMjolnirHammer(canvas, rect.centerX(), rect.centerY(), rect.width() * 0.75f)
            UpgradeType.FALLING_AXE_UPGRADE -> drawHeavyExecutionerFallingAxe(canvas, rect.centerX(), rect.centerY(), rect.width() * 0.75f)
            UpgradeType.FIREBALL_UPGRADE -> drawFireballIcon(canvas, rect)
            UpgradeType.CHAIN_LIGHTNING_UPGRADE -> drawChainLightningIcon(canvas, rect)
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

    private fun drawChainLightningIcon(canvas: Canvas, rect: RectF) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val size = rect.width()

        val boltGlowPaint = Paint().apply {
            color = Color.parseColor("#00E5FF")
            style = Paint.Style.STROKE
            strokeWidth = size * 0.10f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            isAntiAlias = true
        }
        val boltCorePaint = Paint().apply {
            color = Color.parseColor("#FFEE58")
            style = Paint.Style.STROKE
            strokeWidth = size * 0.045f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            isAntiAlias = true
        }
        val boltHotPaint = Paint().apply {
            color = Color.parseColor("#FFFFFF")
            style = Paint.Style.STROKE
            strokeWidth = size * 0.02f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            isAntiAlias = true
        }

        val path = Path().apply {
            moveTo(cx - size * 0.35f, cy - size * 0.35f)
            lineTo(cx - size * 0.10f, cy - size * 0.05f)
            lineTo(cx - size * 0.20f, cy + size * 0.08f)
            lineTo(cx + size * 0.15f, cy + size * 0.12f)
            lineTo(cx + size * 0.05f, cy + size * 0.25f)
            lineTo(cx + size * 0.38f, cy + size * 0.38f)
        }

        val branchPath = Path().apply {
            moveTo(cx - size * 0.10f, cy - size * 0.05f)
            lineTo(cx + size * 0.20f, cy - size * 0.25f)
            lineTo(cx + size * 0.35f, cy - size * 0.18f)
        }

        canvas.drawPath(path, boltGlowPaint)
        canvas.drawPath(path, boltCorePaint)
        canvas.drawPath(path, boltHotPaint)

        canvas.drawPath(branchPath, boltGlowPaint)
        canvas.drawPath(branchPath, boltCorePaint)

        val nodeGlow = Paint().apply { color = Color.parseColor("#00E5FF"); style = Paint.Style.FILL; isAntiAlias = true }
        val nodeCore = Paint().apply { color = Color.parseColor("#FFFFFF"); style = Paint.Style.FILL; isAntiAlias = true }

        val nodes = arrayOf(
            Pair(cx - size * 0.35f, cy - size * 0.35f),
            Pair(cx + size * 0.38f, cy + size * 0.38f),
            Pair(cx + size * 0.35f, cy - size * 0.18f)
        )

        for (node in nodes) {
            canvas.drawCircle(node.first, node.second, size * 0.07f, nodeGlow)
            canvas.drawCircle(node.first, node.second, size * 0.035f, nodeCore)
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
