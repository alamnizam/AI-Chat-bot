package com.codeturtle.application.usecase

class DuplicateEmailException(email: String) : RuntimeException("Email already exists: $email")
class InvalidCredentialsException : RuntimeException("Invalid email or password")

