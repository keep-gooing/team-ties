package com.oleshchuk.teamties.feature.signup.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.components.ProgressButton
import com.oleshchuk.teamties.core.theme.modifiers.onFocusLost
import com.oleshchuk.teamties.core.theme.previews.PreviewScreenContent
import com.oleshchuk.teamties.core.theme.previews.ScreenPreview
import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount
import com.oleshchuk.teamties.feature.signup.presentation.resources.SignUpStringProvider
import com.oleshchuk.teamties.feature.signup.presentation.SignUpViewModel.State
import com.oleshchuk.teamties.feature.signup.presentation.resources.SignUpStringProviderImpl
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf

fun ScreenScope.signUpScreen() {
    val viewModel: SignUpViewModel = viewModel()
    toolbar {
        titleRes = R.string.signup_title
    }
    content {
        val state: State by viewModel.stateFlow.collectAsState()
        SignUpContent(state, viewModel::executeAction)
    }
}

@Composable
fun SignUpContent(
    signUpState: State,
    onAction: (SignUpAction) -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.MediumPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace, Alignment.CenterVertically),
    ) {

        val loginState = rememberSaveable { mutableStateOf("") }
        val passwordState = rememberSaveable { mutableStateOf("") }
        val repeatPasswordState = rememberSaveable { mutableStateOf("") }
        val firstNameState = rememberSaveable { mutableStateOf("") }
        val lastNameState = rememberSaveable { mutableStateOf("") }
        val ageState = rememberSaveable { mutableStateOf("") }

        val accountProvider: () -> NewAccount = {
            NewAccount.Default(
                login = loginState.value,
                password = passwordState.value,
                repeatPassword = repeatPasswordState.value,
                firstName = firstNameState.value,
                lastName = lastNameState.value,
                age = ageState.value.toIntOrNull() ?: NewAccount.EMPTY_AGE,
            )
        }

        val originState = rememberUpdatedState(signUpState)
        val accountProviderState = rememberUpdatedState(accountProvider)
        val onActionState = rememberUpdatedState(onAction)
        val uiState = remember {
            SignUpUiState(originState, accountProviderState, onActionState)
        }

        with(uiState) {

            SignUpTextField(
                valueState = loginState,
                inputField = InputField.Login,
            )

            SignUpTextField(
                valueState = firstNameState,
                inputField = InputField.FirstName,
            )

            SignUpTextField(
                valueState = lastNameState,
                inputField = InputField.LastName,
            )

            SignUpTextField(
                valueState = ageState,
                inputField = InputField.Age,
                keyboardType = KeyboardType.Number,
            )

            SignUpTextField(
                valueState = passwordState,
                inputField = InputField.Password,
                visualTransformation = PasswordVisualTransformation(),
            )

            SignUpTextField(
                valueState = repeatPasswordState,
                inputField = InputField.RepeatPassword,
                visualTransformation = PasswordVisualTransformation(),
                imeAction = ImeAction.Done,
            )

            ProgressButton(
                isInProgress = isSignUpInProgress,
                text = stringResource(R.string.signup_create_account),
                onClick = {
                    onAction(SignUpAction.SignUp(accountProvider()))
                }
            )
        }

    }
}

@Composable
private fun SignUpUiState.SignUpTextField(
    valueState: MutableState<String>,
    inputField: InputField<*>,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
) {
    OutlinedTextField(
        value = valueState.value,
        onValueChange = {
            valueState.value = it
            onClearError(inputField)
        },
        modifier = Modifier.onFocusLost {
            onEnableErrorMessages(inputField)
            onValidate()
        },
        singleLine = true,
        visualTransformation = visualTransformation,
        enabled = !isSignUpInProgress,
        isError = errorMessages.contains(inputField),
        supportingText = errorMessages[inputField]?.let {
            { Text(it) }
        },
        label = { Text(stringProvider.fieldName(inputField)) },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction,
        )
    )
}

@ScreenPreview
@Composable
private fun SignUpContentPreview() = PreviewScreenContent {
    Box(Modifier.fillMaxSize()) {
        SignUpContent(PreviewState(SignUpStringProviderImpl(LocalContext.current)))
    }
}

private class PreviewState(
    override val stringProvider: SignUpStringProvider
) : State {
    override val isSignUpInProgress = false
    override val errorMessages: ImmutableMap<InputField<*>, String> = persistentMapOf()
}
