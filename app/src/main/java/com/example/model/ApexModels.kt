package com.example.model

enum class OsLifecycleStage {
    BOOTING,
    LOCKED,
    DESKTOP,
    SHUTTING_DOWN,
    POWERED_OFF
}

enum class WallpaperPreset(val displayName: String, val subtitle: String, val isLightBackdrop: Boolean) {
    OBSIDIAN_BLOOM("Crimson Obsidian Bloom", "White-Red Neon 3D Petals", false),
    ARCTIC_WHITE_BLOOM("Arctic White Bloom", "Porcelain Glass & Laser Red", true),
    CRIMSON_CYBER_GRID("Apex Horizon Grid", "Animated Neon Perspective", false),
    NEON_SILK_WAVE("Alabaster Laser Wave", "Live White-Red Light Ribbons", true)
}

enum class ApexAppId(
    val title: String,
    val shortLabel: String,
    val category: String,
    val pinnedToTaskbar: Boolean = false
) {
    THIS_PC("File Explorer", "This PC", "System", pinnedToTaskbar = true),
    TERMINAL("ApexTerm", "Terminal", "Developer", pinnedToTaskbar = true),
    NOTEPAD("Apex Notes", "Notes", "Productivity", pinnedToTaskbar = true),
    CALCULATOR("Calculator", "Calculator", "Utilities", pinnedToTaskbar = false),
    SETTINGS("Settings", "Settings", "System", pinnedToTaskbar = true),
    TASK_MANAGER("Task Manager", "Tasks", "System", pinnedToTaskbar = false),
    BROWSER("ApexEdge", "Browser", "Internet", pinnedToTaskbar = true),
    PAINT("Neon Studio", "Paint", "Creative", pinnedToTaskbar = false),
    RECYCLE_BIN("Recycle Bin", "Recycle Bin", "System", pinnedToTaskbar = false)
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

data class VirtualFile(
    val id: String,
    val name: String,
    val folder: String,
    val sizeLabel: String,
    val modifiedDate: String,
    val content: String,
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
    val fastAnimations: Boolean = false
)

data class SystemTelemetry(
    val cpuUsage: Int = 24,
    val ramUsagePercent: Int = 38,
    val gpuUsage: Int = 31,
    val fps: Int = 120,
    val cpuHistory: List<Float> = List(24) { 0.22f },
    val gpuHistory: List<Float> = List(24) { 0.28f }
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
