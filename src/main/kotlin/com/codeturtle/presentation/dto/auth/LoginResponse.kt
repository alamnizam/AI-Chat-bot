package com.codeturtle.presentation.dto.auth

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(val token: String)

