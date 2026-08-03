package com.codeturtle.presentation.dto.chat

import kotlin.test.Test
import kotlin.test.assertEquals

class ChatRequestTest {
    @Test
    fun `chat request stores content`() {
        val request = ChatRequest(content = "hello")
        assertEquals("hello", request.content)
    }
}


