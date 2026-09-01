package com.oleshchuk.teamties.feature.signup.domain

import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount
import com.oleshchuk.teamties.feature.signup.domain.exceptions.EmptyFieldException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.InvalidRangeException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.LoginAlreadyExistsException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.PasswordMismatchException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooLongValueException
import com.oleshchuk.teamties.feature.signup.domain.exceptions.TooShortValueException

interface SignUpUseCase {

    /**
     * @throws EmptyFieldException
     * @throws InvalidRangeException
     * @throws LoginAlreadyExistsException
     * @throws PasswordMismatchException
     * @throws TooLongValueException
     * @throws TooShortValueException
     */
    suspend operator fun invoke(account: NewAccount)

}
