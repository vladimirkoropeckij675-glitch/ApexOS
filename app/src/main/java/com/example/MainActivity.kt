package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.OsLifecycleStage
import com.example.ui.components.WindowsCursorContainer
import com.example.ui.screens.BootScreen
import com.example.ui.screens.DesktopScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.ShutdownScreen
import com.example.ui.theme.ApexOSTheme
import com.example.ui.theme.ObsidianVoid
import com.example.viewmodel.ApexOsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            ApexOsRoot(activity = this)
        }
    }
}

@Composable
private fun ApexOsRoot(
    activity: ComponentActivity,
    viewModel: ApexOsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val useLightBars = uiState.lifecycleStage in listOf(OsLifecycleStage.LOCKED, OsLifecycleStage.DESKTOP) &&
        uiState.settings.wallpaperPreset.isLightBackdrop
    val view = LocalView.current

    LaunchedEffect(useLightBars) {
        val controller = WindowCompat.getInsetsController(activity.window, view)
        controller.isAppearanceLightStatusBars = useLightBars
        controller.isAppearanceLightNavigationBars = useLightBars
    }

    val showCursor = uiState.settings.windowsCursorEnabled &&
        uiState.lifecycleStage in listOf(OsLifecycleStage.LOCKED, OsLifecycleStage.DESKTOP)

    ApexOSTheme(
        isLightNeonMode = uiState.settings.isLightNeonMode,
        glowIntensity = uiState.settings.glowIntensity
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = ObsidianVoid
        ) {
            WindowsCursorContainer(
                enabled = showCursor,
                showTrackpad = uiState.lifecycleStage == OsLifecycleStage.DESKTOP && uiState.trackpadVisible,
                onCloseTrackpad = viewModel::toggleTrackpad,
                colorPreset = uiState.settings.cursorColorPreset,
                cursorScale = uiState.settings.cursorScale,
                cursorOffsetDp = uiState.settings.cursorOffsetDp,
                trailEnabled = uiState.settings.cursorTrailEnabled,
                onPointerDown = viewModel::playUiClickSound
            ) {
                AnimatedContent(
                    targetState = uiState.lifecycleStage,
                    transitionSpec = {
                        (fadeIn(tween(380)) + scaleIn(tween(380), initialScale = 0.97f)) togetherWith
                            fadeOut(tween(240))
                    },
                    label = "apex_os_lifecycle"
                ) { stage ->
                    when (stage) {
                        OsLifecycleStage.BOOTING -> BootScreen(
                            onSkipBoot = viewModel::skipBootToLock
                        )
                        OsLifecycleStage.LOCKED -> LockScreen(
                            formattedTime = uiState.formattedTime,
                            formattedDate = uiState.formattedDate,
                            settings = uiState.settings,
                            neonMotionEnabled = uiState.quickSettings.neonMotionEnabled,
                            onSignIn = viewModel::signInToDesktop,
                            onRestart = viewModel::restartSystem,
                            onShutDown = viewModel::shutDownSystem
                        )
                        OsLifecycleStage.DESKTOP -> DesktopScreen(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                        OsLifecycleStage.SHUTTING_DOWN -> ShutdownScreen(
                            isPoweredOff = false,
                            onPowerOn = viewModel::startBootSequence
                        )
                        OsLifecycleStage.POWERED_OFF -> ShutdownScreen(
                            isPoweredOff = true,
                            onPowerOn = viewModel::startBootSequence
                        )
                    }
                }
            }
        }
    }
}
