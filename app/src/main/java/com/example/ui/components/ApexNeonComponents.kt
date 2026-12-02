package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Grid3x3
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Html
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ApexAppId
import com.example.model.WallpaperPreset
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonCrimsonDeep
import com.example.ui.theme.NeonCrimsonSoft
import com.example.ui.theme.NeonWhitePure
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Signature 4-pane ApexOS diamond-window neon emblem rendered in crisp white and crimson neon.
 */
@Composable
fun ApexOsEmblem(
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    progress: Float = 1f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "apex_emblem_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val effectiveGlow = if (animated) pulse else 0.9f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val radius = minOf(w, h) * 0.44f * progress.coerceIn(0.1f, 1f)
        val gap = minOf(w, h) * 0.045f

        // Crimson radial halo behind the emblem
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonCrimson.copy(alpha = 0.48f * effectiveGlow),
                    NeonCrimsonBright.copy(alpha = 0.16f * effectiveGlow),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = radius * 1.42f
            ),
            radius = radius * 1.42f,
            center = Offset(cx, cy)
        )

        // Outer crimson neon diamond ring
        val outerDiamond = Path().apply {
            moveTo(cx, cy - radius)
            lineTo(cx + radius, cy)
            lineTo(cx, cy + radius)
            lineTo(cx - radius, cy)
            close()
        }
        drawPath(
            path = outerDiamond,
            color = NeonCrimson.copy(alpha = 0.35f * effectiveGlow),
            style = Stroke(width = w * 0.085f)
        )
        drawPath(
            path = outerDiamond,
            brush = Brush.linearGradient(
                colors = listOf(NeonCrimsonBright, NeonWhitePure, NeonCrimson)
            ),
            style = Stroke(width = w * 0.032f)
        )

        // Four inner white-neon triangular panes (Windows 11 + Apex fusion)
        val innerR = radius * 0.74f
        val panes = listOf(
            // Top-left pane
            Path().apply {
                moveTo(cx - gap, cy - innerR)
                lineTo(cx - gap, cy - gap)
                lineTo(cx - innerR, cy - gap)
                close()
            },
            // Top-right pane
            Path().apply {
                moveTo(cx + gap, cy - innerR)
                lineTo(cx + innerR, cy - gap)
                lineTo(cx + gap, cy - gap)
                close()
            },
            // Bottom-left pane
            Path().apply {
                moveTo(cx - innerR, cy + gap)
                lineTo(cx - gap, cy + gap)
                lineTo(cx - gap, cy + innerR)
                close()
            },
            // Bottom-right pane
            Path().apply {
                moveTo(cx + gap, cy + gap)
                lineTo(cx + innerR, cy + gap)
                lineTo(cx + gap, cy + innerR)
                close()
            }
        )

        panes.forEachIndexed { index, path ->
            val isCrimsonAccent = index == 1 || index == 2
            drawPath(
                path = path,
                color = if (isCrimsonAccent) {
                    NeonCrimson.copy(alpha = 0.28f * effectiveGlow)
                } else {
                    NeonWhitePure.copy(alpha = 0.22f * effectiveGlow)
                }
            )
            drawPath(
                path = path,
                color = if (isCrimsonAccent) NeonCrimsonBright else NeonWhitePure,
                style = Stroke(width = w * 0.028f)
            )
        }
    }
}

/**
 * Windows 11-inspired accelerating orbital neon dot ring in white and crimson red.
 */
@Composable
fun NeonLoadingSpinner(
    modifier: Modifier = Modifier,
    dotCount: Int = 6
) {
    val transition = rememberInfiniteTransition(label = "neon_spinner")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinner_angle"
    )

    Canvas(modifier = modifier) {
        val radius = minOf(size.width, size.height) * 0.38f
        val center = Offset(size.width / 2f, size.height / 2f)
        for (i in 0 until dotCount) {
            val phaseDeg = (angle - i * 28f)
            val rad = phaseDeg * PI / 180.0
            val x = center.x + radius * cos(rad).toFloat()
            val y = center.y + radius * sin(rad).toFloat()
            val alpha = (1f - i * 0.13f).coerceIn(0.2f, 1f)
            val dotColor = if (i % 2 == 0) NeonWhitePure else NeonCrimsonBright
            val dotRadius = size.minDimension * (0.075f - i * 0.005f)
            drawCircle(
                color = dotColor.copy(alpha = alpha * 0.35f),
                radius = dotRadius * 2.1f,
                center = Offset(x, y)
            )
            drawCircle(
                color = dotColor.copy(alpha = alpha),
                radius = dotRadius,
                center = Offset(x, y)
            )
        }
    }
}

/**
 * Renders the active ApexOS wallpaper (bundled high-res 3D bloom artwork or live procedural neon shaders)
 * with optional floating neon light particles for depth and atmosphere.
 */
@Composable
fun AnimatedNeonWallpaper(
    preset: WallpaperPreset,
    neonMotionEnabled: Boolean,
    glowIntensity: Float,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "wallpaper_motion")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(modifier = modifier.fillMaxSize()) {
        when (preset) {
            WallpaperPreset.APEX_WIDE_SILK -> {
                Image(
                    painter = painterResource(id = R.drawable.img_apex_wallpaper_wide_1796219287483),
                    contentDescription = "ApexOS Crimson Ribbon widescreen wallpaper",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            WallpaperPreset.OBSIDIAN_BLOOM -> {
                Image(
                    painter = painterResource(id = R.drawable.img_apex_wallpaper_1796146294114),
                    contentDescription = "ApexOS Crimson Obsidian Bloom wallpaper",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            WallpaperPreset.ARCTIC_WHITE_BLOOM -> {
                Image(
                    painter = painterResource(id = R.drawable.img_apex_wallpaper_light_1796146320799),
                    contentDescription = "ApexOS Arctic White Neon Bloom wallpaper",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            WallpaperPreset.CRIMSON_CYBER_GRID -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF06060B), Color(0xFF14070D), Color(0xFF08080E))
                        )
                    )
                    // Ambient crimson glow horizon
                    val horizonY = size.height * 0.56f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                NeonCrimson.copy(alpha = 0.48f * pulse * glowIntensity),
                                NeonWhitePure.copy(alpha = 0.14f * pulse),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, horizonY),
                            radius = size.width * 0.8f
                        ),
                        radius = size.width * 0.8f,
                        center = Offset(size.width * 0.5f, horizonY)
                    )
                    // Perspective horizontal scan lines
                    val lineCount = 12
                    val animOffset = if (neonMotionEnabled) phase else 0f
                    for (i in 0 until lineCount) {
                        val t = ((i + animOffset) / lineCount)
                        val eased = t * t
                        val y = horizonY + eased * (size.height - horizonY)
                        drawLine(
                            color = if (i % 3 == 0) NeonWhitePure.copy(alpha = 0.45f * eased)
                            else NeonCrimsonBright.copy(alpha = 0.65f * eased),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.5f + eased * 2f
                        )
                    }
                    // Perspective vertical grid rays
                    for (i in -5..5) {
                        val bottomX = size.width * 0.5f + i * size.width * 0.22f
                        val topX = size.width * 0.5f + i * size.width * 0.03f
                        drawLine(
                            color = NeonCrimson.copy(alpha = 0.36f * glowIntensity),
                            start = Offset(topX, horizonY),
                            end = Offset(bottomX, size.height),
                            strokeWidth = 1.6f
                        )
                    }
                    // Razor horizon line
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, NeonCrimsonBright, NeonWhitePure, NeonCrimsonBright, Color.Transparent)
                        ),
                        start = Offset(0f, horizonY),
                        end = Offset(size.width, horizonY),
                        strokeWidth = 3f
                    )
                }
            }
            WallpaperPreset.NEON_SILK_WAVE -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFFFFF), Color(0xFFF6F7FC), Color(0xFFFFEEF2))
                        )
                    )
                    val shift = if (neonMotionEnabled) phase * 2f * PI.toFloat() else 0f
                    for (layer in 0 until 4) {
                        val path = Path()
                        val baseY = size.height * (0.34f + layer * 0.12f)
                        path.moveTo(0f, baseY)
                        val steps = 32
                        for (s in 0..steps) {
                            val x = size.width * s / steps
                            val wave = sin(s * 0.35f + shift + layer * 1.1f) * 44f +
                                cos(s * 0.2f - shift * 0.6f) * 26f
                            path.lineTo(x, baseY + wave)
                        }
                        val strokeColor = if (layer % 2 == 0) {
                            NeonCrimson.copy(alpha = (0.55f - layer * 0.08f) * glowIntensity)
                        } else {
                            NeonCrimsonSoft.copy(alpha = 0.42f * glowIntensity)
                        }
                        drawPath(
                            path = path,
                            color = strokeColor.copy(alpha = 0.16f),
                            style = Stroke(width = 24f, cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = path,
                            color = strokeColor,
                            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }

        // Subtle animated white & crimson floating bokeh/light particles across all wallpapers
        if (neonMotionEnabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val count = 14
                for (i in 0 until count) {
                    val seed = i * 1.618f
                    val x = ((sin(seed * 7.3f + phase * 2f * PI.toFloat() * 0.35f) * 0.45f) + 0.5f) * size.width
                    val yRaw = ((i / count.toFloat()) - phase + 1f) % 1f
                    val y = yRaw * size.height
                    val isWhite = i % 2 == 0
                    val particleColor = if (isWhite) {
                        if (preset.isLightBackdrop) NeonCrimson.copy(alpha = 0.28f * glowIntensity)
                        else NeonWhitePure.copy(alpha = 0.42f * glowIntensity)
                    } else {
                        NeonCrimsonBright.copy(alpha = 0.45f * glowIntensity)
                    }
                    val radius = (3f + (i % 4) * 2.2f) * pulse
                    drawCircle(
                        color = particleColor.copy(alpha = particleColor.alpha * 0.35f),
                        radius = radius * 2.8f,
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = particleColor,
                        radius = radius,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}

fun appIconVector(appId: ApexAppId): ImageVector = when (appId) {
    ApexAppId.THIS_PC -> Icons.Rounded.Computer
    ApexAppId.BROWSER -> Icons.Rounded.Language
    ApexAppId.APEX_STORE -> Icons.Rounded.ShoppingBag
    ApexAppId.PYTHON -> Icons.Rounded.Code
    ApexAppId.TERMINAL -> Icons.Rounded.Terminal
    ApexAppId.NOTEPAD -> Icons.Rounded.Description
    ApexAppId.CALCULATOR -> Icons.Rounded.Calculate
    ApexAppId.SETTINGS -> Icons.Rounded.Settings
    ApexAppId.RECYCLE_BIN -> Icons.Rounded.DeleteOutline
    ApexAppId.EXE_RUNNER -> Icons.Rounded.PlayCircle
    ApexAppId.PAINT -> Icons.Rounded.Palette
    ApexAppId.PIXEL_ART -> Icons.Rounded.Brush
    ApexAppId.TASK_MANAGER -> Icons.Rounded.Memory
    ApexAppId.BOOSTER -> Icons.Rounded.CleaningServices
    ApexAppId.CODE_STUDIO -> Icons.Rounded.Html
    ApexAppId.BLOCKS -> Icons.Rounded.Extension
    ApexAppId.BREAKOUT -> Icons.Rounded.ViewModule
    ApexAppId.PONG -> Icons.Rounded.SportsTennis
    ApexAppId.SNAKE -> Icons.Rounded.SportsEsports
    ApexAppId.GAME_2048 -> Icons.Rounded.GridView
    ApexAppId.MINESWEEPER -> Icons.Rounded.Dangerous
    ApexAppId.FLAPPY -> Icons.Rounded.Flight
    ApexAppId.MEMORY -> Icons.Rounded.Style
    ApexAppId.MUSIC -> Icons.Rounded.GraphicEq
    ApexAppId.TICTACTOE -> Icons.Rounded.Grid3x3
    ApexAppId.CLOCK -> Icons.Rounded.Schedule
    ApexAppId.CALENDAR -> Icons.Rounded.CalendarMonth
    ApexAppId.CONVERTER -> Icons.Rounded.SwapHoriz
    ApexAppId.STICKY_NOTES -> Icons.Rounded.StickyNote2
    ApexAppId.VAULT -> Icons.Rounded.Lock
}

/**
 * High-contrast White & Red Neon app icon badge with subtle glass highlight and laser rim.
 */
@Composable
fun ApexAppIconBadge(
    appId: ApexAppId,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 24.dp,
    highlighted: Boolean = false
) {
    val palette = LocalApexNeonPalette.current
    val useRedFill = when (appId) {
        ApexAppId.APEX_STORE,
        ApexAppId.PYTHON,
        ApexAppId.TERMINAL,
        ApexAppId.BROWSER,
        ApexAppId.EXE_RUNNER,
        ApexAppId.BLOCKS,
        ApexAppId.BREAKOUT,
        ApexAppId.PONG,
        ApexAppId.SNAKE,
        ApexAppId.GAME_2048,
        ApexAppId.FLAPPY,
        ApexAppId.MUSIC,
        ApexAppId.CODE_STUDIO,
        ApexAppId.BOOSTER,
        ApexAppId.VAULT -> true
        else -> highlighted
    }
    val shape = RoundedCornerShape(12.dp)
    val bgBrush = if (useRedFill) {
        Brush.linearGradient(
            colors = listOf(NeonCrimsonBright, NeonCrimsonDeep)
        )
    } else if (palette.isLightMode) {
        Brush.linearGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFFFEEF2))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xFF262635), Color(0xFF151520))
        )
    }
    val iconTint = when {
        useRedFill -> NeonWhitePure
        palette.isLightMode -> NeonCrimson
        else -> NeonWhitePure
    }
    val borderBrush = if (useRedFill) {
        Brush.linearGradient(listOf(NeonWhitePure.copy(alpha = 0.8f), NeonCrimsonBright))
    } else {
        Brush.linearGradient(listOf(NeonCrimsonBright.copy(alpha = 0.85f), NeonWhitePure.copy(alpha = 0.7f)))
    }

    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                if (highlighted || useRedFill) {
                    drawRoundRect(
                        color = NeonCrimson.copy(alpha = 0.34f * palette.glowIntensity),
                        topLeft = Offset(-3.dp.toPx(), -3.dp.toPx()),
                        size = Size(this.size.width + 6.dp.toPx(), this.size.height + 6.dp.toPx()),
                        cornerRadius = CornerRadius(15.dp.toPx())
                    )
                }
            }
            .clip(shape)
            .background(bgBrush)
            .border(1.1.dp, borderBrush, shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = appIconVector(appId),
            contentDescription = appId.title,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Reusable Modifier applying a dual-tone White & Crimson Neon luminous border.
 */
@Composable
fun neonBorderBrush(focused: Boolean = true): Brush {
    val palette = LocalApexNeonPalette.current
    return if (focused) {
        Brush.linearGradient(
            colors = listOf(
                NeonWhitePure.copy(alpha = if (palette.isLightMode) 0.9f else 0.78f),
                NeonCrimsonBright.copy(alpha = 0.92f),
                NeonCrimson.copy(alpha = 0.65f),
                NeonWhitePure.copy(alpha = 0.55f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                palette.neonWhiteBorder.copy(alpha = 0.4f),
                NeonCrimson.copy(alpha = 0.3f)
            )
        )
    }
}
