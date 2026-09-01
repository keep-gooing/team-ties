package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.resources.SignUpStringProvider
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.verify
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LoginAlreadyExistsExceptionTest {

    @MockK
    private lateinit var stringProvider: SignUpStringProvider

    @Before
    fun setUp() {
        MockKAnnotations.init(this, relaxed = true)
    }

    @Test
    fun `GIVEN LoginAlreadyExistsException WHEN created THEN has correct login property`() {
        val expectedLogin = "testuser"

        val exception = LoginAlreadyExistsException(expectedLogin)

        assertEquals(expectedLogin, exception.login)
    }

    @Test
    fun `GIVEN LoginAlreadyExistsException WHEN created THEN has inputField as Login`() {
        val exception = LoginAlreadyExistsException("testuser")

        assertEquals(InputField.Login, exception.inputField)
    }

    @Test
    fun `GIVEN LoginAlreadyExistsException WHEN created THEN has correct message including login`() {
        val login = "testuser123"

        val exception = LoginAlreadyExistsException(login)

        val message = exception.message
        assertTrue(message!!.contains(login))
        assertTrue(message.contains("already exists"))
    }

    @Test
    fun `GIVEN LoginAlreadyExistsException with different login WHEN created THEN message includes that login`() {
        val login = "anotheruser"

        val exception = LoginAlreadyExistsException(login)

        val message = exception.message
        assertTrue(message!!.contains(login))
    }

    @Test
    fun `GIVEN LoginAlreadyExistsException WHEN getLocalizedErrorMessage is called THEN calls stringProvider loginAlreadyExistsError`() {
        val exception = LoginAlreadyExistsException("testuser")
        val expectedMessage = "This login already exists"
        every { stringProvider.loginAlreadyExistsError } returns expectedMessage

        val result = exception.getLocalizedErrorMessage(stringProvider)

        assertEquals(expectedMessage, result)
        verify(exactly = 1) { stringProvider.loginAlreadyExistsError }
    }

    @Test
    fun `GIVEN LoginAlreadyExistsException WHEN getLocalizedErrorMessage is called with different message THEN returns correct localized message`() {
        val exception = LoginAlreadyExistsException("testuser")
        val expectedMessage = "Ce login existe déjà"
        every { stringProvider.loginAlreadyExistsError } returns expectedMessage

        val result = exception.getLocalizedErrorMessage(stringProvider)

        assertEquals(expectedMessage, result)
    }

    @Test
    fun `GIVEN multiple LoginAlreadyExistsException instances with different logins WHEN created THEN each stores correct login`() {
        val login1 = "user1"
        val login2 = "user2"
        val exception1 = LoginAlreadyExistsException(login1)
        val exception2 = LoginAlreadyExistsException(login2)

        assertEquals(login1, exception1.login)
        assertEquals(login2, exception2.login)
    }

    @Test
    fun `GIVEN LoginAlreadyExistsException WHEN created THEN inputField is always Login`() {
        val exception1 = LoginAlreadyExistsException("user1")
        val exception2 = LoginAlreadyExistsException("user2")

        assertEquals(InputField.Login, exception1.inputField)
        assertEquals(InputField.Login, exception2.inputField)
    }

}
