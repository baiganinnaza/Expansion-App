package com.example.expansionapp.domain.models

data class MiniApp(
    val id: String = System.currentTimeMillis().toString(),
    val name: String,
    val description: String,
    val type: String,
    val components: List<UIComponent> = emptyList(),
    val icon: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val lastModified: Long = System.currentTimeMillis(),
    val metadata: AppMetadata = AppMetadata()
)

data class AppMetadata(
    val version: String = "1.0",
    val author: String = "Expansion",
    val tags: List<String> = emptyList(),
    val category: String = "General",
    val isPublished: Boolean = false
)