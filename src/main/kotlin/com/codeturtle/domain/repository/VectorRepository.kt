package com.codeturtle.domain.repository

import com.codeturtle.domain.model.ChatMessage
import com.codeturtle.domain.model.Embedding

interface VectorRepository {
    suspend fun store(message: ChatMessage, vector: FloatArray)
    suspend fun findSimilar(vector: FloatArray, topK: Int): List<ChatMessage>
    suspend fun allEmbeddings(): List<Embedding>
}

