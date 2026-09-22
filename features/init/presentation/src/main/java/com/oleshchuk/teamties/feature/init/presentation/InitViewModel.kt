package com.oleshchuk.teamties.feature.init.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.reloadableFlow
import com.oleshchuk.teamties.core.essentials.exceptions.handler.ExceptionHandler
import com.oleshchuk.teamties.core.essentials.logger.Logger
import com.oleshchuk.teamties.core.presentation.WithMviState
import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import com.oleshchuk.teamties.feature.init.domain.IsAuthorizedUseCase
import com.oleshchuk.teamties.feature.init.domain.ShowKeyFeatureUseCase
import com.oleshchuk.teamties.feature.init.domain.entities.KeyFeature
import com.oleshchuk.teamties.feature.init.domain.entities.ShowKeyFeatureResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class InitViewModel @Inject constructor(
    private val showKeyFeatureUseCase: ShowKeyFeatureUseCase,
    private val isAuthorizedUseCase: IsAuthorizedUseCase,
    private val router: InitRouter,
) : AbstractViewModel(), WithMviState<InitViewModel.State> {

    @Inject
    override fun initDependencies(
        logger: Logger,
        exceptionHandler: ExceptionHandler,
    ) {
        super.initDependencies(logger, exceptionHandler)
    }

    private val keyFeatureFlow: Flow<Container<KeyFeature>> = reloadableFlow {
        showKeyFeatureUseCase().collect { result ->
            when (result) {
                is ShowKeyFeatureResult.Show -> emit(result.keyFeature)
                ShowKeyFeatureResult.Skip -> authorize()
            }
        }
    }

    val stateFlow = keyFeatureFlow
        .containerToReducer(
            initialState = { keyFeature, isProgress ->
                State(keyFeature, isProgress)
            },
        ) { _, keyFeature, isProgress ->
            State(keyFeature, isProgress)
        }
        .stateFlow

    fun letsGo() {
        if (progressStateFlow.value) return
        launch(
            hideProgressPolicy = WithMviState.HideProgressPolicy.OnError,
            action = ::authorize,
        )
    }

    private suspend fun authorize() {
        awaitDependencies()
        val isAuthorized = isAuthorizedUseCase()
        if (isAuthorized) {
            router.launchChats()
        } else {
            router.launchSignIn()
        }
    }

    data class State(
        val keyFeature: KeyFeature,
        val isCheckAuthInProgress: Boolean = false,
    )

}
