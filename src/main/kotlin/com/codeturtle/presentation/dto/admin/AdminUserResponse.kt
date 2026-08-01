package com.codeturtle.presentation.dto.admin

import kotlinx.serialization.Serializable

@Serializable
data class AdminUserResponse(val id: String, val email: String, val role: String)

