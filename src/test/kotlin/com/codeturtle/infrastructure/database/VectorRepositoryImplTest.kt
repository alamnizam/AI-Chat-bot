package com.codeturtle.infrastructure.database

import com.codeturtle.domain.model.ChatMessage
import com.codeturtle.infrastructure.repository.InMemoryVectorRepository
import kotlinx.coroutines.runBlocking
import java.sql.DriverManager
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class VectorRepositoryImplTest {
    @Test
    fun `repository falls back to in-memory behavior when pgvector is unavailable`() = runBlocking {
        val connection = DriverManager.getConnection("jdbc:h2:mem:vector-test;DB_CLOSE_DELAY=-1", "sa", "")
        connection.use {
            val repo = VectorRepositoryImpl(connection = it, fallback = InMemoryVectorRepository())
            val m1 = ChatMessage("m1", "u1", "user", "hello", 1)
            val m2 = ChatMessage("m2", "u1", "assistant", "hi", 2)

            repo.store(m1, floatArrayOf(1f, 0f))
            repo.store(m2, floatArrayOf(0f, 1f))

            val similar = repo.findSimilar(floatArrayOf(1f, 0f), topK = 1)
            val embeddings = repo.allEmbeddings()

            assertEquals(1, similar.size)
            assertEquals("m1", similar.first().id)
            assertEquals(2, embeddings.size)
            assertTrue(embeddings.any { it.messageId == "m1" })
            assertTrue(embeddings.any { it.messageId == "m2" })
        }
    }
}

