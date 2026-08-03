 package com.codeturtle.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class EmbeddingTest {
    @Test
    fun `equals returns true for same instance`() {
        val embedding = Embedding("m1", floatArrayOf(1f, 2f))
        val sameReference: Any = embedding

        assertTrue(embedding.equals(sameReference))
    }

    @Test
    fun `equals returns false for null`() {
        val embedding = Embedding("m1", floatArrayOf(1f, 2f))

        assertTrue(!embedding.equals(null))
    }

    @Test
    fun `equals returns false for different type`() {
        val embedding = Embedding("m1", floatArrayOf(1f, 2f))

        assertTrue(!embedding.equals("not-an-embedding"))
    }

    @Test
    fun `equals returns false when message id differs`() {
        val left = Embedding("m1", floatArrayOf(1f, 2f))
        val right = Embedding("m2", floatArrayOf(1f, 2f))

        assertNotEquals(left, right)
    }

    @Test
    fun `equals returns false when vector differs`() {
        val left = Embedding("m1", floatArrayOf(1f, 2f))
        val right = Embedding("m1", floatArrayOf(1f, 3f))

        assertNotEquals(left, right)
    }

    @Test
    fun `equals returns true for same id and vector content`() {
        val left = Embedding("m1", floatArrayOf(1f, 2f))
        val right = Embedding("m1", floatArrayOf(1f, 2f))

        assertEquals(left, right)
    }

    @Test
    fun `hashCode is stable for equal embeddings`() {
        val left = Embedding("m1", floatArrayOf(1f, 2f, 3f))
        val right = Embedding("m1", floatArrayOf(1f, 2f, 3f))

        assertEquals(left.hashCode(), right.hashCode())
    }

    @Test
    fun `hashCode differs when vector differs`() {
        val left = Embedding("m1", floatArrayOf(1f, 2f))
        val right = Embedding("m1", floatArrayOf(9f, 9f))

        assertNotEquals(left.hashCode(), right.hashCode())
    }
}

