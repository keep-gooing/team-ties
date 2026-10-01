package com.oleshchuk.teamties.feature.signup.presentation.resources

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException

interface SignUpStringProvider {

    fun fieldName(field: InputField<*>): String

    fun validationError(exception: AbstractValidationException): String

}
