package com.example.expansionapp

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

        // Check and prepare AI model in background (non-blocking)
        applicationScope.launch {
            try {
                checkAndPrepareModel()
            } catch (e: Exception) {
                logError("Error in background model preparation", e)
            }
        }
    }

    private fun initializeApp() {
        // Create necessary directories
        createAppDirectories()

        // Store original handler before setting new one
        val originalHandler = Thread.getDefaultUncaughtExceptionHandler()
        
        // Safe crash reporting that doesn't interfere with normal operation
        Thread.setDefaultUncaughtExceptionHandler { thread, exception ->
            // Log crash details but don't re-throw to prevent crash loops
            logError("Uncaught exception in thread ${thread.name}", exception)
            
            // Call original handler to prevent infinite recursion
            originalHandler?.uncaughtException(thread, exception)
        }
    }

    private fun createAppDirectories() {
        try {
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
        } catch (e: Exception) {
            logError("Error creating app directories", e)
        }
    }

    private suspend fun checkAndPrepareModel() {
        try {
            // Check if model exists in filesDir
            val modelFile = File(filesDir, "models/gemma-3n-E4B-it-Q2_K.gguf")
            
            if (!modelFile.exists()) {
                logInfo("Model file not found, will use template-based generation")
            } else {
                logInfo("AI model ready: ${modelFile.name}, size: ${modelFile.length()} bytes")
            }

        } catch (e: Exception) {
            logError("Error preparing AI model", e)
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

