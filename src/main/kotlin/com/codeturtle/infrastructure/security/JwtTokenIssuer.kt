package com.codeturtle.infrastructure.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.codeturtle.application.service.TokenIssuer
import java.util.Date

class JwtTokenIssuer : TokenIssuer {
    override fun issue(userId: String, role: String): String {
        return issueToken(userId = userId, role = role, ttlMillis = JwtSettings.accessTokenTtlMillis, tokenType = "access")
    }

    fun issueRefreshToken(userId: String, role: String): String {
        return issueToken(userId = userId, role = role, ttlMillis = JwtSettings.refreshTokenTtlMillis, tokenType = "refresh")
    }

    private fun issueToken(userId: String, role: String, ttlMillis: Long, tokenType: String): String {
        val now = System.currentTimeMillis()
        val expiresAt = Date(now + ttlMillis)

        return JWT.create()
            .withSubject(userId)
            .withIssuer(JwtSettings.issuer)
            .withAudience(JwtSettings.audience)
            .withClaim("role", role)
            .withClaim("type", tokenType)
            .withExpiresAt(expiresAt)
            .sign(Algorithm.HMAC256(JwtSettings.secret))
    }
}

