package com.oleshchuk.teamties.core.essentials.exceptions.mapper

/**
 * An implementation of [ExceptionToMessageMapper] that does not
 * localize exception messages. Can be used e.g. in unit tests.
 */
class EmptyExceptionToMessageMapper : ExceptionToMessageMapper {

    override fun getLocalizedMessage(exception: Exception): String {
        return exception.message ?: "Unknown error occurred"
    }

}
