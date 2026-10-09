package com.oleshchuk.teamties.feature.search.presentation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecentSearchesStore @Inject constructor() {

    private val _queries = MutableStateFlow<List<String>>(emptyList())
    val queries: StateFlow<List<String>> = _queries

    fun add(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        _queries.value = (listOf(trimmed) + _queries.value.filterNot { it.equals(trimmed, ignoreCase = true) })
            .take(MAX_SIZE)
    }

    fun clear() {
        _queries.value = emptyList()
    }

    private companion object {
        const val MAX_SIZE = 5
    }
}
