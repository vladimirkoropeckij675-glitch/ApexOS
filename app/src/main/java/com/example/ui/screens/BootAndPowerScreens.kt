package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.ApexOsEmblem
import com.example.ui.components.NeonLoadingSpinner
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonWhiteFrost
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OrbitronFontFamily
import kotlinx.coroutines.delay

@Composable
fun BootScreen(
    onSkipBoot: () -> Unit
) {
    val emblemScale = remember { Animatable(0.55f) }
    val bootProgress = remember { Animatable(0f) }
    var showBranding by remember { mutableStateOf(false) }
    var statusIndex by remember { mutableIntStateOf(0) }

    val bootMessages = remember {
        listOf(
            "Initializing ApexNT Kernel v11.4...",
            "Loading White & Red Neon Compositor...",
            "Mounting ApexMods System Core...",
            "Starting Fluent Desktop Shell..."
        )
    }

    LaunchedEffect(Unit) {
        emblemScale.animateTo(1f, animationSpec = tween(750, easing = FastOutSlowInEasing))
        showBranding = true
    }

    LaunchedEffect(Unit) {
        bootProgress.animateTo(1f, animationSpec = tween(2900, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(Unit) {
        for (i in bootMessages.indices) {
            statusIndex = i
            delay(680L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonCrimson.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height * 0.42f),
                        radius = size.minDimension * 0.72f
                    ),
                    radius = size.minDimension * 0.72f,
                    center = Offset(size.width / 2f, size.height * 0.42f)
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onSkipBoot
            )
            .safeDrawingPadding()
            .padding(24.dp)
            .testTag("boot_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ApexOsEmblem(
                modifier = Modifier
                    .size(136.dp)
                    .scale(emblemScale.value),
                animated = true,
                progress = emblemScale.value
            )

            Spacer(modifier = Modifier.height(28.dp))

            AnimatedVisibility(
                visible = showBranding,
                enter = fadeIn(tween(550)) + slideInVertically(tween(550)) { it / 3 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.os_name),
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 38.sp,
                        letterSpacing = 4.sp,
                        color = NeonWhitePure
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(2.5.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, NeonCrimsonBright, NeonWhitePure, NeonCrimsonBright, Color.Transparent)
                                )
                            )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF171018))
                            .border(
                                1.dp,
                                Brush.horizontalGradient(listOf(NeonCrimsonBright, NeonWhitePure.copy(alpha = 0.75f))),
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 16.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(NeonCrimson),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "YouTube creator badge",
                                tint = NeonWhitePure,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = "BY APEXMODS • YOUTUBE",
                            fontFamily = OrbitronFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.4.sp,
                            color = NeonWhiteFrost
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            NeonLoadingSpinner(modifier = Modifier.size(44.dp))

            Spacer(modifier = Modifier.height(22.dp))

            // Glowing progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF20202C))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(bootProgress.value)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(listOf(NeonCrimson, NeonCrimsonBright, NeonWhitePure))
                        )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = bootMessages[statusIndex],
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                color = Color(0xFFB7BAC9),
                textAlign = TextAlign.Center
            )
        }

        Text(
            text = "Tap anywhere to continue",
            style = MaterialTheme.typography.labelMedium,
            color = Color(0x66FFFFFF),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        )
    }
}

@Composable
fun ShutdownScreen(
    isPoweredOff: Boolean,
    onPowerOn: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "power_btn_pulse")
    val glowPulse by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        if (!isPoweredOff) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                NeonLoadingSpinner(modifier = Modifier.size(54.dp))
                Text(
                    text = "Shutting down ApexOS...",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                    color = NeonWhitePure,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "ApexMods Neon Edition",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0x99FFFFFF)
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(
                                        NeonCrimson.copy(alpha = 0.55f * glowPulse),
                                        Color.Transparent
                                    )
                                ),
                                radius = size.minDimension * 0.95f
                            )
                        }
                        .clip(CircleShape)
                        .background(Color(0xFF14141D))
                        .border(
                            2.dp,
                            Brush.linearGradient(listOf(NeonWhitePure, NeonCrimsonBright)),
                            CircleShape
                        )
                        .clickable(onClick = onPowerOn)
                        .testTag("power_on_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = stringResource(R.string.power_wake),
                        tint = NeonWhitePure,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.power_wake),
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    letterSpacing = 1.5.sp,
                    color = NeonWhitePure
                )

                Text(
                    text = "Created by ApexMods • YouTube",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0x88FFFFFF)
                )
            }
        }
    }
}
