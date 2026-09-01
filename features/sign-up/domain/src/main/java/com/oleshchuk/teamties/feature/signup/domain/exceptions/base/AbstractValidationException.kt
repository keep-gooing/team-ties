package com.oleshchuk.teamties.feature.signup.domain.exceptions.base

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField

/**
 * Base abstract exception for all validation errors.
 */
abstract class AbstractValidationException(
    message: String,
    cause: Throwable? = null,
) : AbstractSignUpAppException(
    message = message,
    cause = cause,
) {

    /**
     * An input field which this exception belongs to.
     */
    abstract val inputField: InputField<*>

}
