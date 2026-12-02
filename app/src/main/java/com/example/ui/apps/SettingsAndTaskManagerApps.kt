package com.example.ui.apps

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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ApexAppId
import com.example.model.ApexSettingsState
import com.example.model.ApexWindowState
import com.example.model.CursorColorPreset
import com.example.model.SystemTelemetry
import com.example.model.WallpaperPreset
import com.example.ui.components.ApexAppIconBadge
import com.example.ui.components.ApexOsEmblem
import com.example.ui.components.neonBorderBrush
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonSuccess
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.OrbitronFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsApp(
    settings: ApexSettingsState,
    neonMotionEnabled: Boolean,
    soundVolume: Float,
    onSetLightMode: (Boolean) -> Unit,
    onSelectWallpaper: (WallpaperPreset) -> Unit,
    onGlowIntensityChange: (Float) -> Unit,
    onToggleNeonMotion: () -> Unit,
    onToggleFastAnimations: (Boolean) -> Unit,
    onToggleWindowsCursor: (Boolean) -> Unit,
    onSelectCursorColor: (CursorColorPreset) -> Unit,
    onCursorScaleChange: (Float) -> Unit,
    onCursorOffsetChange: (Float) -> Unit,
    onToggleCursorTrail: (Boolean) -> Unit,
    onToggleSoundEffects: (Boolean) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onPreviewStartupSound: () -> Unit,
    onToggleDesktopWidget: (Boolean) -> Unit,
    onToggleCompactIcons: (Boolean) -> Unit,
    onUiScaleChange: (Float) -> Unit,
    onOpenApexModsYouTube: () -> Unit,
    onRestartBoot: () -> Unit
) {
    val palette = LocalApexNeonPalette.current
    val navItems: List<Pair<String, ImageVector>> = remember {
        listOf(
            "Personalize" to Icons.Rounded.Palette,
            "Cursor" to Icons.Rounded.Mouse,
            "Display & FX" to Icons.Rounded.AutoAwesome,
            "Sound" to Icons.Rounded.VolumeUp,
            "About" to Icons.Rounded.Info
        )
    }
    var activeTab by remember { mutableIntStateOf(0) }

    // True Windows 11 Split-Pane Landscape Settings
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Left Sidebar Navigation
        Column(
            modifier = Modifier
                .width(148.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.cardSurface.copy(alpha = 0.72f))
                .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            navItems.forEachIndexed { idx, (label, icon) ->
                val selected = activeTab == idx
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) NeonCrimson.copy(alpha = 0.22f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (selected) NeonCrimsonBright else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { activeTab = idx }
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (selected) NeonCrimsonBright else palette.textSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) palette.textPrimary else palette.textSecondary
                    )
                }
            }
        }

        VerticalDivider(color = palette.neonWhiteBorder.copy(alpha = 0.22f))

        // Right Settings Content Pane
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (activeTab) {
                0 -> {
                    // Personalization
                    SettingsCard(title = "THEME & DESKTOP") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PolarityOption(
                                title = "Dark Neon",
                                selected = !settings.isLightNeonMode,
                                previewColors = listOf(Color(0xFF0A0A10), NeonCrimsonBright),
                                onClick = { onSetLightMode(false) },
                                modifier = Modifier.weight(1f)
                            )
                            PolarityOption(
                                title = "White Neon",
                                selected = settings.isLightNeonMode,
                                previewColors = listOf(Color(0xFFFFFFFF), NeonCrimson),
                                onClick = { onSetLightMode(true) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        HorizontalDivider(color = palette.neonWhiteBorder.copy(alpha = 0.22f))
                        ToggleRow("Compact PC Icons", settings.compactIcons, onToggleCompactIcons)
                        ToggleRow("Desktop HUD Widget", settings.showDesktopWidget, onToggleDesktopWidget)
                        HorizontalDivider(color = palette.neonWhiteBorder.copy(alpha = 0.22f))
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("UI Compact Scale (DPI)", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                Text("${(settings.uiScale * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = NeonCrimsonBright)
                            }
                            Slider(
                                value = settings.uiScale,
                                onValueChange = onUiScaleChange,
                                valueRange = 0.76f..1.05f,
                                colors = SliderDefaults.colors(thumbColor = NeonWhitePure, activeTrackColor = NeonCrimsonBright)
                            )
                        }
                    }

                    SettingsCard(title = "WALLPAPERS") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            WallpaperPreset.entries.forEach { preset ->
                                val isSelected = settings.wallpaperPreset == preset
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) NeonCrimson.copy(alpha = 0.16f) else palette.glassSurface)
                                        .border(
                                            1.1.dp,
                                            if (isSelected) NeonCrimsonBright else palette.neonWhiteBorder.copy(alpha = 0.3f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { onSelectWallpaper(preset) }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 48.dp, height = 30.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .border(1.dp, NeonCrimsonBright.copy(alpha = 0.65f), RoundedCornerShape(7.dp))
                                    ) {
                                        when (preset) {
                                            WallpaperPreset.APEX_WIDE_SILK -> Image(
                                                painter = painterResource(R.drawable.img_apex_wallpaper_wide_1796219287483),
                                                contentDescription = preset.displayName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            WallpaperPreset.OBSIDIAN_BLOOM -> Image(
                                                painter = painterResource(R.drawable.img_apex_wallpaper_1796146294114),
                                                contentDescription = preset.displayName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            WallpaperPreset.ARCTIC_WHITE_BLOOM -> Image(
                                                painter = painterResource(R.drawable.img_apex_wallpaper_light_1796146320799),
                                                contentDescription = preset.displayName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            WallpaperPreset.CRIMSON_CYBER_GRID -> Box(
                                                modifier = Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF0A0A12), NeonCrimson)))
                                            )
                                            WallpaperPreset.NEON_SILK_WAVE -> Box(
                                                modifier = Modifier.fillMaxSize().background(Brush.linearGradient(listOf(NeonWhitePure, Color(0xFFFFD5DE), NeonCrimson)))
                                            )
                                        }
                                    }
                                    Text(preset.displayName, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, modifier = Modifier.weight(1f))
                                    if (isSelected) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Cursor Customization (Color, Finger Offset, Size, Trail)
                    SettingsCard(title = "WINDOWS CURSOR") {
                        ToggleRow("Enable Windows Cursor", settings.windowsCursorEnabled, onToggleWindowsCursor)
                        ToggleRow("Neon Cursor Trail", settings.cursorTrailEnabled, onToggleCursorTrail)
                    }

                    SettingsCard(title = "CURSOR COLOR (${CursorColorPreset.entries.size} PRESETS)") {
                        val rainbowTransition = rememberInfiniteTransition(label = "settings_rainbow")
                        val previewHue by rainbowTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 360f,
                            animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
                            label = "preview_rainbow_hue"
                        )
                        val previewGlow = if (settings.cursorColorPreset.isRainbow) {
                            Color.hsv(previewHue, 0.92f, 1f)
                        } else settings.cursorColorPreset.glowColor
                        val previewStroke = if (settings.cursorColorPreset.isRainbow) {
                            Color.hsv((previewHue + 30f) % 360f, 0.95f, 1f)
                        } else settings.cursorColorPreset.strokeColor

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Live Mini Preview Box
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF0A0A12))
                                        .border(1.2.dp, previewGlow.copy(alpha = 0.85f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.size(34.dp)) {
                                        val s = 1.dp.toPx() * settings.cursorScale.coerceIn(0.75f, 1.35f)
                                        val path = Path().apply {
                                            moveTo(0f, 0f)
                                            lineTo(0f, 20.5f * s)
                                            lineTo(5.2f * s, 15.6f * s)
                                            lineTo(8.8f * s, 22.8f * s)
                                            lineTo(12.0f * s, 21.2f * s)
                                            lineTo(8.4f * s, 14.1f * s)
                                            lineTo(15.1f * s, 14.1f * s)
                                            close()
                                        }
                                        val tx = 8.dp.toPx()
                                        val ty = 4.dp.toPx()
                                        withTransform({ translate(left = tx, top = ty) }) {
                                            drawPath(path, previewGlow.copy(alpha = 0.5f), style = Stroke(4.5f * s, join = StrokeJoin.Round))
                                            drawPath(path, settings.cursorColorPreset.fillColor)
                                            drawPath(path, previewStroke, style = Stroke(1.6f * s, join = StrokeJoin.Round))
                                        }
                                    }
                                }
                                Text(
                                    text = settings.cursorColorPreset.label,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = previewGlow
                                )
                            }

                            FlowRow(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                val rainbowSweep = remember {
                                    Brush.sweepGradient(
                                        listOf(
                                            Color(0xFFFF1744),
                                            Color(0xFFFFD600),
                                            Color(0xFF00E676),
                                            Color(0xFF00E5FF),
                                            Color(0xFF2979FF),
                                            Color(0xFFD500F9),
                                            Color(0xFFFF1744)
                                        )
                                    )
                                }
                                CursorColorPreset.entries.forEach { preset ->
                                    val selected = settings.cursorColorPreset == preset
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (selected) NeonCrimson.copy(alpha = 0.22f) else palette.glassSurface.copy(alpha = 0.45f))
                                            .border(
                                                1.dp,
                                                if (selected) {
                                                    if (preset.isRainbow) previewGlow else preset.glowColor
                                                } else Color.Transparent,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable { onSelectCursorColor(preset) }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                    ) {
                                        if (preset.isRainbow) {
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(rainbowSweep)
                                                    .border(1.5.dp, Color.White, CircleShape)
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(preset.fillColor)
                                                    .border(2.2.dp, preset.strokeColor, CircleShape)
                                            )
                                        }
                                        Text(
                                            text = preset.label,
                                            fontSize = 8.5.sp,
                                            color = palette.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    SettingsCard(title = "FINGER DISTANCE & SIZE") {
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Finger Offset Distance", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                Text("${settings.cursorOffsetDp.toInt()} dp", style = MaterialTheme.typography.labelMedium, color = NeonCrimsonBright)
                            }
                            Slider(
                                value = settings.cursorOffsetDp,
                                onValueChange = onCursorOffsetChange,
                                valueRange = 0f..64f,
                                colors = SliderDefaults.colors(thumbColor = NeonWhitePure, activeTrackColor = NeonCrimsonBright)
                            )
                        }

                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Cursor Size", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                Text("${(settings.cursorScale * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = NeonCrimsonBright)
                            }
                            Slider(
                                value = settings.cursorScale,
                                onValueChange = onCursorScaleChange,
                                valueRange = 0.75f..1.55f,
                                colors = SliderDefaults.colors(thumbColor = NeonWhitePure, activeTrackColor = NeonCrimsonBright)
                            )
                        }
                    }
                }

                2 -> {
                    // Display & FX
                    SettingsCard(title = "ANIMATIONS & GLOW") {
                        ToggleRow("Live Wallpaper Motion", neonMotionEnabled) { onToggleNeonMotion() }
                        HorizontalDivider(color = palette.neonWhiteBorder.copy(alpha = 0.22f))
                        ToggleRow("Snappy Fast Animations", settings.fastAnimations, onToggleFastAnimations)
                        HorizontalDivider(color = palette.neonWhiteBorder.copy(alpha = 0.22f))
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Neon Glow Intensity", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                Text("${(settings.glowIntensity * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = NeonCrimsonBright)
                            }
                            Slider(
                                value = settings.glowIntensity,
                                onValueChange = onGlowIntensityChange,
                                valueRange = 0.25f..1.0f,
                                colors = SliderDefaults.colors(thumbColor = NeonWhitePure, activeTrackColor = NeonCrimsonBright)
                            )
                        }
                    }
                }

                3 -> {
                    // Sound Settings
                    SettingsCard(title = "SYSTEM AUDIO") {
                        ToggleRow("Startup & UI Sound Effects", settings.soundEffectsEnabled, onToggleSoundEffects)
                        HorizontalDivider(color = palette.neonWhiteBorder.copy(alpha = 0.22f))
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Master Volume", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                Text("${(soundVolume * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = NeonCrimsonBright)
                            }
                            Slider(
                                value = soundVolume,
                                onValueChange = onVolumeChange,
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(thumbColor = NeonWhitePure, activeTrackColor = NeonCrimsonBright)
                            )
                        }
                        Button(
                            onClick = onPreviewStartupSound,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Test Startup Chime")
                        }
                    }
                }

                else -> {
                    // About ApexOS
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.cardSurface)
                            .border(1.2.dp, neonBorderBrush(true), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ApexOsEmblem(modifier = Modifier.size(46.dp))
                        Image(
                            painter = painterResource(R.drawable.img_apexmods_avatar_1796146294293),
                            contentDescription = "ApexMods",
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .border(2.dp, NeonCrimsonBright, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ApexOS", fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = palette.textPrimary)
                            Text("by ApexMods • YouTube", style = MaterialTheme.typography.labelSmall, color = NeonCrimsonBright)
                        }
                        Button(
                            onClick = onOpenApexModsYouTube,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure)
                        ) {
                            Text("YouTube")
                        }
                    }

                    SettingsCard(title = "SPECIFICATIONS") {
                        SpecRow("OS", "ApexOS 11")
                        SpecRow("Author", "ApexMods")
                        SpecRow("Python", "3.12 Built-in")
                        SpecRow("Audio", "ApexSynth Engine")
                        SpecRow("Build", "26100.4")
                    }

                    OutlinedButton(
                        onClick = onRestartBoot,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Restart ApexOS")
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val palette = LocalApexNeonPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = NeonWhitePure, checkedTrackColor = NeonCrimson)
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    val palette = LocalApexNeonPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.cardSurface)
            .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.38f), RoundedCornerShape(14.dp))
            .padding(11.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(title, fontFamily = OrbitronFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, letterSpacing = 1.sp, color = NeonCrimsonBright)
        content()
    }
}

@Composable
private fun PolarityOption(
    title: String,
    selected: Boolean,
    previewColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalApexNeonPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) NeonCrimson.copy(alpha = 0.16f) else palette.glassSurface)
            .border(1.2.dp, if (selected) NeonCrimsonBright else palette.neonWhiteBorder.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Brush.horizontalGradient(previewColors))
                .border(1.dp, NeonCrimsonBright.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
        )
        Text(title, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    val palette = LocalApexNeonPalette.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        Text(value, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary)
    }
}

@Composable
fun TaskManagerApp(
    telemetry: SystemTelemetry,
    openWindows: List<ApexWindowState>,
    onEndTask: (String) -> Unit
) {
    val palette = LocalApexNeonPalette.current

    // Landscape 2-Pane Task Manager
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Left: Live CPU/GPU Telemetry Graph
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MetricTile("CPU", "${telemetry.cpuUsage}%", NeonCrimsonBright, Modifier.weight(1f))
                MetricTile("GPU", "${telemetry.gpuUsage}%", palette.textPrimary, Modifier.weight(1f))
                MetricTile("RAM", "${telemetry.ramUsagePercent}%", NeonCrimsonBright, Modifier.weight(1f))
                MetricTile("FPS", "${telemetry.fps}", NeonSuccess, Modifier.weight(1f))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.cardSurface)
                    .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(10.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (i in 0..4) {
                        val y = size.height * i / 4
                        drawLine(palette.neonWhiteBorder.copy(alpha = 0.16f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    }
                    fun drawWave(points: List<Float>, color: Color) {
                        if (points.size < 2) return
                        val path = Path()
                        val stepX = size.width / (points.size - 1)
                        points.forEachIndexed { idx, value ->
                            val x = idx * stepX
                            val y = size.height * (1f - value.coerceIn(0.05f, 0.96f))
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(path, color.copy(alpha = 0.25f), style = Stroke(8f, cap = StrokeCap.Round))
                        drawPath(path, color, style = Stroke(2.8f, cap = StrokeCap.Round))
                    }
                    val gpuColor = if (palette.isLightMode) Color(0xFF1F2233) else NeonWhitePure
                    drawWave(telemetry.gpuHistory, gpuColor)
                    drawWave(telemetry.cpuHistory, NeonCrimsonBright)
                }
            }
        }

        // Right: Running Apps List
        LazyColumn(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(openWindows, key = { it.id }) { win ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.cardSurface)
                        .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ApexAppIconBadge(appId = win.appId, size = 28.dp, iconSize = 14.dp)
                    Text(win.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, modifier = Modifier.weight(1f))
                    if (win.appId != ApexAppId.TASK_MANAGER) {
                        OutlinedButton(onClick = { onEndTask(win.id) }, shape = RoundedCornerShape(8.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "End", modifier = Modifier.size(13.dp), tint = NeonCrimsonBright)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("End", color = NeonCrimsonBright, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    val palette = LocalApexNeonPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.cardSurface)
            .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = palette.textSecondary)
        Text(value, fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = accent)
    }
}
