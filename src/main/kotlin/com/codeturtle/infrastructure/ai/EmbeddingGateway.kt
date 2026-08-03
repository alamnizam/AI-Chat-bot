package com.codeturtle.infrastructure.ai

import com.aallam.openai.api.embedding.EmbeddingRequest
import com.aallam.openai.api.model.ModelId
import com.aallam.openai.client.OpenAI

fun interface EmbeddingGateway {
    suspend fun fetch(token: String, model: String, text: String): FloatArray?
}

object OpenAIEmbeddingGateway : EmbeddingGateway {
    override suspend fun fetch(token: String, model: String, text: String): FloatArray? {
        val openAI = OpenAI(token)
        return try {
            val response = openAI.embeddings(
                request = EmbeddingRequest(
                    model = ModelId(model),
                    input = listOf(text)
                )
            )
            response.embeddings.firstOrNull()?.embedding?.map { it.toFloat() }?.toFloatArray()
        } finally {
            openAI.close()
        }
    }
}

