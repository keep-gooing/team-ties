package com.oleshchuk.teamties.feature.search.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.errorContainer
import com.oleshchuk.teamties.core.essentials.container.pendingContainer
import com.oleshchuk.teamties.core.essentials.container.successContainer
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
) : AbstractViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _results = MutableStateFlow<Container<List<SearchResult>>>(successContainer(emptyList()))
    val results: StateFlow<Container<List<SearchResult>>> = _results

    private var searchJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
        searchJob?.cancel()
        if (newQuery.isBlank()) {
            _results.value = successContainer(emptyList())
            return
        }
        searchJob = coroutineScope.launch {
            delay(300) // debounce
            _results.value = pendingContainer()
            _results.value = try {
                successContainer(searchUseCase(newQuery))
            } catch (e: Exception) {
                errorContainer(e)
            }
        }
    }

    fun openResult(result: SearchResult) = when (result) {
        is SearchResult.TaskResult -> router.openTask(result.taskKey)
        is SearchResult.MessageResult -> router.openMessage(result.roomId, result.eventId)
    }
}
