package com.codeturtle

import com.codeturtle.presentation.dto.chat.ChatRequest
import kotlin.test.Test
import kotlin.test.assertEquals

class ChatRequestTest {
    @Test
    fun `chat request stores content`() {
        val request = ChatRequest(content = "hello")
        assertEquals("hello", request.content)
    }
}

