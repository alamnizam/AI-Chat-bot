package com.codeturtle.infrastructure.database

import com.codeturtle.domain.model.ChatMessage
import com.codeturtle.domain.model.Embedding
import com.codeturtle.domain.repository.VectorRepository
import com.codeturtle.infrastructure.repository.InMemoryVectorRepository
import java.sql.Connection

class VectorRepositoryImpl(
    private val connection: Connection,
    private val fallback: VectorRepository = InMemoryVectorRepository(),
    strictMode: Boolean = false
) : VectorRepository {

    private val pgvectorEnabled: Boolean = initializeSchema(strictMode)

    override suspend fun store(message: ChatMessage, vector: FloatArray) {
        if (!pgvectorEnabled) {
            fallback.store(message, vector)
            return
        }

        connection.prepareStatement(
            """
            INSERT INTO chat_vectors(message_id, user_id, role, content, timestamp_epoch_ms, embedding)
            VALUES (?, ?, ?, ?, ?, CAST(? AS vector))
            ON CONFLICT(message_id) DO UPDATE SET
                user_id = EXCLUDED.user_id,
                role = EXCLUDED.role,
                content = EXCLUDED.content,
                timestamp_epoch_ms = EXCLUDED.timestamp_epoch_ms,
                embedding = EXCLUDED.embedding
            """.trimIndent()
        ).use { statement ->
            statement.setString(1, message.id)
            statement.setString(2, message.userId)
            statement.setString(3, message.role)
            statement.setString(4, message.content)
            statement.setLong(5, message.timestampEpochMs)
            statement.setString(6, toVectorLiteral(vector))
            statement.executeUpdate()
        }
    }

    override suspend fun findSimilar(vector: FloatArray, topK: Int): List<ChatMessage> {
        if (!pgvectorEnabled) {
            return fallback.findSimilar(vector, topK)
        }

        val safeTopK = topK.coerceAtLeast(1)
        connection.prepareStatement(
            """
            SELECT message_id, user_id, role, content, timestamp_epoch_ms
            FROM chat_vectors
            ORDER BY embedding <=> CAST(? AS vector)
            LIMIT ?
            """.trimIndent()
        ).use { statement ->
            statement.setString(1, toVectorLiteral(vector))
            statement.setInt(2, safeTopK)
            statement.executeQuery().use { rs ->
                val result = mutableListOf<ChatMessage>()
                while (rs.next()) {
                    result += ChatMessage(
                        id = rs.getString("message_id"),
                        userId = rs.getString("user_id"),
                        role = rs.getString("role"),
                        content = rs.getString("content"),
                        timestampEpochMs = rs.getLong("timestamp_epoch_ms")
                    )
                }
                return result
            }
        }
    }

    override suspend fun allEmbeddings(): List<Embedding> {
        if (!pgvectorEnabled) {
            return fallback.allEmbeddings()
        }

        connection.prepareStatement(
            "SELECT message_id, embedding::text AS embedding_text FROM chat_vectors"
        ).use { statement ->
            statement.executeQuery().use { rs ->
                val result = mutableListOf<Embedding>()
                while (rs.next()) {
                    val vectorText = rs.getString("embedding_text")
                    result += Embedding(
                        messageId = rs.getString("message_id"),
                        vector = parseVectorText(vectorText)
                    )
                }
                return result
            }
        }
    }

    private fun initializeSchema(strictMode: Boolean): Boolean {
        return try {
            connection.createStatement().use { statement ->
                statement.execute("CREATE EXTENSION IF NOT EXISTS vector")
                statement.execute(
                    """
                    CREATE TABLE IF NOT EXISTS chat_vectors (
                        message_id VARCHAR(64) PRIMARY KEY,
                        user_id VARCHAR(64) NOT NULL,
                        role VARCHAR(32) NOT NULL,
                        content TEXT NOT NULL,
                        timestamp_epoch_ms BIGINT NOT NULL,
                        embedding vector NOT NULL
                    )
                    """.trimIndent()
                )
            }
            true
        } catch (e: Exception) {
            if (strictMode) throw e
            false
        }
    }

    private fun toVectorLiteral(vector: FloatArray): String {
        return vector.joinToString(prefix = "[", postfix = "]") { it.toString() }
    }

    private fun parseVectorText(value: String): FloatArray {
        if (value.isBlank()) return floatArrayOf()
        return value.trim().removePrefix("[").removeSuffix("]")
            .split(",")
            .mapNotNull { it.trim().takeIf(String::isNotBlank)?.toFloatOrNull() }
            .toFloatArray()
    }
}

