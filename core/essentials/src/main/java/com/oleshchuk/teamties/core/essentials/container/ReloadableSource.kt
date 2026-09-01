package com.oleshchuk.teamties.core.essentials.container

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReloadableSource<T>(
    private val cacheTimeoutMillis: Long = DEFAULT_CACHE_TIMEOUT_MILLIS,
    scope: CoroutineScope? = null,
    private val loader: suspend FlowCollector<T>.() -> Unit,
) {

    private val scope: CoroutineScope by lazy {
        scope ?: CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    }

    private val state = MutableStateFlow<Container<T>?>(null)
    private val lock = Any()
    private var subscribers = 0
    private var loadJob: Job? = null
    private var expireJob: Job? = null

    fun listen(): Flow<Container<T>> = flow {
        subscribe()
        try {
            emitAll(state.filterNotNull().map { it.withReload(::reload) })
        } finally {
            unsubscribe()
        }
    }

    fun currentValue(): Container<T> = state.value ?: Container.Pending

    fun reload(silently: Boolean = false) {
        synchronized(lock) { startLoad(silently) }
    }

    fun set(container: Container<T>) {
        synchronized(lock) {
            loadJob?.cancel()
            state.value = container
        }
    }

    fun updateIfSuccess(transform: (T) -> T) {
        state.update { container ->
            if (container is Container.Success) {
                Container.Success(transform(container.value), container.isLoadingInBackground)
            } else {
                container
            }
        }
    }

    private fun subscribe() = synchronized(lock) {
        subscribers++
        expireJob?.cancel()
        expireJob = null
        if (state.value == null && loadJob?.isActive != true) startLoad(silently = false)
    }

    private fun unsubscribe() = synchronized(lock) {
        subscribers--
        if (subscribers == 0) {
            expireJob = scope.launch {
                delay(cacheTimeoutMillis)
                synchronized(lock) {
                    if (subscribers == 0) {
                        loadJob?.cancel()
                        state.value = null
                    }
                }
            }
        }
    }

    private fun startLoad(silently: Boolean) {
        loadJob?.cancel()
        val current = state.value
        state.value = if (silently && current is Container.Success) {
            Container.Success(current.value, isLoadingInBackground = true)
        } else {
            Container.Pending
        }
        loadJob = scope.launch {
            try {
                FlowCollector<T> { value -> state.value = Container.Success(value) }.loader()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.value = Container.Error(e)
            }
        }
    }

    companion object {
        const val DEFAULT_CACHE_TIMEOUT_MILLIS = 1000L
    }

}

fun <T> reloadableFlow(loader: suspend FlowCollector<T>.() -> Unit): Flow<Container<T>> =
    ReloadableSource(loader = loader).listen()
