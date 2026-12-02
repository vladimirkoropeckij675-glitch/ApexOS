package com.example.ui.apps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonSuccess
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.OrbitronFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import kotlin.math.sqrt
import kotlin.random.Random

data class ParsedPeInfo(
    val isValidMz: Boolean,
    val isValidPe: Boolean,
    val architecture: String,
    val subsystem: String,
    val entryPointHex: String,
    val sectionCount: Int,
    val sizeBytes: Long,
    val sha256Short: String,
    val apexAction: String?,
    val apexDesc: String?,
    val embeddedScript: String?,
    val hexPreview: String,
    val stringsPreview: List<String>
)

fun parsePeBytes(bytes: ByteArray, realLength: Long): ParsedPeInfo {
    val isMz = bytes.size >= 2 && bytes[0] == 'M'.code.toByte() && bytes[1] == 'Z'.code.toByte()
    var isPe = false
    var arch = "Unknown"
    var sub = "Unknown"
    var entryHex = "0x00000000"
    var sections = 0

    if (isMz && bytes.size >= 0x40) {
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val peOff = buf.getInt(0x3C)
        if (peOff in 0x40..(bytes.size - 24)) {
            if (bytes[peOff] == 'P'.code.toByte() && bytes[peOff + 1] == 'E'.code.toByte() &&
                bytes[peOff + 2].toInt() == 0 && bytes[peOff + 3].toInt() == 0
            ) {
                isPe = true
                val machine = buf.getShort(peOff + 4).toInt() and 0xFFFF
                arch = when (machine) {
                    0x8664 -> "x86-64 (AMD64)"
                    0x014C -> "x86 (32-bit)"
                    0xAA64 -> "ARM64"
                    else -> "0x${machine.toString(16).uppercase()}"
                }
                sections = buf.getShort(peOff + 6).toInt() and 0xFFFF
                val optOff = peOff + 24
                if (optOff + 72 <= bytes.size) {
                    val ep = buf.getInt(optOff + 16)
                    entryHex = "0x${ep.toUInt().toString(16).uppercase().padStart(8, '0')}"
                    val subCode = buf.getShort(optOff + 68).toInt() and 0xFFFF
                    sub = when (subCode) {
                        2 -> "Windows GUI"
                        3 -> "Windows Console (CUI)"
                        1 -> "Native Driver"
                        else -> "Subsystem #$subCode"
                    }
                }
            }
        }
    }

    val sha = runCatching {
        MessageDigest.getInstance("SHA-256").digest(bytes).take(10).joinToString("") { "%02x".format(it) }
    }.getOrDefault("n/a")

    // Check for safe ApexOS embedded payload descriptor
    val asciiAll = String(bytes, Charsets.ISO_8859_1)
    val markerIdx = asciiAll.indexOf("APEXEXE|")
    var action: String? = null
    var desc: String? = null
    var script: String? = null
    if (markerIdx >= 0) {
        val tail = asciiAll.substring(markerIdx + "APEXEXE|".length)
        val scriptSplit = tail.split("|SCRIPT|", limit = 2)
        val metaParts = scriptSplit[0].split("|")
        action = metaParts.getOrNull(0)
        desc = metaParts.getOrNull(1)
        script = scriptSplit.getOrNull(1)
    }

    // Build compact hex preview (first 160 bytes)
    val hexLines = buildString {
        val limit = minOf(bytes.size, 160)
        var off = 0
        while (off < limit) {
            append(String.format("%04X: ", off))
            for (i in 0 until 12) {
                if (off + i < limit) append(String.format("%02X ", bytes[off + i]))
                else append("   ")
            }
            append("\n")
            off += 12
        }
    }

    // Extract readable ASCII strings (min length 5)
    val strings = mutableListOf<String>()
    val cur = StringBuilder()
    for (b in bytes) {
        val c = b.toInt() and 0xFF
        if (c in 32..126) cur.append(c.toChar())
        else {
            if (cur.length >= 5) strings.add(cur.toString())
            cur.clear()
        }
        if (strings.size >= 24) break
    }
    if (cur.length >= 5 && strings.size < 24) strings.add(cur.toString())

    return ParsedPeInfo(
        isValidMz = isMz,
        isValidPe = isPe,
        architecture = arch,
        subsystem = sub,
        entryPointHex = entryHex,
        sectionCount = sections,
        sizeBytes = realLength,
        sha256Short = sha,
        apexAction = action,
        apexDesc = desc,
        embeddedScript = script,
        hexPreview = hexLines,
        stringsPreview = strings
    )
}

@Composable
fun ExeRunnerApp(
    exeRelativePath: String,
    readExeBytes: (String) -> ByteArray,
    getExeSize: (String) -> Long,
    runPythonCode: (String, (String) -> Unit) -> Unit
) {
    val palette = LocalApexNeonPalette.current
    val fileName = exeRelativePath.substringAfterLast('/')
    val peInfo = remember(exeRelativePath) {
        val bytes = readExeBytes(exeRelativePath)
        parsePeBytes(bytes, getExeSize(exeRelativePath))
    }

    var activeTab by remember(exeRelativePath) { mutableIntStateOf(0) } // 0=Run, 1=PE Info, 2=Hex/Strings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Compact Runtime Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(palette.cardSurface)
                .border(1.dp, NeonCrimsonBright.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Terminal, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(16.dp))
                Column {
                    Text(fileName, fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = palette.textPrimary)
                    Text(
                        text = "${peInfo.architecture} • ${peInfo.subsystem}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        color = NeonCrimsonBright
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("Run", "PE Header", "Hex").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        label = { Text(label, fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCrimson,
                            selectedLabelColor = NeonWhitePure,
                            labelColor = palette.textPrimary
                        )
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF08080F))
                .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                .padding(8.dp)
        ) {
            when (activeTab) {
                0 -> when (peInfo.apexAction) {
                    "BENCHMARK" -> ApexBenchExeView()
                    "MATRIX" -> MatrixRainExeView()
                    "SYSINFO" -> SystemInfoExeView(exeRelativePath, peInfo)
                    "PYTHON_EMBED", "CUSTOM" -> EmbeddedPythonExeView(
                        fileName = fileName,
                        script = peInfo.embeddedScript.orEmpty(),
                        runPythonCode = runPythonCode
                    )
                    else -> ExternalPeSandboxConsoleView(exeRelativePath, peInfo)
                }

                1 -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    PePropRow("File Path", "C:\\${exeRelativePath.replace('/', '\\')}")
                    PePropRow("DOS Signature", if (peInfo.isValidMz) "MZ (0x5A4D) Valid" else "Not MZ")
                    PePropRow("PE Signature", if (peInfo.isValidPe) "PE\\0\\0 Valid" else "Raw Binary")
                    PePropRow("Architecture", peInfo.architecture)
                    PePropRow("Subsystem", peInfo.subsystem)
                    PePropRow("Entry Point", peInfo.entryPointHex)
                    PePropRow("Sections", "${peInfo.sectionCount}")
                    PePropRow("File Size", "${peInfo.sizeBytes} bytes")
                    PePropRow("SHA-256", "${peInfo.sha256Short}...")
                    if (!peInfo.apexDesc.isNullOrBlank()) {
                        PePropRow("Description", peInfo.apexDesc)
                    }
                }

                else -> Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text("HEX DUMP", fontFamily = OrbitronFontFamily, fontSize = 10.sp, color = NeonCrimsonBright)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = peInfo.hexPreview.ifBlank { "(empty)" },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            lineHeight = 13.sp,
                            color = NeonWhitePure
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text("EXTRACTED STRINGS", fontFamily = OrbitronFontFamily, fontSize = 10.sp, color = NeonCrimsonBright)
                        Spacer(modifier = Modifier.height(4.dp))
                        peInfo.stringsPreview.forEach { s ->
                            Text(s, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.5.sp, color = Color(0xFFD0D4E2))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApexBenchExeView() {
    var running by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var score by remember { mutableIntStateOf(0) }
    var primesFound by remember { mutableIntStateOf(0) }
    var elapsedMs by remember { mutableIntStateOf(0) }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        progress = 0.05f
        val t0 = System.currentTimeMillis()
        var count = 0
        withContext(Dispatchers.Default) {
            val total = 45000
            for (n in 2..total) {
                var prime = true
                val lim = sqrt(n.toDouble()).toInt()
                var d = 2
                while (d <= lim) {
                    if (n % d == 0) {
                        prime = false
                        break
                    }
                    d++
                }
                if (prime) count++
                if (n % 4500 == 0) {
                    progress = n.toFloat() / total.toFloat()
                }
            }
        }
        val dt = (System.currentTimeMillis() - t0).coerceAtLeast(1L).toInt()
        primesFound = count
        elapsedMs = dt
        score = (120_000 / dt).coerceIn(480, 9999)
        progress = 1f
        running = false
    }

    Row(
        modifier = Modifier.fillMaxSize().padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Speed, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(18.dp))
                Text("ApexBench.exe v2.1", fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = NeonWhitePure)
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                color = NeonCrimsonBright,
                trackColor = Color(0xFF1E1E2B)
            )
            Text(
                text = if (score > 0) "Primes: $primesFound • Time: ${elapsedMs}ms" else "Ready to stress-test virtual CPU",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = Color(0xFFD0D4E2)
            )
            Button(
                onClick = { if (!running) running = true },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (running) "Running..." else "Run Benchmark")
            }
        }

        Column(
            modifier = Modifier
                .width(150.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF13131E))
                .border(1.dp, NeonCrimsonBright.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("APEX SCORE", fontSize = 10.sp, color = Color(0xFF9EA2B5))
            Text(
                text = if (score > 0) "$score" else "----",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = if (score > 0) NeonSuccess else NeonCrimsonBright
            )
            Text("PTS", fontSize = 10.sp, color = NeonCrimsonBright)
        }
    }
}

@Composable
private fun MatrixRainExeView() {
    val cols = 28
    val drops = remember { mutableStateListOf(*Array(cols) { Random.nextFloat() }) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(45L)
            for (i in 0 until cols) {
                drops[i] = (drops[i] + 0.032f + (i % 3) * 0.008f) % 1.25f
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stepX = size.width / cols
            for (i in 0 until cols) {
                val headY = drops[i] * size.height
                val x = i * stepX + stepX * 0.5f
                for (t in 0 until 8) {
                    val y = headY - t * 14f
                    if (y in 0f..size.height) {
                        val alpha = (1f - t * 0.12f).coerceIn(0.08f, 1f)
                        drawCircle(
                            color = if (t == 0) NeonWhitePure else NeonCrimsonBright.copy(alpha = alpha),
                            radius = if (t == 0) 4.2f else 3.2f,
                            center = Offset(x, y)
                        )
                    }
                }
            }
        }
        Text(
            text = "MatrixRain.exe • ApexOS Live Canvas",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = NeonWhitePure.copy(alpha = 0.75f),
            modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp)
        )
    }
}

@Composable
private fun SystemInfoExeView(path: String, pe: ParsedPeInfo) {
    val lines = remember(path) {
        listOf(
            "ApexOS 11 Win32 Diagnostics [Build 26100.5]",
            "Author: ApexMods (YouTube)",
            "------------------------------------------------",
            "Image      : C:\\${path.replace('/', '\\')}",
            "Arch       : ${pe.architecture}",
            "EntryPoint : ${pe.entryPointHex}",
            "Runtime    : ApexOS Sandbox Loader v1.4",
            "Loaded DLLs: kernel32.dll, user32.dll, gdi32.dll, apexui.dll",
            "Graphics   : ApexNeon GPU Compositor (120Hz)",
            "Storage    : Local Disk (C:) Mounted OK",
            "Status     : Process exited with code 0 (0x0)."
        )
    }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        lines.forEachIndexed { idx, line ->
            Text(
                text = line,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = if (idx <= 1) NeonCrimsonBright else if (idx == lines.lastIndex) NeonSuccess else NeonWhitePure
            )
        }
    }
}

@Composable
private fun EmbeddedPythonExeView(
    fileName: String,
    script: String,
    runPythonCode: (String, (String) -> Unit) -> Unit
) {
    var output by remember(fileName) { mutableStateOf("Initializing $fileName...") }

    LaunchedEffect(fileName, script) {
        runPythonCode(script) { out -> output = out }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "C:\\Program Files\\$fileName",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = NeonCrimsonBright
        )
        Text(
            text = output.ifBlank { "(Process exited cleanly with no stdout)" },
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.5.sp,
            color = NeonWhitePure
        )
    }
}

@Composable
private fun ExternalPeSandboxConsoleView(path: String, pe: ParsedPeInfo) {
    val logs = remember(path) {
        mutableStateListOf(
            "[ApexLoader] Opening C:\\${path.replace('/', '\\')}",
            "[PE] Signature: ${if (pe.isValidPe) "PE32/PE32+ Verified" else if (pe.isValidMz) "MZ Header Detected" else "Unrecognized format"}",
            "[PE] Machine: ${pe.architecture} | Subsystem: ${pe.subsystem}",
            "[PE] EntryPoint: ${pe.entryPointHex} | Sections: ${pe.sectionCount}",
            "[Sandbox] Mapping virtual image (${pe.sizeBytes} bytes)...",
            "[Sandbox] Resolving stub imports: ntdll.dll, kernel32.dll, user32.dll",
            "[Sandbox] Safe inspection mode active (native x86 execution sandboxed on Android).",
            "[Sandbox] Switch to 'PE Header' or 'Hex' tab to inspect headers & strings."
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            logs.forEachIndexed { idx, line ->
                Text(
                    text = line,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.5.sp,
                    color = if (idx == 0 || line.startsWith("[PE]")) NeonCrimsonBright else NeonWhitePure
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = {
                    logs.add("[Sandbox] Re-verified image SHA-256: ${pe.sha256Short}... OK")
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Rounded.Memory, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Verify Image", fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun PePropRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF13131E))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 10.5.sp, color = Color(0xFF9EA2B5))
        Text(value, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.5.sp, color = NeonWhitePure)
    }
}
