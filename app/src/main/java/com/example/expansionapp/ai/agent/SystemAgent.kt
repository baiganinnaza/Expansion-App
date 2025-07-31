package com.example.expansionapp.ai.agent

import com.example.expansionapp.ai.agent.ActionExecutor
import com.example.expansionapp.ai.prompts.SystemPrompts
import com.example.expansionapp.data.ai.LLMInference
import com.example.expansionapp.domain.models.AIResponse
import com.example.expansionapp.domain.models.UserRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SystemAgent @Inject constructor(
    private val llmInference: LLMInference,
    private val intentClassifier: IntentClassifier,
    private val actionExecutor: ActionExecutor
) {

    suspend fun processUserRequest(request: UserRequest): Flow<AIResponse> = flow {
        try {
            // Emit processing state
            emit(AIResponse.Processing("Analyzing your request..."))

            // Classify intent
            val intent = intentClassifier.classifyIntent(request.text)
            emit(AIResponse.Processing("Understanding what you want to create..."))

            // Prepare prompt based on intent
            val systemPrompt = when (intent.type) {
                IntentType.CREATE_APP -> SystemPrompts.SYSTEM_AGENT_PROMPT
                IntentType.MODIFY_UI -> SystemPrompts.UI_CUSTOMIZATION_PROMPT
                IntentType.ADD_FEATURE -> SystemPrompts.CODE_GENERATION_PROMPT
                IntentType.EXPLAIN_CODE -> "Explain the following code clearly and concisely."
                IntentType.FIX_ERROR -> SystemPrompts.ERROR_HANDLING_PROMPT
                IntentType.GENERAL_QUERY -> "Answer the user's question about Expansion app."
                IntentType.HELP -> "Provide helpful information about using the Expansion app."
                IntentType.UNKNOWN -> "I'm not sure what you're asking for. Could you please rephrase your request?"
            }

            // Generate response using LLM
            val llmResponse = llmInference.generateResponse(
                systemPrompt = systemPrompt,
                userPrompt = request.text,
                maxTokens = 2048,
                temperature = 0.7f
            )

            // Process and execute the response
            val result = actionExecutor.executeAction(intent, llmResponse)

            // Emit success response
            emit(AIResponse.Success(result))

        } catch (e: Exception) {
            // Emit error response
            emit(AIResponse.Error(
                "I encountered an error: ${e.message}. Please try rephrasing your request."
            ))
        }
    }

    suspend fun generateMiniApp(
        appType: String,
        description: String,
        features: List<String>
    ): Flow<AIResponse> = flow {
        try {
            emit(AIResponse.Processing("Creating your $appType app..."))

            // Build detailed prompt
            val prompt = buildString {
                appendLine("Create a $appType app with the following requirements:")
                appendLine("Description: $description")
                appendLine("Features:")
                features.forEach { appendLine("- $it") }
                appendLine("\nGenerate complete Kotlin code with Jetpack Compose UI.")
            }

            // Generate app code
            val response = llmInference.generateResponse(
                systemPrompt = SystemPrompts.SYSTEM_AGENT_PROMPT,
                userPrompt = prompt,
                maxTokens = 4096,
                temperature = 0.8f
            )

            // Parse and validate generated code
            val generatedApp = actionExecutor.parseGeneratedApp(response)

            emit(AIResponse.Success(generatedApp))

        } catch (e: Exception) {
            emit(AIResponse.Error("Failed to generate app: ${e.message}"))
        }
    }

    suspend fun customizeComponent(
        componentCode: String,
        modifications: Map<String, Any>
    ): AIResponse {
        return try {
            val prompt = buildString {
                appendLine("Modify this component:")
                appendLine(componentCode)
                appendLine("\nModifications:")
                modifications.forEach { (key, value) ->
                    appendLine("- $key: $value")
                }
            }

            val response = llmInference.generateResponse(
                systemPrompt = SystemPrompts.UI_CUSTOMIZATION_PROMPT,
                userPrompt = prompt,
                maxTokens = 2048,
                temperature = 0.6f
            )

            AIResponse.Success(response)

        } catch (e: Exception) {
            AIResponse.Error("Customization failed: ${e.message}")
        }
    }

    suspend fun explainCode(code: String): AIResponse {
        return try {
            val response = llmInference.generateResponse(
                systemPrompt = "Explain this Android/Kotlin code in simple terms:",
                userPrompt = code,
                maxTokens = 1024,
                temperature = 0.5f
            )

            AIResponse.Success(response)

        } catch (e: Exception) {
            AIResponse.Error("Could not explain code: ${e.message}")
        }
    }

    suspend fun suggestFeatures(appType: String, existingFeatures: List<String>): List<String> {
        val prompt = """
            For a $appType app with these existing features:
            ${existingFeatures.joinToString("\n") { "- $it" }}
            
            Suggest 5 additional features that would enhance the app.
            Format: Return as a JSON array of strings.
        """.trimIndent()

        return try {
            val response = llmInference.generateResponse(
                systemPrompt = "You are a helpful app feature suggester.",
                userPrompt = prompt,
                maxTokens = 512,
                temperature = 0.9f
            )

            // Parse JSON response
            parseFeatureList(response)

        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun parseFeatureList(response: String): List<String> {
        // Simple JSON array parsing - in production use proper JSON parser
        return response
            .substringAfter("[")
            .substringBefore("]")
            .split(",")
            .map { it.trim().removeSurrounding("\"") }
            .filter { it.isNotBlank() }
    }
}