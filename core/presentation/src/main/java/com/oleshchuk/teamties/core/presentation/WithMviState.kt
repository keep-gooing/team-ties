package com.oleshchuk.teamties.core.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.combineContainers
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.presentation.base.ViewModelMixin
import com.oleshchuk.teamties.core.presentation.base.getMixinState
import com.oleshchuk.teamties.core.presentation.reducer.ContainerReducer
import com.oleshchuk.teamties.core.presentation.reducer.Reducer
import com.oleshchuk.teamties.core.presentation.reducer.reduceContainersIn
import com.oleshchuk.teamties.core.presentation.reducer.reduceIn
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * A mixin that provides a common methods for managing MVI state.
 */
interface WithMviState<State> : ViewModelMixin, WithCommonDependencies {

    enum class HideProgressPolicy {
        OnFinally,
        OnError,
    }

    val reducerSharingStarted: SharingStarted
        get() = SharingStarted.WhileSubscribed(stopTimeoutMillis = 1000, replayExpirationMillis = 0)

    /**
     * A separate flow containing the current progress indicator status. This
     * status is changed by [launch] call upon executing async actions.
     */
    val progressStateFlow: StateFlow<Boolean> get() = getMixinState().progressStateFlow

    /**
     * Create a reducer for the origin flow. The created reducer includes
     * a progress status from [progressStateFlow], along with data from the origin flow.
     * May be useful if you want to include the progress status into a state class.
     */
    fun <T> Flow<Container<T>>.containerToReducer(
        initialState: suspend (T, Boolean) -> State,
        nextState: suspend (State, T, Boolean) -> State,
    ): ContainerReducer<State> {
        return combineContainers(this, progressStateFlow.map(::successContainer)) { value, isProgress -> value to isProgress }
            .reduceContainersIn(
                scope = coroutineScope,
                started = reducerSharingStarted,
                initialState = { (value, isProgress) -> initialState(value, isProgress) },
                nextState = { state, (value, isProgress) -> nextState(state, value, isProgress) },
            )
    }

    fun <T, S> Flow<Container<T>>.toReducer(
        initialState: suspend (T) -> S,
        nextState: suspend (S, T) -> S,
    ): ContainerReducer<S> {
        return reduceContainersIn(coroutineScope, reducerSharingStarted, initialState, nextState)
    }

    fun <A, B, S> combineToReducer(
        first: Flow<Container<A>>,
        second: Flow<Container<B>>,
        initialState: suspend (A, B) -> S,
        nextState: suspend (S, A, B) -> S,
    ): ContainerReducer<S> {
        return combineContainers(first, second) { a, b -> a to b }
            .reduceContainersIn(
                scope = coroutineScope,
                started = reducerSharingStarted,
                initialState = { (a, b) -> initialState(a, b) },
                nextState = { state, (a, b) -> nextState(state, a, b) },
            )
    }

    /**
     * Create a reducer using a progress status from [progressStateFlow] without
     * any additional external state.
     */
    fun createReducer(
        initialState: State,
        nextState: suspend (State, Boolean) -> State,
    ): Reducer<State> {
        return progressStateFlow.reduceIn(coroutineScope, reducerSharingStarted, initialState, nextState)
    }

    /**
     * Execute an async action, tracking its progress, and handling errors.
     */
    fun launch(
        hideProgressPolicy: HideProgressPolicy = HideProgressPolicy.OnFinally,
        action: suspend () -> Unit,
    ) {
        coroutineScope.launch {
            try {
                updateProgress(true)
                action()
            } catch (exception: Exception) {
                ensureActive()
                if (hideProgressPolicy == HideProgressPolicy.OnError) updateProgress(false)
                exceptionHandler.handleException(exception)
                logger.e(exception)
            } finally {
                if (hideProgressPolicy == HideProgressPolicy.OnFinally) updateProgress(false)
            }
        }
    }

    private fun getMixinState() = getMixinState(::MixinState)

    private fun updateProgress(value: Boolean) = with(getMixinState()) {
        progressStateFlow.value = value
    }

    private class MixinState(
        val progressStateFlow: MutableStateFlow<Boolean> = MutableStateFlow(false)
    )

}
