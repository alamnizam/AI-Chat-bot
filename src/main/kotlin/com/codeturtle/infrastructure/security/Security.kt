package com.codeturtle.infrastructure.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*

fun Application.configureSecurity() {
    JwtSettings.load(environment.config)

    authentication {
        jwt("auth-jwt") {
            realm = JwtSettings.realm
            verifier(
                JWT
                    .require(Algorithm.HMAC256(JwtSettings.secret))
                    .withAudience(JwtSettings.audience)
                    .withIssuer(JwtSettings.issuer)
                    .build()
            )
            validate { credential ->
                if (credential.payload.audience.contains(JwtSettings.audience)) JWTPrincipal(credential.payload) else null
            }
        }
    }
}

