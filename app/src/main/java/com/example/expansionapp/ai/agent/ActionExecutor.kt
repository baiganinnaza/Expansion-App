package com.example.expansionapp.ai.agent

import com.example.expansionapp.data.ai.DirectWebGenerator
import com.example.expansionapp.data.ai.WebAppPrompts
import com.example.expansionapp.ai.agent.ClassifiedIntent
import com.example.expansionapp.ai.agent.IntentType
import com.example.expansionapp.domain.models.MiniApp
import com.example.expansionapp.domain.models.UIComponent
import com.example.expansionapp.domain.models.ComponentType
import javax.inject.Inject
import javax.inject.Singleton

data class ActionResult(
    val success: Boolean,
    val data: Any? = null,
    val message: String = "",
    val webAppCode: String? = null
)

/**
 * Web Action Executor - NO ANDROID CODE
 * Executes actions for web application generation
 * Uses DirectWebGenerator for all code generation
 */
@Singleton
class ActionExecutor @Inject constructor(
    private val directWebGenerator: DirectWebGenerator,
    private val webAppPrompts: WebAppPrompts
) {

    suspend fun executeWebAction(
        intent: ClassifiedIntent,
        webAppCode: String
    ): ActionResult {
        return when (intent.type) {
            IntentType.CREATE_APP -> executeCreateWebApp(intent, webAppCode)
            IntentType.MODIFY_UI -> executeModifyWebUI(intent, webAppCode)
            IntentType.ADD_FEATURE -> executeAddWebFeature(intent, webAppCode)
            IntentType.EXPLAIN_CODE -> executeExplainWebCode(webAppCode)
            IntentType.FIX_ERROR -> executeFixWebError(webAppCode)
            IntentType.GENERAL_QUERY -> executeGeneralQuery(webAppCode)
            IntentType.HELP -> executeHelp(webAppCode)
            IntentType.UNKNOWN -> executeUnknown(webAppCode)
        }
    }

    private suspend fun executeCreateWebApp(
        intent: ClassifiedIntent,
        webAppCode: String
    ): ActionResult {
        return try {
            // Validate that generated code is actually web code
            if (!isValidWebCode(webAppCode)) {
                return ActionResult(
                    success = false,
                    message = "Generated code is not valid web application code",
                    webAppCode = webAppCode
                )
            }

            // Create MiniApp from web code
            val miniApp = createMiniAppFromWebCode(
                webCode = webAppCode,
                appType = intent.entities.appType ?: "web_app",
                features = intent.entities.features
            )

            ActionResult(
                success = true,
                data = miniApp,
                message = "Successfully created web application: ${miniApp.name}",
                webAppCode = webAppCode
            )

        } catch (e: Exception) {
            ActionResult(
                success = false,
                message = "Failed to create web app: ${e.message}",
                webAppCode = webAppCode
            )
        }
    }

    private suspend fun executeModifyWebUI(
        intent: ClassifiedIntent,
        webAppCode: String
    ): ActionResult {
        return try {
            val modificationPrompt = buildString {
                appendLine("Modify this web application:")
                appendLine(webAppCode)
                appendLine("\nRequested modifications:")
                intent.entities.uiElements.forEach { element ->
                    appendLine("- Modify $element")
                }
                appendLine("\nReturn the complete updated HTML/CSS/JavaScript code.")
            }

            val modifiedCode = directWebGenerator.generateWebApp(
                systemPrompt = webAppPrompts.getWebSystemPrompt(),
                userPrompt = modificationPrompt,
                maxTokens = 6144,
                temperature = 0.6f
            )

            if (modifiedCode.startsWith("Error")) {
                return ActionResult(
                    success = false,
                    message = "Failed to modify web UI: $modifiedCode",
                    webAppCode = webAppCode
                )
            }

            ActionResult(
                success = true,
                data = modifiedCode,
                message = "Successfully modified web application UI",
                webAppCode = modifiedCode
            )

        } catch (e: Exception) {
            ActionResult(
                success = false,
                message = "UI modification failed: ${e.message}",
                webAppCode = webAppCode
            )
        }
    }

    private suspend fun executeAddWebFeature(
        intent: ClassifiedIntent,
        webAppCode: String
    ): ActionResult {
        return try {
            val featurePrompt = buildString {
                appendLine("Add features to this web application:")
                appendLine(webAppCode)
                appendLine("\nFeatures to add:")
                intent.entities.features.forEach { feature ->
                    appendLine("- $feature")
                }
                appendLine("\nReturn the complete updated HTML/CSS/JavaScript code with new features integrated.")
            }

            val enhancedCode = directWebGenerator.generateWebApp(
                systemPrompt = webAppPrompts.getWebSystemPrompt(),
                userPrompt = featurePrompt,
                maxTokens = 6144,
                temperature = 0.7f
            )

            if (enhancedCode.startsWith("Error")) {
                return ActionResult(
                    success = false,
                    message = "Failed to add web features: $enhancedCode",
                    webAppCode = webAppCode
                )
            }

            ActionResult(
                success = true,
                data = enhancedCode,
                message = "Successfully added features to web application",
                webAppCode = enhancedCode
            )

        } catch (e: Exception) {
            ActionResult(
                success = false,
                message = "Feature addition failed: ${e.message}",
                webAppCode = webAppCode
            )
        }
    }

    private suspend fun executeExplainWebCode(webAppCode: String): ActionResult {
        return ActionResult(
            success = true,
            data = "This is a web application written in HTML, CSS, and JavaScript. The HTML provides the structure, CSS handles the styling and layout, and JavaScript adds interactivity and functionality.",
            message = "Code explanation provided"
        )
    }

    private suspend fun executeFixWebError(webAppCode: String): ActionResult {
        return try {
            val fixPrompt = buildString {
                appendLine("Fix any errors in this web application code:")
                appendLine(webAppCode)
                appendLine("\nFix common web issues like:")
                appendLine("- HTML syntax errors")
                appendLine("- CSS styling problems")
                appendLine("- JavaScript errors")
                appendLine("- Responsive design issues")
                appendLine("\nReturn the complete fixed HTML/CSS/JavaScript code.")
            }

            val fixedCode = directWebGenerator.generateWebApp(
                systemPrompt = "You are a web development expert. Fix errors in HTML/CSS/JavaScript code.",
                userPrompt = fixPrompt,
                maxTokens = 6144,
                temperature = 0.5f
            )

            if (fixedCode.startsWith("Error")) {
                return ActionResult(
                    success = false,
                    message = "Failed to fix web code: $fixedCode",
                    webAppCode = webAppCode
                )
            }

            ActionResult(
                success = true,
                data = fixedCode,
                message = "Successfully fixed web application code",
                webAppCode = fixedCode
            )

        } catch (e: Exception) {
            ActionResult(
                success = false,
                message = "Code fixing failed: ${e.message}",
                webAppCode = webAppCode
            )
        }
    }

    private suspend fun executeGeneralQuery(response: String): ActionResult {
        return ActionResult(
            success = true,
            data = response,
            message = "Query processed"
        )
    }

    private suspend fun executeHelp(response: String): ActionResult {
        return ActionResult(
            success = true,
            data = "This AI system generates web applications using HTML, CSS, and JavaScript. You can ask me to create any type of web app, and I'll generate complete, functional code.",
            message = "Help information provided"
        )
    }

    private suspend fun executeUnknown(response: String): ActionResult {
        return ActionResult(
            success = false,
            data = "I'm not sure what you're asking for. Could you please rephrase your request? I can help you create web applications using HTML, CSS, and JavaScript.",
            message = "Unknown request"
        )
    }

    fun parseGeneratedWebApp(webAppCode: String): String {
        // Return the web app code directly - no parsing needed for web apps
        return webAppCode
    }

    private fun isValidWebCode(code: String): Boolean {
        val hasHTML = code.contains("<!DOCTYPE html>") || code.contains("<html")
        val hasWebStructure = code.contains("<head>") && code.contains("<body>")
        val noAndroidCode = !code.contains("@Composable") && 
                           !code.contains("fun ") && 
                           !code.contains("import androidx")

        return hasHTML && hasWebStructure && noAndroidCode
    }

    private fun createMiniAppFromWebCode(
        webCode: String,
        appType: String,
        features: List<String>
    ): MiniApp {
        val appName = extractTitleFromWebCode(webCode) ?: "Web App"
        
        val webComponent = UIComponent(
            id = "web_${System.currentTimeMillis()}",
            name = appName,
            type = ComponentType.CUSTOM,
            code = webCode,
            properties = mapOf(
                "type" to "web_app",
                "appType" to appType,
                "features" to features,
                "htmlCode" to webCode
            )
        )

        return MiniApp(
            id = System.currentTimeMillis().toString(),
            name = appName,
            description = "AI-generated web application: $appType",
            type = "web_app",
            components = listOf(webComponent),
            createdAt = System.currentTimeMillis(),
            lastModified = System.currentTimeMillis()
        )
    }

    private fun extractTitleFromWebCode(webCode: String): String? {
        val titleRegex = "<title>(.*?)</title>".toRegex(RegexOption.IGNORE_CASE)
        return titleRegex.find(webCode)?.groupValues?.get(1)?.trim()
    }
}