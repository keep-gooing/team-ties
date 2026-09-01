package com.oleshchuk.teamties.feature.signup.domain.entities

import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException

/**
 * Represents a validation result of one or more input field values.
 */
sealed interface ValidationResult {

    /**
     * Add the specified [exception] to [ValidationResult].
     *
     * For example:
     *
     * ```
     * var validationResult: ValidationResult = validateAllFieldsNotEmpty(account)
     *
     * if (account.password != account.repeatPassword) {
     *     validationResult += PasswordMismatchException()
     * }
     * ```
     *
     * @return a new [ValidationResult.Failure] instance combining existing exceptions and a new [exception]
     */
    operator fun plus(exception: AbstractValidationException): Failure

    /**
     * All fields have been validated successfully.
     */
    data object Success : ValidationResult {
        override fun plus(exception: AbstractValidationException): Failure {
            return Failure(exception)
        }
    }

    /**
     * Input values have at least one failed validation represented
     * by [exceptions] list.
     */
    data class Failure(
        val exceptions: List<AbstractValidationException>
    ) : ValidationResult {

        constructor(exception: AbstractValidationException) : this(
            listOf(exception)
        )

        override fun plus(exception: AbstractValidationException): Failure {
            return Failure(exceptions = exceptions + exception)
        }
    }

    companion object {

        /**
         * Combine the list of validation results into one [ValidationResult] instance.
         * - if all input validation results are success -> the output is success as well
         * - if at least one input validation result is failed -> the output is failed
         * - if more than one input validation results are failed -> the output is failed
         *   and contains all exceptions from all input failed validations
         */
        fun List<ValidationResult>.combined(): ValidationResult {
            val exceptions: List<AbstractValidationException> = this.filterIsInstance<Failure>()
                .flatMap { it.exceptions }
            return if (exceptions.isEmpty()) {
                Success
            } else {
                Failure(exceptions)
            }
        }
    }

}
