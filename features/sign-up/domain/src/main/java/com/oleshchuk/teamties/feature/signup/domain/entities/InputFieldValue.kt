package com.oleshchuk.teamties.feature.signup.domain.entities

/**
 * This class represents both input field and its entered value.
 */
data class InputFieldValue<T : Any>(
    val inputField: InputField<T>,
    val value: T,
) {
    fun validate(): ValidationResult {
        return inputField.validate(value)
    }
}
