package com.codeturtle.domain.model

/**
 * Lightweight embedding model keyed by stored chat message id.
 */
data class Embedding(
    val messageId: String,
    val vector: FloatArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Embedding) return false

        return messageId == other.messageId && vector.contentEquals(other.vector)
    }

    override fun hashCode(): Int {
        var result = messageId.hashCode()
        result = 31 * result + vector.contentHashCode()
        return result
    }
}

