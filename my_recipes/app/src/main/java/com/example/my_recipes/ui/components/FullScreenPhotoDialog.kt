package com.example.my_recipes.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import kotlin.math.hypot

@Composable
fun FullScreenPhotoDialog(
    photoUris: List<String>,
    initialIndex: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { photoUris.size })
    var isZoomed by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            // Horizontal Pager for swiping between photos with 1 finger (disabled when photo is zoomed in)
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = !isZoomed,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                var scale by remember(page) { mutableFloatStateOf(1f) }
                var offsetX by remember(page) { mutableFloatStateOf(0f) }
                var offsetY by remember(page) { mutableFloatStateOf(0f) }
                var containerSize by remember(page) { mutableStateOf(IntSize.Zero) }

                val scaleAnim = remember(page) { Animatable(1f) }
                val offsetXAnim = remember(page) { Animatable(0f) }
                val offsetYAnim = remember(page) { Animatable(0f) }
                val scope = rememberCoroutineScope()

                LaunchedEffect(scale, pagerState.currentPage) {
                    if (pagerState.currentPage == page) {
                        isZoomed = scale > 1.01f
                    } else {
                        scale = 1f
                        offsetX = 0f
                        offsetY = 0f
                        scope.launch {
                            scaleAnim.snapTo(1f)
                            offsetXAnim.snapTo(0f)
                            offsetYAnim.snapTo(0f)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { containerSize = it }
                        .pointerInput(page, containerSize) {
                            detectTapGestures(
                                onDoubleTap = { tapPos ->
                                    scope.launch {
                                        val containerCenter = Offset(containerSize.width / 2f, containerSize.height / 2f)
                                        val c = tapPos - containerCenter

                                        val targetScale = if (scale > 1.05f) 1f else 2.5f
                                        val boundsX = if (containerSize.width > 0) (containerSize.width * (targetScale - 1f)) / 2f else 0f
                                        val boundsY = if (containerSize.height > 0) (containerSize.height * (targetScale - 1f)) / 2f else 0f

                                        val targetOffsetX = if (targetScale > 1f) {
                                            val zoomFactor = targetScale / scale
                                            (c.x - zoomFactor * (c.x - offsetX)).coerceIn(-boundsX, boundsX)
                                        } else 0f

                                        val targetOffsetY = if (targetScale > 1f) {
                                            val zoomFactor = targetScale / scale
                                            (c.y - zoomFactor * (c.y - offsetY)).coerceIn(-boundsY, boundsY)
                                        } else 0f

                                        scale = targetScale
                                        offsetX = targetOffsetX
                                        offsetY = targetOffsetY

                                        launch { scaleAnim.animateTo(targetScale, spring(stiffness = 300f)) }
                                        launch { offsetXAnim.animateTo(targetOffsetX, spring(stiffness = 300f)) }
                                        launch { offsetYAnim.animateTo(targetOffsetY, spring(stiffness = 300f)) }
                                    }
                                }
                            )
                        }
                        .pointerInput(page, containerSize) {
                            awaitEachGesture {
                                do {
                                    val event = awaitPointerEvent()
                                    val pointerCount = event.changes.size

                                    if (pointerCount >= 2) {
                                        // Pinch zoom with two fingers centered on centroid
                                        val p0 = event.changes[0].position
                                        val p1 = event.changes[1].position
                                        val prevP0 = event.changes[0].previousPosition
                                        val prevP1 = event.changes[1].previousPosition

                                        val currentDist = hypot(p0.x - p1.x, p0.y - p1.y)
                                        val prevDist = hypot(prevP0.x - prevP1.x, prevP0.y - prevP1.y)

                                        if ((prevDist > 0f) && (currentDist > 0f)) {
                                            val zoomFactor = currentDist / prevDist
                                            val newScale = (scale * zoomFactor).coerceIn(1f, 5f)
                                            val actualZoom = newScale / scale

                                            val currentCentroid = Offset((p0.x + p1.x) / 2f, (p0.y + p1.y) / 2f)
                                            val prevCentroid = Offset((prevP0.x + prevP1.x) / 2f, (prevP0.y + prevP1.y) / 2f)
                                            val pan = currentCentroid - prevCentroid

                                            val containerCenter = Offset(containerSize.width / 2f, containerSize.height / 2f)
                                            val c = prevCentroid - containerCenter

                                            val boundsX = if (containerSize.width > 0) (containerSize.width * (newScale - 1f)) / 2f else 0f
                                            val boundsY = if (containerSize.height > 0) (containerSize.height * (newScale - 1f)) / 2f else 0f

                                            val unclampedOffsetX = c.x + pan.x - actualZoom * (c.x - offsetX)
                                            val unclampedOffsetY = c.y + pan.y - actualZoom * (c.y - offsetY)

                                            val newOffsetX = if (newScale > 1f) unclampedOffsetX.coerceIn(-boundsX, boundsX) else 0f
                                            val newOffsetY = if (newScale > 1f) unclampedOffsetY.coerceIn(-boundsY, boundsY) else 0f

                                            scale = newScale
                                            offsetX = newOffsetX
                                            offsetY = newOffsetY

                                            scope.launch { scaleAnim.snapTo(newScale) }
                                            scope.launch { offsetXAnim.snapTo(newOffsetX) }
                                            scope.launch { offsetYAnim.snapTo(newOffsetY) }
                                        }
                                        event.changes.forEach { it.consume() }
                                    } else if (pointerCount == 1 && scale > 1.01f) {
                                        // Pan with 1 finger when zoomed in (only consume when actually panning/dragging)
                                        val change = event.changes[0]
                                        val pan = change.position - change.previousPosition

                                        if (pan.x != 0f || pan.y != 0f) {
                                            val boundsX = if (containerSize.width > 0) (containerSize.width * (scale - 1f)) / 2f else 0f
                                            val boundsY = if (containerSize.height > 0) (containerSize.height * (scale - 1f)) / 2f else 0f

                                            val newOffsetX = (offsetX + pan.x).coerceIn(-boundsX, boundsX)
                                            val newOffsetY = (offsetY + pan.y).coerceIn(-boundsY, boundsY)

                                            offsetX = newOffsetX
                                            offsetY = newOffsetY

                                            scope.launch { offsetXAnim.snapTo(newOffsetX) }
                                            scope.launch { offsetYAnim.snapTo(newOffsetY) }

                                            change.consume()
                                        }
                                    }
                                } while (event.changes.any { it.pressed })
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = photoUris[page],
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scaleAnim.value,
                                scaleY = scaleAnim.value,
                                translationX = offsetXAnim.value,
                                translationY = offsetYAnim.value
                            ),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            // Top Bar with Close button and Page Indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 52.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${photoUris.size}",
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Zatvoriť",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

