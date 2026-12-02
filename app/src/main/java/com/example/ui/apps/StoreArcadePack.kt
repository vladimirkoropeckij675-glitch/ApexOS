package com.example.ui.apps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.OrbitronFontFamily
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

// ============================================================================
// 1. NEON BLOCKS (TETRIS-STYLE FALLING PUZZLE)
// ============================================================================
private val blockShapes: List<List<Pair<Int, Int>>> = listOf(
    listOf(0 to 0, 1 to 0, 2 to 0, 3 to 0), // I
    listOf(0 to 0, 1 to 0, 0 to 1, 1 to 1), // O
    listOf(1 to 0, 0 to 1, 1 to 1, 2 to 1), // T
    listOf(0 to 0, 0 to 1, 1 to 1, 2 to 1), // J
    listOf(2 to 0, 0 to 1, 1 to 1, 2 to 1), // L
    listOf(1 to 0, 2 to 0, 0 to 1, 1 to 1)  // S
)

@Composable
fun BlocksGameApp() {
    val palette = LocalApexNeonPalette.current
    val cols = 10
    val rows = 16
    var grid by remember { mutableStateOf(List(rows * cols) { 0 }) }
    var piece by remember { mutableStateOf(blockShapes.random()) }
    var px by remember { mutableIntStateOf(3) }
    var py by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var gameOver by remember { mutableStateOf(false) }

    fun canPlace(cells: List<Pair<Int, Int>>, nx: Int, ny: Int, board: List<Int>): Boolean {
        return cells.all { (cx, cy) ->
            val gx = nx + cx
            val gy = ny + cy
            gx in 0 until cols && gy in 0 until rows && board[gy * cols + gx] == 0
        }
    }

    fun lockAndSpawn() {
        val next = grid.toMutableList()
        piece.forEach { (cx, cy) ->
            val gx = px + cx
            val gy = py + cy
            if (gx in 0 until cols && gy in 0 until rows) next[gy * cols + gx] = 1
        }
        // Clear full rows
        val remaining = mutableListOf<List<Int>>()
        var cleared = 0
        for (r in 0 until rows) {
            val rowSlice = next.subList(r * cols, (r + 1) * cols)
            if (rowSlice.all { it != 0 }) cleared++ else remaining.add(rowSlice.toList())
        }
        if (cleared > 0) score += cleared * 100
        val padded = List(cleared) { List(cols) { 0 } } + remaining
        val flat = padded.flatten()
        grid = flat

        val np = blockShapes.random()
        px = 3
        py = 0
        piece = np
        if (!canPlace(np, 3, 0, flat)) gameOver = true
    }

    LaunchedEffect(gameOver) {
        while (!gameOver) {
            delay(420L)
            if (canPlace(piece, px, py + 1, grid)) py++ else lockAndSpawn()
        }
    }

    Row(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(cols.toFloat() / rows.toFloat())
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF090910))
                .border(1.2.dp, NeonCrimsonBright.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                .padding(4.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cw = size.width / cols
                val ch = size.height / rows
                for (r in 0 until rows) for (c in 0 until cols) {
                    if (grid[r * cols + c] != 0) {
                        drawRoundRect(
                            color = NeonCrimson,
                            topLeft = Offset(c * cw + 1f, r * ch + 1f),
                            size = Size(cw - 2f, ch - 2f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                }
                piece.forEach { (cx, cy) ->
                    val gx = px + cx
                    val gy = py + cy
                    if (gx in 0 until cols && gy in 0 until rows) {
                        drawRoundRect(
                            color = NeonWhitePure,
                            topLeft = Offset(gx * cw + 1f, gy * ch + 1f),
                            size = Size(cw - 2f, ch - 2f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (gameOver) "GAME OVER" else "SCORE $score",
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = NeonCrimsonBright
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ArcadeBtn(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Left") {
                    if (!gameOver && canPlace(piece, px - 1, py, grid)) px--
                }
                ArcadeBtn(Icons.Rounded.RotateRight, "Rotate") {
                    if (!gameOver) {
                        val rot = piece.map { (cx, cy) -> (2 - cy) to cx }
                        val minX = rot.minOf { it.first }
                        val minY = rot.minOf { it.second }
                        val norm = rot.map { (cx, cy) -> (cx - minX) to (cy - minY) }
                        if (canPlace(norm, px, py, grid)) piece = norm
                    }
                }
                ArcadeBtn(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "Right") {
                    if (!gameOver && canPlace(piece, px + 1, py, grid)) px++
                }
                ArcadeBtn(Icons.Rounded.KeyboardArrowDown, "Drop") {
                    if (!gameOver && canPlace(piece, px, py + 1, grid)) py++
                }
            }
            Button(
                onClick = {
                    grid = List(rows * cols) { 0 }
                    piece = blockShapes.random()
                    px = 3
                    py = 0
                    score = 0
                    gameOver = false
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                shape = RoundedCornerShape(9.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Restart", fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun ArcadeBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, desc: String, onClick: () -> Unit) {
    val palette = LocalApexNeonPalette.current
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(palette.cardSurface)
            .border(1.dp, NeonCrimsonBright.copy(alpha = 0.55f), RoundedCornerShape(9.dp))
    ) {
        Icon(icon, contentDescription = desc, tint = palette.textPrimary, modifier = Modifier.size(19.dp))
    }
}

// ============================================================================
// 2. NEON BREAKER (BRICK BREAKER ARCADE)
// ============================================================================
@Composable
fun BreakoutGameApp() {
    var paddleX by remember { mutableFloatStateOf(0.5f) }
    var ballX by remember { mutableFloatStateOf(0.5f) }
    var ballY by remember { mutableFloatStateOf(0.72f) }
    var vx by remember { mutableFloatStateOf(0.011f) }
    var vy by remember { mutableFloatStateOf(-0.014f) }
    var bricks by remember { mutableStateOf(List(24) { true }) } // 3 rows x 8 cols
    var score by remember { mutableIntStateOf(0) }
    var lost by remember { mutableStateOf(false) }

    LaunchedEffect(lost) {
        while (!lost) {
            delay(16L)
            ballX += vx
            ballY += vy
            if (ballX <= 0.03f || ballX >= 0.97f) vx = -vx
            if (ballY <= 0.04f) vy = -vy
            if (ballY >= 0.87f && ballY <= 0.92f && abs(ballX - paddleX) < 0.14f) {
                vy = -abs(vy)
                vx = ((ballX - paddleX) * 0.11f).coerceIn(-0.02f, 0.02f)
            }
            if (ballY > 0.99f) lost = true

            // Check brick hits
            val cols = 8
            val next = bricks.toMutableList()
            for (r in 0 until 3) {
                val top = 0.12f + r * 0.09f
                val bottom = top + 0.065f
                if (ballY in top..bottom) {
                    val col = (ballX * cols).toInt().coerceIn(0, cols - 1)
                    val idx = r * cols + col
                    if (next[idx]) {
                        next[idx] = false
                        vy = -vy
                        score += 20
                        bricks = next
                        break
                    }
                }
            }
            if (bricks.none { it }) bricks = List(24) { true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF090910))
            .border(1.2.dp, NeonCrimsonBright.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    paddleX = (paddleX + dragAmount.x / size.width.coerceAtLeast(1)).coerceIn(0.12f, 0.88f)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cols = 8
            val bw = size.width / cols
            for (r in 0 until 3) for (c in 0 until cols) {
                if (bricks[r * cols + c]) {
                    drawRoundRect(
                        color = if (r % 2 == 0) NeonCrimsonBright else NeonWhitePure,
                        topLeft = Offset(c * bw + 4f, size.height * (0.12f + r * 0.09f)),
                        size = Size(bw - 8f, size.height * 0.062f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
            // Paddle
            val pw = size.width * 0.22f
            drawRoundRect(
                color = NeonWhitePure,
                topLeft = Offset(paddleX * size.width - pw / 2f, size.height * 0.89f),
                size = Size(pw, 10.dp.toPx()),
                cornerRadius = CornerRadius(8f, 8f)
            )
            // Ball
            drawCircle(color = NeonCrimsonBright, radius = 8.dp.toPx(), center = Offset(ballX * size.width, ballY * size.height))
            drawCircle(color = NeonWhitePure, radius = 4.dp.toPx(), center = Offset(ballX * size.width, ballY * size.height))
        }

        Text(
            text = "SCORE $score • DRAG PADDLE",
            fontFamily = OrbitronFontFamily,
            fontSize = 11.sp,
            color = NeonWhitePure,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp)
        )

        if (lost) {
            Button(
                onClick = {
                    ballX = 0.5f; ballY = 0.72f; vx = 0.011f; vy = -0.014f
                    bricks = List(24) { true }; score = 0; lost = false
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                modifier = Modifier.align(Alignment.Center)
            ) { Text("Play Again") }
        }
    }
}

// ============================================================================
// 3. NEON PONG VS AI (60 FPS LANDSCAPE DUEL)
// ============================================================================
@Composable
fun PongGameApp() {
    var playerY by remember { mutableFloatStateOf(0.5f) }
    var aiY by remember { mutableFloatStateOf(0.5f) }
    var bx by remember { mutableFloatStateOf(0.5f) }
    var by by remember { mutableFloatStateOf(0.5f) }
    var vx by remember { mutableFloatStateOf(0.014f) }
    var vy by remember { mutableFloatStateOf(0.010f) }
    var playerScore by remember { mutableIntStateOf(0) }
    var aiScore by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            bx += vx
            by += vy
            if (by <= 0.05f || by >= 0.95f) vy = -vy
            // AI tracks ball smoothly
            aiY += ((by - aiY) * 0.09f).coerceIn(-0.018f, 0.018f)
            aiY = aiY.coerceIn(0.14f, 0.86f)

            // Player paddle left (x = 0.06)
            if (bx in 0.05f..0.09f && abs(by - playerY) < 0.14f) {
                vx = abs(vx).coerceAtLeast(0.013f)
                vy = ((by - playerY) * 0.12f)
            }
            // AI paddle right (x = 0.94)
            if (bx in 0.91f..0.95f && abs(by - aiY) < 0.14f) {
                vx = -abs(vx)
                vy = ((by - aiY) * 0.12f)
            }
            if (bx < 0f) {
                aiScore++
                bx = 0.5f; by = 0.5f; vx = 0.013f; vy = (Random.nextFloat() - 0.5f) * 0.02f
            } else if (bx > 1f) {
                playerScore++
                bx = 0.5f; by = 0.5f; vx = -0.013f; vy = (Random.nextFloat() - 0.5f) * 0.02f
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF080810))
            .border(1.2.dp, NeonCrimsonBright.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    playerY = (playerY + dragAmount.y / size.height.coerceAtLeast(1)).coerceIn(0.14f, 0.86f)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ph = size.height * 0.24f
            // Center dashed divider
            drawLine(
                color = NeonWhitePure.copy(alpha = 0.2f),
                start = Offset(size.width / 2f, 0f),
                end = Offset(size.width / 2f, size.height),
                strokeWidth = 2f
            )
            // Player Paddle (White)
            drawRoundRect(
                color = NeonWhitePure,
                topLeft = Offset(size.width * 0.05f, playerY * size.height - ph / 2f),
                size = Size(10.dp.toPx(), ph),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // AI Paddle (Crimson)
            drawRoundRect(
                color = NeonCrimsonBright,
                topLeft = Offset(size.width * 0.95f - 10.dp.toPx(), aiY * size.height - ph / 2f),
                size = Size(10.dp.toPx(), ph),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Ball
            drawCircle(color = NeonCrimsonBright.copy(alpha = 0.45f), radius = 12.dp.toPx(), center = Offset(bx * size.width, by * size.height))
            drawCircle(color = NeonWhitePure, radius = 6.dp.toPx(), center = Offset(bx * size.width, by * size.height))
        }

        Text(
            text = "YOU $playerScore  :  $aiScore AI",
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = NeonWhitePure,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp)
        )
    }
}
