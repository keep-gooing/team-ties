package com.oleshchuk.teamties.feature.signup.domain.validators

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount
import com.oleshchuk.teamties.feature.signup.domain.entities.ValidationResult
import com.oleshchuk.teamties.feature.signup.domain.entities.ValidationResult.Companion.combined
import com.oleshchuk.teamties.feature.signup.domain.entities.toFieldValues
import com.oleshchuk.teamties.feature.signup.domain.exceptions.EmptyFieldException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.LoginAlreadyExistsException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.PasswordMismatchException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooShortValueException
import com.oleshchuk.teamties.feature.signup.domain.repositories.LoginAvailabilityRepository
import com.oleshchuk.teamties.feature.signup.domain.stubs.createNewAccount
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class NewAccountValidatorTest {

    @MockK
    private lateinit var loginAvailabilityRepository: LoginAvailabilityRepository

    private lateinit var validator: NewAccountValidator

    @Before
    fun setUp() {
        MockKAnnotations.init(this, relaxed = true)
        validator = NewAccountValidatorImpl(
            loginAvailabilityRepository = loginAvailabilityRepository,
        )
        mockkObject(ValidationResult.Companion)
        mockkStatic(NewAccount::toFieldValues)
    }

    @After
    fun tearDown() {
        unmockkObject(ValidationResult.Companion)
        unmockkStatic(NewAccount::toFieldValues)
    }

    @Test
    fun `GIVEN all fields valid and password matches and login available WHEN validate is called THEN returns Success`() = runTest {
        val account = createNewAccount(
            password = "password123",
            repeatPassword = "password123",
        )
        account.mockFieldValidation(ValidationResult.Success)
        coEvery { loginAvailabilityRepository.isLoginAvailable(account.login) } returns true

        val result = validator.validate(account)

        assertIs<ValidationResult.Success>(result)
        coVerify(exactly = 1) { loginAvailabilityRepository.isLoginAvailable(account.login) }
    }

    @Test
    fun `GIVEN password mismatch WHEN validate is called THEN returns Failure with PasswordMismatchException`() = runTest {
        val account = createNewAccount(
            password = "password123",
            repeatPassword = "different456"
        )
        account.mockFieldValidation(ValidationResult.Success)
        coEvery { loginAvailabilityRepository.isLoginAvailable(account.login) } returns true

        val result = validator.validate(account)

        assertIs<ValidationResult.Failure>(result)
        assertEquals(1, result.exceptions.size)
        assertIs<PasswordMismatchException>(result.exceptions.first())
    }

    @Test
    fun `GIVEN login already exists WHEN validate is called THEN returns Failure with LoginAlreadyExistsException`() = runTest {
        val account = createNewAccount(login = "existinguser")
        account.mockFieldValidation(ValidationResult.Success)
        coEvery { loginAvailabilityRepository.isLoginAvailable(account.login) } returns false

        val result = validator.validate(account)

        assertIs<ValidationResult.Failure>(result)
        assertTrue(result.exceptions.any { it is LoginAlreadyExistsException })
        val loginException = result.exceptions.filterIsInstance<LoginAlreadyExistsException>().first()
        assertEquals(account.login, loginException.login)
        coVerify(exactly = 1) { loginAvailabilityRepository.isLoginAvailable(account.login) }
    }

    @Test
    fun `GIVEN invalid field values WHEN validate is called THEN returns Failure with appropriate exceptions`() = runTest {
        val account = createNewAccount()
        val expectedException1 = EmptyFieldException(InputField.Login)
        val expectedException2 = PasswordMismatchException()
        val fieldsFailure = ValidationResult.Failure(listOf(expectedException1, expectedException2))
        account.mockFieldValidation(fieldsFailure)
        coEvery { loginAvailabilityRepository.isLoginAvailable(account.login) } returns true

        val result = validator.validate(account)

        assertIs<ValidationResult.Failure>(result)
        assertTrue(result.exceptions.size == 2)
        assertTrue(result.exceptions.any { it is EmptyFieldException })
        assertTrue(result.exceptions.any { it is PasswordMismatchException })
    }

    @Test
    fun `GIVEN password mismatch AND login exists WHEN validate is called THEN both exceptions are included`() = runTest {
        val account = createNewAccount(
            password = "password123",
            repeatPassword = "different456",
            login = "existinguser"
        )
        account.mockFieldValidation(ValidationResult.Success)
        coEvery { loginAvailabilityRepository.isLoginAvailable(account.login) } returns false

        val result = validator.validate(account)

        assertIs<ValidationResult.Failure>(result)
        assertTrue(result.exceptions.any { it is PasswordMismatchException })
        assertTrue(result.exceptions.any { it is LoginAlreadyExistsException })
    }

    @Test
    fun `GIVEN valid account WHEN validate is called THEN loginAvailabilityRepository is called with correct login`() = runTest {
        val expectedLogin = "testuser123"
        val account = createNewAccount(login = expectedLogin)
        account.mockFieldValidation(ValidationResult.Success)
        coEvery { loginAvailabilityRepository.isLoginAvailable(expectedLogin) } returns true

        validator.validate(account)

        coVerify(exactly = 1) { loginAvailabilityRepository.isLoginAvailable(expectedLogin) }
    }

    private fun NewAccount.mockFieldValidation(expectedResult: ValidationResult) {
        every { toFieldValues() } returns emptyList()
        every { any<List<ValidationResult>>().combined() } returns expectedResult
    }

}
