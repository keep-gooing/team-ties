package com.oleshchuk.teamties.feature.signup.domain.entities

import com.oleshchuk.teamties.feature.signup.domain.exceptions.base.AbstractValidationException

sealed interface ValidationResult {

    operator fun plus(exception: AbstractValidationException): Failure

    data object Success : ValidationResult {
        override fun plus(exception: AbstractValidationException): Failure {
            return Failure(exception)
        }
    }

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
