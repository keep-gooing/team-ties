package com.oleshchuk.teamties.feature.signin.domain.usecases

import com.oleshchuk.teamties.feature.signin.domain.SignOutUseCase
import com.oleshchuk.teamties.feature.signin.domain.repositories.LocalTokenRepository
import javax.inject.Inject

internal class SignOutUseCaseImpl @Inject constructor(
    private val localTokenRepository: LocalTokenRepository,
) : SignOutUseCase {

    override suspend fun invoke() {
        localTokenRepository.clearToken()
    }

}
