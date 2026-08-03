package com.codeturtle.infrastructure.ai

import com.aallam.openai.api.chat.ChatCompletionRequest
import com.aallam.openai.api.chat.ChatMessage
import com.aallam.openai.api.model.ModelId

fun interface ChatCompletionGateway {
    suspend fun complete(token: String, model: String, prompt: String): String
}

fun interface OpenAIChatRequester {
    suspend fun complete(token: String, request: ChatCompletionRequest): String
}

class DefaultChatCompletionGateway(
    private val requester: OpenAIChatRequester = OpenAIChatRequesterImpl
) : ChatCompletionGateway {
    override suspend fun complete(token: String, model: String, prompt: String): String {
        val request = ChatCompletionRequest(
            model = ModelId(model),
            messages = listOf(
                ChatMessage.System("You are a concise assistant for a chatbot backend."),
                ChatMessage.User(prompt)
            )
        )
        return requester.complete(token, request)
    }
}
