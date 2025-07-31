package com.example.expansionapp.domain.repositories

import com.example.expansionapp.domain.models.AppTemplate
import kotlinx.coroutines.flow.Flow

interface TemplateRepository {
    fun getAvailableTemplates(): Flow<List<AppTemplate>>
    suspend fun getTemplateById(id: String): AppTemplate?
    suspend fun saveCustomTemplate(template: AppTemplate): Boolean
    suspend fun deleteCustomTemplate(id: String): Boolean
    fun getTemplatesByCategory(category: String): Flow<List<AppTemplate>>
    suspend fun createFromTemplate(
        templateId: String,
        customName: String,
        customizations: Map<String, Any>
    ): AppTemplate?
}