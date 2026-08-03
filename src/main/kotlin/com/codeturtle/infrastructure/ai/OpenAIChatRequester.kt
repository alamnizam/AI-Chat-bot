package com.codeturtle.infrastructure.ai

import com.aallam.openai.api.chat.ChatCompletionRequest
import com.aallam.openai.client.OpenAI

object OpenAIChatRequesterImpl : OpenAIChatRequester {
    override suspend fun complete(token: String, request: ChatCompletionRequest): String {
        val openAI = OpenAI(token)
        return try {
            val completion = openAI.chatCompletion(request)
            completion.choices.firstOrNull()?.message?.content?.trim().orEmpty()
        } finally {
            openAI.close()
        }
    }
}

