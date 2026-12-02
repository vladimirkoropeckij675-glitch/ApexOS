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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DesktopWindows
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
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
import com.example.model.ApexWindowState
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

    // Wide Landscape Windows 11 2-Column Start Menu
    Column(
        modifier = modifier
            .widthIn(min = 480.dp, max = 610.dp)
            .heightIn(max = 290.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(palette.glassSurfaceStrong)
            .border(1.3.dp, neonBorderBrush(true), RoundedCornerShape(20.dp))
            .padding(12.dp)
            .testTag("start_menu_overlay"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left Pane: Search + Compact Pinned Apps Grid
            Column(
                modifier = Modifier
                    .weight(1.45f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.start_search_placeholder),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(18.dp))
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
                        .height(48.dp)
                        .testTag("start_search_input")
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(filteredApps, key = { it.name }) { app ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenApp(app) }
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                                .testTag("start_app_${app.name.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ApexAppIconBadge(appId = app, size = 34.dp, iconSize = 17.dp)
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = app.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            VerticalDivider(color = palette.neonWhiteBorder.copy(alpha = 0.25f))

            // Right Pane: Recent Files from C:\
            Column(
                modifier = Modifier
                    .weight(0.85f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "RECENT FILES",
                    fontFamily = OrbitronFontFamily,
                    fontSize = 10.sp,
                    color = NeonCrimsonBright,
                    letterSpacing = 1.sp
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(files.take(6), key = { it.relativePath }) { file ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.cardSurface.copy(alpha = 0.65f))
                                .clickable { onOpenFile(file.relativePath) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(15.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = file.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = file.sizeLabel,
                                    fontSize = 9.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = palette.neonWhiteBorder.copy(alpha = 0.3f))

        // Bottom Profile + Power Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenApp(ApexAppId.SETTINGS) }
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_apexmods_avatar_1796146294293),
                    contentDescription = "ApexMods",
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .border(1.4.dp, NeonCrimsonBright, CircleShape),
                    contentScale = ContentScale.Crop
                )
                Text("ApexMods", fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = palette.textPrimary)
                Text("• ApexOS", style = MaterialTheme.typography.labelSmall, color = NeonCrimsonBright)
            }

            Box {
                IconButton(
                    onClick = { showPowerMenu = true },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(NeonCrimson.copy(alpha = 0.16f))
                        .testTag("start_power_button")
                ) {
                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Power", tint = NeonCrimsonBright, modifier = Modifier.size(18.dp))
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

/**
 * Windows 11 Task View / Alt+Tab Multitasking Overview
 */
@Composable
fun TaskViewOverlay(
    openWindows: List<ApexWindowState>,
    activeWindowId: String?,
    onFocusWindow: (String) -> Unit,
    onCloseWindow: (String) -> Unit,
    onMinimizeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalApexNeonPalette.current

    Column(
        modifier = modifier
            .fillMaxWidth(0.88f)
            .widthIn(max = 680.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(palette.glassSurfaceStrong)
            .border(1.3.dp, neonBorderBrush(true), RoundedCornerShape(20.dp))
            .padding(14.dp)
            .testTag("task_view_overlay"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TASK VIEW (${openWindows.size})",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = palette.textPrimary
            )
            OutlinedButton(
                onClick = onMinimizeAll,
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Rounded.DesktopWindows, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Show Desktop", fontSize = 11.sp)
            }
        }

        if (openWindows.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No open windows", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(openWindows, key = { it.id }) { win ->
                    val focused = win.id == activeWindowId && !win.isMinimized
                    Column(
                        modifier = Modifier
                            .width(156.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (focused) NeonCrimson.copy(alpha = 0.22f) else palette.cardSurface)
                            .border(
                                1.2.dp,
                                if (focused) NeonCrimsonBright else palette.neonWhiteBorder.copy(alpha = 0.45f),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onFocusWindow(win.id) }
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ApexAppIconBadge(appId = win.appId, size = 30.dp, iconSize = 16.dp, highlighted = focused)
                            IconButton(
                                onClick = { onCloseWindow(win.id) },
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = NeonCrimsonBright, modifier = Modifier.size(15.dp))
                            }
                        }
                        Text(
                            text = win.title,
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (win.isMinimized) "Minimized" else win.snapMode.name.lowercase().replace('_', ' '),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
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
            .widthIn(min = 380.dp, max = 460.dp)
            .heightIn(max = 280.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(palette.glassSurfaceStrong)
            .border(1.3.dp, neonBorderBrush(true), RoundedCornerShape(20.dp))
            .padding(12.dp)
            .testTag("search_overlay")
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search apps & C:\\ files", color = palette.textSecondary, fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonCrimsonBright) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonCrimsonBright,
                unfocusedBorderColor = palette.neonWhiteBorder,
                focusedTextColor = palette.textPrimary,
                unfocusedTextColor = palette.textPrimary,
                cursorColor = NeonCrimsonBright
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(matchingApps.take(6), key = { it.name }) { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenApp(app) }
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ApexAppIconBadge(appId = app, size = 30.dp, iconSize = 15.dp)
                    Text(app.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                }
            }
            items(matchingFiles.take(5), key = { it.relativePath }) { file ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenFile(file.relativePath) }
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(18.dp))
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
            .widthIn(min = 320.dp, max = 360.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(palette.glassSurfaceStrong)
            .border(1.3.dp, neonBorderBrush(true), RoundedCornerShape(20.dp))
            .padding(12.dp)
            .testTag("quick_settings_flyout"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            QuickTile(Icons.Rounded.Wifi, "Wi-Fi", quickSettings.wifiEnabled, onToggleWifi, Modifier.weight(1f))
            QuickTile(Icons.Rounded.Bluetooth, "BT", quickSettings.bluetoothEnabled, onToggleBluetooth, Modifier.weight(1f))
            QuickTile(Icons.Rounded.AutoAwesome, "Motion", quickSettings.neonMotionEnabled, onToggleNeonMotion, Modifier.weight(1f))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            QuickTile(
                if (settings.isLightNeonMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                if (settings.isLightNeonMode) "Light" else "Dark",
                settings.isLightNeonMode,
                onToggleThemeMode,
                Modifier.weight(1f)
            )
            QuickTile(Icons.Rounded.WbTwilight, "Night", quickSettings.nightLightEnabled, onToggleNightLight, Modifier.weight(1f))
            QuickTile(Icons.Rounded.AirplanemodeActive, "Flight", quickSettings.airplaneMode, onToggleAirplane, Modifier.weight(1f))
        }

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.Brightness6, contentDescription = "Brightness", tint = palette.textPrimary, modifier = Modifier.size(18.dp))
            Slider(
                value = quickSettings.brightness,
                onValueChange = onBrightnessChange,
                valueRange = 0.35f..1.0f,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(thumbColor = NeonWhitePure, activeTrackColor = NeonCrimsonBright)
            )
            Text("${(quickSettings.brightness * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, modifier = Modifier.width(32.dp))
        }

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.VolumeUp, contentDescription = "Volume", tint = palette.textPrimary, modifier = Modifier.size(18.dp))
            Slider(
                value = quickSettings.soundVolume,
                onValueChange = onVolumeChange,
                valueRange = 0f..1f,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(thumbColor = NeonWhitePure, activeTrackColor = NeonCrimsonBright)
            )
            Text("${(quickSettings.soundVolume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, modifier = Modifier.width(32.dp))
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
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, if (active) NeonWhitePure.copy(alpha = 0.7f) else palette.neonWhiteBorder.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(17.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = contentColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
            .widthIn(min = 300.dp, max = 350.dp)
            .heightIn(max = 270.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(palette.glassSurfaceStrong)
            .border(1.3.dp, neonBorderBrush(true), RoundedCornerShape(20.dp))
            .padding(12.dp)
            .testTag("notifications_flyout"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(formattedTime, fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = palette.textPrimary)
                Text(formattedDate, style = MaterialTheme.typography.labelSmall, color = NeonCrimsonBright)
            }
            if (notifications.isNotEmpty()) {
                TextButton(onClick = onClearAll) { Text("Clear", color = NeonCrimsonBright) }
            }
        }

        HorizontalDivider(color = palette.neonWhiteBorder.copy(alpha = 0.35f))

        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.NotificationsOff, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(26.dp))
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(notifications, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.cardSurface)
                            .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .clickable { onNotificationClick(item.appId) }
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ApexAppIconBadge(appId = item.appId, size = 28.dp, iconSize = 14.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text(item.body, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                    }
                }
            }
        }
    }
}
