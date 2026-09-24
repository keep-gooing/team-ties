package com.oleshchuk.teamties.core.presentation

import com.oleshchuk.teamties.core.essentials.logger.Logger
import com.oleshchuk.teamties.core.presentation.base.ViewModelMixin
import kotlinx.coroutines.launch
import javax.inject.Inject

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
