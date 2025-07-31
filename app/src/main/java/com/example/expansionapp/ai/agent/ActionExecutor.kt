package com.example.expansionapp.ai.agent

import com.example.expansionapp.ai.generators.CodeGenerator
import com.example.expansionapp.ai.generators.UIGenerator
import com.example.expansionapp.ai.generators.TemplateGenerator
import com.example.expansionapp.ai.agent.ClassifiedIntent
import com.example.expansionapp.ai.agent.IntentType
import com.example.expansionapp.domain.models.MiniApp
import com.google.gson.Gson
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.text.RegexOption.*

data class ActionResult(
    val success: Boolean,
    val data: Any? = null,
    val message: String = "",
    val generatedCode: GeneratedCode? = null
)

data class GeneratedCode(
    val uiCode: String,
    val logicCode: String? = null,
    val dataModels: String? = null,
    val dependencies: List<String> = emptyList(),
    val permissions: List<String> = emptyList()
)

@Singleton
class ActionExecutor @Inject constructor(
    private val codeGenerator: CodeGenerator,
    private val uiGenerator: UIGenerator,
    private val templateGenerator: TemplateGenerator,
    private val gson: Gson
) {

    suspend fun executeAction(
        intent: ClassifiedIntent,
        llmResponse: String
    ): ActionResult {
        return when (intent.type) {
            IntentType.CREATE_APP -> executeCreateApp(intent, llmResponse)
            IntentType.MODIFY_UI -> executeModifyUI(intent, llmResponse)
            IntentType.ADD_FEATURE -> executeAddFeature(intent, llmResponse)
            IntentType.EXPLAIN_CODE -> executeExplainCode(llmResponse)
            IntentType.FIX_ERROR -> executeFixError(llmResponse)
            IntentType.GENERAL_QUERY -> executeGeneralQuery(llmResponse)
            IntentType.HELP -> executeHelp(llmResponse)
            IntentType.UNKNOWN -> executeUnknown(llmResponse)
        }
    }

    private suspend fun executeCreateApp(
        intent: ClassifiedIntent,
        llmResponse: String
    ): ActionResult {
        return try {
            // Parse the LLM response to extract app details
            val appData = parseAppResponse(llmResponse)

            // Generate complete app structure
            val miniApp = MiniApp(
                id = System.currentTimeMillis().toString(),
                name = appData.name,
                description = appData.description,
                type = intent.entities.appType ?: "utility",
                components = emptyList(), // Will be populated by UI generator
                createdAt = System.currentTimeMillis(),
                lastModified = System.currentTimeMillis()
            )

            // Generate UI components
            val uiComponents = uiGenerator.generateAppUI(
                appType = miniApp.type,
                features = intent.entities.features,
                rawCode = appData.code.ui
            )

            // Generate business logic
            val logicCode = codeGenerator.generateBusinessLogic(
                appType = miniApp.type,
                features = intent.entities.features,
                uiComponents = uiComponents
            )

            // Combine everything
            val generatedCode = GeneratedCode(
                uiCode = appData.code.ui,
                logicCode = logicCode,
                dataModels = appData.code.data,
                dependencies = appData.dependencies,
                permissions = appData.permissions
            )

            ActionResult(
                success = true,
                data = miniApp.copy(components = uiComponents),
                message = "Successfully created ${miniApp.name}",
                generatedCode = generatedCode
            )

        } catch (e: Exception) {
            ActionResult(
                success = false,
                message = "Failed to create app: ${e.message}"
            )
        }
    }

    private suspend fun executeModifyUI(
        intent: ClassifiedIntent,
        llmResponse: String
    ): ActionResult {
        return try {
            // Parse UI modifications from response
            val modifications = parseUIModifications(llmResponse)

            // Apply modifications using UI generator
            val modifiedCode = uiGenerator.applyModifications(
                originalCode = "", // This would come from the current component
                modifications = modifications
            )

            ActionResult(
                success = true,
                data = modifiedCode,
                message = "UI modifications applied successfully",
                generatedCode = GeneratedCode(uiCode = modifiedCode)
            )

        } catch (e: Exception) {
            ActionResult(
                success = false,
                message = "Failed to modify UI: ${e.message}"
            )
        }
    }

    private suspend fun executeAddFeature(
        intent: ClassifiedIntent,
        llmResponse: String
    ): ActionResult {
        return try {
            // Extract feature code from response
            val featureCode = extractFeatureCode(llmResponse)

            // Generate integration code
            val integrationCode = codeGenerator.generateFeatureIntegration(
                features = intent.entities.features,
                existingCode = "", // Would come from current app
                newFeatureCode = featureCode
            )

            ActionResult(
                success = true,
                data = integrationCode,
                message = "Feature added successfully",
                generatedCode = GeneratedCode(
                    uiCode = featureCode.codeSnippet,
                    logicCode = null
                )
            )

        } catch (e: Exception) {
            ActionResult(
                success = false,
                message = "Failed to add feature: ${e.message}"
            )
        }
    }

    private fun executeExplainCode(llmResponse: String): ActionResult {
        return ActionResult(
            success = true,
            data = llmResponse,
            message = "Code explanation"
        )
    }

    private fun executeFixError(llmResponse: String): ActionResult {
        return ActionResult(
            success = true,
            data = llmResponse,
            message = "Error fix suggestion"
        )
    }

    private fun executeGeneralQuery(llmResponse: String): ActionResult {
        return ActionResult(
            success = true,
            data = llmResponse,
            message = "Response"
        )
    }

    fun parseGeneratedApp(llmResponse: String): ActionResult {
        return try {
            val appData = parseAppResponse(llmResponse)

            ActionResult(
                success = true,
                data = appData,
                message = "App parsed successfully",
                generatedCode = GeneratedCode(
                    uiCode = appData.code.ui,
                    logicCode = appData.code.logic,
                    dataModels = appData.code.data,
                    dependencies = appData.dependencies,
                    permissions = appData.permissions
                )
            )
        } catch (e: Exception) {
            ActionResult(
                success = false,
                message = "Failed to parse app: ${e.message}"
            )
        }
    }

    private fun parseAppResponse(response: String): AppResponse {
        return try {
            // Try to parse as JSON first
            val jsonStr = response.extractJson()
            gson.fromJson(jsonStr, AppResponse::class.java)
        } catch (e: Exception) {
            // Fallback: Extract code blocks from response
            parseCodeBlocks(response)
        }
    }

    private fun parseCodeBlocks(response: String): AppResponse {
        val uiCode = extractCodeBlock(response, "ui", "compose")
        val logicCode = extractCodeBlock(response, "logic", "viewmodel")
        val dataCode = extractCodeBlock(response, "data", "model")

        return AppResponse(
            type = "mini_app",
            name = extractAppName(response),
            description = extractDescription(response),
            code = CodeBlocks(
                ui = uiCode ?: "",
                logic = logicCode,
                data = dataCode
            ),
            dependencies = extractDependencies(response),
            permissions = extractPermissions(response)
        )
    }

    private fun extractCodeBlock(text: String, marker: String, alternativeMarker: String): String? {
        // Look for code blocks marked with ```kotlin or specific markers
        val patterns = listOf(
            "```kotlin\\s*//\\s*$marker\\s*\n(.*?)```",
            "```kotlin\\s*\n.*?$alternativeMarker.*?\n(.*?)```",
            "```\\s*\n(.*?)```"
        )

        for (pattern in patterns) {
            val regex = pattern.toRegex(DOT_MATCHES_ALL)
            regex.find(text)?.let { match ->
                return@let match.groupValues[1].trim()
            }
        }

        return null
    }

    private fun extractAppName(response: String): String {
        val patterns = listOf(
            "name[\"']?\\s*[:=]\\s*[\"']([^\"']+)[\"']",
            "class\\s+(\\w+App)\\s*:",
            "fun\\s+(\\w+App)\\s*\\("
        )

        for (pattern in patterns) {
            pattern.toRegex().find(response)?.let { match ->
                return match.groupValues[1]
            }
        }

        return "GeneratedApp"
    }

    private fun extractDescription(response: String): String {
        val pattern = "description[\"']?\\s*[:=]\\s*[\"']([^\"']+)[\"']".toRegex()
        return pattern.find(response)?.groupValues?.get(1) ?: "Generated mini-app"
    }

    private fun extractDependencies(response: String): List<String> {
        val deps = mutableListOf<String>()

        // Look for dependency patterns
        val patterns = listOf(
            "implementation\\s*\\([\"']([^\"']+)[\"']\\)",
            "dependencies[\"']?\\s*[:=]\\s*\\[([^\\]]+)\\]"
        )

        patterns.forEach { pattern ->
            pattern.toRegex().findAll(response).forEach { match ->
                deps.add(match.groupValues[1].trim())
            }
        }

        return deps.distinct()
    }

    private fun extractPermissions(response: String): List<String> {
        val permissions = mutableListOf<String>()

        val pattern = "android\\.permission\\.(\\w+)".toRegex()
        pattern.findAll(response).forEach { match ->
            permissions.add("android.permission.${match.groupValues[1]}")
        }

        return permissions.distinct()
    }

    private fun parseUIModifications(response: String): Map<String, Any> {
        return try {
            val jsonStr = response.extractJson()
            gson.fromJson(jsonStr, Map::class.java) as Map<String, Any>
        } catch (e: Exception) {
            // Fallback to simple key-value extraction
            extractKeyValuePairs(response)
        }
    }

    private fun extractKeyValuePairs(text: String): Map<String, Any> {
        val modifications = mutableMapOf<String, Any>()

        // Common modification patterns
        val patterns = listOf(
            "(\\w+)\\s*[:=]\\s*[\"']?([^\"',\\n]+)[\"']?",
            "change\\s+(\\w+)\\s+to\\s+([^\\s,\\.]+)",
            "set\\s+(\\w+)\\s+([^\\s,\\.]+)"
        )

        patterns.forEach { pattern ->
            pattern.toRegex(IGNORE_CASE).findAll(text).forEach { match ->
                modifications[match.groupValues[1]] = match.groupValues[2]
            }
        }

        return modifications
    }

    private fun extractFeatureCode(response: String): FeatureCode {
        return FeatureCode(
            featureName = "Generated Feature",
            codeSnippet = extractCodeBlock(response, "ui", "composable") ?: "",
            description = "Auto-generated feature code",
            dependencies = extractDependencies(response),
            permissions = extractPermissions(response)
        )
    }

    private suspend fun executeHelp(llmResponse: String): ActionResult {
        return ActionResult(success = true, data = llmResponse, message = "Help information provided")
    }

    private suspend fun executeUnknown(llmResponse: String): ActionResult {
        return ActionResult(success = true, data = "I'm not sure how to help with that. $llmResponse", message = "Unknown request processed")
    }
}

// Data classes for parsing
private data class AppResponse(
    val type: String,
    val name: String,
    val description: String,
    val code: CodeBlocks,
    val dependencies: List<String> = emptyList(),
    val permissions: List<String> = emptyList()
)

private data class CodeBlocks(
    val ui: String,
    val logic: String? = null,
    val data: String? = null
)


// Extension function to extract JSON
private fun String.extractJson(): String {
    val startIndex = indexOf('{')
    val endIndex = lastIndexOf('}')

    return if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
        substring(startIndex, endIndex + 1)
    } else {
        this
    }
}