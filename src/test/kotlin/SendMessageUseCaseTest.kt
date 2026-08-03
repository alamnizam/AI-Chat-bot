package com.codeturtle

import com.codeturtle.application.usecase.SendMessageUseCase
import com.codeturtle.infrastructure.repository.InMemoryChatRepository
import com.codeturtle.infrastructure.repository.InMemoryUserRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull

class SendMessageUseCaseTest {
    @Test
    fun `send message stores message and auto-creates user`() = runBlocking {
        val userRepo = InMemoryUserRepository()
        val chatRepo = InMemoryChatRepository()
        val useCase = SendMessageUseCase(chatRepo, userRepo)

        val message = useCase.execute(userId = "u1", content = "hello")

        assertNotNull(message.id)
        assertEquals("u1", message.userId)
        assertEquals("user", message.role)
        assertEquals("hello", message.content)

        val createdUser = userRepo.findByEmail("u1@local")
        assertNotNull(createdUser)

        val history = chatRepo.historyForUser("u1", 10)
        assertEquals(1, history.size)
        assertEquals("hello", history.first().content)
    }

    @Test
    fun `send message rejects blank user id`() = runBlocking {
        val userRepo = InMemoryUserRepository()
        val chatRepo = InMemoryChatRepository()
        val useCase = SendMessageUseCase(chatRepo, userRepo)

        val ex = assertFailsWith<IllegalArgumentException> {
            useCase.execute(userId = "   ", content = "hello")
        }

        assertEquals("User ID is required", ex.message)
    }

    @Test
    fun `send message rejects blank content`() = runBlocking {
        val userRepo = InMemoryUserRepository()
        val chatRepo = InMemoryChatRepository()
        val useCase = SendMessageUseCase(chatRepo, userRepo)

        val ex = assertFailsWith<IllegalArgumentException> {
            useCase.execute(userId = "u1", content = "   ")
        }

        assertEquals("Message content is required", ex.message)
    }

    @Test
    fun `send message uses existing user without creating duplicate`() = runBlocking {
        val userRepo = InMemoryUserRepository()
        val chatRepo = InMemoryChatRepository()
        userRepo.save(com.codeturtle.domain.model.User(id = "existing-u1", email = "u1@local", passwordHash = "hash"))

        val useCase = SendMessageUseCase(chatRepo, userRepo)
        val message = useCase.execute(userId = " u1 ", content = " hello ")

        assertEquals("u1", message.userId)
        assertEquals("hello", message.content)

        val allUsers = userRepo.findAll()
        assertEquals(1, allUsers.size)
        assertEquals("existing-u1", allUsers.first().id)
    }
}

