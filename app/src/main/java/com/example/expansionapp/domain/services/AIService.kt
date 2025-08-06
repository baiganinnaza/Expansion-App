package com.example.expansionapp.domain.services

import android.util.Log
import com.example.expansionapp.data.ai.AIWebAppGenerator
import com.example.expansionapp.data.ai.LocalWebServer
import com.example.expansionapp.data.ai.WebAppGenerationResult
import com.example.expansionapp.domain.models.WebAppLaunchResult
import com.example.expansionapp.domain.models.MiniApp
import com.example.expansionapp.domain.models.UIComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Service for managing AI web application generation
 * Integrates web generation system with UI layer
 */
@Singleton
class AIService @Inject constructor(
    private val aiWebAppGenerator: AIWebAppGenerator,
    private val localWebServer: LocalWebServer
) {
    
    companion object {
        private const val TAG = "AIService"
    }
    
    // Generation state
    private val _generationState = MutableStateFlow<GenerationState>(GenerationState.Idle)
    val generationState: StateFlow<GenerationState> = _generationState.asStateFlow()
    
    // Last generated app
    private val _currentApp = MutableStateFlow<MiniApp?>(null)
    val currentApp: StateFlow<MiniApp?> = _currentApp.asStateFlow()
    
    // Generation history for improvements
    private val generationHistory = mutableListOf<GenerationAttempt>()
    
    /**
     * Generates web application based on user request
     * FULLY AI-driven approach, no templates
     */
    suspend fun generateApp(userRequest: String): GenerationResult {
        Log.i(TAG, "Starting AI web app generation: $userRequest")
        
        _generationState.value = GenerationState.Analyzing
        
        try {
            _generationState.value = GenerationState.Generating
            
            // Generate web application through AI
            val previousAttempts = generationHistory
                .filter { it.userRequest == userRequest }
                .map { it.generatedCode }
            
            val result = aiWebAppGenerator.generateWebApp(userRequest, previousAttempts)
            
            when (result) {
                is WebAppGenerationResult.Success -> {
                    Log.i(TAG, "AI web generation successful: ${result.webApp.name}")
                    
                    // Launch web server
                    _generationState.value = GenerationState.Launching
                    val launchResult = localWebServer.launchWebApp(result.webApp)
                    
                    when (launchResult) {
                        is WebAppLaunchResult.Success -> {
                            // Convert WebApp to MiniApp for UI compatibility
                            val miniApp = convertWebAppToMiniApp(result.webApp, launchResult.url)
                            
                            // Save result
                            _currentApp.value = miniApp
                            _generationState.value = GenerationState.Success(miniApp)
                            
                            // Record in history
                            generationHistory.add(
                                GenerationAttempt(
                                    userRequest = userRequest,
                                    generatedCode = result.htmlCode,
                                    success = true,
                                    timestamp = System.currentTimeMillis()
                                )
                            )
                            
                            return GenerationResult.Success(miniApp, launchResult.url)
                        }
                        
                        is WebAppLaunchResult.Error -> {
                            Log.e(TAG, "Web server launch failed: ${launchResult.error}")
                            _generationState.value = GenerationState.Error(launchResult.error)
                            return GenerationResult.Error("Server launch failed: ${launchResult.error}")
                        }
                    }
                }
                
                is WebAppGenerationResult.Error -> {
                    Log.e(TAG, "AI web generation failed: ${result.error}")
                    _generationState.value = GenerationState.Error(result.error)
                    
                    // Record failed attempt
                    generationHistory.add(
                        GenerationAttempt(
                            userRequest = userRequest,
                            generatedCode = "",
                            success = false,
                            error = result.error,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                    
                    return GenerationResult.Error(result.error)
                }
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Generation service error", e)
            _generationState.value = GenerationState.Error(e.message ?: "Unknown error")
            return GenerationResult.Error("Service error: ${e.message}")
        }
        
        // This should never be reached due to when exhaustiveness, but required for compilation
        return GenerationResult.Error("Unknown error in generation process")
    }
    
    /**
     * Improves current web application based on feedback
     */
    suspend fun improveCurrentApp(feedback: String): GenerationResult {
        val currentApp = _currentApp.value
        if (currentApp == null) {
            return GenerationResult.Error("No current app to improve")
        }
        
        Log.i(TAG, "Improving web app: ${currentApp.name}")
        _generationState.value = GenerationState.Improving
        
        // Find the web app URL from components
        val webComponent = currentApp.components.firstOrNull { it.properties["type"] == "web_app" }
        val webAppData = webComponent?.properties?.get("webApp")
        
        if (webAppData == null) {
            return GenerationResult.Error("No web app data found")
        }
        
        // Generate improvement request
        val improvementRequest = "Improve the existing web application based on user feedback: $feedback"
        return generateApp(improvementRequest)
    }
    
    /**
     * Converts WebApp to MiniApp for UI compatibility
     */
    private fun convertWebAppToMiniApp(webApp: com.example.expansionapp.domain.models.WebApp, serverUrl: String): MiniApp {
        val webComponent = UIComponent(
            id = "web_${System.currentTimeMillis()}",
            name = webApp.name,
            type = com.example.expansionapp.domain.models.ComponentType.CUSTOM,
            code = webApp.htmlCode,
            properties = mapOf<String, Any>(
                "serverUrl" to serverUrl,
                "webApp" to webApp,
                "htmlCode" to webApp.htmlCode,
                "type" to "web_app"
            )
        )
        
        return MiniApp(
            id = webApp.id,
            name = webApp.name,
            description = webApp.description,
            type = "web_app",
            components = listOf(webComponent),
            createdAt = System.currentTimeMillis()
        )
    }
    
    /**
     * Resets service state
     */
    fun reset() {
        Log.d(TAG, "Resetting AI service state")
        _generationState.value = GenerationState.Idle
        _currentApp.value = null
    }
    
    /**
     * Gets generation statistics
     */
    fun getGenerationStats(): GenerationStats {
        val total = generationHistory.size
        val successful = generationHistory.count { it.success }
        val failed = total - successful
        
        val domainStats = generationHistory
            .groupBy { extractDomain(it.userRequest) }
            .mapValues { it.value.size }
        
        return GenerationStats(
            totalGenerations = total,
            successfulGenerations = successful,
            failedGenerations = failed,
            successRate = if (total > 0) (successful.toFloat() / total) else 0f,
            domainBreakdown = domainStats,
            averageGenerationTime = 0L // TODO: track timing
        )
    }
    
    private fun extractDomain(request: String): String {
        return when {
            request.contains("notes", true) -> "Notes"
            request.contains("calculator", true) -> "Calculator"
            request.contains("todo", true) || request.contains("task", true) -> "Productivity"
            request.contains("timer", true) || request.contains("stopwatch", true) -> "Timer"
            request.contains("weather", true) -> "Weather"
            request.contains("game", true) -> "Gaming"
            else -> "General"
        }
    }
}

/**
 * Application generation states
 */
sealed class GenerationState {
    object Idle : GenerationState()
    object Analyzing : GenerationState()
    object Generating : GenerationState()
    object Improving : GenerationState()
    object Launching : GenerationState()
    object Running : GenerationState()
    data class Success(val app: MiniApp) : GenerationState()
    data class Error(val message: String) : GenerationState()
}

/**
 * Application generation result
 */
sealed class GenerationResult {
    data class Success(
        val app: MiniApp,
        val serverUrl: String
    ) : GenerationResult()
    
    data class Error(val message: String) : GenerationResult()
}

/**
 * Generation attempt
 */
data class GenerationAttempt(
    val userRequest: String,
    val generatedCode: String,
    val success: Boolean,
    val error: String? = null,
    val timestamp: Long
)

/**
 * Generation statistics
 */
data class GenerationStats(
    val totalGenerations: Int,
    val successfulGenerations: Int,
    val failedGenerations: Int,
    val successRate: Float,
    val domainBreakdown: Map<String, Int>,
    val averageGenerationTime: Long
)