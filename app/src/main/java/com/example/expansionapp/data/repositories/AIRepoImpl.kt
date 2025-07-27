package com.expansion.data.repositories

import android.content.Context
import kotlinx.coroutines.Dispatchers
// import com.expansion.core.di.IoDispatcher
import com.expansion.data.ai.LLMInference
import com.expansion.data.local.preferences.AppPreferences
import com.expansion.domain.models.AIResponse
import com.expansion.domain.repositories.AIRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AIRepositoryImpl @Inject constructor(
    private val preferences: AppPreferences,
    private val context: Context
    // @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : AIRepository {

    // Note: LLMInference would be injected here in real implementation
    // but shown as property for demonstration
    private lateinit var llmInference: LLMInference

    override suspend fun generateMiniApp(
        prompt: String,
        appType: String
    ): Flow<AIResponse> = flow {
        emit(AIResponse.Processing("Initializing AI model..."))

        try {
            // Check if model is available
            if (!isModelAvailable()) {
                emit(AIResponse.Error("AI model not found. Please download it first."))
                return@flow
            }

            emit(AIResponse.Processing("Generating your $appType app..."))

            // Generate app using LLM
            val systemPrompt = getSystemPromptForAppType(appType)
            val response = llmInference.generateResponse(
                systemPrompt = systemPrompt,
                userPrompt = prompt,
                maxTokens = 4096,
                temperature = preferences.getGenerationTemperature()
            )

            emit(AIResponse.Success(response))

        } catch (e: Exception) {
            emit(AIResponse.Error("Failed to generate app: ${e.message}"))
        }
    }

    override suspend fun customizeUI(
        componentCode: String,
        modifications: String
    ): AIResponse = withContext(Dispatchers.IO) {
        try {
            val systemPrompt = """
                You are a UI customization expert. Modify the given Compose UI code based on user requirements.
                Keep the code functional and follow Material Design principles.
                Only modify what is requested, keep everything else the same.
            """.trimIndent()

            val userPrompt = """
                Original code:
                ```kotlin
                $componentCode
                ```
                
                Modifications requested: $modifications
            """.trimIndent()

            val response = llmInference.generateResponse(
                systemPrompt = systemPrompt,
                userPrompt = userPrompt,
                temperature = 0.5f // Lower temperature for more precise modifications
            )

            AIResponse.Success(response)

        } catch (e: Exception) {
            AIResponse.Error("Failed to customize UI: ${e.message}")
        }
    }

    override suspend fun explainCode(code: String): AIResponse = withContext(Dispatchers.IO) {
        try {
            val response = llmInference.generateResponse(
                systemPrompt = "Explain this Android/Kotlin code in simple terms. Focus on what it does and how it works.",
                userPrompt = code,
                maxTokens = 1024,
                temperature = 0.5f
            )

            AIResponse.Success(response)

        } catch (e: Exception) {
            AIResponse.Error("Failed to explain code: ${e.message}")
        }
    }

    override suspend fun isModelAvailable(): Boolean = withContext(Dispatchers.IO) {
        val modelPath = preferences.getModelPath()
        if (modelPath.isNullOrEmpty()) return@withContext false

        val modelFile = java.io.File(modelPath)
        modelFile.exists() && modelFile.length() > 0
    }

    override suspend fun getModelInfo(): Map<String, Any> = withContext(Dispatchers.IO) {
        val modelPath = preferences.getModelPath() ?: ""
        val modelFile = java.io.File(modelPath)

        mapOf(
            "path" to modelPath,
            "exists" to modelFile.exists(),
            "size" to if (modelFile.exists()) modelFile.length() else 0L,
            "name" to modelFile.name,
            "temperature" to preferences.getGenerationTemperature(),
            "maxTokens" to preferences.getMaxTokens()
        )
    }

    override suspend fun updateModelSettings(settings: Map<String, Any>) {
        withContext(Dispatchers.IO) {
            settings["temperature"]?.let { temp ->
                (temp as? Float)?.let { preferences.setGenerationTemperature(it) }
            }
            settings["maxTokens"]?.let { tokens ->
                (tokens as? Int)?.let { preferences.setMaxTokens(it) }
            }
            settings["modelPath"]?.let { path ->
                (path as? String)?.let { preferences.setModelPath(it) }
            }
        }
    }

    private fun getSystemPromptForAppType(appType: String): String {
        return when (appType) {
            "tracker" -> """
                Create a tracker app with Jetpack Compose.
                Include: counter display, increment/decrement buttons, history tracking, and basic statistics.
                Use Material Design 3 components and follow Android best practices.
            """.trimIndent()

            "notes" -> """
                Create a notes app with Jetpack Compose.
                Include: note list, create/edit functionality, search, and categories.
                Use Room database for persistence and Material Design 3.
            """.trimIndent()

            "game" -> """
                Create a simple game with Jetpack Compose.
                Include: game board, score tracking, game state management, and basic animations.
                Make it fun and interactive.
            """.trimIndent()

            else -> """
                Create a functional Android app with Jetpack Compose based on user requirements.
                Use Material Design 3, follow best practices, and make it production-ready.
            """.trimIndent()
        }
    }
}