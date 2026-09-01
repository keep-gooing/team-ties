package com.oleshchuk.teamties.core.presentation.reducer

import com.oleshchuk.teamties.core.essentials.container.Container
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingCommand
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

interface Reducer<State> {
    val stateFlow: StateFlow<State>
    fun update(transform: (State) -> State)
}

interface ContainerReducer<State> : Reducer<Container<State>> {
    fun updateState(transform: (State) -> State)
}

fun <T, State> Flow<T>.reduceIn(
    scope: CoroutineScope,
    started: SharingStarted,
    initialState: State,
    reduce: suspend (State, T) -> State,
): Reducer<State> = FlowReducer(this, scope, started, initialState, reduce)

fun <T, State> Flow<Container<T>>.reduceContainersIn(
    scope: CoroutineScope,
    started: SharingStarted,
    initialState: suspend (T) -> State,
    nextState: suspend (State, T) -> State,
): ContainerReducer<State> {
    val reducer = reduceIn<Container<T>, Container<State>>(scope, started, Container.Pending) { old, new ->
        when (new) {
            Container.Pending -> Container.Pending
            is Container.Error -> new
            is Container.Success -> {
                val state = if (old is Container.Success) nextState(old.value, new.value) else initialState(new.value)
                Container.Success(state, new.isLoadingInBackground, new.reload)
            }
        }
    }
    return ContainerReducerAdapter(reducer)
}

private class ContainerReducerAdapter<State>(
    private val origin: Reducer<Container<State>>,
) : ContainerReducer<State>, Reducer<Container<State>> by origin {

    override fun updateState(transform: (State) -> State) = origin.update { container ->
        if (container is Container.Success) {
            Container.Success(transform(container.value), container.isLoadingInBackground, container.reload)
        } else {
            container
        }
    }

}

private class FlowReducer<T, State>(
    private val origin: Flow<T>,
    scope: CoroutineScope,
    private val started: SharingStarted,
    private val initialState: State,
    private val reduce: suspend (State, T) -> State,
) : Reducer<State> {

    private val mutableStateFlow = MutableStateFlow(initialState)
    override val stateFlow: StateFlow<State> = mutableStateFlow

    init {
        val start = if (started == SharingStarted.Eagerly) CoroutineStart.DEFAULT else CoroutineStart.UNDISPATCHED
        scope.launch(start = start) {
            started.command(mutableStateFlow.subscriptionCount)
                .distinctUntilChanged()
                .collectLatest { command ->
                    when (command) {
                        SharingCommand.START -> collectOrigin()
                        SharingCommand.STOP -> Unit
                        SharingCommand.STOP_AND_RESET_REPLAY_CACHE -> mutableStateFlow.value = initialState
                    }
                }
        }
    }

    override fun update(transform: (State) -> State) {
        mutableStateFlow.update(transform)
    }

    private suspend fun collectOrigin() {
        origin.collect { value ->
            val newState = reduce(mutableStateFlow.value, value)
            mutableStateFlow.value = newState
        }
    }

}
