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
    private var generationCount: Int = 0
    
    private val modelPath: String
        get() = modelDownloader.getModelPath()
        
    init {
        Log.i(TAG, "GemmaModelManager initialized")
        Log.i(TAG, "Native library available: $nativeLibraryLoaded")
        
        // Debug model path information
        try {
            val debugPath = modelDownloader.getModelPath()
            Log.i(TAG, "Model path from downloader: $debugPath")
            
            val modelFile = File(debugPath)
            Log.i(TAG, "Model file exists: ${modelFile.exists()}")
            if (modelFile.exists()) {
                Log.i(TAG, "Model file size: ${modelFile.length() / (1024*1024)} MB")
            }
            
            // Check if downloader thinks model is downloaded
            val isDownloaded = modelDownloader.isModelDownloaded()
            Log.i(TAG, "ModelDownloader.isModelDownloaded(): $isDownloaded")
        } catch (e: Exception) {
            Log.e(TAG, "Error checking model path in init", e)
        }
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

            // Check if model file exists at the correct path
            val actualModelPath = modelDownloader.getModelPath()
            Log.i(TAG, "Checking model at path: $actualModelPath")
            
            if (!File(actualModelPath).exists()) {
                Log.w(TAG, "Model file not found at: $actualModelPath")
                Log.i(TAG, "Attempting to download model...")
                
                // Try to download the model
                val downloadSuccess = kotlinx.coroutines.withTimeoutOrNull(300000L) { // 5 minute timeout
                    modelDownloader.downloadModelIfNeeded()
                } ?: false
                
                if (!downloadSuccess) {
                    Log.e(TAG, "Model download failed or timed out")
                    return@withContext false
                }
                
                // Verify download was successful
                val finalPath = modelDownloader.getModelPath()
                if (!File(finalPath).exists()) {
                    Log.e(TAG, "Model still not found after download at: $finalPath")
                    return@withContext false
                }
                
                Log.i(TAG, "Model download successful, file exists at: $finalPath")
            } else {
                val fileSize = File(actualModelPath).length()
                Log.i(TAG, "Model found: ${fileSize / (1024*1024)} MB at $actualModelPath")
                
                // Verify it's a valid size (at least 100MB)
                if (fileSize < 100_000_000) {
                    Log.e(TAG, "Model file too small: $fileSize bytes, re-downloading...")
                    val downloadSuccess = modelDownloader.downloadModelIfNeeded()
                    if (!downloadSuccess) {
                        Log.e(TAG, "Model re-download failed")
                        return@withContext false
                    }
                }
            }

            // Get the final model path after potential download
            val finalModelPath = modelDownloader.getModelPath()
            Log.i(TAG, "Loading native model from: $finalModelPath")
            
            // Load model with timeout to prevent hanging
            val loadResult = kotlinx.coroutines.withTimeoutOrNull(30000L) {
                try {
                    loadModelNative(finalModelPath, ModelParams())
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
            val actualPath = modelDownloader.getModelPath()
            val modelFile = File(actualPath)
            val exists = modelFile.exists()
            val validSize = if (exists) modelFile.length() > 50_000_000 else false // At least 50MB
            
            Log.i(TAG, "Model validation at path: $actualPath")
            Log.i(TAG, "Model validation - exists: $exists, size: ${if (exists) modelFile.length() else 0} bytes")
            
            if (!exists) {
                Log.w(TAG, "Model file not found at: $actualPath")
                // Try to check if model is downloaded according to downloader
                val isDownloaded = modelDownloader.isModelDownloaded()
                Log.i(TAG, "ModelDownloader says model is downloaded: $isDownloaded")
                return@withContext false
            }
            
            if (!validSize) {
                Log.w(TAG, "Model file too small: ${modelFile.length()} bytes")
                return@withContext false
            }
            
            Log.i(TAG, "Model validation successful")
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
                    name = "Gemma 3n-E2B",
                    version = "Q4_K_M",
                    sizeBytes = modelFile.length(),
                    parameters = "2B"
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
        maxTokens: Int = 128,     // Further reduced for weak devices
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
            
            // Temporarily reload model every 5 generations to prevent degradation
            // This is a workaround until we implement proper state clearing
            if (generationCount % 5 == 0 && generationCount > 0) {
                Log.i(TAG, "Reloading model to prevent degradation (generation #$generationCount)")
                unloadModel()
                loadModel()
            }
            generationCount++
            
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
    
    // Streaming generation for reduced latency on mobile devices
    suspend fun generateTextStreaming(
        prompt: String,
        maxTokens: Int = 128,
        temperature: Float = 0.7f,
        onTokenGenerated: (token: String) -> Unit
    ): String = withContext(ioDispatcher) {
        try {
            if (!nativeLibraryLoaded || !isLoaded || modelHandle == 0L) {
                return@withContext "Error: Model not available for streaming"
            }
            
            Log.i(TAG, "Starting streaming generation...")
            val fullResult = StringBuilder()
            val chunkSize = 32
            var tokensGenerated = 0
            
            while (tokensGenerated < maxTokens) {
                val remainingTokens = minOf(chunkSize, maxTokens - tokensGenerated)
                
                val chunk = try {
                    generateNative(modelHandle, prompt + fullResult.toString(), remainingTokens, temperature, 40, 0.9f, 1.1f, -1)
                } catch (e: OutOfMemoryError) {
                    Log.e(TAG, "OutOfMemory in streaming", e)
                    System.gc()
                    break
                } catch (e: Exception) {
                    Log.e(TAG, "Error in streaming", e)
                    break
                }
                
                if (chunk.startsWith("Error:") || chunk.isEmpty()) break
                
                fullResult.append(chunk)
                onTokenGenerated(chunk)
                tokensGenerated += remainingTokens
                kotlinx.coroutines.delay(50)
            }
            
            Log.i(TAG, "Streaming completed, tokens: $tokensGenerated")
            fullResult.toString()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error in streaming", e)
            "Error in streaming: ${e.message}"
        }
    }
}

data class ModelParams(
    val nThreads: Int = 2,         // Fewer threads for weak devices
    val contextSize: Int = 1024,   // Very small context size (1K for stability)
    val batchSize: Int = 64,       // Very small batch size for memory efficiency
    val useGpu: Boolean = false,   // CPU-only for compatibility
    val useMmap: Boolean = true,   // Memory mapping for efficiency  
    val useMlock: Boolean = false  // Don't lock memory on mobile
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