package com.codeturtle

import com.codeturtle.application.service.PasswordHasher
import com.codeturtle.application.service.TokenIssuer
import com.codeturtle.application.usecase.InvalidCredentialsException
import com.codeturtle.application.usecase.LoginUseCase
import com.codeturtle.application.usecase.RegisterUseCase
import com.codeturtle.infrastructure.repository.InMemoryUserRepository
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class LoginUseCaseTest {
    private class FakeHasher : PasswordHasher {
        override fun hash(raw: String): String = "hashed:$raw"
        override fun matches(raw: String, hash: String): Boolean = hash(raw) == hash
    }

    private class FakeTokenIssuer : TokenIssuer {
        override fun issue(userId: String, role: String): String = "token-$userId-$role"
    }

    @Test
    fun `login with valid credentials returns token`() {
        runBlocking {
            val repo = InMemoryUserRepository()
            val hasher = FakeHasher()
            RegisterUseCase(repo, hasher).execute("user@example.com", "secret")
            val login = LoginUseCase(repo, hasher, FakeTokenIssuer())

            val token = login.execute("user@example.com", "secret")

            val user = repo.findByEmail("user@example.com")!!
            assertEquals("token-${user.id}-user", token)
        }
    }

    @Test
    fun `login with unknown email throws invalid credentials`() {
        runBlocking {
            val login = LoginUseCase(InMemoryUserRepository(), FakeHasher(), FakeTokenIssuer())

            assertFailsWith<InvalidCredentialsException> {
                login.execute("missing@example.com", "secret")
            }
        }
    }

    @Test
    fun `login with wrong password throws invalid credentials`() {
        runBlocking {
            val repo = InMemoryUserRepository()
            val hasher = FakeHasher()
            RegisterUseCase(repo, hasher).execute("user@example.com", "secret")
            val login = LoginUseCase(repo, hasher, FakeTokenIssuer())

            assertFailsWith<InvalidCredentialsException> {
                login.execute("user@example.com", "wrong")
            }
        }
    }

    @Test
    fun `login with blank email throws illegal argument`() {
        runBlocking {
            val login = LoginUseCase(InMemoryUserRepository(), FakeHasher(), FakeTokenIssuer())

            val ex = assertFailsWith<IllegalArgumentException> {
                login.execute("   ", "secret")
            }

            assertEquals("Email and password are required", ex.message)
        }
    }

    @Test
    fun `login with blank password throws illegal argument`() {
        runBlocking {
            val login = LoginUseCase(InMemoryUserRepository(), FakeHasher(), FakeTokenIssuer())

            val ex = assertFailsWith<IllegalArgumentException> {
                login.execute("user@example.com", "   ")
            }

            assertEquals("Email and password are required", ex.message)
        }
    }
}


