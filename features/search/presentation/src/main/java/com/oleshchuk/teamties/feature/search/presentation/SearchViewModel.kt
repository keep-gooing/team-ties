package com.oleshchuk.teamties.feature.search.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.pendingContainer
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.coroutines.containerCatching
import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import com.oleshchuk.teamties.feature.search.domain.SearchUseCase
import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchUseCase: SearchUseCase,
    private val router: SearchRouter,
    private val recentSearches: RecentSearchesStore,
) : AbstractViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _scope = MutableStateFlow(SearchScope.ALL)
    val scope: StateFlow<SearchScope> = _scope

    private val _results = MutableStateFlow<Container<List<SearchResult>>>(successContainer(emptyList()))
    val results: StateFlow<Container<List<SearchResult>>> = _results

    val recentQueries: StateFlow<List<String>> = recentSearches.queries

    private var searchJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
        searchJob?.cancel()
        if (newQuery.isBlank()) {
            _results.value = successContainer(emptyList())
            return
        }
        searchJob = coroutineScope.launch {
            delay(300)
            _results.value = pendingContainer()
            _results.value = containerCatching { searchUseCase(newQuery) }
        }
    }

    fun onScopeChange(scope: SearchScope) {
        _scope.value = scope
    }

    fun onSuggestionClick(suggestion: String) {
        onQueryChange(suggestion)
        recentSearches.add(suggestion)
    }

    fun onSubmit() {
        recentSearches.add(_query.value)
    }

    fun clearRecent() {
        recentSearches.clear()
    }

    fun openResult(result: SearchResult) {
        recentSearches.add(_query.value)
        when (result) {
            is SearchResult.TaskResult -> router.openTask(result.taskKey)
            is SearchResult.MessageResult -> router.openMessage(result.chatId, result.chatTitle)
        }
    }

    fun runHelpAction(action: HelpAction) {
        recentSearches.add(_query.value)
        when (action) {
            HelpAction.OPEN_TASKS -> router.launchTasks()
            HelpAction.CREATE_TASK -> router.launchCreateTask()
            HelpAction.OPEN_CHATS -> router.launchChats()
            HelpAction.OPEN_DIRECTORY -> router.launchDirectory()
            HelpAction.OPEN_CALENDAR -> router.launchCalendar()
        }
    }
}
