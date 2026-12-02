package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.model.FsEntry
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Real persistent PC-style filesystem rooted inside app-private storage (C:\)
 * with strict canonical path confinement, real file operations (rename/copy/export/import),
 * and seeded Windows-style PE .exe executables for ApexOS EXE Runtime.
 */
class RealFileSystemManager(private val context: Context) {

    val rootDir: File = File(context.filesDir, "ApexOS_C").apply { mkdirs() }
    val trashDir: File = File(context.filesDir, "ApexOS_Trash").apply { mkdirs() }

    private val dateFormatter = SimpleDateFormat("MMM dd, HH:mm", Locale.US)

    init {
        ensureDefaultStructure()
    }

    private fun ensureDefaultStructure() {
        val defaultFolders = listOf("Desktop", "Documents", "Downloads", "Program Files", "Python", "Pictures")
        defaultFolders.forEach { File(rootDir, it).mkdirs() }

        seedIfMissing("Desktop/Welcome.txt") {
            """
            ApexOS 11
            Author: ApexMods (YouTube)

            • Open any .exe in This PC -> Program Files or Desktop!
            • Import real .exe, .py, .txt, or image files from your phone.
            • Open ApexStore for 20+ apps & games.
            • Customize Rainbow cursor & compact UI scale in Settings.
            """.trimIndent()
        }

        seedIfMissing("Documents/ApexMods.txt") {
            """
            ApexMods • YouTube Channel
            https://www.youtube.com/@ApexMods

            ApexOS Build 26100.5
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

        // Seed authentic Windows MZ/PE-header .exe binaries with safe ApexOS runtime metadata
        seedExeIfMissing("Program Files/ApexBench.exe", "BENCHMARK", "ApexOS CPU & Neon Benchmark Utility", isGui = true)
        seedExeIfMissing("Program Files/MatrixRain.exe", "MATRIX", "Crimson Digital Rain Screensaver", isGui = true)
        seedExeIfMissing("Program Files/SystemInfo.exe", "SYSINFO", "ApexOS Win32 System Diagnostics", isGui = false)
        seedExeIfMissing("Program Files/Calc.exe", "APP:CALCULATOR", "Windows Calculator", isGui = true)
        seedExeIfMissing("Program Files/Cmd.exe", "APP:TERMINAL", "ApexOS Command Prompt", isGui = false)
        seedExeIfMissing("Program Files/Python.exe", "APP:PYTHON", "Python 3.12 Runtime", isGui = false)
        seedExeIfMissing("Program Files/Snake.exe", "APP:SNAKE", "Neon Snake Arcade", isGui = true)
        seedExeIfMissing("Desktop/ApexBench.exe", "BENCHMARK", "ApexOS CPU & Neon Benchmark Utility", isGui = true)
        seedExeIfMissing("Desktop/MatrixRain.exe", "MATRIX", "Crimson Digital Rain Screensaver", isGui = true)
    }

    private fun seedIfMissing(relativePath: String, contentProvider: () -> String) {
        val file = resolveSafe(rootDir, relativePath) ?: return
        if (!file.exists()) {
            file.parentFile?.mkdirs()
            file.writeText(contentProvider())
        }
    }

    /**
     * Generates a structurally valid minimal Windows PE32+ (x64) header container carrying an
     * ApexOS safe executable descriptor (never executes native machine code).
     */
    fun createApexExeBytes(action: String, description: String, isGui: Boolean, scriptCode: String = ""): ByteArray {
        val payload = buildString {
            append("APEXEXE|")
            append(action)
            append("|")
            append(description)
            if (scriptCode.isNotEmpty()) {
                append("|SCRIPT|")
                append(scriptCode)
            }
        }.toByteArray(Charsets.UTF_8)

        val peOffset = 0x80
        val headerSize = peOffset + 0x108
        val total = ByteArray(headerSize + payload.size)
        val buf = ByteBuffer.wrap(total).order(ByteOrder.LITTLE_ENDIAN)

        // DOS Header ('MZ') + e_lfanew pointer to PE signature
        total[0] = 'M'.code.toByte()
        total[1] = 'Z'.code.toByte()
        buf.putInt(0x3C, peOffset)

        // DOS Stub text
        val stub = "This program runs on ApexOS 11 by ApexMods.\r\n$".toByteArray(Charsets.US_ASCII)
        System.arraycopy(stub, 0, total, 0x40, minOf(stub.size, 0x3C))

        // PE\0\0 Signature
        total[peOffset] = 'P'.code.toByte()
        total[peOffset + 1] = 'E'.code.toByte()
        total[peOffset + 2] = 0
        total[peOffset + 3] = 0

        // COFF Header: Machine = AMD64 (0x8664), NumberOfSections = 2
        buf.putShort(peOffset + 4, 0x8664.toShort())
        buf.putShort(peOffset + 6, 2.toShort())
        buf.putInt(peOffset + 8, (System.currentTimeMillis() / 1000L).toInt())
        buf.putShort(peOffset + 20, 0x00F0.toShort()) // OptionalHeader size
        buf.putShort(peOffset + 22, 0x0022.toShort()) // EXECUTABLE_IMAGE | LARGE_ADDRESS_AWARE

        // Optional Header (PE32+ Magic = 0x020B)
        val opt = peOffset + 24
        buf.putShort(opt, 0x020B.toShort())
        buf.putInt(opt + 16, 0x00001000) // AddressOfEntryPoint
        buf.putShort(opt + 68, if (isGui) 2.toShort() else 3.toShort()) // Subsystem: 2=GUI, 3=CUI

        // Section 1: .text
        val sec1 = opt + 0xF0
        if (sec1 + 40 <= headerSize) {
            ".text".toByteArray().copyInto(total, sec1)
        }
        System.arraycopy(payload, 0, total, headerSize, payload.size)
        return total
    }

    private fun seedExeIfMissing(relativePath: String, action: String, description: String, isGui: Boolean) {
        val file = resolveSafe(rootDir, relativePath) ?: return
        if (!file.exists()) {
            file.parentFile?.mkdirs()
            file.writeBytes(createApexExeBytes(action, description, isGui))
        }
    }

    fun buildExeFromPython(pyRelativePath: String): String? {
        val code = readFileText(pyRelativePath)
        if (code.isBlank()) return null
        val baseName = pyRelativePath.substringAfterLast('/').substringBeforeLast('.')
        val targetRel = "Program Files/${sanitizeName(baseName)}.exe"
        val dest = resolveSafe(rootDir, targetRel) ?: return null
        return runCatching {
            dest.parentFile?.mkdirs()
            dest.writeBytes(
                createApexExeBytes(
                    action = "PYTHON_EMBED",
                    description = "Compiled from $baseName.py",
                    isGui = false,
                    scriptCode = code
                )
            )
            relativeToRoot(dest)
        }.getOrNull()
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

    fun readFileBytes(relativePath: String, maxBytes: Int = 131_072): ByteArray {
        val file = resolveSafe(rootDir, relativePath) ?: return ByteArray(0)
        if (!file.exists() || !file.isFile) return ByteArray(0)
        return runCatching {
            file.inputStream().use { input ->
                val len = minOf(file.length(), maxBytes.toLong()).toInt().coerceAtLeast(0)
                val out = ByteArray(len)
                var read = 0
                while (read < len) {
                    val n = input.read(out, read, len - read)
                    if (n <= 0) break
                    read += n
                }
                if (read == len) out else out.copyOf(read)
            }
        }.getOrDefault(ByteArray(0))
    }

    fun writeFileText(relativePath: String, content: String): Boolean {
        val file = resolveSafe(rootDir, relativePath) ?: return false
        return runCatching {
            file.parentFile?.mkdirs()
            file.writeText(content)
            true
        }.getOrDefault(false)
    }

    fun writeFileBytes(relativePath: String, bytes: ByteArray): Boolean {
        val file = resolveSafe(rootDir, relativePath) ?: return false
        return runCatching {
            file.parentFile?.mkdirs()
            file.writeBytes(bytes)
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
            if (safeName.endsWith(".exe", ignoreCase = true)) {
                file.writeBytes(
                    createApexExeBytes(
                        action = "CUSTOM",
                        description = "User Executable ($safeName)",
                        isGui = false,
                        scriptCode = initialContent.ifBlank { "print('Hello from $safeName!')" }
                    )
                )
            } else {
                file.writeText(initialContent)
            }
            relativeToRoot(file)
        }.getOrNull()
    }

    fun renameEntry(relativePath: String, newName: String): Boolean {
        val safeName = sanitizeName(newName)
        if (safeName.isEmpty()) return false
        val source = resolveSafe(rootDir, relativePath) ?: return false
        if (!source.exists()) return false
        val parentRel = relativePath.substringBeforeLast('/', "")
        val targetRel = if (parentRel.isEmpty()) safeName else "$parentRel/$safeName"
        val dest = resolveSafe(rootDir, targetRel) ?: return false
        if (dest.exists()) return false
        return runCatching { source.renameTo(dest) }.getOrDefault(false)
    }

    fun copyEntry(relativePath: String): Boolean {
        val source = resolveSafe(rootDir, relativePath) ?: return false
        if (!source.exists()) return false
        val parentRel = relativePath.substringBeforeLast('/', "")
        val base = source.nameWithoutExtension
        val ext = if (source.extension.isNotEmpty()) ".${source.extension}" else ""
        val copyName = "${base}_copy$ext"
        val targetRel = if (parentRel.isEmpty()) copyName else "$parentRel/$copyName"
        val dest = resolveSafe(rootDir, targetRel) ?: return false
        return runCatching {
            if (source.isDirectory) source.copyRecursively(dest, overwrite = true)
            else source.copyTo(dest, overwrite = true)
            true
        }.getOrDefault(false)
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

    fun getUsedBytes(): Long = rootDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }

    fun getFolderBreakdown(): List<Pair<String, Long>> {
        return rootDir.listFiles()
            ?.filter { it.isDirectory }
            ?.map { dir ->
                val bytes = dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
                dir.name to bytes
            }
            ?.sortedByDescending { it.second }
            ?: emptyList()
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
