package com.oleshchuk.teamties.feature.signup.domain.usecases

import com.oleshchuk.teamties.feature.signup.domain.SignUpUseCase
import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount
import com.oleshchuk.teamties.feature.signup.domain.entities.ValidationResult
import com.oleshchuk.teamties.feature.signup.domain.repositories.CreateAccountRepository
import com.oleshchuk.teamties.feature.signup.domain.validators.NewAccountValidator
import javax.inject.Inject

internal class SignUpUseCaseImpl @Inject constructor(
    private val newAccountValidator: NewAccountValidator,
    private val createAccountRepository: CreateAccountRepository,
) : SignUpUseCase {

    override suspend fun invoke(account: NewAccount) {
        val validationResult = newAccountValidator.validate(account)
        when (validationResult) {
            is ValidationResult.Failure -> {
                throw validationResult.exceptions.first()
            }
            ValidationResult.Success -> {
                createAccountRepository.createAccount(account)
            }
        }
    }

}
