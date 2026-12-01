package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class ApexNeonPalette(
    val isLightMode: Boolean,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val taskbarSurface: Color,
    val windowHeader: Color,
    val cardSurface: Color,
    val neonRed: Color,
    val neonRedGlow: Color,
    val neonWhite: Color,
    val neonWhiteBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val desktopIconLabelBg: Color,
    val desktopIconText: Color,
    val glowIntensity: Float
)

val LocalApexNeonPalette = staticCompositionLocalOf {
    obsidianNeonPalette(1f)
}

fun obsidianNeonPalette(glowIntensity: Float) = ApexNeonPalette(
    isLightMode = false,
    glassSurface = ObsidianGlass,
    glassSurfaceStrong = Color(0xEB14141E),
    taskbarSurface = ObsidianTaskbar,
    windowHeader = Color(0xF0171723),
    cardSurface = Color(0xCC1B1B28),
    neonRed = NeonCrimson,
    neonRedGlow = NeonCrimsonBright,
    neonWhite = NeonWhitePure,
    neonWhiteBorder = Color(0x55FFFFFF),
    textPrimary = NeonWhitePure,
    textSecondary = ObsidianTextMuted,
    desktopIconLabelBg = Color(0x7008080E),
    desktopIconText = NeonWhitePure,
    glowIntensity = glowIntensity
)

fun arcticWhiteNeonPalette(glowIntensity: Float) = ApexNeonPalette(
    isLightMode = true,
    glassSurface = ArcticGlass,
    glassSurfaceStrong = Color(0xF5FFFFFF),
    taskbarSurface = ArcticTaskbar,
    windowHeader = Color(0xF5F6F7FC),
    cardSurface = Color(0xEBFFFFFF),
    neonRed = NeonCrimson,
    neonRedGlow = NeonCrimsonBright,
    neonWhite = NeonWhitePure,
    neonWhiteBorder = Color(0x66FF1744),
    textPrimary = ArcticInkPrimary,
    textSecondary = ArcticInkMuted,
    desktopIconLabelBg = Color(0xA6FFFFFF),
    desktopIconText = ArcticInkPrimary,
    glowIntensity = glowIntensity
)

private val ApexDarkColorScheme = darkColorScheme(
    primary = NeonCrimson,
    onPrimary = NeonWhitePure,
    primaryContainer = Color(0xFF420614),
    onPrimaryContainer = Color(0xFFFFD9DF),
    secondary = NeonWhitePure,
    onSecondary = ObsidianVoid,
    secondaryContainer = Color(0xFF252535),
    onSecondaryContainer = NeonWhiteFrost,
    tertiary = NeonCrimsonSoft,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = NeonWhitePure,
    surface = ObsidianSurface,
    onSurface = NeonWhitePure,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = ObsidianTextMuted,
    outline = Color(0x4DFFFFFF),
    outlineVariant = Color(0x4DFF1744),
    error = NeonCrimsonBright,
    onError = NeonWhitePure
)

private val ApexLightColorScheme = lightColorScheme(
    primary = NeonCrimson,
    onPrimary = NeonWhitePure,
    primaryContainer = Color(0xFFFFE5EA),
    onPrimaryContainer = Color(0xFF690018),
    secondary = ArcticInkPrimary,
    onSecondary = NeonWhitePure,
    secondaryContainer = Color(0xFFECEEF5),
    onSecondaryContainer = ArcticInkPrimary,
    tertiary = NeonCrimsonDeep,
    onTertiary = NeonWhitePure,
    background = ArcticBase,
    onBackground = ArcticInkPrimary,
    surface = ArcticSurface,
    onSurface = ArcticInkPrimary,
    surfaceVariant = ArcticSurfaceElevated,
    onSurfaceVariant = ArcticInkMuted,
    outline = Color(0x33FF1744),
    outlineVariant = Color(0x2211121A),
    error = NeonCrimsonDeep,
    onError = NeonWhitePure
)

@Composable
fun ApexOSTheme(
    isLightNeonMode: Boolean = false,
    glowIntensity: Float = 0.85f,
    content: @Composable () -> Unit
) {
    val colorScheme = if (isLightNeonMode) ApexLightColorScheme else ApexDarkColorScheme
    val neonPalette = if (isLightNeonMode) {
        arcticWhiteNeonPalette(glowIntensity)
    } else {
        obsidianNeonPalette(glowIntensity)
    }

    CompositionLocalProvider(LocalApexNeonPalette provides neonPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
