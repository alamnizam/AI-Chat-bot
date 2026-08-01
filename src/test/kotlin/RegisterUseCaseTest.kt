package com.codeturtle

import com.codeturtle.application.service.PasswordHasher
import com.codeturtle.application.usecase.DuplicateEmailException
import com.codeturtle.application.usecase.RegisterUseCase
import com.codeturtle.infrastructure.repository.InMemoryUserRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RegisterUseCaseTest {
    private class FakeHasher : PasswordHasher {
        override fun hash(raw: String): String = "hashed:$raw"
        override fun matches(raw: String, hash: String): Boolean = hash(raw) == hash
    }

    @Test
    fun `register stores normalized email and hashed password`() {
        runBlocking {
            val repo = InMemoryUserRepository()
            val useCase = RegisterUseCase(repo, FakeHasher())

            val created = useCase.execute("  USER@Example.COM ", "secret")

            assertEquals("user@example.com", created.email)
            assertEquals("hashed:secret", created.passwordHash)
        }
    }

    @Test
    fun `register with duplicate email throws duplicate exception`() {
        runBlocking {
            val repo = InMemoryUserRepository()
            val useCase = RegisterUseCase(repo, FakeHasher())

            useCase.execute("dupe@example.com", "secret")

            assertFailsWith<DuplicateEmailException> {
                useCase.execute("DUPE@example.com", "secret")
            }
        }
    }

    @Test
    fun `register with blank email or password throws bad request`() {
        runBlocking {
            val repo = InMemoryUserRepository()
            val useCase = RegisterUseCase(repo, FakeHasher())

            assertFailsWith<IllegalArgumentException> {
                useCase.execute(" ", "secret")
            }
            assertFailsWith<IllegalArgumentException> {
                useCase.execute("user@example.com", "")
            }
        }
    }
}


