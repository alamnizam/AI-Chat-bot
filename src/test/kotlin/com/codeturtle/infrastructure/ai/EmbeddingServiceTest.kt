package com.codeturtle.infrastructure.ai

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class EmbeddingServiceTest {
    private class CaptureGateway(
        private val response: FloatArray? = null,
        private val shouldThrow: Boolean = false
    ) : EmbeddingGateway {
        var calls: Int = 0
        var lastToken: String? = null
        var lastModel: String? = null
        var lastText: String? = null

        override suspend fun fetch(token: String, model: String, text: String): FloatArray? {
            calls += 1
            lastToken = token
            lastModel = model
            lastText = text
            if (shouldThrow) error("gateway failure")
            return response
        }
    }

    @Test
    fun `embed throws for blank text`() = runBlocking {
        val service = EmbeddingService(apiKey = null, gateway = CaptureGateway())

        val ex = assertFailsWith<IllegalArgumentException> {
            service.embed("  ")
        }

        assertEquals("Text is required", ex.message)
    }

    @Test
    fun `embed returns deterministic fallback vector when api key is missing`() = runBlocking {
        val gateway = CaptureGateway(response = floatArrayOf(9f))
        val service = EmbeddingService(apiKey = null, gateway = gateway)

        val first = service.embed("same text")
        val second = service.embed("same text")

        assertEquals(8, first.size)
        assertTrue(first.contentEquals(second))
        assertEquals(0, gateway.calls)
    }

    @Test
    fun `embed uses gateway result when api key exists`() = runBlocking {
        val expected = floatArrayOf(0.1f, 0.2f, 0.3f)
        val gateway = CaptureGateway(response = expected)
        val service = EmbeddingService(
            apiKey = "  test-key  ",
            embeddingModel = "custom-model",
            gateway = gateway
        )

        val result = service.embed("  hello  ")

        assertTrue(result.contentEquals(expected))
        assertEquals(1, gateway.calls)
        assertEquals("test-key", gateway.lastToken)
        assertEquals("custom-model", gateway.lastModel)
        assertEquals("hello", gateway.lastText)
    }

    @Test
    fun `embed falls back when gateway returns null`() = runBlocking {
        val gateway = CaptureGateway(response = null)
        val service = EmbeddingService(apiKey = "k", gateway = gateway)

        val result = service.embed("hello")

        assertEquals(8, result.size)
        assertEquals(1, gateway.calls)
    }

    @Test
    fun `embed falls back when gateway throws`() = runBlocking {
        val gateway = CaptureGateway(shouldThrow = true)
        val service = EmbeddingService(apiKey = "k", gateway = gateway)

        val result = service.embed("hello")

        assertEquals(8, result.size)
        assertEquals(1, gateway.calls)
    }

    @Test
    fun `embed fallback differs for different text`() = runBlocking {
        val service = EmbeddingService(apiKey = null, gateway = CaptureGateway())

        val result1 = service.embed("hello")
        val result2 = service.embed("world")

        assertEquals(8, result1.size)
        assertEquals(8, result2.size)
        assertTrue(!result1.contentEquals(result2))
    }
}

