package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ApexPreferencesRepository
import com.example.model.ApexAppId
import com.example.model.ApexSettingsState
import com.example.model.ApexWindowState
import com.example.model.NotificationItem
import com.example.model.OsLifecycleStage
import com.example.model.OverlayPanel
import com.example.model.QuickSettingsState
import com.example.model.SystemTelemetry
import com.example.model.TerminalEntry
import com.example.model.VirtualFile
import com.example.model.WallpaperPreset
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class ApexOsUiState(
    val lifecycleStage: OsLifecycleStage = OsLifecycleStage.BOOTING,
    val settings: ApexSettingsState = ApexSettingsState(),
    val quickSettings: QuickSettingsState = QuickSettingsState(),
    val openWindows: List<ApexWindowState> = emptyList(),
    val activeOverlay: OverlayPanel = OverlayPanel.NONE,
    val searchQuery: String = "",
    val files: List<VirtualFile> = defaultVirtualFiles(),
    val activeNoteFileId: String = "file_welcome",
    val terminalEntries: List<TerminalEntry> = defaultTerminalEntries(),
    val notifications: List<NotificationItem> = defaultNotifications(),
    val telemetry: SystemTelemetry = SystemTelemetry(),
    val formattedTime: String = "",
    val formattedDate: String = "",
    val formattedShortDate: String = "",
    val browserUrl: String = "apex://home",
    val isSubscribedToApexMods: Boolean = false,
    val desktopRefreshPulse: Int = 0
) {
    val activeWindowId: String?
        get() = openWindows.filter { !it.isMinimized }.maxByOrNull { it.zIndex }?.id

    val activeFiles: List<VirtualFile>
        get() = files.filter { !it.isDeleted }

    val deletedFiles: List<VirtualFile>
        get() = files.filter { it.isDeleted }
}

private fun defaultVirtualFiles(): List<VirtualFile> = listOf(
    VirtualFile(
        id = "file_welcome",
        name = "Welcome_ApexOS.txt",
        folder = "Desktop",
        sizeLabel = "2.4 KB",
        modifiedDate = "Today",
        content = """
            ==========================================
              APEXOS 11 PRO • WHITE & RED NEON EDITION
              Created by ApexMods (YouTube)
            ==========================================

            Welcome to ApexOS!

            Explore the Windows 11 Neon Experience:
            • Open Start Menu from the centered glowing Apex emblem.
            • Drag, minimize, maximize, or close multiple floating apps.
            • Run real shell commands inside ApexTerm (try 'neofetch' or 'author').
            • Customize Light Arctic White or Obsidian Neon themes in Settings.
            • Watch live CPU & GPU neon waveforms inside Task Manager.
            • Sketch with glowing crimson & white brushes inside Neon Studio.

            Subscribe to ApexMods on YouTube for more custom OS concepts!
        """.trimIndent()
    ),
    VirtualFile(
        id = "file_changelog",
        name = "ApexMods_Changelog.txt",
        folder = "Documents",
        sizeLabel = "1.8 KB",
        modifiedDate = "Today",
        content = """
            ApexOS Build 26100.APEX-NEON
            Author: ApexMods (YouTube Creator)

            [v11.4 Neon Release Highlights]
            + White & Crimson Laser Neon Fluent UI Engine
            + Dynamic Animated Bloom Wallpapers (Obsidian & Arctic White)
            + Spring-Physics Start Menu, Quick Settings & Window Manager
            + Built-in ApexTerm, Apex Notes, Calculator, Task Manager, ApexEdge & Neon Studio
            + Zero-latency Lock Screen & Cinematic Boot Sequence
        """.trimIndent()
    ),
    VirtualFile(
        id = "file_specs",
        name = "Neon_Kernel_Specs.sys",
        folder = "ApexMods",
        sizeLabel = "4.1 KB",
        modifiedDate = "Yesterday",
        content = """
            KERNEL: ApexNT 11.4.26100-neon
            AUTHOR: ApexMods YouTube Official
            COMPOSITOR: Fluent Acrylic Neon DX12
            THEME ENGINE: Dual-Polarity White/Red Laser
            FRAME PACING: 120Hz Adaptive Spring Motion
            SECURITY: ApexGuard Sandbox Active
        """.trimIndent()
    ),
    VirtualFile(
        id = "file_yt",
        name = "ApexMods_YouTube.url",
        folder = "ApexMods",
        sizeLabel = "512 B",
        modifiedDate = "Today",
        content = """
            [InternetShortcut]
            Channel=ApexMods
            Platform=YouTube
            URL=https://youtube.com/@ApexMods
            Focus=Custom OS Concepts, Windows 11 Mods, Neon UI Themes
        """.trimIndent()
    ),
    VirtualFile(
        id = "file_old_theme",
        name = "Legacy_Blue_Theme.bak",
        folder = "Documents",
        sizeLabel = "860 B",
        modifiedDate = "3 days ago",
        content = "Archived standard blue theme replaced by ApexOS White & Red Neon Edition.",
        isDeleted = true
    )
)

private fun defaultTerminalEntries(): List<TerminalEntry> = listOf(
    TerminalEntry(1L, "ApexOS Terminal [Version 11.4.26100-NEON]", isAccent = true),
    TerminalEntry(2L, "(c) ApexMods Studio. Official YouTube Creator Build."),
    TerminalEntry(3L, "Type 'help' to list commands, or try 'neofetch', 'author', 'theme light'."),
    TerminalEntry(4L, "")
)

private fun defaultNotifications(): List<NotificationItem> = listOf(
    NotificationItem(
        id = "notif_welcome",
        title = "Welcome to ApexOS 11",
        body = "White & Red Neon Edition crafted by ApexMods is ready.",
        timestamp = "Just now",
        appId = ApexAppId.SETTINGS
    ),
    NotificationItem(
        id = "notif_creator",
        title = "ApexMods YouTube",
        body = "Open ApexEdge Browser to preview the ApexMods Creator Hub.",
        timestamp = "1m ago",
        appId = ApexAppId.BROWSER
    ),
    NotificationItem(
        id = "notif_perf",
        title = "Neon Compositor Active",
        body = "120 FPS fluid animation engine running smoothly.",
        timestamp = "2m ago",
        appId = ApexAppId.TASK_MANAGER
    )
)

class ApexOsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = ApexPreferencesRepository(application.applicationContext)
    private val _uiState = MutableStateFlow(ApexOsUiState())
    val uiState: StateFlow<ApexOsUiState> = _uiState.asStateFlow()

    private var zCounter = 10
    private var terminalCounter = 100L

    init {
        observePreferences()
        startClockTicker()
        startTelemetryTicker()
        startBootSequence()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            prefsRepo.settingsFlow.collect { saved ->
                _uiState.update { it.copy(settings = saved) }
            }
        }
        viewModelScope.launch {
            prefsRepo.neonMotionFlow.collect { motion ->
                _uiState.update { it.copy(quickSettings = it.quickSettings.copy(neonMotionEnabled = motion)) }
            }
        }
        viewModelScope.launch {
            prefsRepo.volumeFlow.collect { vol ->
                _uiState.update { it.copy(quickSettings = it.quickSettings.copy(soundVolume = vol)) }
            }
        }
        viewModelScope.launch {
            prefsRepo.brightnessFlow.collect { bright ->
                _uiState.update { it.copy(quickSettings = it.quickSettings.copy(brightness = bright)) }
            }
        }
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            val timeFormat = SimpleDateFormat("HH:mm", Locale.US)
            val dateFormat = SimpleDateFormat("EEEE, MMMM d", Locale.US)
            val shortDateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.US)
            while (true) {
                val now = Date()
                val newTime = timeFormat.format(now)
                val newDate = dateFormat.format(now)
                val newShort = shortDateFormat.format(now)
                _uiState.update { state ->
                    if (state.formattedTime == newTime && state.formattedDate == newDate && state.formattedShortDate == newShort) {
                        state
                    } else {
                        state.copy(
                            formattedTime = newTime,
                            formattedDate = newDate,
                            formattedShortDate = newShort
                        )
                    }
                }
                delay(1000L)
            }
        }
    }

    private fun startTelemetryTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1200L)
                val current = _uiState.value
                val shouldTick = current.lifecycleStage == OsLifecycleStage.DESKTOP &&
                    current.openWindows.any { !it.isMinimized && (it.appId == ApexAppId.TASK_MANAGER || it.appId == ApexAppId.TERMINAL) }
                if (!shouldTick) continue

                _uiState.update { state ->
                    val openCount = state.openWindows.count { !it.isMinimized }
                    val targetCpu = (14 + openCount * 9 + Random.nextInt(-5, 9)).coerceIn(8, 94)
                    val targetGpu = (18 + (if (state.quickSettings.neonMotionEnabled) 14 else 4) + openCount * 6 + Random.nextInt(-6, 8)).coerceIn(9, 96)
                    val targetRam = (32 + openCount * 7 + Random.nextInt(-2, 3)).coerceIn(24, 89)
                    val targetFps = if (state.settings.fastAnimations) 120 else (116 + Random.nextInt(0, 5))

                    val newCpuHist = (state.telemetry.cpuHistory.drop(1) + (targetCpu / 100f))
                    val newGpuHist = (state.telemetry.gpuHistory.drop(1) + (targetGpu / 100f))

                    state.copy(
                        telemetry = SystemTelemetry(
                            cpuUsage = targetCpu,
                            ramUsagePercent = targetRam,
                            gpuUsage = targetGpu,
                            fps = targetFps,
                            cpuHistory = newCpuHist,
                            gpuHistory = newGpuHist
                        )
                    )
                }
            }
        }
    }

    fun startBootSequence() {
        _uiState.update {
            it.copy(
                lifecycleStage = OsLifecycleStage.BOOTING,
                activeOverlay = OverlayPanel.NONE
            )
        }
        viewModelScope.launch {
            delay(3100L)
            _uiState.update { state ->
                if (state.lifecycleStage == OsLifecycleStage.BOOTING) {
                    state.copy(lifecycleStage = OsLifecycleStage.LOCKED)
                } else state
            }
        }
    }

    fun skipBootToLock() {
        _uiState.update { it.copy(lifecycleStage = OsLifecycleStage.LOCKED) }
    }

    fun signInToDesktop() {
        _uiState.update {
            it.copy(
                lifecycleStage = OsLifecycleStage.DESKTOP,
                activeOverlay = OverlayPanel.NONE
            )
        }
    }

    fun lockSystem() {
        _uiState.update {
            it.copy(
                lifecycleStage = OsLifecycleStage.LOCKED,
                activeOverlay = OverlayPanel.NONE
            )
        }
    }

    fun restartSystem() {
        _uiState.update {
            it.copy(
                activeOverlay = OverlayPanel.NONE,
                openWindows = emptyList()
            )
        }
        startBootSequence()
    }

    fun shutDownSystem() {
        _uiState.update {
            it.copy(
                lifecycleStage = OsLifecycleStage.SHUTTING_DOWN,
                activeOverlay = OverlayPanel.NONE,
                openWindows = emptyList()
            )
        }
        viewModelScope.launch {
            delay(1900L)
            _uiState.update { state ->
                if (state.lifecycleStage == OsLifecycleStage.SHUTTING_DOWN) {
                    state.copy(lifecycleStage = OsLifecycleStage.POWERED_OFF)
                } else state
            }
        }
    }

    fun openApp(appId: ApexAppId) {
        _uiState.update { state ->
            val existing = state.openWindows.firstOrNull { it.appId == appId }
            val nextZ = ++zCounter
            val updatedWindows = if (existing != null) {
                state.openWindows.map {
                    if (it.id == existing.id) {
                        it.copy(isMinimized = false, zIndex = nextZ)
                    } else it
                }
            } else {
                val stagger = (state.openWindows.size % 4) * 14f
                state.openWindows + ApexWindowState(
                    id = "win_${appId.name}_${System.currentTimeMillis()}",
                    appId = appId,
                    title = appId.title,
                    isMinimized = false,
                    isMaximized = true,
                    zIndex = nextZ,
                    offsetX = 12f + stagger,
                    offsetY = 18f + stagger
                )
            }
            state.copy(
                openWindows = updatedWindows,
                activeOverlay = OverlayPanel.NONE
            )
        }
    }

    fun onTaskbarAppClick(appId: ApexAppId) {
        val state = _uiState.value
        val existing = state.openWindows.firstOrNull { it.appId == appId }
        if (existing == null) {
            openApp(appId)
        } else if (!existing.isMinimized && state.activeWindowId == existing.id) {
            minimizeWindow(existing.id)
        } else {
            focusWindow(existing.id)
        }
    }

    fun focusWindow(windowId: String) {
        val nextZ = ++zCounter
        _uiState.update { state ->
            state.copy(
                openWindows = state.openWindows.map {
                    if (it.id == windowId) it.copy(isMinimized = false, zIndex = nextZ) else it
                },
                activeOverlay = OverlayPanel.NONE
            )
        }
    }

    fun minimizeWindow(windowId: String) {
        _uiState.update { state ->
            state.copy(
                openWindows = state.openWindows.map {
                    if (it.id == windowId) it.copy(isMinimized = true) else it
                }
            )
        }
    }

    fun toggleMaximizeWindow(windowId: String) {
        val nextZ = ++zCounter
        _uiState.update { state ->
            state.copy(
                openWindows = state.openWindows.map {
                    if (it.id == windowId) {
                        it.copy(isMaximized = !it.isMaximized, zIndex = nextZ)
                    } else it
                }
            )
        }
    }

    fun closeWindow(windowId: String) {
        _uiState.update { state ->
            state.copy(openWindows = state.openWindows.filterNot { it.id == windowId })
        }
    }

    fun dragWindow(windowId: String, deltaX: Float, deltaY: Float) {
        _uiState.update { state ->
            state.copy(
                openWindows = state.openWindows.map {
                    if (it.id == windowId && !it.isMaximized) {
                        it.copy(
                            offsetX = (it.offsetX + deltaX).coerceIn(-80f, 320f),
                            offsetY = (it.offsetY + deltaY).coerceIn(0f, 440f)
                        )
                    } else it
                }
            )
        }
    }

    fun toggleOverlay(panel: OverlayPanel) {
        _uiState.update { state ->
            val next = if (state.activeOverlay == panel) OverlayPanel.NONE else panel
            state.copy(activeOverlay = next)
        }
    }

    fun closeOverlays() {
        _uiState.update { it.copy(activeOverlay = OverlayPanel.NONE) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun triggerDesktopRefresh() {
        _uiState.update { it.copy(desktopRefreshPulse = it.desktopRefreshPulse + 1) }
    }

    // Settings Actions
    fun setLightNeonMode(enabled: Boolean) {
        _uiState.update { state ->
            val autoPreset = if (enabled && state.settings.wallpaperPreset == WallpaperPreset.OBSIDIAN_BLOOM) {
                WallpaperPreset.ARCTIC_WHITE_BLOOM
            } else if (!enabled && state.settings.wallpaperPreset == WallpaperPreset.ARCTIC_WHITE_BLOOM) {
                WallpaperPreset.OBSIDIAN_BLOOM
            } else state.settings.wallpaperPreset
            state.copy(
                settings = state.settings.copy(
                    isLightNeonMode = enabled,
                    wallpaperPreset = autoPreset
                )
            )
        }
        viewModelScope.launch {
            prefsRepo.setLightNeonMode(enabled)
            prefsRepo.setWallpaperPreset(_uiState.value.settings.wallpaperPreset)
        }
    }

    fun setWallpaperPreset(preset: WallpaperPreset) {
        _uiState.update { state ->
            state.copy(
                settings = state.settings.copy(
                    wallpaperPreset = preset,
                    isLightNeonMode = preset.isLightBackdrop
                )
            )
        }
        viewModelScope.launch {
            prefsRepo.setWallpaperPreset(preset)
            prefsRepo.setLightNeonMode(preset.isLightBackdrop)
        }
    }

    fun setGlowIntensity(value: Float) {
        _uiState.update { it.copy(settings = it.settings.copy(glowIntensity = value)) }
        viewModelScope.launch { prefsRepo.setGlowIntensity(value) }
    }

    fun setFastAnimations(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(fastAnimations = enabled)) }
        viewModelScope.launch { prefsRepo.setFastAnimations(enabled) }
    }

    // Quick Settings Actions
    fun toggleWifi() {
        _uiState.update {
            it.copy(quickSettings = it.quickSettings.copy(wifiEnabled = !it.quickSettings.wifiEnabled, airplaneMode = false))
        }
    }

    fun toggleBluetooth() {
        _uiState.update {
            it.copy(quickSettings = it.quickSettings.copy(bluetoothEnabled = !it.quickSettings.bluetoothEnabled))
        }
    }

    fun toggleNeonMotion() {
        val next = !_uiState.value.quickSettings.neonMotionEnabled
        _uiState.update {
            it.copy(quickSettings = it.quickSettings.copy(neonMotionEnabled = next))
        }
        viewModelScope.launch { prefsRepo.setNeonMotion(next) }
    }

    fun toggleNightLight() {
        _uiState.update {
            it.copy(quickSettings = it.quickSettings.copy(nightLightEnabled = !it.quickSettings.nightLightEnabled))
        }
    }

    fun toggleAirplaneMode() {
        _uiState.update { state ->
            val next = !state.quickSettings.airplaneMode
            state.copy(
                quickSettings = state.quickSettings.copy(
                    airplaneMode = next,
                    wifiEnabled = if (next) false else state.quickSettings.wifiEnabled,
                    bluetoothEnabled = if (next) false else state.quickSettings.bluetoothEnabled
                )
            )
        }
    }

    fun setSoundVolume(vol: Float) {
        _uiState.update { it.copy(quickSettings = it.quickSettings.copy(soundVolume = vol)) }
        viewModelScope.launch { prefsRepo.setSoundVolume(vol) }
    }

    fun setBrightness(level: Float) {
        _uiState.update { it.copy(quickSettings = it.quickSettings.copy(brightness = level)) }
        viewModelScope.launch { prefsRepo.setBrightness(level) }
    }

    // Notifications
    fun clearNotifications() {
        _uiState.update { it.copy(notifications = emptyList()) }
    }

    fun pushNotification(title: String, body: String, appId: ApexAppId) {
        val item = NotificationItem(
            id = "notif_${System.currentTimeMillis()}",
            title = title,
            body = body,
            timestamp = "Just now",
            appId = appId
        )
        _uiState.update { it.copy(notifications = listOf(item) + it.notifications.take(7)) }
    }

    // Virtual Files & Notes
    fun openFileInNotepad(fileId: String) {
        _uiState.update { it.copy(activeNoteFileId = fileId) }
        openApp(ApexAppId.NOTEPAD)
    }

    fun saveNoteContent(fileId: String, newContent: String) {
        _uiState.update { state ->
            val kb = "%.1f KB".format(Locale.US, (newContent.length.coerceAtLeast(120)) / 1024f)
            state.copy(
                files = state.files.map {
                    if (it.id == fileId) it.copy(content = newContent, sizeLabel = kb, modifiedDate = "Just now")
                    else it
                }
            )
        }
    }

    fun createNewNote(fileName: String, folder: String = "Documents"): String {
        val cleanName = if (fileName.endsWith(".txt")) fileName else "$fileName.txt"
        val newId = "file_${System.currentTimeMillis()}"
        val newFile = VirtualFile(
            id = newId,
            name = cleanName,
            folder = folder,
            sizeLabel = "0.1 KB",
            modifiedDate = "Just now",
            content = "// Created in ApexOS by ApexMods\n\n"
        )
        _uiState.update { state ->
            state.copy(
                files = listOf(newFile) + state.files,
                activeNoteFileId = newId
            )
        }
        return newId
    }

    fun moveFileToRecycleBin(fileId: String) {
        _uiState.update { state ->
            state.copy(
                files = state.files.map {
                    if (it.id == fileId) it.copy(isDeleted = true) else it
                }
            )
        }
    }

    fun restoreFileFromRecycleBin(fileId: String) {
        _uiState.update { state ->
            state.copy(
                files = state.files.map {
                    if (it.id == fileId) it.copy(isDeleted = false) else it
                }
            )
        }
    }

    fun restoreAllFiles() {
        _uiState.update { state ->
            state.copy(files = state.files.map { it.copy(isDeleted = false) })
        }
    }

    fun emptyRecycleBin() {
        _uiState.update { state ->
            state.copy(files = state.files.filterNot { it.isDeleted })
        }
        pushNotification("Recycle Bin Emptied", "All deleted items were permanently removed.", ApexAppId.RECYCLE_BIN)
    }

    // Browser State
    fun navigateBrowser(url: String) {
        _uiState.update { it.copy(browserUrl = url) }
    }

    fun toggleSubscribeApexMods() {
        val next = !_uiState.value.isSubscribedToApexMods
        _uiState.update { it.copy(isSubscribedToApexMods = next) }
        if (next) {
            pushNotification("Subscribed to ApexMods", "Thanks for supporting ApexMods on YouTube!", ApexAppId.BROWSER)
        }
    }

    // Terminal Command Interpreter
    fun executeTerminalCommand(rawCommand: String) {
        val cmd = rawCommand.trim()
        if (cmd.isEmpty()) return

        val parts = cmd.split("\\s+".toRegex())
        val base = parts.first().lowercase(Locale.US)
        val arg = parts.drop(1).joinToString(" ")

        if (base == "clear" || base == "cls") {
            _uiState.update {
                it.copy(
                    terminalEntries = listOf(
                        TerminalEntry(++terminalCounter, "ApexTerm cleared. Ready.", isAccent = true)
                    )
                )
            }
            return
        }

        val outputLines = mutableListOf<TerminalEntry>()
        outputLines.add(TerminalEntry(++terminalCounter, "PS C:\\Users\\ApexMods> $cmd", isCommand = true))

        when (base) {
            "help" -> {
                outputLines.add(TerminalEntry(++terminalCounter, "Available ApexOS Commands:", isAccent = true))
                outputLines.add(TerminalEntry(++terminalCounter, "  neofetch      Display ApexOS neon ASCII specs"))
                outputLines.add(TerminalEntry(++terminalCounter, "  author        Show creator & YouTube info"))
                outputLines.add(TerminalEntry(++terminalCounter, "  sysinfo       Inspect live CPU, RAM & GPU stats"))
                outputLines.add(TerminalEntry(++terminalCounter, "  dir / ls      List virtual files in ApexOS"))
                outputLines.add(TerminalEntry(++terminalCounter, "  theme light   Switch to Arctic White Neon mode"))
                outputLines.add(TerminalEntry(++terminalCounter, "  theme dark    Switch to Obsidian Neon mode"))
                outputLines.add(TerminalEntry(++terminalCounter, "  open <app>    Launch calc, notes, settings, paint, browser"))
                outputLines.add(TerminalEntry(++terminalCounter, "  date          Print current system date & time"))
                outputLines.add(TerminalEntry(++terminalCounter, "  lock / reboot Lock screen or restart boot animation"))
                outputLines.add(TerminalEntry(++terminalCounter, "  clear         Clear terminal output"))
            }
            "neofetch" -> {
                val state = _uiState.value
                outputLines.add(TerminalEntry(++terminalCounter, "    /\\      OS: ApexOS 11 Pro (Neon Edition)", isAccent = true))
                outputLines.add(TerminalEntry(++terminalCounter, "   /  \\     Author: ApexMods (YouTube)"))
                outputLines.add(TerminalEntry(++terminalCounter, "  / /\\ \\    Kernel: ApexNT 11.4.26100"))
                outputLines.add(TerminalEntry(++terminalCounter, " /_/  \\_\\   Shell: ApexTerm PowerShell"))
                outputLines.add(TerminalEntry(++terminalCounter, "  ======    Theme: ${if (state.settings.isLightNeonMode) "Arctic White Neon" else "Obsidian Red Neon"}"))
                outputLines.add(TerminalEntry(++terminalCounter, "            CPU: ${state.telemetry.cpuUsage}% | GPU: ${state.telemetry.gpuUsage}% | ${state.telemetry.fps} FPS"))
            }
            "author", "youtube", "ver" -> {
                outputLines.add(TerminalEntry(++terminalCounter, "ApexOS — White & Red Neon Edition", isAccent = true))
                outputLines.add(TerminalEntry(++terminalCounter, "Created by: ApexMods"))
                outputLines.add(TerminalEntry(++terminalCounter, "YouTube Channel: youtube.com/@ApexMods"))
                outputLines.add(TerminalEntry(++terminalCounter, "Build: 26100.APEX-NEON (English US)"))
            }
            "sysinfo" -> {
                val t = _uiState.value.telemetry
                outputLines.add(TerminalEntry(++terminalCounter, "ApexOS Telemetry Snapshot:", isAccent = true))
                outputLines.add(TerminalEntry(++terminalCounter, "  Processor Load : ${t.cpuUsage}% (Apex Quantum 16-Core)"))
                outputLines.add(TerminalEntry(++terminalCounter, "  Memory Active  : ${t.ramUsagePercent}% of 32 GB DDR5"))
                outputLines.add(TerminalEntry(++terminalCounter, "  Neon GPU Load  : ${t.gpuUsage}% @ ${t.fps} FPS"))
                outputLines.add(TerminalEntry(++terminalCounter, "  Active Windows : ${_uiState.value.openWindows.size}"))
            }
            "dir", "ls" -> {
                outputLines.add(TerminalEntry(++terminalCounter, "Directory of C:\\Users\\ApexMods", isAccent = true))
                _uiState.value.activeFiles.forEach { file ->
                    outputLines.add(TerminalEntry(++terminalCounter, "  [${file.folder.padEnd(9)}] ${file.name.padEnd(24)} ${file.sizeLabel}"))
                }
            }
            "date" -> {
                val s = _uiState.value
                outputLines.add(TerminalEntry(++terminalCounter, "${s.formattedDate} • ${s.formattedTime}", isAccent = true))
            }
            "echo" -> {
                outputLines.add(TerminalEntry(++terminalCounter, arg.ifBlank { "(empty)" }))
            }
            "theme" -> {
                when (arg.lowercase(Locale.US)) {
                    "light", "white" -> {
                        setLightNeonMode(true)
                        outputLines.add(TerminalEntry(++terminalCounter, "Switched to Arctic White & Red Neon theme.", isAccent = true))
                    }
                    "dark", "obsidian" -> {
                        setLightNeonMode(false)
                        outputLines.add(TerminalEntry(++terminalCounter, "Switched to Obsidian White & Red Neon theme.", isAccent = true))
                    }
                    else -> {
                        outputLines.add(TerminalEntry(++terminalCounter, "Usage: theme light | theme dark", isError = true))
                    }
                }
            }
            "open" -> {
                val target = when (arg.lowercase(Locale.US)) {
                    "calc", "calculator" -> ApexAppId.CALCULATOR
                    "notes", "notepad" -> ApexAppId.NOTEPAD
                    "settings" -> ApexAppId.SETTINGS
                    "files", "explorer", "pc" -> ApexAppId.THIS_PC
                    "tasks", "taskmgr" -> ApexAppId.TASK_MANAGER
                    "browser", "edge", "youtube" -> ApexAppId.BROWSER
                    "paint", "studio" -> ApexAppId.PAINT
                    else -> null
                }
                if (target != null) {
                    openApp(target)
                    outputLines.add(TerminalEntry(++terminalCounter, "Launched ${target.title}.", isAccent = true))
                } else {
                    outputLines.add(TerminalEntry(++terminalCounter, "Unknown app '$arg'. Try: calc, notes, settings, files, tasks, browser, paint", isError = true))
                }
            }
            "lock" -> {
                lockSystem()
            }
            "reboot", "restart" -> {
                restartSystem()
            }
            else -> {
                outputLines.add(TerminalEntry(++terminalCounter, "'$base' is not recognized as an ApexOS command. Type 'help'.", isError = true))
            }
        }

        _uiState.update { state ->
            state.copy(terminalEntries = (state.terminalEntries + outputLines).takeLast(90))
        }
    }
}
