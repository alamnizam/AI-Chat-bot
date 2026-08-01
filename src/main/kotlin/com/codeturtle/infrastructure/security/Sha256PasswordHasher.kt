package com.codeturtle.infrastructure.security

import com.codeturtle.application.service.PasswordHasher
import java.security.MessageDigest

class Sha256PasswordHasher : PasswordHasher {
    override fun hash(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString(separator = "") { "%02x".format(it) }
    }

    override fun matches(raw: String, hash: String): Boolean = hash(raw) == hash
}

