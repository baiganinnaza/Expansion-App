package com.example.expansionapp.ai.generators

import com.example.expansionapp.domain.models.AppTemplate
import com.example.expansionapp.domain.models.GeneratedTemplateCode
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Template Generator - NO TEMPLATES
 * All template generation removed per user request
 * All generation now handled by DirectWebGenerator with pure AI
 */
@Singleton
class TemplateGenerator @Inject constructor() {

    /**
     * DEPRECATED: Template generation removed per user request
     * All generation now handled by DirectWebGenerator with pure AI
     * Returns empty template to maintain compatibility
     */
    fun generateFromTemplate(
        templateType: String,
        customizations: Map<String, Any> = emptyMap()
    ): AppTemplate {
        // NO TEMPLATE GENERATION - user explicitly requested removal of all templates
        // Return minimal empty template for compatibility
        return AppTemplate(
            id = "no_template_${System.currentTimeMillis()}",
            name = "No Template",
            type = "web",
            description = "Templates removed - using pure AI generation",
            features = emptyList(),
            code = GeneratedTemplateCode(
                screens = emptyMap(),
                viewModels = "",
                repositories = "",
                navigation = "",
                theme = "",
                manifest = emptyList()
            ),
            thumbnail = "",
            category = "AI Generated"
        )
    }
}