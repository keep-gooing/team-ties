package com.oleshchuk.teamties.feature.signin.domain.exceptions

import com.oleshchuk.teamties.feature.signin.domain.entities.InputField
import com.oleshchuk.teamties.feature.signin.domain.exceptions.base.AbstractSignInAppException

class EmptyFieldException(
    val inputField: InputField,
) : AbstractSignInAppException("Input field '$inputField' is empty")
