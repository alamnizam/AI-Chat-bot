package com.codeturtle.domain.model

/**
 * Phase 2 scaffold model for DI wiring.
 */
data class User(
    val id: String,
    val email: String,
    val passwordHash: String,
    val role: String = "user"
)

