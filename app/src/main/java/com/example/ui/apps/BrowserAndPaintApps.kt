package com.example.ui.apps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.InvertColors
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.neonBorderBrush
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonCrimsonSoft
import com.example.ui.theme.NeonWhitePure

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
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.cardSurface)
                .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                brushColors.forEach { color ->
                    val isSelected = selectedColor == color
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 26.dp else 20.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) NeonCrimsonBright else Color(0x66888888),
                                shape = CircleShape
                            )
                            .clickable { selectedColor = color }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { brushSize = if (brushSize >= 18f) 6f else brushSize + 4f }) {
                    Text("${brushSize.toInt()}px", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = NeonCrimsonBright)
                }
                IconButton(onClick = { darkCanvas = !darkCanvas }) {
                    Icon(Icons.Rounded.InvertColors, contentDescription = "Backdrop", tint = palette.textPrimary)
                }
                IconButton(onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) }) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo", tint = palette.textPrimary)
                }
                IconButton(onClick = { strokes.clear() }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear", tint = NeonCrimsonBright)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(if (darkCanvas) Color(0xFF07070C) else Color(0xFFF9FAFD))
                .border(1.2.dp, neonBorderBrush(true), RoundedCornerShape(16.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedColor, brushSize) {
                        detectDragGestures(
                            onDragStart = { offset -> activePoints = listOf(offset) },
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
                            onDragCancel = { activePoints = emptyList() }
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
                    drawPath(path, stroke.color.copy(alpha = 0.28f), style = Stroke(stroke.width * 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawPath(path, stroke.color, style = Stroke(stroke.width, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                strokes.forEach { drawNeonPath(it) }
                if (activePoints.isNotEmpty()) drawNeonPath(NeonStroke(activePoints, selectedColor, brushSize))
            }
        }
    }
}
