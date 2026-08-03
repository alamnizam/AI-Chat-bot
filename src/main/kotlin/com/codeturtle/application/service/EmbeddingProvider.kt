package com.codeturtle.application.service

interface EmbeddingProvider {
    suspend fun embed(text: String): FloatArray
}

