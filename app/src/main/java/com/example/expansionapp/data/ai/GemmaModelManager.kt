package com.expansion.data.ai

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GemmaModelManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val modelDownloader: ModelDownloader
) {

    private val ioDispatcher = Dispatchers.IO
    private var modelHandle: Long = 0L
    private var isLoaded = false
    
    private val modelFileName = "gemma-3n-E4B-it-Q2_K.gguf"
    private val modelPath: String
        get() = modelDownloader.getModelPath()

    companion object {
        private const val TAG = "GemmaModelManager"
        
        init {
            try {
                System.loadLibrary("llama_wrapper")
                Log.i(TAG, "Native library loaded successfully")
            } catch (e: UnsatisfiedLinkError) {
                Log.e(TAG, "Failed to load native library", e)
            }
        }
    }

    suspend fun loadModel(): Boolean = withContext(ioDispatcher) {
        try {
            if (isLoaded) {
                Log.i(TAG, "Model already loaded")
                return@withContext true
            }

            // Download model if not exists
            if (!modelDownloader.isModelDownloaded()) {
                Log.i(TAG, "Model not found, downloading...")
                if (!modelDownloader.downloadModelIfNeeded()) {
                    Log.e(TAG, "Failed to download model")
                    return@withContext false
                }
            }

            Log.i(TAG, "Loading model from: $modelPath")
            modelHandle = loadModelNative(modelPath)
            
            isLoaded = modelHandle != 0L
            if (isLoaded) {
                Log.i(TAG, "Model loaded successfully with handle: $modelHandle")
            } else {
                Log.e(TAG, "Failed to load model")
            }
            
            isLoaded
        } catch (e: Exception) {
            Log.e(TAG, "Error loading model", e)
            false
        }
    }

    suspend fun unloadModel() = withContext(ioDispatcher) {
        try {
            if (isLoaded && modelHandle != 0L) {
                val success = unloadModelNative(modelHandle)
                if (success) {
                    Log.i(TAG, "Model unloaded successfully")
                } else {
                    Log.w(TAG, "Failed to unload model")
                }
                modelHandle = 0L
                isLoaded = false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error unloading model", e)
            modelHandle = 0L
            isLoaded = false
        }
    }

    suspend fun validateModel(): Boolean = withContext(ioDispatcher) {
        try {
            val modelFile = File(modelPath)
            val exists = modelFile.exists()
            val validSize = if (exists) modelFile.length() > 100_000_000 else false // At least 100MB for real model
            
            Log.i(TAG, "Model validation - exists: $exists, size: ${if (exists) modelFile.length() else 0} bytes")
            exists && validSize
        } catch (e: Exception) {
            Log.e(TAG, "Error validating model", e)
            false
        }
    }

    fun isModelLoaded(): Boolean = isLoaded


    suspend fun getModelInfo(): ModelInfo? = withContext(ioDispatcher) {
        try {
            val modelFile = File(modelPath)
            if (modelFile.exists()) {
                ModelInfo(
                    name = "Gemma 3n-E4B",
                    version = "Q2_K",
                    sizeBytes = modelFile.length(),
                    parameters = "3B"
                )
            } else {
                Log.w(TAG, "Model file not found for info")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting model info", e)
            null
        }
    }

    suspend fun generateText(
        prompt: String,
        maxTokens: Int = 512,
        temperature: Float = 0.7f,
        topK: Int = 40,
        topP: Float = 0.9f
    ): String = withContext(ioDispatcher) {
        try {
            if (!isLoaded || modelHandle == 0L) {
                Log.w(TAG, "Model not loaded, cannot generate text")
                return@withContext "Error: Model not loaded"
            }

            Log.i(TAG, "Generating text for prompt: ${prompt.take(50)}...")
            val result = generateNative(modelHandle, prompt, maxTokens, temperature, topK, topP)
            Log.i(TAG, "Text generation completed, length: ${result.length}")
            result
        } catch (e: Exception) {
            Log.e(TAG, "Error generating text", e)
            "Error: ${e.message}"
        }
    }


    // Native methods
    private external fun loadModelNative(modelPath: String): Long
    private external fun unloadModelNative(handle: Long): Boolean
    private external fun generateNative(
        handle: Long,
        prompt: String,
        maxTokens: Int,
        temperature: Float,
        topK: Int,
        topP: Float
    ): String
}

data class ModelInfo(
    val name: String,
    val version: String,
    val sizeBytes: Long,
    val parameters: String
)