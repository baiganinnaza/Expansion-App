package com.example.expansionapp.ai.agent

import com.example.expansionapp.ai.prompts.SystemPrompts
import com.expansion.data.ai.LLMInference
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import javax.inject.Singleton
import javax.inject.Inject as Inject1

enum class IntentType {
    CREATE_APP,
    MODIFY_UI,
    ADD_FEATURE,
    EXPLAIN_CODE,
    FIX_ERROR,
    GENERAL_QUERY
}

data class ClassifiedIntent(
    val type: IntentType,
    val confidence: Float,
    val entities: IntentEntities,
    val originalRequest: String
)

data class IntentEntities(
    val appType: String? = null,
    val features: List<String> = emptyList(),
    val uiElements: List<String> = emptyList(),
    val modifications: Map<String, String> = emptyMap()
)

@Singleton
class IntentClassifier @Inject1 constructor(
    private val llmInference: LLMInference,
    private val gson: Gson
) {

    // Keywords for quick intent classification (fallback)
    private val intentKeywords = mapOf(
        IntentType.CREATE_APP to listOf(
            "create", "make", "build", "generate", "new app", "develop",
            "i want", "i need", "create me", "make me"
        ),
        IntentType.MODIFY_UI to listOf(
            "change", "modify", "update", "color", "size", "position",
            "move", "resize", "style", "theme", "design", "layout"
        ),
        IntentType.ADD_FEATURE to listOf(
            "add", "include", "implement", "feature", "functionality",
            "capability", "also", "addition", "enhance"
        ),
        IntentType.EXPLAIN_CODE to listOf(
            "explain", "how does", "what does", "understand", "clarify",
            "help me understand", "what is", "how works"
        ),
        IntentType.FIX_ERROR to listOf(
            "error", "bug", "issue", "problem", "broken", "fix",
            "not working", "crash", "exception", "wrong"
        )
    )

    suspend fun classifyIntent(userInput: String): ClassifiedIntent {
        return try {
            // Try LLM classification first
            classifyWithLLM(userInput)
        } catch (e: Exception) {
            // Fallback to keyword-based classification
            classifyWithKeywords(userInput)
        }
    }

    private suspend fun classifyWithLLM(userInput: String): ClassifiedIntent {
        val response = llmInference.generateResponse(
            systemPrompt = SystemPrompts.INTENT_CLASSIFIER_PROMPT,
            userPrompt = userInput,
            maxTokens = 256,
            temperature = 0.3f // Lower temperature for more consistent classification
        )

        return try {
            // Parse LLM response
            val jsonResponse = response.extractJson()
            parseIntentResponse(jsonResponse, userInput)
        } catch (e: JsonSyntaxException) {
            // If JSON parsing fails, use keyword classification
            classifyWithKeywords(userInput)
        }
    }

    private fun classifyWithKeywords(userInput: String): ClassifiedIntent {
        val lowercaseInput = userInput.lowercase()
        val scores = mutableMapOf<IntentType, Int>()

        // Calculate scores for each intent type
        intentKeywords.forEach { (intentType, keywords) ->
            val score = keywords.count { keyword ->
                lowercaseInput.contains(keyword)
            }
            scores[intentType] = score
        }

        // Find the intent with highest score
        val bestIntent = scores.maxByOrNull { it.value }?.key ?: IntentType.GENERAL_QUERY
        val confidence = scores[bestIntent]?.toFloat()?.div(3f)?.coerceIn(0f, 1f) ?: 0.5f

        // Extract entities based on intent
        val entities = extractEntities(userInput, bestIntent)

        return ClassifiedIntent(
            type = bestIntent,
            confidence = confidence,
            entities = entities,
            originalRequest = userInput
        )
    }

    private fun extractEntities(userInput: String, intentType: IntentType): IntentEntities {
        val lowercaseInput = userInput.lowercase()

        return when (intentType) {
            IntentType.CREATE_APP -> {
                val appType = detectAppType(lowercaseInput)
                val features = extractFeatures(lowercaseInput)
                IntentEntities(appType = appType, features = features)
            }

            IntentType.MODIFY_UI -> {
                val uiElements = extractUIElements(lowercaseInput)
                val modifications = extractModifications(lowercaseInput)
                IntentEntities(uiElements = uiElements, modifications = modifications)
            }

            IntentType.ADD_FEATURE -> {
                val features = extractFeatures(lowercaseInput)
                IntentEntities(features = features)
            }

            else -> IntentEntities()
        }
    }

    private fun detectAppType(input: String): String {
        val appTypes = mapOf(
            "tracker" to listOf("tracker", "track", "monitor", "count"),
            "notes" to listOf("notes", "notebook", "memo", "diary"),
            "game" to listOf("game", "play", "puzzle", "quiz"),
            "calculator" to listOf("calculator", "calculate", "math"),
            "todo" to listOf("todo", "task", "checklist", "to-do"),
            "timer" to listOf("timer", "stopwatch", "countdown", "alarm")
        )

        return appTypes.entries.firstOrNull { (_, keywords) ->
            keywords.any { input.contains(it) }
        }?.key ?: "utility"
    }

    private fun extractFeatures(input: String): List<String> {
        val features = mutableListOf<String>()

        // Common feature patterns
        val featurePatterns = listOf(
            "with (.+?)(?:and|,|\\.|$)",
            "that (?:can |will |should )?(.+?)(?:and|,|\\.|$)",
            "include(?:s)? (.+?)(?:and|,|\\.|$)",
            "add(?:s)? (.+?)(?:and|,|\\.|$)"
        )

        featurePatterns.forEach { pattern ->
            val regex = pattern.toRegex(RegexOption.IGNORE_CASE)
            regex.findAll(input).forEach { match ->
                features.add(match.groupValues[1].trim())
            }
        }

        return features.distinct()
    }

    private fun extractUIElements(input: String): List<String> {
        val uiKeywords = listOf(
            "button", "text", "input", "field", "list", "card",
            "image", "icon", "toolbar", "navigation", "menu",
            "dialog", "popup", "screen", "layout", "container"
        )

        return uiKeywords.filter { input.contains(it) }
    }

    private fun extractModifications(input: String): Map<String, String> {
        val modifications = mutableMapOf<String, String>()

        // Extract color modifications
        val colorPattern = "(\\w+) (?:color|colour) (?:to |= )?(\\w+)".toRegex(RegexOption.IGNORE_CASE)
        colorPattern.findAll(input).forEach { match ->
            modifications["${match.groupValues[1]}_color"] = match.groupValues[2]
        }

        // Extract size modifications
        val sizePattern = "(\\w+) (?:size|width|height) (?:to |= )?(\\d+)".toRegex(RegexOption.IGNORE_CASE)
        sizePattern.findAll(input).forEach { match ->
            modifications["${match.groupValues[1]}_size"] = match.groupValues[2]
        }

        return modifications
    }

    private fun parseIntentResponse(jsonString: String, originalInput: String): ClassifiedIntent {
        data class IntentResponse(
            val intent: String,
            val confidence: Float,
            val entities: IntentEntities
        )

        val response = gson.fromJson(jsonString, IntentResponse::class.java)

        return ClassifiedIntent(
            type = IntentType.valueOf(response.intent),
            confidence = response.confidence,
            entities = response.entities,
            originalRequest = originalInput
        )
    }
}

// Extension function to extract JSON from LLM response
private fun String.extractJson(): String {
    // Find JSON content between curly braces
    val startIndex = indexOf('{')
    val endIndex = lastIndexOf('}')

    return if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
        substring(startIndex, endIndex + 1)
    } else {
        this
    }
}