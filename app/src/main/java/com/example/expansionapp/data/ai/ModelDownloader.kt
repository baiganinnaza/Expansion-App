package com.example.expansionapp.data.ai

import android.content.Context
import android.util.Log
import com.example.expansionapp.data.local.preferences.AppPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ModelDownloader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appPreferences: AppPreferences
) {
    
    companion object {
        private const val TAG = "ModelDownloader"
        // Use most compact Gemma 3n E2B models from bartowski repo (smallest to largest)
        private val MODEL_URLS = listOf(
            "https://huggingface.co/bartowski/google_gemma-3n-E2B-it-GGUF/resolve/main/google_gemma-3n-E2B-it-Q2_K.gguf",     // 1.89GB - most compact
            "https://huggingface.co/bartowski/google_gemma-3n-E2B-it-GGUF/resolve/main/google_gemma-3n-E2B-it-Q3_K_S.gguf",   // 2.21GB - balanced
            "https://huggingface.co/bartowski/google_gemma-3n-E2B-it-GGUF/resolve/main/google_gemma-3n-E2B-it-Q4_0.gguf"      // 2.73GB - good quality
        )
        private const val MODEL_FILENAME = "google_gemma-3n-E2B-it-Q2_K.gguf"
        // Local development paths (for faster development)
        private val POSSIBLE_LOCAL_PATHS = listOf(
            "D:\\Users\\azaik\\AndroidStudioProjects\\ExpansionApp\\models\\gemma-3n\\$MODEL_FILENAME",
            "D:\\Users\\azaik\\AndroidStudioProjects\\ExpansionApp\\models\\$MODEL_FILENAME",
            "./models/$MODEL_FILENAME",
            "./models/gemma-3n/$MODEL_FILENAME"
        )
    }
    
    private val modelFile: File
        get() = File(context.filesDir, "models/$MODEL_FILENAME")
        
    
    suspend fun downloadModelIfNeeded(): Boolean = withContext(Dispatchers.IO) {
        try {
            if (modelFile.exists() && modelFile.length() > 100_000_000) {
                Log.i(TAG, "Model already exists: ${modelFile.length()} bytes")
                // Ensure path is saved to preferences
                appPreferences.setModelPath(modelFile.absolutePath)
                return@withContext true
            }
            
            // Try to copy from local development paths first
            for (path in POSSIBLE_LOCAL_PATHS) {
                val localFile = File(path)
                if (localFile.exists() && localFile.length() > 50_000_000) { // At least 50MB
                    Log.i(TAG, "Found local model at: $path (${localFile.length()} bytes)")
                    val copySuccess = copyLocalModel(localFile)
                    if (copySuccess) {
                        // Save the model path to preferences
                        appPreferences.setModelPath(modelFile.absolutePath)
                        Log.i(TAG, "Model path saved to preferences: ${modelFile.absolutePath}")
                        return@withContext true
                    }
                }
            }
            
            Log.i(TAG, "No local model found, attempting download...")
            
            // Try compact Gemma 3n E2B models (from smallest to largest)
            var downloadSuccess = false
            for ((index, url) in MODEL_URLS.withIndex()) {
                Log.i(TAG, "Attempting download ${index + 1}/${MODEL_URLS.size}: ${url.substringAfterLast("/")}")
                downloadSuccess = downloadModel(url)
                if (downloadSuccess) {
                    Log.i(TAG, "Download successful!")
                    break
                } else {
                    Log.w(TAG, "Download failed, trying next option...")
                }
            }
            
            if (downloadSuccess) {
                // Save the model path to preferences
                appPreferences.setModelPath(modelFile.absolutePath)
                Log.i(TAG, "Model path saved to preferences: ${modelFile.absolutePath}")
            } else {
                Log.e(TAG, "All download URLs failed")
            }
            downloadSuccess
            
        } catch (e: Exception) {
            Log.e(TAG, "Error downloading model", e)
            false
        }
    }
    
    private suspend fun downloadModel(modelUrl: String = MODEL_URLS.first()): Boolean = withContext(Dispatchers.IO) {
        try {
            modelFile.parentFile?.mkdirs()
            
            val url = URL(modelUrl)
            Log.i(TAG, "Connecting to: $modelUrl")
            
            val connection = url.openConnection()
            connection.connectTimeout = 30000 // 30 second timeout
            connection.readTimeout = 60000 // 60 second read timeout
            
            // Add User-Agent to avoid blocking
            connection.setRequestProperty("User-Agent", "ExpansionApp/1.0")
            
            Log.i(TAG, "Getting file size...")
            val totalSize = connection.contentLength
            
            if (totalSize <= 0) {
                Log.e(TAG, "Invalid file size: $totalSize bytes from $modelUrl")
                Log.e(TAG, "Response code: ${connection.headerFields}")
                return@withContext false
            }
            
            Log.i(TAG, "Starting download from $modelUrl")
            Log.i(TAG, "File size: ${totalSize / (1024 * 1024)} MB ($totalSize bytes)")
            
            connection.getInputStream().use { input ->
                FileOutputStream(modelFile).use { output ->
                    val buffer = ByteArray(8192)
                    var bytesRead: Int
                    var totalBytesRead = 0L
                    
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        totalBytesRead += bytesRead
                        
                        // Log progress every 50MB
                        if (totalBytesRead % (50 * 1024 * 1024) == 0L) {
                            val progress = (totalBytesRead * 100 / totalSize).toInt()
                            Log.i(TAG, "Download progress: $progress% ($totalBytesRead/$totalSize bytes)")
                        }
                    }
                }
            }
            
            val success = modelFile.exists() && modelFile.length() > 0
            if (success) {
                Log.i(TAG, "Model downloaded successfully: ${modelFile.length()} bytes")
            } else {
                Log.e(TAG, "Model download failed")
            }
            
            success
            
        } catch (e: Exception) {
            Log.e(TAG, "Error in model download", e)
            // Clean up partial download
            if (modelFile.exists()) {
                modelFile.delete()
            }
            false
        }
    }
    
    fun isModelDownloaded(): Boolean {
        // First check if there's a saved path in preferences
        val savedPath = appPreferences.getModelPath()
        if (savedPath != null) {
            val savedFile = File(savedPath)
            if (savedFile.exists() && savedFile.length() > 100_000_000) {
                Log.i(TAG, "Model found at saved path: $savedPath")
                return true
            }
        }
        
        // Check default path
        val exists = modelFile.exists() && modelFile.length() > 100_000_000
        Log.i(TAG, "Model at default path ${modelFile.absolutePath}: $exists")
        return exists
    }
    
    fun getModelPath(): String {
        // First check if path is saved in preferences
        val savedPath = appPreferences.getModelPath()
        if (savedPath != null && File(savedPath).exists()) {
            Log.i(TAG, "Using model path from preferences: $savedPath")
            return savedPath
        }
        
        // Fall back to default model path
        Log.i(TAG, "Using default model path: ${modelFile.absolutePath}")
        return modelFile.absolutePath
    }
    
    private suspend fun copyLocalModel(localFile: File): Boolean = withContext(Dispatchers.IO) {
        try {
            modelFile.parentFile?.mkdirs()
            
            Log.i(TAG, "Copying model from ${localFile.absolutePath} to ${modelFile.absolutePath}")
            
            localFile.inputStream().use { input ->
                FileOutputStream(modelFile).use { output ->
                    val buffer = ByteArray(8192)
                    var bytesRead: Int
                    var totalBytesRead = 0L
                    val totalSize = localFile.length()
                    
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        totalBytesRead += bytesRead
                        
                        // Log progress every 50MB
                        if (totalBytesRead % (50 * 1024 * 1024) == 0L) {
                            val progress = (totalBytesRead * 100 / totalSize).toInt()
                            Log.i(TAG, "Copy progress: $progress% ($totalBytesRead/$totalSize bytes)")
                        }
                    }
                }
            }
            
            val success = modelFile.exists() && modelFile.length() > 0
            if (success) {
                Log.i(TAG, "Model copied successfully: ${modelFile.length()} bytes")
            } else {
                Log.e(TAG, "Model copy failed")
            }
            
            success
            
        } catch (e: Exception) {
            Log.e(TAG, "Error in model copy", e)
            // Clean up partial copy
            if (modelFile.exists()) {
                modelFile.delete()
            }
            false
        }
    }

    fun getDownloadProgress(): Float {
        return if (modelFile.exists()) {
            val currentSize = modelFile.length()
            val expectedSize = 1_890_000_000L // Expected size of Q2_K E2B model (~1.89GB)
            (currentSize.toFloat() / expectedSize).coerceAtMost(1.0f)
        } else {
            0.0f
        }
    }
    
    // Method to test preferences functionality
    fun testPreferencesIntegration() {
        Log.i(TAG, "Testing preferences integration...")
        val currentPath = appPreferences.getModelPath()
        Log.i(TAG, "Current saved model path: $currentPath")
        
        val testPath = "/test/path/model.gguf"
        appPreferences.setModelPath(testPath)
        val retrievedPath = appPreferences.getModelPath()
        Log.i(TAG, "Test: set '$testPath', retrieved '$retrievedPath'")
        
        // Restore original path if it existed
        if (currentPath != null) {
            appPreferences.setModelPath(currentPath)
            Log.i(TAG, "Restored original path: $currentPath")
        }
    }
    
}