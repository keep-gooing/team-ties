package com.oleshchuk.teamties.feature.signup.domain

import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount
import com.oleshchuk.teamties.feature.signup.domain.entities.ValidationResult

interface ValidateAccountUseCase {

    suspend operator fun invoke(account: NewAccount): ValidationResult

}
