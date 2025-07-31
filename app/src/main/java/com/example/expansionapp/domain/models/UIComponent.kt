package com.example.expansionapp.domain.models

data class UIComponent(
    val id: String = System.currentTimeMillis().toString(),
    val name: String,
    val type: ComponentType,
    val code: String,
    val properties: Map<String, Any> = emptyMap(),
    val children: List<UIComponent> = emptyList()
)

enum class ComponentType {
    SCREEN,
    DIALOG,
    CARD,
    BUTTON,
    TEXT,
    INPUT,
    LIST,
    IMAGE,
    CONTAINER,
    CUSTOM,
    FEATURE
}