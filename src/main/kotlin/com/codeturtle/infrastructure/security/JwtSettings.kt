package com.codeturtle.infrastructure.security

object JwtSettings {
    const val audience: String = "jwt-audience"
    const val issuer: String = "https://jwt-provider-domain/"
    const val realm: String = "ktor sample app"
    const val secret: String = "secret"
}

