package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonWhitePure

/**
 * Wraps the OS root to track all pointer positions non-invasively (PointerEventPass.Initial)
 * and renders a crisp Windows-style white & red neon arrow cursor with click ripple feedback.
 */
@Composable
fun WindowsCursorContainer(
    enabled: Boolean,
    showTrackpad: Boolean,
    onCloseTrackpad: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    val cursorPos: MutableState<Offset> = remember { mutableStateOf(Offset(260f, 360f)) }
    var clickPulseCount by remember { mutableIntStateOf(0) }
    val rippleRadius = remember { Animatable(0f) }
    val rippleAlpha = remember { Animatable(0f) }

    LaunchedEffect(clickPulseCount) {
        if (clickPulseCount > 0) {
            rippleRadius.snapTo(4f)
            rippleAlpha.snapTo(0.85f)
            rippleRadius.animateTo(38f, tween(280))
            rippleAlpha.animateTo(0f, tween(160))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { newSize ->
                if (containerSize == IntSize.Zero && newSize.width > 0 && newSize.height > 0) {
                    cursorPos.value = Offset(newSize.width * 0.45f, newSize.height * 0.42f)
                }
                containerSize = newSize
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull()
                        if (change != null) {
                            // Do NOT consume — let all UI buttons, drags & WebViews work normally
                            cursorPos.value = change.position
                            if (change.pressed && !change.previousPressed) {
                                clickPulseCount++
                            }
                        }
                    }
                }
            }
    ) {
        content()

        // Optional floating PC Trackpad for gliding the Windows cursor
        if (enabled && showTrackpad) {
            val palette = LocalApexNeonPalette.current
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 84.dp)
                    .zIndex(990f)
                    .width(240.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.glassSurfaceStrong)
                    .border(1.2.dp, neonBorderBrush(true), RoundedCornerShape(18.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Mouse, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(15.dp))
                        Text("Trackpad", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                    }
                    IconButton(onClick = onCloseTrackpad, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close trackpad", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(106.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0A0A12))
                        .border(1.dp, NeonCrimsonBright.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .pointerInput(containerSize) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val maxX = containerSize.width.toFloat().coerceAtLeast(100f)
                                val maxY = containerSize.height.toFloat().coerceAtLeast(100f)
                                val nextX = (cursorPos.value.x + dragAmount.x * 1.8f).coerceIn(0f, maxX)
                                val nextY = (cursorPos.value.y + dragAmount.y * 1.8f).coerceIn(0f, maxY)
                                cursorPos.value = Offset(nextX, nextY)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Slide to move cursor",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0x66FFFFFF)
                    )
                }
            }
        }

        // Topmost non-intercepting Windows 11 Arrow Cursor Canvas
        if (enabled) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(1000f)
            ) {
                val pos = cursorPos.value

                // Click ripple ring
                if (rippleAlpha.value > 0.01f) {
                    drawCircle(
                        color = NeonCrimsonBright.copy(alpha = rippleAlpha.value),
                        radius = rippleRadius.value,
                        center = pos,
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }

                // Classic Windows 11 Arrow Pointer geometry (tip exactly at pos)
                val s = 1.dp.toPx()
                val cursorPath = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(0f, 22f * s)
                    lineTo(5.6f * s, 16.8f * s)
                    lineTo(9.4f * s, 24.4f * s)
                    lineTo(12.8f * s, 22.8f * s)
                    lineTo(9.0f * s, 15.2f * s)
                    lineTo(16.2f * s, 15.2f * s)
                    close()
                }

                withTransform({
                    translate(left = pos.x, top = pos.y)
                }) {
                    // Subtle crimson glow halo
                    drawPath(
                        path = cursorPath,
                        color = NeonCrimson.copy(alpha = 0.48f),
                        style = Stroke(width = 5.5.dp.toPx(), join = StrokeJoin.Round)
                    )
                    // Pure white interior
                    drawPath(
                        path = cursorPath,
                        color = NeonWhitePure
                    )
                    // Sharp crimson-red neon border
                    drawPath(
                        path = cursorPath,
                        color = NeonCrimsonBright,
                        style = Stroke(width = 1.7.dp.toPx(), join = StrokeJoin.Round)
                    )
                }
            }
        }
    }
}
