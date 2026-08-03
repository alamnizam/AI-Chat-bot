package com.codeturtle

import com.codeturtle.application.usecase.DuplicateEmailException
import com.codeturtle.application.usecase.InvalidCredentialsException
import com.codeturtle.presentation.plugins.configureHttp
import com.codeturtle.presentation.plugins.configureSerialization
import com.codeturtle.presentation.routing.AdminRoleRequiredException
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.plugins.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.testing.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HttpPluginsTest {

    @Test
    fun `default headers adds X-Engine`() = testApplication {
        application {
            configureSerialization()
            configureHttp()
            routing {
                get("/ok") { call.respondText("ok") }
            }
        }

        val response = client.get("/ok")

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("Ktor", response.headers["X-Engine"])
    }

    @Test
    fun `status pages maps content transformation exception to 400`() = testApplication {
        application {
            configureSerialization()
            configureHttp()
            routing {
                post("/throw/content-transformation") {
                    throw object : ContentTransformationException("invalid payload") {}
                }
            }
        }

        val response = client.post("/throw/content-transformation")

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().contains("Invalid request payload"))
    }

    @Test
    fun `status pages maps bad request exception to 400`() = testApplication {
        application {
            configureSerialization()
            configureHttp()
            routing {
                post("/throw/bad-request") {
                    throw BadRequestException("bad request")
                }
            }
        }

        val response = client.post("/throw/bad-request")

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().contains("Invalid request payload"))
    }

    @Test
    fun `status pages maps illegal argument to 400`() = testApplication {
        application {
            configureSerialization()
            configureHttp()
            routing {
                get("/throw/illegal-argument") {
                    throw IllegalArgumentException("invalid input")
                }
            }
        }

        val response = client.get("/throw/illegal-argument")

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertTrue(response.bodyAsText().contains("invalid input"))
    }

    @Test
    fun `status pages maps duplicate email to 409`() = testApplication {
        application {
            configureSerialization()
            configureHttp()
            routing {
                get("/throw/duplicate-email") {
                    throw DuplicateEmailException("dup@example.com")
                }
            }
        }

        val response = client.get("/throw/duplicate-email")

        assertEquals(HttpStatusCode.Conflict, response.status)
        assertTrue(response.bodyAsText().contains("Email already exists"))
    }

    @Test
    fun `status pages maps invalid credentials to 401`() = testApplication {
        application {
            configureSerialization()
            configureHttp()
            routing {
                get("/throw/invalid-credentials") {
                    throw InvalidCredentialsException()
                }
            }
        }

        val response = client.get("/throw/invalid-credentials")

        assertEquals(HttpStatusCode.Unauthorized, response.status)
        assertTrue(response.bodyAsText().contains("Invalid email or password"))
    }

    @Test
    fun `status pages maps admin role required to 403`() = testApplication {
        application {
            configureSerialization()
            configureHttp()
            routing {
                get("/throw/admin-required") {
                    throw AdminRoleRequiredException()
                }
            }
        }

        val response = client.get("/throw/admin-required")

        assertEquals(HttpStatusCode.Forbidden, response.status)
        assertTrue(response.bodyAsText().contains("Admin role required"))
    }

    @Test
    fun `status pages maps not found to 404`() = testApplication {
        application {
            configureSerialization()
            configureHttp()
            routing {
                get("/throw/not-found") {
                    throw NotFoundException("Resource missing")
                }
            }
        }

        val response = client.get("/throw/not-found")

        assertEquals(HttpStatusCode.NotFound, response.status)
        assertTrue(response.bodyAsText().contains("Resource missing"))
    }

    @Test
    fun `status pages maps unhandled exceptions to 500`() = testApplication {
        application {
            configureSerialization()
            configureHttp()
            routing {
                get("/throw/unhandled") {
                    throw RuntimeException("unexpected")
                }
            }
        }

        val response = client.get("/throw/unhandled")

        assertEquals(HttpStatusCode.InternalServerError, response.status)
        assertTrue(response.bodyAsText().contains("Internal server error"))
    }
}

