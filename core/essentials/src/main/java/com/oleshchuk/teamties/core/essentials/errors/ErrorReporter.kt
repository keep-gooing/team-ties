package com.oleshchuk.teamties.core.essentials.errors

interface ErrorReporter {

    fun report(
        throwable: Throwable,
        severity: ErrorSeverity = ErrorSeverity.ERROR,
        message: String = throwable.message.orEmpty(),
        attributes: Map<String, String> = emptyMap(),
    )

    fun breadcrumb(category: String, message: String)
}
