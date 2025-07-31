package com.example.expansionapp.domain.usecases

import com.example.expansionapp.domain.models.AIResponse
import com.example.expansionapp.domain.models.UIComponent
import com.example.expansionapp.domain.repositories.AIRepository
import javax.inject.Inject

class CustomizeUIUseCase @Inject constructor(
    private val aiRepository: AIRepository
) {
    suspend operator fun invoke(
        component: UIComponent,
        modifications: Map<String, Any>
    ): Result<AIResponse> {
        return try {
            val modificationText = buildModificationText(modifications)
            val response = aiRepository.customizeUI(component.code, modificationText)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildModificationText(modifications: Map<String, Any>): String {
        return buildString {
            appendLine("Apply the following modifications:")
            modifications.forEach { (key, value) ->
                appendLine("- $key: $value")
            }
        }
    }
}