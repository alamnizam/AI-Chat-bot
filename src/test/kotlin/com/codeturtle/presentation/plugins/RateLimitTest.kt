package com.codeturtle.presentation.plugins

import com.codeturtle.configure
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertTrue

class RateLimitTest {
    @Test
    fun `root endpoint eventually returns 429 when burst exceeds bucket`() = testApplication {
        application { configure() }

        val statuses = (1..130).map { client.get("/").status }

        assertTrue(
            statuses.any { it == HttpStatusCode.TooManyRequests },
            "Expected at least one 429 response when sending a burst of 130 requests"
        )
    }
}


