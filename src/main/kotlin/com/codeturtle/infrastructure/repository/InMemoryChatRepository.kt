package com.codeturtle.infrastructure.repository

import com.codeturtle.domain.model.ChatMessage
import com.codeturtle.domain.repository.ChatRepository

class InMemoryChatRepository : ChatRepository {
    private val messages = mutableListOf<ChatMessage>()

    override suspend fun save(message: ChatMessage) {
        synchronized(messages) {
            messages += message
        }
    }

    override suspend fun historyForUser(userId: String, limit: Int): List<ChatMessage> {
        return synchronized(messages) {
            messages
                .asSequence()
                .filter { it.userId == userId }
                .sortedByDescending { it.timestampEpochMs }
                .take(limit)
                .toList()
        }
    }
}

