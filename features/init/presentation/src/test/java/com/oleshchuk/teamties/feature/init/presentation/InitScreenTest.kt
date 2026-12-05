package com.oleshchuk.teamties.feature.init.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.essentials.entities.ImageSource
import com.oleshchuk.teamties.core.navigation.dsl.ScreenToolbar
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.init.domain.IsAuthorizedUseCase
import com.oleshchuk.teamties.feature.init.domain.ShowKeyFeatureUseCase
import com.oleshchuk.teamties.feature.init.domain.entities.KeyFeature
import com.oleshchuk.teamties.feature.init.domain.entities.ShowKeyFeatureResult
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Test
import org.robolectric.annotation.Config

class InitScreenTest : AbstractComposableTest() {

    private val feature = KeyFeature(
        id = Id(1),
        title = "Chat: Talk to your team",
        description = "Messages, files and tasks in one place",
        image = ImageSource.Empty,
    )
    private val showKeyFeature = mockk<ShowKeyFeatureUseCase> {
        every { this@mockk.invoke() } returns flowOf(ShowKeyFeatureResult.Show(feature))
    }
    private val isAuthorized = mockk<IsAuthorizedUseCase>()
    private val router = mockk<InitRouter>(relaxed = true)

    @Test
    fun `GIVEN key feature WHEN portrait screen shown THEN texts are visible and lets go signs in`() = runTest {
        coEvery { isAuthorized() } returns false
        val screen = setScreen(InitViewModel(showKeyFeature, isAuthorized, router)) { initScreen() }

        assertEquals(ScreenToolbar.Hidden, screen.toolbar)
        onNodeWithText("CHAT").assertIsDisplayed()
        onNodeWithText("Talk to your team").assertIsDisplayed()
        onNodeWithText("Let's Go").performClick()

        verify { router.launchSignIn() }
    }

    @Test
    @Config(qualifiers = "land")
    fun `GIVEN authorized user WHEN landscape screen shown THEN lets go opens home`() = runTest {
        coEvery { isAuthorized() } returns true
        setScreen(InitViewModel(showKeyFeature, isAuthorized, router)) { initScreen() }

        onNodeWithText("Talk to your team").assertIsDisplayed()
        onNodeWithText("Let's Go").performClick()

        verify { router.launchHome() }
    }

    @Test
    fun `GIVEN feature without label WHEN content shown THEN only headline is visible`() = runTest {
        setContent {
            InitContent(
                state = InitViewModel.State(feature.copy(title = "Plain", description = "Single"), isCheckAuthInProgress = true),
                onLetsGoAction = {},
            )
        }

        onNodeWithText("Plain").assertIsDisplayed()
        onNodeWithText("Single").assertIsDisplayed()
    }

}
