package com.oleshchuk.teamties.feature.signup.domain.exceptions

import com.oleshchuk.teamties.feature.signup.domain.entities.InputField
import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException

class InvalidRangeException(
    override val inputField: InputField.Number,
    val value: Int,
) : AbstractValidationException(
    message = "$inputField should be in range ${inputField.range}"
)
