package com.codeturtle

import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChatRoutesTest {
    @Test
    fun `POST chat without JWT returns 401`() = testApplication {
        application { configure() }

        val response = client.post("/chat/u1") {
            contentType(ContentType.Application.Json)
            setBody("""{"content":"hello"}""")
        }

        assertEquals(HttpStatusCode.Unauthorized, response.status)
    }

    @Test
    fun `POST chat sends message and returns reply payload`() = testApplication {
        application { configure() }

        client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"chat2@example.com","password":"secret"}""")
        }
        val loginResponse = client.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"chat2@example.com","password":"secret"}""")
        }
        val token = loginResponse.bodyAsText().substringAfter("\"token\":\"").substringBefore("\"")

        val response = client.post("/chat/u-chat") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody("""{"content":"hello"}""")
        }

        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("hello"))
    }

    @Test
    fun `GET chat-history returns stored messages`() = testApplication {
        application { configure() }

        client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"chat3@example.com","password":"secret"}""")
        }
        val loginResponse = client.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"chat3@example.com","password":"secret"}""")
        }
        val token = loginResponse.bodyAsText().substringAfter("\"token\":\"").substringBefore("\"")

        client.post("/chat/u-history") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody("""{"content":"first"}""")
        }

        val history = client.get("/chat/u-history/history") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }

        assertEquals(HttpStatusCode.OK, history.status)
        assertTrue(history.bodyAsText().contains("first"))
    }
}


