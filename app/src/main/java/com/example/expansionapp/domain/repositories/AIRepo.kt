package com.example.expansionapp.domain.repositories

import com.example.expansionapp.domain.models.AIResponse
import kotlinx.coroutines.flow.Flow

interface AIRepository {
    suspend fun generateMiniApp(prompt: String, appType: String): Flow<AIResponse>
    suspend fun customizeUI(componentCode: String, modifications: String): AIResponse
    suspend fun explainCode(code: String): AIResponse
    suspend fun isModelAvailable(): Boolean
    suspend fun getModelInfo(): Map<String, Any>
    suspend fun updateModelSettings(settings: Map<String, Any>)
}