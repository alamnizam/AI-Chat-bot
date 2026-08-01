package com.codeturtle.application.service

interface TokenIssuer {
    fun issue(userId: String, role: String): String
}

