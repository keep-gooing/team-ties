package com.oleshchuk.teamties.feature.signin.domain.usecases

import com.oleshchuk.teamties.feature.signin.domain.SignInUseCase
import com.oleshchuk.teamties.feature.signin.domain.entities.Credentials
import com.oleshchuk.teamties.feature.signin.domain.entities.validate
import com.oleshchuk.teamties.feature.signin.domain.repositories.LocalTokenRepository
import com.oleshchuk.teamties.feature.signin.domain.repositories.SignInRepository
import javax.inject.Inject

internal class SignInUseCaseImpl @Inject constructor(
    private val signInRepository: SignInRepository,
    private val localTokenRepository: LocalTokenRepository,
) : SignInUseCase {

    override suspend fun invoke(credentials: Credentials) {
        credentials.validate()
        val token = signInRepository.signIn(credentials)
        localTokenRepository.saveToken(token)
    }

}
