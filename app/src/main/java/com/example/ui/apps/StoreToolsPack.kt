package com.example.ui.apps

import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.OrbitronFontFamily
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

// ============================================================================
// 5. PC CALENDAR & DAILY NOTES
// ============================================================================
@Composable
fun CalendarApp() {
    val palette = LocalApexNeonPalette.current
    var monthOffset by remember { mutableIntStateOf(0) }
    var selectedDay by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.DAY_OF_MONTH)) }
    val events = remember { mutableStateListOf("10:00 — Record ApexMods Video", "16:30 — Build Python Scripts") }
    var draftEvent by remember { mutableStateOf("") }

    val cal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val monthTitle = remember(monthOffset) {
        SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
    }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val startWeekday = cal.get(Calendar.DAY_OF_WEEK) - 1

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left: Month Calendar Grid
        Column(
            modifier = Modifier
                .weight(1.15f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.cardSurface)
                .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { monthOffset-- }, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Prev", tint = palette.textPrimary)
                }
                Text(
                    text = monthTitle,
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = palette.textPrimary
                )
                IconButton(onClick = { monthOffset++ }, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next", tint = palette.textPrimary)
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa").forEach { wd ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(wd, style = MaterialTheme.typography.labelSmall, color = NeonCrimsonBright)
                    }
                }
            }
            val totalCells = startWeekday + daysInMonth
            val rows = (totalCells + 6) / 7
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        for (c in 0 until 7) {
                            val cellNum = r * 7 + c - startWeekday + 1
                            if (cellNum in 1..daysInMonth) {
                                val selected = cellNum == selectedDay
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selected) NeonCrimson else Color.Transparent)
                                        .clickable { selectedDay = cellNum },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$cellNum",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selected) NeonWhitePure else palette.textPrimary
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Right: Day Schedule
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Day $selectedDay • $monthTitle",
                style = MaterialTheme.typography.titleSmall,
                color = NeonCrimsonBright
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = draftEvent,
                    onValueChange = { draftEvent = it },
                    placeholder = { Text("Add reminder...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (draftEvent.isNotBlank()) {
                            events.add(0, "Day $selectedDay: ${draftEvent.trim()}")
                            draftEvent = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NeonCrimson)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add event", tint = NeonWhitePure)
                }
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(events) { ev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.cardSurface)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(ev, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary, modifier = Modifier.weight(1f))
                        IconButton(onClick = { events.remove(ev) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = NeonCrimsonBright, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 6. UNIT & PROGRAMMER CONVERTER
// ============================================================================
@Composable
fun ConverterApp() {
    val palette = LocalApexNeonPalette.current
    val modes = remember { listOf("Length", "Temp", "Data", "Hex/Bin") }
    var mode by remember { mutableStateOf("Length") }
    var inputText by remember { mutableStateOf("100") }

    val numVal = inputText.toDoubleOrNull() ?: 0.0
    val intVal = inputText.toLongOrNull() ?: 0L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            modes.forEach { m ->
                FilterChip(
                    selected = mode == m,
                    onClick = { mode = m },
                    label = { Text(m) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCrimson,
                        selectedLabelColor = NeonWhitePure,
                        labelColor = palette.textPrimary
                    )
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                label = { Text(if (mode == "Hex/Bin") "Decimal Integer" else "Input Value") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            Column(
                modifier = Modifier
                    .weight(1.4f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.cardSurface)
                    .border(1.dp, NeonCrimsonBright.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val results: List<Pair<String, String>> = when (mode) {
                    "Length" -> listOf(
                        "Meters → Feet" to String.format(Locale.US, "%.2f ft", numVal * 3.28084),
                        "Kilometers → Miles" to String.format(Locale.US, "%.3f mi", numVal * 0.621371),
                        "Centimeters → Inches" to String.format(Locale.US, "%.2f in", numVal / 2.54)
                    )
                    "Temp" -> listOf(
                        "°C → °F" to String.format(Locale.US, "%.1f °F", numVal * 9.0 / 5.0 + 32.0),
                        "°F → °C" to String.format(Locale.US, "%.1f °C", (numVal - 32.0) * 5.0 / 9.0),
                        "°C → Kelvin" to String.format(Locale.US, "%.2f K", numVal + 273.15)
                    )
                    "Data" -> listOf(
                        "MB → GB" to String.format(Locale.US, "%.4f GB", numVal / 1024.0),
                        "MB → KB" to String.format(Locale.US, "%.0f KB", numVal * 1024.0),
                        "Mbps → MB/s" to String.format(Locale.US, "%.2f MB/s", numVal / 8.0)
                    )
                    else -> listOf(
                        "HEX" to "0x${intVal.toString(16).uppercase(Locale.US)}",
                        "BIN" to intVal.toString(2),
                        "OCT" to "0o${intVal.toString(8)}"
                    )
                }
                results.forEach { (label, value) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                        Text(value, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    }
                }
            }
        }
    }
}

// ============================================================================
// 7. STICKY NOTES BOARD
// ============================================================================
private data class StickyItem(val id: Long, val text: String, val accentRed: Boolean)

@Composable
fun StickyNotesApp() {
    val palette = LocalApexNeonPalette.current
    val notes = remember {
        mutableStateListOf(
            StickyItem(1L, "Subscribe to ApexMods on YouTube!", true),
            StickyItem(2L, "Try snapping two windows side-by-side.", false),
            StickyItem(3L, "Customize cursor color & offset in Settings.", true)
        )
    }
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("New sticky note...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (draft.isNotBlank()) {
                        notes.add(0, StickyItem(System.currentTimeMillis(), draft.trim(), notes.size % 2 == 0))
                        draft = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Pin")
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(165.dp),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(notes, key = { it.id }) { item ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (item.accentRed) NeonCrimson.copy(alpha = 0.22f) else palette.cardSurface)
                        .border(
                            1.2.dp,
                            if (item.accentRed) NeonCrimsonBright else palette.neonWhiteBorder.copy(alpha = 0.5f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(item.text, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        IconButton(onClick = { notes.remove(item) }, modifier = Modifier.size(26.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete note", tint = NeonCrimsonBright, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 8. APEX VAULT — PASSWORD GENERATOR & SHA-256 / BASE64 TOOL
// ============================================================================
@Composable
fun VaultToolApp() {
    val palette = LocalApexNeonPalette.current
    val clipboard = LocalClipboardManager.current
    var passLength by remember { mutableFloatStateOf(16f) }
    var generatedPass by remember { mutableStateOf(generateStrongPassword(16)) }
    var hashInput by remember { mutableStateOf("ApexOS") }

    val sha256 = remember(hashInput) {
        val bytes = MessageDigest.getInstance("SHA-256").digest(hashInput.toByteArray())
        bytes.joinToString("") { "%02x".format(it) }
    }
    val base64 = remember(hashInput) {
        Base64.encodeToString(hashInput.toByteArray(), Base64.NO_WRAP)
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left: Password Generator
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.cardSurface)
                .border(1.dp, NeonCrimsonBright.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text("PASSWORD GEN", fontFamily = OrbitronFontFamily, fontSize = 13.sp, color = NeonCrimsonBright)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0B0B12))
                    .padding(10.dp)
            ) {
                Text(
                    text = generatedPass,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = NeonWhitePure,
                    fontSize = 13.sp
                )
            }
            Column {
                Text("Length: ${passLength.toInt()}", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                Slider(
                    value = passLength,
                    onValueChange = {
                        passLength = it
                        generatedPass = generateStrongPassword(it.toInt())
                    },
                    valueRange = 8f..32f,
                    colors = SliderDefaults.colors(thumbColor = NeonWhitePure, activeTrackColor = NeonCrimsonBright)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { generatedPass = generateStrongPassword(passLength.toInt()) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New")
                }
                Button(
                    onClick = { clipboard.setText(AnnotatedString(generatedPass)) },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.glassSurfaceStrong, contentColor = palette.textPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                }
            }
        }

        // Right: SHA-256 & Base64
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.cardSurface)
                .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                .padding(10.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("HASH & ENCODE", fontFamily = OrbitronFontFamily, fontSize = 13.sp, color = palette.textPrimary)
            OutlinedTextField(
                value = hashInput,
                onValueChange = { hashInput = it },
                label = { Text("Text") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("SHA-256", style = MaterialTheme.typography.labelSmall, color = NeonCrimsonBright)
            Text(sha256, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = palette.textPrimary)
            Text("BASE64", style = MaterialTheme.typography.labelSmall, color = NeonCrimsonBright)
            Text(base64, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = palette.textPrimary)
        }
    }
}

private fun generateStrongPassword(length: Int): String {
    val chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#\$%^&*"
    return (1..length).map { chars[Random.nextInt(chars.length)] }.joinToString("")
}
