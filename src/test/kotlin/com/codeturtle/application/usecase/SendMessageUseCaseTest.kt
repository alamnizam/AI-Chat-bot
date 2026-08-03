package com.codeturtle.application.usecase

import com.codeturtle.application.service.ChatCompletionProvider
import com.codeturtle.application.service.EmbeddingProvider
import com.codeturtle.domain.model.ChatMessage
import com.codeturtle.domain.model.Embedding
import com.codeturtle.domain.repository.VectorRepository
import com.codeturtle.infrastructure.repository.InMemoryChatRepository
import com.codeturtle.infrastructure.repository.InMemoryUserRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SendMessageUseCaseTest {
    private class FakeEmbeddingProvider : EmbeddingProvider {
        override suspend fun embed(text: String): FloatArray {
            return floatArrayOf(text.length.toFloat(), text.count { it.isLetter() }.toFloat())
        }
    }

    private class RecordingVectorRepository : VectorRepository {
        private val records = mutableListOf<Pair<ChatMessage, FloatArray>>()

        override suspend fun store(message: ChatMessage, vector: FloatArray) {
            records += message to vector
        }

        override suspend fun findSimilar(vector: FloatArray, topK: Int): List<ChatMessage> {
            return records.take(topK).map { it.first }
        }

        override suspend fun allEmbeddings(): List<Embedding> {
            return records.map { (message, storedVector) -> Embedding(message.id, storedVector) }
        }

        fun storedMessages(): List<ChatMessage> = records.map { it.first }
    }

    private class RecordingChatCompletionProvider : ChatCompletionProvider {
        var lastPrompt: String = ""

        override suspend fun complete(prompt: String): String {
            lastPrompt = prompt
            return "assistant: $prompt"
        }
    }

    private class BlankChatCompletionProvider : ChatCompletionProvider {
        override suspend fun complete(prompt: String): String = "   "
    }

    @Test
    fun `send message stores user and assistant messages and auto-creates user`() = runBlocking {
        val userRepo = InMemoryUserRepository()
        val chatRepo = InMemoryChatRepository()
        val vectorRepo = RecordingVectorRepository()
        val completionProvider = RecordingChatCompletionProvider()
        val useCase = SendMessageUseCase(
            chatRepository = chatRepo,
            userRepository = userRepo,
            vectorRepository = vectorRepo,
            embeddingProvider = FakeEmbeddingProvider(),
            chatCompletionProvider = completionProvider
        )

        val assistantReply = useCase.execute(userId = "u1", content = "hello")

        assertNotNull(assistantReply.id)
        assertEquals("u1", assistantReply.userId)
        assertEquals("assistant", assistantReply.role)
        assertTrue(assistantReply.content.contains("hello"))

        val createdUser = userRepo.findByEmail("u1@local")
        assertNotNull(createdUser)

        val history = chatRepo.historyForUser("u1", 10)
        assertEquals(2, history.size)
        val roles = history.map { it.role }.toSet()
        assertEquals(setOf("user", "assistant"), roles)
        assertTrue(history.any { it.role == "user" && it.content == "hello" })

        val embeddedMessages = vectorRepo.storedMessages()
        assertEquals(2, embeddedMessages.size)
        assertTrue(completionProvider.lastPrompt.contains("Current user message:"))
        assertTrue(completionProvider.lastPrompt.contains("hello"))
    }

    @Test
    fun `send message rejects blank user id`() = runBlocking {
        val userRepo = InMemoryUserRepository()
        val chatRepo = InMemoryChatRepository()
        val useCase = SendMessageUseCase(
            chatRepository = chatRepo,
            userRepository = userRepo,
            vectorRepository = RecordingVectorRepository(),
            embeddingProvider = FakeEmbeddingProvider(),
            chatCompletionProvider = RecordingChatCompletionProvider()
        )

        val ex = assertFailsWith<IllegalArgumentException> {
            useCase.execute(userId = "   ", content = "hello")
        }

        assertEquals("User ID is required", ex.message)
    }

    @Test
    fun `send message rejects blank content`() = runBlocking {
        val userRepo = InMemoryUserRepository()
        val chatRepo = InMemoryChatRepository()
        val useCase = SendMessageUseCase(
            chatRepository = chatRepo,
            userRepository = userRepo,
            vectorRepository = RecordingVectorRepository(),
            embeddingProvider = FakeEmbeddingProvider(),
            chatCompletionProvider = RecordingChatCompletionProvider()
        )

        val ex = assertFailsWith<IllegalArgumentException> {
            useCase.execute(userId = "u1", content = "   ")
        }

        assertEquals("Message content is required", ex.message)
    }

    @Test
    fun `send message uses existing user without creating duplicate`() = runBlocking {
        val userRepo = InMemoryUserRepository()
        val chatRepo = InMemoryChatRepository()
        val vectorRepo = RecordingVectorRepository()
        userRepo.save(com.codeturtle.domain.model.User(id = "existing-u1", email = "u1@local", passwordHash = "hash"))

        val useCase = SendMessageUseCase(
            chatRepository = chatRepo,
            userRepository = userRepo,
            vectorRepository = vectorRepo,
            embeddingProvider = FakeEmbeddingProvider(),
            chatCompletionProvider = RecordingChatCompletionProvider()
        )
        val reply = useCase.execute(userId = " u1 ", content = " hello ")

        assertEquals("u1", reply.userId)
        assertEquals("assistant", reply.role)

        val allUsers = userRepo.findAll()
        assertEquals(1, allUsers.size)
        assertEquals("existing-u1", allUsers.first().id)

        assertEquals(2, vectorRepo.storedMessages().size)
    }

    @Test
    fun `send message injects relevant past context into prompt`() = runBlocking {
        val userRepo = InMemoryUserRepository()
        val chatRepo = InMemoryChatRepository()
        val vectorRepo = RecordingVectorRepository()
        val completionProvider = RecordingChatCompletionProvider()

        val seeded = ChatMessage(
            id = "seed-1",
            userId = "u1",
            role = "assistant",
            content = "Remember to mention prior onboarding context.",
            timestampEpochMs = 1
        )
        vectorRepo.store(seeded, floatArrayOf(1f, 1f))

        val useCase = SendMessageUseCase(
            chatRepository = chatRepo,
            userRepository = userRepo,
            vectorRepository = vectorRepo,
            embeddingProvider = FakeEmbeddingProvider(),
            chatCompletionProvider = completionProvider
        )

        useCase.execute(userId = "u1", content = "what did we discuss?")

        assertTrue(completionProvider.lastPrompt.contains("Relevant history:"))
        assertTrue(completionProvider.lastPrompt.contains("Remember to mention prior onboarding context."))
    }

    @Test
    fun `send message uses fallback assistant message when completion is blank`() = runBlocking {
        val userRepo = InMemoryUserRepository()
        val chatRepo = InMemoryChatRepository()
        val vectorRepo = RecordingVectorRepository()

        val useCase = SendMessageUseCase(
            chatRepository = chatRepo,
            userRepository = userRepo,
            vectorRepository = vectorRepo,
            embeddingProvider = FakeEmbeddingProvider(),
            chatCompletionProvider = BlankChatCompletionProvider()
        )

        val reply = useCase.execute(userId = "u1", content = "hello")

        assertEquals("assistant", reply.role)
        assertEquals("I could not generate a response right now.", reply.content)
    }
}


