package com.codeturtle.infrastructure.repository

import com.codeturtle.domain.model.ChatMessage
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class VectorRepositoryTest {
    @Test
    fun `vector repository stores and retrieves by cosine similarity`() = runBlocking {
        val repo = InMemoryVectorRepository()

        val m1 = ChatMessage("m1", "u1", "user", "first", 1)
        val m2 = ChatMessage("m2", "u1", "user", "second", 2)
        val m3 = ChatMessage("m3", "u1", "user", "third", 3)

        repo.store(m1, floatArrayOf(1f, 0f))
        repo.store(m2, floatArrayOf(0.8f, 0.2f))
        repo.store(m3, floatArrayOf(0f, 1f))

        val similar = repo.findSimilar(floatArrayOf(1f, 0f), topK = 2)

        assertEquals(2, similar.size)
        assertEquals("m1", similar[0].id)
        assertEquals("m2", similar[1].id)
    }

    @Test
    fun `vector repository supports embedding snapshots`() = runBlocking {
        val repo = InMemoryVectorRepository()
        val message = ChatMessage("m1", "u1", "user", "hello", 1)

        repo.store(message, floatArrayOf(0.1f, 0.9f, 0.3f))

        val embeddings = repo.allEmbeddings()
        assertEquals(1, embeddings.size)
        assertEquals("m1", embeddings.first().messageId)
        assertTrue(embeddings.first().vector.contentEquals(floatArrayOf(0.1f, 0.9f, 0.3f)))
    }
}


