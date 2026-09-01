package com.oleshchuk.teamties.feature.signup.presentation

import com.oleshchuk.teamties.core.flowtest.FlowTestScope
import com.oleshchuk.teamties.core.presentation.test.AbstractViewModelTest
import com.oleshchuk.teamties.feature.signup.domain.SignUpUseCase
import com.oleshchuk.teamties.feature.signup.domain.ValidateAccountUseCase
import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount
import com.oleshchuk.teamties.feature.signup.domain.entities.ValidationResult
import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException
import com.oleshchuk.teamties.feature.signup.domain.resources.SignUpStringProvider
import com.oleshchuk.teamties.feature.signup.presentation.SignUpViewModel.Companion.VALIDATION_PERIOD_MILLIS
import io.mockk.awaits
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SignUpViewModelTest : AbstractViewModelTest<SignUpViewModel>() {

    @RelaxedMockK
    private lateinit var signUpUseCase: SignUpUseCase

    @RelaxedMockK
    private lateinit var validateAccountUseCase: ValidateAccountUseCase

    @RelaxedMockK
    private lateinit var router: SignUpRouter

    @RelaxedMockK
    private lateinit var stringProvider: SignUpStringProvider

    override fun createViewModel() = SignUpViewModel(
        signUpUseCase,
        validateAccountUseCase,
        router,
        stringProvider,
    )

    @Test
    fun `GIVEN view-model is created WHEN instantiate THEN initial state is default`() = runFlowTest {
        val expectedIsInProgress = false
        val expectedErrors = emptyMap<InputField<*>, String>()

        val collector = startCollectingState()

        val lastState = collector.lastItem
        assertEquals(expectedIsInProgress, lastState.isSignUpInProgress)
        assertEquals(expectedErrors, lastState.errorMessages)
    }

    @Test
    fun `GIVEN any input account WHEN signUp is executed THEN render progress indicator`() = runFlowTest {
        val account = mockk<NewAccount>()
        coEvery { signUpUseCase.invoke(account) } just awaits
        val collector = startCollectingState()

        viewModel.executeAction(SignUpAction.SignUp(account))

        val lastState = collector.lastItem
        assertTrue(lastState.isSignUpInProgress)
    }

    @Test
    fun `GIVEN successful account creation WHEN signUp executed THEN show congrats screen`() {
        val account = mockk<NewAccount>()
        coEvery { signUpUseCase.invoke(account) } just runs

        viewModel.executeAction(SignUpAction.SignUp(account))

        verify(exactly = 1) {
            router.launchCongrats()
        }
    }

    @Test
    fun `GIVEN failed account creation WHEN signUp executed THEN do not show congrats screen`() {
        val account = mockk<NewAccount>()
        coEvery { signUpUseCase.invoke(account) } throws IllegalStateException()

        viewModel.executeAction(SignUpAction.SignUp(account))

        verify(exactly = 0) {
            router.launchCongrats()
        }
    }

    @Test
    fun `GIVEN failed account creation WHEN signUp executed THEN handle exception by default`() {
        val account = mockk<NewAccount>()
        val expectedException = IllegalStateException()
        coEvery { signUpUseCase.invoke(account) } throws expectedException

        viewModel.executeAction(SignUpAction.SignUp(account))

        verify(exactly = 1) {
            exceptionHandler.handleException(refEq(expectedException))
        }
    }

    @Test
    fun `GIVEN failed account validation WHEN signUp executed THEN handle exception by default`() {
        val account = NewAccount.Default()
        val expectedException = mockk<AbstractValidationException>()
        every { expectedException.inputField } returns InputField.RepeatPassword
        every { expectedException.getLocalizedErrorMessage(any<SignUpStringProvider>()) } returns "message"
        coEvery { signUpUseCase.invoke(account) } throws expectedException

        viewModel.executeAction(SignUpAction.SignUp(account))

        verify(exactly = 1) {
            exceptionHandler.handleException(refEq(expectedException))
        }
    }

    @Test
    fun `GIVEN failed account validation WHEN signUp executed THEN render errors`() = runFlowTest {
        val account = mockk<NewAccount>(relaxed = true)
        val expectedException = mockk<AbstractValidationException>()
        val expectedInputField = InputField.RepeatPassword
        val expectedErrorMessage = "Error!"
        every { expectedException.inputField } returns expectedInputField
        every { expectedException.getLocalizedErrorMessage(stringProvider) } returns expectedErrorMessage
        coEvery { signUpUseCase.invoke(account) } throws expectedException
        val collector = startCollectingState()

        viewModel.executeAction(SignUpAction.SignUp(account))

        val lastState = collector.lastItem
        assertEquals(
            mapOf(expectedInputField to expectedErrorMessage),
            lastState.errorMessages
        )
    }

    @Test
    fun `GIVEN first validation request WHEN validation executed THEN start validation immediately`() = runFlowTest {
        val account = mockk<NewAccount>()
        coEvery { validateAccountUseCase.invoke(account) } just awaits
        initializeViewModel()

        viewModel.executeAction(SignUpAction.Validate(account))

        coVerify(exactly = 1) {
            validateAccountUseCase.invoke(refEq(account))
        }
    }

    @Test
    fun `GIVEN fast multiple validation requests WHEN validation executed THEN first request and last within time window executed`() = runFlowTest {
        val account1 = mockk<NewAccount>()
        val account2 = mockk<NewAccount>()
        val account3 = mockk<NewAccount>()
        coEvery { validateAccountUseCase.invoke(any()) } returns ValidationResult.Success
        initializeViewModel()

        viewModel.executeAction(SignUpAction.Validate(account1))

        // only 1st validation is executed, since requests are submitted too frequently
        coVerify(exactly = 1) {
            validateAccountUseCase.invoke(refEq(account1))
        }

        advanceTimeBy(VALIDATION_PERIOD_MILLIS / 4)
        viewModel.executeAction(SignUpAction.Validate(account2))
        advanceTimeBy(VALIDATION_PERIOD_MILLIS / 4)
        viewModel.executeAction(SignUpAction.Validate(account3))

        // after 1001ms -> only the last validation request should be processed
        advanceTimeBy(VALIDATION_PERIOD_MILLIS / 2 + 1)
        coVerify(exactly = 0) {
            validateAccountUseCase.invoke(refEq(account2))
        }
        coVerify(exactly = 1) {
            validateAccountUseCase.invoke(refEq(account3))
        }
    }

    @Test
    fun `GIVEN validation request WHEN validate executed THEN validate input account`() = runFlowTest {
        val account = mockk<NewAccount>()
        coEvery { validateAccountUseCase.invoke(account) } just awaits
        initializeViewModel()

        viewModel.executeAction(SignUpAction.Validate(account))
        advanceTimeBy(VALIDATION_PERIOD_MILLIS + 1)

        coVerify(exactly = 1) {
            validateAccountUseCase.invoke(refEq(account))
        }
    }

    @Test
    fun `GIVEN successful validation WHEN validate executed THEN do not show errors`() = runFlowTest {
        val account = mockk<NewAccount>()
        coEvery { validateAccountUseCase.invoke(account) } returns ValidationResult.Success
        initializeViewModel()
        val collector = startCollectingState()

        viewModel.executeAction(SignUpAction.Validate(account))
        advanceTimeBy(VALIDATION_PERIOD_MILLIS + 1)

        assertEquals(
            emptyMap<InputField<*>, String>(),
            collector.lastItem.errorMessages
        )
    }

    @Test
    fun `GIVEN failed validation WHEN validate executed THEN render only enabled errors`() = runFlowTest {
        val account = mockk<NewAccount>()
        val expectedField1 = InputField.Age
        val expectedField2 = InputField.Login
        val expectedMessage1 = "Invalid age"
        val expectedMessage2 = "Invalid login"
        val expectedException1 = mockk<AbstractValidationException>()
        val expectedException2 = mockk<AbstractValidationException>()
        every { expectedException1.inputField } returns expectedField1
        every { expectedException1.getLocalizedErrorMessage(stringProvider) } returns expectedMessage1
        every { expectedException2.inputField } returns expectedField2
        every { expectedException2.getLocalizedErrorMessage(stringProvider) } returns expectedMessage2
        coEvery { validateAccountUseCase.invoke(account) } returns ValidationResult.Failure(
            listOf(expectedException1, expectedException2)
        )
        initializeViewModel()
        val collector = startCollectingState()
        viewModel.executeAction(SignUpAction.EnableErrorMessages(expectedField1))

        viewModel.executeAction(SignUpAction.Validate(account))
        advanceTimeBy(VALIDATION_PERIOD_MILLIS + 1)

        assertEquals(
            mapOf(
                expectedField1 to expectedMessage1,
            ),
            collector.lastItem.errorMessages
        )
    }

    @Test
    fun `GIVEN existing errors WHEN clear error executed THEN remove error from state`() = runFlowTest {
        val account = mockk<NewAccount>()
        val expectedField1 = InputField.Age
        val expectedField2 = InputField.Login
        val expectedMessage1 = "Invalid age"
        val expectedMessage2 = "Invalid login"
        val expectedException1 = mockk<AbstractValidationException>()
        val expectedException2 = mockk<AbstractValidationException>()
        every { expectedException1.inputField } returns expectedField1
        every { expectedException1.getLocalizedErrorMessage(stringProvider) } returns expectedMessage1
        every { expectedException2.inputField } returns expectedField2
        every { expectedException2.getLocalizedErrorMessage(stringProvider) } returns expectedMessage2
        coEvery { validateAccountUseCase.invoke(account) } returns ValidationResult.Failure(
            listOf(expectedException1, expectedException2)
        )
        initializeViewModel()
        val collector = startCollectingState()
        viewModel.executeAction(SignUpAction.EnableErrorMessages(expectedField1))
        viewModel.executeAction(SignUpAction.EnableErrorMessages(expectedField2))
        viewModel.executeAction(SignUpAction.Validate(account))
        advanceTimeBy(VALIDATION_PERIOD_MILLIS + 1)

        viewModel.executeAction(SignUpAction.ClearError(expectedField1))

        assertEquals(
            mapOf(
                expectedField2 to expectedMessage2,
            ),
            collector.lastItem.errorMessages
        )
    }

    private fun FlowTestScope.startCollectingState() = viewModel.stateFlow.startCollecting()

}

