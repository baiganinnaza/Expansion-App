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
        
        // Legacy GGUF models for backward compatibility
        private val GGUF_MODEL_URLS = listOf(
            "https://huggingface.co/bartowski/google_gemma-3n-E2B-it-GGUF/resolve/main/google_gemma-3n-E2B-it-Q2_K.gguf",     // 1.89GB - most compact
            "https://huggingface.co/bartowski/google_gemma-3n-E2B-it-GGUF/resolve/main/google_gemma-3n-E2B-it-Q3_K_S.gguf",   // 2.21GB - balanced
            "https://huggingface.co/bartowski/google_gemma-3n-E2B-it-GGUF/resolve/main/google_gemma-3n-E2B-it-Q4_0.gguf"      // 2.73GB - good quality
        )
        private const val GGUF_MODEL_FILENAME = "google_gemma-3n-E2B-it-Q2_K.gguf"
        
        // TensorFlow Lite models for MediaPipe (optimized for mobile)
        // Note: Using Gemma models converted to TensorFlow Lite format
        private val TFLITE_MODEL_URLS = listOf(
            "https://huggingface.co/google/gemma-1.1-2b-it/resolve/main/model.tflite",                    // 2.5GB - official Google model
            "https://huggingface.co/google/gemma-1.1-7b-it/resolve/main/model.tflite",                    // 7GB - larger model (fallback)
            "https://storage.googleapis.com/mediapipe-models/language_detector/language_detector.tflite"   // Placeholder for testing
        )
        private const val TFLITE_MODEL_FILENAME = "gemma-1.1-2b-it.tflite"
        
        // Local development paths (for faster development)
        private val POSSIBLE_GGUF_PATHS = listOf(
            "D:\\Users\\azaik\\AndroidStudioProjects\\ExpansionApp\\models\\gemma-3n\\$GGUF_MODEL_FILENAME",
            "D:\\Users\\azaik\\AndroidStudioProjects\\ExpansionApp\\models\\$GGUF_MODEL_FILENAME",
            "./models/$GGUF_MODEL_FILENAME",
            "./models/gemma-3n/$GGUF_MODEL_FILENAME"
        )
        
        private val POSSIBLE_TFLITE_PATHS = listOf(
            "D:\\Users\\azaik\\AndroidStudioProjects\\ExpansionApp\\models\\tflite\\$TFLITE_MODEL_FILENAME",
            "D:\\Users\\azaik\\AndroidStudioProjects\\ExpansionApp\\models\\$TFLITE_MODEL_FILENAME",
            "./models/tflite/$TFLITE_MODEL_FILENAME",
            "./models/$TFLITE_MODEL_FILENAME"
        )
    }
    
    private val ggufModelFile: File
        get() = File(context.filesDir, "models/$GGUF_MODEL_FILENAME")
        
    private val tfliteModelFile: File
        get() = File(context.filesDir, "models/$TFLITE_MODEL_FILENAME")
    
    // Legacy method for GGUF models (backward compatibility)
    suspend fun downloadModelIfNeeded(): Boolean = withContext(Dispatchers.IO) {
        try {
            if (ggufModelFile.exists() && ggufModelFile.length() > 100_000_000) {
                Log.i(TAG, "GGUF Model already exists: ${ggufModelFile.length()} bytes")
                appPreferences.setModelPath(ggufModelFile.absolutePath)
                return@withContext true
            }
            
            // Try to copy from local development paths first
            for (path in POSSIBLE_GGUF_PATHS) {
                val localFile = File(path)
                if (localFile.exists() && localFile.length() > 50_000_000) {
                    Log.i(TAG, "Found local GGUF model at: $path (${localFile.length()} bytes)")
                    val copySuccess = copyLocalModel(localFile, ggufModelFile)
                    if (copySuccess) {
                        appPreferences.setModelPath(ggufModelFile.absolutePath)
                        Log.i(TAG, "GGUF Model path saved to preferences: ${ggufModelFile.absolutePath}")
                        return@withContext true
                    }
                }
            }
            
            Log.i(TAG, "No local GGUF model found, attempting download...")
            
            var downloadSuccess = false
            for ((index, url) in GGUF_MODEL_URLS.withIndex()) {
                Log.i(TAG, "Attempting download ${index + 1}/${GGUF_MODEL_URLS.size}: ${url.substringAfterLast("/")}")
                downloadSuccess = downloadLegacyModel(url)
                if (downloadSuccess) {
                    Log.i(TAG, "Download successful!")
                    break
                } else {
                    Log.w(TAG, "Download failed, trying next option...")
                }
            }
            
            if (downloadSuccess) {
                appPreferences.setModelPath(ggufModelFile.absolutePath)
                Log.i(TAG, "GGUF Model path saved to preferences: ${ggufModelFile.absolutePath}")
            } else {
                Log.e(TAG, "All GGUF download URLs failed")
            }
            downloadSuccess
            
        } catch (e: Exception) {
            Log.e(TAG, "Error downloading GGUF model", e)
            false
        }
    }
    
    // New method for downloading TensorFlow Lite models (for MediaPipe)
    suspend fun downloadModel(url: String, fileName: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val targetFile = File(context.filesDir, "models/$fileName")
            targetFile.parentFile?.mkdirs()
            
            Log.i(TAG, "Downloading TensorFlow Lite model from: $url")
            Log.i(TAG, "Target file: ${targetFile.absolutePath}")
            
            val connection = URL(url).openConnection()
            connection.connectTimeout = 30000
            connection.readTimeout = 60000
            connection.setRequestProperty("User-Agent", "ExpansionApp/1.0")
            
            val totalSize = connection.contentLength
            if (totalSize <= 0) {
                Log.e(TAG, "Invalid file size: $totalSize bytes from $url")
                return@withContext false
            }
            
            Log.i(TAG, "Starting download - File size: ${totalSize / (1024 * 1024)} MB")
            
            connection.getInputStream().use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(8192)
                    var bytesRead: Int
                    var totalBytesRead = 0L
                    
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        totalBytesRead += bytesRead
                        
                        if (totalBytesRead % (50 * 1024 * 1024) == 0L) {
                            val progress = (totalBytesRead * 100 / totalSize).toInt()
                            Log.i(TAG, "Download progress: $progress% ($totalBytesRead/$totalSize bytes)")
                        }
                    }
                }
            }
            
            val success = targetFile.exists() && targetFile.length() > 0
            if (success) {
                Log.i(TAG, "Model downloaded successfully: ${targetFile.length()} bytes")
            } else {
                Log.e(TAG, "Model download failed")
            }
            
            success
            
        } catch (e: Exception) {
            Log.e(TAG, "Error downloading model", e)
            false
        }
    }
    
    suspend fun downloadTensorFlowLiteModelIfNeeded(): Boolean = withContext(Dispatchers.IO) {
        try {
            if (tfliteModelFile.exists() && tfliteModelFile.length() > 100_000_000) {
                Log.i(TAG, "TensorFlow Lite model already exists: ${tfliteModelFile.length()} bytes")
                return@withContext true
            }
            
            // Try to copy from local development paths first
            for (path in POSSIBLE_TFLITE_PATHS) {
                val localFile = File(path)
                if (localFile.exists() && localFile.length() > 50_000_000) {
                    Log.i(TAG, "Found local TensorFlow Lite model at: $path (${localFile.length()} bytes)")
                    val copySuccess = copyLocalModel(localFile, tfliteModelFile)
                    if (copySuccess) {
                        Log.i(TAG, "TensorFlow Lite model copied successfully")
                        return@withContext true
                    }
                }
            }
            
            Log.i(TAG, "No local TensorFlow Lite model found, attempting download...")
            
            var downloadSuccess = false
            for ((index, url) in TFLITE_MODEL_URLS.withIndex()) {
                Log.i(TAG, "Attempting TensorFlow Lite download ${index + 1}/${TFLITE_MODEL_URLS.size}: ${url.substringAfterLast("/")}")
                downloadSuccess = downloadModel(url, TFLITE_MODEL_FILENAME)
                if (downloadSuccess) {
                    Log.i(TAG, "TensorFlow Lite download successful!")
                    break
                } else {
                    Log.w(TAG, "TensorFlow Lite download failed, trying next option...")
                }
            }
            
            if (!downloadSuccess) {
                Log.e(TAG, "All TensorFlow Lite download URLs failed")
            }
            downloadSuccess
            
        } catch (e: Exception) {
            Log.e(TAG, "Error downloading TensorFlow Lite model", e)
            false
        }
    }
    
    private suspend fun downloadLegacyModel(modelUrl: String = GGUF_MODEL_URLS.first()): Boolean = withContext(Dispatchers.IO) {
        try {
            ggufModelFile.parentFile?.mkdirs()
            
            val url = URL(modelUrl)
            Log.i(TAG, "Connecting to: $modelUrl")
            
            val connection = url.openConnection()
            connection.connectTimeout = 30000
            connection.readTimeout = 60000
            connection.setRequestProperty("User-Agent", "ExpansionApp/1.0")
            
            Log.i(TAG, "Getting file size...")
            val totalSize = connection.contentLength
            
            if (totalSize <= 0) {
                Log.e(TAG, "Invalid file size: $totalSize bytes from $modelUrl")
                return@withContext false
            }
            
            Log.i(TAG, "Starting download from $modelUrl")
            Log.i(TAG, "File size: ${totalSize / (1024 * 1024)} MB ($totalSize bytes)")
            
            connection.getInputStream().use { input ->
                FileOutputStream(ggufModelFile).use { output ->
                    val buffer = ByteArray(8192)
                    var bytesRead: Int
                    var totalBytesRead = 0L
                    
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        totalBytesRead += bytesRead
                        
                        if (totalBytesRead % (50 * 1024 * 1024) == 0L) {
                            val progress = (totalBytesRead * 100 / totalSize).toInt()
                            Log.i(TAG, "Download progress: $progress% ($totalBytesRead/$totalSize bytes)")
                        }
                    }
                }
            }
            
            val success = ggufModelFile.exists() && ggufModelFile.length() > 0
            if (success) {
                Log.i(TAG, "GGUF Model downloaded successfully: ${ggufModelFile.length()} bytes")
            } else {
                Log.e(TAG, "GGUF Model download failed")
            }
            
            success
            
        } catch (e: Exception) {
            Log.e(TAG, "Error in GGUF model download", e)
            if (ggufModelFile.exists()) {
                ggufModelFile.delete()
            }
            false
        }
    }
    
    fun isModelDownloaded(): Boolean {
        val savedPath = appPreferences.getModelPath()
        if (savedPath != null) {
            val savedFile = File(savedPath)
            if (savedFile.exists() && savedFile.length() > 100_000_000) {
                Log.i(TAG, "Model found at saved path: $savedPath")
                return true
            }
        }
        
        val exists = ggufModelFile.exists() && ggufModelFile.length() > 100_000_000
        Log.i(TAG, "GGUF Model at default path ${ggufModelFile.absolutePath}: $exists")
        return exists
    }
    
    fun getTensorFlowLiteModelPath(): String {
        return tfliteModelFile.absolutePath
    }
    
    fun isTensorFlowLiteModelDownloaded(): Boolean {
        val exists = tfliteModelFile.exists() && tfliteModelFile.length() > 100_000_000
        Log.i(TAG, "TensorFlow Lite model at ${tfliteModelFile.absolutePath}: $exists")
        return exists
    }
    
    fun getModelPath(): String {
        val savedPath = appPreferences.getModelPath()
        if (savedPath != null && File(savedPath).exists()) {
            Log.i(TAG, "Using model path from preferences: $savedPath")
            return savedPath
        }
        
        Log.i(TAG, "Using default GGUF model path: ${ggufModelFile.absolutePath}")
        return ggufModelFile.absolutePath
    }
    
    private suspend fun copyLocalModel(localFile: File, targetFile: File): Boolean = withContext(Dispatchers.IO) {
        try {
            targetFile.parentFile?.mkdirs()
            
            Log.i(TAG, "Copying model from ${localFile.absolutePath} to ${targetFile.absolutePath}")
            
            localFile.inputStream().use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(8192)
                    var bytesRead: Int
                    var totalBytesRead = 0L
                    val totalSize = localFile.length()
                    
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        totalBytesRead += bytesRead
                        
                        if (totalBytesRead % (50 * 1024 * 1024) == 0L) {
                            val progress = (totalBytesRead * 100 / totalSize).toInt()
                            Log.i(TAG, "Copy progress: $progress% ($totalBytesRead/$totalSize bytes)")
                        }
                    }
                }
            }
            
            val success = targetFile.exists() && targetFile.length() > 0
            if (success) {
                Log.i(TAG, "Model copied successfully: ${targetFile.length()} bytes")
            } else {
                Log.e(TAG, "Model copy failed")
            }
            
            success
            
        } catch (e: Exception) {
            Log.e(TAG, "Error in model copy", e)
            if (targetFile.exists()) {
                targetFile.delete()
            }
            false
        }
    }

    fun getDownloadProgress(): Float {
        return if (ggufModelFile.exists()) {
            val currentSize = ggufModelFile.length()
            val expectedSize = 1_890_000_000L // Expected size of Q2_K E2B model (~1.89GB)
            (currentSize.toFloat() / expectedSize).coerceAtMost(1.0f)
        } else {
            0.0f
        }
    }
    
    fun getTensorFlowLiteDownloadProgress(): Float {
        return if (tfliteModelFile.exists()) {
            val currentSize = tfliteModelFile.length()
            val expectedSize = 1_600_000_000L // Expected size of Gemma 2B Q4_K_M (~1.6GB)
            (currentSize.toFloat() / expectedSize).coerceAtMost(1.0f)
        } else {
            0.0f
        }
    }
    
    fun testPreferencesIntegration() {
        Log.i(TAG, "Testing preferences integration...")
        val currentPath = appPreferences.getModelPath()
        Log.i(TAG, "Current saved model path: $currentPath")
        
        val testPath = "/test/path/model.gguf"
        appPreferences.setModelPath(testPath)
        val retrievedPath = appPreferences.getModelPath()
        Log.i(TAG, "Test: set '$testPath', retrieved '$retrievedPath'")
        
        if (currentPath != null) {
            appPreferences.setModelPath(currentPath)
            Log.i(TAG, "Restored original path: $currentPath")
        }
    }
}