package com.oleshchuk.teamties.feature.init.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.presentation.test.AbstractViewModelTest
import com.oleshchuk.teamties.feature.init.domain.IsAuthorizedUseCase
import com.oleshchuk.teamties.feature.init.domain.ShowKeyFeatureUseCase
import com.oleshchuk.teamties.feature.init.domain.entities.KeyFeature
import com.oleshchuk.teamties.feature.init.domain.entities.ShowKeyFeatureResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class InitViewModelTest : AbstractViewModelTest<InitViewModel>() {

    @MockK
    lateinit var showKeyFeatureUseCase: ShowKeyFeatureUseCase

    @MockK
    lateinit var isAuthorizedUseCase: IsAuthorizedUseCase

    @MockK
    lateinit var router: InitRouter

    override fun createViewModel(): InitViewModel {
        return InitViewModel(showKeyFeatureUseCase, isAuthorizedUseCase, router)
    }

    @Test
    fun `GIVEN key feature is shown WHEN init THEN state is Success`() = runTest {
        val keyFeature = mockk<KeyFeature>()
        every { showKeyFeatureUseCase() } returns flowOf(ShowKeyFeatureResult.Show(keyFeature))

        val collector = viewModel.stateFlow.startCollecting()
        this.runCurrent()

        val state = collector.lastItem
        assertTrue(state is Container.Success)
        assertEquals(keyFeature, (state as Container.Success).value.keyFeature)
        assertFalse(state.value.isCheckAuthInProgress)
    }

    @Test
    fun `GIVEN skip key feature AND authorized WHEN init THEN launch chats`() = runTest {
        every { showKeyFeatureUseCase() } returns flowOf(ShowKeyFeatureResult.Skip)
        coEvery { isAuthorizedUseCase() } returns true

        viewModel.stateFlow.startCollecting()
        this.runCurrent()
        this.advanceUntilIdle()

        coVerify(exactly = 1) { router.launchChats() }
    }

    @Test
    fun `GIVEN skip key feature AND not authorized WHEN init THEN launch sign in`() = runTest {
        every { showKeyFeatureUseCase() } returns flowOf(ShowKeyFeatureResult.Skip)
        coEvery { isAuthorizedUseCase() } returns false

        viewModel.stateFlow.startCollecting()
        this.runCurrent()
        this.advanceUntilIdle()

        coVerify(exactly = 1) { router.launchSignIn() }
    }

    @Test
    fun `GIVEN skip key feature AND error WHEN init THEN state is Error`() = runTest {
        val exception = IllegalStateException()
        every { showKeyFeatureUseCase() } returns flowOf(ShowKeyFeatureResult.Skip)
        coEvery { isAuthorizedUseCase() } throws exception

        val collector = viewModel.stateFlow.startCollecting()
        this.runCurrent()
        this.advanceUntilIdle()

        val state = collector.lastItem
        assertTrue(state is Container.Error)
        assertEquals(exception, (state as Container.Error).exception)
    }

    @Test
    fun `GIVEN authorized WHEN letsGo is called THEN launch chats`() = runTest {
        coEvery { isAuthorizedUseCase() } returns true

        viewModel.letsGo()
        // Wait for coroutine to start and finish
        scope.runCurrent()

        coVerify(exactly = 1) { router.launchChats() }
    }

    @Test
    fun `GIVEN not authorized WHEN letsGo is called THEN launch sign in`() = runTest {
        coEvery { isAuthorizedUseCase() } returns false

        viewModel.letsGo()
        scope.runCurrent()

        coVerify(exactly = 1) { router.launchSignIn() }
    }

    @Test
    fun `GIVEN progress is active WHEN letsGo is called THEN does nothing`() = runTest {
        coEvery { isAuthorizedUseCase() } coAnswers {
            kotlinx.coroutines.delay(1000)
            true
        }

        viewModel.letsGo()
        viewModel.letsGo()
        scope.runCurrent()

        coVerify(exactly = 1) { isAuthorizedUseCase() }
    }
}
