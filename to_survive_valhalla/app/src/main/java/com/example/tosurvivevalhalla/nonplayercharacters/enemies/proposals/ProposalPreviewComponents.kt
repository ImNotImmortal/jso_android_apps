package com.example.tosurvivevalhalla.nonplayercharacters.enemies.proposals

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal data class ProposalVariantCardSpec<T>(
    val variant: T,
    val title: String,
    val subtitle: String,
    val swatches: List<Long>,
    val accentBorder: Color
)

@Composable
internal fun <T> ProposalSixGridScreen(
    headerTitle: String,
    cards: List<ProposalVariantCardSpec<T>>,
    drawVariant: (Canvas, Float, Float, Float, T) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1612))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = headerTitle,
            color = Color(0xFFE6DEC8),
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold
        )

        for (rowIdx in 0 until 3) {
            val left = cards[rowIdx * 2]
            val right = cards[rowIdx * 2 + 1]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProposalVariantCard(
                    title = left.title,
                    subtitle = left.subtitle,
                    swatches = left.swatches,
                    accentBorder = left.accentBorder,
                    modifier = Modifier.weight(1f)
                ) { canvas, cx, cy, size ->
                    drawVariant(canvas, cx, cy, size, left.variant)
                }
                ProposalVariantCard(
                    title = right.title,
                    subtitle = right.subtitle,
                    swatches = right.swatches,
                    accentBorder = right.accentBorder,
                    modifier = Modifier.weight(1f)
                ) { canvas, cx, cy, size ->
                    drawVariant(canvas, cx, cy, size, right.variant)
                }
            }
        }
    }
}

@Composable
internal fun <T> ProposalSingleScreen(
    spec: ProposalVariantCardSpec<T>,
    drawVariant: (Canvas, Float, Float, Float, T) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1612))
            .padding(14.dp)
    ) {
        ProposalVariantCard(
            title = spec.title,
            subtitle = spec.subtitle,
            swatches = spec.swatches,
            accentBorder = spec.accentBorder,
            modifier = Modifier.fillMaxSize()
        ) { canvas, cx, cy, size ->
            drawVariant(canvas, cx, cy, size, spec.variant)
        }
    }
}

@Composable
internal fun ProposalVariantCard(
    title: String,
    subtitle: String,
    swatches: List<Long>,
    accentBorder: Color,
    modifier: Modifier = Modifier,
    drawContent: (Canvas, Float, Float, Float) -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF16241D))
            .border(1.4.dp, accentBorder.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                color = Color(0xFFF3EBDC),
                fontSize = 11.2.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                swatches.forEach { argb ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(argb))
                            .border(0.8.dp, Color(0xAA000000), CircleShape)
                    )
                }
            }
        }

        Text(
            text = subtitle,
            color = Color(0xFFB5C4B9),
            fontSize = 9.4.sp,
            lineHeight = 12.sp
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF1A2B22))
        ) {
            ComposeCanvas(modifier = Modifier.fillMaxSize()) {
                val native = drawContext.canvas.nativeCanvas
                val minDim = minOf(size.width, size.height)
                drawContent(native, size.width * 0.5f, size.height * 0.54f, minDim * 0.86f)
            }
        }
    }
}

internal fun drawProposalRadialGlow(
    canvas: Canvas,
    glowPaint: Paint,
    cx: Float,
    cy: Float,
    radius: Float,
    centerColor: Int
) {
    if (radius <= 0.5f) return
    glowPaint.shader = RadialGradient(cx, cy, radius, centerColor, AndroidColor.TRANSPARENT, Shader.TileMode.CLAMP)
    canvas.drawCircle(cx, cy, radius, glowPaint)
    glowPaint.shader = null
}

internal fun withProposalAlpha(color: Int, alpha: Int): Int {
    return AndroidColor.argb(
        alpha.coerceIn(0, 255),
        AndroidColor.red(color),
        AndroidColor.green(color),
        AndroidColor.blue(color)
    )
}

internal fun drawBossGroundAura(
    canvas: Canvas,
    glowPaint: Paint,
    strokePaint: Paint,
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    ringColor: Int,
    runeTicks: Int = 12
) {
    drawProposalRadialGlow(canvas, glowPaint, cx, cy, rx * 1.15f, withProposalAlpha(ringColor, 72))
    val outer = android.graphics.RectF(cx - rx, cy - ry, cx + rx, cy + ry)
    val inner = android.graphics.RectF(cx - rx * 0.78f, cy - ry * 0.78f, cx + rx * 0.78f, cy + ry * 0.78f)

    strokePaint.color = withProposalAlpha(ringColor, 175)
    strokePaint.strokeWidth = rx * 0.032f
    canvas.drawOval(outer, strokePaint)

    strokePaint.color = withProposalAlpha(ringColor, 115)
    strokePaint.strokeWidth = rx * 0.018f
    canvas.drawOval(inner, strokePaint)

    strokePaint.color = withProposalAlpha(ringColor, 195)
    strokePaint.strokeWidth = rx * 0.022f
    for (i in 0 until runeTicks) {
        val angle = (i * 2.0 * Math.PI / runeTicks)
        val cos = kotlin.math.cos(angle).toFloat()
        val sin = kotlin.math.sin(angle).toFloat()
        canvas.drawLine(
            cx + cos * rx * 0.80f,
            cy + sin * ry * 0.80f,
            cx + cos * rx * 0.98f,
            cy + sin * ry * 0.98f,
            strokePaint
        )
    }
}

