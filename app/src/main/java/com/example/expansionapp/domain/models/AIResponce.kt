package com.expansion.domain.models

import com.example.expansionapp.domain.models.MiniApp

sealed class AIResponse {
    data class Processing(val message: String) : AIResponse()
    data class Success(val data: Any) : AIResponse()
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