package com.codeturtle.presentation.routing

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.codeturtle.configure
import com.codeturtle.presentation.dto.admin.AdminUserResponse
import com.codeturtle.infrastructure.security.JwtSettings
import io.ktor.client.request.delete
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

class AdminRoutesTest {
    @Test
    fun `admin dto data class exposes values`() {
        val dto = AdminUserResponse(id = "u1", email = "admin@example.com", role = "admin")
        assertEquals("u1", dto.id)
        assertEquals("admin@example.com", dto.email)
        assertEquals("admin", dto.role)
    }

    private fun token(role: String): String {
        return JWT.create()
            .withSubject("admin-test-user")
            .withIssuer(JwtSettings.issuer)
            .withAudience(JwtSettings.audience)
            .withClaim("role", role)
            .sign(Algorithm.HMAC256(JwtSettings.secret))
    }

    @Test
    fun `GET admin-users with admin JWT returns user list`() = testApplication {
        application { configure() }

        client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"a1@example.com","password":"secret"}""")
        }

        val response = client.get("/admin/users") {
            header(HttpHeaders.Authorization, "Bearer ${token("admin")}")
        }

        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("a1@example.com"))
    }

    @Test
    fun `GET admin-users with user JWT returns 403`() = testApplication {
        application { configure() }

        val response = client.get("/admin/users") {
            header(HttpHeaders.Authorization, "Bearer ${token("user")}")
        }

        assertEquals(HttpStatusCode.Forbidden, response.status)
    }

    @Test
    fun `DELETE admin-users-id with admin JWT deletes user`() = testApplication {
        application { configure() }

        val registerResponse = client.post("/auth/register") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"to-delete@example.com","password":"secret"}""")
        }
        val userId = registerResponse.bodyAsText().substringAfter("\"userId\":\"").substringBefore("\"")

        val deleteResponse = client.delete("/admin/users/$userId") {
            header(HttpHeaders.Authorization, "Bearer ${token("admin")}")
        }

        assertEquals(HttpStatusCode.NoContent, deleteResponse.status)

        val listResponse = client.get("/admin/users") {
            header(HttpHeaders.Authorization, "Bearer ${token("admin")}")
        }
        assertTrue(!listResponse.bodyAsText().contains("to-delete@example.com"))
    }

    @Test
    fun `DELETE admin-users-id with user JWT returns 403`() = testApplication {
        application { configure() }

        val response = client.delete("/admin/users/any-id") {
            header(HttpHeaders.Authorization, "Bearer ${token("user")}")
        }

        assertEquals(HttpStatusCode.Forbidden, response.status)
    }

    @Test
    fun `DELETE admin-users-id with admin JWT for unknown user returns 404`() = testApplication {
        application { configure() }

        val response = client.delete("/admin/users/not-found") {
            header(HttpHeaders.Authorization, "Bearer ${token("admin")}")
        }

        assertEquals(HttpStatusCode.NotFound, response.status)
        assertTrue(response.bodyAsText().contains("User not found"))
    }
}


