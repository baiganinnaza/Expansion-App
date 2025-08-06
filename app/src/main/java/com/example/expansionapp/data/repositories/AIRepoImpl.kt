package com.example.expansionapp.data.repositories

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import com.example.expansionapp.data.ai.AIWebAppGenerator
import com.example.expansionapp.data.ai.LocalWebServer
import com.example.expansionapp.data.ai.WebAppPrompts
import com.example.expansionapp.data.ai.LLMInference
import com.example.expansionapp.data.ai.ModelDownloader
import com.example.expansionapp.data.ai.MediaPipeLLMManager
import com.example.expansionapp.data.local.preferences.AppPreferences
import com.example.expansionapp.domain.models.AIResponse
import com.example.expansionapp.domain.models.GeneratedApp
import com.example.expansionapp.domain.models.GeneratedCode
import com.example.expansionapp.domain.models.WebApp
import com.example.expansionapp.domain.models.WebAppLaunchResult
import com.example.expansionapp.domain.repositories.AIRepository
import com.example.expansionapp.domain.repositories.MiniAppRepository
import com.example.expansionapp.domain.models.MiniApp
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import javax.inject.Inject

class AIRepositoryImpl @Inject constructor(
    private val preferences: AppPreferences,
    @ApplicationContext private val context: Context,
    // NEW: Web App Generation System - NO KOTLIN COMPILATION!
    private val aiWebAppGenerator: AIWebAppGenerator, // Pure web generation!
    private val localWebServer: LocalWebServer, // Local HTTP server!
    private val llmInference: LLMInference, // Core AI inference
    private val modelDownloader: ModelDownloader,
    private val miniAppRepository: MiniAppRepository,
    private val mediaPipeManager: MediaPipeLLMManager
) : AIRepository {

    override suspend fun generateMiniApp(
        prompt: String,
        appType: String
    ): Flow<AIResponse> = flow {
        emit(AIResponse.Processing("🌐 Web App Generation Starting...", 0.1f, "Startup"))

        try {
            // Check if model file exists and attempt download if needed
            emit(AIResponse.Processing("Checking AI model availability...", 0.15f, "Validation"))
            
            val modelExists = isModelFileExists()
            if (!modelExists) {
                android.util.Log.i("AIRepoImpl", "Model file not found, attempting download...")
                emit(AIResponse.Processing("AI model not found, attempting download...", 0.2f, "Download"))
                
                // Try to download the model
                try {
                    val downloadSuccess = withContext(Dispatchers.IO) {
                        modelDownloader.downloadModelIfNeeded()
                    }
                    
                    if (!downloadSuccess) {
                        emit(AIResponse.Error("Failed to download AI model. Please check your internet connection and try again."))
                        return@flow
                    }
                    
                    emit(AIResponse.Processing("AI model downloaded successfully!", 0.3f, "Download Complete"))
                } catch (e: Exception) {
                    android.util.Log.e("AIRepoImpl", "Model download failed", e)
                    emit(AIResponse.Error("Model download failed: ${e.message}"))
                    return@flow
                }
            }

            emit(AIResponse.Processing("🤖 AI analyzing your request...", 0.4f, "AI Analysis"))
            
            emit(AIResponse.Processing("🌐 NEW WEB SYSTEM: No Kotlin compilation needed!", 0.45f, "Web Ready"))
            
            // Check AI availability
            android.util.Log.d("AIRepoImpl", "Checking AI availability for web generation...")
            val isAIAvailable = isModelAvailable()
            
            android.util.Log.i("AIRepoImpl", "AI Available for Web Generation: $isAIAvailable")
            
            if (!isAIAvailable) {
                val errorMessage = getModelNotAvailableMessage()
                emit(AIResponse.Error(errorMessage))
                return@flow
            }
            
            emit(AIResponse.Processing("🌐 NEW WEB SYSTEM: Generating HTML/CSS/JS...", 0.5f, "Web Generation"))
            
            android.util.Log.i(
                "AIRepoImpl", 
                """
                🌐 NEW WEB GENERATION SYSTEM:
                ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                📝 USER REQUEST: ${prompt.take(150)}...
                🎯 GOAL: Generate web app (HTML/CSS/JS)
                🔧 METHOD: AIWebAppGenerator - No compilation needed!
                🌐 OUTPUT: Self-contained web application
                ⚡ EXECUTION: Local web server (localhost:8000)
                ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                """.trimIndent()
            )

            // Initialize serverUrl variable in broader scope
            var serverUrl: String? = null
            
            val webAppResult = try {
                emit(AIResponse.Processing("🤖 WEB AI: Analyzing request...", 0.6f, "AI Analysis"))
                
                delay(300)
                
                emit(AIResponse.Processing("🎨 WEB AI: Creating web application...", 0.7f, "Web Creation"))
                
                // NEW: Use AIWebAppGenerator for web generation
                android.util.Log.i("AIRepoImpl", "🌐 Using AIWebAppGenerator for: $prompt")
                val generationResult = aiWebAppGenerator.generateWebApp(prompt)
                
                when (generationResult) {
                    is com.example.expansionapp.data.ai.WebAppGenerationResult.Success -> {
                        android.util.Log.i("AIRepoImpl", "✅ WEB AI generated app: ${generationResult.webApp.name}")
                        
                        emit(AIResponse.Processing("✅ WEB AI: App generated successfully!", 0.8f, "Success"))
                        
                        // Start local web server
                        emit(AIResponse.Processing("🌐 Starting local web server...", 0.85f, "Server Setup"))
                        
                        try {
                            val launchResult = localWebServer.launchWebApp(generationResult.webApp)
                            when (launchResult) {
                                is WebAppLaunchResult.Success -> {
                                    serverUrl = launchResult.url
                                    android.util.Log.i("AIRepoImpl", "✅ Web server started at: ${launchResult.url}")
                                    emit(AIResponse.Processing("✅ Web server running at ${launchResult.url}", 0.88f, "Server Running"))
                                }
                                is WebAppLaunchResult.Error -> {
                                    android.util.Log.w("AIRepoImpl", "⚠️ Web server failed: ${launchResult.error}")
                                    emit(AIResponse.Processing("⚠️ Server error, app still functional", 0.88f, "Server Warning"))
                                }
                            }
                        } catch (e: Exception) {
                            android.util.Log.w("AIRepoImpl", "⚠️ Web server exception", e)
                            emit(AIResponse.Processing("⚠️ Server setup failed, app still functional", 0.88f, "Server Error"))
                        }
                        
                        // Return the generated HTML code
                        generationResult.htmlCode
                    }
                    
                    is com.example.expansionapp.data.ai.WebAppGenerationResult.Error -> {
                        android.util.Log.e("AIRepoImpl", "❌ WEB AI failed: ${generationResult.error}")
                        emit(AIResponse.Error("Web AI generation failed: ${generationResult.error}"))
                        return@flow
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("AIRepoImpl", "❌ WEB AI exception: ${e.message}")
                emit(AIResponse.Error("Web AI system error: ${e.message}"))
                return@flow
            }
            
            // Stream the web code in chunks to show progress
            emit(AIResponse.Processing("Processing web app code...", 0.85f, "Web Processing"))
            
            // Parse and stream the HTML/CSS/JS response
            streamWebAppCode(webAppResult) { partialCode, progress, stage ->
                emit(AIResponse.CodeStreaming(partialCode, progress, stage))
            }
            
            emit(AIResponse.Processing("Finalizing web application...", 0.95f, "Finalization"))
            
            val finalCode = webAppResult
            
            emit(AIResponse.CodeStreaming(finalCode, 0.9f, "Completing"))
            delay(500)

            emit(AIResponse.Processing("Saving web app...", 0.95f, "Saving"))
            
            // Generate unique app ID
            val appId = "webapp_${System.currentTimeMillis()}"
            
            // Create GeneratedApp object with web app data
            val miniApp = createMiniAppFromWebCode(appType, prompt, finalCode, appId, serverUrl)
            val generatedApp = GeneratedApp(
                miniApp = miniApp,
                code = GeneratedCode(uiCode = finalCode),
                dependencies = listOf("HTML5", "CSS3", "JavaScript"),
                permissions = listOf("INTERNET") // For local web server
            )
            
            // Save the WebApp to repository (convert to MiniApp format)
            try {
                val saveSuccess = miniAppRepository.saveMiniApp(miniApp)
                if (saveSuccess) {
                    android.util.Log.i("AIRepoImpl", "✅ WebApp saved successfully as MiniApp")
                } else {
                    android.util.Log.w("AIRepoImpl", "⚠️ Failed to save WebApp to repository")
                }
            } catch (e: Exception) {
                android.util.Log.e("AIRepoImpl", "Error saving WebApp to repository", e)
            }
            
            emit(AIResponse.Processing("Web app generation complete!", 1.0f, "Complete"))
            delay(300)
            
            // Return success with app ID for navigation
            emit(AIResponse.Success(generatedApp, appId))

        } catch (e: Exception) {
            emit(AIResponse.Error("Failed to generate web app: ${e.message}"))
        }
    }

    override suspend fun customizeUI(
        componentCode: String,
        modifications: String
    ): AIResponse = withContext(Dispatchers.IO) {
        try {
            if (!isModelAvailable()) {
                return@withContext AIResponse.Error("AI model not available. Cannot customize UI without web generator.")
            }
            
            val systemPrompt = """
                You are an expert web developer. Modify the given web application code based on user requirements.
                Use only HTML, CSS, and JavaScript - ABSOLUTELY NO Android or Kotlin code.
                Return complete HTML/CSS/JavaScript code in a single file, no explanations.
                Start with <!DOCTYPE html> and include all CSS in <style> tags and all JavaScript in <script> tags.
            """.trimIndent()
            
            val userPrompt = """
                Modify this web application:
                $componentCode
                
                Requirements: $modifications
                
                Generate complete HTML/CSS/JavaScript code starting with <!DOCTYPE html>.
                NO Android or Kotlin code - only web technologies!
            """.trimIndent()
            
            val result = llmInference.generateResponse(
                systemPrompt = systemPrompt,
                userPrompt = userPrompt,
                temperature = 0.3f // Lower temperature for code modifications
            )
            
            if (result.startsWith("Error:")) {
                AIResponse.Error("Real AI customization failed: $result")
            } else {
                AIResponse.Success(GeneratedApp(
                    miniApp = createMiniAppFromCode("custom", modifications, result, "custom_${System.currentTimeMillis()}"),
                    code = GeneratedCode(uiCode = result),
                    dependencies = listOf("androidx.compose.ui", "androidx.compose.material3"),
                    permissions = emptyList()
                ))
            }
        } catch (e: Exception) {
            AIResponse.Error("Failed to customize UI with real AI: ${e.message}")
        }
    }

    override suspend fun explainCode(code: String): AIResponse = withContext(Dispatchers.IO) {
        try {
            if (!isModelAvailable()) {
                return@withContext AIResponse.Error("AI model not available. Cannot explain code without real AI model.")
            }
            
            val systemPrompt = """
                You are an expert web developer. Analyze and explain the given web application code.
                Focus on what the HTML structure does, how CSS styles work, and how JavaScript adds functionality.
                Be clear and educational in your explanation.
            """.trimIndent()
            
            val userPrompt = """
                Explain this web application code:
                $code
            """.trimIndent()
            
            val result = llmInference.generateResponse(
                systemPrompt = systemPrompt,
                userPrompt = userPrompt,
                temperature = 0.3f
            )
            
            if (result.startsWith("Error:")) {
                AIResponse.Error("Real AI code explanation failed: $result")
            } else {
                // For code explanation, we return the explanation as a simple text response
                AIResponse.Success(GeneratedApp(
                    miniApp = createMiniAppFromCode("explanation", result, code, "explanation_${System.currentTimeMillis()}"),
                    code = GeneratedCode(uiCode = result), // The explanation as text
                    dependencies = emptyList(),
                    permissions = emptyList()
                ))
            }
        } catch (e: Exception) {
            AIResponse.Error("Failed to explain code with real AI: ${e.message}")
        }
    }

    override suspend fun isModelAvailable(): Boolean = withContext(Dispatchers.IO) {
        try {
            // Check if model file exists and is valid
            val fileExists = isModelFileExists()
            android.util.Log.d("AIRepoImpl", "Model file exists: $fileExists")
            
            // Also check if native library is loaded  
            val nativeAvailable = com.example.expansionapp.data.ai.GemmaModelManager.isNativeLibraryAvailable()
            android.util.Log.d("AIRepoImpl", "Native library available: $nativeAvailable")
            
            val available = fileExists && nativeAvailable
            android.util.Log.i("AIRepoImpl", "Real AI available: $available")
            
            available
        } catch (e: Exception) {
            android.util.Log.e("AIRepoImpl", "Error checking model availability", e)
            false
        }
    }

    private suspend fun isModelFileExists(): Boolean = withContext(Dispatchers.IO) {
        try {
            val modelPath = preferences.getModelPath() ?: ""
            val modelFile = java.io.File(modelPath)
            val exists = modelFile.exists() && modelFile.length() > 100_000_000 // At least 100MB
            
            if (!exists) {
                // Also check in default app files directory
                val appModelFile = java.io.File(context.filesDir, "models/gemma-3n-E4B-it-Q2_K.gguf")
                return@withContext appModelFile.exists() && appModelFile.length() > 100_000_000
            }
            
            exists
        } catch (e: Exception) {
            false
        }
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

    private fun createMiniAppFromCode(appType: String, prompt: String, code: String, appId: String): MiniApp {
        return try {
            android.util.Log.d("AIRepoImpl", "Creating MiniApp from code. Code length: ${code.length}")
            android.util.Log.d("AIRepoImpl", "Generated code preview: ${code.take(200)}...")
            
            // Parse the generated code to extract components
            val components = parseCodeToComponents(code)
            android.util.Log.d("AIRepoImpl", "Parsed ${components.size} components from code")
            
            MiniApp(
                id = appId,
                name = "${appType.replaceFirstChar { it.uppercase() }} App",
                description = prompt,
                type = appType,
                components = components,
                createdAt = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            android.util.Log.e("AIRepoImpl", "Error creating MiniApp from code", e)
            // Return a simple fallback app
            MiniApp(
                id = appId,
                name = "${appType.replaceFirstChar { it.uppercase() }} App",
                description = prompt,
                type = appType,
                components = createFallbackComponents(),
                createdAt = System.currentTimeMillis()
            )
        }
    }
    
    private fun parseCodeToComponents(code: String): List<com.example.expansionapp.domain.models.UIComponent> {
        val components = mutableListOf<com.example.expansionapp.domain.models.UIComponent>()
        
        try {
            android.util.Log.d("AIRepoImpl", "Parsing code to components. Code preview: ${code.take(500)}...")
            
            // Extract DynamicText components with more flexible regex
            val textRegex = """DynamicText\s*\(\s*text\s*=\s*"([^"]*(?:\$\{[^}]*\}[^"]*)*)"[^)]*\)""".toRegex(RegexOption.MULTILINE)
            val textMatches = textRegex.findAll(code).toList()
            android.util.Log.d("AIRepoImpl", "Found ${textMatches.size} DynamicText components")
            
            textMatches.forEachIndexed { index, match ->
                val textContent = match.groupValues[1]
                android.util.Log.d("AIRepoImpl", "Text component $index: '$textContent'")
                
                // Check if text contains state references
                val hasStateReference = textContent.contains("\$") || textContent.contains("count") || textContent.contains("state") || textContent.contains("tasks")
                
                val properties = mutableMapOf<String, Any>("text" to textContent)
                if (hasStateReference) {
                    properties["stateKey"] = "defaultCounter"
                }
                
                components.add(
                    com.example.expansionapp.domain.models.UIComponent(
                        id = "text_$index",
                        name = "Dynamic Text - $textContent",
                        type = com.example.expansionapp.domain.models.ComponentType.TEXT,
                        code = match.value,
                        properties = properties,
                        children = emptyList()
                    )
                )
            }
            
            // Extract DynamicButton components with multiple strategies
            
            // Strategy 1: Simple quoted text
            val simpleButtonRegex = """DynamicButton\s*\(\s*text\s*=\s*"([^"]+)"""".toRegex()
            val simpleMatches = simpleButtonRegex.findAll(code).toList()
            android.util.Log.d("AIRepoImpl", "Strategy 1: Found ${simpleMatches.size} DynamicButton components with simple text")
            
            simpleMatches.forEachIndexed { index, match ->
                val buttonText = match.groupValues[1]
                android.util.Log.d("AIRepoImpl", "Simple button component $index: '$buttonText'")
                
                val action = determineButtonAction(buttonText)
                components.add(
                    com.example.expansionapp.domain.models.UIComponent(
                        id = "button_simple_$index",
                        name = "Dynamic Button - $buttonText",
                        type = com.example.expansionapp.domain.models.ComponentType.BUTTON,
                        code = "DynamicButton(text = \"$buttonText\", action = $action)",
                        properties = mapOf("text" to buttonText, "action" to action)
                    )
                )
            }
            
            // Strategy 2: Complex expressions (if/else)
            val complexButtonRegex = """DynamicButton\s*\(\s*text\s*=\s*(if\s*\([^)]+\)[^,}]+)""".toRegex()
            val complexMatches = complexButtonRegex.findAll(code).toList()
            android.util.Log.d("AIRepoImpl", "Strategy 2: Found ${complexMatches.size} DynamicButton components with complex text")
            
            complexMatches.forEachIndexed { index, match ->
                val rawButtonText = match.groupValues[1].trim()
                android.util.Log.d("AIRepoImpl", "Complex button component $index raw text: '$rawButtonText'")
                
                // Extract readable text from if expressions like: if (isDone) "Task Done!" else "Complete Task"
                val quotes = "\"([^\"]+)\"".toRegex().findAll(rawButtonText).map { it.groupValues[1] }.toList()
                val buttonText = quotes.firstOrNull() ?: "Button"
                
                android.util.Log.d("AIRepoImpl", "Complex button component $index final text: '$buttonText'")
                
                val action = determineButtonAction(buttonText)
                components.add(
                    com.example.expansionapp.domain.models.UIComponent(
                        id = "button_complex_$index",
                        name = "Dynamic Button - $buttonText", 
                        type = com.example.expansionapp.domain.models.ComponentType.BUTTON,
                        code = match.value,
                        properties = mapOf(
                            "text" to buttonText,
                            "action" to action,
                            "stateKey" to "defaultCounter"
                        ),
                        children = emptyList()
                    )
                )
            }
            
            // Strategy 3: Fallback - any DynamicButton pattern
            if (simpleMatches.isEmpty() && complexMatches.isEmpty()) {
                val fallbackButtonRegex = """DynamicButton\s*\([^{]*\{""".toRegex()
                val fallbackMatches = fallbackButtonRegex.findAll(code).toList()
                android.util.Log.d("AIRepoImpl", "Strategy 3: Found ${fallbackMatches.size} DynamicButton components (fallback)")
                
                fallbackMatches.forEachIndexed { index, match ->
                    android.util.Log.d("AIRepoImpl", "Fallback button component $index")
                    val action = "tap"
                    components.add(
                        com.example.expansionapp.domain.models.UIComponent(
                            id = "button_fallback_$index",
                            name = "Dynamic Button",
                            type = com.example.expansionapp.domain.models.ComponentType.BUTTON,
                            code = match.value,
                            properties = mapOf(
                                "text" to "Button",
                                "action" to action,
                                "stateKey" to "defaultCounter"
                            ),
                            children = emptyList()
                        )
                    )
                }
            }
            
            // Extract DynamicContainer components
            val containerRegex = """DynamicContainer\s*\([^{]*\{""".toRegex(RegexOption.MULTILINE)
            val containerMatches = containerRegex.findAll(code).toList()
            android.util.Log.d("AIRepoImpl", "Found ${containerMatches.size} DynamicContainer components")
            
            containerMatches.forEachIndexed { index, match ->
                android.util.Log.d("AIRepoImpl", "Container component $index")
                components.add(
                    com.example.expansionapp.domain.models.UIComponent(
                        id = "container_$index",
                        name = "Dynamic Container",
                        type = com.example.expansionapp.domain.models.ComponentType.CONTAINER,
                        code = match.value,
                        properties = mapOf("type" to "column", "padding" to 16),
                        children = emptyList()
                    )
                )
            }
            
            android.util.Log.d("AIRepoImpl", "Successfully parsed components: ${components.map { "${it.type}-${it.name}" }}")
            
        } catch (e: Exception) {
            android.util.Log.e("AIRepoImpl", "Error parsing code to components", e)
        }
        
        return components
    }

    private fun createFallbackComponents(): List<com.example.expansionapp.domain.models.UIComponent> {
        android.util.Log.d("AIRepoImpl", "Creating fallback components")
        return listOf(
            com.example.expansionapp.domain.models.UIComponent(
                id = "fallback_title",
                name = "App Title",
                type = com.example.expansionapp.domain.models.ComponentType.TEXT,
                code = "DynamicText(text = \"My App\")",
                properties = mapOf(
                    "text" to "My App",
                    "fontSize" to 24,
                    "fontWeight" to "bold",
                    "textAlign" to "center"
                ),
                children = emptyList()
            ),
            com.example.expansionapp.domain.models.UIComponent(
                id = "fallback_counter",
                name = "Counter Display",
                type = com.example.expansionapp.domain.models.ComponentType.TEXT,
                code = "DynamicText(text = \"Count: \$count\")",
                properties = mapOf(
                    "text" to "Count: \$count",
                    "stateKey" to "defaultCounter",
                    "fontSize" to 20,
                    "textAlign" to "center"
                ),
                children = emptyList()
            ),
            com.example.expansionapp.domain.models.UIComponent(
                id = "fallback_increment",
                name = "Increment Button",
                type = com.example.expansionapp.domain.models.ComponentType.BUTTON,
                code = "DynamicButton(text = \"Add +1\", onClick = { count++ })",
                properties = mapOf(
                    "text" to "Add +1",
                    "action" to "increment",
                    "stateKey" to "defaultCounter",
                    "backgroundColor" to "#4CAF50"
                ),
                children = emptyList()
            ),
            com.example.expansionapp.domain.models.UIComponent(
                id = "fallback_reset",
                name = "Reset Button",
                type = com.example.expansionapp.domain.models.ComponentType.BUTTON,
                code = "DynamicButton(text = \"Reset\", onClick = { count = 0 })",
                properties = mapOf(
                    "text" to "Reset",
                    "action" to "reset",
                    "stateKey" to "defaultCounter",
                    "backgroundColor" to "#FF5722"
                ),
                children = emptyList()
            ),
            com.example.expansionapp.domain.models.UIComponent(
                id = "fallback_container",
                name = "Main Container",
                type = com.example.expansionapp.domain.models.ComponentType.CONTAINER,
                code = "DynamicContainer(properties = mapOf(\"type\" to \"column\"))",
                properties = mapOf("type" to "column", "padding" to 16),
                children = emptyList()
            )
        )
    }

    // ❌ УДАЛЕНО: buildStubResponse - НЕТ ШАБЛОНОВ!

    // ❌ УДАЛЕНО: selectBestTemplate - НЕТ ШАБЛОНОВ!
    
    // ❌ УДАЛЕНО: loadTemplatesFromJson - НЕТ ШАБЛОНОВ!
    
    // ❌ УДАЛЕНО: buildPrompt - НЕТ ШАБЛОНОВ!
    
    // ❌ УДАЛЕНО: generateFromTemplate - НЕТ ШАБЛОНОВ!
    
    // ❌ УДАЛЕНО: generateTrackerTemplate - НЕТ ШАБЛОНОВ!
    
    // ❌ УДАЛЕНО: generateCalculatorTemplate - НЕТ ШАБЛОНОВ!
    
    // ❌ УДАЛЕНО: ВСЕ ШАБЛОННЫЕ МЕТОДЫ generateTimerTemplate, generateNotesTemplate, generateGameTemplate, generateGenericTemplate - НЕТ ШАБЛОНОВ!

    private suspend fun streamAIGeneratedCode(
        aiCode: String,
        onProgress: suspend (partialCode: String, progress: Float, stage: String) -> Unit
    ) {
        android.util.Log.d("AIRepoImpl", "Starting code streaming animation. Code length: ${aiCode.length}")
        
        // Split the AI response into logical chunks for streaming
        val lines = aiCode.lines()
        val totalLines = lines.size
        
        var currentCode = ""
        var currentStage = "Analyzing Generated Code"
        
        // Start with slower, more realistic timing
        onProgress("", 0.75f, "Processing AI Response...")
        delay(500)
        
        onProgress("", 0.78f, "Validating Code Structure...")
        delay(300)
        
        lines.forEachIndexed { index, line ->
            currentCode += line + "\n"
            val progress = 0.8f + (index.toFloat() / totalLines.toFloat()) * 0.15f
            
            // Update stage based on content with more realistic descriptions
            when {
                line.contains("@Composable") -> {
                    currentStage = "Creating Composable Function"
                    delay(200) // Longer delay for important parts
                }
                line.contains("remember") -> {
                    currentStage = "Setting up State Management"
                    delay(150)
                }
                line.contains("DynamicContainer") -> {
                    currentStage = "Building Layout Structure"
                    delay(180)
                }
                line.contains("DynamicText") -> {
                    currentStage = "Adding Text Components"
                    delay(120)
                }
                line.contains("DynamicButton") -> {
                    currentStage = "Implementing Interactive Elements"
                    delay(160)
                }
                line.contains("onClick") -> {
                    currentStage = "Configuring Event Handlers"
                    delay(140)
                }
                line.contains("properties") -> {
                    currentStage = "Applying Component Styling"
                    delay(100)
                }
                line.contains("}") && index > totalLines * 0.8 -> {
                    currentStage = "Finalizing Code Generation"
                    delay(200)
                }
                else -> delay(80) // Default delay between lines
            }
            
            onProgress(currentCode, progress, currentStage)
        }
        
        // Final steps with longer delays
        onProgress(currentCode, 0.95f, "Optimizing Generated Code...")
        delay(400)
        
        onProgress(currentCode, 0.98f, "Validating Component Structure...")
        delay(300)
        
        android.util.Log.d("AIRepoImpl", "Code streaming animation completed")
    }

    // ❌ УДАЛЕНО: parseTemplatesJson - НЕТ ШАБЛОНОВ!

    // ❌ УДАЛЕНО: generateSimpleFallbackCode - НЕТ ШАБЛОНОВ!

    // ❌ УДАЛЕНО: getSystemPromptForAppType - НЕТ ШАБЛОНОВ!
    
    private suspend fun getModelNotAvailableMessage(): String = withContext(Dispatchers.IO) {
        val nativeAvailable = com.example.expansionapp.data.ai.GemmaModelManager.isNativeLibraryAvailable()
        val modelExists = isModelFileExists()
        val modelPath = preferences.getModelPath() ?: "Not set"
        
        return@withContext """
            🤖 AI model not available!
            
            Diagnosis:
            • Native library (llama_wrapper.so): ${if (nativeAvailable) "✅ Available" else "❌ Missing"}
            • Model file: ${if (modelExists) "✅ Found" else "❌ Missing"}
            • Model path: $modelPath
            
            ${if (!nativeAvailable) """
            ⚠️ Native library missing:
            - Check if C++ code is compiled
            - Verify CMake configuration
            - Ensure app/src/main/cpp files exist
            """ else ""}
            
            ${if (!modelExists) """
            ⚠️ Model file missing:
            - File should be ~1.5GB in size
            - Will attempt auto-download on retry
            - Or place manually in models/ directory
            """ else ""}
            
            Check Android logs for detailed error messages.
        """.trimIndent()
    }
    
    private fun determineButtonAction(buttonText: String): String {
        return when {
            buttonText.contains("Reset", ignoreCase = true) || buttonText.contains("Clear", ignoreCase = true) -> "reset"
            buttonText.contains("Add", ignoreCase = true) || buttonText.contains("Increment", ignoreCase = true) || buttonText.contains("+") -> "increment"
            buttonText.contains("Subtract", ignoreCase = true) || buttonText.contains("Decrement", ignoreCase = true) || buttonText.contains("-") -> "decrement"
            buttonText.contains("Start", ignoreCase = true) || buttonText.contains("Play", ignoreCase = true) -> "start"
            buttonText.contains("Pause", ignoreCase = true) || buttonText.contains("Stop", ignoreCase = true) -> "pause"
            buttonText.contains("Complete", ignoreCase = true) || buttonText.contains("Done", ignoreCase = true) -> "toggle"
            buttonText.contains("Click", ignoreCase = true) -> "increment"  // Default click action
            buttonText.matches(Regex("[0-9]+")) -> "number_input"  // Number buttons
            buttonText.matches(Regex("[+\\-*/=]")) -> "operator"  // Math operators
            else -> "default"
        }
    }
    
    /**
     * Validate and clean generated AI code
     */
    private fun validateAndCleanGeneratedCode(rawCode: String, appType: String): String {
        try {
            android.util.Log.d("AIRepoImpl", "Validating generated code...")
            android.util.Log.d("AIRepoImpl", "Raw code preview: ${rawCode.take(500)}...")
            
            // First try to extract @Composable function with improved regex
            val composableRegex = """@Composable\s+fun\s+\w+App\(\)\s*\{.*?\n\}""".toRegex(RegexOption.DOT_MATCHES_ALL)
            val match = composableRegex.find(rawCode)
            
            if (match != null) {
                val cleanCode = match.value
                android.util.Log.d("AIRepoImpl", "Found @Composable function: ${cleanCode.take(200)}...")
                
                // Verify it contains required Dynamic components
                if (cleanCode.contains("DynamicContainer") && 
                    (cleanCode.contains("DynamicText") || cleanCode.contains("DynamicButton"))) {
                    android.util.Log.i("AIRepoImpl", "✅ Valid code extracted successfully")
                    return cleanCode
                }
            }
            
            // Fallback: Look for any valid @Composable structure
            if (rawCode.contains("@Composable") && rawCode.contains("fun") && 
                (rawCode.contains("DynamicText") || rawCode.contains("DynamicButton"))) {
                
                // Try to clean up the code by finding function boundaries
                val startIndex = rawCode.indexOf("@Composable")
                if (startIndex != -1) {
                    val functionStart = rawCode.indexOf("fun", startIndex)
                    if (functionStart != -1) {
                        val braceStart = rawCode.indexOf("{", functionStart)
                        if (braceStart != -1) {
                            // Find matching closing brace
                            var braceCount = 0
                            var endIndex = braceStart
                            for (i in braceStart until rawCode.length) {
                                when (rawCode[i]) {
                                    '{' -> braceCount++
                                    '}' -> {
                                        braceCount--
                                        if (braceCount == 0) {
                                            endIndex = i
                                            break
                                        }
                                    }
                                }
                            }
                            
                            if (braceCount == 0) {
                                val extractedCode = rawCode.substring(startIndex, endIndex + 1)
                                android.util.Log.d("AIRepoImpl", "Extracted by fallback: ${extractedCode.take(200)}...")
                                return extractedCode
                            }
                        }
                    }
                }
            }
            
            android.util.Log.w("AIRepoImpl", "Could not extract valid Composable function")
            return ""
            
        } catch (e: Exception) {
            android.util.Log.e("AIRepoImpl", "Error validating generated code", e)
            return ""
        }
    }
    
    /**
     * ❌ REMOVED: Old Android code generation
     * Replaced with web app generation system
     */
    private suspend fun generateWithUniversalAI(userPrompt: String): String {
        android.util.Log.e("AIRepoImpl", "❌ Old Android generation called - migrated to web apps!")
        throw Exception("Old Android generation disabled - use web app generation!")
    }
    
    /**
     * Streams web app code to show generation progress
     */
    private suspend fun streamWebAppCode(
        htmlCode: String,
        onChunk: suspend (partialCode: String, progress: Float, stage: String) -> Unit
    ) {
        val chunks = htmlCode.chunked(200) // Split HTML into chunks
        var accumulatedCode = ""
        
        chunks.forEachIndexed { index, chunk ->
            accumulatedCode += chunk
            val progress = 0.85f + (index.toFloat() / chunks.size) * 0.05f
            val stage = when {
                accumulatedCode.contains("<head>") -> "HTML Head"
                accumulatedCode.contains("<style>") -> "CSS Styling"
                accumulatedCode.contains("<script>") -> "JavaScript Logic"
                accumulatedCode.contains("</html>") -> "Complete"
                else -> "HTML Structure"
            }
            
            onChunk(accumulatedCode, progress, stage)
            delay(50) // Small delay for streaming effect
        }
    }
    
    /**
     * Creates MiniApp from web code for compatibility
     */
    private fun createMiniAppFromWebCode(
        appType: String,
        prompt: String,
        htmlCode: String,
        appId: String,
        serverUrl: String? = null
    ): MiniApp {
        // Extract app name from HTML title or use default
        val appName = extractTitleFromHtml(htmlCode) ?: generateAppNameFromPrompt(prompt)
        
        // Create a single web component that contains the entire HTML
        val webComponent = com.example.expansionapp.domain.models.UIComponent(
            id = "web_container",
            name = "Web Application Container",
            type = com.example.expansionapp.domain.models.ComponentType.CONTAINER,
            code = htmlCode,
            properties = mapOf(
                "type" to "web_app",
                "contentType" to "text/html",
                "serverUrl" to (serverUrl ?: "http://localhost:8000/${appId}_generated_app.html")
            ),
            children = emptyList()
        )
        
        return MiniApp(
            id = appId,
            name = appName,
            description = "AI generated web app: $prompt",
            type = "web_app",
            components = listOf(webComponent),
            metadata = com.example.expansionapp.domain.models.AppMetadata(
                version = "1.0",
                author = "AI Web Generator",
                tags = listOf("ai_generated", "web_app", "html5"),
                category = "Web Application",
                isPublished = false
            )
        )
    }
    
    /**
     * Extracts title from HTML code
     */
    private fun extractTitleFromHtml(htmlCode: String): String? {
        val titleRegex = "<title>([^<]*)</title>".toRegex(RegexOption.IGNORE_CASE)
        val match = titleRegex.find(htmlCode)
        return match?.groupValues?.get(1)?.trim()
    }
    
    /**
     * Generates app name from user prompt
     */
    private fun generateAppNameFromPrompt(prompt: String): String {
        val keywords = prompt.lowercase()
            .split(Regex("[^a-zA-Z0-9а-яё]+"))
            .filter { it.length > 2 }
            .filter { !setOf("create", "make", "build", "app", "application", "web", "for", "to", "a", "an", "the").contains(it) }
            .take(3)
            
        return if (keywords.isNotEmpty()) {
            keywords.joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } } + " Web App"
        } else {
            "AI Generated Web App"
        }
    }
    
    /**
     * ❌ REMOVED: Template-based generation
     * All template functions have been eliminated for pure AI generation
     */
    private fun generateCreativeApp(userPrompt: String): String {
        android.util.Log.e("AIRepoImpl", "❌ Template fallback called - this should never happen!")
        throw Exception("Template fallback disabled - pure AI only!")
    }
}
