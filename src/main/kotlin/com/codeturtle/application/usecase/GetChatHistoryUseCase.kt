package com.codeturtle.application.usecase

import com.codeturtle.domain.model.ChatMessage
import com.codeturtle.domain.repository.ChatRepository

class GetChatHistoryUseCase(private val chatRepository: ChatRepository) {
    suspend fun execute(userId: String, limit: Int = 20): List<ChatMessage> {
        val safeLimit = limit.coerceIn(1, 100)
        return chatRepository.historyForUser(userId, safeLimit)
    }
}

