package com.codeturtle.infrastructure.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.codeturtle.application.service.TokenIssuer
import java.util.Date

class JwtTokenIssuer : TokenIssuer {
    override fun issue(userId: String, role: String): String {
        val now = System.currentTimeMillis()
        val expiresAt = Date(now + 3_600_000)

        return JWT.create()
            .withSubject(userId)
            .withIssuer(JwtSettings.issuer)
            .withAudience(JwtSettings.audience)
            .withClaim("role", role)
            .withExpiresAt(expiresAt)
            .sign(Algorithm.HMAC256(JwtSettings.secret))
    }
}

