//Generate Mini App Use Case

package com.example.expansionapp.domain.usecases

import com.example.expansionapp.domain.models.AIResponse
import com.example.expansionapp.domain.repositories.AIRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GenerateMAUC @Inject constructor(
    private val aiRepository: AIRepository
) {
    suspend operator fun invoke(
        appType: String,
        description: String,
        features: List<String> = emptyList()
    ): Flow<AIResponse> {
        val prompt = buildPrompt(appType, description, features)
        return aiRepository.generateMiniApp(prompt, appType)
    }

    private fun buildPrompt(
        appType: String,
        description: String,
        features: List<String>
    ): String {
        return buildString {
            appendLine("Create a $appType app with the following requirements:")
            appendLine("Description: $description")
            if (features.isNotEmpty()) {
                appendLine("Features:")
                features.forEach { feature ->
                    appendLine("- $feature")
                }
            }
            appendLine("\nGenerate complete Kotlin code with Jetpack Compose UI.")
        }
    }
}