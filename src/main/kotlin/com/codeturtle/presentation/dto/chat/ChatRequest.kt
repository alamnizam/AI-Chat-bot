package com.codeturtle.presentation.dto.chat

import kotlinx.serialization.Serializable

@Serializable
data class ChatRequest(val content: String? = null)

