package com.codeturtle.infrastructure.ai

import com.aallam.openai.api.chat.ChatCompletionRequest
import com.aallam.openai.api.chat.ChatMessage
import com.aallam.openai.api.model.ModelId
import com.aallam.openai.client.OpenAI
import com.codeturtle.application.service.ChatCompletionProvider

class OpenAIClient(
    private val apiKey: String? = System.getenv("OPENAI_API_KEY"),
    private val chatModel: String = "gpt-4o-mini"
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
            val openAI = OpenAI(token)
            try {
                val completion = openAI.chatCompletion(
                    request = ChatCompletionRequest(
                        model = ModelId(chatModel),
                        messages = listOf(
                            ChatMessage.System("You are a concise assistant for a chatbot backend."),
                            ChatMessage.User(normalizedPrompt)
                        )
                    )
                )

                completion.choices.firstOrNull()?.message?.content?.trim().orEmpty()
            } finally {
                openAI.close()
            }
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


