package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ApexAppId
import com.example.ui.components.ApexAppIconBadge
import com.example.ui.components.neonBorderBrush
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.OrbitronFontFamily

@Composable
fun ApexStoreApp(
    installedOptionalApps: Set<ApexAppId>,
    installingAppId: ApexAppId?,
    installProgress: Float,
    onInstallApp: (ApexAppId) -> Unit,
    onUninstallApp: (ApexAppId) -> Unit,
    onOpenApp: (ApexAppId) -> Unit
) {
    val palette = LocalApexNeonPalette.current
    val categories = remember { listOf("All", "Games", "Media", "Creative", "Tools", "Dev", "System") }
    var selectedCategory by remember { mutableStateOf("All") }

    val catalog = remember {
        listOf(
            ApexAppId.SNAKE,
            ApexAppId.MUSIC,
            ApexAppId.TICTACTOE,
            ApexAppId.CLOCK,
            ApexAppId.PAINT,
            ApexAppId.TASK_MANAGER,
            ApexAppId.PYTHON,
            ApexAppId.BROWSER
        )
    }

    val filtered = remember(selectedCategory) {
        if (selectedCategory == "All") catalog else catalog.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Store Hero Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.horizontalGradient(listOf(NeonCrimson.copy(alpha = 0.25f), palette.cardSurface)))
                .border(1.2.dp, neonBorderBrush(true), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "APEXSTORE",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 1.5.sp,
                    color = palette.textPrimary
                )
                Text(
                    text = "by ApexMods",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCrimsonBright
                )
            }
            Text(
                text = "${installedOptionalApps.size + 2} installed",
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary
            )
        }

        // Category Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCrimson,
                        selectedLabelColor = NeonWhitePure,
                        labelColor = palette.textPrimary
                    )
                )
            }
        }

        // App Catalog List
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.name }) { app ->
                val isInstalled = app.isCoreApp || app in installedOptionalApps
                val isInstalling = installingAppId == app

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.cardSurface)
                        .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ApexAppIconBadge(appId = app, size = 44.dp, iconSize = 22.dp, highlighted = isInstalled)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Text(
                                text = "${app.storeTagline.ifEmpty { app.category }} • ${app.storeSize}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }

                        if (isInstalling) {
                            Text(
                                text = "${(installProgress * 100).toInt()}%",
                                fontFamily = OrbitronFontFamily,
                                fontSize = 12.sp,
                                color = NeonCrimsonBright
                            )
                        } else if (isInstalled) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = { onOpenApp(app) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.glassSurfaceStrong,
                                        contentColor = palette.textPrimary
                                    )
                                ) {
                                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Open")
                                }
                                if (!app.isCoreApp) {
                                    IconButton(onClick = { onUninstallApp(app) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Uninstall ${app.title}",
                                            tint = NeonCrimsonBright
                                        )
                                    }
                                }
                            }
                        } else {
                            Button(
                                onClick = { onInstallApp(app) },
                                enabled = installingAppId == null,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonCrimson,
                                    contentColor = NeonWhitePure
                                )
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Get")
                            }
                        }
                    }

                    if (isInstalling) {
                        LinearProgressIndicator(
                            progress = { installProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(50)),
                            color = NeonCrimsonBright,
                            trackColor = palette.neonWhiteBorder.copy(alpha = 0.25f)
                        )
                    }
                }
            }
        }
    }
}
