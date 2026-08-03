package com.codeturtle.application.service

interface ChatCompletionProvider {
    suspend fun complete(prompt: String): String
}

