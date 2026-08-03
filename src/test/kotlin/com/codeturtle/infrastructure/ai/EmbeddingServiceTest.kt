package com.codeturtle.infrastructure.ai

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class EmbeddingServiceTest {
    @Test
    fun `embed throws for blank text`() = runBlocking {
        val service = EmbeddingService(apiKey = null)

        val ex = assertFailsWith<IllegalArgumentException> {
            service.embed("  ")
        }

        assertEquals("Text is required", ex.message)
    }

    @Test
    fun `embed returns deterministic fallback vector when api key is missing`() = runBlocking {
        val service = EmbeddingService(apiKey = null)

        val first = service.embed("same text")
        val second = service.embed("same text")

        assertEquals(8, first.size)
        assertTrue(first.contentEquals(second))
    }
}

