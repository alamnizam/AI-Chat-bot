package com.codeturtle.infrastructure.ai

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class OpenAIClientTest {
    @Test
    fun `complete throws for blank prompt`() = runBlocking {
        val client = OpenAIClient(apiKey = null)

        val ex = assertFailsWith<IllegalArgumentException> {
            client.complete("   ")
        }

        assertEquals("Prompt is required", ex.message)
    }

    @Test
    fun `complete falls back when api key is missing`() = runBlocking {
        val client = OpenAIClient(apiKey = null)

        val response = client.complete("hello world")

        assertTrue(response.startsWith("AI response:"))
        assertTrue(response.contains("hello world"))
    }
}

