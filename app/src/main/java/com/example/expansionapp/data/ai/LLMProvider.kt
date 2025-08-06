package com.example.expansionapp.data.ai

/**
 * Interface for LLM providers to allow switching between different AI backends
 * (Custom GGUF implementation vs MediaPipe LLM)
 */
interface LLMProvider {
    suspend fun isModelAvailable(): Boolean
    suspend fun loadModel(): Boolean
    suspend fun generateText(
        prompt: String,
        maxTokens: Int = 2048,
        temperature: Float = 0.7f,
        topK: Int = 40,
        topP: Float = 0.95f
    ): String
    fun release()
}

/**
 * Wrapper for legacy GemmaModelManager to implement LLMProvider interface
 */
class LegacyLLMProvider(
    private val gemmaModelManager: GemmaModelManager
) : LLMProvider {
    
    override suspend fun isModelAvailable(): Boolean {
        return try {
            gemmaModelManager.isModelLoaded()
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun loadModel(): Boolean {
        return try {
            gemmaModelManager.loadModel()
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun generateText(
        prompt: String,
        maxTokens: Int,
        temperature: Float,
        topK: Int,
        topP: Float
    ): String {
        return try {
            gemmaModelManager.generateText(
                prompt = prompt,
                maxTokens = maxTokens,
                temperature = temperature,
                topK = topK,
                topP = topP
            )
        } catch (e: Exception) {
            "Error: Legacy model generation failed - ${e.message}"
        }
    }
    
    override fun release() {
        // GemmaModelManager doesn't have explicit release method
    }
}

/**
 * Wrapper for MediaPipe LLM to implement LLMProvider interface
 */
class MediaPipeLLMProvider(
    private val mediaPipeManager: MediaPipeLLMManager
) : LLMProvider {
    
    override suspend fun isModelAvailable(): Boolean {
        return mediaPipeManager.isModelAvailable()
    }
    
    override suspend fun loadModel(): Boolean {
        return mediaPipeManager.loadModel()
    }
    
    override suspend fun generateText(
        prompt: String,
        maxTokens: Int,
        temperature: Float,
        topK: Int,
        topP: Float
    ): String {
        return mediaPipeManager.generateText(
            prompt = prompt,
            maxTokens = maxTokens,
            temperature = temperature,
            topK = topK,
            topP = topP
        )
    }
    
    override fun release() {
        // MediaPipeLLMManager doesn't need explicit release for web generation
        // No resources to clean up
    }
}