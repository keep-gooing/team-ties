package com.oleshchuk.teamties.core.essentials.errors

object NoOpErrorReporter : ErrorReporter {

    override fun report(
        throwable: Throwable,
        severity: ErrorSeverity,
        message: String,
        attributes: Map<String, String>,
    ) = Unit

    override fun breadcrumb(category: String, message: String) = Unit
}
