package com.oleshchuk.teamties.feature.init.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.reloadableFlow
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
    showKeyFeatureUseCase: ShowKeyFeatureUseCase,
    private val isAuthorizedUseCase: IsAuthorizedUseCase,
    private val router: InitRouter,
) : AbstractViewModel(), WithMviState<InitViewModel.State> {

    private val keyFeatureFlow: Flow<Container<KeyFeature>> = reloadableFlow {
        showKeyFeatureUseCase().collect { result ->
            when (result) {
                is ShowKeyFeatureResult.Show -> emit(result.keyFeature)
                ShowKeyFeatureResult.Skip -> authorize()
            }
        }
    }

    val stateFlow = keyFeatureFlow
        .containerToReducer(::State, State::copy)
        .stateFlow

    fun letsGo() = launch(
        hideProgressPolicy = WithMviState.HideProgressPolicy.OnError,
        action = ::authorize,
    )

    private suspend fun authorize() {
        val isAuthorized = isAuthorizedUseCase()
        if (isAuthorized) {
            // todo: launch main screen
        } else {
            router.launchSignIn()
        }
        awaitCancellation()
    }

    data class State(
        val keyFeature: KeyFeature,
        val isCheckAuthInProgress: Boolean = false,
    )

}
