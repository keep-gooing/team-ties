package com.oleshchuk.teamties.feature.search.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentSearchesStoreTest {

    private val store = RecentSearchesStore()

    @Test
    fun `newest query comes first and is trimmed`() {
        store.add("login")
        store.add("  release  ")

        assertEquals(listOf("release", "login"), store.queries.value)
    }

    @Test
    fun `repeated query moves to the top instead of duplicating, ignoring case`() {
        store.add("Login")
        store.add("release")
        store.add("login")

        assertEquals(listOf("login", "release"), store.queries.value)
    }

    @Test
    fun `blank queries are ignored`() {
        store.add("   ")

        assertTrue(store.queries.value.isEmpty())
    }

    @Test
    fun `only the five latest queries are kept`() {
        (1..7).forEach { store.add("q$it") }

        assertEquals(listOf("q7", "q6", "q5", "q4", "q3"), store.queries.value)
    }

    @Test
    fun `clear empties the history`() {
        store.add("login")

        store.clear()

        assertTrue(store.queries.value.isEmpty())
    }
}
