package com.codeturtle.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class ChatMessage(
    val id: String,
    val userId: String,
    val role: String,
    val content: String,
    val timestampEpochMs: Long
)

