package com.oleshchuk.teamties.core.presentation

import com.oleshchuk.teamties.core.essentials.exceptions.handler.ExceptionHandler
import com.oleshchuk.teamties.core.essentials.logger.Logger
import com.oleshchuk.teamties.core.presentation.base.ViewModelMixin
import com.oleshchuk.teamties.core.presentation.base.getMixinState
import kotlinx.coroutines.CompletableDeferred
import javax.inject.Inject

/**
 * A mixin that provides commonly used dependencies required by almost all view-models.
 */
interface WithCommonDependencies : ViewModelMixin {

    /**
     * Get an exception handler instance from Hilt dependency graph.
     */
    val exceptionHandler: ExceptionHandler get() = getMixinState().exceptionHandler

    /**
     * Get a default logger instance from Hilt dependency graph.
     */
    val logger: Logger get() = getMixinState().logger

    /**
     * Await for all dependencies. This method ensures that dependencies
     * are initialized and ready to use. Usage example:
     *
     * ```
     * awaitDependencies()
     * // now all dependencies are 100% available
     * logger.log("hello)
     * ```
     *
     * Usually you don't need to use this method. It is only required in some corner
     * cases where there is uncertainty about initialization order.
     */
    suspend fun awaitDependencies() = with(getAwaitDependenciesState()) {
        completableDeferred.await()
    }

    @Inject
    fun initDependencies(
        logger: Logger,
        exceptionHandler: ExceptionHandler,
    ) {
        getMixinState {
            MixinState(logger, exceptionHandler)
        }
        with(getAwaitDependenciesState()) {
            completableDeferred.complete(Unit)
        }
    }

    private fun getMixinState() = getMixinState<MixinState>()

    private fun getAwaitDependenciesState() = getMixinState(::AwaitDependenciesState)

    private class MixinState(
        val logger: Logger,
        val exceptionHandler: ExceptionHandler,
    )

    private class AwaitDependenciesState(
        val completableDeferred: CompletableDeferred<Unit> = CompletableDeferred()
    )

}
