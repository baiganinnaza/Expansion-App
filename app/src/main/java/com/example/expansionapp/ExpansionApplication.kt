package com.expansion

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File

@HiltAndroidApp
class ExpansionApplication : Application() {

    // Application scope for long-running tasks
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()

        // Initialize app-wide settings
        initializeApp()

        // Check and prepare AI model
        applicationScope.launch {
            checkAndPrepareModel()
        }
    }

    private fun initializeApp() {
        // Create necessary directories
        createAppDirectories()

        // Initialize crash reporting (if needed)
        Thread.setDefaultUncaughtExceptionHandler { thread, exception ->
            // Log crash details
            logError("Uncaught exception in thread ${thread.name}", exception)

            // Re-throw to let the system handle it
            throw exception
        }
    }

    private fun createAppDirectories() {
        // Models directory
        val modelsDir = File(filesDir, "models")
        if (!modelsDir.exists()) {
            modelsDir.mkdirs()
        }

        // Generated apps directory
        val appsDir = File(filesDir, "generated_apps")
        if (!appsDir.exists()) {
            appsDir.mkdirs()
        }

        // Temp directory for processing
        val tempDir = File(cacheDir, "temp")
        if (!tempDir.exists()) {
            tempDir.mkdirs()
        }
    }

    private suspend fun checkAndPrepareModel() {
        try {
            // Check if model exists in filesDir
            val modelFile = File(filesDir, "models/gemma-3n-E4B-it-Q2_K.gguf")
            
            if (!modelFile.exists()) {
                logInfo("Model file not found in filesDir, trying to copy from project root...")
                
                try {
                    // Try to copy from the root models directory
                    val appDir: File? = File(filesDir.absolutePath).parentFile
                    val dataDir: File? = appDir?.parentFile
                    val packageDir: File? = dataDir?.parentFile
                    
                    if (packageDir != null) {
                        val rootModelFile = File(packageDir.absolutePath + "/models/gemma-3n/gemma-3n-E4B-it-Q2_K.gguf")
                        
                        if (rootModelFile.exists()) {
                            logInfo("Found model at: ${rootModelFile.absolutePath}")
                            copyModelFromRoot(rootModelFile, modelFile)
                        } else {
                            logWarning("Model file not found at: ${rootModelFile.absolutePath}")
                            // Try to copy from assets if included in APK
                            copyModelFromAssets()
                        }
                    } else {
                        logWarning("Could not determine project root directory")
                        copyModelFromAssets()
                    }
                } catch (e: Exception) {
                    logError("Error locating model file", e)
                    copyModelFromAssets()
                }
            }

            if (modelFile.exists()) {
                logInfo("AI model ready: ${modelFile.name}, size: ${modelFile.length()} bytes")
            } else {
                logWarning("AI model not found or could not be copied")
            }

        } catch (e: Exception) {
            logError("Error preparing AI model", e)
        }
    }

    private suspend fun copyModelFromRoot(sourceFile: File, targetFile: File) {
        try {
            targetFile.parentFile?.mkdirs()
            
            sourceFile.inputStream().use { input ->
                targetFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            
            logInfo("Model copied from root directory successfully")
        } catch (e: Exception) {
            logError("Error copying model from root directory", e)
        }
    }

    private suspend fun copyModelFromAssets() {
        try {
            val modelAssetPath = "models/gemma-3n-E4B-it-Q2_K.gguf"
            val targetFile = File(filesDir, modelAssetPath)

            // Check if model exists in assets
            val assetFiles = assets.list("models") ?: emptyArray()
            if ("gemma-3n-E4B-it-Q2_K.gguf" in assetFiles) {
                targetFile.parentFile?.mkdirs()

                assets.open(modelAssetPath).use { input ->
                    targetFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                logInfo("Model copied from assets successfully")
            } else {
                logWarning("Model not found in assets")
            }
        } catch (e: Exception) {
            logError("Error copying model from assets", e)
        }
    }

    companion object {
        private const val TAG = "ExpansionApp"

        // Logging helpers
        fun logInfo(message: String) {
            android.util.Log.i(TAG, message)
        }

        fun logWarning(message: String) {
            android.util.Log.w(TAG, message)
        }

        fun logError(message: String, throwable: Throwable? = null) {
            android.util.Log.e(TAG, message, throwable)
        }
    }
}

