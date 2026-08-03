package com.codeturtle.presentation.routing

import com.codeturtle.configure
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
    fun `GET root returns hello world`() = testApplication {
        application { configure() }

        val response = client.get("/")

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("Hello, World!", response.bodyAsText())
    }

    @Test
    fun `GET json serialization endpoint returns hello map`() = testApplication {
        application { configure() }

        val response = client.get("/json/kotlinx-serialization")

        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("hello"))
        assertTrue(response.bodyAsText().contains("world"))
    }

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
    fun `POST chat without userId returns 400 with clear message`() = testApplication {
        application { configure() }

        client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"chat-missing-post@example.com","password":"secret"}""")
        }
        val loginResponse = client.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"chat-missing-post@example.com","password":"secret"}""")
        }
        val token = loginResponse.bodyAsText().substringAfter("\"token\":\"").substringBefore("\"")

        val response = client.post("/chat") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody("""{"content":"hello"}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().contains("Missing userId"))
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

    @Test
    fun `GET chat-history without userId returns 400 with clear message`() = testApplication {
        application { configure() }

        client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"chat-missing-get@example.com","password":"secret"}""")
        }
        val loginResponse = client.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"chat-missing-get@example.com","password":"secret"}""")
        }
        val token = loginResponse.bodyAsText().substringAfter("\"token\":\"").substringBefore("\"")

        val response = client.get("/chat/history") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().contains("Missing userId"))
    }

    @Test
    fun `POST chat with malformed payload returns 400 with clear message`() = testApplication {
        application { configure() }

        client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"chat-malformed@example.com","password":"secret"}""")
        }
        val loginResponse = client.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"chat-malformed@example.com","password":"secret"}""")
        }
        val token = loginResponse.bodyAsText().substringAfter("\"token\":\"").substringBefore("\"")

        val response = client.post("/chat/u-malformed") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody("""{"wrong":"field"}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().isNotBlank())
    }

    @Test
    fun `GET chat-history with invalid limit returns 400 and message`() = testApplication {
        application { configure() }

        client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"chat-limit@example.com","password":"secret"}""")
        }
        val loginResponse = client.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"chat-limit@example.com","password":"secret"}""")
        }
        val token = loginResponse.bodyAsText().substringAfter("\"token\":\"").substringBefore("\"")

        val response = client.get("/chat/u-limit/history?limit=abc") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().contains("Invalid limit value"))
    }
}



