package com.oleshchuk.teamties.feature.signin.presentation

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.oleshchuk.teamties.core.navigation.dsl.ToolbarAction
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.signin.domain.SignInUseCase
import com.oleshchuk.teamties.feature.signin.domain.entities.Credentials
import com.oleshchuk.teamties.feature.signin.domain.entities.InputField
import com.oleshchuk.teamties.feature.signin.domain.exceptions.EmptyFieldException
import com.oleshchuk.teamties.feature.signin.presentation.resources.SignInStringProviderImpl
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.annotation.Config

class SignInScreenTest : AbstractComposableTest() {

    private val useCase = mockk<SignInUseCase>()
    private val router = mockk<SignInRouter>(relaxed = true)

    private fun AbstractComposableTest.ComposeTestScope.showScreen() =
        setScreen(SignInViewModel(useCase, router, SignInStringProviderImpl(context))) { signInScreen() }

    @Test
    fun `GIVEN credentials WHEN signing in THEN use case gets them and main is launched`() = runTest {
        coEvery { useCase(any()) } returns Unit
        val screen = showScreen()

        assertEquals("Sign In", screen.title)
        onNodeWithText("Welcome back").assertIsDisplayed()
        onNode(hasSetTextAction() and hasText("Login")).performTextInput("admin")
        onNode(hasSetTextAction() and hasText("Password")).performTextInput("123")
        onNodeWithContentDescription("Show password").performClick()
        onNodeWithContentDescription("Hide password").performClick()
        onAllNodesWithText("Sign In").onLast().performScrollTo().performClick()

        coVerify { useCase(Credentials.Default("admin", "123")) }
        verify { router.launchMain() }
    }

    @Test
    fun `GIVEN empty login WHEN submitting THEN field error is shown and cleared on typing`() = runTest {
        coEvery { useCase(Credentials.Default("", "")) } throws EmptyFieldException(InputField.Login)
        coEvery { useCase(Credentials.Default("a", "")) } throws EmptyFieldException(InputField.Password)
        showScreen()

        onAllNodesWithText("Sign In").onLast().performScrollTo().performClick()
        onAllNodesWithText("Login", substring = true, useUnmergedTree = true).assertCountEquals(2)
        onNode(hasSetTextAction() and hasText("Login")).performTextInput("a")
        onNode(hasSetTextAction() and hasText("Password")).performImeAction()
        onNode(hasSetTextAction() and hasText("Password")).performTextInput("b")

        coVerify { useCase(Credentials.Default("a", "")) }
    }

    @Test
    fun `GIVEN toolbar WHEN menu items used THEN router opens documents`() = runTest {
        val screen = showScreen()

        val menus = screen.actions.filterIsInstance<ToolbarAction.ContextMenu>()
        menus.last().items.forEach { it.onClick() }
        menus.first().items.forEach { it.onClick() }

        assertEquals(listOf("Terms and Conditions", "Privacy Policy"), menus.last().items.map { it.title })
        verify { router.launchTermsAndConditions() }
        verify { router.launchPrivacyPolicy() }
    }

    @Test
    @Config(qualifiers = "land")
    fun `GIVEN landscape WHEN sign up link clicked THEN sign up is launched`() = runTest {
        showScreen()

        onNodeWithText("Create it!", substring = true).performScrollTo().performClick()

        verify { router.launchSignUp() }
    }

}
