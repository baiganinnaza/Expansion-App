package com.example.expansionapp.ai.agent

enum class IntentType {
    CREATE_APP,
    MODIFY_UI,
    ADD_FEATURE,
    EXPLAIN_CODE,
    FIX_ERROR,
    GENERAL_QUERY,
    HELP,
    UNKNOWN
}

data class ClassifiedIntent(
    val type: IntentType,
    val confidence: Float,
    val entities: IntentEntities = IntentEntities(),
    val parameters: Map<String, Any> = emptyMap(),
    val extractedEntities: Map<String, String> = emptyMap()
)

data class IntentEntities(
    val appType: String? = null,
    val features: List<String> = emptyList(),
    val uiElements: List<String> = emptyList(),
    val modifications: Map<String, String> = emptyMap()
)

data class FeatureCode(
    val featureName: String,
    val codeSnippet: String,
    val description: String,
    val dependencies: List<String> = emptyList(),
    val permissions: List<String> = emptyList()
)

