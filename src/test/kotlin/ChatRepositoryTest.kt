package com.codeturtle

import com.codeturtle.domain.model.ChatMessage
import com.codeturtle.infrastructure.repository.InMemoryChatRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class ChatRepositoryTest {
    @Test
    fun `save message and retrieve history ordered by timestamp`() = runBlocking {
        val repo = InMemoryChatRepository()

        repo.save(ChatMessage("m1", "u1", "user", "first", 1))
        repo.save(ChatMessage("m2", "u1", "user", "second", 2))
        repo.save(ChatMessage("m3", "u2", "user", "other", 3))

        val history = repo.historyForUser("u1", 10)

        assertEquals(2, history.size)
        assertEquals("second", history[0].content)
        assertEquals("first", history[1].content)
    }
}

