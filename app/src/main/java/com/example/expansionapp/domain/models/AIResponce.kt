package com.example.expansionapp.domain.models

import com.example.expansionapp.domain.models.MiniApp

sealed class AIResponse {
    data class Processing(
        val message: String, 
        val progress: Float = 0f, 
        val stage: String = "",
        val generatedCode: String = ""
    ) : AIResponse()
    data class CodeStreaming(
        val partialCode: String,
        val progress: Float,
        val stage: String
    ) : AIResponse()
    data class Success(val data: Any, val generatedAppId: String? = null) : AIResponse()
    data class Error(val message: String) : AIResponse()
}

data class GeneratedApp(
    val miniApp: MiniApp,
    val code: GeneratedCode,
    val dependencies: List<String>,
    val permissions: List<String>
)

data class GeneratedCode(
    val uiCode: String,
    val logicCode: String? = null,
    val dataModels: String? = null
)