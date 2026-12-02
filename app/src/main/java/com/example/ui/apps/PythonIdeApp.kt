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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FsEntry
import com.example.model.TerminalEntry
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonSuccess
import com.example.ui.theme.NeonWhiteFrost
import com.example.ui.theme.NeonWhitePure

@Composable
fun PythonIdeApp(
    pythonFiles: List<FsEntry>,
    activePath: String,
    code: String,
    output: String,
    error: String?,
    elapsedMs: Long,
    replHistory: List<TerminalEntry>,
    onSelectFile: (String) -> Unit,
    onCodeChange: (String) -> Unit,
    onRunCode: (String) -> Unit,
    onNewScript: (String) -> Unit,
    onRunRepl: (String) -> Unit
) {
    val palette = LocalApexNeonPalette.current
    var modeTab by remember { mutableIntStateOf(0) } // 0 = Editor, 1 = REPL
    var replInput by remember { mutableStateOf("") }
    val replListState = rememberLazyListState()

    LaunchedEffect(replHistory.size) {
        if (replHistory.isNotEmpty()) replListState.animateScrollToItem(replHistory.lastIndex)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090910))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Mode Switch + Run Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = modeTab == 0,
                    onClick = { modeTab = 0 },
                    label = { Text("Editor") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCrimson,
                        selectedLabelColor = NeonWhitePure,
                        labelColor = NeonWhiteFrost
                    )
                )
                FilterChip(
                    selected = modeTab == 1,
                    onClick = { modeTab = 1 },
                    label = { Text("REPL >>>") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCrimson,
                        selectedLabelColor = NeonWhitePure,
                        labelColor = NeonWhiteFrost
                    )
                )
            }

            if (modeTab == 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { onNewScript("script_${pythonFiles.size + 1}.py") },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "New script", tint = NeonWhitePure, modifier = Modifier.size(16.dp))
                    }
                    Button(
                        onClick = { onRunCode(code) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Run", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Run")
                    }
                }
            }
        }

        if (modeTab == 0) {
            // .py Files Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                pythonFiles.forEach { file ->
                    val selected = file.relativePath == activePath
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) NeonCrimson.copy(alpha = 0.25f) else Color(0xFF14141E))
                            .border(
                                1.dp,
                                if (selected) NeonCrimsonBright else Color(0x33FFFFFF),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { onSelectFile(file.relativePath) }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = file.name,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = if (selected) NeonWhitePure else Color(0xFFB4B8C8)
                        )
                    }
                }
            }

            // Code Editor
            OutlinedTextField(
                value = code,
                onValueChange = onCodeChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.3f),
                textStyle = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = NeonWhitePure
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCrimsonBright,
                    unfocusedBorderColor = Color(0x33FFFFFF),
                    focusedContainerColor = Color(0xFF0E0E17),
                    unfocusedContainerColor = Color(0xFF0E0E17),
                    cursorColor = NeonCrimsonBright
                )
            )

            // Output Console
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.75f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF06060A))
                    .border(1.dp, Color(0x44FF1744), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("OUTPUT", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = NeonCrimsonBright)
                    if (elapsedMs > 0L) {
                        Text("${elapsedMs}ms", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = NeonSuccess)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    if (output.isNotEmpty()) {
                        Text(
                            text = output,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = NeonWhiteFrost
                        )
                    }
                    if (error != null) {
                        Text(
                            text = error,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = NeonCrimsonBright
                        )
                    }
                    if (output.isEmpty() && error == null) {
                        Text(
                            text = "Tap Run to execute Python 3.",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = Color(0x66FFFFFF)
                        )
                    }
                }
            }
        } else {
            // Interactive Python 3 REPL
            val quickSnippets = remember {
                listOf("2 ** 16", "[x*x for x in range(1,7)]", "sum(range(101))", "math.pi", "clear")
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickSnippets.forEach { snip ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF17131D))
                            .border(1.dp, NeonCrimsonBright.copy(alpha = 0.5f), RoundedCornerShape(50))
                            .clickable { onRunRepl(snip) }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(snip, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = NeonWhiteFrost)
                    }
                }
            }

            LazyColumn(
                state = replListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF06060A))
                    .border(1.dp, Color(0x33FF1744), RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(replHistory, key = { it.id }) { item ->
                    val col = when {
                        item.isError -> NeonCrimsonBright
                        item.isAccent -> NeonCrimsonBright
                        item.isCommand -> NeonWhitePure
                        else -> NeonSuccess
                    }
                    Text(
                        text = item.text,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = if (item.isCommand) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.sp,
                        color = col
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = replInput,
                    onValueChange = { replInput = it },
                    placeholder = {
                        Text(">>> print('ApexOS')", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = Color(0x77FFFFFF))
                    },
                    singleLine = true,
                    textStyle = TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = NeonWhitePure),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            onRunRepl(replInput)
                            replInput = ""
                        }
                    ),
                    shape = RoundedCornerShape(10.dp),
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
                        onRunRepl(replInput)
                        replInput = ""
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NeonCrimson)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Evaluate", tint = NeonWhitePure)
                }
            }
        }
    }
}
