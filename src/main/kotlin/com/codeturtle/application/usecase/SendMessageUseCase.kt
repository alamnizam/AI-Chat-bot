package com.codeturtle.application.usecase

import com.codeturtle.domain.model.ChatMessage
import com.codeturtle.domain.model.User
import com.codeturtle.domain.repository.ChatRepository
import com.codeturtle.domain.repository.UserRepository
import java.util.UUID

class SendMessageUseCase(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository
) {
    suspend fun execute(userId: String, content: String): ChatMessage {
        val email = "$userId@local"
        val existing = userRepository.findByEmail(email)
        if (existing == null) {
            userRepository.save(
                User(
                    id = userId,
                    email = email,
                    passwordHash = "phase2-placeholder"
                )
            )
        }

        val message = ChatMessage(
            id = UUID.randomUUID().toString(),
            userId = userId,
            role = "user",
            content = content,
            timestampEpochMs = System.currentTimeMillis()
        )
        chatRepository.save(message)
        return message
    }
}

