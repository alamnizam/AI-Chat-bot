package com.codeturtle.presentation.routing

import com.codeturtle.configure
import com.codeturtle.presentation.dto.auth.LoginRequest
import com.codeturtle.presentation.dto.auth.LoginResponse
import com.codeturtle.presentation.dto.auth.RegisterRequest
import com.codeturtle.presentation.dto.auth.RegisterResponse
import io.ktor.client.request.*
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class   AuthRoutesTest {

    @Test
    fun `auth dto data classes expose values`() {
        val registerRequest = RegisterRequest(email = "dto@example.com", password = "p")
        val registerResponse = RegisterResponse(userId = "u1")
        val loginRequest = LoginRequest(email = "dto@example.com", password = "p")
        val loginResponse = LoginResponse(token = "t1")

        assertEquals("dto@example.com", registerRequest.email)
        assertEquals("p", registerRequest.password)
        assertEquals("u1", registerResponse.userId)
        assertEquals("dto@example.com", loginRequest.email)
        assertEquals("p", loginRequest.password)
        assertEquals("t1", loginResponse.token)
    }

    @Test
    fun `POST register returns 201 with user id`() = testApplication {
        application { configure() }

        val response = client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"user1@example.com","password":"secret"}""")
        }

        assertEquals(HttpStatusCode.Created, response.status)
        assertTrue(response.bodyAsText().contains("userId"))
    }

    @Test
    fun `POST login with valid credentials returns JWT token`() = testApplication {
        application { configure() }

        client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"user2@example.com","password":"secret"}""")
        }

        val response = client.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"user2@example.com","password":"secret"}""")
        }

        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("token"))
    }

    @Test
    fun `POST login with wrong password returns 401`() = testApplication {
        application { configure() }

        client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"user3@example.com","password":"secret"}""")
        }

        val response = client.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"user3@example.com","password":"wrong"}""")
        }

        assertEquals(HttpStatusCode.Unauthorized, response.status)
    }

    @Test
    fun `POST register with duplicate email returns 409`() = testApplication {
        application { configure() }

        client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"dup@example.com","password":"secret"}""")
        }

        val response = client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"dup@example.com","password":"secret"}""")
        }

        assertEquals(HttpStatusCode.Conflict, response.status)
    }

    @Test
    fun `POST register with blank password returns 400`() = testApplication {
        application { configure() }

        val response = client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"bad@example.com","password":""}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `POST register with malformed payload returns 400 and message`() = testApplication {
        application { configure() }

        val response = client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"broken@example.com"}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().isNotBlank())
    }

    @Test
    fun `POST login with blank password returns 400 and message`() = testApplication {
        application { configure() }

        val response = client.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"user@example.com","password":""}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().contains("Email and password are required"))
    }
}



