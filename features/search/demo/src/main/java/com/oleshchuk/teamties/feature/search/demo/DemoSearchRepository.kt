package com.oleshchuk.teamties.feature.search.demo

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult
import com.oleshchuk.teamties.feature.search.domain.repositories.SearchRepository
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DemoSearchRepository @Inject constructor() : SearchRepository {

    private val all: List<SearchResult> = listOf(
        SearchResult.TaskResult(Id("PROJ-1"), "PROJ-1 — Fix login bug", "In Progress", "PROJ-1", "https://example.atlassian.net/browse/PROJ-1"),
        SearchResult.TaskResult(Id("PROJ-7"), "PROJ-7 — Login analytics", "To Do", "PROJ-7", "https://example.atlassian.net/browse/PROJ-7"),
        SearchResult.MessageResult(Id("\$e1"), "@alice:localhost", "the login screen is broken again", Id("!room1:localhost"), Id("\$e1")),
        SearchResult.MessageResult(Id("\$e2"), "@bob:localhost", "let's sync on the release", Id("!room2:localhost"), Id("\$e2")),
    )

    override suspend fun search(query: String): List<SearchResult> {
        delay(500)
        val q = query.trim()
        return all.filter { it.title.contains(q, ignoreCase = true) || it.subtitle.contains(q, ignoreCase = true) }
    }

}
