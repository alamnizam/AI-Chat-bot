package com.codeturtle.infrastructure.security

import io.ktor.server.config.*

object JwtSettings {
    @Volatile
    var audience: String = "codeturtle-chatbot"
        private set

    @Volatile
    var issuer: String = "https://codeturtle.com"
        private set

    @Volatile
    var realm: String = "chatbot"
        private set

    @Volatile
    var secret: String = System.getenv("JWT_SECRET")?.takeIf { it.isNotBlank() } ?: "secret"
        private set

    @Volatile
    var accessTokenTtlMillis: Long = 3_600_000L
        private set

    @Volatile
    var refreshTokenTtlMillis: Long = 604_800_000L
        private set

    fun load(config: ApplicationConfig) {
        val configuredSecret = config.propertyOrNull("jwt.secret")?.getString()?.trim()
        val envSecret = System.getenv("JWT_SECRET")?.trim()
        secret = configuredSecret
            ?.takeIf { it.isNotBlank() }
            ?: envSecret?.takeIf { it.isNotBlank() }
            ?: secret

        issuer = config.propertyOrNull("jwt.issuer")?.getString()?.trim()?.takeIf { it.isNotBlank() } ?: issuer
        audience = config.propertyOrNull("jwt.audience")?.getString()?.trim()?.takeIf { it.isNotBlank() } ?: audience
        realm = config.propertyOrNull("jwt.realm")?.getString()?.trim()?.takeIf { it.isNotBlank() } ?: realm

        val accessHours = config.propertyOrNull("jwt.accessTokenTtlHours")?.getString()?.toLongOrNull() ?: 1L
        val refreshDays = config.propertyOrNull("jwt.refreshTokenTtlDays")?.getString()?.toLongOrNull() ?: 7L
        accessTokenTtlMillis = accessHours.coerceAtLeast(1L) * 3_600_000L
        refreshTokenTtlMillis = refreshDays.coerceAtLeast(1L) * 86_400_000L
    }
}
