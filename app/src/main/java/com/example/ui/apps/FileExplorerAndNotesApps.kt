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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Storage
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VirtualFile
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonSuccess
import com.example.ui.theme.NeonWhitePure
import com.example.ui.theme.PlusJakartaFontFamily
import kotlinx.coroutines.delay

@Composable
fun FileExplorerApp(
    files: List<VirtualFile>,
    onOpenFile: (String) -> Unit,
    onCreateFile: (String, String) -> Unit,
    onDeleteFile: (String) -> Unit
) {
    val palette = LocalApexNeonPalette.current
    val folders = remember { listOf("All", "Desktop", "Documents", "ApexMods") }
    var selectedFolder by remember { mutableStateOf("All") }
    var newFileCounter by remember { mutableStateOf(1) }

    val filteredFiles = remember(files, selectedFolder) {
        if (selectedFolder == "All") files else files.filter { it.folder == selectedFolder }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Address Bar & New File Action
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.cardSurface)
                    .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Folder, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(18.dp))
                Text(
                    text = "This PC  >  ApexOS (C:)  >  $selectedFolder",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = {
                    val folder = if (selectedFolder == "All") "Documents" else selectedFolder
                    onCreateFile("ApexNote_${newFileCounter++}.txt", folder)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create new file", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("New")
            }
        }

        // Folder Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            folders.forEach { folder ->
                FilterChip(
                    selected = selectedFolder == folder,
                    onClick = { selectedFolder = folder },
                    label = { Text(folder) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCrimson,
                        selectedLabelColor = NeonWhitePure,
                        labelColor = palette.textPrimary
                    )
                )
            }
        }

        // Drive Storage Bar (ApexOS C:)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.cardSurface)
                .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Storage, contentDescription = null, tint = NeonCrimsonBright)
                    Text("ApexOS NVMe (C:)", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                }
                Text("328 GB free of 512 GB", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.neonWhiteBorder.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.36f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(NeonCrimson, NeonCrimsonBright, NeonWhitePure)))
                )
            }
        }

        // Files List
        if (filteredFiles.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("This folder is empty", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredFiles, key = { it.id }) { file ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.cardSurface)
                            .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .clickable { onOpenFile(file.id) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(NeonCrimson.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, tint = NeonCrimsonBright)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = file.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${file.folder} • ${file.sizeLabel} • ${file.modifiedDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        IconButton(onClick = { onDeleteFile(file.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Move ${file.name} to Recycle Bin",
                                tint = palette.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotepadApp(
    files: List<VirtualFile>,
    activeFileId: String,
    onSelectFile: (String) -> Unit,
    onSaveContent: (String, String) -> Unit,
    onCreateNote: (String) -> Unit
) {
    val palette = LocalApexNeonPalette.current
    val currentFile = files.firstOrNull { it.id == activeFileId } ?: files.firstOrNull()
    var editorText by remember(currentFile?.id) { mutableStateOf(currentFile?.content ?: "") }
    var useMono by remember { mutableStateOf(true) }
    var justSaved by remember { mutableStateOf(false) }

    LaunchedEffect(justSaved) {
        if (justSaved) {
            delay(1600L)
            justSaved = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // File tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            files.forEach { file ->
                FilterChip(
                    selected = file.id == currentFile?.id,
                    onClick = { onSelectFile(file.id) },
                    label = { Text(file.name, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCrimson,
                        selectedLabelColor = NeonWhitePure,
                        labelColor = palette.textPrimary
                    )
                )
            }
        }

        // Toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        currentFile?.let {
                            onSaveContent(it.id, editorText)
                            justSaved = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (justSaved) NeonSuccess else NeonCrimson,
                        contentColor = NeonWhitePure
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = if (justSaved) Icons.Rounded.Check else Icons.Rounded.Save,
                        contentDescription = "Save note",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (justSaved) "Saved" else "Save")
                }

                OutlinedButton(
                    onClick = {
                        onCreateNote("Note_${files.size + 1}.txt")
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "New note", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New")
                }
            }

            IconButton(onClick = { useMono = !useMono }) {
                Icon(
                    imageVector = Icons.Rounded.Code,
                    contentDescription = "Toggle monospace font",
                    tint = if (useMono) NeonCrimsonBright else palette.textSecondary
                )
            }
        }

        // Text Editor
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

        // Status footer
        val wordCount = remember(editorText) {
            editorText.trim().split("\\s+".toRegex()).count { it.isNotEmpty() }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "UTF-8 • ${if (useMono) "JetBrains Mono" else "Plus Jakarta Sans"}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
            Text(
                text = "$wordCount words • ${editorText.length} chars",
                style = MaterialTheme.typography.labelSmall,
                color = NeonCrimsonBright
            )
        }
    }
}

@Composable
fun RecycleBinApp(
    deletedFiles: List<VirtualFile>,
    onRestoreFile: (String) -> Unit,
    onRestoreAll: () -> Unit,
    onEmptyBin: () -> Unit
) {
    val palette = LocalApexNeonPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                Text("Restore All")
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
                Text("Empty Bin")
            }
        }

        if (deletedFiles.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = null,
                        tint = NeonCrimsonBright.copy(alpha = 0.7f),
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "Recycle Bin is empty",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Deleted files from File Explorer appear here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(deletedFiles, key = { it.id }) { file ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.cardSurface)
                            .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(file.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text("Original: ${file.folder} • ${file.sizeLabel}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        }
                        OutlinedButton(onClick = { onRestoreFile(file.id) }, shape = RoundedCornerShape(10.dp)) {
                            Text("Restore", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
