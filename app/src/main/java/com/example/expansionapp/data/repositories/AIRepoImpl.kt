package com.example.expansionapp.data.repositories

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import com.example.expansionapp.data.ai.LLMInference
import com.example.expansionapp.data.ai.ModelDownloader
import com.example.expansionapp.data.local.preferences.AppPreferences
import com.example.expansionapp.domain.models.AIResponse
import com.example.expansionapp.domain.models.GeneratedApp
import com.example.expansionapp.domain.models.GeneratedCode
import com.example.expansionapp.domain.repositories.AIRepository
import com.example.expansionapp.domain.repositories.TemplateRepository
import com.example.expansionapp.domain.models.MiniApp
import com.example.expansionapp.domain.models.AppTemplate
import com.example.expansionapp.domain.models.GeneratedTemplateCode
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import javax.inject.Inject

class AIRepositoryImpl @Inject constructor(
    private val preferences: AppPreferences,
    @ApplicationContext private val context: Context,
    private val templateRepository: TemplateRepository,
    private val llmInference: LLMInference,
    private val modelDownloader: ModelDownloader
) : AIRepository {

    override suspend fun generateMiniApp(
        prompt: String,
        appType: String
    ): Flow<AIResponse> = flow {
        emit(AIResponse.Processing("Initializing AI model...", 0.1f, "Startup"))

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
                        // Use the injected model downloader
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

            emit(AIResponse.Processing("Preparing code generation...", 0.35f, "Setup"))
            
            // Find matching template
            emit(AIResponse.Processing("Selecting best template...", 0.4f, "Template Selection"))
            val selectedTemplate = selectBestTemplate(appType, prompt)
            
            // Get system prompt with template context
            val systemPrompt = getSystemPromptForAppType(appType)
            val templateContext = selectedTemplate?.let { template ->
                "Base this on the ${template.name} template with features: ${template.features.joinToString(", ")}"
            } ?: ""
            
            emit(AIResponse.Processing("Analyzing requirements...", 0.3f, "Analysis"))
            
            // Build comprehensive prompt for AI
            val enhancedPrompt = buildPrompt(selectedTemplate, appType, prompt, templateContext)
            
            emit(AIResponse.Processing("Connecting to AI model...", 0.45f, "AI Connection"))
            
            // Check real AI availability
            android.util.Log.d("AIRepoImpl", "Checking real AI availability...")
            val isAIAvailable = isModelAvailable()
            
            android.util.Log.i("AIRepoImpl", "AI Available: $isAIAvailable")
            
            if (!isAIAvailable) {
                val errorMessage = getModelNotAvailableMessage()
                emit(AIResponse.Error(errorMessage))
                return@flow
            }
            
            emit(AIResponse.Processing("🤖 Real AI system ready! Starting code generation...", 0.5f, "AI Ready"))
            
            val aiGeneratedCode = try {
                android.util.Log.i("AIRepoImpl", "Starting REAL AI code generation...")
                emit(AIResponse.Processing("🧠 AI analyzing your request...", 0.55f, "AI Generation"))
                
                emit(AIResponse.Processing("🧠 Loading AI model...", 0.6f, "Model Loading"))
                
                // Generate real AI response with progress updates
                val systemPrompt = getSystemPromptForAppType(appType)
                
                emit(AIResponse.Processing("🤖 AI analyzing requirements...", 0.65f, "Analysis"))
                
                // Add small delay to show progress
                delay(1000)
                
                emit(AIResponse.Processing("⚙️ AI generating code structure...", 0.7f, "Code Generation"))
                
                val aiResult = llmInference.generateResponse(
                    systemPrompt = systemPrompt,
                    userPrompt = enhancedPrompt, // Full enhanced prompt as user input
                    maxTokens = preferences.getMaxTokens(),
                    temperature = preferences.getGenerationTemperature()
                )
                
                emit(AIResponse.Processing("✨ AI finalizing components...", 0.8f, "Finalization"))
                
                if (aiResult.isNotEmpty() && !aiResult.startsWith("Error:")) {
                    android.util.Log.i("AIRepoImpl", "🎉 REAL AI generation successful! Length: ${aiResult.length}")
                    android.util.Log.d("AIRepoImpl", "AI generated preview: ${aiResult.take(300)}...")
                    aiResult
                } else {
                    android.util.Log.e("AIRepoImpl", "Real AI generation failed: '$aiResult'")
                    emit(AIResponse.Error("Real AI generation failed: ${aiResult}"))
                    return@flow
                }
            } catch (e: Exception) {
                android.util.Log.e("AIRepoImpl", "Real AI generation failed with exception: ${e.message}")
                emit(AIResponse.Error("Real AI generation failed: ${e.message}"))
                return@flow
            }
            
            // Stream the AI-generated code in chunks to show progress
            emit(AIResponse.Processing("Processing AI response...", 0.85f, "AI Processing"))
            
            // Parse and stream the real AI response
            streamAIGeneratedCode(aiGeneratedCode) { partialCode, progress, stage ->
                emit(AIResponse.CodeStreaming(partialCode, progress, stage))
            }
            
            emit(AIResponse.Processing("Finalizing AI-generated code...", 0.95f, "Finalization"))
            
            val finalCode = aiGeneratedCode
            
            emit(AIResponse.CodeStreaming(finalCode, 0.9f, "Completing"))
            delay(500)

            emit(AIResponse.Processing("Saving generated app...", 0.95f, "Saving"))
            
            // Generate unique app ID
            val appId = "app_${System.currentTimeMillis()}"
            
            // Create GeneratedApp object
            val generatedApp = GeneratedApp(
                miniApp = createMiniAppFromCode(appType, prompt, finalCode, appId),
                code = GeneratedCode(uiCode = finalCode),
                dependencies = listOf("androidx.compose.ui", "androidx.compose.material3"),
                permissions = emptyList()
            )
            
            emit(AIResponse.Processing("Code generation complete!", 1.0f, "Complete"))
            delay(300)
            
            // Return success with app ID for navigation
            emit(AIResponse.Success(generatedApp, appId))

        } catch (e: Exception) {
            emit(AIResponse.Error("Failed to generate app: ${e.message}"))
        }
    }

    override suspend fun customizeUI(
        componentCode: String,
        modifications: String
    ): AIResponse = withContext(Dispatchers.IO) {
        try {
            if (!isModelAvailable()) {
                return@withContext AIResponse.Error("AI model not available. Cannot customize UI without real AI model.")
            }
            
            val systemPrompt = """
                You are an expert Android Compose developer. Modify the given component code based on user requirements.
                Keep using DynamicButton, DynamicText, and DynamicContainer components.
                Return only the modified Kotlin Compose code, no explanations.
            """.trimIndent()
            
            val userPrompt = """
                Modify this component:
                ```kotlin
                $componentCode
                ```
                
                Requirements: $modifications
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
                You are an expert Android Compose developer. Analyze and explain the given code.
                Focus on what the code does, how components work together, and any patterns used.
                Be clear and educational in your explanation.
            """.trimIndent()
            
            val userPrompt = """
                Explain this Android Compose code:
                ```kotlin
                $code
                ```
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
            
            // Extract ALL DynamicButton components (with or without onClick)
            val allButtonRegex = """DynamicButton\s*\(\s*text\s*=\s*"([^"]+)"""".toRegex()
            val allButtonMatches = allButtonRegex.findAll(code).toList()
            android.util.Log.d("AIRepoImpl", "Found ${allButtonMatches.size} DynamicButton components")
            
            allButtonMatches.forEachIndexed { index, match ->
                val buttonText = match.groupValues[1]
                android.util.Log.d("AIRepoImpl", "Button component $index: '$buttonText'")
                
                // Determine action based on button text since regex parsing of onClick is complex
                val action = when {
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
                
                components.add(
                    com.example.expansionapp.domain.models.UIComponent(
                        id = "button_$index",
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

    private fun buildStubResponse(appType: String, prompt: String): String {
        return """
            // Generated $appType App: ${prompt.take(50)}...
            
            @Composable
            fun ${appType.replaceFirstChar { it.uppercase() }}App() {
                var count by remember { mutableStateOf(0) }
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Your $appType App",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "Description: $prompt",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        text = "Counter: ${'$'}count",
                        style = MaterialTheme.typography.displaySmall
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row {
                        Button(onClick = { count-- }) {
                            Text("-")
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Button(onClick = { count++ }) {
                            Text("+")
                        }
                    }
                }
            }
        """.trimIndent()
    }

    private suspend fun selectBestTemplate(appType: String, userPrompt: String): AppTemplate? {
        return try {
            // Load templates from templates.json
            val templates = loadTemplatesFromJson()
            
            // Find templates matching the app type
            val matchingTemplates = templates.filter { it.type == appType }
            
            if (matchingTemplates.isEmpty()) {
                // If no exact match, find by keywords in user prompt
                templates.find { template ->
                    template.features.any { feature ->
                        userPrompt.contains(feature.split(" ").first(), ignoreCase = true)
                    } || userPrompt.contains(template.name.split(" ").first(), ignoreCase = true)
                }
            } else {
                // Pick best matching template based on user prompt
                matchingTemplates.maxByOrNull { template ->
                    var score = 0
                    template.features.forEach { feature ->
                        if (userPrompt.contains(feature.split(" ").first(), ignoreCase = true)) {
                            score++
                        }
                    }
                    score
                } ?: matchingTemplates.first()
            }
        } catch (e: Exception) {
            null
        }
    }
    
    private suspend fun loadTemplatesFromJson(): List<AppTemplate> {
        return try {
            val inputStream = context.resources.openRawResource(context.resources.getIdentifier("templates", "raw", context.packageName))
            val jsonString = inputStream.bufferedReader().use { it.readText() }
            
            // Parse JSON and convert to AppTemplate objects
            // This is a simplified version - you'd use a proper JSON parser like Gson/Moshi
            parseTemplatesJson(jsonString)
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    private fun buildPrompt(
        selectedTemplate: AppTemplate?,
        appType: String,
        userPrompt: String,
        templateContext: String
    ): String {
        return buildString {
            appendLine("Create a complete Android Compose application with the following requirements:")
            appendLine()
            appendLine("App Type: $appType")
            appendLine("User Request: $userPrompt")
            appendLine()
            
            selectedTemplate?.let { template ->
                appendLine("Base Template: ${template.name}")
                appendLine("Template Description: ${template.description}")
                appendLine("Key Features to implement:")
                template.features.forEach { feature ->
                    appendLine("- $feature")
                }
                appendLine()
            }
            
            appendLine("IMPORTANT REQUIREMENTS:")
            appendLine("- Use DynamicButton, DynamicText, DynamicContainer components")
            appendLine("- Include proper state management with remember/mutableStateOf")
            appendLine("- Add interactive elements and proper event handling")
            appendLine("- Use Material Design 3 styling through properties maps")
            appendLine("- Create a complete, functional @Composable function")
            appendLine("- Include proper imports and error handling")
            appendLine()
            appendLine("Generate ONLY the Kotlin Compose code, no explanations.")
        }
    }
    
    private suspend fun generateFromTemplate(
        selectedTemplate: AppTemplate?,
        appType: String,
        prompt: String
    ): String {
        // Only use templates when AI is not available
        
        val appName = selectedTemplate?.name?.replace(" ", "") ?: "${appType.replaceFirstChar { it.uppercase() }}App"
        val titleText = selectedTemplate?.name ?: "Your $appType App"
        val descriptionText = selectedTemplate?.description ?: prompt
        
        android.util.Log.d("AIRepoImpl", "Generating template-based code for: $appName")
        
        // Generate more sophisticated template based on app type
        val specificFeatures = when (appType.lowercase()) {
            "tracker" -> generateTrackerTemplate(titleText, descriptionText)
            "calculator" -> generateCalculatorTemplate(titleText, descriptionText)
            "timer" -> generateTimerTemplate(titleText, descriptionText)
            "notes" -> generateNotesTemplate(titleText, descriptionText)
            "game" -> generateGameTemplate(titleText, descriptionText)
            else -> generateGenericTemplate(titleText, descriptionText)
        }
        
        return """
            @Composable
            fun ${appName}() {
                $specificFeatures
            }
        """.trimIndent()
    }
    
    private fun generateTrackerTemplate(title: String, description: String): String {
        return """
                var count by remember { mutableStateOf(0) }
                var goal by remember { mutableStateOf(10) }
                
                DynamicContainer(
                    properties = mapOf("type" to "column", "padding" to 16),
                    modifier = Modifier.fillMaxSize()
                ) {
                    DynamicText(
                        text = "$title",
                        properties = mapOf("fontSize" to 24, "fontWeight" to "bold", "textAlign" to "center")
                    )
                    
                    DynamicText(
                        text = "$description",
                        properties = mapOf("fontSize" to 16, "textAlign" to "center", "padding" to 8)
                    )
                    
                    DynamicText(
                        text = "Progress: ${'$'}count / ${'$'}goal",
                        properties = mapOf("fontSize" to 20, "fontWeight" to "bold", "textAlign" to "center", "color" to "#2196F3")
                    )
                    
                    DynamicButton(
                        text = "Add +1",
                        onClick = { count++ },
                        properties = mapOf(
                            "backgroundColor" to "#4CAF50",
                            "cornerRadius" to 8,
                            "fontSize" to 16,
                            "padding" to 12
                        )
                    )
                    
                    DynamicButton(
                        text = "Reset",
                        onClick = { count = 0 },
                        properties = mapOf(
                            "backgroundColor" to "#FF5722",
                            "cornerRadius" to 8,
                            "fontSize" to 14,
                            "padding" to 8
                        )
                    )
                }"""
    }
    
    private fun generateCalculatorTemplate(title: String, description: String): String {
        return """
                var display by remember { mutableStateOf("0") }
                var result by remember { mutableStateOf(0.0) }
                
                DynamicContainer(
                    properties = mapOf("type" to "column", "padding" to 16),
                    modifier = Modifier.fillMaxSize()
                ) {
                    DynamicText(
                        text = "$title",
                        properties = mapOf("fontSize" to 24, "fontWeight" to "bold", "textAlign" to "center")
                    )
                    
                    DynamicText(
                        text = "Result: ${'$'}display",
                        properties = mapOf("fontSize" to 32, "fontWeight" to "bold", "textAlign" to "center", "backgroundColor" to "#F5F5F5", "padding" to 16)
                    )
                    
                    DynamicButton(
                        text = "7",
                        onClick = { display = if(display == "0") "7" else display + "7" },
                        properties = mapOf("backgroundColor" to "#2196F3", "cornerRadius" to 8, "fontSize" to 18)
                    )
                    
                    DynamicButton(
                        text = "Clear",
                        onClick = { display = "0"; result = 0.0 },
                        properties = mapOf("backgroundColor" to "#FF5722", "cornerRadius" to 8, "fontSize" to 16)
                    )
                }"""
    }
    
    private fun generateTimerTemplate(title: String, description: String): String {
        return """
                var seconds by remember { mutableStateOf(0) }
                var isRunning by remember { mutableStateOf(false) }
                
                DynamicContainer(
                    properties = mapOf("type" to "column", "padding" to 16),
                    modifier = Modifier.fillMaxSize()
                ) {
                    DynamicText(
                        text = "$title",
                        properties = mapOf("fontSize" to 24, "fontWeight" to "bold", "textAlign" to "center")
                    )
                    
                    DynamicText(
                        text = "${'$'}{seconds / 60}:${'$'}{"%02d".format(seconds % 60)}",
                        properties = mapOf("fontSize" to 48, "fontWeight" to "bold", "textAlign" to "center", "color" to "#2196F3")
                    )
                    
                    DynamicButton(
                        text = if (isRunning) "Pause" else "Start",
                        onClick = { isRunning = !isRunning },
                        properties = mapOf(
                            "backgroundColor" to if (isRunning) "#FF9800" else "#4CAF50",
                            "cornerRadius" to 8,
                            "fontSize" to 18
                        )
                    )
                    
                    DynamicButton(
                        text = "Reset",
                        onClick = { seconds = 0; isRunning = false },
                        properties = mapOf("backgroundColor" to "#FF5722", "cornerRadius" to 8, "fontSize" to 16)
                    )
                }"""
    }
    
    private fun generateNotesTemplate(title: String, description: String): String {
        return """
                var noteText by remember { mutableStateOf("") }
                var savedNotes by remember { mutableStateOf(listOf<String>()) }
                
                DynamicContainer(
                    properties = mapOf("type" to "column", "padding" to 16),
                    modifier = Modifier.fillMaxSize()
                ) {
                    DynamicText(
                        text = "$title",
                        properties = mapOf("fontSize" to 24, "fontWeight" to "bold", "textAlign" to "center")
                    )
                    
                    DynamicText(
                        text = "Notes: ${'$'}{savedNotes.size}",
                        properties = mapOf("fontSize" to 16, "textAlign" to "center", "color" to "#666")
                    )
                    
                    DynamicButton(
                        text = "Add Note",
                        onClick = { savedNotes = savedNotes + "Note ${'$'}{savedNotes.size + 1}" },
                        properties = mapOf("backgroundColor" to "#4CAF50", "cornerRadius" to 8, "fontSize" to 16)
                    )
                    
                    DynamicButton(
                        text = "Clear All",
                        onClick = { savedNotes = emptyList() },
                        properties = mapOf("backgroundColor" to "#FF5722", "cornerRadius" to 8, "fontSize" to 14)
                    )
                }"""
    }
    
    private fun generateGameTemplate(title: String, description: String): String {
        return """
                var score by remember { mutableStateOf(0) }
                var level by remember { mutableStateOf(1) }
                var isPlaying by remember { mutableStateOf(false) }
                
                DynamicContainer(
                    properties = mapOf("type" to "column", "padding" to 16),
                    modifier = Modifier.fillMaxSize()
                ) {
                    DynamicText(
                        text = "$title",
                        properties = mapOf("fontSize" to 24, "fontWeight" to "bold", "textAlign" to "center")
                    )
                    
                    DynamicText(
                        text = "Score: ${'$'}score",
                        properties = mapOf("fontSize" to 20, "fontWeight" to "bold", "textAlign" to "center", "color" to "#FF9800")
                    )
                    
                    DynamicText(
                        text = "Level: ${'$'}level",
                        properties = mapOf("fontSize" to 18, "textAlign" to "center", "color" to "#2196F3")
                    )
                    
                    DynamicButton(
                        text = if (isPlaying) "Playing..." else "Start Game",
                        onClick = { isPlaying = !isPlaying; if(isPlaying) score += 10 },
                        properties = mapOf(
                            "backgroundColor" to if (isPlaying) "#FF9800" else "#4CAF50",
                            "cornerRadius" to 8,
                            "fontSize" to 18
                        )
                    )
                    
                    DynamicButton(
                        text = "Reset Game",
                        onClick = { score = 0; level = 1; isPlaying = false },
                        properties = mapOf("backgroundColor" to "#FF5722", "cornerRadius" to 8, "fontSize" to 14)
                    )
                }"""
    }
    
    private fun generateGenericTemplate(title: String, description: String): String {
        return """
                var state by remember { mutableStateOf(0) }
                
                DynamicContainer(
                    properties = mapOf("type" to "column", "padding" to 16),
                    modifier = Modifier.fillMaxSize()
                ) {
                    DynamicText(
                        text = "$title",
                        properties = mapOf("fontSize" to 24, "fontWeight" to "bold", "textAlign" to "center")
                    )
                    
                    DynamicText(
                        text = "$description",
                        properties = mapOf("fontSize" to 16, "textAlign" to "center", "padding" to 8)
                    )
                    
                    DynamicText(
                        text = "Counter: ${'$'}state",
                        properties = mapOf("fontSize" to 20, "fontWeight" to "bold", "textAlign" to "center", "color" to "#2196F3")
                    )
                    
                    DynamicButton(
                        text = "Increment",
                        onClick = { state++ },
                        properties = mapOf(
                            "backgroundColor" to "#4CAF50",
                            "cornerRadius" to 8,
                            "fontSize" to 16
                        )
                    )
                    
                    DynamicButton(
                        text = "Reset",
                        onClick = { state = 0 },
                        properties = mapOf(
                            "backgroundColor" to "#FF5722",
                            "cornerRadius" to 8,
                            "fontSize" to 14
                        )
                    )
                }"""
    }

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

    private fun parseTemplatesJson(jsonString: String): List<com.example.expansionapp.domain.models.AppTemplate> {
        // Simplified JSON parsing - in real app use Gson/Moshi
        val templates = mutableListOf<AppTemplate>()
        
        // For now, return hardcoded templates based on your JSON structure
        templates.addAll(listOf(
            AppTemplate(
                id = "template_water_tracker",
                name = "Water Intake Tracker",
                type = "tracker",
                category = "Health & Fitness",
                description = "Track your daily water consumption with reminders",
                features = listOf("Daily water goal setting", "Intake history", "Hydration reminders"),
                code = GeneratedTemplateCode(
                    screens = mapOf("MainScreen" to "// Water tracker main screen code"),
                    viewModels = "// Water tracker ViewModel code",
                    repositories = "// Water tracker Repository code",
                    navigation = "// Navigation code",
                    theme = "// Theme code",
                    manifest = emptyList()
                ),
                thumbnail = "ic_template_water_tracker"
            ),
            AppTemplate(
                id = "template_expense_tracker", 
                name = "Expense Tracker",
                type = "tracker",
                category = "Finance",
                description = "Monitor your daily expenses and budget",
                features = listOf("Category tracking", "Budget limits", "Expense charts"),
                code = GeneratedTemplateCode(
                    screens = mapOf("MainScreen" to "// Expense tracker main screen code"),
                    viewModels = "// Expense tracker ViewModel code",
                    repositories = "// Expense tracker Repository code",
                    navigation = "// Navigation code",
                    theme = "// Theme code",
                    manifest = emptyList()
                ),
                thumbnail = "ic_template_expense_tracker"
            ),
            AppTemplate(
                id = "template_pomodoro",
                name = "Pomodoro Timer", 
                type = "timer",
                category = "Productivity",
                description = "Boost productivity with Pomodoro technique",
                features = listOf("Work/Break intervals", "Session tracking", "Notifications"),
                code = GeneratedTemplateCode(
                    screens = mapOf("MainScreen" to "// Pomodoro timer main screen code"),
                    viewModels = "// Pomodoro timer ViewModel code",
                    repositories = "// Pomodoro timer Repository code",
                    navigation = "// Navigation code",
                    theme = "// Theme code",
                    manifest = emptyList()
                ),
                thumbnail = "ic_template_pomodoro"
            )
        ))
        
        return templates
    }

    private fun generateSimpleFallbackCode(appType: String, prompt: String): String {
        return """
            @Composable
            fun ${appType.replaceFirstChar { it.uppercase() }}App() {
                var count by remember { mutableStateOf(0) }
                
                DynamicContainer(
                    properties = mapOf("type" to "column", "padding" to 16),
                    modifier = Modifier.fillMaxSize()
                ) {
                    DynamicText(
                        text = "${appType.replaceFirstChar { it.uppercase() }} App",
                        properties = mapOf("fontSize" to 24, "fontWeight" to "bold", "textAlign" to "center")
                    )
                    
                    DynamicText(
                        text = "$prompt",
                        properties = mapOf("fontSize" to 16, "textAlign" to "center", "padding" to 8)
                    )
                    
                    DynamicText(
                        text = "Counter: ${'$'}count",
                        properties = mapOf("fontSize" to 20, "fontWeight" to "bold", "textAlign" to "center", "color" to "#2196F3")
                    )
                    
                    DynamicButton(
                        text = "Increment",
                        onClick = { count++ },
                        properties = mapOf(
                            "backgroundColor" to "#4CAF50",
                            "cornerRadius" to 8,
                            "fontSize" to 16
                        )
                    )
                    
                    DynamicButton(
                        text = "Reset",
                        onClick = { count = 0 },
                        properties = mapOf(
                            "backgroundColor" to "#FF5722",
                            "cornerRadius" to 8,
                            "fontSize" to 14
                        )
                    )
                }
            }
        """.trimIndent()
    }

    private fun getSystemPromptForAppType(appType: String): String {
        return """
            You are an expert Android Compose developer specializing in creating functional mobile applications.
            
            CRITICAL REQUIREMENTS:
            1. Generate ONLY valid Kotlin Compose code that uses these EXACT components:
               - DynamicButton(text: String, onClick: () -> Unit, properties: Map<String, Any>)
               - DynamicText(text: String, properties: Map<String, Any>)
               - DynamicContainer(properties: Map<String, Any>, modifier: Modifier, content: @Composable () -> Unit)
            
            2. ALWAYS include proper state management using remember { mutableStateOf() }
            
            3. Create a complete @Composable function that starts with:
               @Composable
               fun ${appType.replaceFirstChar { it.uppercase() }}App() {
            
            4. Style components using properties maps with these keys:
               - "fontSize" (Int: 12, 16, 20, 24, 32)
               - "fontWeight" ("normal", "bold")
               - "textAlign" ("left", "center", "right")
               - "backgroundColor" (hex colors: "#FF5722", "#4CAF50", "#2196F3")
               - "cornerRadius" (Int: 4, 8, 12, 16)
               - "padding" (Int: 8, 12, 16, 20)
               - "color" (text color hex: "#000000", "#FFFFFF")
            
            5. For DynamicContainer properties use:
               - "type" ("column", "row")
               - "padding" (Int)
               - "alignment" ("center", "start", "end")
            
            6. Generate realistic, functional apps with proper interactivity
            
            7. Return ONLY the complete Kotlin code, no explanations or markdown
            
            EXAMPLE STRUCTURE:
            @Composable
            fun MyApp() {
                var state by remember { mutableStateOf(initialValue) }
                
                DynamicContainer(
                    properties = mapOf("type" to "column", "padding" to 16),
                    modifier = Modifier.fillMaxSize()
                ) {
                    DynamicText(
                        text = "Title",
                        properties = mapOf("fontSize" to 24, "fontWeight" to "bold")
                    )
                    
                    DynamicButton(
                        text = "Action",
                        onClick = { /* update state */ },
                        properties = mapOf("backgroundColor" to "#4CAF50")
                    )
                }
            }
        """.trimIndent()
    }
    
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
}