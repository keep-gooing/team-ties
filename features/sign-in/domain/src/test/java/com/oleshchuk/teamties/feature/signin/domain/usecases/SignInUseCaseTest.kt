package com.oleshchuk.teamties.feature.signin.domain.usecases

import com.oleshchuk.teamties.feature.signin.domain.entities.Credentials
import com.oleshchuk.teamties.feature.signin.domain.entities.InputField
import com.oleshchuk.teamties.feature.signin.domain.entities.Token
import com.oleshchuk.teamties.feature.signin.domain.exceptions.EmptyFieldException
import com.oleshchuk.teamties.feature.signin.domain.exceptions.InvalidCredentialsException
import com.oleshchuk.teamties.feature.signin.domain.repositories.LocalTokenRepository
import com.oleshchuk.teamties.feature.signin.domain.repositories.SignInRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class SignInUseCaseTest {

    @MockK
    private lateinit var signInRepository: SignInRepository

    @MockK
    private lateinit var localTokenRepository: LocalTokenRepository

    private lateinit var signInUseCase: SignInUseCaseImpl

    @Before
    fun setUp() {
        MockKAnnotations.init(this, relaxed = true)
        signInUseCase = SignInUseCaseImpl(
            signInRepository = signInRepository,
            localTokenRepository = localTokenRepository,
        )
    }

    @Test
    fun `GIVEN valid credentials WHEN invoke is called THEN should sign in and save token`() = runTest {
        val credentials = Credentials.Default(login = "alice", password = "password123")
        val token = mockk<Token>()
        coEvery { signInRepository.signIn(credentials) } returns token

        signInUseCase.invoke(credentials)

        coVerifyOrder {
            signInRepository.signIn(credentials)
            localTokenRepository.saveToken(token)
        }
    }

    @Test
    fun `GIVEN blank login WHEN invoke is called THEN should throw EmptyFieldException for login`() = runTest {
        val credentials = Credentials.Default(login = "  ", password = "password123")

        val exception = assertFailsWith<EmptyFieldException> { signInUseCase.invoke(credentials) }

        assertEquals(InputField.Login, exception.inputField)
        coVerify(exactly = 0) { signInRepository.signIn(any()) }
        coVerify(exactly = 0) { localTokenRepository.saveToken(any()) }
    }

    @Test
    fun `GIVEN blank password WHEN invoke is called THEN should throw EmptyFieldException for password`() = runTest {
        val credentials = Credentials.Default(login = "alice", password = "")

        val exception = assertFailsWith<EmptyFieldException> { signInUseCase.invoke(credentials) }

        assertEquals(InputField.Password, exception.inputField)
        coVerify(exactly = 0) { signInRepository.signIn(any()) }
    }

    @Test
    fun `GIVEN both fields blank WHEN invoke is called THEN should report login first`() = runTest {
        val credentials = Credentials.Default(login = "", password = "")

        val exception = assertFailsWith<EmptyFieldException> { signInUseCase.invoke(credentials) }

        assertEquals(InputField.Login, exception.inputField)
    }

    @Test
    fun `GIVEN repository rejects credentials WHEN invoke is called THEN should rethrow and not save token`() = runTest {
        val credentials = Credentials.Default(login = "alice", password = "wrong")
        val expected = InvalidCredentialsException()
        coEvery { signInRepository.signIn(credentials) } throws expected

        val actual = assertFailsWith<InvalidCredentialsException> { signInUseCase.invoke(credentials) }

        assertSame(expected, actual)
        coVerify(exactly = 0) { localTokenRepository.saveToken(any()) }
    }

}
