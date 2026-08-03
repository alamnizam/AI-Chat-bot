package com.codeturtle.infrastructure.ai

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class OpenAIClientTest {
    private class CaptureGateway(
        private val response: String = "ok",
        private val shouldThrow: Boolean = false
    ) : ChatCompletionGateway {
        var calls: Int = 0
        var lastToken: String? = null
        var lastModel: String? = null
        var lastPrompt: String? = null

        override suspend fun complete(token: String, model: String, prompt: String): String {
            calls += 1
            lastToken = token
            lastModel = model
            lastPrompt = prompt
            if (shouldThrow) error("gateway failure")
            return response
        }
    }

    @Test
    fun `complete throws for blank prompt`() = runBlocking {
        val client = OpenAIClient(apiKey = null, gateway = CaptureGateway())

        val ex = assertFailsWith<IllegalArgumentException> {
            client.complete("   ")
        }

        assertEquals("Prompt is required", ex.message)
    }

    @Test
    fun `complete falls back when api key is missing`() = runBlocking {
        val gateway = CaptureGateway(response = "should-not-be-used")
        val client = OpenAIClient(apiKey = null, gateway = gateway)

        val response = client.complete("hello world")

        assertEquals("AI response: hello world", response)
        assertEquals(0, gateway.calls)
    }

    @Test
    fun `complete uses gateway response when api key exists`() = runBlocking {
        val gateway = CaptureGateway(response = "model response")
        val client = OpenAIClient(
            apiKey = "  token  ",
            chatModel = "custom-model",
            gateway = gateway
        )

        val response = client.complete("  hello  ")

        assertEquals("model response", response)
        assertEquals(1, gateway.calls)
        assertEquals("token", gateway.lastToken)
        assertEquals("custom-model", gateway.lastModel)
        assertEquals("hello", gateway.lastPrompt)
    }

    @Test
    fun `complete falls back when gateway throws`() = runBlocking {
        val gateway = CaptureGateway(shouldThrow = true)
        val client = OpenAIClient(apiKey = "token", gateway = gateway)

        val response = client.complete("prompt")

        assertEquals("AI response: prompt", response)
        assertEquals(1, gateway.calls)
    }

    @Test
    fun `complete falls back when gateway returns blank`() = runBlocking {
        val gateway = CaptureGateway(response = "   ")
        val client = OpenAIClient(apiKey = "token", gateway = gateway)

        val response = client.complete("prompt")

        assertEquals("AI response: prompt", response)
        assertEquals(1, gateway.calls)
    }

    @Test
    fun `complete keeps non blank gateway response`() = runBlocking {
        val gateway = CaptureGateway(response = "  answer  ")
        val client = OpenAIClient(apiKey = "token", gateway = gateway)

        val response = client.complete("prompt")

        // Service only applies ifBlank, not trim, so this remains unchanged.
        assertEquals("  answer  ", response)
        assertEquals(1, gateway.calls)
    }
}

