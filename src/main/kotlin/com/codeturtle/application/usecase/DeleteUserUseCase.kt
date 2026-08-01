package com.codeturtle.application.usecase

import com.codeturtle.domain.repository.UserRepository

class DeleteUserUseCase(private val userRepository: UserRepository) {
    suspend fun execute(userId: String): Boolean = userRepository.deleteById(userId)
}

