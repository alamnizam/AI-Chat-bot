package com.codeturtle.presentation.dto.common

import kotlinx.serialization.Serializable

@Serializable
data class Page<T>(
    val content: List<T>,
    val total: Long,
    val page: Int,
    val size: Int
) {
    val totalPages: Int
        get() = ((total + size - 1) / size).toInt()

    val hasNext: Boolean
        get() = page < totalPages - 1

    val hasPrevious: Boolean
        get() = page > 0
}


