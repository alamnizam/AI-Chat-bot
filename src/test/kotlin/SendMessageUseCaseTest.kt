package com.codeturtle

import com.codeturtle.application.usecase.SendMessageUseCase
import com.codeturtle.infrastructure.repository.InMemoryChatRepository
import com.codeturtle.infrastructure.repository.InMemoryUserRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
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
}

