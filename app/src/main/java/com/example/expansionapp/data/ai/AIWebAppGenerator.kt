package com.example.expansionapp.data.ai

import android.util.Log
import com.example.expansionapp.domain.models.WebApp
import com.example.expansionapp.domain.models.WebAppMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * AI web application generator (HTML/CSS/JavaScript)
 * Replaces complex Kotlin compilation with simple web generation
 * Complete creative freedom without templates
 */
@Singleton
class AIWebAppGenerator @Inject constructor(
    private val llmInference: LLMInference,
    private val webPrompts: WebAppPrompts,
    private val directWebGenerator: DirectWebGenerator
) {
    
    companion object {
        private const val TAG = "AIWebAppGenerator"
        private const val MAX_GENERATION_ATTEMPTS = 3
        private const val DEFAULT_PORT = 8000
    }
    
    /**
     * Generates complete web application using only AI
     * NO templates, NO limitations - only pure creativity
     */
    suspend fun generateWebApp(
        userRequest: String,
        previousAttempts: List<String> = emptyList()
    ): WebAppGenerationResult = withContext(Dispatchers.Default) {
        
        Log.i(TAG, "Starting AI web app generation for: $userRequest")
        
        try {
            // 1. Generate HTML/CSS/JS code through AI
            val webAppCode = generateWebAppCode(userRequest, previousAttempts)
            if (webAppCode.isError()) {
                return@withContext WebAppGenerationResult.Error("Failed to generate web code: ${webAppCode.errorMessage}")
            }
            
            val htmlCode = webAppCode.htmlCode!!
            Log.d(TAG, "AI generated web app (${htmlCode.length} chars)")
            
            // 2. Generate Python server script
            val serverScript = generateServerScript(htmlCode)
            
            // 3. Create WebApp object
            val webApp = createWebApp(userRequest, htmlCode, serverScript)
            
            Log.i(TAG, "Successfully generated AI web app: ${webApp.name}")
            
            WebAppGenerationResult.Success(
                webApp = webApp,
                htmlCode = htmlCode,
                serverScript = serverScript,
                port = DEFAULT_PORT
            )
            
        } catch (e: Exception) {
            Log.e(TAG, "AI web generation failed", e)
            WebAppGenerationResult.Error("Web generation error: ${e.message}")
        }
    }
    
    /**
     * Генерирует HTML/CSS/JS код используя LLM
     */
    private suspend fun generateWebAppCode(
        userRequest: String,
        previousAttempts: List<String>
    ): WebCodeGenerationResult {
        
        var attempts = 0
        var lastError: String? = null
        
        while (attempts < MAX_GENERATION_ATTEMPTS) {
            attempts++
            
            try {
                Log.d(TAG, "🤖 AI web generation attempt $attempts/$MAX_GENERATION_ATTEMPTS")
                
                // Строим промпт для веб-генерации
                val prompt = webPrompts.buildWebAppPrompt(
                    userRequest = userRequest,
                    previousAttempts = previousAttempts,
                    additionalContext = if (lastError != null) "Previous error: $lastError" else null
                )
                
                // Генерируем веб-код через DirectWebGenerator (обходит все валидации)
                val generatedCode = directWebGenerator.generateWebApp(
                    systemPrompt = webPrompts.getWebSystemPrompt(),
                    userPrompt = prompt,
                    maxTokens = 6144, // МАКСИМАЛЬНО ОТКРЫВАЕМ GEMMA ДЛЯ ПОЛНОЦЕННЫХ ПРИЛОЖЕНИЙ
                    temperature = 0.7f // Более творческая генерация для избежания Android шаблонов
                )
                
                if (generatedCode.startsWith("Error")) {
                    lastError = generatedCode
                    Log.w(TAG, "⚠️ LLM web generation error: $generatedCode")
                    continue
                }
                
                // Relaxed validation - trusting DirectWebGenerator output
                Log.i(TAG, "Generated code preview: ${generatedCode.take(200)}...")
                
                // Validate generated web code with relaxed criteria
                val validation = webPrompts.validateWebCode(generatedCode)
                Log.i(TAG, "Validation score: ${validation.score}, Issues: ${validation.issues}")
                
                // Accept code even with low score if it contains HTML structure
                if (!validation.isValid && !generatedCode.contains("<!DOCTYPE html>") && !generatedCode.contains("<html")) {
                    lastError = "No HTML content found: ${validation.issues.joinToString(", ")}"
                    Log.w(TAG, "No HTML content detected: $lastError")
                    continue
                }
                
                Log.i(TAG, "Web code generation successful (validation score: ${validation.score})")
                return WebCodeGenerationResult.Success(generatedCode)
                
            } catch (e: Exception) {
                lastError = e.message ?: "Unknown error"
                Log.w(TAG, "Web generation attempt $attempts failed: $lastError")
            }
        }
        
        return WebCodeGenerationResult.Error(lastError ?: "Max attempts exceeded")
    }
    
    /**
     * Генерирует Python скрипт для локального сервера
     */
    private fun generateServerScript(htmlCode: String): String {
        // Escape HTML code for Python string
        val escapedHtmlCode = htmlCode
            .replace("\\", "\\\\")
            .replace("'''", "\\'\\'\\'")
            .replace("\"\"\"", "\\\"\\\"\\\"")
        
        return buildString {
            appendLine("#!/usr/bin/env python3")
            appendLine("# -*- coding: utf-8 -*-")
            appendLine("import os")
            appendLine("import http.server")
            appendLine("import socketserver")
            appendLine("import webbrowser")
            appendLine("import threading")
            appendLine("import time")
            appendLine()
            appendLine("# AI Generated Web App Server")
            appendLine("PORT = $DEFAULT_PORT")
            appendLine("HTML_FILE = \"generated_app.html\"")
            appendLine()
            appendLine("# Generated HTML content")
            appendLine("HTML_CONTENT = '''$escapedHtmlCode'''")
            appendLine()
            appendLine("def save_html():")
            appendLine("    # Save the generated HTML to file")
            appendLine("    try:")
            appendLine("        with open(HTML_FILE, 'w', encoding='utf-8') as f:")
            appendLine("            f.write(HTML_CONTENT)")
            appendLine("        print(f\"✅ HTML saved to {HTML_FILE}\")")
            appendLine("        return True")
            appendLine("    except Exception as e:")
            appendLine("        print(f\"❌ Error saving HTML: {e}\")")
            appendLine("        return False")
            appendLine()
            appendLine("def start_server():")
            appendLine("    # Start local HTTP server")
            appendLine("    try:")
            appendLine("        os.chdir(os.path.dirname(os.path.abspath(__file__)))")
            appendLine("        ")
            appendLine("        class CustomHandler(http.server.SimpleHTTPRequestHandler):")
            appendLine("            def log_message(self, format, *args):")
            appendLine("                pass  # Suppress server logs")
            appendLine("        ")
            appendLine("        with socketserver.TCPServer((\"\", PORT), CustomHandler) as httpd:")
            appendLine("            print(f\"🌐 Server running at http://localhost:{PORT}/\")")
            appendLine("            print(f\"📱 Open http://localhost:{PORT}/{HTML_FILE} in browser\")")
            appendLine("            print(\"⚠️ Press Ctrl+C to stop server\")")
            appendLine("            ")
            appendLine("            # Auto-open browser after 1 second")
            appendLine("            def open_browser():")
            appendLine("                time.sleep(1)")
            appendLine("                try:")
            appendLine("                    webbrowser.open(f\"http://localhost:{PORT}/{HTML_FILE}\")")
            appendLine("                except:")
            appendLine("                    pass")
            appendLine("            ")
            appendLine("            threading.Thread(target=open_browser, daemon=True).start()")
            appendLine("            httpd.serve_forever()")
            appendLine("            ")
            appendLine("    except KeyboardInterrupt:")
            appendLine("        print(\"\\n🛑 Server stopped\")")
            appendLine("    except Exception as e:")
            appendLine("        print(f\"❌ Server error: {e}\")")
            appendLine()
            appendLine("if __name__ == \"__main__\":")
            appendLine("    print(\"🚀 AI Web App Generator\")")
            appendLine("    print(\"=\" * 40)")
            appendLine("    ")
            appendLine("    if save_html():")
            appendLine("        start_server()")
            appendLine("    else:")
            appendLine("        print(\"❌ Failed to start server\")")
        }
    }
    
    /**
     * Создает WebApp объект
     */
    private fun createWebApp(
        userRequest: String,
        htmlCode: String,
        serverScript: String
    ): WebApp {
        
        val appName = generateWebAppName(userRequest)
        
        return WebApp(
            id = "web_${System.currentTimeMillis()}",
            name = appName,
            description = "AI generated web app: $userRequest",
            htmlCode = htmlCode,
            serverScript = serverScript,
            port = DEFAULT_PORT,
            metadata = WebAppMetadata(
                version = "1.0",
                author = "AI Web Generator",
                tags = extractWebTags(userRequest),
                category = "AI Generated Web App",
                technologies = listOf("HTML5", "CSS3", "JavaScript"),
                isPublished = false
            )
        )
    }
    
    /**
     * Генерирует название веб-приложения
     */
    private fun generateWebAppName(userRequest: String): String {
        val keywords = extractKeywords(userRequest)
        return if (keywords.isNotEmpty()) {
            keywords.joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } } + " Web App"
        } else {
            "AI Generated Web App"
        }
    }
    
    /**
     * Извлекает ключевые слова из запроса
     */
    private fun extractKeywords(request: String): List<String> {
        val stopWords = setOf(
            "create", "make", "build", "app", "application", "web", "website", 
            "for", "to", "a", "an", "the", "with", "that", "can", "will", 
            "would", "should", "help", "me", "my", "i", "want", "need"
        )
        
        return request.lowercase()
            .split(Regex("[^a-zA-Z0-9а-яё]+"))
            .filter { it.length > 2 && !stopWords.contains(it) }
            .take(3)
    }
    
    /**
     * Извлекает теги для веб-приложения
     */
    private fun extractWebTags(request: String): List<String> {
        val baseTags = mutableListOf("ai_generated", "web_app", "html5")
        
        val keywords = extractKeywords(request)
        baseTags.addAll(keywords.take(2))
        
        return baseTags.distinct()
    }
    
    /**
     * Улучшает веб-приложение на основе обратной связи
     */
    suspend fun improveWebApp(
        webApp: WebApp,
        feedback: String
    ): WebAppGenerationResult {
        
        Log.i(TAG, "🔄 Improving web app based on feedback: $feedback")
        
        val improvementPrompt = """
        Improve the existing web application based on user feedback.
        
        Current app: ${webApp.name}
        User feedback: $feedback
        
        Current HTML/CSS/JS code:
        ${webApp.htmlCode}
        
        Generate improved version that addresses the feedback.
        Keep the same structure but enhance functionality and design.
        """.trimIndent()
        
        return generateWebApp(
            userRequest = improvementPrompt,
            previousAttempts = listOf(webApp.htmlCode)
        )
    }
}

/**
 * Результат генерации веб-кода
 */
sealed class WebCodeGenerationResult {
    data class Success(override val htmlCode: String) : WebCodeGenerationResult()
    data class Error(val error: String) : WebCodeGenerationResult()
    
    open val htmlCode: String? get() = null
    
    fun isError(): Boolean = this is Error
    val errorMessage: String? get() = if (this is Error) error else null
}

/**
 * Результат генерации веб-приложения
 */
sealed class WebAppGenerationResult {
    data class Success(
        val webApp: WebApp,
        val htmlCode: String,
        val serverScript: String,
        val port: Int
    ) : WebAppGenerationResult() 
    
    data class Error(val error: String) : WebAppGenerationResult()
}