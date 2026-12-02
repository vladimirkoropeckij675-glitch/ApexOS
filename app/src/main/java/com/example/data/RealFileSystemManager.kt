package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.model.FsEntry
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Real persistent PC-style filesystem rooted inside app-private storage (C:\)
 * with strict canonical path confinement and Android SAF import/export support.
 */
class RealFileSystemManager(private val context: Context) {

    val rootDir: File = File(context.filesDir, "ApexOS_C").apply { mkdirs() }
    val trashDir: File = File(context.filesDir, "ApexOS_Trash").apply { mkdirs() }

    private val dateFormatter = SimpleDateFormat("MMM dd, HH:mm", Locale.US)

    init {
        ensureDefaultStructure()
    }

    private fun ensureDefaultStructure() {
        val defaultFolders = listOf("Desktop", "Documents", "Downloads", "Python", "Pictures", "Apps")
        defaultFolders.forEach { File(rootDir, it).mkdirs() }

        seedIfMissing("Desktop/Welcome.txt") {
            """
            ApexOS 11
            Author: ApexMods (YouTube)

            • Open Browser for the real web.
            • Open This PC to manage real files and import from your phone.
            • Open ApexStore to install games and tools.
            • Open Python to write and run Python 3 code.
            """.trimIndent()
        }

        seedIfMissing("Documents/ApexMods.txt") {
            """
            ApexMods • YouTube Channel
            https://www.youtube.com/@ApexMods

            ApexOS Build 26100
            """.trimIndent()
        }

        seedIfMissing("Python/hello.py") {
            """
            # ApexOS Python 3
            name = "ApexMods"
            print(f"Welcome to ApexOS by {name}!")

            squares = [x * x for x in range(1, 8)]
            print("Squares:", squares)
            print("Sum:", sum(squares))
            """.trimIndent()
        }

        seedIfMissing("Python/fibonacci.py") {
            """
            def fib(n):
                a, b = 0, 1
                result = []
                for i in range(n):
                    result.append(a)
                    a, b = b, a + b
                return result

            print("Fibonacci (12):")
            print(fib(12))
            """.trimIndent()
        }

        seedIfMissing("Python/neon_math.py") {
            """
            import math
            import random

            print("PI =", round(math.pi, 6))
            for i in range(1, 6):
                r = random.randint(10, 99)
                print(f"Sample {i}: {r} -> sqrt = {round(math.sqrt(r), 3)}")
            """.trimIndent()
        }
    }

    private fun seedIfMissing(relativePath: String, contentProvider: () -> String) {
        val file = resolveSafe(rootDir, relativePath) ?: return
        if (!file.exists()) {
            file.parentFile?.mkdirs()
            file.writeText(contentProvider())
        }
    }

    private fun resolveSafe(base: File, relativePath: String): File? {
        val cleaned = relativePath.trim().replace('\\', '/').trimStart('/')
        val candidate = if (cleaned.isEmpty()) base else File(base, cleaned)
        val baseCanon = base.canonicalPath
        val candCanon = candidate.canonicalPath
        return if (candCanon == baseCanon || candCanon.startsWith(baseCanon + File.separator)) {
            candidate
        } else {
            null
        }
    }

    fun listDirectory(relativePath: String): List<FsEntry> {
        val dir = resolveSafe(rootDir, relativePath) ?: rootDir
        if (!dir.exists() || !dir.isDirectory) return emptyList()
        return dir.listFiles()
            ?.sortedWith(compareByDescending<File> { it.isDirectory }.thenBy { it.name.lowercase(Locale.US) })
            ?.map { toFsEntry(it, isDeleted = false) }
            ?: emptyList()
    }

    fun listAllFilesFlat(): List<FsEntry> {
        val out = mutableListOf<FsEntry>()
        rootDir.walkTopDown().forEach { file ->
            if (file.isFile) {
                out.add(toFsEntry(file, isDeleted = false))
            }
        }
        return out.sortedByDescending { it.lastModifiedMillis }
    }

    fun listPythonFiles(): List<FsEntry> {
        return listAllFilesFlat().filter { it.name.endsWith(".py", ignoreCase = true) }
    }

    fun listTrash(): List<FsEntry> {
        return trashDir.listFiles()
            ?.sortedByDescending { it.lastModified() }
            ?.map { toFsEntry(it, isDeleted = true) }
            ?: emptyList()
    }

    fun readFileText(relativePath: String): String {
        val file = resolveSafe(rootDir, relativePath) ?: return ""
        if (!file.exists() || !file.isFile) return ""
        return runCatching {
            if (file.length() > 512_000L) {
                file.readBytes().take(512_000).toByteArray().decodeToString()
            } else {
                file.readText()
            }
        }.getOrDefault("")
    }

    fun writeFileText(relativePath: String, content: String): Boolean {
        val file = resolveSafe(rootDir, relativePath) ?: return false
        return runCatching {
            file.parentFile?.mkdirs()
            file.writeText(content)
            true
        }.getOrDefault(false)
    }

    fun createFolder(parentRelativePath: String, folderName: String): Boolean {
        val safeName = sanitizeName(folderName)
        if (safeName.isEmpty()) return false
        val rel = if (parentRelativePath.isBlank()) safeName else "$parentRelativePath/$safeName"
        val dir = resolveSafe(rootDir, rel) ?: return false
        return dir.mkdirs()
    }

    fun createFile(parentRelativePath: String, fileName: String, initialContent: String = ""): String? {
        val safeName = sanitizeName(fileName)
        if (safeName.isEmpty()) return null
        val rel = if (parentRelativePath.isBlank()) safeName else "$parentRelativePath/$safeName"
        val file = resolveSafe(rootDir, rel) ?: return null
        return runCatching {
            file.parentFile?.mkdirs()
            file.writeText(initialContent)
            relativeToRoot(file)
        }.getOrNull()
    }

    fun moveToTrash(relativePath: String): Boolean {
        val source = resolveSafe(rootDir, relativePath) ?: return false
        if (!source.exists()) return false
        val safeDest = resolveSafe(trashDir, "${System.currentTimeMillis()}_${source.name}") ?: return false
        return runCatching {
            if (source.isDirectory) {
                source.copyRecursively(safeDest, overwrite = true)
                source.deleteRecursively()
            } else {
                source.copyTo(safeDest, overwrite = true)
                source.delete()
            }
        }.getOrDefault(false)
    }

    fun restoreFromTrash(trashFileName: String): Boolean {
        val source = resolveSafe(trashDir, trashFileName) ?: return false
        if (!source.exists()) return false
        val originalName = trashFileName.substringAfter('_', trashFileName)
        val dest = resolveSafe(rootDir, "Documents/$originalName") ?: return false
        return runCatching {
            dest.parentFile?.mkdirs()
            if (source.isDirectory) {
                source.copyRecursively(dest, overwrite = true)
                source.deleteRecursively()
            } else {
                source.copyTo(dest, overwrite = true)
                source.delete()
            }
        }.getOrDefault(false)
    }

    fun restoreAllTrash() {
        trashDir.listFiles()?.forEach { restoreFromTrash(it.name) }
    }

    fun emptyTrash() {
        trashDir.listFiles()?.forEach { it.deleteRecursively() }
    }

    fun importFromUri(uri: Uri, targetFolder: String): String? {
        val resolver = context.contentResolver
        val rawName = queryDisplayName(uri) ?: "imported_${System.currentTimeMillis()}.dat"
        val safeName = sanitizeName(rawName).ifEmpty { "imported_${System.currentTimeMillis()}.dat" }
        val rel = if (targetFolder.isBlank()) "Downloads/$safeName" else "$targetFolder/$safeName"
        val dest = resolveSafe(rootDir, rel) ?: return null
        return runCatching {
            dest.parentFile?.mkdirs()
            resolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            relativeToRoot(dest)
        }.getOrNull()
    }

    fun exportToUri(relativePath: String, destUri: Uri): Boolean {
        val source = resolveSafe(rootDir, relativePath) ?: return false
        if (!source.exists() || !source.isFile) return false
        return runCatching {
            context.contentResolver.openOutputStream(destUri)?.use { output ->
                source.inputStream().use { input ->
                    input.copyTo(output)
                }
            }
            true
        }.getOrDefault(false)
    }

    fun getUsedBytes(): Long {
        return rootDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    fun getRealFile(relativePath: String): File? = resolveSafe(rootDir, relativePath)

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }

    private fun sanitizeName(name: String): String {
        return name.trim()
            .replace("/", "")
            .replace("\\", "")
            .replace("..", "")
            .take(64)
    }

    private fun relativeToRoot(file: File): String {
        val rootPath = rootDir.canonicalPath
        val filePath = file.canonicalPath
        return filePath.removePrefix(rootPath).trimStart(File.separatorChar).replace(File.separatorChar, '/')
    }

    private fun toFsEntry(file: File, isDeleted: Boolean): FsEntry {
        val rel = if (isDeleted) file.name else relativeToRoot(file)
        val displayName = if (isDeleted) file.name.substringAfter('_', file.name) else file.name
        val bytes = if (file.isDirectory) 0L else file.length()
        val sizeStr = when {
            file.isDirectory -> "${file.listFiles()?.size ?: 0} items"
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
            else -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        }
        return FsEntry(
            relativePath = rel,
            name = displayName,
            isDirectory = file.isDirectory,
            sizeLabel = sizeStr,
            modifiedDate = dateFormatter.format(Date(file.lastModified())),
            lastModifiedMillis = file.lastModified(),
            isDeleted = isDeleted
        )
    }
}
