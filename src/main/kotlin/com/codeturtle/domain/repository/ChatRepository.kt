package com.codeturtle.domain.repository

import com.codeturtle.domain.model.ChatMessage

interface ChatRepository {
    suspend fun save(message: ChatMessage)
    suspend fun historyForUser(userId: String, limit: Int = 50): List<ChatMessage>
}

