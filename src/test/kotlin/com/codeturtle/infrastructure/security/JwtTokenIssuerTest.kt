package com.codeturtle.infrastructure.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertNotEquals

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
        assertEquals("access", decoded.getClaim("type").asString())
        assertTrue(decoded.expiresAt.time > System.currentTimeMillis())
    }

    @Test
    fun `access token has correct TTL`() {
        val issueTime = System.currentTimeMillis()
        val token = JwtTokenIssuer().issue("user-1", "admin")

        val verifier = JWT.require(Algorithm.HMAC256(JwtSettings.secret))
            .withIssuer(JwtSettings.issuer)
            .withAudience(JwtSettings.audience)
            .build()

        val decoded = verifier.verify(token)
        val expiresAt = decoded.expiresAt.time
        val ttl = expiresAt - issueTime

        // Should be approximately accessTokenTtlMillis (allowing for small timing differences)
        assertTrue(ttl >= JwtSettings.accessTokenTtlMillis - 1000)
        assertTrue(ttl <= JwtSettings.accessTokenTtlMillis + 1000)
    }

    @Test
    fun `issued refresh token contains expected claims`() {
        val token = JwtTokenIssuer().issueRefreshToken("user-2", "user")

        val verifier = JWT.require(Algorithm.HMAC256(JwtSettings.secret))
            .withIssuer(JwtSettings.issuer)
            .withAudience(JwtSettings.audience)
            .build()

        val decoded = verifier.verify(token)
        assertEquals("user-2", decoded.subject)
        assertEquals("user", decoded.getClaim("role").asString())
        assertEquals("refresh", decoded.getClaim("type").asString())
        assertTrue(decoded.expiresAt.time > System.currentTimeMillis())
    }

    @Test
    fun `refresh token has different TTL than access token`() {
        val issueTime = System.currentTimeMillis()
        val refreshToken = JwtTokenIssuer().issueRefreshToken("user-1", "admin")

        val verifier = JWT.require(Algorithm.HMAC256(JwtSettings.secret))
            .withIssuer(JwtSettings.issuer)
            .withAudience(JwtSettings.audience)
            .build()

        val decoded = verifier.verify(refreshToken)
        val expiresAt = decoded.expiresAt.time
        val ttl = expiresAt - issueTime

        // Refresh token should have longer TTL than access token
        assertTrue(ttl >= JwtSettings.refreshTokenTtlMillis - 1000)
        assertTrue(ttl <= JwtSettings.refreshTokenTtlMillis + 1000)
        assertTrue(JwtSettings.refreshTokenTtlMillis > JwtSettings.accessTokenTtlMillis)
    }

    @Test
    fun `access and refresh tokens are different`() {
        val issuer = JwtTokenIssuer()
        val accessToken = issuer.issue("user-1", "admin")
        val refreshToken = issuer.issueRefreshToken("user-1", "admin")

        assertNotEquals(accessToken, refreshToken)

        val verifier = JWT.require(Algorithm.HMAC256(JwtSettings.secret))
            .withIssuer(JwtSettings.issuer)
            .withAudience(JwtSettings.audience)
            .build()

        val accessDecoded = verifier.verify(accessToken)
        val refreshDecoded = verifier.verify(refreshToken)

        assertEquals("access", accessDecoded.getClaim("type").asString())
        assertEquals("refresh", refreshDecoded.getClaim("type").asString())
    }

    @Test
    fun `token with different roles`() {
        val issuer = JwtTokenIssuer()
        val adminToken = issuer.issue("admin-user", "admin")
        val userToken = issuer.issue("regular-user", "user")

        val verifier = JWT.require(Algorithm.HMAC256(JwtSettings.secret))
            .withIssuer(JwtSettings.issuer)
            .withAudience(JwtSettings.audience)
            .build()

        val adminDecoded = verifier.verify(adminToken)
        val userDecoded = verifier.verify(userToken)

        assertEquals("admin", adminDecoded.getClaim("role").asString())
        assertEquals("user", userDecoded.getClaim("role").asString())
        assertNotEquals(adminToken, userToken)
    }

    @Test
    fun `token with different user IDs`() {
        val issuer = JwtTokenIssuer()
        val token1 = issuer.issue("user-1", "admin")
        val token2 = issuer.issue("user-2", "admin")

        val verifier = JWT.require(Algorithm.HMAC256(JwtSettings.secret))
            .withIssuer(JwtSettings.issuer)
            .withAudience(JwtSettings.audience)
            .build()

        val decoded1 = verifier.verify(token1)
        val decoded2 = verifier.verify(token2)

        assertEquals("user-1", decoded1.subject)
        assertEquals("user-2", decoded2.subject)
        assertNotEquals(token1, token2)
    }

    @Test
    fun `issued token contains issuer and audience`() {
        val token = JwtTokenIssuer().issue("user-1", "admin")

        val verifier = JWT.require(Algorithm.HMAC256(JwtSettings.secret))
            .withIssuer(JwtSettings.issuer)
            .withAudience(JwtSettings.audience)
            .build()

        val decoded = verifier.verify(token)
        assertEquals(JwtSettings.issuer, decoded.issuer)
        assertTrue(decoded.audience.contains(JwtSettings.audience))
    }
}


