package com.oleshchuk.teamties.feature.signin.presentation

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.MediumVerticalSpace
import com.oleshchuk.teamties.core.theme.components.ProgressButton
import com.oleshchuk.teamties.core.theme.previews.PreviewScreenContent
import com.oleshchuk.teamties.core.theme.previews.ScreenPreview
import com.oleshchuk.teamties.feature.signin.domain.entities.Credentials
import com.oleshchuk.teamties.feature.signin.domain.entities.InputField
import com.oleshchuk.teamties.feature.signin.presentation.SignInViewModel.State

fun ScreenScope.signInScreen() {
    val viewModel: SignInViewModel = viewModel()
    toolbar {
        titleRes = R.string.signin_sign_in
        contextMenuAction {
            icon = Icons.Default.MoreVert
            item {
                titleRes = R.string.signin_terms_and_conditions
                onClick = viewModel::onLaunchTermsAndConditions
            }
            item {
                titleRes = R.string.signin_privacy_policy
                onClick = viewModel::onLaunchPrivacyPolicy
            }
        }
    }
    content {
        val state: State by viewModel.stateFlow.collectAsState()
        SignInContent(
            state = state,
            onSignInAction = viewModel::signIn,
            onClearErrorMessage = viewModel::clearErrorMessages,
            onLaunchSignUpAction = viewModel::onLaunchSignUp,
        )
    }
}

@Composable
fun SignInContent(
    state: State,
    onSignInAction: (Credentials) -> Unit,
    onLaunchSignUpAction: () -> Unit,
    onClearErrorMessage: () -> Unit,
) {
    var login by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    val isPortrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT
    val alignment = if (isPortrait) {
        BiasAlignment.Vertical(-0.5f)
    } else {
        Alignment.CenterVertically
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(
            space = Dimens.MediumSpace,
            alignment = alignment,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(Dimens.MediumPadding)
            .fillMaxSize()
    ) {

        if (isPortrait) {
            Image(
                modifier = Modifier.size(Dimens.LargeImageSize),
                painter = painterResource(R.drawable.sign_in_logo),
                contentDescription = "logo"
            )
            MediumVerticalSpace()
        }

        OutlinedTextField(
            value = login,
            onValueChange = { 
                login = it
                if (state.emptyFieldError?.field == InputField.Login) {
                    onClearErrorMessage()
                }
            },
            label = { Text(stringResource(R.string.signin_login)) },
            isError = state.emptyFieldError?.field == InputField.Login,
            supportingText = if (state.emptyFieldError?.field == InputField.Login) {
                { Text(state.emptyFieldError.message) }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            singleLine = true
        )

        OutlinedTextField(
            value = password,
            onValueChange = { 
                password = it
                if (state.emptyFieldError?.field == InputField.Password) {
                    onClearErrorMessage()
                }
            },
            label = { Text(stringResource(R.string.signin_password)) },
            isError = state.emptyFieldError?.field == InputField.Password,
            supportingText = if (state.emptyFieldError?.field == InputField.Password) {
                { Text(state.emptyFieldError.message) }
            } else null,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true
        )

        ProgressButton(
            isInProgress = state.isLoginInProgress,
            text = stringResource(R.string.signin_sign_in),
            onClick = {
                onSignInAction(Credentials.Default(login = login, password = password))
            }
        )

        val signUpSuggestion = buildAnnotatedString {
            append(stringResource(R.string.signin_dont_have_an_account))
            appendLine()
            val startPosition = length
            append(stringResource(R.string.signin_create_it))
            val endPosition = length
            addLink(
                clickable = LinkAnnotation.Clickable(
                    tag = "sign-up",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline,
                        ),
                    ),
                    linkInteractionListener = { onLaunchSignUpAction() }
                ),
                start = startPosition,
                end = endPosition,
            )
        }

        Text(
            text = signUpSuggestion,
            textAlign = TextAlign.Center,
        )
    }
}

@ScreenPreview
@Composable
private fun SignInContentPreview() = PreviewScreenContent {
    Box(Modifier.fillMaxSize()) {
        SignInContent(
            state = State(),
            onSignInAction = {},
            onClearErrorMessage = {},
            onLaunchSignUpAction = {},
        )
    }
}
