package com.example.model

enum class OsLifecycleStage {
    BOOTING,
    LOCKED,
    DESKTOP,
    SHUTTING_DOWN,
    POWERED_OFF
}

enum class WallpaperPreset(val displayName: String, val isLightBackdrop: Boolean) {
    OBSIDIAN_BLOOM("Crimson Dark", false),
    ARCTIC_WHITE_BLOOM("Arctic White", true),
    CRIMSON_CYBER_GRID("Horizon Grid", false),
    NEON_SILK_WAVE("White Wave", true)
}

enum class ApexAppId(
    val title: String,
    val shortLabel: String,
    val category: String,
    val pinnedToTaskbar: Boolean = false,
    val isCoreApp: Boolean = true,
    val storeSize: String = "4.2 MB",
    val storeTagline: String = ""
) {
    THIS_PC("This PC", "This PC", "System", pinnedToTaskbar = true, isCoreApp = true),
    BROWSER("Browser", "Browser", "Web", pinnedToTaskbar = true, isCoreApp = true, storeSize = "18 MB", storeTagline = "Web browser"),
    APEX_STORE("ApexStore", "ApexStore", "Store", pinnedToTaskbar = true, isCoreApp = true),
    PYTHON("Python", "Python", "Dev", pinnedToTaskbar = true, isCoreApp = true, storeSize = "12 MB", storeTagline = "Python 3 IDE & REPL"),
    TERMINAL("Terminal", "Terminal", "Dev", pinnedToTaskbar = true, isCoreApp = true),
    NOTEPAD("Notes", "Notes", "Tools", pinnedToTaskbar = false, isCoreApp = true),
    CALCULATOR("Calculator", "Calc", "Tools", pinnedToTaskbar = false, isCoreApp = true),
    SETTINGS("Settings", "Settings", "System", pinnedToTaskbar = false, isCoreApp = true),
    RECYCLE_BIN("Trash", "Trash", "System", pinnedToTaskbar = false, isCoreApp = true),

    // Installable / Manageable ApexStore Apps
    PAINT("Paint", "Paint", "Creative", isCoreApp = false, storeSize = "6.4 MB", storeTagline = "Glow canvas"),
    TASK_MANAGER("Tasks", "Tasks", "System", isCoreApp = false, storeSize = "3.8 MB", storeTagline = "CPU & GPU monitor"),
    SNAKE("Snake", "Snake", "Games", isCoreApp = false, storeSize = "5.1 MB", storeTagline = "Arcade game"),
    MUSIC("Synth", "Synth", "Media", isCoreApp = false, storeSize = "8.2 MB", storeTagline = "Beat pad & synth"),
    TICTACTOE("Tic-Tac-Toe", "XO", "Games", isCoreApp = false, storeSize = "2.9 MB", storeTagline = "Classic AI duel"),
    CLOCK("Clock", "Clock", "Tools", isCoreApp = false, storeSize = "3.1 MB", storeTagline = "Stopwatch & timer")
}

data class ApexWindowState(
    val id: String,
    val appId: ApexAppId,
    val title: String,
    val isMinimized: Boolean = false,
    val isMaximized: Boolean = true,
    val zIndex: Int = 1,
    val offsetX: Float = 16f,
    val offsetY: Float = 24f
)

data class FsEntry(
    val relativePath: String,
    val name: String,
    val isDirectory: Boolean,
    val sizeLabel: String,
    val modifiedDate: String,
    val lastModifiedMillis: Long = 0L,
    val isDeleted: Boolean = false
)

data class NotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val timestamp: String,
    val appId: ApexAppId
)

data class QuickSettingsState(
    val wifiEnabled: Boolean = true,
    val bluetoothEnabled: Boolean = true,
    val neonMotionEnabled: Boolean = true,
    val nightLightEnabled: Boolean = false,
    val airplaneMode: Boolean = false,
    val soundVolume: Float = 0.78f,
    val brightness: Float = 1.0f
)

data class ApexSettingsState(
    val isLightNeonMode: Boolean = false,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.OBSIDIAN_BLOOM,
    val glowIntensity: Float = 0.88f,
    val fastAnimations: Boolean = false,
    val windowsCursorEnabled: Boolean = true
)

data class SystemTelemetry(
    val cpuUsage: Int = 22,
    val ramUsagePercent: Int = 36,
    val gpuUsage: Int = 28,
    val fps: Int = 120,
    val cpuHistory: List<Float> = List(24) { 0.22f },
    val gpuHistory: List<Float> = List(24) { 0.26f }
)

data class TerminalEntry(
    val id: Long,
    val text: String,
    val isCommand: Boolean = false,
    val isAccent: Boolean = false,
    val isError: Boolean = false
)

enum class OverlayPanel {
    NONE,
    START_MENU,
    SEARCH,
    QUICK_SETTINGS,
    NOTIFICATIONS
}
