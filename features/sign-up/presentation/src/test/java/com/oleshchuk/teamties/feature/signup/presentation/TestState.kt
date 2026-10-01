package com.oleshchuk.teamties.feature.signup.presentation

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.presentation.resources.SignUpStringProvider
import com.oleshchuk.teamties.feature.signup.presentation.SignUpViewModel.State
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf

data class TestState(
    override val stringProvider: SignUpStringProvider,
    override val isSignUpInProgress: Boolean = false,
    override val errorMessages: ImmutableMap<InputField<*>, String> = persistentMapOf(),
) : State
