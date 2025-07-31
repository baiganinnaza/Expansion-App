package com.example.expansionapp.data.ai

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
    
    private val modelFileName = "gemma-2-2b-it-Q4_K_M.gguf"
    private val modelPath: String
        get() = modelDownloader.getModelPath()
        
    init {
        Log.i(TAG, "GemmaModelManager initialized")
        Log.i(TAG, "Native library available: $nativeLibraryLoaded")
        Log.i(TAG, "Model path: $modelPath")
    }

    companion object {
        private const val TAG = "GemmaModelManager"
        private var nativeLibraryLoaded = false
        private var libraryLoadAttempted = false
        
        init {
            attemptLibraryLoad()
        }
        
        private fun attemptLibraryLoad() {
            if (libraryLoadAttempted) return
            libraryLoadAttempted = true
            
            try {
                System.loadLibrary("llama_wrapper")
                nativeLibraryLoaded = true
                Log.i(TAG, "Native library 'llama_wrapper' loaded successfully")
            } catch (e: UnsatisfiedLinkError) {
                nativeLibraryLoaded = false
                Log.e(TAG, "Failed to load 'llama_wrapper' library: ${e.message}")
                
                // Try alternative library names as fallback
                val alternativeNames = listOf("expansion", "minimal_llama")
                for (libName in alternativeNames) {
                    try {
                        System.loadLibrary(libName)
                        nativeLibraryLoaded = true
                        Log.i(TAG, "Successfully loaded alternative library: $libName")
                        break
                    } catch (e2: UnsatisfiedLinkError) {
                        Log.w(TAG, "Alternative library '$libName' also failed: ${e2.message}")
                    }
                }
                
                if (!nativeLibraryLoaded) {
                    Log.e(TAG, "All library loading attempts failed. AI model will not be available.")
                }
            } catch (e: Exception) {
                nativeLibraryLoaded = false
                Log.e(TAG, "Unexpected error loading native library", e)
            }
        }
        
        fun isNativeLibraryAvailable(): Boolean = nativeLibraryLoaded
        
        fun forceRetryLibraryLoad() {
            libraryLoadAttempted = false
            attemptLibraryLoad()
        }
    }

    suspend fun loadModel(): Boolean = withContext(ioDispatcher) {
        try {
            // First check if native library is available
            if (!nativeLibraryLoaded) {
                Log.e(TAG, "Native library not loaded, cannot load model")
                return@withContext false
            }
            
            if (isLoaded && modelHandle != 0L) {
                Log.i(TAG, "Model already loaded with handle: $modelHandle")
                return@withContext true
            }

            // Quick check if model file exists before attempting download
            if (!File(modelPath).exists()) {
                Log.i(TAG, "Model file not found, checking download...")
                if (!modelDownloader.isModelDownloaded()) {
                    Log.i(TAG, "Model not downloaded, attempting download...")
                    // Use longer timeout for download to ensure we get the real model
                    val downloadSuccess = kotlinx.coroutines.withTimeoutOrNull(60000L) {
                        modelDownloader.downloadModelIfNeeded()
                    } ?: false
                    
                    if (!downloadSuccess) {
                        Log.e(TAG, "Model download failed or timed out")
                        return@withContext false
                    }
                }
            }

            Log.i(TAG, "Loading native model from: $modelPath")
            
            // Load model with timeout to prevent hanging
            val loadResult = kotlinx.coroutines.withTimeoutOrNull(30000L) {
                try {
                    loadModelNative(modelPath, ModelParams())
                } catch (e: UnsatisfiedLinkError) {
                    Log.e(TAG, "Native library not available: ${e.message}")
                    0L
                } catch (e: Exception) {
                    Log.e(TAG, "Model loading failed: ${e.message}")
                    0L
                }
            } ?: 0L
            
            modelHandle = loadResult
            isLoaded = modelHandle != 0L
            
            if (isLoaded) {
                Log.i(TAG, "Model loaded successfully with handle: $modelHandle")
            } else {
                Log.e(TAG, "Failed to load model (handle: $modelHandle)")
            }
            
            isLoaded
        } catch (e: Exception) {
            Log.e(TAG, "Error loading model", e)
            isLoaded = false
            modelHandle = 0L
            false
        }
    }

    suspend fun unloadModel() = withContext(ioDispatcher) {
        try {
            if (isLoaded && modelHandle != 0L) {
                if (!nativeLibraryLoaded) {
                    Log.w(TAG, "Native library not loaded, skipping native unload")
                    modelHandle = 0L
                    isLoaded = false
                    return@withContext
                }
                
                val success = try {
                    unloadModelNative(modelHandle)
                } catch (e: UnsatisfiedLinkError) {
                    Log.w(TAG, "Native library not available for unloading: ${e.message}")
                    false
                } catch (e: Exception) {
                    Log.w(TAG, "Native unload failed: ${e.message}")
                    false
                }
                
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
            val validSize = if (exists) modelFile.length() > 50_000_000 else false // At least 50MB (reduced for faster check)
            
            Log.i(TAG, "Model validation - exists: $exists, size: ${if (exists) modelFile.length() else 0} bytes")
            
            // Quick return false if file doesn't exist to avoid further checks
            if (!exists) {
                Log.i(TAG, "Model file not found at: $modelPath")
                return@withContext false
            }
            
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
            if (!nativeLibraryLoaded) {
                Log.e(TAG, "Native library not loaded, cannot generate text")
                return@withContext "Error: Native library not available"
            }
            
            if (!isLoaded || modelHandle == 0L) {
                Log.e(TAG, "Model not loaded, attempting to load...")
                if (!loadModel()) {
                    Log.e(TAG, "Model loading failed")
                    return@withContext "Error: Model not loaded"
                }
            }

            Log.i(TAG, "Generating text for prompt: ${prompt.take(50)}...")
            
            // Add timeout protection for native call
            val result = kotlinx.coroutines.withTimeoutOrNull(60000L) {
                try {
                    generateNative(modelHandle, prompt, maxTokens, temperature, topK, topP, 1.1f, -1)
                } catch (e: UnsatisfiedLinkError) {
                    Log.e(TAG, "Native library error", e)
                    "Error: Native library not available"
                } catch (e: Exception) {
                    Log.e(TAG, "Native generation failed", e)
                    "Error: Native generation failed - ${e.message}"
                }
            } ?: "Error: Native call timed out after 60 seconds"
            
            Log.i(TAG, "Text generation completed, length: ${result.length}")
            result
        } catch (e: Exception) {
            Log.e(TAG, "Error generating text", e)
            "Error: ${e.message}"
        }
    }



    // Native methods (adjusted to match JNI signature)
    private external fun loadModelNative(modelPath: String, params: ModelParams = ModelParams()): Long
    private external fun unloadModelNative(handle: Long): Boolean
    private external fun generateNative(
        handle: Long,
        prompt: String,
        maxTokens: Int,
        temperature: Float,
        topK: Int,
        topP: Float,
        repeatPenalty: Float = 1.1f,
        seed: Int = -1
    ): String
}

data class ModelParams(
    val nThreads: Int = 4,
    val contextSize: Int = 4096,
    val batchSize: Int = 512,
    val useGpu: Boolean = false,
    val useMmap: Boolean = true,
    val useMlock: Boolean = false
)

data class ModelInfo(
    val name: String,
    val version: String,
    val sizeBytes: Long,
    val parameters: String,
    val contextLength: Int = 4096,
    val vocabSize: Int = 256000,
    val quantization: String = "Q2_K",
    val fileSize: Long = sizeBytes
)