package com.example.expansionapp.data.ai

import com.google.gson.Gson
import com.google.gson.JsonParser
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ResponseParser @Inject constructor(
    private val gson: Gson
) {

    fun parseGeneratedApp(response: String): ParsedApp? {
        return try {
            // Try to parse as JSON first
            if (response.contains("{") && response.contains("}")) {
                val jsonStr = extractJson(response)
                gson.fromJson(jsonStr, ParsedApp::class.java)
            } else {
                // Parse from structured text
                parseFromText(response)
            }
        } catch (e: Exception) {
            null
        }
    }

    fun extractJson(text: String): String {
        val startIndex = text.indexOf('{')
        val endIndex = text.lastIndexOf('}')

        return if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
            text.substring(startIndex, endIndex + 1)
        } else {
            "{}"
        }
    }

    fun parseComponentCode(response: String): ComponentCode {
        val uiCode = extractSection(response, "UI", "LOGIC")
            ?: extractCodeBlock(response, "compose", "ui")
            ?: ""

        val logicCode = extractSection(response, "LOGIC", "DATA")
            ?: extractCodeBlock(response, "viewmodel", "logic")
            ?: ""

        val dataCode = extractSection(response, "DATA", null)
            ?: extractCodeBlock(response, "data", "model")
            ?: ""

        return ComponentCode(
            ui = uiCode.trim(),
            logic = logicCode.trim(),
            data = dataCode.trim()
        )
    }

    private fun extractSection(text: String, startMarker: String, endMarker: String?): String? {
        val startPattern = "(?i)//\\s*$startMarker|###?\\s*$startMarker".toRegex()
        val startMatch = startPattern.find(text) ?: return null

        val startIndex = startMatch.range.last + 1
        val endIndex = if (endMarker != null) {
            val endPattern = "(?i)//\\s*$endMarker|###?\\s*$endMarker".toRegex()
            endPattern.find(text, startIndex)?.range?.first ?: text.length
        } else {
            text.length
        }

        return text.substring(startIndex, endIndex)
    }

    private fun extractCodeBlock(text: String, vararg markers: String): String? {
        for (marker in markers) {
            val pattern = "```(?:kotlin)?\\s*(?://\\s*)?$marker[\\s\\S]*?\n([\\s\\S]*?)```".toRegex(
                RegexOption.IGNORE_CASE
            )
            pattern.find(text)?.let { match ->
                return match.groupValues[1]
            }
        }

        // Try generic code block
        val genericPattern = "```kotlin\\s*\n([\\s\\S]*?)```".toRegex()
        genericPattern.find(text)?.let { match ->
            return match.groupValues[1]
        }

        return null
    }

    private fun parseFromText(response: String): ParsedApp {
        val lines = response.lines()
        var name = "GeneratedApp"
        var description = ""
        val features = mutableListOf<String>()

        lines.forEach { line ->
            when {
                line.contains("name:", ignoreCase = true) -> {
                    name = line.substringAfter(":").trim().removeSurrounding("\"")
                }
                line.contains("description:", ignoreCase = true) -> {
                    description = line.substringAfter(":").trim().removeSurrounding("\"")
                }
                line.trim().startsWith("-") -> {
                    features.add(line.trim().removePrefix("-").trim())
                }
            }
        }

        val code = parseComponentCode(response)

        return ParsedApp(
            name = name,
            description = description,
            type = "mini_app",
            features = features,
            code = code
        )
    }

    fun extractDependencies(response: String): List<String> {
        val dependencies = mutableSetOf<String>()

        // Look for implementation statements
        val implPattern = "implementation\\s*\\([\"']([^\"']+)[\"']\\)".toRegex()
        implPattern.findAll(response).forEach { match ->
            dependencies.add(match.groupValues[1])
        }

        // Look for import statements to infer dependencies
        val importPattern = "import\\s+([\\w.]+)".toRegex()
        importPattern.findAll(response).forEach { match ->
            val import = match.groupValues[1]
            when {
                import.startsWith("androidx.camera") -> dependencies.add("androidx.camera:camera-core:1.3.1")
                import.startsWith("androidx.room") -> dependencies.add("androidx.room:room-runtime:2.6.1")
                import.startsWith("retrofit2") -> dependencies.add("com.squareup.retrofit2:retrofit:2.9.0")
            }
        }

        return dependencies.toList()
    }

    fun extractPermissions(response: String): List<String> {
        val permissions = mutableSetOf<String>()

        val pattern = "(?:Manifest\\.permission\\.|android\\.permission\\.)([A-Z_]+)".toRegex()
        pattern.findAll(response).forEach { match ->
            permissions.add("android.permission.${match.groupValues[1]}")
        }

        return permissions.toList()
    }

    fun isValidResponse(response: String): Boolean {
        return response.isNotBlank() &&
                (response.contains("@Composable") ||
                        response.contains("class") ||
                        response.contains("fun"))
    }

    fun parseResponse(rawResponse: String): String {
        return rawResponse
            .replace("<|assistant|>", "")
            .replace("<|user|>", "")
            .replace("<|system|>", "")
            .replace("<start_of_turn>", "")
            .replace("<end_of_turn>", "")
            .replace("model", "")
            .trim()
    }

    fun parseStructuredResponse(rawResponse: String, schema: String?): String {
        val cleaned = parseResponse(rawResponse)
        
        // If there's a schema, try to validate against it
        return if (schema != null && cleaned.contains("{") && cleaned.contains("}")) {
            try {
                val jsonStr = extractJson(cleaned)
                // Validate JSON structure
                JsonParser.parseString(jsonStr)
                jsonStr
            } catch (e: Exception) {
                cleaned
            }
        } else {
            cleaned
        }
    }

    fun parseChatResponse(rawResponse: String): String {
        return parseResponse(rawResponse)
    }
}

data class ParsedApp(
    val name: String,
    val description: String,
    val type: String,
    val features: List<String> = emptyList(),
    val code: ComponentCode,
    val dependencies: List<String> = emptyList(),
    val permissions: List<String> = emptyList()
)

data class ComponentCode(
    val ui: String,
    val logic: String = "",
    val data: String = ""
)