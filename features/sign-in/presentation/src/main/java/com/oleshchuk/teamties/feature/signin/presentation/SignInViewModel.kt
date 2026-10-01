package com.oleshchuk.teamties.feature.signin.presentation

import com.oleshchuk.teamties.core.presentation.reducer.Reducer
import com.oleshchuk.teamties.core.presentation.WithMviState
import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import com.oleshchuk.teamties.feature.signin.domain.SignInUseCase
import com.oleshchuk.teamties.feature.signin.domain.entities.Credentials
import com.oleshchuk.teamties.feature.signin.domain.entities.InputField
import com.oleshchuk.teamties.feature.signin.domain.exceptions.EmptyFieldException
import com.oleshchuk.teamties.feature.signin.presentation.resources.SignInStringProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class SignInViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
    private val router: SignInRouter,
    private val signInStringProvider: SignInStringProvider,
) : AbstractViewModel(), WithMviState<SignInViewModel.State> {

    private val reducer: Reducer<State> = createReducer(
        initialState = State(),
        nextState = State::copy,
    )
    val stateFlow: StateFlow<State> = reducer.stateFlow

    fun onLaunchTermsAndConditions() = router.launchTermsAndConditions()
    fun onLaunchPrivacyPolicy() = router.launchPrivacyPolicy()
    fun onLaunchSignUp() = router.launchSignUp()

    fun signIn(credentials: Credentials) = launch {
        try {
            signInUseCase.invoke(credentials)
            router.launchMain()
        } catch (e: EmptyFieldException) {
            showEmptyFieldErrorMessage(e.inputField)
        }
    }

    fun clearErrorMessages() {
        reducer.update { it.copy(emptyFieldError = null) }
    }

    private fun showEmptyFieldErrorMessage(field: InputField) {
        val emptyErrorMessage = signInStringProvider.emptyFieldError(field)
        val emptyFieldError = EmptyFieldError(field, emptyErrorMessage)
        reducer.update { it.copy(emptyFieldError = emptyFieldError) }
    }

    data class State(
        val isLoginInProgress: Boolean = false,
        val emptyFieldError: EmptyFieldError? = null,
    )

    data class EmptyFieldError(
        val field: InputField,
        val message: String,
    )

}
