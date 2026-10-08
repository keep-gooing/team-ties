package com.oleshchuk.teamties.feature.signup.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAddAlt
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import com.oleshchuk.teamties.core.common.android.locale.languageMenu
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
        languageMenu(context)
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
            .imePadding()
            .padding(horizontal = Dimens.LargePadding, vertical = Dimens.MediumPadding)
            .widthIn(max = Dimens.MaxTextWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.SmallSpace, Alignment.CenterVertically),
    ) {

        val loginState = rememberSaveable { mutableStateOf("") }
        val passwordState = rememberSaveable { mutableStateOf("") }
        val repeatPasswordState = rememberSaveable { mutableStateOf("") }
        val firstNameState = rememberSaveable { mutableStateOf("") }
        val lastNameState = rememberSaveable { mutableStateOf("") }
        val ageState = rememberSaveable { mutableStateOf("") }
        var isPasswordVisible by rememberSaveable { mutableStateOf(false) }
        var isRepeatPasswordVisible by rememberSaveable { mutableStateOf(false) }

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
        val focusManager = LocalFocusManager.current
        val submit = {
            focusManager.clearFocus()
            onAction(SignUpAction.SignUp(accountProvider()))
        }

        SignUpHeader()

        with(uiState) {

            SignUpTextField(
                valueState = loginState,
                inputField = InputField.Login,
                leadingIcon = Icons.Outlined.AlternateEmail,
            )

            SignUpTextField(
                valueState = firstNameState,
                inputField = InputField.FirstName,
                leadingIcon = Icons.Outlined.Person,
                capitalization = KeyboardCapitalization.Words,
            )

            SignUpTextField(
                valueState = lastNameState,
                inputField = InputField.LastName,
                leadingIcon = Icons.Outlined.Badge,
                capitalization = KeyboardCapitalization.Words,
            )

            SignUpTextField(
                valueState = ageState,
                inputField = InputField.Age,
                leadingIcon = Icons.Outlined.Cake,
                keyboardType = KeyboardType.Number,
            )

            SignUpTextField(
                valueState = passwordState,
                inputField = InputField.Password,
                leadingIcon = Icons.Outlined.Lock,
                keyboardType = KeyboardType.Password,
                visualTransformation = passwordTransformation(isPasswordVisible),
                trailingIcon = {
                    PasswordVisibilityToggle(isPasswordVisible) {
                        isPasswordVisible = !isPasswordVisible
                    }
                },
            )

            SignUpTextField(
                valueState = repeatPasswordState,
                inputField = InputField.RepeatPassword,
                leadingIcon = Icons.Outlined.LockReset,
                keyboardType = KeyboardType.Password,
                visualTransformation = passwordTransformation(isRepeatPasswordVisible),
                trailingIcon = {
                    PasswordVisibilityToggle(isRepeatPasswordVisible) {
                        isRepeatPasswordVisible = !isRepeatPasswordVisible
                    }
                },
                imeAction = ImeAction.Done,
                onDone = submit,
            )

            ProgressButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Dimens.SmallSpace),
                fillWidth = true,
                isInProgress = isSignUpInProgress,
                text = stringResource(R.string.signup_create_account),
                onClick = submit,
            )
        }

    }
}

@Composable
private fun SignUpHeader() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(bottom = Dimens.MediumSpace),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(Dimens.HeaderBadgeSize)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
        ) {
            Icon(
                imageVector = Icons.Outlined.PersonAddAlt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(Dimens.HeaderBadgeIconSize),
            )
        }
        Spacer(Modifier.height(Dimens.MediumSpace))
        Text(
            text = stringResource(R.string.signup_header_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(Dimens.TinySpace))
        Text(
            text = stringResource(R.string.signup_header_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PasswordVisibilityToggle(
    isPasswordVisible: Boolean,
    onToggle: () -> Unit,
) {
    IconButton(onClick = onToggle) {
        Icon(
            imageVector = if (isPasswordVisible) {
                Icons.Outlined.VisibilityOff
            } else {
                Icons.Outlined.Visibility
            },
            contentDescription = stringResource(
                if (isPasswordVisible) R.string.signup_hide_password else R.string.signup_show_password
            ),
        )
    }
}

private fun passwordTransformation(isPasswordVisible: Boolean): VisualTransformation {
    return if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation()
}

@Composable
private fun SignUpUiState.SignUpTextField(
    valueState: MutableState<String>,
    inputField: InputField<*>,
    leadingIcon: ImageVector,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    imeAction: ImeAction = ImeAction.Next,
    trailingIcon: (@Composable () -> Unit)? = null,
    onDone: () -> Unit = {},
) {
    OutlinedTextField(
        value = valueState.value,
        onValueChange = {
            valueState.value = it
            onClearError(inputField)
        },
        modifier = Modifier
            .fillMaxWidth()
            .onFocusLost {
                onEnableErrorMessages(inputField)
                onValidate()
            },
        shape = RoundedCornerShape(Dimens.MediumPadding),
        singleLine = true,
        visualTransformation = visualTransformation,
        enabled = !isSignUpInProgress,
        isError = errorMessages.contains(inputField),
        supportingText = errorMessages[inputField]?.let {
            { Text(it) }
        },
        label = { Text(stringProvider.fieldName(inputField)) },
        leadingIcon = { Icon(leadingIcon, contentDescription = null) },
        trailingIcon = trailingIcon,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = capitalization,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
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
