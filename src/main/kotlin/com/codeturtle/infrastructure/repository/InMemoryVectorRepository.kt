package com.codeturtle.infrastructure.repository

import com.codeturtle.domain.model.ChatMessage
import com.codeturtle.domain.model.Embedding
import com.codeturtle.domain.repository.VectorRepository
import kotlin.math.sqrt

class InMemoryVectorRepository : VectorRepository {
    private val records = mutableListOf<Pair<ChatMessage, FloatArray>>()

    override suspend fun store(message: ChatMessage, vector: FloatArray) {
        synchronized(records) {
            records += message to vector.copyOf()
        }
    }

    override suspend fun findSimilar(vector: FloatArray, topK: Int): List<ChatMessage> {
        val safeTopK = topK.coerceAtLeast(1)
        return synchronized(records) {
            records
                .asSequence()
                .map { (message, storedVector) ->
                    message to cosineSimilarity(vector, storedVector)
                }
                .sortedByDescending { it.second }
                .take(safeTopK)
                .map { it.first }
                .toList()
        }
    }

    override suspend fun allEmbeddings(): List<Embedding> {
        return synchronized(records) {
            records.map { (message, vector) -> Embedding(messageId = message.id, vector = vector.copyOf()) }
        }
    }

    private fun cosineSimilarity(a: FloatArray, b: FloatArray): Double {
        val size = minOf(a.size, b.size)
        if (size == 0) return 0.0

        var dot = 0.0
        var aNorm = 0.0
        var bNorm = 0.0

        for (i in 0 until size) {
            val av = a[i].toDouble()
            val bv = b[i].toDouble()
            dot += av * bv
            aNorm += av * av
            bNorm += bv * bv
        }

        if (aNorm == 0.0 || bNorm == 0.0) return 0.0
        return dot / (sqrt(aNorm) * sqrt(bNorm))
    }
}

