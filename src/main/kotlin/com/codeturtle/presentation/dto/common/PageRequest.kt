package com.codeturtle.presentation.dto.common

import kotlinx.serialization.Serializable

@Serializable
data class PageRequest(
    val page: Int = 0,
    val size: Int = 20
) {
    init {
        require(page >= 0) { "page must be >= 0" }
        require(size > 0) { "size must be > 0" }
        require(size <= 100) { "size must be <= 100" }
    }
}

