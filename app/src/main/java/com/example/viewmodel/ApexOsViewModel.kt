package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ApexSoundEngine
import com.example.data.ApexPreferencesRepository
import com.example.data.RealFileSystemManager
import com.example.model.ApexAppId
import com.example.model.ApexSettingsState
import com.example.model.ApexWindowState
import com.example.model.CursorColorPreset
import com.example.model.FsEntry
import com.example.model.NotificationItem
import com.example.model.OsLifecycleStage
import com.example.model.OverlayPanel
import com.example.model.QuickSettingsState
import com.example.model.SystemTelemetry
import com.example.model.TerminalEntry
import com.example.model.WallpaperPreset
import com.example.model.WindowSnapMode
import com.example.python.ApexPythonEngine
import com.example.python.PythonRunResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
    val installedOptionalApps: Set<ApexAppId> = setOf(ApexAppId.PAINT, ApexAppId.TASK_MANAGER, ApexAppId.GAME_2048),
    val installingAppId: ApexAppId? = null,
    val installProgress: Float = 0f,
    // Real C:\ Filesystem State
    val currentFsPath: String = "",
    val currentDirEntries: List<FsEntry> = emptyList(),
    val allDiskFiles: List<FsEntry> = emptyList(),
    val trashEntries: List<FsEntry> = emptyList(),
    val usedStorageBytes: Long = 0L,
    val activeNotePath: String = "Desktop/Welcome.txt",
    val activeNoteContent: String = "",
    val activeExePath: String = "Program Files/ApexBench.exe",
    // Python IDE State
    val activePythonPath: String = "Python/hello.py",
    val activePythonCode: String = "",
    val pythonOutput: String = "",
    val pythonError: String? = null,
    val pythonElapsedMs: Long = 0L,
    val pythonReplHistory: List<TerminalEntry> = listOf(
        TerminalEntry(1L, "Python 3.12 (ApexOS)", isAccent = true)
    ),
    // Terminal & System
    val terminalCwd: String = "",
    val terminalEntries: List<TerminalEntry> = defaultTerminalEntries(),
    val notifications: List<NotificationItem> = defaultNotifications(),
    val telemetry: SystemTelemetry = SystemTelemetry(),
    val formattedTime: String = "",
    val formattedDate: String = "",
    val formattedShortDate: String = "",
    val browserUrl: String = "https://www.google.com",
    val trackpadVisible: Boolean = false,
    val desktopRefreshPulse: Int = 0
) {
    val activeWindowId: String?
        get() = openWindows.filter { !it.isMinimized }.maxByOrNull { it.zIndex }?.id

    val installedApps: List<ApexAppId>
        get() = ApexAppId.entries.filter { it.showOnDesktop && (it.isCoreApp || it in installedOptionalApps) }

    val pythonFiles: List<FsEntry>
        get() = allDiskFiles.filter { it.name.endsWith(".py", ignoreCase = true) }
}

private fun defaultTerminalEntries(): List<TerminalEntry> = listOf(
    TerminalEntry(1L, "ApexOS [Version 11.4] • by ApexMods", isAccent = true),
    TerminalEntry(2L, "Type 'help', 'ls', 'python Python/hello.py', or 'neofetch'.")
)

private fun defaultNotifications(): List<NotificationItem> = listOf(
    NotificationItem(
        id = "notif_welcome",
        title = "ApexOS",
        body = "Created by ApexMods • YouTube",
        timestamp = "Now",
        appId = ApexAppId.SETTINGS
    ),
    NotificationItem(
        id = "notif_store",
        title = "ApexStore",
        body = "Games & tools ready to install",
        timestamp = "1m",
        appId = ApexAppId.APEX_STORE
    )
)

class ApexOsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = ApexPreferencesRepository(application.applicationContext)
    val fs = RealFileSystemManager(application.applicationContext)
    private val pythonEngine = ApexPythonEngine()
    val soundEngine = ApexSoundEngine()

    private val _uiState = MutableStateFlow(ApexOsUiState())
    val uiState: StateFlow<ApexOsUiState> = _uiState.asStateFlow()

    private var zCounter = 10
    private var terminalCounter = 100L
    private var replCounter = 10L

    init {
        refreshFileSystem()
        loadInitialNoteAndPython()
        observePreferences()
        startClockTicker()
        startTelemetryTicker()
        startBootSequence()
    }

    private fun loadInitialNoteAndPython() {
        val welcomeText = fs.readFileText("Desktop/Welcome.txt")
        val pyCode = fs.readFileText("Python/hello.py")
        _uiState.update {
            it.copy(
                activeNotePath = "Desktop/Welcome.txt",
                activeNoteContent = welcomeText,
                activePythonPath = "Python/hello.py",
                activePythonCode = pyCode
            )
        }
    }

    fun refreshFileSystem(path: String = _uiState.value.currentFsPath) {
        val entries = fs.listDirectory(path)
        val allFiles = fs.listAllFilesFlat()
        val trash = fs.listTrash()
        val used = fs.getUsedBytes()
        _uiState.update {
            it.copy(
                currentFsPath = path,
                currentDirEntries = entries,
                allDiskFiles = allFiles,
                trashEntries = trash,
                usedStorageBytes = used
            )
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            prefsRepo.settingsFlow.collect { saved ->
                _uiState.update { it.copy(settings = saved) }
            }
        }
        viewModelScope.launch {
            prefsRepo.installedStoreAppsFlow.collect { installed ->
                _uiState.update { it.copy(installedOptionalApps = installed) }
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
                        state.copy(formattedTime = newTime, formattedDate = newDate, formattedShortDate = newShort)
                    }
                }
                delay(1000L)
            }
        }
    }

    private fun startTelemetryTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1300L)
                val current = _uiState.value
                val shouldTick = current.lifecycleStage == OsLifecycleStage.DESKTOP &&
                    (current.settings.showDesktopWidget ||
                        current.openWindows.any { !it.isMinimized && (it.appId == ApexAppId.TASK_MANAGER || it.appId == ApexAppId.TERMINAL) })
                if (!shouldTick) continue

                _uiState.update { state ->
                    val openCount = state.openWindows.count { !it.isMinimized }
                    val targetCpu = (12 + openCount * 8 + Random.nextInt(-4, 7)).coerceIn(6, 94)
                    val targetGpu = (15 + (if (state.quickSettings.neonMotionEnabled) 10 else 3) + openCount * 6 + Random.nextInt(-4, 7)).coerceIn(8, 95)
                    val targetRam = (28 + openCount * 6 + Random.nextInt(-2, 3)).coerceIn(22, 88)
                    val targetFps = if (state.settings.fastAnimations) 120 else (118 + Random.nextInt(0, 3))

                    state.copy(
                        telemetry = SystemTelemetry(
                            cpuUsage = targetCpu,
                            ramUsagePercent = targetRam,
                            gpuUsage = targetGpu,
                            fps = targetFps,
                            cpuHistory = state.telemetry.cpuHistory.drop(1) + (targetCpu / 100f),
                            gpuHistory = state.telemetry.gpuHistory.drop(1) + (targetGpu / 100f)
                        )
                    )
                }
            }
        }
    }

    private fun vol() = _uiState.value.quickSettings.soundVolume
    private fun sfx() = _uiState.value.settings.soundEffectsEnabled

    fun playUiClickSound() {
        soundEngine.playClick(vol(), sfx())
    }

    fun startBootSequence() {
        _uiState.update {
            it.copy(lifecycleStage = OsLifecycleStage.BOOTING, activeOverlay = OverlayPanel.NONE)
        }
        soundEngine.playStartupChime(vol(), sfx())
        viewModelScope.launch {
            delay(2500L)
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
        soundEngine.playLoginChime(vol(), sfx())
        _uiState.update {
            it.copy(lifecycleStage = OsLifecycleStage.DESKTOP, activeOverlay = OverlayPanel.NONE)
        }
    }

    fun lockSystem() {
        soundEngine.playWindowClose(vol(), sfx())
        _uiState.update {
            it.copy(lifecycleStage = OsLifecycleStage.LOCKED, activeOverlay = OverlayPanel.NONE, trackpadVisible = false)
        }
    }

    fun restartSystem() {
        _uiState.update {
            it.copy(activeOverlay = OverlayPanel.NONE, openWindows = emptyList(), trackpadVisible = false)
        }
        startBootSequence()
    }

    fun shutDownSystem() {
        soundEngine.playShutdownChime(vol(), sfx())
        _uiState.update {
            it.copy(
                lifecycleStage = OsLifecycleStage.SHUTTING_DOWN,
                activeOverlay = OverlayPanel.NONE,
                openWindows = emptyList(),
                trackpadVisible = false
            )
        }
        viewModelScope.launch {
            delay(1600L)
            _uiState.update { state ->
                if (state.lifecycleStage == OsLifecycleStage.SHUTTING_DOWN) {
                    state.copy(lifecycleStage = OsLifecycleStage.POWERED_OFF)
                } else state
            }
        }
    }

    fun openApp(appId: ApexAppId) {
        soundEngine.playWindowOpen(vol(), sfx())
        _uiState.update { state ->
            val existing = state.openWindows.firstOrNull { it.appId == appId }
            val nextZ = ++zCounter
            val updatedWindows = if (existing != null) {
                state.openWindows.map {
                    if (it.id == existing.id) it.copy(isMinimized = false, zIndex = nextZ) else it
                }
            } else {
                val stagger = (state.openWindows.size % 4) * 26f
                val defaultSnap = when (appId) {
                    ApexAppId.BROWSER, ApexAppId.PYTHON -> WindowSnapMode.MAXIMIZED
                    else -> WindowSnapMode.FLOATING
                }
                state.openWindows + ApexWindowState(
                    id = "win_${appId.name}_${System.currentTimeMillis()}",
                    appId = appId,
                    title = appId.title,
                    isMinimized = false,
                    snapMode = defaultSnap,
                    zIndex = nextZ,
                    offsetX = 110f + stagger,
                    offsetY = 12f + (state.openWindows.size % 3) * 18f
                )
            }
            state.copy(openWindows = updatedWindows, activeOverlay = OverlayPanel.NONE)
        }
    }

    fun onTaskbarAppClick(appId: ApexAppId) {
        val state = _uiState.value
        val existing = state.openWindows.firstOrNull { it.appId == appId }
        when {
            existing == null -> openApp(appId)
            !existing.isMinimized && state.activeWindowId == existing.id -> minimizeWindow(existing.id)
            else -> focusWindow(existing.id)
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
        soundEngine.playClick(vol(), sfx())
        _uiState.update { state ->
            state.copy(
                openWindows = state.openWindows.map {
                    if (it.id == windowId) it.copy(isMinimized = true) else it
                }
            )
        }
    }

    fun toggleMaximizeWindow(windowId: String) {
        soundEngine.playClick(vol(), sfx())
        val nextZ = ++zCounter
        _uiState.update { state ->
            state.copy(
                openWindows = state.openWindows.map {
                    if (it.id == windowId) {
                        val nextSnap = if (it.snapMode == WindowSnapMode.MAXIMIZED) WindowSnapMode.FLOATING else WindowSnapMode.MAXIMIZED
                        it.copy(snapMode = nextSnap, zIndex = nextZ)
                    } else it
                }
            )
        }
    }

    fun setWindowSnap(windowId: String, snapMode: WindowSnapMode) {
        soundEngine.playClick(vol(), sfx())
        val nextZ = ++zCounter
        _uiState.update { state ->
            state.copy(
                openWindows = state.openWindows.map {
                    if (it.id == windowId) {
                        val target = if (it.snapMode == snapMode) WindowSnapMode.FLOATING else snapMode
                        it.copy(snapMode = target, zIndex = nextZ)
                    } else it
                }
            )
        }
    }

    fun closeWindow(windowId: String) {
        soundEngine.playWindowClose(vol(), sfx())
        _uiState.update { state ->
            state.copy(openWindows = state.openWindows.filterNot { it.id == windowId })
        }
    }

    fun dragWindow(windowId: String, deltaX: Float, deltaY: Float) {
        _uiState.update { state ->
            state.copy(
                openWindows = state.openWindows.map {
                    if (it.id == windowId && it.snapMode == WindowSnapMode.FLOATING) {
                        it.copy(
                            offsetX = (it.offsetX + deltaX).coerceIn(-120f, 920f),
                            offsetY = (it.offsetY + deltaY).coerceIn(0f, 340f)
                        )
                    } else it
                }
            )
        }
    }

    fun resizeWindow(windowId: String, deltaWidthFrac: Float, deltaHeightFrac: Float) {
        _uiState.update { state ->
            state.copy(
                openWindows = state.openWindows.map {
                    if (it.id == windowId && it.snapMode == WindowSnapMode.FLOATING) {
                        it.copy(
                            widthFraction = (it.widthFraction + deltaWidthFrac).coerceIn(0.42f, 0.96f),
                            heightFraction = (it.heightFraction + deltaHeightFrac).coerceIn(0.50f, 0.96f)
                        )
                    } else it
                }
            )
        }
    }

    fun toggleOverlay(panel: OverlayPanel) {
        soundEngine.playClick(vol(), sfx())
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
        refreshFileSystem()
        _uiState.update { it.copy(desktopRefreshPulse = it.desktopRefreshPulse + 1) }
    }

    fun toggleTrackpad() {
        soundEngine.playClick(vol(), sfx())
        _uiState.update { it.copy(trackpadVisible = !it.trackpadVisible, activeOverlay = OverlayPanel.NONE) }
    }

    // --- ApexStore ---
    fun installStoreApp(appId: ApexAppId) {
        if (appId.isCoreApp || appId in _uiState.value.installedOptionalApps || _uiState.value.installingAppId != null) return
        soundEngine.playClick(vol(), sfx())
        viewModelScope.launch {
            _uiState.update { it.copy(installingAppId = appId, installProgress = 0.1f) }
            for (step in 2..10) {
                delay(75L)
                _uiState.update { it.copy(installProgress = step / 10f) }
            }
            val updated = _uiState.value.installedOptionalApps + appId
            _uiState.update {
                it.copy(installedOptionalApps = updated, installingAppId = null, installProgress = 0f)
            }
            prefsRepo.setInstalledStoreApps(updated)
            pushNotification(appId.title, "Installed from ApexStore", appId)
        }
    }

    fun uninstallStoreApp(appId: ApexAppId) {
        if (appId.isCoreApp) return
        soundEngine.playWindowClose(vol(), sfx())
        val updated = _uiState.value.installedOptionalApps - appId
        _uiState.update { state ->
            state.copy(
                installedOptionalApps = updated,
                openWindows = state.openWindows.filterNot { it.appId == appId }
            )
        }
        viewModelScope.launch { prefsRepo.setInstalledStoreApps(updated) }
    }

    // --- Real Filesystem ---
    fun navigateFs(relativePath: String) = refreshFileSystem(relativePath.trim('/'))

    fun navigateFsUp() {
        val cur = _uiState.value.currentFsPath
        if (cur.isEmpty()) return
        refreshFileSystem(cur.substringBeforeLast('/', ""))
    }

    fun createFsFolder(name: String) {
        if (fs.createFolder(_uiState.value.currentFsPath, name)) refreshFileSystem()
    }

    fun createFsFile(name: String, initialContent: String = "") {
        val created = fs.createFile(_uiState.value.currentFsPath, name, initialContent)
        if (created != null) {
            refreshFileSystem()
            openDiskFile(created)
        }
    }

    fun openDiskFile(relativePath: String) {
        when {
            relativePath.endsWith(".exe", ignoreCase = true) -> openExeFile(relativePath)
            relativePath.endsWith(".py", ignoreCase = true) -> {
                val code = fs.readFileText(relativePath)
                _uiState.update {
                    it.copy(activePythonPath = relativePath, activePythonCode = code, pythonOutput = "", pythonError = null)
                }
                openApp(ApexAppId.PYTHON)
            }
            else -> {
                val text = fs.readFileText(relativePath)
                _uiState.update { it.copy(activeNotePath = relativePath, activeNoteContent = text) }
                openApp(ApexAppId.NOTEPAD)
            }
        }
    }

    fun openExeFile(relativePath: String) {
        val bytes = fs.readFileBytes(relativePath, 16_384)
        val ascii = String(bytes, Charsets.ISO_8859_1)
        val markerIdx = ascii.indexOf("APEXEXE|")
        if (markerIdx >= 0) {
            val action = ascii.substring(markerIdx + "APEXEXE|".length).substringBefore('|')
            if (action.startsWith("APP:")) {
                val targetName = action.removePrefix("APP:")
                val app = ApexAppId.entries.firstOrNull { it.name == targetName }
                if (app != null) {
                    openApp(app)
                    return
                }
            }
        }
        val exeTitle = relativePath.substringAfterLast('/')
        _uiState.update { state ->
            state.copy(
                activeExePath = relativePath,
                openWindows = state.openWindows.map { w ->
                    if (w.appId == ApexAppId.EXE_RUNNER) w.copy(title = exeTitle) else w
                }
            )
        }
        openApp(ApexAppId.EXE_RUNNER)
        _uiState.update { state ->
            state.copy(
                openWindows = state.openWindows.map { w ->
                    if (w.appId == ApexAppId.EXE_RUNNER) w.copy(title = exeTitle) else w
                }
            )
        }
    }

    fun runEmbeddedPythonForExe(code: String, onResult: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.Default) {
            val res = pythonEngine.execute(code, resetState = true)
            val combined = buildString {
                if (res.output.isNotEmpty()) append(res.output)
                if (res.error != null) {
                    if (isNotEmpty()) append("\n")
                    append(res.error)
                }
            }
            withContext(Dispatchers.Main) { onResult(combined) }
        }
    }

    fun renameFsEntry(relativePath: String, newName: String) {
        if (fs.renameEntry(relativePath, newName)) refreshFileSystem()
    }

    fun copyFsEntry(relativePath: String) {
        if (fs.copyEntry(relativePath)) refreshFileSystem()
    }

    fun buildExeFromPython(pyRelPath: String) {
        val created = fs.buildExeFromPython(pyRelPath)
        if (created != null) {
            refreshFileSystem()
            pushNotification("Built EXE", created.substringAfterLast('/'), ApexAppId.THIS_PC)
        }
    }

    fun saveNoteFile(relativePath: String, content: String) {
        if (fs.writeFileText(relativePath, content)) {
            _uiState.update { it.copy(activeNotePath = relativePath, activeNoteContent = content) }
            refreshFileSystem()
        }
    }

    fun createQuickNote(fileName: String) {
        val clean = if (fileName.endsWith(".txt")) fileName else "$fileName.txt"
        val created = fs.createFile("Documents", clean, "")
        if (created != null) {
            refreshFileSystem()
            openDiskFile(created)
        }
    }

    fun deleteFsEntry(relativePath: String) {
        if (fs.moveToTrash(relativePath)) refreshFileSystem()
    }

    fun restoreTrashEntry(trashName: String) {
        if (fs.restoreFromTrash(trashName)) refreshFileSystem()
    }

    fun restoreAllTrash() {
        fs.restoreAllTrash()
        refreshFileSystem()
    }

    fun emptyTrash() {
        fs.emptyTrash()
        refreshFileSystem()
    }

    fun importDeviceFile(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val targetFolder = _uiState.value.currentFsPath.ifBlank { "Downloads" }
            val imported = fs.importFromUri(uri, targetFolder)
            withContext(Dispatchers.Main) {
                refreshFileSystem()
                if (imported != null) pushNotification("Imported", imported, ApexAppId.THIS_PC)
            }
        }
    }

    fun exportDiskFile(relativePath: String, destUri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = fs.exportToUri(relativePath, destUri)
            withContext(Dispatchers.Main) {
                if (ok) pushNotification("Exported", relativePath.substringAfterLast('/'), ApexAppId.THIS_PC)
            }
        }
    }

    // --- Python IDE ---
    fun selectPythonFile(relativePath: String) {
        val code = fs.readFileText(relativePath)
        _uiState.update {
            it.copy(activePythonPath = relativePath, activePythonCode = code, pythonOutput = "", pythonError = null)
        }
    }

    fun updatePythonCode(code: String) {
        _uiState.update { it.copy(activePythonCode = code) }
    }

    fun saveAndRunPython(code: String = _uiState.value.activePythonCode) {
        val path = _uiState.value.activePythonPath
        fs.writeFileText(path, code)
        refreshFileSystem()
        viewModelScope.launch(Dispatchers.Default) {
            val result: PythonRunResult = pythonEngine.execute(code, resetState = true)
            withContext(Dispatchers.Main) {
                _uiState.update {
                    it.copy(
                        activePythonCode = code,
                        pythonOutput = result.output,
                        pythonError = result.error,
                        pythonElapsedMs = result.elapsedMs
                    )
                }
            }
        }
    }

    fun createNewPythonScript(name: String) {
        val clean = if (name.endsWith(".py")) name else "$name.py"
        val created = fs.createFile("Python", clean, "# $clean\nprint(\"Hello from ApexOS Python!\")\n")
        if (created != null) {
            refreshFileSystem()
            selectPythonFile(created)
        }
    }

    fun runPythonReplLine(input: String) {
        val cmd = input.trim()
        if (cmd.isEmpty()) return
        if (cmd == "clear") {
            _uiState.update {
                it.copy(pythonReplHistory = listOf(TerminalEntry(++replCounter, "Python 3.12 (ApexOS)", isAccent = true)))
            }
            return
        }
        viewModelScope.launch(Dispatchers.Default) {
            val res = pythonEngine.evalInteractive(cmd)
            withContext(Dispatchers.Main) {
                val added = mutableListOf(TerminalEntry(++replCounter, ">>> $cmd", isCommand = true))
                if (res.output.isNotEmpty()) res.output.lines().forEach { added.add(TerminalEntry(++replCounter, it)) }
                if (res.error != null) added.add(TerminalEntry(++replCounter, res.error, isError = true))
                _uiState.update { it.copy(pythonReplHistory = (it.pythonReplHistory + added).takeLast(80)) }
            }
        }
    }

    // --- Settings Actions ---
    fun setLightNeonMode(enabled: Boolean) {
        _uiState.update { state ->
            val autoPreset = if (enabled && !state.settings.wallpaperPreset.isLightBackdrop) {
                WallpaperPreset.ARCTIC_WHITE_BLOOM
            } else if (!enabled && state.settings.wallpaperPreset.isLightBackdrop) {
                WallpaperPreset.APEX_WIDE_SILK
            } else state.settings.wallpaperPreset
            state.copy(settings = state.settings.copy(isLightNeonMode = enabled, wallpaperPreset = autoPreset))
        }
        viewModelScope.launch {
            prefsRepo.setLightNeonMode(enabled)
            prefsRepo.setWallpaperPreset(_uiState.value.settings.wallpaperPreset)
        }
    }

    fun setWallpaperPreset(preset: WallpaperPreset) {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(wallpaperPreset = preset, isLightNeonMode = preset.isLightBackdrop))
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

    fun setWindowsCursorEnabled(enabled: Boolean) {
        _uiState.update {
            it.copy(
                settings = it.settings.copy(windowsCursorEnabled = enabled),
                trackpadVisible = if (!enabled) false else it.trackpadVisible
            )
        }
        viewModelScope.launch { prefsRepo.setWindowsCursorEnabled(enabled) }
    }

    fun setCursorColorPreset(preset: CursorColorPreset) {
        _uiState.update { it.copy(settings = it.settings.copy(cursorColorPreset = preset)) }
        viewModelScope.launch { prefsRepo.setCursorColorPreset(preset) }
    }

    fun setCursorScale(scale: Float) {
        _uiState.update { it.copy(settings = it.settings.copy(cursorScale = scale)) }
        viewModelScope.launch { prefsRepo.setCursorScale(scale) }
    }

    fun setCursorOffsetDp(offset: Float) {
        _uiState.update { it.copy(settings = it.settings.copy(cursorOffsetDp = offset)) }
        viewModelScope.launch { prefsRepo.setCursorOffsetDp(offset) }
    }

    fun setCursorTrailEnabled(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(cursorTrailEnabled = enabled)) }
        viewModelScope.launch { prefsRepo.setCursorTrailEnabled(enabled) }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(soundEffectsEnabled = enabled)) }
        viewModelScope.launch { prefsRepo.setSoundEffectsEnabled(enabled) }
        if (enabled) soundEngine.playNotification(vol(), true)
    }

    fun setShowDesktopWidget(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(showDesktopWidget = enabled)) }
        viewModelScope.launch { prefsRepo.setShowDesktopWidget(enabled) }
    }

    fun setCompactIcons(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(compactIcons = enabled)) }
        viewModelScope.launch { prefsRepo.setCompactIcons(enabled) }
    }

    fun setUiScale(scale: Float) {
        _uiState.update { it.copy(settings = it.settings.copy(uiScale = scale)) }
        viewModelScope.launch { prefsRepo.setUiScale(scale) }
    }

    fun previewStartupSound() {
        soundEngine.playStartupChime(vol().coerceAtLeast(0.5f), true)
    }

    // --- Quick Settings ---
    fun toggleWifi() {
        _uiState.update {
            it.copy(quickSettings = it.quickSettings.copy(wifiEnabled = !it.quickSettings.wifiEnabled, airplaneMode = false))
        }
    }

    fun toggleBluetooth() {
        _uiState.update { it.copy(quickSettings = it.quickSettings.copy(bluetoothEnabled = !it.quickSettings.bluetoothEnabled)) }
    }

    fun toggleNeonMotion() {
        val next = !_uiState.value.quickSettings.neonMotionEnabled
        _uiState.update { it.copy(quickSettings = it.quickSettings.copy(neonMotionEnabled = next)) }
        viewModelScope.launch { prefsRepo.setNeonMotion(next) }
    }

    fun toggleNightLight() {
        _uiState.update { it.copy(quickSettings = it.quickSettings.copy(nightLightEnabled = !it.quickSettings.nightLightEnabled)) }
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

    fun clearNotifications() {
        _uiState.update { it.copy(notifications = emptyList()) }
    }

    fun pushNotification(title: String, body: String, appId: ApexAppId) {
        soundEngine.playNotification(vol(), sfx())
        val item = NotificationItem(
            id = "notif_${System.currentTimeMillis()}",
            title = title,
            body = body,
            timestamp = "Now",
            appId = appId
        )
        _uiState.update { it.copy(notifications = listOf(item) + it.notifications.take(7)) }
    }

    fun navigateBrowser(url: String) {
        _uiState.update { it.copy(browserUrl = url) }
    }

    // --- Terminal ---
    fun executeTerminalCommand(rawCommand: String) {
        val cmd = rawCommand.trim()
        if (cmd.isEmpty()) return

        val parts = cmd.split("\\s+".toRegex())
        val base = parts.first().lowercase(Locale.US)
        val arg = parts.drop(1).joinToString(" ")

        if (base == "clear" || base == "cls") {
            _uiState.update {
                it.copy(terminalEntries = listOf(TerminalEntry(++terminalCounter, "ApexOS Terminal", isAccent = true)))
            }
            return
        }

        val cwdDisplay = _uiState.value.terminalCwd.ifEmpty { "" }.replace('/', '\\')
        val promptPath = if (cwdDisplay.isEmpty()) "C:\\" else "C:\\$cwdDisplay"
        val out = mutableListOf(TerminalEntry(++terminalCounter, "$promptPath> $cmd", isCommand = true))

        when (base) {
            "help" -> {
                out.add(TerminalEntry(++terminalCounter, "Commands:", isAccent = true))
                out.add(TerminalEntry(++terminalCounter, "  ls / dir            List files in current folder"))
                out.add(TerminalEntry(++terminalCounter, "  cd <dir>            Change folder (cd .. to go up)"))
                out.add(TerminalEntry(++terminalCounter, "  mkdir <name>        Create folder on C:"))
                out.add(TerminalEntry(++terminalCounter, "  cat <file>          Read file content"))
                out.add(TerminalEntry(++terminalCounter, "  python <file.py>    Run Python script"))
                out.add(TerminalEntry(++terminalCounter, "  py <expr>           Evaluate Python expression"))
                out.add(TerminalEntry(++terminalCounter, "  neofetch / author   System info"))
                out.add(TerminalEntry(++terminalCounter, "  theme light|dark    Switch theme"))
                out.add(TerminalEntry(++terminalCounter, "  open <app>          Launch app"))
                out.add(TerminalEntry(++terminalCounter, "  clear / lock / reboot"))
            }
            "ls", "dir" -> {
                val entries = fs.listDirectory(_uiState.value.terminalCwd)
                if (entries.isEmpty()) out.add(TerminalEntry(++terminalCounter, "(empty)"))
                else entries.forEach { e ->
                    val tag = if (e.isDirectory) "<DIR>" else e.sizeLabel.padStart(7)
                    out.add(TerminalEntry(++terminalCounter, "  $tag  ${e.name}"))
                }
            }
            "cd" -> {
                val cur = _uiState.value.terminalCwd
                val next = when {
                    arg.isBlank() || arg == "\\" || arg == "/" -> ""
                    arg == ".." -> cur.substringBeforeLast('/', "")
                    else -> if (cur.isEmpty()) arg.trim('/') else "$cur/${arg.trim('/')}"
                }
                val file = fs.getRealFile(next)
                if (file != null && file.exists() && file.isDirectory) _uiState.update { it.copy(terminalCwd = next) }
                else out.add(TerminalEntry(++terminalCounter, "Directory not found: $arg", isError = true))
            }
            "mkdir" -> {
                if (arg.isBlank()) out.add(TerminalEntry(++terminalCounter, "Usage: mkdir <folder>", isError = true))
                else if (fs.createFolder(_uiState.value.terminalCwd, arg)) {
                    refreshFileSystem()
                    out.add(TerminalEntry(++terminalCounter, "Created $arg", isAccent = true))
                } else out.add(TerminalEntry(++terminalCounter, "Failed to create $arg", isError = true))
            }
            "cat", "type" -> {
                val rel = resolveTerminalPath(arg)
                val text = fs.readFileText(rel)
                if (text.isEmpty() && fs.getRealFile(rel)?.exists() != true) out.add(TerminalEntry(++terminalCounter, "File not found: $arg", isError = true))
                else text.lines().take(30).forEach { out.add(TerminalEntry(++terminalCounter, it)) }
            }
            "python", "python3" -> {
                if (arg.isBlank()) {
                    openApp(ApexAppId.PYTHON)
                    out.add(TerminalEntry(++terminalCounter, "Opened Python IDE.", isAccent = true))
                } else {
                    val rel = resolveTerminalPath(arg)
                    val code = fs.readFileText(rel)
                    if (code.isEmpty() && fs.getRealFile(rel)?.exists() != true) out.add(TerminalEntry(++terminalCounter, "python: can't open '$arg'", isError = true))
                    else {
                        val res = pythonEngine.execute(code, resetState = true)
                        if (res.output.isNotEmpty()) res.output.lines().forEach { out.add(TerminalEntry(++terminalCounter, it)) }
                        if (res.error != null) out.add(TerminalEntry(++terminalCounter, res.error, isError = true))
                    }
                }
            }
            "py" -> {
                val res = pythonEngine.evalInteractive(arg)
                if (res.output.isNotEmpty()) res.output.lines().forEach { out.add(TerminalEntry(++terminalCounter, it)) }
                if (res.error != null) out.add(TerminalEntry(++terminalCounter, res.error, isError = true))
            }
            "neofetch", "author", "ver" -> {
                val t = _uiState.value.telemetry
                out.add(TerminalEntry(++terminalCounter, "    /\\      OS: ApexOS 11", isAccent = true))
                out.add(TerminalEntry(++terminalCounter, "   /  \\     Author: ApexMods (YouTube)"))
                out.add(TerminalEntry(++terminalCounter, "  / /\\ \\    Python: 3.12 Built-in"))
                out.add(TerminalEntry(++terminalCounter, " /_/  \\_\\   CPU: ${t.cpuUsage}% | GPU: ${t.gpuUsage}% | ${t.fps} FPS"))
            }
            "theme" -> when (arg.lowercase(Locale.US)) {
                "light", "white" -> { setLightNeonMode(true); out.add(TerminalEntry(++terminalCounter, "Theme: White", isAccent = true)) }
                "dark" -> { setLightNeonMode(false); out.add(TerminalEntry(++terminalCounter, "Theme: Dark", isAccent = true)) }
                else -> out.add(TerminalEntry(++terminalCounter, "Usage: theme light | dark", isError = true))
            }
            "open" -> {
                val target = ApexAppId.entries.firstOrNull {
                    it.title.equals(arg, true) || it.shortLabel.equals(arg, true) || it.name.equals(arg, true)
                }
                if (target != null) { openApp(target); out.add(TerminalEntry(++terminalCounter, "Launched ${target.title}", isAccent = true)) }
                else out.add(TerminalEntry(++terminalCounter, "App not found: $arg", isError = true))
            }
            "run" -> {
                val rel = resolveTerminalPath(arg)
                if (fs.getRealFile(rel)?.exists() == true) {
                    openDiskFile(rel)
                    out.add(TerminalEntry(++terminalCounter, "Launched $rel", isAccent = true))
                } else {
                    out.add(TerminalEntry(++terminalCounter, "Executable not found: $arg", isError = true))
                }
            }
            "lock" -> lockSystem()
            "reboot", "restart" -> restartSystem()
            else -> {
                if (base.endsWith(".exe")) {
                    val directRel = resolveTerminalPath(cmd)
                    val pfRel = "Program Files/$cmd"
                    val resolved = when {
                        fs.getRealFile(directRel)?.exists() == true -> directRel
                        fs.getRealFile(pfRel)?.exists() == true -> pfRel
                        else -> null
                    }
                    if (resolved != null) {
                        openExeFile(resolved)
                        out.add(TerminalEntry(++terminalCounter, "Running C:\\${resolved.replace('/', '\\')}", isAccent = true))
                    } else {
                        out.add(TerminalEntry(++terminalCounter, "'$cmd' is not recognized as an executable.", isError = true))
                    }
                } else {
                    out.add(TerminalEntry(++terminalCounter, "Unknown command: $base", isError = true))
                }
            }
        }

        _uiState.update { state ->
            state.copy(terminalEntries = (state.terminalEntries + out).takeLast(90))
        }
    }

    private fun resolveTerminalPath(arg: String): String {
        val cleaned = arg.replace('\\', '/').trimStart('/')
        val cwd = _uiState.value.terminalCwd
        return if (cwd.isEmpty() || cleaned.contains('/')) cleaned else "$cwd/$cleaned"
    }
}
