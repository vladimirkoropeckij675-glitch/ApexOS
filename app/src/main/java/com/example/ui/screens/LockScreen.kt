package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ApexSettingsState
import com.example.ui.components.AnimatedNeonWallpaper
import com.example.ui.components.ApexOsEmblem
import com.example.ui.components.NeonLoadingSpinner
import com.example.ui.components.neonBorderBrush
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.OrbitronFontFamily
import kotlinx.coroutines.delay

@Composable
fun LockScreen(
    formattedTime: String,
    formattedDate: String,
    settings: ApexSettingsState,
    neonMotionEnabled: Boolean,
    onSignIn: () -> Unit,
    onRestart: () -> Unit,
    onShutDown: () -> Unit
) {
    val palette = LocalApexNeonPalette.current
    var showLoginCard by remember { mutableStateOf(false) }
    var isSigningIn by remember { mutableStateOf(false) }

    LaunchedEffect(isSigningIn) {
        if (isSigningIn) {
            delay(550L)
            onSignIn()
        }
    }

    val chevronTransition = rememberInfiniteTransition(label = "lock_chevron")
    val chevronOffset by chevronTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "chevron_offset"
    )

    val scrimColor = if (settings.wallpaperPreset.isLightBackdrop) {
        if (showLoginCard) Color(0x88FFFFFF) else Color(0x28FFFFFF)
    } else {
        if (showLoginCard) Color(0xAA06060B) else Color(0x4406060B)
    }

    val heroInk = if (settings.wallpaperPreset.isLightBackdrop) Color(0xFF101119) else NeonWhitePure
    val heroSubInk = if (settings.wallpaperPreset.isLightBackdrop) Color(0xFF3A3E50) else Color(0xFFD7DBE8)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(showLoginCard) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -24f && !showLoginCard) showLoginCard = true
                    else if (dragAmount > 32f && showLoginCard && !isSigningIn) showLoginCard = false
                }
            }
            .testTag("lock_screen")
    ) {
        AnimatedNeonWallpaper(
            preset = settings.wallpaperPreset,
            neonMotionEnabled = neonMotionEnabled,
            glowIntensity = settings.glowIntensity
        )

        Box(modifier = Modifier.fillMaxSize().background(scrimColor))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Minimal Top Status Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.glassSurfaceStrong)
                        .border(1.dp, neonBorderBrush(true), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    ApexOsEmblem(modifier = Modifier.size(16.dp), animated = false)
                    Text(
                        text = "ApexOS",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = palette.textPrimary
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.glassSurface)
                        .border(1.dp, palette.neonWhiteBorder, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Wifi, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(15.dp))
                    Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(15.dp))
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            AnimatedContent(
                targetState = showLoginCard,
                transitionSpec = {
                    (fadeIn(tween(320)) + slideInVertically(tween(320)) { it / 5 } + scaleIn(tween(320), initialScale = 0.94f)) togetherWith
                        (fadeOut(tween(220)) + slideOutVertically(tween(220)) { -it / 6 })
                },
                label = "lock_to_signin"
            ) { showingLogin ->
                if (!showingLogin) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                            .clickable { showLoginCard = true },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = formattedTime.ifEmpty { "09:30" },
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 74.sp,
                            letterSpacing = 3.sp,
                            color = heroInk
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = formattedDate.ifEmpty { "Wednesday, December 2" },
                            style = MaterialTheme.typography.titleMedium,
                            color = heroSubInk
                        )
                        Spacer(modifier = Modifier.height(54.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Unlock",
                            tint = NeonCrimsonBright,
                            modifier = Modifier
                                .size(34.dp)
                                .offset(y = chevronOffset.dp)
                                .testTag("lock_unlock_trigger")
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 340.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(palette.glassSurfaceStrong)
                            .border(1.4.dp, neonBorderBrush(true), RoundedCornerShape(28.dp))
                            .padding(horizontal = 26.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .drawBehind {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            listOf(NeonCrimson.copy(alpha = 0.55f), Color.Transparent)
                                        ),
                                        radius = size.minDimension * 0.72f
                                    )
                                }
                                .clip(CircleShape)
                                .border(2.2.dp, neonBorderBrush(true), CircleShape)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_apexmods_avatar_1796146294293),
                                contentDescription = "ApexMods",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = stringResource(R.string.os_author),
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            letterSpacing = 1.4.sp,
                            color = palette.textPrimary
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "ApexOS • YouTube",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCrimsonBright
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        if (isSigningIn) {
                            NeonLoadingSpinner(modifier = Modifier.size(34.dp))
                        } else {
                            Button(
                                onClick = { isSigningIn = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("sign_in_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure)
                            ) {
                                Text(
                                    text = stringResource(R.string.lock_sign_in),
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "by ApexMods",
                    style = MaterialTheme.typography.labelMedium,
                    color = heroSubInk
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onRestart,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(palette.glassSurface)
                            .border(1.dp, palette.neonWhiteBorder, CircleShape)
                            .testTag("lock_restart_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.power_restart), tint = palette.textPrimary, modifier = Modifier.size(20.dp))
                    }
                    IconButton(
                        onClick = onShutDown,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(palette.glassSurface)
                            .border(1.dp, NeonCrimsonBright.copy(alpha = 0.7f), CircleShape)
                            .testTag("lock_shutdown_button")
                    ) {
                        Icon(Icons.Rounded.PowerSettingsNew, contentDescription = stringResource(R.string.power_shutdown), tint = NeonCrimsonBright, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}
