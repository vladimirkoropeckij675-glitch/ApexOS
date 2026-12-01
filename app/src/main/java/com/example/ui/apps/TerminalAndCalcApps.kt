package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TerminalEntry
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonCrimsonDeep
import com.example.ui.theme.NeonWhiteFrost
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.OrbitronFontFamily
import java.text.DecimalFormat

@Composable
fun TerminalApp(
    entries: List<TerminalEntry>,
    onExecuteCommand: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val quickCommands = remember {
        listOf("neofetch", "author", "sysinfo", "dir", "theme light", "theme dark", "help", "clear")
    }

    LaunchedEffect(entries.size) {
        if (entries.isNotEmpty()) {
            listState.animateScrollToItem(entries.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07070C))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Quick Command Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickCommands.forEach { cmd ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF17131D))
                        .border(1.dp, NeonCrimsonBright.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .clickable { onExecuteCommand(cmd) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = cmd,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = NeonWhiteFrost
                    )
                }
            }
        }

        // Terminal Output Log
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0A0A11))
                .border(1.dp, Color(0x33FF1744), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(entries, key = { it.id }) { line ->
                val textColor = when {
                    line.isError -> NeonCrimsonBright
                    line.isCommand -> NeonWhitePure
                    line.isAccent -> NeonCrimsonBright
                    else -> Color(0xFFD5D8E5)
                }
                Text(
                    text = line.text,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = if (line.isCommand || line.isAccent) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = textColor
                )
            }
        }

        // Command Input Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = {
                    Text(
                        text = "PS C:\\Users\\ApexMods> enter command...",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = Color(0x88FFFFFF)
                    )
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = NeonWhitePure
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        onExecuteCommand(input)
                        input = ""
                    }
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCrimsonBright,
                    unfocusedBorderColor = Color(0x44FFFFFF),
                    cursorColor = NeonCrimsonBright,
                    focusedContainerColor = Color(0xFF12121B),
                    unfocusedContainerColor = Color(0xFF12121B)
                ),
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = {
                    onExecuteCommand(input)
                    input = ""
                },
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NeonCrimson)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Run terminal command",
                    tint = NeonWhitePure
                )
            }
        }
    }
}

@Composable
fun CalculatorApp() {
    val palette = LocalApexNeonPalette.current
    var display by remember { mutableStateOf("0") }
    var expression by remember { mutableStateOf("") }
    var storedOperand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetOnNextDigit by remember { mutableStateOf(false) }

    val formatter = remember { DecimalFormat("#.########") }

    fun formatNum(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        return formatter.format(value)
    }

    fun calculate(a: Double, b: Double, op: String): Double = when (op) {
        "+" -> a + b
        "-" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) Double.NaN else a / b
        else -> b
    }

    fun onKeyPress(key: String) {
        when (key) {
            "C" -> {
                display = "0"
                expression = ""
                storedOperand = null
                pendingOp = null
                resetOnNextDigit = false
            }
            "⌫" -> {
                display = if (display.length > 1 && display != "Error") display.dropLast(1) else "0"
            }
            "±" -> {
                val n = display.toDoubleOrNull() ?: return
                display = formatNum(-n)
            }
            "%" -> {
                val n = display.toDoubleOrNull() ?: return
                display = formatNum(n / 100.0)
            }
            "+", "-", "×", "÷" -> {
                val current = display.toDoubleOrNull() ?: 0.0
                if (storedOperand != null && pendingOp != null && !resetOnNextDigit) {
                    val res = calculate(storedOperand!!, current, pendingOp!!)
                    storedOperand = res
                    display = formatNum(res)
                } else {
                    storedOperand = current
                }
                pendingOp = key
                expression = "${formatNum(storedOperand!!)} $key"
                resetOnNextDigit = true
            }
            "=" -> {
                val a = storedOperand
                val op = pendingOp
                val b = display.toDoubleOrNull()
                if (a != null && op != null && b != null) {
                    val res = calculate(a, b, op)
                    expression = "${formatNum(a)} $op ${formatNum(b)} ="
                    display = formatNum(res)
                    storedOperand = null
                    pendingOp = null
                    resetOnNextDigit = true
                }
            }
            "." -> {
                if (resetOnNextDigit) {
                    display = "0."
                    resetOnNextDigit = false
                } else if (!display.contains(".")) {
                    display += "."
                }
            }
            else -> {
                if (resetOnNextDigit || display == "0" || display == "Error") {
                    display = key
                    resetOnNextDigit = false
                } else if (display.length < 13) {
                    display += key
                }
            }
        }
    }

    val rows = remember {
        listOf(
            listOf("C", "⌫", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("±", "0", ".", "=")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Neon Display Panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.cardSurface)
                .border(1.2.dp, palette.neonWhiteBorder.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = expression.ifEmpty { "Standard • Neon" },
                style = MaterialTheme.typography.bodySmall,
                color = NeonCrimsonBright,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = display,
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Keypad
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        val isEquals = key == "="
                        val isOperator = key in listOf("÷", "×", "-", "+", "%", "C", "⌫")
                        val shape = RoundedCornerShape(14.dp)

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(shape)
                                .background(
                                    when {
                                        isEquals -> Brush.linearGradient(listOf(NeonCrimsonBright, NeonCrimsonDeep))
                                        isOperator -> Brush.linearGradient(
                                            listOf(
                                                NeonCrimson.copy(alpha = 0.18f),
                                                palette.cardSurface
                                            )
                                        )
                                        else -> Brush.linearGradient(listOf(palette.cardSurface, palette.cardSurface))
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (isEquals) NeonWhitePure.copy(alpha = 0.75f)
                                    else if (isOperator) NeonCrimsonBright.copy(alpha = 0.5f)
                                    else palette.neonWhiteBorder.copy(alpha = 0.35f),
                                    shape
                                )
                                .clickable { onKeyPress(key) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                fontFamily = if (isEquals || isOperator) OrbitronFontFamily else MaterialTheme.typography.titleLarge.fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = when {
                                    isEquals -> NeonWhitePure
                                    isOperator -> NeonCrimsonBright
                                    else -> palette.textPrimary
                                },
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
