package com.codeturtle.infrastructure.repository

import com.codeturtle.domain.model.User
import com.codeturtle.domain.repository.UserRepository
import java.util.concurrent.ConcurrentHashMap

class InMemoryUserRepository : UserRepository {
    private val usersByEmail = ConcurrentHashMap<String, User>()

    override suspend fun findByEmail(email: String): User? = usersByEmail[email]

    override suspend fun save(user: User): User {
        usersByEmail[user.email] = user
        return user
    }
}

