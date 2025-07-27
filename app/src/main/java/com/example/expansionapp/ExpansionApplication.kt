package com.expansion

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File

// @HiltAndroidApp
class ExpansionApplication : Application() {

    // Application scope for long-running tasks
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // @Inject
    // lateinit var modelManager: com.expansion.data.ai.GemmaModelManager

    override fun onCreate() {
        super.onCreate()

        // Initialize app-wide settings
        initializeApp()

        // Check and prepare AI model
        // applicationScope.launch {
        //     checkAndPrepareModel()
        // }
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
            // Check if model exists
            val modelFile = File(filesDir, "models/gemma-3n-E4B-it-Q2_K.gguf")

            if (!modelFile.exists()) {
                // Copy from assets if included in APK
                copyModelFromAssets()
            }

            // Validate model
            // if (modelFile.exists() && modelManager.validateModel()) {
            //     // Model is ready
            //     logInfo("AI model ready: ${modelFile.name}")
            // } else {
            //     logWarning("AI model not found or invalid")
            // }

        } catch (e: Exception) {
            logError("Error preparing AI model", e)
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

