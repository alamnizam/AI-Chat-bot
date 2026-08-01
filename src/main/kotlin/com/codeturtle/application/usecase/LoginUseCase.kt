package com.codeturtle.application.usecase

import com.codeturtle.application.service.PasswordHasher
import com.codeturtle.application.service.TokenIssuer
import com.codeturtle.domain.repository.UserRepository

class LoginUseCase(
    private val userRepository: UserRepository,
    private val passwordHasher: PasswordHasher,
    private val tokenIssuer: TokenIssuer
) {
    suspend fun execute(email: String, password: String): String {
        val normalizedEmail = email.trim().lowercase()
        val user = userRepository.findByEmail(normalizedEmail) ?: throw InvalidCredentialsException()
        if (!passwordHasher.matches(password, user.passwordHash)) {
            throw InvalidCredentialsException()
        }
        return tokenIssuer.issue(userId = user.id, role = user.role)
    }
}

