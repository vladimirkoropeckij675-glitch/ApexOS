package com.example.ui.apps

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FsEntry
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalApexNeonPalette
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonBright
import com.example.ui.theme.NeonWhitePure
import java.io.File
import java.util.Locale

@Composable
fun PcFileExplorerApp(
    currentPath: String,
    entries: List<FsEntry>,
    usedBytes: Long,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit,
    onOpenFile: (String) -> Unit,
    onCreateFolder: (String) -> Unit,
    onCreateFile: (String) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onImportUri: (Uri) -> Unit,
    onExportFile: (String, Uri) -> Unit,
    resolveRealFile: (String) -> File?
) {
    val palette = LocalApexNeonPalette.current
    var isGridView by remember { mutableStateOf(false) }
    var dialogMode by remember { mutableStateOf<String?>(null) } // "folder" or "file"
    var dialogInput by remember { mutableStateOf("") }
    var pendingExportPath by remember { mutableStateOf<String?>(null) }
    var previewImageFile by remember { mutableStateOf<File?>(null) }

    // Real Android SAF Import & Export launchers (zero prohibited permissions)
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportUri(uri)
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val path = pendingExportPath
        if (uri != null && path != null) {
            onExportFile(path, uri)
        }
        pendingExportPath = null
    }

    val quickFolders = remember {
        listOf("" to "C:\\", "Desktop" to "Desktop", "Documents" to "Documents", "Downloads" to "Downloads", "Python" to "Python", "Pictures" to "Pictures")
    }

    fun handleEntryClick(entry: FsEntry) {
        if (entry.isDirectory) {
            onNavigate(entry.relativePath)
        } else {
            val lower = entry.name.lowercase(Locale.US)
            if (lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".webp")) {
                previewImageFile = resolveRealFile(entry.relativePath)
            } else {
                onOpenFile(entry.relativePath)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // PC Address & Actions Toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onNavigateUp,
                enabled = currentPath.isNotEmpty(),
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Up",
                    tint = if (currentPath.isNotEmpty()) palette.textPrimary else palette.textSecondary.copy(alpha = 0.4f)
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.cardSurface)
                    .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentPath.isEmpty()) "C:\\" else "C:\\${currentPath.replace('/', '\\')}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = { isGridView = !isGridView },
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = if (isGridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                    contentDescription = "Switch view",
                    tint = palette.textPrimary
                )
            }
        }

        // Command Strip: New Folder, New File, Import from Phone
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExplorerActionChip(Icons.Rounded.CreateNewFolder, "Folder") {
                dialogInput = ""
                dialogMode = "folder"
            }
            ExplorerActionChip(Icons.Rounded.NoteAdd, "File") {
                dialogInput = ""
                dialogMode = "file"
            }
            ExplorerActionChip(Icons.Rounded.UploadFile, "Import Phone File", accent = true) {
                importLauncher.launch(arrayOf("*/*"))
            }
        }

        // Quick Access Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickFolders.forEach { (path, label) ->
                FilterChip(
                    selected = currentPath == path,
                    onClick = { onNavigate(path) },
                    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCrimson,
                        selectedLabelColor = NeonWhitePure,
                        labelColor = palette.textPrimary
                    )
                )
            }
        }

        // Compact Drive C: Meter
        val usedKb = String.format(Locale.US, "%.1f KB", usedBytes / 1024.0)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(palette.cardSurface)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Local Disk (C:)", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.neonWhiteBorder.copy(alpha = 0.25f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.24f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(NeonCrimson, NeonCrimsonBright, NeonWhitePure)))
                )
            }
            Text("$usedKb used", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
        }

        // Entries Area (Grid or List)
        if (entries.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Empty folder", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            }
        } else if (isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(entries, key = { it.relativePath }) { entry ->
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.cardSurface)
                            .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .clickable { handleEntryClick(entry) }
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FileTypeIcon(entry, Modifier.size(28.dp))
                        Text(
                            text = entry.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(entry.sizeLabel, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(entries, key = { it.relativePath }) { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.cardSurface)
                            .border(1.dp, palette.neonWhiteBorder.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable { handleEntryClick(entry) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FileTypeIcon(entry, Modifier.size(24.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${entry.sizeLabel} • ${entry.modifiedDate}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                        if (!entry.isDirectory) {
                            IconButton(
                                onClick = {
                                    pendingExportPath = entry.relativePath
                                    exportLauncher.launch(entry.name)
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = "Export to phone",
                                    tint = palette.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { onDeleteEntry(entry.relativePath) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete",
                                tint = NeonCrimsonBright,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Create Folder / File Dialog
    if (dialogMode != null) {
        val isFolder = dialogMode == "folder"
        AlertDialog(
            onDismissRequest = { dialogMode = null },
            title = { Text(if (isFolder) "New Folder" else "New File") },
            text = {
                OutlinedTextField(
                    value = dialogInput,
                    onValueChange = { dialogInput = it },
                    placeholder = { Text(if (isFolder) "Folder name" else "script.py or note.txt") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (dialogInput.isNotBlank()) {
                            if (isFolder) onCreateFolder(dialogInput) else onCreateFile(dialogInput)
                        }
                        dialogMode = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure)
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogMode = null }) { Text("Cancel") }
            }
        )
    }

    // Inline Real Image Viewer Dialog
    previewImageFile?.let { imgFile ->
        val bmp = remember(imgFile.path) { runCatching { BitmapFactory.decodeFile(imgFile.absolutePath) }.getOrNull() }
        AlertDialog(
            onDismissRequest = { previewImageFile = null },
            title = { Text(imgFile.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            text = {
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = imgFile.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Text("Unable to decode image.")
                }
            },
            confirmButton = {
                TextButton(onClick = { previewImageFile = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ExplorerActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalApexNeonPalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (accent) NeonCrimson else palette.cardSurface)
            .border(
                1.dp,
                if (accent) NeonWhitePure.copy(alpha = 0.6f) else palette.neonWhiteBorder.copy(alpha = 0.4f),
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (accent) NeonWhitePure else NeonCrimsonBright,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (accent) NeonWhitePure else palette.textPrimary
        )
    }
}

@Composable
private fun FileTypeIcon(entry: FsEntry, modifier: Modifier = Modifier) {
    val lower = entry.name.lowercase(Locale.US)
    val icon = when {
        entry.isDirectory -> Icons.Rounded.Folder
        lower.endsWith(".py") -> Icons.Rounded.Code
        lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> Icons.Rounded.Image
        else -> Icons.Rounded.Description
    }
    val tint = if (entry.isDirectory || lower.endsWith(".py")) NeonCrimsonBright else LocalApexNeonPalette.current.textPrimary
    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = modifier)
}
