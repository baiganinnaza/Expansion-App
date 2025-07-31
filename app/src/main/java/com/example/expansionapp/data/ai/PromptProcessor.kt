package com.example.expansionapp.data.ai

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PromptProcessor @Inject constructor() {

    fun buildPrompt(
        systemPrompt: String,
        userPrompt: String,
        context: String? = null,
        examples: List<PromptExample>? = null
    ): String {
        return buildString {
            // System instruction
            appendLine("<|system|>")
            appendLine(systemPrompt)

            // Add context if provided
            context?.let {
                appendLine("\nContext:")
                appendLine(it)
            }

            // Add examples if provided
            examples?.forEach { example ->
                appendLine("\nExample:")
                appendLine("User: ${example.userInput}")
                appendLine("Assistant: ${example.expectedOutput}")
            }

            // User prompt
            appendLine("\n<|user|>")
            appendLine(userPrompt)
            appendLine("\n<|assistant|>")
        }
    }

    fun formatForGemma(
        systemPrompt: String,
        userPrompt: String,
        maxLength: Int = 2048
    ): String {
        // Gemma specific formatting
        val prompt = """
            <start_of_turn>user
            $systemPrompt
            
            $userPrompt
            <end_of_turn>
            <start_of_turn>model
        """.trimIndent()

        // Truncate if too long
        return if (prompt.length > maxLength) {
            prompt.take(maxLength - 3) + "..."
        } else {
            prompt
        }
    }

    fun extractCodeBlocks(response: String): List<CodeBlock> {
        val codeBlocks = mutableListOf<CodeBlock>()
        val pattern = "```(\\w+)?\\n([\\s\\S]*?)```".toRegex()

        pattern.findAll(response).forEach { match ->
            val language = match.groupValues[1].ifEmpty { "kotlin" }
            val code = match.groupValues[2].trim()
            codeBlocks.add(CodeBlock(language, code))
        }

        return codeBlocks
    }

    fun cleanResponse(response: String): String {
        return response
            .replace("<|assistant|>", "")
            .replace("<|user|>", "")
            .replace("<|system|>", "")
            .replace("<start_of_turn>", "")
            .replace("<end_of_turn>", "")
            .replace("model", "")
            .trim()
    }

    fun validatePromptLength(prompt: String, maxTokens: Int): Boolean {
        // Rough estimation: 1 token ≈ 4 characters
        val estimatedTokens = prompt.length / 4
        return estimatedTokens <= maxTokens
    }

    fun buildStructuredPrompt(
        systemPrompt: String,
        userPrompt: String,
        schema: String? = null
    ): String {
        return buildString {
            appendLine("<|system|>")
            appendLine(systemPrompt)
            
            schema?.let {
                appendLine("\nExpected output format:")
                appendLine(it)
            }
            
            appendLine("\n<|user|>")
            appendLine(userPrompt)
            appendLine("\n<|assistant|>")
        }
    }

    fun buildChatPrompt(messages: List<ChatMessage>): String {
        return buildString {
            messages.forEach { message ->
                when (message.role) {
                    "system" -> {
                        appendLine("<|system|>")
                        appendLine(message.content)
                    }
                    "user" -> {
                        appendLine("<|user|>")
                        appendLine(message.content)
                    }
                    "assistant" -> {
                        appendLine("<|assistant|>")
                        appendLine(message.content)
                    }
                }
            }
            
            // Add assistant prompt for response
            if (messages.lastOrNull()?.role != "assistant") {
                appendLine("<|assistant|>")
            }
        }
    }
}

data class PromptExample(
    val userInput: String,
    val expectedOutput: String
)

data class CodeBlock(
    val language: String,
    val code: String
)