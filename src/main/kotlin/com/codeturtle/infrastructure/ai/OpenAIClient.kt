package com.codeturtle.infrastructure.ai

import com.codeturtle.application.service.ChatCompletionProvider

class OpenAIClient(
    private val apiKey: String? = System.getenv("OPENAI_API_KEY"),
    private val chatModel: String = "gpt-4o-mini",
    private val gateway: ChatCompletionGateway = DefaultChatCompletionGateway()
) : ChatCompletionProvider {

    override suspend fun complete(prompt: String): String {
        val normalizedPrompt = prompt.trim()
        if (normalizedPrompt.isBlank()) {
            throw IllegalArgumentException("Prompt is required")
        }

        val token = apiKey?.trim().orEmpty()
        if (token.isBlank()) {
            return fallbackResponse(normalizedPrompt)
        }

        return runCatching {
            gateway.complete(token, chatModel, normalizedPrompt)
        }.getOrElse {
            fallbackResponse(normalizedPrompt)
        }.ifBlank {
            fallbackResponse(normalizedPrompt)
        }
    }

    private fun fallbackResponse(prompt: String): String {
        return "AI response: $prompt"
    }
}

