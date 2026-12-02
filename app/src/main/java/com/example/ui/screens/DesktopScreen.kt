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
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AlignHorizontalLeft
import androidx.compose.material.icons.automirrored.rounded.AlignHorizontalRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.VolumeOff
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
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.ApexAppId
import com.example.model.ApexWindowState
import com.example.model.OverlayPanel
import com.example.model.SystemTelemetry
import com.example.model.WindowSnapMode
import com.example.ui.apps.ApexStoreApp
import com.example.ui.apps.BlocksGameApp
import com.example.ui.apps.BoosterDiskApp
import com.example.ui.apps.BreakoutGameApp
import com.example.ui.apps.CalculatorApp
import com.example.ui.apps.CalendarApp
import com.example.ui.apps.ClockApp
import com.example.ui.apps.CodeStudioApp
import com.example.ui.apps.ConverterApp
import com.example.ui.apps.ExeRunnerApp
import com.example.ui.apps.FlappyNeonApp
import com.example.ui.apps.Game2048App
import com.example.ui.apps.MemoryMatchApp
import com.example.ui.apps.MinesweeperApp
import com.example.ui.apps.NotepadApp
import com.example.ui.apps.PaintApp
import com.example.ui.apps.PcFileExplorerApp
import com.example.ui.apps.PixelArtApp
import com.example.ui.apps.PongGameApp
import com.example.ui.apps.PythonIdeApp
import com.example.ui.apps.RealBrowserApp
import com.example.ui.apps.RecycleBinApp
import com.example.ui.apps.SettingsApp
import com.example.ui.apps.SnakeGameApp
import com.example.ui.apps.StickyNotesApp
import com.example.ui.apps.SynthMusicApp
import com.example.ui.apps.TaskManagerApp
import com.example.ui.apps.TerminalApp
import com.example.ui.apps.TicTacToeApp
import com.example.ui.apps.VaultToolApp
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
            refreshAlpha.animateTo(1f, tween(280))
        }
    }

    BackHandler(enabled = uiState.activeOverlay != OverlayPanel.NONE || uiState.activeWindowId != null) {
        when {
            uiState.activeOverlay != OverlayPanel.NONE -> viewModel.closeOverlays()
            uiState.activeWindowId != null -> viewModel.closeWindow(uiState.activeWindowId!!)
        }
    }

    val springStiffness = if (uiState.settings.fastAnimations) Spring.StiffnessHigh else Spring.StiffnessMediumLow
    val baseDensity = LocalDensity.current
    val uiScale = uiState.settings.uiScale.coerceIn(0.76f, 1.05f)
    val scaledDensity = remember(baseDensity, uiScale) {
        Density(density = baseDensity.density * uiScale, fontScale = baseDensity.fontScale * uiScale)
    }

    CompositionLocalProvider(LocalDensity provides scaledDensity) {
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
                val containerW = maxWidth
                val containerH = maxHeight
                val compact = uiState.settings.compactIcons
                val rowCount = if (compact) 5 else 4

                // Authentic PC Horizontal Desktop: Extra-compact icons stacked in vertical columns from the left!
                LazyHorizontalGrid(
                    rows = GridCells.Fixed(rowCount),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxHeight()
                        .fillMaxWidth(if (uiState.settings.showDesktopWidget) 0.76f else 1f)
                        .alpha(refreshAlpha.value)
                        .padding(start = 8.dp, top = 6.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 6.dp),
                    verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 4.dp),
                    contentPadding = PaddingValues(end = 10.dp)
                ) {
                    items(uiState.installedApps, key = { it.name }) { app ->
                        DesktopIconTile(
                            app = app,
                            compact = compact,
                            onClick = { viewModel.openApp(app) }
                        )
                    }
                }

                // Floating Right-Side Desktop Live HUD Widget (Windows 11 Rainmeter-style)
                if (uiState.settings.showDesktopWidget) {
                    DesktopNeonHudWidget(
                        formattedTime = uiState.formattedTime,
                        formattedDate = uiState.formattedDate,
                        telemetry = uiState.telemetry,
                        onOpenApp = viewModel::openApp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 10.dp, end = 12.dp)
                    )
                }

                // Desktop Context Menu (Long Press)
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

                // Floating / Snappable / Maximizable PC Windows
                val sortedWindows = remember(uiState.openWindows) {
                    uiState.openWindows.sortedBy { it.zIndex }
                }

                sortedWindows.forEach { window ->
                    androidx.compose.animation.AnimatedVisibility(
                        visible = !window.isMinimized,
                        enter = fadeIn(tween(170)) + scaleIn(
                            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = springStiffness),
                            initialScale = 0.90f
                        ),
                        exit = fadeOut(tween(130)) + scaleOut(tween(130), targetScale = 0.88f),
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(window.zIndex.toFloat())
                    ) {
                        val isFocused = uiState.activeWindowId == window.id
                        ApexWindowFrame(
                            window = window,
                            isFocused = isFocused,
                            containerWidth = containerW,
                            containerHeight = containerH,
                            onFocus = { viewModel.focusWindow(window.id) },
                            onMinimize = { viewModel.minimizeWindow(window.id) },
                            onToggleMaximize = { viewModel.toggleMaximizeWindow(window.id) },
                            onSnapLeft = { viewModel.setWindowSnap(window.id, WindowSnapMode.SNAP_LEFT) },
                            onSnapRight = { viewModel.setWindowSnap(window.id, WindowSnapMode.SNAP_RIGHT) },
                            onClose = { viewModel.closeWindow(window.id) },
                            onDrag = { dx, dy -> viewModel.dragWindow(window.id, dx, dy) },
                            onResize = { dWf, dHf -> viewModel.resizeWindow(window.id, dWf, dHf) }
                        ) {
                            WindowContentRouter(
                                appId = window.appId,
                                uiState = uiState,
                                viewModel = viewModel
                            )
                        }
                    }
                }

                // Dim scrim when an overlay panel is open
                if (uiState.activeOverlay != OverlayPanel.NONE) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(900f)
                            .background(Color(0x38000000))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { viewModel.closeOverlays() }
                            )
                    )
                }

                // Wide Landscape Start Menu
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.activeOverlay == OverlayPanel.START_MENU,
                    enter = fadeIn(tween(170)) + slideInVertically(spring(dampingRatio = 0.82f, stiffness = springStiffness)) { it / 3 } + scaleIn(tween(170), initialScale = 0.94f),
                    exit = fadeOut(tween(130)) + slideOutVertically(tween(130)) { it / 4 },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).zIndex(950f)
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

                // Task View (Alt+Tab Multitasking Overview)
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.activeOverlay == OverlayPanel.TASK_VIEW,
                    enter = fadeIn(tween(170)) + scaleIn(spring(dampingRatio = 0.84f, stiffness = springStiffness), initialScale = 0.92f),
                    exit = fadeOut(tween(130)) + scaleOut(tween(130), targetScale = 0.92f),
                    modifier = Modifier.align(Alignment.Center).zIndex(950f)
                ) {
                    TaskViewOverlay(
                        openWindows = uiState.openWindows,
                        activeWindowId = uiState.activeWindowId,
                        onFocusWindow = viewModel::focusWindow,
                        onCloseWindow = viewModel::closeWindow,
                        onMinimizeAll = {
                            uiState.openWindows.forEach { viewModel.minimizeWindow(it.id) }
                            viewModel.closeOverlays()
                        }
                    )
                }

                // Global Search
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.activeOverlay == OverlayPanel.SEARCH,
                    enter = fadeIn(tween(170)) + slideInVertically(spring(dampingRatio = 0.84f, stiffness = springStiffness)) { it / 3 },
                    exit = fadeOut(tween(130)) + slideOutVertically(tween(130)) { it / 4 },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).zIndex(950f)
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

                // Quick Settings
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.activeOverlay == OverlayPanel.QUICK_SETTINGS,
                    enter = fadeIn(tween(170)) + slideInVertically(spring(dampingRatio = 0.84f, stiffness = springStiffness)) { it / 3 },
                    exit = fadeOut(tween(130)) + slideOutVertically(tween(130)) { it / 4 },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 8.dp).zIndex(950f)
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

                // Notifications Center
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.activeOverlay == OverlayPanel.NOTIFICATIONS,
                    enter = fadeIn(tween(170)) + slideInVertically(spring(dampingRatio = 0.84f, stiffness = springStiffness)) { it / 3 },
                    exit = fadeOut(tween(130)) + slideOutVertically(tween(130)) { it / 4 },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 8.dp).zIndex(950f)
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

            // Ultra-Compact PC Taskbar with Pinned Icons + Open Window Tabs
            WindowsNeonTaskbar(
                uiState = uiState,
                onStartClick = { viewModel.toggleOverlay(OverlayPanel.START_MENU) },
                onSearchClick = { viewModel.toggleOverlay(OverlayPanel.SEARCH) },
                onTaskViewClick = { viewModel.toggleOverlay(OverlayPanel.TASK_VIEW) },
                onAppClick = viewModel::onTaskbarAppClick,
                onFocusWindow = viewModel::focusWindow,
                onCloseWindow = viewModel::closeWindow,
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
}

@Composable
private fun DesktopIconTile(
    app: ApexAppId,
    compact: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalApexNeonPalette.current
    val badgeSize = if (compact) 28.dp else 36.dp
    val iconSize = if (compact) 14.dp else 18.dp
    val tileW = if (compact) 56.dp else 66.dp

    Column(
        modifier = Modifier
            .width(tileW)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp, horizontal = 2.dp)
            .testTag("desktop_icon_${app.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        ApexAppIconBadge(appId = app, size = badgeSize, iconSize = iconSize)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(palette.desktopIconLabelBg)
                .padding(horizontal = 3.dp, vertical = 1.dp)
        ) {
            Text(
                text = app.shortLabel,
                style = MaterialTheme.typography.labelSmall,
                fontSize = if (compact) 8.5.sp else 10.sp,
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
private fun DesktopNeonHudWidget(
    formattedTime: String,
    formattedDate: String,
    telemetry: SystemTelemetry,
    onOpenApp: (ApexAppId) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalApexNeonPalette.current
    Column(
        modifier = modifier
            .width(156.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.glassSurface.copy(alpha = 0.78f))
            .border(1.dp, neonBorderBrush(true), RoundedCornerShape(14.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Column {
            Text(
                text = formattedTime.ifEmpty { "09:30" },
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = palette.textPrimary
            )
            Text(
                text = formattedDate.ifEmpty { "ApexOS • ApexMods" },
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = NeonCrimsonBright,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Mini CPU & RAM Radial Arcs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            HudRadialGauge("CPU", telemetry.cpuUsage)
            HudRadialGauge("RAM", telemetry.ramUsagePercent)
            HudRadialGauge("GPU", telemetry.gpuUsage)
        }

        // Quick PC Dock Shortcuts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            WidgetQuickChip(Icons.Rounded.Language, "Web") { onOpenApp(ApexAppId.BROWSER) }
            WidgetQuickChip(Icons.Rounded.Code, "Py") { onOpenApp(ApexAppId.PYTHON) }
            WidgetQuickChip(Icons.Rounded.ShoppingBag, "Store") { onOpenApp(ApexAppId.APEX_STORE) }
        }
    }
}

@Composable
private fun HudRadialGauge(label: String, percent: Int) {
    val palette = LocalApexNeonPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = palette.neonWhiteBorder.copy(alpha = 0.22f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
                drawArc(
                    color = NeonCrimsonBright,
                    startAngle = -90f,
                    sweepAngle = (percent.coerceIn(0, 100) / 100f) * 360f,
                    useCenter = false,
                    style = stroke
                )
            }
            Text(
                text = "$percent",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                color = palette.textPrimary
            )
        }
        Text(label, fontSize = 7.5.sp, color = palette.textSecondary)
    }
}

@Composable
private fun WidgetQuickChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val palette = LocalApexNeonPalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(palette.cardSurface.copy(alpha = 0.85f))
            .border(0.8.dp, NeonCrimsonBright.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, contentDescription = label, tint = NeonCrimsonBright, modifier = Modifier.size(12.dp))
        Text(label, fontSize = 9.5.sp, color = palette.textPrimary)
    }
}

@Composable
private fun ApexWindowFrame(
    window: ApexWindowState,
    isFocused: Boolean,
    containerWidth: Dp,
    containerHeight: Dp,
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onSnapLeft: () -> Unit,
    onSnapRight: () -> Unit,
    onClose: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onResize: (Float, Float) -> Unit,
    content: @Composable () -> Unit
) {
    val palette = LocalApexNeonPalette.current
    val density = LocalDensity.current
    val containerWpx = with(density) { containerWidth.toPx().coerceAtLeast(320f) }
    val containerHpx = with(density) { containerHeight.toPx().coerceAtLeast(220f) }

    val cornerRadius by animateDpAsState(
        targetValue = if (window.snapMode == WindowSnapMode.MAXIMIZED) 8.dp else 12.dp,
        label = "window_corner"
    )
    val shape = RoundedCornerShape(cornerRadius)

    val frameModifier = when (window.snapMode) {
        WindowSnapMode.MAXIMIZED -> Modifier
            .fillMaxSize()
            .padding(horizontal = 2.dp, vertical = 2.dp)
        WindowSnapMode.SNAP_LEFT -> Modifier
            .width(containerWidth * 0.5f)
            .fillMaxHeight()
            .padding(start = 2.dp, top = 2.dp, bottom = 2.dp, end = 1.dp)
        WindowSnapMode.SNAP_RIGHT -> Modifier
            .offset(x = containerWidth * 0.5f)
            .width(containerWidth * 0.5f)
            .fillMaxHeight()
            .padding(start = 1.dp, top = 2.dp, bottom = 2.dp, end = 2.dp)
        WindowSnapMode.FLOATING -> Modifier
            .offset { IntOffset(window.offsetX.roundToInt(), window.offsetY.roundToInt()) }
            .width((containerWidth * window.widthFraction).coerceIn(280.dp, (containerWidth - 10.dp).coerceAtLeast(280.dp)))
            .height((containerHeight * window.heightFraction).coerceIn(180.dp, (containerHeight - 6.dp).coerceAtLeast(180.dp)))
    }

    Column(
        modifier = frameModifier
            .shadow(if (isFocused) 12.dp else 5.dp, shape, ambientColor = NeonCrimson, spotColor = NeonCrimson)
            .clip(shape)
            .background(palette.glassSurfaceStrong)
            .border(width = if (isFocused) 1.2.dp else 0.85.dp, brush = neonBorderBrush(isFocused), shape = shape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onFocus)
            .testTag("window_${window.appId.name.lowercase()}")
    ) {
        // Ultra-Compact 26dp PC Title Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .background(palette.windowHeader)
                .pointerInput(window.id, window.snapMode) {
                    detectDragGestures { change, dragAmount ->
                        if (window.snapMode == WindowSnapMode.FLOATING) {
                            change.consume()
                            onDrag(dragAmount.x, dragAmount.y)
                        }
                    }
                }
                .padding(start = 7.dp, end = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f)
            ) {
                ApexAppIconBadge(appId = window.appId, size = 17.dp, iconSize = 10.dp, highlighted = isFocused)
                Text(
                    text = window.title,
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                IconButton(onClick = onSnapLeft, modifier = Modifier.size(24.dp)) {
                    Icon(
                        Icons.AutoMirrored.Rounded.AlignHorizontalLeft,
                        contentDescription = "Snap Left",
                        tint = if (window.snapMode == WindowSnapMode.SNAP_LEFT) NeonCrimsonBright else palette.textSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                }
                IconButton(onClick = onSnapRight, modifier = Modifier.size(24.dp)) {
                    Icon(
                        Icons.AutoMirrored.Rounded.AlignHorizontalRight,
                        contentDescription = "Snap Right",
                        tint = if (window.snapMode == WindowSnapMode.SNAP_RIGHT) NeonCrimsonBright else palette.textSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                }
                IconButton(
                    onClick = onMinimize,
                    modifier = Modifier.size(24.dp).testTag("window_minimize_${window.appId.name.lowercase()}")
                ) {
                    Icon(Icons.Rounded.Minimize, contentDescription = stringResource(R.string.window_minimize_desc), tint = palette.textPrimary, modifier = Modifier.size(13.dp))
                }
                IconButton(
                    onClick = onToggleMaximize,
                    modifier = Modifier.size(24.dp).testTag("window_maximize_${window.appId.name.lowercase()}")
                ) {
                    Icon(
                        if (window.isMaximized) Icons.Rounded.FilterNone else Icons.Rounded.CropSquare,
                        contentDescription = stringResource(R.string.window_maximize_desc),
                        tint = palette.textPrimary,
                        modifier = Modifier.size(11.dp)
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(24.dp).clip(CircleShape).background(NeonCrimson.copy(alpha = 0.18f)).testTag("window_close_${window.appId.name.lowercase()}")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.window_close_desc), tint = NeonCrimsonBright, modifier = Modifier.size(13.dp))
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(NeonCrimsonBright.copy(alpha = 0.7f), NeonWhitePure.copy(alpha = 0.45f), Color.Transparent)))
        )

        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            content()

            // Corner drag-to-resize grip for floating windows
            if (window.snapMode == WindowSnapMode.FLOATING) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .pointerInput(window.id, containerWpx, containerHpx) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                onResize(dragAmount.x / containerWpx, dragAmount.y / containerHpx)
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                        val w = size.width
                        val h = size.height
                        drawLine(NeonCrimsonBright.copy(alpha = 0.7f), Offset(w * 0.35f, h), Offset(w, h * 0.35f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
                        drawLine(NeonWhitePure.copy(alpha = 0.65f), Offset(w * 0.68f, h), Offset(w, h * 0.68f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
                    }
                }
            }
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
            onRenameEntry = viewModel::renameFsEntry,
            onCopyEntry = viewModel::copyFsEntry,
            onBuildExeFromPy = viewModel::buildExeFromPython,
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
        ApexAppId.EXE_RUNNER -> ExeRunnerApp(
            exeRelativePath = uiState.activeExePath,
            readExeBytes = { viewModel.fs.readFileBytes(it) },
            getExeSize = { viewModel.fs.getRealFile(it)?.length() ?: 0L },
            runPythonCode = viewModel::runEmbeddedPythonForExe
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
            soundVolume = uiState.quickSettings.soundVolume,
            onSetLightMode = viewModel::setLightNeonMode,
            onSelectWallpaper = viewModel::setWallpaperPreset,
            onGlowIntensityChange = viewModel::setGlowIntensity,
            onToggleNeonMotion = viewModel::toggleNeonMotion,
            onToggleFastAnimations = viewModel::setFastAnimations,
            onToggleWindowsCursor = viewModel::setWindowsCursorEnabled,
            onSelectCursorColor = viewModel::setCursorColorPreset,
            onCursorScaleChange = viewModel::setCursorScale,
            onCursorOffsetChange = viewModel::setCursorOffsetDp,
            onToggleCursorTrail = viewModel::setCursorTrailEnabled,
            onToggleSoundEffects = viewModel::setSoundEffectsEnabled,
            onVolumeChange = viewModel::setSoundVolume,
            onPreviewStartupSound = viewModel::previewStartupSound,
            onToggleDesktopWidget = viewModel::setShowDesktopWidget,
            onToggleCompactIcons = viewModel::setCompactIcons,
            onUiScaleChange = viewModel::setUiScale,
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
        ApexAppId.GAME_2048 -> Game2048App()
        ApexAppId.MINESWEEPER -> MinesweeperApp()
        ApexAppId.FLAPPY -> FlappyNeonApp()
        ApexAppId.MEMORY -> MemoryMatchApp()
        ApexAppId.BLOCKS -> BlocksGameApp()
        ApexAppId.BREAKOUT -> BreakoutGameApp()
        ApexAppId.PONG -> PongGameApp()
        ApexAppId.MUSIC -> SynthMusicApp(volume = uiState.quickSettings.soundVolume)
        ApexAppId.TICTACTOE -> TicTacToeApp()
        ApexAppId.CLOCK -> ClockApp(
            formattedTime = uiState.formattedTime,
            formattedDate = uiState.formattedDate
        )
        ApexAppId.CALENDAR -> CalendarApp()
        ApexAppId.CONVERTER -> ConverterApp()
        ApexAppId.STICKY_NOTES -> StickyNotesApp()
        ApexAppId.VAULT -> VaultToolApp()
        ApexAppId.CODE_STUDIO -> CodeStudioApp()
        ApexAppId.BOOSTER -> BoosterDiskApp(
            usedBytes = uiState.usedStorageBytes,
            trashCount = uiState.trashEntries.size,
            folderBreakdown = remember(uiState.allDiskFiles, uiState.usedStorageBytes) {
                viewModel.fs.getFolderBreakdown()
            },
            onEmptyTrash = viewModel::emptyTrash,
            onRefresh = { viewModel.refreshFileSystem() }
        )
        ApexAppId.PIXEL_ART -> PixelArtApp(
            onSavePngToDisk = { fileName, pngBytes ->
                viewModel.fs.writeFileBytes("Pictures/$fileName", pngBytes)
                viewModel.refreshFileSystem()
                viewModel.pushNotification("Pixel Studio", "Saved Pictures/$fileName", ApexAppId.THIS_PC)
            }
        )
    }
}

@Composable
private fun WindowsNeonTaskbar(
    uiState: ApexOsUiState,
    onStartClick: () -> Unit,
    onSearchClick: () -> Unit,
    onTaskViewClick: () -> Unit,
    onAppClick: (ApexAppId) -> Unit,
    onFocusWindow: (String) -> Unit,
    onCloseWindow: (String) -> Unit,
    onToggleTrackpad: () -> Unit,
    onQuickSettingsClick: () -> Unit,
    onClockClick: () -> Unit
) {
    val palette = LocalApexNeonPalette.current
    val pinnedApps = remember { ApexAppId.entries.filter { it.pinnedToTaskbar } }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.taskbarSurface)
            .navigationBarsPadding()
    ) {
        // Razor white-crimson top highlight
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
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
                .height(34.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Left: Start + Search + TaskView + Compact Pinned Launchers
            val startOpen = uiState.activeOverlay == OverlayPanel.START_MENU
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (startOpen) NeonCrimson.copy(alpha = 0.24f) else Color.Transparent)
                    .border(if (startOpen) 1.dp else 0.dp, if (startOpen) NeonCrimsonBright else Color.Transparent, RoundedCornerShape(7.dp))
                    .clickable(onClick = onStartClick)
                    .testTag("taskbar_start_button"),
                contentAlignment = Alignment.Center
            ) {
                ApexOsEmblem(modifier = Modifier.size(17.dp), animated = startOpen)
            }

            val searchOpen = uiState.activeOverlay == OverlayPanel.SEARCH
            IconButton(
                onClick = onSearchClick,
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (searchOpen) NeonCrimson.copy(alpha = 0.22f) else Color.Transparent)
                    .testTag("taskbar_search_button")
            ) {
                Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.taskbar_search_desc), tint = if (searchOpen) NeonCrimsonBright else palette.textPrimary, modifier = Modifier.size(14.dp))
            }

            val taskViewOpen = uiState.activeOverlay == OverlayPanel.TASK_VIEW
            IconButton(
                onClick = onTaskViewClick,
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (taskViewOpen) NeonCrimson.copy(alpha = 0.22f) else Color.Transparent)
                    .testTag("taskbar_taskview_button")
            ) {
                Icon(Icons.Rounded.ViewCarousel, contentDescription = "Task View", tint = if (taskViewOpen) NeonCrimsonBright else palette.textPrimary, modifier = Modifier.size(14.dp))
            }

            // Compact pinned quick-launch strip
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                pinnedApps.forEach { app ->
                    val openWindow = uiState.openWindows.firstOrNull { it.appId == app }
                    val isFocused = openWindow != null && openWindow.id == uiState.activeWindowId && !openWindow.isMinimized
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (isFocused) NeonCrimson.copy(alpha = 0.2f) else Color.Transparent)
                            .clickable { onAppClick(app) }
                            .testTag("taskbar_app_${app.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        ApexAppIconBadge(appId = app, size = 20.dp, iconSize = 11.dp, highlighted = isFocused)
                    }
                }
            }

            // Divider between pinned apps and Open Window Tabs
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(18.dp)
                    .background(palette.neonWhiteBorder.copy(alpha = 0.28f))
            )

            // Center: Scrollable Open Window Tabs (PC-style tabs showing ALL open apps clearly!)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (uiState.openWindows.isEmpty()) {
                    Text(
                        text = "ApexOS • ApexMods",
                        fontFamily = OrbitronFontFamily,
                        fontSize = 9.sp,
                        color = palette.textSecondary.copy(alpha = 0.75f),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                } else {
                    uiState.openWindows.forEach { win ->
                        val isFocused = win.id == uiState.activeWindowId && !win.isMinimized
                        val pillWidth by animateDpAsState(if (isFocused) 18.dp else 8.dp, label = "tab_pill")
                        Column(
                            modifier = Modifier
                                .height(26.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(
                                    if (isFocused) NeonCrimson.copy(alpha = 0.22f)
                                    else palette.cardSurface.copy(alpha = 0.72f)
                                )
                                .border(
                                    0.8.dp,
                                    if (isFocused) NeonCrimsonBright else palette.neonWhiteBorder.copy(alpha = 0.28f),
                                    RoundedCornerShape(7.dp)
                                )
                                .clickable {
                                    if (isFocused) onAppClick(win.appId) else onFocusWindow(win.id)
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                ApexAppIconBadge(appId = win.appId, size = 15.dp, iconSize = 9.dp, highlighted = isFocused)
                                Text(
                                    text = win.title,
                                    fontSize = 9.5.sp,
                                    fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium,
                                    color = if (win.isMinimized) palette.textSecondary else palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(62.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .clickable { onCloseWindow(win.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Close ${win.title}",
                                        tint = if (isFocused) NeonCrimsonBright else palette.textSecondary,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .width(pillWidth)
                                    .height(1.8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (isFocused) NeonCrimsonBright else palette.textSecondary.copy(alpha = 0.6f))
                            )
                        }
                    }
                }
            }

            // Right System Tray: Trackpad + Sound + Wi-Fi + Compact Clock
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                if (uiState.settings.windowsCursorEnabled) {
                    IconButton(
                        onClick = onToggleTrackpad,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (uiState.trackpadVisible) NeonCrimson.copy(alpha = 0.24f) else Color.Transparent)
                            .testTag("taskbar_cursor_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mouse,
                            contentDescription = stringResource(R.string.taskbar_cursor_desc),
                            tint = if (uiState.trackpadVisible) NeonCrimsonBright else palette.textPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .height(26.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (uiState.activeOverlay == OverlayPanel.QUICK_SETTINGS) NeonCrimson.copy(alpha = 0.22f) else Color.Transparent)
                        .clickable(onClick = onQuickSettingsClick)
                        .padding(horizontal = 5.dp)
                        .testTag("taskbar_quick_settings_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (uiState.quickSettings.wifiEnabled) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        contentDescription = stringResource(R.string.taskbar_quick_settings_desc),
                        tint = if (uiState.quickSettings.wifiEnabled) palette.textPrimary else palette.textSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Icon(
                        imageVector = if (uiState.settings.soundEffectsEnabled && uiState.quickSettings.soundVolume > 0.02f) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = "Audio",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .height(28.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (uiState.activeOverlay == OverlayPanel.NOTIFICATIONS) NeonCrimson.copy(alpha = 0.22f) else Color.Transparent)
                        .clickable(onClick = onClockClick)
                        .padding(horizontal = 5.dp)
                        .testTag("taskbar_clock_button"),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.End
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        if (uiState.notifications.isNotEmpty()) {
                            Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(NeonCrimsonBright))
                        }
                        Text(uiState.formattedTime.ifEmpty { "09:30" }, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                    }
                    Text(uiState.formattedShortDate.ifEmpty { "12/02/2026" }, fontSize = 7.5.sp, color = palette.textSecondary)
                }
            }
        }
    }
}
