package com.example.expansionapp.core.utils

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.*
import java.text.SimpleDateFormat
import java.util.*
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FileUtils @Inject constructor(
    private val context: Context
) {

    suspend fun readTextFile(file: File): String? = withContext(Dispatchers.IO) {
        try {
            file.readText()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun writeTextFile(file: File, content: String): Boolean = withContext(Dispatchers.IO) {
        try {
            file.parentFile?.mkdirs()
            file.writeText(content)
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun copyFile(source: File, destination: File): Boolean = withContext(Dispatchers.IO) {
        try {
            source.copyTo(destination, overwrite = true)
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun copyFromUri(uri: Uri, destination: File): Boolean = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                destination.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun deleteRecursively(file: File): Boolean = withContext(Dispatchers.IO) {
        try {
            file.deleteRecursively()
        } catch (e: Exception) {
            false
        }
    }

    suspend fun createZip(files: List<File>, outputFile: File): Boolean = withContext(Dispatchers.IO) {
        try {
            ZipOutputStream(FileOutputStream(outputFile)).use { zos ->
                files.forEach { file ->
                    if (file.exists()) {
                        val entry = ZipEntry(file.name)
                        zos.putNextEntry(entry)

                        FileInputStream(file).use { fis ->
                            fis.copyTo(zos)
                        }

                        zos.closeEntry()
                    }
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    fun getAppDirectory(appId: String): File {
        return File(context.filesDir, "generated_apps/$appId").apply {
            mkdirs()
        }
    }

    fun getTempFile(prefix: String = "temp", extension: String = ""): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File(context.cacheDir, "${prefix}_$timestamp$extension")
    }

    fun getExportDirectory(): File {
        return File(context.getExternalFilesDir(null), "exports").apply {
            mkdirs()
        }
    }

    suspend fun getFileSize(file: File): Long = withContext(Dispatchers.IO) {
        if (file.exists()) file.length() else 0L
    }

    fun formatFileSize(sizeInBytes: Long): String {
        return when {
            sizeInBytes < 1024 -> "$sizeInBytes B"
            sizeInBytes < 1024 * 1024 -> "${sizeInBytes / 1024} KB"
            sizeInBytes < 1024 * 1024 * 1024 -> "${sizeInBytes / (1024 * 1024)} MB"
            else -> "%.2f GB".format(sizeInBytes / (1024.0 * 1024.0 * 1024.0))
        }
    }

    suspend fun cleanTempFiles() = withContext(Dispatchers.IO) {
        context.cacheDir.listFiles()?.forEach { file ->
            if (file.name.startsWith("temp_")) {
                file.delete()
            }
        }
    }
}