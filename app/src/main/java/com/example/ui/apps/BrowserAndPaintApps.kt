package com.example.ui.apps

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.InvertColors
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ApexAppId
import com.example.ui.components.ApexOsEmblem
import com.example.ui.components.neonBorderBrush
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonCrimsonSoft
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.OrbitronFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BrowserApp(
    currentUrl: String,
    isSubscribed: Boolean,
    onNavigate: (String) -> Unit,
    onToggleSubscribe: () -> Unit,
    onOpenApp: (ApexAppId) -> Unit
) {
    val palette = LocalApexNeonPalette.current
    val bookmarks = remember {
        listOf(
            "apex://home" to "Portal",
            "youtube.com/@ApexMods" to "ApexMods YT",
            "apex://neon-lab" to "Neon Lab"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Address Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(palette.cardSurface)
                .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.5f), RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Public, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(18.dp))
            Text(
                text = currentUrl,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.Home,
                contentDescription = "Home portal",
                tint = palette.textSecondary,
                modifier = Modifier
                    .size(18.dp)
                    .clickable { onNavigate("apex://home") }
            )
        }

        // Bookmark Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            bookmarks.forEach { (url, label) ->
                FilterChip(
                    selected = currentUrl == url,
                    onClick = { onNavigate(url) },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCrimson,
                        selectedLabelColor = NeonWhitePure,
                        labelColor = palette.textPrimary
                    )
                )
            }
        }

        // Page Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(palette.cardSurface)
                .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
        ) {
            when (currentUrl) {
                "youtube.com/@ApexMods" -> ApexModsChannelPage(
                    isSubscribed = isSubscribed,
                    onToggleSubscribe = onToggleSubscribe
                )
                "apex://neon-lab" -> NeonShaderLabPage()
                else -> ApexPortalHomePage(
                    onOpenYouTube = { onNavigate("youtube.com/@ApexMods") },
                    onOpenLab = { onNavigate("apex://neon-lab") },
                    onOpenApp = onOpenApp
                )
            }
        }
    }
}

@Composable
private fun ApexPortalHomePage(
    onOpenYouTube: () -> Unit,
    onOpenLab: () -> Unit,
    onOpenApp: (ApexAppId) -> Unit
) {
    val palette = LocalApexNeonPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ApexOsEmblem(modifier = Modifier.size(66.dp))
        Text(
            text = "APEXEDGE PORTAL",
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            letterSpacing = 1.8.sp,
            color = palette.textPrimary
        )
        Text(
            text = "Official companion browser for ApexOS 11 Neon Edition by ApexMods.",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary
        )

        // Featured Creator Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(listOf(NeonCrimson.copy(alpha = 0.22f), palette.glassSurface))
                )
                .border(1.2.dp, neonBorderBrush(true), RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenYouTube)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.img_apexmods_avatar_1796146294293),
                contentDescription = "ApexMods",
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, NeonCrimsonBright, CircleShape),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f)) {
                Text("ApexMods on YouTube", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Text("Explore custom OS builds, neon UI packs & mods", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = NeonCrimsonBright)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onOpenLab,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Neon Lab")
            }
            Button(
                onClick = { onOpenApp(ApexAppId.SETTINGS) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.glassSurfaceStrong,
                    contentColor = palette.textPrimary
                )
            ) {
                Text("Themes")
            }
        }
    }
}

@Composable
private fun ApexModsChannelPage(
    isSubscribed: Boolean,
    onToggleSubscribe: () -> Unit
) {
    val palette = LocalApexNeonPalette.current
    val featuredVideos = remember {
        listOf(
            Triple("ApexOS 11 White & Red Neon Edition — Full Tour", "42K views • Featured", "12:04"),
            Triple("Building a Custom Neon Fluent Desktop Shell", "28K views • 3 days ago", "09:41"),
            Triple("Top 10 Animated Windows 11 Mod Concepts", "64K views • 2 weeks ago", "14:18")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Channel Header Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF17080E), Color(0xFF2B0915))))
                .border(1.2.dp, neonBorderBrush(true), RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.img_apexmods_avatar_1796146294293),
                contentDescription = "ApexMods YouTube avatar",
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .border(2.dp, NeonWhitePure, CircleShape),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ApexMods",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = NeonWhitePure
                )
                Text("@ApexMods • Official Creator", style = MaterialTheme.typography.labelMedium, color = NeonCrimsonSoft)
                Text("Author of ApexOS 11 Neon", style = MaterialTheme.typography.bodySmall, color = Color(0xCCFFFFFF))
            }
        }

        Button(
            onClick = onToggleSubscribe,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isSubscribed) palette.glassSurfaceStrong else NeonCrimson,
                contentColor = if (isSubscribed) palette.textPrimary else NeonWhitePure
            )
        ) {
            Icon(
                imageVector = if (isSubscribed) Icons.Rounded.NotificationsActive else Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isSubscribed) "Subscribed to ApexMods" else "Subscribe to ApexMods",
                fontWeight = FontWeight.Bold
            )
        }

        Text("Featured Uploads", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)

        featuredVideos.forEach { (title, meta, duration) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.glassSurface)
                    .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 78.dp, height = 50.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(NeonCrimson, Color(0xFF1A0912)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = NeonWhitePure, modifier = Modifier.size(26.dp))
                    Text(
                        text = duration,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = NeonWhitePure,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(3.dp)
                            .background(Color(0xAA000000), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(meta, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun NeonShaderLabPage() {
    val transition = rememberInfiniteTransition(label = "neon_lab")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(5500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lab_angle"
    )
    var ringCount by remember { mutableStateOf(5) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07070C))
            .clickable { ringCount = if (ringCount >= 8) 3 else ringCount + 1 }
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "NEON GEOMETRY LAB • TAP TO MORPH ($ringCount RINGS)",
            fontFamily = OrbitronFontFamily,
            fontSize = 11.sp,
            color = NeonCrimsonBright
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = minOf(size.width, size.height) * 0.42f
            for (r in 1..ringCount) {
                val radius = maxR * r / ringCount
                val path = Path()
                val sides = 4 + (r % 3) * 2
                val rot = (angle * (if (r % 2 == 0) 1f else -1f) + r * 22f) * PI / 180.0
                for (i in 0..sides) {
                    val theta = rot + (2.0 * PI * i / sides)
                    val x = cx + radius * cos(theta).toFloat()
                    val y = cy + radius * sin(theta).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                val color = if (r % 2 == 0) NeonWhitePure else NeonCrimsonBright
                drawPath(path, color = color.copy(alpha = 0.24f), style = Stroke(width = 14f))
                drawPath(path, color = color, style = Stroke(width = 3.2f))
            }
        }
        Text(
            text = "ApexOS Real-Time Vector Neon Engine",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xAAFFFFFF)
        )
    }
}

private data class NeonStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float
)

@Composable
fun PaintApp() {
    val palette = LocalApexNeonPalette.current
    val brushColors = remember {
        listOf(
            NeonCrimsonBright,
            NeonWhitePure,
            NeonCrimsonSoft,
            Color(0xFFFF003C),
            Color(0xFFDDE6F5)
        )
    }
    var selectedColor by remember { mutableStateOf(NeonCrimsonBright) }
    var brushSize by remember { mutableFloatStateOf(9f) }
    var darkCanvas by remember { mutableStateOf(true) }
    val strokes = remember { mutableStateListOf<NeonStroke>() }
    var activePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Brush Controls Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.cardSurface)
                .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                brushColors.forEach { color ->
                    val isSelected = selectedColor == color
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 28.dp else 22.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) NeonCrimsonBright else Color(0x66888888),
                                shape = CircleShape
                            )
                            .clickable { selectedColor = color }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { brushSize = if (brushSize >= 18f) 6f else brushSize + 4f }) {
                    Text(
                        text = "${brushSize.toInt()}px",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = NeonCrimsonBright
                    )
                }
                IconButton(onClick = { darkCanvas = !darkCanvas }) {
                    Icon(Icons.Rounded.InvertColors, contentDescription = "Toggle canvas backdrop", tint = palette.textPrimary)
                }
                IconButton(onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) }) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo stroke", tint = palette.textPrimary)
                }
                IconButton(onClick = { strokes.clear() }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear canvas", tint = NeonCrimsonBright)
                }
            }
        }

        // Interactive Neon Drawing Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(if (darkCanvas) Color(0xFF07070C) else Color(0xFFF9FAFD))
                .border(1.2.dp, neonBorderBrush(true), RoundedCornerShape(18.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedColor, brushSize) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                activePoints = listOf(offset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                activePoints = activePoints + change.position
                            },
                            onDragEnd = {
                                if (activePoints.isNotEmpty()) {
                                    strokes.add(NeonStroke(activePoints, selectedColor, brushSize))
                                    activePoints = emptyList()
                                }
                            },
                            onDragCancel = {
                                activePoints = emptyList()
                            }
                        )
                    }
            ) {
                fun drawNeonPath(stroke: NeonStroke) {
                    if (stroke.points.size < 2) {
                        val pt = stroke.points.firstOrNull() ?: return
                        drawCircle(stroke.color.copy(alpha = 0.28f), radius = stroke.width * 1.8f, center = pt)
                        drawCircle(stroke.color, radius = stroke.width * 0.6f, center = pt)
                        return
                    }
                    val path = Path().apply {
                        moveTo(stroke.points.first().x, stroke.points.first().y)
                        stroke.points.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    // Outer neon glow
                    drawPath(
                        path = path,
                        color = stroke.color.copy(alpha = 0.28f),
                        style = Stroke(width = stroke.width * 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    // Core bright laser stroke
                    drawPath(
                        path = path,
                        color = stroke.color,
                        style = Stroke(width = stroke.width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                strokes.forEach { drawNeonPath(it) }
                if (activePoints.isNotEmpty()) {
                    drawNeonPath(NeonStroke(activePoints, selectedColor, brushSize))
                }
            }

            if (strokes.isEmpty() && activePoints.isEmpty()) {
                Text(
                    text = "Draw anywhere with glowing white & crimson neon",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (darkCanvas) Color(0x66FFFFFF) else Color(0x6611121A),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}
