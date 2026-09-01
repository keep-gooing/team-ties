package com.oleshchuk.teamties.feature.signup.presentation

import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.presentation.resources.SignUpStringProviderImpl
import io.mockk.mockk
import kotlinx.collections.immutable.toImmutableMap
import org.junit.Test

class SignUpScreenTest : AbstractComposableTest() {

    @Test
    fun `GIVEN initial state WHEN loaded THEN compare screenshots`() = runTest {
        val (signUpState, onAction) = createStateAndAction()

        setContent {
            SignUpContent(signUpState, onAction)
        }

        takeScreenshot()
    }

    @Test
    fun `GIVEN loading state WHEN rendered THEN compare screenshots`() = runTest {
        val (signUpState, onAction) = createStateAndAction(
            isLoading = true
        )

        setContent(autoAdvance = false) {
            SignUpContent(signUpState, onAction)
        }
        advanceTimeBy(500)

        takeScreenshot()
    }

    @Test
    fun `GIVEN initial state WHEN focus on input THEN compare screenshots`() = runTest {
        val (signUpState, onAction) = createStateAndAction()

        setContent {
            SignUpContent(signUpState, onAction)
        }
        onNodeWithText("Login").performClick()

        takeScreenshot()
    }

    @Test
    fun `GIVEN input errors WHEN rendered THEN compare screenshots`() = runTest {
        val (signUpState, onAction) = createStateAndAction(
            errors = mapOf(
                InputField.Login to "Login Test Error",
                InputField.FirstName to "First Name Test Error",
                InputField.LastName to "Last Name Test Error",
                InputField.Age to "Age Test Error",
                InputField.Password to "Password Test Error",
                InputField.RepeatPassword to "Repeat Password Test Error",
            )
        )

        setContent {
            SignUpContent(signUpState, onAction)
        }

        takeScreenshot()
    }

    private fun ComposeTestScope.createStateAndAction(
        isLoading: Boolean = false,
        errors: Map<InputField<*>, String> = emptyMap(),
    ): Pair<TestState, (SignUpAction) -> Unit> {
        val signUpState = TestState(
            stringProvider = SignUpStringProviderImpl(context),
            isSignUpInProgress = isLoading,
            errorMessages = errors.toImmutableMap(),
        )
        val onAction = mockk<(SignUpAction) -> Unit>(relaxed = true)
        return signUpState to onAction
    }

}
