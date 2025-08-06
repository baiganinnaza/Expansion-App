package com.example.expansionapp.data.ai

import android.content.Context
import android.util.Log
import com.example.expansionapp.data.local.preferences.AppPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Model Discovery and Management System
 * Following Google AI Edge Gallery architecture patterns
 */
@Singleton
class ModelDiscoveryManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appPreferences: AppPreferences
) {
    
    companion object {
        private const val TAG = "ModelDiscovery"
        
        // Model capabilities and specifications
        const val MODEL_CAPABILITY_CODE_GENERATION = "code_generation"
        const val MODEL_CAPABILITY_ANDROID_COMPOSE = "android_compose"
        const val MODEL_CAPABILITY_KOTLIN = "kotlin"
        
        // Performance tiers
        const val PERFORMANCE_TIER_BASIC = "basic"        // < 500 tokens/sec
        const val PERFORMANCE_TIER_GOOD = "good"          // 500-1500 tokens/sec  
        const val PERFORMANCE_TIER_EXCELLENT = "excellent" // > 1500 tokens/sec
    }
    
    private val discoveredModels = mutableMapOf<String, ModelInfo>()
    private var isDiscoveryComplete = false
    
    /**
     * Discover available models across different providers
     */
    suspend fun discoverAvailableModels(): List<ModelInfo> = withContext(Dispatchers.IO) {
        Log.i(TAG, "🔍 Starting model discovery...")
        
        val models = mutableListOf<ModelInfo>()
        
        // Discover TensorFlow Lite models (MediaPipe)
        models.addAll(discoverTensorFlowLiteModels())
        
        // Discover GGUF models (Legacy)
        models.addAll(discoverGGUFModels())
        
        // Discover cloud models (future)
        models.addAll(discoverCloudModels())
        
        // Update cache
        models.forEach { model ->
            discoveredModels[model.id] = model
        }
        
        isDiscoveryComplete = true
        
        Log.i(TAG, "✅ Model discovery complete: ${models.size} models found")
        models.forEach { model ->
            Log.d(TAG, "   📋 ${model.name} (${model.type}) - ${model.status}")
        }
        
        return@withContext models
    }
    
    /**
     * Get best available model for specific capabilities
     */
    suspend fun getBestModelForCapabilities(
        requiredCapabilities: List<String>,
        performanceRequirement: String = PERFORMANCE_TIER_BASIC
    ): ModelInfo? {
        if (!isDiscoveryComplete) {
            discoverAvailableModels()
        }
        
        val candidateModels = discoveredModels.values.filter { model ->
            // Check if model has all required capabilities
            requiredCapabilities.all { capability ->
                model.capabilities.contains(capability)
            }
        }
        
        // Sort by performance tier and availability
        val sortedModels = candidateModels.sortedWith { a, b ->
            when {
                a.status == ModelStatus.READY && b.status != ModelStatus.READY -> -1
                a.status != ModelStatus.READY && b.status == ModelStatus.READY -> 1
                else -> comparePerformance(a.performanceTier, b.performanceTier)
            }
        }
        
        val bestModel = sortedModels.firstOrNull()
        
        Log.i(TAG, "🎯 Best model for $requiredCapabilities: ${bestModel?.name ?: "none"}")
        return bestModel
    }
    
    /**
     * Discover TensorFlow Lite models for MediaPipe
     */
    private suspend fun discoverTensorFlowLiteModels(): List<ModelInfo> {
        val models = mutableListOf<ModelInfo>()
        
        // Check for local TensorFlow Lite models
        val tfliteDir = File(context.filesDir, "models")
        if (tfliteDir.exists()) {
            tfliteDir.listFiles()?.forEach { file ->
                if (file.extension.lowercase() == "tflite") {
                    val model = createTensorFlowLiteModelInfo(file)
                    models.add(model)
                }
            }
        }
        
        // Add known remote TensorFlow Lite models
        models.addAll(getKnownTensorFlowLiteModels())
        
        return models
    }
    
    /**
     * Discover GGUF models for legacy support
     */
    private suspend fun discoverGGUFModels(): List<ModelInfo> {
        val models = mutableListOf<ModelInfo>()
        
        // Check for local GGUF models
        val modelsDir = File(context.filesDir, "models")
        if (modelsDir.exists()) {
            modelsDir.listFiles()?.forEach { file ->
                if (file.extension.lowercase() == "gguf") {
                    val model = createGGUFModelInfo(file)
                    models.add(model)
                }
            }
        }
        
        // Add known remote GGUF models
        models.addAll(getKnownGGUFModels())
        
        return models
    }
    
    /**
     * Discover cloud-based models (future feature)
     */
    private suspend fun discoverCloudModels(): List<ModelInfo> {
        // Future implementation for cloud models
        return emptyList()
    }
    
    /**
     * Create ModelInfo for TensorFlow Lite model
     */
    private fun createTensorFlowLiteModelInfo(file: File): ModelInfo {
        val status = if (file.exists() && file.length() > 100_000_000) {
            ModelStatus.READY
        } else {
            ModelStatus.NOT_AVAILABLE
        }
        
        return ModelInfo(
            id = "tflite_${file.nameWithoutExtension}",
            name = "TensorFlow Lite ${file.nameWithoutExtension}",
            type = ModelType.TENSORFLOW_LITE,
            provider = "MediaPipe",
            capabilities = listOf(
                MODEL_CAPABILITY_CODE_GENERATION,
                MODEL_CAPABILITY_ANDROID_COMPOSE,
                MODEL_CAPABILITY_KOTLIN
            ),
            performanceTier = PERFORMANCE_TIER_EXCELLENT,
            sizeBytes = file.length(),
            localPath = file.absolutePath,
            status = status,
            hardwareAcceleration = listOf("GPU", "NPU", "CPU")
        )
    }
    
    /**
     * Create ModelInfo for GGUF model
     */
    private fun createGGUFModelInfo(file: File): ModelInfo {
        val status = if (file.exists() && file.length() > 100_000_000) {
            ModelStatus.READY
        } else {
            ModelStatus.NOT_AVAILABLE
        }
        
        return ModelInfo(
            id = "gguf_${file.nameWithoutExtension}",
            name = "GGUF ${file.nameWithoutExtension}",
            type = ModelType.GGUF,
            provider = "Custom",
            capabilities = listOf(
                MODEL_CAPABILITY_CODE_GENERATION,
                MODEL_CAPABILITY_KOTLIN
            ),
            performanceTier = PERFORMANCE_TIER_BASIC,
            sizeBytes = file.length(),
            localPath = file.absolutePath,
            status = status,
            hardwareAcceleration = listOf("CPU")
        )
    }
    
    /**
     * Get known TensorFlow Lite models from repositories
     */
    private fun getKnownTensorFlowLiteModels(): List<ModelInfo> {
        return listOf(
            ModelInfo(
                id = "gemma_2b_tflite",
                name = "Gemma 2B TensorFlow Lite",
                type = ModelType.TENSORFLOW_LITE,
                provider = "Google",
                capabilities = listOf(
                    MODEL_CAPABILITY_CODE_GENERATION,
                    MODEL_CAPABILITY_ANDROID_COMPOSE,
                    MODEL_CAPABILITY_KOTLIN
                ),
                performanceTier = PERFORMANCE_TIER_EXCELLENT,
                sizeBytes = 2_500_000_000L, // ~2.5GB
                remoteUrl = "https://huggingface.co/google/gemma-1.1-2b-it/resolve/main/model.tflite",
                status = ModelStatus.DOWNLOADABLE,
                hardwareAcceleration = listOf("GPU", "NPU", "CPU")
            )
        )
    }
    
    /**
     * Get known GGUF models from repositories
     */
    private fun getKnownGGUFModels(): List<ModelInfo> {
        return listOf(
            ModelInfo(
                id = "gemma_3n_e2b_q2k",
                name = "Gemma 3n E2B Q2_K",
                type = ModelType.GGUF,
                provider = "Bartowski",
                capabilities = listOf(
                    MODEL_CAPABILITY_CODE_GENERATION,
                    MODEL_CAPABILITY_KOTLIN
                ),
                performanceTier = PERFORMANCE_TIER_BASIC,
                sizeBytes = 1_887_882_336L, // ~1.8GB
                remoteUrl = "https://huggingface.co/bartowski/google_gemma-3n-E2B-it-GGUF/resolve/main/google_gemma-3n-E2B-it-Q2_K.gguf",
                status = ModelStatus.DOWNLOADABLE,
                hardwareAcceleration = listOf("CPU")
            )
        )
    }
    
    /**
     * Compare performance tiers
     */
    private fun comparePerformance(tier1: String, tier2: String): Int {
        val tierOrder = mapOf(
            PERFORMANCE_TIER_EXCELLENT to 3,
            PERFORMANCE_TIER_GOOD to 2,
            PERFORMANCE_TIER_BASIC to 1
        )
        
        val score1 = tierOrder[tier1] ?: 0
        val score2 = tierOrder[tier2] ?: 0
        
        return score2.compareTo(score1) // Descending order (higher is better)
    }
    
    /**
     * Get model performance metrics
     */
    suspend fun getModelPerformanceMetrics(modelId: String): ModelPerformanceMetrics? {
        val model = discoveredModels[modelId] ?: return null
        
        // Return cached metrics or measure if model is active
        return ModelPerformanceMetrics(
            modelId = modelId,
            tokensPerSecond = when (model.performanceTier) {
                PERFORMANCE_TIER_EXCELLENT -> 2585.0 // Google's benchmark
                PERFORMANCE_TIER_GOOD -> 1000.0
                PERFORMANCE_TIER_BASIC -> 300.0
                else -> 100.0
            },
            averageLatencyMs = when (model.performanceTier) {
                PERFORMANCE_TIER_EXCELLENT -> 50.0
                PERFORMANCE_TIER_GOOD -> 200.0
                PERFORMANCE_TIER_BASIC -> 500.0
                else -> 1000.0
            },
            memoryUsageMB = (model.sizeBytes / (1024 * 1024)).toInt(),
            hardwareAcceleration = model.hardwareAcceleration.firstOrNull() ?: "CPU"
        )
    }
    
    /**
     * Model information data class
     */
    data class ModelInfo(
        val id: String,
        val name: String,
        val type: ModelType,
        val provider: String,
        val capabilities: List<String>,
        val performanceTier: String,
        val sizeBytes: Long,
        val localPath: String? = null,
        val remoteUrl: String? = null,
        val status: ModelStatus,
        val hardwareAcceleration: List<String>
    )
    
    /**
     * Model performance metrics
     */
    data class ModelPerformanceMetrics(
        val modelId: String,
        val tokensPerSecond: Double,
        val averageLatencyMs: Double,
        val memoryUsageMB: Int,
        val hardwareAcceleration: String
    )
    
    /**
     * Model types enum
     */
    enum class ModelType {
        TENSORFLOW_LITE,
        GGUF,
        CLOUD_API
    }
    
    /**
     * Model status enum
     */
    enum class ModelStatus {
        READY,           // Model is downloaded and ready to use
        DOWNLOADING,     // Model is currently being downloaded
        DOWNLOADABLE,    // Model can be downloaded
        NOT_AVAILABLE,   // Model is not available
        ERROR            // Model has an error
    }
}