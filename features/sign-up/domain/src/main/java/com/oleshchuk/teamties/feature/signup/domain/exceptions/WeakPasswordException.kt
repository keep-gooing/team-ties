package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.entities.PasswordRequirement
import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException

class WeakPasswordException(
    val missingRequirements: Set<PasswordRequirement>,
) : AbstractValidationException(
    message = "Password is too weak (missing: ${missingRequirements.joinToString()})"
) {

    override val inputField = InputField.Password

}
