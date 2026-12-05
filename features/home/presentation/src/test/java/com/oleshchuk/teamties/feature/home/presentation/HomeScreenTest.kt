package com.oleshchuk.teamties.feature.home.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.oleshchuk.teamties.core.essentials.dialogs.Dialogs
import com.oleshchuk.teamties.core.essentials.resources.CoreStringProvider
import com.oleshchuk.teamties.core.navigation.dsl.ToolbarAction
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.signin.domain.SignOutUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.shadows.ShadowLooper

class HomeScreenTest : AbstractComposableTest() {

    private val router = mockk<HomeRouter>(relaxed = true)
    private val signOut = mockk<SignOutUseCase>(relaxed = true)
    private val dialogs = mockk<Dialogs>()
    private val strings = mockk<CoreStringProvider>(relaxed = true)

    private fun AbstractComposableTest.ComposeTestScope.showScreen() =
        setScreen(HomeViewModel(router, signOut, dialogs, strings, context)) { homeScreen() }

    @Test
    fun `GIVEN home WHEN destinations clicked THEN router opens each feature`() = runTest {
        val screen = showScreen()

        assertEquals("Corporate Workspace", screen.title)
        listOf("Chats", "Contacts", "My Tasks", "Calendar", "Search").forEach {
            onNodeWithText(it).performScrollTo().assertIsDisplayed().performClick()
        }

        verify { router.launchChats() }
        verify { router.launchDirectory() }
        verify { router.launchTasks() }
        verify { router.launchCalendar() }
        verify { router.launchSearch() }
    }

    @Test
    fun `GIVEN confirmed dialog WHEN sign out clicked THEN user is signed out`() = runTest {
        coEvery { dialogs.showAlertDialog(any()) } returns true
        val screen = showScreen()

        screen.actions.filterIsInstance<ToolbarAction.Default>().single().onClick()
        ShadowLooper.idleMainLooper()

        coVerify { signOut() }
        verify { router.launchSignIn() }
    }

    @Test
    fun `GIVEN dismissed dialog WHEN sign out clicked THEN nothing happens`() = runTest {
        coEvery { dialogs.showAlertDialog(any()) } returns false
        val screen = showScreen()

        screen.clickAction(1)
        ShadowLooper.idleMainLooper()

        coVerify(exactly = 0) { signOut() }
    }

}
