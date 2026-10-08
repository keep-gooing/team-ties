package com.oleshchuk.teamties.feature.signin.presentation

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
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
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.oleshchuk.teamties.core.common.android.locale.languageMenu
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens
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
        languageMenu(context)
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

    var isPasswordVisible by rememberSaveable { mutableStateOf(false) }
    val isPortrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onSignInAction(Credentials.Default(login = login, password = password))
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(
            space = Dimens.MediumSpace,
            alignment = Alignment.CenterVertically,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = Dimens.LargePadding, vertical = Dimens.MediumPadding)
            .widthIn(max = 480.dp)
    ) {
        if (isPortrait) {
            Image(
                modifier = Modifier.size(Dimens.LargeImageSize),
                painter = painterResource(R.drawable.signin_logo),
                contentDescription = null,
            )
        }

        Text(
            text = stringResource(R.string.signin_welcome_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.signin_welcome_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(Dimens.SmallSpace))

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimens.MediumPadding),
            value = login,
            onValueChange = {
                login = it
                if (state.emptyFieldError?.field == InputField.Login) {
                    onClearErrorMessage()
                }
            },
            label = { Text(stringResource(R.string.signin_login)) },
            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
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
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Dimens.MediumPadding),
            value = password,
            onValueChange = {
                password = it
                if (state.emptyFieldError?.field == InputField.Password) {
                    onClearErrorMessage()
                }
            },
            label = { Text(stringResource(R.string.signin_password)) },
            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                    Icon(
                        imageVector = if (isPasswordVisible) {
                            Icons.Outlined.VisibilityOff
                        } else {
                            Icons.Outlined.Visibility
                        },
                        contentDescription = stringResource(
                            if (isPasswordVisible) R.string.signin_hide_password else R.string.signin_show_password
                        ),
                    )
                }
            },
            isError = state.emptyFieldError?.field == InputField.Password,
            supportingText = if (state.emptyFieldError?.field == InputField.Password) {
                { Text(state.emptyFieldError.message) }
            } else null,
            visualTransformation = if (isPasswordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            singleLine = true
        )

        ProgressButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Dimens.SmallSpace),
            fillWidth = true,
            isInProgress = state.isLoginInProgress,
            text = stringResource(R.string.signin_sign_in),
            onClick = { submit() },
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
