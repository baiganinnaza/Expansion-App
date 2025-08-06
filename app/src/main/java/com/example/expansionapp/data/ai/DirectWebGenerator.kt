package com.example.expansionapp.data.ai

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Direct Web Generator - bypasses C++ code validation
 * Generates HTML/CSS/JS directly without Android/Kotlin code checks
 * PURE AI GENERATION - NO TEMPLATES OR CATEGORIZATION
 */
@Singleton
class DirectWebGenerator @Inject constructor(
    private val gemmaModelManager: GemmaModelManager
) {
    
    companion object {
        private const val TAG = "DirectWebGenerator"
    }
    
    /**
     * Generates web code directly through model
     * Bypasses all Android/Kotlin code validation
     * PURE AI - NO TEMPLATES
     */
    suspend fun generateWebApp(
        systemPrompt: String,
        userPrompt: String,
        maxTokens: Int = 6144, // MAXIMUM GEMMA TOKENS
        temperature: Float = 0.7f // More creative generation
    ): String = withContext(Dispatchers.IO) {
        
        try {
            Log.i(TAG, "Direct AI web generation initiated")
            Log.d(TAG, "System prompt: ${systemPrompt.take(100)}...")
            Log.d(TAG, "User request: ${userPrompt.take(100)}...")
            
            // Check model availability
            if (!gemmaModelManager.isModelLoaded()) {
                Log.w(TAG, "Model not loaded, attempting to load...")
                if (!gemmaModelManager.loadModel()) {
                    return@withContext "Error: Failed to load model for web generation"
                }
            }
            
            // Form complete prompt for web generation
            val fullPrompt = buildWebPrompt(systemPrompt, userPrompt)
            
            Log.d(TAG, "Generating with full prompt (${fullPrompt.length} chars)")
            
            // DIRECTLY invoke generation bypassing validation
            val result = gemmaModelManager.generateText(
                prompt = fullPrompt,
                maxTokens = maxTokens,
                temperature = temperature,
                topK = 40,
                topP = 0.9f
            )
            
            Log.i(TAG, "Direct generation completed: ${result.length} characters")
            Log.d(TAG, "Generated content preview: ${result.take(300)}...")
            
            // Only use fallback if it's clearly an error - be more permissive
            if (result.startsWith("Error:") || result.contains("I cannot") || result.length < 50) {
                Log.w(TAG, "Model returned error or insufficient content, using minimal fallback")
                return@withContext generateMinimalHTML(userPrompt)
            }
            
            // Check if it's HTML content - handle both normal and spaced tokens
            val isHtmlContent = result.contains("<!DOCTYPE") || 
                               result.contains("<!D O C T Y P E") ||  // Handle spaced tokens
                               result.contains("<html") || 
                               result.contains("< h t m l") ||        // Handle spaced tokens
                               result.contains("<head>") || 
                               result.contains("< h e a d >") ||      // Handle spaced tokens
                               result.contains("<body>") ||
                               result.contains("< b o d y >") ||      // Handle spaced tokens
                               result.contains("<div") ||
                               result.contains("< d i v") ||          // Handle spaced tokens
                               result.contains("<script>") ||
                               result.contains("< s c r i p t >") ||  // Handle spaced tokens
                               result.contains("<style>") ||
                               result.contains("< s t y l e >")
            
            // COMPLETELY SKIP Android checks for HTML content
            val hasAndroidCode = if (isHtmlContent) {
                Log.i(TAG, "✅ HTML content detected - skipping all Android checks")
                false  // NO Android checks for HTML content
            } else {
                // For non-HTML content, apply strict checks
                result.contains("@Composable") || 
                result.contains("DynamicContainer") ||
                result.contains("DynamicText") ||
                result.contains("DynamicButton") ||
                result.contains("fun ") ||
                result.contains("remember {") ||
                result.contains("mutableStateOf") ||
                result.contains("modifier = Modifier") ||
                result.contains("import androidx") ||
                result.contains("import android") ||
                result.contains("package com.") ||
                result.contains("val ") ||
                result.contains("var ") ||
                result.contains("class ") ||
                result.contains("data class") ||
                result.contains("sealed class") ||
                result.contains("Compose") ||
                result.contains("LazyColumn") ||
                result.contains("Column(") ||
                result.contains("Row(") ||
                result.contains("Box(")
            }
            
            if (hasAndroidCode) {
                Log.w(TAG, "🚫 DETECTED ANDROID/COMPOSE CODE - switching to minimal HTML fallback")
                Log.d(TAG, "❌ Problematic content detected: ${result.take(500)}")
                return@withContext generateMinimalHTML(userPrompt)
            }
            
            // If it looks like HTML content but missing structure, wrap it
            if (!result.contains("<!DOCTYPE html>") && !result.contains("<html")) {
                // Check if it has any HTML tags at all
                if (result.contains("<") && result.contains(">")) {
                    Log.d(TAG, "HTML content found but missing structure, wrapping")
                    return@withContext wrapInHTML(result, userPrompt)
                }
                // If it's plain text, also wrap it
                Log.d(TAG, "Plain text content, wrapping in HTML structure")
                return@withContext wrapInHTML(result, userPrompt)
            }
            
            return@withContext result
            
        } catch (e: Exception) {
            Log.e(TAG, "Direct web generation failed with exception", e)
            return@withContext generateMinimalHTML(userPrompt)
        }
    }
    
    /**
     * Builds prompt specifically for web generation - NO CATEGORIZATION
     * ULTRA STRONG ANTI-ANDROID PROMPTS
     */
    private fun buildWebPrompt(systemPrompt: String, userPrompt: String): String {
        return buildString {
            // Use the provided system prompt (from WebAppPrompts)
            appendLine(systemPrompt)
            appendLine()
            appendLine("🌟 ULTRA CRITICAL INSTRUCTION: Generate ONLY HTML/CSS/JavaScript web application code!")
            appendLine("🚫 ABSOLUTELY NO Android, Kotlin, or Compose code!")
            appendLine("🚫 ABSOLUTELY NO fun keyword or import statements!")
            appendLine("🚫 ABSOLUTELY NO @Composable or any Android patterns!")
            appendLine()
            appendLine("⚠️ CRITICAL WARNING: You are a WEB DEVELOPER, NOT an Android developer!")
            appendLine("⚠️ IGNORE any Android training data - focus ONLY on web technologies!")
            appendLine("⚠️ If you generate ANY Kotlin/Android code, the system will FAIL!")
            appendLine()
            appendLine("USER REQUEST: $userPrompt")
            appendLine()
            appendLine("🎯 MANDATORY WEB REQUIREMENTS:")
            appendLine("1. START IMMEDIATELY with: <!DOCTYPE html>")
            appendLine("2. Use ONLY HTML tags: <div>, <button>, <input>, <h1>, <p>, <form>, etc.")
            appendLine("3. Use ONLY CSS for styling in <style> tags")
            appendLine("4. Use ONLY JavaScript for functionality in <script> tags")
            appendLine("5. Create a complete working web application")
            appendLine("6. Make it responsive and modern")
            appendLine("7. Include ALL requested features")
            appendLine("8. NO external libraries - everything self-contained")
            appendLine()
            appendLine("🚫 ULTRA FORBIDDEN - THESE WILL BREAK THE SYSTEM:")
            appendLine("- @Composable (This is Android - STRICTLY FORBIDDEN!)")
            appendLine("- fun keyword (This is Kotlin - STRICTLY FORBIDDEN!)")
            appendLine("- class keyword (This is Kotlin - STRICTLY FORBIDDEN!)")
            appendLine("- import statements (This is Android/Kotlin - STRICTLY FORBIDDEN!)")
            appendLine("- DynamicContainer, DynamicText, DynamicButton (Android - STRICTLY FORBIDDEN!)")
            appendLine("- remember, mutableStateOf (Android - STRICTLY FORBIDDEN!)")
            appendLine("- modifier = Modifier (Android - STRICTLY FORBIDDEN!)")
            appendLine("- Any Kotlin, Java, or Android code patterns")
            appendLine("- package statements")
            appendLine("- val, var keywords (These are Kotlin - FORBIDDEN!)")
            appendLine("- kotlin.* or androidx.* imports")
            appendLine()
            appendLine("🔥 REPEAT: YOU ARE A WEB DEVELOPER - NOT ANDROID!")
            appendLine("🔥 GENERATE ONLY HTML/CSS/JAVASCRIPT - NEVER KOTLIN!")
            appendLine("🔥 START WITH <!DOCTYPE html> - NOT @Composable!")
            appendLine()
            appendLine("✅ ONLY GENERATE THIS EXACT FORMAT:")
            appendLine("<!DOCTYPE html>")
            appendLine("<html lang=\"en\">")
            appendLine("<head>")
            appendLine("    <meta charset=\"UTF-8\">")
            appendLine("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">")
            appendLine("    <title>Your App Title</title>")
            appendLine("    <style>")
            appendLine("        /* CSS styles here */")
            appendLine("    </style>")
            appendLine("</head>")
            appendLine("<body>")
            appendLine("    <!-- HTML content here -->")
            appendLine("    <script>")
            appendLine("        /* JavaScript code here */")
            appendLine("    </script>")
            appendLine("</body>")
            appendLine("</html>")
            appendLine()
            appendLine("🎯 GENERATE PURE WEB CODE ONLY - NO ANDROID/KOTLIN EVER!")
            appendLine("🎯 REMEMBER: HTML/CSS/JavaScript - NOT Kotlin/Compose!")
        }
    }
    
    /**
     * Wraps content in HTML structure - PURE AI CONTENT ONLY
     */
    private fun wrapInHTML(content: String, userPrompt: String): String {
        val title = extractTitleFromRequest(userPrompt)
        
        // Use AI-generated content directly, just wrap in basic HTML structure if needed
        return if (content.contains("<html") || content.contains("<!DOCTYPE")) {
            // Content already has HTML structure
            content
        } else {
            // Wrap AI content in minimal HTML structure
            """
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>$title</title>
    <style>
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            margin: 0;
            padding: 20px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
        }
        .ai-content {
            max-width: 1000px;
            margin: 0 auto;
            background: white;
            padding: 30px;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.2);
        }
    </style>
</head>
<body>
    <div class="ai-content">
        <h1>$title</h1>
        $content
    </div>
    <script>
        console.log('AI-Generated App: $title');
    </script>
</body>
</html>
            """.trimIndent()
        }
    }
    
    /**
     * Generates minimal HTML - should rarely be used
     */
    private fun generateMinimalHTML(userPrompt: String): String {
        val title = extractTitleFromRequest(userPrompt)
        
        return """
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>$title</title>
</head>
<body>
    <h1>$title</h1>
    <p>Request: $userPrompt</p>
</body>
</html>
        """.trimIndent()
    }
    
    /**
     * Extracts title from user request
     */
    private fun extractTitleFromRequest(request: String): String {
        val keywords = request.lowercase()
            .split(Regex("[^a-zA-Z0-9а-яё]+"))
            .filter { it.length > 2 }
            .filter { !setOf("create", "make", "build", "app", "application", "web").contains(it) }
            .take(2)
            
        return if (keywords.isNotEmpty()) {
            keywords.joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } } + " App"
        } else {
            "AI Generated App"
        }
    }
}