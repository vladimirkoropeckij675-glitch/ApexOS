package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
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
import com.example.ui.apps.ApexStoreApp
import com.example.ui.apps.CalculatorApp
import com.example.ui.apps.ClockApp
import com.example.ui.apps.NotepadApp
import com.example.ui.apps.PaintApp
import com.example.ui.apps.PcFileExplorerApp
import com.example.ui.apps.PythonIdeApp
import com.example.ui.apps.RealBrowserApp
import com.example.ui.apps.RecycleBinApp
import com.example.ui.apps.SettingsApp
import com.example.ui.apps.SnakeGameApp
import com.example.ui.apps.SynthMusicApp
import com.example.ui.apps.TaskManagerApp
import com.example.ui.apps.TerminalApp
import com.example.ui.apps.TicTacToeApp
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
    var showDesktopContextMenu by remember { mutableStateOf(false) }

    val refreshAlpha = remember { Animatable(1f) }
    LaunchedEffect(uiState.desktopRefreshPulse) {
        if (uiState.desktopRefreshPulse > 0) {
            refreshAlpha.snapTo(0.45f)
            refreshAlpha.animateTo(1f, tween(300))
        }
    }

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
        AnimatedNeonWallpaper(
            preset = uiState.settings.wallpaperPreset,
            neonMotionEnabled = uiState.quickSettings.neonMotionEnabled,
            glowIntensity = uiState.settings.glowIntensity
        )

        Column(modifier = Modifier.fillMaxSize()) {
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
                val gridColumns = if (isWideScreen) 6 else 4

                // Clean Minimal Desktop Icon Grid (includes installed ApexStore apps)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns),
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(refreshAlpha.value)
                        .padding(top = 14.dp, start = 10.dp, end = 10.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(uiState.installedApps, key = { it.name }) { app ->
                        DesktopIconTile(
                            app = app,
                            onClick = { viewModel.openApp(app) }
                        )
                    }
                }

                // Desktop Context Menu
                Box(modifier = Modifier.align(Alignment.Center)) {
                    DropdownMenu(
                        expanded = showDesktopContextMenu,
                        onDismissRequest = { showDesktopContextMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Refresh") },
                            leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                            onClick = { showDesktopContextMenu = false; viewModel.triggerDesktopRefresh() }
                        )
                        DropdownMenuItem(
                            text = { Text("New Note") },
                            leadingIcon = { Icon(Icons.Rounded.NoteAdd, contentDescription = null) },
                            onClick = { showDesktopContextMenu = false; viewModel.createQuickNote("Note.txt") }
                        )
                        DropdownMenuItem(
                            text = { Text("Python IDE") },
                            leadingIcon = { Icon(Icons.Rounded.Code, contentDescription = null) },
                            onClick = { showDesktopContextMenu = false; viewModel.openApp(ApexAppId.PYTHON) }
                        )
                        DropdownMenuItem(
                            text = { Text("ApexStore") },
                            leadingIcon = { Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = NeonCrimson) },
                            onClick = { showDesktopContextMenu = false; viewModel.openApp(ApexAppId.APEX_STORE) }
                        )
                        DropdownMenuItem(
                            text = { Text("Personalize") },
                            leadingIcon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                            onClick = { showDesktopContextMenu = false; viewModel.openApp(ApexAppId.SETTINGS) }
                        )
                    }
                }

                // Floating / Maximizable Windows
                val sortedWindows = remember(uiState.openWindows) {
                    uiState.openWindows.sortedBy { it.zIndex }
                }

                sortedWindows.forEach { window ->
                    androidx.compose.animation.AnimatedVisibility(
                        visible = !window.isMinimized,
                        enter = fadeIn(tween(180)) + scaleIn(
                            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = springStiffness),
                            initialScale = 0.91f
                        ),
                        exit = fadeOut(tween(140)) + scaleOut(tween(140), targetScale = 0.89f),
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

                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.activeOverlay == OverlayPanel.START_MENU,
                    enter = fadeIn(tween(190)) + slideInVertically(spring(dampingRatio = 0.82f, stiffness = springStiffness)) { it / 3 } + scaleIn(tween(190), initialScale = 0.94f),
                    exit = fadeOut(tween(140)) + slideOutVertically(tween(140)) { it / 4 },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp).zIndex(950f)
                ) {
                    StartMenuOverlay(
                        installedApps = uiState.installedApps,
                        searchQuery = uiState.searchQuery,
                        files = uiState.allDiskFiles,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onOpenApp = viewModel::openApp,
                        onOpenFile = viewModel::openDiskFile,
                        onLock = viewModel::lockSystem,
                        onRestart = viewModel::restartSystem,
                        onShutDown = viewModel::shutDownSystem
                    )
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.activeOverlay == OverlayPanel.SEARCH,
                    enter = fadeIn(tween(190)) + slideInVertically(spring(dampingRatio = 0.84f, stiffness = springStiffness)) { it / 3 },
                    exit = fadeOut(tween(140)) + slideOutVertically(tween(140)) { it / 4 },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp).zIndex(950f)
                ) {
                    SearchOverlay(
                        installedApps = uiState.installedApps,
                        query = uiState.searchQuery,
                        files = uiState.allDiskFiles,
                        onQueryChange = viewModel::updateSearchQuery,
                        onOpenApp = viewModel::openApp,
                        onOpenFile = viewModel::openDiskFile
                    )
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.activeOverlay == OverlayPanel.QUICK_SETTINGS,
                    enter = fadeIn(tween(190)) + slideInVertically(spring(dampingRatio = 0.84f, stiffness = springStiffness)) { it / 3 },
                    exit = fadeOut(tween(140)) + slideOutVertically(tween(140)) { it / 4 },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 10.dp).zIndex(950f)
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

                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.activeOverlay == OverlayPanel.NOTIFICATIONS,
                    enter = fadeIn(tween(190)) + slideInVertically(spring(dampingRatio = 0.84f, stiffness = springStiffness)) { it / 3 },
                    exit = fadeOut(tween(140)) + slideOutVertically(tween(140)) { it / 4 },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 10.dp).zIndex(950f)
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

            WindowsNeonTaskbar(
                uiState = uiState,
                onStartClick = { viewModel.toggleOverlay(OverlayPanel.START_MENU) },
                onSearchClick = { viewModel.toggleOverlay(OverlayPanel.SEARCH) },
                onAppClick = viewModel::onTaskbarAppClick,
                onToggleTrackpad = viewModel::toggleTrackpad,
                onQuickSettingsClick = { viewModel.toggleOverlay(OverlayPanel.QUICK_SETTINGS) },
                onClockClick = { viewModel.toggleOverlay(OverlayPanel.NOTIFICATIONS) }
            )
        }

        if (uiState.quickSettings.nightLightEnabled) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0x28FF7A33)))
        }
        val dimAlpha = (1f - uiState.quickSettings.brightness).coerceIn(0f, 0.65f)
        if (dimAlpha > 0.01f) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = dimAlpha)))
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
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag("desktop_icon_${app.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        ApexAppIconBadge(appId = app, size = 46.dp, iconSize = 23.dp)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(palette.desktopIconLabelBg)
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = app.shortLabel,
                style = MaterialTheme.typography.labelSmall,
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
    val cornerRadius by animateDpAsState(targetValue = if (window.isMaximized) 16.dp else 20.dp, label = "window_corner")
    val shape = RoundedCornerShape(cornerRadius)

    val frameModifier = if (window.isMaximized) {
        Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp)
    } else {
        Modifier
            .offset { IntOffset(window.offsetX.roundToInt(), window.offsetY.roundToInt()) }
            .fillMaxWidth(if (isWideScreen) 0.64f else 0.90f)
            .height(if (isWideScreen) 520.dp else 460.dp)
    }

    Column(
        modifier = frameModifier
            .shadow(if (isFocused) 16.dp else 8.dp, shape, ambientColor = NeonCrimson, spotColor = NeonCrimson)
            .clip(shape)
            .background(palette.glassSurfaceStrong)
            .border(width = if (isFocused) 1.4.dp else 1.dp, brush = neonBorderBrush(isFocused), shape = shape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onFocus)
            .testTag("window_${window.appId.name.lowercase()}")
    ) {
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
                .padding(start = 10.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                ApexAppIconBadge(appId = window.appId, size = 26.dp, iconSize = 15.dp, highlighted = isFocused)
                Text(
                    text = window.title,
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMinimize, modifier = Modifier.size(38.dp).testTag("window_minimize_${window.appId.name.lowercase()}")) {
                    Icon(Icons.Rounded.Minimize, contentDescription = stringResource(R.string.window_minimize_desc), tint = palette.textPrimary, modifier = Modifier.size(17.dp))
                }
                IconButton(onClick = onToggleMaximize, modifier = Modifier.size(38.dp).testTag("window_maximize_${window.appId.name.lowercase()}")) {
                    Icon(if (window.isMaximized) Icons.Rounded.FilterNone else Icons.Rounded.CropSquare, contentDescription = stringResource(R.string.window_maximize_desc), tint = palette.textPrimary, modifier = Modifier.size(15.dp))
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(NeonCrimson.copy(alpha = 0.16f)).testTag("window_close_${window.appId.name.lowercase()}")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.window_close_desc), tint = NeonCrimsonBright, modifier = Modifier.size(17.dp))
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(NeonCrimsonBright.copy(alpha = 0.7f), NeonWhitePure.copy(alpha = 0.5f), Color.Transparent)))
        )

        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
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
        ApexAppId.THIS_PC -> PcFileExplorerApp(
            currentPath = uiState.currentFsPath,
            entries = uiState.currentDirEntries,
            usedBytes = uiState.usedStorageBytes,
            onNavigate = viewModel::navigateFs,
            onNavigateUp = viewModel::navigateFsUp,
            onOpenFile = viewModel::openDiskFile,
            onCreateFolder = viewModel::createFsFolder,
            onCreateFile = { name -> viewModel.createFsFile(name) },
            onDeleteEntry = viewModel::deleteFsEntry,
            onImportUri = viewModel::importDeviceFile,
            onExportFile = viewModel::exportDiskFile,
            resolveRealFile = viewModel.fs::getRealFile
        )
        ApexAppId.BROWSER -> RealBrowserApp(
            initialUrl = uiState.browserUrl,
            onUrlChanged = viewModel::navigateBrowser
        )
        ApexAppId.APEX_STORE -> ApexStoreApp(
            installedOptionalApps = uiState.installedOptionalApps,
            installingAppId = uiState.installingAppId,
            installProgress = uiState.installProgress,
            onInstallApp = viewModel::installStoreApp,
            onUninstallApp = viewModel::uninstallStoreApp,
            onOpenApp = viewModel::openApp
        )
        ApexAppId.PYTHON -> PythonIdeApp(
            pythonFiles = uiState.pythonFiles,
            activePath = uiState.activePythonPath,
            code = uiState.activePythonCode,
            output = uiState.pythonOutput,
            error = uiState.pythonError,
            elapsedMs = uiState.pythonElapsedMs,
            replHistory = uiState.pythonReplHistory,
            onSelectFile = viewModel::selectPythonFile,
            onCodeChange = viewModel::updatePythonCode,
            onRunCode = viewModel::saveAndRunPython,
            onNewScript = viewModel::createNewPythonScript,
            onRunRepl = viewModel::runPythonReplLine
        )
        ApexAppId.TERMINAL -> TerminalApp(
            entries = uiState.terminalEntries,
            onExecuteCommand = viewModel::executeTerminalCommand
        )
        ApexAppId.NOTEPAD -> NotepadApp(
            files = uiState.allDiskFiles,
            activePath = uiState.activeNotePath,
            activeContent = uiState.activeNoteContent,
            onSelectFile = viewModel::openDiskFile,
            onSaveContent = viewModel::saveNoteFile,
            onCreateNote = viewModel::createQuickNote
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
            onToggleWindowsCursor = viewModel::setWindowsCursorEnabled,
            onOpenApexModsYouTube = {
                viewModel.navigateBrowser("https://www.youtube.com/@ApexMods")
                viewModel.openApp(ApexAppId.BROWSER)
            },
            onRestartBoot = viewModel::restartSystem
        )
        ApexAppId.RECYCLE_BIN -> RecycleBinApp(
            deletedFiles = uiState.trashEntries,
            onRestoreFile = viewModel::restoreTrashEntry,
            onRestoreAll = viewModel::restoreAllTrash,
            onEmptyBin = viewModel::emptyTrash
        )
        ApexAppId.PAINT -> PaintApp()
        ApexAppId.TASK_MANAGER -> TaskManagerApp(
            telemetry = uiState.telemetry,
            openWindows = uiState.openWindows,
            onEndTask = viewModel::closeWindow
        )
        ApexAppId.SNAKE -> SnakeGameApp()
        ApexAppId.MUSIC -> SynthMusicApp(volume = uiState.quickSettings.soundVolume)
        ApexAppId.TICTACTOE -> TicTacToeApp()
        ApexAppId.CLOCK -> ClockApp(
            formattedTime = uiState.formattedTime,
            formattedDate = uiState.formattedDate
        )
    }
}

@Composable
private fun WindowsNeonTaskbar(
    uiState: ApexOsUiState,
    onStartClick: () -> Unit,
    onSearchClick: () -> Unit,
    onAppClick: (ApexAppId) -> Unit,
    onToggleTrackpad: () -> Unit,
    onQuickSettingsClick: () -> Unit,
    onClockClick: () -> Unit
) {
    val palette = LocalApexNeonPalette.current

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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.2.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, NeonCrimsonBright.copy(alpha = 0.85f), NeonWhitePure.copy(alpha = 0.9f), NeonCrimsonBright.copy(alpha = 0.85f), Color.Transparent)
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                val startOpen = uiState.activeOverlay == OverlayPanel.START_MENU
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (startOpen) NeonCrimson.copy(alpha = 0.24f) else Color.Transparent)
                        .border(if (startOpen) 1.dp else 0.dp, if (startOpen) NeonCrimsonBright else Color.Transparent, RoundedCornerShape(13.dp))
                        .clickable(onClick = onStartClick)
                        .testTag("taskbar_start_button"),
                    contentAlignment = Alignment.Center
                ) {
                    ApexOsEmblem(modifier = Modifier.size(26.dp), animated = startOpen)
                }

                val searchOpen = uiState.activeOverlay == OverlayPanel.SEARCH
                IconButton(
                    onClick = onSearchClick,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (searchOpen) NeonCrimson.copy(alpha = 0.22f) else Color.Transparent)
                        .testTag("taskbar_search_button")
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.taskbar_search_desc), tint = if (searchOpen) NeonCrimsonBright else palette.textPrimary, modifier = Modifier.size(20.dp))
                }

                taskbarApps.forEach { app ->
                    val openWindow = uiState.openWindows.firstOrNull { it.appId == app }
                    val isRunning = openWindow != null
                    val isFocused = openWindow != null && openWindow.id == uiState.activeWindowId && !openWindow.isMinimized
                    val indicatorWidth by animateDpAsState(
                        targetValue = when {
                            isFocused -> 18.dp
                            isRunning -> 7.dp
                            else -> 0.dp
                        },
                        label = "taskbar_pill_width"
                    )

                    Column(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isFocused) NeonCrimson.copy(alpha = 0.16f) else Color.Transparent)
                            .clickable { onAppClick(app) }
                            .padding(top = 4.dp, bottom = 3.dp)
                            .testTag("taskbar_app_${app.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        ApexAppIconBadge(appId = app, size = 30.dp, iconSize = 16.dp, highlighted = isFocused)
                        Box(
                            modifier = Modifier
                                .width(indicatorWidth)
                                .height(2.8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (isFocused) NeonCrimsonBright else palette.textSecondary)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Right Tray: Trackpad cursor toggle + Wi-Fi + Clock
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                if (uiState.settings.windowsCursorEnabled) {
                    IconButton(
                        onClick = onToggleTrackpad,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (uiState.trackpadVisible) NeonCrimson.copy(alpha = 0.24f) else Color.Transparent)
                            .testTag("taskbar_cursor_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mouse,
                            contentDescription = stringResource(R.string.taskbar_cursor_desc),
                            tint = if (uiState.trackpadVisible) NeonCrimsonBright else palette.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onQuickSettingsClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (uiState.activeOverlay == OverlayPanel.QUICK_SETTINGS) NeonCrimson.copy(alpha = 0.22f) else Color.Transparent)
                        .testTag("taskbar_quick_settings_button")
                ) {
                    Icon(
                        imageVector = if (uiState.quickSettings.wifiEnabled) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        contentDescription = stringResource(R.string.taskbar_quick_settings_desc),
                        tint = if (uiState.quickSettings.wifiEnabled) palette.textPrimary else palette.textSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (uiState.activeOverlay == OverlayPanel.NOTIFICATIONS) NeonCrimson.copy(alpha = 0.22f) else Color.Transparent)
                        .clickable(onClick = onClockClick)
                        .padding(horizontal = 6.dp)
                        .testTag("taskbar_clock_button"),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.End
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (uiState.notifications.isNotEmpty()) {
                            Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(NeonCrimsonBright))
                        }
                        Text(uiState.formattedTime.ifEmpty { "09:30" }, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                    }
                    Text(uiState.formattedShortDate.ifEmpty { "12/02/2026" }, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = palette.textSecondary)
                }
            }
        }
    }
}
