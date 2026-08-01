package com.codeturtle

import com.codeturtle.application.usecase.GetChatHistoryUseCase
import com.codeturtle.domain.model.ChatMessage
import com.codeturtle.domain.repository.ChatRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class GetChatHistoryUseCaseTest {
    private class RecordingChatRepository : ChatRepository {
        var lastLimit: Int = -1

        override suspend fun save(message: ChatMessage) = Unit

        override suspend fun historyForUser(userId: String, limit: Int): List<ChatMessage> {
            lastLimit = limit
            return emptyList()
        }
    }

    @Test
    fun `default limit is 20`() = runBlocking {
        val repo = RecordingChatRepository()
        val useCase = GetChatHistoryUseCase(repo)

        useCase.execute("u1")

        assertEquals(20, repo.lastLimit)
    }

    @Test
    fun `limit is clamped between 1 and 100`() = runBlocking {
        val repo = RecordingChatRepository()
        val useCase = GetChatHistoryUseCase(repo)

        useCase.execute("u1", 0)
        assertEquals(1, repo.lastLimit)

        useCase.execute("u1", 200)
        assertEquals(100, repo.lastLimit)
    }
}

