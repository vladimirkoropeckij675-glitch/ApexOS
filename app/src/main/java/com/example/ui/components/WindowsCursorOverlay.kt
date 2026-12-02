package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.model.CursorColorPreset
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimsonBright
import kotlinx.coroutines.delay

/**
 * Wraps the OS root to track all pointer positions non-invasively (PointerEventPass.Initial)
 * and renders a responsive Windows-style neon arrow cursor offset cleanly away from the fingertip
 * so the finger never obscures the cursor tip.
 */
@Composable
fun WindowsCursorContainer(
    enabled: Boolean,
    showTrackpad: Boolean,
    onCloseTrackpad: () -> Unit,
    colorPreset: CursorColorPreset = CursorColorPreset.WHITE_RED,
    cursorScale: Float = 1.0f,
    cursorOffsetDp: Float = 30f,
    trailEnabled: Boolean = true,
    onPointerDown: () -> Unit = {},
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val offsetPx = with(density) { cursorOffsetDp.dp.toPx() }

    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    val cursorPos: MutableState<Offset> = remember { mutableStateOf(Offset(280f, 180f)) }
    val touchPoint: MutableState<Offset?> = remember { mutableStateOf(null) }
    var isPressed by remember { mutableStateOf(false) }
    var clickPulseCount by remember { mutableIntStateOf(0) }
    var lastMoveTimestamp by remember { mutableStateOf(0L) }

    val trailPoints = remember { mutableStateListOf<Offset>() }
    val rippleRadius = remember { Animatable(0f) }
    val rippleAlpha = remember { Animatable(0f) }

    val rainbowHue by if (colorPreset.isRainbow && enabled) {
        rememberInfiniteTransition(label = "cursor_rainbow_transition").animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
            label = "cursor_rainbow_hue"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    val activeGlow = if (colorPreset.isRainbow) Color.hsv(rainbowHue, 0.92f, 1f) else colorPreset.glowColor
    val activeStroke = if (colorPreset.isRainbow) Color.hsv((rainbowHue + 32f) % 360f, 0.95f, 1f) else colorPreset.strokeColor
    val activeFill = colorPreset.fillColor

    LaunchedEffect(clickPulseCount) {
        if (clickPulseCount > 0) {
            rippleRadius.snapTo(3f)
            rippleAlpha.snapTo(0.9f)
            rippleRadius.animateTo(34f * cursorScale.coerceIn(0.75f, 1.5f), tween(220))
            rippleAlpha.animateTo(0f, tween(130))
        }
    }

    // Fade out trail dots automatically when cursor rests
    LaunchedEffect(lastMoveTimestamp, trailEnabled) {
        if (!trailEnabled) {
            trailPoints.clear()
            return@LaunchedEffect
        }
        delay(220L)
        while (trailPoints.isNotEmpty()) {
            trailPoints.removeAt(0)
            delay(28L)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { newSize ->
                if (containerSize == IntSize.Zero && newSize.width > 0 && newSize.height > 0) {
                    cursorPos.value = Offset(newSize.width * 0.48f, newSize.height * 0.44f)
                }
                containerSize = newSize
            }
            .pointerInput(enabled, offsetPx, trailEnabled, containerSize) {
                if (!enabled) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull()
                        if (change != null) {
                            // Never consume so all buttons, drags, games & WebViews respond natively at 0ms latency
                            val raw = change.position
                            val maxX = containerSize.width.toFloat().coerceAtLeast(100f)
                            val maxY = containerSize.height.toFloat().coerceAtLeast(100f)

                            // Offset the visible cursor up-left from the fingertip so the finger does not cover it
                            val shifted = Offset(
                                x = (raw.x - offsetPx * 0.42f).coerceIn(4f, maxX - 6f),
                                y = (raw.y - offsetPx).coerceIn(4f, maxY - 6f)
                            )
                            cursorPos.value = shifted
                            isPressed = change.pressed
                            touchPoint.value = if (change.pressed) raw else null

                            if (trailEnabled) {
                                val last = trailPoints.lastOrNull()
                                if (last == null || (last - shifted).getDistanceSquared() > 36f) {
                                    trailPoints.add(shifted)
                                    if (trailPoints.size > 9) {
                                        trailPoints.removeAt(0)
                                    }
                                    lastMoveTimestamp = System.currentTimeMillis()
                                }
                            }

                            if (change.pressed && !change.previousPressed) {
                                clickPulseCount++
                                onPointerDown()
                            }
                        }
                    }
                }
            }
    ) {
        content()

        // Optional compact floating PC Trackpad for gliding the Windows cursor in landscape
        if (enabled && showTrackpad) {
            val palette = LocalApexNeonPalette.current
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 58.dp)
                    .zIndex(990f)
                    .width(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.glassSurfaceStrong)
                    .border(1.2.dp, neonBorderBrush(true), RoundedCornerShape(16.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Mouse,
                            contentDescription = null,
                            tint = activeGlow,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Trackpad",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textPrimary
                        )
                    }
                    IconButton(onClick = onCloseTrackpad, modifier = Modifier.size(26.dp)) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Close trackpad",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0A0A12))
                        .border(1.dp, activeGlow.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .pointerInput(containerSize, trailEnabled) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val maxX = containerSize.width.toFloat().coerceAtLeast(100f)
                                val maxY = containerSize.height.toFloat().coerceAtLeast(100f)
                                val next = Offset(
                                    x = (cursorPos.value.x + dragAmount.x * 1.85f).coerceIn(4f, maxX - 6f),
                                    y = (cursorPos.value.y + dragAmount.y * 1.85f).coerceIn(4f, maxY - 6f)
                                )
                                cursorPos.value = next
                                touchPoint.value = null
                                if (trailEnabled) {
                                    trailPoints.add(next)
                                    if (trailPoints.size > 9) trailPoints.removeAt(0)
                                    lastMoveTimestamp = System.currentTimeMillis()
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Glide cursor",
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
                val scale = cursorScale.coerceIn(0.7f, 1.6f)

                // Neon motion trail (with flowing RGB spectrum in Rainbow mode)
                if (trailEnabled && trailPoints.size > 1) {
                    val count = trailPoints.size
                    trailPoints.forEachIndexed { idx, pt ->
                        val frac = (idx + 1).toFloat() / count.toFloat()
                        val dotColor = if (colorPreset.isRainbow) {
                            val h = ((rainbowHue - (count - idx) * 28f) % 360f + 360f) % 360f
                            Color.hsv(h, 0.95f, 1f)
                        } else {
                            activeGlow
                        }
                        drawCircle(
                            color = dotColor.copy(alpha = frac * 0.42f),
                            radius = (2.2f + frac * 3.8f) * scale * 1.dp.toPx(),
                            center = pt
                        )
                    }
                }

                // Subtle touch-anchor precision cue when finger is pressed and offset > 0
                val tp = touchPoint.value
                if (isPressed && tp != null && cursorOffsetDp >= 6f) {
                    drawLine(
                        color = activeGlow.copy(alpha = 0.28f),
                        start = tp,
                        end = pos,
                        strokeWidth = 1.2.dp.toPx()
                    )
                    drawCircle(
                        color = activeGlow.copy(alpha = 0.45f),
                        radius = 3.5.dp.toPx(),
                        center = tp,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }

                // Click ripple ring at cursor tip
                if (rippleAlpha.value > 0.01f) {
                    drawCircle(
                        color = activeGlow.copy(alpha = rippleAlpha.value),
                        radius = rippleRadius.value,
                        center = pos,
                        style = Stroke(width = 2.2.dp.toPx())
                    )
                }

                // Crisp Windows 11 Arrow Pointer geometry (tip at pos)
                val s = 1.dp.toPx() * scale
                val cursorPath = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(0f, 20.5f * s)
                    lineTo(5.2f * s, 15.6f * s)
                    lineTo(8.8f * s, 22.8f * s)
                    lineTo(12.0f * s, 21.2f * s)
                    lineTo(8.4f * s, 14.1f * s)
                    lineTo(15.1f * s, 14.1f * s)
                    close()
                }

                withTransform({
                    translate(left = pos.x, top = pos.y)
                }) {
                    // Outer neon halo
                    drawPath(
                        path = cursorPath,
                        color = activeGlow.copy(alpha = if (isPressed) 0.72f else 0.46f),
                        style = Stroke(width = 5.2f * s, join = StrokeJoin.Round)
                    )
                    // Primary cursor body
                    drawPath(
                        path = cursorPath,
                        color = activeFill
                    )
                    // Razor neon outline
                    drawPath(
                        path = cursorPath,
                        color = activeStroke,
                        style = Stroke(width = 1.6f * s, join = StrokeJoin.Round)
                    )
                }
            }
        }
    }
}
