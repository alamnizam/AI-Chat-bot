package com.codeturtle.application.usecase

import com.codeturtle.application.service.ChatCompletionProvider
import com.codeturtle.application.service.EmbeddingProvider
import com.codeturtle.domain.model.ChatMessage
import com.codeturtle.domain.model.User
import com.codeturtle.domain.repository.ChatRepository
import com.codeturtle.domain.repository.UserRepository
import com.codeturtle.domain.repository.VectorRepository
import java.util.UUID

class SendMessageUseCase(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository,
    private val vectorRepository: VectorRepository,
    private val embeddingProvider: EmbeddingProvider,
    private val chatCompletionProvider: ChatCompletionProvider
) {
    suspend fun execute(userId: String, content: String): ChatMessage {
        val normalizedUserId = userId.trim()
        val normalizedContent = content.trim()
        if (normalizedUserId.isBlank()) {
            throw IllegalArgumentException("User ID is required")
        }
        if (normalizedContent.isBlank()) {
            throw IllegalArgumentException("Message content is required")
        }

        val email = "$normalizedUserId@local"
        val existing = userRepository.findByEmail(email)
        if (existing == null) {
            userRepository.save(
                User(
                    id = normalizedUserId,
                    email = email,
                    passwordHash = "phase2-placeholder"
                )
            )
        }

        val userMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            userId = normalizedUserId,
            role = "user",
            content = normalizedContent,
            timestampEpochMs = System.currentTimeMillis()
        )
        chatRepository.save(userMessage)

        val userVector = embeddingProvider.embed(normalizedContent)
        vectorRepository.store(userMessage, userVector)

        val relatedMessages = vectorRepository.findSimilar(userVector, topK = 5)
            .filterNot { it.id == userMessage.id }
            .take(5)

        val prompt = buildPrompt(
            userId = normalizedUserId,
            relatedMessages = relatedMessages,
            userInput = normalizedContent
        )

        val assistantContent = chatCompletionProvider.complete(prompt).trim().ifBlank {
            "I could not generate a response right now."
        }

        val assistantMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            userId = normalizedUserId,
            role = "assistant",
            content = assistantContent,
            timestampEpochMs = System.currentTimeMillis()
        )
        chatRepository.save(assistantMessage)

        val assistantVector = embeddingProvider.embed(assistantContent)
        vectorRepository.store(assistantMessage, assistantVector)

        return assistantMessage
    }

    private fun buildPrompt(userId: String, relatedMessages: List<ChatMessage>, userInput: String): String {
        val contextSection = if (relatedMessages.isEmpty()) {
            "No relevant history found."
        } else {
            relatedMessages.joinToString(separator = "\n") { "- [${it.role}] ${it.content}" }
        }

        return """
            You are an assistant in a chatbot backend.
            User ID: $userId
            Relevant history:
            $contextSection

            Current user message:
            $userInput

            Provide a concise helpful reply.
        """.trimIndent()
    }
}

