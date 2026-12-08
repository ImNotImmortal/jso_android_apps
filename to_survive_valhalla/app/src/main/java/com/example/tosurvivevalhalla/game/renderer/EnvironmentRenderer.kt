package com.example.tosurvivevalhalla.game.renderer

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.floor

/**
 * Vykresľovač škandinávskej prostredia (krajiny, lúk, lesov, stromov, balvanov a runových kameňov).
 */
class EnvironmentRenderer {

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
    fun drawScandinavianLandscape(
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
}
