package com.codeturtle.application.usecase

import com.codeturtle.domain.model.User
import com.codeturtle.domain.repository.UserRepository

class ListUsersUseCase(private val userRepository: UserRepository) {
    suspend fun execute(): List<User> = userRepository.findAll()
}

