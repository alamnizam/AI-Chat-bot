package com.codeturtle.infrastructure.security

import com.codeturtle.configure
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

class JwtAuthTest {
    @Test
    fun `chat endpoint rejects missing token and accepts valid token`() = testApplication {
        application { configure() }

        val unauthorized = client.post("/chat/u-auth") {
            contentType(ContentType.Application.Json)
            setBody("""{"content":"hello"}""")
        }
        assertEquals(HttpStatusCode.Unauthorized, unauthorized.status)

        client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"jwt@example.com","password":"secret"}""")
        }
        val login = client.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"jwt@example.com","password":"secret"}""")
        }
        val token = login.bodyAsText().substringAfter("\"token\":\"").substringBefore("\"")

        val authorized = client.post("/chat/u-auth") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody("""{"content":"hello"}""")
        }
        assertEquals(HttpStatusCode.OK, authorized.status)
    }
}


