package com.example.expansionapp.data.ai

import android.util.Log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LLMInference @Inject constructor(
    private val modelManager: GemmaModelManager,
    private val promptProcessor: PromptProcessor,
    private val responseParser: ResponseParser
) {
    
    private val defaultDispatcher = Dispatchers.Default

    companion object {
        private const val TAG = "LLMInference"
    }

    suspend fun generateResponse(
        systemPrompt: String,
        userPrompt: String,
        maxTokens: Int = 2048,
        temperature: Float = 0.7f,
        topK: Int = 40,
        topP: Float = 0.95f
    ): String = withContext(defaultDispatcher) {
        try {
            if (!modelManager.isModelLoaded()) {
                Log.w(TAG, "Model not loaded, attempting to load...")
                if (!modelManager.loadModel()) {
                    return@withContext "Error: AI model not available"
                }
            }

            Log.d(TAG, "Generating response with system: ${systemPrompt.take(50)}... user: ${userPrompt.take(50)}...")
            
            // Build complete prompt
            val fullPrompt = promptProcessor.buildPrompt(systemPrompt, userPrompt)
            
            // Generate response using the model with timeout and memory management
            val rawResponse = kotlinx.coroutines.withTimeoutOrNull(45000L) { // 45 second timeout
                try {
                    // Force garbage collection before generation
                    System.gc()
                    kotlinx.coroutines.delay(200)
                    
                    // Reduce parameters for mobile devices to prevent OOM
                    val optimizedMaxTokens = minOf(maxTokens, getMaxTokensForDevice())
                    val optimizedPrompt = if (fullPrompt.length > 1000) {
                        fullPrompt.take(1000) + "..."
                    } else fullPrompt
                    
                    Log.d(TAG, "Starting generation with ${optimizedMaxTokens} max tokens")
                    
                    modelManager.generateText(
                        prompt = optimizedPrompt,
                        maxTokens = optimizedMaxTokens,
                        temperature = temperature,
                        topK = topK,
                        topP = topP
                    )
                } catch (e: OutOfMemoryError) {
                    Log.e(TAG, "OutOfMemory during generation", e)
                    System.gc()
                    // Retry with minimal parameters
                    try {
                        Log.w(TAG, "Retrying with minimal parameters after OOM")
                        modelManager.generateText(
                            prompt = fullPrompt.take(500) + "...",
                            maxTokens = 64, // Very small
                            temperature = temperature,
                            topK = topK,
                            topP = topP
                        )
                    } catch (e2: OutOfMemoryError) {
                        "Error: Insufficient memory for AI generation on this device"
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Model generation failed", e)
                    "Error: Model generation failed - ${e.message}"
                }
            } ?: "Error: Generation timed out after 45 seconds"
            
            // Parse and clean the response
            val cleanedResponse = responseParser.parseResponse(rawResponse)
            
            Log.d(TAG, "Response generated successfully, length: ${cleanedResponse.length}")
            cleanedResponse
            
        } catch (e: Exception) {
            Log.e(TAG, "Error generating response", e)
            "Error generating response: ${e.message}"
        }
    }

    suspend fun generateStructuredResponse(
        systemPrompt: String,
        userPrompt: String,
        schema: String? = null,
        maxTokens: Int = 2048,
        temperature: Float = 0.3f
    ): String = withContext(defaultDispatcher) {
        try {
            if (!modelManager.isModelLoaded()) {
                Log.w(TAG, "Model not loaded, attempting to load...")
                if (!modelManager.loadModel()) {
                    return@withContext "Error: AI model not available"
                }
            }

            Log.d(TAG, "Generating structured response...")
            
            // Build structured prompt with schema if provided
            val fullPrompt = promptProcessor.buildStructuredPrompt(systemPrompt, userPrompt, schema)
            
            // Generate response with lower temperature for more consistent structure
            val rawResponse = modelManager.generateText(
                prompt = fullPrompt,
                maxTokens = maxTokens,
                temperature = temperature,
                topK = 40,
                topP = 0.9f
            )
            
            // Parse structured response
            val structuredResponse = responseParser.parseStructuredResponse(rawResponse, schema)
            
            Log.d(TAG, "Structured response generated successfully")
            structuredResponse
            
        } catch (e: Exception) {
            Log.e(TAG, "Error generating structured response", e)
            "Error generating structured response: ${e.message}"
        }
    }

    suspend fun chat(
        messages: List<ChatMessage>,
        maxTokens: Int = 2048,
        temperature: Float = 0.7f
    ): String = withContext(defaultDispatcher) {
        try {
            if (!modelManager.isModelLoaded()) {
                Log.w(TAG, "Model not loaded, attempting to load...")
                if (!modelManager.loadModel()) {
                    return@withContext "Error: AI model not available"
                }
            }

            Log.d(TAG, "Processing chat with ${messages.size} messages")
            
            // Build chat prompt from message history
            val chatPrompt = promptProcessor.buildChatPrompt(messages)
            
            // Generate response
            val rawResponse = modelManager.generateText(
                prompt = chatPrompt,
                maxTokens = maxTokens,
                temperature = temperature,
                topK = 40,
                topP = 0.95f
            )
            
            // Parse chat response
            val chatResponse = responseParser.parseChatResponse(rawResponse)
            
            Log.d(TAG, "Chat response generated successfully")
            chatResponse
            
        } catch (e: Exception) {
            Log.e(TAG, "Error in chat generation", e)
            "Error in chat: ${e.message}"
        }
    }
    
    private fun getMaxTokensForDevice(): Int {
        val runtime = Runtime.getRuntime()
        val maxMemory = runtime.maxMemory() / (1024 * 1024) // MB
        val totalMemory = runtime.totalMemory() / (1024 * 1024)
        val freeMemory = runtime.freeMemory() / (1024 * 1024)
        val availableMemory = maxMemory - totalMemory + freeMemory
        
        return when {
            availableMemory < 200 -> 32   // Critical memory - very short responses
            availableMemory < 400 -> 64   // Low memory - short responses  
            availableMemory < 800 -> 128  // Limited memory - medium responses
            else -> 256               // Normal memory - longer responses
        }.also {
            Log.d(TAG, "Available memory: ${availableMemory}MB, using maxTokens: $it")
        }
    }
}