package com.oleshchuk.teamties.core.presentation

import com.oleshchuk.teamties.core.essentials.logger.Logger
import com.oleshchuk.teamties.core.presentation.base.ViewModelMixin
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * A mixin that provides [onInitialized] callback for any view-model.
 *
 * Each view-model that wants to be notified about its creation, can
 * implement this mixin and override [onInitialized] callback.
 */
interface WithInitCallback : ViewModelMixin {

    @Inject
    fun initializeViewModel(
        logger: Logger
    ) {
        logger.d("ViewModel '${this::class.simpleName}' is initialized")
        coroutineScope.launch {
            if (this@WithInitCallback is WithCommonDependencies) {
                awaitDependencies()
            }
            onInitialized()
        }
    }

    suspend fun onInitialized()

}
