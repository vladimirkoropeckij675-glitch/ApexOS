package com.example.ui.apps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonCrimsonDeep
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.OrbitronFontFamily
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

// ============================================================================
// 1. 2048 NEON PUZZLE (Landscape Side-by-Side Layout)
// ============================================================================
@Composable
fun Game2048App() {
    val palette = LocalApexNeonPalette.current
    var board by remember { mutableStateOf(init2048Board()) }
    var score by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(0) }

    fun applyMove(dir: Int) {
        val (next, gained, moved) = slide2048(board, dir)
        if (moved) {
            val spawned = spawn2048Tile(next)
            board = spawned
            score += gained
            if (score > best) best = score
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 4x4 Grid Board on Left
        var dragAccumX by remember { mutableFloatStateOf(0f) }
        var dragAccumY by remember { mutableFloatStateOf(0f) }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0C0C14))
                .border(1.4.dp, NeonCrimsonBright.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = {
                            dragAccumX = 0f
                            dragAccumY = 0f
                        },
                        onDragEnd = {
                            if (abs(dragAccumX) > abs(dragAccumY) && abs(dragAccumX) > 28f) {
                                applyMove(if (dragAccumX > 0) 1 else 3)
                            } else if (abs(dragAccumY) > 28f) {
                                applyMove(if (dragAccumY > 0) 2 else 0)
                            }
                        }
                    ) { change, dragAmount ->
                        change.consume()
                        dragAccumX += dragAmount.x
                        dragAccumY += dragAmount.y
                    }
                }
                .padding(6.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                for (r in 0 until 4) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        for (c in 0 until 4) {
                            val value = board[r * 4 + c]
                            val bg = when (value) {
                                0 -> Color(0xFF171722)
                                2 -> Color(0xFF28283A)
                                4 -> Color(0xFF3E2230)
                                8 -> Color(0xFF7B1429)
                                16 -> Color(0xFFB51535)
                                32 -> NeonCrimson
                                64 -> NeonCrimsonBright
                                else -> NeonWhitePure
                            }
                            val fg = if (value >= 128) NeonCrimsonDeep else NeonWhitePure
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .border(
                                        0.8.dp,
                                        if (value > 0) NeonWhitePure.copy(alpha = 0.25f) else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (value > 0) {
                                    Text(
                                        text = value.toString(),
                                        fontFamily = OrbitronFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (value >= 1024) 13.sp else if (value >= 128) 15.sp else 18.sp,
                                        color = fg
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Right Controls & Score HUD
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("SCORE", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    Text(
                        text = "$score",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = NeonCrimsonBright
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("BEST", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    Text(
                        text = "$best",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = palette.textPrimary
                    )
                }
            }

            // Compact D-Pad for quick clicking
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { applyMove(0) },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.cardSurface)
                ) {
                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Up", tint = palette.textPrimary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(
                        onClick = { applyMove(3) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.cardSurface)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Left", tint = palette.textPrimary)
                    }
                    IconButton(
                        onClick = { applyMove(2) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.cardSurface)
                    ) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Down", tint = palette.textPrimary)
                    }
                    IconButton(
                        onClick = { applyMove(1) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.cardSurface)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Right", tint = palette.textPrimary)
                    }
                }
            }

            Button(
                onClick = {
                    board = init2048Board()
                    score = 0
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("New Game")
            }
        }
    }
}

private fun init2048Board(): List<Int> = spawn2048Tile(spawn2048Tile(List(16) { 0 }))

private fun spawn2048Tile(board: List<Int>): List<Int> {
    val empties = board.indices.filter { board[it] == 0 }
    if (empties.isEmpty()) return board
    val pick = empties.random()
    val next = board.toMutableList()
    next[pick] = if (Random.nextFloat() < 0.9f) 2 else 4
    return next
}

// dir: 0=Up, 1=Right, 2=Down, 3=Left
private fun slide2048(board: List<Int>, dir: Int): Triple<List<Int>, Int, Boolean> {
    val out = board.toMutableList()
    var gained = 0
    var moved = false

    fun mergeLine(line: List<Int>): Pair<List<Int>, Int> {
        val compact = line.filter { it != 0 }
        val result = mutableListOf<Int>()
        var pts = 0
        var i = 0
        while (i < compact.size) {
            if (i + 1 < compact.size && compact[i] == compact[i + 1]) {
                val merged = compact[i] * 2
                result.add(merged)
                pts += merged
                i += 2
            } else {
                result.add(compact[i])
                i++
            }
        }
        while (result.size < 4) result.add(0)
        return result to pts
    }

    for (lineIdx in 0 until 4) {
        val indices = when (dir) {
            0 -> listOf(lineIdx, lineIdx + 4, lineIdx + 8, lineIdx + 12)
            1 -> listOf(lineIdx * 4 + 3, lineIdx * 4 + 2, lineIdx * 4 + 1, lineIdx * 4)
            2 -> listOf(lineIdx + 12, lineIdx + 8, lineIdx + 4, lineIdx)
            else -> listOf(lineIdx * 4, lineIdx * 4 + 1, lineIdx * 4 + 2, lineIdx * 4 + 3)
        }
        val oldVals = indices.map { board[it] }
        val (newVals, pts) = mergeLine(oldVals)
        if (newVals != oldVals) moved = true
        gained += pts
        indices.forEachIndexed { idx, cell -> out[cell] = newVals[idx] }
    }
    return Triple(out, gained, moved)
}

// ============================================================================
// 2. CLASSIC WINDOWS MINESWEEPER (8x8)
// ============================================================================
private data class MineCell(
    val isMine: Boolean = false,
    val adjacent: Int = 0,
    val revealed: Boolean = false,
    val flagged: Boolean = false
)

@Composable
fun MinesweeperApp() {
    val palette = LocalApexNeonPalette.current
    val gridSize = 8
    val totalMines = 10
    var cells by remember { mutableStateOf(createMineBoard(gridSize, totalMines)) }
    var flagMode by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("PLAYING") }

    fun reveal(idx: Int) {
        if (status != "PLAYING") return
        val cur = cells[idx]
        if (cur.revealed) return
        if (flagMode) {
            cells = cells.mapIndexed { i, c -> if (i == idx) c.copy(flagged = !c.flagged) else c }
            return
        }
        if (cur.flagged) return
        if (cur.isMine) {
            cells = cells.map { if (it.isMine) it.copy(revealed = true) else it }
            status = "BOOM"
            return
        }
        val next = cells.toMutableList()
        val queue = ArrayDeque<Int>()
        queue.add(idx)
        while (queue.isNotEmpty()) {
            val pos = queue.removeFirst()
            if (next[pos].revealed || next[pos].flagged) continue
            next[pos] = next[pos].copy(revealed = true)
            if (next[pos].adjacent == 0) {
                val r = pos / gridSize
                val c = pos % gridSize
                for (dr in -1..1) for (dc in -1..1) {
                    val nr = r + dr
                    val nc = c + dc
                    if (nr in 0 until gridSize && nc in 0 until gridSize) {
                        val nIdx = nr * gridSize + nc
                        if (!next[nIdx].revealed && !next[nIdx].isMine) queue.add(nIdx)
                    }
                }
            }
        }
        cells = next
        if (next.count { !it.isMine && !it.revealed } == 0) {
            status = "CLEARED"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 8x8 Minefield
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0B0B12))
                .border(1.2.dp, NeonCrimsonBright.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                .padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            for (r in 0 until gridSize) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    for (c in 0 until gridSize) {
                        val idx = r * gridSize + c
                        val cell = cells[idx]
                        val bg = when {
                            cell.revealed && cell.isMine -> NeonCrimson
                            cell.revealed -> Color(0xFF1A1A26)
                            else -> Color(0xFF2B2B3C)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(bg)
                                .clickable { reveal(idx) },
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                cell.revealed && cell.isMine -> Icon(
                                    Icons.Rounded.Dangerous,
                                    contentDescription = "Mine",
                                    tint = NeonWhitePure,
                                    modifier = Modifier.size(14.dp)
                                )
                                cell.revealed && cell.adjacent > 0 -> Text(
                                    text = "${cell.adjacent}",
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = when (cell.adjacent) {
                                        1 -> NeonWhitePure
                                        2 -> Color(0xFF69F0AE)
                                        else -> NeonCrimsonBright
                                    }
                                )
                                !cell.revealed && cell.flagged -> Icon(
                                    Icons.Rounded.Flag,
                                    contentDescription = "Flag",
                                    tint = NeonCrimsonBright,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Right Controls
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = when (status) {
                    "BOOM" -> "GAME OVER"
                    "CLEARED" -> "YOU WIN!"
                    else -> "MINES: ${totalMines - cells.count { it.flagged }}"
                },
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (status == "BOOM") NeonCrimsonBright else palette.textPrimary
            )

            Button(
                onClick = { flagMode = !flagMode },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (flagMode) NeonCrimson else palette.cardSurface,
                    contentColor = if (flagMode) NeonWhitePure else palette.textPrimary
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (flagMode) "Flag Mode: ON" else "Dig Mode")
            }

            Button(
                onClick = {
                    cells = createMineBoard(gridSize, totalMines)
                    status = "PLAYING"
                    flagMode = false
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Restart")
            }
        }
    }
}

private fun createMineBoard(size: Int, mines: Int): List<MineCell> {
    val total = size * size
    val mineIndices = (0 until total).shuffled().take(mines).toSet()
    return List(total) { idx ->
        if (idx in mineIndices) MineCell(isMine = true)
        else {
            val r = idx / size
            val c = idx % size
            var count = 0
            for (dr in -1..1) for (dc in -1..1) {
                val nr = r + dr
                val nc = c + dc
                if (nr in 0 until size && nc in 0 until size && (nr * size + nc) in mineIndices) count++
            }
            MineCell(isMine = false, adjacent = count)
        }
    }
}

// ============================================================================
// 3. FLAPPY NEON RUNNER (60 FPS Canvas)
// ============================================================================
@Composable
fun FlappyNeonApp() {
    var birdY by remember { mutableFloatStateOf(0.45f) }
    var velocity by remember { mutableFloatStateOf(0f) }
    var pipeX by remember { mutableFloatStateOf(1.1f) }
    var gapCenter by remember { mutableFloatStateOf(0.48f) }
    var running by remember { mutableStateOf(false) }
    var crashed by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(0) }

    LaunchedEffect(running) {
        while (running) {
            delay(16L)
            velocity += 0.0017f
            birdY += velocity
            pipeX -= 0.013f
            if (pipeX < -0.12f) {
                pipeX = 1.08f
                gapCenter = Random.nextFloat() * 0.44f + 0.28f
                score++
                if (score > best) best = score
            }
            val hitPipe = pipeX in 0.16f..0.30f && abs(birdY - gapCenter) > 0.17f
            if (birdY < 0.04f || birdY > 0.96f || hitPipe) {
                running = false
                crashed = true
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF090910))
            .border(1.4.dp, NeonCrimsonBright.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
                detectTapGestures {
                    if (crashed || !running) {
                        birdY = 0.45f
                        velocity = -0.025f
                        pipeX = 1.05f
                        score = 0
                        crashed = false
                        running = true
                    } else {
                        velocity = -0.026f
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val gapHalf = h * 0.19f
            val pipeW = w * 0.09f
            val px = pipeX * w
            val gapY = gapCenter * h

            // Top neon gate
            drawRoundRect(
                color = NeonCrimson,
                topLeft = Offset(px, 0f),
                size = Size(pipeW, (gapY - gapHalf).coerceAtLeast(0f)),
                cornerRadius = CornerRadius(8f, 8f)
            )
            // Bottom neon gate
            drawRoundRect(
                color = NeonCrimson,
                topLeft = Offset(px, gapY + gapHalf),
                size = Size(pipeW, (h - (gapY + gapHalf)).coerceAtLeast(0f)),
                cornerRadius = CornerRadius(8f, 8f)
            )

            // Bird glowing orb
            val bx = w * 0.23f
            val by = birdY * h
            drawCircle(color = NeonCrimsonBright.copy(alpha = 0.45f), radius = 22f, center = Offset(bx, by))
            drawCircle(color = NeonWhitePure, radius = 12f, center = Offset(bx, by))
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "SCORE $score",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                color = NeonWhitePure,
                fontSize = 14.sp
            )
            Text(
                text = "BEST $best",
                fontFamily = OrbitronFontFamily,
                color = NeonCrimsonBright,
                fontSize = 13.sp
            )
        }

        if (!running) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xCC12121B))
                    .border(1.dp, NeonCrimsonBright, RoundedCornerShape(12.dp))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = if (crashed) "CRASHED • TAP TO RETRY" else "TAP TO FLY",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = NeonWhitePure,
                    fontSize = 14.sp
                )
            }
        }
    }
}

// ============================================================================
// 4. MEMORY MATCH (4x4 Neon Cards)
// ============================================================================
private data class MemoryCard(val id: Int, val symbolIdx: Int, val flipped: Boolean = false, val matched: Boolean = false)

@Composable
fun MemoryMatchApp() {
    val palette = LocalApexNeonPalette.current
    val icons: List<ImageVector> = remember {
        listOf(
            Icons.Rounded.Bolt,
            Icons.Rounded.Diamond,
            Icons.Rounded.Favorite,
            Icons.Rounded.RocketLaunch,
            Icons.Rounded.Star,
            Icons.Rounded.AutoAwesome,
            Icons.Rounded.Code,
            Icons.Rounded.Flight
        )
    }
    var deck by remember { mutableStateOf(createMemoryDeck()) }
    var selectedIndices by remember { mutableStateOf(listOf<Int>()) }
    var moves by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(selectedIndices) {
        if (selectedIndices.size == 2) {
            busy = true
            val (a, b) = selectedIndices
            if (deck[a].symbolIdx == deck[b].symbolIdx) {
                deck = deck.mapIndexed { i, c -> if (i == a || i == b) c.copy(matched = true) else c }
            } else {
                delay(550L)
                deck = deck.mapIndexed { i, c -> if (i == a || i == b) c.copy(flipped = false) else c }
            }
            selectedIndices = emptyList()
            busy = false
        }
    }

    val won = deck.all { it.matched }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(1.15f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (r in 0 until 4) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (c in 0 until 4) {
                        val idx = r * 4 + c
                        val card = deck[idx]
                        val faceUp = card.flipped || card.matched
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        card.matched -> NeonCrimson
                                        card.flipped -> Color(0xFF28283B)
                                        else -> Color(0xFF14141F)
                                    }
                                )
                                .border(
                                    1.2.dp,
                                    if (faceUp) NeonWhitePure.copy(alpha = 0.7f) else NeonCrimsonBright.copy(alpha = 0.5f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable(enabled = !busy && !faceUp) {
                                    deck = deck.mapIndexed { i, item -> if (i == idx) item.copy(flipped = true) else item }
                                    selectedIndices = selectedIndices + idx
                                    if (selectedIndices.size == 2) moves++
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (faceUp) {
                                Icon(
                                    imageVector = icons[card.symbolIdx],
                                    contentDescription = null,
                                    tint = NeonWhitePure,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Memory,
                                    contentDescription = "Hidden card",
                                    tint = NeonCrimsonBright.copy(alpha = 0.4f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (won) "MATCHED!" else "MEMORY",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = if (won) NeonCrimsonBright else palette.textPrimary
            )
            Text(
                text = "Moves: $moves",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textSecondary
            )
            Button(
                onClick = {
                    deck = createMemoryDeck()
                    selectedIndices = emptyList()
                    moves = 0
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Shuffle")
            }
        }
    }
}

private fun createMemoryDeck(): List<MemoryCard> =
    (0 until 8).flatMap { listOf(it, it) }.shuffled().mapIndexed { idx, sym -> MemoryCard(idx, sym) }
