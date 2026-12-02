package com.example.model

import androidx.compose.ui.graphics.Color

enum class OsLifecycleStage {
    BOOTING,
    LOCKED,
    DESKTOP,
    SHUTTING_DOWN,
    POWERED_OFF
}

enum class WallpaperPreset(val displayName: String, val isLightBackdrop: Boolean) {
    APEX_WIDE_SILK("Crimson Ribbon", false),
    OBSIDIAN_BLOOM("Obsidian Bloom", false),
    ARCTIC_WHITE_BLOOM("Arctic White", true),
    CRIMSON_CYBER_GRID("Horizon Grid", false),
    NEON_SILK_WAVE("White Wave", true)
}

enum class CursorColorPreset(
    val label: String,
    val fillColor: Color,
    val strokeColor: Color,
    val glowColor: Color,
    val isRainbow: Boolean = false
) {
    WHITE_RED("White Red", Color(0xFFFFFFFF), Color(0xFFFF1744), Color(0xFFFF1744)),
    RAINBOW("Rainbow", Color(0xFFFFFFFF), Color(0xFFFF1744), Color(0xFF00E5FF), isRainbow = true),
    CRIMSON_WHITE("Crimson", Color(0xFFFF1744), Color(0xFFFFFFFF), Color(0xFFFF3B5C)),
    PURE_WHITE("Arctic", Color(0xFFFFFFFF), Color(0xFF181924), Color(0xFFFFFFFF)),
    CYBER_CYAN("Cyan", Color(0xFFFFFFFF), Color(0xFF00E5FF), Color(0xFF00E5FF)),
    ELECTRIC_PURPLE("Violet", Color(0xFFFFFFFF), Color(0xFFD500F9), Color(0xFFD500F9)),
    HOT_PINK("Plasma", Color(0xFFFFFFFF), Color(0xFFFF4081), Color(0xFFFF4081)),
    NEON_GOLD("Gold", Color(0xFFFFFFFF), Color(0xFFFFD54F), Color(0xFFFFC107)),
    SOLAR_ORANGE("Solar", Color(0xFFFFFFFF), Color(0xFFFF6D00), Color(0xFFFF6D00)),
    NEON_GREEN("Matrix", Color(0xFFFFFFFF), Color(0xFF00E676), Color(0xFF00E676)),
    TOXIC_LIME("Lime", Color(0xFFFFFFFF), Color(0xFFC6FF00), Color(0xFFC6FF00)),
    ICE_BLUE("Cobalt", Color(0xFFFFFFFF), Color(0xFF2979FF), Color(0xFF2979FF)),
    ROSE_GOLD("Rose", Color(0xFFFFF0F3), Color(0xFFFF80AB), Color(0xFFFF80AB)),
    STEALTH_BLACK("Stealth", Color(0xFF0E0E15), Color(0xFFFF2A4B), Color(0xFFFF1744))
}

enum class WindowSnapMode {
    FLOATING,
    MAXIMIZED,
    SNAP_LEFT,
    SNAP_RIGHT
}

enum class ApexAppId(
    val title: String,
    val shortLabel: String,
    val category: String,
    val pinnedToTaskbar: Boolean = false,
    val isCoreApp: Boolean = true,
    val showOnDesktop: Boolean = true,
    val storeSize: String = "4.2 MB",
    val storeTagline: String = ""
) {
    THIS_PC("This PC", "This PC", "System", pinnedToTaskbar = true, isCoreApp = true),
    BROWSER("Browser", "Browser", "Web", pinnedToTaskbar = true, isCoreApp = true, storeSize = "18 MB", storeTagline = "Multi-tab web"),
    APEX_STORE("ApexStore", "Store", "Store", pinnedToTaskbar = true, isCoreApp = true),
    PYTHON("Python", "Python", "Dev", pinnedToTaskbar = true, isCoreApp = true, storeSize = "12 MB", storeTagline = "Python 3 IDE"),
    TERMINAL("Terminal", "CMD", "Dev", pinnedToTaskbar = true, isCoreApp = true),
    NOTEPAD("Notes", "Notes", "Tools", pinnedToTaskbar = false, isCoreApp = true),
    CALCULATOR("Calculator", "Calc", "Tools", pinnedToTaskbar = false, isCoreApp = true),
    SETTINGS("Settings", "Settings", "System", pinnedToTaskbar = false, isCoreApp = true),
    RECYCLE_BIN("Trash", "Trash", "System", pinnedToTaskbar = false, isCoreApp = true),
    EXE_RUNNER("EXE Runtime", "EXE", "System", pinnedToTaskbar = false, isCoreApp = true, showOnDesktop = false),

    // Installable ApexStore Apps & Games
    PAINT("Paint", "Paint", "Creative", isCoreApp = false, storeSize = "6.4 MB", storeTagline = "Glow canvas"),
    PIXEL_ART("Pixel", "Pixel", "Creative", isCoreApp = false, storeSize = "4.1 MB", storeTagline = "16x16 sprite studio"),
    TASK_MANAGER("Tasks", "Tasks", "System", isCoreApp = false, storeSize = "3.8 MB", storeTagline = "CPU & GPU monitor"),
    BOOSTER("Booster", "Booster", "System", isCoreApp = false, storeSize = "3.5 MB", storeTagline = "C: disk analyzer"),
    CODE_STUDIO("HTML Lab", "HTML", "Dev", isCoreApp = false, storeSize = "5.4 MB", storeTagline = "Live HTML/CSS preview"),
    VAULT("Vault", "Vault", "Dev", isCoreApp = false, storeSize = "3.2 MB", storeTagline = "PassGen & SHA-256"),
    BLOCKS("Blocks", "Blocks", "Games", isCoreApp = false, storeSize = "4.8 MB", storeTagline = "Neon falling puzzle"),
    BREAKOUT("Breaker", "Brick", "Games", isCoreApp = false, storeSize = "4.3 MB", storeTagline = "Neon brick smash"),
    PONG("Pong", "Pong", "Games", isCoreApp = false, storeSize = "3.7 MB", storeTagline = "Neon AI duel"),
    SNAKE("Snake", "Snake", "Games", isCoreApp = false, storeSize = "5.1 MB", storeTagline = "Arcade classic"),
    GAME_2048("2048", "2048", "Games", isCoreApp = false, storeSize = "4.6 MB", storeTagline = "Number puzzle"),
    MINESWEEPER("Minesweeper", "Mines", "Games", isCoreApp = false, storeSize = "3.9 MB", storeTagline = "PC classic"),
    FLAPPY("Flappy", "Flappy", "Games", isCoreApp = false, storeSize = "5.8 MB", storeTagline = "Tap runner"),
    MEMORY("Memory", "Memory", "Games", isCoreApp = false, storeSize = "3.4 MB", storeTagline = "Card match"),
    TICTACTOE("Tic-Tac-Toe", "XO", "Games", isCoreApp = false, storeSize = "2.9 MB", storeTagline = "AI duel"),
    MUSIC("Synth", "Synth", "Media", isCoreApp = false, storeSize = "8.2 MB", storeTagline = "Audio synth pad"),
    CLOCK("Clock", "Clock", "Tools", isCoreApp = false, storeSize = "3.1 MB", storeTagline = "Timer & stopwatch"),
    CALENDAR("Calendar", "Calendar", "Tools", isCoreApp = false, storeSize = "3.6 MB", storeTagline = "Schedule & notes"),
    CONVERTER("Converter", "Convert", "Tools", isCoreApp = false, storeSize = "2.7 MB", storeTagline = "Units & Hex/Bin"),
    STICKY_NOTES("Sticky", "Sticky", "Tools", isCoreApp = false, storeSize = "2.4 MB", storeTagline = "Quick desktop notes")
}

data class ApexWindowState(
    val id: String,
    val appId: ApexAppId,
    val title: String,
    val isMinimized: Boolean = false,
    val snapMode: WindowSnapMode = WindowSnapMode.FLOATING,
    val zIndex: Int = 1,
    val offsetX: Float = 86f,
    val offsetY: Float = 10f,
    val widthFraction: Float = 0.64f,
    val heightFraction: Float = 0.82f
) {
    val isMaximized: Boolean get() = snapMode == WindowSnapMode.MAXIMIZED
}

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
    val soundVolume: Float = 0.80f,
    val brightness: Float = 1.0f
)

data class ApexSettingsState(
    val isLightNeonMode: Boolean = false,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.APEX_WIDE_SILK,
    val glowIntensity: Float = 0.88f,
    val fastAnimations: Boolean = false,
    val windowsCursorEnabled: Boolean = true,
    val cursorColorPreset: CursorColorPreset = CursorColorPreset.WHITE_RED,
    val cursorScale: Float = 0.95f,
    val cursorOffsetDp: Float = 28f,
    val cursorTrailEnabled: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val showDesktopWidget: Boolean = true,
    val compactIcons: Boolean = true,
    val uiScale: Float = 0.88f
)

data class SystemTelemetry(
    val cpuUsage: Int = 20,
    val ramUsagePercent: Int = 34,
    val gpuUsage: Int = 26,
    val fps: Int = 120,
    val cpuHistory: List<Float> = List(24) { 0.20f },
    val gpuHistory: List<Float> = List(24) { 0.24f }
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
    TASK_VIEW,
    QUICK_SETTINGS,
    NOTIFICATIONS
}
