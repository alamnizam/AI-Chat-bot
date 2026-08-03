package com.codeturtle.infrastructure.ai

import com.codeturtle.application.service.EmbeddingProvider

class EmbeddingService(
    private val apiKey: String? = System.getenv("OPENAI_API_KEY"),
    private val embeddingModel: String = "text-embedding-3-small",
    private val gateway: EmbeddingGateway = OpenAIEmbeddingGateway
) : EmbeddingProvider {

    override suspend fun embed(text: String): FloatArray {
        val normalizedText = text.trim()
        if (normalizedText.isBlank()) {
            throw IllegalArgumentException("Text is required")
        }

        val token = apiKey?.trim().orEmpty()
        if (token.isBlank()) {
            return fallbackEmbedding(normalizedText)
        }

        return runCatching {
            gateway.fetch(token, embeddingModel, normalizedText)
                ?: fallbackEmbedding(normalizedText)
        }.getOrElse {
            fallbackEmbedding(normalizedText)
        }
    }

    private fun fallbackEmbedding(text: String): FloatArray {
        val bytes = text.encodeToByteArray()
        if (bytes.isEmpty()) return floatArrayOf(0f)

        val buckets = FloatArray(8)
        for (i in bytes.indices) {
            val bucket = i % buckets.size
            buckets[bucket] += (bytes[i].toInt() and 0xFF) / 255f
        }
        return buckets
    }
}
