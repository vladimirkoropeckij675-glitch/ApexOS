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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.ApexOsEmblem
import com.example.ui.components.NeonLoadingSpinner
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonWhiteFrost
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OrbitronFontFamily

@Composable
fun BootScreen(
    onSkipBoot: () -> Unit
) {
    val emblemScale = remember { Animatable(0.6f) }
    var showBranding by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        emblemScale.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
        showBranding = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonCrimson.copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.44f),
                        radius = size.minDimension * 0.68f
                    ),
                    radius = size.minDimension * 0.68f,
                    center = Offset(size.width / 2f, size.height * 0.44f)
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ApexOsEmblem(
                modifier = Modifier
                    .size(132.dp)
                    .scale(emblemScale.value),
                animated = true,
                progress = emblemScale.value
            )

            Spacer(modifier = Modifier.height(26.dp))

            AnimatedVisibility(
                visible = showBranding,
                enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 3 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.os_name),
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        letterSpacing = 4.sp,
                        color = NeonWhitePure
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .width(104.dp)
                            .height(2.dp)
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
                            .background(Color(0xFF161018))
                            .border(1.dp, NeonCrimsonBright.copy(alpha = 0.7f), RoundedCornerShape(50))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(NeonCrimson),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "YouTube",
                                tint = NeonWhitePure,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = "by ApexMods",
                            fontFamily = OrbitronFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp,
                            color = NeonWhiteFrost
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            NeonLoadingSpinner(modifier = Modifier.size(42.dp))
        }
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
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        if (!isPoweredOff) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                NeonLoadingSpinner(modifier = Modifier.size(50.dp))
                Text(
                    text = "Shutting down",
                    fontFamily = OrbitronFontFamily,
                    fontSize = 16.sp,
                    color = NeonWhitePure,
                    letterSpacing = 1.2.sp
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(NeonCrimson.copy(alpha = 0.55f * glowPulse), Color.Transparent)
                                ),
                                radius = size.minDimension * 0.95f
                            )
                        }
                        .clip(CircleShape)
                        .background(Color(0xFF14141D))
                        .border(2.dp, Brush.linearGradient(listOf(NeonWhitePure, NeonCrimsonBright)), CircleShape)
                        .clickable(onClick = onPowerOn)
                        .testTag("power_on_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = stringResource(R.string.power_wake),
                        tint = NeonWhitePure,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Text(
                    text = "ApexOS",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    letterSpacing = 1.8.sp,
                    color = NeonWhitePure
                )
            }
        }
    }
}
