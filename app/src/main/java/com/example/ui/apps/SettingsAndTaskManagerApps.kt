package com.example.ui.apps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ApexAppId
import com.example.model.ApexSettingsState
import com.example.model.ApexWindowState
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

@Composable
fun SettingsApp(
    settings: ApexSettingsState,
    neonMotionEnabled: Boolean,
    onSetLightMode: (Boolean) -> Unit,
    onSelectWallpaper: (WallpaperPreset) -> Unit,
    onGlowIntensityChange: (Float) -> Unit,
    onToggleNeonMotion: () -> Unit,
    onToggleFastAnimations: (Boolean) -> Unit,
    onToggleWindowsCursor: (Boolean) -> Unit,
    onOpenApexModsYouTube: () -> Unit,
    onRestartBoot: () -> Unit
) {
    val palette = LocalApexNeonPalette.current
    val tabs = remember { listOf("Theme", "Display", "About") }
    var activeTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                FilterChip(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCrimson,
                        selectedLabelColor = NeonWhitePure,
                        labelColor = palette.textPrimary
                    )
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (activeTab) {
                0 -> {
                    SettingsCard(title = "Mode") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PolarityOption(
                                title = "Dark",
                                selected = !settings.isLightNeonMode,
                                previewColors = listOf(Color(0xFF0A0A10), NeonCrimsonBright),
                                onClick = { onSetLightMode(false) },
                                modifier = Modifier.weight(1f)
                            )
                            PolarityOption(
                                title = "White",
                                selected = settings.isLightNeonMode,
                                previewColors = listOf(Color(0xFFFFFFFF), NeonCrimson),
                                onClick = { onSetLightMode(true) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    SettingsCard(title = "Wallpapers") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            WallpaperPreset.entries.forEach { preset ->
                                val isSelected = settings.wallpaperPreset == preset
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isSelected) NeonCrimson.copy(alpha = 0.16f) else palette.glassSurface)
                                        .border(
                                            1.2.dp,
                                            if (isSelected) NeonCrimsonBright else palette.neonWhiteBorder.copy(alpha = 0.35f),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable { onSelectWallpaper(preset) }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(1.dp, NeonCrimsonBright.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                    ) {
                                        when (preset) {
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
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NeonCrimsonBright)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    SettingsCard(title = "Controls") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            ToggleRow("Windows Cursor", settings.windowsCursorEnabled, onToggleWindowsCursor)
                            HorizontalDivider(color = palette.neonWhiteBorder.copy(alpha = 0.25f))
                            ToggleRow("Live Wallpaper Motion", neonMotionEnabled) { onToggleNeonMotion() }
                            HorizontalDivider(color = palette.neonWhiteBorder.copy(alpha = 0.25f))
                            ToggleRow("Fast Animations", settings.fastAnimations, onToggleFastAnimations)
                            HorizontalDivider(color = palette.neonWhiteBorder.copy(alpha = 0.25f))

                            Column {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Glow", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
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

                    OutlinedButton(
                        onClick = onRestartBoot,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Restart ApexOS")
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.cardSurface)
                            .border(1.3.dp, neonBorderBrush(true), RoundedCornerShape(20.dp))
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            ApexOsEmblem(modifier = Modifier.size(50.dp))
                            Image(
                                painter = painterResource(R.drawable.img_apexmods_avatar_1796146294293),
                                contentDescription = "ApexMods",
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, NeonCrimsonBright, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Text("ApexOS", fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, letterSpacing = 2.sp, color = palette.textPrimary)

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(NeonCrimson.copy(alpha = 0.16f))
                                .border(1.dp, NeonCrimsonBright, RoundedCornerShape(50))
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(16.dp))
                            Text("ApexMods • YouTube", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                        }

                        Button(
                            onClick = onOpenApexModsYouTube,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure)
                        ) {
                            Text("Open YouTube Channel")
                        }
                    }

                    SettingsCard(title = "System") {
                        SpecRow("OS", "ApexOS 11")
                        SpecRow("Author", "ApexMods")
                        SpecRow("Python", "3.12 Built-in")
                        SpecRow("Build", "26100")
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
            .clip(RoundedCornerShape(16.dp))
            .background(palette.cardSurface)
            .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, fontFamily = OrbitronFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 1.sp, color = NeonCrimsonBright)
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
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) NeonCrimson.copy(alpha = 0.16f) else palette.glassSurface)
            .border(1.3.dp, if (selected) NeonCrimsonBright else palette.neonWhiteBorder.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.horizontalGradient(previewColors))
                .border(1.dp, NeonCrimsonBright.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
        )
        Text(title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricTile("CPU", "${telemetry.cpuUsage}%", NeonCrimsonBright, Modifier.weight(1f))
            MetricTile("GPU", "${telemetry.gpuUsage}%", palette.textPrimary, Modifier.weight(1f))
            MetricTile("RAM", "${telemetry.ramUsagePercent}%", NeonCrimsonBright, Modifier.weight(1f))
            MetricTile("FPS", "${telemetry.fps}", NeonSuccess, Modifier.weight(1f))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.cardSurface)
                .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().height(106.dp)) {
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
                    drawPath(path, color.copy(alpha = 0.25f), style = Stroke(9f, cap = StrokeCap.Round))
                    drawPath(path, color, style = Stroke(3f, cap = StrokeCap.Round))
                }
                val gpuColor = if (palette.isLightMode) Color(0xFF1F2233) else NeonWhitePure
                drawWave(telemetry.gpuHistory, gpuColor)
                drawWave(telemetry.cpuHistory, NeonCrimsonBright)
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(openWindows, key = { it.id }) { win ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.cardSurface)
                        .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ApexAppIconBadge(appId = win.appId, size = 32.dp, iconSize = 16.dp)
                    Text(win.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, modifier = Modifier.weight(1f))
                    if (win.appId != ApexAppId.TASK_MANAGER) {
                        OutlinedButton(onClick = { onEndTask(win.id) }, shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "End", modifier = Modifier.size(14.dp), tint = NeonCrimsonBright)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("End", color = NeonCrimsonBright)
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
            .clip(RoundedCornerShape(14.dp))
            .background(palette.cardSurface)
            .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
        Spacer(modifier = Modifier.height(3.dp))
        Text(value, fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = accent)
    }
}
