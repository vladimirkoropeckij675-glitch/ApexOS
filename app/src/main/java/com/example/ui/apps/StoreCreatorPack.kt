package com.example.ui.apps

import android.graphics.Bitmap
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonSuccess
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.OrbitronFontFamily
import java.io.ByteArrayOutputStream
import java.util.Locale

// ============================================================================
// 1. HTML / CSS LIVE CODE STUDIO (Side-by-Side Editor + Safe Preview)
// ============================================================================
@Composable
fun CodeStudioApp() {
    val palette = LocalApexNeonPalette.current
    var htmlCode by remember {
        mutableStateOf(
            """
            <html>
            <body style="background:#0B0B12;color:#fff;font-family:sans-serif;text-align:center;padding:24px;">
              <h2 style="color:#FF1744;letter-spacing:2px;">APEXOS HTML LAB</h2>
              <p>Live HTML &amp; CSS sandbox by <b>ApexMods</b></p>
              <div style="margin-top:14px;padding:12px;border:1px solid #FF3B5C;border-radius:12px;">
                Edit the code on the left and hit Run!
              </div>
            </body>
            </html>
            """.trimIndent()
        )
    }
    var renderedHtml by remember { mutableStateOf(htmlCode) }
    var renderVersion by remember { mutableIntStateOf(0) }

    Row(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Left: Code Editor
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0A0A12))
                .border(1.dp, NeonCrimsonBright.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("index.html", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = NeonCrimsonBright)
                Button(
                    onClick = {
                        renderedHtml = htmlCode
                        renderVersion++
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Run", fontSize = 11.sp)
                }
            }
            BasicTextField(
                value = htmlCode,
                onValueChange = { htmlCode = it },
                textStyle = TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 10.5.sp, color = NeonWhitePure, lineHeight = 14.sp),
                cursorBrush = SolidColor(NeonCrimsonBright),
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
        }

        // Right: Isolated Safe HTML Preview (JS disabled for pure HTML/CSS safety)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = false
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        loadDataWithBaseURL(null, renderedHtml, "text/html", "UTF-8", null)
                    }
                },
                update = { web ->
                    val _v = renderVersion
                    web.loadDataWithBaseURL(null, renderedHtml, "text/html", "UTF-8", null)
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// ============================================================================
// 2. APEX BOOSTER — REAL C:\ DISK ANALYZER & TRASH CLEANER
// ============================================================================
@Composable
fun BoosterDiskApp(
    usedBytes: Long,
    trashCount: Int,
    folderBreakdown: List<Pair<String, Long>>,
    onEmptyTrash: () -> Unit,
    onRefresh: () -> Unit
) {
    val palette = LocalApexNeonPalette.current
    var cleanedNotice by remember { mutableStateOf(false) }
    val maxBytes = (folderBreakdown.maxOfOrNull { it.second } ?: 1L).coerceAtLeast(1L)

    Row(
        modifier = Modifier.fillMaxSize().padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left: Storage Summary + Clean Action
        Column(
            modifier = Modifier
                .width(190.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.cardSurface)
                .border(1.dp, NeonCrimsonBright.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("DISK BOOSTER", fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NeonCrimsonBright)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format(Locale.US, "%.1f KB", usedBytes / 1024.0),
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = palette.textPrimary
                )
                Text("Used on Local Disk (C:)", fontSize = 10.sp, color = palette.textSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (cleanedNotice) "System optimized!" else "Trash: $trashCount items",
                    fontSize = 10.5.sp,
                    color = if (cleanedNotice) NeonSuccess else NeonCrimsonBright
                )
            }
            Button(
                onClick = {
                    onEmptyTrash()
                    onRefresh()
                    cleanedNotice = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Boost & Clean", fontSize = 11.sp)
            }
        }

        // Right: Live Folder Breakdown Bars
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            items(folderBreakdown) { (name, bytes) ->
                val frac = (bytes.toFloat() / maxBytes.toFloat()).coerceIn(0.06f, 1f)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.cardSurface)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("C:\\$name", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = palette.textPrimary)
                        Text(String.format(Locale.US, "%.1f KB", bytes / 1024.0), fontSize = 10.sp, color = NeonCrimsonBright)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(palette.neonWhiteBorder.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(frac)
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(listOf(NeonCrimson, NeonCrimsonBright, NeonWhitePure)))
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// 3. PIXEL ART STUDIO (16x16 Sprite Editor with Real PNG Save to C:\Pictures)
// ============================================================================
@Composable
fun PixelArtApp(
    onSavePngToDisk: (String, ByteArray) -> Unit
) {
    val palette = LocalApexNeonPalette.current
    val gridN = 12
    val cells = remember { mutableStateListOf(*Array(gridN * gridN) { Color(0xFF14141F) }) }
    val swatches = remember {
        listOf(
            NeonCrimsonBright,
            NeonWhitePure,
            Color(0xFF00E5FF),
            Color(0xFFFFD54F),
            Color(0xFF00E676),
            Color(0xFFD500F9),
            Color(0xFFFF6D00),
            Color(0xFF14141F)
        )
    }
    var selectedColor by remember { mutableStateOf(NeonCrimsonBright) }
    var savedMsg by remember { mutableStateOf("") }

    fun exportSprite() {
        val scale = 16
        val bmp = Bitmap.createBitmap(gridN * scale, gridN * scale, Bitmap.Config.ARGB_8888)
        for (r in 0 until gridN) for (c in 0 until gridN) {
            val argb = cells[r * gridN + c].toArgb()
            for (dy in 0 until scale) for (dx in 0 until scale) {
                bmp.setPixel(c * scale + dx, r * scale + dy, argb)
            }
        }
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        val fileName = "Pictures/sprite_${System.currentTimeMillis() % 10000}.png"
        onSavePngToDisk(fileName, out.toByteArray())
        savedMsg = "Saved C:\\$fileName"
    }

    Row(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: 12x12 Pixel Grid
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF090910))
                .border(1.2.dp, NeonCrimsonBright.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                .padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(1.5.dp)
        ) {
            for (r in 0 until gridN) {
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                    for (c in 0 until gridN) {
                        val idx = r * gridN + c
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(cells[idx])
                                .clickable { cells[idx] = selectedColor }
                        )
                    }
                }
            }
        }

        // Right: Palette & Actions
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Text("PIXEL STUDIO", fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = palette.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                swatches.forEach { sw ->
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(sw)
                            .border(
                                width = if (selectedColor == sw) 2.2.dp else 1.dp,
                                color = if (selectedColor == sw) NeonWhitePure else palette.neonWhiteBorder.copy(alpha = 0.4f),
                                shape = CircleShape
                            )
                            .clickable { selectedColor = sw }
                    )
                }
            }
            if (savedMsg.isNotEmpty()) {
                Text(savedMsg, fontSize = 10.sp, color = NeonSuccess)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { exportSprite() },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                    shape = RoundedCornerShape(9.dp)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Save PNG", fontSize = 11.sp)
                }
                OutlinedButton(
                    onClick = {
                        for (i in cells.indices) cells[i] = Color(0xFF14141F)
                        savedMsg = ""
                    },
                    shape = RoundedCornerShape(9.dp)
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear", fontSize = 11.sp)
                }
            }
        }
    }
}
