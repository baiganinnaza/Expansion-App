package com.example.expansionapp.ai.agent

import com.example.expansionapp.ai.prompts.SystemPrompts
import com.example.expansionapp.data.ai.DirectWebGenerator
import com.example.expansionapp.data.ai.WebAppPrompts
import com.example.expansionapp.domain.models.AIResponse
import com.example.expansionapp.domain.models.UserRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Web-focused System Agent
 * Processes user requests and generates web applications
 * NO Android/Kotlin code generation - ONLY HTML/CSS/JavaScript
 */
@Singleton
class SystemAgent @Inject constructor(
    private val directWebGenerator: DirectWebGenerator,
    private val webAppPrompts: WebAppPrompts,
    private val intentClassifier: IntentClassifier,
    private val actionExecutor: ActionExecutor
) {

    suspend fun processUserRequest(request: UserRequest): Flow<AIResponse> = flow {
        try {
            // Emit processing state
            emit(AIResponse.Processing("Analyzing your request..."))

            // Classify intent
            val intent = intentClassifier.classifyIntent(request.text)
            emit(AIResponse.Processing("Understanding what web app you want to create..."))

            // Generate web application directly
            emit(AIResponse.Processing("Generating HTML/CSS/JavaScript web application..."))

            val webAppCode = directWebGenerator.generateWebApp(
                systemPrompt = webAppPrompts.getWebSystemPrompt(),
                userPrompt = request.text,
                maxTokens = 6144,
                temperature = 0.7f
            )

            if (webAppCode.startsWith("Error")) {
                emit(AIResponse.Error("Web generation failed: $webAppCode"))
                return@flow
            }

            // Process and execute the response for web apps
            val result = actionExecutor.executeWebAction(intent, webAppCode)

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
            emit(AIResponse.Processing("Creating your $appType web app..."))

            // Build detailed prompt for web application
            val prompt = buildString {
                appendLine("Create a $appType web application with the following requirements:")
                appendLine("Description: $description")
                appendLine("Features:")
                features.forEach { appendLine("- $it") }
                appendLine("\nGenerate complete HTML/CSS/JavaScript code as a single self-contained web page.")
                appendLine("Use modern web standards, responsive design, and interactive JavaScript.")
                appendLine("NO Android or Kotlin code - ONLY web technologies!")
            }

            // Generate web app code
            val webAppCode = directWebGenerator.generateWebApp(
                systemPrompt = webAppPrompts.getWebSystemPrompt(),
                userPrompt = prompt,
                maxTokens = 6144,
                temperature = 0.8f
            )

            if (webAppCode.startsWith("Error")) {
                emit(AIResponse.Error("Failed to generate web app: $webAppCode"))
                return@flow
            }

            // Parse and validate generated web code
            val generatedApp = actionExecutor.parseGeneratedWebApp(webAppCode)

            emit(AIResponse.Success(generatedApp))

        } catch (e: Exception) {
            emit(AIResponse.Error("Failed to generate web app: ${e.message}"))
        }
    }

    suspend fun customizeComponent(
        componentCode: String,
        modifications: Map<String, Any>
    ): AIResponse {
        return try {
            val prompt = buildString {
                appendLine("Modify this web component:")
                appendLine(componentCode)
                appendLine("\nModifications:")
                modifications.forEach { (key, value) ->
                    appendLine("- $key: $value")
                }
                appendLine("\nReturn the complete updated HTML/CSS/JavaScript code.")
                appendLine("Use only web technologies - no Android or Kotlin code!")
            }

            val response = directWebGenerator.generateWebApp(
                systemPrompt = SystemPrompts.UI_CUSTOMIZATION_PROMPT,
                userPrompt = prompt,
                maxTokens = 4096,
                temperature = 0.6f
            )

            if (response.startsWith("Error")) {
                AIResponse.Error("Customization failed: $response")
            } else {
                AIResponse.Success(response)
            }

        } catch (e: Exception) {
            AIResponse.Error("Customization failed: ${e.message}")
        }
    }

    suspend fun explainCode(code: String): AIResponse {
        return try {
            val prompt = buildString {
                appendLine("Explain this HTML/CSS/JavaScript web code in simple terms:")
                appendLine(code)
                appendLine("\nProvide clear explanation of:")
                appendLine("- What the HTML structure does")
                appendLine("- How the CSS styles work")  
                appendLine("- What the JavaScript functionality provides")
                appendLine("- How users can interact with it")
            }

            val response = directWebGenerator.generateWebApp(
                systemPrompt = "You are a helpful web development tutor. Explain HTML/CSS/JavaScript code clearly.",
                userPrompt = prompt,
                maxTokens = 2048,
                temperature = 0.5f
            )

            if (response.startsWith("Error")) {
                AIResponse.Error("Could not explain code: $response")
            } else {
                AIResponse.Success(response)
            }

        } catch (e: Exception) {
            AIResponse.Error("Could not explain code: ${e.message}")
        }
    }

    suspend fun suggestFeatures(appType: String, existingFeatures: List<String>): List<String> {
        val prompt = """
            For a $appType web application with these existing features:
            ${existingFeatures.joinToString("\n") { "- $it" }}
            
            Suggest 5 additional web-based features that would enhance the app.
            Focus on modern web capabilities like:
            - Local storage
            - Responsive design
            - Interactive animations
            - Form validation
            - Real-time updates
            - Progressive Web App features
            
            Format: Return as a JSON array of strings.
        """.trimIndent()

        return try {
            val response = directWebGenerator.generateWebApp(
                systemPrompt = "You are a helpful web app feature suggester for HTML/CSS/JavaScript applications.",
                userPrompt = prompt,
                maxTokens = 1024,
                temperature = 0.9f
            )

            // Parse JSON response
            parseFeatureList(response)

        } catch (e: Exception) {
            // Default web app features if generation fails
            listOf(
                "Local data storage",
                "Responsive mobile design", 
                "Dark/light theme toggle",
                "Data export functionality",
                "Keyboard shortcuts"
            )
        }
    }

    private fun parseFeatureList(response: String): List<String> {
        // Extract JSON array from response
        val jsonStart = response.indexOf("[")
        val jsonEnd = response.lastIndexOf("]")
        
        if (jsonStart == -1 || jsonEnd == -1) {
            // Fallback: extract features from text
            return response.lines()
                .filter { it.trim().startsWith("-") || it.trim().matches(Regex("\\d+\\..*")) }
                .map { it.replace(Regex("^[-\\d.\\s]+"), "").trim() }
                .filter { it.isNotBlank() }
                .take(5)
        }

        val jsonArray = response.substring(jsonStart + 1, jsonEnd)
        return jsonArray
            .split(",")
            .map { it.trim().removeSurrounding("\"", "'").trim() }
            .filter { it.isNotBlank() }
            .take(5)
    }
}