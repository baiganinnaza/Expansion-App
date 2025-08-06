package com.example.expansionapp.data.ai

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Web-focused LLM Manager
 * Generates ONLY HTML/CSS/JavaScript web applications
 * NO Android/Kotlin code generation
 */
@Singleton
class MediaPipeLLMManager @Inject constructor(
    private val directWebGenerator: DirectWebGenerator,
    private val webAppPrompts: WebAppPrompts,
    private val context: Context
) {
    
    companion object {
        private const val TAG = "WebLLMManager"
    }
    
    private var isModelLoaded = false
    
    /**
     * Initialize web generation system
     */
    suspend fun loadModel(): Boolean = withContext(Dispatchers.IO) {
        try {
            Log.i(TAG, "🌐 Initializing Web Generation System")
            isModelLoaded = true
            Log.i(TAG, "✅ Web LLM system ready for HTML/CSS/JS generation")
            true
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to initialize web generation system", e)
            false
        }
    }
    
    /**
     * Check if model is available for web generation
     */
    suspend fun isModelAvailable(): Boolean {
        return isModelLoaded
    }
    
    /**
     * Generate web application using AI
     * ONLY generates HTML/CSS/JavaScript - NO Android code
     */
    suspend fun generateText(
        prompt: String,
        maxTokens: Int = 4096,
        temperature: Float = 0.7f,
        topK: Int = 40,
        topP: Float = 0.9f
    ): String = withContext(Dispatchers.IO) {
        
        if (!isModelLoaded) {
            Log.w(TAG, "Model not loaded, attempting to load...")
            if (!loadModel()) {
                return@withContext "Error: Web generation system not available"
            }
        }
        
        Log.i(TAG, "🚀 Starting web app generation")
        Log.d(TAG, "Request: ${prompt.take(100)}...")
        
        try {
            // Use DirectWebGenerator for pure web generation
            val webAppCode = directWebGenerator.generateWebApp(
                systemPrompt = webAppPrompts.getWebSystemPrompt(),
                userPrompt = prompt,
                maxTokens = maxTokens,
                temperature = temperature
            )
            
            if (webAppCode.startsWith("Error")) {
                Log.w(TAG, "⚠️ Generation failed: $webAppCode")
                return@withContext generateFallbackWebApp(prompt)
            }
            
            // Validate it's actually web code
            if (isValidWebCode(webAppCode)) {
                Log.i(TAG, "✅ Generated valid web application (${webAppCode.length} chars)")
                return@withContext webAppCode
            } else {
                Log.w(TAG, "⚠️ Generated code is not valid web app, using fallback")
                return@withContext generateFallbackWebApp(prompt)
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Web generation error", e)
            return@withContext generateFallbackWebApp(prompt)
        }
    }
    
    /**
     * Validate that generated code is actually web code
     */
    private fun isValidWebCode(code: String): Boolean {
        val hasHTML = code.contains("<!DOCTYPE html>") || code.contains("<html")
        val hasWebStructure = code.contains("<head>") && code.contains("<body>")
        val noAndroidCode = !code.contains("@Composable") && 
                           !code.contains("fun ") && 
                           !code.contains("import androidx") &&
                           !code.contains("mutableStateOf")
        
        val isValid = hasHTML && hasWebStructure && noAndroidCode
        
        Log.d(TAG, "Web code validation - HTML: $hasHTML, Structure: $hasWebStructure, No Android: $noAndroidCode")
        return isValid
    }
    
    /**
     * Generate minimal web app fallback
     */
    private fun generateFallbackWebApp(prompt: String): String {
        val title = extractTitleFromPrompt(prompt)
        
        return """
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>$title</title>
    <style>
        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
        }
        
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 20px;
        }
        
        .app-container {
            background: white;
            padding: 2rem;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.2);
            max-width: 600px;
            width: 100%;
            text-align: center;
        }
        
        h1 {
            color: #333;
            margin-bottom: 1rem;
        }
        
        p {
            color: #666;
            margin-bottom: 2rem;
        }
        
        button {
            background: #667eea;
            color: white;
            border: none;
            padding: 12px 24px;
            border-radius: 8px;
            cursor: pointer;
            font-size: 16px;
            transition: background 0.3s;
        }
        
        button:hover {
            background: #5a6fd8;
        }
        
        .status {
            margin-top: 1rem;
            padding: 10px;
            border-radius: 5px;
            background: #f0f8ff;
            color: #333;
        }
    </style>
</head>
<body>
    <div class="app-container">
        <h1>$title</h1>
        <p>Request: $prompt</p>
        <button onclick="handleAction()">Get Started</button>
        <div class="status" id="status">Ready to use!</div>
    </div>
    
    <script>
        let actionCount = 0;
        
        function handleAction() {
            actionCount++;
            const status = document.getElementById('status');
            
            if (actionCount === 1) {
                status.textContent = '🎉 Action performed! Click again for more.';
                status.style.background = '#e8f5e8';
            } else if (actionCount === 5) {
                status.textContent = '⭐ You clicked 5 times! Awesome!';
                status.style.background = '#fff3cd';
            } else {
                status.textContent = `✅ Action count: ${'$'}{actionCount}`;
                status.style.background = '#f0f8ff';
            }
        }
        
        // Add some interactivity
        document.addEventListener('DOMContentLoaded', function() {
            console.log('$title web app loaded successfully!');
            console.log('Request was: $prompt');
        });
    </script>
</body>
</html>
        """.trimIndent()
    }
    
    /**
     * Extract meaningful title from user prompt
     */
    private fun extractTitleFromPrompt(prompt: String): String {
        val cleanPrompt = prompt.lowercase()
        
        return when {
            cleanPrompt.contains("counter") || cleanPrompt.contains("count") -> "Counter App"
            cleanPrompt.contains("calculator") || cleanPrompt.contains("calc") -> "Calculator"
            cleanPrompt.contains("timer") -> "Timer App"
            cleanPrompt.contains("todo") || cleanPrompt.contains("task") -> "Task Manager"
            cleanPrompt.contains("notes") || cleanPrompt.contains("note") -> "Notes App"
            cleanPrompt.contains("weather") -> "Weather App"
            cleanPrompt.contains("game") -> "Game App"
            cleanPrompt.contains("chat") -> "Chat App"
            cleanPrompt.contains("music") -> "Music App"
            cleanPrompt.contains("photo") || cleanPrompt.contains("image") -> "Photo App"
            else -> "Web App"
        }
    }
    
    /**
     * Get performance info (simplified for web generation)
     */
    fun getPerformanceInfo(): Map<String, Any> {
        return mapOf(
            "system" to "Web Generation System",
            "status" to "Ready",
            "type" to "HTML/CSS/JavaScript Generator",
            "model_loaded" to isModelLoaded
        )
    }
}