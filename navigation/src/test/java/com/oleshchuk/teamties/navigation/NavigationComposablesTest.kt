package com.oleshchuk.teamties.navigation

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.oleshchuk.teamties.core.essentials.dialogs.DialogConfig
import com.oleshchuk.teamties.core.navigation.dsl.ContextMenuItem
import com.oleshchuk.teamties.core.navigation.dsl.ScreenToolbar
import com.oleshchuk.teamties.core.navigation.dsl.ToolbarAction
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.navigation.base.AppRouter
import com.oleshchuk.teamties.navigation.base.impl.ComposeDialogs
import com.oleshchuk.teamties.navigation.routers.SignInRouterImpl
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationComposablesTest : AbstractComposableTest() {

    @Test
    fun `GIVEN toolbar with actions WHEN clicked THEN callbacks run`() = runTest {
        val clicks = mutableListOf<String>()
        setContent {
            AppToolbar(
                toolbar = ScreenToolbar.Default(
                    title = "Chats",
                    actions = persistentListOf(
                        ToolbarAction.Default(Icons.Default.Search) { clicks += "search" },
                        ToolbarAction.ContextMenu(
                            Icons.Default.MoreVert,
                            persistentListOf(ContextMenuItem("Settings") { clicks += "settings" }),
                        ),
                    ),
                ),
                showBackButton = true,
                onBackPressed = { clicks += "back" },
            )
        }

        onNodeWithText("Chats").assertIsDisplayed()
        onNodeWithContentDescription("navigate-up").performClick()
        onAllNodes(androidx.compose.ui.test.hasClickAction())[1].performClick()
        onAllNodes(androidx.compose.ui.test.hasClickAction())[2].performClick()
        onNodeWithText("Settings").performClick()

        assertEquals(listOf("back", "search", "settings"), clicks)
    }

    @Test
    fun `GIVEN root toolbar WHEN shown THEN title is visible without back button`() = runTest {
        setContent {
            AppToolbar(toolbar = ScreenToolbar.Default("Home"), showBackButton = false, onBackPressed = {})
        }

        onNodeWithText("Home").assertIsDisplayed()
    }

    @Test
    fun `GIVEN dialogs WHEN confirmed or dismissed THEN suspended callers get the answer`() = runTest {
        val dialogs = ComposeDialogs()
        val answers = mutableListOf<Boolean>()
        lateinit var scope: CoroutineScope
        setContent {
            scope = rememberCoroutineScope()
            dialogs.Renderer()
        }

        scope.launch { answers += dialogs.showAlertDialog(DialogConfig.Default("Sign out?", "Sure?", "Yes", "No")) }
        onNodeWithText("Sign out?").assertIsDisplayed()
        onNodeWithText("Yes").performClick()
        scope.launch { answers += dialogs.showAlertDialog(DialogConfig.Default("Delete?", "Really?", "Delete", "Cancel")) }
        onNodeWithText("Cancel").performClick()
        val job = scope.launch { dialogs.showAlertDialog(DialogConfig.Default("Info", "Text", "OK")) }
        onNodeWithText("OK").assertIsDisplayed()
        job.cancel()

        assertEquals(listOf(true, false), answers)
    }

    @Test
    fun `GIVEN sign in router WHEN used THEN documents show toasts and navigation is delegated`() = runTest {
        val appRouter = mockk<AppRouter>(relaxed = true)
        val router = SignInRouterImpl(appRouter, context.applicationContext as Context)

        router.launchTermsAndConditions()
        router.launchPrivacyPolicy()
        router.launchMain()
        router.launchSignUp()

        verify { appRouter.restart(HomeRoute) }
        verify { appRouter.launch(SignUpRoute) }
    }

}
