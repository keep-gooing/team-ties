package com.oleshchuk.teamties.feature.signup.domain.usecases

import com.oleshchuk.teamties.feature.signup.domain.ValidateAccountUseCase
import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount
import com.oleshchuk.teamties.feature.signup.domain.entities.ValidationResult
import com.oleshchuk.teamties.feature.signup.domain.validators.NewAccountValidator
import javax.inject.Inject

internal class ValidateAccountUseCaseImpl @Inject constructor(
    private val newAccountValidator: NewAccountValidator,
) : ValidateAccountUseCase {

    override suspend fun invoke(account: NewAccount): ValidationResult {
        return newAccountValidator.validate(account)
    }

}
