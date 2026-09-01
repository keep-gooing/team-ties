package com.oleshchuk.teamties.feature.signup.domain.validators

import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount
import com.oleshchuk.teamties.feature.signup.domain.entities.ValidationResult
import com.oleshchuk.teamties.feature.signup.domain.entities.ValidationResult.Companion.combined
import com.oleshchuk.teamties.feature.signup.domain.entities.toFieldValues
import com.oleshchuk.teamties.feature.signup.domain.exceptions.LoginAlreadyExistsException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.PasswordMismatchException
import com.oleshchuk.teamties.feature.signup.domain.repositories.LoginAvailabilityRepository
import javax.inject.Inject

internal interface NewAccountValidator {

    suspend fun validate(account: NewAccount): ValidationResult

}

internal class NewAccountValidatorImpl @Inject constructor(
    private val loginAvailabilityRepository: LoginAvailabilityRepository,
) : NewAccountValidator {

    override suspend fun validate(account: NewAccount): ValidationResult {
        val fieldValues = account.toFieldValues()

        var validationResult: ValidationResult = fieldValues
            .map { it.validate() }
            .combined()

        if (account.password != account.repeatPassword) {
            validationResult += PasswordMismatchException()
        }

        if (!loginAvailabilityRepository.isLoginAvailable(account.login)) {
            validationResult += LoginAlreadyExistsException(account.login)
        }

        return validationResult
    }

}
