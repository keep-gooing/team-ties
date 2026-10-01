package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException

class TooShortValueException(
    override val inputField: InputField.Text,
    val value: String,
) : AbstractValidationException(
    message = "$inputField is too short (min required chars = ${inputField.minChars}, current length = ${value.length})"
)
