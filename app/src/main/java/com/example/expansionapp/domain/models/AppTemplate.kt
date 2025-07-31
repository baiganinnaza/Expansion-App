package com.example.expansionapp.domain.models

data class AppTemplate(
    val id: String,
    val name: String,
    val type: String,
    val description: String,
    val features: List<String>,
    val code: GeneratedTemplateCode,
    val thumbnail: String,
    val category: String,
    val isPremium: Boolean = false,
    val rating: Float = 0f,
    val usageCount: Int = 0
)

data class GeneratedTemplateCode(
    val screens: Map<String, String>,
    val viewModels: String,
    val repositories: String,
    val navigation: String,
    val theme: String,
    val manifest: List<String>
)