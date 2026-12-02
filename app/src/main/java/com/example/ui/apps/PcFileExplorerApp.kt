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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.theme.OrbitronFontFamily
import java.io.File
import java.util.Locale

private data class ExplorerTab(val id: Long, val path: String)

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
    onRenameEntry: (String, String) -> Unit,
    onCopyEntry: (String) -> Unit,
    onBuildExeFromPy: (String) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onImportUri: (Uri) -> Unit,
    onExportFile: (String, Uri) -> Unit,
    resolveRealFile: (String) -> File?
) {
    val palette = LocalApexNeonPalette.current
    val tabs = remember { mutableStateListOf(ExplorerTab(1L, currentPath), ExplorerTab(2L, "Program Files")) }
    var activeTabIdx by remember { mutableIntStateOf(0) }

    var isGridView by remember { mutableStateOf(false) }
    var searchFilter by remember { mutableStateOf("") }
    var sortByDate by remember { mutableStateOf(false) }
    var dialogMode by remember { mutableStateOf<String?>(null) } // "folder", "file", "rename"
    var dialogTargetPath by remember { mutableStateOf("") }
    var dialogInput by remember { mutableStateOf("") }
    var pendingExportPath by remember { mutableStateOf<String?>(null) }
    var previewImageFile by remember { mutableStateOf<File?>(null) }

    fun navigateCurrentTab(path: String) {
        if (activeTabIdx in tabs.indices) {
            tabs[activeTabIdx] = tabs[activeTabIdx].copy(path = path)
        }
        onNavigate(path)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportUri(uri) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val path = pendingExportPath
        if (uri != null && path != null) onExportFile(path, uri)
        pendingExportPath = null
    }

    val quickFolders: List<Triple<String, String, ImageVector>> = remember {
        listOf(
            Triple("", "Local Disk (C:)", Icons.Rounded.Computer),
            Triple("Desktop", "Desktop", Icons.Rounded.Folder),
            Triple("Program Files", "Program Files", Icons.Rounded.Apps),
            Triple("Documents", "Documents", Icons.Rounded.Description),
            Triple("Downloads", "Downloads", Icons.Rounded.Download),
            Triple("Python", "Python", Icons.Rounded.Code),
            Triple("Pictures", "Pictures", Icons.Rounded.Image)
        )
    }

    val displayedEntries = remember(entries, searchFilter, sortByDate) {
        val base = if (searchFilter.isBlank()) entries
        else entries.filter { it.name.contains(searchFilter, ignoreCase = true) }
        if (sortByDate) {
            base.sortedWith(compareByDescending<FsEntry> { it.isDirectory }.thenByDescending { it.lastModifiedMillis })
        } else {
            base.sortedWith(compareByDescending<FsEntry> { it.isDirectory }.thenBy { it.name.lowercase(Locale.US) })
        }
    }

    fun handleEntryClick(entry: FsEntry) {
        if (entry.isDirectory) {
            navigateCurrentTab(entry.relativePath)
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
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // 1. Windows 11 Multi-Tab Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEachIndexed { idx, tab ->
                val selected = idx == activeTabIdx
                val tabLabel = tab.path.ifEmpty { "Local Disk (C:)" }.substringAfterLast('/')
                Row(
                    modifier = Modifier
                        .height(24.dp)
                        .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                        .background(if (selected) NeonCrimson.copy(alpha = 0.24f) else palette.cardSurface.copy(alpha = 0.7f))
                        .border(
                            0.9.dp,
                            if (selected) NeonCrimsonBright else palette.neonWhiteBorder.copy(alpha = 0.25f),
                            RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
                        )
                        .clickable {
                            activeTabIdx = idx
                            onNavigate(tab.path)
                        }
                        .padding(horizontal = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.Folder, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(12.dp))
                    Text(tabLabel, fontSize = 10.sp, color = palette.textPrimary, maxLines = 1)
                    if (tabs.size > 1) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Close tab",
                            tint = palette.textSecondary,
                            modifier = Modifier
                                .size(12.dp)
                                .clickable {
                                    tabs.removeAt(idx)
                                    val nextIdx = (activeTabIdx).coerceAtMost(tabs.lastIndex)
                                    activeTabIdx = nextIdx
                                    onNavigate(tabs[nextIdx].path)
                                }
                        )
                    }
                }
            }
            IconButton(
                onClick = {
                    tabs.add(ExplorerTab(System.currentTimeMillis(), ""))
                    activeTabIdx = tabs.lastIndex
                    onNavigate("")
                },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "New tab", tint = NeonCrimsonBright, modifier = Modifier.size(15.dp))
            }
        }

        // 2. Compact Ribbon & Address Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = {
                    val parent = currentPath.substringBeforeLast('/', "")
                    if (activeTabIdx in tabs.indices) tabs[activeTabIdx] = tabs[activeTabIdx].copy(path = parent)
                    onNavigateUp()
                },
                enabled = currentPath.isNotEmpty(),
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Up",
                    tint = if (currentPath.isNotEmpty()) palette.textPrimary else palette.textSecondary.copy(alpha = 0.35f),
                    modifier = Modifier.size(15.dp)
                )
            }

            // C:\ Path Bar
            Box(
                modifier = Modifier
                    .weight(1.2f)
                    .height(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.cardSurface)
                    .border(0.9.dp, palette.neonWhiteBorder.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = if (currentPath.isEmpty()) "C:\\" else "C:\\${currentPath.replace('/', '\\')}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.5.sp,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Inline Search Filter
            Row(
                modifier = Modifier
                    .width(120.dp)
                    .height(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.cardSurface)
                    .border(0.9.dp, palette.neonWhiteBorder.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonCrimsonBright, modifier = Modifier.size(13.dp))
                BasicTextField(
                    value = searchFilter,
                    onValueChange = { searchFilter = it },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 10.sp, color = palette.textPrimary),
                    cursorBrush = SolidColor(NeonCrimsonBright),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (searchFilter.isEmpty()) Text("Filter...", fontSize = 10.sp, color = palette.textSecondary)
                        inner()
                    }
                )
            }

            SmallRibbonBtn(Icons.Rounded.CreateNewFolder, "New folder") {
                dialogInput = ""
                dialogMode = "folder"
            }
            SmallRibbonBtn(Icons.Rounded.NoteAdd, "New file") {
                dialogInput = ""
                dialogMode = "file"
            }
            SmallRibbonBtn(Icons.Rounded.UploadFile, "Import from phone", accent = true) {
                importLauncher.launch(arrayOf("*/*"))
            }
            SmallRibbonBtn(Icons.Rounded.SortByAlpha, "Sort", accent = sortByDate) {
                sortByDate = !sortByDate
            }
            SmallRibbonBtn(if (isGridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView, "View") {
                isGridView = !isGridView
            }
        }

        // 3. Main Split-Pane: Left Quick Access + Right File List/Grid
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Left Quick Access Sidebar
            Column(
                modifier = Modifier
                    .width(126.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.cardSurface.copy(alpha = 0.72f))
                    .border(0.9.dp, palette.neonWhiteBorder.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                    .padding(5.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                    items(quickFolders) { (path, label, icon) ->
                        val selected = currentPath == path
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (selected) NeonCrimson.copy(alpha = 0.22f) else Color.Transparent)
                                .clickable { navigateCurrentTab(path) }
                                .padding(horizontal = 6.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(icon, contentDescription = label, tint = if (selected) NeonCrimsonBright else palette.textSecondary, modifier = Modifier.size(13.dp))
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) palette.textPrimary else palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Drive C: Storage Mini Bar
                val usedKb = String.format(Locale.US, "%.1f KB", usedBytes / 1024.0)
                Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.padding(top = 4.dp)) {
                    Text("C: $usedKb", fontSize = 9.sp, color = palette.textSecondary)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(palette.neonWhiteBorder.copy(alpha = 0.25f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.28f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(listOf(NeonCrimson, NeonCrimsonBright, NeonWhitePure)))
                        )
                    }
                }
            }

            VerticalDivider(color = palette.neonWhiteBorder.copy(alpha = 0.2f))

            // Right Files Pane
            if (displayedEntries.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    Text("Empty folder", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
            } else if (isGridView) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(96.dp),
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 4.dp)
                ) {
                    items(displayedEntries, key = { it.relativePath }) { entry ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.cardSurface)
                                .border(0.9.dp, palette.neonWhiteBorder.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                .clickable { handleEntryClick(entry) }
                                .padding(7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FileTypeIcon(entry, Modifier.size(22.dp))
                            Text(
                                text = entry.name,
                                fontSize = 10.sp,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(entry.sizeLabel, fontSize = 8.5.sp, color = palette.textSecondary)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(displayedEntries, key = { it.relativePath }) { entry ->
                        val isExe = !entry.isDirectory && entry.name.endsWith(".exe", ignoreCase = true)
                        val isPy = !entry.isDirectory && entry.name.endsWith(".py", ignoreCase = true)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (isExe) NeonCrimson.copy(alpha = 0.12f) else palette.cardSurface)
                                .border(
                                    0.9.dp,
                                    if (isExe) NeonCrimsonBright.copy(alpha = 0.55f) else palette.neonWhiteBorder.copy(alpha = 0.3f),
                                    RoundedCornerShape(9.dp)
                                )
                                .clickable { handleEntryClick(entry) }
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            FileTypeIcon(entry, Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(
                                        text = entry.name,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isExe) FontWeight.Bold else FontWeight.Medium,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isExe) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(NeonCrimson)
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text("EXE", fontFamily = OrbitronFontFamily, fontSize = 7.5.sp, color = NeonWhitePure)
                                        }
                                    }
                                }
                                Text(
                                    text = "${entry.sizeLabel} • ${entry.modifiedDate}",
                                    fontSize = 9.sp,
                                    color = palette.textSecondary
                                )
                            }

                            if (isExe) {
                                IconButton(onClick = { onOpenFile(entry.relativePath) }, modifier = Modifier.size(26.dp)) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Run EXE", tint = NeonCrimsonBright, modifier = Modifier.size(16.dp))
                                }
                            }
                            if (isPy) {
                                IconButton(onClick = { onBuildExeFromPy(entry.relativePath) }, modifier = Modifier.size(26.dp)) {
                                    Icon(Icons.Rounded.Build, contentDescription = "Build EXE", tint = NeonCrimsonBright, modifier = Modifier.size(14.dp))
                                }
                            }
                            IconButton(
                                onClick = {
                                    dialogTargetPath = entry.relativePath
                                    dialogInput = entry.name
                                    dialogMode = "rename"
                                },
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(Icons.Rounded.DriveFileRenameOutline, contentDescription = "Rename", tint = palette.textSecondary, modifier = Modifier.size(14.dp))
                            }
                            IconButton(onClick = { onCopyEntry(entry.relativePath) }, modifier = Modifier.size(26.dp)) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate", tint = palette.textSecondary, modifier = Modifier.size(14.dp))
                            }
                            if (!entry.isDirectory) {
                                IconButton(
                                    onClick = {
                                        pendingExportPath = entry.relativePath
                                        exportLauncher.launch(entry.name)
                                    },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = "Export", tint = palette.textPrimary, modifier = Modifier.size(14.dp))
                                }
                            }
                            IconButton(onClick = { onDeleteEntry(entry.relativePath) }, modifier = Modifier.size(26.dp)) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = NeonCrimsonBright, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }

        // 4. Bottom Status Strip
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("${displayedEntries.size} items", fontSize = 9.5.sp, color = palette.textSecondary)
            Text("Tap any .exe to launch • Tap wrench on .py to build .exe", fontSize = 9.5.sp, color = NeonCrimsonBright.copy(alpha = 0.85f))
        }
    }

    // Create Folder / File / Rename Dialog
    if (dialogMode != null) {
        val title = when (dialogMode) {
            "folder" -> "New Folder"
            "rename" -> "Rename"
            else -> "New File"
        }
        AlertDialog(
            onDismissRequest = { dialogMode = null },
            title = { Text(title) },
            text = {
                OutlinedTextField(
                    value = dialogInput,
                    onValueChange = { dialogInput = it },
                    placeholder = { Text(if (dialogMode == "folder") "Folder name" else "app.exe, script.py, or note.txt") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (dialogInput.isNotBlank()) {
                            when (dialogMode) {
                                "folder" -> onCreateFolder(dialogInput)
                                "rename" -> onRenameEntry(dialogTargetPath, dialogInput)
                                else -> onCreateFile(dialogInput)
                            }
                        }
                        dialogMode = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCrimson, contentColor = NeonWhitePure)
                ) { Text(if (dialogMode == "rename") "Save" else "Create") }
            },
            dismissButton = { TextButton(onClick = { dialogMode = null }) { Text("Cancel") } }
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
                        modifier = Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Text("Unable to decode image.")
                }
            },
            confirmButton = { TextButton(onClick = { previewImageFile = null }) { Text("Close") } }
        )
    }
}

@Composable
private fun SmallRibbonBtn(
    icon: ImageVector,
    desc: String,
    accent: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalApexNeonPalette.current
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (accent) NeonCrimson else palette.cardSurface)
            .border(0.8.dp, if (accent) NeonWhitePure.copy(alpha = 0.55f) else palette.neonWhiteBorder.copy(alpha = 0.3f), RoundedCornerShape(7.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = if (accent) NeonWhitePure else palette.textPrimary, modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun FileTypeIcon(entry: FsEntry, modifier: Modifier = Modifier) {
    val lower = entry.name.lowercase(Locale.US)
    val icon = when {
        entry.isDirectory -> Icons.Rounded.Folder
        lower.endsWith(".exe") -> Icons.Rounded.Terminal
        lower.endsWith(".py") -> Icons.Rounded.Code
        lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> Icons.Rounded.Image
        else -> Icons.Rounded.Description
    }
    val tint = if (entry.isDirectory || lower.endsWith(".exe") || lower.endsWith(".py")) NeonCrimsonBright else LocalApexNeonPalette.current.textPrimary
    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = modifier)
}
