package com.codeturtle.application.usecase

import com.codeturtle.application.service.PasswordHasher
import com.codeturtle.domain.model.User
import com.codeturtle.domain.repository.UserRepository
import java.util.UUID

class RegisterUseCase(
    private val userRepository: UserRepository,
    private val passwordHasher: PasswordHasher
) {
    suspend fun execute(email: String, password: String): User {
        val normalizedEmail = email.trim().lowercase()
        if (normalizedEmail.isBlank() || password.isBlank()) {
            throw IllegalArgumentException("Email and password are required")
        }

        val existing = userRepository.findByEmail(normalizedEmail)
        if (existing != null) {
            throw DuplicateEmailException(normalizedEmail)
        }

        return userRepository.save(
            User(
                id = UUID.randomUUID().toString(),
                email = normalizedEmail,
                passwordHash = passwordHasher.hash(password),
                role = "user"
            )
        )
    }
}

