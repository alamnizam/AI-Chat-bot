package com.codeturtle

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.codeturtle.infrastructure.security.JwtSettings
import com.codeturtle.infrastructure.security.JwtTokenIssuer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JwtTokenIssuerTest {
    @Test
    fun `issued token contains expected claims`() {
        val token = JwtTokenIssuer().issue("user-1", "admin")

        val verifier = JWT.require(Algorithm.HMAC256(JwtSettings.secret))
            .withIssuer(JwtSettings.issuer)
            .withAudience(JwtSettings.audience)
            .build()

        val decoded = verifier.verify(token)
        assertEquals("user-1", decoded.subject)
        assertEquals("admin", decoded.getClaim("role").asString())
        assertTrue(decoded.expiresAt.time > System.currentTimeMillis())
    }
}

