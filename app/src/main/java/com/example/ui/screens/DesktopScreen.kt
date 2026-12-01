package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.ApexAppId
import com.example.model.ApexWindowState
import com.example.model.OverlayPanel
import com.example.ui.apps.BrowserApp
import com.example.ui.apps.CalculatorApp
import com.example.ui.apps.FileExplorerApp
import com.example.ui.apps.NotepadApp
import com.example.ui.apps.PaintApp
import com.example.ui.apps.RecycleBinApp
import com.example.ui.apps.SettingsApp
import com.example.ui.apps.TaskManagerApp
import com.example.ui.apps.TerminalApp
import com.example.ui.components.AnimatedNeonWallpaper
import com.example.ui.components.ApexAppIconBadge
import com.example.ui.components.ApexOsEmblem
import com.example.ui.components.neonBorderBrush
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.OrbitronFontFamily
import com.example.viewmodel.ApexOsUiState
import com.example.viewmodel.ApexOsViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesktopScreen(
    uiState: ApexOsUiState,
    viewModel: ApexOsViewModel
) {
    val palette = LocalApexNeonPalette.current
    var showDesktopContextMenu by remember { mutableStateOf(false) }

    // Smooth refresh flash animation
    val refreshAlpha = remember { Animatable(1f) }
    LaunchedEffect(uiState.desktopRefreshPulse) {
        if (uiState.desktopRefreshPulse > 0) {
            refreshAlpha.snapTo(0.45f)
            refreshAlpha.animateTo(1f, tween(340))
        }
    }

    // Handle Android Back gesture gracefully inside ApexOS
    BackHandler(enabled = uiState.activeOverlay != OverlayPanel.NONE || uiState.activeWindowId != null) {
        when {
            uiState.activeOverlay != OverlayPanel.NONE -> viewModel.closeOverlays()
            uiState.activeWindowId != null -> viewModel.closeWindow(uiState.activeWindowId!!)
        }
    }

    val springStiffness = if (uiState.settings.fastAnimations) Spring.StiffnessHigh else Spring.StiffnessMediumLow

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("desktop_screen")
    ) {
        // 1. Full-bleed Live Animated Neon Wallpaper
        AnimatedNeonWallpaper(
            preset = uiState.settings.wallpaperPreset,
            neonMotionEnabled = uiState.quickSettings.neonMotionEnabled,
            glowIntensity = uiState.settings.glowIntensity
        )

        // 2. Main Desktop Workspace + Floating Windows + Bottom Taskbar
        Column(modifier = Modifier.fillMaxSize()) {
            // Workspace area (respects top status bar / notch)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { viewModel.closeOverlays() },
                        onLongClick = { showDesktopContextMenu = true }
                    )
            ) {
                val isWideScreen = maxWidth >= 600.dp
                val gridColumns = if (isWideScreen) 5 else 3

                // Desktop Top Watermark Pill (ApexOS • by ApexMods)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 14.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.glassSurface)
                        .border(1.dp, neonBorderBrush(false), RoundedCornerShape(50))
                        .clickable { viewModel.openApp(ApexAppId.SETTINGS) }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ApexOsEmblem(modifier = Modifier.size(14.dp), animated = false)
                    Text(
                        text = "ApexOS • by ApexMods",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        color = palette.textPrimary
                    )
                }

                // Desktop App Icons Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns),
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(refreshAlpha.value)
                        .padding(top = 44.dp, start = 12.dp, end = 12.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(ApexAppId.entries, key = { it.name }) { app ->
                        DesktopIconTile(
                            app = app,
                            onClick = { viewModel.openApp(app) }
                        )
                    }
                }

                // Desktop Long-Press Context Menu
                Box(modifier = Modifier.align(Alignment.Center)) {
                    DropdownMenu(
                        expanded = showDesktopContextMenu,
                        onDismissRequest = { showDesktopContextMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Refresh Desktop") },
                            leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                            onClick = {
                                showDesktopContextMenu = false
                                viewModel.triggerDesktopRefresh()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("New Note") },
                            leadingIcon = { Icon(Icons.Rounded.NoteAdd, contentDescription = null) },
                            onClick = {
                                showDesktopContextMenu = false
                                viewModel.createNewNote("QuickNote.txt")
                                viewModel.openApp(ApexAppId.NOTEPAD)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Open ApexTerm") },
                            leadingIcon = { Icon(Icons.Rounded.Terminal, contentDescription = null) },
                            onClick = {
                                showDesktopContextMenu = false
                                viewModel.openApp(ApexAppId.TERMINAL)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Personalize Neon Theme") },
                            leadingIcon = { Icon(Icons.Rounded.Palette, contentDescription = null, tint = NeonCrimson) },
                            onClick = {
                                showDesktopContextMenu = false
                                viewModel.openApp(ApexAppId.SETTINGS)
                            }
                        )
                    }
                }

                // Open Floating / Maximizable Application Windows
                val sortedWindows = remember(uiState.openWindows) {
                    uiState.openWindows.sortedBy { it.zIndex }
                }

                sortedWindows.forEach { window ->
                    androidx.compose.animation.AnimatedVisibility(
                        visible = !window.isMinimized,
                        enter = fadeIn(tween(190)) + scaleIn(
                            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = springStiffness),
                            initialScale = 0.90f
                        ),
                        exit = fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.88f),
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(window.zIndex.toFloat())
                    ) {
                        val isFocused = uiState.activeWindowId == window.id
                        ApexWindowFrame(
                            window = window,
                            isFocused = isFocused,
                            isWideScreen = isWideScreen,
                            onFocus = { viewModel.focusWindow(window.id) },
                            onMinimize = { viewModel.minimizeWindow(window.id) },
                            onToggleMaximize = { viewModel.toggleMaximizeWindow(window.id) },
                            onClose = { viewModel.closeWindow(window.id) },
                            onDrag = { dx, dy -> viewModel.dragWindow(window.id, dx, dy) }
                        ) {
                            WindowContentRouter(
                                appId = window.appId,
                                uiState = uiState,
                                viewModel = viewModel
                            )
                        }
                    }
                }

                // Overlay Scrim when Start/Search/QuickSettings/Notifications is open
                if (uiState.activeOverlay != OverlayPanel.NONE) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(900f)
                            .background(Color(0x33000000))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { viewModel.closeOverlays() }
                            )
                    )
                }

                // Animated Start Menu Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.activeOverlay == OverlayPanel.START_MENU,
                    enter = fadeIn(tween(200)) + slideInVertically(
                        spring(dampingRatio = 0.82f, stiffness = springStiffness)
                    ) { it / 3 } + scaleIn(tween(200), initialScale = 0.94f),
                    exit = fadeOut(tween(150)) + slideOutVertically(tween(150)) { it / 4 },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .zIndex(950f)
                ) {
                    StartMenuOverlay(
                        searchQuery = uiState.searchQuery,
                        files = uiState.activeFiles,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onOpenApp = viewModel::openApp,
                        onOpenFile = viewModel::openFileInNotepad,
                        onLock = viewModel::lockSystem,
                        onRestart = viewModel::restartSystem,
                        onShutDown = viewModel::shutDownSystem
                    )
                }

                // Animated Search Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.activeOverlay == OverlayPanel.SEARCH,
                    enter = fadeIn(tween(200)) + slideInVertically(
                        spring(dampingRatio = 0.84f, stiffness = springStiffness)
                    ) { it / 3 },
                    exit = fadeOut(tween(150)) + slideOutVertically(tween(150)) { it / 4 },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .zIndex(950f)
                ) {
                    SearchOverlay(
                        query = uiState.searchQuery,
                        files = uiState.activeFiles,
                        onQueryChange = viewModel::updateSearchQuery,
                        onOpenApp = viewModel::openApp,
                        onOpenFile = viewModel::openFileInNotepad
                    )
                }

                // Animated Quick Settings Control Center
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.activeOverlay == OverlayPanel.QUICK_SETTINGS,
                    enter = fadeIn(tween(200)) + slideInVertically(
                        spring(dampingRatio = 0.84f, stiffness = springStiffness)
                    ) { it / 3 },
                    exit = fadeOut(tween(150)) + slideOutVertically(tween(150)) { it / 4 },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 10.dp)
                        .zIndex(950f)
                ) {
                    QuickSettingsFlyout(
                        quickSettings = uiState.quickSettings,
                        settings = uiState.settings,
                        onToggleWifi = viewModel::toggleWifi,
                        onToggleBluetooth = viewModel::toggleBluetooth,
                        onToggleNeonMotion = viewModel::toggleNeonMotion,
                        onToggleThemeMode = { viewModel.setLightNeonMode(!uiState.settings.isLightNeonMode) },
                        onToggleNightLight = viewModel::toggleNightLight,
                        onToggleAirplane = viewModel::toggleAirplaneMode,
                        onBrightnessChange = viewModel::setBrightness,
                        onVolumeChange = viewModel::setSoundVolume
                    )
                }

                // Animated Notification Center
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.activeOverlay == OverlayPanel.NOTIFICATIONS,
                    enter = fadeIn(tween(200)) + slideInVertically(
                        spring(dampingRatio = 0.84f, stiffness = springStiffness)
                    ) { it / 3 },
                    exit = fadeOut(tween(150)) + slideOutVertically(tween(150)) { it / 4 },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 10.dp)
                        .zIndex(950f)
                ) {
                    NotificationCenterFlyout(
                        formattedDate = uiState.formattedDate,
                        formattedTime = uiState.formattedTime,
                        notifications = uiState.notifications,
                        onClearAll = viewModel::clearNotifications,
                        onNotificationClick = viewModel::openApp
                    )
                }
            }

            // 3. Windows 11 Centered Floating White-Red Neon Taskbar (respects navigationBarsPadding)
            WindowsNeonTaskbar(
                uiState = uiState,
                onStartClick = { viewModel.toggleOverlay(OverlayPanel.START_MENU) },
                onSearchClick = { viewModel.toggleOverlay(OverlayPanel.SEARCH) },
                onAppClick = viewModel::onTaskbarAppClick,
                onQuickSettingsClick = { viewModel.toggleOverlay(OverlayPanel.QUICK_SETTINGS) },
                onClockClick = { viewModel.toggleOverlay(OverlayPanel.NOTIFICATIONS) }
            )
        }

        // 4. Night Light Warm Tint Overlay & Brightness Dimmer
        if (uiState.quickSettings.nightLightEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x28FF7A33))
            )
        }
        val dimAlpha = (1f - uiState.quickSettings.brightness).coerceIn(0f, 0.65f)
        if (dimAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAlpha))
            )
        }
    }
}

@Composable
private fun DesktopIconTile(
    app: ApexAppId,
    onClick: () -> Unit
) {
    val palette = LocalApexNeonPalette.current
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp)
            .testTag("desktop_icon_${app.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ApexAppIconBadge(appId = app, size = 50.dp, iconSize = 26.dp)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(palette.desktopIconLabelBg)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = app.shortLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = palette.desktopIconText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ApexWindowFrame(
    window: ApexWindowState,
    isFocused: Boolean,
    isWideScreen: Boolean,
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    content: @Composable () -> Unit
) {
    val palette = LocalApexNeonPalette.current
    val cornerRadius by animateDpAsState(
        targetValue = if (window.isMaximized) 18.dp else 22.dp,
        label = "window_corner"
    )
    val shape = RoundedCornerShape(cornerRadius)

    val frameModifier = if (window.isMaximized) {
        Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 6.dp)
    } else {
        Modifier
            .offset { IntOffset(window.offsetX.roundToInt(), window.offsetY.roundToInt()) }
            .fillMaxWidth(if (isWideScreen) 0.62f else 0.90f)
            .height(if (isWideScreen) 520.dp else 470.dp)
    }

    Column(
        modifier = frameModifier
            .shadow(if (isFocused) 18.dp else 8.dp, shape, ambientColor = NeonCrimson, spotColor = NeonCrimson)
            .clip(shape)
            .background(palette.glassSurfaceStrong)
            .border(
                width = if (isFocused) 1.5.dp else 1.dp,
                brush = neonBorderBrush(isFocused),
                shape = shape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFocus
            )
            .testTag("window_${window.appId.name.lowercase()}")
    ) {
        // Window Title Bar (supports dragging when unmaximized)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.windowHeader)
                .pointerInput(window.id, window.isMaximized) {
                    detectDragGestures { change, dragAmount ->
                        if (!window.isMaximized) {
                            change.consume()
                            onDrag(dragAmount.x, dragAmount.y)
                        }
                    }
                }
                .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                ApexAppIconBadge(appId = window.appId, size = 28.dp, iconSize = 16.dp, highlighted = isFocused)
                Text(
                    text = window.title,
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Minimize, Maximize/Restore, Close controls
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onMinimize,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("window_minimize_${window.appId.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Minimize,
                        contentDescription = stringResource(R.string.window_minimize_desc),
                        tint = palette.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onToggleMaximize,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("window_maximize_${window.appId.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = if (window.isMaximized) Icons.Rounded.FilterNone else Icons.Rounded.CropSquare,
                        contentDescription = stringResource(R.string.window_maximize_desc),
                        tint = palette.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(NeonCrimson.copy(alpha = 0.16f))
                        .testTag("window_close_${window.appId.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.window_close_desc),
                        tint = NeonCrimsonBright,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Crisp Crimson-White Divider Line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(NeonCrimsonBright.copy(alpha = 0.7f), NeonWhitePure.copy(alpha = 0.5f), Color.Transparent)
                    )
                )
        )

        // Window App Body
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            content()
        }
    }
}

@Composable
private fun WindowContentRouter(
    appId: ApexAppId,
    uiState: ApexOsUiState,
    viewModel: ApexOsViewModel
) {
    when (appId) {
        ApexAppId.THIS_PC -> FileExplorerApp(
            files = uiState.activeFiles,
            onOpenFile = viewModel::openFileInNotepad,
            onCreateFile = { name, folder ->
                val id = viewModel.createNewNote(name, folder)
                viewModel.openFileInNotepad(id)
            },
            onDeleteFile = viewModel::moveFileToRecycleBin
        )
        ApexAppId.TERMINAL -> TerminalApp(
            entries = uiState.terminalEntries,
            onExecuteCommand = viewModel::executeTerminalCommand
        )
        ApexAppId.NOTEPAD -> NotepadApp(
            files = uiState.activeFiles,
            activeFileId = uiState.activeNoteFileId,
            onSelectFile = { viewModel.openFileInNotepad(it) },
            onSaveContent = viewModel::saveNoteContent,
            onCreateNote = { name -> viewModel.createNewNote(name) }
        )
        ApexAppId.CALCULATOR -> CalculatorApp()
        ApexAppId.SETTINGS -> SettingsApp(
            settings = uiState.settings,
            neonMotionEnabled = uiState.quickSettings.neonMotionEnabled,
            onSetLightMode = viewModel::setLightNeonMode,
            onSelectWallpaper = viewModel::setWallpaperPreset,
            onGlowIntensityChange = viewModel::setGlowIntensity,
            onToggleNeonMotion = viewModel::toggleNeonMotion,
            onToggleFastAnimations = viewModel::setFastAnimations,
            onOpenApexModsChannel = {
                viewModel.navigateBrowser("youtube.com/@ApexMods")
                viewModel.openApp(ApexAppId.BROWSER)
            },
            onRestartBoot = viewModel::restartSystem
        )
        ApexAppId.TASK_MANAGER -> TaskManagerApp(
            telemetry = uiState.telemetry,
            openWindows = uiState.openWindows,
            onEndTask = viewModel::closeWindow
        )
        ApexAppId.BROWSER -> BrowserApp(
            currentUrl = uiState.browserUrl,
            isSubscribed = uiState.isSubscribedToApexMods,
            onNavigate = viewModel::navigateBrowser,
            onToggleSubscribe = viewModel::toggleSubscribeApexMods,
            onOpenApp = viewModel::openApp
        )
        ApexAppId.PAINT -> PaintApp()
        ApexAppId.RECYCLE_BIN -> RecycleBinApp(
            deletedFiles = uiState.deletedFiles,
            onRestoreFile = viewModel::restoreFileFromRecycleBin,
            onRestoreAll = viewModel::restoreAllFiles,
            onEmptyBin = viewModel::emptyRecycleBin
        )
    }
}

@Composable
private fun WindowsNeonTaskbar(
    uiState: ApexOsUiState,
    onStartClick: () -> Unit,
    onSearchClick: () -> Unit,
    onAppClick: (ApexAppId) -> Unit,
    onQuickSettingsClick: () -> Unit,
    onClockClick: () -> Unit
) {
    val palette = LocalApexNeonPalette.current

    // Combine pinned taskbar apps + any currently open unpinned apps
    val taskbarApps = remember(uiState.openWindows) {
        val pinned = ApexAppId.entries.filter { it.pinnedToTaskbar }
        val openExtra = uiState.openWindows.map { it.appId }.filterNot { it in pinned }.distinct()
        pinned + openExtra
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.taskbarSurface)
            .navigationBarsPadding()
    ) {
        // Top Glowing White-Red Neon Accent Strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.2.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            NeonCrimsonBright.copy(alpha = 0.85f),
                            NeonWhitePure.copy(alpha = 0.9f),
                            NeonCrimsonBright.copy(alpha = 0.85f),
                            Color.Transparent
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Centered-style Pinned + Start + Search strip
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Start Button
                val startOpen = uiState.activeOverlay == OverlayPanel.START_MENU
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (startOpen) NeonCrimson.copy(alpha = 0.24f) else Color.Transparent)
                        .border(
                            width = if (startOpen) 1.dp else 0.dp,
                            color = if (startOpen) NeonCrimsonBright else Color.Transparent,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable(onClick = onStartClick)
                        .testTag("taskbar_start_button"),
                    contentAlignment = Alignment.Center
                ) {
                    ApexOsEmblem(modifier = Modifier.size(28.dp), animated = startOpen)
                }

                // Search Button
                val searchOpen = uiState.activeOverlay == OverlayPanel.SEARCH
                IconButton(
                    onClick = onSearchClick,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (searchOpen) NeonCrimson.copy(alpha = 0.22f) else Color.Transparent)
                        .testTag("taskbar_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(R.string.taskbar_search_desc),
                        tint = if (searchOpen) NeonCrimsonBright else palette.textPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Pinned & Running Apps
                taskbarApps.forEach { app ->
                    val openWindow = uiState.openWindows.firstOrNull { it.appId == app }
                    val isRunning = openWindow != null
                    val isFocused = openWindow != null && openWindow.id == uiState.activeWindowId && !openWindow.isMinimized
                    val indicatorWidth by animateDpAsState(
                        targetValue = when {
                            isFocused -> 20.dp
                            isRunning -> 8.dp
                            else -> 0.dp
                        },
                        label = "taskbar_pill_width"
                    )

                    Column(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isFocused) NeonCrimson.copy(alpha = 0.16f) else Color.Transparent)
                            .clickable { onAppClick(app) }
                            .padding(top = 4.dp, bottom = 3.dp)
                            .testTag("taskbar_app_${app.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        ApexAppIconBadge(
                            appId = app,
                            size = 32.dp,
                            iconSize = 18.dp,
                            highlighted = isFocused
                        )
                        Box(
                            modifier = Modifier
                                .width(indicatorWidth)
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (isFocused) NeonCrimsonBright else palette.textSecondary)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Right System Tray (Quick Settings + Live Clock)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (uiState.activeOverlay == OverlayPanel.QUICK_SETTINGS) NeonCrimson.copy(alpha = 0.22f)
                            else Color.Transparent
                        )
                        .clickable(onClick = onQuickSettingsClick)
                        .padding(horizontal = 8.dp)
                        .testTag("taskbar_quick_settings_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (uiState.quickSettings.wifiEnabled) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        contentDescription = stringResource(R.string.taskbar_quick_settings_desc),
                        tint = if (uiState.quickSettings.wifiEnabled) palette.textPrimary else palette.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = palette.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (uiState.activeOverlay == OverlayPanel.NOTIFICATIONS) NeonCrimson.copy(alpha = 0.22f)
                            else Color.Transparent
                        )
                        .clickable(onClick = onClockClick)
                        .padding(horizontal = 8.dp)
                        .testTag("taskbar_clock_button"),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.End
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (uiState.notifications.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(NeonCrimsonBright)
                            )
                        }
                        Text(
                            text = uiState.formattedTime.ifEmpty { "09:30" },
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textPrimary
                        )
                    }
                    Text(
                        text = uiState.formattedShortDate.ifEmpty { "12/01/2026" },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = palette.textSecondary
                    )
                }
            }
        }
    }
}
