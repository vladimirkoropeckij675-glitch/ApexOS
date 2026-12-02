package com.example.ui.apps

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.OrbitronFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

// --- 1. SNAKE ARCADE GAME ---
private data class GridPt(val x: Int, val y: Int)

@Composable
fun SnakeGameApp() {
    val palette = LocalApexNeonPalette.current
    val gridW = 14
    val gridH = 14
    var snake by remember { mutableStateOf(listOf(GridPt(7, 7), GridPt(6, 7), GridPt(5, 7))) }
    var direction by remember { mutableStateOf(GridPt(1, 0)) }
    var food by remember { mutableStateOf(GridPt(10, 5)) }
    var score by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(true) }
    var gameOver by remember { mutableStateOf(false) }

    fun resetGame() {
        snake = listOf(GridPt(7, 7), GridPt(6, 7), GridPt(5, 7))
        direction = GridPt(1, 0)
        food = GridPt(Random.nextInt(gridW), Random.nextInt(gridH))
        score = 0
        gameOver = false
        running = true
    }

    LaunchedEffect(running, gameOver) {
        while (running && !gameOver) {
            delay(145L)
            val head = snake.first()
            val next = GridPt(
                (head.x + direction.x + gridW) % gridW,
                (head.y + direction.y + gridH) % gridH
            )
            if (next in snake) {
                gameOver = true
                running = false
            } else {
                val grew = next == food
                snake = if (grew) listOf(next) + snake else listOf(next) + snake.dropLast(1)
                if (grew) {
                    score += 10
                    if (score > bestScore) bestScore = score
                    var candidate = GridPt(Random.nextInt(gridW), Random.nextInt(gridH))
                    while (candidate in snake) {
                        candidate = GridPt(Random.nextInt(gridW), Random.nextInt(gridH))
                    }
                    food = candidate
                }
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1.25f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF07070C))
                .border(1.2.dp, NeonCrimsonBright.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val cellW = size.width / gridW
                val cellH = size.height / gridH
                val pad = 2f

                drawCircle(
                    color = NeonCrimson.copy(alpha = 0.35f),
                    radius = minOf(cellW, cellH) * 0.65f,
                    center = Offset((food.x + 0.5f) * cellW, (food.y + 0.5f) * cellH)
                )
                drawCircle(
                    color = NeonCrimsonBright,
                    radius = minOf(cellW, cellH) * 0.36f,
                    center = Offset((food.x + 0.5f) * cellW, (food.y + 0.5f) * cellH)
                )

                snake.forEachIndexed { idx, pt ->
                    val col = if (idx == 0) NeonWhitePure else NeonCrimsonBright.copy(alpha = (1f - idx * 0.03f).coerceAtLeast(0.45f))
                    drawRoundRect(
                        color = col,
                        topLeft = Offset(pt.x * cellW + pad, pt.y * cellH + pad),
                        size = Size(cellW - pad * 2, cellH - pad * 2),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }

            if (gameOver) {
                Button(
                    onClick = { resetGame() },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Game Over • Retry")
                }
            }
        }

        Column(
            modifier = Modifier.weight(0.85f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("SCORE $score", fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NeonCrimsonBright)
                    Text("BEST $bestScore", fontFamily = OrbitronFontFamily, fontSize = 11.sp, color = palette.textSecondary)
                }
                IconButton(onClick = { resetGame() }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Restart", tint = palette.textPrimary)
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                DpadKey(Icons.Rounded.KeyboardArrowUp) { if (direction.y != 1) direction = GridPt(0, -1) }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DpadKey(Icons.Rounded.KeyboardArrowLeft) { if (direction.x != 1) direction = GridPt(-1, 0) }
                    DpadKey(Icons.Rounded.KeyboardArrowDown) { if (direction.y != -1) direction = GridPt(0, 1) }
                    DpadKey(Icons.Rounded.KeyboardArrowRight) { if (direction.x != -1) direction = GridPt(1, 0) }
                }
            }
        }
    }
}

@Composable
private fun DpadKey(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val palette = LocalApexNeonPalette.current
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(palette.cardSurface)
            .border(1.dp, NeonCrimsonBright.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = palette.textPrimary)
    }
}

// --- 2. APEX SYNTH PAD (Real AudioTrack Sound Generator) ---
@Composable
fun SynthMusicApp(volume: Float) {
    val palette = LocalApexNeonPalette.current
    val scope = rememberCoroutineScope()
    val notes = remember {
        listOf(
            "C4" to 261.63,
            "D4" to 293.66,
            "E4" to 329.63,
            "F4" to 349.23,
            "G4" to 392.00,
            "A4" to 440.00,
            "B4" to 493.88,
            "C5" to 523.25
        )
    }
    var activePad by remember { mutableIntStateOf(-1) }
    val bars = remember { mutableStateListOf(0.2f, 0.35f, 0.5f, 0.3f, 0.65f, 0.4f, 0.25f, 0.55f, 0.3f, 0.45f) }

    LaunchedEffect(activePad) {
        if (activePad >= 0) {
            for (i in bars.indices) bars[i] = Random.nextFloat() * 0.75f + 0.2f
            delay(260L)
            activePad = -1
        }
    }

    fun playTone(freqHz: Double) {
        scope.launch(Dispatchers.IO) {
            runCatching {
                val sampleRate = 22050
                val durationSamples = (sampleRate * 0.24).toInt()
                val pcm = ShortArray(durationSamples) { i ->
                    val env = 1.0 - (i.toDouble() / durationSamples)
                    val sample = sin(2.0 * PI * i * freqHz / sampleRate) * env * volume.coerceIn(0.15f, 1f)
                    (sample * Short.MAX_VALUE * 0.65).toInt().toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                delay(280L)
                track.stop()
                track.release()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Equalizer Canvas
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF07070C))
                .border(1.dp, NeonCrimsonBright.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            val barW = size.width / (bars.size * 1.5f)
            val gap = (size.width - barW * bars.size) / (bars.size - 1).coerceAtLeast(1)
            bars.forEachIndexed { idx, lvl ->
                val h = size.height * lvl
                val x = idx * (barW + gap)
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(NeonWhitePure, NeonCrimsonBright, NeonCrimson)),
                    topLeft = Offset(x, size.height - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }
        }

        // 8 Synth Pads (2 rows x 4)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            notes.chunked(4).forEachIndexed { rowIdx, rowNotes ->
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowNotes.forEachIndexed { colIdx, (label, freq) ->
                        val padIndex = rowIdx * 4 + colIdx
                        val lit = activePad == padIndex
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (lit) NeonCrimson else palette.cardSurface)
                                .border(
                                    1.3.dp,
                                    if (lit) NeonWhitePure else NeonCrimsonBright.copy(alpha = 0.6f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    activePad = padIndex
                                    playTone(freq)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = if (lit) NeonWhitePure else palette.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- 3. TIC-TAC-TOE (VS AI) ---
@Composable
fun TicTacToeApp() {
    val palette = LocalApexNeonPalette.current
    var board by remember { mutableStateOf(List(9) { "" }) }
    var winner by remember { mutableStateOf<String?>(null) }
    var playerWins by remember { mutableIntStateOf(0) }
    var aiWins by remember { mutableIntStateOf(0) }

    fun checkWinner(b: List<String>): String? {
        val lines = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for ((a, c, d) in lines) {
            if (b[a].isNotEmpty() && b[a] == b[c] && b[c] == b[d]) return b[a]
        }
        return if (b.none { it.isEmpty() }) "Draw" else null
    }

    fun makeMove(idx: Int) {
        if (board[idx].isNotEmpty() || winner != null) return
        val next = board.toMutableList()
        next[idx] = "X"
        val w1 = checkWinner(next)
        if (w1 != null) {
            board = next
            winner = w1
            if (w1 == "X") playerWins++
            return
        }
        // Simple smart AI move
        val empties = next.indices.filter { next[it].isEmpty() }
        val aiIdx = empties.firstOrNull { i ->
            val test = next.toMutableList().apply { this[i] = "O" }
            checkWinner(test) == "O"
        } ?: empties.firstOrNull { i ->
            val test = next.toMutableList().apply { this[i] = "X" }
            checkWinner(test) == "X"
        } ?: if (4 in empties) 4 else empties.random()
        next[aiIdx] = "O"
        board = next
        val w2 = checkWinner(next)
        if (w2 != null) {
            winner = w2
            if (w2 == "O") aiWins++
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (r in 0..2) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        val cell = board[idx]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.cardSurface)
                                .border(1.2.dp, NeonCrimsonBright.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                .clickable { makeMove(idx) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cell,
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = if (cell == "O") NeonCrimsonBright else palette.textPrimary
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("YOU (X): $playerWins", fontFamily = OrbitronFontFamily, fontSize = 14.sp, color = palette.textPrimary)
            Text("AI (O): $aiWins", fontFamily = OrbitronFontFamily, fontSize = 14.sp, color = NeonCrimsonBright)
            if (winner != null) {
                Text(
                    text = if (winner == "Draw") "Draw" else "$winner Wins!",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = NeonCrimsonBright
                )
            }
            Button(
                onClick = {
                    board = List(9) { "" }
                    winner = null
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("New Round")
            }
        }
    }
}

// --- 4. CLOCK, STOPWATCH & TIMER ---
@Composable
fun ClockApp(formattedTime: String, formattedDate: String) {
    val palette = LocalApexNeonPalette.current
    var tab by remember { mutableIntStateOf(0) } // 0 = Clock, 1 = Stopwatch, 2 = Timer
    var swMillis by remember { mutableLongStateOf(0L) }
    var swRunning by remember { mutableStateOf(false) }
    var timerSec by remember { mutableIntStateOf(60) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(swRunning) {
        while (swRunning) {
            delay(50L)
            swMillis += 50L
        }
    }

    LaunchedEffect(timerRunning) {
        while (timerRunning && timerSec > 0) {
            delay(1000L)
            timerSec--
            if (timerSec == 0) timerRunning = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Clock", "Stopwatch", "Timer").forEachIndexed { idx, label ->
                FilterChip(
                    selected = tab == idx,
                    onClick = { tab = idx },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCrimson,
                        selectedLabelColor = NeonWhitePure,
                        labelColor = palette.textPrimary
                    )
                )
            }
        }

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            when (tab) {
                0 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(formattedTime.ifEmpty { "12:00" }, fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, fontSize = 54.sp, color = palette.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(formattedDate, style = MaterialTheme.typography.titleMedium, color = NeonCrimsonBright)
                }
                1 -> Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    val mins = (swMillis / 60000)
                    val secs = (swMillis / 1000) % 60
                    val cs = (swMillis % 1000) / 10
                    Text(
                        text = "%02d:%02d.%02d".format(mins, secs, cs),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 40.sp,
                        color = palette.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { swRunning = !swRunning },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(if (swRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (swRunning) "Pause" else "Start")
                        }
                        OutlinedButton(
                            onClick = { swRunning = false; swMillis = 0L },
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Reset") }
                    }
                }
                else -> Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "%02d:%02d".format(timerSec / 60, timerSec % 60),
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp,
                        color = if (timerSec == 0) NeonCrimsonBright else palette.textPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(60 to "1m", 180 to "3m", 300 to "5m").forEach { (sec, label) ->
                            OutlinedButton(onClick = { timerRunning = false; timerSec = sec }, shape = RoundedCornerShape(10.dp)) {
                                Text(label)
                            }
                        }
                    }
                    Button(
                        onClick = { if (timerSec > 0) timerRunning = !timerRunning },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (timerRunning) "Pause" else "Start")
                    }
                }
            }
        }
    }
}
