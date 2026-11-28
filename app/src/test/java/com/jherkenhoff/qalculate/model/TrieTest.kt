package com.jherkenhoff.qalculate.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrieTest {

    private fun trieOf(vararg entries: Pair<String, Int>): Trie<Int> =
        MutableTrie<Int>().apply { entries.forEach { (key, value) -> insert(key, value) } }

    private fun Trie<Int>.values(key: String) = search(key).map { it.value }

    // Search

    @Test
    fun `Should return empty list from an empty trie`() {
        val trie = trieOf()

        assertTrue(trie.search("searchstring").isEmpty())
    }

    @Test
    fun `Should return only matching nodes for a prefix`() {
        val trie = trieOf("house" to 2, "cat" to 3, "car" to 4)

        assertEquals(setOf(3, 4), trie.values("ca").toSet())
    }

    @Test
    fun `Exact match should return the node with matchDepth zero`() {
        val trie = trieOf("house" to 2, "cat" to 3, "car" to 4)

        val results = trie.search("car")

        assertEquals(1, results.size)
        assertEquals(4, results[0].value)
        assertEquals(0, results[0].matchDepth)
    }

    @Test
    fun `Should return empty list when no key starts with the search key`() {
        val trie = trieOf("house" to 2, "cat" to 3, "car" to 4)

        assertTrue(trie.search("d").isEmpty())
        assertTrue(trie.search("catfish").isEmpty())
    }

    @Test
    fun `Search should be case-sensitive`() {
        val trie = trieOf("Car" to 1)

        assertTrue(trie.search("car").isEmpty())
        assertEquals(listOf(1), trie.values("Car"))
    }

    @Test
    fun `Key itself being a prefix should match alongside longer keys`() {
        val trie = trieOf("car" to 1, "carbon" to 2)

        val results = trie.search("car")

        // matchDepth is the number of characters beyond the searched prefix
        assertEquals(mapOf(1 to 0, 2 to 3), results.associate { it.value to it.matchDepth })
    }

    @Test
    fun `matchDepth should equal the length of the key beyond the searched prefix`() {
        val trie = trieOf("cat" to 1, "carbon" to 2, "car" to 3)

        val results = trie.search("c")

        assertEquals(mapOf(1 to 2, 2 to 5, 3 to 2), results.associate { it.value to it.matchDepth })
    }

    @Test
    fun `Multiple values inserted under one key should all be returned`() {
        val trie = trieOf("car" to 1, "car" to 2)

        assertEquals(setOf(1, 2), trie.values("car").toSet())
    }

    @Test
    fun `Searching an empty key should return every inserted value`() {
        val trie = trieOf("house" to 1, "cat" to 2)

        assertEquals(setOf(1, 2), trie.values("").toSet())
    }

    @Test
    fun `Value inserted under an empty key should only match an empty search`() {
        val trie = trieOf("" to 0, "cat" to 1)

        assertEquals(listOf(0, 1), trie.values(""))
        assertTrue(trie.search("c").all { it.value != 0 })
    }
}
