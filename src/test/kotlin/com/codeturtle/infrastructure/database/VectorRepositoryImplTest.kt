package com.codeturtle.infrastructure.database

import com.codeturtle.domain.model.ChatMessage
import com.codeturtle.infrastructure.repository.InMemoryVectorRepository
import kotlinx.coroutines.runBlocking
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Statement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class VectorRepositoryImplTest {
    private fun <T> proxy(type: Class<T>, handler: (method: String, args: Array<out Any?>?) -> Any?): T {
        @Suppress("UNCHECKED_CAST")
        return Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, method, args ->
            when (method.name) {
                "toString" -> "${type.simpleName}Proxy"
                "hashCode" -> 0
                "equals" -> false
                else -> handler(method.name, args)
                    ?: when (method.returnType) {
                        java.lang.Boolean.TYPE -> false
                        Integer.TYPE -> 0
                        java.lang.Long.TYPE -> 0L
                        java.lang.Double.TYPE -> 0.0
                        java.lang.Float.TYPE -> 0f
                        java.lang.Short.TYPE -> 0.toShort()
                        java.lang.Byte.TYPE -> 0.toByte()
                        Character.TYPE -> 0.toChar()
                        Void.TYPE -> Unit
                        else -> null
                    }
            }
        } as T
    }

    private fun resultSetProxy(rows: List<Map<String, Any?>>): ResultSet {
        var index = -1
        return proxy(ResultSet::class.java) { method, args ->
            when (method) {
                "next" -> {
                    index += 1
                    index < rows.size
                }
                "getString" -> rows[index][args!![0] as String] as String?
                "getLong" -> (rows[index][args!![0] as String] as Number).toLong()
                "close" -> Unit
                else -> null
            }
        }
    }

    private data class PreparedCall(
        val sqlContains: String,
        val executeUpdateResult: Int = 1,
        val queryRows: List<Map<String, Any?>> = emptyList(),
        val capturedParams: MutableMap<Int, Any?> = mutableMapOf()
    )

    private fun connectionProxy(
        failSchemaInit: Boolean = false,
        calls: MutableList<PreparedCall> = mutableListOf()
    ): Connection {
        val statement = proxy(Statement::class.java) { method, _ ->
            when (method) {
                "execute" -> if (failSchemaInit) throw RuntimeException("schema init fail") else true
                "close" -> Unit
                else -> null
            }
        }

        return proxy(Connection::class.java) { method, args ->
            when (method) {
                "createStatement" -> statement
                "prepareStatement" -> {
                    val sql = args!![0] as String
                    val call = calls.first { sql.contains(it.sqlContains) }
                    proxy(PreparedStatement::class.java) { psMethod, psArgs ->
                        when (psMethod) {
                            "setString" -> {
                                call.capturedParams[psArgs!![0] as Int] = psArgs[1]
                            }
                            "setLong" -> {
                                call.capturedParams[psArgs!![0] as Int] = psArgs[1]
                            }
                            "setInt" -> {
                                call.capturedParams[psArgs!![0] as Int] = psArgs[1]
                            }
                            "executeUpdate" -> call.executeUpdateResult
                            "executeQuery" -> resultSetProxy(call.queryRows)
                            "close" -> Unit
                            else -> null
                        }
                    }
                }
                "close" -> Unit
                else -> null
            }
        }
    }

    @Test
    fun `repository falls back to in-memory behavior when pgvector is unavailable`() = runBlocking {
        val connection = DriverManager.getConnection("jdbc:h2:mem:vector-test;DB_CLOSE_DELAY=-1", "sa", "")
        connection.use {
            val repo = VectorRepositoryImpl(connection = it, fallback = InMemoryVectorRepository())
            val m1 = ChatMessage("m1", "u1", "user", "hello", 1)
            val m2 = ChatMessage("m2", "u1", "assistant", "hi", 2)

            repo.store(m1, floatArrayOf(1f, 0f))
            repo.store(m2, floatArrayOf(0f, 1f))

            val similar = repo.findSimilar(floatArrayOf(1f, 0f), topK = 1)
            val embeddings = repo.allEmbeddings()

            assertEquals(1, similar.size)
            assertEquals("m1", similar.first().id)
            assertEquals(2, embeddings.size)
            assertTrue(embeddings.any { it.messageId == "m1" })
            assertTrue(embeddings.any { it.messageId == "m2" })
        }
    }

    @Test
    fun `repository supports pgvector path for store query and read`() = runBlocking {
        val storeCall = PreparedCall(sqlContains = "INSERT INTO chat_vectors")
        val findCall = PreparedCall(
            sqlContains = "ORDER BY embedding <=>",
            queryRows = listOf(
                mapOf(
                    "message_id" to "m1",
                    "user_id" to "u1",
                    "role" to "assistant",
                    "content" to "hello",
                    "timestamp_epoch_ms" to 42L
                )
            )
        )
        val allEmbeddingsCall = PreparedCall(
            sqlContains = "embedding::text",
            queryRows = listOf(
                mapOf("message_id" to "m-empty", "embedding_text" to "   "),
                mapOf("message_id" to "m-values", "embedding_text" to "[1.0, ,x,2.5]")
            )
        )

        val connection = connectionProxy(calls = mutableListOf(storeCall, findCall, allEmbeddingsCall))
        val repo = VectorRepositoryImpl(connection = connection, strictMode = true)

        val message = ChatMessage("m1", "u1", "user", "question", 7L)
        repo.store(message, floatArrayOf(1f, 2f))
        val similar = repo.findSimilar(floatArrayOf(5f), topK = 0)
        val embeddings = repo.allEmbeddings()

        assertEquals("[1.0, 2.0]", storeCall.capturedParams[6])
        assertEquals("[5.0]", findCall.capturedParams[1])
        assertEquals(1, findCall.capturedParams[2])

        assertEquals(1, similar.size)
        assertEquals("m1", similar.first().id)
        assertEquals("assistant", similar.first().role)

        assertEquals(2, embeddings.size)
        assertTrue(embeddings.first { it.messageId == "m-empty" }.vector.isEmpty())
        val parsed = embeddings.first { it.messageId == "m-values" }.vector
        assertTrue(parsed.contentEquals(floatArrayOf(1f, 2.5f)))
    }

    @Test
    fun `strict mode throws when schema initialization fails`() {
        val connection = connectionProxy(failSchemaInit = true)

        assertFailsWith<RuntimeException> {
            VectorRepositoryImpl(connection = connection, strictMode = true)
        }
    }

    @Test
    fun `default fallback constructor path works`() = runBlocking {
        val connection = DriverManager.getConnection("jdbc:h2:mem:vector-default;DB_CLOSE_DELAY=-1", "sa", "")
        connection.use {
            val repo = VectorRepositoryImpl(connection = it)
            val m = ChatMessage("m-default", "u1", "user", "hello", 1)
            repo.store(m, floatArrayOf(0.1f, 0.2f))
            val embeddings = repo.allEmbeddings()
            assertEquals(1, embeddings.size)
            assertEquals("m-default", embeddings.first().messageId)
        }
    }
}

