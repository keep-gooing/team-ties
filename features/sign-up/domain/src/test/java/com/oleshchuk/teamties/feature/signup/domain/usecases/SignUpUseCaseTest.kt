package com.oleshchuk.teamties.feature.signup.domain.usecases

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.entities.ValidationResult
import com.oleshchuk.teamties.feature.signup.domain.exceptions.EmptyFieldException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.PasswordMismatchException
import com.oleshchuk.teamties.feature.signup.domain.repositories.CreateAccountRepository
import com.oleshchuk.teamties.feature.signup.domain.stubs.createNewAccount
import com.oleshchuk.teamties.feature.signup.domain.validators.NewAccountValidator
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SignUpUseCaseTest {

    @MockK
    private lateinit var newAccountValidator: NewAccountValidator

    @MockK
    private lateinit var createAccountRepository: CreateAccountRepository

    private lateinit var signUpUseCase: SignUpUseCaseImpl

    @Before
    fun setUp() {
        MockKAnnotations.init(this, relaxed = true)
        signUpUseCase = SignUpUseCaseImpl(
            newAccountValidator = newAccountValidator,
            createAccountRepository = createAccountRepository,
        )
    }

    @Test
    fun `GIVEN validation succeeds WHEN invoke is called THEN should call createAccountRepository`() = runTest {
        val account = createNewAccount()
        coEvery { newAccountValidator.validate(account) } returns ValidationResult.Success

        signUpUseCase.invoke(account)

        coVerify(exactly = 1) { newAccountValidator.validate(account) }
        coVerify(exactly = 1) { createAccountRepository.createAccount(account) }
    }

    @Test
    fun `GIVEN validation fails with single exception WHEN invoke is called THEN should throw that exception`() = runTest {
        val account = createNewAccount()
        val expectedException = PasswordMismatchException()

        coEvery { newAccountValidator.validate(account) } returns ValidationResult.Failure(expectedException)

        val result = runCatching { signUpUseCase.invoke(account) }

        assertTrue(result.isFailure)
        assertEquals(expectedException, result.exceptionOrNull())
        coVerify(exactly = 1) { newAccountValidator.validate(account) }
    }

    @Test
    fun `GIVEN validation fails with multiple exceptions WHEN invoke is called THEN should throw the first exception`() = runTest {
        val account = createNewAccount()
        val firstException = PasswordMismatchException()
        val secondException = EmptyFieldException(InputField.Login)

        coEvery { newAccountValidator.validate(account) } returns ValidationResult.Failure(
            listOf(firstException, secondException)
        )

        val result = runCatching { signUpUseCase.invoke(account) }

        assertTrue(result.isFailure)
        assertEquals(firstException, result.exceptionOrNull())
        coVerify(exactly = 1) { newAccountValidator.validate(account) }
    }

    @Test
    fun `GIVEN validation fails WHEN invoke is called THEN should NOT call createAccountRepository`() = runTest {
        val account = createNewAccount()
        val expectedException = PasswordMismatchException()
        coEvery { newAccountValidator.validate(account) } returns ValidationResult.Failure(expectedException)

        runCatching { signUpUseCase.invoke(account) }

        coVerify(exactly = 1) { newAccountValidator.validate(account) }
        coVerify(exactly = 0) { createAccountRepository.createAccount(account) }
    }

    @Test
    fun `GIVEN valid account WHEN invoke is called THEN validator is called with correct account`() = runTest {
        val account = createNewAccount(
            login = "testuser",
            password = "password123",
            firstName = "John",
            lastName = "Doe"
        )

        coEvery { newAccountValidator.validate(account) } returns ValidationResult.Success

        signUpUseCase.invoke(account)

        coVerify(exactly = 1) { newAccountValidator.validate(account) }
    }

}
