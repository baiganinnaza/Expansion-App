package com.example.expansionapp.data.local.filemanager

import android.content.Context
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalFileManager @Inject constructor(
    private val context: Context,
    private val gson: Gson
) {

    fun getAppDirectory(appId: String): File {
        return File(context.filesDir, "generated_apps/$appId").apply {
            mkdirs()
        }
    }

    fun getTemplatesDirectory(): File {
        return File(context.filesDir, "templates").apply {
            mkdirs()
        }
    }

    fun deleteAppDirectory(appId: String): Boolean {
        return try {
            getAppDirectory(appId).deleteRecursively()
        } catch (e: Exception) {
            false
        }
    }

    suspend fun saveJson(file: File, data: Any): Boolean = withContext(Dispatchers.IO) {
        try {
            file.parentFile?.mkdirs()
            file.writeText(gson.toJson(data))
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun loadJson(file: File): Any? = withContext(Dispatchers.IO) {
        try {
            if (!file.exists()) return@withContext null
            gson.fromJson(file.readText(), Any::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun createZipFromDirectory(sourceDir: File, outputZip: File): Boolean =
        withContext(Dispatchers.IO) {
            try {
                ZipOutputStream(FileOutputStream(outputZip)).use { zos ->
                    sourceDir.walkTopDown().forEach { file ->
                        val zipEntry = ZipEntry(file.relativeTo(sourceDir).path)
                        if (file.isDirectory) {
                            if (!zipEntry.name.endsWith("/")) {
                                zipEntry.name + "/"
                            }
                        } else {
                            zos.putNextEntry(zipEntry)
                            file.inputStream().use { it.copyTo(zos) }
                        }
                    }
                }
                true
            } catch (e: Exception) {
                false
            }
        }

    fun getExportDirectory(): File {
        return File(context.getExternalFilesDir(null), "exports").apply {
            mkdirs()
        }
    }
}