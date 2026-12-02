package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ApexAppId
import com.example.model.ApexSettingsState
import com.example.model.FsEntry
import com.example.model.NotificationItem
import com.example.model.QuickSettingsState
import com.example.ui.components.ApexAppIconBadge
import com.example.ui.components.neonBorderBrush
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.OrbitronFontFamily

@Composable
fun StartMenuOverlay(
    installedApps: List<ApexAppId>,
    searchQuery: String,
    files: List<FsEntry>,
    onSearchQueryChange: (String) -> Unit,
    onOpenApp: (ApexAppId) -> Unit,
    onOpenFile: (String) -> Unit,
    onLock: () -> Unit,
    onRestart: () -> Unit,
    onShutDown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalApexNeonPalette.current
    var showPowerMenu by remember { mutableStateOf(false) }

    val filteredApps = remember(installedApps, searchQuery) {
        if (searchQuery.isBlank()) installedApps
        else installedApps.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.shortLabel.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth(0.94f)
            .widthIn(max = 460.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(palette.glassSurfaceStrong)
            .border(1.4.dp, neonBorderBrush(true), RoundedCornerShape(24.dp))
            .padding(16.dp)
            .testTag("start_menu_overlay")
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text(
                    text = stringResource(R.string.start_search_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonCrimsonBright)
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonCrimsonBright,
                unfocusedBorderColor = palette.neonWhiteBorder,
                focusedTextColor = palette.textPrimary,
                unfocusedTextColor = palette.textPrimary,
                cursorColor = NeonCrimsonBright,
                focusedContainerColor = palette.cardSurface,
                unfocusedContainerColor = palette.cardSurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("start_search_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 260.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(filteredApps, key = { it.name }) { app ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenApp(app) }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                        .testTag("start_app_${app.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ApexAppIconBadge(appId = app, size = 42.dp, iconSize = 20.dp)
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = app.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (files.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            files.take(2).forEach { file ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenFile(file.relativePath) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(18.dp))
                    Text(
                        text = file.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(file.sizeLabel, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = palette.neonWhiteBorder.copy(alpha = 0.35f))
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenApp(ApexAppId.SETTINGS) }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_apexmods_avatar_1796146294293),
                    contentDescription = "ApexMods",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, NeonCrimsonBright, CircleShape),
                    contentScale = ContentScale.Crop
                )
                Column {
                    Text("ApexMods", fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = palette.textPrimary)
                    Text("ApexOS", style = MaterialTheme.typography.labelSmall, color = NeonCrimsonBright)
                }
            }

            Box {
                IconButton(
                    onClick = { showPowerMenu = true },
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(NeonCrimson.copy(alpha = 0.14f))
                        .testTag("start_power_button")
                ) {
                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Power", tint = NeonCrimsonBright)
                }

                DropdownMenu(expanded = showPowerMenu, onDismissRequest = { showPowerMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("Lock") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        onClick = { showPowerMenu = false; onLock() }
                    )
                    DropdownMenuItem(
                        text = { Text("Restart") },
                        leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                        onClick = { showPowerMenu = false; onRestart() }
                    )
                    DropdownMenuItem(
                        text = { Text("Shut down") },
                        leadingIcon = { Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, tint = NeonCrimson) },
                        onClick = { showPowerMenu = false; onShutDown() }
                    )
                }
            }
        }
    }
}

@Composable
fun SearchOverlay(
    installedApps: List<ApexAppId>,
    query: String,
    files: List<FsEntry>,
    onQueryChange: (String) -> Unit,
    onOpenApp: (ApexAppId) -> Unit,
    onOpenFile: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalApexNeonPalette.current
    val matchingApps = remember(installedApps, query) {
        installedApps.filter { query.isBlank() || it.title.contains(query, true) || it.category.contains(query, true) }
    }
    val matchingFiles = remember(query, files) {
        files.filter { query.isBlank() || it.name.contains(query, true) || it.relativePath.contains(query, true) }
    }

    Column(
        modifier = modifier
            .fillMaxWidth(0.94f)
            .widthIn(max = 460.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(palette.glassSurfaceStrong)
            .border(1.4.dp, neonBorderBrush(true), RoundedCornerShape(24.dp))
            .padding(16.dp)
            .testTag("search_overlay")
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search apps & C:\\ files", color = palette.textSecondary) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonCrimsonBright) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonCrimsonBright,
                unfocusedBorderColor = palette.neonWhiteBorder,
                focusedTextColor = palette.textPrimary,
                unfocusedTextColor = palette.textPrimary,
                cursorColor = NeonCrimsonBright
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 300.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(matchingApps.take(6), key = { it.name }) { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenApp(app) }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ApexAppIconBadge(appId = app, size = 34.dp, iconSize = 17.dp)
                    Text(app.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                }
            }
            items(matchingFiles.take(5), key = { it.relativePath }) { file ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenFile(file.relativePath) }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = null, tint = NeonCrimsonBright)
                    Column {
                        Text(file.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        Text("C:\\${file.relativePath.replace('/', '\\')}", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickSettingsFlyout(
    quickSettings: QuickSettingsState,
    settings: ApexSettingsState,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleNeonMotion: () -> Unit,
    onToggleThemeMode: () -> Unit,
    onToggleNightLight: () -> Unit,
    onToggleAirplane: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalApexNeonPalette.current

    Column(
        modifier = modifier
            .fillMaxWidth(0.92f)
            .widthIn(max = 380.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(palette.glassSurfaceStrong)
            .border(1.4.dp, neonBorderBrush(true), RoundedCornerShape(24.dp))
            .padding(16.dp)
            .testTag("quick_settings_flyout"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickTile(Icons.Rounded.Wifi, "Wi-Fi", quickSettings.wifiEnabled, onToggleWifi, Modifier.weight(1f))
            QuickTile(Icons.Rounded.Bluetooth, "Bluetooth", quickSettings.bluetoothEnabled, onToggleBluetooth, Modifier.weight(1f))
            QuickTile(Icons.Rounded.AutoAwesome, "Motion", quickSettings.neonMotionEnabled, onToggleNeonMotion, Modifier.weight(1f))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickTile(
                if (settings.isLightNeonMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                if (settings.isLightNeonMode) "Light" else "Dark",
                settings.isLightNeonMode,
                onToggleThemeMode,
                Modifier.weight(1f)
            )
            QuickTile(Icons.Rounded.WbTwilight, "Night", quickSettings.nightLightEnabled, onToggleNightLight, Modifier.weight(1f))
            QuickTile(Icons.Rounded.AirplanemodeActive, "Airplane", quickSettings.airplaneMode, onToggleAirplane, Modifier.weight(1f))
        }

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Brightness6, contentDescription = "Brightness", tint = palette.textPrimary)
            Slider(
                value = quickSettings.brightness,
                onValueChange = onBrightnessChange,
                valueRange = 0.35f..1.0f,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(thumbColor = NeonWhitePure, activeTrackColor = NeonCrimsonBright)
            )
            Text("${(quickSettings.brightness * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, modifier = Modifier.width(34.dp))
        }

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.VolumeUp, contentDescription = "Volume", tint = palette.textPrimary)
            Slider(
                value = quickSettings.soundVolume,
                onValueChange = onVolumeChange,
                valueRange = 0f..1f,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(thumbColor = NeonWhitePure, activeTrackColor = NeonCrimsonBright)
            )
            Text("${(quickSettings.soundVolume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, modifier = Modifier.width(34.dp))
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalApexNeonPalette.current
    val bg = if (active) NeonCrimson else palette.cardSurface
    val contentColor = if (active) NeonWhitePure else palette.textPrimary

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, if (active) NeonWhitePure.copy(alpha = 0.7f) else palette.neonWhiteBorder.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(19.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = contentColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun NotificationCenterFlyout(
    formattedDate: String,
    formattedTime: String,
    notifications: List<NotificationItem>,
    onClearAll: () -> Unit,
    onNotificationClick: (ApexAppId) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalApexNeonPalette.current

    Column(
        modifier = modifier
            .fillMaxWidth(0.92f)
            .widthIn(max = 380.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(palette.glassSurfaceStrong)
            .border(1.4.dp, neonBorderBrush(true), RoundedCornerShape(24.dp))
            .padding(16.dp)
            .testTag("notifications_flyout"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(formattedTime, fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = palette.textPrimary)
                Text(formattedDate, style = MaterialTheme.typography.bodySmall, color = NeonCrimsonBright)
            }
            if (notifications.isNotEmpty()) {
                TextButton(onClick = onClearAll) { Text("Clear", color = NeonCrimsonBright) }
            }
        }

        HorizontalDivider(color = palette.neonWhiteBorder.copy(alpha = 0.35f))

        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.NotificationsOff, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(28.dp))
            }
        } else {
            LazyColumn(modifier = Modifier.heightIn(max = 240.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(notifications, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.cardSurface)
                            .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .clickable { onNotificationClick(item.appId) }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ApexAppIconBadge(appId = item.appId, size = 32.dp, iconSize = 16.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text(item.body, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        }
                    }
                }
            }
        }
    }
}
