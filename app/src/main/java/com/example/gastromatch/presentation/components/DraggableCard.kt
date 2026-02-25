package com.example.gastromatch.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastromatch.ui.theme.SwipeLeft
import com.example.gastromatch.ui.theme.SwipeRight
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Tinder-style draggable card with rotation animation,
 * swipe right/left callbacks, and LIKE/NOPE overlays.
 */
@Composable
fun DraggableCard(
    modifier: Modifier = Modifier,
    onSwipeRight: () -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeProgress: (Float) -> Unit = {},
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val screenWidthPx = with(LocalDensity.current) { screenWidth.toPx() }
    val swipeThreshold = screenWidthPx * 0.4f

    val offsetX = remember { Animatable(0f) }
    var dragOffset by remember { mutableFloatStateOf(0f) }

    val rotation = (offsetX.value / screenWidthPx) * 15f
    val likeAlpha = (offsetX.value / swipeThreshold).coerceIn(0f, 1f)
    val nopeAlpha = (-offsetX.value / swipeThreshold).coerceIn(0f, 1f)
    
    // Swipe progress callback for background color
    val swipeProgress = (offsetX.value / screenWidthPx).coerceIn(-1f, 1f)
    onSwipeProgress(swipeProgress)

    Box(
        modifier = modifier
            .offset { IntOffset(offsetX.value.roundToInt(), 0) }
            .rotate(rotation)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            when {
                                offsetX.value > swipeThreshold -> {
                                    // Swipe right - fly off screen
                                    offsetX.animateTo(
                                        targetValue = screenWidthPx * 1.5f,
                                        animationSpec = tween(300)
                                    )
                                    onSwipeRight()
                                    offsetX.snapTo(0f)
                                }
                                offsetX.value < -swipeThreshold -> {
                                    // Swipe left - fly off screen
                                    offsetX.animateTo(
                                        targetValue = -screenWidthPx * 1.5f,
                                        animationSpec = tween(300)
                                    )
                                    onSwipeLeft()
                                    offsetX.snapTo(0f)
                                }
                                else -> {
                                    // Snap back
                                    offsetX.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessLow
                                        )
                                    )
                                }
                            }
                        }
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        scope.launch {
                            dragOffset += dragAmount
                            offsetX.snapTo(offsetX.value + dragAmount)
                        }
                    }
                )
            }
    ) {
        content()

        // LIKE overlay (right swipe)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .alpha(likeAlpha),
            contentAlignment = Alignment.TopStart
        ) {
            Text(
                text = "BEĞENDİM",
                color = SwipeRight,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                style = MaterialTheme.typography.displayMedium
            )
        }

        // NOPE overlay (left swipe)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .alpha(nopeAlpha),
            contentAlignment = Alignment.TopEnd
        ) {
            Text(
                text = "PAS",
                color = SwipeLeft,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                style = MaterialTheme.typography.displayMedium
            )
        }
    }
}
