package com.codeturtle.infrastructure.ai

import com.aallam.openai.api.chat.ChatCompletionRequest
import com.aallam.openai.api.chat.ChatMessage
import com.aallam.openai.api.model.ModelId
import com.aallam.openai.client.OpenAI

fun interface ChatCompletionGateway {
    suspend fun complete(token: String, model: String, prompt: String): String
}

object OpenAIChatCompletionGateway : ChatCompletionGateway {
    override suspend fun complete(token: String, model: String, prompt: String): String {
        val openAI = OpenAI(token)
        return try {
            val completion = openAI.chatCompletion(
                request = ChatCompletionRequest(
                    model = ModelId(model),
                    messages = listOf(
                        ChatMessage.System("You are a concise assistant for a chatbot backend."),
                        ChatMessage.User(prompt)
                    )
                )
            )
            completion.choices.firstOrNull()?.message?.content?.trim().orEmpty()
        } finally {
            openAI.close()
        }
    }
}

