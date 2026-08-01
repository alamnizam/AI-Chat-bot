package com.codeturtle

import com.codeturtle.domain.model.User
import com.codeturtle.infrastructure.repository.InMemoryUserRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class UserRepositoryTest {
    @Test
    fun `save and findByEmail round-trip`() = runBlocking {
        val repo = InMemoryUserRepository()
        val user = User(id = "u1", email = "user@example.com", passwordHash = "hash")

        repo.save(user)
        val found = repo.findByEmail("user@example.com")

        assertNotNull(found)
        assertEquals("u1", found.id)
        assertEquals("user@example.com", found.email)
    }
}

