package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Save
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FsEntry
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonSuccess
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.PlusJakartaFontFamily
import kotlinx.coroutines.delay

@Composable
fun NotepadApp(
    files: List<FsEntry>,
    activePath: String,
    activeContent: String,
    onSelectFile: (String) -> Unit,
    onSaveContent: (String, String) -> Unit,
    onCreateNote: (String) -> Unit
) {
    val palette = LocalApexNeonPalette.current
    val textFiles = remember(files) {
        files.filter { !it.isDirectory && !it.name.endsWith(".png", true) && !it.name.endsWith(".jpg", true) }
    }
    var editorText by remember(activePath, activeContent) { mutableStateOf(activeContent) }
    var useMono by remember { mutableStateOf(true) }
    var justSaved by remember { mutableStateOf(false) }

    LaunchedEffect(justSaved) {
        if (justSaved) {
            delay(1400L)
            justSaved = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            textFiles.take(10).forEach { file ->
                FilterChip(
                    selected = file.relativePath == activePath,
                    onClick = { onSelectFile(file.relativePath) },
                    label = { Text(file.name, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCrimson,
                        selectedLabelColor = NeonWhitePure,
                        labelColor = palette.textPrimary
                    )
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        onSaveContent(activePath, editorText)
                        justSaved = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (justSaved) NeonSuccess else NeonCrimson,
                        contentColor = NeonWhitePure
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = if (justSaved) Icons.Rounded.Check else Icons.Rounded.Save,
                        contentDescription = "Save",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (justSaved) "Saved" else "Save")
                }

                OutlinedButton(
                    onClick = { onCreateNote("Note_${textFiles.size + 1}.txt") },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "New", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New")
                }
            }

            IconButton(onClick = { useMono = !useMono }) {
                Icon(
                    imageVector = Icons.Rounded.Code,
                    contentDescription = "Font",
                    tint = if (useMono) NeonCrimsonBright else palette.textSecondary
                )
            }
        }

        OutlinedTextField(
            value = editorText,
            onValueChange = { editorText = it },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            textStyle = TextStyle(
                fontFamily = if (useMono) JetBrainsMonoFontFamily else PlusJakartaFontFamily,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = palette.textPrimary
            ),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonCrimsonBright,
                unfocusedBorderColor = palette.neonWhiteBorder.copy(alpha = 0.45f),
                focusedContainerColor = palette.cardSurface,
                unfocusedContainerColor = palette.cardSurface,
                cursorColor = NeonCrimsonBright
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "C:\\${activePath.replace('/', '\\')}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
            Text(
                text = "${editorText.length} chars",
                style = MaterialTheme.typography.labelSmall,
                color = NeonCrimsonBright
            )
        }
    }
}

@Composable
fun RecycleBinApp(
    deletedFiles: List<FsEntry>,
    onRestoreFile: (String) -> Unit,
    onRestoreAll: () -> Unit,
    onEmptyBin: () -> Unit
) {
    val palette = LocalApexNeonPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onRestoreAll,
                enabled = deletedFiles.isNotEmpty(),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.RestoreFromTrash, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Restore")
            }

            Button(
                onClick = onEmptyBin,
                enabled = deletedFiles.isNotEmpty(),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure)
            ) {
                Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Empty")
            }
        }

        if (deletedFiles.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Trash is empty", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(deletedFiles, key = { it.relativePath }) { file ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.cardSurface)
                            .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(file.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text(file.sizeLabel, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                        OutlinedButton(onClick = { onRestoreFile(file.relativePath) }, shape = RoundedCornerShape(10.dp)) {
                            Text("Restore", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
