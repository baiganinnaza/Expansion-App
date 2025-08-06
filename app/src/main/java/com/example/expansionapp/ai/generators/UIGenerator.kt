package com.example.expansionapp.ai.generators

import com.example.expansionapp.domain.models.UIComponent
import com.example.expansionapp.domain.models.ComponentType
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Web UI Generator - NO TEMPLATES
 * All actual generation now handled by DirectWebGenerator and WebAppPrompts
 * This class is kept minimal for compatibility but generates NO templates
 */
@Singleton
class UIGenerator @Inject constructor() {

    /**
     * DEPRECATED: Template generation removed per user request
     * All UI generation now handled by DirectWebGenerator with pure AI
     */
    fun generateAppUI(
        appType: String,
        features: List<String>,
        rawCode: String? = null
    ): List<UIComponent> {
        // NO TEMPLATE GENERATION - user explicitly requested removal of all templates
        // Return empty list - actual generation handled by DirectWebGenerator
        return emptyList()
    }

    /**
     * DEPRECATED: No longer generates templates
     * All code modifications handled by DirectWebGenerator
     */
    fun applyModifications(
        originalCode: String,
        modifications: Map<String, Any>
    ): String {
        // Return original code unchanged - no template modifications
        return originalCode
    }
}