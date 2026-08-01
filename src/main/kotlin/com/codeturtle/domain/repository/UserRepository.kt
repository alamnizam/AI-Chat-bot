package com.codeturtle.domain.repository

import com.codeturtle.domain.model.User

interface UserRepository {
    suspend fun findByEmail(email: String): User?
    suspend fun save(user: User): User
}

