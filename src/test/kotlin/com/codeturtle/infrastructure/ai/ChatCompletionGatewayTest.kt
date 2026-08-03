package com.codeturtle.infrastructure.ai

import com.aallam.openai.api.chat.ChatCompletionRequest
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChatCompletionGatewayTest {
    private class RecordingRequester(
        private val response: String = "ok"
    ) : OpenAIChatRequester {
        var token: String? = null
        var request: ChatCompletionRequest? = null

        override suspend fun complete(token: String, request: ChatCompletionRequest): String {
            this.token = token
            this.request = request
            return response
        }
    }

    @Test
    fun `gateway builds request and delegates token model and prompt`() = runBlocking {
        val requester = RecordingRequester("answer")
        val gateway = DefaultChatCompletionGateway(requester)

        val result = gateway.complete(
            token = "t-1",
            model = "gpt-4o-mini",
            prompt = "hello prompt"
        )

        assertEquals("answer", result)
        assertEquals("t-1", requester.token)

        val request = requester.request
        requireNotNull(request)
        assertEquals("gpt-4o-mini", request.model.id)
        assertEquals(2, request.messages.size)
        assertTrue(request.messages[0].toString().contains("concise assistant"))
        assertTrue(request.messages[1].toString().contains("hello prompt"))
    }

    @Test
    fun `gateway returns requester output as is`() = runBlocking {
        val gateway = DefaultChatCompletionGateway(RecordingRequester("  raw-value  "))

        val result = gateway.complete("token", "model", "prompt")

        assertEquals("  raw-value  ", result)
    }

    @Test
    fun `gateway default constructor is instantiable`() {
        val gateway: ChatCompletionGateway = DefaultChatCompletionGateway()
        assertNotNull(gateway)
    }
}


